package com.mylittleblover.mkwplayer.desktop.art

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image as SkiaImage
import org.w3c.dom.Element
import java.io.File
import java.util.LinkedHashMap
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Desktop artwork & VectorDrawable loader powered by Skiko (`org.jetbrains.skia.Image`).
 *
 * Reads real `.webp` / `.png` / `.jpg` artwork straight out of an installed `.mkwpack` directory
 * (`<packDir>/artwork/<file>`), and parses all 80 Android VectorDrawable XML icons (`stage_*.xml`,
 * `cup_*.xml`, `media_*.xml`, `mode_*.xml`) synced into `mkw-res/drawable/`.
 */
object DesktopArtworkCache {

    data class LoadedImage(
        val bitmap: ImageBitmap,
        val width: Int,
        val height: Int,
    ) {
        val aspectRatio: Float get() = if (height > 0) width.toFloat() / height.toFloat() else 1f
    }

    private const val MAX_CACHE_BYTES = 128L * 1024L * 1024L

    private var currentBytes: Long = 0L
    private val missingFiles = HashSet<String>()
    private val imageCache = object : LinkedHashMap<String, Pair<LoadedImage, Long>>(96, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<LoadedImage, Long>>?): Boolean {
            if (currentBytes > MAX_CACHE_BYTES && eldest != null) {
                currentBytes = (currentBytes - eldest.value.second).coerceAtLeast(0L)
                return true
            }
            return false
        }
    }

    private val vectorCache = HashMap<String, ImageVector>()

    /** Exact mapping from Android `StageArt.kt` anchor codes to bundled `stage_*.xml` drawables. */
    private val stageDrawableByCode: Map<String, String> = mapOf(
        "AirshipFortress_00" to "stage_airshipfortress_00",
        "BigTree_00" to "stage_bigtree_00",
        "Cave_00" to "stage_cave_00",
        "Central_00" to "stage_central_00",
        "ChocoMountain_00" to "stage_chocomountain_00",
        "Cinema_00" to "stage_cinema_00",
        "Coaster" to "stage_coaster",
        "DesertHills_00" to "stage_deserthills_00",
        "DinoBones_00" to "stage_dinobones_00",
        "DinoDinoJungle_00" to "stage_dinodinojungle_00",
        "DKJungleParkway_00" to "stage_dkjungleparkway_00",
        "DKPass_00" to "stage_dkpass_00",
        "DonkeyKong" to "stage_donkeykong",
        "FirstCircuit" to "stage_firstcircuit",
        "IceBuildings_00" to "stage_icebuildings_00",
        "KoopaTroopaBeach_00" to "stage_koopatroopabeach_00",
        "LagoonCity_00" to "stage_lagooncity_00",
        "Lava_00" to "stage_lava_00",
        "MooMooFarm_00" to "stage_moomoofarm_00",
        "PeachBeach_00" to "stage_peachbeach_00",
        "RaftingRiver_00" to "stage_raftingriver_00",
        "Rainbow_00" to "stage_rainbow_00",
        "SFCMarioCircuit_00" to "stage_sfcmariocircuit_00",
        "ShyGuyBazaar_00" to "stage_shyguybazaar_00",
        "SnowMountain_00" to "stage_snowmountain_00",
        "StormClouds_00" to "stage_stormclouds_00",
        "ToadFactory_00" to "stage_toadfactory_00",
        "WarioShipyard_00" to "stage_warioshipyard_00",
        "WarioStadium" to "stage_wariostadium",
        "WestCity" to "stage_westcity",
    )

    fun stageVectorName(courseCode: String?): String? {
        val code = courseCode?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        stageDrawableByCode[code]?.let { return it }
        val noSuffix = code.removeSuffix("_00")
        stageDrawableByCode[noSuffix]?.let { return it }
        stageDrawableByCode["${noSuffix}_00"]?.let { return it }
        return stageDrawableByCode.entries.firstOrNull {
            it.key.removeSuffix("_00").equals(noSuffix, ignoreCase = true)
        }?.value
    }

    private val rallyCodeById: Map<String, String> = mapOf(
        "golden_rally" to "sv_00",
        "ice_rally" to "sv_01",
        "moon_rally" to "sv_02",
        "spiny_rally" to "sv_03",
        "cherry_rally" to "sv_04",
        "acorn_rally" to "sv_05",
        "cloud_rally" to "sv_06",
        "heart_rally" to "sv_07",
        "drill_rally" to "sv_08",
        "boomerang_rally" to "sv_09",
        "propeller_rally" to "sv_10",
        "turnip_rally" to "sv_11",
        "feather_rally" to "sv_12",
        "lucky_cat_rally" to "sv_13",
    )

    fun cupVectorName(cupId: String): String {
        val clean = cupId.trim().lowercase().removePrefix("cup_").removeSuffix("_cup")
        return "cup_$clean"
    }

    fun rallyVectorName(rallyId: String): String? =
        rallyCodeById[rallyId.trim().lowercase()]

    fun routeVectorName(routeId: String): String =
        rallyVectorName(routeId) ?: cupVectorName(routeId)

    fun evictAll() {
        synchronized(imageCache) {
            imageCache.clear()
            missingFiles.clear()
            currentBytes = 0L
        }
    }

    /**
     * Returns a cached bitmap ONLY when it is the highest-priority existing candidate:
     * if any earlier candidate has not yet been verified missing on disk, returns `null`
     * so [loadSync] will check disk in strict priority order instead of falling through
     * to a lower-priority cached fallback (e.g. `stage_*.png` cached before `cover_*.webp`).
     */
    fun getCached(packDir: File?, candidates: List<String>): LoadedImage? {
        if (packDir == null || candidates.isEmpty()) return null
        synchronized(imageCache) {
            for (name in candidates) {
                val key = "${packDir.absolutePath}\u0000$name"
                imageCache[key]?.first?.let { return it }
                if (key !in missingFiles) return null
            }
        }
        return null
    }

    fun loadSync(packDir: File?, candidates: List<String>): LoadedImage? {
        if (packDir == null || candidates.isEmpty()) return null
        getCached(packDir, candidates)?.let { return it }

        val artDir = File(packDir, "artwork")
        if (!artDir.isDirectory) return null

        for (name in candidates) {
            val key = "${packDir.absolutePath}\u0000$name"
            var cachedHit: LoadedImage? = null
            var knownMissing = false
            synchronized(imageCache) {
                cachedHit = imageCache[key]?.first
                knownMissing = key in missingFiles
            }
            if (cachedHit != null) return cachedHit
            if (knownMissing) continue
            val file = File(artDir, name)
            if (!file.isFile) {
                synchronized(imageCache) { missingFiles.add(key) }
                continue
            }
            val decoded = runCatching {
                val bytes = file.readBytes()
                val skia = SkiaImage.makeFromEncoded(bytes)
                val bmp = skia.toComposeImageBitmap()
                val loaded = LoadedImage(bmp, bmp.width, bmp.height)
                val byteSize = (bmp.width.toLong() * bmp.height.toLong() * 4L).coerceAtLeast(1024L)
                synchronized(imageCache) {
                    missingFiles.remove(key)
                    imageCache[key] = loaded to byteSize
                    currentBytes += byteSize
                }
                loaded
            }.getOrNull()
            if (decoded != null) return decoded
            synchronized(imageCache) { missingFiles.add(key) }
        }
        return null
    }

    fun loadResourceImage(resourcePath: String): LoadedImage? {
        val cacheKey = "res\u0000$resourcePath"
        synchronized(imageCache) {
            imageCache[cacheKey]?.first?.let { return it }
        }
        val stream = DesktopArtworkCache::class.java.classLoader.getResourceAsStream(resourcePath) ?: return null
        return runCatching {
            val bytes = stream.use { it.readBytes() }
            val skia = SkiaImage.makeFromEncoded(bytes)
            val bmp = skia.toComposeImageBitmap()
            val loaded = LoadedImage(bmp, bmp.width, bmp.height)
            val byteSize = (bmp.width.toLong() * bmp.height.toLong() * 4L).coerceAtLeast(1024L)
            synchronized(imageCache) {
                imageCache[cacheKey] = loaded to byteSize
                currentBytes += byteSize
            }
            loaded
        }.getOrNull()
    }

    /** Candidate filenames for a course cover photo inside `<packDir>/artwork/` (never transparent stage cutouts). */
    fun courseCoverCandidates(courseCode: String?): List<String> {
        if (courseCode.isNullOrBlank()) return listOf("album.webp", "album.png")
        val clean = courseCode.trim().removeSuffix("_00").lowercase()
        val raw = courseCode.trim().lowercase()
        return listOf(
            "cover_$clean.webp",
            "cover_$clean.png",
            "cover_$raw.webp",
            "cover_$raw.png",
            "album.webp",
            "album.png",
        ).distinct()
    }

    /** Candidate filenames for a course diorama pin icon on the World Map. */
    fun mapStagePinCandidates(anchorCode: String): List<String> {
        val raw = anchorCode.trim().lowercase()
        val clean = raw.removeSuffix("_00")
        return listOf(
            "stage_$raw.png",
            "stage_$raw.webp",
            "stage_${clean}_00.png",
            "stage_${clean}_00.webp",
            "stage_$clean.png",
            "stage_$clean.webp",
            "map_stage_$clean.png",
        ).distinct()
    }

    fun cupIconCandidates(cupId: String): List<String> {
        val clean = cupId.trim().lowercase().removePrefix("cup_").removeSuffix("_cup")
        return listOf(
            "cup_$clean.png",
            "cup_$clean.webp",
        )
    }

    fun rallyIconCandidates(rallyId: String): List<String> {
        val code = rallyVectorName(rallyId) ?: return emptyList()
        return listOf("$code.png", "$code.webp")
    }

    fun routeEmblemCandidates(routeId: String): List<String> =
        if (rallyVectorName(routeId) != null) rallyIconCandidates(routeId) else cupIconCandidates(routeId)

    fun mediaIconCandidates(name: String): List<String> = listOf(
        "$name.png",
        "$name.webp",
    )

    fun worldMapCandidates(): List<String> = listOf(
        "map_world.webp",
        "map_world.png",
        "world_map.webp",
        "world_map.png",
        "map.webp",
        "map.png",
        "banner.webp",
    )

    /** Loads an Android VectorDrawable XML from `mkw-res/drawable/<name>.xml` into Compose [ImageVector]. */
    fun loadVectorDrawable(drawableName: String): ImageVector? {
        synchronized(vectorCache) {
            vectorCache[drawableName]?.let { return it }
        }
        val stream = DesktopArtworkCache::class.java.classLoader
            .getResourceAsStream("mkw-res/drawable/$drawableName.xml") ?: return null

        return runCatching {
            val doc = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                isIgnoringComments = true
            }.newDocumentBuilder().parse(stream)

            val root = doc.documentElement ?: return@runCatching null
            if (root.tagName != "vector") return@runCatching null

            val vw = root.getAttribute("android:viewportWidth").toFloatOrNull() ?: 24f
            val vh = root.getAttribute("android:viewportHeight").toFloatOrNull() ?: 24f
            val wDp = root.getAttribute("android:width").replace("dp", "").toFloatOrNull() ?: vw
            val hDp = root.getAttribute("android:height").replace("dp", "").toFloatOrNull() ?: vh

            val builder = ImageVector.Builder(
                name = drawableName,
                defaultWidth = wDp.dp,
                defaultHeight = hDp.dp,
                viewportWidth = vw,
                viewportHeight = vh,
            )

            val paths = root.getElementsByTagName("path")
            for (i in 0 until paths.length) {
                val el = paths.item(i) as? Element ?: continue
                val data = el.getAttribute("android:pathData")
                if (data.isNullOrBlank()) continue
                val fill = parseAndroidColor(el.getAttribute("android:fillColor"))
                val stroke = parseAndroidColor(el.getAttribute("android:strokeColor"))
                val strokeWidth = el.getAttribute("android:strokeWidth").toFloatOrNull() ?: 0f
                val fillAlpha = el.getAttribute("android:fillAlpha").toFloatOrNull() ?: 1f
                val strokeAlpha = el.getAttribute("android:strokeAlpha").toFloatOrNull() ?: 1f
                builder.addPath(
                    pathData = addPathNodes(data),
                    fill = fill?.let { SolidColor(it) },
                    fillAlpha = fillAlpha,
                    stroke = stroke?.let { SolidColor(it) },
                    strokeAlpha = strokeAlpha,
                    strokeLineWidth = strokeWidth,
                )
            }
            val vector = builder.build()
            synchronized(vectorCache) {
                vectorCache[drawableName] = vector
            }
            vector
        }.getOrNull()
    }

    /** Loads bundled third-party open-source license notice texts from `licenses/` assets. */
    fun loadBundledLicenses(): List<Pair<String, String>> {
        val cl = DesktopArtworkCache::class.java.classLoader
        val known = listOf(
            "Game_Music_Emu (LGPL-2.1)" to "licenses/gme-lgpl-2.1.txt",
            "libopenmpt (BSD-3-Clause)" to "licenses/libopenmpt-bsd-3.txt",
            "Opus (BSD-3-Clause)" to "licenses/opus-bsd.txt",
            "FFmpeg (LGPL-2.1) & Desktop Third-Party Notices" to "licenses/NOTICE-THIRD-PARTY.txt",
        )
        return known.mapNotNull { (title, path) ->
            val text = runCatching {
                cl.getResourceAsStream(path)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            if (!text.isNullOrBlank()) title to text else null
        }
    }

    private fun parseAndroidColor(raw: String?): Color? {
        if (raw.isNullOrBlank() || !raw.startsWith("#")) return null
        val hex = raw.removePrefix("#")
        return runCatching {
            when (hex.length) {
                6 -> Color(0xFF000000L or hex.toLong(16))
                8 -> Color(hex.toLong(16))
                else -> null
            }
        }.getOrNull()
    }
}

