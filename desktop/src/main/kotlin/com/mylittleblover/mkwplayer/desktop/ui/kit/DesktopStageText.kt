package com.mylittleblover.mkwplayer.desktop.ui.kit

import androidx.compose.runtime.Composable
import com.mylittleblover.mkwplayer.audio.EqualizerPreset
import com.mylittleblover.mkwplayer.desktop.i18n.DesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.graph.MusicGraphBuilder
import com.mylittleblover.mkwplayer.interactive.MinfCatalog
import com.mylittleblover.mkwplayer.jukebox.FreeRoamJukeboxCatalog
import com.mylittleblover.mkwplayer.player.InteractiveTimedAction
import com.mylittleblover.mkwplayer.routes.RoadJukeboxCatalog

private val patternLabel = Regex("^(Main|Full|Fast|Outro[0-9]*) Pattern([0-9]+)$")
private val regionLabel = Regex("^Region ?([0-9]+)$")
private val areaLabel = Regex("^Area([0-9]+)(?:_(Pre|Bridge|Inst|Outro[0-9]*))?$")

/** Exact Desktop port of Android `StageText.kt` using 4-language XML strings (`stage_strings.xml`, `pattern_strings.xml`, `interactive_strings.xml`). */
fun normalizeCourseCode(courseCode: String?): String? =
    courseCode?.trim()
        ?.removePrefix("BGM_Stage_")
        ?.removeSuffix("_00")
        ?.takeIf { it.isNotEmpty() }

fun recordingVersionLabel(strings: DesktopStrings, versionNumber: Int, courseCode: String? = null): String {
    val course = normalizeCourseCode(courseCode)
    return when {
        course == "SnowMountain" && versionNumber == 1 -> strings.get("stage_pattern_normal")
        course == "SnowMountain" && versionNumber == 2 -> strings.get("stage_pattern_water")
        course == "Cinema" && versionNumber == 1 -> strings.get("stage_pattern_normal")
        course == "Cinema" && versionNumber == 2 -> strings.get("stage_pattern_inside_screen")
        else -> strings.get("recording_version_number", versionNumber)
    }
}

@Composable
fun recordingVersionLabel(versionNumber: Int, courseCode: String? = null): String =
    recordingVersionLabel(LocalDesktopStrings.current, versionNumber, courseCode)

fun stageText(strings: DesktopStrings, raw: String, courseCode: String? = null): String {
    val value = raw.trim()
    val course = normalizeCourseCode(courseCode)

    val pattern = patternLabel.matchEntire(value)
    if (pattern != null) {
        val base = pattern.groupValues[1]
        val number = pattern.groupValues[2].toInt()
        if (number == 2 && (course == "SnowMountain" || course == "Cinema")) {
            val variant = if (course == "SnowMountain") {
                strings.get("stage_pattern_water")
            } else {
                strings.get("stage_pattern_inside_screen")
            }
            return when (base) {
                "Main", "Full" -> variant
                "Fast" -> strings.get("stage_join", strings.get("stage_final_lap"), variant)
                else -> strings.get("stage_join", stageText(strings, base, null), variant)
            }
        }
        return strings.get("stage_join", stageText(strings, base, null), strings.get("stage_pattern", number))
    }

    if (value == "Pattern2") {
        return when (course) {
            "SnowMountain" -> strings.get("stage_pattern_water")
            "Cinema" -> strings.get("stage_pattern_inside_screen")
            else -> strings.get("stage_pattern", 2)
        }
    }
    if (value == "Fast_Pattern2") {
        val variant = when (course) {
            "SnowMountain" -> strings.get("stage_pattern_water")
            "Cinema" -> strings.get("stage_pattern_inside_screen")
            else -> strings.get("stage_pattern", 2)
        }
        return strings.get("stage_join", strings.get("stage_final_lap"), variant)
    }

    val region = regionLabel.matchEntire(value)
    if (region != null) {
        val number = region.groupValues[1].toInt()
        return if (course == null || course == "DonkeyKong") {
            strings.get("stage_dk_lap", number)
        } else {
            strings.get("stage_region", number)
        }
    }

    val area = areaLabel.matchEntire(value)
    if (area != null) {
        val areaNum = area.groupValues[1].toInt()
        val phase = area.groupValues[2]
        if (areaNum == 1 && phase == "Inst") {
            return strings.get("stage_rainbow_area1_inst")
        }
        val location = when (areaNum) {
            1 -> strings.get("stage_rainbow_area1")
            2 -> strings.get("stage_pattern_water")
            3 -> strings.get("stage_rainbow_area3")
            else -> strings.get("stage_region", areaNum)
        }
        return if (phase.isEmpty()) location else strings.get("stage_join", location, stageText(strings, phase, course))
    }

    if (value == "Final_Pre") {
        return strings.get("stage_join", strings.get("stage_final_lap"), strings.get("stage_prelude"))
    }
    if (value.startsWith("Outro")) {
        val number = value.removePrefix("Outro").trim().toIntOrNull()
        return if (number != null) strings.get("stage_outro_numbered", number + 1)
        else strings.get("stage_outro")
    }
    return when (value.lowercase()) {
        "titleextended" -> strings.get("stage_title_extended")
        "titlenormal" -> strings.get("stage_title_normal")
        "titlebrasscut" -> strings.get("stage_title_brasscut")
        "battlefast" -> strings.get("stage_battle_fast")
        "pre", "prelude", "prelude, looping" -> strings.get("stage_prelude")
        "preshort", "pre_short", "pre (short)", "short prelude", "short prelude, looping" -> strings.get("stage_short_prelude")
        "full", "main", "main loop" -> when (course) {
            "SnowMountain", "Cinema" -> strings.get("stage_pattern_normal")
            "DonkeyKong" -> strings.get("stage_dk_lap", 1)
            else -> strings.get("stage_main")
        }
        "main_speaker" -> strings.get("flow_editor_role_main_speaker")
        "fast_speaker" -> strings.get("flow_editor_role_fast_speaker")
        "fast" -> when (course) {
            "SnowMountain", "Cinema" -> strings.get("stage_join", strings.get("stage_final_lap"), strings.get("stage_pattern_normal"))
            else -> strings.get("stage_final_lap")
        }
        "final", "final lap" -> strings.get("stage_final_lap")
        "bridge" -> strings.get("stage_bridge")
        "outro", "ending" -> strings.get("stage_outro")
        "finallapff", "finallapfanfare" -> strings.get("stage_fanfare")
        "stopped" -> strings.get("stage_stopped")
        "finished" -> strings.get("stage_finished")
        "waiting", "not started", "" -> strings.get("stage_not_started")
        else -> value
    }
}

