package com.example.ui.timer

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ClockThemeId
import com.example.model.LiveClockTick
import com.example.model.MotionIntensity
import com.example.model.PomodoroPhase
import com.example.model.StudyTimerMode
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Phase 1.7.0 — All 6 Clock Themes + Hardware MINICOMP U2 Radio Watch
// ─────────────────────────────────────────────────────────────────────────────

private fun formatClockDisplay(tick: LiveClockTick): String {
    val total = tick.displaySeconds.coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (tick.mode == StudyTimerMode.STOPWATCH || h > 0) {
        "%02d:%02d:%02d".format(h, m, s)
    } else {
        "%02d:%02d".format(m, s)
    }
}

/**
 * Isolated leaf clock stage dispatcher rendering whichever of the 6 Clock Themes
 * is active. Only this leaf subscribes to StateFlow<LiveClockTick>.
 */
@Composable
fun ClockThemeStageLeaf(
    clockTickFlow: StateFlow<LiveClockTick>,
    clockTheme: ClockThemeId,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    tagLabel: String = "DEFAULT",
    isTagActive: Boolean = false,
    focusLockArmed: Boolean = true,
    onPrimaryAction: (() -> Unit)? = null,
    onOpenTagPicker: (() -> Unit)? = null,
    onToggleFocusLock: (() -> Unit)? = null,
    onToggleMode: (() -> Unit)? = null,
    onRotateCompressDial: ((deltaMinutes: Int?) -> Unit)? = null,
    onRotateMakeUpDial: (() -> Unit)? = null,
    onNudgeSideJog: ((deltaMinutes: Int) -> Unit)? = null,
    onOpenQuickSettings: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    when (clockTheme) {
        ClockThemeId.GROK_BOT_ORB -> GrokBotOrbClockInstrument(
            clockTickFlow = clockTickFlow,
            compactMode = compactMode,
            modifier = modifier,
        )
        ClockThemeId.TWILIGHT_SANCTUARY_ANALOG -> TwilightSanctuaryAnalogInstrument(
            clockTickFlow = clockTickFlow,
            compactMode = compactMode,
            modifier = modifier,
        )
        ClockThemeId.WARM_CORAL_RING -> WarmCoralFocusRingInstrument(
            clockTickFlow = clockTickFlow,
            compactMode = compactMode,
            modifier = modifier,
        )
        ClockThemeId.CLASSIC_SPLIT_FLIP -> FlipClockReadoutLeaf(
            clockTickFlow = clockTickFlow,
            clockTheme = clockTheme,
            motionIntensity = motionIntensity,
            tileSize = if (compactMode) FlipTileSize.COMPACT_HOME else FlipTileSize.HERO_FULLSCREEN,
            showSubLabels = true,
            modifier = modifier,
        )
        ClockThemeId.AMOLED_ZEN_HALO -> AmoledZenHaloInstrument(
            clockTickFlow = clockTickFlow,
            compactMode = compactMode,
            modifier = modifier,
        )
        ClockThemeId.HARDWARE_RADIO_U2 -> HardwareRadioU2ClockInstrument(
            clockTickFlow = clockTickFlow,
            compactMode = compactMode,
            tagLabel = tagLabel,
            isTagActive = isTagActive,
            focusLockArmed = focusLockArmed,
            onPrimaryAction = onPrimaryAction,
            onOpenTagPicker = onOpenTagPicker,
            onToggleFocusLock = onToggleFocusLock,
            onToggleMode = onToggleMode,
            onRotateCompressDial = onRotateCompressDial,
            onRotateMakeUpDial = onRotateMakeUpDial,
            onNudgeSideJog = onNudgeSideJog,
            onOpenQuickSettings = onOpenQuickSettings,
            modifier = modifier,
        )
    }
}

// ── 1. GROK BOT ORB (Default for Grok Black) ────────────────────────────────

