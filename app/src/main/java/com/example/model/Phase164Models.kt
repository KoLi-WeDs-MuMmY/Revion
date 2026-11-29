package com.example.model

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentMood
import com.example.ui.theme.AppThemeId

// ─────────────────────────────────────────────────────────────────────────────
// Phase 1.6.4 + 1.7.0 — Anti-Lag Leaf Clock Tick Stream, All 6 Clock Themes,
// Branched Settings, Once-Daily Gate, Node-Timeline Planner & AI Edit Proposals
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Isolated 1-second tick snapshot emitted on a dedicated StateFlow<LiveClockTick>
 * in WorkspaceViewModel so root layouts, Navigation Rail, and non-clock cards
 * NEVER recompose on timer ticks.
 */
@Immutable
data class LiveClockTick(
    val elapsedSeconds: Int = 0,
    val remainingSeconds: Int = 50 * 60,
    val peerElapsedOffsetSeconds: Int = 0,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val mode: StudyTimerMode = StudyTimerMode.POMODORO,
    val pomodoroPhase: PomodoroPhase = PomodoroPhase.FOCUS,
    val focusDurationMinutes: Int = 50,
    val breakDurationMinutes: Int = 10,
    val timerSource: TimerSessionSource = TimerSessionSource.MANUAL,
) {
    val isActiveSession: Boolean get() = isRunning || isPaused

    val displaySeconds: Int
        get() = if (mode == StudyTimerMode.POMODORO && timerSource == TimerSessionSource.MANUAL) {
            remainingSeconds.coerceAtLeast(0)
        } else {
            elapsedSeconds.coerceAtLeast(0)
        }

    val pomodoroProgress: Float
        get() {
            val totalSec = (if (pomodoroPhase == PomodoroPhase.FOCUS) focusDurationMinutes else breakDurationMinutes)
                .coerceAtLeast(1) * 60
            return (1f - (remainingSeconds.toFloat() / totalSec.toFloat())).coerceIn(0f, 1f)
        }
}

@Immutable
data class ClockThemePalette(
    val housingBackground: Color,
    val housingBorder: Color,
    val topHalfSurface: Color,
    val bottomHalfSurface: Color,
    val tileBorder: Color,
    val creaseLine: Color,
    val hingeNotch: Color,
    val digitInk: Color,
    val subLabelInk: Color,
    val accentColor: Color,
)

/**
 * All 6 Clock Themes from ClockThemes.pdf + Update.pdf + Attached References:
 * - Paired automatically when changing Workspace Theme (user can override anytime in Settings -> Clock Theme).
 */
