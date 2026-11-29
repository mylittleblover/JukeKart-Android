package com.mylittleblover.mkwplayer.library

import android.content.Context

internal fun TrackMarkerStore.Companion.fromContext(context: Context): TrackMarkerStore =
    inFilesDir(context.applicationContext.filesDir)