@Composable
fun GrokBotOrbClockInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatClockDisplay(tick)
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        tick.pomodoroProgress
    } else {
        (tick.elapsedSeconds % 60) / 60f
    }

    val infinite = rememberInfiniteTransition(label = "grokBotOrb")
    val hoverOffset by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "botHover",
    )
    val blinkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800),
            repeatMode = RepeatMode.Restart,
        ),
        label = "botBlink",
    )
    val eyeScaleY = if (blinkPhase in 0.92f..0.96f) 0.14f else 1f
    val orbDiameter = if (compactMode) 118.dp else 148.dp

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF07070B),
        border = BorderStroke(1.dp, Color(0xFF22222C)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 360.dp else 460.dp)
            .testTag("clock_theme_grok_bot_orb"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1A1B26),
                            Color(0xFF0B0B10),
                            Color(0xFF060609),
                        ),
                    ),
                )
                .padding(horizontal = 20.dp, vertical = if (compactMode) 16.dp else 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "GROK BOT · FOCUS CORE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.2.sp,
                    ),
                    color = Color(0xFF9EA2B3),
                )
                Surface(
                    shape = CircleShape,
                    color = if (tick.isRunning) Color(0x2834D399) else Color(0x1CFFFFFF),
                ) {
                    Text(
                        text = when {
                            tick.isRunning -> "ACTIVE"
                            tick.isPaused -> "PAUSED"
                            else -> "STANDBY"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (tick.isRunning) Color(0xFF5EEAD4) else Color(0xFFB4B7C5),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }

            // Expressive floating metallic Grok Bot sphere + progress halo
            Box(
                modifier = Modifier.size(orbDiameter),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f + hoverOffset
                    val outerR = size.minDimension * 0.45f
                    val botR = size.minDimension * 0.34f

                    // Ambient obsidian aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (tick.isRunning) Color(0x3893C5FD) else Color(0x22FFFFFF),
                                Color.Transparent,
                            ),
                            center = Offset(cx, cy),
                            radius = size.minDimension * 0.52f,
                        ),
                        radius = size.minDimension * 0.52f,
                        center = Offset(cx, cy),
                    )

                    // Outer orbital track + active progress sweep
                    drawCircle(
                        color = Color(0xFF23242E),
                        radius = outerR,
                        center = Offset(cx, size.height / 2f),
                        style = Stroke(width = 4.dp.toPx()),
                    )
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color(0xFF60A5FA), Color(0xFFF8FAFC), Color(0xFF818CF8)),
                        ),
                        startAngle = -90f,
                        sweepAngle = (progress * 360f).coerceAtLeast(18f),
                        useCenter = false,
                        topLeft = Offset(cx - outerR, size.height / 2f - outerR),
                        size = Size(outerR * 2f, outerR * 2f),
                        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round),
                    )

                    // 3D metallic bot sphere body
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF3E4252),
                                Color(0xFF1A1C24),
                                Color(0xFF0C0D12),
                            ),
                            center = Offset(cx - botR * 0.32f, cy - botR * 0.32f),
                            radius = botR * 1.45f,
                        ),
                        radius = botR,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = Color(0x55FFFFFF),
                        radius = botR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx()),
                    )

                    // Visor glass face
                    val visorW = botR * 1.24f
                    val visorH = botR * 0.64f
                    drawRoundRect(
                        color = Color(0xFF08090D),
                        topLeft = Offset(cx - visorW / 2f, cy - visorH / 2f),
                        size = Size(visorW, visorH),
                        cornerRadius = CornerRadius(visorH * 0.48f, visorH * 0.48f),
                    )

                    // Expressive luminous Grok Bot eyes
                    val eyeColor = when {
                        tick.pomodoroPhase == PomodoroPhase.BREAK -> Color(0xFF34D399)
                        tick.isRunning -> Color(0xFFF8FAFC)
                        tick.isPaused -> Color(0xFFFBBF24)
                        else -> Color(0xFFCBD5E1)
                    }
                    val eyeW = botR * 0.24f
                    val eyeH = (botR * 0.30f * eyeScaleY).coerceAtLeast(2.5.dp.toPx())
                    val eyeSpacing = botR * 0.26f
                    drawRoundRect(
                        color = eyeColor,
                        topLeft = Offset(cx - eyeSpacing - eyeW / 2f, cy - eyeH / 2f),
                        size = Size(eyeW, eyeH),
                        cornerRadius = CornerRadius(eyeW * 0.5f, eyeW * 0.5f),
                    )
                    drawRoundRect(
                        color = eyeColor,
                        topLeft = Offset(cx + eyeSpacing - eyeW / 2f, cy - eyeH / 2f),
                        size = Size(eyeW, eyeH),
                        cornerRadius = CornerRadius(eyeW * 0.5f, eyeW * 0.5f),
                    )
                }
            }

            Text(
                text = formatted,
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compactMode) 44.sp else 58.sp,
                    letterSpacing = (-1.5).sp,
                    fontFeatureSettings = "tnum",
                ),
                color = Color(0xFFF8FAFC),
                maxLines = 1,
            )

            Text(
                text = if (tick.mode == StudyTimerMode.STOPWATCH) "Elapsed Deep Study" else "${tick.pomodoroPhase.label} · ${tick.focusDurationMinutes}m sprint",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF9EA2B3),
                maxLines = 1,
            )
        }
    }
}

