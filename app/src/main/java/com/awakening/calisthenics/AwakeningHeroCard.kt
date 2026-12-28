package com.awakening.calisthenics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningHeroCard(
    playerClass: String,
    totalXp: Int,
    bonusXp: Int,
    streak: Int,
    disciplineRank: Int,
    bonusSuspended: Boolean,
    completedSessions: Int
) {
            val classTint = when (playerClass) {
                "Mage" -> Color(0xFF62B8FF)
                "Guerrier" -> Color(0xFFFFB45C)
                "Chevalier de la mort" -> Color(0xFF68D6C7)
                "Voleur" -> Color(0xFFB88CFF)
                else -> Blue
            }
            val progression = playerProgression(totalXp)
            val levelProgress = progression.progress
            val levelName = progression.title
            Box(
                Modifier.fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF182B49), Color(0xFF111827), Color(0xFF29203D))),
                        RoundedCornerShape(26.dp)
                    )
                    .border(1.dp, classTint.copy(alpha = 0.38f), RoundedCornerShape(26.dp))
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("CALISTHENICS SYSTEM", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                            Text("AWAKENING", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            Text("TON ÉVEIL NE FAIT QUE COMMENCER", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                        Surface(color = Color(0xFF0B1424).copy(alpha = 0.82f), shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, classTint.copy(alpha = 0.5f))) {
                            Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("NIVEAU", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text("${progression.level}", color = classTint, fontSize = 25.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(levelName, color = classTint, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                            Text(playerClass.uppercase(), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
                            Text("HÉROS EN ÉVEIL", color = Muted, fontSize = 8.sp, letterSpacing = 1.sp)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("$totalXp XP", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            Text("+$bonusXp XP bonus", color = Color(0xFF8FD6A8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text("${progression.xpForNextLevel - progression.xpIntoLevel} XP avant le niveau suivant", color = Muted, fontSize = 8.sp)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("PROGRESSION DU NIVEAU", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("${(levelProgress * 100).toInt()} %", color = classTint, fontSize = 9.sp, fontWeight = FontWeight.Black)
                        }
                        LinearProgressIndicator(
                            progress = { levelProgress },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = classTint,
                            trackColor = Color(0xFF34445C)
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("FORCE", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text((1 + completedSessions * 2).coerceAtMost(99).toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("ENDURANCE", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text((1 + completedSessions).coerceAtMost(99).toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("DISCIPLINE", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text(disciplineRank.toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Surface(color = Color(0xFF0B1424).copy(alpha = 0.72f), shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFFF9C58), modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(if (bonusSuspended) "REPRISE À ACCOMPLIR • BONUS EN PAUSE" else "SÉRIE : $streak SÉANCE(S)", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(if (bonusSuspended) "REPRENDRE" else "EN ROUTE", color = if (bonusSuspended) Color(0xFFFFB36B) else Color(0xFF8FD6A8), fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
}
