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
                onEquipRelic = { relic -> equippedRelic = relic; prefs.edit().putString("equipped_mythic_relic", relic).apply() },
                onClassSelected = { chosen -> playerClass = chosen; prefs.edit().putString("player_class", chosen).apply() },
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
                onMythicMusicEnabledChange = { mythicMusicEnabled = it; prefs.edit().putBoolean("mythic_music_enabled", it).apply() },
                onCinematicsEnabledChange = { cinematicsEnabled = it; prefs.edit().putBoolean("cinematics_enabled", it).apply() },
                onSoundEnabledChange = { soundEnabled = it; prefs.edit().putBoolean("sound_enabled", it).apply() },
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
