package com.mylittleblover.mkwplayer.desktop.art

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.mylittleblover.mkwplayer.library.MapAnchors
import com.mylittleblover.mkwplayer.library.StageConnections
import org.jetbrains.skia.Image as SkiaImage
import java.awt.BasicStroke
import java.awt.Color as AwtColor
import java.awt.LinearGradientPaint
import java.awt.RadialGradientPaint
import java.awt.RenderingHints
import java.awt.geom.Path2D
import java.awt.image.BufferedImage
import java.io.File
import java.util.LinkedHashMap
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Exact Desktop 1:1 port of Android `MapArtworkCache` + `OfficialMapScreen` smooth EDT outline:
 * - Feathered `world_map.*` edges melting smoothly into the ocean radial gradient
 * - Packed Nintendo `MapLine_00` road shader sprite conversion (Gold official / Cyan reachable / Rose draft)
 * - `VoteLine_00` chevron arrow luma conversion
 * - Official `map_light_gp00..gp07` & `map_light_sv00..sv13` spotlight cutout mask conversion (`2400/2857` crop)
 * - 2D Euclidean Distance Transform (`edt1d` + 2-pass Gaussian smooth) silhouette white outline for active diorama pins!
 */
object DesktopMapArtwork {

    data class RouteSprites(
        val officialRoad: ImageBitmap,
        val neighbourRoad: ImageBitmap,
        val draftRoad: ImageBitmap,
        val arrowSharp: ImageBitmap,
        val arrowGlow: ImageBitmap,
    )

    data class SmoothIconOutline(
        val bitmap: ImageBitmap,
        val padFracX: Float,
        val padFracY: Float,
    )

    private const val ATLAS_WIDTH = 1428
    private const val ATLAS_HEIGHT = 1200
    private const val EDT_INF = 1_000_000f
    private const val OUTLINE_WORK_MAX_EDGE = 256
    private const val OUTLINE_STROKE_RATIO = 0.044f
    private const val OUTLINE_AA_FEATHER_PX = 2.0f

    private val routeMaskNames: Map<String, String> = mapOf(
        "mushroom_cup" to "map_light_gp00",
        "flower_cup" to "map_light_gp01",
        "star_cup" to "map_light_gp02",
        "shell_cup" to "map_light_gp03",
        "banana_cup" to "map_light_gp04",
        "leaf_cup" to "map_light_gp05",
        "lightning_cup" to "map_light_gp06",
        "special_cup" to "map_light_gp07",
        "golden_rally" to "map_light_sv00",
        "ice_rally" to "map_light_sv01",
        "moon_rally" to "map_light_sv02",
        "spiny_rally" to "map_light_sv03",
        "cherry_rally" to "map_light_sv04",
        "acorn_rally" to "map_light_sv05",
        "cloud_rally" to "map_light_sv06",
        "heart_rally" to "map_light_sv07",
        "drill_rally" to "map_light_sv08",
        "boomerang_rally" to "map_light_sv09",
        "propeller_rally" to "map_light_sv10",
        "turnip_rally" to "map_light_sv11",
        "feather_rally" to "map_light_sv12",
        "lucky_cat_rally" to "map_light_sv13",
    )

    private val rallyEmblemNames: Map<String, String> = mapOf(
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

    private val worldMapCache = HashMap<String, ImageBitmap>()
    private val spriteCache = HashMap<String, RouteSprites?>()
    private val maskCache = HashMap<String, ImageBitmap?>()
    private val outlineCache = object : LinkedHashMap<String, SmoothIconOutline>(48, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, SmoothIconOutline>?): Boolean = size > 48
    }

    fun routeEmblemCandidates(routeId: String): List<String> {
        val rallyBase = rallyEmblemNames[routeId]
        if (rallyBase != null) return listOf("$rallyBase.png", "$rallyBase.webp")
        val cupBase = "cup_${routeId.removeSuffix("_cup")}"
        return listOf("$cupBase.png", "$cupBase.webp")
    }

