package com.example.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AppRagFileId
import com.example.model.AppSettingsPreferences
import com.example.model.ClockThemeId
import com.example.model.FocusMode
import com.example.model.LayoutDensityMode
import com.example.model.MotionIntensity
import com.example.model.SettingsCategoryRoute
import com.example.model.SettingsRagHubState
import com.example.model.SettingsSectionTab
import com.example.model.SubjectIndicatorStyle
import com.example.model.WorkspaceUiState
import com.example.ui.components.tactileScale
import com.example.ui.theme.AccentMood
import com.example.ui.theme.AppThemeId
import com.example.ui.theme.GhickinTokens
import com.example.ui.theme.MicroTagMono
import com.example.ui.theme.rememberScreenLayoutMetrics
import com.example.ui.timer.ClockThemeThumbnailPreview

/**
 * 1.7.0 Branched Multi-Page Settings Architecture (Update.pdf p. 4):
 * - Top bar: Back arrow + Gear emblem + current page title ("Settings" or active category title).
 * - Directory Menu (activeSettingsRoute == null): 6 spacious category cards.
 * - Dedicated sub-pages with smooth slide transitions:
 *   1. Appearance (5 XML Themes incl. Nebula, Subject Accent Mood, Motion Intensity)
 *   2. Clock Theme (All 6 Clock Themes with zero-clipping responsive cards + Auto-Pair toggle)
 *   3. Layout Behaviour (16:9 Landscape Rail / 9:16 Portrait Floating Pill Dock & density)
 *   4. Study & Timer (Focus/Break steppers, Auto-Log, Subject Indicators)
 *   5. Planner & RAG (AI Planner toggle, Manual Edit Cap, Honest Simulated Notice & RAG Inspector)
 *   6. Data & App Info (Replay Once-Daily Check-In Gate, Reset Demo State, Build 1.7.0)
 */
