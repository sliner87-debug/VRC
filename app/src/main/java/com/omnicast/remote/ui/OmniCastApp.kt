package com.omnicast.remote.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.omnicast.remote.ui.components.rememberVoiceCommandController
import com.omnicast.remote.ui.screens.DevicesScreen
import com.omnicast.remote.ui.screens.GridRemoteScreen
import com.omnicast.remote.ui.screens.MacrosScreen
import com.omnicast.remote.ui.screens.OnnCodesScreen
import com.omnicast.remote.ui.screens.RemoteScreen
import com.omnicast.remote.ui.theme.AmberStandby
import com.omnicast.remote.ui.theme.EmeraldLive
import com.omnicast.remote.ui.theme.SignalOrange
import com.omnicast.remote.viewmodel.OmniCastUiState
import com.omnicast.remote.viewmodel.OmniCastViewModel
import kotlinx.serialization.Serializable

@Serializable
data object RouteRemote

@Serializable
data object RouteGridRemote

@Serializable
data object RouteOnnCodes

@Serializable
data object RouteDevices

@Serializable
data object RouteMacros

private data class NavTab(
    val label: String,
    val icon: ImageVector,
    val route: Any,
    val testTag: String
)

private val NAV_TABS = listOf(
    NavTab("Remote", Icons.Default.GridView, RouteRemote, "nav_tab_remote"),
    NavTab("Grid", Icons.Default.Apps, RouteGridRemote, "nav_tab_grid_remote"),
    NavTab("Onn Codes", Icons.Default.Book, RouteOnnCodes, "nav_tab_onn_codes"),
    NavTab("Wi-Fi TVs", Icons.Default.Tv, RouteDevices, "nav_tab_devices"),
    NavTab("Macros", Icons.Default.Bolt, RouteMacros, "nav_tab_macros")
)

@Composable
fun OmniCastApp(
    uiState: OmniCastUiState,
    viewModel: OmniCastViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    fun navigateTo(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                OmniCastTopBar(
                    uiState = uiState,
                    onVoiceCommand = viewModel::runVoiceCommand,
                    onVoiceError = viewModel::setVoiceError,
                    onScanWifi = {
                        viewModel.scanLocalWifi()
                        navigateTo(RouteDevices)
                    },
                    onSelectDevices = { navigateTo(RouteDevices) },
                    onToggleTheme = viewModel::toggleTheme
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        NAV_TABS.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SignalOrange,
                                    selectedTextColor = SignalOrange,
                                    indicatorColor = SignalOrange.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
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
                        Spacer(Modifier.weight(0.1f))
                        NAV_TABS.forEach { tab ->
                            val selected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = SignalOrange,
                                    selectedTextColor = SignalOrange,
                                    indicatorColor = SignalOrange.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = RouteRemote,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable<RouteRemote> {
                        RemoteScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onNavigateToOnnCodes = { navigateTo(RouteOnnCodes) },
                            onNavigateToDevices = { navigateTo(RouteDevices) }
                        )
                    }
                    composable<RouteGridRemote> {
                        GridRemoteScreen(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                    composable<RouteOnnCodes> {
                        OnnCodesScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onNavigateToRemote = { navigateTo(RouteRemote) }
                        )
                    }
                    composable<RouteDevices> {
                        DevicesScreen(
                            uiState = uiState,
                            viewModel = viewModel,
                            onNavigateToRemote = { navigateTo(RouteRemote) }
                        )
                    }
                    composable<RouteMacros> {
                        MacrosScreen(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OmniCastTopBar(
    uiState: OmniCastUiState,
    onVoiceCommand: (String) -> Unit,
    onVoiceError: (String?) -> Unit,
    onScanWifi: () -> Unit,
    onSelectDevices: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val active = uiState.activeDevice
    val tvPowered = active.state.power
    val voiceController = rememberVoiceCommandController(
        onTranscriptResult = onVoiceCommand,
        onVoiceError = onVoiceError
    )

    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SignalOrange,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SettingsRemote,
                                contentDescription = "OmniCast Remote",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OmniCast Remote",
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.clickable(onClick = onSelectDevices)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (tvPowered) EmeraldLive else AmberStandby)
                            )
                            Text(
                                text = "${active.name} · ${uiState.activeCodeBank.fourDigitCodes.first()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = voiceController.requestPermissionAndListen,
                        modifier = Modifier.size(48.dp).testTag("topbar_voice_btn")
                    ) {
                        Icon(
                            imageVector = if (voiceController.hasMicPermission) Icons.Default.Mic else Icons.Default.MicOff,
                            contentDescription = if (voiceController.hasMicPermission) "Trigger voice TV command" else "Request mic permission for voice commands",
                            tint = if (voiceController.hasMicPermission) SignalOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.size(44.dp).testTag("topbar_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (uiState.isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle theme",
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("topbar_scan_btn")
                            .clickable(enabled = !uiState.isScanning, onClick = onScanWifi),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Scan Wi-Fi TVs",
                                tint = SignalOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (uiState.isScanning) "Scanning" else "Scan",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }
    }
}