@Composable
fun rememberPackArtwork(
    packDir: File?,
    candidates: List<String>,
): DesktopArtworkCache.LoadedImage? {
    val cached = remember(packDir?.absolutePath, candidates) {
        DesktopArtworkCache.getCached(packDir, candidates)
    }
    var loaded by remember(packDir?.absolutePath, candidates) { mutableStateOf(cached) }
    LaunchedEffect(packDir?.absolutePath, candidates) {
        if (loaded == null && packDir != null && candidates.isNotEmpty()) {
            loaded = withContext(Dispatchers.IO) {
                DesktopArtworkCache.loadSync(packDir, candidates)
            }
        }
    }
    return loaded
}

@Composable
fun rememberVectorDrawable(drawableName: String?): ImageVector? =
    remember(drawableName) { drawableName?.let { DesktopArtworkCache.loadVectorDrawable(it) } }

/**
 * Desktop 1:1 counterpart of Android's `ResourceArtwork`:
 * 1. Checks `<packDir>/artwork/<candidate>` PNG/WebP FIRST (transparent game emblems/dioramas!).
 * 2. Falls back to the bundled original XML vector drawable (`mkw-res/drawable/<vectorName>.xml`)
 *    ONLY when no pack artwork file exists.
 * 3. Falls back to [fallbackIcon] if neither exists.
 */
@Composable
fun PackOrVectorArtwork(
    packDir: File?,
    packCandidates: List<String>,
    vectorName: String?,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    fallbackIcon: ImageVector? = null,
    fallbackTint: Color = Color.Unspecified,
) {
    val packImg = rememberPackArtwork(packDir, packCandidates)
    val vec = if (packImg == null) rememberVectorDrawable(vectorName) else null
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when {
            packImg != null -> Image(
                bitmap = packImg.bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                filterQuality = FilterQuality.High,
                modifier = Modifier.fillMaxSize(),
            )
            vec != null -> Icon(
                imageVector = vec,
                contentDescription = contentDescription,
                tint = Color.Unspecified,
                modifier = Modifier.fillMaxSize(),
            )
            fallbackIcon != null -> Icon(
                imageVector = fallbackIcon,
                contentDescription = contentDescription,
                tint = fallbackTint,
                modifier = Modifier.fillMaxSize(0.62f),
            )
        }
    }
}
