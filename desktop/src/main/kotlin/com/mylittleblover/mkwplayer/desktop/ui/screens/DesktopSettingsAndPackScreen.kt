package com.mylittleblover.mkwplayer.desktop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.audio.OutputTrim
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.i18n.DesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.os.DesktopOsBridge
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.storage.DesktopStorage
import com.mylittleblover.mkwplayer.desktop.ui.kit.AppMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.DesktopKeycap
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDangerButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDivider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFilterPill
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInsetBox
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwOptionRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRadioMark
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSectionHeader
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSelectionOption
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSelectorRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSwitch
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwTextField
import com.mylittleblover.mkwplayer.desktop.ui.kit.SmoothProgressIndicator
import com.mylittleblover.mkwplayer.desktop.ui.kit.equalizerPresetLabel
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberReducedMotion
import com.mylittleblover.mkwplayer.desktop.ui.theme.DesktopThemeAccent
import com.mylittleblover.mkwplayer.library.BackupRestoreMode
import com.mylittleblover.mkwplayer.ui.settings.UpdateCheckResult
import com.mylittleblover.mkwplayer.ui.settings.UpdateChecker
import com.mylittleblover.mkwplayer.unlock.UnlockTestMode
import java.io.File
import java.util.Locale
import kotlin.math.round

