package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Workspaces
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Workspaces
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.SbBuildersViewModel
import com.example.ui.screens.PortalScreen
import com.example.ui.screens.PwaKitScreen
import com.example.ui.screens.ShowcaseScreen
import com.example.ui.theme.CopperAccent
import com.example.ui.theme.SbBuildersTheme
import com.example.ui.theme.SlateNavy
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(SlateNavy.toArgb())
        )
        setContent {
            SbBuildersTheme {
                SbBuildersApp()
            }
        }
    }
}

private data class NavDestinationItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavDestinationItem(
        tab = AppTab.Portal,
        labelRes = R.string.tab_portal,
        selectedIcon = Icons.Rounded.Workspaces,
        unselectedIcon = Icons.Outlined.Workspaces,
        testTag = "nav_portal"
    ),
    NavDestinationItem(
        tab = AppTab.Showcase,
        labelRes = R.string.tab_showcase,
        selectedIcon = Icons.Rounded.Apartment,
        unselectedIcon = Icons.Outlined.Apartment,
        testTag = "nav_showcase"
    ),
    NavDestinationItem(
        tab = AppTab.PwaKit,
        labelRes = R.string.tab_pwa_kit,
        selectedIcon = Icons.Rounded.Code,
        unselectedIcon = Icons.Outlined.Code,
        testTag = "nav_pwa_kit"
    )
)

@Composable
fun SbBuildersApp(viewModel: SbBuildersViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SlateNavy,
                                    selectedTextColor = SlateNavy,
                                    indicatorColor = CopperAccent.copy(alpha = 0.18f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SlateNavy,
                                    selectedTextColor = SlateNavy,
                                    indicatorColor = CopperAccent.copy(alpha = 0.18f)
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    // Keep PortalScreen mounted so WebView state and login session stay alive across tabs.
                    PortalScreen(
                        uiState = uiState,
                        isActiveTab = uiState.selectedTab == AppTab.Portal,
                        onProgressChanged = viewModel::onWebProgressChanged,
                        onPageStarted = viewModel::onPageStarted,
                        onPageFinished = viewModel::onPageFinished,
                        onMainFrameError = viewModel::onMainFrameError,
                        onCanGoBackChanged = viewModel::updateCanGoBack,
                        onReload = viewModel::reloadCurrentPage,
                        onReturnToLivePortal = viewModel::openLivePortalAndReload,
                        onOpenOfflineShell = { viewModel.previewLocalPwaShell(offlineOnly = true) },
                        onOpenPwaKit = { viewModel.selectTab(AppTab.PwaKit) },
                        modifier = Modifier.zIndex(if (uiState.selectedTab == AppTab.Portal) 1f else 0f)
                    )

                    if (uiState.selectedTab == AppTab.Showcase) {
                        ShowcaseScreen(
                            uiState = uiState,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectProject = viewModel::selectProject,
                            onOpenTeamPortal = viewModel::openLivePortalAndReload,
                            onNavigateBackToPortal = { viewModel.selectTab(AppTab.Portal) },
                            modifier = Modifier.zIndex(2f)
                        )
                    }

                    if (uiState.selectedTab == AppTab.PwaKit) {
                        PwaKitScreen(
                            uiState = uiState,
                            onSelectFileTab = viewModel::selectPwaFileTab,
                            onPreviewBundledPwa = { viewModel.previewLocalPwaShell(offlineOnly = false) },
                            onShowMessage = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            },
                            onNavigateBackToPortal = { viewModel.selectTab(AppTab.Portal) },
                            modifier = Modifier.zIndex(2f)
                        )
                    }
                }
            }
        }
    }
}
