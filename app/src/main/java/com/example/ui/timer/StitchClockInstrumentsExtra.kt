package com.example.ui.timer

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
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.StudyTimerMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Expanded Stitch 9:16 & 16:9 Adaptive Clock Instruments:
// 1. Sanctuary Silver Chronometer (Light Silver-Titanium + Ivory Enamel, 4 Roman Numerals)
// 2. Quant Ember V4 (3D Ground-Lift Cast Pedestal + 3-Tier Titanium + Terracotta Arc)
// 3. Quant Synapse V4 Adaptive (16:9 Neural Chrono + Live .00 Sub-Seconds ↔ 9:16 Mobile Lens)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SanctuarySilverChronometerInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    completedCycles: Int = 1,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatStitchClockDisplay(tick)
    val dialSize = if (compactMode) 196.dp else 244.dp
    val cycleNum = ((completedCycles - 1).coerceAtLeast(0) % 4) + 1
    val reducedMotion = motionIntensity == MotionIntensity.REDUCED

    // Sweeping second hand tracks elapsed seconds smoothly (or progress when idle)
    val secondHandTarget = if (tick.isActiveSession) {
        ((tick.elapsedSeconds % 60) / 60f) * 360f
    } else if (tick.mode == StudyTimerMode.POMODORO) {
        (tick.pomodoroProgress * 360f).coerceIn(0f, 360f)
    } else {
        0f
    }
    val smoothHandDeg by animateFloatAsState(
        targetValue = secondHandTarget,
        animationSpec = if (reducedMotion) {
            spring(dampingRatio = 1f, stiffness = 900f)
        } else {
            spring(dampingRatio = 0.84f, stiffness = 240f)
        },
        label = "sanctuarySilverHand",
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFFF7FAFD),
        border = BorderStroke(1.2.dp, Color(0xFFD7DADD)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 374.dp else 468.dp)
            .testTag("clock_theme_sanctuary_silver_light"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Soft daylight atmospheric wash + delicate concentric studio rings
            Canvas(modifier = Modifier.matchParentSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.48f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFBF7), Color(0xFFF7FAFD), Color(0xFFEAEEF3)),
                        center = c,
                        radius = size.maxDimension * 0.78f,
                    ),
                )
                for (ring in 1..3) {
                    drawCircle(
                        color = Color(0x16AE3200),
                        radius = size.minDimension * (0.36f + ring * 0.11f),
                        center = c,
                        style = Stroke(width = 0.8.dp.toPx()),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = if (compactMode) 15.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactMode) 9.dp else 12.dp),
            ) {
                // Header telemetry bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "SANCTUARY // SILVER IV",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                        ),
                        color = Color(0xFF474C52),
                        maxLines = 1,
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(0x18AE3200),
                        border = BorderStroke(1.dp, Color(0x38AE3200)),
                    ) {
                        Text(
                            text = "RESONANCE 98.4% · 432Hz",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp,
                            ),
                            color = Color(0xFFAE3200),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                // Brushed Silver-Ceramic Bezel + Ivory Enamel Dial + All 4 Roman Numerals
                Box(
                    modifier = Modifier.size(dialSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = size.minDimension * 0.49f
                        val stepBezelR = size.minDimension * 0.445f
                        val dialR = size.minDimension * 0.405f

                        // Soft floating drop shadow underneath ceramic case
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x28353B42), Color(0x0A353B42), Color.Transparent),
                                center = Offset(cx, cy + outerR * 0.88f),
                                radius = outerR * 0.92f,
                            ),
                            topLeft = Offset(cx - outerR * 0.86f, cy + outerR * 0.62f),
                            size = Size(outerR * 1.72f, outerR * 0.44f),
                        )

                        // Brushed light silver-ceramic outer ring (#E0E3E6 -> #E5E8EB -> #D7DADD)
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFF6F8FA), Color(0xFFE5E8EB), Color(0xFFD2D6DA)),
                                start = Offset(cx - outerR, cy - outerR),
                                end = Offset(cx + outerR, cy + outerR),
                            ),
                            radius = outerR,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color(0x99FFFFFF),
                            radius = outerR - 0.8.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.2.dp.toPx()),
                        )

                        // Stepped inner silver bezel (#D7DADD -> #E0E3E6 -> #F1F4F7)
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFD2D6DA), Color(0xFFE3E7EA), Color(0xFFF3F6F9)),
                                start = Offset(cx - stepBezelR, cy - stepBezelR),
                                end = Offset(cx + stepBezelR, cy + stepBezelR),
                            ),
                            radius = stepBezelR,
                            center = Offset(cx, cy),
                        )

                        // Hairline terracotta trim ring
                        drawCircle(
                            color = Color(0x40AE3200),
                            radius = dialR + 2.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )

                        // Luminous Ivory Enamel Dial (#F5EFEB)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFFFCF9), Color(0xFFF5EFEB), Color(0xFFE9E0D6)),
                                center = Offset(cx - dialR * 0.18f, cy - dialR * 0.22f),
                                radius = dialR * 1.45f,
                            ),
                            radius = dialR,
                            center = Offset(cx, cy),
                        )

                        // Dotted 60-tick dashed inner calibration track
                        val dottedTrackR = dialR * 0.88f
                        drawCircle(
                            color = Color(0x456E5E53),
                            radius = dottedTrackR,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.2f, 6.2f), 0f),
                            ),
                        )

                        // Subtle terracotta progress arc along enamel rim
                        val arcProgress = if (tick.mode == StudyTimerMode.POMODORO) {
                            (tick.pomodoroProgress * 360f).coerceAtLeast(8f)
                        } else {
                            ((tick.elapsedSeconds % 60) / 60f * 360f).coerceAtLeast(8f)
                        }
                        drawArc(
                            color = Color(0xFFAE3200),
                            startAngle = -90f,
                            sweepAngle = arcProgress,
                            useCenter = false,
                            topLeft = Offset(cx - dottedTrackR, cy - dottedTrackR),
                            size = Size(dottedTrackR * 2f, dottedTrackR * 2f),
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // 12 major radial hour bars
                        for (h in 0 until 12) {
                            val rad = ((h * 30.0) - 90.0) * PI / 180.0
                            val inR = dialR * (if (h % 3 == 0) 0.78f else 0.81f)
                            val outR = dialR * 0.90f
                            if (h != 0) {
                                drawLine(
                                    color = if (h % 3 == 0) Color(0xFF2D3133) else Color(0x88605851),
                                    start = Offset(cx + (cos(rad) * inR).toFloat(), cy + (sin(rad) * inR).toFloat()),
                                    end = Offset(cx + (cos(rad) * outR).toFloat(), cy + (sin(rad) * outR).toFloat()),
                                    strokeWidth = if (h % 3 == 0) 2.dp.toPx() else 1.2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        }

                        // Glowing 12-o'clock terracotta pill bar (signature Sanctuary crest)
                        val crestW = 24.dp.toPx()
                        val crestH = 5.dp.toPx()
                        drawRoundRect(
                            color = Color(0x38AE3200),
                            topLeft = Offset(cx - crestW * 0.62f, cy - dialR * 0.94f - crestH * 0.5f),
                            size = Size(crestW * 1.24f, crestH * 2f),
                            cornerRadius = CornerRadius(crestH, crestH),
                        )
                        drawRoundRect(
                            brush = Brush.horizontalGradient(listOf(Color(0xFFAE3200), Color(0xFFE85D2E), Color(0xFFAE3200))),
                            topLeft = Offset(cx - crestW / 2f, cy - dialR * 0.92f),
                            size = Size(crestW, crestH),
                            cornerRadius = CornerRadius(crestH / 2f, crestH / 2f),
                        )

                        // Diagonal optical crystal reflection sheen
                        drawArc(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0x88FFFFFF), Color(0x28FFFFFF), Color.Transparent),
                                start = Offset(cx - dialR, cy - dialR),
                                end = Offset(cx + dialR * 0.4f, cy + dialR * 0.2f),
                            ),
                            startAngle = -152f,
                            sweepAngle = 84f,
                            useCenter = false,
                            topLeft = Offset(cx - dialR * 0.93f, cy - dialR * 0.93f),
                            size = Size(dialR * 1.86f, dialR * 1.86f),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // Sweeping terracotta blade hand with #2E2824 counterweight tail
                        rotate(degrees = smoothHandDeg, pivot = Offset(cx, cy)) {
                            drawLine(
                                color = Color(0xFF2E2824),
                                start = Offset(cx, cy + dialR * 0.24f),
                                end = Offset(cx, cy),
                                strokeWidth = 3.2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = Color(0xFFD94616),
                                start = Offset(cx, cy),
                                end = Offset(cx, cy - dialR * 0.72f),
                                strokeWidth = 2.6.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        // Dark metallic central jewel cap with glowing orange dot
                        drawCircle(color = Color(0xFF2E2824), radius = 6.5.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(color = Color(0xFFFF6833), radius = 2.6.dp.toPx(), center = Offset(cx, cy))
                    }

                    // All 4 Cardinal Roman Numerals (XII, III, VI, IX)
                    Text(
                        text = "XII",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = if (compactMode) 11.sp else 13.sp),
                        color = Color(0xFF2D3133),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = dialSize * 0.195f),
                    )
                    Text(
                        text = "III",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = if (compactMode) 10.sp else 12.sp),
                        color = Color(0xFF47423D),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = dialSize * 0.185f),
                    )
                    Text(
                        text = "IX",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = if (compactMode) 10.sp else 12.sp),
                        color = Color(0xFF47423D),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = dialSize * 0.185f),
                    )
                    Text(
                        text = "VI",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = if (compactMode) 9.sp else 11.sp),
                        color = Color(0xFF5A524B),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = dialSize * 0.132f),
                    )

                    // Terracotta silkscreen dial brand above pivot
                    Text(
                        text = "SANCTUARY CHRONOMETER",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compactMode) 6.5.sp else 7.5.sp,
                            letterSpacing = 1.1.sp,
                        ),
                        color = Color(0xFFAE3200),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = dialSize * 0.315f),
                    )

                    // Recessed dark pill digital counter tucked cleanly above VI
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF2D3133),
                        border = BorderStroke(1.dp, Color(0xFF474D52)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = dialSize * 0.235f),
                    ) {
                        Text(
                            text = formatted,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compactMode) 14.sp else 18.sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color(0xFFFFFAF5),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.5.dp),
                        )
                    }
                }

                // Calibrated Sanctuary footer telemetry
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "${tick.pomodoroPhase.label} • ${if (tick.isRunning) "In Deep Sanctuary Flow" else "Ready to Begin Flow"}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF2D3133),
                        maxLines = 1,
                    )
                    Text(
                        text = "CYCLE 0$cycleNum OF 04 • TACTILE RESONANCE CALIBRATED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                        ),
                        color = Color(0xFF7B6B5F),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

// ── 2. QUANT EMBER V4 (Pure Terracotta + 3D Ground-Lift Cast Pedestal) ──────

@Composable
fun QuantSynapseEmberInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatStitchClockDisplay(tick)
    val lensSize = if (compactMode) 198.dp else 244.dp
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        (1f - tick.pomodoroProgress).coerceIn(0.04f, 1f)
    } else {
        ((tick.elapsedSeconds % 60) / 60f).coerceAtLeast(0.06f)
    }
    val reducedMotion = motionIntensity == MotionIntensity.REDUCED

    val infinite = rememberInfiniteTransition(label = "quantEmberPulse")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (reducedMotion) 4000 else 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulseAlpha",
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = Color(0xFF080B0F),
        border = BorderStroke(1.dp, Color(0xFF263042)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 374.dp else 468.dp)
            .testTag("clock_theme_quant_synapse_ember"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Deep obsidian backdrop + warm ember ground-lift ambient pedestal glow
            Canvas(modifier = Modifier.matchParentSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.48f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF151A24), Color(0xFF0A0D13), Color(0xFF05070A)),
                        center = c,
                        radius = size.maxDimension * 0.80f,
                    ),
                )
                // Warm orange ambient bounce light under floating sphere
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x36FF5A1F), Color(0x14FF5A1F), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.82f),
                        radius = size.width * 0.42f,
                    ),
                    topLeft = Offset(size.width * 0.14f, size.height * 0.68f),
                    size = Size(size.width * 0.72f, size.height * 0.24f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = if (compactMode) 15.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactMode) 8.dp else 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "QUANT EMBER V4.0",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                        ),
                        color = Color(0xFFFF7A3D),
                        maxLines = 1,
                    )
                    Text(
                        text = "STABLE 48.0 kHz",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                        ),
                        color = Color(0xFF8C9BB0),
                        maxLines = 1,
                    )
                }

                // 3-Tier Chamfered Titanium Bezel + Dual Dashed Calibration + Terracotta Sweep Arm
                Box(
                    modifier = Modifier.size(lensSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.47f
                        val outerR = size.minDimension * 0.465f
                        val midBezelR = size.minDimension * 0.428f
                        val trenchR = size.minDimension * 0.398f
                        val dashOuterR = size.minDimension * 0.382f
                        val dashInnerR = size.minDimension * 0.352f
                        val cockpitR = size.minDimension * 0.315f

                        // 3D Ground-lift dark contact shadow pedestal
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xDD000000), Color(0x66000000), Color.Transparent),
                                center = Offset(cx, cy + outerR * 0.98f),
                                radius = outerR * 0.85f,
                            ),
                            topLeft = Offset(cx - outerR * 0.78f, cy + outerR * 0.78f),
                            size = Size(outerR * 1.56f, outerR * 0.34f),
                        )

                        // Tier 1: Outer chamfered titanium bezel (#424C5E -> #1C222B -> #070A0E)
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF424C5E), Color(0xFF1C222B), Color(0xFF070A0E)),
                                start = Offset(cx - outerR, cy - outerR),
                                end = Offset(cx + outerR, cy + outerR),
                            ),
                            radius = outerR,
                            center = Offset(cx, cy),
                        )
                        // Crisp top specular rim
                        drawArc(
                            color = Color(0x66CBD5E1),
                            startAngle = -148f,
                            sweepAngle = 116f,
                            useCenter = false,
                            topLeft = Offset(cx - outerR + 1.dp.toPx(), cy - outerR + 1.dp.toPx()),
                            size = Size((outerR - 1.dp.toPx()) * 2f, (outerR - 1.dp.toPx()) * 2f),
                            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // Tier 2: Inner beveled titanium ring
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF181E27), Color(0xFF2D3647), Color(0xFF0B0F15)),
                                start = Offset(cx - midBezelR, cy - midBezelR),
                                end = Offset(cx + midBezelR, cy + midBezelR),
                            ),
                            radius = midBezelR,
                            center = Offset(cx, cy),
                        )

                        // Tier 3: Deep recessed chamber trench (#080B0F)
                        drawCircle(color = Color(0xFF080B0F), radius = trenchR, center = Offset(cx, cy))

                        // Dual concentric dashed calibration tick circles
                        drawCircle(
                            color = Color(0x555A687D),
                            radius = dashOuterR,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 7f), 0f),
                            ),
                        )
                        drawCircle(
                            color = Color(0x385A687D),
                            radius = dashInnerR,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 9f), 0f),
                            ),
                        )

                        // 4 Cardinal ticks (12 o'clock glowing #FF5A1F, 3/6/9 #5A687D)
                        for (cIdx in 0 until 4) {
                            val rad = ((cIdx * 90.0) - 90.0) * PI / 180.0
                            val inTick = dashInnerR * 0.94f
                            val outTick = trenchR * 0.97f
                            drawLine(
                                color = if (cIdx == 0) Color(0xFFFF5A1F) else Color(0xFF5A687D),
                                start = Offset(cx + (cos(rad) * inTick).toFloat(), cy + (sin(rad) * inTick).toFloat()),
                                end = Offset(cx + (cos(rad) * outTick).toFloat(), cy + (sin(rad) * outTick).toFloat()),
                                strokeWidth = if (cIdx == 0) 3.dp.toPx() else 2.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        // Glowing #FF5A1F terracotta progress arc + ambient outer halo
                        val sweep = progress * 360f
                        drawArc(
                            color = Color(0x35FF5A1F),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(cx - dashOuterR, cy - dashOuterR),
                            size = Size(dashOuterR * 2f, dashOuterR * 2f),
                            style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(Color(0xFFFF8C42), Color(0xFFFF5A1F), Color(0xFFD93E0B), Color(0xFFFF8C42)),
                            ),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(cx - dashOuterR, cy - dashOuterR),
                            size = Size(dashOuterR * 2f, dashOuterR * 2f),
                            style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // Sweeping indicator arm with glowing beacon tip & fading radial tail
                        rotate(degrees = sweep, pivot = Offset(cx, cy)) {
                            drawLine(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFFFF7A3D), Color(0x44FF5A1F), Color.Transparent),
                                    startY = cy - dashOuterR,
                                    endY = cy - cockpitR * 0.65f,
                                ),
                                start = Offset(cx, cy - dashOuterR),
                                end = Offset(cx, cy - cockpitR * 0.65f),
                                strokeWidth = 2.4.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawCircle(color = Color(0x66FF5A1F), radius = 8.dp.toPx(), center = Offset(cx, cy - dashOuterR))
                            drawCircle(color = Color(0xFFFFF5EB), radius = 3.2.dp.toPx(), center = Offset(cx, cy - dashOuterR))
                        }

                        // Concave obsidian cockpit core
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF151B26), Color(0xFF0B0F16), Color(0xFF05070A)),
                                center = Offset(cx, cy - cockpitR * 0.25f),
                                radius = cockpitR * 1.3f,
                            ),
                            radius = cockpitR,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color(0x38FF5A1F),
                            radius = cockpitR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }

                    // Cockpit HUD centered slightly above vertical middle to align with cy = 0.47f
                    Column(
                        modifier = Modifier.padding(bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x22FF5A1F),
                            border = BorderStroke(0.8.dp, Color(0x55FF5A1F)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF5A1F).copy(alpha = if (tick.isRunning) pulseAlpha else 0.7f)),
                                )
                                Text(
                                    text = "SYNAPSE CORE",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (compactMode) 7.sp else 8.sp,
                                        letterSpacing = 1.1.sp,
                                    ),
                                    color = Color(0xFFFF8C5A),
                                    maxLines = 1,
                                )
                            }
                        }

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
                                "QUANTUM CHRONO"
                            } else {
                                "QUANTUM SPRINT • ${tick.focusDurationMinutes}M"
                            },
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = if (compactMode) 7.5.sp else 8.5.sp,
                                letterSpacing = 0.9.sp,
                            ),
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

