package com.mylittleblover.mkwplayer.ui.home

import android.content.Context

internal fun ExtraMusicCatalog.load(context: Context): ExtraMusicCatalog.Catalog =
    loadCached {
        context.assets.open("extra_music_catalog.json").bufferedReader().use { it.readText() }
    }
