package com.mylittleblover.mkwplayer.desktop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mylittleblover.mkwplayer.audio.BwavWaveformExtractor
import com.mylittleblover.mkwplayer.audio.EngineSnapshot
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.art.PackOrVectorArtwork
import com.mylittleblover.mkwplayer.desktop.i18n.LocalDesktopStrings
import com.mylittleblover.mkwplayer.desktop.i18n.dstr
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.os.DesktopOsBridge
import com.mylittleblover.mkwplayer.desktop.player.DesktopPlayerController
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDivider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwFilterPill
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButtonTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwInsetBox
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwRoseButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSectionHeader
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSelectionOption
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSelectorRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSlider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSwitch
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwTextField
import com.mylittleblover.mkwplayer.desktop.ui.kit.SmoothProgressIndicator
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberReducedMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.stageText
import com.mylittleblover.mkwplayer.interactive.CourseFlowRecipeBuilder
import com.mylittleblover.mkwplayer.library.CoursePreset
import com.mylittleblover.mkwplayer.library.FlowStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesktopFlowEditorScreen(
    controller: DesktopPlayerController,
    initialCourseCode: String,
    initialPresetId: String? = null,
) {
    val strings = LocalDesktopStrings.current
    val courses by controller.courses.collectAsState()
    val savedPresets by controller.coursePresets.collectAsState()
    val packDir by controller.activePackDir.collectAsState()
    val exportUi by controller.exportUi.collectAsState()
    val reduceMotion = rememberReducedMotion()

    var selectedCourse by remember(initialCourseCode) { mutableStateOf(initialCourseCode.removeSuffix("_00")) }
    val inventory = remember(selectedCourse, packDir) { controller.inspectCourseInventory(selectedCourse) }
    val existingPreset = remember(initialPresetId, savedPresets) {
        initialPresetId?.let { id -> savedPresets.firstOrNull { it.id == id } }
    }

    var editingPresetId by remember(selectedCourse, existingPreset?.id) {
        mutableStateOf(existingPreset?.id ?: "user:${UUID.randomUUID()}")
    }
    var presetName by remember(selectedCourse, existingPreset?.id, strings.languageTag) {
        mutableStateOf(
            existingPreset?.name ?: strings.get("flow_editor_default_preset_name", strings.localizedName(selectedCourse, selectedCourse)),
        )
    }
    var steps by remember(selectedCourse, existingPreset?.id, inventory) {
        mutableStateOf(existingPreset?.steps ?: inventory?.standardMedleyTemplate().orEmpty())
    }
    var selectedOutro by remember(selectedCourse, existingPreset?.id, inventory) {
        mutableStateOf<Int?>(if (existingPreset != null) existingPreset.outroNumber else inventory?.outros?.firstOrNull()?.number)
    }
    var outroToNextPre by remember(selectedCourse, existingPreset?.id) { mutableStateOf(existingPreset?.outroToNextPre ?: true) }
    var fadeOutSeconds by remember(selectedCourse, existingPreset?.id) { mutableIntStateOf((existingPreset?.fadeOutMs ?: 5000) / 1000) }
    var expandedWaveformStep by remember(selectedCourse) { mutableStateOf<Int?>(0) }
    var exportedJsonDialogText by remember { mutableStateOf<String?>(null) }

    val availableOutros = remember(inventory, steps) {
        inventory?.availableOutrosForTail(steps).orEmpty()
    }
    LaunchedEffect(availableOutros) {
        if (selectedOutro != null && availableOutros.none { it.number == selectedOutro }) {
            selectedOutro = availableOutros.firstOrNull()?.number
        }
    }

    val coursePresetsForSelected = remember(savedPresets, selectedCourse) {
        savedPresets.filter { it.courseCode.equals(selectedCourse, ignoreCase = true) }
    }

    fun buildCurrentPreset(): CoursePreset = CoursePreset(
        id = editingPresetId,
        courseCode = selectedCourse,
        name = presetName.ifBlank { strings.get("flow_editor_default_preset_name", strings.localizedName(selectedCourse)) },
        steps = steps,
        outroNumber = selectedOutro,
        fadeOutMs = if (selectedOutro == null) fadeOutSeconds * 1000 else 0,
        outroToNextPre = outroToNextPre,
        updatedAtEpochMs = System.currentTimeMillis(),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Header & Course Selector + Actions
        val estimatedTotalFrames = remember(inventory, steps, selectedOutro) {
            if (inventory == null) 0L
            else {
                val stepFrames = steps.sumOf { st ->
                    val part = inventory.part(st.roleKey) ?: return@sumOf 0L
                    val exitF = st.exitFrame ?: part.defaultExitFrame
                    val ls = part.loopStart
                    val le = part.loopEnd
                    if (part.supportsLoop && ls != null && le != null && le > ls && st.loopCount > 0) {
                        exitF + (le - ls) * st.loopCount
                    } else {
                        exitF
                    }
                }
                val outroFrames = selectedOutro?.let { n -> inventory.outros.firstOrNull { it.number == n }?.frames } ?: 0L
                stepFrames + outroFrames
            }
        }
        MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
            MkwSectionHeader(
                title = str("flow_editor_title"),
                subtitle = if (inventory != null) {
                    str(
                        "flow_editor_timeline_total",
                        EngineSnapshot.formatPosition(estimatedTotalFrames, inventory.sampleRate),
                        steps.size,
                    )
                } else {
                    dstr("flow_need_pack")
                },
                action = {
                    MkwSecondaryButton(
                        text = str("flow_editor_export_button"),
                        size = MkwButtonSize.Compact,
                        leadingIcon = Icons.Rounded.Code,
                        enabled = inventory != null && steps.isNotEmpty(),
                        onClick = {
                            val json = controller.exportPresetConfigJson(buildCurrentPreset())
                            if (json != null) {
                                exportedJsonDialogText = json
                            }
                        },
                    )
                    MkwRoseButton(
                        text = str("flow_editor_audition_step"),
                        size = MkwButtonSize.Compact,
                        leadingIcon = Icons.Rounded.PlayArrow,
                        enabled = inventory != null && steps.isNotEmpty(),
                        onClick = { controller.previewCustomFlow(buildCurrentPreset()) },
                    )
                    MkwPrimaryButton(
                        text = str("flow_editor_save"),
                        size = MkwButtonSize.Compact,
                        leadingIcon = Icons.Rounded.Save,
                        enabled = inventory != null && steps.isNotEmpty(),
                        onClick = { controller.saveCoursePreset(buildCurrentPreset()) },
                    )
                },
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PackOrVectorArtwork(
                    packDir = packDir,
                    packCandidates = DesktopArtworkCache.mapStagePinCandidates(selectedCourse),
                    vectorName = DesktopArtworkCache.stageVectorName(selectedCourse),
                    contentDescription = strings.localizedName(selectedCourse, selectedCourse),
                    modifier = Modifier.size(48.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    MkwSelectorRow(
                        label = dstr("flow_choose_course"),
                        selectedLabel = strings.localizedName(selectedCourse, selectedCourse),
                        sheetTitle = dstr("flow_choose_course"),
                        options = courses.map { c ->
                            MkwSelectionOption(
                                value = c.code,
                                label = strings.localizedName(c.code, c.code),
                                subtitle = if (c.hasPackAudio) dstr("medleys_count", c.medleys.size) else str("interactive_audio_missing"),
                                selected = c.code.equals(selectedCourse, ignoreCase = true),
                                enabled = c.hasPackAudio,
                            )
                        },
                        selectedValue = selectedCourse,
                        onSelect = { code -> selectedCourse = code },
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    MkwTextField(
                        value = presetName,
                        onValueChange = { presetName = it },
                        placeholder = str("flow_editor_name_label"),
                    )
                }
            }

            if (inventory != null) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = str("flow_editor_templates_title"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MkwKitTokens.Palette.inkSecondary,
                    )
                    MkwFilterPill(
                        label = str("flow_editor_template_standard"),
                        selected = false,
                        onClick = { steps = inventory.standardMedleyTemplate() },
                    )
                    MkwFilterPill(
                        label = str("flow_editor_template_fast"),
                        selected = false,
                        onClick = { steps = inventory.fastRaceTemplate() },
                    )
                }
            }
        }

        if (inventory == null) {
            MkwInsetBox(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                Text(
                    text = dstr("flow_need_pack"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            }
        } else {
            // 2. Saved Custom Presets for Selected Course (only render card when saved presets exist to keep timeline above the fold)
            if (coursePresetsForSelected.isNotEmpty()) {
                MkwCard(tone = MkwSurfaceTone.White, contentPadding = PaddingValues(14.dp)) {
                    MkwSectionHeader(title = dstr("flow_saved_presets"))
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        coursePresetsForSelected.forEach { preset ->
                            Surface(
                                shape = MkwKitTokens.Shape.control,
                                color = MkwKitTokens.Palette.card,
                                border = BorderStroke(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.hairline),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MkwKitTokens.Palette.ink,
                                        modifier = Modifier
                                            .clickable {
                                                editingPresetId = preset.id
                                                presetName = preset.name
                                                steps = preset.steps
                                                selectedOutro = preset.outroNumber
                                                outroToNextPre = preset.outroToNextPre
                                                fadeOutSeconds = (preset.fadeOutMs / 1000).coerceIn(0, 15)
                                            }
                                            .pointerHoverIcon(PointerIcon.Hand),
                                    )
                                    MkwIconButton(
                                        icon = Icons.Rounded.PlayArrow,
                                        contentDescription = str("flow_editor_audition_step"),
                                        visualSize = 26.dp,
                                        iconSize = 15.dp,
                                        tone = MkwIconButtonTone.Rose,
                                        onClick = { controller.previewCustomFlow(preset) },
                                    )
                                    MkwIconButton(
                                        icon = Icons.Rounded.DeleteOutline,
                                        contentDescription = str("preset_delete"),
                                        visualSize = 26.dp,
                                        iconSize = 15.dp,
                                        tintOverride = MkwKitTokens.Palette.danger,
                                        onClick = { controller.deleteCoursePreset(preset.id) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Playback Sequence Step Timeline + Exit Cues + Seam Preview + BWAV Waveform
            MkwCard(tone = MkwSurfaceTone.Porcelain, contentPadding = PaddingValues(18.dp)) {
                MkwSectionHeader(title = str("flow_editor_steps_title"))
                Spacer(Modifier.height(8.dp))

                if (steps.isEmpty()) {
                    Text(
                        text = str("flow_editor_no_steps"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MkwKitTokens.Palette.inkSecondary,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    steps.forEachIndexed { idx, step ->
                        val part = inventory.part(step.roleKey)
                        val waveExpanded = expandedWaveformStep == idx

                        MkwCard(tone = MkwSurfaceTone.White, contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                MkwBadge(text = dstr("flow_step_index_fmt", idx + 1), tone = MkwBadgeTone.Crimson)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stageText(step.roleKey, selectedCourse),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MkwKitTokens.Palette.ink,
                                    )
                                    if (part != null) {
                                        val durationTxt = EngineSnapshot.formatPosition(part.frames, part.sampleRate)
                                        Text(
                                            text = if (part.isBridgeLocked) {
                                                str("flow_editor_bridge_locked")
                                            } else {
                                                "$durationTxt · ${str("flow_editor_snap_markers", part.exitCandidates.size)}"
                                            },
                                            style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                            color = MkwKitTokens.Palette.inkSecondary,
                                        )
                                    }
                                }

                                // Loop Counter
                                if (part?.supportsLoop == true) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        MkwIconButton(
                                            icon = Icons.Rounded.Remove,
                                            contentDescription = str("flow_editor_loop_decrease"),
                                            visualSize = 28.dp,
                                            iconSize = 15.dp,
                                            tone = MkwIconButtonTone.Bordered,
                                            enabled = step.loopCount > 0,
                                            onClick = {
                                                steps = steps.mapIndexed { i, s ->
                                                    if (i == idx) s.copy(loopCount = (s.loopCount - 1).coerceAtLeast(0)) else s
                                                }
                                            },
                                        )
                                        MkwBadge(
                                            text = str("flow_editor_loop_count", step.loopCount),
                                            tone = MkwBadgeTone.Neutral,
                                        )
                                        MkwIconButton(
                                            icon = Icons.Rounded.Add,
                                            contentDescription = str("flow_editor_loop_increase"),
                                            visualSize = 28.dp,
                                            iconSize = 15.dp,
                                            tone = MkwIconButtonTone.Bordered,
                                            enabled = step.loopCount < 8,
                                            onClick = {
                                                steps = steps.mapIndexed { i, s ->
                                                    if (i == idx) s.copy(loopCount = (s.loopCount + 1).coerceAtMost(8)) else s
                                                }
                                            },
                                        )
                                    }
                                }

                                // Waveform Toggle
                                if (part != null && !part.isBridgeLocked) {
                                    MkwFilterPill(
                                        label = if (waveExpanded) str("flow_editor_waveform_hide") else str("flow_editor_waveform_show"),
                                        selected = waveExpanded,
                                        leadingIcon = Icons.Rounded.GraphicEq,
                                        onClick = { expandedWaveformStep = if (waveExpanded) null else idx },
                                    )
                                }

                                // Reorder / Remove controls
                                MkwIconButton(
                                    icon = Icons.Rounded.ArrowUpward,
                                    contentDescription = str("flow_editor_move_up"),
                                    visualSize = 28.dp,
                                    iconSize = 16.dp,
                                    enabled = idx > 0,
                                    onClick = {
                                        val mutable = steps.toMutableList()
                                        val item = mutable.removeAt(idx)
                                        mutable.add(idx - 1, item)
                                        steps = mutable
                                    },
                                )
                                MkwIconButton(
                                    icon = Icons.Rounded.ArrowDownward,
                                    contentDescription = str("flow_editor_move_down"),
                                    visualSize = 28.dp,
                                    iconSize = 16.dp,
                                    enabled = idx < steps.lastIndex,
                                    onClick = {
                                        val mutable = steps.toMutableList()
                                        val item = mutable.removeAt(idx)
                                        mutable.add(idx + 1, item)
                                        steps = mutable
                                    },
                                )
                                MkwIconButton(
                                    icon = Icons.Rounded.DeleteOutline,
                                    contentDescription = str("flow_editor_remove"),
                                    visualSize = 28.dp,
                                    iconSize = 16.dp,
                                    tintOverride = MkwKitTokens.Palette.danger,
                                    onClick = {
                                        steps = steps.filterIndexed { i, _ -> i != idx }
                                        if (expandedWaveformStep == idx) expandedWaveformStep = null
                                    },
                                )
                            }

                            // Per-Step Verified Exit Cue Selector
                            if (part != null && !part.isBridgeLocked && part.exitCandidates.isNotEmpty()) {
                                val selectedExitLabel = step.exitFrame?.let { f ->
                                    part.exitCandidates.firstOrNull { it.frame == f }?.label
                                        ?: EngineSnapshot.formatPosition(f, part.sampleRate)
                                } ?: dstr("flow_exit_auto")

                                Spacer(Modifier.height(6.dp))
                                MkwSelectorRow(
                                    label = str("flow_editor_exit_cue"),
                                    selectedLabel = selectedExitLabel,
                                    sheetTitle = "${stageText(step.roleKey, selectedCourse)} · ${str("flow_editor_exit_cue")}",
                                    compact = true,
                                    options = part.exitCandidates.map { cand ->
                                        MkwSelectionOption(
                                            value = cand.frame,
                                            label = cand.label,
                                            selected = step.exitFrame == cand.frame,
                                        )
                                    },
                                    selectedValue = step.exitFrame ?: part.defaultExitFrame,
                                    onSelect = { chosenFrame ->
                                        steps = steps.mapIndexed { i, s ->
                                            if (i == idx) s.copy(exitFrame = chosenFrame) else s
                                        }
                                    },
                                )
                            }

                            // Expandable Real BWAV Waveform Canvas with Verified Exit Markers!
                            AnimatedVisibility(
                                visible = waveExpanded && part != null,
                                enter = MkwMotion.panelEnter(reduceMotion),
                                exit = MkwMotion.panelExit(reduceMotion),
                            ) {
                                if (part != null) {
                                    StepWaveformPanel(
                                        controller = controller,
                                        part = part,
                                        selectedExitFrame = step.exitFrame ?: part.defaultExitFrame,
                                        onSelectExitFrame = { newFrame ->
                                            steps = steps.mapIndexed { i, s ->
                                                if (i == idx) s.copy(exitFrame = newFrame) else s
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        // Boundary Seam Preview Bar between Step idx and Step idx + 1 (or Outro)
                        val hasBoundaryAfter = idx < steps.lastIndex || (idx == steps.lastIndex && selectedOutro != null)
                        if (hasBoundaryAfter) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MkwDivider(modifier = Modifier.weight(1f))
                                MkwGhostButton(
                                    text = str("flow_editor_preview_seam"),
                                    leadingIcon = Icons.Rounded.PlayArrow,
                                    onClick = { controller.previewFlowSeam(buildCurrentPreset(), idx) },
                                )
                                MkwDivider(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Legal Next Section Pills (strictly verified transitions!)
                val nextRoles = remember(inventory, steps) { inventory.allowedNextRoles(steps) }
                Spacer(Modifier.height(10.dp))
                MkwDivider()
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (nextRoles.isNotEmpty()) str("flow_editor_next_event_title") else str("flow_editor_no_next_event"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
                if (nextRoles.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        nextRoles.forEach { role ->
                            MkwRoseButton(
                                text = "+ ${stageText(role, selectedCourse)}",
                                size = MkwButtonSize.Compact,
                                onClick = {
                                    val p = inventory.part(role)
                                    steps = steps + FlowStep(
                                        roleKey = role,
                                        loopCount = if (p?.supportsLoop == true) 1 else 0,
                                        exitFrame = if (p?.isBridgeLocked == true) null else p?.defaultExitFrame,
                                    )
                                },
                            )
                        }
                    }
                }
            }

            // 4. Ending Outro, Handover, Fadeout & Offline Lossless WAV Render
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                MkwCard(
                    modifier = Modifier.weight(1f),
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    MkwSectionHeader(title = str("flow_editor_outro_and_fade_title"))
                    Spacer(Modifier.height(6.dp))

                    val outroLabel = selectedOutro?.let { str("flow_editor_outro_item", it) }
                        ?: str("flow_editor_outro_none_fade", fadeOutSeconds)
                    MkwSelectorRow(
                        label = str("flow_editor_outro_title"),
                        selectedLabel = outroLabel,
                        sheetTitle = str("flow_editor_outro_title"),
                        options = buildList {
                            add(
                                MkwSelectionOption(
                                    value = -1,
                                    label = str("flow_editor_outro_none_fade", fadeOutSeconds),
                                    selected = selectedOutro == null,
                                ),
                            )
                            availableOutros.forEach { o ->
                                add(
                                    MkwSelectionOption(
                                        value = o.number,
                                        label = str("flow_editor_outro_item", o.number),
                                        subtitle = if (o.supportsNativeHandover) str("flow_editor_outro_native_ready") else null,
                                        selected = selectedOutro == o.number,
                                    ),
                                )
                            }
                        },
                        selectedValue = selectedOutro ?: -1,
                        onSelect = { v -> selectedOutro = if (v < 0) null else v },
                    )

                    Spacer(Modifier.height(8.dp))
                    if (selectedOutro != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = dstr("flow_outro_handover_switch"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MkwKitTokens.Palette.ink,
                                modifier = Modifier.weight(1f),
                            )
                            MkwSwitch(checked = outroToNextPre, onCheckedChange = { outroToNextPre = it })
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(str("flow_editor_outro_none_fade", fadeOutSeconds), style = MaterialTheme.typography.labelLarge)
                            Text(
                                dstr("flow_fadeout_sec_fmt", fadeOutSeconds),
                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge),
                                color = MkwKitTokens.Palette.crimson,
                            )
                        }
                        MkwSlider(
                            value = fadeOutSeconds.toFloat(),
                            valueRange = 0f..15f,
                            steps = 14,
                            onValueChange = { fadeOutSeconds = it.toInt().coerceIn(0, 15) },
                        )
                    }
                }

                // Offline Lossless WAV Render Card
                MkwCard(
                    modifier = Modifier.weight(1f),
                    tone = MkwSurfaceTone.Porcelain,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    MkwSectionHeader(
                        title = dstr("export_wav"),
                        subtitle = str("flow_render_format_summary_fmt", inventory.sampleRate / 1000, strings.localizedName(selectedCourse)),
                    )
                    Spacer(Modifier.height(10.dp))

                    if (exportUi.busy) {
                        Text(
                            text = str("flow_render_button_progress_fmt", (exportUi.fraction * 100f).toInt()),
                            style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge),
                            color = MkwKitTokens.Palette.crimson,
                        )
                        SmoothProgressIndicator(progress = exportUi.fraction, modifier = Modifier.fillMaxWidth())
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            MkwPrimaryButton(
                                text = str("flow_render_start"),
                                leadingIcon = Icons.Rounded.AudioFile,
                                enabled = steps.isNotEmpty(),
                                onClick = {
                                    val safeName = "${selectedCourse}_custom_flow.wav"
                                    val target = DesktopOsBridge.chooseSaveFile(strings.desktop("export_wav"), safeName)
                                    if (target != null) {
                                        controller.exportPresetToWav(buildCurrentPreset(), target)
                                    }
                                },
                            )
                            exportUi.outputFile?.let { outFile ->
                                MkwSecondaryButton(
                                    text = dstr("reveal_in_explorer"),
                                    leadingIcon = Icons.Rounded.FolderOpen,
                                    onClick = { DesktopOsBridge.revealInFileManager(outFile) },
                                )
                            }
                        }
                    }

                    exportUi.outputFile?.let { outFile ->
                        Text(
                            text = "${str("flow_render_output_path_label")}: ${outFile.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MkwKitTokens.Palette.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    exportUi.error?.let { err ->
                        Text(
                            text = "${str("flow_render_error_title")}: $err",
                            style = MaterialTheme.typography.labelSmall,
                            color = MkwKitTokens.Palette.danger,
                        )
                    }
                }
            }
        }
    }

    // Export Flow Configuration JSON Dialog
    exportedJsonDialogText?.let { jsonText ->
        MkwDialog(
            onDismissRequest = { exportedJsonDialogText = null },
            title = str("flow_editor_export_title"),
            dismissButton = {
                MkwSecondaryButton(
                    text = str("flow_editor_export_copy"),
                    size = MkwButtonSize.Compact,
                    leadingIcon = Icons.Rounded.ContentCopy,
                    onClick = { DesktopOsBridge.copyToClipboard(jsonText) },
                )
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MkwPrimaryButton(
                        text = str("flow_editor_export_save_file"),
                        size = MkwButtonSize.Compact,
                        onClick = {
                            val file = DesktopOsBridge.chooseSaveFile(
                                title = strings.get("flow_editor_export_title"),
                                defaultFileName = "${selectedCourse}_flow.json",
                            )
                            if (file != null) {
                                runCatching { file.writeText(jsonText, Charsets.UTF_8) }
                                DesktopOsBridge.revealInFileManager(file)
                            }
                            exportedJsonDialogText = null
                        },
                    )
                    MkwGhostButton(text = str("interactive_close"), onClick = { exportedJsonDialogText = null })
                }
            },
        ) {
            MkwInsetBox(modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp)) {
                Text(
                    text = jsonText,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = MkwKitTokens.Palette.ink,
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                )
            }
        }
    }
}

@Composable
private fun StepWaveformPanel(
    controller: DesktopPlayerController,
    part: CourseFlowRecipeBuilder.StagePartInfo,
    selectedExitFrame: Long,
    onSelectExitFrame: (Long) -> Unit,
) {
    var peaks by remember(part.digest) { mutableStateOf<BwavWaveformExtractor.WaveformPeaks?>(null) }
    var loaded by remember(part.digest) { mutableStateOf(false) }

    LaunchedEffect(part.digest) {
        peaks = withContext(Dispatchers.IO) { controller.extractWaveformPeaks(part.digest) }
        loaded = true
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = dstr("flow_waveform_title"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MkwKitTokens.Palette.inkSecondary,
            )
            Text(
                text = str("flow_editor_waveform_hint"),
                style = MaterialTheme.typography.labelSmall,
                color = MkwKitTokens.Palette.inkSecondary,
            )
        }

        val currentPeaks = peaks
        if (loaded && currentPeaks == null) {
            MkwInsetBox(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = str("flow_editor_waveform_unavailable"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
            }
        } else {
            val accentCol = MkwKitTokens.Palette.crimson
            val loopCol = MkwKitTokens.Palette.rose
            val waveCol = MkwKitTokens.Palette.ink.copy(alpha = 0.55f)
            val tickCol = MkwKitTokens.Palette.outlineInk.copy(alpha = 0.45f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(MkwKitTokens.Shape.control)
                    .background(MkwKitTokens.Palette.inset)
                    .border(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.hairline, MkwKitTokens.Shape.control)
                    .pointerHoverIcon(PointerIcon.Hand)
                    .pointerInput(part.exitCandidates, part.frames) {
                        detectTapGestures { offset ->
                            val frac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                            val targetFrame = (frac * part.frames).toLong()
                            val nearest = part.exitCandidates.minByOrNull { abs(it.frame - targetFrame) }
                            if (nearest != null) onSelectExitFrame(nearest.frame)
                        }
                    },
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 6.dp)) {
                    val total = part.frames.coerceAtLeast(1L).toFloat()

                    // Loop Region Highlight
                    val ls = part.loopStart
                    val le = part.loopEnd
                    if (ls != null && le != null && le > ls) {
                        val lx0 = (ls / total) * size.width
                        val lx1 = (le / total) * size.width
                        drawRect(
                            color = loopCol.copy(alpha = 0.55f),
                            topLeft = Offset(lx0, 0f),
                            size = Size((lx1 - lx0).coerceAtLeast(1f), size.height),
                        )
                    }

                    // Waveform Min/Max Bars
                    val midY = size.height / 2f
                    if (currentPeaks != null && currentPeaks.bucketCount > 0) {
                        val count = currentPeaks.bucketCount
                        val stepX = size.width / count.toFloat()
                        for (i in 0 until count) {
                            val x = i * stepX
                            val hi = (currentPeaks.maxPeaks[i].coerceIn(0f, 1f)) * (size.height * 0.44f)
                            val lo = (abs(currentPeaks.minPeaks[i]).coerceIn(0f, 1f)) * (size.height * 0.44f)
                            drawLine(
                                color = waveCol,
                                start = Offset(x, midY - hi),
                                end = Offset(x, midY + lo),
                                strokeWidth = maxOf(1f, stepX * 0.72f),
                                cap = StrokeCap.Round,
                            )
                        }
                    }

                    // Verified Exit Candidate Ticks
                    part.exitCandidates.forEach { cand ->
                        val cx = (cand.frame / total) * size.width
                        drawLine(
                            color = tickCol,
                            start = Offset(cx, size.height * 0.78f),
                            end = Offset(cx, size.height),
                            strokeWidth = 1.5f,
                        )
                    }

                    // Selected Exit Marker Handle
                    val selX = (selectedExitFrame.coerceIn(0L, part.frames) / total) * size.width
                    drawLine(
                        color = accentCol,
                        start = Offset(selX, 0f),
                        end = Offset(selX, size.height),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(color = accentCol, radius = 5f, center = Offset(selX, 6f))
                }
            }
        }
    }
}
