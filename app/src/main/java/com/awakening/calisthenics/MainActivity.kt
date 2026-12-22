package com.awakening.calisthenics

import android.os.Bundle
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import io.github.sceneview.SceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Size
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.node.ModelNode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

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
            var totalXp by rememberSaveable { mutableIntStateOf(prefs.getInt("total_xp", if (completed) 120 else 0)) }
            var bonusXp by rememberSaveable { mutableIntStateOf(prefs.getInt("bonus_xp", 0)) }
            var streak by rememberSaveable { mutableIntStateOf(prefs.getInt("streak", if (completed) 1 else 0)) }
            var disciplineRank by rememberSaveable { mutableIntStateOf(prefs.getInt("discipline_rank", 1)) }
            var lastWorkoutDate by rememberSaveable { mutableStateOf(prefs.getString("last_workout_date", if (completed) LocalDate.now().toString() else null)) }
            var message by rememberSaveable { mutableStateOf("") }
            var showReward by rememberSaveable { mutableStateOf(false) }
            var showBattle by rememberSaveable { mutableStateOf(false) }
            var battleDay by rememberSaveable { mutableIntStateOf(prefs.getInt("completed_sessions", 0) + 1) }
            var bestiaryStartDate by rememberSaveable { mutableStateOf(prefs.getString("bestiary_cycle_start", null)) }
            var completedSessions by rememberSaveable { mutableIntStateOf(prefs.getInt("completed_sessions", 0)) }
            var rewardTitle by rememberSaveable { mutableStateOf("") }
            var rewardBody by rememberSaveable { mutableStateOf("") }
            var rewardXp by rememberSaveable { mutableIntStateOf(0) }
            var rewardKind by rememberSaveable { mutableStateOf("quest") }
            var cinematicsEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("cinematics_enabled", true)) }
            var soundEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("sound_enabled", true)) }

            val today = LocalDate.now()
            val lastDate = lastWorkoutDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val daysAway = lastDate?.let { ChronoUnit.DAYS.between(it, today).toInt().coerceAtLeast(0) } ?: 0
            val bonusSuspended = lastDate != null && daysAway >= 3

            fun saveProgress() {
                prefs.edit()
                    .putBoolean("day1_done", completed)
                    .putInt("total_xp", totalXp)
                    .putInt("bonus_xp", bonusXp)
                    .putInt("streak", streak)
                    .putInt("discipline_rank", disciplineRank)
                    .putString("last_workout_date", lastWorkoutDate)
                    .putInt("completed_sessions", completedSessions)
                    .apply()
            }

            AwakeningScreen(
                completed, totalXp, bonusXp, streak, disciplineRank, daysAway,
                lastDate != null, bonusSuspended, message,
                rewardTitle = rewardTitle,
                rewardBody = rewardBody,
                rewardXp = rewardXp,
                rewardKind = rewardKind,
                showBattle = showBattle,
                battleDay = battleDay,
                onBattleVictory = { gainedXp ->
                    totalXp += gainedXp
                    rewardXp += gainedXp
                    rewardTitle = "MONSTRE VAINCU"
                    rewardBody = "Le combat est remporté. Ton équipement et tes pouvoirs continueront d’évoluer avec ton expérience."
                    saveProgress()
                    showBattle = false
                    showReward = cinematicsEnabled
                },
                cinematicsEnabled = cinematicsEnabled,
                soundEnabled = soundEnabled,
                onCinematicsEnabledChange = { cinematicsEnabled = it; prefs.edit().putBoolean("cinematics_enabled", it).apply() },
                onSoundEnabledChange = { soundEnabled = it; prefs.edit().putBoolean("sound_enabled", it).apply() },
                showReward = showReward,
                onDismissReward = { showReward = false },
                onComplete = {
                    if (lastDate == today) {
                        message = "Séance déjà validée aujourd'hui. La récupération compte aussi."
                    } else {
                        val previousLevel = totalXp / 500
                        val previousRank = disciplineRank
                        val firstQuest = lastDate == null
                        when {
                            lastDate == null -> {
                                streak = 1
                                message = "Première séance enregistrée. Ton éveil commence."
                            }
                            daysAway in 3..5 -> {
                                streak = 1
                                bonusXp = 0
                                message = "Régularité interrompue : bonus remis à zéro. Tu repars sur une nouvelle série."
                            }
                            daysAway in 6..10 -> {
                                bonusXp = (bonusXp * 0.95f).toInt()
                                streak = 1
                                message = "Pénalité modérée : 5 % de l'XP bonus perdue. Les bonus reprennent avec ta reprise."
                            }
                            daysAway >= 11 -> {
                                totalXp = (totalXp * 0.90f).toInt()
                                bonusXp = 0
                                streak = 1
                                disciplineRank = (disciplineRank - 1).coerceAtLeast(1)
                                message = "Pénalité importante : 10 % de l'XP totale perdue et rang de discipline diminué. Tu peux reconstruire ta régularité."
                            }
                            else -> {
                                streak = if (daysAway == 1) streak + 1 else 1
                                message = "Bonne reprise. Ta régularité continue de progresser."
                            }
                        }
                        val rankEvolution = daysAway < 3 && streak > 0 && streak % 7 == 0
                        val specialReward = daysAway < 3 && streak > 0 && streak % 5 == 0
                        if (rankEvolution) disciplineRank += 1
                        totalXp += 120
                        if (daysAway < 3 && lastDate != null) {
                            bonusXp += 20
                            totalXp += 20
                        }
                        completed = true
                        lastWorkoutDate = today.toString()
                        if (bestiaryStartDate == null) {
                            bestiaryStartDate = today.toString()
                            prefs.edit().putString("bestiary_cycle_start", bestiaryStartDate).apply()
                        }
                        val bestiaryStart = runCatching { LocalDate.parse(bestiaryStartDate) }.getOrDefault(today)
                        battleDay = ChronoUnit.DAYS.between(bestiaryStart, today).toInt().coerceAtLeast(0) + 1
                        completedSessions += 1
                        saveProgress()
                        rewardXp = if (daysAway in 6..10) 120 else if (daysAway >= 11) 120 else if (daysAway in 3..5) 120 else if (lastDate != null) 140 else 120
                        when {
                            rankEvolution && disciplineRank > previousRank -> {
                                rewardKind = "rank"
                                rewardTitle = "ÉVOLUTION DU RANG !"
                                rewardBody = "Sept étapes de régularité franchies. Ton rang de discipline s’élève."
                            }
                            totalXp / 500 > previousLevel -> {
                                rewardKind = "level"
                                rewardTitle = "NOUVEAU NIVEAU !"
                                rewardBody = "Ton entraînement porte ses fruits. Un nouveau palier vient d'être atteint."
                            }
                            daysAway >= 11 -> {
                                rewardKind = "comeback"
                                rewardTitle = "ÉPREUVE SURMONTÉE"
                                rewardBody = "La pénalité importante est appliquée. Ta reprise marque le début de ta reconstruction."
                            }
                            daysAway in 3..10 -> {
                                rewardKind = "comeback"
                                rewardTitle = "REPRISE ENREGISTRÉE"
                                rewardBody = "Tu as repris le chemin de l'entraînement. Tes bonus de régularité pourront se reconstruire."
                            }
                            firstQuest -> {
                                rewardKind = "quest"
                                rewardTitle = "QUÊTE ACCOMPLIE"
                                rewardBody = "Le protocole est lancé. Ton éveil commence maintenant."
                            }
                            specialReward -> {
                                rewardKind = "special"
                                rewardTitle = "RÉCOMPENSE SPÉCIALE !"
                                rewardBody = "Une série de cinq séances vient d’être accomplie. Un bonus symbolique récompense ta constance."
                            }
                            else -> {
                                rewardKind = "standard"
                                rewardTitle = "RÉCOMPENSE OBTENUE"
                                rewardBody = "Ta discipline fait progresser ton personnage. Continue ainsi."
                            }
                        }
                        showBattle = true
                        showReward = false
                    }
                }
            )
        }
    }
}

