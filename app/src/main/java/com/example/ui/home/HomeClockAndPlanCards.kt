package com.example.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ClockThemeId
import com.example.model.DailyPageRoute
import com.example.model.HomeClockTagPickerState
import com.example.model.LiveClockTick
import com.example.model.MotionIntensity
import com.example.model.StandalonePlannerUiState
import com.example.model.StudyBatch
import com.example.model.StudyTimerGroupUiState
import com.example.model.StudyTimerMode
import com.example.model.VaultSubjectNode
import com.example.ui.components.AnimatedLinearProgressBar
import com.example.ui.components.tactileScale
import com.example.ui.theme.AccentMood
import com.example.ui.theme.GhickinTokens
import com.example.ui.theme.MicroTagMono
import com.example.ui.timer.ClockThemeStageLeaf
import com.example.ui.timer.HardwareRadioU2ClockInstrument
import kotlinx.coroutines.flow.StateFlow

/**
 * Unified Home Clock Card mirroring whichever of the 6 Clock Themes is active:
 * - When ClockThemeId.HARDWARE_RADIO_U2 is active: renders the full tactile skeuomorphic
 *   MINICOMP U2 studio hardware unit with working dials, speaker MIX toggle, IN/Lock/Power keys,
 *   and right-edge knurled jog wheel.
 * - When any other Clock Theme (Grok Bot Orb, Sanctuary Analog, Coral Focus Ring, Classic 3D Flip,
 *   or AMOLED Zen Halo) is active: dynamically replaces the Home watch with that live instrument
 *   plus unified Mode, Focus Lock, Quick Settings, ±5m tune, and Power-On Full-Screen controls.
 */
