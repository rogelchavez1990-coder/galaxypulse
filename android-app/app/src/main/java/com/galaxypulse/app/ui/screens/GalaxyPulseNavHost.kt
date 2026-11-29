package com.galaxypulse.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galaxypulse.app.ui.components.AnimatedMeshBackground
import com.galaxypulse.app.ui.components.bouncyClickable
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.CosmicCardElevated
import com.galaxypulse.app.ui.theme.ElectricViolet
import com.galaxypulse.app.ui.theme.NeonCyan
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
    val community by viewModel.communityReport.collectAsState()

    val tabs = remember {
        listOf(
            NavTab("OTA", Icons.Rounded.RocketLaunch),
            NavTab("Shizuku", Icons.Rounded.BatteryChargingFull),
            NavTab("Catálogo", Icons.Rounded.Devices),
            NavTab("Foros", Icons.Rounded.Forum)
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedMeshBackground()

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    scaleIn(initialScale = 0.96f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)))
                    .togetherWith(fadeOut())
            },
            label = "tab_content"
        ) { tab ->
            when (tab) {
                0 -> DashboardScreen(
                    model = model,
                    csc = csc,
                    firmware = firmware,
                    isChecking = isChecking,
                    battery = battery,
                    community = community,
                    onRefresh = { viewModel.checkUpdatesAndCommunity() },
                    onTestNotification = { viewModel.triggerTestNotification() },
                    onOpenShizukuTab = { selectedTab = 1 }
                )
                1 -> BatterySystemScreen(
                    battery = battery,
                    system = system,
                    shizuku = shizuku,
                    onRequestShizuku = { viewModel.requestShizukuPermission() },
                    onScanShizuku = { viewModel.runDeepShizukuScan() }
                )
                2 -> CatalogScreen(
                    selectedModel = model,
                    onSelectModel = { chosen ->
                        viewModel.selectModel(chosen)
                        selectedTab = 0
                    }
                )
                else -> CommunityScreen(
                    model = model,
                    report = community
                )
            }
        }

        // Barra flotante inferior con física de rebote y colores vibrantes
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CosmicCardElevated.copy(alpha = 0.94f))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { idx, tab ->
                val active = idx == selectedTab
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (active) Brush.horizontalGradient(listOf(ElectricViolet, CoralPulse))
                            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .bouncyClickable { selectedTab = idx }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (active) Color.White else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    if (active) {
                        Text(
                            text = tab.label,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