enum class ClockThemeId(
    val id: String,
    val label: String,
    val subtitle: String,
    val pairedThemeLabel: String,
    val palette: ClockThemePalette,
) {
    GROK_BOT_ORB(
        id = "grok_bot_orb",
        label = "Grok Bot Orb",
        subtitle = "Obsidian glow backdrop & expressive animated Grok Bot character",
        pairedThemeLabel = "Grok Black",
        palette = ClockThemePalette(
            housingBackground = Color(0xFF07070A),
            housingBorder = Color(0xFF262630),
            topHalfSurface = Color(0xFF15151C),
            bottomHalfSurface = Color(0xFF101016),
            tileBorder = Color(0xFF2C2C38),
            creaseLine = Color(0xFF050507),
            hingeNotch = Color(0xFF424252),
            digitInk = Color(0xFFF8F9FA),
            subLabelInk = Color(0xFF9EA0B0),
            accentColor = Color(0xFFE4E6F2),
        ),
    ),
    TWILIGHT_SANCTUARY_ANALOG(
        id = "twilight_sanctuary_analog",
        label = "Sanctuary Analog",
        subtitle = "Soft warm ivory analog chronometer dial & coral Begin Flow pill",
        pairedThemeLabel = "Claude Editorial",
        palette = ClockThemePalette(
            housingBackground = Color(0xFF141110),
            housingBorder = Color(0xFF3A2D26),
            topHalfSurface = Color(0xFFF3ECE6),
            bottomHalfSurface = Color(0xFFEAE1DA),
            tileBorder = Color(0xFF4A3A32),
            creaseLine = Color(0xFF120F0E),
            hingeNotch = Color(0xFF6B5347),
            digitInk = Color(0xFFF8F2EA),
            subLabelInk = Color(0xFFCBBBA9),
            accentColor = Color(0xFFE8643B),
        ),
    ),
    WARM_CORAL_RING(
        id = "warm_coral_ring",
        label = "Coral Focus Ring",
        subtitle = "Warm cream studio dial, radiant coral ring & scalloped dock",
        pairedThemeLabel = "Paper Light",
        palette = ClockThemePalette(
            housingBackground = Color(0xFFFAF6F1),
            housingBorder = Color(0xFFE4D8CA),
            topHalfSurface = Color(0xFF231F20),
            bottomHalfSurface = Color(0xFF1A1718),
            tileBorder = Color(0xFFE4D8CA),
            creaseLine = Color(0xFFE8643B),
            hingeNotch = Color(0xFFD6532D),
            digitInk = Color(0xFFFFFFFF),
            subLabelInk = Color(0xFF7B6F66),
            accentColor = Color(0xFFE8643B),
        ),
    ),
    CLASSIC_SPLIT_FLIP(
        id = "classic_split_flip",
        label = "Classic 3D Flip",
        subtitle = "Matte charcoal split-flaps, razor-thin crease & true 3D flip",
        pairedThemeLabel = "Slate",
        palette = ClockThemePalette(
            housingBackground = Color(0xFF000000),
            housingBorder = Color(0xFF222429),
            topHalfSurface = Color(0xFF1D1D20),
            bottomHalfSurface = Color(0xFF1A1A1D),
            tileBorder = Color(0xFF2B2C32),
            creaseLine = Color(0xFF000000),
            hingeNotch = Color(0xFF3A3C44),
            digitInk = Color(0xFFDCDDE2),
            subLabelInk = Color(0xFF8C8E98),
            accentColor = Color(0xFF7CC4FA),
        ),
    ),
    AMOLED_ZEN_HALO(
        id = "amoled_zen_halo",
        label = "AMOLED Zen Halo",
        subtitle = "Pure dark dot-grid canvas & luminous segmented rose-violet halo",
        pairedThemeLabel = "Nebula",
        palette = ClockThemePalette(
            housingBackground = Color(0xFF040308),
            housingBorder = Color(0xFF281D3D),
            topHalfSurface = Color(0xFF140F22),
            bottomHalfSurface = Color(0xFF0E0A1A),
            tileBorder = Color(0xFF342450),
            creaseLine = Color(0xFF05030A),
            hingeNotch = Color(0xFF5A3F87),
            digitInk = Color(0xFFF6F2FF),
            subLabelInk = Color(0xFFA794CC),
            accentColor = Color(0xFFE8799B),
        ),
    ),
    HARDWARE_RADIO_U2(
        id = "hardware_radio_u2",
        label = "Radio Tube U2",
        subtitle = "Matte MINICOMP U2 hardware chassis, amber VU needle & rotary dials",
        pairedThemeLabel = "Home Signature",
        palette = ClockThemePalette(
            housingBackground = Color(0xFFDADDE1),
            housingBorder = Color(0xFFB5BAC2),
            topHalfSurface = Color(0xFF1C130C),
            bottomHalfSurface = Color(0xFF130B06),
            tileBorder = Color(0xFF9EA5AF),
            creaseLine = Color(0xFF2C180B),
            hingeNotch = Color(0xFF8E95A0),
            digitInk = Color(0xFFFFE7C2),
            subLabelInk = Color(0xFF474C54),
            accentColor = Color(0xFFFF661A),
        ),
    );

    companion object {
        fun defaultForAppTheme(theme: AppThemeId): ClockThemeId = when (theme) {
            AppThemeId.GROK_BLACK -> GROK_BOT_ORB
            AppThemeId.CLAUDE_EDITORIAL -> TWILIGHT_SANCTUARY_ANALOG
            AppThemeId.PAPER_LIGHT -> WARM_CORAL_RING
            AppThemeId.SLATE -> CLASSIC_SPLIT_FLIP
            AppThemeId.NEBULA -> AMOLED_ZEN_HALO
        }
    }
}

