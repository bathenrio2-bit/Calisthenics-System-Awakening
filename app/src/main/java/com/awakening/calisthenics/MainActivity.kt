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
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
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
                        battleDay = completedSessions + 1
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
    val monsters = listOf(
        "Minotaure des ruines|BÊTE MYTHIQUE • RANG E|Une créature massive garde les portes de l’arène.",
        "Cerbère cendré|GARDIEN INFERNAL • RANG E|Trois gueules grondent dans les flammes.",
        "Méduse d’obsidienne|GORGONE • RANG E|Son regard pétrifie ceux qui hésitent.",
        "Cyclope des montagnes|GÉANT • RANG E|Un colosse approche, son marteau traçant des sillons.",
        "Sphinx des sables|ÉNIGME VIVANTE • RANG E|Le gardien jauge ta détermination.",
        "Hydre des marais|MONSTRE ANCESTRAL • RANG D|Ses têtes se dressent au-dessus des eaux noires.",
        "Loup Fenrir|PRÉDATEUR • RANG D|Un hurlement fend le silence de l’arène.",
        "Basilic royal|REPTILE ANCESTRAL • RANG D|Ses écailles reflètent une lueur toxique.",
        "Golem runique|CONSTRUCT • RANG D|Les runes de pierre s’illuminent une à une.",
        "Harpie des tempêtes|CHASSEUSE CÉLESTE • RANG D|Des ailes sombres plongent depuis les hauteurs.",
        "Griffon d’acier|BÊTE CÉLESTE • RANG D|Serres et bec brillent comme des lames.",
        "Spectre du tombeau|ESPRIT • RANG D|Une silhouette froide traverse le brouillard.",
        "Troll des cavernes|GÉANT • RANG C|La terre tremble sous ses pas.",
        "Manticoresang|CHASSEUR • RANG C|Sa queue venimeuse fouette l’air.",
        "Vampire ancien|SEIGNEUR NOCTURNE • RANG C|Une cape se déploie dans l’obscurité.",
        "Dragonnet volcanique|DRACONIQUE • RANG C|Des braises s’échappent de ses écailles.",
        "Kraken abyssal|TITAN MARIN • RANG C|Des tentacules surgissent d’un océan spectral.",
        "Dullahan sans tête|CHEVALIER MAUDIT • RANG C|Un cavalier noir barre la route.",
        "Chimère des cimes|HYBRIDE • RANG B|Trois instincts féroces ne font qu’un.",
        "Oni écarlate|DÉMON • RANG B|Son armure craque sous une énergie rouge.",
        "Liche des rois|ARCHIMAGE • RANG B|Des glyphes interdits tournent autour du trône.",
        "Phénix obscur|OISEAU IMMORTEL • RANG B|Des cendres renaît une flamme noire.",
        "Colosse de givre|TITAN • RANG B|Le froid envahit toute l’arène.",
        "Dragon des abysses|DRACONIQUE • RANG A|Une présence immense ouvre les yeux.",
        "Jörmungand|SERPENT-MONDE • RANG A|Son corps enlace les piliers de l’arène.",
        "Titan de cendre|TITAN ANCESTRAL • RANG A|Un ancien pouvoir se réveille sous la roche.",
        "Roi des spectres|SEIGNEUR DES OMBRES • RANG A|Les ombres s’inclinent devant leur souverain.",
        "Léviathan|FLÉAU PRIMORDIAL • RANG A|La voûte céleste semble se fissurer.",
        "Dragon primordial|BOSS ANCESTRAL • RANG S|Une aura écrasante emplit l’arène.",
        "Dévoreur d’étoiles|BOSS FINAL • RANG S|La dernière épreuve de ce cycle se tient devant toi."
    )
    val monster = monsters[(day - 1).mod(monsters.size)].split("|")
    val evolution = when (playerXp) {
        in 0..499 -> "APPRENTI • ARMES : AUCUNE"
        in 500..1499 -> "COMBATTANT • LAME D’ENTRAÎNEMENT"
        in 1500..2999 -> "ÉVEILLÉ • LAME RUNIQUE"
        in 3000..5999 -> "CHASSEUR • ÉPÉE DE CHASSEUR"
        else -> "ÉLITE • ARME ÉVEILLÉE"
    }
    var round by rememberSaveable(day) { mutableIntStateOf(0) }
    var monsterHp by rememberSaveable(day) { mutableIntStateOf(100) }
    var combatBonus by rememberSaveable(day) { mutableIntStateOf(0) }
    var combatLog by rememberSaveable(day) { mutableStateOf("Choisis ta première action. Le système adaptera le déroulement à ton style.") }
    var lastAction by rememberSaveable(day) { mutableStateOf("Aucune action engagée") }
    val glow = rememberInfiniteTransition(label = "arena")
    val pulse by glow.animateFloat(0.94f, 1.04f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "arena_pulse")

    Dialog(onDismissRequest = {}) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0B1428))
        ) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("AWAKENING SYSTEM • ARÈNE", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("JOUR $day", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Box(
                    Modifier.fillMaxWidth().height(116.dp).background(Color(0xFF17233C), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (round >= 3) "✦" else "♞", color = if (round >= 3) Color(0xFFFFD166) else Purple, fontSize = 68.sp, modifier = Modifier.graphicsLayer(scaleX = pulse, scaleY = pulse))
                }
                Text(monster[0], color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                Text(monster[1], color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text(monster[2], color = Muted, fontSize = 12.sp)
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PV DU MONSTRE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("$monsterHp / 100", color = Color(0xFFFF8B8B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = { monsterHp / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp), color = Color(0xFFFF6868), trackColor = Color(0xFF392B3A))
                }
                Surface(color = Color(0xFF172744), shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("ÉVOLUTION DU COMBATTANT", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(evolution, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text("PHASE ${minOf(round + 1, 3)} / 3  •  COMBAT HYBRIDE", color = Blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(combatLog, color = Color.White, fontSize = 12.sp)
                if (round < 3) {
                    Text("Quelle action choisis-tu ?", color = Muted, fontSize = 11.sp)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        FilledTonalButton(
                            onClick = {
                                val damage = if (round == 2) monsterHp else 32
                                monsterHp = (monsterHp - damage).coerceAtLeast(0)
                                combatBonus += 4
                                lastAction = "Frappe"
                                combatLog = if (round == 2) "Coup décisif ! Le monstre s’effondre." else "Tu attaques avec détermination. Le monstre recule et prépare sa riposte."
                                round += 1
                                if (round == 3) onVictory(30 + combatBonus)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF263B59))
                        ) { Text("ATTAQUER", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                        FilledTonalButton(
                            onClick = {
                                val damage = if (round == 2) monsterHp else 25
                                monsterHp = (monsterHp - damage).coerceAtLeast(0)
                                combatBonus += 7
                                lastAction = "Parade"
                                combatLog = if (round == 2) "Tu détournes sa dernière attaque et ripostes. Victoire !" else "Tu anticipes le mouvement ennemi et contre-attaques."
                                round += 1
                                if (round == 3) onVictory(30 + combatBonus)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF263B59))
                        ) { Text("PARER", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                        FilledTonalButton(
                            onClick = {
                                val damage = if (round == 2) monsterHp else 42
                                monsterHp = (monsterHp - damage).coerceAtLeast(0)
                                combatBonus += 9
                                lastAction = "Technique"
                                combatLog = if (round == 2) "Ta technique éveillée libère toute sa puissance. Victoire !" else "Une technique spéciale frappe le monstre de plein fouet."
                                round += 1
                                if (round == 3) onVictory(30 + combatBonus)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF3B2D60))
                        ) { Text("POUVOIR", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    }
                    Text("Action précédente : $lastAction", color = Muted, fontSize = 10.sp)
                } else {
                    Text("VICTOIRE • +${30 + combatBonus} XP DE COMBAT", color = Color(0xFFFFD166), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                    FilledTonalButton(onClick = { onVictory(30 + combatBonus) }, modifier = Modifier.fillMaxWidth()) {
                        Text("RÉCUPÉRER LE BUTIN", fontWeight = FontWeight.Bold)
                    }
                }
                Text("Le combat est une récompense ludique : aucune défaite ne retire d’XP ni ne demande d’effort physique supplémentaire.", color = Muted, fontSize = 10.sp)
            }
        }
    }
}
