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
internal fun AwakeningMythicRelicsCard(
    mythicRelics: String,
    equippedRelic: String,
    relicMastery: String,
    onEquipRelic: (String) -> Unit
) {
    val relics = mythicRelics.split("|").filter { it.isNotBlank() }
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF241B35)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ARSENAL MYTHIQUE • ${mythicRelics.split("|").size} RELIQUE(S)", color = Color(0xFFD5B47D), fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
            Text(relicCollectionDescription(relics.size), color = Color(0xFFFFD166), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { (relics.size / 10f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF453A4F))
            Surface(color = if (equippedRelic.isNotBlank()) Color(0xFF3A2D48) else Color(0xFF17233C), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(if (equippedRelic.isNotBlank()) "RELIQUE ÉQUIPÉE" else "AUCUNE RELIQUE ÉQUIPÉE", color = Color(0xFFFFD166), fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Text(if (equippedRelic.isNotBlank()) equippedRelic else "Choisis un artefact pour renforcer ton héros.", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    if (equippedRelic.isNotBlank()) {
                        val equippedPoints = relicMasteryPoints(relicMastery, equippedRelic)
                        Text(relicPassiveDescription(equippedRelic, relicMasteryLevel(equippedPoints)), color = Color(0xFFB8E8D0), fontSize = 11.sp)
                        Text(relicMasteryLabel(equippedPoints), color = Color(0xFFFFD166), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(progress = { relicMasteryProgress(equippedPoints) }, modifier = Modifier.fillMaxWidth().height(5.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF453A4F))
                    }
                }
            }
            relics.forEach { relic ->
                val points = relicMasteryPoints(relicMastery, relic)
                val mastery = relicMasteryLevel(points)
                val isEquipped = relic == equippedRelic
                val relicTint = when (mastery) {
                    4 -> Color(0xFFFFD166)
                    3 -> Color(0xFFC6A7FF)
                    2 -> Color(0xFF8FD6E8)
                    else -> Color(0xFFB7C2D5)
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (isEquipped) Color(0xFF3A2D48) else Color(0xFF171D2C)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(color = relicTint.copy(alpha = 0.16f), shape = RoundedCornerShape(11.dp)) {
                            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                Text("✦", color = relicTint, fontSize = 23.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(relic, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                                if (isEquipped) Text("ÉQUIPÉE", color = Color(0xFFFFD166), fontSize = 8.sp, fontWeight = FontWeight.Black)
                            }
                            Text("RELIQUE MYTHIQUE • MAÎTRISE $mastery", color = relicTint, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(relicPassiveDescription(relic, mastery), color = if (isEquipped) Color(0xFFB8E8D0) else Color(0xFF9AAAC5), fontSize = 9.sp)
                            LinearProgressIndicator(progress = { relicMasteryProgress(points).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp), color = relicTint, trackColor = Color(0xFF453A4F))
                            Text("$points victoire(s) de boss • ${if (mastery == 4) "MAÎTRISE MAXIMALE" else "PROCHAIN RANG : ${mastery + 1}"}", color = Color(0xFF9AAAC5), fontSize = 8.sp)
                        }
                        FilledTonalButton(
                            onClick = { onEquipRelic(if (isEquipped) "" else relic) },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (isEquipped) Color(0xFF4A3036) else relicTint.copy(alpha = 0.18f),
                                contentColor = if (isEquipped) Color(0xFFFFB4A8) else relicTint
                            )
                        ) {
                            Text(if (isEquipped) "RETIRER" else "ÉQUIPER", fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
            Text("Une seule relique peut être portée à la fois. Chaque victoire contre un boss fait progresser la maîtrise de la relique équipée. Les rangs II, III et IV renforcent son pouvoir.", color = Color(0xFF9AAAC5), fontSize = 11.sp)
        }
    }
}
