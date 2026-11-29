package com.mylittleblover.mkwplayer.interactive

import android.content.Context

internal fun CourseMedleyCatalog.load(context: Context): CourseMedleyCatalog.Catalog =
    context.assets.open("course_medley_catalog.json").bufferedReader().use { parse(it.readText()) }

internal fun ExtraMedleyCatalog.load(context: Context): ExtraMedleyCatalog.Catalog = runCatching {
    context.assets.open("extra_medley_catalog.json").bufferedReader().use { parse(it.readText()) }
}.getOrElse { ExtraMedleyCatalog.Catalog() }
