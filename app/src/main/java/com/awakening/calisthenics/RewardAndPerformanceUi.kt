package com.awakening.calisthenics

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import java.time.LocalDate

private val RewardPanel = Color(0xFF111B31)
private val RewardBlue = Color(0xFF48C8FF)
private val RewardMuted = Color(0xFF9AAAC5)

@Composable
internal fun RewardCinematic(title: String, body: String, xp: Int, kind: String, soundEnabled: Boolean, onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(kind, soundEnabled) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (soundEnabled) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
                tone.startTone(if (kind == "level" || kind == "rank") ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_PROMPT, 260)
                delay(320)
                tone.release()
            }
        }
    }
    val transition = rememberInfiniteTransition(label = "reward_glow")
    val pulse = transition.animateFloat(
        initialValue = 0.97f, targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "reward_pulse"
    )
    val accent = when (kind) {
        "level", "rank" -> Color(0xFFFFD166)
        "special" -> Color(0xFFC49BFF)
        "comeback" -> Color(0xFFFFA66B)
        else -> RewardBlue
    }
    val emblem = when (kind) {
        "level" -> "⬆"
        "rank" -> "♛"
        "special" -> "✦"
        "comeback" -> "⚡"
        else -> "★"
    }
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(visible = true, enter = fadeIn(tween(350)) + scaleIn(initialScale = 0.82f, animationSpec = tween(450))) {
            Card(
                modifier = Modifier.fillMaxWidth().graphicsLayer(scaleX = pulse.value, scaleY = pulse.value),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101D36))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(82.dp).background(accent.copy(alpha = 0.12f), RoundedCornerShape(24.dp))) {
                        Text(emblem, color = accent, fontSize = 48.sp, fontWeight = FontWeight.Black)
                    }
                    Text("SYSTEM • ${kind.uppercase()}", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Text(body, color = RewardMuted, fontSize = 14.sp)
                    Surface(color = Color(0xFF173B58), shape = RoundedCornerShape(14.dp)) {
                        Text("+$xp XP", color = RewardBlue, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                    }
                    Text("AWAKENING", color = RewardMuted, fontSize = 10.sp, letterSpacing = 3.sp)
                    FilledTonalButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("CONTINUER", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


@Composable
internal fun SettingsCard(
    cinematicsEnabled: Boolean, soundEnabled: Boolean, mythicMusicEnabled: Boolean,
    onCinematicsEnabledChange: (Boolean) -> Unit, onSoundEnabledChange: (Boolean) -> Unit,
    onMythicMusicEnabledChange: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = RewardPanel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("OPTIONS DES CINÉMATIQUES", color = RewardBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Animations de récompense", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Afficher ou masquer les scènes spéciales.", color = RewardMuted, fontSize = 11.sp)
                }
                Switch(checked = cinematicsEnabled, onCheckedChange = onCinematicsEnabledChange)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Effets sonores et vibrations", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Retour sonore et haptique lors des récompenses.", color = RewardMuted, fontSize = 11.sp)
                }
                Switch(checked = soundEnabled, onCheckedChange = onSoundEnabledChange)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Bande-son des divinités", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Composition ambient originale propre à chaque divinité mythique.", color = RewardMuted, fontSize = 11.sp)
                }
                Switch(checked = mythicMusicEnabled, onCheckedChange = onMythicMusicEnabledChange)
            }
        }
    }
}

