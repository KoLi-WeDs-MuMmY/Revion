package com.example.ui.timer

import android.graphics.BlurMaskFilter
import android.graphics.Paint as NativePaint
import android.graphics.Path as NativePath
import android.graphics.RectF
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFamily

/**
 * Draws a two-layer CSS-style drop shadow behind the composable:
 * 1. A dark ground-contact shadow for physical lift.
 * 2. A colored luminous bloom layer for studio backlighting / phosphor glow.
 *
 * Uses [Modifier.drawWithCache] so [android.graphics.Paint], [BlurMaskFilter], and shadow
 * geometry are allocated only when size or parameters change, never per frame.
 *
 * Supports rounded rectangles, circles (`CircleShape`), rectangles, and generic [Shape] outlines.
 *
 * Note on `minSdk = 24`: [BlurMaskFilter] is hardware-accelerated on Android 9+ (API 28+).
 * On API 24–27, HWUI may render the blur via software path or ignore it unless a software layer
 * is applied; zero-radius blurs are skipped safely to avoid [IllegalArgumentException].
 */
fun Modifier.cssDropShadow(
    shape: Shape = RoundedCornerShape(16.dp),
    bloomColor: Color = Color.Transparent,
    bloomBlur: Dp = 18.dp,
    bloomOffsetX: Dp = 0.dp,
    bloomOffsetY: Dp = 4.dp,
    bloomSpread: Dp = 0.dp,
    contactColor: Color = Color(0x66000000),
    contactBlur: Dp = 12.dp,
    contactOffsetX: Dp = 0.dp,
    contactOffsetY: Dp = 6.dp,
    contactSpread: Dp = (-2).dp,
): Modifier = this.drawWithCache {
    val outline = shape.createOutline(size, layoutDirection, this)

    val contactPaint = buildShadowPaint(contactColor, contactBlur.toPx())
    val bloomPaint = buildShadowPaint(bloomColor, bloomBlur.toPx())

    val contactLayer = contactPaint?.let { paint ->
        buildCachedShadowLayer(
            outline = outline,
            paint = paint,
            offsetX = contactOffsetX.toPx(),
            offsetY = contactOffsetY.toPx(),
            spreadPx = contactSpread.toPx(),
        )
    }
    val bloomLayer = bloomPaint?.let { paint ->
        buildCachedShadowLayer(
            outline = outline,
            paint = paint,
            offsetX = bloomOffsetX.toPx(),
            offsetY = bloomOffsetY.toPx(),
            spreadPx = bloomSpread.toPx(),
        )
    }

    onDrawBehind {
        if (contactLayer != null) drawCachedShadowLayer(contactLayer)
        if (bloomLayer != null) drawCachedShadowLayer(bloomLayer)
    }
}

/**
 * Convenience overload of [cssDropShadow] for callers specifying an explicit [CornerRadius]
 * (in pixels) rather than a [Shape].
 */
fun Modifier.cssDropShadow(
    cornerRadius: CornerRadius,
    bloomColor: Color = Color.Transparent,
    bloomBlur: Dp = 18.dp,
    bloomOffsetX: Dp = 0.dp,
    bloomOffsetY: Dp = 4.dp,
    bloomSpread: Dp = 0.dp,
    contactColor: Color = Color(0x66000000),
    contactBlur: Dp = 12.dp,
    contactOffsetX: Dp = 0.dp,
    contactOffsetY: Dp = 6.dp,
    contactSpread: Dp = (-2).dp,
): Modifier = this.drawWithCache {
    val contactPaint = buildShadowPaint(contactColor, contactBlur.toPx())
    val bloomPaint = buildShadowPaint(bloomColor, bloomBlur.toPx())

    val contactLayer = contactPaint?.let { paint ->
        val spread = contactSpread.toPx()
        val ox = contactOffsetX.toPx()
        val oy = contactOffsetY.toPx()
        CachedShadowLayer.RoundRect(
            paint = paint,
            rect = RectF(-spread + ox, -spread + oy, size.width + spread + ox, size.height + spread + oy),
            rx = (cornerRadius.x + spread).coerceAtLeast(0f),
            ry = (cornerRadius.y + spread).coerceAtLeast(0f),
        )
    }
    val bloomLayer = bloomPaint?.let { paint ->
        val spread = bloomSpread.toPx()
        val ox = bloomOffsetX.toPx()
        val oy = bloomOffsetY.toPx()
        CachedShadowLayer.RoundRect(
            paint = paint,
            rect = RectF(-spread + ox, -spread + oy, size.width + spread + ox, size.height + spread + oy),
            rx = (cornerRadius.x + spread).coerceAtLeast(0f),
            ry = (cornerRadius.y + spread).coerceAtLeast(0f),
        )
    }

    onDrawBehind {
        if (contactLayer != null) drawCachedShadowLayer(contactLayer)
        if (bloomLayer != null) drawCachedShadowLayer(bloomLayer)
    }
}

/**
 * Stub for native CSS `inset` inner shadows (recessed wells, concave chambers, and carved bevels).
 *
 * Returns `this` unchanged in Phase 1; full offscreen inverse-mask implementation will be added
 * in a later phase when individual timer instruments are redesigned.
 */
fun Modifier.cssInnerShadow(
    shape: Shape = RoundedCornerShape(16.dp),
    color: Color = Color(0x80000000),
    blur: Dp = 10.dp,
    offsetX: Dp = 0.dp,
    offsetY: Dp = 3.dp,
    spread: Dp = 0.dp,
): Modifier {
    // TODO(Phase 2+): Implement true CSS inset shadow via CompositingStrategy.Offscreen
    //  with inverse blurred stroke / SRC_OUT masking cached inside drawWithCache.
    return this
}

