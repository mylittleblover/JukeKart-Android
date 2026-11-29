package com.mylittleblover.mkwplayer.desktop.ui.unlock

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mylittleblover.mkwplayer.desktop.art.DesktopArtworkCache
import com.mylittleblover.mkwplayer.desktop.art.PackOrVectorArtwork
import com.mylittleblover.mkwplayer.desktop.i18n.str
import com.mylittleblover.mkwplayer.desktop.ui.kit.AppMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadge
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwBadgeTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwButtonSize
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwCard
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDialog
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwDivider
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwGhostButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwIconButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwKitTokens
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwMotion.directionalStep
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwOptionRow
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwPrimaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSecondaryButton
import com.mylittleblover.mkwplayer.desktop.ui.kit.MkwSurfaceTone
import com.mylittleblover.mkwplayer.desktop.ui.kit.SmoothProgressIndicator
import com.mylittleblover.mkwplayer.desktop.ui.kit.rememberReducedMotion
import com.mylittleblover.mkwplayer.desktop.unlock.DesktopSpecialCupQuiz
import com.mylittleblover.mkwplayer.unlock.SpecialCupUnlock
import java.io.File

data class DesktopRemainingCourseItem(
    val stageCode: String,
    val displayName: String,
    val listenedSeconds: Int = 0,
    val requiredSeconds: Int = SpecialCupUnlock.REQUIRED_SECONDS,
)

/**
 * Exact 1:1 Desktop port of Android's `PersistentUnlockCeremonyBanner` (non-dismissible until watched)
 * and Developer Options debug banner (dismissible when `onDismissDebug != null`).
 */