@Composable
internal fun Stat(label: String, value: String) {
    Column {
        Text(label, color = RewardMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun PerformanceHistoryDialog(history: String, onDismiss: () -> Unit) {
    val entries = performanceHistoryEntries(history)
    val chronological = entries.reversed()
    val metrics = listOf(Triple("POMPES", 1, "répétitions"), Triple("SQUATS", 2, "répétitions"), Triple("GAINAGE", 3, "secondes"), Triple("MOBILITÉ", 4, "minutes"))
    fun value(row: List<String>, index: Int) = row.getOrNull(index)?.toIntOrNull() ?: 0
    fun average(rows: List<List<String>>, index: Int): Double = if (rows.isEmpty()) 0.0 else rows.sumOf { value(it, index) }.toDouble() / rows.size
    fun trend(index: Int): String {
        val recent = chronological.takeLast(7)
        val previous = chronological.dropLast(7).takeLast(7)
        if (recent.isEmpty() || previous.isEmpty()) return "Données insuffisantes pour comparer"
        val current = average(recent, index); val before = average(previous, index)
        if (before == 0.0) return if (current > 0) "En progression • premières données" else "Stable"
        val percent = ((current - before) / before * 100).toInt()
        return when { percent > 0 -> "↗ +$percent % vs période précédente"; percent < 0 -> "↘ $percent % vs période précédente"; else -> "→ Stable vs période précédente" }
    }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Color(0xFF142238),
        title = { Text("ANALYSE DE MES PERFORMANCES", color = Color.White, fontWeight = FontWeight.Black) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Records personnels et évolution sur les journées enregistrées.", color = RewardMuted, fontSize = 11.sp)
                if (entries.isEmpty()) Text("Aucune performance enregistrée pour le moment.", color = RewardMuted) else {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2C45))) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("RECORDS PERSONNELS", color = Color(0xFFFFD166), fontWeight = FontWeight.Black, fontSize = 11.sp)
                            metrics.forEach { metric ->
                                val best = entries.maxOfOrNull { value(it, metric.second) } ?: 0
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(metric.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("$best ${metric.third}", color = Color(0xFFFFD166), fontSize = 11.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2C45))) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("TENDANCE • 7 DERNIÈRES JOURNÉES", color = Color(0xFF8FD6E8), fontWeight = FontWeight.Black, fontSize = 11.sp)
                            metrics.forEach { metric ->
                                val recent = chronological.takeLast(7)
                                val maxValue = (recent.maxOfOrNull { value(it, metric.second) } ?: 0).coerceAtLeast(1)
                                val latest = recent.lastOrNull()?.let { value(it, metric.second) } ?: 0
                                val direction = trend(metric.second)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(metric.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("Moy. ${"%.1f".format(java.util.Locale.FRANCE, average(recent, metric.second))} ${metric.third}", color = RewardMuted, fontSize = 9.sp)
                                    }
                                    LinearProgressIndicator(progress = { (latest.toFloat() / maxValue).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Color(0xFF58AFCB), trackColor = Color(0xFF26384D))
                                    Text(direction, color = if (direction.startsWith("↗")) Color(0xFF8FD6A8) else if (direction.startsWith("↘")) Color(0xFFFFA18D) else RewardMuted, fontSize = 9.sp)
                                }
                            }
                            Text("Comparaison des 7 dernières journées avec les 7 précédentes, si disponibles.", color = RewardMuted, fontSize = 9.sp)
                        }
                    }
                    Text("HISTORIQUE RÉCENT", color = Color(0xFF8FD6E8), fontWeight = FontWeight.Black, fontSize = 11.sp)
                    entries.forEach { row ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2C45))) {
                            Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(runCatching { LocalDate.parse(row[0]).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrDefault(row[0]), color = Color(0xFF8FD6E8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("${row[1]} pompes  •  ${row[2]} squats", color = Color.White, fontSize = 11.sp)
                                Text("Gainage : ${row[3]} s  •  Mobilité : ${row[4]} min", color = RewardMuted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("FERMER", color = Color(0xFF8FD6E8)) } }
    )
}
@Composable
internal fun PerformanceEntryDialog(
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int) -> Unit
) {
    var pushups by rememberSaveable { mutableStateOf("") }
    var squats by rememberSaveable { mutableStateOf("") }
    var plank by rememberSaveable { mutableStateOf("") }
    var mobility by rememberSaveable { mutableStateOf("5") }
    fun valid(value: String) = value.isBlank() || (value.toIntOrNull() ?: -1) in 0..9999
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF142238),
        title = { Text("PERFORMANCES DU JOUR", color = Color.White, fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Saisis le total réellement effectué aujourd'hui. Laisse 0 si tu n'as pas réalisé l'exercice.", color = Color(0xFF9AAAC5), fontSize = 12.sp)
                OutlinedTextField(pushups, { if (valid(it)) pushups = it }, label = { Text("Pompes • répétitions") }, singleLine = true)
                OutlinedTextField(squats, { if (valid(it)) squats = it }, label = { Text("Squats • répétitions") }, singleLine = true)
                OutlinedTextField(plank, { if (valid(it)) plank = it }, label = { Text("Gainage • secondes") }, singleLine = true)
                OutlinedTextField(mobility, { if (valid(it)) mobility = it }, label = { Text("Mobilité • minutes") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(pushups.toIntOrNull() ?: 0, squats.toIntOrNull() ?: 0, plank.toIntOrNull() ?: 0, mobility.toIntOrNull() ?: 0)
            }) { Text("ENREGISTRER", color = Color(0xFF8FD6E8), fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("ANNULER", color = Color(0xFF9AAAC5)) } }
    )
}

@Composable
internal fun PhysicalAttributeRow(name: String, value: Int, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
            Text(value.toString().padStart(2, '0'), color = Color(0xFF8FD6E8), fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
        LinearProgressIndicator(
            progress = { (value % 10).let { if (value >= 99) 1f else if (it == 0 && value > 1) 1f else it / 10f } },
            modifier = Modifier.fillMaxWidth().height(5.dp),
            color = Color(0xFF58AFCB),
            trackColor = Color(0xFF26384D)
        )
        Text(detail, color = RewardMuted, fontSize = 9.sp)
    }
}

@Composable
internal fun ExerciseRow(name: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(Color(0xFF1C3452), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.FitnessCenter, null, tint = RewardBlue, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(detail, color = RewardMuted, fontSize = 11.sp)
        }
    }
}