@Composable
fun stageText(raw: String, courseCode: String? = null): String =
    stageText(LocalDesktopStrings.current, raw, courseCode)

fun resolvedGridBeatsForSync(
    courseCode: String?,
    stageKey: String?,
    sourceCue: String?,
): Int? {
    val course = normalizeCourseCode(courseCode) ?: return null
    val normalizedStage = stageKey?.trim().orEmpty()
    val lowered = normalizedStage.lowercase()
    return when (sourceCue) {
        "pre.exit" -> {
            val roleKey = when {
                normalizedStage == "Area1_Pre" || normalizedStage == "Area3_Pre" || normalizedStage == "Final_Pre" -> normalizedStage
                lowered in setOf("preshort", "pre_short", "pre (short)", "short prelude", "short prelude, looping") -> "Pre_Short"
                else -> "Pre"
            }
            MinfCatalog.preTransitionGridBeats(course, roleKey)
        }
        "region.exit" -> if (course == "DonkeyKong") {
            val regionNum = Regex("^Region ?(\\d+)$").matchEntire(normalizedStage)?.groupValues?.get(1)?.toIntOrNull()
            if (regionNum == null || regionNum == 1) 4 else 8
        } else null
        null -> when {
            normalizedStage == "Area1_Pre" || normalizedStage == "Area3_Pre" ->
                MinfCatalog.preTransitionGridBeats(course, normalizedStage)
            lowered in setOf("preshort", "pre_short", "pre (short)", "short prelude", "short prelude, looping") ->
                MinfCatalog.preTransitionGridBeats(course, "Pre_Short")
            lowered in setOf("pre", "prelude", "prelude, looping") ->
                MinfCatalog.preTransitionGridBeats(course, "Pre")
            else -> null
        }
        else -> null
    }
}

fun syncPointText(
    strings: DesktopStrings,
    sync: MusicGraphBuilder.SyncPoint?,
    courseCode: String? = null,
    stageKey: String? = null,
    sourceCue: String? = null,
): String? = when (sync) {
    MusicGraphBuilder.SyncPoint.Immediate -> strings.get("interactive_sync_immediate")
    MusicGraphBuilder.SyncPoint.NextBeat -> strings.get("interactive_sync_next_beat")
    MusicGraphBuilder.SyncPoint.NextBar -> strings.get("interactive_sync_next_bar")
    MusicGraphBuilder.SyncPoint.NextGrid ->
        resolvedGridBeatsForSync(courseCode, stageKey, null)
            ?.let { strings.get("interactive_sync_next_grid_beats", it) }
            ?: strings.get("interactive_sync_next_grid")
    MusicGraphBuilder.SyncPoint.ExitCue -> strings.get("interactive_sync_exit_cue")
    MusicGraphBuilder.SyncPoint.NextCue -> strings.get("interactive_sync_next_cue")
    MusicGraphBuilder.SyncPoint.NextCustomCue -> when (sourceCue) {
        "pre.exit", "region.exit" ->
            resolvedGridBeatsForSync(courseCode, stageKey, sourceCue)
                ?.let { strings.get("interactive_sync_next_grid_beats", it) }
                ?: strings.get("interactive_sync_custom_cue")
        "bar.exit", "beat1.exit", "fast.exit" -> strings.get("interactive_sync_next_bar")
        else -> strings.get("interactive_sync_custom_cue")
    }
    null -> null
}

