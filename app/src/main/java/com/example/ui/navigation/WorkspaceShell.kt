package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.AppRagFileId
import com.example.model.BatchCrudDialog
import com.example.model.ChapterDiagramRef
import com.example.model.ClockThemeId
import com.example.model.DailyPageRoute
import com.example.model.DiagramAttachment
import com.example.model.LayoutDensityMode
import com.example.model.LiveClockTick
import com.example.model.MotionIntensity
import com.example.model.OnceDailyGateStage
import com.example.model.PlannerAiDecisionOutcome
import com.example.model.PlannerAppealOutcome
import com.example.model.PomodoroRingStyle
import com.example.model.PresetSubjectTemplate
import com.example.model.SettingsCategoryRoute
import com.example.model.SettingsSectionTab
import com.example.model.SplitPosture
import com.example.model.StandalonePlannerTask
import com.example.model.StudyTimerGroupUiState
import com.example.model.StudyTimerMode
import com.example.model.SubjectIndicatorStyle
import com.example.model.TestArenaMode
import com.example.model.TimerSessionSource
import com.example.model.TimerSplitRatio
import com.example.model.VaultCategorySubView
import com.example.model.VaultLectureNode
import com.example.model.VaultPaletteFocus
import com.example.model.VaultSubjectNode
import com.example.model.WorkspaceTab
import com.example.model.WorkspaceUiState
import com.example.model.YptMemberStatus
import com.example.model.formatDurationHms
import com.example.ui.batches.BatchesScreen
import com.example.ui.components.AmbientMineralBackdrop
import com.example.ui.home.DailyImprovementsSummaryScreen
import com.example.ui.home.HomeCommandCenter
import com.example.ui.home.OnceDailyOpeningGateScreen
import com.example.ui.home.TodayFlashcardsPage
import com.example.ui.home.TodayRevisionPage
import com.example.ui.planner.StandaloneDailyPlannerScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.test.PwTestArenaScreen
import com.example.ui.theme.AccentMood
import com.example.ui.theme.AppThemeId
import com.example.ui.theme.GhickinTokens
import com.example.ui.theme.MicroTagMono
import com.example.ui.timer.LiveClockTickTextLeaf
import com.example.ui.timer.StudyTimerAndGroupScreen
import com.example.ui.tutor.GrokAiTutorScreen
import com.example.ui.vault.PwVaultScreen
import kotlinx.coroutines.flow.StateFlow

@Immutable
data class Phase163Actions(
    // Standalone Daily Planner
    val onToggleStandaloneAiPlanner: (Boolean) -> Unit,
    val onReopenPlannerZeroContextWindow: () -> Unit,
    val onSimulateFirstTimePlannerIngestion: () -> Unit,
    val onRefreshPlannerRag2: () -> Unit,
    val onRequestConfirmDailySchedule: () -> Unit,
    val onToggleStandaloneTaskCompleted: (String) -> Unit,
    val onRequestAddStandaloneTask: () -> Unit,
    val onRequestEditStandaloneTask: (StandalonePlannerTask) -> Unit,
    val onRequestCancelStandaloneTask: (StandalonePlannerTask) -> Unit,
    val onUpdatePlannerGateTitle: (String) -> Unit,
    val onUpdatePlannerGateTimeWindow: (String) -> Unit,
    val onUpdatePlannerGateReason: (String) -> Unit,
    val onSimulatePlannerGateOutcome: (PlannerAiDecisionOutcome) -> Unit,
    val onApplyPlannerGateApproved: () -> Unit,
    val onAcceptPlannerGateCounterProposal: () -> Unit,
    val onDismissPlannerGate: () -> Unit,
    val onDismissPlannerNotice: () -> Unit,
    // Synced Study Timer & YPT Group Study
    val onSelectTimerMode: (StudyTimerMode) -> Unit,
    val onSelectPomodoroStyle: (PomodoroRingStyle) -> Unit,
    val onApplyPomodoroPreset: (focusMinutes: Int, breakMinutes: Int) -> Unit,
    val onSwitchPomodoroPhase: () -> Unit,
    val onAddFiveMinutesToTimer: () -> Unit,
    val onRequestStartFromMainTimerButton: () -> Unit,
    val onQuickStartSubjectTimer: (VaultSubjectNode) -> Unit,
    val onConfirmStartTimerWithTag: (
        subjectId: String?,
        subjectName: String?,
        subjectMood: AccentMood,
        lectureId: String?,
        lectureTitle: String?,
    ) -> Unit,
    val onSkipStartTimerTagless: () -> Unit,
    val onDismissStartTagDialog: () -> Unit,
    val onPauseOrResumeStudyTimer: () -> Unit,
    val onResetStudyTimer: () -> Unit,
    val onStopAndLogStudyTimer: () -> Unit,
    val onSetTimerSplitRatio: (TimerSplitRatio) -> Unit,
    val onToggleGroupStudySplit: () -> Unit,
    val onOpenTimerStatsSheet: () -> Unit,
    val onCloseTimerStatsSheet: () -> Unit,
    val onJoinYptGroup: (String) -> Unit,
    val onOpenCreateYptGroupDialog: () -> Unit,
    val onCloseCreateYptGroupDialog: () -> Unit,
    val onCreatePublicYptGroup: (name: String, category: String, targetHours: Int) -> Unit,
    val onSelectYptUserStatus: (YptMemberStatus) -> Unit,
    val onDismissSingleTimerLockNotice: () -> Unit,
    val onOpenVaultWhileTimerActive: () -> Unit,
    val onReturnToActiveTimerFromVault: () -> Unit,
    // Restructured Settings & Centralized RAG Hub
    val onSelectSettingsSection: (SettingsSectionTab) -> Unit,
    val onOpenSettingsAtRagFile: (AppRagFileId) -> Unit,
    val onSelectSettingsRagFile: (AppRagFileId) -> Unit,
    val onUpdateSettingsRagUserNote: (String) -> Unit,
    val onRunSettingsRagAiOptimization: (AppRagFileId) -> Unit,
)

