package com.awakening.calisthenics

import android.os.Bundle
import android.content.Context
import android.content.pm.ActivityInfo
import android.view.MotionEvent
import android.graphics.BitmapFactory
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
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import com.google.android.filament.Engine
import com.google.android.filament.Texture
import java.nio.ByteBuffer
import io.github.sceneview.SceneView
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Size
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.material.setTexture
import io.github.sceneview.material.setParameter
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.CylinderNode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal val Night = Color(0xFF080D1B)
internal val Panel = Color(0xFF111B31)
internal val Blue = Color(0xFF48C8FF)
internal val Purple = Color(0xFF9B7BFF)
internal val Muted = Color(0xFF9AAAC5)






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
            var showTowers by rememberSaveable { mutableStateOf(false) }
            var selectedTowerId by rememberSaveable { mutableStateOf("") }
            var selectedTowerFloor by rememberSaveable { mutableIntStateOf(1) }
            var towerProgress by rememberSaveable { mutableStateOf(prefs.getString("tower_progress", "") ?: "") }
            var divineSeals by rememberSaveable { mutableStateOf(prefs.getString("divine_seals", "") ?: "") }
            var battleDay by rememberSaveable { mutableIntStateOf(prefs.getInt("completed_sessions", 0) + 1) }
            var bestiaryStartDate by rememberSaveable { mutableStateOf(prefs.getString("bestiary_cycle_start", null)) }
            var completedSessions by rememberSaveable { mutableIntStateOf(prefs.getInt("completed_sessions", 0)) }
            var totalPushups by rememberSaveable { mutableIntStateOf(prefs.getInt("performance_pushups", 0)) }
            var totalSquats by rememberSaveable { mutableIntStateOf(prefs.getInt("performance_squats", 0)) }
            var totalPlankSeconds by rememberSaveable { mutableIntStateOf(prefs.getInt("performance_plank_seconds", 0)) }
            var totalMobilityMinutes by rememberSaveable { mutableIntStateOf(prefs.getInt("performance_mobility_minutes", 0)) }
            var lastPerformanceDate by rememberSaveable { mutableStateOf(prefs.getString("performance_last_date", "") ?: "") }
            var performanceHistory by rememberSaveable { mutableStateOf(prefs.getString("performance_history", "") ?: "") }
            var rewardTitle by rememberSaveable { mutableStateOf("") }
            var rewardBody by rememberSaveable { mutableStateOf("") }
            var rewardXp by rememberSaveable { mutableIntStateOf(0) }
            var rewardKind by rememberSaveable { mutableStateOf("quest") }
            var cinematicsEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("cinematics_enabled", true)) }
            var soundEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("sound_enabled", true)) }
            var mythicMusicEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("mythic_music_enabled", true)) }
            var playerClass by rememberSaveable { mutableStateOf(prefs.getString("player_class", "") ?: "") }
            var mythicRelics by rememberSaveable { mutableStateOf(prefs.getString("mythic_relics", "") ?: "") }
            var equippedRelic by rememberSaveable { mutableStateOf(prefs.getString("equipped_mythic_relic", "") ?: "") }
            var relicMastery by rememberSaveable { mutableStateOf(prefs.getString("relic_mastery", "") ?: "") }
            var bossCodex by rememberSaveable { mutableStateOf(prefs.getString("boss_codex", "") ?: "") }
            var attributeStrength by rememberSaveable { mutableIntStateOf(prefs.getInt("attribute_strength", 0)) }
            var attributeEndurance by rememberSaveable { mutableIntStateOf(prefs.getInt("attribute_endurance", 0)) }
            var attributeAgility by rememberSaveable { mutableIntStateOf(prefs.getInt("attribute_agility", 0)) }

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
                completedSessions = completedSessions,
                totalPushups = totalPushups,
                totalSquats = totalSquats,
                totalPlankSeconds = totalPlankSeconds,
                totalMobilityMinutes = totalMobilityMinutes,
                lastPerformanceDate = lastPerformanceDate,
                performanceHistory = performanceHistory,
                playerClass = playerClass,
                mythicRelics = mythicRelics,
                equippedRelic = equippedRelic,
                relicMastery = relicMastery,
                bossCodex = bossCodex,
                attributeStrength = attributeStrength,
                attributeEndurance = attributeEndurance,
                attributeAgility = attributeAgility,
                onAllocateAttribute = { attribute ->
                    val level = playerProgression(totalXp).level
                    val remaining = earnedAttributePoints(level) - attributeStrength - attributeEndurance - attributeAgility
                    val currentValue = when (attribute) {
                        CharacterAttribute.STRENGTH -> attributeStrength
                        CharacterAttribute.ENDURANCE -> attributeEndurance
                        CharacterAttribute.AGILITY -> attributeAgility
                    }
                    if (remaining > 0 && currentValue < 20) {
                        when (attribute) {
                            CharacterAttribute.STRENGTH -> attributeStrength += 1
                            CharacterAttribute.ENDURANCE -> attributeEndurance += 1
                            CharacterAttribute.AGILITY -> attributeAgility += 1
                        }
                        prefs.edit().putInt("attribute_strength", attributeStrength)
                            .putInt("attribute_endurance", attributeEndurance)
                            .putInt("attribute_agility", attributeAgility).apply()
                    }
                },
                showTowers = showTowers,
                selectedTowerId = selectedTowerId,
                selectedTowerFloor = selectedTowerFloor,
                towerProgress = towerProgress,
                divineSeals = divineSeals,
                onOpenTowers = { showTowers = true },
                onCloseTowers = { showTowers = false },
                onEnterTower = { towerId, floor -> selectedTowerId = towerId; selectedTowerFloor = floor; showTowers = false; showBattle = true; showReward = false },
                onSavePerformance = { pushups, squats, plankSeconds, mobilityMinutes ->
                    if (lastPerformanceDate == today.toString()) {
                        message = "Tes performances du jour sont déjà enregistrées."
                    } else {
                        totalPushups += pushups
                        totalSquats += squats
                        totalPlankSeconds += plankSeconds
                        totalMobilityMinutes += mobilityMinutes
                        lastPerformanceDate = today.toString()
                        performanceHistory = (performanceHistory.split("|").filter { it.isNotBlank() } +
                            "${today},${pushups},${squats},${plankSeconds},${mobilityMinutes}")
                            .takeLast(30).joinToString("|")
                        prefs.edit()
                            .putInt("performance_pushups", totalPushups)
                            .putInt("performance_squats", totalSquats)
                            .putInt("performance_plank_seconds", totalPlankSeconds)
                            .putInt("performance_mobility_minutes", totalMobilityMinutes)
                            .putString("performance_last_date", lastPerformanceDate)
                            .putString("performance_history", performanceHistory)
                            .apply()
                        message = "Performances enregistrées : tes caractéristiques physiques sont actualisées."
                    }
                },
                onEquipRelic = { relic -> equippedRelic = relic; prefs.edit().putString("equipped_mythic_relic", relic).apply() },
                onClassSelected = { chosen -> playerClass = chosen; prefs.edit().putString("player_class", chosen).apply() },
                onBattleVictory = { gainedXp, relicName, bossName ->
                    val previousBossWins = if (bossName.isNotBlank()) bossCodexEntries(bossCodex).firstOrNull { it.first == bossName }?.second ?: 0 else 0
                    var towerBonusXp = 0
                    var towerRewardMessage = ""
                    if (selectedTowerId.isNotBlank()) {
                        val key = "$selectedTowerId:$selectedTowerFloor"
                        val previousFloorWins = towerWins(towerProgress, selectedTowerId, selectedTowerFloor)
                        val updated = previousFloorWins + 1
                        val entries = towerProgress.split("|").filter { it.contains("=") && it.substringBefore("=") != key }
                        towerProgress = (entries + "$key=$updated").joinToString("|")
                        prefs.edit().putString("tower_progress", towerProgress).apply()
                        if (previousFloorWins == 0) {
                            towerBonusXp += 60
                            towerRewardMessage = " Premier triomphe à cet étage : +60 XP."
                            if (selectedTowerFloor == 12) {
                                val towerTitle = mythicTowers.firstOrNull { it.id == selectedTowerId }?.name ?: "Tour mythique"
                                val sealEntries = divineSeals.split("|").filter { it.isNotBlank() }.toMutableSet()
                                if (sealEntries.add(selectedTowerId)) {
                                    divineSeals = sealEntries.joinToString("|")
                                    prefs.edit().putString("divine_seals", divineSeals).apply()
                                    towerBonusXp += 150
                                    towerRewardMessage += " SCEAU DIVIN OBTENU : $towerTitle (+150 XP)."
                                    if (sealEntries.size == mythicTowers.size) {
                                        towerBonusXp += 1500
                                        towerRewardMessage += " PANTHÉON ABSOLU ! Les 12 sceaux sont réunis : +1500 XP."
                                    }
                                }
                            }
                        }
                        val clearedBefore = towerClearedFloors(towerProgress, selectedTowerId)
                        if (clearedBefore == 12 && previousFloorWins == 0) {
                            towerBonusXp += 500
                            towerRewardMessage += " TOUR CONQUISE ! Récompense de panthéon : +500 XP."
                        }
                    }
                    val bountyPercent = bossBountyPercent(previousBossWins)
                    val bountyXp = if (bossName.isNotBlank()) gainedXp * bountyPercent / 100 else 0
                    val totalBattleXp = gainedXp + bountyXp + towerBonusXp
                    totalXp += totalBattleXp
                    if (relicName.isNotBlank() && !mythicRelics.split("|").contains(relicName)) {
                        mythicRelics = listOf(mythicRelics, relicName).filter { it.isNotBlank() }.joinToString("|")
                        prefs.edit().putString("mythic_relics", mythicRelics).apply()
                    }
                    val masteryGain = if (relicName.isNotBlank() && equippedRelic.isNotBlank()) 1 else 0
                    if (masteryGain > 0) {
                        val updatedPoints = relicMasteryPoints(relicMastery, equippedRelic) + masteryGain
                        val entries = relicMastery.split("|").filter { it.contains("=") && it.substringBefore("=") != equippedRelic }
                        relicMastery = (entries + "$equippedRelic=$updatedPoints").joinToString("|")
                        prefs.edit().putString("relic_mastery", relicMastery).apply()
                    }
                    rewardXp += totalBattleXp
                    if (bossName.isNotBlank()) {
                        val entries = bossCodexEntries(bossCodex).toMutableList()
                        entries.removeAll { it.first == bossName }
                        entries.add(bossName to (previousBossWins + 1))
                        bossCodex = entries.joinToString("|") { "${it.first}=${it.second}" }
                        prefs.edit().putString("boss_codex", bossCodex).apply()
                    }
                    rewardTitle = "MONSTRE VAINCU"
                    val bountyMessage = if (bountyXp > 0) " Contrat de chasse : +$bountyXp XP supplémentaires (prime +$bountyPercent %)." else if (bossName.isNotBlank()) " Contrat de chasse enregistré : prochaine prime débloquée après 3 victoires contre ce boss." else ""
                    rewardBody = if (relicName.isNotBlank()) "Boss vaincu ! Tu as découvert : $relicName. Cette relique mythique est conservée dans ta collection. ${if (masteryGain > 0) "Ta relique équipée gagne 1 point de maîtrise." else "Équipe une relique pour faire progresser son pouvoir lors de tes prochaines victoires contre un boss."}$bountyMessage$towerRewardMessage Ton butin et ton expérience sont sauvegardés." else "Le combat est remporté. Ton équipement et tes pouvoirs continueront d’évoluer avec ton expérience.$bountyMessage$towerRewardMessage"
                    saveProgress()
                    showBattle = false
                    showReward = cinematicsEnabled
                },
                cinematicsEnabled = cinematicsEnabled,
                soundEnabled = soundEnabled,
                mythicMusicEnabled = mythicMusicEnabled,
                onMythicMusicEnabledChange = { mythicMusicEnabled = it; prefs.edit().putBoolean("mythic_music_enabled", it).apply() },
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
                        selectedTowerId = ""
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
    showBattle: Boolean, battleDay: Int, completedSessions: Int,
    totalPushups: Int, totalSquats: Int, totalPlankSeconds: Int, totalMobilityMinutes: Int, lastPerformanceDate: String, performanceHistory: String,
    playerClass: String, mythicRelics: String, equippedRelic: String, relicMastery: String, bossCodex: String,
    attributeStrength: Int, attributeEndurance: Int, attributeAgility: Int, onAllocateAttribute: (CharacterAttribute) -> Unit,
    showTowers: Boolean, selectedTowerId: String, selectedTowerFloor: Int, towerProgress: String, divineSeals: String, onOpenTowers: () -> Unit, onCloseTowers: () -> Unit, onEnterTower: (String, Int) -> Unit, onEquipRelic: (String) -> Unit, onClassSelected: (String) -> Unit, onBattleVictory: (Int, String, String) -> Unit,
    cinematicsEnabled: Boolean, soundEnabled: Boolean, mythicMusicEnabled: Boolean,
    onMythicMusicEnabledChange: (Boolean) -> Unit,
    onCinematicsEnabledChange: (Boolean) -> Unit, onSoundEnabledChange: (Boolean) -> Unit,
    onSavePerformance: (Int, Int, Int, Int) -> Unit,
    showReward: Boolean, onDismissReward: () -> Unit, onComplete: () -> Unit
) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Blue, secondary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        var showPerformanceDialog by rememberSaveable { mutableStateOf(false) }
        var showBestiaryDialog by rememberSaveable { mutableStateOf(false) }
        val adaptiveTargets = remember(performanceHistory) { adaptiveWorkoutTargets(performanceHistory) }
        var showPerformanceHistory by rememberSaveable { mutableStateOf(false) }
        var selectedTab by rememberSaveable { mutableStateOf(0) }
        Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Night),
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                val pageTitle = when (selectedTab) {
                    0 -> "LE SANCTUAIRE"
                    1 -> "LA VOIE DE L'EFFORT"
                    2 -> "L'ARSENAL DES ÉVEILLÉS"
                    3 -> "LES TOURS MYTHIQUES"
                    else -> "L'HÉRITAGE"
                }
                val pageSubtitle = when (selectedTab) {
                    0 -> "Ton aventure prend forme ici."
                    1 -> "Chaque répétition forge ta progression."
                    2 -> "Affûte ton corps et équipe tes reliques."
                    3 -> "Affronte les épreuves et grave ta légende."
                    else -> "Tes exploits deviennent ton histoire."
                }
                val pageGlyph = when (selectedTab) {
                    0 -> "⌂"
                    1 -> "⚒"
                    2 -> "✦"
                    3 -> "♜"
                    else -> "♛"
                }
                val pageTint = when (selectedTab) {
                    0 -> Color(0xFF8FD6E8)
                    1 -> Color(0xFFFFB45C)
                    2 -> Color(0xFFB88CFF)
                    3 -> Color(0xFF68D6C7)
                    else -> Color(0xFFD8BC86)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        Modifier.fillMaxWidth().background(
                            Brush.linearGradient(
                                listOf(Color(0xFF17243A), Color(0xFF101522), pageTint.copy(alpha = 0.16f))
                            )
                        ).border(1.dp, pageTint.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
                            .padding(horizontal = 18.dp, vertical = 17.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(
                                Modifier.size(48.dp).background(pageTint.copy(alpha = 0.13f), RoundedCornerShape(15.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(pageGlyph, color = pageTint, fontSize = 25.sp, fontWeight = FontWeight.Black)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(pageTitle, color = pageTint, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                                Text(pageSubtitle, color = Color(0xFFD2D8E2), fontSize = 12.sp)
                            }
                            Text("0${selectedTab + 1}", color = pageTint.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (selectedTab == 0) {
item {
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
            }
            if (selectedTab == 1) {
item {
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
                            onClick = { showPerformanceDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = lastPerformanceDate != LocalDate.now().toString(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8FD6E8))
                        ) {
                            Text(if (lastPerformanceDate == LocalDate.now().toString()) "PERFORMANCES DU JOUR ENREGISTRÉES" else "SAISIR MES PERFORMANCES RÉELLES", fontWeight = FontWeight.Bold)
                        }
                        Text("Total enregistré : $totalPushups pompes • $totalSquats squats • ${totalPlankSeconds}s gainage • ${totalMobilityMinutes} min mobilité", color = Muted, fontSize = 10.sp)
                        OutlinedButton(onClick = { showPerformanceHistory = true }, modifier = Modifier.fillMaxWidth(), enabled = performanceHistory.isNotBlank()) {
                            Text("CONSULTER MON HISTORIQUE SPORTIF", fontWeight = FontWeight.Bold)
                        }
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
            }
            if (selectedTab == 2) {
                item {
                    CharacterAttributePanel(
                        level = playerProgression(totalXp).level,
                        strength = attributeStrength,
                        endurance = attributeEndurance,
                        agility = attributeAgility,
                        onAllocate = onAllocateAttribute
                    )
                }
item {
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
                    else -> Blue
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
if (mythicRelics.isNotBlank()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF241B35)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ARSENAL MYTHIQUE • ${mythicRelics.split("|").size} RELIQUE(S)", color = Color(0xFFD5B47D), fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
                            Text(relicCollectionDescription(mythicRelics.split("|").count { it.isNotBlank() }), color = Color(0xFFFFD166), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            LinearProgressIndicator(progress = { (mythicRelics.split("|").count { it.isNotBlank() } / 10f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF453A4F))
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
                            mythicRelics.split("|").filter { it.isNotBlank() }.forEach { relic ->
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
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isEquipped) Color(0xFF3A2D48) else Color(0xFF171D2C)
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            color = relicTint.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(11.dp)
                                        ) {
                                            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                                Text("✦", color = relicTint, fontSize = 23.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    relic,
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Black,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isEquipped) {
                                                    Text("ÉQUIPÉE", color = Color(0xFFFFD166), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                                }
                                            }
                                            Text("RELIQUE MYTHIQUE • MAÎTRISE $mastery", color = relicTint, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            Text(
                                                relicPassiveDescription(relic, mastery),
                                                color = if (isEquipped) Color(0xFFB8E8D0) else Muted,
                                                fontSize = 9.sp
                                            )
                                            LinearProgressIndicator(
                                                progress = { relicMasteryProgress(points).coerceIn(0f, 1f) },
                                                modifier = Modifier.fillMaxWidth().height(4.dp),
                                                color = relicTint,
                                                trackColor = Color(0xFF453A4F)
                                            )
                                            Text("$points victoire(s) de boss • ${if (mastery == 4) "MAÎTRISE MAXIMALE" else "PROCHAIN RANG : ${mastery + 1}"}", color = Muted, fontSize = 8.sp)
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
                            Text("Une seule relique peut être portée à la fois. Chaque victoire contre un boss fait progresser la maîtrise de la relique équipée. Les rangs II, III et IV renforcent son pouvoir.", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
            }
            if (selectedTab == 3) {
item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171D2C)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("LES TOURS MYTHIQUES", color = Color(0xFFD5B47D), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp)
                        Text("12 mythologies • 12 divinités par tour • 144 défis", color = Muted, fontSize = 11.sp)
                        Text("Toutes les tours sont ouvertes dès maintenant, sans condition de niveau. Choisis librement une divinité à affronter.", color = Color(0xFFE0D6C7), fontSize = 12.sp)
                        FilledTonalButton(onClick = onOpenTowers, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF3B2C26), contentColor = Color(0xFFE7C58F))) {
                            Text("EXPLORER LES 12 TOURS", fontWeight = FontWeight.Black)
                        }
                    }
                }}
            }
            if (selectedTab == 4) {
item {
                val strength = (1 + totalPushups / 10 + totalSquats / 20).coerceAtMost(99)
                val endurance = (1 + totalPlankSeconds / 30).coerceAtMost(99)
                val mobility = (1 + totalMobilityMinutes).coerceAtMost(99)
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF142238)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Text("CARACTÉRISTIQUES PHYSIQUES", color = Color(0xFF8FD6E8), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                        Text("$completedSessions séance(s) validée(s) • performances cumulées", color = Muted, fontSize = 10.sp)
                        PhysicalAttributeRow("FORCE", strength, "$totalPushups pompes • $totalSquats squats cumulés")
                        PhysicalAttributeRow("ENDURANCE", endurance, "$totalPlankSeconds secondes de gainage cumulées")
                        PhysicalAttributeRow("MOBILITÉ", mobility, "$totalMobilityMinutes minutes cumulées")
                        Text("Les caractéristiques progressent désormais selon tes répétitions et durées réellement enregistrées.", color = Color(0xFF9BAFC6), fontSize = 10.sp)
                    }
                }
            }
item {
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
                val unlockedMilestones = physicalMilestones.sumOf { it.third.count { threshold -> it.second >= threshold } }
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
if (bossCodex.isNotBlank()) {
                val codexEntries = bossCodexEntries(bossCodex).sortedByDescending { it.second }
                val totalBossWins = codexEntries.sumOf { it.second }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B202B)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("CODEX DES BOSS • ${codexEntries.size} / 10 ARCHÉTYPES", color = Color(0xFFD5B47D), fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
                            Text(bossCodexTitle(totalBossWins), color = Color(0xFFFFD166), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("$totalBossWins victoire(s) mythique(s) enregistrée(s)", color = Muted, fontSize = 10.sp)
                            LinearProgressIndicator(progress = { (codexEntries.size / 10f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF343944))
                            codexEntries.forEach { (name, wins) ->
                                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Text("×$wins", color = Color(0xFFFFD166), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(bossMasteryLabel(wins), color = Color(0xFFD5B47D), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                                        Text("PRIME +${bossBountyPercent(wins)} % XP", color = Color(0xFF8FD6A8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(bossMasteryNextMilestone(wins), color = Muted, fontSize = 9.sp)
                                    LinearProgressIndicator(progress = { bossMasteryProgress(wins).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(3.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF343944))
                                }
                            }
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
                            Text("Les jours de repos prévus et les pauses justifiées pour maladie ou blessure ne doivent pas déclencher de pénalité. La régularité avant l'intensité.", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
                SettingsCard(cinematicsEnabled, soundEnabled, mythicMusicEnabled, onCinematicsEnabledChange, onSoundEnabledChange, onMythicMusicEnabledChange)
                Text("AWAKENING • Un jour à la fois.", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            }
            }
}
        if (playerClass.isNotBlank()) {
            NavigationBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                containerColor = Color(0xFF0D1526),
                contentColor = Color.White
            ) {
                val destinations = listOf(
                    Triple("Sanctuaire", "⌂", 0),
                    Triple("Entraîner", "⚒", 1),
                    Triple("Arsenal", "✦", 2),
                    Triple("Tours", "♜", 3),
                    Triple("Héritage", "♛", 4),
                    Triple("Bestiaire", "☼", 5)
                )
                destinations.forEach { destination ->
                    NavigationBarItem(
                        selected = selectedTab == destination.third,
                        onClick = { if (destination.third == 5) showBestiaryDialog = true else selectedTab = destination.third },
                        icon = { Text(destination.second, fontSize = 17.sp) },
                        label = { Text(destination.first, fontSize = 9.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF8FD6E8),
                            selectedTextColor = Color(0xFF8FD6E8),
                            indicatorColor = Color(0xFF20344F),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
        if (showBestiaryDialog) MythicBestiaryDialog(onDismiss = { showBestiaryDialog = false })
        if (showPerformanceHistory) PerformanceHistoryDialog(
            history = performanceHistory,
            onDismiss = { showPerformanceHistory = false }
        )
        if (showPerformanceDialog) PerformanceEntryDialog(
            onDismiss = { showPerformanceDialog = false },
            onSave = { pushups, squats, plank, mobility ->
                onSavePerformance(pushups, squats, plank, mobility)
                showPerformanceDialog = false
            }
        )
        if (showBattle) BattleCinematic(battleDay, totalXp, playerClass, equippedRelic, relicMasteryPoints(relicMastery, equippedRelic), mythicRelics.split("|").count { it.isNotBlank() }, selectedTowerId, selectedTowerFloor, divineSeals, mythicMusicEnabled, (1 + totalPushups / 10 + totalSquats / 20).coerceAtMost(99), (1 + totalPlankSeconds / 30).coerceAtMost(99), (1 + totalMobilityMinutes).coerceAtMost(99), attributeStrength, attributeEndurance, attributeAgility, onBattleVictory)
        if (showTowers) MythicTowerDialog(towerProgress, divineSeals, onDismiss = onCloseTowers, onEnter = onEnterTower)
        if (showReward) RewardCinematic(rewardTitle, rewardBody, rewardXp, rewardKind, soundEnabled, onDismissReward)
        if (playerClass.isBlank()) {
            Box(Modifier.fillMaxSize().background(Color(0xFF08090D)).padding(22.dp), contentAlignment = Alignment.Center) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CHOISIS TA CLASSE", color = Color(0xFFD5B47D), fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("Ton choix façonnera ton style de combat.", color = Color(0xFFB7B0A5), fontSize = 12.sp)
                    val classChoices = listOf(Triple("Mage", "✦", "Maîtrise arcanique • portée et puissance magique"), Triple("Guerrier", "⚔", "Force brute • dégâts élevés et équilibre"), Triple("Chevalier de la mort", "☠", "Magie sombre • résistance et vol de vie"), Triple("Voleur", "◆", "Agilité • esquives rapides et coups critiques"))
                    classChoices.forEach { choice ->
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF151B29)), shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(choice.second + "  " + choice.first.uppercase(), color = Color(0xFFE5C58F), fontSize = 16.sp, fontWeight = FontWeight.Black)
                                Text(choice.third, color = Color(0xFFB7B0A5), fontSize = 11.sp)
                                Button(onClick = { onClassSelected(choice.first) }, modifier = Modifier.fillMaxWidth()) { Text("CHOISIR " + choice.first.uppercase()) }
                            }
                        }
                    }
                    Text("Ce choix est conservé sur ton appareil.", color = Color(0xFF858B96), fontSize = 10.sp)
                }
            }
        }
        }
    }
}

@Composable