// ── 3. QUANT SYNAPSE V4.0 ADAPTIVE (16:9 Neural Chrono ↔ 9:16 Mobile Lens) ──

@Composable
fun QuantSynapseAdaptiveLensInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    completedCycles: Int = 1,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatStitchClockDisplay(tick)
    val lensSize = if (compactMode) 196.dp else 258.dp
    val progress = if (tick.mode == StudyTimerMode.POMODORO) {
        (1f - tick.pomodoroProgress).coerceIn(0.03f, 1f)
    } else {
        ((tick.elapsedSeconds % 60) / 60f).coerceAtLeast(0.05f)
    }
    val reducedMotion = motionIntensity == MotionIntensity.REDUCED
    val cycleNum = ((completedCycles - 1).coerceAtLeast(0) % 4) + 1

    // Leaf-isolated live .00 sub-seconds ONLY on wide 16:9 layout while running
    var centiseconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(tick.isRunning, compactMode, reducedMotion) {
        if (!tick.isRunning || compactMode || reducedMotion) {
            centiseconds = 0
        } else {
            while (true) {
                delay(50L)
                centiseconds = (centiseconds + 5) % 100
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "quantAdaptive")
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
            .widthIn(max = if (compactMode) 374.dp else 500.dp)
            .testTag("clock_theme_quant_synapse_lens"),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Spatial obsidian quantum void with holographic horizon & floating pedestal glow
            Canvas(modifier = Modifier.matchParentSize()) {
                val c = Offset(size.width * 0.5f, size.height * 0.48f)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF141C34), Color(0xFF080C19), Color(0xFF04060D)),
                        center = c,
                        radius = size.maxDimension * 0.80f,
                    ),
                )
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
                // Ground pedestal bounce glow
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x2E38BDF8), Color(0x14FF7A00), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.84f),
                        radius = size.width * 0.44f,
                    ),
                    topLeft = Offset(size.width * 0.14f, size.height * 0.72f),
                    size = Size(size.width * 0.72f, size.height * 0.22f),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = if (compactMode) 15.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactMode) 9.dp else 12.dp),
            ) {
                // Header strip adapts cleanly between 16:9 Neural Chrono and 9:16 Mobile
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (compactMode) "QUANT SYNAPSE // 9:16" else "QUANT SYNAPSE V4.0 // NEURAL CHRONO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.1.sp,
                        ),
                        color = Color(0xFF38BDF8),
                        maxLines = 1,
                    )
                    Text(
                        text = if (compactMode) "48.0 kHz" else "0.84ms // COHERENT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                        ),
                        color = Color(0xFFFF984A),
                        maxLines = 1,
                    )
                }

                // Monumental 16:9 Floating Spherical Titanium Lens ↔ Sculpted 9:16 Mobile Lens
                Box(
                    modifier = Modifier.size(lensSize),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.47f
                        val outerTitaniumR = size.minDimension * 0.472f
                        val ribbedBezelR = size.minDimension * 0.432f
                        val arcR = size.minDimension * 0.392f
                        val cockpitR = size.minDimension * 0.330f

                        // 3D Contact shadow underneath floating sphere
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xDD000000), Color(0x55000000), Color.Transparent),
                                center = Offset(cx, cy + outerTitaniumR * 0.98f),
                                radius = outerTitaniumR * 0.84f,
                            ),
                            topLeft = Offset(cx - outerTitaniumR * 0.78f, cy + outerTitaniumR * 0.79f),
                            size = Size(outerTitaniumR * 1.56f, outerTitaniumR * 0.32f),
                        )

                        // Cast Titanium Chamfer Ring (#4E5B70 -> #1D232E -> #07090D)
                        drawCircle(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF4E5B70), Color(0xFF1D232E), Color(0xFF07090D)),
                                start = Offset(cx - outerTitaniumR, cy - outerTitaniumR),
                                end = Offset(cx + outerTitaniumR, cy + outerTitaniumR),
                            ),
                            radius = outerTitaniumR,
                            center = Offset(cx, cy),
                        )
                        drawArc(
                            color = Color(0x70E2E8F0),
                            startAngle = -150f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(cx - outerTitaniumR + 1.dp.toPx(), cy - outerTitaniumR + 1.dp.toPx()),
                            size = Size((outerTitaniumR - 1.dp.toPx()) * 2f, (outerTitaniumR - 1.dp.toPx()) * 2f),
                            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // Anodized inner bezel chamber
                        drawCircle(color = Color(0xFF0A0F1D), radius = ribbedBezelR, center = Offset(cx, cy))

                        if (!compactMode) {
                            // 16:9 Desktop Lens: 72 anodized radial micro-ribs around bezel
                            for (i in 0 until 72) {
                                val rad = ((i * 5.0) - 90.0) * PI / 180.0
                                val isCardinal = i % 18 == 0
                                val inR = ribbedBezelR * (if (isCardinal) 0.91f else 0.94f)
                                val outR = ribbedBezelR * 0.99f
                                drawLine(
                                    color = if (isCardinal) Color(0x9938BDF8) else Color(0x2894A3B8),
                                    start = Offset(cx + (cos(rad) * inR).toFloat(), cy + (sin(rad) * inR).toFloat()),
                                    end = Offset(cx + (cos(rad) * outR).toFloat(), cy + (sin(rad) * outR).toFloat()),
                                    strokeWidth = if (isCardinal) 2.dp.toPx() else 0.9.dp.toPx(),
                                )
                            }
                        } else {
                            // 9:16 Mobile Lens: Dual concentric dashed calibration tracks + 4 cardinal ticks
                            drawCircle(
                                color = Color(0x4838BDF8),
                                radius = ribbedBezelR * 0.95f,
                                center = Offset(cx, cy),
                                style = Stroke(
                                    width = 1.1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 7f), 0f),
                                ),
                            )
                            drawCircle(
                                color = Color(0x2E94A3B8),
                                radius = arcR * 0.90f,
                                center = Offset(cx, cy),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 9f), 0f),
                                ),
                            )
                            for (cIdx in 0 until 4) {
                                val rad = ((cIdx * 90.0) - 90.0) * PI / 180.0
                                drawLine(
                                    color = if (cIdx == 0) Color(0xFFFF5A1F) else Color(0xFF5A687D),
                                    start = Offset(cx + (cos(rad) * arcR * 0.88f).toFloat(), cy + (sin(rad) * arcR * 0.88f).toFloat()),
                                    end = Offset(cx + (cos(rad) * ribbedBezelR * 0.98f).toFloat(), cy + (sin(rad) * ribbedBezelR * 0.98f).toFloat()),
                                    strokeWidth = if (cIdx == 0) 2.6.dp.toPx() else 1.8.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                        }

                        // Rotating holographic cyan reticle
                        rotate(degrees = horizonDeg, pivot = Offset(cx, cy)) {
                            drawCircle(
                                color = Color(0x2838BDF8),
                                radius = cockpitR * 1.07f,
                                center = Offset(cx, cy),
                                style = Stroke(
                                    width = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 14f), 0f),
                                ),
                            )
                        }

                        // Recessed track + Cyan-to-Orange gradient sweep arc
                        drawCircle(
                            color = Color(0xFF141E33),
                            radius = arcR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 6.dp.toPx()),
                        )
                        val sweep = progress * 360f
                        drawArc(
                            color = Color(0x2838BDF8),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(cx - arcR, cy - arcR),
                            size = Size(arcR * 2f, arcR * 2f),
                            style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round),
                        )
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

                        // Revolving satellite beacon + fading radial tail on 9:16
                        rotate(degrees = sweep, pivot = Offset(cx, cy)) {
                            if (compactMode) {
                                drawLine(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFF7A00), Color(0x3338BDF8), Color.Transparent),
                                        startY = cy - arcR,
                                        endY = cy - cockpitR * 0.68f,
                                    ),
                                    start = Offset(cx, cy - arcR),
                                    end = Offset(cx, cy - cockpitR * 0.68f),
                                    strokeWidth = 2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                            drawCircle(color = Color(0x6638BDF8), radius = 9.dp.toPx(), center = Offset(cx, cy - arcR))
                            drawCircle(color = Color(0x99FF7A00), radius = 5.5.dp.toPx(), center = Offset(cx, cy - arcR))
                            drawCircle(color = Color(0xFFFFFFFF), radius = 2.8.dp.toPx(), center = Offset(cx, cy - arcR))
                        }

                        // Deep concave obsidian cockpit core
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF151E34), Color(0xFF090E1B), Color(0xFF04060D)),
                                center = Offset(cx, cy - cockpitR * 0.25f),
                                radius = cockpitR * 1.28f,
                            ),
                            radius = cockpitR,
                            center = Offset(cx, cy),
                        )
                        drawCircle(
                            color = Color(0x3838BDF8),
                            radius = cockpitR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )

                        // Diagonal optical curved glass sheen across lens dome
                        drawArc(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0x45FFFFFF), Color(0x1638BDF8), Color.Transparent),
                                start = Offset(cx - cockpitR, cy - cockpitR),
                                end = Offset(cx + cockpitR * 0.5f, cy),
                            ),
                            startAngle = -148f,
                            sweepAngle = 78f,
                            useCenter = false,
                            topLeft = Offset(cx - cockpitR * 0.90f, cy - cockpitR * 0.90f),
                            size = Size(cockpitR * 1.80f, cockpitR * 1.80f),
                            style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    // Cockpit HUD
                    Column(
                        modifier = Modifier.padding(bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (compactMode) 2.dp else 4.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x2238BDF8),
                            border = BorderStroke(0.8.dp, Color(0x5038BDF8)),
                        ) {
                            Text(
                                text = if (compactMode) "SYNAPSE CORE" else "NEURAL CHRONO",
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (compactMode) 7.5.sp else 8.5.sp,
                                    letterSpacing = 1.3.sp,
                                ),
                                color = Color(0xFF7DD3FC),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }

                        Text(
                            text = formatted,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compactMode) 28.sp else 40.sp,
                                letterSpacing = (-1).sp,
                                fontFeatureSettings = "tnum",
                            ),
                            color = Color(0xFFF8FAFC),
                            maxLines = 1,
                        )

                        if (!compactMode) {
                            // 16:9 Live .00 Sub-Seconds Ribbon + Flow Cycle
                            Text(
                                text = ".%02d  |  FLOW CYCLE 0%d/04".format(centiseconds, cycleNum),
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.sp,
                                    letterSpacing = 1.sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = Color(0xFFFF984A),
                                maxLines = 1,
                            )
                        } else {
                            Text(
                                text = if (tick.mode == StudyTimerMode.STOPWATCH) {
                                    "NEURAL CHRONO"
                                } else {
                                    "${tick.focusDurationMinutes}M • ${tick.pomodoroPhase.label}"
                                },
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 8.sp,
                                    letterSpacing = 1.sp,
                                ),
                                color = Color(0xFFFF984A),
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Bottom quantum telemetry footer
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 22.dp, height = 3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF38BDF8)),
                    )
                    Text(
                        text = if (compactMode) {
                            "STABLE 48.0 kHz"
                        } else {
                            "QUANTUM COMPUTE • SYNAPSE 04 • ${if (tick.isRunning) "FLOW ACTIVE" else "READY"}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 9.5.sp,
                            letterSpacing = 1.sp,
                        ),
                        color = Color(0xFF93A4C3),
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 22.dp, height = 3.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF7A00)),
                    )
                }
            }
        }
    }
}
