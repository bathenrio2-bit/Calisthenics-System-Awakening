package com.awakening.calisthenics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF080D1B)
private val Panel = Color(0xFF111B31)
private val Blue = Color(0xFF48C8FF)
private val Purple = Color(0xFF9B7BFF)
private val Muted = Color(0xFF9AAAC5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("awakening_progress", MODE_PRIVATE)
        setContent {
            var completed by rememberSaveable { mutableStateOf(prefs.getBoolean("day1_done", false)) }
            AwakeningScreen(completed) {
                completed = it
                prefs.edit().putBoolean("day1_done", it).apply()
            }
        }
    }
}

@Composable
private fun AwakeningScreen(completed: Boolean, onCompletedChange: (Boolean) -> Unit) {
    val xp = if (completed) 120 else 0
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Blue, secondary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Night),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CALISTHENICS SYSTEM", color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        Text("AWAKENING", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    }
                    Surface(color = Color(0xFF172744), shape = RoundedCornerShape(14.dp)) {
                        Text("V 0.1", color = Blue, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("PROFIL DU JOUEUR", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Novice", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                Text("NIVEAU 01  •  ÉVEIL", color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.FitnessCenter, null, tint = Blue, modifier = Modifier.size(42.dp))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$xp / 500 XP", color = Muted, fontSize = 12.sp)
                            Text(if (completed) "24%" else "0%", color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(progress = { xp / 500f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Blue, trackColor = Color(0xFF263550))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Stat("FORCE", "01"); Stat("ENDURANCE", "01"); Stat("DISCIPLINE", if (completed) "02" else "01")
                        }
                    }
                }
            }
            item {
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
            item {
                Text("ENTRAÎNEMENT DU JOUR", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        ExerciseRow("Pompes inclinées", "3 séries • 6 à 10 répétitions")
                        HorizontalDivider(color = Color(0xFF283650))
                        ExerciseRow("Squats au poids du corps", "3 séries • 12 répétitions")
                        HorizontalDivider(color = Color(0xFF283650))
                        ExerciseRow("Gainage", "3 séries • 15 à 25 secondes")
                        HorizontalDivider(color = Color(0xFF283650))
                        ExerciseRow("Mobilité des épaules", "5 minutes • contrôle lent")
                        FilledTonalButton(
                            onClick = { onCompletedChange(!completed) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF173B58), contentColor = Blue)
                        ) {
                            Icon(Icons.Default.CheckCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (completed) "ANNULER LA VALIDATION" else "VALIDER LA SÉANCE • +120 XP", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101A2D)), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = Blue)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("RÈGLE DU SYSTÈME", color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("La régularité avant l'intensité. Arrête en cas de douleur et adapte les répétitions à ton niveau.", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
                Text("AWAKENING • Un jour à la fois.", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ExerciseRow(name: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(Color(0xFF1C3452), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.FitnessCenter, null, tint = Blue, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(detail, color = Muted, fontSize = 11.sp)
        }
    }
}
