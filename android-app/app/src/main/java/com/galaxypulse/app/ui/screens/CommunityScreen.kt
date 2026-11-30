package com.galaxypulse.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.galaxypulse.app.data.model.CommunityImpactReport
import com.galaxypulse.app.data.model.GalaxyModel
import com.galaxypulse.app.ui.components.ScoreRing
import com.galaxypulse.app.ui.theme.CoralPulse
import com.galaxypulse.app.ui.theme.CosmicCard
import com.galaxypulse.app.ui.theme.DividerGlow
import com.galaxypulse.app.ui.theme.EmeraldNeon
import com.galaxypulse.app.ui.theme.NeonCyan
import com.galaxypulse.app.ui.theme.SamsungBlue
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
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Redes Sociales y Foros", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                Text(
                    "Impacto real en ${model.marketingName} (${report?.firmwareBuild ?: "Última OTA"})",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (report == null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CosmicCard)
                        .border(1.dp, DividerGlow, RoundedCornerShape(18.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        "Consultando opiniones recientes de la comunidad...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CosmicCard)
                        .border(1.dp, DividerGlow, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ScoreRing(report.batteryScore, "Batería", EmeraldNeon, Modifier.weight(1f))
                        ScoreRing(report.performanceScore, "Fluidez", NeonCyan, Modifier.weight(1f))
                        ScoreRing(report.thermalsScore, "Térmica", SolarAmber, Modifier.weight(1f))
                        ScoreRing(report.cameraScore, "Cámara", CoralPulse, Modifier.weight(1f))
                        ScoreRing(report.stabilityScore, "Estab.", SamsungBlue, Modifier.weight(1f))
                    }

                    HorizontalDivider(color = DividerGlow)

                    Text(report.verdict, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Lo mejor reportado", style = MaterialTheme.typography.labelMedium, color = EmeraldNeon)
                        report.keyPros.forEach { pro ->
                            Text("• $pro", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Puntos a vigilar", style = MaterialTheme.typography.labelMedium, color = SolarAmber)
                        report.keyIssues.forEach { issue ->
                            Text("• $issue", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            }

            items(report.posts) { post ->
                val badgeColor = when (post.sentiment) {
                    "Positivo" -> EmeraldNeon
                    "Alerta" -> CoralPulse
                    else -> SolarAmber
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(CosmicCard)
                        .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                        .clickable {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(post.url)))
                            }
                        }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${post.source} • ${post.author}",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(badgeColor.copy(alpha = 0.18f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                post.sentiment,
                                style = MaterialTheme.typography.labelMedium,
                                color = badgeColor,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    Text(
                        post.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        post.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "▲ ${post.upvotes} votos",
                            style = MaterialTheme.typography.labelMedium,
                            color = SamsungBlue
                        )
                        Text(
                            "${post.timestampLabel} • Abrir hilo →",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
