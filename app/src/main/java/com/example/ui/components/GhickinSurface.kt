package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemeId
import com.example.ui.theme.GhickinTokens
import com.example.ui.theme.MonoBadgeStyle

/**
 * 1.7.0 Theme-Aware 3D Depth Card:
 * Renders layered tactile elevation (subtle specular top bevel + grounded bottom depth rim)
 * cached with drawWithCache for smooth 60fps scrolling across all 5 workspace themes.
 */
@Composable
fun ObsidianCard(
    modifier: Modifier = Modifier,
    containerColor: Color = GhickinTokens.colors.obsidianSurface,
    accentEdgeColor: Color? = null,
    surfaceWashColor: Color = Color.Transparent,
    cornerRadius: Dp = 20.dp,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    elevationDp: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val tokens = GhickinTokens.colors
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val topEdge = accentEdgeColor ?: tokens.hairlineSpecularTop
    val bottomEdge = tokens.hairlineSubtle
    val ambientShadow = when (tokens.activeTheme) {
        AppThemeId.PAPER_LIGHT -> Color(0x1C111214)
        AppThemeId.NEBULA -> Color(0x552E1065)
        else -> Color(0x66000000)
    }

    val interactionSource = remember { MutableInteractionSource() }
    val interactiveModifier = if (onClick != null) {
        Modifier
            .tactileScale(interactionSource)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier.clip(shape)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevationDp,
                shape = shape,
                ambientColor = ambientShadow,
                spotColor = ambientShadow,
            )
            .then(interactiveModifier)
            .background(containerColor, shape)
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val cr = CornerRadius(radiusPx, radiusPx)
                val bevelBrush = Brush.verticalGradient(
                    colors = listOf(
                        if (tokens.isLightTheme) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.055f),
                        Color.Transparent,
                        if (tokens.isLightTheme) Color.Black.copy(alpha = 0.03f) else Color.Black.copy(alpha = 0.18f),
                    ),
                )
                val borderBrush = Brush.verticalGradient(
                    colors = listOf(topEdge, bottomEdge),
                )
                val washBrush = if (surfaceWashColor != Color.Transparent) {
                    Brush.linearGradient(
                        colors = listOf(surfaceWashColor, Color.Transparent),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.72f, size.height * 0.85f),
                    )
                } else {
                    null
                }
                val strokeWidth = 1.dp.toPx()

                onDrawBehind {
                    drawRoundRect(brush = bevelBrush, cornerRadius = cr)
                    if (washBrush != null) {
                        drawRoundRect(brush = washBrush, cornerRadius = cr)
                    }
                    drawRoundRect(
                        brush = borderBrush,
                        cornerRadius = cr,
                        style = Stroke(width = strokeWidth),
                    )
                }
            }
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun AnodizedPill(
    text: String,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = GhickinTokens.colors.carbonSurface,
    textColor: Color = GhickinTokens.colors.inkPrimary,
    borderColor: Color = accentColor.copy(alpha = 0.28f),
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(100.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier
                        .minimumInteractiveComponentSize()
                        .tactileScale(interactionSource, pressedScale = 0.96f)
                        .clip(shape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = accentColor.copy(alpha = 0.18f)),
                            role = Role.Button,
                            onClick = onClick,
                        )
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
        ) {
            if (leadingContent != null) {
                leadingContent()
            }
            Text(
                text = text,
                style = MonoBadgeStyle,
                color = textColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun GhickinMonogramMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val tokens = GhickinTokens.colors
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(12.dp)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tokens.carbonSurface)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.55f),
                        tokens.hairlineRest,
                    ),
                ),
                shape = shape,
            ),
    ) {
        Text(
            text = "G",
            fontFamily = MaterialTheme.typography.headlineSmall.fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = tokens.inkPrimary,
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .size(5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(tokens.themeAccent),
        )
    }
}
