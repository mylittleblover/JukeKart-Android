#include "DesktopSmtcWin.hpp"
#include <atomic>
#include <cstring>
#include <string>

#if defined(_WIN32)
#ifndef NOMINMAX
#define NOMINMAX
#endif
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#include <roapi.h>
#include <winstring.h>
#include <systemmediatransportcontrolsinterop.h>
#include <windows.media.h>

namespace player2::desktop {
namespace {

using ABI::Windows::Media::ISystemMediaTransportControls;
using ABI::Windows::Media::ISystemMediaTransportControlsButtonPressedEventArgs;
using ABI::Windows::Media::ISystemMediaTransportControlsDisplayUpdater;
using ABI::Windows::Media::IMusicDisplayProperties;
using ABI::Windows::Media::MediaPlaybackStatus;
using ABI::Windows::Media::MediaPlaybackType;
using ABI::Windows::Media::SystemMediaTransportControlsButton;
using ABI::Windows::Foundation::ITypedEventHandler;

constexpr std::size_t kQueueCap = 32;
std::atomic<int> gCmdRing[kQueueCap]{};
std::atomic<std::uint32_t> gCmdHead{0};
std::atomic<std::uint32_t> gCmdTail{0};

void pushCmd(MediaKeyCommand cmd) noexcept {
    const auto next = (gCmdHead.load(std::memory_order_relaxed) + 1U) % kQueueCap;
    if (next == gCmdTail.load(std::memory_order_acquire)) return;
    gCmdRing[gCmdHead.load(std::memory_order_relaxed)].store(static_cast<int>(cmd), std::memory_order_relaxed);
    gCmdHead.store(next, std::memory_order_release);
}

using ButtonPressedHandlerInterface =
    ITypedEventHandler<ABI::Windows::Media::SystemMediaTransportControls*,
                       ABI::Windows::Media::SystemMediaTransportControlsButtonPressedEventArgs*>;

class SmtcButtonHandler final : public ButtonPressedHandlerInterface {
    std::atomic<ULONG> refCount_{1};

public:
    HRESULT STDMETHODCALLTYPE QueryInterface(REFIID riid, void** ppvObject) override {
        if (!ppvObject) return E_POINTER;
        if (riid == IID_IUnknown || riid == IID_IAgileObject ||
            riid == __uuidof(ButtonPressedHandlerInterface)) {
            *ppvObject = static_cast<ButtonPressedHandlerInterface*>(this);
            AddRef();
            return S_OK;
        }
        *ppvObject = nullptr;
        return E_NOINTERFACE;
    }
    ULONG STDMETHODCALLTYPE AddRef() override { return refCount_.fetch_add(1, std::memory_order_relaxed) + 1; }
    ULONG STDMETHODCALLTYPE Release() override {
        const ULONG n = refCount_.fetch_sub(1, std::memory_order_acq_rel) - 1;
        if (n == 0) delete this;
        return n;
    }
    HRESULT STDMETHODCALLTYPE Invoke(
        ISystemMediaTransportControls*,
        ISystemMediaTransportControlsButtonPressedEventArgs* args
    ) override {
        if (!args) return S_OK;
        SystemMediaTransportControlsButton btn{};
        if (SUCCEEDED(args->get_Button(&btn))) {
            switch (btn) {
                case ABI::Windows::Media::SystemMediaTransportControlsButton_Play:
                    pushCmd(MediaKeyCommand::Play); break;
                case ABI::Windows::Media::SystemMediaTransportControlsButton_Pause:
                    pushCmd(MediaKeyCommand::Pause); break;
                case ABI::Windows::Media::SystemMediaTransportControlsButton_Stop:
                    pushCmd(MediaKeyCommand::Stop); break;
                case ABI::Windows::Media::SystemMediaTransportControlsButton_Next:
                    pushCmd(MediaKeyCommand::Next); break;
                case ABI::Windows::Media::SystemMediaTransportControlsButton_Previous:
                    pushCmd(MediaKeyCommand::Previous); break;
                default: break;
            }
        }
        return S_OK;
    }
};

ISystemMediaTransportControls* gSmtc = nullptr;
EventRegistrationToken gButtonToken{};
bool gRoInit = false;

HSTRING makeHString(const char* utf8) {
    if (!utf8 || !*utf8) return nullptr;
    const int wlen = ::MultiByteToWideChar(CP_UTF8, 0, utf8, -1, nullptr, 0);
    if (wlen <= 1) return nullptr;
    std::wstring w(static_cast<std::size_t>(wlen - 1), L'\0');
    ::MultiByteToWideChar(CP_UTF8, 0, utf8, -1, w.data(), wlen - 1);
    HSTRING h = nullptr;
    ::WindowsCreateString(w.c_str(), static_cast<UINT32>(w.size()), &h);
    return h;
}

} // namespace

bool smtcInitialize(std::intptr_t nativeWindowHandle) noexcept {
    if (gSmtc) return true;
    if (nativeWindowHandle == 0) return false;
    const HRESULT hrInit = ::RoInitialize(RO_INIT_MULTITHREADED);
    if (SUCCEEDED(hrInit)) gRoInit = true;

    const wchar_t* className = L"Windows.Media.SystemMediaTransportControls";
    HSTRING hClass = nullptr;
    if (FAILED(::WindowsCreateString(className, static_cast<UINT32>(wcslen(className)), &hClass))) {
        return false;
    }

    ISystemMediaTransportControlsInterop* interop = nullptr;
    HRESULT hr = ::RoGetActivationFactory(hClass, IID_PPV_ARGS(&interop));
    ::WindowsDeleteString(hClass);
    if (FAILED(hr) || !interop) return false;

    ISystemMediaTransportControls* smtc = nullptr;
    hr = interop->GetForWindow(
        reinterpret_cast<HWND>(nativeWindowHandle),
        IID_PPV_ARGS(&smtc)
    );
    interop->Release();
    if (FAILED(hr) || !smtc) return false;

    smtc->put_IsEnabled(TRUE);
    smtc->put_IsPlayEnabled(TRUE);
    smtc->put_IsPauseEnabled(TRUE);
    smtc->put_IsStopEnabled(TRUE);
    smtc->put_IsNextEnabled(TRUE);
    smtc->put_IsPreviousEnabled(TRUE);
    smtc->put_PlaybackStatus(ABI::Windows::Media::MediaPlaybackStatus_Stopped);

    auto* handler = new SmtcButtonHandler();
    smtc->add_ButtonPressed(handler, &gButtonToken);
    handler->Release();

    gSmtc = smtc;
    return true;
}

void smtcUpdateMetadata(const char* titleUtf8, const char* artistUtf8, const char* albumUtf8) noexcept {
    if (!gSmtc) return;
    ISystemMediaTransportControlsDisplayUpdater* updater = nullptr;
    if (FAILED(gSmtc->get_DisplayUpdater(&updater)) || !updater) return;
    updater->put_Type(ABI::Windows::Media::MediaPlaybackType_Music);
    IMusicDisplayProperties* music = nullptr;
    if (SUCCEEDED(updater->get_MusicProperties(&music)) && music) {
        if (HSTRING h = makeHString(titleUtf8)) { music->put_Title(h); ::WindowsDeleteString(h); }
        if (HSTRING h = makeHString(artistUtf8)) { music->put_Artist(h); ::WindowsDeleteString(h); }
        if (HSTRING h = makeHString(albumUtf8)) { music->put_AlbumArtist(h); ::WindowsDeleteString(h); }
        music->Release();
    }
    updater->Update();
    updater->Release();
}

void smtcUpdatePlaybackStatus(int status) noexcept {
    if (!gSmtc) return;
    MediaPlaybackStatus s = ABI::Windows::Media::MediaPlaybackStatus_Stopped;
    if (status == 1) s = ABI::Windows::Media::MediaPlaybackStatus_Playing;
    else if (status == 2) s = ABI::Windows::Media::MediaPlaybackStatus_Paused;
    gSmtc->put_PlaybackStatus(s);
}

int smtcPollCommand() noexcept {
    const auto tail = gCmdTail.load(std::memory_order_relaxed);
    if (tail == gCmdHead.load(std::memory_order_acquire)) return 0;
    const int cmd = gCmdRing[tail].load(std::memory_order_relaxed);
    gCmdTail.store((tail + 1U) % kQueueCap, std::memory_order_release);
    return cmd;
}

void smtcShutdown() noexcept {
    if (gSmtc) {
        gSmtc->remove_ButtonPressed(gButtonToken);
        gSmtc->put_IsEnabled(FALSE);
        gSmtc->Release();
        gSmtc = nullptr;
    }
    if (gRoInit) {
        ::RoUninitialize();
        gRoInit = false;
    }
}

bool desktopPrefersReducedMotion() noexcept {
    BOOL clientAreaAnimation = TRUE;
    if (::SystemParametersInfoW(SPI_GETCLIENTAREAANIMATION, 0, &clientAreaAnimation, 0)) {
        return clientAreaAnimation == FALSE;
    }
    return false;
}

} // namespace player2::desktop

#else
namespace player2::desktop {
bool smtcInitialize(std::intptr_t) noexcept { return false; }
void smtcUpdateMetadata(const char*, const char*, const char*) noexcept {}
void smtcUpdatePlaybackStatus(int) noexcept {}
int smtcPollCommand() noexcept { return 0; }
void smtcShutdown() noexcept {}
bool desktopPrefersReducedMotion() noexcept { return false; }
} // namespace player2::desktop
#endif
