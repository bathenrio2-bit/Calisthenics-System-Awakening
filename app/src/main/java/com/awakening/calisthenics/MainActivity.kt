package com.awakening.calisthenics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import java.time.LocalDate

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
            val savedProgress = remember { loadAwakeningProgress(prefs) }
            var completed by rememberSaveable { mutableStateOf(savedProgress.completed) }
            var totalXp by rememberSaveable { mutableIntStateOf(savedProgress.totalXp) }
            var bonusXp by rememberSaveable { mutableIntStateOf(savedProgress.bonusXp) }
            var streak by rememberSaveable { mutableIntStateOf(savedProgress.streak) }
            var disciplineRank by rememberSaveable { mutableIntStateOf(savedProgress.disciplineRank) }
            var lastWorkoutDate by rememberSaveable { mutableStateOf(savedProgress.lastWorkoutDate) }
            var message by rememberSaveable { mutableStateOf("") }
            var showReward by rememberSaveable { mutableStateOf(false) }
            var showBattle by rememberSaveable { mutableStateOf(false) }
            var showTowers by rememberSaveable { mutableStateOf(false) }
            var selectedTowerId by rememberSaveable { mutableStateOf("") }
            var selectedTowerFloor by rememberSaveable { mutableIntStateOf(1) }
            var towerProgress by rememberSaveable { mutableStateOf(savedProgress.towerProgress) }
            var divineSeals by rememberSaveable { mutableStateOf(savedProgress.divineSeals) }
            var battleDay by rememberSaveable { mutableIntStateOf(savedProgress.completedSessions + 1) }
            var bestiaryStartDate by rememberSaveable { mutableStateOf(savedProgress.bestiaryStartDate) }
            var completedSessions by rememberSaveable { mutableIntStateOf(savedProgress.completedSessions) }
            var totalPushups by rememberSaveable { mutableIntStateOf(savedProgress.totalPushups) }
            var totalSquats by rememberSaveable { mutableIntStateOf(savedProgress.totalSquats) }
            var totalPlankSeconds by rememberSaveable { mutableIntStateOf(savedProgress.totalPlankSeconds) }
            var totalMobilityMinutes by rememberSaveable { mutableIntStateOf(savedProgress.totalMobilityMinutes) }
            var lastPerformanceDate by rememberSaveable { mutableStateOf(savedProgress.lastPerformanceDate) }
            var performanceHistory by rememberSaveable { mutableStateOf(savedProgress.performanceHistory) }
            var rewardTitle by rememberSaveable { mutableStateOf("") }
            var rewardBody by rememberSaveable { mutableStateOf("") }
            var rewardXp by rememberSaveable { mutableIntStateOf(0) }
            var rewardKind by rememberSaveable { mutableStateOf("quest") }
            var cinematicsEnabled by rememberSaveable { mutableStateOf(savedProgress.cinematicsEnabled) }
            var soundEnabled by rememberSaveable { mutableStateOf(savedProgress.soundEnabled) }
            var mythicMusicEnabled by rememberSaveable { mutableStateOf(savedProgress.mythicMusicEnabled) }
            var playerClass by rememberSaveable { mutableStateOf(savedProgress.playerClass) }
            var mythicRelics by rememberSaveable { mutableStateOf(savedProgress.mythicRelics) }
            var equippedRelic by rememberSaveable { mutableStateOf(savedProgress.equippedRelic) }
            var relicMastery by rememberSaveable { mutableStateOf(savedProgress.relicMastery) }
            var bossCodex by rememberSaveable { mutableStateOf(savedProgress.bossCodex) }
            var attributeStrength by rememberSaveable { mutableIntStateOf(savedProgress.attributeStrength) }
            var attributeEndurance by rememberSaveable { mutableIntStateOf(savedProgress.attributeEndurance) }
            var attributeAgility by rememberSaveable { mutableIntStateOf(savedProgress.attributeAgility) }

            val today = LocalDate.now()
            val attendance = calculateAwakeningAttendance(lastWorkoutDate, today)
            val lastDate = attendance.lastWorkoutDate
            val daysAway = attendance.daysAway
            val bonusSuspended = attendance.bonusSuspended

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
                    val allocation = allocateAwakeningAttribute(
                        prefs = prefs,
                        totalXp = totalXp,
                        current = CharacterAttributes(
                            strength = attributeStrength,
                            endurance = attributeEndurance,
                            agility = attributeAgility
                        ),
                        attribute = attribute
                    )
                    if (allocation.allocated) {
                        attributeStrength = allocation.attributes.strength
                        attributeEndurance = allocation.attributes.endurance
                        attributeAgility = allocation.attributes.agility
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
                    val record = saveAwakeningPerformance(
                        prefs = prefs,
                        today = today,
                        pushups = pushups,
                        squats = squats,
                        plankSeconds = plankSeconds,
                        mobilityMinutes = mobilityMinutes,
                        totalPushups = totalPushups,
                        totalSquats = totalSquats,
                        totalPlankSeconds = totalPlankSeconds,
                        totalMobilityMinutes = totalMobilityMinutes,
                        lastPerformanceDate = lastPerformanceDate,
                        performanceHistory = performanceHistory
                    )
                    totalPushups = record.pushups
                    totalSquats = record.squats
                    totalPlankSeconds = record.plankSeconds
                    totalMobilityMinutes = record.mobilityMinutes
                    lastPerformanceDate = record.lastPerformanceDate
                    performanceHistory = record.performanceHistory
                    message = if (record.alreadyRecordedToday) {
                        "Tes performances du jour sont déjà enregistrées."
                    } else {
                        "Performances enregistrées : tes caractéristiques physiques sont actualisées."
                    }
                },
                onEquipRelic = { relic -> equippedRelic = relic; saveAwakeningEquippedRelic(prefs, relic) },
                onClassSelected = { chosen -> playerClass = chosen; saveAwakeningPlayerClass(prefs, chosen) },
                onBattleVictory = { gainedXp, relicName, bossName ->
                    val victory = processAwakeningBattleVictory(
                        prefs = prefs,
                        gainedXp = gainedXp,
                        relicName = relicName,
                        bossName = bossName,
                        selectedTowerId = selectedTowerId,
                        selectedTowerFloor = selectedTowerFloor,
                        currentMythicRelics = mythicRelics,
                        equippedRelic = equippedRelic,
                        currentRelicMastery = relicMastery,
                        currentBossCodex = bossCodex,
                        currentTowerProgress = towerProgress,
                        currentDivineSeals = divineSeals
                    )
                    totalXp += victory.totalXpGained
                    rewardXp += victory.totalXpGained
                    mythicRelics = victory.mythicRelics
                    relicMastery = victory.relicMastery
                    bossCodex = victory.bossCodex
                    towerProgress = victory.towerProgress
                    divineSeals = victory.divineSeals
                    rewardTitle = victory.rewardTitle
                    rewardBody = victory.rewardBody
                    saveAwakeningProgress(
                        prefs, completed, totalXp, bonusXp, streak,
                        disciplineRank, lastWorkoutDate, completedSessions
                    )
                    showBattle = false
                    showReward = cinematicsEnabled
                },
                cinematicsEnabled = cinematicsEnabled,
                soundEnabled = soundEnabled,
                mythicMusicEnabled = mythicMusicEnabled,
                onMythicMusicEnabledChange = { mythicMusicEnabled = it; saveAwakeningMythicMusicEnabled(prefs, it) },
                onCinematicsEnabledChange = { cinematicsEnabled = it; saveAwakeningCinematicsEnabled(prefs, it) },
                onSoundEnabledChange = { soundEnabled = it; saveAwakeningSoundEnabled(prefs, it) },
                showReward = showReward,
                onDismissReward = { showReward = false },
                onComplete = {
                    val completion = processAwakeningTrainingCompletion(
                        prefs = prefs,
                        today = today,
                        lastDate = lastDate,
                        daysAway = daysAway,
                        completed = completed,
                        totalXp = totalXp,
                        bonusXp = bonusXp,
                        streak = streak,
                        disciplineRank = disciplineRank,
                        lastWorkoutDate = lastWorkoutDate,
                        bestiaryStartDate = bestiaryStartDate,
                        battleDay = battleDay,
                        completedSessions = completedSessions,
                        cinematicsEnabled = cinematicsEnabled,
                        rewardXp = rewardXp,
                        rewardKind = rewardKind,
                        rewardTitle = rewardTitle,
                        rewardBody = rewardBody,
                        showBattle = showBattle,
                        showReward = showReward
                    )
                    completed = completion.completed
                    totalXp = completion.totalXp
                    bonusXp = completion.bonusXp
                    streak = completion.streak
                    disciplineRank = completion.disciplineRank
                    lastWorkoutDate = completion.lastWorkoutDate
                    bestiaryStartDate = completion.bestiaryStartDate
                    battleDay = completion.battleDay
                    completedSessions = completion.completedSessions
                    message = completion.message
                    rewardXp = completion.rewardXp
                    rewardKind = completion.rewardKind
                    rewardTitle = completion.rewardTitle
                    rewardBody = completion.rewardBody
                    showBattle = completion.showBattle
                    showReward = completion.showReward
                    if (completion.showBattle) selectedTowerId = ""
                }
            )
        }
    }
}