@Immutable
data class Phase164Actions(
    // Structured Settings
    val onSelectClockTheme: (ClockThemeId) -> Unit,
    val onSelectMotionIntensity: (MotionIntensity) -> Unit,
    val onSelectLayoutDensity: (LayoutDensityMode) -> Unit,
    val onAdjustDefaultFocusMinutes: (Int) -> Unit,
    val onAdjustDefaultBreakMinutes: (Int) -> Unit,
    val onToggleAutoLogStudySessions: (Boolean) -> Unit,
    val onSelectSubjectIndicatorStyle: (SubjectIndicatorStyle) -> Unit,
    val onAdjustManualTaskEditCap: (Int) -> Unit,
    val onRequestResetDemoState: () -> Unit,
    val onConfirmResetDemoState: () -> Unit,
    val onDismissResetDemoDialog: () -> Unit,
    // Home Rectangular Flip Clock & Cascading Tag Picker
    val onOpenHomeClockTagPicker: (launchFullScreenOnConfirm: Boolean) -> Unit,
    val onDismissHomeClockTagPicker: () -> Unit,
    val onSelectHomeClockBatch: (String) -> Unit,
    val onSelectHomeClockSubject: (String?) -> Unit,
    val onSelectHomeClockChapter: (String?) -> Unit,
    val onSelectHomeClockLecture: (String?) -> Unit,
    val onConfirmHomeClockTagSelection: () -> Unit,
    val onStartHomeClockUntagged: () -> Unit,
    // Zero-Ratio Split Timer & Authentic YPT Group Study
    val onAdjustCustomTimerSeconds: (Int) -> Unit,
    val onSetSplitPosture: (SplitPosture) -> Unit,
    val onToggleSplitView: () -> Unit,
    val onInspectYptMember: (String?) -> Unit,
    val onSendSilentBoost: (String) -> Unit,
    val onOpenAllowedAppsSheet: () -> Unit,
    val onCloseAllowedAppsSheet: () -> Unit,
    val onToggleAllowedApp: (String) -> Unit,
    // Materialized Daily Planner (28%/Drawer AI, Appeals, 3-Edit Tasks)
    val onSetPlannerAiSidePanelOpen: (Boolean) -> Unit,
    val onOpenSimulatedRagSheet: () -> Unit,
    val onCloseSimulatedRagSheet: () -> Unit,
    val onOpenAppealForBlock: (StandalonePlannerTask) -> Unit,
    val onSelectAppealPresetReason: (String) -> Unit,
    val onUpdateAppealCustomReason: (String) -> Unit,
    val onSubmitAppeal: (PlannerAppealOutcome?) -> Unit,
    val onApplyApprovedAppeal: () -> Unit,
    val onDismissAppeal: () -> Unit,
    val onTogglePlannerUserTaskCompleted: (String) -> Unit,
    val onAddPlannerUserTask: (title: String, subject: String, durationMin: Int) -> Unit,
    val onManualEditPlannerUserTask: (taskId: String, title: String, timeWindow: String, durationMin: Int) -> Unit,
    val onRequestAiReauthorizeManualEdits: () -> Unit,
    val onUpdatePlannerAiSideComposer: (String) -> Unit,
    val onSendPlannerAiSidePrompt: (String) -> Unit,
    // Update 1.7.0 — Branched Settings, Once-Daily Gate & Planner AI Proposals
    val onOpenSettingsAtRoute: (SettingsCategoryRoute) -> Unit,
    val onNavigateSettingsRoute: (SettingsCategoryRoute?) -> Unit,
    val onPopSettingsRoute: () -> Unit,
    val onToggleAutoPairClockWithTheme: (Boolean) -> Unit,
    val onFinishImprovementsAndEnterHome: () -> Unit,
    val onReplayDailyGatePreview: () -> Unit,
    val onAcceptPlannerAiProposal: (String) -> Unit,
    val onRejectPlannerAiProposal: (String) -> Unit,
    // Update 1.7.1 — MINICOMP U2 Hardware Controls, Smart Home Power-On & Acoustic White Noise
    val onTriggerHomeTimerPowerAction: () -> Unit,
    val onToggleFocusLockArmed: () -> Unit,
    val onCycleHardwareFocusDial: (deltaMinutes: Int?) -> Unit,
    val onCycleHardwareBreakDial: () -> Unit,
    val onToggleHardwareTimerMode: () -> Unit,
    val onToggleSoundscapePlaying: () -> Unit,
    val onSelectSoundscapeProfile: (com.example.model.SoundscapeNoiseProfile) -> Unit,
    val onUpdateSoundscapeVolume: (Float) -> Unit,
)

