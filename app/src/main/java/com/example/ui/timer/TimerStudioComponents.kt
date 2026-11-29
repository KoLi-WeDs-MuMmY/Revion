package com.example.ui.timer

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.ClockThemeId
import com.example.model.PomodoroPhase
import com.example.model.SoundscapeNoiseProfile
import com.example.model.SplitPosture
import com.example.model.StudyTimerGroupUiState
import com.example.model.StudyTimerMode
import com.example.model.VaultSubjectNode
import com.example.model.formatDurationCompactHm
import com.example.ui.components.tactileScale
import com.example.ui.theme.MicroTagMono
import kotlin.math.PI
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Grok Bot V3.8 Dark Studio Deck — Modular Timer Section UI Components
// ─────────────────────────────────────────────────────────────────────────────

internal val StudioBgDark = Color(0xFF07090E)
internal val StudioPanelBg = Color(0xFF0E131E)
internal val StudioPanelElevated = Color(0xFF131B2A)
internal val StudioBorderSubtle = Color(0xFF1F2B3E)
internal val StudioCyan = Color(0xFF38BDF8)
internal val StudioCyanSoft = Color(0x2438BDF8)
internal val StudioInkPrimary = Color(0xFFF8FAFC)
internal val StudioInkSecondary = Color(0xFF94A3B8)

