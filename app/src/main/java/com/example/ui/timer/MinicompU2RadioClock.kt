package com.example.ui.timer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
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
import com.example.ui.theme.rememberScreenLayoutMetrics
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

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

    // Smooth analog VU needle target angle across the -30 dB to 0 dB scale (animated in leaf)
    val targetNeedleAngle = remember(tick.displaySeconds, tick.isRunning, tick.isPaused, tick.mode, tick.focusDurationMinutes) {
        if (!tick.isRunning && !tick.isPaused) {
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

    // Rotary knob target angles synced to live focus & break minutes (animated inside each dial leaf)
    val compressAngleTarget = remember(tick.focusDurationMinutes) {
        val ratio = ((tick.focusDurationMinutes - 15f) / 75f).coerceIn(0f, 1f)
        -125f + (ratio * 250f)
    }

    val makeUpAngleTarget = remember(tick.breakDurationMinutes, tick.pomodoroPhase) {
        val ratio = ((tick.breakDurationMinutes - 5f) / 20f).coerceIn(0f, 1f)
        val base = -115f + (ratio * 230f)
        if (tick.pomodoroPhase == PomodoroPhase.BREAK) base + 18f else base
    }

    val metrics = rememberScreenLayoutMetrics()

    // Centered outer container: compactMode caps portrait console at ~58% width (300dp phone floor)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clock_theme_hardware_radio_u2"),
        contentAlignment = Alignment.Center,
    ) {
        val isPortraitLayout = !metrics.isLandscape16By9 || maxWidth < 380.dp
        val compactConsoleWidth: Dp? = if (compactMode && isPortraitLayout) {
            (maxWidth * 0.58f)
                .coerceAtLeast(minOf(300.dp, maxWidth))
                .coerceAtMost(380.dp)
        } else {
            null
        }
        val compactRefW: Dp = compactConsoleWidth ?: 340.dp

        Box(
            modifier = Modifier
                .let { base ->
                    if (compactConsoleWidth != null) {
                        base.width(compactConsoleWidth)
                    } else {
                        base
                            .fillMaxWidth()
                            .widthIn(
                                max = if (isPortraitLayout) {
                                    400.dp
                                } else {
                                    if (compactMode) 520.dp else 560.dp
                                },
                            )
                    }
                }
                .padding(
                    top = 18.dp,
                    start = if (isPortraitLayout) 6.dp else 0.dp,
                    end = 12.dp,
                    bottom = 10.dp,
                ),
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

        // 3. MAIN MATTE ANODIZED ALUMINUM CHASSIS WITH SOFT CAST SHADOW & EXTRUDED THICKNESS LIP
        val chassisShape = RoundedCornerShape(if (compactMode) 28.dp else 32.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
        ) {
            // Soft cast ground shadow + visible extruded lower aluminum thickness wall
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 6.dp)
                    .cssDropShadow(
                        shape = chassisShape,
                        bloomColor = Color.Transparent,
                        contactColor = Color(0x8A000000),
                        contactBlur = 22.dp,
                        contactOffsetY = 9.dp,
                        contactSpread = (-1).dp,
                    )
                    .clip(chassisShape)
                    .drawWithCache {
                        val thicknessBrush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFB4BCC8),
                                Color(0xFF97A1B0),
                                Color(0xFF7E8896),
                            ),
                        )
                        onDrawBehind {
                            drawRect(brush = thicknessBrush)
                        }
                    },
            )

            // Main Top Anodized Chassis Plate (cached once in drawWithCache)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(chassisShape)
                    .drawWithCache {
                        val chassisBrush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFF6F7FA),
                                Color(0xFFE4E8ED),
                                Color(0xFFCFD6E0),
                            ),
                            center = Offset(size.width * 0.16f, size.height * 0.12f),
                            radius = max(size.width, size.height) * 1.18f,
                        )
                        val bevelStroke = Stroke(width = 1.dp.toPx())
                        val bevelBrush = Brush.verticalGradient(
                            listOf(
                                Color(0xD6FFFFFF),
                                Color(0x28FFFFFF),
                                Color(0x36000000),
                            ),
                        )
                        onDrawBehind {
                            drawRect(brush = chassisBrush)
                            drawRect(brush = bevelBrush, style = bevelStroke)
                        }
                    },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = if (compactMode) 14.dp else 18.dp,
                            end = if (compactMode) 14.dp else 18.dp,
                            top = if (compactMode) 14.dp else 18.dp,
                            bottom = if (compactMode) 15.dp else 19.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (compactMode) 12.dp else 15.dp),
                ) {
                    if (isPortraitLayout) {
                        // ── 9:16 PORTRAIT PROPORTIONAL STACK: ~85% CRT, ~40% speaker, console-scaled keys & bottom-left dials ──
                        val compactCrtHeight: Dp? = if (compactMode) {
                            (compactRefW * 0.54f).coerceIn(162.dp, 190.dp)
                        } else {
                            null
                        }
                        val compactSpeakerGrilleSize: Dp? = if (compactMode) {
                            (compactRefW * 0.225f).coerceIn(66.dp, 78.dp)
                        } else {
                            null
                        }
                        val compactKeyWidth: Dp? = if (compactMode) {
                            (compactRefW * 0.195f).coerceIn(54.dp, 66.dp)
                        } else {
                            null
                        }
                        val compactDialFrame: Dp? = if (compactMode) {
                            (compactRefW * 0.22f).coerceIn(66.dp, 76.dp)
                        } else {
                            null
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            MinicompCrtVuScreen(
                                tick = tick,
                                formattedTime = formattedTime,
                                tagLabel = tagLabel,
                                targetNeedleAngle = targetNeedleAngle,
                                compactMode = compactMode,
                                crtHeightOverride = compactCrtHeight,
                                modifier = Modifier.fillMaxWidth(0.85f),
                            )
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            MinicompSpeakerPlate(
                                mode = tick.mode,
                                compactMode = compactMode,
                                centeredGrille = true,
                                grilleSizeOverride = compactSpeakerGrilleSize,
                                onToggleMode = onToggleMode,
                                onTapSpeakerSettings = onOpenQuickSettings,
                                modifier = Modifier
                                    .fillMaxWidth(0.40f)
                                    .widthIn(min = if (compactMode) 118.dp else 128.dp),
                            )
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            MinicompKeysRow(
                                isTagActive = isTagActive,
                                focusLockArmed = focusLockArmed,
                                isRunning = tick.isRunning,
                                isPaused = tick.isPaused,
                                compactMode = compactMode,
                                stretchKeys = false,
                                keySpacing = if (compactMode) 8.dp else 10.dp,
                                naturalKeyWidthOverride = compactKeyWidth,
                                onOpenTagPicker = onOpenTagPicker,
                                onToggleFocusLock = onToggleFocusLock,
                                onPrimaryAction = onPrimaryAction,
                            )
                        }

                        // Lower Deck (Portrait): Natural dials grouped at bottom-left, brand on bottom-right
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(if (compactMode) 8.dp else 12.dp),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                MinicompRotaryPotentiometer(
                                    title = "COMPRESS",
                                    topMark = "24",
                                    leftMark = "0",
                                    rightMark = "44",
                                    centerSymbol = "θ",
                                    targetAngleDegrees = compressAngleTarget,
                                    isGlowingOrange = false,
                                    compactMode = compactMode,
                                    frameSizeOverride = compactDialFrame,
                                    testTag = "minicomp_dial_compress",
                                    contentDesc = "Compress focus duration dial, currently ${tick.focusDurationMinutes} minutes",
                                    onTapStep = { onRotateCompressDial?.invoke(null) },
                                    onDragDeltaMinutes = { delta -> onRotateCompressDial?.invoke(delta) },
                                )

                                MinicompRotaryPotentiometer(
                                    title = "MAKE-UP",
                                    topMark = "12",
                                    leftMark = "-12",
                                    rightMark = "88",
                                    centerSymbol = "dB",
                                    targetAngleDegrees = makeUpAngleTarget,
                                    isGlowingOrange = true,
                                    compactMode = compactMode,
                                    frameSizeOverride = compactDialFrame,
                                    testTag = "minicomp_dial_makeup",
                                    contentDesc = "Make-up break duration dial, currently ${tick.breakDurationMinutes} minutes",
                                    onTapStep = { onRotateMakeUpDial?.invoke() },
                                    onDragDeltaMinutes = { _ -> onRotateMakeUpDial?.invoke() },
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            MinicompBrandFooter(
                                isRunning = tick.isRunning,
                                isPaused = tick.isPaused,
                                compactMode = compactMode,
                                onOpenQuickSettings = onOpenQuickSettings,
                            )
                        }
                    } else {
                        // ── 16:9 LANDSCAPE SIDE-BY-SIDE: 57% Recessed CRT | 43% Speaker Sub-Plate & 3 Mechanical Keys ──
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(if (compactMode) 10.dp else 14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            MinicompCrtVuScreen(
                                tick = tick,
                                formattedTime = formattedTime,
                                tagLabel = tagLabel,
                                targetNeedleAngle = targetNeedleAngle,
                                compactMode = compactMode,
                                modifier = Modifier.weight(0.57f),
                            )

                            Column(
                                modifier = Modifier.weight(0.43f),
                                verticalArrangement = Arrangement.spacedBy(if (compactMode) 9.dp else 12.dp),
                            ) {
                                MinicompSpeakerPlate(
                                    mode = tick.mode,
                                    compactMode = compactMode,
                                    centeredGrille = false,
                                    onToggleMode = onToggleMode,
                                    onTapSpeakerSettings = onOpenQuickSettings,
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                MinicompKeysRow(
                                    isTagActive = isTagActive,
                                    focusLockArmed = focusLockArmed,
                                    isRunning = tick.isRunning,
                                    isPaused = tick.isPaused,
                                    compactMode = compactMode,
                                    stretchKeys = true,
                                    keySpacing = 5.dp,
                                    onOpenTagPicker = onOpenTagPicker,
                                    onToggleFocusLock = onToggleFocusLock,
                                    onPrimaryAction = onPrimaryAction,
                                )
                            }
                        }

                        // ── LOWER DECK (Landscape): COMPRESS Dial | MAKE-UP Dial | Debossed MINICOMP U2 Branding ──
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            MinicompRotaryPotentiometer(
                                title = "COMPRESS",
                                topMark = "24",
                                leftMark = "0",
                                rightMark = "44",
                                centerSymbol = "θ",
                                targetAngleDegrees = compressAngleTarget,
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
                                topMark = "12",
                                leftMark = "-12",
                                rightMark = "88",
                                centerSymbol = "dB",
                                targetAngleDegrees = makeUpAngleTarget,
                                isGlowingOrange = true,
                                compactMode = compactMode,
                                testTag = "minicomp_dial_makeup",
                                contentDesc = "Make-up break duration dial, currently ${tick.breakDurationMinutes} minutes",
                                onTapStep = { onRotateMakeUpDial?.invoke() },
                                onDragDeltaMinutes = { _ -> onRotateMakeUpDial?.invoke() },
                                modifier = Modifier.weight(1f),
                            )

                            MinicompBrandFooter(
                                isRunning = tick.isRunning,
                                isPaused = tick.isPaused,
                                compactMode = compactMode,
                                onOpenQuickSettings = onOpenQuickSettings,
                                modifier = Modifier.weight(1.06f),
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
private fun MinicompKeysRow(
    isTagActive: Boolean,
    focusLockArmed: Boolean,
    isRunning: Boolean,
    isPaused: Boolean,
    compactMode: Boolean,
    stretchKeys: Boolean,
    keySpacing: Dp,
    onOpenTagPicker: (() -> Unit)?,
    onToggleFocusLock: (() -> Unit)?,
    onPrimaryAction: (() -> Unit)?,
    modifier: Modifier = Modifier,
    naturalKeyWidthOverride: Dp? = null,
) {
    val naturalKeyWidth = naturalKeyWidthOverride ?: if (compactMode) 64.dp else 72.dp
    Row(
        modifier = if (stretchKeys) modifier.fillMaxWidth() else modifier,
        horizontalArrangement = Arrangement.spacedBy(keySpacing),
    ) {
        val keyModifier = if (stretchKeys) Modifier.weight(1f) else Modifier.width(naturalKeyWidth)

        MinicompMechanicalKey(
            isOrangePower = false,
            isActiveAccent = false,
            isRunning = false,
            isPaused = false,
            contentDesc = if (isTagActive) "Subject tagged, tap to change" else "Tag subject and lecture",
            testTag = "minicomp_key_in",
            onClick = { onOpenTagPicker?.invoke() },
            modifier = keyModifier,
        ) {
            Text(
                text = "IN",
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compactMode) 11.sp else 12.sp,
                    letterSpacing = 0.6.sp,
                ),
                color = Color(0xFF3F4652),
                maxLines = 1,
            )
        }

        MinicompMechanicalKey(
            isOrangePower = false,
            isActiveAccent = focusLockArmed,
            isRunning = false,
            isPaused = false,
            contentDesc = if (focusLockArmed) "Focus lock armed, tap to disarm" else "Focus lock disarmed, tap to arm",
            testTag = "minicomp_key_lock",
            onClick = { onToggleFocusLock?.invoke() },
            modifier = keyModifier,
        ) {
            Icon(
                imageVector = if (focusLockArmed) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = if (focusLockArmed) Color(0xFFEA580C) else Color(0xFF5A6270),
                modifier = Modifier.size(if (compactMode) 16.dp else 18.dp),
            )
        }

        MinicompMechanicalKey(
            isOrangePower = true,
            isActiveAccent = isRunning,
            isRunning = isRunning,
            isPaused = isPaused,
            contentDesc = if (isRunning) "Pause timer" else "Start timer and enter full screen",
            testTag = "radio_watch_play_button",
            onClick = { onPrimaryAction?.invoke() },
            modifier = keyModifier,
        ) {
            Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = null,
                tint = when {
                    isRunning -> Color(0xFFFFFBF7)
                    isPaused -> Color(0xFFFFEFE2)
                    else -> Color(0xFFF3ECE4)
                },
                modifier = Modifier.size(if (compactMode) 18.dp else 20.dp),
            )
        }
    }
}

@Composable
private fun MinicompBrandFooter(
    isRunning: Boolean,
    isPaused: Boolean,
    compactMode: Boolean,
    onOpenQuickSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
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
        verticalArrangement = Arrangement.spacedBy(2.5.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MinicompStatusLedLeaf(
                isRunning = isRunning,
                isPaused = isPaused,
                size = 5.dp,
            )
            Text(
                text = "MINICOMP U2",
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compactMode) 8.5.sp else 9.5.sp,
                    letterSpacing = 0.85.sp,
                ),
                color = Color(0xFF6B7280),
                maxLines = 1,
                softWrap = false,
            )
        }
        Text(
            text = "HARDWARE REV. 2.4",
            style = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 6.5.sp,
                letterSpacing = 0.55.sp,
            ),
            color = Color(0xFF9CA3AF),
            maxLines = 1,
            softWrap = false,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(4.5.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isRunning -> Color(0xFF22C55E)
                            isPaused -> Color(0xFFF59E0B)
                            else -> Color(0xFFF59E0B).copy(alpha = 0.78f)
                        },
                    ),
            )
            Text(
                text = when {
                    isRunning -> "LIVE FOCUS"
                    isPaused -> "PAUSED"
                    else -> "TAP TO TUNE"
                },
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 6.2.sp,
                    letterSpacing = 0.5.sp,
                ),
                color = Color(0xFF8C95A3),
                maxLines = 1,
            )
        }
    }
}

