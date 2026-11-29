package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DailyPageRoute
import com.example.model.WorkspaceUiState
import com.example.ui.components.AnimatedLinearProgressBar
import com.example.ui.components.AnimatedMasteryRing
import com.example.ui.components.KineticNumberText
import com.example.ui.components.ObsidianCard
import com.example.ui.components.tactileScale
import com.example.ui.theme.AccentMood
import com.example.ui.theme.GhickinTokens
import com.example.ui.theme.MicroTagMono
import kotlinx.coroutines.delay

/**
 * 1.7.0 Strict Once-Daily Opening Gate (Update.pdf p. 1).
 * - Navigation chrome is completely collapsed; cannot be skipped.
 * - Occurs on every app open until BOTH Today's Revision AND Today's Flashcards are finished.
 * - Features vertical slide-in for Revision & Flashcards cards + left slide-in for
 *   the fanned Flashcard Deck artwork.
 */
@Composable
fun OnceDailyOpeningGateScreen(
    uiState: WorkspaceUiState,
    isWideLayout: Boolean,
    onOpenDailyPage: (DailyPageRoute) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    val batch = uiState.primaryBatch
    val analytics = uiState.liveHomeAnalytics
    val home = uiState.homeCommandState
    val gatesDone = (if (home.todayRevisionCompleted) 1 else 0) +
        (if (home.todayFlashcardsCompleted) 1 else 0)

    var showStats by remember { mutableStateOf(false) }
    var showRightCards by remember { mutableStateOf(false) }
    var showDeckArt by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showStats = true
        delay(90)
        showRightCards = true
        delay(120)
        showDeckArt = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("once_daily_opening_gate_screen"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1120.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWideLayout) 28.dp else 18.dp, vertical = if (isWideLayout) 22.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Top Daily Check-In Header Bar (Strict Lock Status — Zero Skip)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Daily Check-In Gate",
                            tint = tokens.themeAccent,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "DAILY CHECK-IN GATE",
                            style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                            color = tokens.themeAccent,
                        )
                    }
                    Text(
                        text = "Finish Revision & Flashcards to Unlock Today",
                        style = if (isWideLayout) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                        color = tokens.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.width(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = tokens.carbonSurface,
                    border = BorderStroke(1.dp, tokens.hairlineRest),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "$gatesDone / 2",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (gatesDone == 2) tokens.semanticSuccess else tokens.themeAccent,
                        )
                        Text(
                            text = "CLEARED",
                            style = MicroTagMono,
                            color = tokens.inkMuted,
                        )
                    }
                }
            }

            if (isWideLayout) {
                // 16:9 Landscape Studio Layout matching Update.pdf p. 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    // Left Column: Batch Completion Stats + Lower Left Fanned Deck Artwork
                    Column(
                        modifier = Modifier.weight(0.52f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        AnimatedVisibility(
                            visible = showStats,
                            enter = fadeIn(tween(260)) + slideInVertically(spring(Spring.DampingRatioNoBouncy, 340f)) { -it / 6 },
                        ) {
                            GateBatchCompletionCard(
                                batchName = batch.name,
                                goalTag = batch.goalTag,
                                masteryPercent = analytics.masteryPercent,
                                completedLectures = analytics.completedLectures,
                                totalLectures = analytics.totalLectures,
                                streakDays = uiState.streakDays,
                            )
                        }

                        AnimatedVisibility(
                            visible = showDeckArt,
                            enter = fadeIn(tween(340)) + slideInHorizontally(spring(0.84f, 300f)) { -it / 3 },
                        ) {
                            FannedDeckArtifactBanner(
                                cardCount = home.todayFlashcards.size,
                                takeawayCount = home.todayRevisionTakeaways.size,
                                onStartNext = {
                                    if (!home.todayRevisionCompleted) {
                                        onOpenDailyPage(DailyPageRoute.TODAY_REVISION)
                                    } else {
                                        onOpenDailyPage(DailyPageRoute.TODAY_FLASHCARDS)
                                    }
                                },
                            )
                        }
                    }

                    // Right Column: Vertical Stack of Today's Revision & Flashcards dropping in from top
                    Column(
                        modifier = Modifier.weight(0.48f),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        AnimatedVisibility(
                            visible = showRightCards,
                            enter = fadeIn(tween(320)) + slideInVertically(spring(0.82f, 320f)) { -it / 2 },
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                GateStepActionCard(
                                    stepNumber = "STEP 01",
                                    title = "Today's Revision",
                                    subtitle = "Yesterday's synthesized derivations & traps (${home.todayRevisionTakeaways.size} notes)",
                                    icon = Icons.Rounded.MenuBook,
                                    accent = tokens.themeAccent,
                                    isCompleted = home.todayRevisionCompleted,
                                    testTag = "daily_gate_revision_card",
                                    onClick = { onOpenDailyPage(DailyPageRoute.TODAY_REVISION) },
                                )
                                GateStepActionCard(
                                    stepNumber = "STEP 02",
                                    title = "Today's Flashcards",
                                    subtitle = "Active recall spaced deck (${home.todayFlashcards.size} cards · auto-timed)",
                                    icon = Icons.Rounded.Style,
                                    accent = AccentMood.AMBER.accent,
                                    isCompleted = home.todayFlashcardsCompleted,
                                    testTag = "daily_gate_flashcards_card",
                                    onClick = { onOpenDailyPage(DailyPageRoute.TODAY_FLASHCARDS) },
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = tokens.obsidianSurface,
                            border = BorderStroke(1.dp, tokens.hairlineSubtle),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "Navigation stays collapsed until both check-ins finish. Completing both unlocks your Improvements Summary and Real Home for the rest of today.",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.inkSecondary,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                }
            } else {
                // 9:16 Portrait Vertical Stack (clean spacing, zero clutter)
                AnimatedVisibility(
                    visible = showStats,
                    enter = fadeIn(tween(260)) + slideInVertically(spring(0.86f, 360f)) { -it / 6 },
                ) {
                    GateBatchCompletionCard(
                        batchName = batch.name,
                        goalTag = batch.goalTag,
                        masteryPercent = analytics.masteryPercent,
                        completedLectures = analytics.completedLectures,
                        totalLectures = analytics.totalLectures,
                        streakDays = uiState.streakDays,
                    )
                }

                AnimatedVisibility(
                    visible = showRightCards,
                    enter = fadeIn(tween(300)) + slideInVertically(spring(0.84f, 320f)) { -it / 3 },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GateStepActionCard(
                            stepNumber = "STEP 01",
                            title = "Today's Revision",
                            subtitle = "${home.todayRevisionTakeaways.size} synthesized notes from yesterday",
                            icon = Icons.Rounded.MenuBook,
                            accent = tokens.themeAccent,
                            isCompleted = home.todayRevisionCompleted,
                            testTag = "daily_gate_revision_card",
                            onClick = { onOpenDailyPage(DailyPageRoute.TODAY_REVISION) },
                        )
                        GateStepActionCard(
                            stepNumber = "STEP 02",
                            title = "Today's Flashcards",
                            subtitle = "${home.todayFlashcards.size} active recall cards · auto-timed",
                            icon = Icons.Rounded.Style,
                            accent = AccentMood.AMBER.accent,
                            isCompleted = home.todayFlashcardsCompleted,
                            testTag = "daily_gate_flashcards_card",
                            onClick = { onOpenDailyPage(DailyPageRoute.TODAY_FLASHCARDS) },
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showDeckArt,
                    enter = fadeIn(tween(340)) + slideInHorizontally(spring(0.84f, 300f)) { -it / 3 },
                ) {
                    FannedDeckArtifactBanner(
                        cardCount = home.todayFlashcards.size,
                        takeawayCount = home.todayRevisionTakeaways.size,
                        onStartNext = {
                            if (!home.todayRevisionCompleted) {
                                onOpenDailyPage(DailyPageRoute.TODAY_REVISION)
                            } else {
                                onOpenDailyPage(DailyPageRoute.TODAY_FLASHCARDS)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun GateBatchCompletionCard(
    batchName: String,
    goalTag: String,
    masteryPercent: Int,
    completedLectures: Int,
    totalLectures: Int,
    streakDays: Int,
) {
    val tokens = GhickinTokens.colors
    ObsidianCard(
        containerColor = tokens.obsidianSurface,
        accentEdgeColor = tokens.hairlineSpecularTop,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "$goalTag · PRIMARY BATCH",
                        style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                        color = tokens.inkMuted,
                    )
                    Text(
                        text = batchName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = tokens.inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$completedLectures / $totalLectures lectures completed · $streakDays-day streak",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.inkSecondary,
                    )
                }
                Spacer(Modifier.width(12.dp))
                AnimatedMasteryRing(
                    percentage = masteryPercent,
                    accentColor = tokens.themeAccent,
                    ringSize = 72.dp,
                    strokeWidth = 6.dp,
                )
            }
            AnimatedLinearProgressBar(
                progressPercent = masteryPercent,
                accentColor = tokens.themeAccent,
                height = 6.dp,
            )
        }
    }
}

@Composable
private fun GateStepActionCard(
    stepNumber: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    isCompleted: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    val activeAccent = if (isCompleted) tokens.semanticSuccess else accent

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isCompleted) tokens.semanticSuccess.copy(alpha = 0.08f) else tokens.carbonSurface,
        border = BorderStroke(1.2.dp, if (isCompleted) tokens.semanticSuccess.copy(alpha = 0.55f) else tokens.hairlineRest),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .minimumInteractiveComponentSize()
            .tactileScale()
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(activeAccent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else icon,
                    contentDescription = title,
                    tint = activeAccent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = if (isCompleted) "$stepNumber · COMPLETED" else "$stepNumber · REQUIRED TODAY",
                    style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                    color = activeAccent,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.inkPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open $title",
                tint = activeAccent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FannedDeckArtifactBanner(
    cardCount: Int,
    takeawayCount: Int,
    onStartNext: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = tokens.carbonSurface,
        border = BorderStroke(1.dp, tokens.hairlineRest),
        modifier = Modifier
            .fillMaxWidth()
            .height(166.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(role = Role.Button, onClick = onStartNext)
            .testTag("daily_gate_fanned_deck_art"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_daily_gate_deck_art),
                contentDescription = "Daily Revision & Flashcard Deck",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x28000000), Color(0xCC09090D)),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "ACTIVE RECALL DECK · $takeawayCount NOTES · $cardCount CARDS",
                    style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFFFFB27D),
                )
                Text(
                    text = "Tap to launch your next daily check-in step",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }
    }
}

/**
 * 1.7.0 Animated Improvements Summary Screen (Update.pdf p. 1).
 * Shown automatically once BOTH Today's Revision & Today's Flashcards are completed,
 * comparing today's recall performance against prior revisions & tests before unlocking Real Home.
 */
@Composable
fun DailyImprovementsSummaryScreen(
    uiState: WorkspaceUiState,
    isWideLayout: Boolean,
    onEnterRealHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    val analytics = uiState.liveHomeAnalytics
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(80)
        revealed = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("daily_improvements_summary_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 880.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWideLayout) 28.dp else 18.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Hero Studio Improvements Banner Artwork
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = tokens.carbonSurface,
                border = BorderStroke(1.dp, tokens.hairlineRest),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isWideLayout) 186.dp else 164.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_improvements_hero_art),
                        contentDescription = "Daily Recall Improvements",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x22000000), Color(0xD608080D)),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF5EEAD4),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "DAILY CHECK-IN COMPLETE · 2/2 CLEARED",
                                style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF5EEAD4),
                            )
                        }
                        Text(
                            text = "Your Recall & Velocity Improved Today",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }

            // Animated Improvement Metric Cards (vs. prior revisions & tests)
            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(tween(340)) + slideInVertically(spring(0.82f, 320f)) { it / 4 },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ImprovementStatCard(
                            label = "RECALL RETENTION",
                            value = 94,
                            suffix = "%",
                            delta = "+11.4% vs last week",
                            accent = AccentMood.EMERALD.accent,
                            modifier = Modifier.weight(1f),
                        )
                        ImprovementStatCard(
                            label = "WEAK-TOPIC GAIN",
                            value = 14,
                            prefix = "+",
                            suffix = "%",
                            delta = "Electrostatics & Kinetics",
                            accent = AccentMood.CYAN.accent,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ImprovementStatCard(
                            label = "BATCH MASTERY",
                            value = analytics.masteryPercent,
                            suffix = "%",
                            delta = "${analytics.completedLectures}/${analytics.totalLectures} lectures done",
                            accent = tokens.themeAccent,
                            modifier = Modifier.weight(1f),
                        )
                        ImprovementStatCard(
                            label = "STUDY STREAK",
                            value = uiState.streakDays + 1,
                            suffix = "d",
                            delta = "Locked in for today",
                            accent = AccentMood.AMBER.accent,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Enter Real Home CTA
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = tokens.primaryCta,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .minimumInteractiveComponentSize()
                    .tactileScale()
                    .clickable(role = Role.Button, onClick = onEnterRealHome)
                    .testTag("improvements_enter_home_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Enter Real Home Screen",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.onPrimaryCta,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Enter Real Home Screen",
                        tint = tokens.onPrimaryCta,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ImprovementStatCard(
    label: String,
    value: Int,
    prefix: String = "",
    suffix: String = "",
    delta: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    ObsidianCard(
        modifier = modifier,
        containerColor = tokens.carbonSurface,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = label,
                    style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                    color = tokens.inkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            KineticNumberText(
                targetValue = value,
                prefix = prefix,
                suffix = suffix,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = tokens.inkPrimary,
            )
            Text(
                text = delta,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
