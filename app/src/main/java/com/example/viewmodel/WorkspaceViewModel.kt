package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.diagram.PrivateDiagramStore
import com.example.data.mock.Phase162MockData
import com.example.data.mock.Phase163MockData
import com.example.model.ActiveQuizSession
import com.example.model.AiPermissionRequest
import com.example.model.AppRagFileId
import com.example.model.AppSettingsPreferences
import com.example.model.BatchChapter
import com.example.model.BatchCrudDialog
import com.example.model.BatchSubject
import com.example.model.BatchesUiState
import com.example.model.ChapterDiagramRef
import com.example.model.ClockThemeId
import com.example.model.CounterProposal
import com.example.model.DailyFlashcardItem
import com.example.model.DailyPageRoute
import com.example.model.DailyRevisionBrief
import com.example.model.DiagramAttachment
import com.example.model.DiagramViewerState
import com.example.model.FlashcardHubMode
import com.example.model.FlashcardRating
import com.example.model.FlashcardsMistakesUiState
import com.example.model.FocusMode
import com.example.model.GrokTutorUiState
import com.example.model.HomeClockTagPickerState
import com.example.model.HomeCommandState
import com.example.model.InspectSelection
import com.example.model.LayoutDensityMode
import com.example.model.LiveClockTick
import com.example.model.LoggedTopic
import com.example.model.MaterialType
import com.example.model.MistakeCategory
import com.example.model.MotionIntensity
import com.example.model.OnceDailyGateStage
import com.example.model.PermissionRequestAction
import com.example.model.PermissionVerdictPhase
import com.example.model.Phase12MockData
import com.example.model.Phase13MockData
import com.example.model.Phase14MockData
import com.example.model.Phase15MockData
import com.example.model.Phase161MockData
import com.example.model.PlannerAiDecisionOutcome
import com.example.model.PlannerAiGateActionType
import com.example.model.PlannerAiGateRequest
import com.example.model.PlannerAiProposalStatus
import com.example.model.PlannerAiScheduleProposal
import com.example.model.PlannerAiSideMessage
import com.example.model.PlannerAppealOutcome
import com.example.model.PlannerAppealRequest
import com.example.model.PlannerApprovalStatus
import com.example.model.PlannerBlock
import com.example.model.PlannerBlockCategory
import com.example.model.PlannerUserTask
import com.example.model.PomodoroPhase
import com.example.model.PomodoroRingStyle
import com.example.model.PresetSubjectTemplate
import com.example.model.PwQuizArenaUiState
import com.example.model.PwVaultUiState
import com.example.model.QuizAttemptSummary
import com.example.model.QuizMode
import com.example.model.RevisionQuizTabMode
import com.example.model.RevisionQuizUiState
import com.example.model.SettingsCategoryRoute
import com.example.model.SettingsSectionTab
import com.example.model.SpacedFlashcard
import com.example.model.SpacedIntervalBucket
import com.example.model.SpacedReviewItem
import com.example.model.SplitPosture
import com.example.model.StandalonePlannerTask
import com.example.model.StudyBatch
import com.example.model.StudySessionLogEntry
import com.example.model.StudyTimerGroupUiState
import com.example.model.StudyTimerMode
import com.example.model.SubjectIndicatorStyle
import com.example.model.SubjectMastery
import com.example.model.TestArenaMode
import com.example.model.TimerSessionSource
import com.example.model.TimerSplitRatio
import com.example.model.TutorChatMessage
import com.example.model.TutorChatSession
import com.example.model.TutorMessage
import com.example.model.TutorPlannerMode
import com.example.model.TutorPlannerUiState
import com.example.model.VaultCategorySubView
import com.example.model.VaultChapterNode
import com.example.model.VaultLectureNode
import com.example.model.VaultMaterial
import com.example.model.VaultPaletteFocus
import com.example.model.VaultSubjectNode
import com.example.model.VaultUiState
import com.example.model.WeakTopicDiagnostic
import com.example.model.WorkspaceTab
import com.example.model.WorkspaceUiState
import com.example.model.YptGroupMember
import com.example.model.YptMemberStatus
import com.example.model.YptStudyGroup
import com.example.model.formatClockMinutes
import com.example.model.formatDurationCompactHm
import com.example.ui.theme.AccentMood
import com.example.ui.theme.AppThemeId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkspaceViewModel(application: Application) : AndroidViewModel(application) {

    private val diagramStore = PrivateDiagramStore(application.applicationContext)
    private val dailyGatePrefs = application.applicationContext.getSharedPreferences(
        "ghickin_daily_gate_prefs",
        Context.MODE_PRIVATE,
    )

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun isDailyGateCompletedToday(): Boolean =
        dailyGatePrefs.getString("completed_date", null) == todayDateKey()

    private fun markDailyGateCompletedToday() {
        dailyGatePrefs.edit().putString("completed_date", todayDateKey()).apply()
    }

    private fun clearDailyGateCompletion() {
        dailyGatePrefs.edit().remove("completed_date").apply()
    }

    private val _uiState = MutableStateFlow(createInitialMockState())
    val uiState: StateFlow<WorkspaceUiState> = _uiState.asStateFlow()

    /**
     * Dedicated 1-second leaf tick stream so MainActivity, WorkspaceShell, NavRail,
     * and non-clock UI cards NEVER recompose on timer ticks.
     */
    private val _clockTick = MutableStateFlow(LiveClockTick())
    val clockTick: StateFlow<LiveClockTick> = _clockTick.asStateFlow()

    private var tutorReplyJob: Job? = null
    private var grokTutorReplyJob: Job? = null
    private var permissionEvalJob: Job? = null
    private var examTimerJob: Job? = null
    private var studyTimerJob: Job? = null

    // --- Phase 1.1 Workspace & Home Actions ---

    fun selectTab(tab: WorkspaceTab) {
        _uiState.update { state ->
            // Strict Once-Daily Gate: cannot switch tabs until today's check-in finishes
            if (state.onceDailyGateStage != OnceDailyGateStage.UNLOCKED_TODAY) {
                return@update state
            }
            // Vault-Only Lockout while manual Study Timer is active
            if (state.studyTimerGroupState.isManualTimerLocked &&
                tab != WorkspaceTab.TIMER_GROUP &&
                tab != WorkspaceTab.VAULT
            ) {
                return@update state.copy(
                    studyTimerGroupState = state.studyTimerGroupState.copy(
                        singleTimerLockNotice = "Timer active — only Vault is accessible until you finish or reset your session.",
                    ),
                )
            }
            val updatedPlanner = if (tab == WorkspaceTab.DAILY_PLANNER && state.activeTab != WorkspaceTab.DAILY_PLANNER) {
                // Strict Zero-Context Carryover on every Daily Planner window open
                state.standalonePlannerState.copy(
                    windowSessionNumber = state.standalonePlannerState.windowSessionNumber + 1,
                    zeroContextTurnCount = 0,
                    pendingGate = null,
                )
            } else {
                state.standalonePlannerState
            }
            state.copy(
                activeTab = tab,
                isSettingsOpen = false,
                inspectSelection = null,
                standalonePlannerState = updatedPlanner,
            )
        }
    }

    fun selectAppTheme(theme: AppThemeId) {
        _uiState.update { state ->
            val updatedClock = if (state.settingsPrefs.autoPairClockWithTheme) {
                ClockThemeId.defaultForAppTheme(theme)
            } else {
                state.settingsPrefs.clockTheme
            }
            state.copy(
                appTheme = theme,
                settingsPrefs = state.settingsPrefs.copy(clockTheme = updatedClock),
            )
        }
    }

    fun openSettings(initialRoute: SettingsCategoryRoute? = null) {
        if (_uiState.value.studyTimerGroupState.isManualTimerLocked) return
        if (_uiState.value.onceDailyGateStage != OnceDailyGateStage.UNLOCKED_TODAY) return
        _uiState.update { state ->
            state.copy(
                isSettingsOpen = true,
                settingsPrefs = state.settingsPrefs.copy(activeSettingsRoute = initialRoute),
            )
        }
    }

    fun closeSettings() {
        _uiState.update { state ->
            state.copy(
                isSettingsOpen = false,
                settingsPrefs = state.settingsPrefs.copy(activeSettingsRoute = null),
            )
        }
    }

    fun navigateSettingsRoute(route: SettingsCategoryRoute?) {
        _uiState.update { state ->
            state.copy(
                settingsPrefs = state.settingsPrefs.copy(activeSettingsRoute = route),
            )
        }
    }

    fun popSettingsRoute() {
        _uiState.update { state ->
            if (state.settingsPrefs.activeSettingsRoute != null) {
                state.copy(settingsPrefs = state.settingsPrefs.copy(activeSettingsRoute = null))
            } else {
                state.copy(isSettingsOpen = false)
            }
        }
    }

    fun toggleAutoPairClockWithTheme(enabled: Boolean) {
        _uiState.update { state ->
            val nextClock = if (enabled) {
                ClockThemeId.defaultForAppTheme(state.appTheme)
            } else {
                state.settingsPrefs.clockTheme
            }
            state.copy(
                settingsPrefs = state.settingsPrefs.copy(
                    autoPairClockWithTheme = enabled,
                    clockTheme = nextClock,
                ),
            )
        }
    }

    fun selectAccentMood(mood: AccentMood) {
        _uiState.update { it.copy(accentMood = mood) }
    }

    fun cycleAccentMood() {
        _uiState.update { it.copy(accentMood = it.accentMood.next()) }
    }

    fun toggleFocusMode() {
        _uiState.update { state ->
            val nextMode = when (state.focusMode) {
                FocusMode.AI_READY -> FocusMode.DEEP_REVIEW
                FocusMode.DEEP_REVIEW -> FocusMode.AI_READY
            }
            state.copy(focusMode = nextMode)
        }
    }

    fun openInspect(selection: InspectSelection) {
        _uiState.update { it.copy(inspectSelection = selection) }
    }

    fun closeInspect() {
        _uiState.update { it.copy(inspectSelection = null) }
    }

    fun jumpFromInspectToTab(targetTab: WorkspaceTab) {
        _uiState.update { state ->
            state.copy(
                inspectSelection = null,
                activeTab = targetTab,
            )
        }
    }

    // --- Phase 1.2 Batches & Subject Maker Actions ---

    fun selectBatch(batchId: String) {
        _uiState.update { state ->
            val targetBatch = state.batchesState.batches.firstOrNull { it.id == batchId }
            val firstSubjectId = targetBatch?.subjects?.firstOrNull()?.id
            state.copy(
                batchesState = state.batchesState.copy(
                    selectedBatchId = batchId,
                    expandedSubjectId = firstSubjectId,
                    expandedChapterId = null,
                ),
            )
        }
    }

    fun toggleExpandSubject(subjectId: String) {
        _uiState.update { state ->
            val current = state.batchesState.expandedSubjectId
            state.copy(
                batchesState = state.batchesState.copy(
                    expandedSubjectId = if (current == subjectId) null else subjectId,
                    expandedChapterId = null,
                ),
            )
        }
    }

    fun toggleExpandChapterInBatches(chapterId: String) {
        _uiState.update { state ->
            val current = state.batchesState.expandedChapterId
            state.copy(
                batchesState = state.batchesState.copy(
                    expandedChapterId = if (current == chapterId) null else chapterId,
                ),
            )
        }
    }

    fun toggleChapterCompleted(batchId: String, subjectId: String, chapterId: String) {
        mutateVaultSubjectsForBatch(batchId) { subjects ->
            subjects.map { subject ->
                if (subject.id != subjectId) return@map subject
                subject.copy(
                    chapters = subject.chapters.map { chapter ->
                        if (chapter.id != chapterId) return@map chapter
                        val allDone = chapter.lectures.isNotEmpty() && chapter.lectures.all { it.isCompleted }
                        val targetDone = !allDone
                        chapter.copy(
                            lectures = chapter.lectures.map { lec -> lec.copy(isCompleted = targetDone) },
                        )
                    },
                )
            }
        }
    }

    // --- Phase 1.6.1.1: Full Batches / Subjects / Chapters / Lectures CRUD ---

    fun openBatchCrudDialog(dialog: BatchCrudDialog) {
        _uiState.update { state ->
            state.copy(batchesState = state.batchesState.copy(activeCrudDialog = dialog))
        }
    }

    fun closeBatchCrudDialog() {
        _uiState.update { state ->
            state.copy(batchesState = state.batchesState.copy(activeCrudDialog = null))
        }
    }

    fun editBatch(
        batchId: String,
        name: String,
        goalTag: String,
        targetDateLabel: String,
        accentMood: AccentMood,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val cleanGoal = goalTag.trim().ifEmpty { "Custom Track" }
        val cleanTarget = targetDateLabel.trim().ifEmpty { "Active Track" }
        _uiState.update { state ->
            state.copy(
                batchesState = state.batchesState.copy(
                    batches = state.batchesState.batches.map { batch ->
                        if (batch.id != batchId) batch else batch.copy(
                            name = cleanName,
                            goalTag = cleanGoal,
                            targetDateLabel = cleanTarget,
                            accentMood = accentMood,
                        )
                    },
                    activeCrudDialog = null,
                ),
            )
        }
    }

    fun deleteBatch(batchId: String) {
        _uiState.update { state ->
            if (state.batchesState.batches.size <= 1) {
                return@update state.copy(batchesState = state.batchesState.copy(activeCrudDialog = null))
            }
            val remaining = state.batchesState.batches.filterNot { it.id == batchId }
            val fallbackBatch = remaining.first()
            val nextPrimaryId = if (state.primaryBatchId == batchId) fallbackBatch.id else state.primaryBatchId
            val nextSelectedId = if (state.batchesState.selectedBatchId == batchId) fallbackBatch.id else state.batchesState.selectedBatchId
            val nextVaultBatchId = if (state.pwVaultState.selectedBatchId == batchId) nextPrimaryId else state.pwVaultState.selectedBatchId
            val updatedMap = state.pwVaultState.subjectsByBatch - batchId
            val nextVaultSubjects = updatedMap[nextVaultBatchId].orEmpty()

            state.copy(
                primaryBatchId = nextPrimaryId,
                batchesState = state.batchesState.copy(
                    batches = remaining,
                    selectedBatchId = nextSelectedId,
                    expandedSubjectId = remaining.firstOrNull { it.id == nextSelectedId }?.subjects?.firstOrNull()?.id,
                    expandedChapterId = null,
                    activeCrudDialog = null,
                ),
                pwVaultState = state.pwVaultState.copy(
                    subjectsByBatch = updatedMap,
                    selectedBatchId = nextVaultBatchId,
                    selectedSubjectId = if (state.pwVaultState.selectedBatchId == batchId) null else state.pwVaultState.selectedSubjectId,
                    selectedChapterId = if (state.pwVaultState.selectedBatchId == batchId) null else state.pwVaultState.selectedChapterId,
                    selectedLectureId = if (state.pwVaultState.selectedBatchId == batchId) null else state.pwVaultState.selectedLectureId,
                    selectedRevisionSubjectId = nextVaultSubjects.firstOrNull()?.id,
                ),
            )
        }
    }

    fun addSubjectToBatch(
        batchId: String,
        name: String,
        accentMood: AccentMood,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val now = System.currentTimeMillis()
        val subjectId = "pw_${batchId}_sub_$now"
        val chapterId = "ch_${subjectId}_1"
        val lectureId = "lec_${chapterId}_1"
        val starterLecture = createStarterLecture(
            id = lectureId,
            batchId = batchId,
            subjectId = subjectId,
            subjectName = cleanName,
            subjectMood = accentMood,
            chapterId = chapterId,
            chapterTitle = "$cleanName Foundations",
            lectureNumber = 1,
            title = "$cleanName Core Concepts & Overview",
            durationLabel = "1h 00m",
        )
        val newSubject = VaultSubjectNode(
            id = subjectId,
            batchId = batchId,
            name = cleanName,
            accentMood = accentMood,
            chapters = listOf(
                VaultChapterNode(
                    id = chapterId,
                    batchId = batchId,
                    subjectId = subjectId,
                    subjectName = cleanName,
                    subjectMood = accentMood,
                    chapterCode = "CH 01",
                    title = "$cleanName Foundations",
                    lectures = listOf(starterLecture),
                ),
            ),
        )
        mutateVaultSubjectsForBatch(
            batchId = batchId,
            expandSubjectId = subjectId,
            expandChapterId = chapterId,
        ) { subjects ->
            subjects + newSubject
        }
    }

    fun editSubject(
        batchId: String,
        subjectId: String,
        name: String,
        accentMood: AccentMood,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        mutateVaultSubjectsForBatch(batchId) { subjects ->
            subjects.map { subj ->
                if (subj.id != subjectId) return@map subj
                subj.copy(
                    name = cleanName,
                    accentMood = accentMood,
                    chapters = subj.chapters.map { ch ->
                        ch.copy(
                            subjectName = cleanName,
                            subjectMood = accentMood,
                            lectures = ch.lectures.map { lec ->
                                lec.copy(
                                    subjectName = cleanName,
                                    subjectMood = accentMood,
                                    flashcardDeck = lec.flashcardDeck.map { fc ->
                                        fc.copy(subjectName = cleanName, accentMood = accentMood)
                                    },
                                )
                            },
                        )
                    },
                )
            }
        }
    }

    fun deleteSubject(batchId: String, subjectId: String) {
        mutateVaultSubjectsForBatch(batchId) { subjects ->
            subjects.filterNot { it.id == subjectId }
        }
    }

    fun addChapterToSubject(
        batchId: String,
        subjectId: String,
        title: String,
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val now = System.currentTimeMillis()
        val chapterId = "ch_${subjectId}_$now"
        mutateVaultSubjectsForBatch(
            batchId = batchId,
            expandSubjectId = subjectId,
            expandChapterId = chapterId,
        ) { subjects ->
            subjects.map { subj ->
                if (subj.id != subjectId) return@map subj
                val nextIndex = subj.chapters.size + 1
                val code = "CH " + nextIndex.toString().padStart(2, '0')
                val starterLec = createStarterLecture(
                    id = "lec_${chapterId}_1",
                    batchId = batchId,
                    subjectId = subjectId,
                    subjectName = subj.name,
                    subjectMood = subj.accentMood,
                    chapterId = chapterId,
                    chapterTitle = cleanTitle,
                    lectureNumber = 1,
                    title = "$cleanTitle — Lecture 01",
                    durationLabel = "1h 10m",
                )
                subj.copy(
                    chapters = subj.chapters + VaultChapterNode(
                        id = chapterId,
                        batchId = batchId,
                        subjectId = subjectId,
                        subjectName = subj.name,
                        subjectMood = subj.accentMood,
                        chapterCode = code,
                        title = cleanTitle,
                        lectures = listOf(starterLec),
                    ),
                )
            }
        }
    }

    fun editChapter(
        batchId: String,
        subjectId: String,
        chapterId: String,
        title: String,
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        mutateVaultSubjectsForBatch(batchId) { subjects ->
            subjects.map { subj ->
                if (subj.id != subjectId) return@map subj
                subj.copy(
                    chapters = subj.chapters.map { ch ->
                        if (ch.id != chapterId) return@map ch
                        ch.copy(
                            title = cleanTitle,
                            lectures = ch.lectures.map { lec ->
                                lec.copy(
                                    chapterTitle = cleanTitle,
                                    flashcardDeck = lec.flashcardDeck.map { fc ->
                                        fc.copy(chapterTitle = cleanTitle)
                                    },
                                )
                            },
                        )
                    },
                )
            }
        }
    }

    fun deleteChapter(batchId: String, subjectId: String, chapterId: String) {
        mutateVaultSubjectsForBatch(batchId) { subjects ->
            subjects.map { subj ->
                if (subj.id != subjectId) return@map subj
                val remaining = subj.chapters.filterNot { it.id == chapterId }
                    .mapIndexed { idx, ch ->
                        ch.copy(chapterCode = "CH " + (idx + 1).toString().padStart(2, '0'))
                    }
                subj.copy(chapters = remaining)
            }
        }
    }

    fun addLectureToChapter(
        batchId: String,
        subjectId: String,
        chapterId: String,
        title: String,
        durationLabel: String,
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanDuration = durationLabel.trim().ifEmpty { "1h 05m" }
        val lectureId = "lec_${chapterId}_${System.currentTimeMillis()}"
        mutateVaultSubjectsForBatch(
            batchId = batchId,
            expandSubjectId = subjectId,
            expandChapterId = chapterId,
        ) { subjects ->
            subjects.map { subj ->
                if (subj.id != subjectId) return@map subj
                subj.copy(
                    chapters = subj.chapters.map { ch ->
                        if (ch.id != chapterId) return@map ch
                        val nextNum = ch.lectures.size + 1
                        val newLecture = createStarterLecture(
                            id = lectureId,
                            batchId = batchId,
                            subjectId = subjectId,
                            subjectName = subj.name,
                            subjectMood = subj.accentMood,
                            chapterId = chapterId,
                            chapterTitle = ch.title,
                            lectureNumber = nextNum,
                            title = cleanTitle,
                            durationLabel = cleanDuration,
                        )
                        ch.copy(lectures = ch.lectures + newLecture)
                    },
                )
            }
        }
    }

    fun editLecture(
        batchId: String,
        subjectId: String,
        chapterId: String,
        lectureId: String,
        title: String,
        durationLabel: String,
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanDuration = durationLabel.trim().ifEmpty { "1h 05m" }
        mutateVaultSubjectsForBatch(batchId) { subjects ->
            subjects.map { subj ->
                if (subj.id != subjectId) return@map subj
                subj.copy(
                    chapters = subj.chapters.map { ch ->
                        if (ch.id != chapterId) return@map ch
                        ch.copy(
                            lectures = ch.lectures.map { lec ->
                                if (lec.id != lectureId) return@map lec
                                val slug = cleanTitle.replace(Regex("[^A-Za-z0-9]+"), "_").take(26)
                                lec.copy(
                                    title = cleanTitle,
                                    durationLabel = cleanDuration,
                                    notesTitle = "${lec.lectureCode}_${slug}_Notes.pdf",
                                    classLabel = "Class ${lec.lectureNumber.toString().padStart(2, '0')} · ${cleanTitle.take(24)}",
                                )
                            },
                        )
                    },
                )
            }
        }
    }

    fun toggleLectureCompleted(
        batchId: String,
        subjectId: String,
        chapterId: String,
        lectureId: String,
    ) {
        mutateVaultSubjectsForBatch(batchId) { subjects ->
            subjects.map { subj ->
                if (subj.id != subjectId) return@map subj
                subj.copy(
                    chapters = subj.chapters.map { ch ->
                        if (ch.id != chapterId) return@map ch
                        ch.copy(
                            lectures = ch.lectures.map { lec ->
                                if (lec.id != lectureId) lec else lec.copy(isCompleted = !lec.isCompleted)
                            },
                        )
                    },
                )
            }
        }
    }

    fun deleteLecture(
        batchId: String,
        subjectId: String,
        chapterId: String,
        lectureId: String,
    ) {
        mutateVaultSubjectsForBatch(batchId) { subjects ->
            subjects.map { subj ->
                if (subj.id != subjectId) return@map subj
                subj.copy(
                    chapters = subj.chapters.map { ch ->
                        if (ch.id != chapterId) return@map ch
                        val remaining = ch.lectures.filterNot { it.id == lectureId }
                            .mapIndexed { idx, lec ->
                                val num = idx + 1
                                lec.copy(
                                    lectureNumber = num,
                                    lectureCode = "L" + num.toString().padStart(2, '0'),
                                )
                            }
                        ch.copy(lectures = remaining)
                    },
                )
            }
        }
    }

    private fun mutateVaultSubjectsForBatch(
        batchId: String,
        expandSubjectId: String? = null,
        expandChapterId: String? = null,
        transform: (List<VaultSubjectNode>) -> List<VaultSubjectNode>,
    ) {
        _uiState.update { state ->
            val currentSubjects = state.pwVaultState.subjectsByBatch[batchId].orEmpty()
            val updatedSubjects = transform(currentSubjects)
            val updatedMap = state.pwVaultState.subjectsByBatch + (batchId to updatedSubjects)
            val syncedBatchSubjects = buildBatchSubjectsFromVault(updatedSubjects)

            val updatedBatches = state.batchesState.batches.map { batch ->
                if (batch.id != batchId) batch else batch.copy(subjects = syncedBatchSubjects)
            }

            // Clean up any dangling Vault selection pointers if an item was deleted
            val validSubject = updatedSubjects.firstOrNull { it.id == state.pwVaultState.selectedSubjectId }
            val validChapter = validSubject?.chapters?.firstOrNull { it.id == state.pwVaultState.selectedChapterId }
            val validLecture = validChapter?.lectures?.firstOrNull { it.id == state.pwVaultState.selectedLectureId }

            state.copy(
                batchesState = state.batchesState.copy(
                    batches = updatedBatches,
                    expandedSubjectId = expandSubjectId ?: state.batchesState.expandedSubjectId?.takeIf { id ->
                        syncedBatchSubjects.any { it.id == id }
                    },
                    expandedChapterId = expandChapterId ?: state.batchesState.expandedChapterId,
                    activeCrudDialog = null,
                ),
                pwVaultState = state.pwVaultState.copy(
                    subjectsByBatch = updatedMap,
                    selectedSubjectId = if (state.pwVaultState.selectedBatchId == batchId) validSubject?.id else state.pwVaultState.selectedSubjectId,
                    selectedChapterId = if (state.pwVaultState.selectedBatchId == batchId) validChapter?.id else state.pwVaultState.selectedChapterId,
                    selectedLectureId = if (state.pwVaultState.selectedBatchId == batchId) validLecture?.id else state.pwVaultState.selectedLectureId,
                ),
            )
        }
    }

    private fun createStarterLecture(
        id: String,
        batchId: String,
        subjectId: String,
        subjectName: String,
        subjectMood: AccentMood,
        chapterId: String,
        chapterTitle: String,
        lectureNumber: Int,
        title: String,
        durationLabel: String,
    ): VaultLectureNode {
        val code = "L" + lectureNumber.toString().padStart(2, '0')
        val slug = title.replace(Regex("[^A-Za-z0-9]+"), "_").take(26)
        val classLabel = "Class ${lectureNumber.toString().padStart(2, '0')} · ${title.take(24)}"
        return VaultLectureNode(
            id = id,
            batchId = batchId,
            subjectId = subjectId,
            subjectName = subjectName,
            subjectMood = subjectMood,
            chapterId = chapterId,
            chapterTitle = chapterTitle,
            lectureNumber = lectureNumber,
            lectureCode = code,
            title = title,
            durationLabel = durationLabel,
            dateLabel = "Custom Lecture",
            isCompleted = false,
            notesTitle = "${code}_${slug}_Notes.pdf",
            notesPageCount = 16,
            notesSummary = "Class notes and structured derivations for $title ($chapterTitle).",
            notesHighlights = listOf(
                "Core concepts & solved examples for $title",
                "Indexed for chapter RAG attachment in AI Tutor",
            ),
            classLabel = classLabel,
            flashcardDeck = listOf(
                DailyFlashcardItem(
                    id = "fc_${id}_1",
                    subjectName = subjectName,
                    accentMood = subjectMood,
                    chapterTitle = chapterTitle,
                    classLabel = classLabel,
                    frontPrompt = "What is the key conceptual takeaway from $title?",
                    backAnswer = "Master the core relationship and boundary conditions introduced in $title before timed drills.",
                    formulaHint = "$code · $chapterTitle",
                ),
            ),
            revisionHeadline = "Focused revision takeaways for $title.",
            revisionFormula = "$subjectName · $code Key Relationship",
            revisionKeyPoints = listOf(
                "Review primary derivation steps from $title",
                "Check common boundary traps before advancing",
            ),
        )
    }

    private fun buildBatchSubjectsFromVault(vaultSubjects: List<VaultSubjectNode>): List<BatchSubject> {
        return vaultSubjects.map { vs ->
            val batchChapters = vs.chapters.map { ch ->
                val total = ch.lectures.size
                val done = ch.lectures.count { it.isCompleted }
                val pct = if (total == 0) 0 else (done * 100) / total
                BatchChapter(
                    id = ch.id,
                    title = ch.title,
                    lectureCount = total,
                    progressPercent = pct,
                    isCompleted = total > 0 && done == total,
                    materialCount = total.coerceAtLeast(1),
                    lectures = ch.lectures,
                )
            }
            val totalLecs = vs.totalLectures
            val doneLecs = vs.completedLectures
            val mastery = if (totalLecs == 0) 0 else (doneLecs * 100) / totalLecs
            BatchSubject(
                id = vs.id,
                name = vs.name,
                accentMood = vs.accentMood,
                lectureCount = totalLecs,
                completedLectures = doneLecs,
                masteryPercent = mastery,
                chapters = batchChapters,
            )
        }
    }

    fun openCreateBatchBuilder() {
        _uiState.update { state ->
            state.copy(batchesState = state.batchesState.copy(isBuilderOpen = true))
        }
    }

    fun closeCreateBatchBuilder() {
        _uiState.update { state ->
            state.copy(batchesState = state.batchesState.copy(isBuilderOpen = false))
        }
    }

    fun createCustomBatch(
        name: String,
        goalTag: String,
        accentMood: AccentMood,
        selectedTemplates: List<PresetSubjectTemplate>,
        customSubjectName: String,
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return

        val batchId = "batch_custom_${System.currentTimeMillis()}"
        val baseSubjects = selectedTemplates.ifEmpty {
            listOf(Phase12MockData.presetSubjectTemplates.first())
        }.toMutableList()

        val customTrimmed = customSubjectName.trim()
        if (customTrimmed.isNotEmpty() && baseSubjects.none { it.name.equals(customTrimmed, ignoreCase = true) }) {
            baseSubjects.add(
                PresetSubjectTemplate(
                    id = "tmpl_custom_${System.currentTimeMillis()}",
                    name = customTrimmed,
                    accentMood = accentMood,
                    defaultLectures = 12,
                ),
            )
        }

        val starterPwSubjects = baseSubjects.mapIndexed { sIdx, template ->
            val subjectId = "pw_${batchId}_sub_$sIdx"
            val ch1Id = "${subjectId}_ch_1"
            val ch2Id = "${subjectId}_ch_2"
            val ch1Title = "${template.name} Foundations & Core Laws"
            val ch2Title = "${template.name} High-Yield Problem Patterns"
            VaultSubjectNode(
                id = subjectId,
                batchId = batchId,
                name = template.name,
                accentMood = template.accentMood,
                chapters = listOf(
                    VaultChapterNode(
                        id = ch1Id,
                        batchId = batchId,
                        subjectId = subjectId,
                        subjectName = template.name,
                        subjectMood = template.accentMood,
                        chapterCode = "CH 01",
                        title = ch1Title,
                        lectures = listOf(
                            createStarterLecture(
                                id = "pw_lec_${ch1Id}_01",
                                batchId = batchId,
                                subjectId = subjectId,
                                subjectName = template.name,
                                subjectMood = template.accentMood,
                                chapterId = ch1Id,
                                chapterTitle = ch1Title,
                                lectureNumber = 1,
                                title = "${template.name} Kickoff & Core Principles",
                                durationLabel = "1h 05m",
                            ),
                            createStarterLecture(
                                id = "pw_lec_${ch1Id}_02",
                                batchId = batchId,
                                subjectId = subjectId,
                                subjectName = template.name,
                                subjectMood = template.accentMood,
                                chapterId = ch1Id,
                                chapterTitle = ch1Title,
                                lectureNumber = 2,
                                title = "${template.name} Derivations & Boundary Cases",
                                durationLabel = "1h 12m",
                            ),
                        ),
                    ),
                    VaultChapterNode(
                        id = ch2Id,
                        batchId = batchId,
                        subjectId = subjectId,
                        subjectName = template.name,
                        subjectMood = template.accentMood,
                        chapterCode = "CH 02",
                        title = ch2Title,
                        lectures = listOf(
                            createStarterLecture(
                                id = "pw_lec_${ch2Id}_01",
                                batchId = batchId,
                                subjectId = subjectId,
                                subjectName = template.name,
                                subjectMood = template.accentMood,
                                chapterId = ch2Id,
                                chapterTitle = ch2Title,
                                lectureNumber = 1,
                                title = "${template.name} Speed Drills & PYQ Patterns",
                                durationLabel = "58m",
                            ),
                        ),
                    ),
                ),
            )
        }

        val createdSubjects = buildBatchSubjectsFromVault(starterPwSubjects)

        val newBatch = StudyBatch(
            id = batchId,
            name = trimmedName,
            goalTag = goalTag,
            accentMood = accentMood,
            targetDateLabel = "Custom Track",
            totalHoursLogged = 0,
            subjects = createdSubjects,
        )

        val firstSubject = createdSubjects.first()
        val starterMaterial = VaultMaterial(
            id = "mat_starter_${System.currentTimeMillis()}",
            batchId = batchId,
            batchName = trimmedName,
            subjectId = firstSubject.id,
            subjectName = firstSubject.name,
            subjectMood = firstSubject.accentMood,
            chapterTitle = firstSubject.chapters.first().title,
            title = "$trimmedName — Starter Syllabus Roadmap",
            type = MaterialType.PDF_NOTES,
            pageCount = 10,
            fileSizeLabel = "1.6 MB",
            lastOpenedLabel = "Just created",
            estimatedReadMinutes = 9,
            summary = "Auto-structured starter overview for $trimmedName covering ${createdSubjects.joinToString { it.name }}.",
            outlineSections = createdSubjects.mapIndexed { index, sub ->
                "0${index + 1} · ${sub.name} Track Blueprint"
            },
        )

        _uiState.update { state ->
            state.copy(
                batchesState = state.batchesState.copy(
                    batches = listOf(newBatch) + state.batchesState.batches,
                    selectedBatchId = batchId,
                    expandedSubjectId = firstSubject.id,
                    expandedChapterId = firstSubject.chapters.firstOrNull()?.id,
                    isBuilderOpen = false,
                ),
                vaultState = state.vaultState.copy(
                    materials = listOf(starterMaterial) + state.vaultState.materials,
                ),
                pwVaultState = state.pwVaultState.copy(
                    subjectsByBatch = state.pwVaultState.subjectsByBatch + (batchId to starterPwSubjects),
                ),
            )
        }
    }

    // --- Phase 1.2 Study Material Vault Actions ---

    fun selectVaultBatchFilter(batchId: String?) {
        _uiState.update { state ->
            state.copy(
                vaultState = state.vaultState.copy(
                    selectedBatchId = batchId,
                    selectedSubjectId = null,
                    selectedChapter = null,
                ),
            )
        }
    }

    fun selectVaultSubjectFilter(subjectId: String?) {
        _uiState.update { state ->
            state.copy(
                vaultState = state.vaultState.copy(
                    selectedSubjectId = subjectId,
                    selectedChapter = null,
                ),
            )
        }
    }

    fun selectVaultChapterFilter(chapterTitle: String?) {
        _uiState.update { state ->
            state.copy(
                vaultState = state.vaultState.copy(selectedChapter = chapterTitle),
            )
        }
    }

    fun updateVaultSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(vaultState = state.vaultState.copy(searchQuery = query))
        }
    }

    fun clearVaultFilters() {
        _uiState.update { state ->
            state.copy(
                vaultState = state.vaultState.copy(
                    selectedBatchId = null,
                    selectedSubjectId = null,
                    selectedChapter = null,
                    searchQuery = "",
                ),
            )
        }
    }

    fun previewVaultMaterial(materialId: String) {
        _uiState.update { state ->
            val toggled = if (state.vaultState.previewedMaterialId == materialId) null else materialId
            state.copy(
                vaultState = state.vaultState.copy(
                    previewedMaterialId = toggled,
                    openedReaderMaterialId = null,
                    showReaderInfoDrawer = false,
                ),
            )
        }
    }

    fun closeVaultPreview() {
        _uiState.update { state ->
            state.copy(
                vaultState = state.vaultState.copy(previewedMaterialId = null),
            )
        }
    }

    /**
     * Opens the mock PDF reader and collapses the right-hand split preview panel cleanly.
     */
    fun openVaultPdfReader(materialId: String) {
        _uiState.update { state ->
            state.copy(
                vaultState = state.vaultState.copy(
                    previewedMaterialId = null, // Collapse preview panel on open
                    openedReaderMaterialId = materialId,
                    readerCurrentPage = 1,
                    showReaderInfoDrawer = false,
                ),
            )
        }
    }

    fun closeVaultPdfReader() {
        _uiState.update { state ->
            state.copy(
                vaultState = state.vaultState.copy(
                    openedReaderMaterialId = null,
                    showReaderInfoDrawer = false,
                ),
            )
        }
    }

    fun toggleReaderInfoDrawer() {
        _uiState.update { state ->
            state.copy(
                vaultState = state.vaultState.copy(
                    showReaderInfoDrawer = !state.vaultState.showReaderInfoDrawer,
                ),
            )
        }
    }

    fun stepReaderPage(delta: Int) {
        _uiState.update { state ->
            val maxPages = state.vaultState.openedReaderMaterial?.pageCount ?: 1
            val nextPage = (state.vaultState.readerCurrentPage + delta).coerceIn(1, maxPages)
            state.copy(
                vaultState = state.vaultState.copy(readerCurrentPage = nextPage),
            )
        }
    }

    fun jumpReaderToPage(page: Int) {
        _uiState.update { state ->
            val maxPages = state.vaultState.openedReaderMaterial?.pageCount ?: 1
            state.copy(
                vaultState = state.vaultState.copy(
                    readerCurrentPage = page.coerceIn(1, maxPages),
                    showReaderInfoDrawer = false,
                ),
            )
        }
    }

    // --- Phase 1.3 Daily Revision Notes & Dual-Mode Subject Quiz Actions ---

    fun selectRevisionQuizMode(mode: RevisionQuizTabMode) {
        _uiState.update { state ->
            state.copy(
                revisionQuizState = state.revisionQuizState.copy(activeMode = mode),
            )
        }
    }

    fun selectRevisionSubject(subjectId: String) {
        _uiState.update { state ->
            state.copy(
                revisionQuizState = state.revisionQuizState.copy(
                    selectedRevisionSubjectId = subjectId,
                    isCompoundMixEnabled = false,
                ),
            )
        }
    }

    fun toggleCompoundRevisionMix() {
        _uiState.update { state ->
            state.copy(
                revisionQuizState = state.revisionQuizState.copy(
                    isCompoundMixEnabled = !state.revisionQuizState.isCompoundMixEnabled,
                ),
            )
        }
    }

    fun toggleDiagramLabels() {
        _uiState.update { state ->
            state.copy(
                revisionQuizState = state.revisionQuizState.copy(
                    showDiagramLabels = !state.revisionQuizState.showDiagramLabels,
                ),
            )
        }
    }

    fun selectQuizMode(mode: QuizMode) {
        _uiState.update { state ->
            val current = state.revisionQuizState
            val questionIds = Phase13MockData.questionIdsForSubject(
                current.allQuestions,
                current.selectedQuizSubjectId,
            )
            state.copy(
                revisionQuizState = current.copy(
                    quizMode = mode,
                    activeQuestionIds = questionIds,
                    currentQuestionIndex = 0,
                    selectedAnswers = emptyMap(),
                    questionElapsedSeconds = emptyMap(),
                    isQuizSubmitted = false,
                    isRetryMissedSession = false,
                    sessionNonce = current.sessionNonce + 1,
                ),
            )
        }
    }

    fun selectQuizSubject(subjectId: String) {
        _uiState.update { state ->
            val current = state.revisionQuizState
            val questionIds = Phase13MockData.questionIdsForSubject(current.allQuestions, subjectId)
            state.copy(
                revisionQuizState = current.copy(
                    selectedQuizSubjectId = subjectId,
                    activeQuestionIds = questionIds,
                    currentQuestionIndex = 0,
                    selectedAnswers = emptyMap(),
                    questionElapsedSeconds = emptyMap(),
                    isQuizSubmitted = false,
                    isRetryMissedSession = false,
                    sessionNonce = current.sessionNonce + 1,
                ),
            )
        }
    }

    fun selectQuizOption(questionId: String, optionIndex: Int, elapsedSeconds: Int) {
        _uiState.update { state ->
            val current = state.revisionQuizState
            if (current.isQuizSubmitted) return@update state
            // In Normal Mode, once answered the choice is locked to reveal instant explanation
            if (current.quizMode == QuizMode.NORMAL && current.selectedAnswers.containsKey(questionId)) {
                return@update state
            }
            val updatedAnswers = current.selectedAnswers + (questionId to optionIndex)
            val updatedTimes = if (current.quizMode == QuizMode.NORMAL) {
                current.questionElapsedSeconds + (questionId to elapsedSeconds)
            } else {
                current.questionElapsedSeconds
            }
            state.copy(
                revisionQuizState = current.copy(
                    selectedAnswers = updatedAnswers,
                    questionElapsedSeconds = updatedTimes,
                ),
            )
        }
    }

    fun advanceOrSubmitQuiz(currentQuestionElapsedSeconds: Int) {
        _uiState.update { state ->
            val current = state.revisionQuizState
            val question = current.currentQuestion ?: return@update state
            val recordedTimes = if (current.questionElapsedSeconds.containsKey(question.id)) {
                current.questionElapsedSeconds
            } else {
                current.questionElapsedSeconds + (question.id to currentQuestionElapsedSeconds)
            }
            val isLast = current.currentQuestionIndex >= current.activeQuestionIds.lastIndex
            if (isLast) {
                state.copy(
                    revisionQuizState = current.copy(
                        questionElapsedSeconds = recordedTimes,
                        isQuizSubmitted = true,
                    ),
                )
            } else {
                state.copy(
                    revisionQuizState = current.copy(
                        questionElapsedSeconds = recordedTimes,
                        currentQuestionIndex = current.currentQuestionIndex + 1,
                    ),
                )
            }
        }
    }

    fun retryMissedQuestions() {
        _uiState.update { state ->
            val current = state.revisionQuizState
            val missedIds = current.missedQuestions.map { it.id }
            if (missedIds.isEmpty()) return@update state
            state.copy(
                revisionQuizState = current.copy(
                    activeQuestionIds = missedIds,
                    currentQuestionIndex = 0,
                    selectedAnswers = emptyMap(),
                    questionElapsedSeconds = emptyMap(),
                    isQuizSubmitted = false,
                    isRetryMissedSession = true,
                    sessionNonce = current.sessionNonce + 1,
                ),
            )
        }
    }

    fun retakeFullQuiz() {
        _uiState.update { state ->
            val current = state.revisionQuizState
            val fullIds = Phase13MockData.questionIdsForSubject(
                current.allQuestions,
                current.selectedQuizSubjectId,
            )
            state.copy(
                revisionQuizState = current.copy(
                    activeQuestionIds = fullIds,
                    currentQuestionIndex = 0,
                    selectedAnswers = emptyMap(),
                    questionElapsedSeconds = emptyMap(),
                    isQuizSubmitted = false,
                    isRetryMissedSession = false,
                    sessionNonce = current.sessionNonce + 1,
                ),
            )
        }
    }

    fun jumpFromQuizToRevisionNotes(preferredSubjectId: String?) {
        _uiState.update { state ->
            val current = state.revisionQuizState
            val targetId = preferredSubjectId ?: current.selectedQuizSubjectId
            val useCompound = targetId == Phase13MockData.SUBJECT_COMPOUND_ID
            state.copy(
                revisionQuizState = current.copy(
                    activeMode = RevisionQuizTabMode.REVISION_NOTES,
                    isCompoundMixEnabled = useCompound,
                    selectedRevisionSubjectId = if (useCompound) {
                        current.selectedRevisionSubjectId
                    } else {
                        targetId
                    },
                ),
            )
        }
    }

    // --- Phase 1.4 Spaced Flashcards & Mistake Bank Actions ---

    fun selectFlashcardHubMode(mode: FlashcardHubMode) {
        _uiState.update { state ->
            state.copy(
                flashcardsState = state.flashcardsState.copy(activeMode = mode),
            )
        }
    }

    fun selectSpacedBucket(bucket: SpacedIntervalBucket) {
        _uiState.update { state ->
            state.copy(
                flashcardsState = state.flashcardsState.copy(
                    activeBucket = bucket,
                    isCardFlipped = false,
                    deckNonce = state.flashcardsState.deckNonce + 1,
                ),
            )
        }
    }

    fun selectFlashcardSubjectFilter(subjectName: String?) {
        _uiState.update { state ->
            state.copy(
                flashcardsState = state.flashcardsState.copy(
                    selectedCardSubject = subjectName,
                    isCardFlipped = false,
                    deckNonce = state.flashcardsState.deckNonce + 1,
                ),
            )
        }
    }

    fun toggleFlashcardFlip() {
        _uiState.update { state ->
            state.copy(
                flashcardsState = state.flashcardsState.copy(
                    isCardFlipped = !state.flashcardsState.isCardFlipped,
                ),
            )
        }
    }

    fun rateFlashcard(cardId: String, rating: FlashcardRating) {
        _uiState.update { state ->
            val current = state.flashcardsState
            val updatedGood = if (rating == FlashcardRating.GOOD || rating == FlashcardRating.EASY) {
                current.goodOrEasyCount + 1
            } else {
                current.goodOrEasyCount
            }
            val updatedHard = if (rating == FlashcardRating.AGAIN || rating == FlashcardRating.HARD) {
                current.hardOrAgainCount + 1
            } else {
                current.hardOrAgainCount
            }

            // "Again" pushes card to back of current session queue; Hard/Good/Easy marks reviewed
            val updatedCompleted = if (rating == FlashcardRating.AGAIN) {
                current.completedCardIds - cardId
            } else {
                current.completedCardIds + cardId
            }
            val updatedRequeued = if (rating == FlashcardRating.AGAIN) {
                (current.requeuedCardIds - cardId) + cardId
            } else {
                current.requeuedCardIds - cardId
            }

            state.copy(
                flashcardsState = current.copy(
                    completedCardIds = updatedCompleted,
                    requeuedCardIds = updatedRequeued,
                    isCardFlipped = false,
                    goodOrEasyCount = updatedGood,
                    hardOrAgainCount = updatedHard,
                    deckNonce = current.deckNonce + 1,
                ),
            )
        }
    }

    fun resetFlashcardSession() {
        _uiState.update { state ->
            val current = state.flashcardsState
            val bucketCardIds = current.cardsInBucket(current.activeBucket, current.selectedCardSubject)
                .map { it.id }
                .toSet()
            state.copy(
                flashcardsState = current.copy(
                    completedCardIds = current.completedCardIds - bucketCardIds,
                    requeuedCardIds = current.requeuedCardIds.filterNot { it in bucketCardIds },
                    isCardFlipped = false,
                    deckNonce = current.deckNonce + 1,
                ),
            )
        }
    }

    fun selectMistakeCategoryFilter(category: MistakeCategory?) {
        _uiState.update { state ->
            val updated = state.flashcardsState.copy(selectedMistakeCategory = category)
            state.copy(
                flashcardsState = updated.copy(
                    selectedMistakeId = updated.filteredMistakes.firstOrNull()?.id,
                ),
            )
        }
    }

    fun selectMistakeSubjectFilter(subjectName: String?) {
        _uiState.update { state ->
            val updated = state.flashcardsState.copy(selectedMistakeSubject = subjectName)
            state.copy(
                flashcardsState = updated.copy(
                    selectedMistakeId = updated.filteredMistakes.firstOrNull()?.id,
                ),
            )
        }
    }

    fun selectMistakeRecord(mistakeId: String?) {
        _uiState.update { state ->
            state.copy(
                flashcardsState = state.flashcardsState.copy(selectedMistakeId = mistakeId),
            )
        }
    }

    fun sendMistakeToWeekendHardDeck(mistakeId: String) {
        _uiState.update { state ->
            val current = state.flashcardsState
            val target = current.mistakes.firstOrNull { it.id == mistakeId } ?: return@update state
            if (target.addedToWeekendDeck) return@update state

            val promotedCard = SpacedFlashcard(
                id = "fc_from_mistake_${target.id}",
                bucket = SpacedIntervalBucket.WEEKEND_HARD,
                subjectName = target.subjectName,
                accentMood = target.accentMood,
                chapterTag = target.chapterTitle,
                intervalLabel = "WKND",
                frontPrompt = target.questionSummary,
                backAnswer = target.correctConcept,
                formulaOrHint = target.formulaAnchor,
                trapNote = "Previous Mistake (${target.category.label}): ${target.wrongPick}",
            )

            val updatedMistakes = current.mistakes.map { item ->
                if (item.id == mistakeId) item.copy(addedToWeekendDeck = true) else item
            }

            state.copy(
                flashcardsState = current.copy(
                    mistakes = updatedMistakes,
                    allCards = listOf(promotedCard) + current.allCards,
                    completedCardIds = current.completedCardIds - promotedCard.id,
                ),
            )
        }
    }

    // --- Phase 1.5 Chapter RAG AI Tutor & Adaptive Wake-to-Sleep Planner Actions ---

    fun selectTutorPlannerMode(mode: TutorPlannerMode) {
        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(
                    activeMode = mode,
                    isCoPlanSplitEnabled = false,
                ),
            )
        }
    }

    fun toggleCoPlanSplit() {
        _uiState.update { state ->
            val current = state.tutorPlannerState
            state.copy(
                tutorPlannerState = current.copy(
                    isCoPlanSplitEnabled = !current.isCoPlanSplitEnabled,
                ),
            )
        }
    }

    fun selectRagChapter(chapterId: String) {
        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(
                    selectedChapterId = chapterId,
                ),
            )
        }
    }

    fun sendTutorDoubt(rawPrompt: String) {
        val trimmed = rawPrompt.trim()
        if (trimmed.isEmpty()) return

        val chapter = _uiState.value.tutorPlannerState.selectedChapter
        val userMsg = TutorMessage(
            id = "usr_${System.nanoTime()}",
            isUser = true,
            text = trimmed,
            timestampLabel = "Just now",
        )

        _uiState.update { state ->
            val current = state.tutorPlannerState
            val existing = current.messagesByChapter[chapter.id].orEmpty()
            state.copy(
                tutorPlannerState = current.copy(
                    messagesByChapter = current.messagesByChapter + (chapter.id to (existing + userMsg)),
                    isTutorTyping = true,
                ),
            )
        }

        tutorReplyJob?.cancel()
        tutorReplyJob = viewModelScope.launch {
            delay(850L)
            val reply = Phase15MockData.generateMockCitedReply(
                chapter = chapter,
                userQuestion = trimmed,
                timestampLabel = "Just now",
            )
            _uiState.update { state ->
                val current = state.tutorPlannerState
                val existing = current.messagesByChapter[chapter.id].orEmpty()
                val updatedChapters = current.chapters.map { ctx ->
                    if (ctx.id == chapter.id) {
                        ctx.copy(memoryTurnsCount = ctx.memoryTurnsCount + 1)
                    } else {
                        ctx
                    }
                }
                state.copy(
                    tutorPlannerState = current.copy(
                        chapters = updatedChapters,
                        messagesByChapter = current.messagesByChapter + (chapter.id to (existing + reply)),
                        isTutorTyping = false,
                    ),
                )
            }
        }
    }

    fun openPlannerScheduleSettings() {
        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(isScheduleSettingsOpen = true),
            )
        }
    }

    fun closePlannerScheduleSettings() {
        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(isScheduleSettingsOpen = false),
            )
        }
    }

    fun toggleAdaptiveSync(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(isAdaptiveSyncEnabled = enabled),
            )
        }
    }

    fun stepManualWakeMinutes(deltaMinutes: Int) {
        _uiState.update { state ->
            val current = state.tutorPlannerState
            val nextWake = (current.manualWakeMinutes + deltaMinutes).coerceIn(240, 600) // 04:00..10:00
            state.copy(
                tutorPlannerState = current.copy(
                    manualWakeMinutes = nextWake,
                    isAdaptiveSyncEnabled = false,
                ),
            )
        }
    }

    fun stepManualSleepMinutes(deltaMinutes: Int) {
        _uiState.update { state ->
            val current = state.tutorPlannerState
            val nextSleep = (current.manualSleepMinutes + deltaMinutes).coerceIn(1200, 1425) // 20:00..23:45
            state.copy(
                tutorPlannerState = current.copy(
                    manualSleepMinutes = nextSleep,
                    isAdaptiveSyncEnabled = false,
                ),
            )
        }
    }

    fun togglePlannerBlockCompleted(blockId: String) {
        _uiState.update { state ->
            val updatedBlocks = state.tutorPlannerState.blocks.map { block ->
                if (block.id == blockId) block.copy(isCompleted = !block.isCompleted) else block
            }
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(blocks = updatedBlocks),
            )
        }
    }

    fun openPermissionRequestForAdd() {
        val current = _uiState.value.tutorPlannerState
        val defaultStart = (current.effectiveWakeMinutes + 600).coerceAtMost(current.effectiveSleepMinutes - 60)
        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(
                    activePermissionRequest = AiPermissionRequest(
                        targetBlockId = null,
                        targetBlockTitle = null,
                        targetIsCritical = false,
                        action = PermissionRequestAction.ADD_BLOCK,
                        proposedTitle = "Targeted Weak-Topic Drill",
                        proposedCategory = PlannerBlockCategory.REVISION,
                        proposedStartMinutes = defaultStart,
                        proposedDurationMinutes = 45,
                        reasonText = "Need extra focused slot for Gauss's Law cavity problems.",
                    ),
                ),
            )
        }
    }

    fun openPermissionRequestForEdit(blockId: String) {
        val block = _uiState.value.tutorPlannerState.blocks.firstOrNull { it.id == blockId } ?: return
        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(
                    activePermissionRequest = AiPermissionRequest(
                        targetBlockId = block.id,
                        targetBlockTitle = block.title,
                        targetIsCritical = block.isCriticalPriority,
                        action = PermissionRequestAction.EDIT_BLOCK,
                        proposedTitle = block.title,
                        proposedCategory = block.category,
                        proposedStartMinutes = block.startMinutes,
                        proposedDurationMinutes = block.durationMinutes,
                        reasonText = "",
                    ),
                ),
            )
        }
    }

    fun closePermissionRequest() {
        permissionEvalJob?.cancel()
        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(activePermissionRequest = null),
            )
        }
    }

    fun updatePermissionRequestDraft(
        action: PermissionRequestAction? = null,
        proposedTitle: String? = null,
        proposedCategory: PlannerBlockCategory? = null,
        proposedStartMinutes: Int? = null,
        proposedDurationMinutes: Int? = null,
        reasonText: String? = null,
    ) {
        _uiState.update { state ->
            val req = state.tutorPlannerState.activePermissionRequest ?: return@update state
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(
                    activePermissionRequest = req.copy(
                        action = action ?: req.action,
                        proposedTitle = proposedTitle ?: req.proposedTitle,
                        proposedCategory = proposedCategory ?: req.proposedCategory,
                        proposedStartMinutes = (proposedStartMinutes ?: req.proposedStartMinutes).coerceIn(300, 1410),
                        proposedDurationMinutes = (proposedDurationMinutes ?: req.proposedDurationMinutes).coerceIn(15, 150),
                        reasonText = reasonText ?: req.reasonText,
                        phase = PermissionVerdictPhase.DRAFTING,
                        verdictHeadline = "",
                        verdictExplanation = "",
                        counterProposal = null,
                    ),
                ),
            )
        }
    }

    fun submitPermissionRequestToAi() {
        val currentState = _uiState.value.tutorPlannerState
        val req = currentState.activePermissionRequest ?: return

        _uiState.update { state ->
            state.copy(
                tutorPlannerState = state.tutorPlannerState.copy(
                    isCoPlanSplitEnabled = true,
                    activePermissionRequest = req.copy(phase = PermissionVerdictPhase.EVALUATING),
                ),
            )
        }

        permissionEvalJob?.cancel()
        permissionEvalJob = viewModelScope.launch {
            delay(720L)
            _uiState.update { state ->
                val planner = state.tutorPlannerState
                val latestReq = planner.activePermissionRequest ?: return@update state
                val wake = planner.effectiveWakeMinutes
                val sleep = planner.effectiveSleepMinutes
                val endMins = latestReq.proposedStartMinutes + latestReq.proposedDurationMinutes

                val evaluatedReq = when {
                    latestReq.action == PermissionRequestAction.DELETE_BLOCK && latestReq.targetIsCritical -> {
                        val safeStart = latestReq.proposedStartMinutes
                        latestReq.copy(
                            phase = PermissionVerdictPhase.BLOCKED,
                            verdictHeadline = "Protected Spaced-Recall Block",
                            verdictExplanation = "Skipping '${latestReq.targetBlockTitle ?: latestReq.proposedTitle}' breaks your x-1 / Quiz retention curve. Direct removal stays locked.",
                            counterProposal = CounterProposal(
                                title = "${latestReq.targetBlockTitle ?: latestReq.proposedTitle} (Micro-Sprint)",
                                category = latestReq.proposedCategory,
                                startMinutes = safeStart,
                                durationMinutes = 30,
                                summary = "Keep the slot intact as a focused 30 min sprint instead of skipping.",
                            ),
                        )
                    }

                    latestReq.action != PermissionRequestAction.DELETE_BLOCK && endMins > sleep -> {
                        val safeDuration = latestReq.proposedDurationMinutes.coerceAtMost(60)
                        val safeStart = (sleep - safeDuration - 15).coerceAtLeast(wake + 30)
                        latestReq.copy(
                            phase = PermissionVerdictPhase.BLOCKED,
                            verdictHeadline = "Sleep Boundary Violation",
                            verdictExplanation = "Proposed end time (${formatClockMinutes(endMins)}) crosses your ${formatClockMinutes(sleep)} Sleep Boundary. Direct apply stays locked to protect recovery.",
                            counterProposal = CounterProposal(
                                title = latestReq.proposedTitle.ifBlank { "Focused Study Block" },
                                category = latestReq.proposedCategory,
                                startMinutes = safeStart,
                                durationMinutes = safeDuration,
                                summary = "Shift to ${formatClockMinutes(safeStart)}–${formatClockMinutes(safeStart + safeDuration)} so you wind down 15 min before Sleep Anchor.",
                            ),
                        )
                    }

                    latestReq.action != PermissionRequestAction.DELETE_BLOCK && latestReq.proposedStartMinutes < wake -> {
                        val safeStart = wake + 15
                        latestReq.copy(
                            phase = PermissionVerdictPhase.BLOCKED,
                            verdictHeadline = "Precedes Wake Anchor",
                            verdictExplanation = "Start time (${formatClockMinutes(latestReq.proposedStartMinutes)}) is earlier than your ${formatClockMinutes(wake)} Wake Anchor.",
                            counterProposal = CounterProposal(
                                title = latestReq.proposedTitle.ifBlank { "Morning Study Block" },
                                category = latestReq.proposedCategory,
                                startMinutes = safeStart,
                                durationMinutes = latestReq.proposedDurationMinutes,
                                summary = "Start at ${formatClockMinutes(safeStart)} right after your observed wake-up buffer.",
                            ),
                        )
                    }

                    latestReq.action != PermissionRequestAction.DELETE_BLOCK &&
                        latestReq.proposedCategory == PlannerBlockCategory.BREAK_MEAL &&
                        latestReq.proposedDurationMinutes > 60 -> {
                        latestReq.copy(
                            phase = PermissionVerdictPhase.BLOCKED,
                            verdictHeadline = "Break Exceeds Focus Budget",
                            verdictExplanation = "A ${latestReq.proposedDurationMinutes} min break cuts into your ${planner.remainingSyllabusChapters}-chapter remaining syllabus pace. Direct edit remains locked.",
                            counterProposal = CounterProposal(
                                title = latestReq.proposedTitle.ifBlank { "Structured Recovery Break" },
                                category = PlannerBlockCategory.BREAK_MEAL,
                                startMinutes = latestReq.proposedStartMinutes,
                                durationMinutes = 30,
                                summary = "Approve a clean 30 min recovery break without slipping tonight's Maths sprint.",
                            ),
                        )
                    }

                    else -> {
                        latestReq.copy(
                            phase = PermissionVerdictPhase.APPROVED,
                            verdictHeadline = "Schedule Rule Check Passed",
                            verdictExplanation = "Fits cleanly inside your ${formatClockMinutes(wake)}–${formatClockMinutes(sleep)} awake window and preserves all protected x-1 & Quiz blocks. Edit controls are now unlocked.",
                            counterProposal = null,
                        )
                    }
                }

                // Append a synchronized AI Planner Guardrail audit note into the active Tutor stream
                val activeChapterId = planner.selectedChapter.id
                val auditNote = TutorMessage(
                    id = "audit_${System.nanoTime()}",
                    isUser = false,
                    text = if (evaluatedReq.phase == PermissionVerdictPhase.APPROVED) {
                        "Planner Permission Approved: '${evaluatedReq.proposedTitle}' (${formatClockMinutes(evaluatedReq.proposedStartMinutes)}, ${evaluatedReq.proposedDurationMinutes}m) satisfies your Wake-to-Sleep and x-1 rules. Confirm in the Planner pane to apply."
                    } else {
                        "Planner Permission Blocked (${evaluatedReq.verdictHeadline}): ${evaluatedReq.verdictExplanation}"
                    },
                    timestampLabel = "Co-Plan",
                    isPlannerAuditNote = true,
                )
                val existingMsgs = planner.messagesByChapter[activeChapterId].orEmpty()

                state.copy(
                    tutorPlannerState = planner.copy(
                        activePermissionRequest = evaluatedReq,
                        messagesByChapter = planner.messagesByChapter + (activeChapterId to (existingMsgs + auditNote)),
                    ),
                )
            }
        }
    }

    fun applyApprovedPermissionChange() {
        _uiState.update { state ->
            val planner = state.tutorPlannerState
            val req = planner.activePermissionRequest ?: return@update state
            if (req.phase != PermissionVerdictPhase.APPROVED) return@update state

            val updatedBlocks = when (req.action) {
                PermissionRequestAction.DELETE_BLOCK -> {
                    planner.blocks.filterNot { it.id == req.targetBlockId }
                }

                PermissionRequestAction.EDIT_BLOCK -> {
                    planner.blocks.map { blk ->
                        if (blk.id == req.targetBlockId) {
                            blk.copy(
                                title = req.proposedTitle.ifBlank { blk.title },
                                category = req.proposedCategory,
                                startMinutes = req.proposedStartMinutes,
                                durationMinutes = req.proposedDurationMinutes,
                                approvalStatus = PlannerApprovalStatus.AI_APPROVED,
                            )
                        } else {
                            blk
                        }
                    }.sortedBy { it.startMinutes }
                }

                PermissionRequestAction.ADD_BLOCK -> {
                    val mood = when (req.proposedCategory) {
                        PlannerBlockCategory.STUDY -> AccentMood.CYAN
                        PlannerBlockCategory.REVISION -> AccentMood.VIOLET
                        PlannerBlockCategory.QUIZ -> AccentMood.AMBER
                        PlannerBlockCategory.FLASHCARDS -> AccentMood.EMERALD
                        PlannerBlockCategory.BREAK_MEAL -> AccentMood.EMERALD
                    }
                    val newBlock = PlannerBlock(
                        id = "blk_ai_${System.nanoTime()}",
                        title = req.proposedTitle.ifBlank { "AI-Approved Study Block" },
                        subtitle = req.reasonText.ifBlank { "Added via AI Schedule Permission Gate" },
                        category = req.proposedCategory,
                        subjectName = req.proposedCategory.label,
                        accentMood = mood,
                        startMinutes = req.proposedStartMinutes,
                        durationMinutes = req.proposedDurationMinutes,
                        isCompleted = false,
                        isCriticalPriority = false,
                        approvalStatus = PlannerApprovalStatus.AI_APPROVED,
                    )
                    (planner.blocks + newBlock).sortedBy { it.startMinutes }
                }
            }

            state.copy(
                tutorPlannerState = planner.copy(
                    blocks = updatedBlocks,
                    activePermissionRequest = null,
                ),
            )
        }
    }

    fun acceptPermissionCounterProposal() {
        _uiState.update { state ->
            val planner = state.tutorPlannerState
            val req = planner.activePermissionRequest ?: return@update state
            val counter = req.counterProposal ?: return@update state

            val updatedBlocks = if (req.targetBlockId != null) {
                planner.blocks.map { blk ->
                    if (blk.id == req.targetBlockId) {
                        blk.copy(
                            title = counter.title,
                            category = counter.category,
                            startMinutes = counter.startMinutes,
                            durationMinutes = counter.durationMinutes,
                            approvalStatus = PlannerApprovalStatus.AI_APPROVED,
                        )
                    } else {
                        blk
                    }
                }.sortedBy { it.startMinutes }
            } else {
                val mood = when (counter.category) {
                    PlannerBlockCategory.STUDY -> AccentMood.CYAN
                    PlannerBlockCategory.REVISION -> AccentMood.VIOLET
                    PlannerBlockCategory.QUIZ -> AccentMood.AMBER
                    PlannerBlockCategory.FLASHCARDS -> AccentMood.EMERALD
                    PlannerBlockCategory.BREAK_MEAL -> AccentMood.EMERALD
                }
                val newBlock = PlannerBlock(
                    id = "blk_counter_${System.nanoTime()}",
                    title = counter.title,
                    subtitle = counter.summary,
                    category = counter.category,
                    subjectName = counter.category.label,
                    accentMood = mood,
                    startMinutes = counter.startMinutes,
                    durationMinutes = counter.durationMinutes,
                    isCompleted = false,
                    isCriticalPriority = false,
                    approvalStatus = PlannerApprovalStatus.AI_APPROVED,
                )
                (planner.blocks + newBlock).sortedBy { it.startMinutes }
            }

            state.copy(
                tutorPlannerState = planner.copy(
                    blocks = updatedBlocks,
                    activePermissionRequest = null,
                ),
            )
        }
    }

    // --- Phase 1.6.1: Primary Batch Sync, Study Gate, Dedicated Daily Pages & PW-Style Vault ---

    fun setPrimaryBatch(batchId: String) {
        _uiState.update { state ->
            val targetBatch = state.batchesState.batches.firstOrNull { it.id == batchId } ?: return@update state
            val nextSubjects = state.pwVaultState.subjectsByBatch[batchId].orEmpty()
            val firstSubject = nextSubjects.firstOrNull()
            val firstChapter = firstSubject?.chapters?.firstOrNull()
            state.copy(
                primaryBatchId = batchId,
                batchesState = state.batchesState.copy(
                    selectedBatchId = batchId,
                    expandedSubjectId = targetBatch.subjects.firstOrNull()?.id,
                ),
                pwVaultState = state.pwVaultState.copy(
                    selectedBatchId = batchId,
                    selectedSubjectId = null,
                    selectedChapterId = null,
                    selectedLectureId = null,
                    expandedClassNoteLectureId = null,
                    expandedFlashcardChapterId = firstChapter?.id,
                    previewFlashcardId = null,
                    isPreviewCardFlipped = false,
                    selectedRevisionSubjectId = firstSubject?.id,
                    paletteFilterSubjectId = null,
                ),
            )
        }
    }

    fun cyclePrimaryBatch() {
        val state = _uiState.value
        val batches = state.batchesState.batches
        if (batches.size <= 1) return
        val currentIdx = batches.indexOfFirst { it.id == state.primaryBatchId }.coerceAtLeast(0)
        val nextBatch = batches[(currentIdx + 1) % batches.size]
        setPrimaryBatch(nextBatch.id)
    }

    fun openDailyPage(route: DailyPageRoute) {
        _uiState.update { state ->
            state.copy(
                homeCommandState = state.homeCommandState.copy(
                    activeDailyPage = route,
                    activeFlashcardIndex = 0,
                    isActiveFlashcardFlipped = false,
                ),
            )
        }
        // Automatically start a 00:00 count-up study timer tagged Revision or Flashcards
        val source = when (route) {
            DailyPageRoute.TODAY_REVISION -> TimerSessionSource.AUTO_REVISION
            DailyPageRoute.TODAY_FLASHCARDS -> TimerSessionSource.AUTO_FLASHCARDS
        }
        startAutoStudyTimerIfIdle(source)
    }

    fun closeDailyPage() {
        completeAutoStudyTimerIfRunning()
        _uiState.update { state ->
            state.copy(
                homeCommandState = state.homeCommandState.copy(
                    activeDailyPage = null,
                    isActiveFlashcardFlipped = false,
                ),
            )
        }
    }

    fun completeTodayRevision() {
        completeAutoStudyTimerIfRunning()
        _uiState.update { state ->
            val updatedHome = state.homeCommandState.copy(
                todayRevisionCompleted = true,
                activeDailyPage = null,
            )
            val nextGateStage = if (
                state.onceDailyGateStage == OnceDailyGateStage.GATE_LOCKED &&
                updatedHome.todayRevisionCompleted &&
                updatedHome.todayFlashcardsCompleted
            ) {
                OnceDailyGateStage.IMPROVEMENTS_SUMMARY
            } else {
                state.onceDailyGateStage
            }
            state.copy(
                homeCommandState = updatedHome,
                onceDailyGateStage = nextGateStage,
            )
        }
    }

    fun flipDailyFlashcard() {
        _uiState.update { state ->
            state.copy(
                homeCommandState = state.homeCommandState.copy(
                    isActiveFlashcardFlipped = !state.homeCommandState.isActiveFlashcardFlipped,
                ),
            )
        }
    }

    fun stepDailyFlashcard(delta: Int) {
        _uiState.update { state ->
            val count = state.homeCommandState.todayFlashcards.size.coerceAtLeast(1)
            val nextIdx = (state.homeCommandState.activeFlashcardIndex + delta).coerceIn(0, count - 1)
            state.copy(
                homeCommandState = state.homeCommandState.copy(
                    activeFlashcardIndex = nextIdx,
                    isActiveFlashcardFlipped = false,
                ),
            )
        }
    }

    fun completeTodayFlashcards() {
        completeAutoStudyTimerIfRunning()
        _uiState.update { state ->
            val updatedHome = state.homeCommandState.copy(
                todayFlashcardsCompleted = true,
                activeDailyPage = null,
                isActiveFlashcardFlipped = false,
            )
            val nextGateStage = if (
                state.onceDailyGateStage == OnceDailyGateStage.GATE_LOCKED &&
                updatedHome.todayRevisionCompleted &&
                updatedHome.todayFlashcardsCompleted
            ) {
                OnceDailyGateStage.IMPROVEMENTS_SUMMARY
            } else {
                state.onceDailyGateStage
            }
            state.copy(
                homeCommandState = updatedHome,
                onceDailyGateStage = nextGateStage,
            )
        }
    }

    fun finishImprovementsAndEnterHome() {
        markDailyGateCompletedToday()
        _uiState.update { state ->
            state.copy(
                onceDailyGateStage = OnceDailyGateStage.UNLOCKED_TODAY,
                activeTab = WorkspaceTab.HOME,
            )
        }
    }

    fun replayDailyGatePreview() {
        clearDailyGateCompletion()
        _uiState.update { state ->
            state.copy(
                isSettingsOpen = false,
                activeTab = WorkspaceTab.HOME,
                onceDailyGateStage = OnceDailyGateStage.GATE_LOCKED,
                homeCommandState = state.homeCommandState.copy(
                    todayRevisionCompleted = false,
                    todayFlashcardsCompleted = false,
                    activeDailyPage = null,
                    isActiveFlashcardFlipped = false,
                ),
                settingsPrefs = state.settingsPrefs.copy(activeSettingsRoute = null),
            )
        }
    }

    fun toggleTodayRevisionCompleted() {
        _uiState.update { state ->
            state.copy(
                homeCommandState = state.homeCommandState.copy(
                    todayRevisionCompleted = !state.homeCommandState.todayRevisionCompleted,
                ),
            )
        }
    }

    fun toggleTodayFlashcardsCompleted() {
        _uiState.update { state ->
            state.copy(
                homeCommandState = state.homeCommandState.copy(
                    todayFlashcardsCompleted = !state.homeCommandState.todayFlashcardsCompleted,
                ),
            )
        }
    }

    fun toggleStudyGateTestOverride() {
        _uiState.update { state ->
            val nowUnlocked = !state.homeCommandState.isStudyGateUnlocked
            state.copy(
                homeCommandState = state.homeCommandState.copy(
                    todayRevisionCompleted = nowUnlocked,
                    todayFlashcardsCompleted = nowUnlocked,
                ),
            )
        }
    }

    fun startTodaysNewStudy() {
        _uiState.update { state ->
            if (!state.homeCommandState.isStudyGateUnlocked) return@update state
            val targetBatchId = state.primaryBatchId
            val subjects = state.pwVaultState.subjectsByBatch[targetBatchId].orEmpty()
            val allLectures = subjects.flatMap { s -> s.chapters.flatMap { c -> c.lectures } }
            val nextLecture = allLectures.firstOrNull { !it.isCompleted } ?: allLectures.firstOrNull()
            state.copy(
                activeTab = WorkspaceTab.VAULT,
                pwVaultState = state.pwVaultState.copy(
                    selectedBatchId = targetBatchId,
                    selectedSubjectId = nextLecture?.subjectId,
                    selectedChapterId = nextLecture?.chapterId,
                    selectedLectureId = nextLecture?.id,
                    activeSubView = VaultCategorySubView.HIERARCHY_BROWSE,
                    isCommandPaletteOpen = false,
                ),
            )
        }
    }

    // --- PW-Style Vault Actions ---

    fun selectPwVaultBatch(batchId: String) {
        // Keep Primary Batch cohesive across Home, Batches & Vault
        setPrimaryBatch(batchId)
    }

    fun selectPwVaultSubject(subjectId: String?) {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(
                    selectedSubjectId = subjectId,
                    selectedChapterId = null,
                    selectedLectureId = null,
                    selectedRevisionSubjectId = subjectId ?: state.pwVaultState.selectedRevisionSubjectId,
                ),
            )
        }
    }

    fun selectPwVaultChapter(chapterId: String?) {
        _uiState.update { state ->
            val current = state.pwVaultState
            val targetChapter = if (chapterId != null) {
                current.subjectsForSelectedBatch
                    .flatMap { it.chapters }
                    .firstOrNull { it.id == chapterId }
            } else null
            val resolvedSubjectId = targetChapter?.subjectId ?: current.selectedSubjectId
            val firstCardId = targetChapter?.lectures?.firstOrNull()?.flashcardDeck?.firstOrNull()?.id
            state.copy(
                pwVaultState = current.copy(
                    selectedSubjectId = resolvedSubjectId,
                    selectedChapterId = chapterId,
                    selectedLectureId = null,
                    expandedFlashcardChapterId = chapterId ?: current.expandedFlashcardChapterId,
                    previewFlashcardId = firstCardId ?: current.previewFlashcardId,
                    isPreviewCardFlipped = false,
                ),
            )
        }
    }

    fun selectPwVaultLecture(lectureId: String?) {
        _uiState.update { state ->
            val current = state.pwVaultState
            val lec = current.allLecturesInBatch.firstOrNull { it.id == lectureId }
            val updatedRecents = if (lec != null) {
                when (current.activeSubView) {
                    VaultCategorySubView.CLASS_NOTES -> current.copy(
                        recentNotesLectureIds = prependRecent(current.recentNotesLectureIds, lec.id),
                    )
                    VaultCategorySubView.FLASHCARDS -> current.copy(
                        recentFlashcardLectureIds = prependRecent(current.recentFlashcardLectureIds, lec.id),
                    )
                    VaultCategorySubView.REVISION -> current.copy(
                        recentRevisionLectureIds = prependRecent(current.recentRevisionLectureIds, lec.id),
                    )
                    VaultCategorySubView.HIERARCHY_BROWSE -> current
                }
            } else {
                current
            }
            state.copy(
                pwVaultState = updatedRecents.copy(
                    selectedSubjectId = lec?.subjectId ?: current.selectedSubjectId,
                    selectedChapterId = lec?.chapterId ?: current.selectedChapterId,
                    selectedLectureId = lectureId,
                ),
            )
        }
    }

    fun selectPwVaultSubView(subView: VaultCategorySubView) {
        _uiState.update { state ->
            val current = state.pwVaultState
            val defaultChapterId = current.expandedFlashcardChapterId
                ?: current.selectedChapterId
                ?: current.allChaptersInBatch.firstOrNull()?.id
            val defaultRevSubjectId = current.selectedRevisionSubjectId
                ?: current.selectedSubjectId
                ?: current.subjectsForSelectedBatch.firstOrNull()?.id
            state.copy(
                pwVaultState = current.copy(
                    activeSubView = subView,
                    // Open category modes at Subject Hierarchy + Recents cleanly
                    selectedSubjectId = null,
                    selectedChapterId = null,
                    selectedLectureId = null,
                    expandedFlashcardChapterId = defaultChapterId,
                    selectedRevisionSubjectId = defaultRevSubjectId,
                ),
            )
        }
    }

    fun toggleExpandedClassNote(lectureId: String) {
        _uiState.update { state ->
            val current = state.pwVaultState
            val nextExpanded = if (current.expandedClassNoteLectureId == lectureId) null else lectureId
            state.copy(
                pwVaultState = current.copy(
                    expandedClassNoteLectureId = nextExpanded,
                    recentNotesLectureIds = prependRecent(current.recentNotesLectureIds, lectureId),
                ),
            )
        }
    }

    fun toggleExpandedFlashcardChapter(chapterId: String) {
        _uiState.update { state ->
            val current = state.pwVaultState.expandedFlashcardChapterId
            state.copy(
                pwVaultState = state.pwVaultState.copy(
                    expandedFlashcardChapterId = if (current == chapterId) null else chapterId,
                ),
            )
        }
    }

    fun selectPreviewFlashcard(cardId: String?) {
        _uiState.update { state ->
            val current = state.pwVaultState
            val owningLectureId = current.allLecturesInBatch.firstOrNull { lec ->
                lec.flashcardDeck.any { it.id == cardId }
            }?.id
            state.copy(
                pwVaultState = current.copy(
                    previewFlashcardId = cardId,
                    isPreviewCardFlipped = false,
                    recentFlashcardLectureIds = if (owningLectureId != null) {
                        prependRecent(current.recentFlashcardLectureIds, owningLectureId)
                    } else {
                        current.recentFlashcardLectureIds
                    },
                ),
            )
        }
    }

    fun flipPreviewFlashcard() {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(
                    isPreviewCardFlipped = !state.pwVaultState.isPreviewCardFlipped,
                ),
            )
        }
    }

    fun selectPwVaultRevisionSubject(subjectId: String?) {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(
                    selectedRevisionSubjectId = subjectId,
                ),
            )
        }
    }

    fun openVaultCommandPalette(focus: VaultPaletteFocus) {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(
                    isCommandPaletteOpen = true,
                    paletteInitialFocus = focus,
                ),
            )
        }
    }

    fun closeVaultCommandPalette() {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(isCommandPaletteOpen = false),
            )
        }
    }

    fun updateVaultPaletteQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(paletteSearchQuery = query),
            )
        }
    }

    fun selectVaultPaletteSubjectFilter(subjectId: String?) {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(paletteFilterSubjectId = subjectId),
            )
        }
    }

    fun selectVaultPaletteCategoryFilter(category: VaultCategorySubView?) {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(paletteFilterCategory = category),
            )
        }
    }

    fun clearVaultPaletteFilters() {
        _uiState.update { state ->
            state.copy(
                pwVaultState = state.pwVaultState.copy(
                    paletteSearchQuery = "",
                    paletteFilterSubjectId = null,
                    paletteFilterCategory = null,
                ),
            )
        }
    }

    fun jumpToVaultLectureFromPalette(
        lecture: VaultLectureNode,
        targetSubView: VaultCategorySubView,
    ) {
        _uiState.update { state ->
            val current = state.pwVaultState
            state.copy(
                pwVaultState = current.copy(
                    isCommandPaletteOpen = false,
                    selectedBatchId = lecture.batchId,
                    selectedSubjectId = lecture.subjectId,
                    selectedChapterId = lecture.chapterId,
                    selectedLectureId = lecture.id,
                    activeSubView = targetSubView,
                    expandedClassNoteLectureId = if (targetSubView == VaultCategorySubView.CLASS_NOTES) lecture.id else current.expandedClassNoteLectureId,
                    expandedFlashcardChapterId = if (targetSubView == VaultCategorySubView.FLASHCARDS) lecture.chapterId else current.expandedFlashcardChapterId,
                    previewFlashcardId = if (targetSubView == VaultCategorySubView.FLASHCARDS) lecture.flashcardDeck.firstOrNull()?.id else current.previewFlashcardId,
                    isPreviewCardFlipped = false,
                    selectedRevisionSubjectId = if (targetSubView == VaultCategorySubView.REVISION) lecture.subjectId else current.selectedRevisionSubjectId,
                    recentNotesLectureIds = if (targetSubView == VaultCategorySubView.CLASS_NOTES) prependRecent(current.recentNotesLectureIds, lecture.id) else current.recentNotesLectureIds,
                    recentFlashcardLectureIds = if (targetSubView == VaultCategorySubView.FLASHCARDS) prependRecent(current.recentFlashcardLectureIds, lecture.id) else current.recentFlashcardLectureIds,
                    recentRevisionLectureIds = if (targetSubView == VaultCategorySubView.REVISION) prependRecent(current.recentRevisionLectureIds, lecture.id) else current.recentRevisionLectureIds,
                ),
            )
        }
    }

    private fun prependRecent(existing: List<String>, id: String): List<String> {
        return (listOf(id) + existing.filterNot { it == id }).take(6)
    }

    // --- Phase 1.6.2: Grok-Style AI Tutor & Image-Code Web Viewer Actions ---

    fun toggleTutorSidebar() {
        _uiState.update { state ->
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    isSidebarExpanded = !state.grokTutorState.isSidebarExpanded,
                ),
            )
        }
    }

    fun closeTutorSidebar() {
        _uiState.update { state ->
            state.copy(grokTutorState = state.grokTutorState.copy(isSidebarExpanded = false))
        }
    }

    fun startNewTutorChat() {
        grokTutorReplyJob?.cancel()
        _uiState.update { state ->
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    activeSessionId = null,
                    draftBatchId = state.primaryBatchId,
                    draftLinkedChapterIds = emptyList(),
                    composerText = "",
                    isGeneratingReply = false,
                    isSidebarExpanded = false,
                    viewerState = DiagramViewerState(),
                ),
            )
        }
    }

    fun selectTutorSession(sessionId: String) {
        grokTutorReplyJob?.cancel()
        _uiState.update { state ->
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    activeSessionId = sessionId,
                    composerText = "",
                    isGeneratingReply = false,
                    viewerState = DiagramViewerState(),
                ),
            )
        }
    }

    fun openTutorChapterPicker() {
        _uiState.update { state ->
            state.copy(grokTutorState = state.grokTutorState.copy(isChapterPickerOpen = true))
        }
    }

    fun closeTutorChapterPicker() {
        _uiState.update { state ->
            state.copy(grokTutorState = state.grokTutorState.copy(isChapterPickerOpen = false))
        }
    }

    fun confirmTutorLinkedChapters(batchId: String, chapterIds: List<String>) {
        if (chapterIds.isEmpty()) return
        _uiState.update { state ->
            val tutor = state.grokTutorState
            val activeId = tutor.activeSessionId
            if (activeId == null) {
                state.copy(
                    grokTutorState = tutor.copy(
                        draftBatchId = batchId,
                        draftLinkedChapterIds = chapterIds,
                        isChapterPickerOpen = false,
                    ),
                )
            } else {
                state.copy(
                    grokTutorState = tutor.copy(
                        sessions = tutor.sessions.map { sess ->
                            if (sess.id != activeId) sess else sess.copy(
                                batchId = batchId,
                                linkedChapterIds = chapterIds,
                            )
                        },
                        isChapterPickerOpen = false,
                    ),
                )
            }
        }
    }

    fun openTutorRagIndexDialog() {
        _uiState.update { state ->
            state.copy(grokTutorState = state.grokTutorState.copy(isRagIndexDialogOpen = true))
        }
    }

    fun closeTutorRagIndexDialog() {
        _uiState.update { state ->
            state.copy(grokTutorState = state.grokTutorState.copy(isRagIndexDialogOpen = false))
        }
    }

    fun updateTutorComposerText(text: String) {
        _uiState.update { state ->
            state.copy(grokTutorState = state.grokTutorState.copy(composerText = text))
        }
    }

    fun sendGrokTutorPrompt(rawPrompt: String) {
        val cleanPrompt = rawPrompt.trim()
        if (cleanPrompt.isEmpty()) return

        val snapshot = _uiState.value
        val tutor = snapshot.grokTutorState
        val linkedIds = tutor.currentLinkedChapterIds
        if (linkedIds.isEmpty()) {
            openTutorChapterPicker()
            return
        }

        val now = System.currentTimeMillis()
        val userMessage = TutorChatMessage(
            id = "u_$now",
            isUser = true,
            visibleText = cleanPrompt,
            timestampLabel = "Just now",
        )

        val targetSessionId = tutor.activeSessionId ?: "chat_$now"
        val isBrandNewSession = tutor.activeSessionId == null

        _uiState.update { state ->
            val currentTutor = state.grokTutorState
            val updatedSessions = if (isBrandNewSession) {
                val newSession = TutorChatSession(
                    id = targetSessionId,
                    title = cleanPrompt.take(40).let { if (cleanPrompt.length > 40) "$it…" else it },
                    batchId = currentTutor.draftBatchId,
                    linkedChapterIds = linkedIds,
                    messages = listOf(userMessage),
                    updatedAtLabel = "Just now",
                    updatedAtMillis = now,
                )
                listOf(newSession) + currentTutor.sessions
            } else {
                currentTutor.sessions.map { sess ->
                    if (sess.id != targetSessionId) sess else sess.copy(
                        messages = sess.messages + userMessage,
                        updatedAtLabel = "Just now",
                        updatedAtMillis = now,
                    )
                }
            }
            state.copy(
                grokTutorState = currentTutor.copy(
                    sessions = updatedSessions,
                    activeSessionId = targetSessionId,
                    composerText = "",
                    isGeneratingReply = true,
                ),
            )
        }

        grokTutorReplyJob?.cancel()
        grokTutorReplyJob = viewModelScope.launch {
            delay(460L)
            val current = _uiState.value
            val allChapters = current.pwVaultState.subjectsByBatch.values.flatten().flatMap { it.chapters }
            val sessionChapters = linkedIds.mapNotNull { id -> allChapters.firstOrNull { it.id == id } }

            val turn = Phase162MockData.synthesizeChapterRagResponse(
                userPrompt = cleanPrompt,
                linkedChapters = sessionChapters,
                catalog = current.grokTutorState.diagramCatalog,
                diagramStore = diagramStore,
            )

            val aiMessage = TutorChatMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                visibleText = turn.visibleText,
                formulaBlock = turn.formulaBlock,
                citations = turn.citations,
                diagramAttachment = turn.matchedDiagram,
                invisiblePromptUsed = turn.invisiblePromptUsed,
                timestampLabel = "Just now",
            )

            _uiState.update { state ->
                val t = state.grokTutorState
                val updatedCatalog = if (turn.newlyCatalogedRef != null &&
                    t.diagramCatalog.none { it.fileName == turn.newlyCatalogedRef.fileName }
                ) {
                    t.diagramCatalog + turn.newlyCatalogedRef
                } else {
                    t.diagramCatalog
                }
                state.copy(
                    grokTutorState = t.copy(
                        sessions = t.sessions.map { sess ->
                            if (sess.id != targetSessionId) sess else sess.copy(
                                messages = sess.messages + aiMessage,
                                updatedAtLabel = "Just now",
                                updatedAtMillis = System.currentTimeMillis(),
                            )
                        },
                        diagramCatalog = updatedCatalog,
                        isGeneratingReply = false,
                    ),
                )
            }
        }
    }

    fun openDiagramModal(attachment: DiagramAttachment) {
        _uiState.update { state ->
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    viewerState = DiagramViewerState(
                        attachment = attachment,
                        isSplitScreen = false,
                        isFullModalOpen = true,
                        zoomPercent = 100,
                    ),
                ),
            )
        }
    }

    fun openDiagramSplitScreen(attachment: DiagramAttachment) {
        _uiState.update { state ->
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    isSidebarExpanded = false,
                    viewerState = DiagramViewerState(
                        attachment = attachment,
                        isSplitScreen = true,
                        isFullModalOpen = false,
                        zoomPercent = 100,
                    ),
                ),
            )
        }
    }

    fun previewCatalogDiagram(ref: ChapterDiagramRef) {
        val attachment = DiagramAttachment(
            fileName = ref.fileName,
            title = ref.title,
            chapterTitle = ref.chapterTitle,
            summary = ref.summary,
            generatedOnTheFly = !ref.isPreseeded,
        )
        _uiState.update { state ->
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    isRagIndexDialogOpen = false,
                    viewerState = DiagramViewerState(
                        attachment = attachment,
                        isSplitScreen = false,
                        isFullModalOpen = true,
                        zoomPercent = 100,
                    ),
                ),
            )
        }
    }

    fun toggleDiagramSplitScreen() {
        _uiState.update { state ->
            val v = state.grokTutorState.viewerState
            if (v.attachment == null) return@update state
            val nextSplit = !v.isSplitScreen
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    isSidebarExpanded = if (nextSplit) false else state.grokTutorState.isSidebarExpanded,
                    viewerState = v.copy(
                        isSplitScreen = nextSplit,
                        isFullModalOpen = !nextSplit,
                    ),
                ),
            )
        }
    }

    fun closeDiagramViewer() {
        _uiState.update { state ->
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    viewerState = DiagramViewerState(),
                ),
            )
        }
    }

    fun zoomDiagram(deltaPercent: Int) {
        _uiState.update { state ->
            val v = state.grokTutorState.viewerState
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    viewerState = v.copy(zoomPercent = (v.zoomPercent + deltaPercent).coerceIn(70, 200)),
                ),
            )
        }
    }

    fun resetDiagramZoom() {
        _uiState.update { state ->
            state.copy(
                grokTutorState = state.grokTutorState.copy(
                    viewerState = state.grokTutorState.viewerState.copy(zoomPercent = 100),
                ),
            )
        }
    }

    fun jumpFromWeakTopicToTutor(batchId: String, chapterId: String) {
        examTimerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                activeTab = WorkspaceTab.AI_TUTOR,
                isSettingsOpen = false,
                pwQuizArenaState = state.pwQuizArenaState.copy(activeSession = null),
                grokTutorState = state.grokTutorState.copy(
                    activeSessionId = null,
                    draftBatchId = batchId,
                    draftLinkedChapterIds = listOf(chapterId),
                    isSidebarExpanded = false,
                    isChapterPickerOpen = false,
                    composerText = "Help me fix my mistakes in this chapter with a clear diagram.",
                ),
            )
        }
    }

    // --- Phase 1.6.2: PW-Style Quizzes Arena (+4 / -1 Exam Mode & Normal Mode) ---

    fun cycleQuizArenaBatch() {
        _uiState.update { state ->
            val batches = state.batchesState.batches
            if (batches.isEmpty()) return@update state
            val idx = batches.indexOfFirst { it.id == state.pwQuizArenaState.selectedBatchId }
            val nextBatch = batches[(idx + 1) % batches.size]
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    selectedBatchId = nextBatch.id,
                    selectedSubjectId = null,
                    selectedChapterId = null,
                ),
            )
        }
    }

    fun selectQuizArenaSubject(subjectId: String?) {
        _uiState.update { state ->
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    selectedSubjectId = subjectId,
                    selectedChapterId = null,
                ),
            )
        }
    }

    fun requestStartChapterQuiz(subjectId: String, chapterId: String) {
        _uiState.update { state ->
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    pendingModeGateSubjectId = subjectId,
                    pendingModeGateChapterId = chapterId,
                ),
            )
        }
    }

    fun dismissQuizModeGate() {
        _uiState.update { state ->
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    pendingModeGateSubjectId = null,
                    pendingModeGateChapterId = null,
                ),
            )
        }
    }

    fun confirmStartQuizMode(mode: TestArenaMode) {
        val state = _uiState.value
        val arena = state.pwQuizArenaState
        val chapterId = arena.pendingModeGateChapterId ?: return
        val batchSubjects = state.pwVaultState.subjectsByBatch[arena.selectedBatchId].orEmpty()
        val chapter = batchSubjects.flatMap { it.chapters }.firstOrNull { it.id == chapterId }
            ?: state.pwVaultState.subjectsByBatch.values.flatten().flatMap { it.chapters }.firstOrNull { it.id == chapterId }
            ?: return

        val questions = Phase162MockData.questionsForChapter(chapter)
        startQuizSessionInternal(
            batchId = chapter.batchId,
            subjectId = chapter.subjectId,
            chapterId = chapter.id,
            subjectName = chapter.subjectName,
            chapterTitle = chapter.title,
            mode = mode,
            questions = questions,
        )
    }

    private fun startQuizSessionInternal(
        batchId: String,
        subjectId: String,
        chapterId: String,
        subjectName: String,
        chapterTitle: String,
        mode: TestArenaMode,
        questions: List<com.example.model.ArenaQuestion>,
    ) {
        examTimerJob?.cancel()
        val durationSec = if (mode == TestArenaMode.EXAM) (questions.size * 120).coerceAtLeast(240) else 0
        val session = ActiveQuizSession(
            sessionId = "quiz_${System.currentTimeMillis()}",
            batchId = batchId,
            subjectId = subjectId,
            chapterId = chapterId,
            subjectName = subjectName,
            chapterTitle = chapterTitle,
            mode = mode,
            questions = questions,
            currentIndex = 0,
            selectedAnswers = emptyMap(),
            markedForReview = emptySet(),
            revealedNormalIndices = emptySet(),
            remainingSeconds = durationSec,
            totalDurationSeconds = durationSec,
            isSubmitted = false,
            isPaletteOpen = false,
            summary = null,
        )
        _uiState.update { s ->
            s.copy(
                pwQuizArenaState = s.pwQuizArenaState.copy(
                    pendingModeGateChapterId = null,
                    pendingModeGateSubjectId = null,
                    activeSession = session,
                ),
            )
        }

        if (mode == TestArenaMode.EXAM) {
            examTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val active = _uiState.value.pwQuizArenaState.activeSession
                    if (active == null || active.isSubmitted || active.mode != TestArenaMode.EXAM) {
                        break
                    }
                    if (active.remainingSeconds <= 1) {
                        submitQuizArenaSession()
                        break
                    }
                    _uiState.update { st ->
                        val cur = st.pwQuizArenaState.activeSession ?: return@update st
                        st.copy(
                            pwQuizArenaState = st.pwQuizArenaState.copy(
                                activeSession = cur.copy(remainingSeconds = (cur.remainingSeconds - 1).coerceAtLeast(0)),
                            ),
                        )
                    }
                }
            }
        }
    }

    fun selectQuizArenaOption(optionIndex: Int) {
        _uiState.update { state ->
            val session = state.pwQuizArenaState.activeSession ?: return@update state
            if (session.isSubmitted) return@update state
            val idx = session.currentIndex
            val nextAnswers = session.selectedAnswers + (idx to optionIndex)
            val nextRevealed = if (session.mode == TestArenaMode.NORMAL) {
                session.revealedNormalIndices + idx
            } else {
                session.revealedNormalIndices
            }
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    activeSession = session.copy(
                        selectedAnswers = nextAnswers,
                        revealedNormalIndices = nextRevealed,
                    ),
                ),
            )
        }
    }

    fun clearQuizArenaOption() {
        _uiState.update { state ->
            val session = state.pwQuizArenaState.activeSession ?: return@update state
            if (session.isSubmitted || session.mode != TestArenaMode.EXAM) return@update state
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    activeSession = session.copy(
                        selectedAnswers = session.selectedAnswers - session.currentIndex,
                    ),
                ),
            )
        }
    }

    fun toggleQuizMarkForReview() {
        _uiState.update { state ->
            val session = state.pwQuizArenaState.activeSession ?: return@update state
            val idx = session.currentIndex
            val nextMarked = if (idx in session.markedForReview) {
                session.markedForReview - idx
            } else {
                session.markedForReview + idx
            }
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    activeSession = session.copy(markedForReview = nextMarked),
                ),
            )
        }
    }

    fun jumpToQuizQuestion(index: Int) {
        _uiState.update { state ->
            val session = state.pwQuizArenaState.activeSession ?: return@update state
            val clamped = index.coerceIn(0, (session.questions.size - 1).coerceAtLeast(0))
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    activeSession = session.copy(currentIndex = clamped),
                ),
            )
        }
    }

    fun toggleQuizPalette() {
        _uiState.update { state ->
            val session = state.pwQuizArenaState.activeSession ?: return@update state
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    activeSession = session.copy(isPaletteOpen = !session.isPaletteOpen),
                ),
            )
        }
    }

    fun submitQuizArenaSession() {
        examTimerJob?.cancel()
        _uiState.update { state ->
            val session = state.pwQuizArenaState.activeSession ?: return@update state
            if (session.isSubmitted) return@update state

            var correct = 0
            var wrong = 0
            var unattempted = 0

            val missedByTopic = mutableMapOf<String, Int>()
            val totalByTopic = mutableMapOf<String, Int>()

            session.questions.forEachIndexed { idx, q ->
                totalByTopic[q.topicName] = (totalByTopic[q.topicName] ?: 0) + 1
                val pick = session.selectedAnswers[idx]
                when {
                    pick == null -> {
                        unattempted++
                        missedByTopic[q.topicName] = (missedByTopic[q.topicName] ?: 0) + 1
                    }
                    pick == q.correctIndex -> correct++
                    else -> {
                        wrong++
                        missedByTopic[q.topicName] = (missedByTopic[q.topicName] ?: 0) + 1
                    }
                }
            }

            val attempted = correct + wrong
            val accuracy = if (attempted == 0) 0 else (correct * 100) / attempted
            val netScore = if (session.mode == TestArenaMode.EXAM) (correct * 4 - wrong) else correct
            val maxScore = if (session.mode == TestArenaMode.EXAM) (session.questions.size * 4) else session.questions.size

            val weakTopics = missedByTopic.entries
                .filter { it.value > 0 }
                .map { (topic, missed) ->
                    WeakTopicDiagnostic(
                        chapterId = session.chapterId,
                        chapterTitle = session.chapterTitle,
                        topicName = topic,
                        missedCount = missed,
                        totalCount = totalByTopic[topic] ?: missed,
                    )
                }

            val summary = QuizAttemptSummary(
                id = "att_${System.currentTimeMillis()}",
                batchId = session.batchId,
                subjectId = session.subjectId,
                chapterId = session.chapterId,
                subjectName = session.subjectName,
                chapterTitle = session.chapterTitle,
                mode = session.mode,
                correctCount = correct,
                wrongCount = wrong,
                unattemptedCount = unattempted,
                netScore = netScore,
                maxScore = maxScore,
                accuracyPercent = accuracy,
                weakTopics = weakTopics,
                timestampLabel = "Just now · ${session.mode.badge}",
            )

            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(
                    activeSession = session.copy(
                        isSubmitted = true,
                        isPaletteOpen = false,
                        summary = summary,
                    ),
                    recentAttempts = (listOf(summary) + state.pwQuizArenaState.recentAttempts).take(8),
                ),
            )
        }
    }

    fun exitQuizArenaSession() {
        examTimerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                pwQuizArenaState = state.pwQuizArenaState.copy(activeSession = null),
            )
        }
    }

    fun retryMissedQuizQuestions() {
        val session = _uiState.value.pwQuizArenaState.activeSession ?: return
        val missedQuestions = session.questions.filterIndexed { idx, q ->
            session.selectedAnswers[idx] != q.correctIndex
        }
        if (missedQuestions.isEmpty()) return
        startQuizSessionInternal(
            batchId = session.batchId,
            subjectId = session.subjectId,
            chapterId = session.chapterId,
            subjectName = session.subjectName,
            chapterTitle = session.chapterTitle,
            mode = session.mode,
            questions = missedQuestions,
        )
    }

    fun retakeFullQuizArena() {
        val session = _uiState.value.pwQuizArenaState.activeSession ?: return
        startQuizSessionInternal(
            batchId = session.batchId,
            subjectId = session.subjectId,
            chapterId = session.chapterId,
            subjectName = session.subjectName,
            chapterTitle = session.chapterTitle,
            mode = session.mode,
            questions = session.questions,
        )
    }

    // --- Phase 1.6.3: Standalone Daily Planner Actions ---

    fun toggleStandaloneAiPlanner(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                standalonePlannerState = state.standalonePlannerState.copy(
                    isAiEnabled = enabled,
                    pendingGate = null,
                    statusNotice = if (enabled) {
                        "AI Planner ON — confirming, editing, or cancelling tasks now routes through AI approval."
                    } else {
                        "AI Planner OFF — manual schedule override enabled."
                    },
                ),
            )
        }
    }

    fun reopenPlannerZeroContextWindow() {
        _uiState.update { state ->
            val nextSession = state.standalonePlannerState.windowSessionNumber + 1
            state.copy(
                standalonePlannerState = state.standalonePlannerState.copy(
                    windowSessionNumber = nextSession,
                    zeroContextTurnCount = 0,
                    pendingGate = null,
                    statusNotice = "Planner Window #$nextSession reopened with 0 prior turns — loaded strictly from RAG(1) + RAG(2).",
                ),
            )
        }
    }

    fun simulateFirstTimePlannerIngestion() {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val updatedRag1 = p.rag1.copy(
                isFirstTimeCompacted = true,
                lastOptimizedLabel = "1st-time ingestion compacted just now · Auto-opt every 3d",
                rawEstimatedTokens = 1920,
                compactedEstimatedTokens = 194,
                compactedSummaryText = "First-time ingestion compacted 20 individual days + 1–2m combined avg (5.1h study / 4.9h screen) + 6m combined avg (4.7h study / 5.3h screen) into 194 high-signal tokens. Morning peak (07:30–11:00) yields 1.7x faster problem completion.",
            )
            val updatedRag2 = p.rag2.copy(
                taskCompletedPercent = p.liveTaskCompletionPercent,
                lastGeneratedLabel = "Regenerated via AI after 1st-time ingestion",
            )
            state.copy(
                standalonePlannerState = p.copy(
                    rag1 = updatedRag1,
                    rag2 = updatedRag2,
                    statusNotice = "First-time telemetry ingested: RAG(1) compacted 1,920 → 194 tokens and RAG(2) refreshed.",
                ),
            )
        }
    }

    fun refreshPlannerRag2() {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val livePct = p.liveTaskCompletionPercent
            state.copy(
                standalonePlannerState = p.copy(
                    rag2 = p.rag2.copy(
                        taskCompletedPercent = livePct,
                        lastGeneratedLabel = "App-generated via AI · Refreshed just now ($livePct% done)",
                        focusEfficiencyNote = "Live sync: $livePct% of today's blocks cleared. Peak output remains anchored at 07:30–11:00 & 18:30–21:00.",
                    ),
                    statusNotice = "RAG(2) live performance profile refreshed ($livePct% tasks completed).",
                ),
            )
        }
    }

    fun requestConfirmDailySchedule() {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            if (!p.isAiEnabled) {
                return@update state.copy(
                    standalonePlannerState = p.copy(
                        isScheduleConfirmed = true,
                        statusNotice = "Schedule confirmed manually (AI Planner OFF).",
                    ),
                )
            }
            val totalMins = p.tasks.sumOf { it.durationMinutes }
            state.copy(
                standalonePlannerState = p.copy(
                    pendingGate = PlannerAiGateRequest(
                        actionType = PlannerAiGateActionType.CONFIRM_SCHEDULE,
                        proposedTitle = "Lock ${p.tasks.size} Study Blocks for Today",
                        proposedSubject = "Full Day Plan",
                        proposedTimeWindow = "06:45 – 21:20",
                        proposedDurationMinutes = totalMins,
                        userReason = "Ready to lock today's schedule against my peak windows.",
                    ),
                ),
            )
        }
    }

    fun toggleStandaloneTaskCompleted(taskId: String) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val updatedTasks = p.tasks.map { t ->
                if (t.id == taskId) t.copy(isCompleted = !t.isCompleted) else t
            }
            val livePct = if (updatedTasks.isEmpty()) 0 else (updatedTasks.count { it.isCompleted } * 100) / updatedTasks.size
            state.copy(
                standalonePlannerState = p.copy(
                    tasks = updatedTasks,
                    rag2 = p.rag2.copy(taskCompletedPercent = livePct),
                ),
            )
        }
    }

    fun requestAddStandaloneTask() {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            if (!p.isAiEnabled) {
                val newTask = StandalonePlannerTask(
                    id = "sp_manual_${System.currentTimeMillis()}",
                    title = "Focused PYQ Practice Sprint",
                    subjectName = "Physics",
                    accentMood = AccentMood.CYAN,
                    timeWindow = "16:30 – 17:30",
                    durationMinutes = 60,
                    priorityTag = "MANUAL",
                    aiStatusNote = "Added directly with AI Planner OFF",
                )
                return@update state.copy(
                    standalonePlannerState = p.copy(
                        tasks = p.tasks + newTask,
                        statusNotice = "Added new block manually (AI Planner OFF).",
                    ),
                )
            }
            state.copy(
                standalonePlannerState = p.copy(
                    pendingGate = PlannerAiGateRequest(
                        actionType = PlannerAiGateActionType.ADD_TASK,
                        proposedTitle = "Physics · Electrostatic Potential PYQ Sprint",
                        proposedSubject = "Physics",
                        proposedTimeWindow = "16:30 – 17:30",
                        proposedDurationMinutes = 60,
                        userReason = "Adding an extra numerical sprint before evening peak.",
                    ),
                ),
            )
        }
    }

    fun requestEditStandaloneTask(task: StandalonePlannerTask) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            if (!p.isAiEnabled) {
                val updated = p.tasks.map { t ->
                    if (t.id == task.id) t.copy(timeWindow = "17:00 – 18:15", aiStatusNote = "Edited manually (AI OFF)") else t
                }
                return@update state.copy(
                    standalonePlannerState = p.copy(
                        tasks = updated,
                        statusNotice = "Edited \"${task.title}\" directly (AI Planner OFF).",
                    ),
                )
            }
            state.copy(
                standalonePlannerState = p.copy(
                    pendingGate = PlannerAiGateRequest(
                        actionType = PlannerAiGateActionType.EDIT_TASK,
                        targetTaskId = task.id,
                        proposedTitle = task.title,
                        proposedSubject = task.subjectName,
                        proposedTimeWindow = task.timeWindow,
                        proposedDurationMinutes = task.durationMinutes,
                        userReason = "Shifting slot to match afternoon energy.",
                    ),
                ),
            )
        }
    }

    fun requestCancelStandaloneTask(task: StandalonePlannerTask) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            if (!p.isAiEnabled) {
                return@update state.copy(
                    standalonePlannerState = p.copy(
                        tasks = p.tasks.filterNot { it.id == task.id },
                        statusNotice = "Cancelled \"${task.title}\" manually (AI Planner OFF).",
                    ),
                )
            }
            state.copy(
                standalonePlannerState = p.copy(
                    pendingGate = PlannerAiGateRequest(
                        actionType = PlannerAiGateActionType.CANCEL_TASK,
                        targetTaskId = task.id,
                        proposedTitle = task.title,
                        proposedSubject = task.subjectName,
                        proposedTimeWindow = task.timeWindow,
                        proposedDurationMinutes = task.durationMinutes,
                        userReason = "Feeling overloaded — requesting cancellation.",
                    ),
                ),
            )
        }
    }

    fun updatePlannerGateTitle(title: String) {
        _uiState.update { state ->
            val gate = state.standalonePlannerState.pendingGate ?: return@update state
            state.copy(
                standalonePlannerState = state.standalonePlannerState.copy(
                    pendingGate = gate.copy(proposedTitle = title),
                ),
            )
        }
    }

    fun updatePlannerGateTimeWindow(window: String) {
        _uiState.update { state ->
            val gate = state.standalonePlannerState.pendingGate ?: return@update state
            state.copy(
                standalonePlannerState = state.standalonePlannerState.copy(
                    pendingGate = gate.copy(proposedTimeWindow = window),
                ),
            )
        }
    }

    fun updatePlannerGateReason(reason: String) {
        _uiState.update { state ->
            val gate = state.standalonePlannerState.pendingGate ?: return@update state
            state.copy(
                standalonePlannerState = state.standalonePlannerState.copy(
                    pendingGate = gate.copy(userReason = reason),
                ),
            )
        }
    }

    fun simulatePlannerGateOutcome(outcome: PlannerAiDecisionOutcome) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val gate = p.pendingGate ?: return@update state
            val updatedGate = when (outcome) {
                PlannerAiDecisionOutcome.APPROVED -> gate.copy(
                    aiOutcome = PlannerAiDecisionOutcome.APPROVED,
                    aiReasoning = "Data-First RAG(1)+RAG(2) check passed: fits inside your ${p.rag2.activeHoursWindow} active window without compressing peak hours (${p.rag2.peakFocusWindow}) or pushing past sleep cutoff.",
                    counterTitle = null,
                    counterTimeWindow = null,
                    counterDurationMinutes = null,
                )

                PlannerAiDecisionOutcome.COUNTER_PROPOSAL -> gate.copy(
                    aiOutcome = PlannerAiDecisionOutcome.COUNTER_PROPOSAL,
                    aiReasoning = "RAG(2) shows 54% completion after 21:30 and 91% inside peak windows. Instead of dropping or overloading this block, AI proposes a compact 45m sprint inside your high-efficiency slot.",
                    counterTitle = if (gate.actionType == PlannerAiGateActionType.CANCEL_TASK) {
                        "${gate.proposedSubject} · Compact 45m Core Drill (Retained)"
                    } else {
                        "${gate.proposedTitle} (Peak-Aligned)"
                    },
                    counterTimeWindow = "18:30 – 19:15",
                    counterDurationMinutes = 45,
                )

                PlannerAiDecisionOutcome.DENIED -> gate.copy(
                    aiOutcome = PlannerAiDecisionOutcome.DENIED,
                    aiReasoning = "Denied by Data-First Rule: Your 20-day RAG(1) shows a 1.85h study dip whenever core ${gate.proposedSubject} blocks are cancelled or pushed past 22:00. Keep the scheduled slot or try AI's Counter-Proposal.",
                    counterTitle = null,
                    counterTimeWindow = null,
                    counterDurationMinutes = null,
                )

                PlannerAiDecisionOutcome.PENDING -> gate.copy(aiOutcome = PlannerAiDecisionOutcome.PENDING)
            }
            state.copy(
                standalonePlannerState = p.copy(pendingGate = updatedGate),
            )
        }
    }

    fun applyPlannerGateApproved() {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val gate = p.pendingGate ?: return@update state
            val nextState = when (gate.actionType) {
                PlannerAiGateActionType.CONFIRM_SCHEDULE -> p.copy(
                    isScheduleConfirmed = true,
                    pendingGate = null,
                    statusNotice = "AI approved & locked today's schedule.",
                )

                PlannerAiGateActionType.EDIT_TASK -> p.copy(
                    tasks = p.tasks.map { t ->
                        if (t.id == gate.targetTaskId) {
                            t.copy(
                                title = gate.proposedTitle.ifBlank { t.title },
                                timeWindow = gate.proposedTimeWindow.ifBlank { t.timeWindow },
                                aiStatusNote = "AI-approved edit applied",
                            )
                        } else t
                    },
                    pendingGate = null,
                    statusNotice = "AI-approved task edit applied.",
                )

                PlannerAiGateActionType.CANCEL_TASK -> p.copy(
                    tasks = p.tasks.filterNot { it.id == gate.targetTaskId },
                    pendingGate = null,
                    statusNotice = "AI approved task cancellation.",
                )

                PlannerAiGateActionType.ADD_TASK -> p.copy(
                    tasks = p.tasks + StandalonePlannerTask(
                        id = "sp_ai_${System.currentTimeMillis()}",
                        title = gate.proposedTitle.ifBlank { "AI-Approved Study Block" },
                        subjectName = gate.proposedSubject,
                        accentMood = AccentMood.CYAN,
                        timeWindow = gate.proposedTimeWindow.ifBlank { "16:30 – 17:30" },
                        durationMinutes = gate.proposedDurationMinutes,
                        priorityTag = "AI APPROVED",
                        aiStatusNote = "Added via Zero-Context AI Gate",
                    ),
                    pendingGate = null,
                    statusNotice = "AI-approved block added to today's plan.",
                )
            }
            state.copy(standalonePlannerState = nextState)
        }
    }

    fun acceptPlannerGateCounterProposal() {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val gate = p.pendingGate ?: return@update state
            val cTitle = gate.counterTitle ?: gate.proposedTitle
            val cWindow = gate.counterTimeWindow ?: "18:30 – 19:15"
            val cDur = gate.counterDurationMinutes ?: 45

            val nextState = when (gate.actionType) {
                PlannerAiGateActionType.CONFIRM_SCHEDULE -> p.copy(
                    isScheduleConfirmed = true,
                    pendingGate = null,
                    statusNotice = "Confirmed schedule with AI peak-window adjustments.",
                )

                PlannerAiGateActionType.ADD_TASK -> p.copy(
                    tasks = p.tasks + StandalonePlannerTask(
                        id = "sp_counter_${System.currentTimeMillis()}",
                        title = cTitle,
                        subjectName = gate.proposedSubject,
                        accentMood = AccentMood.AMBER,
                        timeWindow = cWindow,
                        durationMinutes = cDur,
                        priorityTag = "AI COUNTER",
                        aiStatusNote = "Peak-aligned via AI counter-proposal",
                    ),
                    pendingGate = null,
                    statusNotice = "AI counter-proposal added cleanly.",
                )

                PlannerAiGateActionType.EDIT_TASK,
                PlannerAiGateActionType.CANCEL_TASK,
                -> p.copy(
                    tasks = p.tasks.map { t ->
                        if (t.id == gate.targetTaskId) {
                            t.copy(
                                title = cTitle,
                                timeWindow = cWindow,
                                durationMinutes = cDur,
                                aiStatusNote = "Retained via AI counter-proposal ($cWindow)",
                            )
                        } else t
                    },
                    pendingGate = null,
                    statusNotice = "Accepted AI counter-proposal ($cWindow · ${cDur}m).",
                )
            }
            state.copy(standalonePlannerState = nextState)
        }
    }

    fun dismissPlannerGate() {
        _uiState.update { state ->
            state.copy(standalonePlannerState = state.standalonePlannerState.copy(pendingGate = null))
        }
    }

    fun dismissPlannerNotice() {
        _uiState.update { state ->
            state.copy(standalonePlannerState = state.standalonePlannerState.copy(statusNotice = null))
        }
    }

    // --- Phase 1.6.4: Materialized Daily Planner (28% / Drawer AI, Appeal System, 3-Edit Tasks) ---

    fun setPlannerAiSidePanelOpen(open: Boolean) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            if (open && !p.isAiSidePanelOpen) {
                val nextSession = p.windowSessionNumber + 1
                state.copy(
                    standalonePlannerState = p.copy(
                        isAiSidePanelOpen = true,
                        windowSessionNumber = nextSession,
                        zeroContextTurnCount = 0,
                        aiSideMessages = Phase163MockData.createZeroContextPlannerGreeting(
                            sessionNumber = nextSession,
                            rag1 = p.rag1,
                            rag2 = p.rag2,
                        ),
                    ),
                )
            } else {
                state.copy(
                    standalonePlannerState = p.copy(isAiSidePanelOpen = open),
                )
            }
        }
    }

    fun openSimulatedRagSheet() {
        _uiState.update { state ->
            state.copy(standalonePlannerState = state.standalonePlannerState.copy(showSimulatedRagSheet = true))
        }
    }

    fun closeSimulatedRagSheet() {
        _uiState.update { state ->
            state.copy(standalonePlannerState = state.standalonePlannerState.copy(showSimulatedRagSheet = false))
        }
    }

    fun openAppealForBlock(block: StandalonePlannerTask) {
        _uiState.update { state ->
            state.copy(
                standalonePlannerState = state.standalonePlannerState.copy(
                    activeAppeal = PlannerAppealRequest(
                        blockId = block.id,
                        blockTitle = block.title,
                        blockSubject = block.subjectName,
                        blockTimeWindow = block.timeWindow,
                        blockDurationMinutes = block.durationMinutes,
                    ),
                ),
            )
        }
    }

    fun selectAppealPresetReason(reason: String) {
        _uiState.update { state ->
            val appeal = state.standalonePlannerState.activeAppeal ?: return@update state
            state.copy(
                standalonePlannerState = state.standalonePlannerState.copy(
                    activeAppeal = appeal.copy(
                        selectedPresetReason = reason,
                        outcome = PlannerAppealOutcome.PENDING,
                    ),
                ),
            )
        }
    }

    fun updateAppealCustomReason(reason: String) {
        _uiState.update { state ->
            val appeal = state.standalonePlannerState.activeAppeal ?: return@update state
            state.copy(
                standalonePlannerState = state.standalonePlannerState.copy(
                    activeAppeal = appeal.copy(customReason = reason),
                ),
            )
        }
    }

    fun submitAppeal(forceOutcome: PlannerAppealOutcome? = null) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val appeal = p.activeAppeal ?: return@update state
            val reasonLower = "${appeal.selectedPresetReason} ${appeal.customReason}".lowercase()
            val resolvedOutcome = forceOutcome ?: if (
                reasonLower.contains("skip") || reasonLower.contains("cancel") || reasonLower.contains("late")
            ) {
                PlannerAppealOutcome.DECLINED
            } else {
                PlannerAppealOutcome.APPROVED_UPDATED
            }

            val updatedAppeal = when (resolvedOutcome) {
                PlannerAppealOutcome.APPROVED_UPDATED -> {
                    val trimmedDur = (appeal.blockDurationMinutes - 15).coerceAtLeast(35)
                    val newSlot = if (appeal.blockTimeWindow.startsWith("09")) "10:00 – 11:15" else "17:45 – 18:45"
                    appeal.copy(
                        outcome = PlannerAppealOutcome.APPROVED_UPDATED,
                        aiVerdictTitle = "Appeal Approved · Schedule Adjusted",
                        aiVerdictExplanation = "Simulated RAG(2) shows your morning/evening focus buffer can absorb this shift. Rescheduled to $newSlot (${trimmedDur}m) without hurting weak-topic coverage.",
                        updatedTimeWindow = newSlot,
                        updatedDurationMinutes = trimmedDur,
                    )
                }

                PlannerAppealOutcome.DECLINED -> appeal.copy(
                    outcome = PlannerAppealOutcome.DECLINED,
                    aiVerdictTitle = "Appeal Declined · Peak Window Protected",
                    aiVerdictExplanation = "Simulated RAG(1) 20-day baseline flags a 38% completion drop whenever ${appeal.blockSubject} is moved outside ${p.rag2.peakFocusWindow}. Keep the original slot or split into two Pomodoros.",
                    updatedTimeWindow = null,
                    updatedDurationMinutes = null,
                )

                PlannerAppealOutcome.PENDING -> appeal
            }

            state.copy(
                standalonePlannerState = p.copy(
                    activeAppeal = updatedAppeal,
                    zeroContextTurnCount = p.zeroContextTurnCount + 1,
                ),
            )
        }
    }

    fun applyApprovedAppeal() {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val appeal = p.activeAppeal ?: return@update state
            if (appeal.outcome != PlannerAppealOutcome.APPROVED_UPDATED) return@update state
            val nextWindow = appeal.updatedTimeWindow ?: appeal.blockTimeWindow
            val nextDuration = appeal.updatedDurationMinutes ?: appeal.blockDurationMinutes
            state.copy(
                standalonePlannerState = p.copy(
                    tasks = p.tasks.map { blk ->
                        if (blk.id == appeal.blockId) {
                            blk.copy(
                                timeWindow = nextWindow,
                                durationMinutes = nextDuration,
                                aiStatusNote = "Updated via AI-approved appeal ($nextWindow)",
                            )
                        } else blk
                    },
                    activeAppeal = null,
                    statusNotice = "Appeal applied: ${appeal.blockSubject} moved to $nextWindow (${nextDuration}m).",
                ),
            )
        }
    }

    fun dismissAppeal() {
        _uiState.update { state ->
            state.copy(standalonePlannerState = state.standalonePlannerState.copy(activeAppeal = null))
        }
    }

    fun togglePlannerUserTaskCompleted(taskId: String) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val updated = p.userTasks.map { t ->
                if (t.id == taskId) t.copy(isCompleted = !t.isCompleted) else t
            }
            val nextPlanner = p.copy(userTasks = updated)
            state.copy(
                standalonePlannerState = nextPlanner.copy(
                    rag2 = p.rag2.copy(taskCompletedPercent = nextPlanner.liveTaskCompletionPercent),
                ),
            )
        }
    }

    fun addPlannerUserTask(title: String, subject: String, durationMin: Int) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanSubject = subject.trim().ifEmpty { "General" }
        val mood = when (cleanSubject.lowercase()) {
            "physics" -> AccentMood.CYAN
            "chemistry" -> AccentMood.VIOLET
            "biology" -> AccentMood.EMERALD
            "maths", "mathematics" -> AccentMood.AMBER
            else -> AccentMood.CYAN
        }
        val safeDur = durationMin.coerceIn(10, 180)
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val slotHour = (16 + (p.userTasks.size % 4)).coerceAtMost(21)
            val slottedWindow = "%02d:00 – %02d:%02d".format(
                slotHour,
                (slotHour + (safeDur / 60)).coerceAtMost(22),
                safeDur % 60,
            )
            val newTask = PlannerUserTask(
                id = "utask_${System.currentTimeMillis()}",
                title = cleanTitle,
                subjectName = cleanSubject,
                accentMood = mood,
                slottedTimeWindow = slottedWindow,
                durationMinutes = safeDur,
                isCompleted = false,
                aiSlotNote = "AI auto-slotted around simulated peak windows",
            )
            val nextPlanner = p.copy(
                userTasks = p.userTasks + newTask,
                statusNotice = "AI auto-slotted \"$cleanTitle\" into $slottedWindow (${safeDur}m).",
            )
            state.copy(
                standalonePlannerState = nextPlanner.copy(
                    rag2 = p.rag2.copy(taskCompletedPercent = nextPlanner.liveTaskCompletionPercent),
                ),
            )
        }
    }

    fun manualEditPlannerUserTask(taskId: String, title: String, timeWindow: String, durationMin: Int) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        _uiState.update { state ->
            val p = state.standalonePlannerState
            if (p.isManualTaskEditingLocked) {
                return@update state.copy(
                    standalonePlannerState = p.copy(
                        statusNotice = "Manual edits are locked by AI Intervention. Request AI re-authorization first.",
                    ),
                )
            }
            val nextEditsUsed = p.manualEditsUsed + 1
            val editedTasks = p.userTasks.map { t ->
                if (t.id == taskId) {
                    t.copy(
                        title = cleanTitle,
                        slottedTimeWindow = timeWindow.trim().ifEmpty { t.slottedTimeWindow },
                        durationMinutes = durationMin.coerceIn(10, 180),
                        editCount = t.editCount + 1,
                        aiSlotNote = "Manually edited ($nextEditsUsed/${p.manualEditCap})",
                    )
                } else t
            }
            if (nextEditsUsed >= p.manualEditCap) {
                // Automatic AI Intervention: rebalance incomplete tasks cleanly and lock further manual edits
                val balancedSlots = listOf("16:15 – 16:45", "17:00 – 17:35", "18:00 – 18:45", "20:10 – 20:45", "21:00 – 21:30")
                var slotIdx = 0
                val rebalancedTasks = editedTasks.map { t ->
                    if (!t.isCompleted) {
                        val slot = balancedSlots[slotIdx % balancedSlots.size]
                        slotIdx++
                        t.copy(
                            slottedTimeWindow = slot,
                            aiSlotNote = "Re-balanced by AI Intervention",
                        )
                    } else t
                }
                val interventionMsg = PlannerAiSideMessage(
                    id = "ai_int_${System.currentTimeMillis()}",
                    isUser = false,
                    text = "AI Intervention triggered after $nextEditsUsed/${p.manualEditCap} manual task edits. I re-balanced your open tasks around simulated peak windows to prevent schedule fragmentation and locked manual edits until you request re-authorization.",
                    tagLabel = "AI INTERVENTION",
                )
                state.copy(
                    standalonePlannerState = p.copy(
                        userTasks = rebalancedTasks,
                        manualEditsUsed = nextEditsUsed,
                        isManualTaskEditingLocked = true,
                        aiInterventionBanner = "AI Intervention Active · Limit $nextEditsUsed/${p.manualEditCap} reached. Tasks were automatically re-balanced and manual editing is locked until AI re-authorizes.",
                        aiSideMessages = p.aiSideMessages + interventionMsg,
                        statusNotice = "Manual edit cap reached ($nextEditsUsed/${p.manualEditCap}) — AI Intervention re-balanced your tasks.",
                    ),
                )
            } else {
                state.copy(
                    standalonePlannerState = p.copy(
                        userTasks = editedTasks,
                        manualEditsUsed = nextEditsUsed,
                        statusNotice = "Task updated (${p.manualEditCap - nextEditsUsed} manual edits remaining before AI Intervention).",
                    ),
                )
            }
        }
    }

    fun requestAiReauthorizeManualEdits() {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val reauthMsg = PlannerAiSideMessage(
                id = "ai_reauth_${System.currentTimeMillis()}",
                isUser = false,
                text = "AI Re-Authorized: Unlocked ${p.manualEditCap} fresh manual edits. Keep high-weightage Physics/Maths tasks inside your simulated 07:30–11:00 or 18:30–21:00 focus blocks.",
                tagLabel = "RE-AUTHORIZED",
            )
            state.copy(
                standalonePlannerState = p.copy(
                    manualEditsUsed = 0,
                    isManualTaskEditingLocked = false,
                    aiInterventionBanner = null,
                    aiSideMessages = p.aiSideMessages + reauthMsg,
                    statusNotice = "AI unlocked ${p.manualEditCap} fresh manual edits.",
                ),
            )
        }
    }

    fun updatePlannerAiSideComposer(text: String) {
        _uiState.update { state ->
            state.copy(standalonePlannerState = state.standalonePlannerState.copy(aiSideComposerText = text))
        }
    }

    fun sendPlannerAiSidePrompt(rawPrompt: String) {
        val clean = rawPrompt.trim()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val now = System.currentTimeMillis()
            val userMsg = PlannerAiSideMessage(
                id = "u_msg_$now",
                isUser = true,
                text = clean,
                tagLabel = "YOU",
            )
            val lower = clean.lowercase()
            val pendingBlock = p.tasks.firstOrNull { !it.isCompleted } ?: p.tasks.firstOrNull()
            val (replyText, proposal) = when {
                lower.contains("light") || lower.contains("tired") || lower.contains("short") || lower.contains("heavy") -> {
                    val target = p.tasks.lastOrNull { !it.isCompleted } ?: pendingBlock
                    val nextDur = ((target?.durationMinutes ?: 55) - 15).coerceAtLeast(25)
                    val prop = target?.let {
                        PlannerAiScheduleProposal(
                            id = "prop_$now",
                            targetBlockId = it.id,
                            summaryTitle = "Trim ${it.title} to ${nextDur}m",
                            proposedTimeWindow = it.timeWindow,
                            proposedDurationMinutes = nextDur,
                            proposedSubject = it.subjectName,
                            rationale = "Preserves your simulated 20-day ${p.rag1.oneMonthAvgStudyHours}h/d streak while easing late fatigue.",
                        )
                    }
                    "I prepared a lighter timeline adjustment below. Accept to apply it directly to your live node timeline, or Reject to keep the current pacing." to prop
                }
                lower.contains("shift") || lower.contains("move") || lower.contains("later") || lower.contains("earlier") || lower.contains("reschedule") || lower.contains("edit") -> {
                    val target = pendingBlock
                    val shiftedWindow = if (lower.contains("earlier") || lower.contains("morning")) {
                        "07:45 AM – 08:45 AM"
                    } else {
                        "06:30 PM – 07:30 PM"
                    }
                    val prop = target?.let {
                        PlannerAiScheduleProposal(
                            id = "prop_$now",
                            targetBlockId = it.id,
                            summaryTitle = "Reschedule ${it.title}",
                            proposedTimeWindow = shiftedWindow,
                            proposedDurationMinutes = it.durationMinutes,
                            proposedSubject = it.subjectName,
                            rationale = "Aligns with your simulated RAG(2) high-retention window (${p.rag2.peakFocusWindow}) with zero overlap.",
                        )
                    }
                    "Proposed timeline shift ready. Tap Accept to update the node immediately on your planner timeline." to prop
                }
                lower.contains("add") || lower.contains("revision") || lower.contains("physics") || lower.contains("chem") || lower.contains("math") || lower.contains("bio") -> {
                    val subject = when {
                        lower.contains("chem") -> "Chemistry"
                        lower.contains("math") -> "Maths"
                        lower.contains("bio") -> "Biology"
                        else -> "Physics"
                    }
                    val prop = PlannerAiScheduleProposal(
                        id = "prop_$now",
                        targetBlockId = null,
                        summaryTitle = "$subject Rapid PYQ & Recall Sprint",
                        proposedTimeWindow = "08:45 PM – 09:20 PM",
                        proposedDurationMinutes = 35,
                        proposedSubject = subject,
                        rationale = "Slots a focused 35m buffer into your open evening node without exceeding your 4.0h screen cap.",
                    )
                    "I drafted a new 35-minute $subject node for tonight. Accept to insert it into your timeline or Reject to discard." to prop
                }
                else -> {
                    val target = pendingBlock
                    val prop = target?.let {
                        PlannerAiScheduleProposal(
                            id = "prop_$now",
                            targetBlockId = it.id,
                            summaryTitle = "Optimize ${it.title} for Peak Focus",
                            proposedTimeWindow = "04:15 PM – 05:10 PM",
                            proposedDurationMinutes = 55,
                            proposedSubject = it.subjectName,
                            rationale = "Zero-context check (Window #${p.windowSessionNumber}): aligns next pending node with simulated RAG(2) peak (${p.rag2.peakFocusWindow}).",
                        )
                    }
                    "You're at ${p.liveTaskCompletionPercent}% completion today. I suggested a peak-window optimization below — Accept to update your timeline." to prop
                }
            }
            val aiMsg = PlannerAiSideMessage(
                id = "a_msg_${now + 1}",
                isUser = false,
                text = replyText,
                tagLabel = "SIMULATED RAG(1)+RAG(2)",
                proposal = proposal,
            )
            state.copy(
                standalonePlannerState = p.copy(
                    aiSideMessages = p.aiSideMessages + userMsg + aiMsg,
                    aiSideComposerText = "",
                    zeroContextTurnCount = p.zeroContextTurnCount + 1,
                ),
            )
        }
    }

    fun acceptPlannerAiProposal(messageId: String) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val msg = p.aiSideMessages.firstOrNull { it.id == messageId } ?: return@update state
            val proposal = msg.proposal ?: return@update state
            if (proposal.status != PlannerAiProposalStatus.PENDING) return@update state

            val updatedTasks = if (proposal.targetBlockId != null) {
                p.tasks.map { task ->
                    if (task.id != proposal.targetBlockId) task else task.copy(
                        timeWindow = proposal.proposedTimeWindow,
                        durationMinutes = proposal.proposedDurationMinutes,
                        priorityTag = "AI UPDATED",
                        aiStatusNote = "Updated via AI Edit: ${proposal.rationale}",
                    )
                }
            } else {
                val mood = when (proposal.proposedSubject.lowercase()) {
                    "chemistry" -> AccentMood.VIOLET
                    "biology" -> AccentMood.EMERALD
                    "maths", "mathematics" -> AccentMood.AMBER
                    else -> AccentMood.CYAN
                }
                p.tasks + StandalonePlannerTask(
                    id = "pt_ai_${System.currentTimeMillis()}",
                    title = proposal.summaryTitle,
                    subjectName = proposal.proposedSubject,
                    accentMood = mood,
                    timeWindow = proposal.proposedTimeWindow,
                    durationMinutes = proposal.proposedDurationMinutes,
                    priorityTag = "AI ADDED",
                    isCompleted = false,
                    aiStatusNote = proposal.rationale,
                )
            }

            val updatedMsgs = p.aiSideMessages.map { m ->
                if (m.id != messageId) m else m.copy(
                    proposal = proposal.copy(status = PlannerAiProposalStatus.ACCEPTED),
                )
            }
            state.copy(
                standalonePlannerState = p.copy(
                    tasks = updatedTasks,
                    aiSideMessages = updatedMsgs,
                    statusNotice = "Applied AI Edit: ${proposal.summaryTitle}",
                ),
            )
        }
    }

    fun rejectPlannerAiProposal(messageId: String) {
        _uiState.update { state ->
            val p = state.standalonePlannerState
            val updatedMsgs = p.aiSideMessages.map { m ->
                if (m.id != messageId || m.proposal == null) m else m.copy(
                    proposal = m.proposal.copy(status = PlannerAiProposalStatus.REJECTED),
                )
            }
            state.copy(
                standalonePlannerState = p.copy(
                    aiSideMessages = updatedMsgs,
                    statusNotice = "AI suggestion rejected — timeline unchanged.",
                ),
            )
        }
    }

    // --- Phase 1.6.4: Structured Settings & Home Cascading Flip-Clock Actions ---

    fun selectClockTheme(theme: ClockThemeId) {
        _uiState.update { state ->
            state.copy(settingsPrefs = state.settingsPrefs.copy(clockTheme = theme))
        }
    }

    fun selectMotionIntensity(intensity: MotionIntensity) {
        _uiState.update { state ->
            state.copy(settingsPrefs = state.settingsPrefs.copy(motionIntensity = intensity))
        }
    }

    fun selectLayoutDensity(density: LayoutDensityMode) {
        _uiState.update { state ->
            state.copy(settingsPrefs = state.settingsPrefs.copy(layoutDensity = density))
        }
    }

    fun adjustDefaultFocusMinutes(delta: Int) {
        _uiState.update { state ->
            val nextFocus = (state.settingsPrefs.defaultFocusMinutes + delta).coerceIn(5, 180)
            val t = state.studyTimerGroupState
            val updatedTimer = if (!t.isTimerActiveSession) {
                t.copy(
                    focusDurationMinutes = nextFocus,
                    customDurationSecondsRemainder = 0,
                    remainingSeconds = nextFocus * 60,
                )
            } else {
                t.copy(focusDurationMinutes = nextFocus)
            }
            syncClockTickFromTimerState(updatedTimer)
            state.copy(
                settingsPrefs = state.settingsPrefs.copy(defaultFocusMinutes = nextFocus),
                studyTimerGroupState = updatedTimer,
            )
        }
    }

    fun adjustDefaultBreakMinutes(delta: Int) {
        _uiState.update { state ->
            val nextBreak = (state.settingsPrefs.defaultBreakMinutes + delta).coerceIn(1, 60)
            val updatedTimer = state.studyTimerGroupState.copy(breakDurationMinutes = nextBreak)
            syncClockTickFromTimerState(updatedTimer)
            state.copy(
                settingsPrefs = state.settingsPrefs.copy(defaultBreakMinutes = nextBreak),
                studyTimerGroupState = updatedTimer,
            )
        }
    }

    fun toggleAutoLogStudySessions(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settingsPrefs = state.settingsPrefs.copy(autoLogStudySessions = enabled))
        }
    }

    fun selectSubjectIndicatorStyle(style: SubjectIndicatorStyle) {
        _uiState.update { state ->
            state.copy(settingsPrefs = state.settingsPrefs.copy(subjectIndicatorStyle = style))
        }
    }

    fun adjustManualTaskEditCap(delta: Int) {
        _uiState.update { state ->
            val nextCap = (state.settingsPrefs.manualTaskEditCap + delta).coerceIn(2, 3)
            val p = state.standalonePlannerState
            state.copy(
                settingsPrefs = state.settingsPrefs.copy(manualTaskEditCap = nextCap),
                standalonePlannerState = p.copy(
                    manualEditCap = nextCap,
                    isManualTaskEditingLocked = p.manualEditsUsed >= nextCap,
                ),
            )
        }
    }

    fun requestResetDemoState() {
        _uiState.update { state ->
            state.copy(settingsPrefs = state.settingsPrefs.copy(showResetDemoConfirmDialog = true))
        }
    }

    fun dismissResetDemoDialog() {
        _uiState.update { state ->
            state.copy(settingsPrefs = state.settingsPrefs.copy(showResetDemoConfirmDialog = false))
        }
    }

    fun confirmResetDemoState() {
        studyTimerJob?.cancel()
        examTimerJob?.cancel()
        clearDailyGateCompletion()
        val fresh = createInitialMockState()
        _uiState.value = fresh
        _clockTick.value = LiveClockTick(
            elapsedSeconds = 0,
            remainingSeconds = fresh.studyTimerGroupState.remainingSeconds,
            peerElapsedOffsetSeconds = 0,
            isRunning = false,
            isPaused = false,
            mode = fresh.studyTimerGroupState.mode,
            pomodoroPhase = fresh.studyTimerGroupState.pomodoroPhase,
            focusDurationMinutes = fresh.studyTimerGroupState.focusDurationMinutes,
            breakDurationMinutes = fresh.studyTimerGroupState.breakDurationMinutes,
            timerSource = TimerSessionSource.MANUAL,
        )
    }

    fun openHomeClockTagPicker(launchFullScreenOnConfirm: Boolean) {
        _uiState.update { state ->
            val batchId = state.primaryBatchId
            val subjects = state.pwVaultState.subjectsByBatch[batchId].orEmpty()
            val existingSubjId = state.studyTimerGroupState.activeSubjectId
                ?.takeIf { id -> subjects.any { it.id == id } }
                ?: subjects.firstOrNull()?.id
            state.copy(
                homeClockTagPicker = HomeClockTagPickerState(
                    isOpen = true,
                    launchFullScreenOnConfirm = launchFullScreenOnConfirm,
                    selectedBatchId = batchId,
                    selectedSubjectId = existingSubjId,
                    selectedChapterId = null,
                    selectedLectureId = null,
                ),
            )
        }
    }

    fun dismissHomeClockTagPicker() {
        _uiState.update { state ->
            state.copy(homeClockTagPicker = state.homeClockTagPicker.copy(isOpen = false))
        }
    }

    fun selectHomeClockBatch(batchId: String) {
        _uiState.update { state ->
            val firstSubj = state.pwVaultState.subjectsByBatch[batchId].orEmpty().firstOrNull()?.id
            state.copy(
                homeClockTagPicker = state.homeClockTagPicker.copy(
                    selectedBatchId = batchId,
                    selectedSubjectId = firstSubj,
                    selectedChapterId = null,
                    selectedLectureId = null,
                ),
            )
        }
    }

    fun selectHomeClockSubject(subjectId: String?) {
        _uiState.update { state ->
            state.copy(
                homeClockTagPicker = state.homeClockTagPicker.copy(
                    selectedSubjectId = subjectId,
                    selectedChapterId = null,
                    selectedLectureId = null,
                ),
            )
        }
    }

    fun selectHomeClockChapter(chapterId: String?) {
        _uiState.update { state ->
            val cur = state.homeClockTagPicker.selectedChapterId
            state.copy(
                homeClockTagPicker = state.homeClockTagPicker.copy(
                    selectedChapterId = if (cur == chapterId) null else chapterId,
                    selectedLectureId = null,
                ),
            )
        }
    }

    fun selectHomeClockLecture(lectureId: String?) {
        _uiState.update { state ->
            val cur = state.homeClockTagPicker.selectedLectureId
            state.copy(
                homeClockTagPicker = state.homeClockTagPicker.copy(
                    selectedLectureId = if (cur == lectureId) null else lectureId,
                ),
            )
        }
    }

    fun confirmHomeClockTagSelection() {
        val state = _uiState.value
        val picker = state.homeClockTagPicker
        val batch = state.batchesState.batches.firstOrNull { it.id == picker.selectedBatchId }
        val subject = state.pwVaultState.subjectsByBatch[picker.selectedBatchId].orEmpty()
            .firstOrNull { it.id == picker.selectedSubjectId }
        val chapter = subject?.chapters?.firstOrNull { it.id == picker.selectedChapterId }
        val lecture = chapter?.lectures?.firstOrNull { it.id == picker.selectedLectureId }

        if (picker.launchFullScreenOnConfirm) {
            startManualTimerInternal(
                subjectId = subject?.id,
                subjectName = subject?.name,
                subjectMood = subject?.accentMood ?: AccentMood.CYAN,
                lectureId = lecture?.id,
                lectureTitle = lecture?.title,
                batchName = batch?.name,
                chapterTitle = chapter?.title,
                launchFullScreenHomeClock = true,
            )
        } else {
            _uiState.update { s ->
                s.copy(
                    homeClockTagPicker = s.homeClockTagPicker.copy(isOpen = false),
                    studyTimerGroupState = s.studyTimerGroupState.copy(
                        activeBatchName = batch?.name,
                        activeSubjectId = subject?.id,
                        activeSubjectName = subject?.name,
                        activeSubjectMood = subject?.accentMood ?: AccentMood.CYAN,
                        activeChapterTitle = chapter?.title,
                        syncedLectureId = lecture?.id,
                        syncedLectureTitle = lecture?.title,
                    ),
                )
            }
        }
    }

    fun startHomeClockUntagged() {
        val picker = _uiState.value.homeClockTagPicker
        if (picker.launchFullScreenOnConfirm) {
            startManualTimerInternal(
                subjectId = null,
                subjectName = null,
                subjectMood = AccentMood.CYAN,
                lectureId = null,
                lectureTitle = null,
                batchName = null,
                chapterTitle = null,
                launchFullScreenHomeClock = true,
            )
        } else {
            _uiState.update { s ->
                s.copy(
                    homeClockTagPicker = s.homeClockTagPicker.copy(isOpen = false),
                    studyTimerGroupState = s.studyTimerGroupState.copy(
                        activeBatchName = null,
                        activeSubjectId = null,
                        activeSubjectName = null,
                        activeChapterTitle = null,
                        syncedLectureId = null,
                        syncedLectureTitle = null,
                    ),
                )
            }
        }
    }

    /**
     * Smart Power-On from Home (Phase 1 confirmed behavior):
     * - If timer session is already active/paused: resume (if paused) and expand full-screen Timer Mode.
     * - Else if a subject tag is already armed on Home: start immediately and expand full-screen Timer Mode.
     * - Else: open cascading Subject/Lecture picker first, expanding full-screen immediately upon confirmation.
     */
    fun triggerHomeTimerPowerAction() {
        val state = _uiState.value
        val t = state.studyTimerGroupState
        if (t.isTimerActiveSession) {
            if (t.isPaused) {
                pauseOrResumeStudyTimer()
            }
            _uiState.update { s ->
                s.copy(
                    activeTab = WorkspaceTab.TIMER_GROUP,
                    isSettingsOpen = false,
                    studyTimerGroupState = s.studyTimerGroupState.copy(
                        isFullScreenHomeClockMode = true,
                        splitPosture = SplitPosture.FULL_TIMER,
                    ),
                )
            }
            return
        }

        if (t.activeSubjectId != null || t.activeSubjectName != null) {
            startManualTimerInternal(
                subjectId = t.activeSubjectId,
                subjectName = t.activeSubjectName,
                subjectMood = t.activeSubjectMood,
                lectureId = t.syncedLectureId,
                lectureTitle = t.syncedLectureTitle,
                batchName = t.activeBatchName ?: state.primaryBatch.name,
                chapterTitle = t.activeChapterTitle,
                launchFullScreenHomeClock = true,
            )
        } else {
            openHomeClockTagPicker(launchFullScreenOnConfirm = true)
        }
    }

    fun toggleFocusLockArmed() {
        _uiState.update { state ->
            val nextArmed = !state.studyTimerGroupState.focusLockArmed
            state.copy(
                studyTimerGroupState = state.studyTimerGroupState.copy(
                    focusLockArmed = nextArmed,
                ),
            )
        }
    }

    fun cycleHardwareFocusDial(deltaMinutes: Int? = null) {
        val t = _uiState.value.studyTimerGroupState
        if (deltaMinutes != null) {
            if (t.isTimerActiveSession) {
                adjustCustomTimerSeconds(deltaMinutes * 60)
            } else {
                adjustDefaultFocusMinutes(deltaMinutes)
            }
            return
        }
        val presets = listOf(15, 25, 45, 50, 60, 90)
        val current = t.focusDurationMinutes
        val next = presets.firstOrNull { it > current } ?: presets.first()
        if (t.isTimerActiveSession) {
            adjustCustomTimerSeconds((next - current) * 60)
        } else {
            adjustDefaultFocusMinutes(next - current)
        }
    }

    fun cycleHardwareBreakDial() {
        val t = _uiState.value.studyTimerGroupState
        if (t.isTimerActiveSession && t.mode == StudyTimerMode.POMODORO) {
            switchPomodoroPhase()
            return
        }
        val breakPresets = listOf(5, 10, 15, 20)
        val current = t.breakDurationMinutes
        val next = breakPresets.firstOrNull { it > current } ?: breakPresets.first()
        adjustDefaultBreakMinutes(next - current)
    }

    fun toggleHardwareTimerMode() {
        val current = _uiState.value.studyTimerGroupState.mode
        val next = if (current == StudyTimerMode.POMODORO) StudyTimerMode.STOPWATCH else StudyTimerMode.POMODORO
        selectTimerMode(next)
    }

    fun toggleSoundscapePlaying() {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            state.copy(
                studyTimerGroupState = t.copy(isSoundscapePlaying = !t.isSoundscapePlaying),
            )
        }
    }

    fun selectSoundscapeProfile(profile: com.example.model.SoundscapeNoiseProfile) {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            state.copy(
                studyTimerGroupState = t.copy(
                    soundscapeProfile = profile,
                    isSoundscapePlaying = true,
                ),
            )
        }
    }

    fun updateSoundscapeVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _uiState.update { state ->
            state.copy(
                studyTimerGroupState = state.studyTimerGroupState.copy(soundscapeVolume = clamped),
            )
        }
    }

    // --- Phase 1.6.3 / 1.6.4: Synced Study Timer & Authentic YPT Group Study Actions ---

    private fun syncClockTickFromTimerState(
        t: StudyTimerGroupUiState,
        resetPeerOffset: Boolean = false,
    ) {
        _clockTick.update { cur ->
            LiveClockTick(
                elapsedSeconds = t.elapsedSeconds,
                remainingSeconds = t.remainingSeconds,
                peerElapsedOffsetSeconds = if (resetPeerOffset) 0 else cur.peerElapsedOffsetSeconds,
                isRunning = t.isRunning,
                isPaused = t.isPaused,
                mode = t.mode,
                pomodoroPhase = t.pomodoroPhase,
                focusDurationMinutes = t.focusDurationMinutes,
                breakDurationMinutes = t.breakDurationMinutes,
                timerSource = t.timerSource,
            )
        }
    }

    fun selectTimerMode(mode: StudyTimerMode) {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            if (t.isTimerActiveSession) {
                return@update state.copy(
                    studyTimerGroupState = t.copy(
                        singleTimerLockNotice = "Finish or reset the running timer before switching between Pomodoro and Stopwatch.",
                    ),
                )
            }
            val nextTimer = t.copy(
                mode = mode,
                elapsedSeconds = 0,
                remainingSeconds = (t.focusDurationMinutes * 60) + t.customDurationSecondsRemainder,
                pomodoroPhase = PomodoroPhase.FOCUS,
                singleTimerLockNotice = null,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
    }

    fun selectPomodoroStyle(style: PomodoroRingStyle) {
        _uiState.update { state ->
            state.copy(
                studyTimerGroupState = state.studyTimerGroupState.copy(pomodoroStyle = style),
            )
        }
    }

    fun applyPomodoroPreset(focusMinutes: Int, breakMinutes: Int) {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            if (t.isTimerActiveSession) {
                return@update state.copy(
                    studyTimerGroupState = t.copy(
                        singleTimerLockNotice = "Pause & finish or reset current timer to change Pomodoro preset.",
                    ),
                )
            }
            val nextTimer = t.copy(
                focusDurationMinutes = focusMinutes,
                breakDurationMinutes = breakMinutes,
                customDurationSecondsRemainder = 0,
                pomodoroPhase = PomodoroPhase.FOCUS,
                remainingSeconds = focusMinutes * 60,
                elapsedSeconds = 0,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
    }

    fun adjustCustomTimerSeconds(deltaSeconds: Int) {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            if (t.isTimerActiveSession) {
                val liveRemaining = _clockTick.value.remainingSeconds
                val nextRemaining = (liveRemaining + deltaSeconds).coerceIn(30, 10800)
                val nextTimer = t.copy(
                    remainingSeconds = nextRemaining,
                    elapsedSeconds = _clockTick.value.elapsedSeconds,
                )
                syncClockTickFromTimerState(nextTimer)
                return@update state.copy(studyTimerGroupState = nextTimer)
            }
            val baseSec = if (t.pomodoroPhase == PomodoroPhase.FOCUS) {
                t.remainingSeconds
            } else {
                t.breakDurationMinutes * 60
            }
            val nextSec = (baseSec + deltaSeconds).coerceIn(60, 10800)
            val nextTimer = t.copy(
                focusDurationMinutes = (nextSec / 60).coerceAtLeast(1),
                customDurationSecondsRemainder = nextSec % 60,
                remainingSeconds = nextSec,
                elapsedSeconds = 0,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
    }

    fun switchPomodoroPhase() {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val nextPhase = if (t.pomodoroPhase == PomodoroPhase.FOCUS) PomodoroPhase.BREAK else PomodoroPhase.FOCUS
            val nextRemaining = if (nextPhase == PomodoroPhase.FOCUS) {
                (t.focusDurationMinutes * 60) + t.customDurationSecondsRemainder
            } else {
                t.breakDurationMinutes * 60
            }
            val nextTimer = t.copy(
                pomodoroPhase = nextPhase,
                remainingSeconds = nextRemaining,
                elapsedSeconds = _clockTick.value.elapsedSeconds,
                userStatus = if (t.isRunning) {
                    if (nextPhase == PomodoroPhase.BREAK) YptMemberStatus.ON_BREAK else YptMemberStatus.FOCUSING
                } else t.userStatus,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
    }

    fun addFiveMinutesToTimer() {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val liveRemaining = if (t.isTimerActiveSession) _clockTick.value.remainingSeconds else t.remainingSeconds
            val nextRemaining = (liveRemaining + 300).coerceAtMost(10800)
            val nextTimer = t.copy(
                remainingSeconds = nextRemaining,
                elapsedSeconds = if (t.isTimerActiveSession) _clockTick.value.elapsedSeconds else t.elapsedSeconds,
                focusDurationMinutes = if (!t.isTimerActiveSession) (nextRemaining / 60).coerceAtLeast(1) else t.focusDurationMinutes,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
    }

    /** Clicking Start without choosing a subject opens the Subject Tag + Optional Lecture Sync popup. */
    fun requestStartFromMainTimerButton() {
        val t = _uiState.value.studyTimerGroupState
        if (t.isTimerActiveSession) {
            _uiState.update { s ->
                s.copy(
                    studyTimerGroupState = s.studyTimerGroupState.copy(
                        singleTimerLockNotice = "Only one study timer can run at a time. Finish or reset the active session first.",
                    ),
                )
            }
            return
        }
        _uiState.update { s ->
            s.copy(
                studyTimerGroupState = s.studyTimerGroupState.copy(
                    showStartTagDialog = true,
                    singleTimerLockNotice = null,
                ),
            )
        }
    }

    /** Clicking directly on a Subject starts immediately with that Subject tag & opens split view. */
    fun quickStartSubjectTimer(subject: VaultSubjectNode) {
        val t = _uiState.value.studyTimerGroupState
        if (t.isTimerActiveSession) {
            _uiState.update { s ->
                s.copy(
                    studyTimerGroupState = s.studyTimerGroupState.copy(
                        singleTimerLockNotice = "A timer is already running (${t.activeSubjectName ?: "Tagless"}). You can't start a second timer simultaneously.",
                    ),
                )
            }
            return
        }
        startManualTimerInternal(
            subjectId = subject.id,
            subjectName = subject.name,
            subjectMood = subject.accentMood,
            lectureId = null,
            lectureTitle = null,
        )
    }

    fun confirmStartTimerWithTag(
        subjectId: String?,
        subjectName: String?,
        subjectMood: AccentMood,
        lectureId: String?,
        lectureTitle: String?,
    ) {
        startManualTimerInternal(subjectId, subjectName, subjectMood, lectureId, lectureTitle)
    }

    fun skipStartTimerTagless() {
        startManualTimerInternal(
            subjectId = null,
            subjectName = null,
            subjectMood = AccentMood.CYAN,
            lectureId = null,
            lectureTitle = null,
        )
    }

    fun dismissStartTagDialog() {
        _uiState.update { s ->
            s.copy(studyTimerGroupState = s.studyTimerGroupState.copy(showStartTagDialog = false))
        }
    }

    private fun startManualTimerInternal(
        subjectId: String?,
        subjectName: String?,
        subjectMood: AccentMood,
        lectureId: String?,
        lectureTitle: String?,
        batchName: String? = null,
        chapterTitle: String? = null,
        launchFullScreenHomeClock: Boolean = false,
    ) {
        studyTimerJob?.cancel()
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val startRemaining = if (t.pomodoroPhase == PomodoroPhase.FOCUS) {
                (t.focusDurationMinutes * 60) + t.customDurationSecondsRemainder
            } else {
                t.breakDurationMinutes * 60
            }
            val nextPosture = if (launchFullScreenHomeClock) SplitPosture.FULL_TIMER else SplitPosture.WIDE_GROUP
            val nextTimer = t.copy(
                isRunning = true,
                isPaused = false,
                elapsedSeconds = 0,
                remainingSeconds = startRemaining,
                timerSource = TimerSessionSource.MANUAL,
                activeBatchName = batchName ?: t.activeBatchName,
                activeSubjectId = subjectId,
                activeSubjectName = subjectName,
                activeSubjectMood = subjectMood,
                activeChapterTitle = chapterTitle,
                syncedLectureId = lectureId,
                syncedLectureTitle = lectureTitle,
                splitRatio = TimerSplitRatio.RATIO_25_75,
                splitPosture = nextPosture,
                isFullScreenHomeClockMode = launchFullScreenHomeClock,
                showStartTagDialog = false,
                singleTimerLockNotice = null,
                userStatus = YptMemberStatus.FOCUSING,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(
                activeTab = if (launchFullScreenHomeClock) WorkspaceTab.TIMER_GROUP else state.activeTab,
                isSettingsOpen = if (launchFullScreenHomeClock) false else state.isSettingsOpen,
                homeClockTagPicker = state.homeClockTagPicker.copy(isOpen = false),
                studyTimerGroupState = nextTimer,
            )
        }
        launchStudyTimerTicker()
    }

    private fun startAutoStudyTimerIfIdle(source: TimerSessionSource) {
        val t = _uiState.value.studyTimerGroupState
        if (t.isTimerActiveSession) return // Single-timer lock respected
        val tagName = if (source == TimerSessionSource.AUTO_REVISION) "Revision" else "Flashcards"
        val mood = if (source == TimerSessionSource.AUTO_REVISION) AccentMood.EMERALD else AccentMood.AMBER
        studyTimerJob?.cancel()
        _uiState.update { state ->
            val nextTimer = state.studyTimerGroupState.copy(
                isRunning = true,
                isPaused = false,
                elapsedSeconds = 0,
                timerSource = source,
                activeSubjectId = null,
                activeSubjectName = tagName,
                activeSubjectMood = mood,
                syncedLectureId = null,
                syncedLectureTitle = null,
                userStatus = YptMemberStatus.IN_REVISION,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
        launchStudyTimerTicker()
    }

    private fun completeAutoStudyTimerIfRunning() {
        val t = _uiState.value.studyTimerGroupState
        if (!t.isAutoTimerActive) return
        commitAndClearActiveTimer()
    }

    /**
     * Zero-Lag 1-second ticker: mutates ONLY the isolated _clockTick StateFlow so
     * WorkspaceUiState, MainActivity, WorkspaceShell, NavRail, and cards NEVER recompose per second.
     */
    private fun launchStudyTimerTicker() {
        studyTimerJob?.cancel()
        studyTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var completedPomodoroPhase = false
                _clockTick.update { tick ->
                    if (!tick.isRunning) return@update tick
                    val nextElapsed = tick.elapsedSeconds + 1
                    val isManualPomodoro = tick.mode == StudyTimerMode.POMODORO && tick.timerSource == TimerSessionSource.MANUAL
                    val nextRemaining = if (isManualPomodoro) {
                        (tick.remainingSeconds - 1).coerceAtLeast(0)
                    } else {
                        tick.remainingSeconds
                    }
                    if (isManualPomodoro && tick.remainingSeconds > 0 && nextRemaining == 0) {
                        completedPomodoroPhase = true
                    }
                    tick.copy(
                        elapsedSeconds = nextElapsed,
                        remainingSeconds = nextRemaining,
                        peerElapsedOffsetSeconds = tick.peerElapsedOffsetSeconds + 1,
                    )
                }
                if (completedPomodoroPhase) {
                    handlePomodoroPhaseReachedZero()
                }
            }
        }
    }

    private fun handlePomodoroPhaseReachedZero() {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val finishedFocus = t.pomodoroPhase == PomodoroPhase.FOCUS
            val nextPhase = if (finishedFocus) PomodoroPhase.BREAK else PomodoroPhase.FOCUS
            val nextRemaining = if (nextPhase == PomodoroPhase.FOCUS) {
                (t.focusDurationMinutes * 60) + t.customDurationSecondsRemainder
            } else {
                t.breakDurationMinutes * 60
            }
            val nextTimer = t.copy(
                pomodoroPhase = nextPhase,
                completedCycles = if (finishedFocus) t.completedCycles + 1 else t.completedCycles,
                remainingSeconds = nextRemaining,
                elapsedSeconds = _clockTick.value.elapsedSeconds,
                userStatus = if (nextPhase == PomodoroPhase.BREAK) YptMemberStatus.ON_BREAK else YptMemberStatus.FOCUSING,
                singleTimerLockNotice = if (finishedFocus) {
                    "Focus sprint complete! Switched to ${t.breakDurationMinutes}m break."
                } else {
                    "Break complete! Back into ${t.focusDurationMinutes}m focus sprint."
                },
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
    }

    fun pauseOrResumeStudyTimer() {
        val liveTick = _clockTick.value
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            if (!t.isTimerActiveSession) return@update state
            val nowRunning = !t.isRunning
            val nextTimer = t.copy(
                isRunning = nowRunning,
                isPaused = !nowRunning,
                elapsedSeconds = liveTick.elapsedSeconds,
                remainingSeconds = liveTick.remainingSeconds,
                userStatus = if (nowRunning) YptMemberStatus.FOCUSING else YptMemberStatus.ON_BREAK,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
        if (_uiState.value.studyTimerGroupState.isRunning) {
            launchStudyTimerTicker()
        } else {
            studyTimerJob?.cancel()
        }
    }

    fun resetStudyTimer() {
        studyTimerJob?.cancel()
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val resetRemaining = (t.focusDurationMinutes * 60) + t.customDurationSecondsRemainder
            val nextTimer = t.copy(
                isRunning = false,
                isPaused = false,
                elapsedSeconds = 0,
                remainingSeconds = resetRemaining,
                pomodoroPhase = PomodoroPhase.FOCUS,
                isFullScreenHomeClockMode = false,
                userStatus = YptMemberStatus.IDLE,
                singleTimerLockNotice = null,
            )
            syncClockTickFromTimerState(nextTimer)
            state.copy(studyTimerGroupState = nextTimer)
        }
    }

    fun stopAndLogStudyTimer() {
        commitAndClearActiveTimer()
    }

    private fun commitAndClearActiveTimer() {
        studyTimerJob?.cancel()
        val liveTick = _clockTick.value
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val loggedSec = liveTick.elapsedSeconds.coerceAtLeast(1)
            val peerOffset = liveTick.peerElapsedOffsetSeconds.coerceAtLeast(0)
            val shouldLog = state.settingsPrefs.autoLogStudySessions || t.timerSource != TimerSessionSource.MANUAL
            val tag = t.activeSubjectName ?: "Tagless"

            val updatedSubjectMap = if (shouldLog) {
                t.todaySubjectSeconds.toMutableMap().apply {
                    this[tag] = (this[tag] ?: 0) + loggedSec
                }
            } else {
                t.todaySubjectSeconds
            }

            val updatedLectureTracked = if (shouldLog && t.syncedLectureId != null) {
                val cur = t.lectureTrackedSeconds[t.syncedLectureId] ?: 0
                t.lectureTrackedSeconds + (t.syncedLectureId to (cur + loggedSec))
            } else {
                t.lectureTrackedSeconds
            }

            // Persist accumulated peer focus seconds on session commit and reset leaf offset
            val updatedGroups = if (peerOffset > 0) {
                t.groups.map { grp ->
                    if (grp.id != t.joinedGroupId) grp
                    else grp.copy(
                        members = grp.members.map { m ->
                            if (!m.isCurrentUser &&
                                (m.status == YptMemberStatus.FOCUSING || m.status == YptMemberStatus.IN_REVISION)
                            ) {
                                m.copy(todayFocusSeconds = m.todayFocusSeconds + peerOffset)
                            } else m
                        },
                    )
                }
            } else {
                t.groups
            }

            val updatedLogs = if (shouldLog) {
                val newEntry = StudySessionLogEntry(
                    id = "log_${System.currentTimeMillis()}",
                    subjectName = tag,
                    accentMood = t.activeSubjectMood,
                    syncedLectureId = t.syncedLectureId,
                    syncedLectureTitle = t.syncedLectureTitle,
                    durationSeconds = loggedSec,
                    modeLabel = if (t.timerSource != TimerSessionSource.MANUAL) {
                        "Auto Count-Up"
                    } else if (t.mode == StudyTimerMode.POMODORO) {
                        "Flip Pomodoro ${t.focusDurationMinutes}/${t.breakDurationMinutes}"
                    } else {
                        "Flip Stopwatch"
                    },
                    source = t.timerSource,
                    timestampLabel = "Just now",
                )
                (listOf(newEntry) + t.recentSessionLogs).take(16)
            } else {
                t.recentSessionLogs
            }

            val addedMin = (loggedSec / 60).coerceAtLeast(1)
            val updatedRawHistory = if (shouldLog) {
                t.rawDailyStudyHistory.mapIndexed { idx, pt ->
                    if (idx == t.rawDailyStudyHistory.lastIndex) {
                        pt.copy(totalMinutes = pt.totalMinutes + addedMin)
                    } else pt
                }
            } else {
                t.rawDailyStudyHistory
            }

            val updatedRag = if (shouldLog) {
                t.studyLogRag.copy(
                    past20DaysIndividualMinutes = updatedRawHistory,
                    totalLoggedSessions = t.studyLogRag.totalLoggedSessions + 1,
                    compactedSummary = "Logged ${formatDurationCompactHm(loggedSec)} ($tag) · Total today: ${formatDurationCompactHm(updatedSubjectMap.values.sum())}. " +
                        "Auto-optimized every 3 days (20d individual + 1m avg + 6m avg).",
                )
            } else {
                t.studyLogRag
            }

            val resetRemaining = (t.focusDurationMinutes * 60) + t.customDurationSecondsRemainder
            val returnToHome = t.isFullScreenHomeClockMode
            val nextTimer = t.copy(
                isRunning = false,
                isPaused = false,
                elapsedSeconds = 0,
                remainingSeconds = resetRemaining,
                completedCycles = if (t.timerSource == TimerSessionSource.MANUAL) t.completedCycles + 1 else t.completedCycles,
                timerSource = TimerSessionSource.MANUAL,
                isFullScreenHomeClockMode = false,
                userStatus = YptMemberStatus.IDLE,
                singleTimerLockNotice = null,
                todaySubjectSeconds = updatedSubjectMap,
                lectureTrackedSeconds = updatedLectureTracked,
                recentSessionLogs = updatedLogs,
                rawDailyStudyHistory = updatedRawHistory,
                studyLogRag = updatedRag,
                groups = updatedGroups,
            )
            syncClockTickFromTimerState(nextTimer, resetPeerOffset = true)
            state.copy(
                activeTab = if (returnToHome) WorkspaceTab.HOME else state.activeTab,
                studyTimerGroupState = nextTimer,
            )
        }
    }

    fun setSplitPosture(posture: SplitPosture) {
        _uiState.update { state ->
            state.copy(
                studyTimerGroupState = state.studyTimerGroupState.copy(splitPosture = posture),
            )
        }
    }

    fun toggleSplitView() {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val nextPosture = when (t.splitPosture) {
                SplitPosture.FULL_TIMER -> SplitPosture.BALANCED_SPLIT
                SplitPosture.FULL_GROUP -> SplitPosture.BALANCED_SPLIT
                else -> SplitPosture.FULL_TIMER
            }
            state.copy(
                studyTimerGroupState = t.copy(splitPosture = nextPosture),
            )
        }
    }

    fun inspectYptMember(memberId: String?) {
        _uiState.update { state ->
            state.copy(
                studyTimerGroupState = state.studyTimerGroupState.copy(inspectedMemberId = memberId),
            )
        }
    }

    fun sendSilentBoost(memberId: String) {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val current = t.silentBoostCounts[memberId] ?: 0
            state.copy(
                studyTimerGroupState = t.copy(
                    silentBoostCounts = t.silentBoostCounts + (memberId to (current + 1)),
                ),
            )
        }
    }

    fun openAllowedAppsSheet() {
        _uiState.update { state ->
            state.copy(studyTimerGroupState = state.studyTimerGroupState.copy(showAllowedAppsSheet = true))
        }
    }

    fun closeAllowedAppsSheet() {
        _uiState.update { state ->
            state.copy(studyTimerGroupState = state.studyTimerGroupState.copy(showAllowedAppsSheet = false))
        }
    }

    fun toggleAllowedApp(appId: String) {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            state.copy(
                studyTimerGroupState = t.copy(
                    allowedApps = t.allowedApps.map { app ->
                        if (app.id == appId) app.copy(isAllowed = !app.isAllowed) else app
                    },
                ),
            )
        }
    }

    fun setTimerSplitRatio(ratio: TimerSplitRatio) {
        _uiState.update { state ->
            state.copy(
                studyTimerGroupState = state.studyTimerGroupState.copy(splitRatio = ratio),
            )
        }
    }

    /** Legacy toggle kept for compatibility; routes cleanly to SplitPosture too. */
    fun toggleGroupStudySplit() {
        toggleSplitView()
    }

    fun openTimerStatsSheet() {
        _uiState.update { it.copy(studyTimerGroupState = it.studyTimerGroupState.copy(showStatsSheet = true)) }
    }

    fun closeTimerStatsSheet() {
        _uiState.update { it.copy(studyTimerGroupState = it.studyTimerGroupState.copy(showStatsSheet = false)) }
    }

    fun joinYptGroup(groupId: String) {
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val updatedGroups = t.groups.map { grp ->
                val withoutYou = grp.members.filterNot { it.isCurrentUser }
                if (grp.id == groupId) {
                    val youMember = YptGroupMember(
                        id = "mem_you",
                        displayName = "You (Scholar)",
                        handle = "@scholar_you",
                        status = t.userStatus,
                        subjectTag = t.activeSubjectName ?: "Tagless Focus",
                        chapterTag = t.syncedLectureTitle ?: t.userChapterTag,
                        todayFocusSeconds = t.todayTotalStudySeconds,
                        accentMood = t.activeSubjectMood,
                        isCurrentUser = true,
                    )
                    grp.copy(members = listOf(youMember) + withoutYou)
                } else {
                    grp.copy(members = withoutYou)
                }
            }
            state.copy(
                studyTimerGroupState = t.copy(
                    groups = updatedGroups,
                    joinedGroupId = groupId,
                ),
            )
        }
    }

    fun openCreateYptGroupDialog() {
        _uiState.update { it.copy(studyTimerGroupState = it.studyTimerGroupState.copy(showCreateGroupDialog = true)) }
    }

    fun closeCreateYptGroupDialog() {
        _uiState.update { it.copy(studyTimerGroupState = it.studyTimerGroupState.copy(showCreateGroupDialog = false)) }
    }

    fun createPublicYptGroup(name: String, category: String, targetHours: Int) {
        val newId = "grp_custom_${System.currentTimeMillis()}"
        _uiState.update { state ->
            val t = state.studyTimerGroupState
            val youMember = YptGroupMember(
                id = "mem_you",
                displayName = "You (Scholar)",
                handle = "@scholar_you",
                status = t.userStatus,
                subjectTag = t.activeSubjectName ?: "Tagless Focus",
                chapterTag = t.syncedLectureTitle ?: t.userChapterTag,
                todayFocusSeconds = t.todayTotalStudySeconds,
                accentMood = t.activeSubjectMood,
                isCurrentUser = true,
            )
            val newGroup = YptStudyGroup(
                id = newId,
                name = name,
                examCategory = category.uppercase(),
                goalSummary = "Public room · ${targetHours}h/day silent accountability",
                dailyTargetHours = targetHours,
                isPublic = true,
                members = listOf(youMember),
            )
            val cleanedOld = t.groups.map { g -> g.copy(members = g.members.filterNot { it.isCurrentUser }) }
            state.copy(
                studyTimerGroupState = t.copy(
                    groups = listOf(newGroup) + cleanedOld,
                    joinedGroupId = newId,
                    showCreateGroupDialog = false,
                ),
            )
        }
    }

    fun selectYptUserStatus(status: YptMemberStatus) {
        _uiState.update { state ->
            state.copy(
                studyTimerGroupState = state.studyTimerGroupState.copy(userStatus = status),
            )
        }
    }

    fun dismissSingleTimerLockNotice() {
        _uiState.update { state ->
            state.copy(
                studyTimerGroupState = state.studyTimerGroupState.copy(singleTimerLockNotice = null),
            )
        }
    }

    fun openVaultWhileTimerActive() {
        _uiState.update { state ->
            state.copy(
                activeTab = WorkspaceTab.VAULT,
                isSettingsOpen = false,
            )
        }
    }

    fun returnToActiveTimerFromVault() {
        _uiState.update { state ->
            state.copy(
                activeTab = WorkspaceTab.TIMER_GROUP,
                isSettingsOpen = false,
            )
        }
    }

    // --- Phase 1.6.3: Restructured Settings & Centralized RAG Hub Actions ---

    fun selectSettingsSection(section: SettingsSectionTab) {
        _uiState.update { state ->
            state.copy(
                settingsRagHubState = state.settingsRagHubState.copy(selectedSection = section),
            )
        }
    }

    fun openSettingsAtRagFile(ragId: AppRagFileId) {
        if (_uiState.value.studyTimerGroupState.isManualTimerLocked) return
        _uiState.update { state ->
            state.copy(
                isSettingsOpen = true,
                settingsRagHubState = state.settingsRagHubState.copy(
                    selectedSection = SettingsSectionTab.RAG_FILES_AI,
                    selectedRagId = ragId,
                ),
            )
        }
    }

    fun selectSettingsRagFile(ragId: AppRagFileId) {
        _uiState.update { state ->
            state.copy(
                settingsRagHubState = state.settingsRagHubState.copy(selectedRagId = ragId),
            )
        }
    }

    fun updateSettingsRagUserNote(note: String) {
        _uiState.update { state ->
            state.copy(
                settingsRagHubState = state.settingsRagHubState.copy(userNoteInput = note),
            )
        }
    }

    fun runSettingsRagAiOptimization(ragId: AppRagFileId) {
        _uiState.update { state ->
            val result = Phase163MockData.generateDataFirstOptimization(
                ragId = ragId,
                uiState = state,
                userNote = state.settingsRagHubState.userNoteInput,
            )
            state.copy(
                settingsRagHubState = state.settingsRagHubState.copy(
                    optimizationResults = state.settingsRagHubState.optimizationResults + (ragId to result),
                ),
            )
        }
    }

    // --- Layered Back Navigation ---

    fun navigateBackToHome() {
        if (_uiState.value.homeCommandState.activeDailyPage != null) {
            completeAutoStudyTimerIfRunning()
        }
        _uiState.update { state ->
            // Strict Once-Daily Gate: Back closes an active revision/flashcard deck back to the gate, never bypassing it
            if (state.onceDailyGateStage != OnceDailyGateStage.UNLOCKED_TODAY) {
                return@update if (state.homeCommandState.activeDailyPage != null) {
                    state.copy(
                        homeCommandState = state.homeCommandState.copy(
                            activeDailyPage = null,
                            isActiveFlashcardFlipped = false,
                        ),
                    )
                } else {
                    state
                }
            }
            // If manual timer is running and user is inside Vault, Back returns directly to Timer
            if (state.studyTimerGroupState.isManualTimerLocked && state.activeTab == WorkspaceTab.VAULT) {
                return@update state.copy(activeTab = WorkspaceTab.TIMER_GROUP)
            }
            when {
                state.settingsPrefs.showResetDemoConfirmDialog ->
                    state.copy(settingsPrefs = state.settingsPrefs.copy(showResetDemoConfirmDialog = false))
                state.isSettingsOpen && state.settingsPrefs.activeSettingsRoute != null ->
                    state.copy(settingsPrefs = state.settingsPrefs.copy(activeSettingsRoute = null))
                state.isSettingsOpen ->
                    state.copy(isSettingsOpen = false)
                state.homeClockTagPicker.isOpen ->
                    state.copy(homeClockTagPicker = state.homeClockTagPicker.copy(isOpen = false))
                state.homeCommandState.activeDailyPage != null ->
                    state.copy(homeCommandState = state.homeCommandState.copy(activeDailyPage = null, isActiveFlashcardFlipped = false))
                state.inspectSelection != null -> state.copy(inspectSelection = null)
                state.activeTab == WorkspaceTab.DAILY_PLANNER && state.standalonePlannerState.activeAppeal != null ->
                    state.copy(standalonePlannerState = state.standalonePlannerState.copy(activeAppeal = null))
                state.activeTab == WorkspaceTab.DAILY_PLANNER && state.standalonePlannerState.showSimulatedRagSheet ->
                    state.copy(standalonePlannerState = state.standalonePlannerState.copy(showSimulatedRagSheet = false))
                state.activeTab == WorkspaceTab.DAILY_PLANNER && state.standalonePlannerState.isAiSidePanelOpen ->
                    state.copy(standalonePlannerState = state.standalonePlannerState.copy(isAiSidePanelOpen = false))
                state.activeTab == WorkspaceTab.DAILY_PLANNER && state.standalonePlannerState.pendingGate != null ->
                    state.copy(standalonePlannerState = state.standalonePlannerState.copy(pendingGate = null))
                state.activeTab == WorkspaceTab.TIMER_GROUP && state.studyTimerGroupState.showAllowedAppsSheet ->
                    state.copy(studyTimerGroupState = state.studyTimerGroupState.copy(showAllowedAppsSheet = false))
                state.activeTab == WorkspaceTab.TIMER_GROUP && state.studyTimerGroupState.inspectedMemberId != null ->
                    state.copy(studyTimerGroupState = state.studyTimerGroupState.copy(inspectedMemberId = null))
                state.activeTab == WorkspaceTab.TIMER_GROUP && state.studyTimerGroupState.showStatsSheet ->
                    state.copy(studyTimerGroupState = state.studyTimerGroupState.copy(showStatsSheet = false))
                state.activeTab == WorkspaceTab.TIMER_GROUP && state.studyTimerGroupState.showStartTagDialog ->
                    state.copy(studyTimerGroupState = state.studyTimerGroupState.copy(showStartTagDialog = false))
                state.activeTab == WorkspaceTab.TIMER_GROUP && state.studyTimerGroupState.showCreateGroupDialog ->
                    state.copy(studyTimerGroupState = state.studyTimerGroupState.copy(showCreateGroupDialog = false))
                state.activeTab == WorkspaceTab.AI_TUTOR && state.grokTutorState.viewerState.isFullModalOpen ->
                    state.copy(grokTutorState = state.grokTutorState.copy(viewerState = DiagramViewerState()))
                state.activeTab == WorkspaceTab.AI_TUTOR && state.grokTutorState.viewerState.isSplitScreen ->
                    state.copy(grokTutorState = state.grokTutorState.copy(viewerState = DiagramViewerState()))
                state.activeTab == WorkspaceTab.AI_TUTOR && state.grokTutorState.isChapterPickerOpen ->
                    state.copy(grokTutorState = state.grokTutorState.copy(isChapterPickerOpen = false))
                state.activeTab == WorkspaceTab.AI_TUTOR && state.grokTutorState.isRagIndexDialogOpen ->
                    state.copy(grokTutorState = state.grokTutorState.copy(isRagIndexDialogOpen = false))
                state.activeTab == WorkspaceTab.AI_TUTOR && state.grokTutorState.isSidebarExpanded ->
                    state.copy(grokTutorState = state.grokTutorState.copy(isSidebarExpanded = false))
                state.activeTab == WorkspaceTab.QUIZZES && state.pwQuizArenaState.pendingModeGateChapterId != null ->
                    state.copy(pwQuizArenaState = state.pwQuizArenaState.copy(pendingModeGateChapterId = null, pendingModeGateSubjectId = null))
                state.activeTab == WorkspaceTab.QUIZZES && state.pwQuizArenaState.activeSession?.isPaletteOpen == true ->
                    state.copy(
                        pwQuizArenaState = state.pwQuizArenaState.copy(
                            activeSession = state.pwQuizArenaState.activeSession.copy(isPaletteOpen = false),
                        ),
                    )
                state.activeTab == WorkspaceTab.QUIZZES && state.pwQuizArenaState.activeSession != null -> {
                    examTimerJob?.cancel()
                    state.copy(pwQuizArenaState = state.pwQuizArenaState.copy(activeSession = null))
                }
                state.activeTab == WorkspaceTab.QUIZZES && state.pwQuizArenaState.selectedSubjectId != null ->
                    state.copy(pwQuizArenaState = state.pwQuizArenaState.copy(selectedSubjectId = null))
                state.activeTab == WorkspaceTab.BATCHES && state.batchesState.activeCrudDialog != null ->
                    state.copy(batchesState = state.batchesState.copy(activeCrudDialog = null))
                state.activeTab == WorkspaceTab.BATCHES && state.batchesState.isBuilderOpen ->
                    state.copy(batchesState = state.batchesState.copy(isBuilderOpen = false))
                state.activeTab == WorkspaceTab.VAULT && state.pwVaultState.isCommandPaletteOpen ->
                    state.copy(pwVaultState = state.pwVaultState.copy(isCommandPaletteOpen = false))
                state.activeTab == WorkspaceTab.VAULT && state.pwVaultState.selectedLectureId != null ->
                    state.copy(pwVaultState = state.pwVaultState.copy(selectedLectureId = null))
                state.activeTab == WorkspaceTab.VAULT && state.pwVaultState.selectedChapterId != null ->
                    state.copy(pwVaultState = state.pwVaultState.copy(selectedChapterId = null))
                state.activeTab == WorkspaceTab.VAULT && state.pwVaultState.selectedSubjectId != null ->
                    state.copy(pwVaultState = state.pwVaultState.copy(selectedSubjectId = null))
                state.activeTab == WorkspaceTab.VAULT && state.pwVaultState.activeSubView != VaultCategorySubView.HIERARCHY_BROWSE ->
                    state.copy(pwVaultState = state.pwVaultState.copy(activeSubView = VaultCategorySubView.HIERARCHY_BROWSE))
                state.activeTab != WorkspaceTab.HOME -> state.copy(activeTab = WorkspaceTab.HOME)
                else -> state
            }
        }
    }

    private fun createInitialMockState(): WorkspaceUiState {
        val brief = DailyRevisionBrief(
            headline = "Yesterday's Physics & Biology Synthesis",
            summary = "Distilled from Gauss's Law & Flux and DNA Replication notes logged yesterday. Ready for active recall checks and rapid diagram review.",
            sourceSubjects = listOf(
                "Physics · Gauss's Law" to AccentMood.CYAN,
                "Biology · DNA Replication" to AccentMood.EMERALD,
            ),
            estimatedMinutes = 18,
            checkCount = 12,
            targetRetentionPercent = 94,
            focusPoints = listOf(
                "Electric flux symmetry across hollow vs. solid conducting spheres",
                "Leading vs. lagging strand polarity and Okazaki fragment ligation",
                "3 high-yield recall traps flagged from yesterday's practice log",
            ),
        )

        val subjects = listOf(
            SubjectMastery(
                id = "physics",
                name = "Physics",
                accentMood = AccentMood.CYAN,
                masteryPercent = 84,
                chaptersCompleted = 11,
                totalChapters = 14,
                weeklyDelta = "+4.2%",
                activeChapter = "Electrostatics & Flux",
                focusNote = "Strong conceptual accuracy on Gaussian surfaces; reinforce shell field discontinuity graphs.",
                keyConcepts = listOf(
                    "Gauss's Law in symmetric charge distributions",
                    "Equipotential surfaces & potential gradient",
                    "Dielectric slab capacitance boundary shifts",
                ),
            ),
            SubjectMastery(
                id = "chemistry",
                name = "Chemistry",
                accentMood = AccentMood.VIOLET,
                masteryPercent = 71,
                chaptersCompleted = 9,
                totalChapters = 13,
                weeklyDelta = "+2.8%",
                activeChapter = "Chemical Kinetics",
                focusNote = "First-order half-life derivations are crisp; schedule x-3 drills on Arrhenius slope conversions.",
                keyConcepts = listOf(
                    "Pseudo first-order reaction approximations",
                    "Arrhenius activation energy & temperature plots",
                    "Collision theory steric factor interpretation",
                ),
            ),
            SubjectMastery(
                id = "biology",
                name = "Biology",
                accentMood = AccentMood.EMERALD,
                masteryPercent = 92,
                chaptersCompleted = 14,
                totalChapters = 16,
                weeklyDelta = "+5.6%",
                activeChapter = "Molecular Inheritance",
                focusNote = "Highest retention streak this week across enzymatic machinery and replication forks.",
                keyConcepts = listOf(
                    "DNA Polymerase III 5'->3' synthesis polarity",
                    "Meselson-Stahl semi-conservative density proof",
                    "Lac operon inducible regulation checkpoints",
                ),
            ),
            SubjectMastery(
                id = "maths",
                name = "Maths",
                accentMood = AccentMood.AMBER,
                masteryPercent = 66,
                chaptersCompleted = 8,
                totalChapters = 13,
                weeklyDelta = "+1.9%",
                activeChapter = "Definite Integration",
                focusNote = "Queued for weekend hard-topic consolidation on Leibniz rule and symmetric limit reductions.",
                keyConcepts = listOf(
                    "King's Property limit symmetry reductions",
                    "Newton-Leibniz differentiation under integral sign",
                    "Walli's formula & periodic function integrals",
                ),
            ),
        )

        val yesterdayTopics = listOf(
            LoggedTopic(
                id = "topic_phys_gauss",
                subjectName = "Physics",
                accentMood = AccentMood.CYAN,
                chapterTitle = "Gauss's Law & Electric Flux",
                subtopicSummary = "Spherical shells, infinite line charge & symmetry proofs",
                durationMinutes = 52,
                confidenceLabel = "Solid",
                loggedTimeLabel = "Yesterday · 19:40",
                keyTakeaways = listOf(
                    "Enclosed charge solely governs net outward flux through any closed surface",
                    "Field inside a uniformly charged hollow shell vanishes identically",
                ),
            ),
            LoggedTopic(
                id = "topic_bio_dna",
                subjectName = "Biology",
                accentMood = AccentMood.EMERALD,
                chapterTitle = "DNA Replication Fork",
                subtopicSummary = "Helicase unwinding, RNA primase & Okazaki ligation",
                durationMinutes = 44,
                confidenceLabel = "High",
                loggedTimeLabel = "Yesterday · 17:15",
                keyTakeaways = listOf(
                    "Replication proceeds bidirectionally from Ori with continuous leading synthesis",
                    "DNA Ligase seals phosphodiester nicks between lagging-strand fragments",
                ),
            ),
            LoggedTopic(
                id = "topic_chem_kinetics",
                subjectName = "Chemistry",
                accentMood = AccentMood.VIOLET,
                chapterTitle = "Arrhenius & Activation Energy",
                subtopicSummary = "Logarithmic slope plots & catalyst barrier shifts",
                durationMinutes = 36,
                confidenceLabel = "Review",
                loggedTimeLabel = "Yesterday · 14:20",
                keyTakeaways = listOf(
                    "Slope of ln(k) vs 1/T directly yields -Ea/R across temperature ranges",
                    "Catalysts lower activation threshold without altering net enthalpy",
                ),
            ),
            LoggedTopic(
                id = "topic_math_int",
                subjectName = "Maths",
                accentMood = AccentMood.AMBER,
                chapterTitle = "Definite Integral Symmetry",
                subtopicSummary = "King's Property & trigonometric limit pairing",
                durationMinutes = 48,
                confidenceLabel = "Hard",
                loggedTimeLabel = "Yesterday · 11:05",
                keyTakeaways = listOf(
                    "Substitute x -> (a + b - x) and sum paired integrals to collapse denominators",
                    "Check even/odd parity before splitting symmetric [-a, a] domains",
                ),
            ),
        )

        val spacedReviews = listOf(
            SpacedReviewItem(
                id = "rev_x1_gauss",
                subjectName = "Physics",
                accentMood = AccentMood.CYAN,
                topicTitle = "Gaussian Surface Flux Traps",
                intervalBadge = "x-1",
                dueLabel = "Today · 18:00",
                cardCount = 14,
                retentionPercent = 82,
                reviewNotes = listOf(
                    "First 24-hour consolidation pass from yesterday's Electrostatics session",
                    "Includes 4 conceptual boundary-case diagram recalls",
                ),
            ),
            SpacedReviewItem(
                id = "rev_x1_dna",
                subjectName = "Biology",
                accentMood = AccentMood.EMERALD,
                topicTitle = "Replication Enzyme Sequence",
                intervalBadge = "x-1",
                dueLabel = "Today · 19:30",
                cardCount = 10,
                retentionPercent = 91,
                reviewNotes = listOf(
                    "Rapid 24-hour enzyme role verification before moving to transcription",
                    "High retention confidence; estimated 6 minutes",
                ),
            ),
            SpacedReviewItem(
                id = "rev_x3_kinetics",
                subjectName = "Chemistry",
                accentMood = AccentMood.VIOLET,
                topicTitle = "Order of Reaction Half-Lives",
                intervalBadge = "x-3",
                dueLabel = "Tomorrow · 09:00",
                cardCount = 16,
                retentionPercent = 69,
                reviewNotes = listOf(
                    "Day-3 spaced recall checkpoint covering zero, first, and second-order curves",
                    "2 calculation mistakes tagged for Mistake Bank preview",
                ),
            ),
            SpacedReviewItem(
                id = "rev_wknd_maths",
                subjectName = "Maths",
                accentMood = AccentMood.AMBER,
                topicTitle = "Leibniz Rule & Hard Integrals",
                intervalBadge = "Weekend Hard",
                dueLabel = "Sat · 10:00",
                cardCount = 18,
                retentionPercent = 58,
                reviewNotes = listOf(
                    "Scheduled weekend deep-consolidation block for low-confidence derivations",
                    "Paired with step-by-step limit substitution prompts",
                ),
            ),
        )

        val initialPwSubjectsByBatch = Phase161MockData.createPwVaultSubjectsByBatch()
        val initialBatches = Phase12MockData.createInitialBatches().map { baseBatch ->
            val vaultSubjects = initialPwSubjectsByBatch[baseBatch.id]
            if (vaultSubjects != null) {
                baseBatch.copy(subjects = buildBatchSubjectsFromVault(vaultSubjects))
            } else {
                baseBatch
            }
        }
        val firstBatch = initialBatches.first()
        val initialRevisionSheets = Phase13MockData.createRevisionSheets()
        val initialQuizQuestions = Phase13MockData.createQuizQuestions()
        val defaultQuizSubject = Phase13MockData.SUBJECT_PHYSICS_ID
        val firstPwSubject = initialPwSubjectsByBatch[firstBatch.id]?.firstOrNull()
        val firstPwChapter = firstPwSubject?.chapters?.firstOrNull()

        return WorkspaceUiState(
            activeTab = WorkspaceTab.HOME,
            accentMood = AccentMood.CYAN,
            focusMode = FocusMode.AI_READY,
            streakDays = 14,
            primaryBatchId = firstBatch.id,
            revisionBrief = brief,
            subjects = subjects,
            yesterdayTopics = yesterdayTopics,
            spacedReviews = spacedReviews,
            inspectSelection = null,
            homeCommandState = HomeCommandState(
                todayRevisionCompleted = false,
                todayFlashcardsCompleted = false,
                activeDailyPage = null,
                todayRevisionTakeaways = Phase161MockData.createYesterdayRevisionTakeaways(),
                todayFlashcards = Phase161MockData.createYesterdayFlashcards(),
            ),
            batchesState = BatchesUiState(
                batches = initialBatches,
                selectedBatchId = firstBatch.id,
                expandedSubjectId = firstBatch.subjects.firstOrNull()?.id,
                expandedChapterId = firstBatch.subjects.firstOrNull()?.chapters?.firstOrNull()?.id,
                isBuilderOpen = false,
            ),
            vaultState = VaultUiState(
                materials = Phase12MockData.createInitialVaultMaterials(),
                previewedMaterialId = "mat_phys_gauss_pdf",
            ),
            pwVaultState = PwVaultUiState(
                subjectsByBatch = initialPwSubjectsByBatch,
                selectedBatchId = firstBatch.id,
                expandedFlashcardChapterId = firstPwChapter?.id,
                previewFlashcardId = firstPwChapter?.lectures?.firstOrNull()?.flashcardDeck?.firstOrNull()?.id,
                selectedRevisionSubjectId = firstPwSubject?.id,
                recentNotesLectureIds = listOf("lec_phys_04", "lec_chem_03"),
                recentFlashcardLectureIds = listOf("lec_phys_04", "lec_chem_03"),
                recentRevisionLectureIds = listOf("lec_phys_04", "lec_chem_03"),
            ),
            revisionQuizState = RevisionQuizUiState(
                activeMode = RevisionQuizTabMode.REVISION_NOTES,
                revisionSheets = initialRevisionSheets,
                compoundMixSheet = Phase13MockData.createCompoundMixSheet(),
                selectedRevisionSubjectId = Phase13MockData.SUBJECT_PHYSICS_ID,
                isCompoundMixEnabled = false,
                showDiagramLabels = true,
                allQuestions = initialQuizQuestions,
                quizMode = QuizMode.NORMAL,
                selectedQuizSubjectId = defaultQuizSubject,
                activeQuestionIds = Phase13MockData.questionIdsForSubject(
                    initialQuizQuestions,
                    defaultQuizSubject,
                ),
            ),
            flashcardsState = FlashcardsMistakesUiState(
                activeMode = FlashcardHubMode.FLASHCARD_DECK,
                allCards = Phase14MockData.createInitialFlashcards(),
                activeBucket = SpacedIntervalBucket.TODAY_X1,
                mistakes = Phase14MockData.createInitialMistakes(),
                selectedMistakeId = Phase14MockData.createInitialMistakes().firstOrNull()?.id,
            ),
            tutorPlannerState = TutorPlannerUiState(
                activeMode = TutorPlannerMode.AI_TUTOR,
                isCoPlanSplitEnabled = false,
                chapters = Phase15MockData.createChapters(),
                selectedChapterId = Phase15MockData.createChapters().first().id,
                messagesByChapter = Phase15MockData.createInitialMessages(),
                blocks = Phase15MockData.createInitialPlannerBlocks(),
            ),
            grokTutorState = GrokTutorUiState(
                sessions = Phase162MockData.initialTutorSessions(),
                activeSessionId = null,
                draftBatchId = firstBatch.id,
                draftLinkedChapterIds = emptyList(),
                isSidebarExpanded = false,
                diagramCatalog = Phase162MockData.initialDiagramCatalog(),
            ),
            pwQuizArenaState = PwQuizArenaUiState(
                selectedBatchId = firstBatch.id,
                recentAttempts = Phase162MockData.initialRecentQuizAttempts(),
            ),
            standalonePlannerState = Phase163MockData.createInitialPlannerState(),
            studyTimerGroupState = Phase163MockData.createInitialTimerGroupState(),
            settingsRagHubState = Phase163MockData.createInitialSettingsRagHubState(),
            onceDailyGateStage = if (isDailyGateCompletedToday()) {
                OnceDailyGateStage.UNLOCKED_TODAY
            } else {
                OnceDailyGateStage.GATE_LOCKED
            },
        )
    }
}