/**
 * Isolated leaf composable for the hardware status LED so only this tiny indicator
 * redraws during its slow breathing pulse while the timer is running.
 */
@Composable
private fun MinicompStatusLedLeaf(
    isRunning: Boolean,
    isPaused: Boolean,
    size: Dp,
) {
    val ledAlpha = if (isRunning) {
        val pulseTransition = rememberInfiniteTransition(label = "minicompLedPulse")
        val animatedAlpha by pulseTransition.animateFloat(
            initialValue = 0.42f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1750, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "ledBreathAlpha",
        )
        animatedAlpha
    } else if (isPaused) {
        0.72f
    } else {
        0.55f
    }

    val ledColor = if (isRunning || isPaused) Color(0xFFFF6B00) else Color(0xFFD97706)
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { alpha = ledAlpha }
            .clip(CircleShape)
            .background(ledColor),
    )
}

@Composable
private fun MinicompCrtVuScreen(
    tick: LiveClockTick,
    formattedTime: String,
    tagLabel: String,
    targetNeedleAngle: Float,
    compactMode: Boolean,
    modifier: Modifier = Modifier,
    crtHeightOverride: Dp? = null,
) {
    val screenShape = RoundedCornerShape(16.dp)
    val cleanTag = remember(tagLabel) {
        tagLabel.trim().ifEmpty { "DEFAULT" }.uppercase().take(12)
    }

    Box(
        modifier = modifier
            .height(crtHeightOverride ?: if (compactMode) 198.dp else 232.dp)
            .clip(screenShape)
            .background(Color(0xFF0E0704))
            .border(1.8.dp, Color(0xFF1A1614), screenShape),
    ) {
        // Static CRT dark recessed inner-edge gradients, faint warm lower edge, sheen & Step 1 VU arc/ticks (cached)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height

                    val warmEdgeBrush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            Color(0xFF4A1B08).copy(alpha = 0.30f),
                        ),
                        center = Offset(w * 0.5f, h * 0.46f),
                        radius = max(w, h) * 0.72f,
                    )
                    val bottomRimBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF6A240A).copy(alpha = 0.20f),
                        ),
                        startY = h * 0.78f,
                        endY = h,
                    )
                    // Simple inner-edge dark recess gradients (lightweight on low-end phones, no offscreen pass)
                    val topRecessBrush = Brush.verticalGradient(
                        colors = listOf(Color(0xD4000000), Color.Transparent),
                        startY = 0f,
                        endY = h * 0.18f,
                    )
                    val bottomRecessBrush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xA6000000)),
                        startY = h * 0.86f,
                        endY = h,
                    )
                    val leftRecessBrush = Brush.horizontalGradient(
                        colors = listOf(Color(0x96000000), Color.Transparent),
                        startX = 0f,
                        endX = w * 0.08f,
                    )
                    val rightRecessBrush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color(0x96000000)),
                        startX = w * 0.92f,
                        endX = w,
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

                    val apexY = h * 0.215f
                    val arcR = min(h * 0.66f, w * 0.64f)
                    val pivotX = w * 0.50f
                    val pivotY = apexY + arcR
                    val arcTopLeft = Offset(pivotX - arcR, pivotY - arcR)
                    val arcSize = Size(arcR * 2f, arcR * 2f)

                    val solidStroke = Stroke(width = 1.45.dp.toPx(), cap = StrokeCap.Round)
                    val dottedTipStroke = Stroke(
                        width = 1.15.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 3.dp.toPx())),
                    )
                    val tickStrokePx = 1.2.dp.toPx()
                    val tickLengthPx = 6.dp.toPx()
                    val tickAngles = floatArrayOf(-38f, -19f, 0f, 19f, 38f)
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
                        // Faint warm inner edge vignette (keeps center deep dark)
                        drawRect(brush = warmEdgeBrush)
                        drawRect(brush = bottomRimBrush)

                        // Simple dark inner-edge gradients for CRT recess depth
                        drawRect(brush = topRecessBrush)
                        drawRect(brush = bottomRecessBrush)
                        drawRect(brush = leftRecessBrush)
                        drawRect(brush = rightRecessBrush)

                        // Subtle diagonal optical glass reflection
                        drawRect(brush = sheenBrush)

                        // Subtle dotted outer fade tips beyond the solid VU arc
                        drawArc(
                            color = Color(0xFF9A3412).copy(alpha = 0.72f),
                            startAngle = -140f,
                            sweepAngle = 7f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = dottedTipStroke,
                        )
                        drawArc(
                            color = Color(0xFF9A3412).copy(alpha = 0.72f),
                            startAngle = -47f,
                            sweepAngle = 7f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = dottedTipStroke,
                        )

                        // Enlarged single thin warm-orange VU scale arc cleanly above TUBE
                        drawArc(
                            color = Color(0xFFEA580C).copy(alpha = 0.92f),
                            startAngle = -132f,
                            sweepAngle = 84f,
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

        // Isolated animated leaf for the thin glowing orange VU needle
        MinicompCrtNeedleLeaf(
            targetNeedleAngle = targetNeedleAngle,
            isRunning = tick.isRunning,
            modifier = Modifier.fillMaxSize(),
        )

        // Foreground CRT Silkscreen & Phosphor Ivory Digital Counter
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Status Row + Calibrated dB Scale
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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

            // Central Tube Header + Enlarged Phosphor Timecode tucked tightly below VU arc
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (compactMode) 18.dp else 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp),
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
                        fontSize = if (compactMode) 12.sp else 13.5.sp,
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
                        fontSize = if (compactMode) 28.sp else 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.1.sp,
                        glowColor = Color(0xA6FF6A1A),
                        glowBlurRadiusPx = if (compactMode) 14f else 18f,
                    ),
                    color = Color(0xFFFFEBD0),
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 1.dp),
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