@Composable
fun DesktopPersistentUnlockCeremonyBanner(
    visible: Boolean,
    onEnterCeremony: () -> Unit,
    onDismissDebug: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = rememberReducedMotion()
    AnimatedVisibility(
        visible = visible,
        enter = if (reducedMotion) {
            fadeIn(tween(100))
        } else {
            expandVertically(
                animationSpec = tween(180, easing = AppMotion.easeOut),
                expandFrom = Alignment.Top,
            ) + fadeIn(tween(150, easing = AppMotion.easeOut))
        },
        exit = if (reducedMotion) {
            fadeOut(tween(90))
        } else {
            shrinkVertically(
                animationSpec = tween(140, easing = AppMotion.easeOut),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(tween(120, easing = AppMotion.easeOut))
        },
        modifier = modifier,
    ) {
        Surface(
            color = MkwKitTokens.Palette.rose,
            contentColor = MkwKitTokens.Palette.crimsonDeep,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MkwKitTokens.Palette.crimson,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = str("unlock_mystery_banner_title"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MkwKitTokens.Palette.crimsonDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = str("unlock_mystery_banner_subtitle"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MkwKitTokens.Palette.crimsonDeep.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    MkwPrimaryButton(
                        text = str("unlock_mystery_banner_action"),
                        onClick = onEnterCeremony,
                        size = MkwButtonSize.Compact,
                    )
                    if (onDismissDebug != null) {
                        MkwIconButton(
                            icon = Icons.Rounded.Clear,
                            contentDescription = str("discovery_cancel"),
                            onClick = onDismissDebug,
                            visualSize = 32.dp,
                            iconSize = 18.dp,
                            tintOverride = MkwKitTokens.Palette.crimsonDeep,
                        )
                    }
                }
                MkwDivider(color = MkwKitTokens.Palette.crimson.copy(alpha = 0.18f))
            }
        }
    }
}

/**
 * Exact 1:1 Desktop port of Android's 2-column `LockedMysteryCourseDialog`:
 * - Left pane (`0.45f`): Remaining unplayed courses with real `stage_*.png` icons, listened seconds, click-to-listen
 * - Right pane (`0.55f`): 10-question Special Cup Knowledge Quiz with progress bar, shake feedback, and Enter Ceremony CTA
 */
@Composable
fun DesktopLockedMysteryCourseDialog(
    visible: Boolean,
    packDir: File?,
    completedCount: Int,
    totalCount: Int,
    remainingCourses: List<DesktopRemainingCourseItem>,
    ceremonyReady: Boolean,
    onDismiss: () -> Unit,
    onCourseClick: (String) -> Unit,
    onQuizPassedAndStartCeremony: () -> Unit,
) {
    if (!visible) return

    val reducedMotion = rememberReducedMotion()
    var quizState by remember { mutableStateOf(DesktopSpecialCupQuiz.SessionState()) }
    var wrongAttemptNonce by remember { mutableIntStateOf(0) }

    val safeTotal = totalCount.coerceAtLeast(1)
    val safeCompleted = completedCount.coerceIn(0, safeTotal)
    val listenProgress = if (ceremonyReady || quizState.completed) {
        1f
    } else if (totalCount > 0) {
        (safeCompleted.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedListenProgress by animateFloatAsState(
        targetValue = listenProgress,
        animationSpec = tween(if (reducedMotion) 0 else 160, easing = AppMotion.easeOut),
        label = "mystery-progress-ring",
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 820.dp)
                .heightIn(max = 680.dp),
            shape = MkwKitTokens.Shape.dialog,
            color = MkwKitTokens.Palette.ground,
            tonalElevation = 0.dp,
            shadowElevation = 10.dp,
            border = BorderStroke(MkwKitTokens.Stroke.border, MkwKitTokens.Palette.hairline),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MkwKitTokens.Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(MkwKitTokens.Spacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DesktopListeningProgressRingBadge(
                        progress = animatedListenProgress,
                        ready = ceremonyReady || quizState.completed,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = str("mystery_dialog_title"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MkwKitTokens.Palette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (totalCount > 0) {
                            Text(
                                text = str("mystery_dialog_progress_fmt", safeCompleted, totalCount),
                                style = MkwKitTokens.tabular(MaterialTheme.typography.labelLarge),
                                fontWeight = FontWeight.SemiBold,
                                color = MkwKitTokens.Palette.crimson,
                            )
                        }
                    }
                    MkwIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = str("mystery_dialog_close"),
                        onClick = onDismiss,
                        visualSize = 36.dp,
                        iconSize = 20.dp,
                        tintOverride = MkwKitTokens.Palette.inkSecondary,
                    )
                }

                Text(
                    text = str("mystery_dialog_subtitle"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MkwKitTokens.Palette.inkSecondary,
                )

                MkwDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 360.dp, max = 470.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Left Pane: Remaining Unplayed Courses
                    Column(
                        modifier = Modifier.weight(0.45f).fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = str("mystery_dialog_remaining_header", remainingCourses.size),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MkwKitTokens.Palette.ink,
                        )
                        Text(
                            text = str("mystery_dialog_remaining_hint"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MkwKitTokens.Palette.inkSecondary,
                        )

                        if (remainingCourses.isEmpty() || ceremonyReady) {
                            MkwCard(
                                tone = MkwSurfaceTone.RoseTint,
                                selected = true,
                                shape = MkwKitTokens.Shape.control,
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MkwKitTokens.Palette.crimson,
                                    modifier = Modifier.size(28.dp),
                                )
                                Text(
                                    text = str("mystery_dialog_remaining_all_done"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MkwKitTokens.Palette.crimsonDeep,
                                )
                                Spacer(Modifier.height(4.dp))
                                MkwPrimaryButton(
                                    text = str("quiz_enter_ceremony_button"),
                                    onClick = onQuizPassedAndStartCeremony,
                                    leadingIcon = Icons.Rounded.AutoAwesome,
                                    size = MkwButtonSize.Compact,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                items(remainingCourses, key = { it.stageCode }) { item ->
                                    val progressLabel = if (item.listenedSeconds > 0) {
                                        str(
                                            "mystery_dialog_course_seconds_fmt",
                                            item.listenedSeconds.coerceAtMost(item.requiredSeconds),
                                            item.requiredSeconds,
                                        )
                                    } else {
                                        str("mystery_dialog_course_unheard")
                                    }
                                    MkwCard(
                                        tone = MkwSurfaceTone.Porcelain,
                                        shape = MkwKitTokens.Shape.control,
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        MkwOptionRow(
                                            headline = item.displayName,
                                            supporting = progressLabel,
                                            onClick = { onCourseClick(item.stageCode) },
                                            leading = {
                                                PackOrVectorArtwork(
                                                    packDir = packDir,
                                                    packCandidates = DesktopArtworkCache.mapStagePinCandidates(item.stageCode),
                                                    vectorName = DesktopArtworkCache.stageVectorName(item.stageCode),
                                                    fallbackIcon = Icons.Rounded.MusicNote,
                                                    fallbackTint = if (item.listenedSeconds > 0) MkwKitTokens.Palette.crimson else MkwKitTokens.Palette.inkSecondary,
                                                    modifier = Modifier.size(28.dp),
                                                )
                                            },
                                            trailing = {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = null,
                                                    tint = MkwKitTokens.Palette.crimson,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(MkwKitTokens.Stroke.hairline)
                            .fillMaxHeight()
                            .background(MkwKitTokens.Palette.hairline),
                    )

                    // Right Pane: 10-Question Special Cup Knowledge Quiz
                    val showCongrats = quizState.completed || ceremonyReady
                    val stepKey = if (showCongrats) DesktopSpecialCupQuiz.questions.size else quizState.currentIndex

                    Column(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .animateContentSize(tween(160, easing = AppMotion.easeOut)),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = str("quiz_title"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MkwKitTokens.Palette.ink,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val curNum = if (quizState.completed) quizState.total else (quizState.currentIndex + 1).coerceIn(1, quizState.total)
                            MkwBadge(
                                text = str("quiz_progress_fmt", curNum, quizState.total),
                                tone = if (showCongrats) MkwBadgeTone.Crimson else MkwBadgeTone.Rose,
                            )
                        }

                        SmoothProgressIndicator(
                            progress = if (ceremonyReady) 1f else quizState.progressFraction,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        AnimatedContent(
                            targetState = stepKey,
                            transitionSpec = {
                                directionalStep(forward = true, reducedMotion = reducedMotion)
                            },
                            label = "special-cup-quiz-step",
                        ) { activeStep ->
                            if (activeStep >= DesktopSpecialCupQuiz.questions.size) {
                                MkwCard(
                                    tone = MkwSurfaceTone.RoseTint,
                                    selected = true,
                                    shape = MkwKitTokens.Shape.card,
                                    contentPadding = PaddingValues(18.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(MkwKitTokens.Palette.crimson),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = MkwKitTokens.Palette.ground,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                        Text(
                                            text = str("quiz_congrats_title"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MkwKitTokens.Palette.crimsonDeep,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            text = str(if (quizState.completed) "quiz_congrats_body" else "mystery_dialog_remaining_all_done"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MkwKitTokens.Palette.ink,
                                            textAlign = TextAlign.Center,
                                        )
                                        MkwPrimaryButton(
                                            text = str("quiz_enter_ceremony_button"),
                                            leadingIcon = Icons.Rounded.AutoAwesome,
                                            onClick = onQuizPassedAndStartCeremony,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            } else {
                                val question = DesktopSpecialCupQuiz.questions[activeStep]
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = str("quiz_subtitle"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MkwKitTokens.Palette.inkSecondary,
                                    )
                                    if (question.isFinalChallenge) {
                                        MkwBadge(
                                            text = str("quiz_final_challenge_badge"),
                                            tone = MkwBadgeTone.Crimson,
                                            leadingIcon = Icons.Rounded.AutoAwesome,
                                            tabular = false,
                                        )
                                    }
                                    Text(
                                        text = str(question.questionKey),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MkwKitTokens.Palette.ink,
                                    )
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        question.optionKeys.forEachIndexed { idx, optKey ->
                                            val isWrong = quizState.wrongOptionIndex == idx
                                            DesktopQuizAnswerOptionCard(
                                                letter = DesktopSpecialCupQuiz.optionLetters[idx],
                                                label = str(optKey),
                                                isWrongSelected = isWrong,
                                                shakeTrigger = if (isWrong) wrongAttemptNonce else 0,
                                                reducedMotion = reducedMotion,
                                                onClick = {
                                                    val (next, _) = quizState.submitAnswer(idx)
                                                    if (next.wrongOptionIndex != null) wrongAttemptNonce += 1
                                                    quizState = next
                                                },
                                            )
                                        }
                                    }
                                    if (quizState.wrongOptionIndex != null) {
                                        MkwCard(
                                            tone = MkwSurfaceTone.Porcelain,
                                            error = true,
                                            shape = MkwKitTokens.Shape.control,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Warning,
                                                    contentDescription = null,
                                                    tint = MkwKitTokens.Palette.danger,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                Text(
                                                    text = str("quiz_wrong_feedback"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MkwKitTokens.Palette.danger,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                MkwSecondaryButton(
                                                    text = str("quiz_retry_button"),
                                                    leadingIcon = Icons.Rounded.Refresh,
                                                    size = MkwButtonSize.Compact,
                                                    onClick = { quizState = quizState.copy(wrongOptionIndex = null) },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    MkwGhostButton(
                        text = str("mystery_dialog_close"),
                        onClick = onDismiss,
                        size = MkwButtonSize.Compact,
                    )
                }
            }
        }
    }
}

/**
 * Exact 1:1 Desktop port of Android's post-ceremony `SpecialCupCongratsDialog` (UI-13).
 */
@Composable
fun DesktopSpecialCupCongratsDialog(
    visible: Boolean,
    packDir: File?,
    onEnterCup: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    MkwDialog(
        onDismissRequest = onDismiss,
        title = str("unlock_ceremony_congrats_title"),
        icon = {
            PackOrVectorArtwork(
                packDir = packDir,
                packCandidates = DesktopArtworkCache.cupIconCandidates("special_cup"),
                vectorName = DesktopArtworkCache.cupVectorName("special_cup"),
                modifier = Modifier.size(64.dp),
            )
        },
        confirmButton = {
            MkwPrimaryButton(
                text = str("unlock_ceremony_congrats_enter"),
                onClick = onEnterCup,
                size = MkwButtonSize.Compact,
            )
        },
        dismissButton = {
            MkwGhostButton(
                text = str("unlock_ceremony_congrats_close"),
                onClick = onDismiss,
            )
        },
    ) {
        Text(
            text = str("unlock_ceremony_congrats_body"),
            style = MaterialTheme.typography.bodyMedium,
            color = MkwKitTokens.Palette.ink,
        )
        Text(
            text = str("map_art_notice"),
            style = MaterialTheme.typography.labelSmall,
            color = MkwKitTokens.Palette.inkSecondary,
        )
    }
}

@Composable
private fun DesktopListeningProgressRingBadge(
    progress: Float,
    ready: Boolean,
) {
    val trackColor = MkwKitTokens.Palette.trackStrong
    val activeColor = MkwKitTokens.Palette.crimson
    val fillColor = MkwKitTokens.Palette.rose

    Box(
        modifier = Modifier.size(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(48.dp)) {
            val strokePx = 3.5.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            drawCircle(color = fillColor, radius = (size.minDimension - strokePx * 2f) / 2f)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            val sweep = progress.coerceIn(0f, 1f) * 360f
            if (sweep > 0.5f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Icon(
            imageVector = if (ready) Icons.Rounded.AutoAwesome else Icons.Rounded.Lock,
            contentDescription = null,
            tint = activeColor,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun DesktopQuizAnswerOptionCard(
    letter: String,
    label: String,
    isWrongSelected: Boolean,
    shakeTrigger: Int,
    reducedMotion: Boolean,
    onClick: () -> Unit,
) {
    val density = LocalDensity.current
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger, reducedMotion) {
        if (shakeTrigger <= 0 || reducedMotion) {
            shakeOffset.snapTo(0f)
            return@LaunchedEffect
        }
        val ampPx = with(density) { 5.dp.toPx() }
        shakeOffset.snapTo(0f)
        shakeOffset.animateTo(ampPx, tween(35, easing = AppMotion.easeOut))
        shakeOffset.animateTo(-ampPx * 0.75f, tween(40, easing = AppMotion.easeOut))
        shakeOffset.animateTo(ampPx * 0.35f, tween(35, easing = AppMotion.easeOut))
        shakeOffset.animateTo(0f, tween(30, easing = AppMotion.easeOut))
    }

    MkwCard(
        tone = MkwSurfaceTone.Porcelain,
        error = isWrongSelected,
        shape = MkwKitTokens.Shape.control,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeOffset.value },
    ) {
        MkwOptionRow(
            headline = label,
            destructive = isWrongSelected,
            onClick = onClick,
            leading = {
                MkwBadge(
                    text = letter,
                    tone = if (isWrongSelected) MkwBadgeTone.Danger else MkwBadgeTone.Rose,
                    tabular = false,
                )
            },
        )
    }
}