    fun routeEmblemVectorName(routeId: String): String? =
        rallyEmblemNames[routeId] ?: if (routeId.endsWith("_cup")) "cup_${routeId.removeSuffix("_cup")}" else null

    fun loadWorldMap(
        packDir: File?,
        anchors: MapAnchors.Catalog?,
        connections: StageConnections.Catalog?,
    ): ImageBitmap {
        val cacheKey = packDir?.absolutePath ?: "<procedural>"
        synchronized(worldMapCache) {
            worldMapCache[cacheKey]?.let { return it }
        }
        val raw = decodePackImage(packDir, "world_map", listOf("webp", "png", "jpg", "jpeg"))
            ?: decodePackImage(packDir, "map_world", listOf("webp", "png", "jpg", "jpeg"))
        val feathered = if (raw != null) {
            featherWorldMapEdges(raw)
        } else {
            featherWorldMapEdges(renderProceduralAtlas(anchors, connections))
        }
        val composeBmp = feathered.toComposeImageBitmap()
        synchronized(worldMapCache) {
            worldMapCache[cacheKey] = composeBmp
        }
        return composeBmp
    }

    fun loadRouteSprites(packDir: File?): RouteSprites? {
        if (packDir == null) return null
        val key = packDir.absolutePath
        synchronized(spriteCache) {
            if (key in spriteCache) return spriteCache[key]
        }
        val exts = listOf("png", "webp")
        val wavy = decodePackImage(packDir, "map_route_road_wavy", exts)
        val straight = decodePackImage(packDir, "map_route_road_straight", exts)
        val arrow00 = decodePackImage(packDir, "map_route_arrow", exts)
        val arrow01 = decodePackImage(packDir, "map_route_arrow_glow", exts)
        val built = if (wavy != null && straight != null && arrow00 != null && arrow01 != null) {
            RouteSprites(
                officialRoad = shaderRoadToImageBitmap(wavy, 255, 214, 72),
                neighbourRoad = shaderRoadToImageBitmap(straight, 120, 224, 255),
                draftRoad = shaderRoadToImageBitmap(wavy, 255, 118, 178),
                arrowSharp = lumaMaskToArrowBitmap(arrow00, 225, 248, 255),
                arrowGlow = lumaMaskToArrowBitmap(arrow01, 255, 232, 128),
            )
        } else null
        synchronized(spriteCache) {
            spriteCache[key] = built
        }
        return built
    }

    fun loadHighlightMask(packDir: File?, routeId: String): ImageBitmap? {
        if (packDir == null) return null
        val baseName = routeMaskNames[routeId] ?: return null
        val key = "${packDir.absolutePath}\u0000$baseName"
        synchronized(maskCache) {
            if (key in maskCache) return maskCache[key]
        }
        val raw = decodePackImage(packDir, baseName, listOf("png", "webp"))
        val converted = raw?.let { convertHighlightMask(it) }
        synchronized(maskCache) {
            maskCache[key] = converted
        }
        return converted
    }

    fun getOrBuildSmoothOutline(code: String, bitmap: ImageBitmap): SmoothIconOutline? {
        val key = "$code@${bitmap.width}x${bitmap.height}#${System.identityHashCode(bitmap)}"
        synchronized(outlineCache) {
            outlineCache[key]?.let { return it }
        }
        val built = buildSmoothWhiteOutline(bitmap) ?: return null
        synchronized(outlineCache) {
            outlineCache[key] = built
        }
        return built
    }

