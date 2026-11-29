package com.mylittleblover.mkwplayer.desktop.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import org.json.JSONObject
import org.w3c.dom.Element
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Single-source-of-truth Desktop localization loader reading the exact 11 Android XML string files
 * synced into `mkw-res/values*` plus `localized_names.json` from shared assets across all 4
 * supported languages (`en`, `zh-Hans`, `zh-Hant`, `ja`), augmented with complete 4-language
 * Desktop-exclusive strings (`DESKTOP_STRINGS`).
 */
class DesktopStrings(
    val languageTag: String,
    private val strings: Map<String, String>,
    private val fallbackStrings: Map<String, String>,
    private val plurals: Map<String, Map<String, String>>,
    private val fallbackPlurals: Map<String, Map<String, String>>,
    private val localizedNames: Map<String, Map<String, String>>,
) {
    /** Looks up a shared Android XML string resource by key, falling back to Desktop 4-language table. */
    fun get(key: String, vararg args: Any?): String {
        val raw = strings[key]
            ?: fallbackStrings[key]
            ?: DESKTOP_STRINGS[key]?.get(languageTag)
            ?: DESKTOP_STRINGS[key]?.get("en")
            ?: key
        return formatAndroidString(raw, args)
    }

    /** Looks up an Android XML `<plurals>` resource by key and count. */
    fun plural(key: String, count: Int, vararg args: Any?): String {
        val qty = if (count == 1) "one" else "other"
        val map = plurals[key] ?: fallbackPlurals[key]
        val raw = map?.get(qty) ?: map?.get("other") ?: fallbackPlurals[key]?.get(qty) ?: key
        return formatAndroidString(raw, args)
    }

    /** Looks up localized official course / cup / track names from `localized_names.json`. */
    fun localizedName(id: String, fallback: String = id): String {
        val variants = localizedNames[id]
            ?: localizedNames[id.removeSuffix("_00")]
            ?: localizedNames["${id.removeSuffix("_00")}_00"]
            ?: return fallback
        return variants[languageTag]
            ?: variants["en"]
            ?: variants.values.firstOrNull()
            ?: fallback
    }

    /** Desktop-specific localized strings across all 4 languages (`en`, `zh-Hans`, `zh-Hant`, `ja`). */
    fun desktop(key: String, vararg args: Any?): String {
        val table = DESKTOP_STRINGS[key]
        val raw = table?.get(languageTag) ?: table?.get("en") ?: strings[key] ?: fallbackStrings[key] ?: key
        return formatAndroidString(raw, args)
    }

    /** Returns true if [key] resolves to an actual localized entry rather than echoing raw [key]. */
    fun hasKey(key: String): Boolean =
        key in strings || key in fallbackStrings || key in DESKTOP_STRINGS

    companion object {
        val SUPPORTED_LANGUAGES: List<Pair<String, String>> = listOf(
            "" to "language_follow_system",
            "zh-Hans" to "简体中文",
            "zh-Hant" to "繁體中文",
            "en" to "English",
            "ja" to "日本語",
        )

        private val XML_FILES = listOf(
            "app_strings.xml",
            "discovery_strings.xml",
            "interactive_strings.xml",
            "map_strings.xml",
            "markers_export_strings.xml",
            "pattern_strings.xml",
            "route_freeroam_strings.xml",
            "stage_strings.xml",
            "strings.xml",
            "unlock_quiz_theme_strings.xml",
            "unlock_test_strings.xml",
        )

        private val cachedFallback by lazy { loadXmlBundle("values") }
        private val cachedByLocale = mutableMapOf<String, Pair<Map<String, String>, Map<String, Map<String, String>>>>()
        private val cachedLocalizedNames by lazy { loadLocalizedNames() }

        fun resolveEffectiveTag(requestedTag: String): String {
            val trimmed = requestedTag.trim()
            if (trimmed in setOf("en", "zh-Hans", "zh-Hant", "ja")) return trimmed
            val loc = Locale.getDefault()
            return when (loc.language.lowercase(Locale.ROOT)) {
                "ja" -> "ja"
                "zh" -> {
                    val script = loc.script.lowercase(Locale.ROOT)
                    val country = loc.country.uppercase(Locale.ROOT)
                    if (script == "hant" || country in setOf("TW", "HK", "MO")) "zh-Hant" else "zh-Hans"
                }
                else -> "en"
            }
        }

        fun load(requestedTag: String): DesktopStrings {
            val tag = resolveEffectiveTag(requestedTag)
            val folder = when (tag) {
                "zh-Hans" -> "values-b+zh+Hans"
                "zh-Hant" -> "values-b+zh+Hant"
                "ja" -> "values-ja"
                else -> "values"
            }
            val (fbStrings, fbPlurals) = cachedFallback
            val (locStrings, locPlurals) = synchronized(cachedByLocale) {
                cachedByLocale.getOrPut(folder) {
                    if (folder == "values") cachedFallback else loadXmlBundle(folder)
                }
            }
            return DesktopStrings(
                languageTag = tag,
                strings = locStrings,
                fallbackStrings = fbStrings,
                plurals = locPlurals,
                fallbackPlurals = fbPlurals,
                localizedNames = cachedLocalizedNames,
            )
        }

        private fun loadXmlBundle(valuesDir: String): Pair<Map<String, String>, Map<String, Map<String, String>>> {
            val cl = DesktopStrings::class.java.classLoader
            val strMap = HashMap<String, String>(1200)
            val pluralMap = HashMap<String, MutableMap<String, String>>(64)
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                isIgnoringComments = true
            }
            for (fileName in XML_FILES) {
                val stream = cl.getResourceAsStream("mkw-res/$valuesDir/$fileName") ?: continue
                runCatching {
                    stream.use { input ->
                        val doc = factory.newDocumentBuilder().parse(input)
                        val strNodes = doc.getElementsByTagName("string")
                        for (i in 0 until strNodes.length) {
                            val el = strNodes.item(i) as? Element ?: continue
                            val name = el.getAttribute("name")
                            if (name.isNotBlank()) {
                                strMap[name] = unescapeAndroidXml(el.textContent ?: "")
                            }
                        }
                        val pluralNodes = doc.getElementsByTagName("plurals")
                        for (i in 0 until pluralNodes.length) {
                            val el = pluralNodes.item(i) as? Element ?: continue
                            val name = el.getAttribute("name")
                            if (name.isBlank()) continue
                            val bucket = pluralMap.getOrPut(name) { HashMap() }
                            val items = el.getElementsByTagName("item")
                            for (j in 0 until items.length) {
                                val item = items.item(j) as? Element ?: continue
                                val qty = item.getAttribute("quantity")
                                if (qty.isNotBlank()) {
                                    bucket[qty] = unescapeAndroidXml(item.textContent ?: "")
                                }
                            }
                        }
                    }
                }
            }
            return strMap to pluralMap
        }

        private fun loadLocalizedNames(): Map<String, Map<String, String>> {
            val cl = DesktopStrings::class.java.classLoader
            val stream = cl.getResourceAsStream("localized_names.json") ?: return emptyMap()
            return runCatching {
                val json = JSONObject(stream.bufferedReader(Charsets.UTF_8).use { it.readText() })
                val arr = json.optJSONArray("entries") ?: return@runCatching emptyMap()
                val out = HashMap<String, Map<String, String>>(arr.length())
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").trim()
                    val namesObj = obj.optJSONObject("names") ?: continue
                    if (id.isEmpty()) continue
                    val map = HashMap<String, String>()
                    val keys = namesObj.keys()
                    while (keys.hasNext()) {
                        val lang = keys.next()
                        map[lang] = namesObj.optString(lang, "")
                    }
                    out[id] = map
                }
                out
            }.getOrDefault(emptyMap())
        }

        private fun unescapeAndroidXml(raw: String): String {
            var s = raw.trim()
            if (s.length >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
                s = s.substring(1, s.length - 1)
            }
            val out = StringBuilder(s.length)
            var i = 0
            while (i < s.length) {
                val c = s[i]
                if (c == '\\' && i + 1 < s.length) {
                    when (val n = s[i + 1]) {
                        'n' -> out.append('\n')
                        't' -> out.append('\t')
                        '\'' -> out.append('\'')
                        '"' -> out.append('"')
                        '\\' -> out.append('\\')
                        else -> out.append(n)
                    }
                    i += 2
                } else {
                    out.append(c)
                    i++
                }
            }
            return out.toString()
        }

        private fun formatAndroidString(template: String, args: Array<out Any?>): String {
            if (args.isEmpty()) return template.replace("%%", "%")
            return runCatching {
                String.format(Locale.ROOT, template, *args)
            }.getOrElse { template }
        }

        internal val DESKTOP_STRINGS: Map<String, Map<String, String>> = mapOf(
            // Navigation & Shell
            "app_window_title" to mapOf("en" to "JukeKart Desktop", "zh-Hans" to "JukeKart 桌面版", "zh-Hant" to "JukeKart 桌面版", "ja" to "JukeKart デスクトップ"),
            "nav_discover" to mapOf("en" to "Discover", "zh-Hans" to "首页发现", "zh-Hant" to "首頁探索", "ja" to "ホーム"),
            "nav_console" to mapOf("en" to "Interactive Console", "zh-Hans" to "互动演奏台", "zh-Hant" to "互動演奏台", "ja" to "インタラクティブ"),
            "nav_map" to mapOf("en" to "World Map", "zh-Hans" to "世界地图", "zh-Hant" to "世界地圖", "ja" to "ワールドマップ"),
            "nav_radio" to mapOf("en" to "Jukebox & Extra", "zh-Hans" to "点唱机与曲库", "zh-Hant" to "點唱機與曲庫", "ja" to "ジュークボックス"),
            "nav_flow" to mapOf("en" to "Flow Editor", "zh-Hans" to "流程编排器", "zh-Hant" to "流程編排器", "ja" to "フロー編曲"),
            "nav_packs" to mapOf("en" to "Packs & Settings", "zh-Hans" to "曲包与设置", "zh-Hant" to "曲包與設定", "ja" to "パックと設定"),
            "nav_section_library" to mapOf("en" to "Library", "zh-Hans" to "曲库导航", "zh-Hant" to "曲庫導覽", "ja" to "ライブラリ"),
            "nav_section_studio" to mapOf("en" to "Studio", "zh-Hans" to "创作与系统", "zh-Hant" to "創作與系統", "ja" to "スタジオ"),
            "sidebar_pack_loaded" to mapOf("en" to "%1\$d tracks loaded", "zh-Hans" to "已加载 %1\$d 首曲目", "zh-Hant" to "已載入 %1\$d 首曲目", "ja" to "%1\$d 曲読込済み"),
            "sidebar_no_pack" to mapOf("en" to "No pack imported", "zh-Hans" to "尚未导入资源包", "zh-Hant" to "尚未匯入資源包", "ja" to "パック未読込"),
            "search_placeholder" to mapOf("en" to "Search tracks, courses, playlists…", "zh-Hans" to "搜索赛道、来源作品、曲目…", "zh-Hant" to "搜尋賽道、來源作品、曲目…", "ja" to "コース・作品・楽曲を検索…"),
            "inspector_toggle" to mapOf("en" to "Toggle Inspector", "zh-Hans" to "展开/收起右侧面板", "zh-Hant" to "展開/收起右側面板", "ja" to "インスペクタ切替"),
            "inspector_queue" to mapOf("en" to "Queue", "zh-Hans" to "队列", "zh-Hant" to "佇列", "ja" to "キュー"),
            "inspector_stage" to mapOf("en" to "Stage", "zh-Hans" to "互动", "zh-Hant" to "互動", "ja" to "ステージ"),
            "inspector_markers" to mapOf("en" to "Markers", "zh-Hans" to "标记", "zh-Hant" to "標記", "ja" to "マーカー"),
            "inspector_diag" to mapOf("en" to "Audio", "zh-Hans" to "引擎", "zh-Hant" to "引擎", "ja" to "診断"),
            "mini_player" to mapOf("en" to "Mini-Player", "zh-Hans" to "迷你浮窗", "zh-Hant" to "迷你浮窗", "ja" to "ミニプレーヤー"),
            "output_device" to mapOf("en" to "Audio Output Device", "zh-Hans" to "音频输出设备", "zh-Hant" to "音訊輸出裝置", "ja" to "オーディオ出力デバイス"),
            "output_device_refresh" to mapOf("en" to "Refresh Devices", "zh-Hans" to "刷新设备列表", "zh-Hant" to "重新整理裝置", "ja" to "デバイスを更新"),
            "system_default_device" to mapOf("en" to "System Default Output", "zh-Hans" to "跟随系统默认输出", "zh-Hant" to "跟隨系統預設輸出", "ja" to "システムデフォルト出力"),
            "drop_pack_title" to mapOf("en" to "Drop .mkwpack or .bwav to Import / Play", "zh-Hans" to "松开即可导入 .mkwpack 或试听 .bwav", "zh-Hant" to "放開即可匯入 .mkwpack 或試聽 .bwav", "ja" to ".mkwpack の読み込み / .bwav の再生"),
            "drop_pack_subtitle" to mapOf("en" to "Supports streaming pack import, unpacked pack folders, or local BWAV playback", "zh-Hans" to "支持流式导入压缩曲包、直连挂载解压目录或播放本地 BWAV", "zh-Hant" to "支援串流匯入壓縮曲包、直連掛載解壓資料夾或播放本機 BWAV", "ja" to "パック取り込み・フォルダ直接マウント・BWAV再生に対応"),
            "import_pack_btn" to mapOf("en" to "Import .mkwpack", "zh-Hans" to "导入 .mkwpack 曲包", "zh-Hant" to "匯入 .mkwpack 曲包", "ja" to ".mkwpack を読み込む"),
            "mount_pack_btn" to mapOf("en" to "Open External Pack Folder", "zh-Hans" to "挂载已解压曲包目录", "zh-Hant" to "掛載已解壓曲包資料夾", "ja" to "展開済みパックフォルダを開く"),
            "export_wav" to mapOf("en" to "Render & Export WAV", "zh-Hans" to "离线渲染并导出 WAV", "zh-Hant" to "離線算繪並匯出 WAV", "ja" to "WAV をレンダリング書き出し"),
            "reveal_in_explorer" to mapOf("en" to "Reveal in Explorer", "zh-Hans" to "在资源管理器中显示", "zh-Hant" to "在檔案總管中顯示", "ja" to "エクスプローラーで表示"),
            "shortcuts_title" to mapOf("en" to "Keyboard Shortcuts", "zh-Hans" to "桌面快捷键速查", "zh-Hant" to "桌面快速鍵總覽", "ja" to "キーボードショートカット"),
            "tray_show" to mapOf("en" to "Show JukeKart", "zh-Hans" to "显示主窗口", "zh-Hant" to "顯示主視窗", "ja" to "JukeKart を表示"),
            "tray_quit" to mapOf("en" to "Quit JukeKart", "zh-Hans" to "退出 JukeKart", "zh-Hant" to "結束 JukeKart", "ja" to "終了"),
            "minimize_to_tray" to mapOf("en" to "Minimize to System Tray on Close", "zh-Hans" to "关闭窗口时最小化到系统托盘", "zh-Hant" to "關閉視窗時最小化到系統匣", "ja" to "閉じる時にシステムトレイへ格納"),
            "minimize_to_tray_hint" to mapOf("en" to "Keep music playing silently in the taskbar tray when closing the window.", "zh-Hans" to "点击右上角关闭时留在后台继续播放，可从托盘随时恢复。", "zh-Hant" to "點擊右上角關閉時留在背景繼續播放，可從系統匣隨時恢復。", "ja" to "ウィンドウを閉じてもバックグラウンドで再生を継続します。"),
            "pin_on_top" to mapOf("en" to "Always on Top", "zh-Hans" to "窗口置顶", "zh-Hant" to "視窗置頂", "ja" to "常に最前面"),
            "expand_stage_bar" to mapOf("en" to "Toggle Stage Bar", "zh-Hans" to "展开/收起互动条", "zh-Hant" to "展開/收起互動條", "ja" to "ステージバー切替"),
            "master_volume" to mapOf("en" to "Master Volume", "zh-Hans" to "主音量", "zh-Hant" to "主音量", "ja" to "マスター音量"),
            "mute_toggle" to mapOf("en" to "Mute / Unmute", "zh-Hans" to "静音 / 取消静音", "zh-Hant" to "靜音 / 取消靜音", "ja" to "ミュート切替"),
            "nothing_playing" to mapOf("en" to "Select a course or track to begin", "zh-Hans" to "选择赛道或曲目开始播放", "zh-Hant" to "選擇賽道或曲目開始播放", "ja" to "コースまたは楽曲を選択して再生"),
            "filter_all" to mapOf("en" to "All", "zh-Hans" to "全部", "zh-Hant" to "全部", "ja" to "すべて"),
            "no_pack_welcome_title" to mapOf("en" to "Welcome to JukeKart Desktop", "zh-Hans" to "欢迎使用 JukeKart 桌面版", "zh-Hant" to "歡迎使用 JukeKart 桌面版", "ja" to "JukeKart デスクトップへようこそ"),
            "no_pack_welcome_body" to mapOf(
                "en" to "Drop your .mkwpack sound pack anywhere into this window, or import one below to unlock interactive course consoles, the World Map route studio, Free Roam Radio, and lossless WAV export.",
                "zh-Hans" to "将 .mkwpack 资源包直接拖入窗口，或点击下方按钮导入，即可开启全赛道实时互动演奏台、世界地图路线工作台、自由行驶电台与无损 WAV 渲染导出。",
                "zh-Hant" to "將 .mkwpack 資源包直接拖入視窗，或點擊下方按鈕匯入，即可開啟全賽道即時互動演奏台、世界地圖路線工作台、自由行駛電台與無損 WAV 算繪匯出。",
                "ja" to ".mkwpack パックをウィンドウにドロップするか下から読み込むと、インタラクティブ演奏コンソール、ワールドマップ、フリーランラジオ、WAV書き出しが利用できます。",
            ),
            "import_pack_to_play" to mapOf("en" to "Import pack to play", "zh-Hans" to "导入曲包后可播", "zh-Hant" to "匯入曲包後可播", "ja" to "パック読込後に再生可能"),
            "medleys_count" to mapOf("en" to "%1\$d medleys", "zh-Hans" to "%1\$d 套组曲", "zh-Hant" to "%1\$d 套組曲", "ja" to "メドレー %1\$d 曲"),
            "ceremony_preview_hint" to mapOf("en" to "Preview (%1\$s) · Click or press Esc to close", "zh-Hans" to "演出预览（%1\$s）· 点击画面或按 Esc 关闭", "zh-Hant" to "演出預覽（%1\$s）· 點擊畫面或按 Esc 關閉", "ja" to "プレビュー（%1\$s）· クリックまたは Esc で閉じる"),
            "ceremony_window_title" to mapOf("en" to "JukeKart — Special Cup Ceremony", "zh-Hans" to "JukeKart — 特别杯解锁演出", "zh-Hant" to "JukeKart — 特別盃解鎖演出", "ja" to "JukeKart — スペシャルカップ演出"),

            // Discover & Playlists
            "discover_tab_overview" to mapOf("en" to "Home", "zh-Hans" to "首页", "zh-Hant" to "首頁", "ja" to "ホーム"),
            "discover_tab_courses" to mapOf("en" to "Courses", "zh-Hans" to "全部赛道", "zh-Hant" to "全部賽道", "ja" to "全コース"),
            "discover_tab_playlists" to mapOf("en" to "Favorites & Playlists", "zh-Hans" to "收藏与歌单", "zh-Hant" to "收藏與歌單", "ja" to "お気に入り・プレイリスト"),
            "discover_courses_count_fmt" to mapOf("en" to "%1\$d courses · %2\$d playable", "zh-Hans" to "共 %1\$d 条赛道 · %2\$d 首已就绪", "zh-Hant" to "共 %1\$d 條賽道 · %2\$d 首已就緒", "ja" to "全 %1\$d コース・%2\$d 曲再生可能"),
            "discover_interactive_cta" to mapOf("en" to "Interactive", "zh-Hans" to "互动演奏", "zh-Hant" to "互動演奏", "ja" to "インタラクティブ"),
            "discover_medley_cta" to mapOf("en" to "Suite", "zh-Hans" to "完整组曲", "zh-Hant" to "完整組曲", "ja" to "メドレー"),
            "discover_flow_cta" to mapOf("en" to "Edit Flow", "zh-Hans" to "编排流程", "zh-Hant" to "編排流程", "ja" to "フロー編集"),

            // Interactive Console
            "console_course_list" to mapOf("en" to "Interactive Tracks", "zh-Hans" to "互动曲目列表", "zh-Hant" to "互動曲目列表", "ja" to "インタラクティブ曲目"),
            "console_group_courses" to mapOf("en" to "Courses (30)", "zh-Hans" to "本作赛道", "zh-Hant" to "本作賽道", "ja" to "本作コース"),
            "console_group_extra" to mapOf("en" to "Title / SFC / Battle", "zh-Hans" to "主题曲 · SFC · 对战", "zh-Hant" to "主題曲 · SFC · 對戰", "ja" to "テーマ・SFC・バトル"),
            "console_engine_controls" to mapOf("en" to "Live Engine Controls", "zh-Hans" to "实时引擎阶段控制", "zh-Hant" to "即時引擎階段控制", "ja" to "リアルタイムエンジン制御"),
            "console_engine_idle_hint" to mapOf("en" to "Choose a starting stage below and click Start to boot the interactive audio graph.", "zh-Hans" to "在下方选择起始阶段后点击“开始”，即可按游戏原生节拍规则实时演奏。", "zh-Hant" to "在下方選擇起始階段後點擊「開始」，即可按遊戲原生節拍規則即時演奏。", "ja" to "開始ステージを選んで「開始」を押すと、実機準拠のインタラクティブ再生が始まります。"),
            "console_medleys_section" to mapOf("en" to "Official Course Medleys", "zh-Hans" to "官方预设组曲", "zh-Hant" to "官方預設組曲", "ja" to "公式メドレー"),
            "console_connected_routes" to mapOf("en" to "Connected Destinations", "zh-Hans" to "相连目的地赛道", "zh-Hant" to "相連目的地賽道", "ja" to "接続コース"),
            "console_live_clock" to mapOf("en" to "Source Clock", "zh-Hans" to "引擎声源时钟", "zh-Hant" to "引擎聲源時鐘", "ja" to "ソースクロック"),
            "console_hotkeys_hint" to mapOf("en" to "Hotkeys: Space Play/Pause · N Next Stage · L Final Lap · E End Course · Esc Cancel", "zh-Hans" to "快捷键：Space 播放/暂停 · N 下一阶段 · L 最后一圈 · E 结束赛道 · Backspace 取消切换", "zh-Hant" to "快速鍵：Space 播放/暫停 · N 下一階段 · L 最後一圈 · E 結束賽道 · Backspace 取消切換", "ja" to "ショートカット：Space 再生/一時停止・N 次ステージ・L 最終ラップ・E 終了"),
            "console_not_loaded_course" to mapOf("en" to "Select a track on the left to open the Interactive Console.", "zh-Hans" to "在左侧选择赛道、主题曲、SFC 或对战曲目即可打开互动控制台。", "zh-Hant" to "在左側選擇賽道、主題曲、SFC 或對戰曲目即可開啟互動控制台。", "ja" to "左のリストからコースや楽曲を選択してください。"),

            // World Map
            "map_tab_builder" to mapOf("en" to "Route Builder", "zh-Hans" to "自定义连线", "zh-Hant" to "自訂連線", "ja" to "ルート作成"),
            "map_tab_official" to mapOf("en" to "Official", "zh-Hans" to "官方路线", "zh-Hant" to "官方路線", "ja" to "公式ルート"),
            "map_tab_saved" to mapOf("en" to "Saved", "zh-Hans" to "我的路线", "zh-Hant" to "我的路線", "ja" to "保存済み"),
            "map_canvas_hint" to mapOf("en" to "Scroll to zoom · Drag to pan · Click stage pins to connect or inspect", "zh-Hans" to "滚轮缩放 · 拖动平移 · 点击赛道图标连线或查看详情", "zh-Hant" to "滾輪縮放 · 拖動平移 · 點擊賽道圖示連線或檢視詳情", "ja" to "スクロールで拡大縮小・ドラッグで移動・ピンをクリック"),
            "map_select_start_hint" to mapOf("en" to "Click any stage icon on the map to begin your route.", "zh-Hans" to "点击地图上任意赛道图标作为起点，随后点击高亮的相连赛道继续延伸。", "zh-Hant" to "點擊地圖上任意賽道圖示作為起點，隨後點擊高亮的相連賽道繼續延伸。", "ja" to "マップ上のコースピンをクリックして開始地点を選んでください。"),
            "map_no_saved_routes" to mapOf("en" to "No saved custom routes yet.", "zh-Hans" to "暂无已保存的自定义路线。", "zh-Hant" to "尚無已儲存的自訂路線。", "ja" to "保存されたカスタムルートはありません。"),
            "map_zoom_pct" to mapOf("en" to "%1\$d%%", "zh-Hans" to "%1\$d%%", "zh-Hant" to "%1\$d%%", "ja" to "%1\$d%%"),

            // Radio & Jukebox & Extra
            "radio_tab_jukebox" to mapOf("en" to "Free Roam Jukebox", "zh-Hans" to "自由行驶点唱机", "zh-Hant" to "自由行駛點唱機", "ja" to "フリーラン"),
            "radio_tab_extra" to mapOf("en" to "Other & Medleys", "zh-Hans" to "其他配乐与组曲", "zh-Hant" to "其他配樂與組曲", "ja" to "その他・メドレー"),
            "radio_tab_interactive_extra" to mapOf("en" to "SFC & Battle", "zh-Hans" to "SFC 与对战", "zh-Hant" to "SFC 與對戰", "ja" to "SFC・バトル"),
            "radio_tab_sfx" to mapOf("en" to "Short SFX & NM", "zh-Hans" to "短音效与特别提供", "zh-Hant" to "短音效與特別提供", "ja" to "SE・NM特別"),
            "radio_clock_day" to mapOf("en" to "Daytime (03:00–19:00)", "zh-Hans" to "当前昼夜：白天时段 (03:00–19:00)", "zh-Hant" to "目前晝夜：白天時段 (03:00–19:00)", "ja" to "現在時刻：昼 (03:00–19:00)"),
            "radio_clock_night" to mapOf("en" to "Nighttime (19:00–03:00)", "zh-Hans" to "当前昼夜：夜晚时段 (19:00–03:00)", "zh-Hant" to "目前晝夜：夜晚時段 (19:00–03:00)", "ja" to "現在時刻：夜 (19:00–03:00)"),
            "radio_col_ost" to mapOf("en" to "OST", "zh-Hans" to "编号", "zh-Hant" to "編號", "ja" to "番号"),
            "radio_col_title" to mapOf("en" to "Title", "zh-Hans" to "曲目名称", "zh-Hant" to "曲目名稱", "ja" to "曲名"),
            "radio_col_game" to mapOf("en" to "Source Game", "zh-Hans" to "来源作品", "zh-Hant" to "來源作品", "ja" to "出典作品"),
            "radio_col_genre" to mapOf("en" to "Genre", "zh-Hans" to "流派", "zh-Hant" to "ジャンル", "ja" to "ジャンル"),
            "radio_col_duration" to mapOf("en" to "Duration", "zh-Hans" to "时长", "zh-Hant" to "時長", "ja" to "時間"),
            "radio_freeroam_stations" to mapOf("en" to "Official Free Roam Radio", "zh-Hans" to "官方自由行驶电台（游戏原版规则）", "zh-Hant" to "官方自由行駛電台（遊戲原版規則）", "ja" to "公式フリーランラジオ"),
            "radio_station_slots_fmt" to mapOf("en" to "%1\$d unique · %2\$d slots", "zh-Hans" to "%1\$d 首独立曲 · %2\$d 槽位", "zh-Hant" to "%1\$d 首獨立曲 · %2\$d 槽位", "ja" to "%1\$d 曲・%2\$d スロット"),

            // Flow Editor
            "flow_choose_course" to mapOf("en" to "Target Course", "zh-Hans" to "编排目标赛道", "zh-Hant" to "編排目標賽道", "ja" to "対象コース"),
            "flow_saved_presets" to mapOf("en" to "Saved Presets", "zh-Hans" to "已保存的自定义方案", "zh-Hant" to "已儲存的自訂方案", "ja" to "保存済みプリセット"),
            "flow_no_saved_presets" to mapOf("en" to "No saved custom presets for this course yet.", "zh-Hans" to "当前赛道尚未保存自定义流程方案。", "zh-Hant" to "目前賽道尚未儲存自訂流程方案。", "ja" to "このコースのカスタムプリセットはまだありません。"),
            "flow_waveform_title" to mapOf("en" to "BWAV Waveform & Verified Exit Cues", "zh-Hans" to "BWAV 波形与已验证切出拍点", "zh-Hant" to "BWAV 波形與已驗證切出拍點", "ja" to "BWAV 波形＆確認済み切替ポイント"),
            "flow_outro_handover_switch" to mapOf("en" to "Enable Outro → Next Pre Handover", "zh-Hans" to "支持尾奏衔接下一首前奏", "zh-Hant" to "支援尾奏銜接下一首前奏", "ja" to "アウトロ→次曲イントロ連携"),
            "flow_step_index_fmt" to mapOf("en" to "Step %1\$d", "zh-Hans" to "第 %1\$d 段", "zh-Hant" to "第 %1\$d 段", "ja" to "ステップ %1\$d"),
            "flow_exit_auto" to mapOf("en" to "Default / Auto", "zh-Hans" to "默认退出点", "zh-Hant" to "預設退出點", "ja" to "デフォルト"),
            "flow_fadeout_sec_fmt" to mapOf("en" to "%1\$d s", "zh-Hans" to "%1\$d 秒", "zh-Hant" to "%1\$d 秒", "ja" to "%1\$d 秒"),
            "flow_need_pack" to mapOf("en" to "Import a .mkwpack sound pack to inspect verified MINF segments and render WAV.", "zh-Hans" to "请先导入 .mkwpack 资源包以读取已验证的 MINF 音频分段并离线渲染 WAV。", "zh-Hant" to "請先匯入 .mkwpack 資源包以讀取已驗證的 MINF 音訊分段並離線算繪 WAV。", "ja" to "MINF セグメント解析と WAV 書き出しには .mkwpack パックが必要です。"),

            // Inspector & Diagnostics
            "diag_engine_state" to mapOf("en" to "Native Audio Engine", "zh-Hans" to "原生 C++17 音频引擎", "zh-Hant" to "原生 C++17 音訊引擎", "ja" to "ネイティブオーディオエンジン"),
            "diag_engine_loaded" to mapOf("en" to "Active (mkw_native)", "zh-Hans" to "已加载就绪 (mkw_native)", "zh-Hant" to "已載入就緒 (mkw_native)", "ja" to "稼働中 (mkw_native)"),
            "diag_engine_offline" to mapOf("en" to "Unavailable", "zh-Hans" to "未加载", "zh-Hant" to "未載入", "ja" to "未ロード"),
            "diag_sample_rate" to mapOf("en" to "Sample Rate", "zh-Hans" to "采样率", "zh-Hant" to "取樣率", "ja" to "サンプルレート"),
            "diag_verdict" to mapOf("en" to "Stream Timing", "zh-Hans" to "输出时序健康度", "zh-Hant" to "輸出時序健康度", "ja" to "タイミング診断"),
            "diag_callbacks" to mapOf("en" to "Audio Callbacks", "zh-Hans" to "音频回调计数", "zh-Hant" to "音訊回呼計數", "ja" to "コールバック回数"),
            "diag_underruns" to mapOf("en" to "Underruns / Late", "zh-Hans" to "欠载 / 延迟", "zh-Hant" to "欠載 / 延遲", "ja" to "アンダーラン / 遅延"),
            "diag_active_dsp" to mapOf("en" to "Active DSP", "zh-Hans" to "当前 DSP 音效", "zh-Hant" to "目前 DSP 音效", "ja" to "有効な DSP"),
            "diag_speed_pitch" to mapOf("en" to "Speed / Pitch", "zh-Hans" to "倍速 / 变调", "zh-Hant" to "倍速 / 變調", "ja" to "速度 / ピッチ"),
            "diag_no_telemetry" to mapOf("en" to "Start playback to stream live WASAPI / miniaudio callback telemetry.", "zh-Hans" to "开始播放后将在此实时显示 WASAPI 回调延迟与零欠载诊断。", "zh-Hant" to "開始播放後將在此即時顯示 WASAPI 回呼延遲與零欠載診斷。", "ja" to "再生を開始するとリアルタイムのオーディオ診断が表示されます。"),
            "inspector_no_interactive" to mapOf("en" to "Open any course in the Interactive Console to drive live stage transitions here.", "zh-Hans" to "在“互动演奏台”中打开赛道后，可在此侧栏随时触发阶段切换与尾奏。", "zh-Hant" to "在「互動演奏台」中開啟賽道後，可在此側欄隨時觸發階段切換與尾奏。", "ja" to "インタラクティブ再生中にここからステージ操作ができます。"),
            "inspector_jump_marker" to mapOf("en" to "Jump", "zh-Hans" to "跳转", "zh-Hant" to "跳轉", "ja" to "移動"),

            // Settings & Shortcuts & Dialogs
            "settings_tab_general" to mapOf("en" to "Pack & Appearance", "zh-Hans" to "曲包与外观", "zh-Hant" to "曲包與外觀", "ja" to "パック・外観"),
            "settings_tab_audio" to mapOf("en" to "Audio & DSP", "zh-Hans" to "音频与音效", "zh-Hant" to "音訊與音效", "ja" to "オーディオ・DSP"),
            "settings_tab_data" to mapOf("en" to "Backup & Unlock", "zh-Hans" to "备份与解锁", "zh-Hant" to "備份與解鎖", "ja" to "バックアップ・解放"),
            "settings_tab_about" to mapOf("en" to "Shortcuts & About", "zh-Hans" to "快捷键与关于", "zh-Hant" to "快速鍵與關於", "ja" to "操作・このアプリ"),
            "settings_pack_status_active" to mapOf("en" to "Active Pack: %1\$s (v%2\$d)", "zh-Hans" to "当前已加载：%1\$s（v%2\$d）", "zh-Hant" to "目前已載入：%1\$s（v%2\$d）", "ja" to "現在のパック：%1\$s（v%2\$d）"),
            "settings_pack_tracks_fmt" to mapOf("en" to "%1\$d tracks · %2\$d Jukebox · %3\$s", "zh-Hans" to "共 %1\$d 首曲目 · %2\$d 首点唱机 · %3\$s", "zh-Hant" to "共 %1\$d 首曲目 · %2\$d 首點唱機 · %3\$s", "ja" to "全 %1\$d 曲・ジュークボックス %2\$d 曲・%3\$s"),
            "settings_output_gain_label" to mapOf("en" to "Master Gain Boost", "zh-Hans" to "输出增益提升", "zh-Hant" to "輸出增益提升", "ja" to "出力ゲイン"),
            "settings_output_ceiling_label" to mapOf("en" to "Peak Limiter Ceiling", "zh-Hans" to "峰值限幅上限", "zh-Hant" to "峰值限幅上限", "ja" to "ピークリミッター上限"),
            "settings_freeroam_full_title" to mapOf("en" to "Route Road Music: Use Full Free Roam Pool", "zh-Hans" to "路线公路音乐默认使用自由行驶全曲库", "zh-Hant" to "路線公路音樂預設使用自由行駛全曲庫", "ja" to "ルート道中曲にフリーラン全曲を使用"),
            "settings_freeroam_full_hint" to mapOf("en" to "Draw from all 202 in-game Free Roam tracks on route roads instead of per-edge pools.", "zh-Hans" to "开启后连接公路默认从游戏内 202 首自由行驶全曲库步进抽取，而非仅限路段专属池。", "zh-Hant" to "開啟後連接公路預設從遊戲內 202 首自由行駛全曲庫步進抽取。", "ja" to "ルート間の道路曲としてフリーラン全202曲から選曲します。"),
            "settings_desktop_data_dir" to mapOf("en" to "Open Local Data Folder", "zh-Hans" to "打开本地数据目录", "zh-Hant" to "開啟本機資料夾", "ja" to "データフォルダを開く"),
            "shortcut_play_pause" to mapOf("en" to "Play / Pause", "zh-Hans" to "播放 / 暂停", "zh-Hant" to "播放 / 暫停", "ja" to "再生 / 一時停止"),
            "shortcut_seek_5s" to mapOf("en" to "Seek −5s / +5s", "zh-Hans" to "快退 / 快进 5 秒", "zh-Hant" to "倒轉 / 快進 5 秒", "ja" to "5秒戻る / 進む"),
            "shortcut_prev_next" to mapOf("en" to "Previous / Next Track", "zh-Hans" to "上一首 / 下一首", "zh-Hant" to "上一首 / 下一首", "ja" to "前の曲 / 次の曲"),
            "shortcut_volume" to mapOf("en" to "Volume Up / Down", "zh-Hans" to "音量加 / 减 5%", "zh-Hant" to "音量加 / 減 5%", "ja" to "音量 ±5%"),
            "shortcut_mute" to mapOf("en" to "Mute / Unmute", "zh-Hans" to "静音切换", "zh-Hant" to "靜音切換", "ja" to "ミュート"),
            "shortcut_search" to mapOf("en" to "Focus Search", "zh-Hans" to "聚焦全局搜索", "zh-Hant" to "聚焦全域搜尋", "ja" to "検索にフォーカス"),
            "shortcut_marker" to mapOf("en" to "Drop Track Marker", "zh-Hans" to "在当前位置打点标记", "zh-Hant" to "在目前位置新增標記", "ja" to "マーカーを追加"),
            "shortcut_mini" to mapOf("en" to "Toggle Mini-Player", "zh-Hans" to "切换置顶迷你浮窗", "zh-Hant" to "切換置頂迷你浮窗", "ja" to "ミニプレーヤー切替"),
            "shortcut_interactive_advance" to mapOf("en" to "Interactive: Advance Stage", "zh-Hans" to "互动演奏：推进下一阶段", "zh-Hant" to "互動演奏：推進下一階段", "ja" to "インタラクティブ：次ステージ"),
            "shortcut_interactive_fast" to mapOf("en" to "Interactive: Final Lap", "zh-Hans" to "互动演奏：进入最后一圈", "zh-Hant" to "互動演奏：進入最後一圈", "ja" to "インタラクティブ：最終ラップ"),
            "shortcut_interactive_outro" to mapOf("en" to "Interactive: End Course (Outro)", "zh-Hans" to "互动演奏：结束赛道（尾奏）", "zh-Hant" to "互動演奏：結束賽道（尾奏）", "ja" to "インタラクティブ：アウトロ終了"),
            "shortcut_interactive_cancel" to mapOf("en" to "Interactive: Cancel Pending Switch", "zh-Hans" to "互动演奏：取消等待中的切换", "zh-Hant" to "互動演奏：取消等待中的切換", "ja" to "インタラクティブ：切替キャンセル"),
            "shortcut_interactive_slots" to mapOf("en" to "Interactive: Region / Version 1–5", "zh-Hans" to "互动演奏：切换区域 / 版本 1–5", "zh-Hant" to "互動演奏：切換區域 / 版本 1–5", "ja" to "インタラクティブ：エリア・バージョン 1–5"),
            "status_pack_imported_fmt" to mapOf("en" to "Imported %1\$s v%2\$d (%3\$d tracks).", "zh-Hans" to "已成功导入 %1\$s（v%2\$d，共 %3\$d 首曲目）。", "zh-Hant" to "已成功匯入 %1\$s（v%2\$d，共 %3\$d 首曲目）。", "ja" to "%1\$s v%2\$d（%3\$d 曲）を読み込みました。"),
            "status_pack_mounted_fmt" to mapOf("en" to "Mounted %1\$s v%2\$d (%3\$d tracks).", "zh-Hans" to "已挂载外部曲包 %1\$s（v%2\$d，共 %3\$d 首曲目）。", "zh-Hant" to "已掛載外部曲包 %1\$s（v%2\$d，共 %3\$d 首曲目）。", "ja" to "外部パック %1\$s v%2\$d（%3\$d 曲）をマウントしました。"),
            "status_need_pack" to mapOf("en" to "Please import a .mkwpack sound pack first.", "zh-Hans" to "请先导入 .mkwpack 资源包。", "zh-Hant" to "請先匯入 .mkwpack 資源包。", "ja" to "先に .mkwpack パックを読み込んでください。"),
            "status_seam_preview_ready" to mapOf("en" to "Auditioning seam transition…", "zh-Hans" to "正在试听该段衔接过渡…", "zh-Hant" to "正在試聽該段銜接過渡…", "ja" to "つなぎ目をプレビュー再生中…"),
            "status_backup_restored_fmt" to mapOf("en" to "Restored %1\$d playlists, %2\$d favorites, %3\$d presets, %4\$d routes.", "zh-Hans" to "已恢复 %1\$d 个歌单、%2\$d 个收藏、%3\$d 个编排方案、%4\$d 条路线。", "zh-Hant" to "已還原 %1\$d 個歌單、%2\$d 個收藏、%3\$d 個編排方案、%4\$d 條路線。", "ja" to "プレイリスト%1\$d件・お気に入り%2\$d件・プリセット%3\$d件・ルート%4\$d件を復元しました。"),
            "status_local_bwav_fmt" to mapOf("en" to "Local BWAV · %1\$d Hz", "zh-Hans" to "本地 BWAV · %1\$d Hz", "zh-Hant" to "本機 BWAV · %1\$d Hz", "ja" to "ローカル BWAV · %1\$d Hz"),
            "licenses_title" to mapOf("en" to "Third-Party Open-Source Licenses", "zh-Hans" to "第三方开源许可声明", "zh-Hant" to "第三方開源授權聲明", "ja" to "サードパーティオープンソースライセンス"),
            "sleep_timer_dialog_btn" to mapOf("en" to "Sleep Timer", "zh-Hans" to "睡眠定时", "zh-Hant" to "睡眠定時", "ja" to "スリープタイマー"),
            "ab_loop_cleared" to mapOf("en" to "A-B loop cleared", "zh-Hans" to "已清除 A-B 循环", "zh-Hant" to "已清除 A-B 循環", "ja" to "A-B リピート解除"),
            "playlist_add_track_title" to mapOf("en" to "Add to Playlist", "zh-Hans" to "添加到播放列表", "zh-Hant" to "新增至播放列表", "ja" to "プレイリストに追加"),
            "playlist_empty_create_hint" to mapOf("en" to "Create a playlist to organize your favorite courses, medleys, and Jukebox tracks.", "zh-Hans" to "新建歌单，自由收录喜爱的赛道组曲、点唱机与额外配乐。", "zh-Hant" to "新建歌單，自由收錄喜愛的賽道組曲、點唱機與額外配樂。", "ja" to "プレイリストを作成してお気に入りのコースや楽曲をまとめましょう。"),
            "open_local_bwav_btn" to mapOf("en" to "Open Local .bwav", "zh-Hans" to "打开本地 .bwav 音频", "zh-Hant" to "開啟本機 .bwav 音訊", "ja" to "ローカル .bwav を開く"),
            "staff_credits_progress_fmt" to mapOf("en" to "Staff Credits: %1\$d / 30 courses heard", "zh-Hans" to "制作人员名单进度：已收听 %1\$d / 30 条赛道", "zh-Hant" to "製作人員名單進度：已收聽 %1\$d / 30 條賽道", "ja" to "スタッフロール進捗：%1\$d / 30 コース聴取済み"),
            "loop_policy_short" to mapOf("en" to "Loop Policy", "zh-Hans" to "循环策略", "zh-Hant" to "循環策略", "ja" to "ループ設定"),
        )
    }
}

val LocalDesktopStrings = compositionLocalOf { DesktopStrings.load("") }

@Composable
fun str(key: String, vararg args: Any?): String = LocalDesktopStrings.current.get(key, *args)

@Composable
fun dstr(key: String, vararg args: Any?): String = LocalDesktopStrings.current.desktop(key, *args)
