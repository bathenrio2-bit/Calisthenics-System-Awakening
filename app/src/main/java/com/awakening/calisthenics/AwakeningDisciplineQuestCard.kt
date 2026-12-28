package com.awakening.calisthenics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun AwakeningDisciplineQuestCard(
    hasWorkout: Boolean,
    bonusSuspended: Boolean,
    daysAway: Int,
    streak: Int,
    bonusXp: Int,
    completed: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = if (bonusSuspended) Color(0xFF392B24) else Color(0xFF17233C)),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (bonusSuspended) "DISCIPLINE • BONUS SUSPENDUS" else "DISCIPLINE • BONUS ACTIFS",
                    color = if (bonusSuspended) Color(0xFFFFB36B) else Blue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    when {
                        !hasWorkout -> "Enregistre ta première séance pour lancer ta progression."
                        bonusSuspended -> "$daysAway jours depuis la dernière séance. Les bonus de régularité sont suspendus jusqu'à ta reprise."
                        else -> "Série actuelle : $streak séance(s). Continue sur cette lancée."
                    },
                    color = Color.White,
                    fontSize = 13.sp
                )
                Text("XP bonus de régularité : $bonusXp", color = Muted, fontSize = 12.sp)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFFF9C58))
                Spacer(Modifier.width(8.dp))
                Text("QUÊTE PRINCIPALE", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17233C)), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("PROTOCOLE — 30 JOURS", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Le commencement", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Construis tes fondations : maîtrise du mouvement, régularité et récupération.", color = Muted, fontSize = 14.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Jour 1 sur 30", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(if (completed) "Terminé" else "À accomplir", color = if (completed) Blue else Muted, fontSize = 12.sp)
                    }
                    LinearProgressIndicator(progress = { if (completed) 1f else 0f }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Purple, trackColor = Color(0xFF2A3650))
                }
            }
        }
    }
}
