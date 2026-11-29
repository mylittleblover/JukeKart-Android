#include "NativeFileSourceInput.hpp"
#include <cerrno>
#include <cstdint>
#include <limits>
#include <memory>
#include <string>

#if defined(_WIN32)
#ifndef NOMINMAX
#define NOMINMAX
#endif
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#else
#include <fcntl.h>
#include <sys/stat.h>
#include <unistd.h>
#endif

namespace player2::platform {

FileSourceInputResult openFileSourceInputPath(const char* utf8Path) noexcept;

#if defined(_WIN32)
namespace {
using audio::SourceStatus;

struct WinFileRevision {
    DWORD volumeSerial{};
    DWORD indexHigh{};
    DWORD indexLow{};
    std::uint64_t fileSize{};
    FILETIME lastWriteTime{};
};

bool queryRevision(HANDLE h, WinFileRevision& rev) noexcept {
    BY_HANDLE_FILE_INFORMATION info{};
    if (!::GetFileInformationByHandle(h, &info)) return false;
    if ((info.dwFileAttributes & FILE_ATTRIBUTE_DIRECTORY) != 0) return false;
    rev.volumeSerial = info.dwVolumeSerialNumber;
    rev.indexHigh = info.nFileIndexHigh;
    rev.indexLow = info.nFileIndexLow;
    rev.fileSize = (static_cast<std::uint64_t>(info.nFileSizeHigh) << 32) |
                   static_cast<std::uint64_t>(info.nFileSizeLow);
    rev.lastWriteTime = info.ftLastWriteTime;
    return true;
}

bool sameRevision(const WinFileRevision& a, const WinFileRevision& b) noexcept {
    return a.volumeSerial == b.volumeSerial &&
           a.indexHigh == b.indexHigh &&
           a.indexLow == b.indexLow &&
           a.fileSize == b.fileSize &&
           a.lastWriteTime.dwLowDateTime == b.lastWriteTime.dwLowDateTime &&
           a.lastWriteTime.dwHighDateTime == b.lastWriteTime.dwHighDateTime;
}

class WinFileSourceInput final : public audio::EncodedSourceInput {
    HANDLE handle_;
    WinFileRevision revision_;

public:
    WinFileSourceInput(HANDLE handle, const WinFileRevision& rev) noexcept
        : handle_(handle), revision_(rev) {}

    ~WinFileSourceInput() override {
        if (handle_ != INVALID_HANDLE_VALUE) ::CloseHandle(handle_);
    }

    std::uint64_t byteLength() const noexcept override { return revision_.fileSize; }

