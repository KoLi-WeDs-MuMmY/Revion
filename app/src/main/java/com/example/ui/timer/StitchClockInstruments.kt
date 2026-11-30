package com.example.ui.timer

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.LiveClockTick
import com.example.model.MotionIntensity
import com.example.model.PomodoroPhase
import com.example.model.StudyTimerMode
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Stitch Neo-Analog & Cybernetic Clock Instruments (GPU-Light Native Compose)
// 1. Grok Bot V3.8 Focus Core         (GROK_BOT_ORB)
// 2. Sanctuary Enamel Chronometer IV  (TWILIGHT_SANCTUARY_ANALOG)
// 3. Kinetic Bauhaus Radial           (WARM_CORAL_RING)
// 4. Quant Synapse V4.0 Lens          (QUANT_SYNAPSE_LENS)
// ─────────────────────────────────────────────────────────────────────────────

internal fun formatStitchClockDisplay(tick: LiveClockTick): String {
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

// ── 1. GROK BOT V3.8 FOCUS CORE (Upgraded Grok Black Default) ───────────────

@Composable
fun GrokBotV38FocusCoreInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatStitchClockDisplay(tick)
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        (1f - tick.pomodoroProgress).coerceIn(0.02f, 1f)
    } else {
        ((tick.elapsedSeconds % 60) / 60f).coerceAtLeast(0.05f)
    }
    val reducedMotion = motionIntensity == MotionIntensity.REDUCED

    val infinite = rememberInfiniteTransition(label = "grokBotV38")
    val outerOrbitDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (reducedMotion) 60000 else 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "outerOrbit",
    )
    val innerOrbitDeg by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (reducedMotion) 60000 else 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "innerOrbit",
    )
    val hoverY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hoverY",
    )
    val blinkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "blinkPhase",
    )
    val meteorPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (reducedMotion) 24000 else 5600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "meteorPhase",
    )

    val eyeScaleY = if (!reducedMotion && blinkPhase in 0.93f..0.97f) 0.14f else 1f
    val activeHover = if (reducedMotion) 0f else hoverY
    val orbSize = if (compactMode) 142.dp else 182.dp

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF07090E),
        border = BorderStroke(1.dp, Color(0xFF1F2B3D)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 370.dp else 480.dp)
            .testTag("clock_theme_grok_bot_orb"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Animated obsidian starfield + diagonal ice-white meteor trails
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF121C2D), Color(0xFF080B12), Color(0xFF05070B)),
                        center = Offset(size.width * 0.5f, size.height * 0.36f),
                        radius = size.maxDimension * 0.78f,
                    ),
                )
                // Crisp twinkling stars
                val stars = listOf(
                    Offset(0.10f, 0.16f), Offset(0.24f, 0.09f), Offset(0.84f, 0.14f),
                    Offset(0.91f, 0.34f), Offset(0.14f, 0.72f), Offset(0.86f, 0.78f),
                    Offset(0.32f, 0.86f), Offset(0.71f, 0.22f), Offset(0.19f, 0.44f),
                )
                stars.forEachIndexed { idx, rel ->
                    val alpha = 0.28f + 0.45f * ((sin((meteorPhase * 2f * PI) + idx * 1.1).toFloat() + 1f) * 0.5f)
                    drawCircle(
                        color = Color(0xFFBAE6FD).copy(alpha = alpha),
                        radius = if (idx % 3 == 0) 1.7.dp.toPx() else 1.1.dp.toPx(),
                        center = Offset(size.width * rel.x, size.height * rel.y),
                    )
                }
                // Diagonal ice-cyan meteors
                if (!reducedMotion) {
                    for (m in 0 until 2) {
                        val t = (meteorPhase + m * 0.48f) % 1f
                        if (t < 0.52f) {
                            val local = t / 0.52f
                            val startX = size.width * (0.28f + m * 0.44f + local * 0.45f)
                            val startY = size.height * (-0.06f + local * 0.62f)
                            val len = 34.dp.toPx()
                            val fade = sin(local * PI).toFloat().coerceIn(0f, 1f)
                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFFFFFF).copy(alpha = 0.80f * fade),
                                        Color(0xFF38BDF8).copy(alpha = 0.28f * fade),
                                        Color.Transparent,
                                    ),
                                    start = Offset(startX, startY),
                                    end = Offset(startX - len, startY - len * 0.58f),
                                ),
                                start = Offset(startX, startY),
                                end = Offset(startX - len, startY - len * 0.58f),
                                strokeWidth = 1.6.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = if (compactMode) 15.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactMode) 10.dp else 14.dp),
            ) {
                // Telemetry header strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "GROK BOT V3.8 // CORE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.2.sp,
                        ),
                        color = Color(0xFF7DD3FC),
                        maxLines = 1,
                    )
                    Surface(
                        shape = CircleShape,
                        color = when {
                            tick.isRunning -> Color(0x2A38BDF8)
                            tick.isPaused -> Color(0x2AFBBF24)
                            else -> Color(0x18FFFFFF)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                tick.isRunning -> Color(0x8038BDF8)
                                tick.isPaused -> Color(0x80FBBF24)
                                else -> Color(0x28FFFFFF)
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            tick.isRunning -> Color(0xFF38BDF8)
                                            tick.isPaused -> Color(0xFFFBBF24)
                                            else -> Color(0xFF94A3B8)
                                        },
                                    ),
                            )
                            Text(
                                text = when {
                                    tick.isRunning -> "SPRINT LIVE"
                                    tick.isPaused -> "PAUSED"
                                    else -> "STANDBY"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                                color = Color(0xFFE2E8F0),
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Floating Grok Bot V3.8 Helmet + Dual Counter-Rotating Cyan Orbital Rings
                Box(
                    modifier = Modifier.size(orbSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val botCy = cy + activeHover
                        val outerR = size.minDimension * 0.47f
                        val glowOuterR = size.minDimension * 0.495f
                        val innerR = size.minDimension * 0.40f
                        val botR = size.minDimension * 0.305f

                        // Soft cosmic cyan aura
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF38BDF8).copy(alpha = if (tick.isRunning) 0.28f else 0.16f),
                                    Color(0xFF0EA5E9).copy(alpha = 0.07f),
                                    Color.Transparent,
                                ),
                                center = Offset(cx, botCy),
                                radius = size.minDimension * 0.54f,
                            ),
                            radius = size.minDimension * 0.54f,
                            center = Offset(cx, botCy),
                        )

                        // Glowing outer concentric ring + subtle soft cyan bloom + 12-o'clock beacon dot
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = 0.14f),
                            radius = glowOuterR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 4.5.dp.toPx()),
                        )
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = 0.42f),
                            radius = glowOuterR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.2.dp.toPx()),
                        )
                        val topDotOffset = Offset(cx, cy - glowOuterR)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xCC38BDF8),
                                    Color(0x4038BDF8),
                                    Color.Transparent,
                                ),
                                center = topDotOffset,
                                radius = 9.dp.toPx(),
                            ),
                            radius = 9.dp.toPx(),
                            center = topDotOffset,
                        )
                        drawCircle(
                            color = Color(0xFFE0F2FE),
                            radius = 2.8.dp.toPx(),
                            center = topDotOffset,
                        )

                        // Outer counter-rotating dashed orbital ring
                        rotate(degrees = outerOrbitDeg, pivot = Offset(cx, cy)) {
                            drawCircle(
                                color = Color(0xFF38BDF8).copy(alpha = 0.35f),
                                radius = outerR,
                                center = Offset(cx, cy),
                                style = Stroke(
                                    width = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                                ),
                            )
                        }

                        // Inner orbital track + luminous progress arc
                        drawCircle(
                            color = Color(0xFF1B273A),
                            radius = innerR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.2.dp.toPx()),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color(0xFF38BDF8), Color(0xFFE0F2FE), Color(0xFF0EA5E9), Color(0xFF38BDF8)),
                            ),
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            topLeft = Offset(cx - innerR, cy - innerR),
                            size = Size(innerR * 2f, innerR * 2f),
                            style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // Orbiting cyan telemetry satellite pip
                        val pipAngle = ((innerOrbitDeg - 90f) * PI / 180.0)
                        val pipOffset = Offset(
                            cx + (cos(pipAngle) * innerR).toFloat(),
                            cy + (sin(pipAngle) * innerR).toFloat(),
                        )
                        drawCircle(
                            color = Color(0x5538BDF8),
                            radius = 7.dp.toPx(),
                            center = pipOffset,
                        )
                        drawCircle(
                            color = Color(0xFFE0F2FE),
                            radius = 3.dp.toPx(),
                            center = pipOffset,
                        )

                        // Metallic 3D spherical Grok core chassis
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF283548), Color(0xFF121A26), Color(0xFF070B13)),
                                center = Offset(cx - botR * 0.25f, botCy - botR * 0.28f),
                                radius = botR * 1.42f,
                            ),
                            radius = botR,
                            center = Offset(cx, botCy),
                        )
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0x88E0F2FE), Color(0x2838BDF8), Color(0x660F172A)),
                                start = Offset(cx - botR, botCy - botR),
                                end = Offset(cx + botR, botCy + botR),
                            ),
                            radius = botR,
                            center = Offset(cx, botCy),
                            style = Stroke(width = 1.6.dp.toPx()),
                        )

                        // Two large luminous vertical cyan-white pill pause marks
                        val eyeCore = when {
                            tick.pomodoroPhase == PomodoroPhase.BREAK -> Color(0xFF34D399)
                            tick.isPaused -> Color(0xFFFBBF24)
                            else -> Color(0xFF38BDF8)
                        }
                        val eyeW = botR * 0.28f
                        val eyeH = (botR * 0.56f * eyeScaleY).coerceAtLeast(3.dp.toPx())
                        val eyeDx = botR * 0.23f
                        listOf(-eyeDx, eyeDx).forEach { dx ->
                            // Wide soft outer aura around each pill pause mark
                            drawRoundRect(
                                color = eyeCore.copy(alpha = 0.18f),
                                topLeft = Offset(cx + dx - eyeW * 1.15f, botCy - eyeH * 0.78f),
                                size = Size(eyeW * 2.3f, eyeH * 1.56f),
                                cornerRadius = CornerRadius(eyeW * 1.15f, eyeW * 1.15f),
                            )
                            drawRoundRect(
                                color = eyeCore.copy(alpha = 0.42f),
                                topLeft = Offset(cx + dx - eyeW * 0.78f, botCy - eyeH * 0.62f),
                                size = Size(eyeW * 1.56f, eyeH * 1.24f),
                                cornerRadius = CornerRadius(eyeW * 0.78f, eyeW * 0.78f),
                            )
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFBAE6FD), eyeCore),
                                ),
                                topLeft = Offset(cx + dx - eyeW / 2f, botCy - eyeH / 2f),
                                size = Size(eyeW, eyeH),
                                cornerRadius = CornerRadius(eyeW * 0.5f, eyeW * 0.5f),
                            )
                        }
                    }
                }

                // Glowing tabular countdown readout
                Text(
                    text = formatted,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compactMode) 42.sp else 58.sp,
                        letterSpacing = (-1.5).sp,
                        fontFeatureSettings = "tnum",
                    ),
                    color = Color(0xFFF8FAFC),
                    maxLines = 1,
                )

                Text(
                    text = if (tick.mode == StudyTimerMode.STOPWATCH) {
                        "FOCUS CORE // CHRONO ELAPSED"
                    } else {
                        "FOCUS CORE // ${tick.focusDurationMinutes}M ${tick.pomodoroPhase.label}"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.4.sp,
                    ),
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                )
            }
        }
    }
}