// ── 2. TWILIGHT SANCTUARY ANALOG (Default for Claude Editorial) ─────────────

@Composable
fun TwilightSanctuaryAnalogInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatClockDisplay(tick)
    val dialSize = if (compactMode) 172.dp else 214.dp
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        tick.pomodoroProgress
    } else {
        (tick.elapsedSeconds % 60) / 60f
    }
    val smoothSweep by animateFloatAsState(
        targetValue = (progress * 360f).coerceIn(0f, 360f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
        label = "sanctuarySweep",
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF141110),
        border = BorderStroke(1.dp, Color(0xFF342A24)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 360.dp else 440.dp)
            .testTag("clock_theme_sanctuary_analog"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = if (compactMode) 16.dp else 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "SANCTUARY CHRONOMETER",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Serif,
                    letterSpacing = 1.6.sp,
                ),
                color = Color(0xFFCBBBA9),
            )

            // Soft ivory-blush physical analog chronometer dial
            Box(
                modifier = Modifier.size(dialSize),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension * 0.47f

                    // Outer dark bronze bezel ring
                    drawCircle(
                        color = Color(0xFF28201C),
                        radius = radius + 4.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                    // Warm ivory/blush analog face
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFAF4EE), Color(0xFFEBE0D6)),
                            center = Offset(cx - radius * 0.2f, cy - radius * 0.2f),
                            radius = radius * 1.4f,
                        ),
                        radius = radius,
                        center = Offset(cx, cy),
                    )

                    // Active coral progress arc inside rim
                    val arcR = radius * 0.87f
                    drawArc(
                        color = Color(0xFFE8643B),
                        startAngle = -90f,
                        sweepAngle = smoothSweep.coerceAtLeast(8f),
                        useCenter = false,
                        topLeft = Offset(cx - arcR, cy - arcR),
                        size = Size(arcR * 2f, arcR * 2f),
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
                    )

                    // 60 precision radial tick marks
                    for (i in 0 until 60) {
                        val angleRad = ((i * 6.0) - 90.0) * PI / 180.0
                        val isMajor = i % 5 == 0
                        val innerR = radius * (if (isMajor) 0.72f else 0.78f)
                        val outerR = radius * 0.83f
                        drawLine(
                            color = if (isMajor) Color(0xFF3E3028) else Color(0x665E4E44),
                            start = Offset(
                                cx + (cos(angleRad) * innerR).toFloat(),
                                cy + (sin(angleRad) * innerR).toFloat(),
                            ),
                            end = Offset(
                                cx + (cos(angleRad) * outerR).toFloat(),
                                cy + (sin(angleRad) * outerR).toFloat(),
                            ),
                            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Sweeping terracotta chronometer hand
                    rotate(degrees = smoothSweep, pivot = Offset(cx, cy)) {
                        drawLine(
                            color = Color(0xFFD95830),
                            start = Offset(cx, cy + radius * 0.16f),
                            end = Offset(cx, cy - radius * 0.66f),
                            strokeWidth = 2.6.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Center brass pin
                    drawCircle(
                        color = Color(0xFF2B211C),
                        radius = 5.5.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        color = Color(0xFFE8643B),
                        radius = 2.4.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                }

                // Crisp serif digital inset nestled cleanly in lower half of dial
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1A1513).copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = dialSize * 0.18f),
                ) {
                    Text(
                        text = formatted,
                        style = TextStyle(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compactMode) 18.sp else 22.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color(0xFFFBF5EE),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = "${tick.pomodoroPhase.label} · ${if (tick.isRunning) "In Flow" else "Ready to Begin Flow"}",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFE8643B),
                maxLines = 1,
            )
        }
    }
}

