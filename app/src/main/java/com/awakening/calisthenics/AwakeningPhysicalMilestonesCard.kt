package com.awakening.calisthenics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningPhysicalMilestonesCard(
    totalPushups: Int,
    totalSquats: Int,
    totalPlankSeconds: Int,
    totalMobilityMinutes: Int
) {
    val physicalMilestones = listOf(
        Triple("POMPES", totalPushups, listOf(100, 500, 1500)),
        Triple("SQUATS", totalSquats, listOf(150, 750, 2000)),
        Triple("GAINAGE", totalPlankSeconds, listOf(300, 1800, 7200)),
        Triple("MOBILITÉ", totalMobilityMinutes, listOf(30, 180, 600))
    )
    val milestoneNames = listOf(
        listOf("POINGS ÉVEILLÉS", "POINGS D'ACIER", "FORCE LÉGENDAIRE"),
        listOf("PAS DU COMBATTANT", "PILIER INÉBRANLABLE", "COLOSSE VÉTÉRAN"),
        listOf("SOUFFLE CALME", "ROCHE VIVANTE", "VOLONTÉ INDOMPTABLE"),
        listOf("CORPS DÉLIÉ", "DANSEUR DE GUERRE", "MAÎTRE DU FLUX")
    )
    val unlockedMilestones = physicalMilestones.sumOf { metric -> metric.third.count { threshold -> metric.second >= threshold } }
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF211F32)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("MAÎTRISE DU CORPS", color = Color(0xFFE7C77E), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                Text("$unlockedMilestones / 12", color = Color(0xFFE7C77E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text("Des distinctions permanentes gagnées grâce à tes performances cumulées.", color = Color(0xFFB9B2CB), fontSize = 10.sp)
            physicalMilestones.forEachIndexed { index, metric ->
                val currentTier = metric.third.count { metric.second >= it }
                val nextThreshold = metric.third.getOrNull(currentTier)
                val progressStart = if (currentTier == 0) 0 else metric.third[currentTier - 1]
                val progress = if (nextThreshold == null) 1f else ((metric.second - progressStart).toFloat() / (nextThreshold - progressStart).coerceAtLeast(1)).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(metric.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(if (nextThreshold == null) "MAÎTRISE TOTALE" else "${metric.second} / $nextThreshold", color = Color(0xFFB9B2CB), fontSize = 9.sp)
                    }
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(5.dp), color = Color(0xFFD6AE63), trackColor = Color(0xFF39334A))
                    if (currentTier > 0) {
                        Text("✓ ${milestoneNames[index][currentTier - 1]}", color = Color(0xFF8FD6A8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text("Prochaine distinction : ${milestoneNames[index][0]}", color = Color(0xFFB9B2CB), fontSize = 9.sp)
                    }
                    if (currentTier > 0 && currentTier < 3) {
                        Text("Ensuite : ${milestoneNames[index][currentTier]}", color = Color(0xFF9B91B5), fontSize = 8.sp)
                    }
                }
            }
        }
    }
}