    audio::SourceReadResult read(
        audio::SourceByteOffset offset,
        std::uint8_t* destination,
        std::size_t count
    ) noexcept override {
        if ((!destination && count) || count > 65536 || offset.value > byteLength() ||
            count > byteLength() - offset.value) {
            return {SourceStatus::InvalidRequest, 0};
        }
        std::size_t done = 0;
        while (done < count) {
            OVERLAPPED ov{};
            const std::uint64_t pos = offset.value + done;
            ov.Offset = static_cast<DWORD>(pos & 0xFFFFFFFFULL);
            ov.OffsetHigh = static_cast<DWORD>((pos >> 32) & 0xFFFFFFFFULL);
            DWORD bytesRead = 0;
            const DWORD toRead = static_cast<DWORD>(count - done);
            if (!::ReadFile(handle_, destination + done, toRead, &bytesRead, &ov) || bytesRead == 0) {
                WinFileRevision current{};
                if (queryRevision(handle_, current) && !sameRevision(revision_, current)) {
                    return {SourceStatus::InputChanged, 0};
                }
                return {SourceStatus::InputUnavailable, 0};
            }
            done += static_cast<std::size_t>(bytesRead);
        }
        WinFileRevision current{};
        if (!queryRevision(handle_, current)) return {SourceStatus::InputUnavailable, 0};
        if (!sameRevision(revision_, current)) return {SourceStatus::InputChanged, 0};
        return {SourceStatus::Ok, done};
    }
};
} // namespace

FileSourceInputResult openFileSourceInput(int) noexcept {
    return {audio::SourceStatus::InputUnavailable, {}};
}

FileSourceInputResult openFileSourceInputPath(const char* utf8Path) noexcept {
    if (!utf8Path || !*utf8Path) return {};
    try {
        const int wideLen = ::MultiByteToWideChar(CP_UTF8, 0, utf8Path, -1, nullptr, 0);
        if (wideLen <= 0) return {};
        std::wstring wide(static_cast<std::size_t>(wideLen), L'\0');
        ::MultiByteToWideChar(CP_UTF8, 0, utf8Path, -1, wide.data(), wideLen);
        HANDLE h = ::CreateFileW(
            wide.c_str(),
            GENERIC_READ,
            FILE_SHARE_READ | FILE_SHARE_WRITE | FILE_SHARE_DELETE,
            nullptr,
            OPEN_EXISTING,
            FILE_ATTRIBUTE_NORMAL | FILE_FLAG_RANDOM_ACCESS,
            nullptr
        );
        if (h == INVALID_HANDLE_VALUE) return {};
        WinFileRevision rev{};
        if (!queryRevision(h, rev)) {
            ::CloseHandle(h);
            return {};
        }
        return {audio::SourceStatus::Ok, std::make_unique<WinFileSourceInput>(h, rev)};
    } catch (...) {
        return {audio::SourceStatus::ResourceLimit, {}};
    }
}

#else

namespace {
using audio::SourceStatus;

bool sameRevision(const struct stat& a, const struct stat& b) noexcept {
#if defined(__APPLE__)
    return a.st_dev == b.st_dev && a.st_ino == b.st_ino && a.st_size == b.st_size &&
           a.st_mtimespec.tv_sec == b.st_mtimespec.tv_sec &&
           a.st_mtimespec.tv_nsec == b.st_mtimespec.tv_nsec;
#else
    return a.st_dev == b.st_dev && a.st_ino == b.st_ino && a.st_size == b.st_size &&
           a.st_mtim.tv_sec == b.st_mtim.tv_sec && a.st_mtim.tv_nsec == b.st_mtim.tv_nsec;
#endif
}

class PosixFileSourceInput final : public audio::EncodedSourceInput {
    int descriptor_;
    struct stat revision_;

public:
    PosixFileSourceInput(int descriptor, const struct stat& revision)
        : descriptor_(descriptor), revision_(revision) {}
    ~PosixFileSourceInput() override { ::close(descriptor_); }

    std::uint64_t byteLength() const noexcept override {
        return static_cast<std::uint64_t>(revision_.st_size);
    }

    audio::SourceReadResult read(
        audio::SourceByteOffset offset,
        std::uint8_t* destination,
        std::size_t count
    ) noexcept override {
        if ((!destination && count) || count > 65536 || offset.value > byteLength() ||
            count > byteLength() - offset.value) {
            return {SourceStatus::InvalidRequest, 0};
        }
        std::size_t done = 0;
        unsigned interrupts = 0;
        while (done < count) {
            const auto received = ::pread(descriptor_, destination + done, count - done, static_cast<off_t>(offset.value + done));
            if (received < 0 && errno == EINTR && ++interrupts <= 16) continue;
            if (received <= 0) {
                struct stat current{};
                if (::fstat(descriptor_, &current) == 0 && !sameRevision(revision_, current))
                    return {SourceStatus::InputChanged, 0};
                return {SourceStatus::InputUnavailable, 0};
            }
            done += static_cast<std::size_t>(received);
        }
        struct stat current{};
        if (::fstat(descriptor_, &current) != 0) return {SourceStatus::InputUnavailable, 0};
        if (!sameRevision(revision_, current)) return {SourceStatus::InputChanged, 0};
        return {SourceStatus::Ok, done};
    }
};

FileSourceInputResult wrapOwnedFd(int descriptor) noexcept {
    if (descriptor < 0) return {};
    struct stat revision{};
    if (::fstat(descriptor, &revision) != 0 || !S_ISREG(revision.st_mode) || revision.st_size < 0) {
        ::close(descriptor);
        return {};
    }
    try {
        return {SourceStatus::Ok, std::make_unique<PosixFileSourceInput>(descriptor, revision)};
    } catch (...) {
        ::close(descriptor);
        return {SourceStatus::ResourceLimit, {}};
    }
}
} // namespace

FileSourceInputResult openFileSourceInput(int borrowedDescriptor) noexcept {
    if (borrowedDescriptor < 0) return {};
    return wrapOwnedFd(::fcntl(borrowedDescriptor, F_DUPFD_CLOEXEC, 0));
}

FileSourceInputResult openFileSourceInputPath(const char* utf8Path) noexcept {
    if (!utf8Path || !*utf8Path) return {};
    return wrapOwnedFd(::open(utf8Path, O_RDONLY | O_CLOEXEC));
}
#endif

} // namespace player2::platform
