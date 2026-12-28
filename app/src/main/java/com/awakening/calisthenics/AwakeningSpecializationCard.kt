package com.awakening.calisthenics

import androidx.compose.foundation.background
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
internal fun AwakeningSpecializationCard(
    playerClass: String,
    totalPushups: Int,
    totalSquats: Int,
    totalPlankSeconds: Int,
    totalMobilityMinutes: Int
) {
    val strength = (1 + totalPushups / 10 + totalSquats / 20).coerceAtMost(99)
    val endurance = (1 + totalPlankSeconds / 30).coerceAtMost(99)
    val mobility = (1 + totalMobilityMinutes).coerceAtMost(99)
    val specialization = physicalSpecialization(playerClass, strength, endurance, mobility)
    val rank = specializationRank(specialization.score)
    val classTint = when (playerClass) {
        "Mage" -> Color(0xFF62B8FF)
        "Guerrier" -> Color(0xFFFFB45C)
        "Chevalier de la mort" -> Color(0xFF68D6C7)
        "Voleur" -> Color(0xFFB88CFF)
        else -> Color(0xFF8FD6E8)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF171D30)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Surface(
                color = classTint.copy(alpha = 0.13f),
                shape = RoundedCornerShape(15.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        Modifier.size(54.dp).background(classTint.copy(alpha = 0.18f), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            when (playerClass) {
                                "Mage" -> "✧"
                                "Guerrier" -> "⚔"
                                "Chevalier de la mort" -> "☠"
                                "Voleur" -> "♢"
                                else -> "✦"
                            },
                            color = classTint, fontSize = 29.sp, fontWeight = FontWeight.Black
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("VOIE D'ÉVEIL • ${playerClass.uppercase()}", color = classTint, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text(specialization.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                        Text(
                            if (strength >= endurance && strength >= mobility) "SPÉCIALISATION FORCE"
                            else if (endurance >= mobility) "SPÉCIALISATION ENDURANCE"
                            else "SPÉCIALISATION MOBILITÉ",
                            color = classTint, fontSize = 9.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Text(specialization.focus, color = Color(0xFFB9B2CB), fontSize = 10.sp)
            Text("ATTRIBUTS DU HÉROS", color = Color(0xFFE7D8B8), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            listOf(
                Triple("FORCE", strength, Color(0xFFFFB45C)),
                Triple("ENDURANCE", endurance, Color(0xFF68D6C7)),
                Triple("MOBILITÉ", mobility, Color(0xFFB88CFF))
            ).forEach { attribute ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(attribute.first, color = Color(0xFFD8D5E2), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Text("${attribute.second} / 99", color = attribute.third, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                    LinearProgressIndicator(
                        progress = { (attribute.second / 99f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp),
                        color = attribute.third, trackColor = Color(0xFF39334A)
                    )
                }
            }
            Surface(color = Color(0xFF24243A), shape = RoundedCornerShape(13.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("RANG DE SPÉCIALISATION", color = Color(0xFFE7D8B8), fontSize = 9.sp, fontWeight = FontWeight.Black)
                        Text(rank.first, color = classTint, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Puissance de voie", color = Color(0xFFB9B2CB), fontSize = 9.sp)
                        Text("${specialization.score} / 99", color = classTint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { (specialization.score.toFloat() / rank.second).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(7.dp),
                        color = classTint, trackColor = Color(0xFF39334A)
                    )
                    Text(
                        when (rank.first) {
                            "MAÎTRISE" -> "Voie maîtrisée. Continue à entretenir tes trois aptitudes."
                            "CONFIRMÉ" -> "Prochain éveil au niveau 50 de cette aptitude dominante."
                            "ÉVEILLÉ" -> "Prochain éveil au niveau 25 de cette aptitude dominante."
                            else -> "Atteins le niveau 10 dans ton aptitude dominante pour éveiller cette voie."
                        },
                        color = Color(0xFFB9B2CB), fontSize = 9.sp
                    )
                }
            }
        }
    }
}
