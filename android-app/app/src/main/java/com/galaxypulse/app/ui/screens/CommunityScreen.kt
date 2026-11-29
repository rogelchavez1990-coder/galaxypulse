package com.galaxypulse.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.galaxypulse.app.data.model.CommunityImpactReport
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.ui.components.AnimatedScoreRing
import com.galaxypulse.app.ui.components.StaggeredSpringEntrance
import com.galaxypulse.app.ui.components.bouncyClickable
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.CosmicCard
import com.galaxypulse.app.ui.theme.ElectricViolet
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.SolarAmber
import com.galaxypulse.app.ui.theme.TextPrimary
import com.galaxypulse.app.ui.theme.TextSecondary

@Composable
fun CommunityScreen(
    model: GalaxyModel,
    report: CommunityImpactReport?
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 52.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            StaggeredSpringEntrance(index = 0) {
                Text("Redes Sociales y Foros", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(
                    "Impacto real en ${model.marketingName} (${report?.firmwareBuild ?: "Última OTA"})",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan
                )
            }
        }

        if (report != null) {
            item {
                StaggeredSpringEntrance(index = 1) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(CosmicCard)
                            .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AnimatedScoreRing(report.batteryScore, "Batería", EmeraldNeon)
                            AnimatedScoreRing(report.performanceScore, "Fluidez", NeonCyan)
                            AnimatedScoreRing(report.thermalsScore, "Térmica", SolarAmber)
                            AnimatedScoreRing(report.cameraScore, "Cámara", CoralPulse)
                        }
                        Text(report.verdict, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)

                        Text("Lo mejor reportado", style = MaterialTheme.typography.labelMedium, color = EmeraldNeon)
                        report.keyPros.forEach { pro ->
                            Text("• $pro", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }

                        Text("Puntos a vigilar", style = MaterialTheme.typography.labelMedium, color = SolarAmber)
                        report.keyIssues.forEach { issue ->
                            Text("• $issue", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            }

            itemsIndexed(report.posts) { idx, post ->
                val badgeColor = when (post.sentiment) {
                    "Positivo" -> EmeraldNeon
                    "Alerta" -> CoralPulse
                    else -> SolarAmber
                }
                StaggeredSpringEntrance(index = idx + 2) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(CosmicCard)
                            .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                            .bouncyClickable {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(post.url)))
                            }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${post.source} • ${post.author}", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(badgeColor.copy(alpha = 0.20f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(post.sentiment, style = MaterialTheme.typography.labelMedium, color = badgeColor)
                            }
                        }
                        Text(post.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(post.summary, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("▲ ${post.upvotes} votos", style = MaterialTheme.typography.labelMedium, color = ElectricViolet)
                            Text("${post.timestampLabel} • Abrir hilo →", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
