package com.example.ui.timer

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.LiveClockTick
import com.example.model.PomodoroPhase
import com.example.model.StudyTimerMode
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private fun formatRadioTimecode(tick: LiveClockTick): String {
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
 * Tactile Skeuomorphic MINICOMP U2 Studio Hardware Timer
 * Modeled faithfully on the Neo-Analog Studio Instrumentation spec:
 * - Protruding top-right cable stem with gold/orange collar + right-edge knurled jog-wheel
 * - Matte anodized aluminum chassis (#F4F5F8 -> #E2E6EB -> #CBD2DC)
 * - Recessed vacuum-tube CRT VU meter bay with luminous sweeping needle & phosphor readout
 * - Elevated perforated speaker sub-plate with functional • MIX (Pomodoro/Stopwatch) toggle
 * - Three extruded mechanical push keys (IN tagger, Lock focus-arm, glowing orange Power)
 * - Interactive COMPRESS (Focus duration) & glowing MAKE-UP (Break/Phase) concave rotary dials
 */
@Composable
fun HardwareRadioU2ClockInstrument(
    clockTickFlow: StateFlow<LiveClockTick>,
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
    val tick by clockTickFlow.collectAsStateWithLifecycle()
    val formattedTime = formatRadioTimecode(tick)

    // Smooth analog VU needle sweep across the -30 dB to 0 dB scale
    val targetNeedleAngle = remember(tick.displaySeconds, tick.isRunning, tick.isPaused, tick.mode, tick.focusDurationMinutes) {
        if (!tick.isRunning && !tick.isPaused) {
            // Reflects configured focus compression subtly even while idle
            val normalizedFocus = ((tick.focusDurationMinutes - 15f) / 75f).coerceIn(0f, 1f)
            -34f + (normalizedFocus * 22f)
        } else {
            val ratio = if (tick.mode == StudyTimerMode.POMODORO) {
                tick.pomodoroProgress
            } else {
                (tick.elapsedSeconds % 60) / 60f
            }
            -40f + (ratio * 82f)
        }
    }
    val animatedNeedleAngle by animateFloatAsState(
        targetValue = targetNeedleAngle,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 200f),
        label = "minicompVuNeedle",
    )

    // Subtle live vacuum-tube glow & pinhole LED pulse when active
    val pulseTransition = rememberInfiniteTransition(label = "minicompTubePulse")
    val livePulse by pulseTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "tubeGlowBreath",
    )
    val tubeGlowAlpha = if (tick.isRunning) livePulse else 0.78f

    // Rotary knob physical angles synced to live focus & break minutes
    val compressAngleTarget = remember(tick.focusDurationMinutes) {
        val ratio = ((tick.focusDurationMinutes - 15f) / 75f).coerceIn(0f, 1f)
        -125f + (ratio * 250f)
    }
    val compressAngle by animateFloatAsState(
        targetValue = compressAngleTarget,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "compressDialAngle",
    )

    val makeUpAngleTarget = remember(tick.breakDurationMinutes, tick.pomodoroPhase) {
        val ratio = ((tick.breakDurationMinutes - 5f) / 20f).coerceIn(0f, 1f)
        val base = -115f + (ratio * 230f)
        if (tick.pomodoroPhase == PomodoroPhase.BREAK) base + 18f else base
    }
    val makeUpAngle by animateFloatAsState(
        targetValue = makeUpAngleTarget,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "makeUpDialAngle",
    )

    // Outer container leaving breathing space for top-right cable stem & right-edge knurled jog-wheel
    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = if (compactMode) 520.dp else 560.dp)
            .padding(top = 18.dp, end = 10.dp)
            .testTag("clock_theme_hardware_radio_u2"),
    ) {
        // 1. Top-Right Protruding Audio/Power Cable with Metallic Gold/Orange Collar
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-34).dp, y = (-18).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(11.dp)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFC2C9D2), Color(0xFFF1F5F9), Color(0xFFB5BDC7)),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFD49A37), Color(0xFFFFEA88), Color(0xFFB87A1C)),
                        ),
                    ),
            )
            Box(
                modifier = Modifier
                    .width(14.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF8C94A0), Color(0xFFB5BDC7), Color(0xFF7B8390)),
                        ),
                    ),
            )
        }

        // 2. Right-Edge Metallic Knurled Jog-Wheel with Neon Orange Trim (±5m quick focus nudge)
        var jogDragAccum by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 10.dp, y = (-8).dp)
                .size(width = 24.dp, height = 64.dp)
                .semantics { contentDescription = "Knurled side focus jog wheel, tap for plus 5 minutes" }
                .pointerInput(onNudgeSideJog) {
                    detectVerticalDragGestures(
                        onDragEnd = { jogDragAccum = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            jogDragAccum += dragAmount
                            if (jogDragAccum <= -24f) {
                                onNudgeSideJog?.invoke(5)
                                jogDragAccum = 0f
                            } else if (jogDragAccum >= 24f) {
                                onNudgeSideJog?.invoke(-5)
                                jogDragAccum = 0f
                            }
                        },
                    )
                }
                .clickable(
                    enabled = onNudgeSideJog != null,
                    role = Role.Button,
                    onClick = { onNudgeSideJog?.invoke(5) },
                )
                .testTag("minicomp_side_jog_wheel"),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .width(11.dp)
                    .height(54.dp)
                    .clip(RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp))
                    .background(Color(0xFF262E3B))
                    .border(
                        width = 0.8.dp,
                        color = Color(0xFF475569),
                        shape = RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp),
                    ),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Neon orange top & bottom anodized rings
                    val trimH = 5.dp.toPx()
                    drawRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFEA580C), Color(0xFFFB923C))),
                        topLeft = Offset.Zero,
                        size = Size(size.width, trimH),
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFEA580C), Color(0xFFFB923C))),
                        topLeft = Offset(0f, size.height - trimH),
                        size = Size(size.width, trimH),
                    )
                    // Horizontal machined knurled ridges
                    val step = 3.dp.toPx()
                    var y = trimH + 2.dp.toPx()
                    while (y < size.height - trimH - 1.dp.toPx()) {
                        drawLine(
                            color = Color(0xFF64748B),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.1.dp.toPx(),
                        )
                        drawLine(
                            color = Color(0xFF111827),
                            start = Offset(0f, y + 1.2.dp.toPx()),
                            end = Offset(size.width, y + 1.2.dp.toPx()),
                            strokeWidth = 1.dp.toPx(),
                        )
                        y += step
                    }
                }
            }
        }

        // 3. MAIN MATTE ANODIZED ALUMINUM CHASSIS
        val chassisShape = RoundedCornerShape(if (compactMode) 28.dp else 32.dp)
        Surface(
            shape = chassisShape,
            color = Color(0xFFE6E9EE),
            border = BorderStroke(1.2.dp, Color(0xFFB5BCC7)),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = chassisShape,
                    ambientColor = Color(0x66000000),
                    spotColor = Color(0x80000000),
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFF6F7FA),
                                Color(0xFFE4E8ED),
                                Color(0xFFCCD3DD),
                            ),
                            center = Offset(140f, 80f),
                            radius = 950f,
                        ),
                    )
                    // Crisp 1dp top-edge specular studio highlight
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(Color(0xE6FFFFFF), Color(0x33FFFFFF), Color(0x28000000)),
                        ),
                        shape = chassisShape,
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (compactMode) 14.dp else 18.dp,
                            end = if (compactMode) 14.dp else 18.dp,
                            top = if (compactMode) 14.dp else 18.dp,
                            bottom = if (compactMode) 16.dp else 20.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (compactMode) 14.dp else 18.dp),
                ) {
                    // ── TOP DECK: 58% Recessed CRT VU Screen | 42% Speaker Sub-Housing & 3 Mechanical Keys ──
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (compactMode) 10.dp else 14.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        // LEFT BAY: Recessed Amber Vacuum-Tube CRT Display
                        MinicompCrtVuScreen(
                            tick = tick,
                            formattedTime = formattedTime,
                            tagLabel = tagLabel,
                            needleAngle = animatedNeedleAngle,
                            tubeGlowAlpha = tubeGlowAlpha,
                            compactMode = compactMode,
                            modifier = Modifier.weight(0.57f),
                        )

                        // RIGHT BAY: Elevated Speaker Grille Block + 3 Mechanical Push Keys
                        Column(
                            modifier = Modifier.weight(0.43f),
                            verticalArrangement = Arrangement.spacedBy(if (compactMode) 9.dp else 12.dp),
                        ) {
                            MinicompSpeakerPlate(
                                mode = tick.mode,
                                compactMode = compactMode,
                                onToggleMode = onToggleMode,
                                onTapSpeakerSettings = onOpenQuickSettings,
                            )

                            // 3 Extruded Mechanical Keys: [IN] [Lock] [Glowing Orange Power]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                MinicompMechanicalKey(
                                    isOrangePower = false,
                                    isActiveAccent = isTagActive,
                                    contentDesc = "Tag subject and lecture",
                                    testTag = "minicomp_key_in",
                                    onClick = { onOpenTagPicker?.invoke() },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = "IN",
                                        style = TextStyle(
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = if (compactMode) 11.sp else 12.sp,
                                            letterSpacing = 0.6.sp,
                                        ),
                                        color = if (isTagActive) Color(0xFFAE3200) else Color(0xFF474D56),
                                        maxLines = 1,
                                    )
                                }

                                MinicompMechanicalKey(
                                    isOrangePower = false,
                                    isActiveAccent = focusLockArmed,
                                    contentDesc = if (focusLockArmed) "Focus lock armed, tap to disarm" else "Focus lock disarmed, tap to arm",
                                    testTag = "minicomp_key_lock",
                                    onClick = { onToggleFocusLock?.invoke() },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = if (focusLockArmed) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                        contentDescription = null,
                                        tint = if (focusLockArmed) Color(0xFFCC4A00) else Color(0xFF6B7280),
                                        modifier = Modifier.size(if (compactMode) 16.dp else 18.dp),
                                    )
                                }

                                MinicompMechanicalKey(
                                    isOrangePower = true,
                                    isActiveAccent = tick.isRunning,
                                    contentDesc = if (tick.isRunning) "Pause timer" else "Start timer and enter full screen",
                                    testTag = "radio_watch_play_button",
                                    onClick = { onPrimaryAction?.invoke() },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PowerSettingsNew,
                                        contentDescription = null,
                                        tint = Color(0xFFFFFAF5),
                                        modifier = Modifier.size(if (compactMode) 18.dp else 20.dp),
                                    )
                                }
                            }
                        }
                    }

                    // ── LOWER DECK: COMPRESS Dial | MAKE-UP Dial | Debossed MINICOMP U2 Branding ──
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        MinicompRotaryPotentiometer(
                            title = "COMPRESS",
                            valueBadge = "${tick.focusDurationMinutes}m",
                            topMark = "24",
                            leftMark = "0",
                            rightMark = "44",
                            centerSymbol = "θ",
                            angleDegrees = compressAngle,
                            isGlowingOrange = false,
                            compactMode = compactMode,
                            testTag = "minicomp_dial_compress",
                            contentDesc = "Compress focus duration dial, currently ${tick.focusDurationMinutes} minutes",
                            onTapStep = { onRotateCompressDial?.invoke(null) },
                            onDragDeltaMinutes = { delta -> onRotateCompressDial?.invoke(delta) },
                            modifier = Modifier.weight(1f),
                        )

                        MinicompRotaryPotentiometer(
                            title = "MAKE-UP",
                            valueBadge = "${tick.breakDurationMinutes}m",
                            topMark = "12",
                            leftMark = "-12",
                            rightMark = "88",
                            centerSymbol = "dB",
                            angleDegrees = makeUpAngle,
                            isGlowingOrange = true,
                            compactMode = compactMode,
                            testTag = "minicomp_dial_makeup",
                            contentDesc = "Make-up break duration dial, currently ${tick.breakDurationMinutes} minutes",
                            onTapStep = { onRotateMakeUpDial?.invoke() },
                            onDragDeltaMinutes = { _ -> onRotateMakeUpDial?.invoke() },
                            modifier = Modifier.weight(1f),
                        )

                        // Bottom-Right Debossed Hardware Identity & Live Sync Pinhole LED
                        Column(
                            modifier = Modifier
                                .weight(1.06f)
                                .clip(RoundedCornerShape(10.dp))
                                .minimumInteractiveComponentSize()
                                .clickable(
                                    enabled = onOpenQuickSettings != null,
                                    role = Role.Button,
                                    onClick = { onOpenQuickSettings?.invoke() },
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("radio_watch_settings_button"),
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (tick.isRunning) {
                                                Color(0xFFFF6B00).copy(alpha = tubeGlowAlpha)
                                            } else {
                                                Color(0xFFF59E0B)
                                            },
                                        ),
                                )
                                Text(
                                    text = "MINICOMP U2",
                                    style = TextStyle(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = if (compactMode) 10.sp else 11.sp,
                                        letterSpacing = 0.9.sp,
                                    ),
                                    color = Color(0xFF333942),
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                            Text(
                                text = "HARDWARE REV. 2.4",
                                style = TextStyle(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 7.5.sp,
                                    letterSpacing = 0.6.sp,
                                ),
                                color = Color(0xFF6B7280),
                                maxLines = 1,
                                softWrap = false,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (tick.isRunning) Color(0xFF22C55E) else Color(0xFFF59E0B).copy(alpha = 0.85f),
                                        ),
                                )
                                Text(
                                    text = if (tick.isRunning) "LIVE FOCUS" else "TAP TO TUNE",
                                    style = TextStyle(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 7.sp,
                                        letterSpacing = 0.5.sp,
                                    ),
                                    color = Color(0xFF5A616B),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinicompCrtVuScreen(
    tick: LiveClockTick,
    formattedTime: String,
    tagLabel: String,
    needleAngle: Float,
    tubeGlowAlpha: Float,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val screenShape = RoundedCornerShape(16.dp)
    val cleanTag = remember(tagLabel) {
        tagLabel.trim().ifEmpty { "DEFAULT" }.uppercase().take(12)
    }

    Box(
        modifier = modifier
            .height(if (compactMode) 198.dp else 232.dp)
            .clip(screenShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF451908),
                        Color(0xFF210B04),
                        Color(0xFF0E0603),
                        Color(0xFF060201),
                    ),
                    center = Offset(180f, 340f),
                    radius = 440f,
                ),
            )
            .border(2.dp, Color(0xFF141110), screenShape),
    ) {
        // Static CRT glass sheen + apex-anchored single VU arc, dotted fade tips & inward ticks (cached)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height

                    val trenchBrush = Brush.verticalGradient(
                        colors = listOf(Color(0xAA000000), Color.Transparent),
                        startY = 0f,
                        endY = h * 0.22f,
                    )
                    val sheenBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x0DFFFFFF),
                            Color.Transparent,
                        ),
                        start = Offset(0f, h),
                        end = Offset(w, 0f),
                    )

                    val apexY = h * 0.255f
                    val arcR = min(h * 0.56f, w * 0.58f)
                    val pivotX = w * 0.50f
                    val pivotY = apexY + arcR
                    val arcTopLeft = Offset(pivotX - arcR, pivotY - arcR)
                    val arcSize = Size(arcR * 2f, arcR * 2f)

                    val solidStroke = Stroke(width = 1.25.dp.toPx(), cap = StrokeCap.Round)
                    val dottedTipStroke = Stroke(
                        width = 1.1.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx())),
                    )
                    val tickStrokePx = 1.1.dp.toPx()
                    val tickLengthPx = 5.dp.toPx()
                    val tickAngles = floatArrayOf(-34f, -17f, 0f, 17f, 34f)
                    val tickSegments = tickAngles.map { offsetDeg ->
                        val rad = (-90f + offsetDeg) * PI / 180.0
                        val cosA = cos(rad).toFloat()
                        val sinA = sin(rad).toFloat()
                        val outerPt = Offset(pivotX + cosA * arcR, pivotY + sinA * arcR)
                        val innerPt = Offset(
                            pivotX + cosA * (arcR - tickLengthPx),
                            pivotY + sinA * (arcR - tickLengthPx),
                        )
                        Triple(outerPt, innerPt, offsetDeg >= 30f)
                    }

                    onDrawBehind {
                        // Subtle top-inner shadow trench
                        drawRect(brush = trenchBrush)

                        // Subtle diagonal optical glass reflection
                        drawRect(brush = sheenBrush)

                        // Subtle dotted outer fade tips beyond the solid VU arc
                        drawArc(
                            color = Color(0xFF9A3412).copy(alpha = 0.72f),
                            startAngle = -136f,
                            sweepAngle = 8f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = dottedTipStroke,
                        )
                        drawArc(
                            color = Color(0xFF9A3412).copy(alpha = 0.72f),
                            startAngle = -52f,
                            sweepAngle = 8f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = dottedTipStroke,
                        )

                        // Single thin warm-orange VU scale arc cleanly above TUBE
                        drawArc(
                            color = Color(0xFFEA580C).copy(alpha = 0.90f),
                            startAngle = -128f,
                            sweepAngle = 76f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = solidStroke,
                        )

                        // 5 crisp inward-pointing radial tick marks (-30, -20, -10, -5, 0)
                        tickSegments.forEach { (outerPt, innerPt, isZeroMark) ->
                            drawLine(
                                color = if (isZeroMark) Color(0xFFF97316) else Color(0xFFD9531E),
                                start = outerPt,
                                end = innerPt,
                                strokeWidth = tickStrokePx,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                },
        )

        // Live animated CRT layer: existing underglow pulse (Step 2 target) + thin bounded VU needle
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Warm vacuum-tube underglow bloom from lower tube chamber (untouched until Step 2)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF5A1F).copy(alpha = 0.34f * tubeGlowAlpha),
                        Color(0xFFFF7A00).copy(alpha = 0.14f * tubeGlowAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.88f),
                    radius = w * 0.72f,
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.5f, h * 0.88f),
            )

            // Shorter, thinner VU needle anchored on the upper arc and stopping cleanly above TUBE
            val apexY = h * 0.255f
            val arcR = min(h * 0.56f, w * 0.58f)
            val pivotX = w * 0.50f
            val pivotY = apexY + arcR
            val clampedNeedleAngle = needleAngle.coerceIn(-38f, 38f)
            val needleInnerR = arcR * 0.78f
            val needleOuterR = arcR * 1.07f

            rotate(degrees = clampedNeedleAngle, pivot = Offset(pivotX, pivotY)) {
                drawLine(
                    color = Color(0xFFFF4500).copy(alpha = 0.24f * tubeGlowAlpha),
                    start = Offset(pivotX, pivotY - needleInnerR),
                    end = Offset(pivotX, pivotY - needleOuterR),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color(0xFFFF4D1A),
                    start = Offset(pivotX, pivotY - needleInnerR),
                    end = Offset(pivotX, pivotY - needleOuterR),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = Color(0xFFFFC794),
                    start = Offset(pivotX, pivotY - (needleInnerR + 2.dp.toPx())),
                    end = Offset(pivotX, pivotY - needleOuterR),
                    strokeWidth = 0.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }

        // Foreground CRT Silkscreen & Phosphor Ivory Digital Counter
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Status Row + Calibrated dB Scale
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "⁘ $cleanTag ⁘",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            letterSpacing = 0.8.sp,
                        ),
                        color = Color(0xFFF59E0B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (tick.mode == StudyTimerMode.STOPWATCH) "SW  M  S" else "dB  M  S",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 7.5.sp,
                            letterSpacing = 0.5.sp,
                        ),
                        color = Color(0xFFD97706),
                        maxLines = 1,
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    listOf("-30", "-20", "-10", "-5", "0").forEachIndexed { idx, mark ->
                        Text(
                            text = mark,
                            style = TextStyle(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                            ),
                            color = if (idx == 4) Color(0xFFFDE68A) else Color(0xD9FBBF24),
                        )
                    }
                }
            }

            // Central Tube Header + Crisp Phosphor Timecode (cleared cleanly below VU arc & needle)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (compactMode) 36.dp else 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Text(
                    text = "TUBE",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 7.sp,
                        letterSpacing = 1.6.sp,
                    ),
                    color = Color(0xFFFB923C),
                    maxLines = 1,
                )
                Text(
                    text = "COMPRESSOR",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = if (compactMode) 11.sp else 12.5.sp,
                        letterSpacing = 1.4.sp,
                    ),
                    color = Color(0xFFFF6A1A),
                    maxLines = 1,
                )
                Text(
                    text = when {
                        tick.isRunning -> "${tick.pomodoroPhase.label.uppercase()} · LIVE"
                        tick.isPaused -> "PAUSED · HOLD"
                        else -> "BY CERPOW"
                    },
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 6.8.sp,
                        letterSpacing = 1.sp,
                    ),
                    color = Color(0xCCFB923C),
                    maxLines = 1,
                )
                Text(
                    text = formattedTime,
                    style = DisplayTimecodeStyle(
                        fontSize = if (compactMode) 22.sp else 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        glowColor = Color(0xA6FF6A1A),
                        glowBlurRadiusPx = if (compactMode) 12f else 16f,
                    ),
                    color = Color(0xFFFFEBD0),
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            // Bottom INPUT / OUTPUT Telemetry Strip (dynamically tracks Focus & Break settings)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "INPUT",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 6.8.sp,
                            letterSpacing = 0.6.sp,
                        ),
                        color = Color(0xFF8C7A6B),
                    )
                    Text(
                        text = "${tick.focusDurationMinutes}m FOC",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                        ),
                        color = Color(0xFFFBBF24),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "OUTPUT",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 6.8.sp,
                            letterSpacing = 0.6.sp,
                        ),
                        color = Color(0xFF8C7A6B),
                    )
                    Text(
                        text = "+${tick.breakDurationMinutes}m BRK",
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                        ),
                        color = Color(0xFFFBBF24),
                    )
                }
            }
        }
    }
}