@Composable
internal fun GrokStudioTopBar(
    state: StudyTimerGroupUiState,
    clockTheme: ClockThemeId,
    isWideLayout: Boolean,
    onExitToHome: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenClockSwitcher: () -> Unit,
    onToggleSplitView: () -> Unit,
    onOpenStatsSheet: () -> Unit,
) {
    val splitActive = state.splitPosture != SplitPosture.FULL_TIMER

    Surface(
        color = StudioPanelBg,
        border = BorderStroke(1.dp, StudioBorderSubtle),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Home / Vault Return Pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StudioPanelElevated,
                border = BorderStroke(1.dp, StudioBorderSubtle),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .minimumInteractiveComponentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = StudioCyan),
                        role = Role.Button,
                        onClick = { if (state.isManualTimerLocked) onOpenVault() else onExitToHome() },
                    )
                    .testTag("timer_top_exit_or_vault_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = if (state.isManualTimerLocked) Icons.Rounded.FolderCopy else Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (state.isManualTimerLocked) "Open Vault" else "Back to Home",
                        tint = StudioInkPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (state.isManualTimerLocked) "Vault" else "Home",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = StudioInkPrimary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            // Studio Telemetry Title + Active Subject
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    state.isRunning -> StudioCyan
                                    state.isPaused -> Color(0xFFFBBF24)
                                    else -> StudioInkSecondary
                                },
                            ),
                    )
                    Text(
                        text = when {
                            state.isRunning -> "GROK STUDIO // LIVE"
                            state.isPaused -> "GROK STUDIO // PAUSED"
                            else -> "GROK STUDIO // STANDBY"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = StudioInkPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val tagSubtitle = buildString {
                    append(state.activeSubjectName ?: "Untagged Sprint")
                    state.syncedLectureTitle?.let { append(" · $it") }
                }
                Text(
                    text = tagSubtitle,
                    style = MicroTagMono,
                    color = if (state.isTimerActiveSession) StudioCyan else StudioInkSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // One-Tap Clock Theme Switcher Pill (syncs with Home!)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StudioPanelElevated,
                border = BorderStroke(1.dp, StudioCyan.copy(alpha = 0.35f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .minimumInteractiveComponentSize()
                    .tactileScale()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = StudioCyan),
                        role = Role.Button,
                        onClick = onOpenClockSwitcher,
                    )
                    .testTag("timer_clock_switcher_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Watch,
                        contentDescription = "Switch Clock Instrument",
                        tint = StudioCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    if (isWideLayout) {
                        Text(
                            text = clockTheme.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = StudioInkPrimary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            // YPT Group Study Split-Screen Toggle
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (splitActive) StudioCyan else StudioPanelElevated,
                border = BorderStroke(1.dp, if (splitActive) StudioCyan else StudioBorderSubtle),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .minimumInteractiveComponentSize()
                    .tactileScale()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = StudioInkPrimary),
                        role = Role.Button,
                        onClick = onToggleSplitView,
                    )
                    .testTag("timer_single_split_toggle"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = if (splitActive) Icons.Rounded.ViewSidebar else Icons.Rounded.Groups,
                        contentDescription = "Toggle Split Screen with YPT Group Study",
                        tint = if (splitActive) StudioBgDark else StudioInkPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    if (isWideLayout) {
                        Text(
                            text = if (splitActive) "Split On" else "YPT Group",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (splitActive) StudioBgDark else StudioInkPrimary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            // Study Stats Sheet Button
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = StudioPanelElevated,
                border = BorderStroke(1.dp, StudioBorderSubtle),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .minimumInteractiveComponentSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = StudioCyan),
                        role = Role.Button,
                        onClick = onOpenStatsSheet,
                    )
                    .testTag("timer_open_stats_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BarChart,
                        contentDescription = "Study Stats & Leaderboard",
                        tint = StudioInkPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    if (isWideLayout) {
                        Text(
                            text = "Stats",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = StudioInkPrimary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GrokStudioControlsDeck(
    state: StudyTimerGroupUiState,
    isCompactPane: Boolean,
    onSelectMode: (StudyTimerMode) -> Unit,
    onApplyPomodoroPreset: (Int, Int) -> Unit,
    onAdjustCustomTimerSeconds: (Int) -> Unit,
    onSwitchPomodoroPhase: () -> Unit,
    onRequestStartFromMainButton: () -> Unit,
    onPauseResumeTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onStopAndLogTimer: () -> Unit,
    onToggleSoundscape: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isCompactPane) 10.dp else 12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        // 1. Mode Segmented Pill + Active Subject Tag Pill
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioPanelBg,
                border = BorderStroke(1.dp, StudioBorderSubtle),
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StudyTimerMode.entries.forEach { mode ->
                        val selected = state.mode == mode
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) StudioCyan else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .clickable(role = Role.Tab) { onSelectMode(mode) }
                                .testTag("timer_mode_${mode.name.lowercase()}"),
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) StudioBgDark else StudioInkSecondary,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(
                                    horizontal = if (isCompactPane) 10.dp else 14.dp,
                                    vertical = 7.dp,
                                ),
                            )
                        }
                    }
                }
            }

            if (!isCompactPane) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StudioPanelBg,
                    border = BorderStroke(1.dp, state.activeSubjectMood.accent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !state.isTimerActiveSession) { onRequestStartFromMainButton() },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(state.activeSubjectMood.accent),
                        )
                        Text(
                            text = (state.activeSubjectName ?: "Tag Subject").uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = StudioInkPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (state.syncedLectureTitle != null) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = StudioCyan,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }
        }

        // 2. Pomodoro Presets Matrix (25/5, 50/10, 90/15, Rest/Phase)
        if (state.mode == StudyTimerMode.POMODORO) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val presets = listOf(25 to 5, 50 to 10, 90 to 15)
                presets.forEach { (focusMin, breakMin) ->
                    val selected = state.focusDurationMinutes == focusMin &&
                        state.breakDurationMinutes == breakMin &&
                        state.pomodoroPhase == PomodoroPhase.FOCUS
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) StudioCyanSoft else StudioPanelBg,
                        border = BorderStroke(1.dp, if (selected) StudioCyan else StudioBorderSubtle),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button) { onApplyPomodoroPreset(focusMin, breakMin) }
                            .testTag("timer_preset_${focusMin}_${breakMin}"),
                    ) {
                        Text(
                            text = "$focusMin/$breakMin",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (selected) StudioCyan else StudioInkSecondary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = if (isCompactPane) 8.dp else 12.dp, vertical = 7.dp),
                        )
                    }
                }
                val isBreak = state.pomodoroPhase == PomodoroPhase.BREAK
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isBreak) Color(0x2834D399) else StudioPanelBg,
                    border = BorderStroke(1.dp, if (isBreak) Color(0xFF34D399) else StudioBorderSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onSwitchPomodoroPhase)
                        .testTag("timer_switch_phase_button"),
                ) {
                    Text(
                        text = if (isBreak) "Focus" else "Rest",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (isBreak) Color(0xFF34D399) else StudioInkSecondary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = if (isCompactPane) 8.dp else 12.dp, vertical = 7.dp),
                    )
                }
            }

            // 3. Precision Time Nudges (-5m, -30s, +30s, +5m) — works both idle & mid-session!
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val nudges = listOf(
                    "-5m" to -300,
                    "-30s" to -30,
                    "+30s" to 30,
                    "+5m" to 300,
                )
                nudges.forEach { (label, deltaSec) ->
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = StudioPanelElevated,
                        border = BorderStroke(1.dp, StudioBorderSubtle),
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .clickable(role = Role.Button) { onAdjustCustomTimerSeconds(deltaSec) }
                            .testTag("timer_nudge_${label.replace("+", "plus_").replace("-", "minus_")}"),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = StudioInkPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = if (isCompactPane) 8.dp else 11.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // 4. Primary 3D Luminous Sprint Action Deck: [Reset]  [START SPRINT / PAUSE]  [Stop / Sound]
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Reset
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = StudioPanelElevated,
                border = BorderStroke(1.dp, StudioBorderSubtle),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .tactileScale()
                    .clickable(role = Role.Button, onClick = onResetTimer)
                    .testTag("timer_reset_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset Timer",
                        tint = StudioInkSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Luminous Cyan-White 3D Start Sprint / Pause / Resume CTA
            val primaryLabel = when {
                state.isRunning -> "Pause Sprint"
                state.isPaused -> "Resume Sprint"
                else -> "Start Sprint"
            }
            val primaryIcon = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
            Box(
                modifier = Modifier
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = if (state.isRunning) {
                                listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            } else {
                                listOf(Color(0xFFE0F2FE), Color(0xFF38BDF8))
                            },
                        ),
                    )
                    .tactileScale()
                    .clickable(
                        role = Role.Button,
                        onClick = {
                            if (state.isTimerActiveSession) onPauseResumeTimer() else onRequestStartFromMainButton()
                        },
                    )
                    .testTag("timer_primary_sprint_cta"),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (isCompactPane) 18.dp else 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = primaryIcon,
                        contentDescription = primaryLabel,
                        tint = if (state.isRunning) StudioCyan else StudioBgDark,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.4.sp,
                        ),
                        color = if (state.isRunning) StudioInkPrimary else StudioBgDark,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            // Stop & Log (when active) OR Soundscape Quick Toggle (when standby)
            if (state.isTimerActiveSession) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x26EF4444),
                    border = BorderStroke(1.dp, Color(0x66EF4444)),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .tactileScale()
                        .clickable(role = Role.Button, onClick = onStopAndLogTimer)
                        .testTag("timer_stop_and_log_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = "Finish and Log Session",
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (state.isSoundscapePlaying) StudioCyanSoft else StudioPanelElevated,
                    border = BorderStroke(1.dp, if (state.isSoundscapePlaying) StudioCyan else StudioBorderSubtle),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .tactileScale()
                        .clickable(role = Role.Button, onClick = onToggleSoundscape)
                        .testTag("timer_quick_soundscape_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isSoundscapePlaying) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = "Toggle Acoustic White Noise",
                            tint = if (state.isSoundscapePlaying) StudioCyan else StudioInkSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AcousticSanctuaryNoiseCard(
    profile: SoundscapeNoiseProfile,
    isPlaying: Boolean,
    volume: Float,
    compact: Boolean,
    onTogglePlaying: () -> Unit,
    onSelectProfile: (SoundscapeNoiseProfile) -> Unit,
    onUpdateVolume: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val profileAccent = Color(profile.accentHex)
    val infinite = rememberInfiniteTransition(label = "noiseEq")
    val eqPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "eqPhase",
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = StudioPanelBg,
        border = BorderStroke(1.dp, if (isPlaying) profileAccent.copy(alpha = 0.50f) else StudioBorderSubtle),
        modifier = modifier
            .fillMaxWidth()
            .testTag("timer_acoustic_sanctuary_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = if (compact) 12.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPlaying) profileAccent.copy(alpha = 0.18f) else StudioPanelElevated,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Button, onClick = onTogglePlaying)
                            .testTag("soundscape_play_toggle"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.VolumeUp,
                                contentDescription = if (isPlaying) "Mute White Noise" else "Play White Noise",
                                tint = if (isPlaying) profileAccent else StudioInkSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "ACOUSTIC SANCTUARY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                fontSize = 10.sp,
                            ),
                            color = StudioInkSecondary,
                            maxLines = 1,
                        )
                        Text(
                            text = profile.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = StudioInkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Live animated equalizer bars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(20.dp),
                ) {
                    repeat(5) { idx ->
                        val hFrac = if (isPlaying) {
                            0.25f + 0.72f * ((sin((eqPhase * 2f * PI) + idx * 1.15).toFloat() + 1f) * 0.5f)
                        } else {
                            0.22f
                        }
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height((20f * hFrac).dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) profileAccent else StudioBorderSubtle),
                        )
                    }
                }
            }

            // 3 Noise Profile Chips (White / Pink / Brown)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SoundscapeNoiseProfile.entries.forEach { option ->
                    val selected = option == profile
                    val optColor = Color(option.accentHex)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) optColor.copy(alpha = 0.16f) else StudioPanelElevated,
                        border = BorderStroke(1.dp, if (selected) optColor else StudioBorderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(role = Role.Tab) { onSelectProfile(option) }
                            .testTag("soundscape_profile_${option.name.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = option.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (selected) optColor else StudioInkSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Volume Slider + Play/Mute Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isPlaying && volume > 0.02f) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                    contentDescription = null,
                    tint = if (isPlaying) profileAccent else StudioInkSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Slider(
                    value = volume,
                    onValueChange = onUpdateVolume,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = profileAccent,
                        activeTrackColor = profileAccent,
                        inactiveTrackColor = StudioBorderSubtle,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(26.dp)
                        .testTag("soundscape_volume_slider"),
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPlaying) profileAccent else StudioPanelElevated,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(role = Role.Button, onClick = onTogglePlaying),
                ) {
                    Text(
                        text = if (isPlaying) "ON" else "OFF",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (isPlaying) StudioBgDark else StudioInkSecondary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun FocusChannelsSubjectDeck(
    subjects: List<VaultSubjectNode>,
    todaySubjectSeconds: Map<String, Int>,
    activeSubjectName: String?,
    onQuickStartSubject: (VaultSubjectNode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalTodaySec = remember(todaySubjectSeconds) {
        todaySubjectSeconds.values.sum().coerceAtLeast(1)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = StudioPanelBg,
        border = BorderStroke(1.dp, StudioBorderSubtle),
        modifier = modifier
            .fillMaxWidth()
            .testTag("timer_focus_channels_deck"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "TODAY BY SUBJECT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                    ),
                    color = StudioInkSecondary,
                )
                Text(
                    text = formatDurationCompactHm(todaySubjectSeconds.values.sum()),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = StudioCyan,
                )
            }

            // Multi-color subject distribution bar
            if (subjects.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(StudioPanelElevated),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    subjects.forEach { sub ->
                        val sec = todaySubjectSeconds[sub.name] ?: 0
                        val weight = (sec.toFloat() / totalTodaySec.toFloat()).coerceAtLeast(0.06f)
                        Box(
                            modifier = Modifier
                                .weight(weight)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(sub.accentMood.accent.copy(alpha = if (sec > 0) 0.92f else 0.25f)),
                        )
                    }
                }
            }

            // Quick-launch subject cards
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                subjects.forEach { sub ->
                    val sec = todaySubjectSeconds[sub.name] ?: 0
                    val isSelected = activeSubjectName.equals(sub.name, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) sub.accentMood.accent.copy(alpha = 0.14f) else StudioPanelElevated,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) sub.accentMood.accent.copy(alpha = 0.65f) else StudioBorderSubtle,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .tactileScale()
                            .clickable(role = Role.Button) { onQuickStartSubject(sub) }
                            .testTag("timer_quick_subject_${sub.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(sub.accentMood.accent),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sub.name,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = StudioInkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (sec > 0) formatDurationCompactHm(sec) else "0m logged today",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    color = StudioInkSecondary,
                                    maxLines = 1,
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = sub.accentMood.accent.copy(alpha = 0.20f),
                                modifier = Modifier.size(32.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Start ${sub.name} timer",
                                        tint = sub.accentMood.accent,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun TimerClockInstrumentPickerDialog(
    activeClockTheme: ClockThemeId,
    onSelectClockTheme: (ClockThemeId) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = StudioPanelBg,
            border = BorderStroke(1.dp, StudioBorderSubtle),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .heightIn(max = 620.dp)
                .testTag("timer_clock_picker_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CLOCK INSTRUMENTS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                            ),
                            color = StudioCyan,
                        )
                        Text(
                            text = "Syncs live with Home & Full-Screen Timer",
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioInkSecondary,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = StudioPanelElevated,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close clock switcher",
                                tint = StudioInkPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f, fill = false),
                ) {
                    items(items = ClockThemeId.entries, key = { it.name }) { option ->
                        val selected = option == activeClockTheme
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) StudioCyanSoft else StudioPanelElevated,
                            border = BorderStroke(1.2.dp, if (selected) StudioCyan else StudioBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(role = Role.Button) {
                                    onSelectClockTheme(option)
                                    onDismiss()
                                }
                                .testTag("timer_clock_pick_${option.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ClockThemeThumbnailPreview(clockTheme = option)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.label,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = StudioInkPrimary,
                                        )
                                        Text(
                                            text = option.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudioInkSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Active clock",
                                            tint = StudioCyan,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