// ── 3. WARM CORAL FOCUS RING (Default for Paper Light) ──────────────────────

@Composable
fun WarmCoralFocusRingInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatClockDisplay(tick)
    val dialSize = if (compactMode) 178.dp else 218.dp
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        (1f - tick.pomodoroProgress).coerceIn(0.05f, 1f)
    } else {
        ((tick.elapsedSeconds % 60) / 60f).coerceAtLeast(0.08f)
    }

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFFFAF5EE),
        border = BorderStroke(1.2.dp, Color(0xFFE5D8C8)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 360.dp else 440.dp)
            .testTag("clock_theme_warm_coral_ring"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = if (compactMode) 16.dp else 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier.size(dialSize),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val ringR = size.minDimension * 0.42f
                    val strokeW = size.minDimension * 0.105f

                    // Scalloped subtle outer dot ring
                    val dotR = size.minDimension * 0.49f
                    for (i in 0 until 24) {
                        val a = (i * 15.0) * PI / 180.0
                        drawCircle(
                            color = Color(0x30E8643B),
                            radius = 2.dp.toPx(),
                            center = Offset(
                                cx + (cos(a) * dotR).toFloat(),
                                cy + (sin(a) * dotR).toFloat(),
                            ),
                        )
                    }

                    // Soft warm peach track
                    drawCircle(
                        color = Color(0xFFF0DFD2),
                        radius = ringR,
                        center = Offset(cx, cy),
                        style = Stroke(width = strokeW),
                    )

                    // Thick radiant coral-orange progress ring
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFFF8C5A),
                                Color(0xFFE85D35),
                                Color(0xFFFFA06B),
                            ),
                        ),
                        startAngle = -90f,
                        sweepAngle = progress * 360f,
                        useCenter = false,
                        topLeft = Offset(cx - ringR, cy - ringR),
                        size = Size(ringR * 2f, ringR * 2f),
                        style = Stroke(width = strokeW, cap = StrokeCap.Round),
                    )

                    // Tactile dark espresso-charcoal centerpiece disc
                    drawCircle(
                        color = Color(0xFF1F1B1A),
                        radius = ringR - strokeW * 0.66f,
                        center = Offset(cx, cy),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = formatted,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compactMode) 30.sp else 38.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color(0xFFFFFAF5),
                        maxLines = 1,
                    )
                    Text(
                        text = if (tick.mode == StudyTimerMode.STOPWATCH) "Stopwatch" else "Pomodoro · ${tick.pomodoroPhase.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFB08E),
                        maxLines = 1,
                    )
                }
            }

            // Scalloped coral studio accent bar
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(4) { idx ->
                    Box(
                        modifier = Modifier
                            .size(width = if (idx == 0) 20.dp else 7.dp, height = 7.dp)
                            .clip(CircleShape)
                            .background(if (idx == 0) Color(0xFFE85D35) else Color(0xFFE5C8B5)),
                    )
                }
            }
        }
    }
}

// ── 4. AMOLED ZEN HALO (Default for Nebula) ─────────────────────────────────