fun equalizerPresetLabel(strings: DesktopStrings, preset: EqualizerPreset): String = when (preset) {
    EqualizerPreset.FLAT -> strings.get("eq_preset_flat")
    EqualizerPreset.BASS_BOOST -> strings.get("eq_preset_bass_boost")
    EqualizerPreset.RACING -> strings.get("eq_preset_racing")
    EqualizerPreset.VOCAL -> strings.get("eq_preset_vocal")
    EqualizerPreset.ELECTRONIC -> strings.get("eq_preset_electronic")
    EqualizerPreset.ACOUSTIC -> strings.get("eq_preset_acoustic")
    EqualizerPreset.TREBLE -> strings.get("eq_preset_treble")
    EqualizerPreset.CUSTOM -> strings.get("eq_preset_custom")
}

fun interactiveTimedActionLabel(strings: DesktopStrings, action: InteractiveTimedAction): String = when (action) {
    is InteractiveTimedAction.FadeStop -> if (action.fadeSeconds <= 0) {
        strings.get("interactive_timer_action_stop_now")
    } else {
        strings.get("interactive_timer_action_fade_stop_fmt", action.fadeSeconds)
    }
    InteractiveTimedAction.Advance -> strings.get("interactive_timer_action_advance")
    InteractiveTimedAction.ToggleFast -> strings.get("interactive_timer_action_fast")
    is InteractiveTimedAction.TakeOutro -> if (action.number != null) {
        strings.get("interactive_timer_action_outro_num_fmt", action.number!! + 1)
    } else {
        strings.get("interactive_timer_action_outro")
    }
    is InteractiveTimedAction.SelectRegion -> strings.get("interactive_timer_action_region_fmt", action.label)
    is InteractiveTimedAction.SelectVersion -> strings.get("interactive_timer_action_version_fmt", action.label)
    InteractiveTimedAction.ToggleSpeakerOverlay -> strings.get("interactive_timer_action_speaker")
}

fun freeRoamModeLabel(strings: DesktopStrings, mode: FreeRoamJukeboxCatalog.FreeRoamMode): String = when (mode) {
    FreeRoamJukeboxCatalog.FreeRoamMode.AUTO_CLOCK -> strings.get("jukebox_freeroam_mode_auto_chip")
    FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_DAY -> strings.get("jukebox_freeroam_mode_solo_day_chip")
    FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_NIGHT -> strings.get("jukebox_freeroam_mode_solo_night_chip")
    FreeRoamJukeboxCatalog.FreeRoamMode.SOLO_ALL -> strings.get("jukebox_freeroam_mode_solo_all")
    FreeRoamJukeboxCatalog.FreeRoamMode.FREEROAM_ONLY -> strings.get("jukebox_freeroam_mode_freeroam_only")
    FreeRoamJukeboxCatalog.FreeRoamMode.ONLINE_DAY -> strings.get("jukebox_freeroam_mode_online_day_chip")
    FreeRoamJukeboxCatalog.FreeRoamMode.ONLINE_NIGHT -> strings.get("jukebox_freeroam_mode_online_night_chip")
}

fun suiteVariantLabel(strings: DesktopStrings, variant: String): String = when (variant.lowercase()) {
    "a", "suite_a" -> strings.get("preset_system_default")
    "a_alt", "suite_a_alt" -> strings.get("preset_system_suite_a_alt")
    "b", "suite_b" -> strings.get("preset_system_suite_b")
    "c", "suite_c" -> strings.get("preset_system_suite_c")
    "d", "suite_d" -> strings.get("preset_system_suite_d")
    "knockout", "ko" -> strings.get("preset_system_knockout")
    else -> variant.uppercase()
}

fun routeSuiteModeLabel(strings: DesktopStrings, mode: RoadJukeboxCatalog.RouteSuiteMode): String = when (mode) {
    RoadJukeboxCatalog.RouteSuiteMode.GAME_SUITE -> strings.get("route_suite_mode_game")
    RoadJukeboxCatalog.RouteSuiteMode.COMPLETE_SUITE -> strings.get("route_suite_mode_complete")
}

fun roadRuleModeLabel(strings: DesktopStrings, mode: RoadJukeboxCatalog.RoadMusicRuleMode): String = when (mode) {
    RoadJukeboxCatalog.RoadMusicRuleMode.AUTO -> strings.get("route_rule_auto_gp")
    RoadJukeboxCatalog.RoadMusicRuleMode.GRAND_PRIX -> strings.get("route_rule_gp")
    RoadJukeboxCatalog.RoadMusicRuleMode.VS_AUTO -> strings.get("route_rule_vs_auto")
    RoadJukeboxCatalog.RoadMusicRuleMode.VS_DAY -> strings.get("route_rule_vs_day")
    RoadJukeboxCatalog.RoadMusicRuleMode.VS_NIGHT -> strings.get("route_rule_vs_night")
    RoadJukeboxCatalog.RoadMusicRuleMode.KNOCKOUT_DIRECT -> strings.get("route_rule_knockout_direct")
}