@Composable
private fun MinicompSpeakerPlate(
    mode: StudyTimerMode,
    compactMode: Boolean,
    onToggleMode: (() -> Unit)?,
    onTapSpeakerSettings: (() -> Unit)?,
) {
    val plateShape = RoundedCornerShape(16.dp)
    val grilleSize = if (compactMode) 76.dp else 92.dp

    Surface(
        shape = plateShape,
        color = Color(0xFFE4E8EE),
        border = BorderStroke(1.dp, Color(0xB8FFFFFF)),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = plateShape,
                ambientColor = Color(0x33000000),
                spotColor = Color(0x45000000),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFECEFF3), Color(0xFFD6DCE4)),
                    ),
                )
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            // Top-right dark metallic • MIX button (toggles Pomodoro <-> Stopwatch)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable(
                        enabled = onToggleMode != null,
                        role = Role.Button,
                        onClick = { onToggleMode?.invoke() },
                    )
                    .semantics {
                        contentDescription = "Mix mode button, switch between Pomodoro and Stopwatch"
                    }
                    .testTag("minicomp_mix_mode_button"),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(Color(0xFF4B5563), Color(0xFF1F2937)),
                            ),
                        )
                        .border(
                            width = 1.2.dp,
                            color = if (mode == StudyTimerMode.STOPWATCH) Color(0xFFFF6A1A) else Color(0xFF6B7280),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(
                                if (mode == StudyTimerMode.STOPWATCH) Color(0xFFFF9B4E) else Color(0xFFD1D5DB),
                            ),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                // Acoustic Perforated Dot-Matrix Speaker Grille (tap for Quick Clock Settings)
                Box(
                    modifier = Modifier
                        .size(grilleSize)
                        .clip(CircleShape)
                        .clickable(
                            enabled = onTapSpeakerSettings != null,
                            role = Role.Button,
                            onClick = { onTapSpeakerSettings?.invoke() },
                        )
                        .semantics { contentDescription = "Acoustic speaker grille, tap to open clock settings" }
                        .testTag("minicomp_speaker_grille"),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.48f

                        // Outer recessed rim highlight
                        drawCircle(
                            color = Color(0xB3FFFFFF),
                            radius = r + 1.2.dp.toPx(),
                            center = Offset(cx + 0.8.dp.toPx(), cy + 1.2.dp.toPx()),
                        )
                        // Deep cast-iron acoustic dish
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF2D323B), Color(0xFF17191E), Color(0xFF0C0D10)),
                                center = Offset(cx - r * 0.12f, cy - r * 0.12f),
                                radius = r * 1.15f,
                            ),
                            radius = r,
                            center = Offset(cx, cy),
                        )
                        // Inner acoustic depth ring
                        drawCircle(
                            color = Color(0x66000000),
                            radius = r * 0.90f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 1.dp.toPx()),
                        )

                        // Concentric precision punched perforation matrix
                        drawCircle(
                            color = Color(0xFF050608),
                            radius = 1.9.dp.toPx(),
                            center = Offset(cx, cy),
                        )
                        val rings = listOf(
                            Triple(0.22f, 6, 1.8f),
                            Triple(0.43f, 12, 1.7f),
                            Triple(0.64f, 18, 1.55f),
                            Triple(0.83f, 24, 1.35f),
                        )
                        rings.forEach { (frac, count, holeDp) ->
                            val holeR = holeDp.dp.toPx()
                            for (i in 0 until count) {
                                val angle = (i * 2.0 * PI / count) + (frac * 0.4)
                                drawCircle(
                                    color = Color(0xFF040507),
                                    radius = holeR,
                                    center = Offset(
                                        cx + (cos(angle) * r * frac).toFloat(),
                                        cy + (sin(angle) * r * frac).toFloat(),
                                    ),
                                )
                            }
                        }
                    }
                }

                Text(
                    text = if (mode == StudyTimerMode.STOPWATCH) "MIX · SW" else "MIX · PM",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 8.sp,
                        letterSpacing = 1.1.sp,
                    ),
                    color = Color(0xFF4B525E),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MinicompMechanicalKey(
    isOrangePower: Boolean,
    isActiveAccent: Boolean,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 2.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 700f),
        label = "keyPressOffset",
    )

    val keyShape = RoundedCornerShape(12.dp)
    val underRimColor = when {
        isOrangePower -> Color(0xFF962D00)
        isActiveAccent -> Color(0xFFD97736)
        else -> Color(0xFF9CA5B2)
    }

    // Outer tactile container ensuring >=48dp touch height and grounded mechanical rim
    Box(
        modifier = modifier
            .height(48.dp)
            .semantics { contentDescription = contentDesc }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Cast bottom rim base
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .offset(y = 4.dp)
                .shadow(
                    elevation = if (isOrangePower) 10.dp else 4.dp,
                    shape = keyShape,
                    ambientColor = if (isOrangePower) Color(0xAAFF6200) else Color(0x40000000),
                    spotColor = if (isOrangePower) Color(0xCCFF6200) else Color(0x45000000),
                )
                .clip(keyShape)
                .background(underRimColor),
        )

        // Depressible extruded keycap top face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .offset(y = pressOffset)
                .clip(keyShape)
                .background(
                    if (isOrangePower) {
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFB273),
                                Color(0xFFFF6200),
                                Color(0xFFCC4200),
                            ),
                        )
                    } else if (isActiveAccent) {
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFFAF5), Color(0xFFF3E2D5)),
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(Color(0xFFFFFFFF), Color(0xFFDEE2E8)),
                        )
                    },
                )
                .border(
                    width = 1.dp,
                    color = when {
                        isOrangePower -> Color(0x88FFFFFF)
                        isActiveAccent -> Color(0x88FF7A33)
                        else -> Color(0xCCFFFFFF)
                    },
                    shape = keyShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            content()

            // Subtle top-right active status micro-pip for IN / Lock keys
            if (!isOrangePower && isActiveAccent) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 5.dp, end = 5.dp)
                        .size(4.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF6200)),
                )
            }
        }
    }
}