@Composable
fun AmoledZenHaloInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatClockDisplay(tick)
    val dialSize = if (compactMode) 182.dp else 222.dp
    val activeSegments = remember(tick.displaySeconds, tick.focusDurationMinutes, tick.mode) {
        val ratio = if (tick.mode == StudyTimerMode.POMODORO) {
            (1f - tick.pomodoroProgress).coerceIn(0f, 1f)
        } else {
            (tick.elapsedSeconds % 60) / 60f
        }
        (ratio * 48).toInt().coerceIn(3, 48)
    }

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF040308),
        border = BorderStroke(1.dp, Color(0xFF281D3D)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 360.dp else 440.dp)
            .testTag("clock_theme_amoled_zen_halo"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = if (compactMode) 18.dp else 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Subtle pure-AMOLED dot-grid background + segmented rose-violet halo
            Box(
                modifier = Modifier.size(dialSize),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val step = 16.dp.toPx()
                    var x = step * 0.5f
                    while (x < size.width) {
                        var y = step * 0.5f
                        while (y < size.height) {
                            drawCircle(
                                color = Color(0x18B794F6),
                                radius = 1.dp.toPx(),
                                center = Offset(x, y),
                            )
                            y += step
                        }
                        x += step
                    }

                    // Soft ambient nebula halo glow
                    val ringR = size.minDimension * 0.43f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x28E8799B), Color(0x18A855F7), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = ringR * 1.24f,
                        ),
                        radius = ringR * 1.24f,
                        center = Offset(cx, cy),
                    )

                    // 48 luminous segmented halo ticks
                    for (i in 0 until 48) {
                        val angleRad = ((i * 7.5) - 90.0) * PI / 180.0
                        val innerR = ringR * 0.84f
                        val outerR = ringR
                        val isLit = i < activeSegments
                        val segColor = if (isLit) {
                            if (i % 2 == 0) Color(0xFFE8799B) else Color(0xFFC084FC)
                        } else {
                            Color(0xFF231936)
                        }
                        drawLine(
                            color = segColor,
                            start = Offset(
                                cx + (cos(angleRad) * innerR).toFloat(),
                                cy + (sin(angleRad) * innerR).toFloat(),
                            ),
                            end = Offset(
                                cx + (cos(angleRad) * outerR).toFloat(),
                                cy + (sin(angleRad) * outerR).toFloat(),
                            ),
                            strokeWidth = if (isLit) 3.dp.toPx() else 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Pure dark center disc
                    drawCircle(
                        color = Color(0xFF06040C),
                        radius = ringR * 0.76f,
                        center = Offset(cx, cy),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = formatted,
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compactMode) 32.sp else 40.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color(0xFFF6F2FF),
                        maxLines = 1,
                    )
                    Text(
                        text = if (tick.mode == StudyTimerMode.STOPWATCH) "ELAPSED" else "REMAINING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.6.sp,
                        ),
                        color = Color(0xFFE8799B),
                    )
                }
            }
        }
    }
}

// ── 5. HARDWARE RADIO WATCH ("MINICOMP U2") moved to MinicompU2RadioClock.kt ──


// ── 6. SETTINGS THUMBNAIL PREVIEWS FOR ALL 6 CLOCK THEMES ───────────────────

/**
 * Lightweight zero-tick static thumbnail used inside Settings -> Clock Theme
 * so every clock theme is visually unmistakable with zero lag or horizontal clipping.
 */
