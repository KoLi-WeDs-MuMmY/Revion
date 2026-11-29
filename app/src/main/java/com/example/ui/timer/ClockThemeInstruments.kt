package com.example.ui.timer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ClockThemeId
import com.example.model.LiveClockTick
import com.example.model.MotionIntensity
import com.example.model.StudyTimerMode
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// Phase 1.7.0+ — Unified 9-Clock Instrument Dispatcher & Previews
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Isolated leaf clock stage dispatcher rendering whichever of the 9 Clock Themes
 * is active. Only this leaf subscribes to StateFlow<LiveClockTick>.
 */
@Composable
fun ClockThemeStageLeaf(
    clockTickFlow: StateFlow<LiveClockTick>,
    clockTheme: ClockThemeId,
    motionIntensity: MotionIntensity,
    compactMode: Boolean,
    completedCycles: Int = 1,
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
        ClockThemeId.GROK_BOT_ORB -> GrokBotV38FocusCoreInstrument(
            clockTickFlow = clockTickFlow,
            motionIntensity = motionIntensity,
            compactMode = compactMode,
            modifier = modifier,
        )
        ClockThemeId.TWILIGHT_SANCTUARY_ANALOG -> SanctuaryEnamelChronometerInstrument(
            clockTickFlow = clockTickFlow,
            motionIntensity = motionIntensity,
            compactMode = compactMode,
            completedCycles = completedCycles,
            modifier = modifier,
        )
        ClockThemeId.WARM_CORAL_RING -> KineticBauhausRadialInstrument(
            clockTickFlow = clockTickFlow,
            motionIntensity = motionIntensity,
            compactMode = compactMode,
            modifier = modifier,
        )
        ClockThemeId.QUANT_SYNAPSE_LENS -> QuantSynapseAdaptiveLensInstrument(
            clockTickFlow = clockTickFlow,
            motionIntensity = motionIntensity,
            compactMode = compactMode,
            completedCycles = completedCycles,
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
        ClockThemeId.SANCTUARY_SILVER_LIGHT -> SanctuarySilverChronometerInstrument(
            clockTickFlow = clockTickFlow,
            motionIntensity = motionIntensity,
            compactMode = compactMode,
            completedCycles = completedCycles,
            modifier = modifier,
        )
        ClockThemeId.QUANT_SYNAPSE_EMBER -> QuantSynapseEmberInstrument(
            clockTickFlow = clockTickFlow,
            motionIntensity = motionIntensity,
            compactMode = compactMode,
            modifier = modifier,
        )
    }
}

// ── AMOLED ZEN HALO (Optional Minimalist Clock) ─────────────────────────────

@Composable
fun AmoledZenHaloInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formatted = formatStitchClockDisplay(tick)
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