@Composable
private fun MinicompRotaryPotentiometer(
    title: String,
    valueBadge: String,
    topMark: String,
    leftMark: String,
    rightMark: String,
    centerSymbol: String,
    angleDegrees: Float,
    isGlowingOrange: Boolean,
    compactMode: Boolean,
    testTag: String,
    contentDesc: String,
    onTapStep: () -> Unit,
    onDragDeltaMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val frameSize = if (compactMode) 76.dp else 88.dp
    val knobSize = if (compactMode) 56.dp else 64.dp
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Box(
            modifier = Modifier
                .size(frameSize)
                .semantics { contentDescription = contentDesc }
                .pointerInput(onDragDeltaMinutes) {
                    detectHorizontalDragGestures(
                        onDragEnd = { dragAccum = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragAccum += dragAmount
                            if (dragAccum >= 26f) {
                                onDragDeltaMinutes(5)
                                dragAccum = 0f
                            } else if (dragAccum <= -26f) {
                                onDragDeltaMinutes(-5)
                                dragAccum = 0f
                            }
                        },
                    )
                }
                .clickable(role = Role.Button, onClick = onTapStep)
                .testTag(testTag),
            contentAlignment = Alignment.Center,
        ) {
            // Silkscreen Calibration Markings Around Circumference
            Text(
                text = topMark,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.5.sp,
                ),
                color = Color(0xFF4B5563),
                modifier = Modifier.align(Alignment.TopCenter),
            )
            Text(
                text = leftMark,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.5.sp,
                ),
                color = Color(0xFF4B5563),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 11.dp),
            )
            Text(
                text = rightMark,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.5.sp,
                ),
                color = Color(0xFF4B5563),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 11.dp),
            )

            // Recessed Socket Well + Rotating Concave Metallic / Neon-Orange Knob
            Box(
                modifier = Modifier
                    .size(knobSize)
                    .shadow(
                        elevation = if (isGlowingOrange) 12.dp else 9.dp,
                        shape = CircleShape,
                        ambientColor = if (isGlowingOrange) Color(0x88FF5500) else Color(0x55000000),
                        spotColor = if (isGlowingOrange) Color(0xAAFF5500) else Color(0x66000000),
                    )
                    .clip(CircleShape)
                    .graphicsLayer { rotationZ = angleDegrees },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerR = size.minDimension * 0.49f
                    val dishR = size.minDimension * 0.34f

                    // Outer recessed socket border
                    drawCircle(
                        color = if (isGlowingOrange) Color(0xFF521B05) else Color(0xFF333942),
                        radius = outerR,
                        center = Offset(cx, cy),
                    )

                    // Outer chamfered rotary body
                    drawCircle(
                        brush = if (isGlowingOrange) {
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFF8A42), Color(0xFFFF5500), Color(0xFFB33200)),
                                center = Offset(cx - outerR * 0.25f, cy - outerR * 0.25f),
                                radius = outerR * 1.45f,
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE0E4EA), Color(0xFFAEB6C2)),
                                center = Offset(cx - outerR * 0.25f, cy - outerR * 0.25f),
                                radius = outerR * 1.45f,
                            )
                        },
                        radius = outerR * 0.94f,
                        center = Offset(cx, cy),
                    )

                    // Concave dished thumb well
                    drawCircle(
                        brush = if (isGlowingOrange) {
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFEA5207), Color(0xFFB53600)),
                                center = Offset(cx + dishR * 0.25f, cy + dishR * 0.25f),
                                radius = dishR * 1.3f,
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFCFD5DF), Color(0xFFAAB3C0)),
                                center = Offset(cx + dishR * 0.25f, cy + dishR * 0.25f),
                                radius = dishR * 1.3f,
                            )
                        },
                        radius = dishR,
                        center = Offset(cx, cy),
                    )

                    // Crisp rotating index pip / notch at 12 o'clock (rotates with knob)
                    if (isGlowingOrange) {
                        drawCircle(
                            color = Color(0x66FFFFFF),
                            radius = 4.2.dp.toPx(),
                            center = Offset(cx, cy - dishR * 0.66f),
                        )
                        drawCircle(
                            color = Color(0xFFFFFFFF),
                            radius = 2.2.dp.toPx(),
                            center = Offset(cx, cy - dishR * 0.66f),
                        )
                    } else {
                        drawLine(
                            color = Color(0xFF3F4652),
                            start = Offset(cx, cy - dishR * 0.85f),
                            end = Offset(cx, cy - dishR * 0.42f),
                            strokeWidth = 2.4.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }

                // Counter-rotated crisp center legend so θ / dB remains upright
                Text(
                    text = centerSymbol,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 8.sp,
                    ),
                    color = if (isGlowingOrange) Color(0xDDFFE1CC) else Color(0xAA474D56),
                    modifier = Modifier.graphicsLayer { rotationZ = -angleDegrees },
                )
            }
        }

        // Tracked Hardware Silkscreen Label + Active Minute Value
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.5.sp,
                    letterSpacing = 0.8.sp,
                ),
                color = Color(0xFF374151),
                maxLines = 1,
            )
            Text(
                text = valueBadge,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 8.sp,
                ),
                color = if (isGlowingOrange) Color(0xFFC2410C) else Color(0xFF525864),
                maxLines = 1,
            )
        }
    }
}