// ── 2. SANCTUARY ENAMEL CHRONOMETER IV (Upgraded Claude Editorial Default) ──

@Composable
fun SanctuaryEnamelChronometerInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    completedCycles: Int = 1,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatStitchClockDisplay(tick)
    val dialSize = if (compactMode) 192.dp else 238.dp
    val cycleNum = ((completedCycles - 1).coerceAtLeast(0) % 4) + 1
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        tick.pomodoroProgress
    } else {
        (tick.elapsedSeconds % 60) / 60f
    }
    val smoothSweep by animateFloatAsState(
        targetValue = (progress * 360f).coerceIn(0f, 360f),
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 260f),
        label = "sanctuaryEnamelSweep",
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFF14100E),
        border = BorderStroke(1.dp, Color(0xFF3E2E26)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 374.dp else 464.dp)
            .testTag("clock_theme_sanctuary_analog"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Obsidian-cognac shader backdrop with golden stardust & subtle ripples
            Canvas(modifier = Modifier.matchParentSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.48f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF2B1C15), Color(0xFF16110E), Color(0xFF0E0B09)),
                        center = c,
                        radius = size.maxDimension * 0.72f,
                    ),
                )
                for (ring in 1..3) {
                    drawCircle(
                        color = Color(0x16E8A87C),
                        radius = size.minDimension * (0.34f + ring * 0.12f),
                        center = c,
                        style = Stroke(width = 0.9.dp.toPx()),
                    )
                }
                val motes = listOf(
                    Offset(0.12f, 0.20f), Offset(0.87f, 0.18f), Offset(0.16f, 0.80f),
                    Offset(0.84f, 0.76f), Offset(0.75f, 0.34f), Offset(0.22f, 0.36f),
                )
                motes.forEach { p ->
                    drawCircle(
                        color = Color(0x55F3C69F),
                        radius = 1.4.dp.toPx(),
                        center = Offset(size.width * p.x, size.height * p.y),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = if (compactMode) 15.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "HOROLOGICAL MODULE 04",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.3.sp,
                        ),
                        color = Color(0xFFCBBBA9),
                        maxLines = 1,
                    )
                    Text(
                        text = "CAL. REV-72",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp,
                        ),
                        color = Color(0xFFE8643B),
                        maxLines = 1,
                    )
                }

                // Luxury ivory enamel dial + rose-titanium stepped bezel + all 4 Roman numerals
                Box(
                    modifier = Modifier.size(dialSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = size.minDimension * 0.485f
                        val bezelR = size.minDimension * 0.445f
                        val dialR = size.minDimension * 0.415f

                        // Stepped rose-titanium outer case
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF5A453B), Color(0xFF281E1A), Color(0xFF423129)),
                                start = Offset(cx - outerR, cy - outerR),
                                end = Offset(cx + outerR, cy + outerR),
                            ),
                            radius = outerR,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color(0xFF1A1310),
                            radius = bezelR,
                            center = Offset(cx, cy),
                        )

                        // Pure ivory recessed enamel face
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFCF8F4), Color(0xFFF5EFEB), Color(0xFFE6DBD0)),
                                center = Offset(cx - dialR * 0.22f, cy - dialR * 0.24f),
                                radius = dialR * 1.45f,
                            ),
                            radius = dialR,
                            center = Offset(cx, cy),
                        )

                        // Active terracotta sweep ring + dotted 60-tick inner calibration track
                        val arcR = dialR * 0.90f
                        drawCircle(
                            color = Color(0x1E3E2E26),
                            radius = arcR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.5.dp.toPx()),
                        )
                        drawCircle(
                            color = Color(0x3D6E5B4F),
                            radius = dialR * 0.84f,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 6f), 0f),
                            ),
                        )
                        drawArc(
                            color = Color(0xFFE8643B),
                            startAngle = -90f,
                            sweepAngle = smoothSweep.coerceAtLeast(6f),
                            useCenter = false,
                            topLeft = Offset(cx - arcR, cy - arcR),
                            size = Size(arcR * 2f, arcR * 2f),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // 60 hairline minute ticks & 12 major bars
                        for (i in 0 until 60) {
                            if (i == 0) continue
                            val rad = ((i * 6.0) - 90.0) * PI / 180.0
                            val isMajor = i % 5 == 0
                            val innerTick = dialR * (if (isMajor) 0.77f else 0.82f)
                            val outerTick = dialR * 0.87f
                            drawLine(
                                color = if (isMajor) Color(0xFF2B201A) else Color(0x556E5B4F),
                                start = Offset(
                                    cx + (cos(rad) * innerTick).toFloat(),
                                    cy + (sin(rad) * innerTick).toFloat(),
                                ),
                                end = Offset(
                                    cx + (cos(rad) * outerTick).toFloat(),
                                    cy + (sin(rad) * outerTick).toFloat(),
                                ),
                                strokeWidth = if (isMajor) 1.8.dp.toPx() else 0.85.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        // Glowing 12-o'clock terracotta crest pill bar
                        val crestW = 22.dp.toPx()
                        val crestH = 4.6.dp.toPx()
                        drawRoundRect(
                            color = Color(0x45E8643B),
                            topLeft = Offset(cx - crestW * 0.62f, cy - dialR * 0.93f - crestH * 0.5f),
                            size = Size(crestW * 1.24f, crestH * 2f),
                            cornerRadius = CornerRadius(crestH, crestH),
                        )
                        drawRoundRect(
                            color = Color(0xFFE8643B),
                            topLeft = Offset(cx - crestW / 2f, cy - dialR * 0.91f),
                            size = Size(crestW, crestH),
                            cornerRadius = CornerRadius(crestH / 2f, crestH / 2f),
                        )

                        // Sweeping terracotta chronometer blade with dark counterweight tail
                        rotate(degrees = smoothSweep, pivot = Offset(cx, cy)) {
                            drawLine(
                                color = Color(0xFF261C17),
                                start = Offset(cx, cy + dialR * 0.22f),
                                end = Offset(cx, cy),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = Color(0xFFE85A2F),
                                start = Offset(cx, cy),
                                end = Offset(cx, cy - dialR * 0.72f),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        // Central horological jewel pivot
                        drawCircle(color = Color(0xFF231A16), radius = 6.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(color = Color(0xFFE8643B), radius = 2.6.dp.toPx(), center = Offset(cx, cy))

                        // Subtle convex crystal highlight sheen
                        drawArc(
                            color = Color(0x42FFFFFF),
                            startAngle = -148f,
                            sweepAngle = 76f,
                            useCenter = false,
                            topLeft = Offset(cx - dialR * 0.94f, cy - dialR * 0.94f),
                            size = Size(dialR * 1.88f, dialR * 1.88f),
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    // All 4 Cardinal Roman Numerals (XII, III, VI, IX)
                    Text(
                        text = "XII",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = if (compactMode) 11.sp else 13.sp),
                        color = Color(0xFF2A1F1A),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = dialSize * 0.18f),
                    )
                    Text(
                        text = "III",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = if (compactMode) 10.sp else 12.sp),
                        color = Color(0xFF4A3B33),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = dialSize * 0.175f),
                    )
                    Text(
                        text = "IX",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = if (compactMode) 10.sp else 12.sp),
                        color = Color(0xFF4A3B33),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = dialSize * 0.175f),
                    )
                    Text(
                        text = "VI",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = if (compactMode) 9.sp else 11.sp),
                        color = Color(0xFF5A483E),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = dialSize * 0.128f),
                    )

                    // Silkscreen label above pivot
                    Text(
                        text = "SANCTUARY",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (compactMode) 7.sp else 8.sp,
                            letterSpacing = 1.6.sp,
                        ),
                        color = Color(0xFF7A665A),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = dialSize * 0.305f),
                    )

                    // Recessed dark digital counter pill tucked cleanly above VI
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1A1412),
                        border = BorderStroke(1.dp, Color(0xFF4B382F)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = dialSize * 0.228f),
                    ) {
                        Text(
                            text = formatted,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compactMode) 14.sp else 18.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color(0xFFFBF5EE),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.5.dp),
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "${tick.pomodoroPhase.label} · ${if (tick.isRunning) "In Deep Sanctuary Flow" else "Ready to Begin Flow"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFE8643B),
                        maxLines = 1,
                    )
                    Text(
                        text = "CYCLE 0$cycleNum OF 04 · TACTILE RESONANCE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                        ),
                        color = Color(0xFFA89484),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

// ── 3. KINETIC BAUHAUS RADIAL CHRONOMETER (Upgraded Paper Light Default) ────

@Composable
fun KineticBauhausRadialInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatStitchClockDisplay(tick)
    val dialSize = if (compactMode) 190.dp else 236.dp
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        (1f - tick.pomodoroProgress).coerceIn(0.04f, 1f)
    } else {
        ((tick.elapsedSeconds % 60) / 60f).coerceAtLeast(0.06f)
    }
    val litOrbitPips = (progress * 24f).toInt().coerceIn(1, 24)

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFFF7F0E8),
        border = BorderStroke(1.2.dp, Color(0xFFE2D3C2)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 370.dp else 460.dp)
            .testTag("clock_theme_warm_coral_ring"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Warm studio Bauhaus 24-ray compass backdrop + golden terracotta glow
            Canvas(modifier = Modifier.matchParentSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.48f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFE5D0), Color(0xFFF7F0E8), Color(0xFFF0E4D7)),
                        center = c,
                        radius = size.maxDimension * 0.72f,
                    ),
                )
                val rayOuter = size.maxDimension * 0.58f
                for (i in 0 until 24) {
                    val rad = (i * 15.0) * PI / 180.0
                    drawLine(
                        color = Color(0x14B85A32),
                        start = c,
                        end = Offset(c.x + (cos(rad) * rayOuter).toFloat(), c.y + (sin(rad) * rayOuter).toFloat()),
                        strokeWidth = 0.8.dp.toPx(),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = if (compactMode) 15.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Bauhaus studio top tag
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (tick.isRunning) Color(0xFFFF5A1F) else Color(0xFFB59F8E)),
                        )
                        Text(
                            text = if (tick.isRunning) "RECORDING DECK" else "BAUHAUS DECK",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                            ),
                            color = Color(0xFF4A3D34),
                            maxLines = 1,
                        )
                    }
                    Text(
                        text = "${litOrbitPips}/24 ORBIT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = Color(0xFFD94A17),
                        maxLines = 1,
                    )
                }

                // 3D Cast Ceramic Bezel + 24 Orbital Pips + Terracotta Sweep + Dark Charcoal CRT Center
                Box(
                    modifier = Modifier.size(dialSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val pipOrbitR = size.minDimension * 0.485f
                        val bezelR = size.minDimension * 0.435f
                        val ringR = size.minDimension * 0.375f
                        val strokeW = size.minDimension * 0.088f

                        // 24 Orbital satellite indicator pips (lit in glowing terracotta)
                        for (i in 0 until 24) {
                            val rad = ((i * 15.0) - 90.0) * PI / 180.0
                            val p = Offset(
                                cx + (cos(rad) * pipOrbitR).toFloat(),
                                cy + (sin(rad) * pipOrbitR).toFloat(),
                            )
                            val isLit = i < litOrbitPips
                            if (isLit) {
                                drawCircle(
                                    color = Color(0x40FF5A1F),
                                    radius = 4.6.dp.toPx(),
                                    center = p,
                                )
                            }
                            drawCircle(
                                color = if (isLit) Color(0xFFFF5A1F) else Color(0xFFCEBFB0),
                                radius = if (isLit) 2.4.dp.toPx() else 1.8.dp.toPx(),
                                center = p,
                            )
                        }

                        // 3D Ceramic outer bezel shell
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFFFBF7), Color(0xFFE9DBCC)),
                                start = Offset(cx - bezelR, cy - bezelR),
                                end = Offset(cx + bezelR, cy + bezelR),
                            ),
                            radius = bezelR,
                            center = Offset(cx, cy),
                        )

                        // Recessed warm track + thick terracotta conic sweep ring
                        drawCircle(
                            color = Color(0xFFE6D4C4),
                            radius = ringR,
                            center = Offset(cx, cy),
                            style = Stroke(width = strokeW),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color(0xFFFF984A), Color(0xFFFF5A1F), Color(0xFFAE3200), Color(0xFFFF984A)),
                            ),
                            startAngle = -90f,
                            sweepAngle = progress * 360f,
                            useCenter = false,
                            topLeft = Offset(cx - ringR, cy - ringR),
                            size = Size(ringR * 2f, ringR * 2f),
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )

                        // Recessed matte dark charcoal CRT center disc
                        val crtR = ringR - strokeW * 0.68f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF282523), Color(0xFF181615), Color(0xFF100F0E)),
                                center = Offset(cx - crtR * 0.2f, cy - crtR * 0.25f),
                                radius = crtR * 1.3f,
                            ),
                            radius = crtR,
                            center = Offset(cx, cy),
                        )
                        // Subtle CRT glass rim
                        drawCircle(
                            color = Color(0x28FFFFFF),
                            radius = crtR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = formatted,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compactMode) 28.sp else 36.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color(0xFFFFFAF5),
                            maxLines = 1,
                        )
                        Text(
                            text = if (tick.mode == StudyTimerMode.STOPWATCH) {
                                "CHRONO • ACTIVE"
                            } else {
                                "POMODORO • ${tick.pomodoroPhase.label}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                            ),
                            color = Color(0xFFFF9866),
                            maxLines = 1,
                        )
                    }
                }

                // 4 Bauhaus cycle pagination pips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(4) { idx ->
                        val activePip = idx == 0
                        Box(
                            modifier = Modifier
                                .size(width = if (activePip) 22.dp else 7.dp, height = 7.dp)
                                .clip(CircleShape)
                                .background(if (activePip) Color(0xFFFF5A1F) else Color(0xFFD9C4B0)),
                        )
                    }
                }
            }
        }
    }
}

