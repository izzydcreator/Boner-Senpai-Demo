package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.RoastBanner
import com.example.ui.screens.BadgesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExtensionBridgeScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ManualEntrySheet
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OverlapPromptDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeDim
import com.example.ui.theme.DarkInk
import com.example.ui.theme.HotCoral
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBg

@Composable
fun BonerSenpaiApp(
    onExitApp: () -> Unit,
    vm: MainViewModel = viewModel(),
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusSnackbar) {
        val message = state.statusSnackbar ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        vm.dismissSnackbar()
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidBg),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = AcidLime)
        }
        return
    }

    if (!state.profile.onboarded || !state.profile.ageConfirmed18Plus || state.under18Blocked) {
        OnboardingScreen(
            under18Blocked = state.under18Blocked,
            onUnder18 = vm::markUnder18,
            onExitApp = onExitApp,
            onComplete = vm::completeOnboarding,
        )
        return
    }

    // Return to Home tab on system back when on a secondary tab
    if (state.selectedTab != AppTab.HOME) {
        BackHandler {
            vm.selectTab(AppTab.HOME)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF131024), VoidBg, Color(0xFF0A0910)),
                ),
            ),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = SurfaceElevated,
                        contentColor = TextPrimary,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            floatingActionButton = {
                if (state.selectedTab == AppTab.HOME || state.selectedTab == AppTab.HISTORY) {
                    ExtendedFloatingActionButton(
                        onClick = vm::openManualSheet,
                        containerColor = HotCoral,
                        contentColor = DarkInk,
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text("Log Offline") },
                        modifier = Modifier.testTag("fab_log_manual"),
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SurfaceDark.copy(alpha = 0.96f),
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AcidLime,
                                    selectedTextColor = AcidLime,
                                    indicatorColor = AcidLimeDim,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SurfaceDark,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AcidLime,
                                    selectedTextColor = AcidLime,
                                    indicatorColor = AcidLimeDim,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted,
                                ),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp),
                    ) {
                        AnimatedVisibility(
                            visible = state.roastBannerText != null,
                            enter = slideInVertically { -it } + fadeIn(),
                            exit = slideOutVertically { -it } + fadeOut(),
                        ) {
                            state.roastBannerText?.let { roast ->
                                Box(modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                                    RoastBanner(
                                        text = roast,
                                        onDismiss = vm::dismissRoastBanner,
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (state.selectedTab) {
                                AppTab.HOME -> DashboardScreen(
                                    profile = state.profile,
                                    metrics = state.metrics,
                                    activeQuote = state.activeQuote,
                                    onRotateQuote = vm::rotateQuote,
                                    onToggleQuotePreview = vm::toggleQuotePreview,
                                    onOpenManualLog = vm::openManualSheet,
                                    onOpenExtensionBridge = { vm.selectTab(AppTab.BRIDGE) },
                                    onOpenBadges = { vm.selectTab(AppTab.BADGES) },
                                )

                                AppTab.HISTORY -> HistoryScreen(
                                    sessions = state.sessions,
                                    activeFilter = state.historyFilter,
                                    onFilterChange = vm::setHistoryFilter,
                                    onDeleteSession = vm::deleteSession,
                                    onOpenManualLog = vm::openManualSheet,
                                )

                                AppTab.BADGES -> BadgesScreen(
                                    metrics = state.metrics,
                                )

                                AppTab.BRIDGE -> ExtensionBridgeScreen(
                                    profile = state.profile,
                                    domains = state.domains,
                                    extensionSessionCount = state.metrics.extensionSessions,
                                    onImportJson = vm::importExtensionJson,
                                )

                                AppTab.SETTINGS -> SettingsScreen(
                                    profile = state.profile,
                                    domains = state.domains,
                                    onSaveProfile = vm::updateProfile,
                                    onAddDomain = vm::addDomain,
                                    onRemoveDomain = vm::removeDomain,
                                    onResetDefaultDomains = vm::resetDefaultDomains,
                                    onLoadDemoData = vm::loadDemoData,
                                    onClearDemoData = vm::clearDemoData,
                                    onResetAllData = vm::resetAllData,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showManualSheet) {
        ManualEntrySheet(
            profile = state.profile,
            onDismiss = vm::closeManualSheet,
            onSubmit = vm::submitManualSession,
        )
    }

    state.pendingOverlap?.let { overlap ->
        OverlapPromptDialog(
            overlap = overlap,
            onMerge = vm::resolveOverlapMerge,
            onKeepSeparate = vm::resolveOverlapKeepSeparate,
            onCancel = vm::cancelOverlap,
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
    AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    AppTab.HISTORY -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    AppTab.BADGES -> if (selected) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
    AppTab.BRIDGE -> if (selected) Icons.Rounded.Extension else Icons.Outlined.Extension
    AppTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
}
