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
        label = "Grok Bot V3.8",
        subtitle = "Obsidian starfield, dual cyan orbital rings & blinking Grok visor",
        pairedThemeLabel = "Grok Black",
        palette = ClockThemePalette(
            housingBackground = Color(0xFF07090E),
            housingBorder = Color(0xFF1F2B3D),
            topHalfSurface = Color(0xFF101624),
            bottomHalfSurface = Color(0xFF0A0F1A),
            tileBorder = Color(0xFF26354C),
            creaseLine = Color(0xFF04060A),
            hingeNotch = Color(0xFF38BDF8),
            digitInk = Color(0xFFF8FAFC),
            subLabelInk = Color(0xFF94A3B8),
            accentColor = Color(0xFF38BDF8),
        ),
    ),
    TWILIGHT_SANCTUARY_ANALOG(
        id = "twilight_sanctuary_analog",
        label = "Sanctuary Analog",
        subtitle = "Ivory enamel chronometer, Roman numerals & sweeping terracotta blade",
        pairedThemeLabel = "Claude Editorial",
        palette = ClockThemePalette(
            housingBackground = Color(0xFF14100E),
            housingBorder = Color(0xFF3E2E26),
            topHalfSurface = Color(0xFFF5EFEB),
            bottomHalfSurface = Color(0xFFEAE0D7),
            tileBorder = Color(0xFF533F34),
            creaseLine = Color(0xFF120E0C),
            hingeNotch = Color(0xFF8C6B57),
            digitInk = Color(0xFFF8F2EA),
            subLabelInk = Color(0xFFCBBBA9),
            accentColor = Color(0xFFE8643B),
        ),
    ),
    WARM_CORAL_RING(
        id = "warm_coral_ring",
        label = "Kinetic Bauhaus",
        subtitle = "Warm studio ceramic bezel, 24 orbital pips & recessed dark CRT",
        pairedThemeLabel = "Paper Light",
        palette = ClockThemePalette(
            housingBackground = Color(0xFFF7F0E8),
            housingBorder = Color(0xFFE4D5C5),
            topHalfSurface = Color(0xFF1E1C1A),
            bottomHalfSurface = Color(0xFF161413),
            tileBorder = Color(0xFFE2D3C2),
            creaseLine = Color(0xFFFF5A1F),
            hingeNotch = Color(0xFFD94A17),
            digitInk = Color(0xFFFFFFFF),
            subLabelInk = Color(0xFF7B6B5F),
            accentColor = Color(0xFFFF5A1F),
        ),
    ),
    QUANT_SYNAPSE_LENS(
        id = "quant_synapse_lens",
        label = "Quant Synapse V4",
        subtitle = "Machined titanium cybernetic lens, cyan-orange arc & quantum void",
        pairedThemeLabel = "Nebula",
        palette = ClockThemePalette(
            housingBackground = Color(0xFF060812),
            housingBorder = Color(0xFF222D48),
            topHalfSurface = Color(0xFF111626),
            bottomHalfSurface = Color(0xFF0A0E1B),
            tileBorder = Color(0xFF2B3A5C),
            creaseLine = Color(0xFF04060D),
            hingeNotch = Color(0xFF38BDF8),
            digitInk = Color(0xFFF8FAFC),
            subLabelInk = Color(0xFF93A4C3),
            accentColor = Color(0xFFFF7A00),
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
        pairedThemeLabel = "Minimalist",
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
        pairedThemeLabel = "Studio Hardware",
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
    ),
    SANCTUARY_SILVER_LIGHT(
        id = "sanctuary_silver_light",
        label = "Sanctuary Silver",
        subtitle = "Brushed silver-ceramic bezel, ivory enamel dial & 4 Roman numerals",
        pairedThemeLabel = "Daylight Edition",
        palette = ClockThemePalette(
            housingBackground = Color(0xFFF4F7FA),
            housingBorder = Color(0xFFD7DADD),
            topHalfSurface = Color(0xFFF5EFEB),
            bottomHalfSurface = Color(0xFFE9E2DA),
            tileBorder = Color(0xFFCDD2D7),
            creaseLine = Color(0xFFAE3200),
            hingeNotch = Color(0xFFC0C5CA),
            digitInk = Color(0xFF2D3133),
            subLabelInk = Color(0xFF6B6560),
            accentColor = Color(0xFFAE3200),
        ),
    ),
    QUANT_SYNAPSE_EMBER(
        id = "quant_synapse_ember",
        label = "Quant Ember V4",
        subtitle = "3-tier titanium bezel, 3D orange cast pedestal & terracotta arc",
        pairedThemeLabel = "Studio Terracotta",
        palette = ClockThemePalette(
            housingBackground = Color(0xFF080B0F),
            housingBorder = Color(0xFF2A3446),
            topHalfSurface = Color(0xFF1C222B),
            bottomHalfSurface = Color(0xFF070A0E),
            tileBorder = Color(0xFF394457),
            creaseLine = Color(0xFF05070A),
            hingeNotch = Color(0xFF5A687D),
            digitInk = Color(0xFFF8FAFC),
            subLabelInk = Color(0xFF94A3B8),
            accentColor = Color(0xFFFF5A1F),
        ),
    );

    companion object {
        fun defaultForAppTheme(theme: AppThemeId): ClockThemeId = when (theme) {
            AppThemeId.GROK_BLACK -> GROK_BOT_ORB
            AppThemeId.CLAUDE_EDITORIAL -> TWILIGHT_SANCTUARY_ANALOG
            AppThemeId.PAPER_LIGHT -> WARM_CORAL_RING
            AppThemeId.SLATE -> CLASSIC_SPLIT_FLIP
            AppThemeId.NEBULA -> QUANT_SYNAPSE_LENS
        }
    }
}

enum class SoundscapeNoiseProfile(
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val frequencyTag: String,
    val accentHex: Long,
) {
    WHITE(
        label = "Studio White Noise",
        shortLabel = "White",
        subtitle = "Crisp uniform mask for noisy rooms",
        frequencyTag = "FLAT 20Hz–20kHz",
        accentHex = 0xFF38BDF8L,
    ),
    PINK(
        label = "Warm Pink Noise",
        shortLabel = "Pink",
        subtitle = "Balanced rainfall-like curve for reading",
        frequencyTag = "1/f WARM SPECTRUM",
        accentHex = 0xFFE8799BL,
    ),
    BROWN(
        label = "Deep Brown Noise",
        shortLabel = "Brown",
        subtitle = "Low-frequency rumble for deep problem solving",
        frequencyTag = "1/f² DEEP CORE",
        accentHex = 0xFFFF7A00L,
    ),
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
    CLOCK_THEME("Clock Theme", "All 9 live clock instruments & auto theme-pairing"),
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