@Composable
private fun AwakeningScreen(
    completed: Boolean, totalXp: Int, bonusXp: Int, streak: Int, disciplineRank: Int,
    daysAway: Int, hasWorkout: Boolean, bonusSuspended: Boolean, message: String,
    rewardTitle: String, rewardBody: String, rewardXp: Int, rewardKind: String,
    showBattle: Boolean, battleDay: Int, onBattleVictory: (Int) -> Unit,
    cinematicsEnabled: Boolean, soundEnabled: Boolean,
    onCinematicsEnabledChange: (Boolean) -> Unit, onSoundEnabledChange: (Boolean) -> Unit,
    showReward: Boolean, onDismissReward: () -> Unit, onComplete: () -> Unit
) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Blue, secondary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize()) {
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
                        Text("V 0.2", color = Blue, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("PROFIL DU JOUEUR", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(when (totalXp) { in 0..499 -> "Novice"; in 500..1499 -> "Combattant"; in 1500..2999 -> "Éveillé"; in 3000..5999 -> "Chasseur"; else -> "Élite" }, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                                Text("NIVEAU ${totalXp / 500 + 1}  •  ${when (totalXp) { in 0..499 -> "ÉVEIL"; in 500..1499 -> "INITIATION"; in 1500..2999 -> "ÉVEILLÉ"; in 3000..5999 -> "CHASSEUR"; else -> "ÉLITE" }}", color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.FitnessCenter, null, tint = Blue, modifier = Modifier.size(42.dp))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("$totalXp XP  •  +$bonusXp XP bonus", color = Muted, fontSize = 12.sp)
                            Text("\${(totalXp % 500) * 100 / 500}% du niveau", color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(progress = { (totalXp % 500) / 500f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Blue, trackColor = Color(0xFF263550))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Stat("FORCE", "01")
                            Stat("ENDURANCE", "01")
                            Stat("DISCIPLINE", disciplineRank.toString().padStart(2, '0'))
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = if (bonusSuspended) Color(0xFF392B24) else Color(0xFF17233C)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (bonusSuspended) "DISCIPLINE • BONUS SUSPENDUS" else "DISCIPLINE • BONUS ACTIFS", color = if (bonusSuspended) Color(0xFFFFB36B) else Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            when {
                                !hasWorkout -> "Enregistre ta première séance pour lancer ta progression."
                                bonusSuspended -> "$daysAway jours depuis la dernière séance. Les bonus de régularité sont suspendus jusqu'à ta reprise."
                                else -> "Série actuelle : $streak séance(s). Continue sur cette lancée."
                            },
                            color = Color.White, fontSize = 13.sp
                        )
                        Text("XP bonus de régularité : $bonusXp", color = Muted, fontSize = 12.sp)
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
                            onClick = onComplete, modifier = Modifier.fillMaxWidth(),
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
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101A2D)), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = Blue)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("RÈGLE DU SYSTÈME", color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Les jours de repos prévus et les pauses justifiées pour maladie ou blessure ne doivent pas déclencher de pénalité. La régularité avant l'intensité.", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
                SettingsCard(cinematicsEnabled, soundEnabled, onCinematicsEnabledChange, onSoundEnabledChange)
                Text("AWAKENING • Un jour à la fois.", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            }
        }
        if (showBattle) BattleCinematic(battleDay, totalXp, onBattleVictory)
        if (showReward) RewardCinematic(rewardTitle, rewardBody, rewardXp, rewardKind, soundEnabled, onDismissReward)
        }
    }
}

