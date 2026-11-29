package com.example.ui.timer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockThemeId
import com.example.model.LiveClockTick
import com.example.model.MotionIntensity
import com.example.model.SoundscapeNoiseProfile
import com.example.model.SplitPosture
import com.example.model.StudyTimerGroupUiState
import com.example.model.StudyTimerMode
import com.example.model.VaultSubjectNode
import com.example.model.YptMemberStatus
import com.example.model.formatDurationHms
import com.example.ui.groupstudy.CreateYptGroupDialog
import com.example.ui.groupstudy.YptGroupStudyPane
import com.example.ui.theme.AccentMood
import com.example.ui.theme.MicroTagMono
import kotlinx.coroutines.flow.StateFlow

/**
 * Grok Bot V3.8 Dark Studio Deck — Full-Screen Timer Studio & Authentic YPT Group Study Workspace:
 * - Renders any of the 7 live Clock Instruments with isolated 1-second leaf ticks (zero lag).
 * - Dual-bay 16:9 landscape layout (Clock Studio + Controls on left, Today by Subject + Acoustic
 *   White/Pink/Brown Noise Sanctuary on right) and ergonomic 9:16 portrait vertical deck.
 * - Preserves smooth YPT Group Study split-screen toggle and spring-snapping drag divider.
 */