// ── SETTINGS & QUICK-PICKER THUMBNAIL PREVIEWS FOR ALL 7 CLOCK THEMES ───────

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
                    Canvas(modifier = Modifier.size(50.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(Color(0x4438BDF8), radius = size.minDimension * 0.48f, center = c, style = Stroke(1.4.dp.toPx()))
                        drawCircle(Color(0xFF1E293B), radius = size.minDimension * 0.36f, center = c)
                        drawRoundRect(
                            color = Color(0xFF04060A),
                            topLeft = Offset(c.x - 12.dp.toPx(), c.y - 6.dp.toPx()),
                            size = Size(24.dp.toPx(), 12.dp.toPx()),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                        drawRoundRect(
                            color = Color(0xFF38BDF8),
                            topLeft = Offset(c.x - 7.dp.toPx(), c.y - 4.dp.toPx()),
                            size = Size(3.6.dp.toPx(), 8.dp.toPx()),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                        )
                        drawRoundRect(
                            color = Color(0xFF38BDF8),
                            topLeft = Offset(c.x + 3.4.dp.toPx(), c.y - 4.dp.toPx()),
                            size = Size(3.6.dp.toPx(), 8.dp.toPx()),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                        )
                    }
                    Text(
                        text = "50:00",
                        style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 22.sp),
                        color = Color(0xFFF8FAFC),
                    )
                }
            }
            ClockThemeId.TWILIGHT_SANCTUARY_ANALOG -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Canvas(modifier = Modifier.size(56.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.45f
                        drawCircle(Color(0xFF4B382F), radius = r + 2.5.dp.toPx(), center = c)
                        drawCircle(Color(0xFFF5EFEB), radius = r, center = c)
                        drawArc(
                            color = Color(0xFFE8643B),
                            startAngle = -90f,
                            sweepAngle = 215f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 0.84f, c.y - r * 0.84f),
                            size = Size(r * 1.68f, r * 1.68f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawLine(Color(0xFFE85A2F), c, Offset(c.x + r * 0.46f, c.y - r * 0.36f), strokeWidth = 2.dp.toPx())
                        drawCircle(Color(0xFF231A16), radius = 3.dp.toPx(), center = c)
                    }
                    Text(
                        text = "50:00",
                        style = TextStyle(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, fontSize = 22.sp),
                        color = Color(0xFFF8F2EA),
                    )
                }
            }
            ClockThemeId.WARM_CORAL_RING -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(70.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.38f
                        val pipR = size.minDimension * 0.48f
                        for (i in 0 until 12) {
                            val rad = (i * 30.0 - 90.0) * PI / 180.0
                            drawCircle(
                                color = if (i < 8) Color(0xFFFF5A1F) else Color(0xFFCBBBA9),
                                radius = 1.6.dp.toPx(),
                                center = Offset(c.x + (cos(rad) * pipR).toFloat(), c.y + (sin(rad) * pipR).toFloat()),
                            )
                        }
                        drawCircle(Color(0xFFEAD9C9), radius = r, center = c, style = Stroke(width = 6.dp.toPx()))
                        drawArc(
                            color = Color(0xFFFF5A1F),
                            startAngle = -90f,
                            sweepAngle = 250f,
                            useCenter = false,
                            topLeft = Offset(c.x - r, c.y - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawCircle(Color(0xFF181615), radius = r * 0.72f, center = c)
                    }
                    Text(
                        text = "50:00",
                        style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        color = Color.White,
                    )
                }
            }
            ClockThemeId.QUANT_SYNAPSE_LENS -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(68.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.42f
                        drawCircle(Color(0xFF1F2B45), radius = r + 3.dp.toPx(), center = c)
                        drawArc(
                            brush = Brush.sweepGradient(listOf(Color(0xFF38BDF8), Color(0xFFFF7A00), Color(0xFF38BDF8))),
                            startAngle = -90f,
                            sweepAngle = 260f,
                            useCenter = false,
                            topLeft = Offset(c.x - r, c.y - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawCircle(Color(0xFF070A15), radius = r * 0.78f, center = c)
                    }
                    Text(
                        text = "50:00",
                        style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                        color = Color(0xFF38BDF8),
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
                                text = "50:00",
                                style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 17.sp),
                                color = Color(0xFFFFEBD0),
                            )
                        }
                    }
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
            ClockThemeId.SANCTUARY_SILVER_LIGHT -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Canvas(modifier = Modifier.size(58.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.44f
                        drawCircle(
                            brush = Brush.linearGradient(listOf(Color(0xFFF3F6F9), Color(0xFFD2D6DA))),
                            radius = r + 3.dp.toPx(),
                            center = c,
                        )
                        drawCircle(Color(0xFFF5EFEB), radius = r, center = c)
                        drawCircle(Color(0x38AE3200), radius = r + 0.5.dp.toPx(), center = c, style = Stroke(1.dp.toPx()))
                        drawRoundRect(
                            color = Color(0xFFAE3200),
                            topLeft = Offset(c.x - 6.dp.toPx(), c.y - r * 0.88f),
                            size = Size(12.dp.toPx(), 2.6.dp.toPx()),
                            cornerRadius = CornerRadius(1.3.dp.toPx(), 1.3.dp.toPx()),
                        )
                        drawLine(Color(0xFF2E2824), Offset(c.x - r * 0.14f, c.y + r * 0.14f), c, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                        drawLine(Color(0xFFD94616), c, Offset(c.x + r * 0.44f, c.y - r * 0.34f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(Color(0xFF2E2824), radius = 2.8.dp.toPx(), center = c)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF2D3133),
                    ) {
                        Text(
                            text = "50:00",
                            style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp),
                            color = Color(0xFFFFFAF5),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            ClockThemeId.QUANT_SYNAPSE_EMBER -> {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(70.dp)) {
                        val c = Offset(size.width / 2f, size.height * 0.48f)
                        val r = size.minDimension * 0.40f
                        drawOval(
                            color = Color(0x45FF5A1F),
                            topLeft = Offset(c.x - r * 0.85f, c.y + r * 0.80f),
                            size = Size(r * 1.70f, r * 0.36f),
                        )
                        drawCircle(
                            brush = Brush.linearGradient(listOf(Color(0xFF424C5E), Color(0xFF1C222B), Color(0xFF070A0E))),
                            radius = r + 3.5.dp.toPx(),
                            center = c,
                        )
                        drawCircle(Color(0xFF080B0F), radius = r, center = c)
                        drawArc(
                            color = Color(0xFFFF5A1F),
                            startAngle = -90f,
                            sweepAngle = 245f,
                            useCenter = false,
                            topLeft = Offset(c.x - r * 0.88f, c.y - r * 0.88f),
                            size = Size(r * 1.76f, r * 1.76f),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawCircle(Color(0xFF0B0F16), radius = r * 0.72f, center = c)
                    }
                    Text(
                        text = "50:00",
                        style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 11.sp),
                        color = Color(0xFFFF8C5A),
                    )
                }
            }
        }
    }
}
