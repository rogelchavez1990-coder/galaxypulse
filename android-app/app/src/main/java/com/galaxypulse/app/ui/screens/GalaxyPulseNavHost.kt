package com.galaxypulse.app.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.app.ui.components.StaticGalaxyBackground
import com.galaxypulse.app.ui.theme.CosmicCardElevated
import com.galaxypulse.app.ui.theme.CosmicSurface
import com.galaxypulse.app.ui.theme.DividerGlow
import com.galaxypulse.app.ui.theme.SamsungBlue
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary
import com.galaxypulse.app.viewmodel.GalaxyPulseViewModel

private data class NavTab(val label: String, val icon: ImageVector)

@Composable
fun GalaxyPulseRoot(viewModel: GalaxyPulseViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val model by viewModel.selectedModel.collectAsState()
    val csc by viewModel.selectedCsc.collectAsState()
    val firmware by viewModel.firmwareInfo.collectAsState()
    val isChecking by viewModel.isCheckingUpdate.collectAsState()
    val battery by viewModel.batteryTelemetry.collectAsState()
    val system by viewModel.systemInfo.collectAsState()
    val shizuku by viewModel.shizukuHiddenInfo.collectAsState()
    val shizukuPackages by viewModel.shizukuPackages.collectAsState()
    val shizukuLogs by viewModel.shizukuActionLogs.collectAsState()
    val isLoadingPackages by viewModel.isLoadingPackages.collectAsState()
    val community by viewModel.communityReport.collectAsState()

    val tabs = remember {
        listOf(
            NavTab("OTA", Icons.Rounded.SystemUpdate),
            NavTab("Shizuku", Icons.Rounded.BatteryChargingFull),
            NavTab("Catálogo", Icons.Rounded.Devices),
            NavTab("Foros", Icons.Rounded.Forum)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        StaticGalaxyBackground()

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Box {
                    HorizontalDivider(color = DividerGlow, thickness = 1.dp)
                    NavigationBar(
                        containerColor = CosmicSurface,
                        contentColor = TextPrimary,
                        tonalElevation = 0.dp
                    ) {
                        tabs.forEachIndexed { idx, tab ->
                            val selected = idx == selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextPrimary,
                                    selectedTextColor = SamsungBlue,
                                    indicatorColor = SamsungBlue.copy(alpha = 0.22f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> DashboardScreen(
                        model = model,
                        detectedModel = viewModel.detectedPhysicalModel,
                        csc = csc,
                        firmware = firmware,
                        isChecking = isChecking,
                        battery = battery,
                        shizuku = shizuku,
                        community = community,
                        onRefresh = { viewModel.checkUpdatesAndCommunity() },
                        onSelectCsc = { viewModel.selectCsc(it) },
                        onResetDetectedDevice = { viewModel.resetToDetectedDevice() },
                        onTestNotification = { viewModel.triggerTestNotification() },
                        onOpenShizukuTab = { selectedTab = 1 },
                        onOpenCatalogTab = { selectedTab = 2 },
                        onOpenCommunityTab = { selectedTab = 3 }
                    )
                    1 -> BatterySystemScreen(
                        battery = battery,
                        system = system,
                        shizuku = shizuku,
                        packages = shizukuPackages,
                        actionLogs = shizukuLogs,
                        isLoadingPackages = isLoadingPackages,
                        onRequestShizuku = { viewModel.requestShizukuPermission() },
                        onOpenShizukuApp = { viewModel.openShizukuApp() },
                        onScanShizuku = { viewModel.runDeepShizukuScan() },
                        onSyncModelToDashboard = {
                            viewModel.resetToDetectedDevice()
                            selectedTab = 0
                        },
                        onSetAnimScale = { viewModel.setSystemAnimationScales(it) },
                        onSetRefreshPreset = { viewModel.setRefreshRatePreset(it) },
                        onTrimCaches = { viewModel.trimAppCaches() },
                        onTriggerDexopt = { viewModel.triggerArtDexopt() },
                        onToggleDoze = { viewModel.toggleDeepDoze(it) },
                        onLoadPackages = { viewModel.loadPackages(it) },
                        onManagePackage = { pkg, act, filter -> viewModel.managePackage(pkg, act, filter) },
                        onRunCustomCommand = { viewModel.runCustomShellCommand(it) },
                        onBuildShareReport = { viewModel.buildShareableShizukuReport() }
                    )
                    2 -> CatalogScreen(
                        selectedModel = model,
                        detectedModel = viewModel.detectedPhysicalModel,
                        onSelectModel = { chosen ->
                            viewModel.selectModel(chosen)
                            selectedTab = 0
                        },
                        onSelectDetected = {
                            viewModel.resetToDetectedDevice()
                            selectedTab = 0
                        }
                    )
                    else -> CommunityScreen(
                        model = model,
                        report = community
                    )
                }
            }
        }
    }
}
