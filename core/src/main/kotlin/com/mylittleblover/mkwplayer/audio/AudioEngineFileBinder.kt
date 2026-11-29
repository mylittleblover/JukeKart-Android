package com.mylittleblover.mkwplayer.audio

import java.io.File

/**
 * Platform-specific bridge for binding an on-disk audio file to a native [AudioEngine] handle.
 *
 * - Android uses `ParcelFileDescriptor` + POSIX `fd` (`NativeAudioLibrary.bindSourceInput` / `loadLinearInput`).
 * - Desktop uses direct UTF-8 file paths (`DesktopNativeBridge.bindSourcePath` / `loadLinearPath`).
 */
interface AudioEngineFileBinder {
    fun bindBwavFile(
        handle: Long,
        assetIndex: Int,
        file: File,
        assetId: String,
        streamed: Boolean,
        expectedSha256: ByteArray?,
    ): Int

    fun loadLinearFile(
        handle: Long,
        file: File,
        assetId: String,
        loop: Boolean,
        streamed: Boolean,
        expectedSha256: ByteArray?,
    ): Int
}