@Composable
fun WorkspaceShell(
    uiState: WorkspaceUiState,
    clockTickFlow: StateFlow<LiveClockTick>,
    onSelectTab: (WorkspaceTab) -> Unit,
    onSelectAppTheme: (AppThemeId) -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onSelectAccentMood: (AccentMood) -> Unit,
    onCycleAccentMood: () -> Unit,
    // Home Command Center & Dedicated Daily Pages callbacks
    onSetPrimaryBatch: (String) -> Unit,
    onCyclePrimaryBatch: () -> Unit,
    onOpenDailyPage: (DailyPageRoute) -> Unit,
    onCloseDailyPage: () -> Unit,
    onCompleteTodayRevision: () -> Unit,
    onFlipDailyFlashcard: () -> Unit,
    onStepDailyFlashcard: (Int) -> Unit,
    onCompleteTodayFlashcards: () -> Unit,
    onToggleTodayRevisionCompleted: () -> Unit,
    onToggleTodayFlashcardsCompleted: () -> Unit,
    onToggleStudyGateTestOverride: () -> Unit,
    onStartTodaysNewStudy: () -> Unit,
    // Batches + Full CRUD callbacks
    onSelectBatch: (String) -> Unit,
    onToggleExpandSubject: (String) -> Unit,
    onToggleExpandChapterInBatches: (String) -> Unit,
    onToggleChapterCompleted: (batchId: String, subjectId: String, chapterId: String) -> Unit,
    onToggleLectureCompleted: (batchId: String, subjectId: String, chapterId: String, lectureId: String) -> Unit,
    onOpenBatchCrudDialog: (BatchCrudDialog) -> Unit,
    onCloseBatchCrudDialog: () -> Unit,
    onEditBatch: (batchId: String, name: String, goalTag: String, targetLabel: String, mood: AccentMood) -> Unit,
    onDeleteBatch: (batchId: String) -> Unit,
    onAddSubjectToBatch: (batchId: String, name: String, mood: AccentMood) -> Unit,
    onEditSubject: (batchId: String, subjectId: String, name: String, mood: AccentMood) -> Unit,
    onDeleteSubject: (batchId: String, subjectId: String) -> Unit,
    onAddChapterToSubject: (batchId: String, subjectId: String, title: String) -> Unit,
    onEditChapter: (batchId: String, subjectId: String, chapterId: String, title: String) -> Unit,
    onDeleteChapter: (batchId: String, subjectId: String, chapterId: String) -> Unit,
    onAddLectureToChapter: (batchId: String, subjectId: String, chapterId: String, title: String, duration: String) -> Unit,
    onEditLecture: (batchId: String, subjectId: String, chapterId: String, lectureId: String, title: String, duration: String) -> Unit,
    onDeleteLecture: (batchId: String, subjectId: String, chapterId: String, lectureId: String) -> Unit,
    onOpenCreateBatchBuilder: () -> Unit,
    onCloseCreateBatchBuilder: () -> Unit,
    onCreateCustomBatch: (
        name: String,
        goalTag: String,
        accentMood: AccentMood,
        selectedSubjects: List<PresetSubjectTemplate>,
        customSubjectName: String,
    ) -> Unit,
    // PW-Style Vault callbacks
    onSelectPwVaultSubject: (String?) -> Unit,
    onSelectPwVaultChapter: (String?) -> Unit,
    onSelectPwVaultLecture: (String?) -> Unit,
    onSelectPwVaultSubView: (VaultCategorySubView) -> Unit,
    onToggleExpandedClassNote: (String) -> Unit,
    onSelectPreviewFlashcard: (String) -> Unit,
    onFlipPreviewFlashcard: () -> Unit,
    onOpenVaultCommandPalette: (VaultPaletteFocus) -> Unit,
    onCloseVaultCommandPalette: () -> Unit,
    onUpdateVaultPaletteQuery: (String) -> Unit,
    onSelectVaultPaletteSubjectFilter: (String?) -> Unit,
    onSelectVaultPaletteCategoryFilter: (VaultCategorySubView?) -> Unit,
    onClearVaultPaletteFilters: () -> Unit,
    onJumpToVaultLectureFromPalette: (VaultLectureNode, VaultCategorySubView) -> Unit,
    // Phase 1.6.2: Grok AI Tutor & Image-Code Web Viewer callbacks
    onToggleTutorSidebar: () -> Unit,
    onCloseTutorSidebar: () -> Unit,
    onStartNewTutorChat: () -> Unit,
    onSelectTutorSession: (String) -> Unit,
    onOpenTutorChapterPicker: () -> Unit,
    onCloseTutorChapterPicker: () -> Unit,
    onConfirmTutorLinkedChapters: (batchId: String, chapterIds: List<String>) -> Unit,
    onOpenTutorRagIndexDialog: () -> Unit,
    onCloseTutorRagIndexDialog: () -> Unit,
    onUpdateTutorComposerText: (String) -> Unit,
    onSendGrokTutorPrompt: (String) -> Unit,
    onOpenDiagramModal: (DiagramAttachment) -> Unit,
    onOpenDiagramSplitScreen: (DiagramAttachment) -> Unit,
    onPreviewCatalogDiagram: (ChapterDiagramRef) -> Unit,
    onToggleDiagramSplitScreen: () -> Unit,
    onCloseDiagramViewer: () -> Unit,
    onZoomDiagram: (Int) -> Unit,
    onResetDiagramZoom: () -> Unit,
    // Phase 1.6.2: PW-Style Quizzes Arena callbacks
    onCycleQuizArenaBatch: () -> Unit,
    onSelectQuizArenaSubject: (String?) -> Unit,
    onRequestStartChapterQuiz: (subjectId: String, chapterId: String) -> Unit,
    onDismissQuizModeGate: () -> Unit,
    onConfirmStartQuizMode: (TestArenaMode) -> Unit,
    onSelectQuizArenaOption: (Int) -> Unit,
    onClearQuizArenaOption: () -> Unit,
    onToggleQuizMarkForReview: () -> Unit,
    onJumpToQuizQuestion: (Int) -> Unit,
    onToggleQuizPalette: () -> Unit,
    onSubmitQuizArenaSession: () -> Unit,
    onExitQuizArenaSession: () -> Unit,
    onRetryMissedQuizQuestions: () -> Unit,
    onRetakeFullQuiz: () -> Unit,
    onStudyWeakChapterInTutor: (batchId: String, chapterId: String) -> Unit,
    phase163Actions: Phase163Actions,
    phase164Actions: Phase164Actions,
    onNavigateBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors

    val isDailyGateOverlay = uiState.onceDailyGateStage != OnceDailyGateStage.UNLOCKED_TODAY
    val isExamActive = uiState.activeTab == WorkspaceTab.QUIZZES &&
        uiState.pwQuizArenaState.activeSession != null &&
        !uiState.isSettingsOpen

    val canHandleBack = (!isDailyGateOverlay && (
        uiState.isSettingsOpen ||
            uiState.activeTab != WorkspaceTab.HOME ||
            uiState.homeCommandState.activeDailyPage != null ||
            uiState.homeClockTagPicker.isOpen ||
            uiState.settingsPrefs.showResetDemoConfirmDialog ||
            uiState.inspectSelection != null
        )) || (isDailyGateOverlay && uiState.homeCommandState.activeDailyPage != null)

    BackHandler(enabled = canHandleBack) {
        onNavigateBackToHome()
    }

    // Full-screen collapse when inside Once-Daily Gate, Study Timer, manual timer lock, or active Exam
    val hideRail = isDailyGateOverlay ||
        (uiState.activeTab == WorkspaceTab.TIMER_GROUP && !uiState.isSettingsOpen) ||
        uiState.studyTimerGroupState.isManualTimerLocked ||
        isExamActive
    // On 9:16 portrait, also hide the Floating Pill Dock inside Settings so it never peeks behind
    val hidePortraitDock = hideRail || uiState.isSettingsOpen

    val showVaultLockBanner = !isDailyGateOverlay &&
        uiState.studyTimerGroupState.isManualTimerLocked &&
        uiState.activeTab == WorkspaceTab.VAULT &&
        !uiState.isSettingsOpen

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.amoledBackground),
    ) {
        // Strictly orientation-driven: Portrait (height >= width, including portrait tablets)
        // ALWAYS renders the clean 9:16 portrait layout + floating rounded pill dock.
        // Landscape (width > height) renders the 16:9 side Navigation Rail + multi-column workspace.
        val isWideLayout = maxWidth > maxHeight

        AmbientMineralBackdrop(
            accentMood = uiState.accentMood,
            modifier = Modifier.fillMaxSize(),
        )

        if (isWideLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
            ) {
                if (!hideRail) {
                    GhickinNavRail(
                        activeTab = uiState.activeTab,
                        isSettingsOpen = uiState.isSettingsOpen,
                        onSelectTab = onSelectTab,
                        onOpenSettings = onOpenSettings,
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .windowInsetsPadding(
                            WindowInsets.statusBars
                                .union(WindowInsets.navigationBars)
                                .union(WindowInsets.displayCutout),
                        ),
                ) {
                    if (showVaultLockBanner) {
                        ActiveTimerVaultLockBanner(
                            timerState = uiState.studyTimerGroupState,
                            clockTickFlow = clockTickFlow,
                            onReturnToTimer = phase163Actions.onReturnToActiveTimerFromVault,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                    WorkspaceStage(
                        uiState = uiState,
                        clockTickFlow = clockTickFlow,
                        isWideLayout = true,
                        onSelectTab = onSelectTab,
                        onSelectAppTheme = onSelectAppTheme,
                        onOpenSettings = onOpenSettings,
                        onCloseSettings = onCloseSettings,
                        onToggleFocusMode = onToggleFocusMode,
                        onSelectAccentMood = onSelectAccentMood,
                        onCycleAccentMood = onCycleAccentMood,
                        onSetPrimaryBatch = onSetPrimaryBatch,
                        onCyclePrimaryBatch = onCyclePrimaryBatch,
                        onOpenDailyPage = onOpenDailyPage,
                        onCloseDailyPage = onCloseDailyPage,
                        onCompleteTodayRevision = onCompleteTodayRevision,
                        onFlipDailyFlashcard = onFlipDailyFlashcard,
                        onStepDailyFlashcard = onStepDailyFlashcard,
                        onCompleteTodayFlashcards = onCompleteTodayFlashcards,
                        onToggleTodayRevisionCompleted = onToggleTodayRevisionCompleted,
                        onToggleTodayFlashcardsCompleted = onToggleTodayFlashcardsCompleted,
                        onToggleStudyGateTestOverride = onToggleStudyGateTestOverride,
                        onStartTodaysNewStudy = onStartTodaysNewStudy,
                        onSelectBatch = onSelectBatch,
                        onToggleExpandSubject = onToggleExpandSubject,
                        onToggleExpandChapterInBatches = onToggleExpandChapterInBatches,
                        onToggleChapterCompleted = onToggleChapterCompleted,
                        onToggleLectureCompleted = onToggleLectureCompleted,
                        onOpenBatchCrudDialog = onOpenBatchCrudDialog,
                        onCloseBatchCrudDialog = onCloseBatchCrudDialog,
                        onEditBatch = onEditBatch,
                        onDeleteBatch = onDeleteBatch,
                        onAddSubjectToBatch = onAddSubjectToBatch,
                        onEditSubject = onEditSubject,
                        onDeleteSubject = onDeleteSubject,
                        onAddChapterToSubject = onAddChapterToSubject,
                        onEditChapter = onEditChapter,
                        onDeleteChapter = onDeleteChapter,
                        onAddLectureToChapter = onAddLectureToChapter,
                        onEditLecture = onEditLecture,
                        onDeleteLecture = onDeleteLecture,
                        onOpenCreateBatchBuilder = onOpenCreateBatchBuilder,
                        onCloseCreateBatchBuilder = onCloseCreateBatchBuilder,
                        onCreateCustomBatch = onCreateCustomBatch,
                        onSelectPwVaultSubject = onSelectPwVaultSubject,
                        onSelectPwVaultChapter = onSelectPwVaultChapter,
                        onSelectPwVaultLecture = onSelectPwVaultLecture,
                        onSelectPwVaultSubView = onSelectPwVaultSubView,
                        onToggleExpandedClassNote = onToggleExpandedClassNote,
                        onSelectPreviewFlashcard = onSelectPreviewFlashcard,
                        onFlipPreviewFlashcard = onFlipPreviewFlashcard,
                        onOpenVaultCommandPalette = onOpenVaultCommandPalette,
                        onCloseVaultCommandPalette = onCloseVaultCommandPalette,
                        onUpdateVaultPaletteQuery = onUpdateVaultPaletteQuery,
                        onSelectVaultPaletteSubjectFilter = onSelectVaultPaletteSubjectFilter,
                        onSelectVaultPaletteCategoryFilter = onSelectVaultPaletteCategoryFilter,
                        onClearVaultPaletteFilters = onClearVaultPaletteFilters,
                        onJumpToVaultLectureFromPalette = onJumpToVaultLectureFromPalette,
                        onToggleTutorSidebar = onToggleTutorSidebar,
                        onCloseTutorSidebar = onCloseTutorSidebar,
                        onStartNewTutorChat = onStartNewTutorChat,
                        onSelectTutorSession = onSelectTutorSession,
                        onOpenTutorChapterPicker = onOpenTutorChapterPicker,
                        onCloseTutorChapterPicker = onCloseTutorChapterPicker,
                        onConfirmTutorLinkedChapters = onConfirmTutorLinkedChapters,
                        onOpenTutorRagIndexDialog = onOpenTutorRagIndexDialog,
                        onCloseTutorRagIndexDialog = onCloseTutorRagIndexDialog,
                        onUpdateTutorComposerText = onUpdateTutorComposerText,
                        onSendGrokTutorPrompt = onSendGrokTutorPrompt,
                        onOpenDiagramModal = onOpenDiagramModal,
                        onOpenDiagramSplitScreen = onOpenDiagramSplitScreen,
                        onPreviewCatalogDiagram = onPreviewCatalogDiagram,
                        onToggleDiagramSplitScreen = onToggleDiagramSplitScreen,
                        onCloseDiagramViewer = onCloseDiagramViewer,
                        onZoomDiagram = onZoomDiagram,
                        onResetDiagramZoom = onResetDiagramZoom,
                        onCycleQuizArenaBatch = onCycleQuizArenaBatch,
                        onSelectQuizArenaSubject = onSelectQuizArenaSubject,
                        onRequestStartChapterQuiz = onRequestStartChapterQuiz,
                        onDismissQuizModeGate = onDismissQuizModeGate,
                        onConfirmStartQuizMode = onConfirmStartQuizMode,
                        onSelectQuizArenaOption = onSelectQuizArenaOption,
                        onClearQuizArenaOption = onClearQuizArenaOption,
                        onToggleQuizMarkForReview = onToggleQuizMarkForReview,
                        onJumpToQuizQuestion = onJumpToQuizQuestion,
                        onToggleQuizPalette = onToggleQuizPalette,
                        onSubmitQuizArenaSession = onSubmitQuizArenaSession,
                        onExitQuizArenaSession = onExitQuizArenaSession,
                        onRetryMissedQuizQuestions = onRetryMissedQuizQuestions,
                        onRetakeFullQuiz = onRetakeFullQuiz,
                        onStudyWeakChapterInTutor = onStudyWeakChapterInTutor,
                        phase163Actions = phase163Actions,
                        phase164Actions = phase164Actions,
                    )
                    }
                }
            }
        } else {
            val portraitStageInsets = if (hidePortraitDock) {
                WindowInsets.statusBars
                    .union(WindowInsets.navigationBars)
                    .union(WindowInsets.displayCutout)
            } else {
                WindowInsets.statusBars.union(WindowInsets.displayCutout)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(portraitStageInsets),
                ) {
                    if (showVaultLockBanner) {
                        ActiveTimerVaultLockBanner(
                            timerState = uiState.studyTimerGroupState,
                            clockTickFlow = clockTickFlow,
                            onReturnToTimer = phase163Actions.onReturnToActiveTimerFromVault,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                    WorkspaceStage(
                        uiState = uiState,
                        clockTickFlow = clockTickFlow,
                        isWideLayout = false,
                        onSelectTab = onSelectTab,
                        onSelectAppTheme = onSelectAppTheme,
                        onOpenSettings = onOpenSettings,
                        onCloseSettings = onCloseSettings,
                        onToggleFocusMode = onToggleFocusMode,
                        onSelectAccentMood = onSelectAccentMood,
                        onCycleAccentMood = onCycleAccentMood,
                        onSetPrimaryBatch = onSetPrimaryBatch,
                        onCyclePrimaryBatch = onCyclePrimaryBatch,
                        onOpenDailyPage = onOpenDailyPage,
                        onCloseDailyPage = onCloseDailyPage,
                        onCompleteTodayRevision = onCompleteTodayRevision,
                        onFlipDailyFlashcard = onFlipDailyFlashcard,
                        onStepDailyFlashcard = onStepDailyFlashcard,
                        onCompleteTodayFlashcards = onCompleteTodayFlashcards,
                        onToggleTodayRevisionCompleted = onToggleTodayRevisionCompleted,
                        onToggleTodayFlashcardsCompleted = onToggleTodayFlashcardsCompleted,
                        onToggleStudyGateTestOverride = onToggleStudyGateTestOverride,
                        onStartTodaysNewStudy = onStartTodaysNewStudy,
                        onSelectBatch = onSelectBatch,
                        onToggleExpandSubject = onToggleExpandSubject,
                        onToggleExpandChapterInBatches = onToggleExpandChapterInBatches,
                        onToggleChapterCompleted = onToggleChapterCompleted,
                        onToggleLectureCompleted = onToggleLectureCompleted,
                        onOpenBatchCrudDialog = onOpenBatchCrudDialog,
                        onCloseBatchCrudDialog = onCloseBatchCrudDialog,
                        onEditBatch = onEditBatch,
                        onDeleteBatch = onDeleteBatch,
                        onAddSubjectToBatch = onAddSubjectToBatch,
                        onEditSubject = onEditSubject,
                        onDeleteSubject = onDeleteSubject,
                        onAddChapterToSubject = onAddChapterToSubject,
                        onEditChapter = onEditChapter,
                        onDeleteChapter = onDeleteChapter,
                        onAddLectureToChapter = onAddLectureToChapter,
                        onEditLecture = onEditLecture,
                        onDeleteLecture = onDeleteLecture,
                        onOpenCreateBatchBuilder = onOpenCreateBatchBuilder,
                        onCloseCreateBatchBuilder = onCloseCreateBatchBuilder,
                        onCreateCustomBatch = onCreateCustomBatch,
                        onSelectPwVaultSubject = onSelectPwVaultSubject,
                        onSelectPwVaultChapter = onSelectPwVaultChapter,
                        onSelectPwVaultLecture = onSelectPwVaultLecture,
                        onSelectPwVaultSubView = onSelectPwVaultSubView,
                        onToggleExpandedClassNote = onToggleExpandedClassNote,
                        onSelectPreviewFlashcard = onSelectPreviewFlashcard,
                        onFlipPreviewFlashcard = onFlipPreviewFlashcard,
                        onOpenVaultCommandPalette = onOpenVaultCommandPalette,
                        onCloseVaultCommandPalette = onCloseVaultCommandPalette,
                        onUpdateVaultPaletteQuery = onUpdateVaultPaletteQuery,
                        onSelectVaultPaletteSubjectFilter = onSelectVaultPaletteSubjectFilter,
                        onSelectVaultPaletteCategoryFilter = onSelectVaultPaletteCategoryFilter,
                        onClearVaultPaletteFilters = onClearVaultPaletteFilters,
                        onJumpToVaultLectureFromPalette = onJumpToVaultLectureFromPalette,
                        onToggleTutorSidebar = onToggleTutorSidebar,
                        onCloseTutorSidebar = onCloseTutorSidebar,
                        onStartNewTutorChat = onStartNewTutorChat,
                        onSelectTutorSession = onSelectTutorSession,
                        onOpenTutorChapterPicker = onOpenTutorChapterPicker,
                        onCloseTutorChapterPicker = onCloseTutorChapterPicker,
                        onConfirmTutorLinkedChapters = onConfirmTutorLinkedChapters,
                        onOpenTutorRagIndexDialog = onOpenTutorRagIndexDialog,
                        onCloseTutorRagIndexDialog = onCloseTutorRagIndexDialog,
                        onUpdateTutorComposerText = onUpdateTutorComposerText,
                        onSendGrokTutorPrompt = onSendGrokTutorPrompt,
                        onOpenDiagramModal = onOpenDiagramModal,
                        onOpenDiagramSplitScreen = onOpenDiagramSplitScreen,
                        onPreviewCatalogDiagram = onPreviewCatalogDiagram,
                        onToggleDiagramSplitScreen = onToggleDiagramSplitScreen,
                        onCloseDiagramViewer = onCloseDiagramViewer,
                        onZoomDiagram = onZoomDiagram,
                        onResetDiagramZoom = onResetDiagramZoom,
                        onCycleQuizArenaBatch = onCycleQuizArenaBatch,
                        onSelectQuizArenaSubject = onSelectQuizArenaSubject,
                        onRequestStartChapterQuiz = onRequestStartChapterQuiz,
                        onDismissQuizModeGate = onDismissQuizModeGate,
                        onConfirmStartQuizMode = onConfirmStartQuizMode,
                        onSelectQuizArenaOption = onSelectQuizArenaOption,
                        onClearQuizArenaOption = onClearQuizArenaOption,
                        onToggleQuizMarkForReview = onToggleQuizMarkForReview,
                        onJumpToQuizQuestion = onJumpToQuizQuestion,
                        onToggleQuizPalette = onToggleQuizPalette,
                        onSubmitQuizArenaSession = onSubmitQuizArenaSession,
                        onExitQuizArenaSession = onExitQuizArenaSession,
                        onRetryMissedQuizQuestions = onRetryMissedQuizQuestions,
                        onRetakeFullQuiz = onRetakeFullQuiz,
                        onStudyWeakChapterInTutor = onStudyWeakChapterInTutor,
                        phase163Actions = phase163Actions,
                        phase164Actions = phase164Actions,
                    )
                    }
                }

                if (!hidePortraitDock) {
                    GhickinBottomNavBar(
                        activeTab = uiState.activeTab,
                        isSettingsOpen = uiState.isSettingsOpen,
                        onSelectTab = onSelectTab,
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveTimerVaultLockBanner(
    timerState: StudyTimerGroupUiState,
    clockTickFlow: StateFlow<LiveClockTick>,
    onReturnToTimer: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    val accent = timerState.activeSubjectMood.accent
    val tagLabel = timerState.activeSubjectName ?: "Tagless Focus"

    Surface(
        color = tokens.carbonSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vault_active_timer_lock_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
            LiveClockTickTextLeaf(
                clockTickFlow = clockTickFlow,
                textProvider = { tick -> formatDurationHms(tick.displaySeconds) },
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                ),
                color = accent,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$tagLabel · Vault-Only Focus Lock",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = tokens.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                timerState.syncedLectureTitle?.let { lec ->
                    Text(
                        text = "Synced: $lec",
                        style = MicroTagMono,
                        color = tokens.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } ?: Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = tokens.inkMuted,
                        modifier = Modifier.size(11.dp),
                    )
                    Text(
                        text = "Other tabs paused until timer stops",
                        style = MicroTagMono,
                        color = tokens.inkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .minimumInteractiveComponentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = accent),
                        role = Role.Button,
                        onClick = onReturnToTimer,
                    )
                    .testTag("vault_return_to_timer_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Return to Timer",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkspaceStage(
    uiState: WorkspaceUiState,
    clockTickFlow: StateFlow<LiveClockTick>,
    isWideLayout: Boolean,
    onSelectTab: (WorkspaceTab) -> Unit,
    onSelectAppTheme: (AppThemeId) -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onToggleFocusMode: () -> Unit,
    onSelectAccentMood: (AccentMood) -> Unit,
    onCycleAccentMood: () -> Unit,
    onSetPrimaryBatch: (String) -> Unit,
    onCyclePrimaryBatch: () -> Unit,
    onOpenDailyPage: (DailyPageRoute) -> Unit,
    onCloseDailyPage: () -> Unit,
    onCompleteTodayRevision: () -> Unit,
    onFlipDailyFlashcard: () -> Unit,
    onStepDailyFlashcard: (Int) -> Unit,
    onCompleteTodayFlashcards: () -> Unit,
    onToggleTodayRevisionCompleted: () -> Unit,
    onToggleTodayFlashcardsCompleted: () -> Unit,
    onToggleStudyGateTestOverride: () -> Unit,
    onStartTodaysNewStudy: () -> Unit,
    onSelectBatch: (String) -> Unit,
    onToggleExpandSubject: (String) -> Unit,
    onToggleExpandChapterInBatches: (String) -> Unit,
    onToggleChapterCompleted: (batchId: String, subjectId: String, chapterId: String) -> Unit,
    onToggleLectureCompleted: (batchId: String, subjectId: String, chapterId: String, lectureId: String) -> Unit,
    onOpenBatchCrudDialog: (BatchCrudDialog) -> Unit,
    onCloseBatchCrudDialog: () -> Unit,
    onEditBatch: (batchId: String, name: String, goalTag: String, targetLabel: String, mood: AccentMood) -> Unit,
    onDeleteBatch: (batchId: String) -> Unit,
    onAddSubjectToBatch: (batchId: String, name: String, mood: AccentMood) -> Unit,
    onEditSubject: (batchId: String, subjectId: String, name: String, mood: AccentMood) -> Unit,
    onDeleteSubject: (batchId: String, subjectId: String) -> Unit,
    onAddChapterToSubject: (batchId: String, subjectId: String, title: String) -> Unit,
    onEditChapter: (batchId: String, subjectId: String, chapterId: String, title: String) -> Unit,
    onDeleteChapter: (batchId: String, subjectId: String, chapterId: String) -> Unit,
    onAddLectureToChapter: (batchId: String, subjectId: String, chapterId: String, title: String, duration: String) -> Unit,
    onEditLecture: (batchId: String, subjectId: String, chapterId: String, lectureId: String, title: String, duration: String) -> Unit,
    onDeleteLecture: (batchId: String, subjectId: String, chapterId: String, lectureId: String) -> Unit,
    onOpenCreateBatchBuilder: () -> Unit,
    onCloseCreateBatchBuilder: () -> Unit,
    onCreateCustomBatch: (
        name: String,
        goalTag: String,
        accentMood: AccentMood,
        selectedSubjects: List<PresetSubjectTemplate>,
        customSubjectName: String,
    ) -> Unit,
    onSelectPwVaultSubject: (String?) -> Unit,
    onSelectPwVaultChapter: (String?) -> Unit,
    onSelectPwVaultLecture: (String?) -> Unit,
    onSelectPwVaultSubView: (VaultCategorySubView) -> Unit,
    onToggleExpandedClassNote: (String) -> Unit,
    onSelectPreviewFlashcard: (String) -> Unit,
    onFlipPreviewFlashcard: () -> Unit,
    onOpenVaultCommandPalette: (VaultPaletteFocus) -> Unit,
    onCloseVaultCommandPalette: () -> Unit,
    onUpdateVaultPaletteQuery: (String) -> Unit,
    onSelectVaultPaletteSubjectFilter: (String?) -> Unit,
    onSelectVaultPaletteCategoryFilter: (VaultCategorySubView?) -> Unit,
    onClearVaultPaletteFilters: () -> Unit,
    onJumpToVaultLectureFromPalette: (VaultLectureNode, VaultCategorySubView) -> Unit,
    onToggleTutorSidebar: () -> Unit,
    onCloseTutorSidebar: () -> Unit,
    onStartNewTutorChat: () -> Unit,
    onSelectTutorSession: (String) -> Unit,
    onOpenTutorChapterPicker: () -> Unit,
    onCloseTutorChapterPicker: () -> Unit,
    onConfirmTutorLinkedChapters: (batchId: String, chapterIds: List<String>) -> Unit,
    onOpenTutorRagIndexDialog: () -> Unit,
    onCloseTutorRagIndexDialog: () -> Unit,
    onUpdateTutorComposerText: (String) -> Unit,
    onSendGrokTutorPrompt: (String) -> Unit,
    onOpenDiagramModal: (DiagramAttachment) -> Unit,
    onOpenDiagramSplitScreen: (DiagramAttachment) -> Unit,
    onPreviewCatalogDiagram: (ChapterDiagramRef) -> Unit,
    onToggleDiagramSplitScreen: () -> Unit,
    onCloseDiagramViewer: () -> Unit,
    onZoomDiagram: (Int) -> Unit,
    onResetDiagramZoom: () -> Unit,
    onCycleQuizArenaBatch: () -> Unit,
    onSelectQuizArenaSubject: (String?) -> Unit,
    onRequestStartChapterQuiz: (subjectId: String, chapterId: String) -> Unit,
    onDismissQuizModeGate: () -> Unit,
    onConfirmStartQuizMode: (TestArenaMode) -> Unit,
    onSelectQuizArenaOption: (Int) -> Unit,
    onClearQuizArenaOption: () -> Unit,
    onToggleQuizMarkForReview: () -> Unit,
    onJumpToQuizQuestion: (Int) -> Unit,
    onToggleQuizPalette: () -> Unit,
    onSubmitQuizArenaSession: () -> Unit,
    onExitQuizArenaSession: () -> Unit,
    onRetryMissedQuizQuestions: () -> Unit,
    onRetakeFullQuiz: () -> Unit,
    onStudyWeakChapterInTutor: (batchId: String, chapterId: String) -> Unit,
    phase163Actions: Phase163Actions,
    phase164Actions: Phase164Actions,
) {
    val spatialSpring = uiState.settingsPrefs.motionIntensity.springSpec<IntOffset>()

    // 1.7.0 Strict Once-Daily Opening Gate & Improvements Summary Overlay
    if (uiState.onceDailyGateStage != OnceDailyGateStage.UNLOCKED_TODAY) {
        val timerState = uiState.studyTimerGroupState
        val isAutoRevisionActive = timerState.isAutoTimerActive && timerState.timerSource == TimerSessionSource.AUTO_REVISION
        val isAutoFlashcardsActive = timerState.isAutoTimerActive && timerState.timerSource == TimerSessionSource.AUTO_FLASHCARDS

        when (uiState.onceDailyGateStage) {
            OnceDailyGateStage.GATE_LOCKED -> {
                when (uiState.homeCommandState.activeDailyPage) {
                    DailyPageRoute.TODAY_REVISION -> TodayRevisionPage(
                        state = uiState.homeCommandState,
                        appTheme = uiState.appTheme,
                        isWideLayout = isWideLayout,
                        clockTickFlow = clockTickFlow,
                        isAutoTimerActive = isAutoRevisionActive,
                        onBackToHome = onCloseDailyPage,
                        onMarkComplete = onCompleteTodayRevision,
                    )

                    DailyPageRoute.TODAY_FLASHCARDS -> TodayFlashcardsPage(
                        state = uiState.homeCommandState,
                        appTheme = uiState.appTheme,
                        isWideLayout = isWideLayout,
                        clockTickFlow = clockTickFlow,
                        isAutoTimerActive = isAutoFlashcardsActive,
                        onBackToHome = onCloseDailyPage,
                        onFlipCard = onFlipDailyFlashcard,
                        onStepCard = onStepDailyFlashcard,
                        onMarkComplete = onCompleteTodayFlashcards,
                    )

                    null -> OnceDailyOpeningGateScreen(
                        uiState = uiState,
                        isWideLayout = isWideLayout,
                        onOpenDailyPage = onOpenDailyPage,
                    )
                }
            }

            OnceDailyGateStage.IMPROVEMENTS_SUMMARY -> DailyImprovementsSummaryScreen(
                uiState = uiState,
                isWideLayout = isWideLayout,
                onEnterRealHome = phase164Actions.onFinishImprovementsAndEnterHome,
            )

            OnceDailyGateStage.UNLOCKED_TODAY -> Unit
        }
        return
    }

    AnimatedContent(
        targetState = if (uiState.isSettingsOpen) null else uiState.activeTab,
        transitionSpec = {
            val initOrd = initialState?.ordinal ?: 99
            val targetOrd = targetState?.ordinal ?: 99
            val direction = if (targetOrd >= initOrd) 1 else -1
            (fadeIn(animationSpec = tween(220)) +
                slideInHorizontally(animationSpec = spatialSpring) { fullWidth ->
                    direction * (fullWidth / 14)
                }) togetherWith
                (fadeOut(animationSpec = tween(160)) +
                    slideOutHorizontally(animationSpec = spatialSpring) { fullWidth ->
                        -direction * (fullWidth / 18)
                    })
        },
        label = "workspaceStageTransition",
    ) { tab ->
        when (tab) {
            null -> SettingsScreen(
                uiState = uiState,
                activeTheme = uiState.appTheme,
                activeMood = uiState.accentMood,
                focusMode = uiState.focusMode,
                ragHubState = uiState.settingsRagHubState,
                settingsPrefs = uiState.settingsPrefs,
                isWideLayout = isWideLayout,
                onSelectSection = phase163Actions.onSelectSettingsSection,
                onNavigateRoute = phase164Actions.onNavigateSettingsRoute,
                onPopRoute = phase164Actions.onPopSettingsRoute,
                onSelectTheme = onSelectAppTheme,
                onSelectClockTheme = phase164Actions.onSelectClockTheme,
                onToggleAutoPairClockWithTheme = phase164Actions.onToggleAutoPairClockWithTheme,
                onSelectMotionIntensity = phase164Actions.onSelectMotionIntensity,
                onSelectLayoutDensity = phase164Actions.onSelectLayoutDensity,
                onAdjustDefaultFocusMinutes = phase164Actions.onAdjustDefaultFocusMinutes,
                onAdjustDefaultBreakMinutes = phase164Actions.onAdjustDefaultBreakMinutes,
                onToggleAutoLogStudy = phase164Actions.onToggleAutoLogStudySessions,
                onSelectSubjectIndicatorStyle = phase164Actions.onSelectSubjectIndicatorStyle,
                onSelectAccentMood = onSelectAccentMood,
                onToggleFocusMode = onToggleFocusMode,
                onToggleAiPlanner = phase163Actions.onToggleStandaloneAiPlanner,
                onAdjustManualEditCap = phase164Actions.onAdjustManualTaskEditCap,
                onSelectRagFile = phase163Actions.onSelectSettingsRagFile,
                onUpdateRagUserNote = phase163Actions.onUpdateSettingsRagUserNote,
                onRunRagAiOptimization = phase163Actions.onRunSettingsRagAiOptimization,
                onReplayDailyGatePreview = phase164Actions.onReplayDailyGatePreview,
                onRequestResetDemoState = phase164Actions.onRequestResetDemoState,
                onConfirmResetDemoState = phase164Actions.onConfirmResetDemoState,
                onDismissResetDemoDialog = phase164Actions.onDismissResetDemoDialog,
                onCloseSettings = onCloseSettings,
            )

            WorkspaceTab.HOME -> HomeCommandCenter(
                uiState = uiState,
                clockTickFlow = clockTickFlow,
                isWideLayout = isWideLayout,
                onOpenSettings = onOpenSettings,
                onToggleFocusMode = onToggleFocusMode,
                onSelectAccentMood = onSelectAccentMood,
                onCycleAccentMood = onCycleAccentMood,
                onCyclePrimaryBatch = onCyclePrimaryBatch,
                onOpenDailyPage = onOpenDailyPage,
                onCloseDailyPage = onCloseDailyPage,
                onCompleteTodayRevision = onCompleteTodayRevision,
                onFlipDailyFlashcard = onFlipDailyFlashcard,
                onStepDailyFlashcard = onStepDailyFlashcard,
                onCompleteTodayFlashcards = onCompleteTodayFlashcards,
                onToggleTodayRevisionCompleted = onToggleTodayRevisionCompleted,
                onToggleTodayFlashcardsCompleted = onToggleTodayFlashcardsCompleted,
                onToggleStudyGateTestOverride = onToggleStudyGateTestOverride,
                onStartTodaysNewStudy = onStartTodaysNewStudy,
                onQuickOpenAiTutor = { onSelectTab(WorkspaceTab.AI_TUTOR) },
                onQuickOpenQuizzes = { onSelectTab(WorkspaceTab.QUIZZES) },
                onQuickOpenStudyTimer = { onSelectTab(WorkspaceTab.TIMER_GROUP) },
                onQuickOpenPlanner = { onSelectTab(WorkspaceTab.DAILY_PLANNER) },
                onOpenHomeClockTagPicker = phase164Actions.onOpenHomeClockTagPicker,
                onDismissHomeClockTagPicker = phase164Actions.onDismissHomeClockTagPicker,
                onSelectHomeClockBatch = phase164Actions.onSelectHomeClockBatch,
                onSelectHomeClockSubject = phase164Actions.onSelectHomeClockSubject,
                onSelectHomeClockChapter = phase164Actions.onSelectHomeClockChapter,
                onSelectHomeClockLecture = phase164Actions.onSelectHomeClockLecture,
                onConfirmHomeClockTagSelection = phase164Actions.onConfirmHomeClockTagSelection,
                onStartHomeClockUntagged = phase164Actions.onStartHomeClockUntagged,
                onTogglePlannerUserTask = phase164Actions.onTogglePlannerUserTaskCompleted,
                onAdjustDefaultFocusMinutes = phase164Actions.onAdjustDefaultFocusMinutes,
                onAdjustDefaultBreakMinutes = phase164Actions.onAdjustDefaultBreakMinutes,
                onSelectClockTheme = phase164Actions.onSelectClockTheme,
                onTriggerHomeTimerPowerAction = phase164Actions.onTriggerHomeTimerPowerAction,
                onToggleFocusLockArmed = phase164Actions.onToggleFocusLockArmed,
                onToggleHardwareTimerMode = phase164Actions.onToggleHardwareTimerMode,
                onCycleHardwareFocusDial = phase164Actions.onCycleHardwareFocusDial,
                onCycleHardwareBreakDial = phase164Actions.onCycleHardwareBreakDial,
                onOpenClockThemesSettings = {
                    phase164Actions.onOpenSettingsAtRoute(SettingsCategoryRoute.CLOCK_THEME)
                },
            )

            WorkspaceTab.BATCHES -> BatchesScreen(
                batchesState = uiState.batchesState,
                primaryBatchId = uiState.primaryBatchId,
                activeThemeMood = uiState.accentMood,
                isWideLayout = isWideLayout,
                onOpenSettings = onOpenSettings,
                onSelectBatch = onSelectBatch,
                onSetPrimaryBatch = onSetPrimaryBatch,
                onToggleExpandSubject = onToggleExpandSubject,
                onToggleExpandChapter = onToggleExpandChapterInBatches,
                onToggleChapterCompleted = onToggleChapterCompleted,
                onToggleLectureCompleted = onToggleLectureCompleted,
                onOpenCrudDialog = onOpenBatchCrudDialog,
                onCloseCrudDialog = onCloseBatchCrudDialog,
                onEditBatch = onEditBatch,
                onDeleteBatch = onDeleteBatch,
                onAddSubject = onAddSubjectToBatch,
                onEditSubject = onEditSubject,
                onDeleteSubject = onDeleteSubject,
                onAddChapter = onAddChapterToSubject,
                onEditChapter = onEditChapter,
                onDeleteChapter = onDeleteChapter,
                onAddLecture = onAddLectureToChapter,
                onEditLecture = onEditLecture,
                onDeleteLecture = onDeleteLecture,
                onOpenBuilder = onOpenCreateBatchBuilder,
                onCloseBuilder = onCloseCreateBatchBuilder,
                onCreateBatch = onCreateCustomBatch,
            )

            WorkspaceTab.VAULT -> PwVaultScreen(
                state = uiState.pwVaultState,
                batches = uiState.batchesState.batches,
                isWideLayout = isWideLayout,
                onOpenSettings = onOpenSettings,
                onCycleBatch = onCyclePrimaryBatch,
                onSelectSubject = onSelectPwVaultSubject,
                onSelectChapter = onSelectPwVaultChapter,
                onSelectLecture = onSelectPwVaultLecture,
                onSelectSubView = onSelectPwVaultSubView,
                onToggleExpandClassNote = onToggleExpandedClassNote,
                onSelectPreviewFlashcard = onSelectPreviewFlashcard,
                onFlipPreviewFlashcard = onFlipPreviewFlashcard,
                onOpenCommandPalette = onOpenVaultCommandPalette,
                onCloseCommandPalette = onCloseVaultCommandPalette,
                onUpdatePaletteQuery = onUpdateVaultPaletteQuery,
                onSelectPaletteSubjectFilter = onSelectVaultPaletteSubjectFilter,
                onSelectPaletteCategoryFilter = onSelectVaultPaletteCategoryFilter,
                onClearPaletteFilters = onClearVaultPaletteFilters,
                onJumpToLectureFromPalette = onJumpToVaultLectureFromPalette,
            )

            WorkspaceTab.QUIZZES -> PwTestArenaScreen(
                state = uiState.pwQuizArenaState,
                batches = uiState.batchesState.batches,
                subjectsByBatch = uiState.pwVaultState.subjectsByBatch,
                isWideLayout = isWideLayout,
                onOpenSettings = onOpenSettings,
                onCycleBatch = onCycleQuizArenaBatch,
                onSelectSubject = onSelectQuizArenaSubject,
                onRequestStartChapterQuiz = onRequestStartChapterQuiz,
                onDismissModeGate = onDismissQuizModeGate,
                onConfirmStartMode = onConfirmStartQuizMode,
                onSelectOption = onSelectQuizArenaOption,
                onClearOption = onClearQuizArenaOption,
                onToggleMarkForReview = onToggleQuizMarkForReview,
                onJumpToQuestion = onJumpToQuizQuestion,
                onTogglePalette = onToggleQuizPalette,
                onSubmitTest = onSubmitQuizArenaSession,
                onExitSession = onExitQuizArenaSession,
                onRetryMissed = onRetryMissedQuizQuestions,
                onRetakeFull = onRetakeFullQuiz,
                onStudyWeakChapterInTutor = onStudyWeakChapterInTutor,
            )

            WorkspaceTab.AI_TUTOR -> GrokAiTutorScreen(
                state = uiState.grokTutorState,
                batches = uiState.batchesState.batches,
                subjectsByBatch = uiState.pwVaultState.subjectsByBatch,
                isWideLayout = isWideLayout,
                onOpenSettings = onOpenSettings,
                onToggleSidebar = onToggleTutorSidebar,
                onCloseSidebar = onCloseTutorSidebar,
                onStartNewChat = onStartNewTutorChat,
                onSelectSession = onSelectTutorSession,
                onOpenChapterPicker = onOpenTutorChapterPicker,
                onCloseChapterPicker = onCloseTutorChapterPicker,
                onConfirmLinkedChapters = onConfirmTutorLinkedChapters,
                onOpenRagIndexDialog = onOpenTutorRagIndexDialog,
                onCloseRagIndexDialog = onCloseTutorRagIndexDialog,
                onUpdateComposerText = onUpdateTutorComposerText,
                onSendPrompt = onSendGrokTutorPrompt,
                onOpenDiagramModal = onOpenDiagramModal,
                onOpenDiagramSplitScreen = onOpenDiagramSplitScreen,
                onPreviewCatalogDiagram = onPreviewCatalogDiagram,
                onToggleDiagramSplitScreen = onToggleDiagramSplitScreen,
                onCloseDiagramViewer = onCloseDiagramViewer,
                onZoomDiagram = onZoomDiagram,
                onResetDiagramZoom = onResetDiagramZoom,
            )

            WorkspaceTab.DAILY_PLANNER -> StandaloneDailyPlannerScreen(
                state = uiState.standalonePlannerState,
                motionIntensity = uiState.settingsPrefs.motionIntensity,
                isWideLayout = isWideLayout,
                onOpenSettings = onOpenSettings,
                onOpenRagInSettings = phase163Actions.onOpenSettingsAtRagFile,
                onSetAiSidePanelOpen = phase164Actions.onSetPlannerAiSidePanelOpen,
                onReopenZeroContextWindow = phase163Actions.onReopenPlannerZeroContextWindow,
                onOpenSimulatedRagSheet = phase164Actions.onOpenSimulatedRagSheet,
                onCloseSimulatedRagSheet = phase164Actions.onCloseSimulatedRagSheet,
                onSimulateFirstTimeIngestion = phase163Actions.onSimulateFirstTimePlannerIngestion,
                onRefreshRag2 = phase163Actions.onRefreshPlannerRag2,
                onToggleScheduleBlockCompleted = phase163Actions.onToggleStandaloneTaskCompleted,
                onOpenAppealForBlock = phase164Actions.onOpenAppealForBlock,
                onSelectAppealPresetReason = phase164Actions.onSelectAppealPresetReason,
                onUpdateAppealCustomReason = phase164Actions.onUpdateAppealCustomReason,
                onSubmitAppeal = phase164Actions.onSubmitAppeal,
                onApplyApprovedAppeal = phase164Actions.onApplyApprovedAppeal,
                onDismissAppeal = phase164Actions.onDismissAppeal,
                onToggleUserTaskCompleted = phase164Actions.onTogglePlannerUserTaskCompleted,
                onAddUserTask = phase164Actions.onAddPlannerUserTask,
                onManualEditUserTask = phase164Actions.onManualEditPlannerUserTask,
                onRequestAiReauthorizeManualEdits = phase164Actions.onRequestAiReauthorizeManualEdits,
                onUpdateAiSideComposer = phase164Actions.onUpdatePlannerAiSideComposer,
                onSendAiSidePrompt = phase164Actions.onSendPlannerAiSidePrompt,
                onAcceptAiProposal = phase164Actions.onAcceptPlannerAiProposal,
                onRejectAiProposal = phase164Actions.onRejectPlannerAiProposal,
                onDismissStatusNotice = phase163Actions.onDismissPlannerNotice,
            )

            WorkspaceTab.TIMER_GROUP -> {
                val timerSubjects = remember(uiState.pwVaultState.subjectsByBatch, uiState.primaryBatchId, uiState.primaryBatch) {
                    val vaultSubjects = uiState.pwVaultState.subjectsByBatch[uiState.primaryBatchId].orEmpty()
                    if (vaultSubjects.isNotEmpty()) {
                        vaultSubjects
                    } else {
                        uiState.primaryBatch.subjects.map { sub ->
                            VaultSubjectNode(
                                id = sub.id,
                                batchId = uiState.primaryBatchId,
                                name = sub.name,
                                accentMood = sub.accentMood,
                                chapters = emptyList(),
                            )
                        }
                    }
                }
                StudyTimerAndGroupScreen(
                    state = uiState.studyTimerGroupState,
                    clockTickFlow = clockTickFlow,
                    clockTheme = uiState.settingsPrefs.clockTheme,
                    motionIntensity = uiState.settingsPrefs.motionIntensity,
                    subjects = timerSubjects,
                    isWideLayout = isWideLayout,
                    onExitToHome = { onSelectTab(WorkspaceTab.HOME) },
                    onOpenVaultWhileTimerActive = phase163Actions.onOpenVaultWhileTimerActive,
                    onSelectClockTheme = phase164Actions.onSelectClockTheme,
                    onSelectMode = phase163Actions.onSelectTimerMode,
                    onApplyPomodoroPreset = phase163Actions.onApplyPomodoroPreset,
                    onAdjustCustomTimerSeconds = phase164Actions.onAdjustCustomTimerSeconds,
                    onSwitchPomodoroPhase = phase163Actions.onSwitchPomodoroPhase,
                    onAddFiveMinutes = phase163Actions.onAddFiveMinutesToTimer,
                    onRequestStartFromMainButton = phase163Actions.onRequestStartFromMainTimerButton,
                    onQuickStartSubject = phase163Actions.onQuickStartSubjectTimer,
                    onConfirmStartWithTag = phase163Actions.onConfirmStartTimerWithTag,
                    onSkipStartTagless = phase163Actions.onSkipStartTimerTagless,
                    onDismissStartTagDialog = phase163Actions.onDismissStartTagDialog,
                    onPauseResumeTimer = phase163Actions.onPauseOrResumeStudyTimer,
                    onResetTimer = phase163Actions.onResetStudyTimer,
                    onStopAndLogTimer = phase163Actions.onStopAndLogStudyTimer,
                    onToggleFocusLock = phase164Actions.onToggleFocusLockArmed,
                    onToggleHardwareMode = phase164Actions.onToggleHardwareTimerMode,
                    onRotateHardwareFocusDial = phase164Actions.onCycleHardwareFocusDial,
                    onRotateHardwareBreakDial = phase164Actions.onCycleHardwareBreakDial,
                    onToggleSoundscapePlaying = phase164Actions.onToggleSoundscapePlaying,
                    onSelectSoundscapeProfile = phase164Actions.onSelectSoundscapeProfile,
                    onUpdateSoundscapeVolume = phase164Actions.onUpdateSoundscapeVolume,
                    onSetSplitPosture = phase164Actions.onSetSplitPosture,
                    onToggleSplitView = phase164Actions.onToggleSplitView,
                    onOpenStatsSheet = phase163Actions.onOpenTimerStatsSheet,
                    onCloseStatsSheet = phase163Actions.onCloseTimerStatsSheet,
                    onJoinGroup = phase163Actions.onJoinYptGroup,
                    onOpenCreateGroupDialog = phase163Actions.onOpenCreateYptGroupDialog,
                    onCloseCreateGroupDialog = phase163Actions.onCloseCreateYptGroupDialog,
                    onCreatePublicGroup = phase163Actions.onCreatePublicYptGroup,
                    onSelectUserStatus = phase163Actions.onSelectYptUserStatus,
                    onInspectYptMember = phase164Actions.onInspectYptMember,
                    onSendSilentBoost = phase164Actions.onSendSilentBoost,
                    onOpenAllowedAppsSheet = phase164Actions.onOpenAllowedAppsSheet,
                    onCloseAllowedAppsSheet = phase164Actions.onCloseAllowedAppsSheet,
                    onToggleAllowedApp = phase164Actions.onToggleAllowedApp,
                    onDismissLockNotice = phase163Actions.onDismissSingleTimerLockNotice,
                )
            }
        }
    }
}
