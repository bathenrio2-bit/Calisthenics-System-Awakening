package com.awakening.calisthenics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
internal fun AwakeningTrainingCard(
    adaptiveTargets: List<Int>,
    lastPerformanceDate: String,
    totalPushups: Int,
    totalSquats: Int,
    totalPlankSeconds: Int,
    totalMobilityMinutes: Int,
    performanceHistory: String,
    completed: Boolean,
    message: String,
    onOpenPerformanceEntry: () -> Unit,
    onOpenPerformanceHistory: () -> Unit,
    onComplete: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("ENTRAÎNEMENT DU JOUR", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF132B3A)), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("OBJECTIFS ADAPTATIFS", color = Color(0xFF8FD6E8), fontWeight = FontWeight.Black, fontSize = 11.sp)
                        Text("Estimations basées sur tes 7 dernières journées renseignées. Progression douce, sans obligation de forcer.", color = Muted, fontSize = 10.sp)
                        Text("Pompes : ${adaptiveTargets[0]} répétitions au total", color = Color.White, fontSize = 11.sp)
                        Text("Squats : ${adaptiveTargets[1]} répétitions au total", color = Color.White, fontSize = 11.sp)
                        Text("Gainage : ${adaptiveTargets[2]} secondes au total", color = Color.White, fontSize = 11.sp)
                        Text("Mobilité : ${adaptiveTargets[3]} minutes", color = Color.White, fontSize = 11.sp)
                        Text("Ajustement indicatif d'environ 5 % par rapport à ta moyenne récente (plafond 10 %). Réduis ou arrête si douleur ou fatigue inhabituelle.", color = Color(0xFF9AAAC5), fontSize = 9.sp)
                    }
                }
                ExerciseRow("Pompes inclinées", "3 séries • 6 à 10 répétitions")
                HorizontalDivider(color = Color(0xFF283650))
                ExerciseRow("Squats au poids du corps", "3 séries • 12 répétitions")
                HorizontalDivider(color = Color(0xFF283650))
                ExerciseRow("Gainage", "3 séries • 15 à 25 secondes")
                HorizontalDivider(color = Color(0xFF283650))
                ExerciseRow("Mobilité des épaules", "5 minutes • contrôle lent")
                OutlinedButton(
                    onClick = onOpenPerformanceEntry,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = lastPerformanceDate != LocalDate.now().toString(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8FD6E8))
                ) {
                    Text(if (lastPerformanceDate == LocalDate.now().toString()) "PERFORMANCES DU JOUR ENREGISTRÉES" else "SAISIR MES PERFORMANCES RÉELLES", fontWeight = FontWeight.Bold)
                }
                Text("Total enregistré : $totalPushups pompes • $totalSquats squats • ${totalPlankSeconds}s gainage • $totalMobilityMinutes min mobilité", color = Muted, fontSize = 10.sp)
                OutlinedButton(onClick = onOpenPerformanceHistory, modifier = Modifier.fillMaxWidth(), enabled = performanceHistory.isNotBlank()) {
                    Text("CONSULTER MON HISTORIQUE SPORTIF", fontWeight = FontWeight.Bold)
                }
                FilledTonalButton(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF173B58), contentColor = Blue)
                ) {
                    Icon(Icons.Default.CheckCircle, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (completed) "VALIDER LA SÉANCE SUIVANTE" else "VALIDER LA SÉANCE • +120 XP", fontWeight = FontWeight.Bold)
                }
                if (message.isNotBlank()) Text(message, color = Blue, fontSize = 12.sp)
            }
        }
    }
}