/**
 * Builds a tabular-numeral (`tnum`) [TextStyle] with an optional luminous glow [Shadow] for
 * timer and studio timecode displays.
 *
 * Defaults to the bundled [JetBrainsMonoFamily] (`res/font/jetbrains_mono.ttf`) while allowing
 * an optional [fontFamily] override for instruments that use Space Grotesk, Outfit, or Lora.
 */
fun DisplayTimecodeStyle(
    fontSize: TextUnit = 28.sp,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    letterSpacing: TextUnit = 1.2.sp,
    glowColor: Color = Color(0x99FF6A1A),
    glowBlurRadiusPx: Float = 14f,
    glowOffset: Offset = Offset.Zero,
    fontFamily: FontFamily = JetBrainsMonoFamily,
    lineHeight: TextUnit = TextUnit.Unspecified,
): TextStyle = TextStyle(
    fontFamily = fontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    fontFeatureSettings = "tnum",
    shadow = if (glowColor.alpha > 0f && glowBlurRadiusPx > 0f) {
        Shadow(
            color = glowColor,
            offset = glowOffset,
            blurRadius = glowBlurRadiusPx,
        )
    } else {
        null
    },
)

private sealed class CachedShadowLayer(val paint: NativePaint) {
    class Rect(paint: NativePaint, val rect: RectF) : CachedShadowLayer(paint)

    class RoundRect(
        paint: NativePaint,
        val rect: RectF,
        val rx: Float,
        val ry: Float,
    ) : CachedShadowLayer(paint)

    class Path(
        paint: NativePaint,
        val path: NativePath,
        val offsetX: Float,
        val offsetY: Float,
    ) : CachedShadowLayer(paint)
}

private fun buildShadowPaint(color: Color, blurRadiusPx: Float): NativePaint? {
    if (color.alpha <= 0f) return null
    return NativePaint(NativePaint.ANTI_ALIAS_FLAG).apply {
        style = NativePaint.Style.FILL
        this.color = color.toArgb()
        if (blurRadiusPx > 0.5f) {
            maskFilter = BlurMaskFilter(blurRadiusPx, BlurMaskFilter.Blur.NORMAL)
        }
    }
}

private fun buildCachedShadowLayer(
    outline: Outline,
    paint: NativePaint,
    offsetX: Float,
    offsetY: Float,
    spreadPx: Float,
): CachedShadowLayer = when (outline) {
    is Outline.Rectangle -> {
        val r = outline.rect
        CachedShadowLayer.Rect(
            paint = paint,
            rect = RectF(
                r.left - spreadPx + offsetX,
                r.top - spreadPx + offsetY,
                r.right + spreadPx + offsetX,
                r.bottom + spreadPx + offsetY,
            ),
        )
    }

    is Outline.Rounded -> {
        val rr = outline.roundRect
        val rect = RectF(
            rr.left - spreadPx + offsetX,
            rr.top - spreadPx + offsetY,
            rr.right + spreadPx + offsetX,
            rr.bottom + spreadPx + offsetY,
        )
        val isUniform =
            rr.topLeftCornerRadius == rr.topRightCornerRadius &&
                rr.topLeftCornerRadius == rr.bottomRightCornerRadius &&
                rr.topLeftCornerRadius == rr.bottomLeftCornerRadius
        if (isUniform) {
            CachedShadowLayer.RoundRect(
                paint = paint,
                rect = rect,
                rx = (rr.topLeftCornerRadius.x + spreadPx).coerceAtLeast(0f),
                ry = (rr.topLeftCornerRadius.y + spreadPx).coerceAtLeast(0f),
            )
        } else {
            val radii = floatArrayOf(
                (rr.topLeftCornerRadius.x + spreadPx).coerceAtLeast(0f),
                (rr.topLeftCornerRadius.y + spreadPx).coerceAtLeast(0f),
                (rr.topRightCornerRadius.x + spreadPx).coerceAtLeast(0f),
                (rr.topRightCornerRadius.y + spreadPx).coerceAtLeast(0f),
                (rr.bottomRightCornerRadius.x + spreadPx).coerceAtLeast(0f),
                (rr.bottomRightCornerRadius.y + spreadPx).coerceAtLeast(0f),
                (rr.bottomLeftCornerRadius.x + spreadPx).coerceAtLeast(0f),
                (rr.bottomLeftCornerRadius.y + spreadPx).coerceAtLeast(0f),
            )
            val nativePath = NativePath().apply {
                addRoundRect(rect, radii, NativePath.Direction.CW)
            }
            CachedShadowLayer.Path(
                paint = paint,
                path = nativePath,
                offsetX = 0f,
                offsetY = 0f,
            )
        }
    }

    is Outline.Generic -> {
        CachedShadowLayer.Path(
            paint = paint,
            path = outline.path.asAndroidPath(),
            offsetX = offsetX,
            offsetY = offsetY,
        )
    }
}

private fun DrawScope.drawCachedShadowLayer(layer: CachedShadowLayer) {
    drawIntoCanvas { canvas ->
        val native = canvas.nativeCanvas
        when (layer) {
            is CachedShadowLayer.Rect -> native.drawRect(layer.rect, layer.paint)
            is CachedShadowLayer.RoundRect -> native.drawRoundRect(layer.rect, layer.rx, layer.ry, layer.paint)
            is CachedShadowLayer.Path -> {
                if (layer.offsetX != 0f || layer.offsetY != 0f) {
                    native.save()
                    native.translate(layer.offsetX, layer.offsetY)
                    native.drawPath(layer.path, layer.paint)
                    native.restore()
                } else {
                    native.drawPath(layer.path, layer.paint)
                }
            }
        }
    }
}
