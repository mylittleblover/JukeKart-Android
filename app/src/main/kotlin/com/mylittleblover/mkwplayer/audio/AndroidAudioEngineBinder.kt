package com.mylittleblover.mkwplayer.audio

import android.os.ParcelFileDescriptor
import com.mylittleblover.player2.platform.audio.NativeAudioLibrary
import java.io.File

/** Android `ParcelFileDescriptor` implementation of [AudioEngineFileBinder]. */
class AndroidAudioEngineBinder : AudioEngineFileBinder {
    override fun bindBwavFile(
        handle: Long,
        assetIndex: Int,
        file: File,
        assetId: String,
        streamed: Boolean,
        expectedSha256: ByteArray?,
    ): Int = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
        NativeAudioLibrary.bindSourceInput(
            handle,
            assetIndex,
            AudioEngine.PROVIDER_BWAV,
            pfd.fileDescriptor,
            if (streamed) AudioEngine.PREPARATION_STREAMED else AudioEngine.PREPARATION_PREPARED,
            assetId,
            null,
            null,
            null,
            expectedSha256,
        )
    }

    override fun loadLinearFile(
        handle: Long,
        file: File,
        assetId: String,
        loop: Boolean,
        streamed: Boolean,
        expectedSha256: ByteArray?,
    ): Int = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
        NativeAudioLibrary.loadLinearInput(
            handle,
            AudioEngine.PROVIDER_BWAV,
            pfd.fileDescriptor,
            loop,
            if (streamed) AudioEngine.PREPARATION_STREAMED else AudioEngine.PREPARATION_PREPARED,
            assetId,
            null,
            null,
            null,
            expectedSha256,
        )
    }
}
