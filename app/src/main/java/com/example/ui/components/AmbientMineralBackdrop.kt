package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentMood
import com.example.ui.theme.AppThemeId
import com.example.ui.theme.GhickinTokens

/**
 * 1.7.0 Zero-Lag Static Cached Ambient Backdrop:
 * Eliminates the prior 60fps infinite full-screen radial gradient allocation that caused jank.
 * Renders a crisp, GPU-cached atmospheric studio sheen tailored per workspace theme
 * (including Nebula's plum-violet dual-orb glow and Claude's warm sanctuary wash).
 */
@Composable
fun AmbientMineralBackdrop(
    @Suppress("UNUSED_PARAMETER") accentMood: AccentMood,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    val activeTheme = tokens.activeTheme
    val bgColor = tokens.amoledBackground
    val accentColor = tokens.themeAccent

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
            .drawWithCache {
                val w = size.width
                val h = size.height
                if (w <= 0f || h <= 0f) {
                    onDrawBehind {}
                } else {
                    val primaryCenter = Offset(w * 0.28f, h * 0.12f)
                    val primaryRadius = maxOf(w, h) * 0.62f
                    val primaryBrush = when (activeTheme) {
                        AppThemeId.GROK_BLACK -> Brush.radialGradient(
                            colors = listOf(Color(0x10FFFFFF), Color(0x04FFFFFF), Color.Transparent),
                            center = primaryCenter,
                            radius = primaryRadius,
                        )
                        AppThemeId.CLAUDE_EDITORIAL -> Brush.radialGradient(
                            colors = listOf(Color(0x1AE8643B), Color(0x08E8643B), Color.Transparent),
                            center = primaryCenter,
                            radius = primaryRadius,
                        )
                        AppThemeId.PAPER_LIGHT -> Brush.radialGradient(
                            colors = listOf(Color(0x14E8643B), Color(0x06BFE86B), Color.Transparent),
                            center = primaryCenter,
                            radius = primaryRadius,
                        )
                        AppThemeId.SLATE -> Brush.radialGradient(
                            colors = listOf(Color(0x187CC4FA), Color(0x077CC4FA), Color.Transparent),
                            center = primaryCenter,
                            radius = primaryRadius,
                        )
                        AppThemeId.NEBULA -> Brush.radialGradient(
                            colors = listOf(Color(0x2EC084FC), Color(0x16EC4899), Color.Transparent),
                            center = Offset(w * 0.50f, h * 0.14f),
                            radius = maxOf(w, h) * 0.68f,
                        )
                    }

                    val secondaryBrush = if (activeTheme == AppThemeId.NEBULA) {
                        Brush.radialGradient(
                            colors = listOf(Color(0x1C6366F1), Color.Transparent),
                            center = Offset(w * 0.85f, h * 0.82f),
                            radius = maxOf(w, h) * 0.52f,
                        )
                    } else if (activeTheme == AppThemeId.PAPER_LIGHT) {
                        Brush.radialGradient(
                            colors = listOf(Color(0x12BFE86B), Color.Transparent),
                            center = Offset(w * 0.88f, h * 0.86f),
                            radius = maxOf(w, h) * 0.44f,
                        )
                    } else {
                        null
                    }

                    onDrawBehind {
                        drawCircle(
                            brush = primaryBrush,
                            radius = primaryRadius,
                            center = if (activeTheme == AppThemeId.NEBULA) Offset(w * 0.50f, h * 0.14f) else primaryCenter,
                        )
                        if (secondaryBrush != null) {
                            drawCircle(
                                brush = secondaryBrush,
                                radius = maxOf(w, h) * 0.52f,
                                center = Offset(w * 0.85f, h * 0.82f),
                            )
                        }
                    }
                }
            },
    )
}