@Composable
fun ClockThemeThumbnailPreview(
    clockTheme: ClockThemeId,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(clockTheme.palette.housingBackground)
            .border(1.dp, clockTheme.palette.housingBorder, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        when (clockTheme) {
            ClockThemeId.GROK_BOT_ORB -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Canvas(modifier = Modifier.size(44.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(Color(0xFF232533), radius = size.minDimension * 0.44f, center = c)
                        drawRoundRect(
                            color = Color(0xFF090A0F),
                            topLeft = Offset(c.x - 12.dp.toPx(), c.y - 6.dp.toPx()),
                            size = Size(24.dp.toPx(), 12.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                        drawCircle(Color.White, radius = 2.6.dp.toPx(), center = Offset(c.x - 5.dp.toPx(), c.y))
                        drawCircle(Color.White, radius = 2.6.dp.toPx(), center = Offset(c.x + 5.dp.toPx(), c.y))
                    }
                    Text(
                        text = "25:00",
                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 24.sp),
                        color = Color(0xFFF8FAFC),
                    )
                }
            }
            ClockThemeId.TWILIGHT_SANCTUARY_ANALOG -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Canvas(modifier = Modifier.size(54.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.46f
                        drawCircle(Color(0xFFF3ECE5), radius = r, center = c)
                        drawArc(
                            color = Color(0xFFE8643B),
                            startAngle = -90f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 0.85f, c.y - r * 0.85f),
                            size = Size(r * 1.7f, r * 1.7f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawLine(Color(0xFFE8643B), c, Offset(c.x + r * 0.45f, c.y - r * 0.35f), strokeWidth = 2.dp.toPx())
                    }
                    Text(
                        text = "25:00",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp),
                        color = Color(0xFFF8F2EA),
                    )
                }
            }
            ClockThemeId.WARM_CORAL_RING -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(66.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.42f
                        drawCircle(Color(0xFFF0DFD2), radius = r, center = c, style = Stroke(width = 7.dp.toPx()))
                        drawArc(
                            color = Color(0xFFE85D35),
                            startAngle = -90f,
                            sweepAngle = 250f,
                            useCenter = false,
                            topLeft = Offset(c.x - r, c.y - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawCircle(Color(0xFF1F1B1A), radius = r * 0.72f, center = c)
                    }
                    Text(
                        text = "25:00",
                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                        color = Color.White,
                    )
                }
            }
            ClockThemeId.CLASSIC_SPLIT_FLIP -> {
                FlipClockPreviewRow(
                    minutesText = "25",
                    secondsText = "00",
                    clockTheme = clockTheme,
                    tileSize = FlipTileSize.NARROW_SPLIT,
                )
            }
            ClockThemeId.AMOLED_ZEN_HALO -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(68.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.44f
                        for (i in 0 until 24) {
                            val rad = (i * 15.0 - 90.0) * PI / 180.0
                            drawLine(
                                color = if (i < 16) Color(0xFFE8799B) else Color(0xFF281D3D),
                                start = Offset(c.x + (cos(rad) * r * 0.80f).toFloat(), c.y + (sin(rad) * r * 0.80f).toFloat()),
                                end = Offset(c.x + (cos(rad) * r).toFloat(), c.y + (sin(rad) * r).toFloat()),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                    Text(
                        text = "25:00",
                        style = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 12.sp),
                        color = Color(0xFFF6F2FF),
                    )
                }
            }
            ClockThemeId.HARDWARE_RADIO_U2 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Mini Recessed CRT Tube Window
                    Box(
                        modifier = Modifier
                            .weight(1.25f)
                            .height(64.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF0B0503), Color(0xFF3E1807))))
                            .border(1.dp, Color(0xFF1A1412), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "TUBE COMP",
                                style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 7.sp),
                                color = Color(0xFFFF7A26),
                            )
                            Text(
                                text = "25:00",
                                style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 17.sp),
                                color = Color(0xFFFFEBD0),
                            )
                        }
                    }
                    // Mini Speaker Grille + Glowing Orange Power Key & Dial
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1F2329))
                                .border(1.5.dp, Color(0xFFFFFFFF), CircleShape),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(width = 14.dp, height = 12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFF3F5F8))
                                    .border(0.8.dp, Color(0xFF9CA5B2), RoundedCornerShape(4.dp)),
                            )
                            Box(
                                modifier = Modifier
                                    .size(width = 16.dp, height = 12.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFFF6200)),
                            )
                        }
                    }
                }
            }
        }
    }
}
