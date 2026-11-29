package com.mylittleblover.mkwplayer.desktop.ui.kit

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.mylittleblover.mkwplayer.desktop.i18n.str
import kotlinx.coroutines.delay

data class MkwSelectionOption<T>(
    val value: T,
    val label: String,
    val subtitle: String? = null,
    val selected: Boolean = false,
    val enabled: Boolean = true,
)

/**
 * Signature MKW selector row (`14.dp` porcelain box + `1.dp` hairline border + soft rose value
 * pill) opening a clean porcelain [MkwDialog] populated with [MkwOptionRow] + [MkwRadioMark] items.
 */
@Composable
fun <T> MkwSelectorRow(
    label: String,
    selectedLabel: String,
    sheetTitle: String,
    options: List<MkwSelectionOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    sheetSubtitle: String? = null,
    selectedValue: T? = null,
    enabled: Boolean = true,
    compact: Boolean = false,
    showSelectionRadio: Boolean = true,
) {
    var open by remember(sheetTitle) { mutableStateOf(false) }
    LaunchedEffect(enabled) { if (!enabled) open = false }
    val (pressMod, interactionSource) = rememberPressScale(pressedScale = 0.985f)
    val hovered by interactionSource.collectIsHoveredAsState()

    Surface(
        onClick = { if (enabled) open = true },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = MkwKitTokens.Shape.control,
        color = if (hovered && enabled) MkwKitTokens.Palette.track else MkwKitTokens.Palette.card,
        tonalElevation = 0.dp,
        border = BorderStroke(MkwKitTokens.Stroke.border, MkwKitTokens.Palette.hairline),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (compact) 42.dp else 48.dp)
            .hoverable(interactionSource, enabled = enabled)
            .then(if (enabled) pressMod else Modifier)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 7.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MkwKitTokens.Palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Surface(
                modifier = Modifier.widthIn(max = 260.dp),
                shape = MkwKitTokens.Shape.pill,
                color = if (enabled) MkwKitTokens.Palette.rose else MkwKitTokens.Palette.trackStrong,
                border = if (enabled) {
                    BorderStroke(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.crimson.copy(alpha = 0.25f))
                } else null,
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (enabled) MkwKitTokens.Palette.crimsonDeep else MkwKitTokens.Palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (enabled) MkwKitTokens.Palette.crimsonDeep else MkwKitTokens.Palette.inkSecondary,
                    )
                }
            }
        }
    }

    if (open && enabled) {
        MkwDialog(
            onDismissRequest = { open = false },
            title = sheetTitle,
            confirmButton = {
                MkwGhostButton(
                    text = str("interactive_close"),
                    onClick = { open = false },
                )
            },
        ) {
            if (!sheetSubtitle.isNullOrBlank()) {
                Text(
                    text = sheetSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MkwKitTokens.Palette.inkSecondary,
                )
                Spacer(Modifier.height(4.dp))
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState())
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                options.forEach { option ->
                    val isSelected = option.selected || (selectedValue != null && option.value == selectedValue)
                    MkwOptionRow(
                        headline = option.label,
                        supporting = option.subtitle,
                        selected = isSelected,
                        enabled = option.enabled,
                        role = if (showSelectionRadio) Role.RadioButton else Role.Button,
                        onClick = {
                            open = false
                            if (!showSelectionRadio || !isSelected) onSelect(option.value)
                        },
                        trailing = if (showSelectionRadio) {
                            {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = MkwKitTokens.Palette.crimson,
                                    )
                                } else {
                                    MkwRadioMark(selected = false, enabled = option.enabled)
                                }
                            }
                        } else null,
                    )
                }
            }
        }
    }
}

/**
 * Custom porcelain modal dialog matching [MkwCard] geometry and [MkwButton] actions.
 */
@Composable
fun MkwDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    dismissButton: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = modifier.widthIn(min = 360.dp, max = 520.dp).padding(horizontal = 24.dp),
            shape = MkwKitTokens.Shape.dialog,
            color = MkwKitTokens.Palette.ground,
            tonalElevation = 0.dp,
            shadowElevation = 10.dp,
            border = BorderStroke(MkwKitTokens.Stroke.border, MkwKitTokens.Palette.hairline),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(MkwKitTokens.Spacing.xl),
                verticalArrangement = Arrangement.spacedBy(MkwKitTokens.Spacing.sm),
            ) {
                if (icon != null) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        icon()
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MkwKitTokens.Palette.ink,
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MkwKitTokens.Spacing.xs),
                    content = content,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (dismissButton != null) dismissButton()
                    confirmButton()
                }
            }
        }
    }
}

/** Crisp white hairline-bordered overflow / context menu. */
@Composable
fun MkwDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier
            .background(MkwKitTokens.Palette.ground, MkwKitTokens.Shape.card)
            .border(MkwKitTokens.Stroke.border, MkwKitTokens.Palette.hairline, MkwKitTokens.Shape.card),
        content = content,
    )
}

/** Unified popup item inside [MkwDropdownMenu]. */
@Composable
fun MkwDropdownItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val src = remember { MutableInteractionSource() }
    val hovered by src.collectIsHoveredAsState()
    val tint = when {
        !enabled -> MkwKitTokens.Palette.inkSecondary.copy(alpha = 0.4f)
        destructive -> MkwKitTokens.Palette.danger
        else -> MkwKitTokens.Palette.ink
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clip(MkwKitTokens.Shape.control)
            .background(if (hovered && enabled) MkwKitTokens.Palette.track else Color.Transparent)
            .hoverable(src, enabled = enabled)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .pointerHoverIcon(if (enabled) PointerIcon.Hand else PointerIcon.Default)
            .heightIn(min = 38.dp)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp), tint = tint)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Spring-sliding porcelain segmented bar (`AppMotion.snapDpSpring` white thumb pill).
 */