enum class MotionIntensity(
    val label: String,
    val subtitle: String,
    val dampingRatio: Float,
    val stiffness: Float,
) {
    CRISP("Crisp", "Snappy mechanical springs (recommended)", 0.84f, 420f),
    GENTLE("Gentle", "Softer relaxed spatial glide", 0.90f, 280f),
    REDUCED("Reduced", "Minimal motion for battery & focus", 1.0f, 900f);

    fun <T> springSpec(): SpringSpec<T> = spring(
        dampingRatio = dampingRatio,
        stiffness = stiffness,
    )
}

enum class LayoutDensityMode(val label: String, val subtitle: String) {
    ADAPTIVE_AUTO("Auto 16:9 / 9:16", "Switches automatically with screen orientation"),
    COMPACT_FOCUS("Compact Focus", "Tighter card spacing for more visible syllabus"),
}

enum class SubjectIndicatorStyle(val label: String, val subtitle: String) {
    DOT_PILL("Dot + Pill", "Color dot paired with soft subject tag"),
    LEFT_BAR("Left Accent Bar", "Subtle vertical stripe along subject rows"),
    MINIMAL_DOT("Minimal Dot", "Quiet 6dp mineral dot only"),
}

/**
 * 1.7.0 Branched Settings Directory Routes (Update.pdf p. 4).
 */
enum class SettingsCategoryRoute(
    val title: String,
    val subtitle: String,
) {
    APPEARANCE("Appearance", "5 XML workspace themes, 3D depth, accents & motion"),
    CLOCK_THEME("Clock Theme", "All 6 live clock instruments & auto theme-pairing"),
    LAYOUT_BEHAVIOUR("Layout Behaviour", "16:9 landscape rail, 9:16 floating pill dock & density"),
    STUDY_TIMER("Study & Timer", "Focus/break defaults, auto-log & subject indicators"),
    PLANNER_RAG("Planner & RAG", "AI Daily Planner governance, edit cap & simulated RAGs"),
    DATA_APP_INFO("Data & App Info", "Replay daily check-in, reset demo state & build 1.7.0"),
}

/**
 * 1.7.0 Strict Once-Daily Opening Gate progression (Update.pdf p. 1).
 */
enum class OnceDailyGateStage {
    /** Locked until both Today's Revision and Today's Flashcards are completed today. */
    GATE_LOCKED,
    /** Celebratory animated improvements summary shown immediately after completing both. */
    IMPROVEMENTS_SUMMARY,
    /** Unlocked for the rest of today — full Real Home & workspace accessible. */
    UNLOCKED_TODAY,
}

@Immutable
data class AppSettingsPreferences(
    val clockTheme: ClockThemeId = ClockThemeId.GROK_BOT_ORB,
    val autoPairClockWithTheme: Boolean = true,
    val motionIntensity: MotionIntensity = MotionIntensity.CRISP,
    val layoutDensity: LayoutDensityMode = LayoutDensityMode.ADAPTIVE_AUTO,
    val defaultFocusMinutes: Int = 50,
    val defaultBreakMinutes: Int = 10,
    val autoLogStudySessions: Boolean = true,
    val subjectIndicatorStyle: SubjectIndicatorStyle = SubjectIndicatorStyle.DOT_PILL,
    val manualTaskEditCap: Int = 3,
    val showResetDemoConfirmDialog: Boolean = false,
    val activeSettingsRoute: SettingsCategoryRoute? = null,
)