@Composable
fun StudyTimerAndGroupScreen(
    state: StudyTimerGroupUiState,
    clockTickFlow: StateFlow<LiveClockTick>,
    clockTheme: ClockThemeId,
    motionIntensity: MotionIntensity,
    subjects: List<VaultSubjectNode>,
    isWideLayout: Boolean,
    onExitToHome: () -> Unit,
    onOpenVaultWhileTimerActive: () -> Unit,
    onSelectClockTheme: (ClockThemeId) -> Unit,
    onSelectMode: (StudyTimerMode) -> Unit,
    onApplyPomodoroPreset: (focusMin: Int, breakMin: Int) -> Unit,
    onAdjustCustomTimerSeconds: (deltaSeconds: Int) -> Unit,
    onSwitchPomodoroPhase: () -> Unit,
    onAddFiveMinutes: () -> Unit,
    onRequestStartFromMainButton: () -> Unit,
    onQuickStartSubject: (VaultSubjectNode) -> Unit,
    onConfirmStartWithTag: (
        subjectId: String?,
        subjectName: String?,
        subjectMood: AccentMood,
        lectureId: String?,
        lectureTitle: String?,
    ) -> Unit,
    onSkipStartTagless: () -> Unit,
    onDismissStartTagDialog: () -> Unit,
    onPauseResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onStopAndLogTimer: () -> Unit,
    onToggleFocusLock: () -> Unit,
    onToggleHardwareMode: () -> Unit,
    onRotateHardwareFocusDial: (deltaMinutes: Int?) -> Unit,
    onRotateHardwareBreakDial: () -> Unit,
    onToggleSoundscapePlaying: () -> Unit,
    onSelectSoundscapeProfile: (SoundscapeNoiseProfile) -> Unit,
    onUpdateSoundscapeVolume: (Float) -> Unit,
    onSetSplitPosture: (SplitPosture) -> Unit,
    onToggleSplitView: () -> Unit,
    onOpenStatsSheet: () -> Unit,
    onCloseStatsSheet: () -> Unit,
    onJoinGroup: (String) -> Unit,
    onOpenCreateGroupDialog: () -> Unit,
    onCloseCreateGroupDialog: () -> Unit,
    onCreatePublicGroup: (name: String, category: String, targetHours: Int) -> Unit,
    onSelectUserStatus: (YptMemberStatus) -> Unit,
    onInspectYptMember: (String?) -> Unit,
    onSendSilentBoost: (String) -> Unit,
    onOpenAllowedAppsSheet: () -> Unit,
    onCloseAllowedAppsSheet: () -> Unit,
    onToggleAllowedApp: (String) -> Unit,
    onDismissLockNotice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showClockSwitcherDialog by remember { mutableStateOf(false) }

    // Procedural White / Pink / Brown Noise audio lifecycle host
    TimerSoundscapeHost(
        isPlaying = state.isSoundscapePlaying,
        profile = state.soundscapeProfile,
        volume = state.soundscapeVolume,
        onAutoPauseForBackground = {
            if (state.isSoundscapePlaying) onToggleSoundscapePlaying()
        },
    )

    BackHandler {
        if (state.isManualTimerLocked) {
            onOpenVaultWhileTimerActive()
        } else {
            onExitToHome()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBgDark)
            .testTag("study_timer_group_fullscreen"),
    ) {
        // 1. Grok Studio Telemetry Top Bar (Home/Vault, Live Status, Clock Switcher, YPT Split, Stats)
        GrokStudioTopBar(
            state = state,
            clockTheme = clockTheme,
            isWideLayout = isWideLayout,
            onExitToHome = onExitToHome,
            onOpenVault = onOpenVaultWhileTimerActive,
            onOpenClockSwitcher = { showClockSwitcherDialog = true },
            onToggleSplitView = onToggleSplitView,
            onOpenStatsSheet = onOpenStatsSheet,
        )

        // Single-Timer Lock Notice Banner
        AnimatedVisibility(visible = state.singleTimerLockNotice != null) {
            state.singleTimerLockNotice?.let { notice ->
                Surface(
                    color = AccentMood.AMBER.accent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AccentMood.AMBER.accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = AccentMood.AMBER.accent,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioInkPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onDismissLockNotice),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss notice",
                                tint = StudioInkSecondary,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
        }

        // 2. Smooth Split-Screen Stage with Tactile Drag Handle
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            val density = LocalDensity.current
            val totalAxisPx = with(density) {
                if (isWideLayout) maxWidth.toPx() else maxHeight.toPx()
            }.coerceAtLeast(1f)

            var isDragging by remember { mutableStateOf(false) }
            var dragFraction by remember(state.splitPosture) {
                mutableFloatStateOf(state.splitPosture.timerFraction)
            }

            val animatedRestFraction by animateFloatAsState(
                targetValue = state.splitPosture.timerFraction.coerceIn(0f, 1f),
                animationSpec = motionIntensity.springSpec(),
                label = "timerGroupSplitFraction",
            )
            val animatedFraction = if (isDragging) {
                dragFraction.coerceIn(0f, 1f)
            } else {
                animatedRestFraction
            }

            val showTimerPane = animatedFraction > 0.04f
            val showGroupPane = animatedFraction < 0.96f
            val showDragHandle = showTimerPane && showGroupPane

            val timerContent: @Composable (Modifier) -> Unit = { paneMod ->
                GrokStudioTimerPane(
                    state = state,
                    clockTickFlow = clockTickFlow,
                    clockTheme = clockTheme,
                    motionIntensity = motionIntensity,
                    subjects = subjects,
                    onSelectMode = onSelectMode,
                    onApplyPomodoroPreset = onApplyPomodoroPreset,
                    onAdjustCustomTimerSeconds = onAdjustCustomTimerSeconds,
                    onSwitchPomodoroPhase = onSwitchPomodoroPhase,
                    onRequestStartFromMainButton = onRequestStartFromMainButton,
                    onQuickStartSubject = onQuickStartSubject,
                    onPauseResumeTimer = onPauseResumeTimer,
                    onResetTimer = onResetTimer,
                    onStopAndLogTimer = onStopAndLogTimer,
                    onToggleFocusLock = onToggleFocusLock,
                    onToggleHardwareMode = onToggleHardwareMode,
                    onRotateHardwareFocusDial = onRotateHardwareFocusDial,
                    onRotateHardwareBreakDial = onRotateHardwareBreakDial,
                    onOpenClockSwitcher = { showClockSwitcherDialog = true },
                    onToggleSoundscapePlaying = onToggleSoundscapePlaying,
                    onSelectSoundscapeProfile = onSelectSoundscapeProfile,
                    onUpdateSoundscapeVolume = onUpdateSoundscapeVolume,
                    modifier = paneMod,
                )
            }

            val groupContent: @Composable (Modifier) -> Unit = { paneMod ->
                Box(modifier = paneMod) {
                    YptGroupStudyPane(
                        state = state,
                        clockTickFlow = clockTickFlow,
                        onJoinGroup = onJoinGroup,
                        onOpenCreateGroupDialog = onOpenCreateGroupDialog,
                        onSelectUserStatus = onSelectUserStatus,
                        onInspectMember = onInspectYptMember,
                        onSendSilentBoost = onSendSilentBoost,
                        onOpenAllowedAppsSheet = onOpenAllowedAppsSheet,
                        onCloseAllowedAppsSheet = onCloseAllowedAppsSheet,
                        onToggleAllowedApp = onToggleAllowedApp,
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (!showTimerPane) {
                        FloatingGroupLiveClockChip(
                            state = state,
                            clockTickFlow = clockTickFlow,
                            clockTheme = clockTheme,
                            onRestoreSplit = { onSetSplitPosture(SplitPosture.BALANCED_SPLIT) },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 12.dp, top = 12.dp),
                        )
                    }
                }
            }

            if (isWideLayout) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (showTimerPane) {
                        timerContent(
                            Modifier
                                .weight(animatedFraction.coerceAtLeast(0.01f))
                                .fillMaxHeight(),
                        )
                    }
                    if (showDragHandle) {
                        TactileSplitHandle(
                            isVerticalDivider = true,
                            isDragging = isDragging,
                            onDragStart = {
                                isDragging = true
                                dragFraction = state.splitPosture.timerFraction
                            },
                            onDragDeltaPx = { delta ->
                                dragFraction = (dragFraction + delta / totalAxisPx).coerceIn(0f, 1f)
                            },
                            onDragEnd = {
                                isDragging = false
                                onSetSplitPosture(SplitPosture.nearestTo(dragFraction))
                            },
                        )
                    }
                    if (showGroupPane) {
                        groupContent(
                            Modifier
                                .weight((1f - animatedFraction).coerceAtLeast(0.01f))
                                .fillMaxHeight(),
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (showTimerPane) {
                        timerContent(
                            Modifier
                                .weight(animatedFraction.coerceAtLeast(0.01f))
                                .fillMaxWidth(),
                        )
                    }
                    if (showDragHandle) {
                        TactileSplitHandle(
                            isVerticalDivider = false,
                            isDragging = isDragging,
                            onDragStart = {
                                isDragging = true
                                dragFraction = state.splitPosture.timerFraction
                            },
                            onDragDeltaPx = { delta ->
                                dragFraction = (dragFraction + delta / totalAxisPx).coerceIn(0f, 1f)
                            },
                            onDragEnd = {
                                isDragging = false
                                onSetSplitPosture(SplitPosture.nearestTo(dragFraction))
                            },
                        )
                    }
                    if (showGroupPane) {
                        groupContent(
                            Modifier
                                .weight((1f - animatedFraction).coerceAtLeast(0.01f))
                                .fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    if (showClockSwitcherDialog) {
        TimerClockInstrumentPickerDialog(
            activeClockTheme = clockTheme,
            onSelectClockTheme = onSelectClockTheme,
            onDismiss = { showClockSwitcherDialog = false },
        )
    }

    if (state.showStartTagDialog) {
        TimerStartTagDialog(
            subjects = subjects,
            onStartWithSelection = onConfirmStartWithTag,
            onSkipTagless = onSkipStartTagless,
            onDismiss = onDismissStartTagDialog,
        )
    }

    if (state.showStatsSheet) {
        TimerStatsAndLeaderboardSheet(
            state = state,
            onDismiss = onCloseStatsSheet,
        )
    }

    if (state.showCreateGroupDialog) {
        CreateYptGroupDialog(
            onCreate = onCreatePublicGroup,
            onDismiss = onCloseCreateGroupDialog,
        )
    }
}

@Composable
private fun GrokStudioTimerPane(
    state: StudyTimerGroupUiState,
    clockTickFlow: StateFlow<LiveClockTick>,
    clockTheme: ClockThemeId,
    motionIntensity: MotionIntensity,
    subjects: List<VaultSubjectNode>,
    onSelectMode: (StudyTimerMode) -> Unit,
    onApplyPomodoroPreset: (Int, Int) -> Unit,
    onAdjustCustomTimerSeconds: (Int) -> Unit,
    onSwitchPomodoroPhase: () -> Unit,
    onRequestStartFromMainButton: () -> Unit,
    onQuickStartSubject: (VaultSubjectNode) -> Unit,
    onPauseResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onStopAndLogTimer: () -> Unit,
    onToggleFocusLock: () -> Unit,
    onToggleHardwareMode: () -> Unit,
    onRotateHardwareFocusDial: (deltaMinutes: Int?) -> Unit,
    onRotateHardwareBreakDial: () -> Unit,
    onOpenClockSwitcher: () -> Unit,
    onToggleSoundscapePlaying: () -> Unit,
    onSelectSoundscapeProfile: (SoundscapeNoiseProfile) -> Unit,
    onUpdateSoundscapeVolume: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBgDark)
            .testTag("timer_flip_clock_pane"),
    ) {
        val isCompactPane = maxWidth < 360.dp
        val showDualBay = maxWidth >= 680.dp
        val activeTagLabel = state.activeSubjectName ?: "DEFAULT"

        val clockStage: @Composable (Boolean) -> Unit = { compact ->
            ClockThemeStageLeaf(
                clockTickFlow = clockTickFlow,
                clockTheme = clockTheme,
                motionIntensity = motionIntensity,
                compactMode = compact,
                completedCycles = state.completedCycles,
                tagLabel = activeTagLabel,
                isTagActive = state.activeSubjectName != null,
                focusLockArmed = state.focusLockArmed,
                onPrimaryAction = {
                    if (state.isTimerActiveSession) onPauseResumeTimer() else onRequestStartFromMainButton()
                },
                onOpenTagPicker = {
                    if (!state.isTimerActiveSession) onRequestStartFromMainButton()
                },
                onToggleFocusLock = onToggleFocusLock,
                onToggleMode = onToggleHardwareMode,
                onRotateCompressDial = onRotateHardwareFocusDial,
                onRotateMakeUpDial = onRotateHardwareBreakDial,
                onNudgeSideJog = { deltaMin -> onAdjustCustomTimerSeconds(deltaMin * 60) },
                onOpenQuickSettings = onOpenClockSwitcher,
                modifier = Modifier.testTag("timer_flip_clock_display"),
            )
        }

        val baseTodaySubjectSeconds = remember(state.todaySubjectSeconds) {
            state.todaySubjectSeconds.values.sum()
        }

        if (showDualBay) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Left Primary Bay: Hero Clock Instrument + Tactile Controls Deck
                Column(
                    modifier = Modifier
                        .weight(1.42f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
                ) {
                    clockStage(false)
                    GrokStudioControlsDeck(
                        state = state,
                        isCompactPane = false,
                        onSelectMode = onSelectMode,
                        onApplyPomodoroPreset = onApplyPomodoroPreset,
                        onAdjustCustomTimerSeconds = onAdjustCustomTimerSeconds,
                        onSwitchPomodoroPhase = onSwitchPomodoroPhase,
                        onRequestStartFromMainButton = onRequestStartFromMainButton,
                        onPauseResumeTimer = onPauseResumeTimer,
                        onResetTimer = onResetTimer,
                        onStopAndLogTimer = onStopAndLogTimer,
                        onToggleSoundscape = onToggleSoundscapePlaying,
                    )
                }

                // Right Studio Bay: Daily Quota, Coherence Sparkline, Acoustic Sanctuary & Subjects
                Column(
                    modifier = Modifier
                        .weight(0.88f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DailyQuotaStudioCard(
                        baseTodayStudySeconds = baseTodaySubjectSeconds,
                        clockTickFlow = clockTickFlow,
                    )
                    CognitiveCoherenceSparklineCard(
                        completedCycles = state.completedCycles,
                        todayTotalStudySeconds = state.todayTotalStudySeconds,
                        isRunning = state.isRunning,
                        isPaused = state.isPaused,
                        recentHistory = state.rawDailyStudyHistory,
                    )
                    AcousticSanctuaryNoiseCard(
                        profile = state.soundscapeProfile,
                        isPlaying = state.isSoundscapePlaying,
                        volume = state.soundscapeVolume,
                        compact = false,
                        onTogglePlaying = onToggleSoundscapePlaying,
                        onSelectProfile = onSelectSoundscapeProfile,
                        onUpdateVolume = onUpdateSoundscapeVolume,
                    )
                    FocusChannelsSubjectDeck(
                        subjects = subjects,
                        todaySubjectSeconds = state.todaySubjectSeconds,
                        activeSubjectName = state.activeSubjectName,
                        onQuickStartSubject = onQuickStartSubject,
                    )
                }
            }
        } else {
            val useCompactClock = isCompactPane || maxWidth < 460.dp
            // 9:16 Portrait / Split Pane Vertical Studio Flow
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (isCompactPane) 10.dp else 16.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                clockStage(useCompactClock)
                GrokStudioControlsDeck(
                    state = state,
                    isCompactPane = isCompactPane,
                    onSelectMode = onSelectMode,
                    onApplyPomodoroPreset = onApplyPomodoroPreset,
                    onAdjustCustomTimerSeconds = onAdjustCustomTimerSeconds,
                    onSwitchPomodoroPhase = onSwitchPomodoroPhase,
                    onRequestStartFromMainButton = onRequestStartFromMainButton,
                    onPauseResumeTimer = onPauseResumeTimer,
                    onResetTimer = onResetTimer,
                    onStopAndLogTimer = onStopAndLogTimer,
                    onToggleSoundscape = onToggleSoundscapePlaying,
                )
                if (!isCompactPane) {
                    DailyQuotaStudioCard(
                        baseTodayStudySeconds = baseTodaySubjectSeconds,
                        clockTickFlow = clockTickFlow,
                    )
                    CognitiveCoherenceSparklineCard(
                        completedCycles = state.completedCycles,
                        todayTotalStudySeconds = state.todayTotalStudySeconds,
                        isRunning = state.isRunning,
                        isPaused = state.isPaused,
                        recentHistory = state.rawDailyStudyHistory,
                    )
                    AcousticSanctuaryNoiseCard(
                        profile = state.soundscapeProfile,
                        isPlaying = state.isSoundscapePlaying,
                        volume = state.soundscapeVolume,
                        compact = true,
                        onTogglePlaying = onToggleSoundscapePlaying,
                        onSelectProfile = onSelectSoundscapeProfile,
                        onUpdateVolume = onUpdateSoundscapeVolume,
                    )
                    if (subjects.isNotEmpty()) {
                        FocusChannelsSubjectDeck(
                            subjects = subjects,
                            todaySubjectSeconds = state.todaySubjectSeconds,
                            activeSubjectName = state.activeSubjectName,
                            onQuickStartSubject = onQuickStartSubject,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TactileSplitHandle(
    isVerticalDivider: Boolean,
    isDragging: Boolean,
    onDragStart: () -> Unit,
    onDragDeltaPx: (Float) -> Unit,
    onDragEnd: () -> Unit,
) {
    val handleBg = if (isDragging) StudioCyan.copy(alpha = 0.16f) else StudioPanelBg
    val pillColor = if (isDragging) StudioCyan else StudioInkSecondary.copy(alpha = 0.55f)

    Box(
        modifier = Modifier
            .then(
                if (isVerticalDivider) {
                    Modifier
                        .width(18.dp)
                        .fillMaxHeight()
                } else {
                    Modifier
                        .height(20.dp)
                        .fillMaxWidth()
                },
            )
            .background(handleBg)
            .pointerInput(isVerticalDivider) {
                detectDragGestures(
                    onDragStart = { onDragStart() },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDragDeltaPx(if (isVerticalDivider) dragAmount.x else dragAmount.y)
                    },
                )
            }
            .testTag("timer_split_drag_handle"),
        contentAlignment = Alignment.Center,
    ) {
        if (isVerticalDivider) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(42.dp)
                    .clip(CircleShape)
                    .background(pillColor),
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(pillColor),
                )
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = "Drag to resize split panes",
                    tint = pillColor,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun FloatingGroupLiveClockChip(
    state: StudyTimerGroupUiState,
    clockTickFlow: StateFlow<LiveClockTick>,
    clockTheme: ClockThemeId,
    onRestoreSplit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = clockTheme.palette
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.housingBackground,
        border = BorderStroke(1.dp, palette.accentColor.copy(alpha = 0.65f)),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onRestoreSplit)
            .testTag("group_floating_live_clock"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(palette.accentColor),
            )
            LiveClockTickTextLeaf(
                clockTickFlow = clockTickFlow,
                textProvider = { tick -> formatDurationHms(tick.displaySeconds) },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                ),
                color = palette.digitInk,
            )
            Text(
                text = state.activeSubjectName ?: "Timer",
                style = MicroTagMono,
                color = palette.subLabelInk,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