@Composable
fun <T> MkwSegmentedBar(
    items: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val reduceMotion = rememberReducedMotion()
    val selectedIdx = items.indexOf(selected).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .clip(MkwKitTokens.Shape.control)
            .background(MkwKitTokens.Palette.inset)
            .border(MkwKitTokens.Stroke.border, MkwKitTokens.Palette.hairline, MkwKitTokens.Shape.control)
            .padding(3.dp)
            .selectableGroup(),
    ) {
        val segmentWidth = maxWidth / items.size
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIdx,
            animationSpec = if (reduceMotion) tween(0) else AppMotion.snapDpSpring,
            label = "mkw-segment-thumb",
        )
        Surface(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .heightIn(min = 34.dp),
            shape = MkwKitTokens.Shape.thumb,
            color = MkwKitTokens.Palette.ground,
            tonalElevation = 0.dp,
            shadowElevation = 1.dp,
            border = BorderStroke(MkwKitTokens.Stroke.hairline, MkwKitTokens.Palette.hairline),
            content = {},
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            items.forEach { item ->
                val isSelected = item == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 34.dp)
                        .clip(MkwKitTokens.Shape.thumb)
                        .clickable(role = Role.Tab) { onSelect(item) }
                        .pointerHoverIcon(PointerIcon.Hand)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = labelOf(item),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) MkwKitTokens.Palette.ink else MkwKitTokens.Palette.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// ---- Desktop Ergonomics Helpers (Tooltips, Keycaps, SearchField, Time Formatter) ----

@Stable
class DesktopTooltipGroupState {
    var lastHiddenAtMs by mutableLongStateOf(0L)
    var activeOwnerId by mutableStateOf<Any?>(null)

    fun isWarm(nowMs: Long = System.currentTimeMillis()): Boolean =
        activeOwnerId != null || (nowMs - lastHiddenAtMs) <= 650L
}

val LocalTooltipGroup = compositionLocalOf { DesktopTooltipGroupState() }

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DesktopTooltip(
    text: String,
    shortcut: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val group = LocalTooltipGroup.current
    val ownerId = remember { Any() }
    var hovered by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(hovered) {
        if (hovered) {
            if (group.isWarm()) {
                group.activeOwnerId = ownerId
                visible = true
            } else {
                delay(400L)
                if (hovered) {
                    group.activeOwnerId = ownerId
                    visible = true
                }
            }
        } else {
            if (visible) {
                visible = false
                if (group.activeOwnerId === ownerId) {
                    group.activeOwnerId = null
                    group.lastHiddenAtMs = System.currentTimeMillis()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false },
    ) {
        content()
        if (visible && text.isNotBlank()) {
            Popup(
                alignment = Alignment.TopCenter,
                offset = IntOffset(0, -38),
                properties = PopupProperties(focusable = false),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MkwKitTokens.Palette.ink,
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                        )
                        if (!shortcut.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(MkwKitTokens.Shape.keycap)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = shortcut,
                                    style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DesktopKeycap(
    label: String,
    active: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(MkwKitTokens.Shape.keycap)
            .background(if (active) MkwKitTokens.Palette.rose else MkwKitTokens.Palette.inset)
            .border(
                width = 1.dp,
                color = if (active) MkwKitTokens.Palette.crimson.copy(alpha = 0.45f) else MkwKitTokens.Palette.hairline,
                shape = MkwKitTokens.Shape.keycap,
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MkwKitTokens.tabular(MaterialTheme.typography.labelSmall),
            fontWeight = FontWeight.SemiBold,
            color = if (active) MkwKitTokens.Palette.crimsonDeep else MkwKitTokens.Palette.inkSecondary,
            fontSize = 10.sp,
        )
    }
}

@Composable
fun DesktopSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    shortcutHint: String = "Ctrl+F",
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(MkwKitTokens.Shape.control)
            .background(MkwKitTokens.Palette.inset)
            .border(MkwKitTokens.Stroke.border, MkwKitTokens.Palette.hairline, MkwKitTokens.Shape.control)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Rounded.Search, null, Modifier.size(16.dp), tint = MkwKitTokens.Palette.inkSecondary)
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MkwKitTokens.Palette.outlineInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MkwKitTokens.Palette.ink),
                cursorBrush = SolidColor(MkwKitTokens.Palette.crimson),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = str("map_edit_clear"),
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .clickable { onValueChange("") }
                    .pointerHoverIcon(PointerIcon.Hand),
                tint = MkwKitTokens.Palette.inkSecondary,
            )
        } else if (shortcutHint.isNotBlank()) {
            DesktopKeycap(shortcutHint)
        }
    }
}

fun formatMillisMmSs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val m = totalSec / 60L
    val s = totalSec % 60L
    return "%d:%02d".format(m, s)
}

fun formatCountdownMs(ms: Long): String {
    val totalSec = ((ms.coerceAtLeast(0L) + 999L) / 1000L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) {
        "%d:%02d:%02d".format(h, m, s)
    } else {
        "%02d:%02d".format(m, s)
    }
}

fun formatCountdownIntegerSeconds(frames: Long, transportRate: Int): Int {
    val rate = transportRate.coerceAtLeast(1)
    if (frames <= 0L) return 1
    return kotlin.math.ceil(frames.toDouble() / rate.toDouble()).toInt().coerceAtLeast(1)
}