/**
 * Exact 1:1 Desktop port of Android `AppSettingsScreen.kt` (Beta 0.1.6):
 * - Single clean scrollable list (NO artificial 4-tab split!)
 * - Music Library (Import `.mkwpack`, Open local `.bwav`, Mount external folder)
 * - Output Device + Android `OutputTrim.choices` 2-option radio list (NO raw dB sliders!)
 * - Segment Switch Fade-Out (`0 / 0.5 / 1 / 2 / 5s` chips + custom input + Apply)
 * - Perfect Beat & Live Visualizer switches
 * - Equalizer & Audio Effects entry opening Equalizer detail view
 * - Backup & Restore (`.json` Merge/Replace + M3U Export)
 * - 7 Character Theme Accents + 4 Languages + Desktop Minimize-to-Tray
 * - Updates & Links (GitHub / Issues / Bilibili)
 * - Strictly Hidden 7-Tap Developer Options (Unlock Test Mode, Replay Ceremony, Preview VFX, Test Banner, Reset Progress)
 * - About + Open-Source Licenses + Keyboard Shortcuts dialog
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopSettingsAndPackScreen(
    controller: DesktopPlayerController,
    onOpenEqualizer: () -> Unit,
) {
    val strings = LocalDesktopStrings.current
    val settings by controller.settings.collectAsState()
    val packImport by controller.packImport.collectAsState()
    val manifest by controller.activeManifest.collectAsState()
    val packDir by controller.activePackDir.collectAsState()
    val jukebox by controller.jukeboxCatalog.collectAsState()
    val outputDevices by controller.outputDevices.collectAsState()
    val unlockUi by controller.unlockUi.collectAsState()
    val staffCount by controller.staffCreditsCount.collectAsState()
    val unlockTestMode by controller.unlockTestMode.collectAsState()
    val devUnlocked by controller.devOptionsUnlocked.collectAsState()
    val updateResult by controller.updateResult.collectAsState()
    val checkingUpdate by controller.checkingUpdate.collectAsState()
    val reducedMotion = rememberReducedMotion()

    var devExpanded by remember { mutableStateOf(unlockTestMode != UnlockTestMode.NORMAL) }
    var pendingRestoreFile by remember { mutableStateOf<File?>(null) }
    var showResetUnlockDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showShortcutsDialog by remember { mutableStateOf(false) }
    var backupFeedback by remember { mutableStateOf<String?>(null) }

    val currentTrim = OutputTrim.of(settings.outputTrimGainDb, settings.outputTrimCeilingDb)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Music Library (settings_library)
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                MkwSectionHeader(
                    title = str("settings_library"),
                    subtitle = str("settings_no_delete_hint"),
                )
                if (manifest != null) {
                    MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = dstr("settings_pack_status_active", manifest!!.packId, manifest!!.packVersion),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                            )
                            Text(
                                text = dstr(
                                    "settings_pack_tracks_fmt",
                                    manifest!!.tracks.size,
                                    jukebox.allItems.size,
                                    packDir?.name.orEmpty(),
                                ),
                                style = MkwKitTokens.tabular(MaterialTheme.typography.bodySmall),
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                        }
                    }
                }
                if (packImport.busy) {
                    Text(packImport.detail, style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.crimsonDeep)
                    SmoothProgressIndicator(progress = packImport.fraction, modifier = Modifier.fillMaxWidth())
                    MkwDangerButton(
                        text = str("settings_import_cancel"),
                        size = MkwButtonSize.Compact,
                        onClick = { controller.cancelPackImport() },
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MkwPrimaryButton(
                            text = str("settings_import_pack"),
                            leadingIcon = Icons.Rounded.Download,
                            onClick = {
                                DesktopOsBridge.chooseOpenFile(strings.get("settings_import_pack"), listOf("mkwpack", "zip"))
                                    ?.let { controller.importPackFile(it) }
                            },
                        )
                        MkwSecondaryButton(
                            text = str("settings_open_files"),
                            leadingIcon = Icons.Rounded.AudioFile,
                            onClick = {
                                DesktopOsBridge.chooseOpenFile(strings.get("settings_open_files"), listOf("bwav"))
                                    ?.let { controller.playStandaloneBwav(it) }
                            },
                        )
                        MkwSecondaryButton(
                            text = dstr("mount_pack_btn"),
                            leadingIcon = Icons.Rounded.FolderOpen,
                            onClick = {
                                DesktopOsBridge.chooseDirectory(strings.desktop("mount_pack_btn"))
                                    ?.let { controller.mountExternalPackDirectory(it) }
                            },
                        )
                        MkwGhostButton(
                            text = dstr("settings_desktop_data_dir"),
                            onClick = { DesktopOsBridge.revealInFileManager(controller.storage.rootDir) },
                        )
                    }
                    packImport.successMessage?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.crimsonDeep)
                    }
                    packImport.error?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.danger)
                    }
                }
            }

            // 2. Audio Output Device (Desktop) & Output Level (Exact Android OutputTrim.choices!)
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                MkwSectionHeader(
                    title = str("settings_output_title"),
                    subtitle = str("settings_output_hint"),
                    action = {
                        MkwSecondaryButton(
                            text = dstr("output_device_refresh"),
                            size = MkwButtonSize.Compact,
                            leadingIcon = Icons.Rounded.Refresh,
                            onClick = { controller.refreshOutputDevices() },
                        )
                    },
                )
                val selectedDevName = outputDevices.firstOrNull { it.id == settings.preferredOutputDeviceId }?.name
                    ?: dstr("system_default_device")
                MkwSelectorRow(
                    label = dstr("output_device"),
                    selectedLabel = selectedDevName,
                    sheetTitle = dstr("output_device"),
                    options = buildList {
                        add(MkwSelectionOption(value = "", label = dstr("system_default_device"), selected = settings.preferredOutputDeviceId.isBlank()))
                        outputDevices.forEach { dev ->
                            add(MkwSelectionOption(value = dev.id, label = dev.name, selected = settings.preferredOutputDeviceId == dev.id))
                        }
                    },
                    selectedValue = settings.preferredOutputDeviceId,
                    onSelect = { controller.selectOutputDevice(it) },
                )
                MkwDivider()
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutputTrim.choices.forEach { choice ->
                        val selected = choice == currentTrim
                        fun fmtDb(v: Double): String = if (v == v.toLong().toDouble()) "${v.toLong()} dB" else "$v dB"
                        val headline = when {
                            choice.gainDb == 0.0 && !choice.limits -> str("settings_output_unchanged")
                            choice.gainDb == 0.0 -> str("settings_output_unchanged_limited", fmtDb(choice.ceilingDb))
                            choice.limits -> str("settings_output_gain_limited", fmtDb(choice.gainDb), fmtDb(choice.ceilingDb))
                            else -> str("settings_output_gain_only", fmtDb(choice.gainDb))
                        }
                        MkwOptionRow(
                            headline = headline,
                            supporting = str(if (choice.limits) "settings_output_limited" else "settings_output_flat"),
                            selected = selected,
                            role = Role.RadioButton,
                            onClick = {
                                if (!selected) {
                                    controller.updateSettings {
                                        it.copy(outputTrimGainDb = choice.gainDb, outputTrimCeilingDb = choice.ceilingDb)
                                    }
                                }
                            },
                            trailing = { MkwRadioMark(selected = selected) },
                        )
                    }
                }
            }

            // 3. Segment Switch Fade-Out (Exact Android 0/0.5/1/2/5s chips + Custom Input!)
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                val initialSecondsText = remember(settings.segmentSwitchFadeOutMs) {
                    val ms = settings.segmentSwitchFadeOutMs
                    when {
                        ms <= 0 -> "0"
                        ms % 1000 == 0 -> (ms / 1000).toString()
                        else -> String.format(Locale.ROOT, "%.2f", ms / 1000.0).trimEnd('0').trimEnd('.')
                    }
                }
                var customInput by remember(settings.segmentSwitchFadeOutMs) { mutableStateOf(initialSecondsText) }
                val parsedMs = remember(customInput) {
                    val secs = customInput.trim().toDoubleOrNull()
                    if (secs != null && secs.isFinite() && secs >= 0.0) {
                        round(secs * 1000.0).toInt().coerceIn(0, 30_000)
                    } else null
                }
                MkwSectionHeader(
                    title = str("settings_switch_fade_title"),
                    subtitle = str("settings_switch_fade_hint"),
                    action = {
                        MkwBadge(
                            text = if (settings.segmentSwitchFadeOutMs <= 0) str("settings_switch_fade_off")
                            else str("settings_switch_fade_seconds_fmt", initialSecondsText),
                            tone = MkwBadgeTone.Rose,
                        )
                    },
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(0 to "0", 500 to "0.5", 1000 to "1", 2000 to "2", 5000 to "5").forEach { (ms, secsText) ->
                        MkwFilterPill(
                            label = str("settings_switch_fade_chip_sec_fmt", secsText),
                            selected = settings.segmentSwitchFadeOutMs == ms,
                            onClick = { controller.updateSettings { it.copy(segmentSwitchFadeOutMs = ms) } },
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MkwTextField(
                        value = customInput,
                        onValueChange = { raw -> customInput = raw.filter { it.isDigit() || it == '.' }.take(6) },
                        label = str("settings_switch_fade_custom_label"),
                        modifier = Modifier.weight(1f),
                    )
                    MkwRoseButton(
                        text = str("settings_switch_fade_apply"),
                        enabled = parsedMs != null && parsedMs != settings.segmentSwitchFadeOutMs,
                        onClick = {
                            parsedMs?.let { ms -> controller.updateSettings { it.copy(segmentSwitchFadeOutMs = ms) } }
                        },
                    )
                }
            }

            // 4. Perfect Beat Toggle Card
            MkwCard(
                onClick = { controller.updateSettings { it.copy(perfectBeatEnabled = !it.perfectBeatEnabled) } },
                tone = MkwSurfaceTone.Porcelain,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(str("settings_perfect_beat_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(str("settings_perfect_beat_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                    }
                    MkwSwitch(
                        checked = settings.perfectBeatEnabled,
                        onCheckedChange = { c -> controller.updateSettings { it.copy(perfectBeatEnabled = c) } },
                    )
                }
            }

            // 5. Live Audio Visualizer Toggle Card
            MkwCard(
                onClick = { controller.updateSettings { it.copy(liveVisualizerEnabled = !it.liveVisualizerEnabled) } },
                tone = MkwSurfaceTone.Porcelain,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(str("settings_visualizer_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(str("settings_visualizer_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                    }
                    MkwSwitch(
                        checked = settings.liveVisualizerEnabled,
                        onCheckedChange = { c -> controller.updateSettings { it.copy(liveVisualizerEnabled = c) } },
                    )
                }
            }

            // 6. Equalizer & Audio Effects Entry Card (opens full Equalizer Detail Screen!)
            val dsp = settings.dspConfig
            val eqActive = dsp.eqEnabled || dsp.bassBoostPercent > 0 || dsp.loudnessDb >= 0.05f
            MkwCard(
                onClick = onOpenEqualizer,
                tone = MkwSurfaceTone.Porcelain,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(str("settings_eq_title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(str("settings_eq_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                        Text(
                            text = if (eqActive) str("settings_eq_summary_on", equalizerPresetLabel(strings, dsp.preset))
                            else str("settings_eq_summary_off"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (eqActive) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.inkSecondary,
                        )
                    }
                    MkwRoseButton(
                        text = str("eq_short_label"),
                        size = MkwButtonSize.Compact,
                        onClick = onOpenEqualizer,
                    )
                }
            }

            // 7. Backup & Export Card
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                MkwSectionHeader(
                    title = str("settings_backup_title"),
                    subtitle = str("settings_backup_hint"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MkwPrimaryButton(
                        text = str("settings_backup_export"),
                        leadingIcon = Icons.Rounded.Backup,
                        onClick = {
                            val target = DesktopOsBridge.chooseSaveFile(strings.get("settings_backup_export"), "jukekart-backup.json")
                            if (target != null) {
                                controller.exportBackupToFile(target)
                                    .onSuccess { backupFeedback = strings.get("settings_backup_export_ok") }
                                    .onFailure { backupFeedback = strings.get("settings_backup_failed", it.message.orEmpty()) }
                            }
                        },
                    )
                    MkwRoseButton(
                        text = str("settings_backup_import"),
                        leadingIcon = Icons.Rounded.Restore,
                        onClick = {
                            DesktopOsBridge.chooseOpenFile(strings.get("settings_backup_import"), listOf("json"))
                                ?.let { pendingRestoreFile = it }
                        },
                    )
                    MkwSecondaryButton(
                        text = str("settings_backup_m3u"),
                        onClick = {
                            val target = DesktopOsBridge.chooseSaveFile(strings.get("settings_backup_m3u"), "jukekart-playlists.m3u")
                            if (target != null) {
                                controller.exportPlaylistsM3uToFile(target)
                                    .onSuccess { backupFeedback = strings.get("settings_backup_m3u_ok") }
                                    .onFailure { backupFeedback = strings.get("settings_backup_failed", it.message.orEmpty()) }
                            }
                        },
                    )
                }
                backupFeedback?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.crimsonDeep)
                }
            }

            // 8. Theme Accent Card (7 Character Accents)
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                MkwSectionHeader(
                    title = str("settings_theme_title"),
                    subtitle = str("settings_theme_hint"),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DesktopThemeAccent.entries.forEach { accent ->
                        val selected = settings.themeAccentId == accent.id
                        Surface(
                            onClick = { controller.updateSettings { it.copy(themeAccentId = accent.id) } },
                            shape = MkwKitTokens.Shape.pill,
                            color = if (selected) accent.tint else MkwKitTokens.Palette.ground,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else MkwKitTokens.Stroke.border,
                                color = if (selected) accent.primary else MkwKitTokens.Palette.hairline,
                            ),
                            modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(accent.swatchPreview)
                                        .border(1.dp, Color.White, CircleShape),
                                )
                                Text(
                                    text = str(accent.stringKey),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) accent.primaryDeep else MkwKitTokens.Palette.ink,
                                )
                            }
                        }
                    }
                }
            }

            // 9. App Language & Desktop Tray
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                val currentLangLabel = when (settings.languageTag) {
                    "" -> str("language_follow_system")
                    "zh-Hans" -> "简体中文"
                    "zh-Hant" -> "繁體中文"
                    "en" -> "English"
                    "ja" -> "日本語"
                    else -> str("language_follow_system")
                }
                MkwSelectorRow(
                    label = str("app_language_title"),
                    selectedLabel = currentLangLabel,
                    sheetTitle = str("app_language_title"),
                    sheetSubtitle = str("settings_language_hint"),
                    options = DesktopStrings.SUPPORTED_LANGUAGES.map { (tag, labelOrKey) ->
                        MkwSelectionOption(
                            value = tag,
                            label = if (tag.isEmpty()) str(labelOrKey) else labelOrKey,
                            selected = settings.languageTag == tag,
                        )
                    },
                    selectedValue = settings.languageTag,
                    onSelect = { tag -> controller.updateSettings { it.copy(languageTag = tag) } },
                )
                MkwDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(dstr("minimize_to_tray"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(dstr("minimize_to_tray_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                    }
                    MkwSwitch(
                        checked = settings.minimizeToTray,
                        onCheckedChange = { c -> controller.updateSettings { it.copy(minimizeToTray = c) } },
                    )
                }
            }

            // 10. Updates & Official Links (1:1 Android AppSettingsScreen)
            MkwCard(
                modifier = Modifier.fillMaxWidth().animateContentSize(tween(180, easing = AppMotion.easeOut)),
                tone = MkwSurfaceTone.Porcelain,
                contentPadding = PaddingValues(18.dp),
            ) {
                MkwSectionHeader(
                    title = str("settings_updates_links_title"),
                    subtitle = str("settings_updates_links_hint"),
                )
                MkwRoseButton(
                    text = if (checkingUpdate) str("settings_update_checking") else str("settings_update_check_btn"),
                    leadingIcon = Icons.Rounded.SystemUpdateAlt,
                    enabled = !checkingUpdate,
                    onClick = { controller.checkForUpdates() },
                    modifier = Modifier.fillMaxWidth(),
                )
                when (val res = updateResult) {
                    is UpdateCheckResult.UpToDate -> MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(18.dp))
                            Text(str("settings_update_up_to_date", res.currentVersion), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is UpdateCheckResult.UpdateAvailable -> MkwCard(tone = MkwSurfaceTone.RoseTint, selected = true, contentPadding = PaddingValues(12.dp)) {
                        Text(str("settings_update_available_title", res.latestTag), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MkwKitTokens.Palette.crimsonDeep)
                        Text(str("settings_update_available_subtitle", res.currentVersion), style = MaterialTheme.typography.bodySmall)
                        MkwPrimaryButton(
                            text = str("settings_update_download_btn"),
                            size = MkwButtonSize.Compact,
                            onClick = { DesktopOsBridge.openExternalUrl(res.htmlUrl) },
                        )
                    }
                    is UpdateCheckResult.Error -> Text(res.detail ?: str("settings_update_err_network"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.danger)
                    null -> Unit
                }
                MkwDivider()
                MkwOptionRow(
                    headline = str("settings_link_github_title"),
                    supporting = str("settings_link_github_subtitle"),
                    leading = { Icon(Icons.Rounded.Code, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(20.dp)) },
                    trailing = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = MkwKitTokens.Palette.inkSecondary, modifier = Modifier.size(18.dp)) },
                    onClick = { DesktopOsBridge.openExternalUrl(UpdateChecker.GITHUB_REPO_URL) },
                )
                MkwOptionRow(
                    headline = str("settings_link_issues_title"),
                    supporting = str("settings_link_issues_subtitle"),
                    leading = { Icon(Icons.Rounded.BugReport, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(20.dp)) },
                    trailing = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = MkwKitTokens.Palette.inkSecondary, modifier = Modifier.size(18.dp)) },
                    onClick = { DesktopOsBridge.openExternalUrl(UpdateChecker.GITHUB_ISSUES_URL) },
                )
                MkwOptionRow(
                    headline = str("settings_link_bilibili_title"),
                    supporting = str("settings_link_bilibili_subtitle"),
                    leading = { Icon(Icons.Rounded.VideoLibrary, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(20.dp)) },
                    trailing = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = MkwKitTokens.Palette.inkSecondary, modifier = Modifier.size(18.dp)) },
                    onClick = { DesktopOsBridge.openExternalUrl(UpdateChecker.AUTHOR_BILIBILI_URL) },
                )
            }

            // 11. STRICTLY HIDDEN 7-Tap Developer Options (ZERO spoiler cards outside Dev Options!)
            if (devUnlocked || unlockTestMode != UnlockTestMode.NORMAL) {
                MkwCard(
                    modifier = Modifier.fillMaxWidth().animateContentSize(tween(180, easing = AppMotion.easeOut)),
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    MkwOptionRow(
                        headline = str("settings_dev_title"),
                        supporting = str("settings_unlock_test_title"),
                        selected = devExpanded,
                        onClick = { devExpanded = !devExpanded },
                        trailing = {
                            Icon(if (devExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = MkwKitTokens.Palette.inkSecondary)
                        },
                    )
                    AnimatedVisibility(
                        visible = devExpanded,
                        enter = MkwMotion.panelEnter(reducedMotion),
                        exit = MkwMotion.panelExit(reducedMotion),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(str("settings_unlock_test_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
                            Text(
                                text = str(
                                    when (unlockTestMode) {
                                        UnlockTestMode.NORMAL -> "settings_unlock_test_normal"
                                        UnlockTestMode.FORCE_UNLOCKED -> "settings_unlock_test_unlocked"
                                        UnlockTestMode.FORCE_LOCKED -> "settings_unlock_test_locked"
                                    },
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MkwKitTokens.Palette.crimson,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${str(if (unlockUi.specialUnlocked) "settings_unlock_test_visible" else "settings_unlock_test_hidden")} · ${dstr("staff_credits_progress_fmt", staffCount)}",
                                style = MkwKitTokens.tabular(MaterialTheme.typography.bodySmall),
                                color = MkwKitTokens.Palette.inkSecondary,
                            )
                            listOf(
                                UnlockTestMode.NORMAL to "settings_unlock_test_restore",
                                UnlockTestMode.FORCE_UNLOCKED to "settings_unlock_test_unlock",
                                UnlockTestMode.FORCE_LOCKED to "settings_unlock_test_lock",
                            ).forEach { (mode, key) ->
                                val selected = unlockTestMode == mode
                                MkwOptionRow(
                                    headline = str(key),
                                    selected = selected,
                                    role = Role.RadioButton,
                                    onClick = { if (!selected) controller.setUnlockTestMode(mode) },
                                    trailing = { MkwRadioMark(selected = selected) },
                                )
                            }
                            MkwSecondaryButton(
                                text = str("settings_unlock_test_ceremony_btn"),
                                onClick = { controller.launchSpecialCupCeremony(previewOnly = false) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            MkwSecondaryButton(
                                text = str("settings_unlock_test_vfx_btn"),
                                onClick = { controller.launchSpecialCupCeremony(previewOnly = true) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            MkwSecondaryButton(
                                text = str("settings_unlock_test_notif_btn"),
                                onClick = { controller.triggerUnlockNotificationForTesting() },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            MkwDivider()
                            MkwDangerButton(
                                text = str("settings_unlock_reset_btn"),
                                onClick = { showResetUnlockDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // 12. About Card (7-Tap Version Trigger + Keyboard Shortcuts + Open-Source Licenses)
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                MkwSectionHeader(title = str("settings_about"))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MkwKitTokens.Shape.control)
                        .clickable { controller.onVersionTapped() }
                        .pointerHoverIcon(PointerIcon.Hand)
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = str("settings_version", DesktopStorage.APP_VERSION),
                        style = MkwKitTokens.tabular(MaterialTheme.typography.titleSmall),
                        fontWeight = FontWeight.SemiBold,
                        color = MkwKitTokens.Palette.ink,
                    )
                    if (devUnlocked) {
                        MkwBadge(text = str("settings_dev_title"), tone = MkwBadgeTone.Rose, tabular = false)
                    }
                }
                MkwDivider()
                MkwOptionRow(
                    headline = dstr("shortcuts_title"),
                    leading = { Icon(Icons.Rounded.Keyboard, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(20.dp)) },
                    onClick = { showShortcutsDialog = true },
                )
                MkwOptionRow(
                    headline = str("settings_open_source_licenses"),
                    supporting = str("settings_open_source_licenses_summary"),
                    leading = { Icon(Icons.Rounded.Gavel, null, tint = MkwKitTokens.Palette.crimson, modifier = Modifier.size(20.dp)) },
                    onClick = { showLicensesDialog = true },
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = str("settings_non_affiliation"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MkwKitTokens.Palette.outlineInk,
                )
            }
        }
    }

    // Restore Mode Dialog (Merge vs Replace)
    if (pendingRestoreFile != null) {
        val file = pendingRestoreFile!!
        MkwDialog(
            onDismissRequest = { pendingRestoreFile = null },
            title = str("settings_backup_mode_title"),
            confirmButton = { MkwGhostButton(text = str("discovery_cancel"), onClick = { pendingRestoreFile = null }) },
        ) {
            MkwCard(
                onClick = {
                    pendingRestoreFile = null
                    controller.importBackupFromFile(file, BackupRestoreMode.MERGE)
                        .onSuccess { s -> backupFeedback = strings.desktop("status_backup_restored_fmt", s.playlistsCount, s.favoritesCount, s.presetsCount, s.routesCount) }
                        .onFailure { backupFeedback = strings.get("settings_backup_failed", it.message.orEmpty()) }
                },
                tone = MkwSurfaceTone.Porcelain,
                contentPadding = PaddingValues(14.dp),
            ) {
                Text(str("settings_backup_mode_merge"), fontWeight = FontWeight.Bold)
                Text(str("settings_backup_mode_merge_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
            }
            MkwCard(
                onClick = {
                    pendingRestoreFile = null
                    controller.importBackupFromFile(file, BackupRestoreMode.REPLACE)
                        .onSuccess { s -> backupFeedback = strings.desktop("status_backup_restored_fmt", s.playlistsCount, s.favoritesCount, s.presetsCount, s.routesCount) }
                        .onFailure { backupFeedback = strings.get("settings_backup_failed", it.message.orEmpty()) }
                },
                tone = MkwSurfaceTone.Porcelain,
                contentPadding = PaddingValues(14.dp),
            ) {
                Text(str("settings_backup_mode_replace"), fontWeight = FontWeight.Bold)
                Text(str("settings_backup_mode_replace_hint"), style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.inkSecondary)
            }
        }
    }

    // Confirm Reset Unlock Progress Dialog
    if (showResetUnlockDialog) {
        MkwDialog(
            onDismissRequest = { showResetUnlockDialog = false },
            title = str("settings_unlock_reset_confirm_title"),
            confirmButton = {
                MkwDangerButton(
                    text = str("settings_unlock_reset_confirm_action"),
                    size = MkwButtonSize.Compact,
                    onClick = {
                        showResetUnlockDialog = false
                        controller.resetUnlockProgress()
                    },
                )
            },
            dismissButton = { MkwGhostButton(text = str("discovery_cancel"), onClick = { showResetUnlockDialog = false }) },
        ) {
            Text(str("settings_unlock_reset_confirm_body"), style = MaterialTheme.typography.bodyMedium, color = MkwKitTokens.Palette.inkSecondary)
        }
    }

    // Keyboard Shortcuts Dialog
    if (showShortcutsDialog) {
        MkwDialog(
            onDismissRequest = { showShortcutsDialog = false },
            title = dstr("shortcuts_title"),
            confirmButton = { MkwSecondaryButton(text = str("interactive_close"), size = MkwButtonSize.Compact, onClick = { showShortcutsDialog = false }) },
        ) {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "Space" to dstr("shortcut_play_pause"),
                    "← / →" to dstr("shortcut_seek_5s"),
                    "Ctrl + ← / →" to dstr("shortcut_prev_next"),
                    "↑ / ↓" to dstr("shortcut_volume"),
                    "M" to dstr("shortcut_mute"),
                    "Ctrl + F" to dstr("shortcut_search"),
                    "Ctrl + M" to dstr("shortcut_marker"),
                    "Ctrl + Shift + M" to dstr("shortcut_mini"),
                    "N" to dstr("shortcut_interactive_advance"),
                    "L" to dstr("shortcut_interactive_fast"),
                    "E" to dstr("shortcut_interactive_outro"),
                    "Backspace" to dstr("shortcut_interactive_cancel"),
                    "1 – 5" to dstr("shortcut_interactive_slots"),
                ).forEach { (keycap, desc) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = MkwKitTokens.Palette.ink)
                        DesktopKeycap(keycap)
                    }
                }
            }
        }
    }

    // Open-Source Licenses Dialog
    if (showLicensesDialog) {
        val notices = remember { DesktopArtworkCache.loadBundledLicenses() }
        MkwDialog(
            onDismissRequest = { showLicensesDialog = false },
            title = dstr("licenses_title"),
            confirmButton = { MkwSecondaryButton(text = str("settings_licenses_close"), size = MkwButtonSize.Compact, onClick = { showLicensesDialog = false }) },
        ) {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                notices.forEach { (title, body) ->
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MkwKitTokens.Palette.crimsonDeep)
                    Text(body, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), color = MkwKitTokens.Palette.inkSecondary)
                    MkwDivider()
                }
            }
        }
    }
}