@Composable
fun SettingsScreen(
    uiState: WorkspaceUiState,
    activeTheme: AppThemeId,
    activeMood: AccentMood,
    focusMode: FocusMode,
    ragHubState: SettingsRagHubState,
    settingsPrefs: AppSettingsPreferences,
    isWideLayout: Boolean,
    onSelectSection: (SettingsSectionTab) -> Unit,
    onNavigateRoute: (SettingsCategoryRoute?) -> Unit,
    onPopRoute: () -> Unit,
    onSelectTheme: (AppThemeId) -> Unit,
    onSelectClockTheme: (ClockThemeId) -> Unit,
    onToggleAutoPairClockWithTheme: (Boolean) -> Unit,
    onSelectMotionIntensity: (MotionIntensity) -> Unit,
    onSelectLayoutDensity: (LayoutDensityMode) -> Unit,
    onAdjustDefaultFocusMinutes: (Int) -> Unit,
    onAdjustDefaultBreakMinutes: (Int) -> Unit,
    onToggleAutoLogStudy: (Boolean) -> Unit,
    onSelectSubjectIndicatorStyle: (SubjectIndicatorStyle) -> Unit,
    onSelectAccentMood: (AccentMood) -> Unit,
    onToggleFocusMode: () -> Unit,
    onToggleAiPlanner: (Boolean) -> Unit,
    onAdjustManualEditCap: (Int) -> Unit,
    onSelectRagFile: (AppRagFileId) -> Unit,
    onUpdateRagUserNote: (String) -> Unit,
    onRunRagAiOptimization: (AppRagFileId) -> Unit,
    onReplayDailyGatePreview: () -> Unit,
    onRequestResetDemoState: () -> Unit,
    onConfirmResetDemoState: () -> Unit,
    onDismissResetDemoDialog: () -> Unit,
    onCloseSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeRoute = settingsPrefs.activeSettingsRoute
    val handleBack = {
        if (activeRoute != null) onPopRoute() else onCloseSettings()
    }
    BackHandler(onBack = handleBack)

    val tokens = GhickinTokens.colors
    val metrics = rememberScreenLayoutMetrics()
    val spatialSpring = settingsPrefs.motionIntensity.springSpec<IntOffset>()

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen_root"),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWideLayout) 920.dp else 640.dp),
        ) {
            // Persistent Top Header Bar (Update.pdf p. 4: Back + Gear + Title)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = metrics.horizontalPadding,
                        end = metrics.horizontalPadding,
                        top = metrics.verticalPadding,
                        bottom = 12.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = tokens.carbonSurface,
                    border = BorderStroke(1.dp, tokens.hairlineRest),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .minimumInteractiveComponentSize()
                        .tactileScale()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = tokens.inkPrimary),
                            role = Role.Button,
                            onClick = handleBack,
                        )
                        .testTag("settings_back_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (activeRoute != null) "Back to Settings" else "Close Settings",
                            tint = tokens.inkPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(tokens.themeAccent.copy(alpha = 0.14f))
                        .border(1.dp, tokens.themeAccent.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = activeRoute?.icon() ?: Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = tokens.themeAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeRoute?.title ?: "Settings",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = tokens.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = activeRoute?.subtitle ?: "Select a category to customize GHICKIN 1.7.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(color = tokens.hairlineSubtle, thickness = 1.dp)

            AnimatedContent(
                targetState = activeRoute,
                transitionSpec = {
                    val enteringSubPage = targetState != null && initialState == null
                    val dir = if (enteringSubPage) 1 else -1
                    (fadeIn(tween(200)) + slideInHorizontally(spatialSpring) { dir * (it / 8) }) togetherWith
                        (fadeOut(tween(150)) + slideOutHorizontally(spatialSpring) { -dir * (it / 10) })
                },
                label = "settingsBranchedRouteTransition",
                modifier = Modifier.weight(1f),
            ) { route ->
                when (route) {
                    null -> SettingsDirectoryPage(
                        uiState = uiState,
                        activeTheme = activeTheme,
                        settingsPrefs = settingsPrefs,
                        isWideLayout = isWideLayout,
                        horizontalPadding = metrics.horizontalPadding,
                        onNavigateRoute = { onNavigateRoute(it) },
                    )

                    SettingsCategoryRoute.APPEARANCE -> SettingsAppearanceSubPage(
                        activeTheme = activeTheme,
                        activeMood = activeMood,
                        settingsPrefs = settingsPrefs,
                        isWideLayout = isWideLayout,
                        horizontalPadding = metrics.horizontalPadding,
                        onSelectTheme = onSelectTheme,
                        onSelectAccentMood = onSelectAccentMood,
                        onSelectMotionIntensity = onSelectMotionIntensity,
                    )

                    SettingsCategoryRoute.CLOCK_THEME -> SettingsClockThemeSubPage(
                        activeTheme = activeTheme,
                        settingsPrefs = settingsPrefs,
                        isWideLayout = isWideLayout,
                        horizontalPadding = metrics.horizontalPadding,
                        onSelectClockTheme = onSelectClockTheme,
                        onToggleAutoPairClockWithTheme = onToggleAutoPairClockWithTheme,
                    )

                    SettingsCategoryRoute.LAYOUT_BEHAVIOUR -> SettingsLayoutSubPage(
                        settingsPrefs = settingsPrefs,
                        isWideLayout = isWideLayout,
                        horizontalPadding = metrics.horizontalPadding,
                        onSelectLayoutDensity = onSelectLayoutDensity,
                    )

                    SettingsCategoryRoute.STUDY_TIMER -> SettingsStudyTimerSubPage(
                        settingsPrefs = settingsPrefs,
                        horizontalPadding = metrics.horizontalPadding,
                        onAdjustDefaultFocusMinutes = onAdjustDefaultFocusMinutes,
                        onAdjustDefaultBreakMinutes = onAdjustDefaultBreakMinutes,
                        onToggleAutoLogStudy = onToggleAutoLogStudy,
                        onSelectSubjectIndicatorStyle = onSelectSubjectIndicatorStyle,
                    )

                    SettingsCategoryRoute.PLANNER_RAG -> SettingsPlannerRagSubPage(
                        uiState = uiState,
                        ragHubState = ragHubState,
                        settingsPrefs = settingsPrefs,
                        isWideLayout = isWideLayout,
                        horizontalPadding = metrics.horizontalPadding,
                        onToggleAiPlanner = onToggleAiPlanner,
                        onAdjustManualEditCap = onAdjustManualEditCap,
                        onSelectRagFile = onSelectRagFile,
                        onUpdateRagUserNote = onUpdateRagUserNote,
                        onRunRagAiOptimization = onRunRagAiOptimization,
                    )

                    SettingsCategoryRoute.DATA_APP_INFO -> SettingsDataAppInfoSubPage(
                        horizontalPadding = metrics.horizontalPadding,
                        onReplayDailyGatePreview = onReplayDailyGatePreview,
                        onRequestResetDemoState = onRequestResetDemoState,
                    )
                }
            }
        }
    }

    if (settingsPrefs.showResetDemoConfirmDialog) {
        ResetDemoConfirmDialog(
            onDismiss = onDismissResetDemoDialog,
            onConfirm = onConfirmResetDemoState,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// DIRECTORY MENU (6 Branched Categories)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsDirectoryPage(
    uiState: WorkspaceUiState,
    activeTheme: AppThemeId,
    settingsPrefs: AppSettingsPreferences,
    isWideLayout: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onNavigateRoute: (SettingsCategoryRoute) -> Unit,
) {
    val entries = SettingsCategoryRoute.entries
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_directory_list"),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (isWideLayout) {
            val rows = entries.chunked(2)
            items(count = rows.size, key = { idx -> "dir_row_$idx" }) { rowIdx ->
                val pair = rows[rowIdx]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { category ->
                        SettingsDirectoryCard(
                            category = category,
                            badgeText = categorySummaryBadge(category, uiState, activeTheme, settingsPrefs),
                            onClick = { onNavigateRoute(category) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            items(count = entries.size, key = { idx -> entries[idx].name }) { idx ->
                val category = entries[idx]
                SettingsDirectoryCard(
                    category = category,
                    badgeText = categorySummaryBadge(category, uiState, activeTheme, settingsPrefs),
                    onClick = { onNavigateRoute(category) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private fun categorySummaryBadge(
    category: SettingsCategoryRoute,
    uiState: WorkspaceUiState,
    activeTheme: AppThemeId,
    prefs: AppSettingsPreferences,
): String = when (category) {
    SettingsCategoryRoute.APPEARANCE -> activeTheme.label
    SettingsCategoryRoute.CLOCK_THEME -> prefs.clockTheme.label
    SettingsCategoryRoute.LAYOUT_BEHAVIOUR -> prefs.layoutDensity.label
    SettingsCategoryRoute.STUDY_TIMER -> "${prefs.defaultFocusMinutes}m / ${prefs.defaultBreakMinutes}m"
    SettingsCategoryRoute.PLANNER_RAG -> if (uiState.standalonePlannerState.isAiEnabled) "AI On · Sim" else "Manual · Sim"
    SettingsCategoryRoute.DATA_APP_INFO -> "v1.7.0"
}

private fun SettingsCategoryRoute.icon(): ImageVector = when (this) {
    SettingsCategoryRoute.APPEARANCE -> Icons.Rounded.Palette
    SettingsCategoryRoute.CLOCK_THEME -> Icons.Rounded.Schedule
    SettingsCategoryRoute.LAYOUT_BEHAVIOUR -> Icons.Rounded.Devices
    SettingsCategoryRoute.STUDY_TIMER -> Icons.Rounded.Timer
    SettingsCategoryRoute.PLANNER_RAG -> Icons.Rounded.AutoAwesome
    SettingsCategoryRoute.DATA_APP_INFO -> Icons.Rounded.Info
}

@Composable
private fun SettingsDirectoryCard(
    category: SettingsCategoryRoute,
    badgeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = tokens.carbonSurface,
        border = BorderStroke(1.dp, tokens.hairlineRest),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .minimumInteractiveComponentSize()
            .tactileScale()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = tokens.themeAccent),
                role = Role.Button,
                onClick = onClick,
            )
            .testTag("settings_dir_${category.name.lowercase()}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(tokens.themeAccent.copy(alpha = 0.14f))
                    .border(1.dp, tokens.themeAccent.copy(alpha = 0.28f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = category.icon(),
                    contentDescription = null,
                    tint = tokens.themeAccent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = tokens.inkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = tokens.obsidianSurface,
                        border = BorderStroke(1.dp, tokens.hairlineSubtle),
                    ) {
                        Text(
                            text = badgeText,
                            style = MicroTagMono,
                            color = tokens.themeAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
                Text(
                    text = category.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open ${category.title}",
                tint = tokens.inkMuted,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SUB-PAGE 1: APPEARANCE (5 XML Themes incl. Nebula + Accents + Motion)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsAppearanceSubPage(
    activeTheme: AppThemeId,
    activeMood: AccentMood,
    settingsPrefs: AppSettingsPreferences,
    isWideLayout: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onSelectTheme: (AppThemeId) -> Unit,
    onSelectAccentMood: (AccentMood) -> Unit,
    onSelectMotionIntensity: (MotionIntensity) -> Unit,
) {
    val tokens = GhickinTokens.colors
    val themeList = AppThemeId.entries

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_subpage_appearance"),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item(key = "workspace_themes_grid") {
            SettingsGroupContainer(sectionTitle = "5 MODULAR XML WORKSPACE THEMES") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (isWideLayout) {
                        val rows = themeList.chunked(2)
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { themeOption ->
                                    WorkspaceThemeChoiceCard(
                                        themeOption = themeOption,
                                        selected = themeOption == activeTheme,
                                        onClick = { onSelectTheme(themeOption) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        themeList.forEach { themeOption ->
                            WorkspaceThemeChoiceCard(
                                themeOption = themeOption,
                                selected = themeOption == activeTheme,
                                onClick = { onSelectTheme(themeOption) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        item(key = "accent_and_motion") {
            SettingsGroupContainer(sectionTitle = "SUBJECT ACCENT & MOTION") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Primary Subject Accent",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.inkPrimary,
                        )
                        Text(
                            text = "${activeMood.label} · Quiet mineral highlight",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.inkMuted,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentMood.entries.forEach { mood ->
                            val sel = mood == activeMood
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(mood.accent.copy(alpha = if (sel) 1f else 0.35f))
                                    .border(
                                        width = if (sel) 2.dp else 1.dp,
                                        color = if (sel) tokens.inkPrimary else tokens.hairlineRest,
                                        shape = CircleShape,
                                    )
                                    .clickable(role = Role.RadioButton) { onSelectAccentMood(mood) }
                                    .testTag("settings_mood_${mood.id}"),
                            )
                        }
                    }
                }

                SettingsDivider()

                SettingsSegmentedRow(
                    icon = Icons.Rounded.Speed,
                    title = "Motion & Spring Intensity",
                    subtitle = settingsPrefs.motionIntensity.subtitle,
                    options = MotionIntensity.entries.map { it.label },
                    selectedIndex = settingsPrefs.motionIntensity.ordinal,
                    onSelect = { idx -> onSelectMotionIntensity(MotionIntensity.entries[idx]) },
                    testTagPrefix = "settings_motion",
                )
            }
        }
    }
}

@Composable
private fun WorkspaceThemeChoiceCard(
    themeOption: AppThemeId,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    val bgPreview = colorResource(themeOption.bgRes)
    val cardPreview = colorResource(themeOption.surfaceCardRes)
    val accentPreview = colorResource(themeOption.accentRes)
    val pairedClock = ClockThemeId.defaultForAppTheme(themeOption)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) tokens.slateElevated else tokens.obsidianSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) tokens.themeAccent else tokens.hairlineRest,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .tactileScale()
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag("settings_theme_${themeOption.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(bgPreview)
                            .border(1.dp, tokens.hairlineRest, CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(cardPreview)
                            .border(1.dp, tokens.hairlineRest, CircleShape),
                    )
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(accentPreview),
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected theme",
                        tint = tokens.themeAccent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = themeOption.label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = tokens.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${themeOption.fontPairingLabel} · Pairs: ${pairedClock.label}",
                style = MicroTagMono,
                color = tokens.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SUB-PAGE 2: CLOCK THEME (All 6 Themes, Responsive Grid — Zero Clipping)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsClockThemeSubPage(
    activeTheme: AppThemeId,
    settingsPrefs: AppSettingsPreferences,
    isWideLayout: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onSelectClockTheme: (ClockThemeId) -> Unit,
    onToggleAutoPairClockWithTheme: (Boolean) -> Unit,
) {
    val tokens = GhickinTokens.colors
    val clockThemes = ClockThemeId.entries

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_subpage_clock_theme"),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "clock_auto_pair_group") {
            SettingsGroupContainer(sectionTitle = "THEME PAIRING & BEHAVIOR") {
                SettingsToggleRow(
                    icon = Icons.Rounded.Link,
                    title = "Auto-Pair Clock with Workspace Theme",
                    subtitle = "Automatically matches ${activeTheme.label} → ${ClockThemeId.defaultForAppTheme(activeTheme).label} when switching themes",
                    checked = settingsPrefs.autoPairClockWithTheme,
                    onCheckedChange = onToggleAutoPairClockWithTheme,
                    testTag = "settings_auto_pair_clock_switch",
                )
            }
        }

        item(key = "clock_themes_gallery") {
            SettingsGroupContainer(sectionTitle = "${clockThemes.size} STUDY TIMER CLOCK INSTRUMENTS") {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Applies live to both the Study Timer Studio and your Home Command Center clock card, with automatic 9:16 portrait and 16:9 landscape tuning.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.inkSecondary,
                    )

                    if (isWideLayout) {
                        val rows = clockThemes.chunked(2)
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEach { clockOpt ->
                                    ClockThemeGalleryCard(
                                        clockOpt = clockOpt,
                                        selected = clockOpt == settingsPrefs.clockTheme,
                                        onClick = { onSelectClockTheme(clockOpt) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        clockThemes.forEach { clockOpt ->
                            ClockThemeGalleryCard(
                                clockOpt = clockOpt,
                                selected = clockOpt == settingsPrefs.clockTheme,
                                onClick = { onSelectClockTheme(clockOpt) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockThemeGalleryCard(
    clockOpt: ClockThemeId,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = GhickinTokens.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) tokens.slateElevated else tokens.obsidianSurface,
        border = BorderStroke(
            width = if (selected) 1.75.dp else 1.dp,
            color = if (selected) clockOpt.palette.accentColor else tokens.hairlineRest,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .tactileScale()
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag("settings_clock_theme_${clockOpt.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ClockThemeThumbnailPreview(clockTheme = clockOpt)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = clockOpt.label,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tokens.inkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = clockOpt.palette.accentColor.copy(alpha = 0.14f),
                        ) {
                            Text(
                                text = clockOpt.pairedThemeLabel,
                                style = MicroTagMono,
                                color = clockOpt.palette.accentColor,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = clockOpt.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.inkSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (selected) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected clock theme",
                        tint = clockOpt.palette.accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SUB-PAGE 3: LAYOUT BEHAVIOUR
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsLayoutSubPage(
    settingsPrefs: AppSettingsPreferences,
    isWideLayout: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onSelectLayoutDensity: (LayoutDensityMode) -> Unit,
) {
    val tokens = GhickinTokens.colors
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_subpage_layout"),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "layout_posture") {
            SettingsGroupContainer(sectionTitle = "DUAL 16:9 & 9:16 ADAPTIVE LAYOUT") {
                SettingsSegmentedRow(
                    icon = Icons.Rounded.Devices,
                    title = "Layout Density & Spacing",
                    subtitle = if (isWideLayout) "Active Posture: 16:9 Landscape Navigation Rail" else "Active Posture: 9:16 Portrait Floating Pill Dock",
                    options = LayoutDensityMode.entries.map { it.label },
                    selectedIndex = settingsPrefs.layoutDensity.ordinal,
                    onSelect = { idx -> onSelectLayoutDensity(LayoutDensityMode.entries[idx]) },
                    testTagPrefix = "settings_layout_density",
                )
                SettingsDivider()
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Focus-First Navigation Auto-Hide",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = tokens.inkPrimary,
                    )
                    Text(
                        text = "The 9:16 floating pill dock and 16:9 side rail automatically collapse during the Once-Daily Opening Gate, Study Timer, Settings, and active Exam Arena sessions for zero distraction.",
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.inkSecondary,
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SUB-PAGE 4: STUDY & TIMER
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsStudyTimerSubPage(
    settingsPrefs: AppSettingsPreferences,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onAdjustDefaultFocusMinutes: (Int) -> Unit,
    onAdjustDefaultBreakMinutes: (Int) -> Unit,
    onToggleAutoLogStudy: (Boolean) -> Unit,
    onSelectSubjectIndicatorStyle: (SubjectIndicatorStyle) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_subpage_study_timer"),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "study_timer_group") {
            SettingsGroupContainer(sectionTitle = "STUDY & TIMER DEFAULTS") {
                SettingsStepperRow(
                    icon = Icons.Rounded.Timer,
                    title = "Default Pomodoro Focus",
                    subtitle = "Starting duration on Home MINICOMP U2 watch & Timer",
                    valueLabel = "${settingsPrefs.defaultFocusMinutes} min",
                    onDecrement = { onAdjustDefaultFocusMinutes(-5) },
                    onIncrement = { onAdjustDefaultFocusMinutes(5) },
                    testTagPrefix = "settings_default_focus",
                )

                SettingsDivider()

                SettingsStepperRow(
                    icon = Icons.Rounded.History,
                    title = "Default Break Length",
                    subtitle = "Recovery window between deep focus blocks",
                    valueLabel = "${settingsPrefs.defaultBreakMinutes} min",
                    onDecrement = { onAdjustDefaultBreakMinutes(-5) },
                    onIncrement = { onAdjustDefaultBreakMinutes(5) },
                    testTagPrefix = "settings_default_break",
                )

                SettingsDivider()

                SettingsToggleRow(
                    icon = Icons.Rounded.CheckCircle,
                    title = "Auto-Log to Today's Study Time",
                    subtitle = "Automatically record completed sessions, Revision & Flashcards",
                    checked = settingsPrefs.autoLogStudySessions,
                    onCheckedChange = onToggleAutoLogStudy,
                    testTag = "settings_auto_log_switch",
                )

                SettingsDivider()

                SettingsSegmentedRow(
                    icon = Icons.Rounded.Style,
                    title = "Subject Indicator Style",
                    subtitle = settingsPrefs.subjectIndicatorStyle.subtitle,
                    options = SubjectIndicatorStyle.entries.map { it.label },
                    selectedIndex = settingsPrefs.subjectIndicatorStyle.ordinal,
                    onSelect = { idx -> onSelectSubjectIndicatorStyle(SubjectIndicatorStyle.entries[idx]) },
                    testTagPrefix = "settings_subject_style",
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SUB-PAGE 5: PLANNER & RAG
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsPlannerRagSubPage(
    uiState: WorkspaceUiState,
    ragHubState: SettingsRagHubState,
    settingsPrefs: AppSettingsPreferences,
    isWideLayout: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onToggleAiPlanner: (Boolean) -> Unit,
    onAdjustManualEditCap: (Int) -> Unit,
    onSelectRagFile: (AppRagFileId) -> Unit,
    onUpdateRagUserNote: (String) -> Unit,
    onRunRagAiOptimization: (AppRagFileId) -> Unit,
) {
    val tokens = GhickinTokens.colors
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_subpage_planner_rag"),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "planner_governance") {
            SettingsGroupContainer(sectionTitle = "DAILY PLANNER GOVERNANCE") {
                SettingsToggleRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "AI-Governed Daily Planner",
                    subtitle = "AI generates the node timeline; changes go through Appeal or AI Edit proposals",
                    checked = uiState.standalonePlannerState.isAiEnabled,
                    onCheckedChange = onToggleAiPlanner,
                    testTag = "settings_ai_planner_switch",
                )

                SettingsDivider()

                SettingsStepperRow(
                    icon = Icons.Rounded.EditNote,
                    title = "Manual Task Edit Cap",
                    subtitle = "Edits allowed before AI Intervention automatically re-balances tasks",
                    valueLabel = "${settingsPrefs.manualTaskEditCap} edits",
                    onDecrement = { onAdjustManualEditCap(-1) },
                    onIncrement = { onAdjustManualEditCap(1) },
                    testTagPrefix = "settings_edit_cap",
                )

                SettingsDivider()

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = tokens.obsidianSurface,
                    border = BorderStroke(1.dp, AccentMood.AMBER.accent.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = null,
                            tint = AccentMood.AMBER.accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Simulated Preview Data Active",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = tokens.inkPrimary,
                            )
                            Text(
                                text = "RAG(1), RAG(2), and screen-time patterns currently use simulated mock data. Real Android Digital Wellbeing (UsageStatsManager) and live RAG persistence will connect in the upcoming phase.",
                                style = MaterialTheme.typography.bodySmall,
                                color = tokens.inkSecondary,
                            )
                        }
                    }
                }
            }
        }

        item(key = "rag_files_hub") {
            SettingsGroupContainer(sectionTitle = "SIMULATED APP RAG FILES INSPECTOR") {
                Box(modifier = Modifier.padding(12.dp)) {
                    SettingsRagHubSection(
                        uiState = uiState,
                        ragHubState = ragHubState,
                        isWideLayout = isWideLayout,
                        onSelectRagFile = onSelectRagFile,
                        onUpdateUserNote = onUpdateRagUserNote,
                        onRunAiOptimization = onRunRagAiOptimization,
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SUB-PAGE 6: DATA & APP INFO
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsDataAppInfoSubPage(
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onReplayDailyGatePreview: () -> Unit,
    onRequestResetDemoState: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_subpage_data_info"),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "daily_gate_replay") {
            SettingsGroupContainer(sectionTitle = "DAILY CHECK-IN GATE & DEMO CONTROLS") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onReplayDailyGatePreview)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("settings_replay_daily_gate_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircleOutline,
                        contentDescription = null,
                        tint = tokens.themeAccent,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Replay Daily Check-In Gate",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.inkPrimary,
                        )
                        Text(
                            text = "Re-open today's strict Revision + Flashcards gate & Improvements Summary",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.inkMuted,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = tokens.themeAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, tokens.themeAccent.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "Replay",
                            style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                            color = tokens.themeAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                SettingsDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onRequestResetDemoState)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("settings_reset_demo_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = AccentMood.AMBER.accent,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reset Mock Demo State",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.inkPrimary,
                        )
                        Text(
                            text = "Restore default schedule, 3/3 manual edits, timer logs & demo batches",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.inkMuted,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AccentMood.AMBER.accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AccentMood.AMBER.accent.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "Reset",
                            style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
                            color = AccentMood.AMBER.accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        item(key = "app_build_info") {
            SettingsGroupContainer(sectionTitle = "BUILD INFORMATION") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = tokens.inkSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GHICKIN Workspace · Update 1.7.0",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = tokens.inkPrimary,
                        )
                        Text(
                            text = "5 Modular XML Themes (incl. Nebula) · 6 Live Clock Themes · MINICOMP U2 Home Watch · Once-Daily Gate · 9:16 Floating Pill Dock · GPU-Cached Anti-Lag Engine",
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.inkMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResetDemoConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val tokens = GhickinTokens.colors
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = tokens.carbonSurface,
            border = BorderStroke(1.dp, tokens.hairlineRest),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .testTag("settings_reset_confirm_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Reset Demo State?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = tokens.inkPrimary,
                )
                Text(
                    text = "This resets the simulated planner, restores 3/3 task manual edits, resets active study timers, and keeps your selected Workspace and Clock themes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.inkSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = tokens.obsidianSurface,
                        border = BorderStroke(1.dp, tokens.hairlineRest),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onDismiss),
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.inkSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = tokens.primaryCta,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onConfirm)
                            .testTag("settings_confirm_reset_button"),
                    ) {
                        Text(
                            text = "Reset Now",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = tokens.onPrimaryCta,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SHARED SETTINGS BUILDING BLOCKS
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SettingsGroupContainer(
    sectionTitle: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = GhickinTokens.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = sectionTitle,
            style = MicroTagMono.copy(fontWeight = FontWeight.Bold),
            color = tokens.inkMuted,
            modifier = Modifier.padding(start = 4.dp),
        )
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = tokens.carbonSurface,
            border = BorderStroke(1.dp, tokens.hairlineRest),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = GhickinTokens.colors.hairlineSubtle,
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 14.dp),
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val tokens = GhickinTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tokens.themeAccent, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.inkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.inkMuted,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = tokens.onPrimaryCta,
                checkedTrackColor = tokens.primaryCta,
                uncheckedThumbColor = tokens.inkSecondary,
                uncheckedTrackColor = tokens.obsidianSurface,
                uncheckedBorderColor = tokens.hairlineRest,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsStepperRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    valueLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    testTagPrefix: String,
) {
    val tokens = GhickinTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tokens.themeAccent, modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = tokens.inkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.inkMuted,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = tokens.obsidianSurface,
                border = BorderStroke(1.dp, tokens.hairlineRest),
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(role = Role.Button, onClick = onDecrement)
                    .testTag("${testTagPrefix}_dec"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Decrease $title",
                        tint = tokens.inkPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                ),
                color = tokens.inkPrimary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            Surface(
                shape = RoundedCornerShape(9.dp),
                color = tokens.obsidianSurface,
                border = BorderStroke(1.dp, tokens.hairlineRest),
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .clickable(role = Role.Button, onClick = onIncrement)
                    .testTag("${testTagPrefix}_inc"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Increase $title",
                        tint = tokens.inkPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSegmentedRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    testTagPrefix: String,
) {
    val tokens = GhickinTokens.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tokens.themeAccent, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = tokens.inkPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tokens.inkMuted,
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = tokens.obsidianSurface,
            border = BorderStroke(1.dp, tokens.hairlineSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                options.forEachIndexed { idx, label ->
                    val sel = idx == selectedIndex
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (sel) tokens.primaryCta else androidx.compose.ui.graphics.Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable(role = Role.RadioButton) { onSelect(idx) }
                            .testTag("${testTagPrefix}_$idx"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (sel) tokens.onPrimaryCta else tokens.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