// ── 4. QUANT SYNAPSE V4.0 CYBERNETIC LENS (New 7th Clock — Nebula Default) ──

@Composable
fun QuantSynapseLensInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatStitchClockDisplay(tick)
    val lensSize = if (compactMode) 190.dp else 238.dp
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        (1f - tick.pomodoroProgress).coerceIn(0.03f, 1f)
    } else {
        ((tick.elapsedSeconds % 60) / 60f).coerceAtLeast(0.05f)
    }
    val reducedMotion = motionIntensity == MotionIntensity.REDUCED

    val infinite = rememberInfiniteTransition(label = "quantSynapse")
    val horizonDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (reducedMotion) 60000 else 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "horizonDeg",
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF060812),
        border = BorderStroke(1.dp, Color(0xFF222D48)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 370.dp else 460.dp)
            .testTag("clock_theme_quant_synapse_lens"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Spatial obsidian quantum void with holographic horizon & cyber motes
            Canvas(modifier = Modifier.matchParentSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.48f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF141C34), Color(0xFF080C19), Color(0xFF04060D)),
                        center = c,
                        radius = size.maxDimension * 0.78f,
                    ),
                )
                // Event horizon ellipses
                drawCircle(
                    color = Color(0x1C38BDF8),
                    radius = size.minDimension * 0.50f,
                    center = c,
                    style = Stroke(width = 1.dp.toPx()),
                )
                drawCircle(
                    color = Color(0x18FF7A00),
                    radius = size.minDimension * 0.62f,
                    center = c,
                    style = Stroke(
                        width = 0.9.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f),
                    ),
                )
                val motes = listOf(
                    Triple(0.12f, 0.22f, Color(0xFF38BDF8)),
                    Triple(0.88f, 0.20f, Color(0xFFFF7A00)),
                    Triple(0.16f, 0.78f, Color(0xFFA855F7)),
                    Triple(0.84f, 0.80f, Color(0xFF38BDF8)),
                    Triple(0.76f, 0.36f, Color(0xFFFF984A)),
                )
                motes.forEach { (rx, ry, col) ->
                    drawCircle(
                        color = col.copy(alpha = 0.55f),
                        radius = 1.8.dp.toPx(),
                        center = Offset(size.width * rx, size.height * ry),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = if (compactMode) 15.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Quant Synapse telemetry top bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "QUANT SYNAPSE V4.0",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                        ),
                        color = Color(0xFF38BDF8),
                        maxLines = 1,
                    )
                    Text(
                        text = "0.84ms // COHERENT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                        ),
                        color = Color(0xFFFF984A),
                        maxLines = 1,
                    )
                }

                // Machined chamfered titanium spherical lens + cyan-to-orange glowing arc
                Box(
                    modifier = Modifier.size(lensSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerTitaniumR = size.minDimension * 0.475f
                        val bevelR = size.minDimension * 0.435f
                        val arcR = size.minDimension * 0.395f
                        val cockpitR = size.minDimension * 0.335f

                        // Outer machined titanium chamfer
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF3A4969), Color(0xFF141B2D), Color(0xFF283450)),
                                start = Offset(cx - outerTitaniumR, cy - outerTitaniumR),
                                end = Offset(cx + outerTitaniumR, cy + outerTitaniumR),
                            ),
                            radius = outerTitaniumR,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color(0xFF0A0F1D),
                            radius = bevelR,
                            center = Offset(cx, cy),
                        )

                        // Rotating holographic hairline reticle inside bevel
                        rotate(degrees = horizonDeg, pivot = Offset(cx, cy)) {
                            drawCircle(
                                color = Color(0x2E38BDF8),
                                radius = bevelR * 0.96f,
                                center = Offset(cx, cy),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 14f), 0f),
                                ),
                            )
                        }

                        // Dark recessed channel + Cyan-to-Orange glowing progress arc
                        drawCircle(
                            color = Color(0xFF141E33),
                            radius = arcR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 6.dp.toPx()),
                        )
                        val sweep = progress * 360f
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFFF7A00), Color(0xFFFF5A1F), Color(0xFF38BDF8)),
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(cx - arcR, cy - arcR),
                            size = Size(arcR * 2f, arcR * 2f),
                            style = Stroke(width = 6.5.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // Orbiting luminous satellite beacon at arc tip
                        val tipRad = ((sweep - 90f) * PI / 180.0)
                        val tipOffset = Offset(
                            cx + (cos(tipRad) * arcR).toFloat(),
                            cy + (sin(tipRad) * arcR).toFloat(),
                        )
                        drawCircle(
                            color = Color(0x66FF7A00),
                            radius = 8.dp.toPx(),
                            center = tipOffset,
                        )
                        drawCircle(
                            color = Color(0xFFFFF7ED),
                            radius = 3.2.dp.toPx(),
                            center = tipOffset,
                        )

                        // Deep concave obsidian cockpit core
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF141C30), Color(0xFF090D18), Color(0xFF04060D)),
                                center = Offset(cx, cy - cockpitR * 0.25f),
                                radius = cockpitR * 1.25f,
                            ),
                            radius = cockpitR,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color(0x3338BDF8),
                            radius = cockpitR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = "SYNAPSE CORE",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (compactMode) 8.sp else 9.sp,
                                letterSpacing = 1.4.sp,
                            ),
                            color = Color(0xFF38BDF8),
                            maxLines = 1,
                        )
                        Text(
                            text = formatted,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compactMode) 28.sp else 36.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color(0xFFF8FAFC),
                            maxLines = 1,
                        )
                        Text(
                            text = if (tick.mode == StudyTimerMode.STOPWATCH) {
                                "NEURAL CHRONO"
                            } else {
                                "${tick.focusDurationMinutes}M • ${tick.pomodoroPhase.label}"
                            },
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = if (compactMode) 8.sp else 9.sp,
                                letterSpacing = 1.sp,
                            ),
                            color = Color(0xFFFF984A),
                            maxLines = 1,
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 28.dp, height = 3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF38BDF8)),
                    )
                    Text(
                        text = "STABLE 48.0 kHz",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                        ),
                        color = Color(0xFF93A4C3),
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 28.dp, height = 3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF7A00)),
                    )
                }
            }
        }
    }
}