    private fun decodePackImage(packDir: File?, baseName: String, exts: List<String>): BufferedImage? {
        if (packDir == null) return null
        val artDir = File(packDir, "artwork")
        if (!artDir.isDirectory) return null
        for (ext in exts) {
            val f = File(artDir, "$baseName.$ext")
            if (!f.isFile) continue
            val decoded = runCatching {
                val skia = SkiaImage.makeFromEncoded(f.readBytes())
                val composeBmp = skia.toComposeImageBitmap()
                val w = composeBmp.width
                val h = composeBmp.height
                val pixels = IntArray(w * h)
                composeBmp.readPixels(pixels)
                BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB).apply {
                    setRGB(0, 0, w, h, pixels, 0, w)
                }
            }.getOrNull()
            if (decoded != null) return decoded
        }
        return null
    }

    private fun shaderRoadToImageBitmap(src: BufferedImage, tintR: Int, tintG: Int, tintB: Int): ImageBitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getRGB(0, 0, w, h, pixels, 0, w)
        for (i in pixels.indices) {
            val px = pixels[i]
            val alphaMask = (px ushr 24) and 0xFF
            if (alphaMask == 0) {
                pixels[i] = 0
                continue
            }
            val r = (px ushr 16) and 0xFF
            val fill = ((r - 28f) / 185f).coerceIn(0f, 1f)
            val aNorm = alphaMask / 255f
            val fgA = aNorm * fill
            val caseA = aNorm * 0.78f
            val outAf = fgA + caseA * (1f - fgA)
            if (outAf <= 1e-4f) {
                pixels[i] = 0
                continue
            }
            val caseKeep = caseA * (1f - fgA)
            val outR = ((tintR * fgA + 10f * caseKeep) / outAf).roundToInt().coerceIn(0, 255)
            val outG = ((tintG * fgA + 14f * caseKeep) / outAf).roundToInt().coerceIn(0, 255)
            val outB = ((tintB * fgA + 24f * caseKeep) / outAf).roundToInt().coerceIn(0, 255)
            val outA = (outAf * 255f).roundToInt().coerceIn(0, 255)
            pixels[i] = (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
        }
        return BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB).apply {
            setRGB(0, 0, w, h, pixels, 0, w)
        }.toComposeImageBitmap()
    }

    private fun lumaMaskToArrowBitmap(src: BufferedImage, tintR: Int, tintG: Int, tintB: Int): ImageBitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getRGB(0, 0, w, h, pixels, 0, w)
        for (i in pixels.indices) {
            val px = pixels[i]
            val r = (px ushr 16) and 0xFF
            val g = (px ushr 8) and 0xFF
            val b = px and 0xFF
            val luma = max(r, max(g, b))
            pixels[i] = (luma shl 24) or (tintR shl 16) or (tintG shl 8) or tintB
        }
        return BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB).apply {
            setRGB(0, 0, w, h, pixels, 0, w)
        }.toComposeImageBitmap()
    }

    private fun convertHighlightMask(src: BufferedImage): ImageBitmap {
        val w = src.width
        val fullH = src.height
        val cropTop = ((fullH * (2857f - 2400f)) / (2f * 2857f)).roundToInt().coerceIn(0, fullH - 1)
        val cropH = ((fullH * 2400f) / 2857f).roundToInt().coerceIn(1, fullH - cropTop)
        val pixels = IntArray(w * cropH)
        src.getRGB(0, cropTop, w, cropH, pixels, 0, w)
        val edgePx = 6f
        for (y in 0 until cropH) {
            val edgeY = smoothEdge(y.toFloat(), cropH.toFloat(), edgePx)
            val rowOffset = y * w
            for (x in 0 until w) {
                val idx = rowOffset + x
                val luma = (pixels[idx] ushr 16) and 0xFF
                val cutout = (255 - luma) / 255f
                val edgeX = smoothEdge(x.toFloat(), w.toFloat(), edgePx)
                val outA = (cutout * edgeX * edgeY * 255f).roundToInt().coerceIn(0, 255)
                pixels[idx] = outA shl 24
            }
        }
        return BufferedImage(w, cropH, BufferedImage.TYPE_INT_ARGB).apply {
            setRGB(0, 0, w, cropH, pixels, 0, w)
        }.toComposeImageBitmap()
    }

    private fun featherWorldMapEdges(src: BufferedImage): BufferedImage {
        val w = src.width
        val h = src.height
        val out = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
        val row = IntArray(w)
        val featherPx = minOf(w, h) * 0.04f
        val rowEdge = FloatArray(w) { x -> smoothEdge(x.toFloat(), w.toFloat(), featherPx) }
        for (y in 0 until h) {
            val ey = smoothEdge(y.toFloat(), h.toFloat(), featherPx)
            src.getRGB(0, y, w, 1, row, 0, w)
            if (ey < 1f) {
                for (x in 0 until w) {
                    val origA = ((row[x] ushr 24) and 0xFF) / 255f
                    val a = (origA * rowEdge[x] * ey * 255f).roundToInt().coerceIn(0, 255)
                    row[x] = (a shl 24) or (row[x] and 0x00FFFFFF)
                }
            } else {
                val margin = featherPx.toInt().coerceAtMost(w / 2)
                for (x in 0 until margin) {
                    val origA = ((row[x] ushr 24) and 0xFF) / 255f
                    val a = (origA * rowEdge[x] * 255f).roundToInt().coerceIn(0, 255)
                    row[x] = (a shl 24) or (row[x] and 0x00FFFFFF)
                }
                val rightStart = w - margin
                for (x in rightStart until w) {
                    val origA = ((row[x] ushr 24) and 0xFF) / 255f
                    val a = (origA * rowEdge[x] * 255f).roundToInt().coerceIn(0, 255)
                    row[x] = (a shl 24) or (row[x] and 0x00FFFFFF)
                }
            }
            out.setRGB(0, y, w, 1, row, 0, w)
        }
        return out
    }

    private fun renderProceduralAtlas(
        anchors: MapAnchors.Catalog?,
        connections: StageConnections.Catalog?,
    ): BufferedImage {
        val w = ATLAS_WIDTH
        val h = ATLAS_HEIGHT
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

        g.paint = LinearGradientPaint(
            0f, 0f, w.toFloat(), h.toFloat(),
            floatArrayOf(0f, 0.55f, 1f),
            arrayOf(AwtColor(0x0A, 0x17, 0x2B), AwtColor(0x10, 0x28, 0x47), AwtColor(0x0D, 0x20, 0x3B)),
        )
        g.fillRect(0, 0, w, h)

        g.paint = RadialGradientPaint(
            w * 0.52f, h * 0.48f, w * 0.62f,
            floatArrayOf(0f, 1f),
            arrayOf(AwtColor(0x20, 0x4B, 0x7A, 0x38), AwtColor(0x0A, 0x17, 0x2B, 0)),
        )
        g.fillOval((w * 0.52f - w * 0.62f).toInt(), (h * 0.48f - w * 0.62f).toInt(), (w * 1.24f).toInt(), (w * 1.24f).toInt())

        g.color = AwtColor(0x6B, 0xA3, 0xD6, 0x1A)
        g.stroke = BasicStroke(1.5f)
        for (i in 1..11) {
            val x = (w * (i / 12f)).toInt()
            g.drawLine(x, 0, x, h)
        }
        for (j in 1..9) {
            val y = (h * (j / 10f)).toInt()
            g.drawLine(0, y, w, y)
        }

        val stages = anchors?.stages.orEmpty()
        if (stages.isNotEmpty()) {
            if (connections != null) {
                g.color = AwtColor(0x58, 0x8B, 0xAE, 0x30)
                g.stroke = BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                val byCode = stages.associateBy { it.code.removeSuffix("_00") }
                for (a in stages) {
                    val codeA = a.code.removeSuffix("_00")
                    for (edge in connections.outgoing(codeA)) {
                        val b = byCode[edge.to.removeSuffix("_00")] ?: continue
                        g.drawLine((a.u * w).toInt(), (a.v * h).toInt(), (b.u * w).toInt(), (b.v * h).toInt())
                    }
                }
            }
            fun drawBlob(cx: Float, cy: Float, rx: Float, ry: Float, seed: Int, fill: AwtColor, stroke: AwtColor? = null) {
                val p = Path2D.Float()
                val pts = 18
                for (k in 0 until pts) {
                    val ang = (k.toDouble() / pts) * Math.PI * 2.0
                    val wobble = 0.84 + 0.16 * sin(ang * 3.0 + seed * 1.7) + 0.08 * cos(ang * 5.0 - seed)
                    val px = cx + (cos(ang) * rx * wobble).toFloat()
                    val py = cy + (sin(ang) * ry * wobble).toFloat()
                    if (k == 0) p.moveTo(px.toDouble(), py.toDouble()) else p.lineTo(px.toDouble(), py.toDouble())
                }
                p.closePath()
                g.color = fill
                g.fill(p)
                if (stroke != null) {
                    g.color = stroke
                    g.stroke = BasicStroke(2f)
                    g.draw(p)
                }
            }
            stages.forEachIndexed { idx, st -> drawBlob(st.u * w, st.v * h, 118f, 96f, idx + 3, AwtColor(0x1C, 0x42, 0x66, 0x3D)) }
            stages.forEachIndexed { idx, st -> drawBlob(st.u * w, st.v * h, 78f, 64f, idx + 7, AwtColor(0x1F, 0x3B, 0x4D, 0xAA), AwtColor(0x52, 0x83, 0xA8, 0x44)) }
            stages.forEachIndexed { idx, st -> drawBlob(st.u * w, st.v * h, 42f, 34f, idx + 11, AwtColor(0x2C, 0x52, 0x64, 0x80)) }
        }
        g.dispose()
        return img
    }

    private fun smoothEdge(pos: Float, length: Float, margin: Float): Float {
        if (margin <= 0f) return 1f
        val d = minOf(pos + 0.5f, length - pos - 0.5f).coerceIn(0f, margin)
        val t = d / margin
        return t * t * (3f - 2f * t)
    }

    private fun edt1d(f: FloatArray, out: FloatArray, n: Int, v: IntArray, z: FloatArray) {
        var k = -1
        for (q in 0 until n) {
            val fq = f[q]
            if (fq >= EDT_INF) continue
            if (k < 0) {
                k = 0
                v[0] = q
                z[0] = Float.NEGATIVE_INFINITY
                z[1] = Float.POSITIVE_INFINITY
                continue
            }
            var s = 0f
            while (k >= 0) {
                val vk = v[k]
                s = (((fq.toDouble() + q.toDouble() * q) - (f[vk].toDouble() + vk.toDouble() * vk)) / (2.0 * (q - vk))).toFloat()
                if (s <= z[k]) k-- else break
            }
            k++
            v[k] = q
            z[k] = if (k == 0) Float.NEGATIVE_INFINITY else s
            z[k + 1] = Float.POSITIVE_INFINITY
        }
        if (k < 0) {
            for (q in 0 until n) out[q] = EDT_INF
            return
        }
        var idx = 0
        for (q in 0 until n) {
            while (z[idx + 1] < q) idx++
            val d = (q - v[idx]).toFloat()
            out[q] = d * d + f[v[idx]]
        }
    }

    private fun computeSmoothedEuclideanDistance2d(
        alpha: FloatArray,
        width: Int,
        height: Int,
        maxCap: Float,
    ): FloatArray {
        val total = width * height
        val grid = FloatArray(total) { i -> if (alpha[i] >= 0.45f) 0f else EDT_INF }
        val maxDim = maxOf(width, height).coerceAtLeast(1)
        val fBuf = FloatArray(maxDim)
        val outBuf = FloatArray(maxDim)
        val vBuf = IntArray(maxDim)
        val zBuf = FloatArray(maxDim + 1)

        for (y in 0 until height) {
            val rowOff = y * width
            for (x in 0 until width) fBuf[x] = grid[rowOff + x]
            edt1d(fBuf, outBuf, width, vBuf, zBuf)
            for (x in 0 until width) grid[rowOff + x] = outBuf[x]
        }
        for (x in 0 until width) {
            for (y in 0 until height) fBuf[y] = grid[y * width + x]
            edt1d(fBuf, outBuf, height, vBuf, zBuf)
            for (y in 0 until height) {
                val sq = outBuf[y]
                grid[y * width + x] = if (sq >= EDT_INF) maxCap else sqrt(sq).coerceAtMost(maxCap)
            }
        }
        val scratch = FloatArray(total)
        repeat(2) {
            for (y in 0 until height) {
                val rowOff = y * width
                for (x in 0 until width) {
                    val xm = if (x > 0) x - 1 else 0
                    val xp = if (x + 1 < width) x + 1 else width - 1
                    scratch[rowOff + x] = (grid[rowOff + xm] + 2f * grid[rowOff + x] + grid[rowOff + xp]) * 0.25f
                }
            }
            for (y in 0 until height) {
                val ym = if (y > 0) y - 1 else 0
                val yp = if (y + 1 < height) y + 1 else height - 1
                val r0 = ym * width
                val r1 = y * width
                val r2 = yp * width
                for (x in 0 until width) {
                    grid[r1 + x] = (scratch[r0 + x] + 2f * scratch[r1 + x] + scratch[r2 + x]) * 0.25f
                }
            }
        }
        return grid
    }

    private fun buildSmoothWhiteOutline(src: ImageBitmap): SmoothIconOutline? = runCatching {
        val origW = src.width.coerceAtLeast(1)
        val origH = src.height.coerceAtLeast(1)
        val origPixels = IntArray(origW * origH)
        src.readPixels(origPixels)

        val longest = maxOf(origW, origH)
        val scale = (OUTLINE_WORK_MAX_EDGE.toFloat() / longest.toFloat()).coerceAtMost(1f)
        val workW = (origW * scale).roundToInt().coerceAtLeast(1)
        val workH = (origH * scale).roundToInt().coerceAtLeast(1)

        val workPixels = if (workW == origW && workH == origH) {
            origPixels
        } else {
            val srcImg = BufferedImage(origW, origH, BufferedImage.TYPE_INT_ARGB).apply {
                setRGB(0, 0, origW, origH, origPixels, 0, origW)
            }
            val scaledImg = BufferedImage(workW, workH, BufferedImage.TYPE_INT_ARGB)
            val g = scaledImg.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.drawImage(srcImg, 0, 0, workW, workH, null)
            g.dispose()
            IntArray(workW * workH).also { scaledImg.getRGB(0, 0, workW, workH, it, 0, workW) }
        }

        val strokeRadius = maxOf(workW, workH) * OUTLINE_STROKE_RATIO
        val pad = ceil(strokeRadius + OUTLINE_AA_FEATHER_PX + 3f).toInt().coerceAtLeast(4)
        val pw = workW + pad * 2
        val ph = workH + pad * 2
        val alpha = FloatArray(pw * ph)
        for (y in 0 until workH) {
            val dstRow = (y + pad) * pw + pad
            val srcRow = y * workW
            for (x in 0 until workW) {
                alpha[dstRow + x] = ((workPixels[srcRow + x] ushr 24) and 0xFF) / 255f
            }
        }
        val cap = strokeRadius + OUTLINE_AA_FEATHER_PX + 4f
        val dist = computeSmoothedEuclideanDistance2d(alpha, pw, ph, maxCap = cap)
        val outPixels = IntArray(pw * ph)
        val halfFeather = OUTLINE_AA_FEATHER_PX * 0.5f
        for (i in dist.indices) {
            val cov = ((strokeRadius + halfFeather - dist[i]) / OUTLINE_AA_FEATHER_PX).coerceIn(0f, 1f)
            if (cov > 0f) {
                val smoothA = cov * cov * (3f - 2f * cov)
                val aByte = (smoothA * 255f).roundToInt().coerceIn(0, 255)
                if (aByte > 0) {
                    outPixels[i] = (aByte shl 24) or 0x00FFFFFF
                }
            }
        }
        val outImg = BufferedImage(pw, ph, BufferedImage.TYPE_INT_ARGB).apply {
            setRGB(0, 0, pw, ph, outPixels, 0, pw)
        }
        SmoothIconOutline(
            bitmap = outImg.toComposeImageBitmap(),
            padFracX = pad.toFloat() / workW.toFloat(),
            padFracY = pad.toFloat() / workH.toFloat(),
        )
    }.getOrNull()
}