// ─────────────────────────────────────────────────────────────────────────────
// Home Clock Cascading Tag Picker (Batch -> Subject -> Chapter -> Lecture)
// ─────────────────────────────────────────────────────────────────────────────

@Immutable
data class HomeClockTagPickerState(
    val isOpen: Boolean = false,
    val launchFullScreenOnConfirm: Boolean = false,
    val selectedBatchId: String = "batch_jee_2026",
    val selectedSubjectId: String? = null,
    val selectedChapterId: String? = null,
    val selectedLectureId: String? = null,
)

// ─────────────────────────────────────────────────────────────────────────────
// Zero-Ratio Smooth Split Postures & Authentic YPT Allowed Apps
// ─────────────────────────────────────────────────────────────────────────────

enum class SplitPosture(val timerFraction: Float, val semanticLabel: String) {
    FULL_TIMER(1.0f, "Timer Focus"),
    WIDE_TIMER(0.72f, "Wide Timer"),
    BALANCED_SPLIT(0.50f, "Split View"),
    WIDE_GROUP(0.28f, "Wide Group"),
    FULL_GROUP(0.0f, "Group Room");

    val isSplitActive: Boolean get() = this != FULL_TIMER && this != FULL_GROUP

    companion object {
        fun nearestTo(fraction: Float): SplitPosture {
            val clamped = fraction.coerceIn(0f, 1f)
            return entries.minBy { kotlin.math.abs(it.timerFraction - clamped) }
        }
    }
}

@Immutable
data class YptAllowedApp(
    val id: String,
    val name: String,
    val category: String,
    val iconKey: String,
    val isAllowed: Boolean = true,
)

// ─────────────────────────────────────────────────────────────────────────────
// Materialized Daily Planner — Heatmap, Appeals, 3-Edit Tasks & AI Proposals
// ─────────────────────────────────────────────────────────────────────────────

@Immutable
data class PlannerHeatmapDay(
    val dayIndex: Int,
    val shortDate: String,
    val studyHours: Float,
    val taskCompletionPercent: Int,
    /** 0 = rest, 1 = light, 2 = steady, 3 = strong, 4 = peak */
    val intensityLevel: Int,
)

enum class PlannerAppealOutcome(val label: String) {
    PENDING("Ready to Submit"),
    APPROVED_UPDATED("Approved & Updated"),
    DECLINED("Declined by AI"),
}

@Immutable
data class PlannerAppealRequest(
    val blockId: String,
    val blockTitle: String,
    val blockSubject: String,
    val blockTimeWindow: String,
    val blockDurationMinutes: Int,
    val selectedPresetReason: String = "Need lighter load in this slot",
    val customReason: String = "",
    val outcome: PlannerAppealOutcome = PlannerAppealOutcome.PENDING,
    val aiVerdictTitle: String = "",
    val aiVerdictExplanation: String = "",
    val updatedTimeWindow: String? = null,
    val updatedDurationMinutes: Int? = null,
)

@Immutable
data class PlannerUserTask(
    val id: String,
    val title: String,
    val subjectName: String,
    val accentMood: AccentMood,
    val slottedTimeWindow: String,
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val aiSlotNote: String = "AI-slotted inside peak window",
    val editCount: Int = 0,
)

enum class PlannerAiProposalStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
}

@Immutable
data class PlannerAiScheduleProposal(
    val id: String,
    val targetBlockId: String? = null,
    val summaryTitle: String,
    val proposedTimeWindow: String,
    val proposedDurationMinutes: Int,
    val proposedSubject: String,
    val rationale: String,
    val status: PlannerAiProposalStatus = PlannerAiProposalStatus.PENDING,
)

@Immutable
data class PlannerAiSideMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val tagLabel: String,
    val proposal: PlannerAiScheduleProposal? = null,
)