/**
 * Isolated leaf composable for the CRT VU needle so smooth spring motion and soft glow
 * never trigger recomposition or redraws on the cached CRT glass and scale arc.
 */
@Composable
private fun MinicompCrtNeedleLeaf(
    targetNeedleAngle: Float,
    isRunning: Boolean,
    modifier: Modifier = Modifier,
) {
    val animatedAngle by animateFloatAsState(
        targetValue = targetNeedleAngle,
        animationSpec = spring(dampingRatio = 0.74f, stiffness = 180f),
        label = "minicompVuNeedleLeaf",
    )
    val glowAlpha = if (isRunning) {
        val pulseTransition = rememberInfiniteTransition(label = "needleGlowPulse")
        val breath by pulseTransition.animateFloat(
            initialValue = 0.78f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "needleGlowBreath",
        )
        breath
    } else {
        0.72f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val apexY = h * 0.215f
        val arcR = min(h * 0.66f, w * 0.64f)
        val pivotX = w * 0.50f
        val pivotY = apexY + arcR
        val clampedAngle = animatedAngle.coerceIn(-42f, 42f)
        val needleInnerR = arcR * 0.70f
        val needleOuterR = arcR * 1.09f

        rotate(degrees = clampedAngle, pivot = Offset(pivotX, pivotY)) {
            drawLine(
                color = Color(0xFFFF5A1F).copy(alpha = 0.30f * glowAlpha),
                start = Offset(pivotX, pivotY - needleInnerR),
                end = Offset(pivotX, pivotY - needleOuterR),
                strokeWidth = 3.6.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = Color(0xFFFF4D1A),
                start = Offset(pivotX, pivotY - needleInnerR),
                end = Offset(pivotX, pivotY - needleOuterR),
                strokeWidth = 1.55.dp.toPx(),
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
}

@Composable
private fun MinicompSpeakerPlate(
    mode: StudyTimerMode,
    compactMode: Boolean,
    centeredGrille: Boolean,
    onToggleMode: (() -> Unit)?,
    onTapSpeakerSettings: (() -> Unit)?,
    modifier: Modifier = Modifier,
    grilleSizeOverride: Dp? = null,
) {
    val plateShape = RoundedCornerShape(16.dp)
    val grilleSize = grilleSizeOverride ?: when {
        centeredGrille && compactMode -> 78.dp
        centeredGrille -> 86.dp
        compactMode -> 76.dp
        else -> 92.dp
    }

    Box(
        modifier = modifier
            .cssDropShadow(
                shape = plateShape,
                bloomColor = Color.Transparent,
                contactColor = Color(0x3D000000),
                contactBlur = 7.dp,
                contactOffsetY = 3.dp,
                contactSpread = (-1).dp,
            )
            .clip(plateShape)
            .drawWithCache {
                val plateBrush = Brush.linearGradient(
                    listOf(Color(0xFFECEFF4), Color(0xFFD9DFE8)),
                )
                val borderStroke = Stroke(width = 1.dp.toPx())
                onDrawBehind {
                    drawRect(brush = plateBrush)
                    drawRect(color = Color(0xB8FFFFFF), style = borderStroke)
                }
            }
            .padding(
                horizontal = if (centeredGrille) 8.dp else 10.dp,
                vertical = if (centeredGrille) 8.dp else 8.dp,
            ),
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
                .padding(top = if (centeredGrille) 4.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Mid-charcoal speaker disc (#3B4049) with very dark holes (#0A0C0F), outer dot ring,
            // and 1px lower-edge (#6B7280) highlights cached once in drawWithCache.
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
                    .testTag("minicomp_speaker_grille")
                    .drawWithCache {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension * 0.485f

                        val discBrush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF414751),
                                Color(0xFF3B4049),
                                Color(0xFF2F343C),
                            ),
                            center = Offset(cx - r * 0.14f, cy - r * 0.14f),
                            radius = r * 1.2f,
                        )
                        val innerRimStroke = Stroke(width = 1.1.dp.toPx())

                        // Perimeter dark dot ring around the edge
                        val ringCount = if (compactMode) 28 else 32
                        val ringRadius = r * 0.875f
                        val ringDotR = (if (compactMode) 1.25.dp else 1.4.dp).toPx()
                        val edgeRingHoles = List(ringCount) { idx ->
                            val angle = idx * (2.0 * PI / ringCount)
                            Triple(
                                cx + (cos(angle) * ringRadius).toFloat(),
                                cy + (sin(angle) * ringRadius).toFloat(),
                                ringDotR,
                            )
                        }

                        // Even dense hexagonal perforation matrix inside the perimeter ring
                        val pitch = (if (compactMode) 4.8.dp else 5.3.dp).toPx()
                        val rowStep = pitch * 0.866f
                        val maxInnerDist = r * 0.74f
                        val innerDotR = (if (compactMode) 1.38.dp else 1.54.dp).toPx()
                        val innerHoles = buildList {
                            val maxRows = (maxInnerDist / rowStep).toInt() + 1
                            val maxCols = (maxInnerDist / pitch).toInt() + 1
                            for (row in -maxRows..maxRows) {
                                val y = row * rowStep
                                val xOffset = if (row % 2 != 0) pitch * 0.5f else 0f
                                for (col in -maxCols..maxCols) {
                                    val x = col * pitch + xOffset
                                    if (sqrt(x * x + y * y) <= maxInnerDist) {
                                        add(Triple(cx + x, cy + y, innerDotR))
                                    }
                                }
                            }
                        }

                        val allHoles = innerHoles + edgeRingHoles

                        onDrawBehind {
                            // Mid-charcoal acoustic disc (#3B4049)
                            drawCircle(
                                brush = discBrush,
                                radius = r,
                                center = Offset(cx, cy),
                            )
                            // Subtle dark recessed rim inside perimeter
                            drawCircle(
                                color = Color(0x55000000),
                                radius = r - 0.6.dp.toPx(),
                                center = Offset(cx, cy),
                                style = innerRimStroke,
                            )
                            // Each dot has a 1px lower-edge highlight (#6B7280) + deep #0A0C0F hole
                            allHoles.forEach { (hx, hy, hr) ->
                                drawCircle(
                                    color = Color(0xFF6B7280),
                                    radius = hr,
                                    center = Offset(hx, hy + 1f),
                                )
                                drawCircle(
                                    color = Color(0xFF0A0C0F),
                                    radius = hr,
                                    center = Offset(hx, hy),
                                )
                            }
                        }
                    },
            )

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

@Composable
private fun MinicompMechanicalKey(
    isOrangePower: Boolean,
    isActiveAccent: Boolean,
    isRunning: Boolean,
    isPaused: Boolean,
    contentDesc: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    var isPressed by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        onDispose { isPressed = false }
    }
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) 2.5.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 750f),
        label = "keyPressOffset",
    )

    // Leaf-isolated power glow: 0f idle (muted amber-grey), 1.28f start flare -> 1.0f running, 0.42f paused
    val powerGlow = remember {
        Animatable(
            when {
                !isOrangePower -> 0f
                isRunning -> 1.0f
                isPaused -> 0.42f
                else -> 0f
            },
        )
    }
    LaunchedEffect(isOrangePower, isRunning, isPaused) {
        if (!isOrangePower) return@LaunchedEffect
        when {
            isRunning -> {
                powerGlow.snapTo(1.28f)
                powerGlow.animateTo(1.0f, tween(650, easing = FastOutSlowInEasing))
            }
            isPaused -> {
                powerGlow.animateTo(0.42f, tween(280, easing = FastOutSlowInEasing))
            }
            else -> {
                powerGlow.animateTo(0.0f, tween(260, easing = FastOutSlowInEasing))
            }
        }
    }

    val keyShape = RoundedCornerShape(12.dp)
    val underRimBrush = when {
        !isOrangePower -> Brush.verticalGradient(listOf(Color(0xFF9EA7B6), Color(0xFF6B7484)))
        isRunning -> Brush.verticalGradient(listOf(Color(0xFFCC5B2B), Color(0xFF8C3512)))
        isPaused -> Brush.verticalGradient(listOf(Color(0xFFA65732), Color(0xFF70361C)))
        else -> Brush.verticalGradient(listOf(Color(0xFF5A524B), Color(0xFF39332E)))
    }

    // Outer tactile container ensuring >=48dp touch height, separate visible keycap rim, and guaranteed release
    Box(
        modifier = modifier
            .height(49.dp)
            .semantics { contentDescription = contentDesc }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val downEvent = awaitPointerEvent(PointerEventPass.Initial)
                        if (downEvent.changes.any { it.pressed }) {
                            isPressed = true
                            try {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    if (event.changes.none { it.pressed }) break
                                }
                            } finally {
                                isPressed = false
                            }
                        }
                    }
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    isPressed = false
                    onClick()
                },
            )
            .testTag(testTag),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Static cached soft cast shadow + visible shadowed bottom thickness wall
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .offset(y = 5.dp)
                .cssDropShadow(
                    shape = keyShape,
                    bloomColor = Color.Transparent,
                    contactColor = Color(0x52000000),
                    contactBlur = 7.dp,
                    contactOffsetY = 3.dp,
                    contactSpread = (-1).dp,
                )
                .clip(keyShape)
                .background(underRimBrush),
        )

        // Leaf-isolated GPU-alpha orange bloom layer for the running/paused Power key
        if (isOrangePower) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .offset(y = 3.dp)
                    .graphicsLayer { alpha = (powerGlow.value * 0.85f).coerceIn(0f, 1f) }
                    .cssDropShadow(
                        shape = keyShape,
                        bloomColor = Color(0xC8FF6E24),
                        bloomBlur = 14.dp,
                        bloomOffsetY = 2.dp,
                        contactColor = Color.Transparent,
                    ),
            )
        }

        // Depressible extruded keycap top face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .offset(y = pressOffset)
                .clip(keyShape)
                .background(
                    when {
                        !isOrangePower -> Brush.verticalGradient(
                            listOf(Color(0xFFFFFFFF), Color(0xFFEAEEF4)),
                        )
                        isRunning -> Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFFD4AF),
                                Color(0xFFF69058),
                                Color(0xFFD66332),
                            ),
                        )
                        isPaused -> Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFEBA87A),
                                Color(0xFFCF6E3B),
                                Color(0xFFA64C23),
                            ),
                        )
                        else -> Brush.verticalGradient(
                            // Muted amber-grey keycap clearly resting above its shadowed bottom edge
                            colors = listOf(
                                Color(0xFFA59B92),
                                Color(0xFF8B8279),
                            ),
                        )
                    },
                )
                .border(
                    width = 1.dp,
                    color = when {
                        !isOrangePower -> Color(0xEBFFFFFF)
                        isRunning -> Color(0x88FFE6D1)
                        isPaused -> Color(0x5CEFE3D6)
                        else -> Color(0x5CEFE9E2)
                    },
                    shape = keyShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            content()

            // Orange armed LED micro-pip (used only on LOCK when focusLockArmed is true)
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
    topMark: String,
    leftMark: String,
    rightMark: String,
    centerSymbol: String,
    targetAngleDegrees: Float,
    isGlowingOrange: Boolean,
    compactMode: Boolean,
    testTag: String,
    contentDesc: String,
    onTapStep: () -> Unit,
    onDragDeltaMinutes: (Int) -> Unit,
    modifier: Modifier = Modifier,
    frameSizeOverride: Dp? = null,
) {
    val frameSize = frameSizeOverride ?: if (compactMode) 72.dp else 78.dp
    val knobSize = frameSize * (if (compactMode) 0.62f else 0.66f)
    var dragAccum by remember { mutableFloatStateOf(0f) }

    // Leaf-isolated spring rotation so twisting a dial only updates this composable
    val angleDegrees by animateFloatAsState(
        targetValue = targetAngleDegrees,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "minicompDialAngle",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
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
                .testTag(testTag)
                .drawWithCache {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val ringR = (knobSize.toPx() * 0.5f) + 5.5.dp.toPx()
                    val majorDotR = 1.6.dp.toPx()
                    val minorDotR = 1.05.dp.toPx()
                    val dotAngles = floatArrayOf(
                        -116f, -96f, -76f, -56f, -38f,
                        38f, 56f, 76f, 96f, 116f,
                    )
                    val dots = dotAngles.map { offsetDeg ->
                        val rad = (-90f + offsetDeg) * PI / 180.0
                        val x = cx + (cos(rad) * ringR).toFloat()
                        val y = cy + (sin(rad) * ringR).toFloat()
                        val isShoulderDot = offsetDeg == -38f || offsetDeg == 38f
                        Triple(x, y, if (isShoulderDot) majorDotR else minorDotR)
                    }
                    // Subtle shadowed socket well behind the knob
                    val wellRadius = (knobSize.toPx() * 0.5f) + 1.8.dp.toPx()
                    val wellShadowBrush = Brush.radialGradient(
                        colors = listOf(
                            Color(0x52000000),
                            Color(0x2E000000),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy + 1.dp.toPx()),
                        radius = wellRadius * 1.15f,
                    )

                    onDrawBehind {
                        drawCircle(
                            brush = wellShadowBrush,
                            radius = wellRadius * 1.15f,
                            center = Offset(cx, cy + 1.dp.toPx()),
                        )
                        dots.forEach { (dx, dy, dr) ->
                            drawCircle(
                                color = if (dr == majorDotR) Color(0xFF4B5563) else Color(0xFF8A94A3),
                                radius = dr,
                                center = Offset(dx, dy),
                            )
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            // Silkscreen Calibration Markings Around Circumference (boosted size & dark slate contrast)
            val scaleFontSize = if (compactMode) 8.sp else 7.5.sp
            val scaleColor = Color(0xFF374151)
            Text(
                text = topMark,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = scaleFontSize,
                ),
                color = scaleColor,
                modifier = Modifier.align(Alignment.TopCenter),
            )
            Text(
                text = leftMark,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = scaleFontSize,
                ),
                color = scaleColor,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 5.dp),
            )
            Text(
                text = rightMark,
                style = TextStyle(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = scaleFontSize,
                ),
                color = scaleColor,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 5.dp),
            )

            // Dark-Rimmed Shadowed Well + Rotating Concave Metallic / Glowing-Orange Knob
            Box(
                modifier = Modifier
                    .size(knobSize)
                    .cssDropShadow(
                        shape = CircleShape,
                        bloomColor = if (isGlowingOrange) Color(0x6BFA580A) else Color.Transparent,
                        bloomBlur = 12.dp,
                        bloomOffsetY = 3.dp,
                        contactColor = Color(0x52000000),
                        contactBlur = 8.dp,
                        contactOffsetY = 4.dp,
                        contactSpread = (-1).dp,
                    )
                    .clip(CircleShape)
                    .graphicsLayer { rotationZ = angleDegrees },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerR = size.minDimension * 0.50f
                    val bodyR = outerR * 0.94f
                    val dishR = size.minDimension * 0.33f

                    // Subtle dark socket rim & well edge
                    drawCircle(
                        color = if (isGlowingOrange) Color(0xFF56200A) else Color(0xFF353B45),
                        radius = outerR,
                        center = Offset(cx, cy),
                    )

                    // Outer chamfered rotary body
                    drawCircle(
                        brush = if (isGlowingOrange) {
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFF8A42), Color(0xFFFF5500), Color(0xFFC23600)),
                                center = Offset(cx - bodyR * 0.25f, cy - bodyR * 0.25f),
                                radius = bodyR * 1.45f,
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE5E9F0), Color(0xFFC4CCD6)),
                                center = Offset(cx - bodyR * 0.25f, cy - bodyR * 0.25f),
                                radius = bodyR * 1.45f,
                            )
                        },
                        radius = bodyR,
                        center = Offset(cx, cy),
                    )

                    // Shadowed concave dished thumb well
                    drawCircle(
                        color = if (isGlowingOrange) Color(0x3D4A1500) else Color(0x2B1F2937),
                        radius = dishR + 0.8.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        brush = if (isGlowingOrange) {
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFEA5207), Color(0xFFB53600)),
                                center = Offset(cx + dishR * 0.28f, cy + dishR * 0.28f),
                                radius = dishR * 1.3f,
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(Color(0xFFD5DCE5), Color(0xFFAEB7C4)),
                                center = Offset(cx + dishR * 0.28f, cy + dishR * 0.28f),
                                radius = dishR * 1.3f,
                            )
                        },
                        radius = dishR,
                        center = Offset(cx, cy),
                    )

                    // Crisp rotating index pip / notch at 12 o'clock (small white highlight dot on MAKE-UP)
                    if (isGlowingOrange) {
                        drawCircle(
                            color = Color(0x55FFFFFF),
                            radius = 3.2.dp.toPx(),
                            center = Offset(cx, cy - dishR * 0.66f),
                        )
                        drawCircle(
                            color = Color(0xFFFFFFFF),
                            radius = 1.8.dp.toPx(),
                            center = Offset(cx, cy - dishR * 0.66f),
                        )
                    } else {
                        drawLine(
                            color = Color(0xFF4B5563),
                            start = Offset(cx, cy - dishR * 0.86f),
                            end = Offset(cx, cy - dishR * 0.42f),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }

                // Counter-rotated crisp center legend so θ / dB remains upright
                Text(
                    text = centerSymbol,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 7.sp,
                    ),
                    color = if (isGlowingOrange) Color(0xDDFFE1CC) else Color(0xAA474D56),
                    modifier = Modifier.graphicsLayer { rotationZ = -angleDegrees },
                )
            }
        }

        // Smaller Tracked Hardware Silkscreen Label Only (COMPRESS / MAKE-UP)
        Text(
            text = title,
            style = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compactMode) 9.sp else 8.5.sp,
                letterSpacing = 0.85.sp,
            ),
            color = Color(0xFF333A45),
            maxLines = 1,
        )
    }
}