@Composable
private fun RewardCinematic(title: String, body: String, xp: Int, kind: String, soundEnabled: Boolean, onDismiss: () -> Unit) {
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
        else -> Blue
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
                    Text(body, color = Muted, fontSize = 14.sp)
                    Surface(color = Color(0xFF173B58), shape = RoundedCornerShape(14.dp)) {
                        Text("+$xp XP", color = Blue, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                    }
                    Text("AWAKENING", color = Muted, fontSize = 10.sp, letterSpacing = 3.sp)
                    FilledTonalButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("CONTINUER", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


@Composable
private fun SettingsCard(
    cinematicsEnabled: Boolean, soundEnabled: Boolean,
    onCinematicsEnabledChange: (Boolean) -> Unit, onSoundEnabledChange: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("OPTIONS DES CINÉMATIQUES", color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Animations de récompense", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Afficher ou masquer les scènes spéciales.", color = Muted, fontSize = 11.sp)
                }
                Switch(checked = cinematicsEnabled, onCheckedChange = onCinematicsEnabledChange)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Effets sonores et vibrations", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Retour sonore et haptique lors des récompenses.", color = Muted, fontSize = 11.sp)
                }
                Switch(checked = soundEnabled, onCheckedChange = onSoundEnabledChange)
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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



@Composable
private fun BattleCinematic(day: Int, playerXp: Int, onVictory: (Int) -> Unit) {
    // Chaque collection représente un cycle de 30 jours. Les créatures sont renouvelées
    // automatiquement à partir de la date de départ du bestiaire, sans mise à jour de l'APK.
    val bestiarySeasons = listOf(
        listOf(
            Triple("Minotaure", "Grèce antique", "🐂"), Triple("Ammit", "Égypte ancienne", "🐊"),
            Triple("Tengu", "Japon", "👺"), Triple("Draugr", "Traditions nordiques", "💀"),
            Triple("Kelpie", "Traditions celtiques", "🐎"), Triple("Baba Yaga", "Traditions slaves", "🧙"),
            Triple("Jiangshi", "Chine", "🧟"), Triple("Manticore", "Perse antique", "🦂"),
            Triple("Arachne", "Grèce antique", "🕷️"), Triple("Kappa", "Japon", "🐢"),
            Triple("Anzû", "Mésopotamie", "🦅"), Triple("Banshee", "Traditions irlandaises", "👻"),
            Triple("Apep", "Égypte ancienne", "🐍"), Triple("Jörmungand", "Traditions nordiques", "🐉"),
            Triple("Rakshasa", "Traditions hindoues", "👹"), Triple("Qilin", "Chine", "🦌"),
            Triple("Camazotz", "Traditions mayas", "🦇"), Triple("Cipactli", "Traditions mexicas", "🐊"),
            Triple("Fomorien", "Traditions irlandaises", "🗿"), Triple("Nian", "Chine", "🦁"),
            Triple("Yamata-no-Orochi", "Japon", "🐍"), Triple("Fenrir", "Traditions nordiques", "🐺"),
            Triple("Griffon", "Méditerranée antique", "🦅"), Triple("Simurgh", "Perse", "🦚"),
            Triple("Typhon", "Grèce antique", "🌪️"), Triple("Léviathan", "Traditions proche-orientales", "🐋"),
            Triple("Roc", "Traditions arabes et persanes", "🦅"), Triple("Bakunawa", "Traditions philippines", "🐲"),
            Triple("Dragon impérial", "Chine", "🐉"), Triple("Surtr", "Traditions nordiques", "🔥")
        ),
        listOf(
            Triple("Nue", "Japon", "☁️"), Triple("Mokélé-Mbembé", "Traditions d'Afrique centrale", "🦕"),
            Triple("Adze", "Traditions ewe", "🦇"), Triple("Grootslang", "Afrique australe", "🐘"),
            Triple("Impundulu", "Traditions zouloues", "⚡"), Triple("Tokoloshe", "Traditions sotho", "👺"),
            Triple("Asanbosam", "Traditions akan", "🧛"), Triple("Ahuizotl", "Traditions mexicas", "🦦"),
            Triple("Cadejo", "Amérique centrale", "🐕"), Triple("La Llorona", "Folklore mexicain", "👻"),
            Triple("Mapinguari", "Traditions amazoniennes", "🦍"), Triple("Iara", "Traditions tupi", "🧜"),
            Triple("El Silbón", "Folklore vénézuélien", "💀"), Triple("Pishtaco", "Folklore andin", "🗡️"),
            Triple("Humbaba", "Mésopotamie", "🌲"), Triple("Lamassu", "Mésopotamie", "🪽"),
            Triple("Lamashtu", "Mésopotamie", "👹"), Triple("Pazuzu", "Mésopotamie", "🌬️"),
            Triple("Ghul", "Traditions arabes", "🧟"), Triple("Nasnas", "Folklore arabe", "🧌"),
            Triple("Alicanto", "Traditions chiliennes", "✨"), Triple("Culebrón", "Folklore chilien", "🐍"),
            Triple("Pukwudgie", "Traditions wampanoag", "🧝"), Triple("Wendigo", "Traditions algonquiennes", "🦌"),
            Triple("Thunderbird", "Traditions de peuples autochtones d'Amérique du Nord", "🦅"),
            Triple("Uktena", "Traditions cherokee", "🐉"), Triple("Amarok", "Traditions inuit", "🐺"),
            Triple("Tizheruk", "Folklore inuit", "🦎"), Triple("Qalupalik", "Traditions inuit", "🌊"),
            Triple("Mishipeshu", "Traditions anishinaabe", "🐆")
        ),
        listOf(
            Triple("Nuckelavee", "Traditions orcadiennes", "🐎"), Triple("Each-Uisge", "Traditions écossaises", "🌊"),
            Triple("Dullahan", "Folklore irlandais", "💀"), Triple("Black Annis", "Folklore anglais", "🧙"),
            Triple("Barghest", "Folklore anglais", "🐕"), Triple("Cockatrice", "Europe médiévale", "🐓"),
            Triple("Lindworm", "Europe centrale", "🐉"), Triple("Tatzelwurm", "Alpes", "🦎"),
            Triple("Basilic", "Traditions européennes", "🐍"), Triple("Strigoi", "Folklore roumain", "🧛"),
            Triple("Mora", "Folklore slave", "🌙"), Triple("Leshy", "Traditions slaves", "🌳"),
            Triple("Domovoï", "Traditions slaves", "🏚️"), Triple("Rusalka", "Traditions slaves", "🧜"),
            Triple("Vodyanoï", "Traditions slaves", "🌊"), Triple("Zmey Gorynych", "Traditions slaves", "🐲"),
            Triple("Alp", "Folklore germanique", "👤"), Triple("Wolpertinger", "Folklore bavarois", "🦌"),
            Triple("Fossegrim", "Folklore scandinave", "🎻"), Triple("Huldra", "Folklore scandinave", "🌲"),
            Triple("Mare", "Folklore germanique", "🌑"), Triple("Krampus", "Folklore alpin", "👹"),
            Triple("Troll des montagnes", "Traditions scandinaves", "🗿"), Triple("Bäckahäst", "Folklore suédois", "🐴"),
            Triple("Myrmécoléon", "Bestiaires médiévaux", "🦂"), Triple("Caladrius", "Bestiaires médiévaux", "🕊️"),
            Triple("Tarasque", "Folklore provençal", "🐲"), Triple("Vouivre", "Folklore franc-comtois", "🐍"),
            Triple("Drac", "Folklore occitan", "🐉"), Triple("Gargouille", "Folklore français", "🗿")
        ),
        listOf(
            Triple("Bakunawa", "Traditions philippines", "🐲"), Triple("Manananggal", "Folklore philippin", "🦇"),
            Triple("Aswang", "Folklore philippin", "👹"), Triple("Tikbalang", "Folklore philippin", "🐎"),
            Triple("Pontianak", "Folklore malais", "👻"), Triple("Penanggalan", "Folklore malais", "🧛"),
            Triple("Orang Minyak", "Folklore malais", "🖤"), Triple("Toyol", "Folklore malais", "👶"),
            Triple("Barong Landung", "Traditions balinaises", "🎭"), Triple("Rangda", "Traditions balinaises", "👹"),
            Triple("Leyak", "Folklore balinais", "🦉"), Triple("Naga", "Traditions d'Asie du Sud et du Sud-Est", "🐉"),
            Triple("Garuda", "Traditions hindoues et bouddhiques", "🦅"), Triple("Makara", "Traditions indiennes", "🐊"),
            Triple("Vetala", "Folklore indien", "🧟"), Triple("Brahmarakshasa", "Folklore indien", "👹"),
            Triple("Pishacha", "Traditions indiennes", "👤"), Triple("Karkadann", "Folklore persan", "🦏"),
            Triple("Hadhayosh", "Traditions iraniennes", "🐂"), Triple("Div", "Folklore persan", "👹"),
            Triple("Shadhavar", "Folklore persan", "🦌"), Triple("Manticore royale", "Folklore persan", "🦂"),
            Triple("Al", "Folklore arménien", "🌬️"), Triple("Deev", "Folklore caucasien", "👹"),
            Triple("Abaasy", "Traditions sakha", "🧌"), Triple("Charybde", "Mythologie grecque", "🌊"),
            Triple("Scylla", "Mythologie grecque", "🐙"), Triple("Empousa", "Mythologie grecque", "🔥"),
            Triple("Lamia", "Mythologie grecque", "🐍"), Triple("Orthros", "Mythologie grecque", "🐕")
        )
    )
    val cycleNumber = ((day - 1).coerceAtLeast(0) / 30)
    val seasonIndex = cycleNumber % bestiarySeasons.size
    val dayInSeason = (day - 1).coerceAtLeast(0) % 30
    val monster = bestiarySeasons[seasonIndex][dayInSeason]
    val monsterName = monster.first
    val monsterCulture = monster.second
    val monsterSymbol = monster.third
    val isBoss = dayInSeason >= 24
    val bossLabel = if (isBoss) " • BOSS" else ""
    val rankLabel = if (dayInSeason < 6) "E" else if (dayInSeason < 13) "D" else if (dayInSeason < 20) "C" else if (dayInSeason < 25) "B" else "A"
    val evolution = when (playerXp) {
        in 0..499 -> "APPRENTI"
        in 500..1499 -> "COMBATTANT"
        in 1500..2999 -> "ÉVEILLÉ"
        in 3000..5999 -> "CHASSEUR"
        else -> "ÉLITE"
    }
    val weapon = when (playerXp) {
        in 0..499 -> "Poings • style de base"
        in 500..1499 -> "Lame d'entraînement"
        in 1500..2999 -> "Épée runique"
        in 3000..5999 -> "Lame du chasseur"
        else -> "Arme éveillée"
    }
    val skills = listOf(
        Pair("Frappe instinctive", 0),
        Pair("Garde du rempart", 500),
        Pair("Pas fantôme", 1500),
        Pair("Onde éveillée", 3000),
        Pair("Avatar ancestral", 6000)
    )
    var round by rememberSaveable(day) { mutableIntStateOf(0) }
    var monsterHp by rememberSaveable(day) { mutableIntStateOf(100) }
    var combatBonus by rememberSaveable(day) { mutableIntStateOf(0) }
    var combatLog by rememberSaveable(day) { mutableStateOf("Le monstre entre dans l'arène. Choisis ta tactique.") }
    var chosenAction by rememberSaveable(day) { mutableStateOf("En attente") }
    val transition = rememberInfiniteTransition(label = "battle_aura")
    val aura by transition.animateFloat(0.90f, 1.08f, infiniteRepeatable(tween(720), RepeatMode.Reverse), label = "aura")
    val enemyShift by animateFloatAsState(targetValue = if (round % 2 == 0) 7f else -7f, animationSpec = tween(260), label = "enemy_shift")
    val playerLunge by animateFloatAsState(targetValue = if (round % 2 == 1) 26f else 0f, animationSpec = tween(300), label = "player_lunge")
    val monsterRecoil by animateFloatAsState(targetValue = if (round % 2 == 1) -18f else 0f, animationSpec = tween(300), label = "monster_recoil")
    val phaseLabel = "PHASE " + (round + 1) + " / 3 • COMBAT HYBRIDE"
    val hpLabel = monsterHp.toString() + " / 100"
    val reward = 30 + combatBonus + if (isBoss) 25 else 0
    val haptic = LocalHapticFeedback.current
    val seasonalEnemyTint = listOf(Color(0xFF704052), Color(0xFF4E665A), Color(0xFF62508A), Color(0xFF80613E))[seasonIndex]
    val gearTier = when (playerXp) { in 0..499 -> 1; in 500..1499 -> 2; in 1500..2999 -> 3; in 3000..5999 -> 4; else -> 5 }
    val gearLabel = listOf("Équipement du novice", "Épaulières renforcées", "Armure runique", "Armure du chasseur", "Panoplie éveillée")[gearTier - 1]
    var heroModelNode by remember { mutableStateOf<ModelNode?>(null) }
    var enemyModelNode by remember { mutableStateOf<ModelNode?>(null) }

    LaunchedEffect(chosenAction, round, heroModelNode, enemyModelNode) {
        heroModelNode?.let { node ->
            node.playingAnimations.clear()
            val clip = when {
                round >= 3 -> "Hero Victory"
                chosenAction == "Attaque" -> "Hero Attack"
                chosenAction == "Parade" -> "Hero Parry"
                chosenAction == "Pouvoir" -> "Hero Power"
                chosenAction == "Esquive" -> "Hero Dodge"
                else -> "Hero Idle"
            }
            node.playAnimation(clip, loop = clip == "Hero Idle")
        }
        enemyModelNode?.let { node ->
            node.playingAnimations.clear()
            val clip = when {
                round >= 3 -> "Brute Defeat"
                round == 0 && isBoss -> "Brute Roar"
                round == 0 -> "Brute Idle"
                chosenAction == "Parade" -> "Brute Attack"
                else -> "Brute Hit"
            }
            node.playAnimation(clip, loop = clip == "Brute Idle")
        }
        if (round in 0..2) {
            delay(900)
            heroModelNode?.let { it.playingAnimations.clear(); it.playAnimation("Hero Idle") }
            enemyModelNode?.let { it.playingAnimations.clear(); it.playAnimation("Brute Idle") }
        }
    }

    Dialog(onDismissRequest = {}) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1327))
        ) {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 680.dp).verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("AWAKENING • BESTIAIRE SAISONNIER", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("SAISON ${seasonIndex + 1} • JOUR ${dayInSeason + 1} / 30", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                    val engine = rememberEngine()
                    val materialLoader = rememberMaterialLoader(engine)
                    val modelLoader = rememberModelLoader(engine)
                    val heroModel = rememberModelInstance(modelLoader, "models/awakening_hero.glb")
                    val enemyModel = rememberModelInstance(modelLoader, "models/mythic_brute.glb")
                    val gearMaterial = remember(materialLoader, gearTier) {
                        val color = when (gearTier) {
                            1 -> Color(0xFF75533C)
                            2 -> Color(0xFF8A9AB5)
                            3 -> Color(0xFF42BDEB)
                            4 -> Color(0xFF9B7BFF)
                            else -> Color(0xFFFFD166)
                        }
                        materialLoader.createColorInstance(color, metallic = 0.82f, roughness = 0.24f)
                    }
                    val floorMaterial = remember(materialLoader) {
                        materialLoader.createColorInstance(Color(0xFF101827), metallic = 0.18f, roughness = 0.82f)
                    }
                    val stoneMaterial = remember(materialLoader) {
                        materialLoader.createColorInstance(Color(0xFF35415B), metallic = 0.28f, roughness = 0.72f)
                    }
                    val trimMaterial = remember(materialLoader) {
                        materialLoader.createColorInstance(Color(0xFF8A78C8), metallic = 0.62f, roughness = 0.34f)
                    }
                    SceneView(
                        modifier = Modifier.fillMaxSize(),
                        engine = engine,
                        materialLoader = materialLoader,
                        modelLoader = modelLoader,
                        cameraManipulator = rememberCameraManipulator(orbitRadius = 6.4f),
                        mainLightNode = rememberMainLightNode(engine) { intensity = 42_000f }
                    ) {
                        // Sol et estrade circulaire de l'arène.
                        PlaneNode(size = Size(x = 9f, z = 9f), materialInstance = floorMaterial, position = Position(y = -0.22f))
                        CylinderNode(radius = 2.35f, height = 0.18f, materialInstance = stoneMaterial, position = Position(y = -0.12f))
                        CylinderNode(radius = 2.18f * aura, height = 0.035f, materialInstance = trimMaterial, position = Position(y = -0.015f))
                        CylinderNode(radius = 1.98f, height = 0.025f, materialInstance = floorMaterial, position = Position(y = 0.012f))

                        // Colonnes et arche monumentale en arrière-plan.
                        listOf(-2.55f, 2.55f).forEach { x ->
                            CylinderNode(radius = 0.16f, height = 2.35f, materialInstance = stoneMaterial, position = Position(x = x, y = 1.0f, z = -1.35f))
                            CylinderNode(radius = 0.23f, height = 0.14f, materialInstance = trimMaterial, position = Position(x = x, y = 2.18f, z = -1.35f))
                            CubeNode(size = Size(x = 0.72f, y = 0.18f, z = 0.28f), materialInstance = trimMaterial, position = Position(x = x, y = 2.28f, z = -1.35f))
                        }
                        CubeNode(size = Size(x = 5.25f, y = 0.22f, z = 0.3f), materialInstance = stoneMaterial, position = Position(y = 2.32f, z = -1.35f))
                        CubeNode(size = Size(x = 0.12f, y = 2.0f, z = 0.12f), materialInstance = trimMaterial, position = Position(y = 1.1f, z = -1.18f))

                        // Modèles GLB avec skinning squelettique : os, poids, matériaux PBR et animation glTF.
                        heroModel?.let { model ->
                            ModelNode(
                                modelInstance = model,
                                scaleToUnits = 1.72f,
                                position = Position(x = -0.95f + playerLunge / 100f, y = 0f, z = 0.05f),
                                autoAnimate = false,
                                apply = { heroModelNode = this }
                            )
                        }
                        enemyModel?.let { model ->
                            ModelNode(
                                modelInstance = model,
                                scaleToUnits = 1.92f,
                                position = Position(x = 1.05f + enemyShift / 100f, y = 0f, z = -0.05f + monsterRecoil / 100f),
                                autoAnimate = false,
                                apply = { enemyModelNode = this }
                            )
                        }

                        // Équipement visuel évolutif : les pièces se débloquent avec l'XP du joueur.
                        if (gearTier >= 2) {
                            CubeNode(size = Size(x = 0.27f, y = 0.16f, z = 0.30f), materialInstance = gearMaterial, position = Position(x = -1.17f, y = 1.12f, z = 0.10f))
                            CubeNode(size = Size(x = 0.27f, y = 0.16f, z = 0.30f), materialInstance = gearMaterial, position = Position(x = -0.73f, y = 1.12f, z = 0.10f))
                        }
                        if (gearTier >= 3) {
                            CubeNode(size = Size(x = 0.34f, y = 0.25f, z = 0.09f), materialInstance = gearMaterial, position = Position(x = -0.95f, y = 0.99f, z = 0.24f))
                        }
                        if (gearTier >= 4) {
                            CylinderNode(radius = 0.48f, height = 0.035f, materialInstance = gearMaterial, position = Position(x = -0.95f, y = 0.04f, z = 0.05f))
                        }
                        if (gearTier >= 5) {
                            CubeNode(size = Size(x = 0.08f, y = 0.30f, z = 0.08f), materialInstance = gearMaterial, position = Position(x = -0.95f, y = 1.62f, z = 0.05f))
                            CubeNode(size = Size(x = 0.18f, y = 0.07f, z = 0.10f), materialInstance = gearMaterial, position = Position(x = -0.95f, y = 1.48f, z = 0.08f))
                        }
                    }
                    Column(Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 10.dp)) {
                        Text("ARÈNE 3D • FILAMENT", color = Blue, fontSize = 8.sp, fontWeight = FontWeight.Black)
                        Text(if (isBoss) "BOSS MYTHIQUE" else "MENACE", color = Color(0xFFFF9AAB), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                    if (round > 0) {
                        Text(
                            when (chosenAction) { "Attaque" -> "IMPACT"; "Parade" -> "CONTRE"; "Pouvoir" -> "ÉVEIL"; else -> "✨" },
                            modifier = Modifier.align(Alignment.Center),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Text(monsterSymbol, modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp), fontSize = 15.sp)
                }
                Text(monsterName, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                Text(monsterCulture.uppercase() + " • RANG " + rankLabel + bossLabel, color = Purple, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("Chaque tradition apporte ses propres légendes et créatures à l'arène.", color = Muted, fontSize = 10.sp)
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("VITALITÉ ENNEMIE", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(hpLabel, color = Color(0xFFFF8888), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = { monsterHp / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Color(0xFFFF6868), trackColor = Color(0xFF392B3A))
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF172744)), shape = RoundedCornerShape(16.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("ACTIONS DE COMBAT", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                        Text("ATTAQUER • dégâts directs pour affaiblir rapidement l'ennemi.", color = Color.White, fontSize = 10.sp)
                        Text("PARER • bloque l'assaut et réalise une contre-attaque plus tactique.", color = Color.White, fontSize = 10.sp)
                        Text("POUVOIR • libère une attaque énergétique, plus puissante selon ton évolution.", color = Color.White, fontSize = 10.sp)
                Text("ESQUIVER • évite l’assaut et repositionne ton combattant.", color = Color.White, fontSize = 10.sp)
                    }
                }
                Text(if (round < 3) phaseLabel else "COMBAT TERMINÉ", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(combatLog, color = Color.White, fontSize = 11.sp)
                if (round < 3) {
                    Text("Choisis ton action", color = Muted, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilledTonalButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            monsterHp = (monsterHp - if (playerXp >= 3000) 40 else 32).coerceAtLeast(0)
                            combatBonus += 4
                            chosenAction = "Attaque"
                            combatLog = "Tu avances et frappes. L'impact fait reculer " + monsterName + "."
                            round += 1
                        }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(3.dp)) { Text("ATTAQUER", fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                        FilledTonalButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            monsterHp = (monsterHp - 25).coerceAtLeast(0)
                            combatBonus += 7
                            chosenAction = "Parade"
                            combatLog = "Tu bloques l'assaut et contre-attaques avec précision."
                            round += 1
                        }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(3.dp)) { Text("PARER", fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                        FilledTonalButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            monsterHp = (monsterHp - if (playerXp >= 1500) 48 else 38).coerceAtLeast(0)
                            combatBonus += 9
                            chosenAction = "Pouvoir"
                            combatLog = "Une onde d'énergie jaillit de ton combattant et frappe l'ennemi."
                            round += 1
                        }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(3.dp)) { Text("POUVOIR", fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                        FilledTonalButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            monsterHp = (monsterHp - 18).coerceAtLeast(0)
                            combatBonus += 8
                            chosenAction = "Esquive"
                            combatLog = "Tu évites la charge de " + monsterName + " et te replaces pour la prochaine attaque."
                            round += 1
                        }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(3.dp)) { Text("ESQUIVER", fontSize = 8.sp, fontWeight = FontWeight.Bold) }
                    }
                    Text("Dernière action : $chosenAction", color = Muted, fontSize = 9.sp)
                } else {
                    Text("VICTOIRE • " + monsterName + " est vaincu !", color = Color(0xFFFFD166), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    FilledTonalButton(onClick = { onVictory(reward) }, modifier = Modifier.fillMaxWidth()) {
                        Text("RÉCUPÉRER LE BUTIN • +$reward XP", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF14233E)), shape = RoundedCornerShape(15.dp)) {
                    Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(56.dp).background(Color(0xFF243B5D), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                            Text("🛡️", fontSize = 29.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("TON COMBATTANT • NIVEAU " + (playerXp / 500 + 1), color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(evolution + " éveillé", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Équipement : $weapon", color = Muted, fontSize = 10.sp)
                            Text("Apparence : $gearLabel", color = Purple, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101D34)), shape = RoundedCornerShape(13.dp)) {
                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("ARBRE D'ÉVOLUTION", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        skills.forEach { skill ->
                            val unlocked = playerXp >= skill.second
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(if (unlocked) "◆" else "◇", color = if (unlocked) Blue else Muted, fontSize = 12.sp)
                                Spacer(Modifier.width(7.dp))
                                Text(skill.first, color = if (unlocked) Color.White else Muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                                Text(if (unlocked) "DÉBLOQUÉ" else skill.second.toString() + " XP", color = if (unlocked) Blue else Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Text("Aucune défaite ne retire d'XP et aucun exercice supplémentaire n'est imposé. Les références mythologiques seront documentées et respectées.", color = Muted, fontSize = 9.sp)
            }
        }
    }
}