@Composable
fun HomeRectangularFlipClockCard(
    timerState: StudyTimerGroupUiState,
    clockTickFlow: StateFlow<LiveClockTick>,
    clockTheme: ClockThemeId,
    motionIntensity: MotionIntensity,
    onClickTagSelector: () -> Unit,
    onClickPlayClock: () -> Unit,
    onToggleFocusLock: () -> Unit = {},
    onToggleTimerMode: () -> Unit = {},
    onRotateCompressDial: (deltaMinutes: Int?) -> Unit = {},
    onRotateMakeUpDial: () -> Unit = {},
    onNudgeSideJog: (deltaMinutes: Int) -> Unit = {},
    onOpenQuickClockSettings: () -> Unit = {},
    onOpenDailyPage: ((DailyPageRoute) -> Unit)? = null,
    todayRevisionDone: Boolean = false,
    todayFlashcardsDone: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    val isTagActive = timerState.activeSubjectName != null
    val tagLabel = remember(timerState.activeSubjectName, timerState.syncedLectureTitle) {
        if (timerState.activeSubjectName != null) {
            buildString {
                append(timerState.activeSubjectName)
                timerState.syncedLectureTitle?.let { append(" · $it") }
            }
        } else {
            "Untagged · Tap IN or Play"
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_rectangular_flip_clock_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Unified Active Clock Theme Mirror — swaps smoothly when user picks any of the 6 clocks
        AnimatedContent(
            targetState = clockTheme,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "homeMirroredClockTheme",
        ) { activeClock ->
            if (activeClock == ClockThemeId.HARDWARE_RADIO_U2) {
                HardwareRadioU2ClockInstrument(
                    clockTickFlow = clockTickFlow,
                    compactMode = true,
                    tagLabel = timerState.activeSubjectName ?: "DEFAULT",
                    isTagActive = isTagActive,
                    focusLockArmed = timerState.focusLockArmed,
                    onPrimaryAction = onClickPlayClock,
                    onOpenTagPicker = onClickTagSelector,
                    onToggleFocusLock = onToggleFocusLock,
                    onToggleMode = onToggleTimerMode,
                    onRotateCompressDial = onRotateCompressDial,
                    onRotateMakeUpDial = onRotateMakeUpDial,
                    onNudgeSideJog = onNudgeSideJog,
                    onOpenQuickSettings = onOpenQuickClockSettings,
                )
            } else {
                HomeMirroredThemeClockCard(
                    timerState = timerState,
                    clockTickFlow = clockTickFlow,
                    clockTheme = activeClock,
                    motionIntensity = motionIntensity,
                    onClickPlayClock = onClickPlayClock,
                    onToggleFocusLock = onToggleFocusLock,
                    onToggleTimerMode = onToggleTimerMode,
                    onNudgeFocusMinutes = onNudgeSideJog,
                    onOpenQuickClockSettings = onOpenQuickClockSettings,
                )
            }
        }

        // Tag Lecture Strip + One-Tap Clock Theme Switcher Pill
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = tokens.carbonSurface,
            border = BorderStroke(1.dp, tokens.hairlineRest),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onClickTagSelector)
                .testTag("home_clock_tag_button"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Label,
                    contentDescription = "Tag lecture",
                    tint = if (isTagActive) timerState.activeSubjectMood.accent else tokens.inkMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = tagLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = tokens.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = tokens.obsidianSurface,
                    border = BorderStroke(1.dp, tokens.hairlineSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onOpenQuickClockSettings)
                        .testTag("home_clock_theme_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Change clock theme",
                            tint = tokens.themeAccent,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = clockTheme.label,
                            style = MicroTagMono,
                            color = tokens.inkSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Revision & Flashcards Quick Pills tucked cleanly beneath the Home Clock
        if (onOpenDailyPage != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RadioWatchDailyPill(
                    label = "Revision",
                    done = todayRevisionDone,
                    icon = Icons.Rounded.MenuBook,
                    accent = tokens.themeAccent,
                    testTag = "home_watch_revision_pill",
                    onClick = { onOpenDailyPage(DailyPageRoute.TODAY_REVISION) },
                    modifier = Modifier.weight(1f),
                )
                RadioWatchDailyPill(
                    label = "Flashcards",
                    done = todayFlashcardsDone,
                    icon = Icons.Rounded.Style,
                    accent = AccentMood.AMBER.accent,
                    testTag = "home_watch_flashcards_pill",
                    onClick = { onOpenDailyPage(DailyPageRoute.TODAY_FLASHCARDS) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Sleek Home mirror container used when any non-Radio clock theme (Grok Bot Orb,
 * Sanctuary Analog, Coral Focus Ring, Classic 3D Flip, AMOLED Zen Halo) is active,
 * giving every clock identical one-tap Full-Screen Power-On, Focus Lock, Mode, and Tuning controls.
 */
@Composable
private fun HomeMirroredThemeClockCard(
    timerState: StudyTimerGroupUiState,
    clockTickFlow: StateFlow<LiveClockTick>,
    clockTheme: ClockThemeId,
    motionIntensity: MotionIntensity,
    onClickPlayClock: () -> Unit,
    onToggleFocusLock: () -> Unit,
    onToggleTimerMode: () -> Unit,
    onNudgeFocusMinutes: (Int) -> Unit,
    onOpenQuickClockSettings: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    val isLive = timerState.isTimerActiveSession

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = tokens.carbonSurface,
        border = BorderStroke(1.dp, tokens.hairlineRest),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_mirrored_clock_container"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Utility Row: Mode Toggle + Focus Lock + Quick Settings Gear
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = tokens.obsidianSurface,
                    border = BorderStroke(1.dp, tokens.hairlineSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onToggleTimerMode)
                        .testTag("home_mirrored_mode_toggle"),
                ) {
                    Text(
                        text = if (timerState.mode == StudyTimerMode.POMODORO) {
                            "POMODORO · ${timerState.focusDurationMinutes}/${timerState.breakDurationMinutes}m"
                        } else {
                            "STOPWATCH · LIVE"
                        },
                        style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                        color = tokens.themeAccent,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (timerState.focusLockArmed) tokens.themeAccent.copy(alpha = 0.16f) else tokens.obsidianSurface,
                        border = BorderStroke(
                            1.dp,
                            if (timerState.focusLockArmed) tokens.themeAccent.copy(alpha = 0.55f) else tokens.hairlineSubtle,
                        ),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onToggleFocusLock)
                            .testTag("home_mirrored_lock_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (timerState.focusLockArmed) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                contentDescription = if (timerState.focusLockArmed) "Focus lock armed" else "Focus lock off",
                                tint = if (timerState.focusLockArmed) tokens.themeAccent else tokens.inkMuted,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = tokens.obsidianSurface,
                        border = BorderStroke(1.dp, tokens.hairlineSubtle),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onOpenQuickClockSettings)
                            .testTag("radio_watch_settings_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Quick clock settings",
                                tint = tokens.inkSecondary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            // Live Isolated Clock Theme Leaf matching Settings / Full-Screen Timer
            ClockThemeStageLeaf(
                clockTickFlow = clockTickFlow,
                clockTheme = clockTheme,
                motionIntensity = motionIntensity,
                compactMode = true,
                completedCycles = timerState.completedCycles,
                modifier = Modifier.fillMaxWidth(),
            )

            // Bottom Tactile Transport Row: ±5m Nudge + Full-Screen Power-On Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!isLive && timerState.mode == StudyTimerMode.POMODORO) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.obsidianSurface,
                        border = BorderStroke(1.dp, tokens.hairlineRest),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { onNudgeFocusMinutes(-5) }
                            .testTag("home_mirrored_minus5_button"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "-5m",
                                style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                                color = tokens.inkPrimary,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = tokens.primaryCta,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .tactileScale()
                        .clickable(role = Role.Button, onClick = onClickPlayClock)
                        .testTag("radio_watch_play_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isLive) Icons.Rounded.OpenInFull else Icons.Rounded.PowerSettingsNew,
                            contentDescription = if (isLive) "Open Full-Screen Timer" else "Start Full-Screen Timer",
                            tint = tokens.onPrimaryCta,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = if (isLive) "Open Full-Screen" else "Start Full-Screen",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = tokens.onPrimaryCta,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (!isLive && timerState.mode == StudyTimerMode.POMODORO) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.obsidianSurface,
                        border = BorderStroke(1.dp, tokens.hairlineRest),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button) { onNudgeFocusMinutes(5) }
                            .testTag("home_mirrored_plus5_button"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "+5m",
                                style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                                color = tokens.inkPrimary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadioWatchDailyPill(
    label: String,
    done: Boolean,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    val effectiveAccent = if (done) tokens.semanticSuccess else accent
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tokens.carbonSurface,
        border = BorderStroke(1.dp, if (done) effectiveAccent.copy(alpha = 0.5f) else tokens.hairlineRest),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .minimumInteractiveComponentSize()
            .tactileScale()
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                imageVector = if (done) Icons.Rounded.CheckCircle else icon,
                contentDescription = label,
                tint = effectiveAccent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (done) "DONE" else "OPEN",
                style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                color = effectiveAccent,
            )
        }
    }
}

/**
 * 1.7.0 Interactive Home Planner Card (Update.pdf p. 2):
 * - Displays a mini vertical node timeline (○ — ○ — ○) of today's plan.
 * - Includes a corner Tasks toggle flipping seamlessly between Timeline Nodes
 *   and Tasks due in the live phase of today.
 */
@Composable
fun HomeTodaysPlanTasksCard(
    plannerState: StandalonePlannerUiState,
    onToggleUserTask: (String) -> Unit,
    onOpenPlanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    var showLivePhaseTasks by remember { mutableStateOf(false) }

    val timelineNodes = remember(plannerState.tasks) {
        plannerState.tasks.take(4)
    }
    val livePhaseTasks = remember(plannerState.userTasks) {
        plannerState.userTasks.take(5)
    }
    val doneCount = plannerState.userTasks.count { it.isCompleted }
    val totalCount = plannerState.userTasks.size.coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = tokens.carbonSurface,
        border = BorderStroke(1.dp, tokens.hairlineRest),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_todays_plan_tasks_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card Header + Corner Tasks Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = AccentMood.EMERALD.accent,
                        modifier = Modifier.size(17.dp),
                    )
                    Text(
                        text = if (showLivePhaseTasks) "LIVE PHASE TASKS" else "TODAY'S TIMELINE",
                        style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                        color = tokens.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Corner Timeline <-> Tasks Toggle Pill
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = tokens.obsidianSurface,
                    border = BorderStroke(1.dp, tokens.hairlineRest),
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        HomePlanTogglePill(
                            label = "Plan",
                            selected = !showLivePhaseTasks,
                            onClick = { showLivePhaseTasks = false },
                            testTag = "home_planner_mode_timeline",
                        )
                        HomePlanTogglePill(
                            label = "Tasks",
                            selected = showLivePhaseTasks,
                            onClick = { showLivePhaseTasks = true },
                            testTag = "home_planner_mode_tasks",
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = showLivePhaseTasks,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "homePlannerToggle",
            ) { tasksMode ->
                if (!tasksMode) {
                    // Mini Vertical Node Timeline (○ — ○ — ○)
                    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        timelineNodes.forEachIndexed { index, block ->
                            val isLast = index == timelineNodes.lastIndex
                            val isActiveNode = !block.isCompleted &&
                                timelineNodes.indexOfFirst { !it.isCompleted } == index

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenPlanner)
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                // Vertical Node + Connector Rail
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(18.dp),
                                ) {
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(if (isActiveNode) 11.dp else 9.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    block.isCompleted -> AccentMood.EMERALD.accent
                                                    isActiveNode -> tokens.themeAccent
                                                    else -> block.accentMood.accent.copy(alpha = 0.55f)
                                                },
                                            ),
                                    )
                                    if (!isLast) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.dp)
                                                .height(34.dp)
                                                .background(tokens.hairlineRest),
                                        )
                                    }
                                }

                                // Node Content
                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (isActiveNode) tokens.themeAccent.copy(alpha = 0.11f) else tokens.obsidianSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isActiveNode) tokens.themeAccent.copy(alpha = 0.5f) else tokens.hairlineSubtle,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = block.timeWindow,
                                                style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                                                color = if (isActiveNode) tokens.themeAccent else block.accentMood.accent,
                                                maxLines = 1,
                                            )
                                            Text(
                                                text = block.title,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    textDecoration = if (block.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                                ),
                                                color = if (block.isCompleted) tokens.inkMuted else tokens.inkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Text(
                                            text = "${block.durationMinutes}m",
                                            style = MicroTagMono,
                                            color = tokens.inkMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Live Phase Tasks Checklist
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "DUE IN LIVE PHASE",
                                style = MicroTagMono,
                                color = tokens.inkMuted,
                            )
                            Text(
                                text = "$doneCount/${plannerState.userTasks.size} done",
                                style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                                color = AccentMood.EMERALD.accent,
                            )
                        }

                        AnimatedLinearProgressBar(
                            progressPercent = ((doneCount * 100) / totalCount).coerceIn(0, 100),
                            accentColor = AccentMood.EMERALD.accent,
                            height = 5.dp,
                        )

                        livePhaseTasks.forEach { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(role = Role.Checkbox) { onToggleUserTask(task.id) }
                                    .padding(horizontal = 4.dp, vertical = 5.dp)
                                    .testTag("home_quick_task_${task.id}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = "Toggle task",
                                    tint = if (task.isCompleted) AccentMood.EMERALD.accent else task.accentMood.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                        color = if (task.isCompleted) tokens.inkMuted else tokens.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${task.subjectName} · ${task.slottedTimeWindow}",
                                        style = MicroTagMono,
                                        color = tokens.inkMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = "${task.durationMinutes}m",
                                    style = MicroTagMono,
                                    color = tokens.inkMuted,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Footer CTA to Open Full Interactive Node Planner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tokens.obsidianSurface,
                border = BorderStroke(1.dp, tokens.hairlineRest),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onOpenPlanner)
                    .testTag("home_open_planner_button"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Open Full Node Timeline & AI Edit",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = tokens.themeAccent,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = tokens.themeAccent,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomePlanTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val tokens = GhickinTokens.colors
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = if (selected) tokens.primaryCta else Color.Transparent,
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .testTag(testTag),
    ) {
        Text(
            text = label,
            style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
            color = if (selected) tokens.onPrimaryCta else tokens.inkSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

/**
 * Quick Clock & Timer Settings Modal opened directly from Home's clock card or MINICOMP U2 bezel.
 * Includes a one-tap 6-Clock Theme switcher so changing to Radio Tube U2, Grok Bot Orb,
 * Sanctuary Analog, Coral Ring, Classic 3D Flip, or AMOLED Zen updates Home & Full-Screen live.
 */
@Composable
fun HomeQuickClockSettingsDialog(
    clockTheme: ClockThemeId,
    defaultFocusMinutes: Int,
    defaultBreakMinutes: Int,
    onSelectClockTheme: (ClockThemeId) -> Unit,
    onAdjustFocus: (Int) -> Unit,
    onAdjustBreak: (Int) -> Unit,
    onOpenFullClockThemesInSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = tokens.carbonSurface,
            border = BorderStroke(1.dp, tokens.hairlineRest),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp)
                .testTag("home_quick_clock_settings_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = tokens.themeAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Quick Clock & Timer Settings",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = tokens.inkPrimary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = tokens.inkMuted)
                    }
                }

                // One-Tap Live Clock Theme Strip (Updates BOTH Home & Full-Screen Timer)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "ACTIVE CLOCK THEME (HOME + FULL-SCREEN)",
                        style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                        color = tokens.inkMuted,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(items = ClockThemeId.entries, key = { it.name }) { themeItem ->
                            val isSelected = themeItem == clockTheme
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) tokens.primaryCta else tokens.obsidianSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) tokens.primaryCta else tokens.hairlineRest,
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(role = Role.RadioButton) {
                                        onSelectClockTheme(themeItem)
                                    }
                                    .testTag("quick_clock_theme_${themeItem.name.lowercase()}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(themeItem.palette.accentColor),
                                    )
                                    Text(
                                        text = themeItem.label,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                        color = if (isSelected) tokens.onPrimaryCta else tokens.inkPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                QuickStepperRow(
                    label = "Focus Sprint",
                    valueText = "${defaultFocusMinutes} min",
                    onDecrement = { onAdjustFocus(-5) },
                    onIncrement = { onAdjustFocus(5) },
                )
                QuickStepperRow(
                    label = "Break Length",
                    valueText = "${defaultBreakMinutes} min",
                    onDecrement = { onAdjustBreak(-5) },
                    onIncrement = { onAdjustBreak(5) },
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = tokens.obsidianSurface,
                    border = BorderStroke(1.dp, tokens.hairlineRest),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onDismiss()
                            onOpenFullClockThemesInSettings()
                        },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CLOCK GALLERY & THEME AUTO-PAIRING",
                                style = MicroTagMono,
                                color = tokens.inkMuted,
                            )
                            Text(
                                text = "${clockTheme.label} · Open Full Clock Settings",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = tokens.inkPrimary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = tokens.themeAccent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStepperRow(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = tokens.inkPrimary,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tokens.obsidianSurface,
                border = BorderStroke(1.dp, tokens.hairlineRest),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onDecrement),
            ) {
                Text(
                    text = "-5m",
                    style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                    color = tokens.inkPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = tokens.themeAccent,
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tokens.obsidianSurface,
                border = BorderStroke(1.dp, tokens.hairlineRest),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onIncrement),
            ) {
                Text(
                    text = "+5m",
                    style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                    color = tokens.inkPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }
    }
}

/**
 * Clean Cascading Selection Window triggered from Home's Radio Watch (Play or Tag):
 * Pick Batch -> Subject -> Chapter -> Lecture (or start Untagged) before launching Full-Screen Focus.
 */
@Composable
fun HomeCascadingClockTagModal(
    pickerState: HomeClockTagPickerState,
    batches: List<StudyBatch>,
    subjectsByBatch: Map<String, List<VaultSubjectNode>>,
    onSelectBatch: (String) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onSelectChapter: (String?) -> Unit,
    onSelectLecture: (String?) -> Unit,
    onConfirmSelection: () -> Unit,
    onStartUntagged: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    val subjects = subjectsByBatch[pickerState.selectedBatchId].orEmpty()
    val selectedSubject = subjects.firstOrNull { it.id == pickerState.selectedSubjectId }
    val chapters = selectedSubject?.chapters.orEmpty()
    val selectedChapter = chapters.firstOrNull { it.id == pickerState.selectedChapterId }
    val lectures = selectedChapter?.lectures.orEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = tokens.carbonSurface,
            border = BorderStroke(1.dp, tokens.hairlineRest),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .testTag("home_cascading_clock_tag_modal"),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (pickerState.launchFullScreenOnConfirm) {
                                "Choose What You're Studying"
                            } else {
                                "Tag Focus Clock Session"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = tokens.inkPrimary,
                        )
                        Text(
                            text = "Batch → Subject → Chapter → Lecture",
                            style = MicroTagMono,
                            color = tokens.inkSecondary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = tokens.inkMuted)
                    }
                }

                // 1. Batch Step
                CascadeStepLabel("1. BATCH")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = batches, key = { it.id }) { batch ->
                        val sel = batch.id == pickerState.selectedBatchId
                        CascadeChip(
                            label = batch.name,
                            selected = sel,
                            accent = batch.accentMood.accent,
                            onClick = { onSelectBatch(batch.id) },
                        )
                    }
                }

                // 2. Subject Step
                CascadeStepLabel("2. SUBJECT")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = subjects, key = { it.id }) { subj ->
                        val sel = subj.id == pickerState.selectedSubjectId
                        CascadeChip(
                            label = subj.name,
                            selected = sel,
                            accent = subj.accentMood.accent,
                            onClick = { onSelectSubject(subj.id) },
                        )
                    }
                }

                // 3. Chapter Step
                if (chapters.isNotEmpty()) {
                    CascadeStepLabel("3. CHAPTER (OPTIONAL)")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(items = chapters, key = { it.id }) { ch ->
                            val sel = ch.id == pickerState.selectedChapterId
                            CascadeChip(
                                label = ch.title,
                                selected = sel,
                                accent = selectedSubject?.accentMood?.accent ?: tokens.themeAccent,
                                onClick = { onSelectChapter(ch.id) },
                            )
                        }
                    }
                }

                // 4. Lecture Step
                if (lectures.isNotEmpty()) {
                    CascadeStepLabel("4. LECTURE (OPTIONAL)")
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        lectures.take(5).forEach { lec ->
                            val sel = lec.id == pickerState.selectedLectureId
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) tokens.themeAccent.copy(alpha = 0.16f) else tokens.obsidianSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (sel) tokens.themeAccent else tokens.hairlineSubtle,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectLecture(lec.id) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = lec.title,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                        color = tokens.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = lec.durationLabel,
                                        style = MicroTagMono,
                                        color = tokens.inkMuted,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Footer Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.obsidianSurface,
                        border = BorderStroke(1.dp, tokens.hairlineRest),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .minimumInteractiveComponentSize()
                            .clickable(role = Role.Button, onClick = onStartUntagged)
                            .testTag("home_clock_modal_untagged_button"),
                    ) {
                        Text(
                            text = if (pickerState.launchFullScreenOnConfirm) "Start Untagged" else "Clear Tag",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.inkSecondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .padding(vertical = 12.dp, horizontal = 10.dp)
                                .align(Alignment.CenterVertically),
                            textAlign = TextAlign.Center,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tokens.primaryCta,
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(12.dp))
                            .minimumInteractiveComponentSize()
                            .clickable(role = Role.Button, onClick = onConfirmSelection)
                            .testTag("home_clock_modal_confirm_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (pickerState.launchFullScreenOnConfirm) Icons.Rounded.PlayArrow else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = tokens.onPrimaryCta,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (pickerState.launchFullScreenOnConfirm) "Start Full Screen" else "Save Tag",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = tokens.onPrimaryCta,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CascadeStepLabel(text: String) {
    Text(
        text = text,
        style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
        color = GhickinTokens.colors.inkMuted,
    )
}

@Composable
private fun CascadeChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else tokens.obsidianSurface,
        border = BorderStroke(1.dp, if (selected) accent else tokens.hairlineRest),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.RadioButton, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) tokens.inkPrimary else tokens.inkSecondary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
