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

@Composable
internal fun AwakeningScreen(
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
            item { AwakeningPageHeader(selectedTab) }
            if (selectedTab == 0) {
                item {
                    AwakeningHeroCard(
                        playerClass = playerClass,
                        totalXp = totalXp,
                        bonusXp = bonusXp,
                        streak = streak,
                        disciplineRank = disciplineRank,
                        bonusSuspended = bonusSuspended,
                        completedSessions = completedSessions
                    )
                }
item {
                AwakeningDisciplineQuestCard(
                    hasWorkout = hasWorkout,
                    bonusSuspended = bonusSuspended,
                    daysAway = daysAway,
                    streak = streak,
                    bonusXp = bonusXp,
                    completed = completed
                )
            }
            }
            if (selectedTab == 1) {
                item {
                    AwakeningTrainingCard(
                        adaptiveTargets = adaptiveTargets,
                        lastPerformanceDate = lastPerformanceDate,
                        totalPushups = totalPushups,
                        totalSquats = totalSquats,
                        totalPlankSeconds = totalPlankSeconds,
                        totalMobilityMinutes = totalMobilityMinutes,
                        performanceHistory = performanceHistory,
                        completed = completed,
                        message = message,
                        onOpenPerformanceEntry = { showPerformanceDialog = true },
                        onOpenPerformanceHistory = { showPerformanceHistory = true },
                        onComplete = onComplete
                    )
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
                    AwakeningSpecializationCard(
                        playerClass = playerClass,
                        totalPushups = totalPushups,
                        totalSquats = totalSquats,
                        totalPlankSeconds = totalPlankSeconds,
                        totalMobilityMinutes = totalMobilityMinutes
                    )
                }
                if (mythicRelics.isNotBlank()) {
                    item {
                        AwakeningMythicRelicsCard(
                            mythicRelics = mythicRelics,
                            equippedRelic = equippedRelic,
                            relicMastery = relicMastery,
                            onEquipRelic = onEquipRelic
                        )
                    }
                }
            }
            if (selectedTab == 3) {
                item { AwakeningMythicTowerSection(onOpenTowers = onOpenTowers) }
            }
            if (selectedTab == 4) {
                item {
                    AwakeningHeritageSection(
                        completedSessions = completedSessions,
                        totalPushups = totalPushups,
                        totalSquats = totalSquats,
                        totalPlankSeconds = totalPlankSeconds,
                        totalMobilityMinutes = totalMobilityMinutes,
                        bossCodex = bossCodex,
                        cinematicsEnabled = cinematicsEnabled,
                        soundEnabled = soundEnabled,
                        mythicMusicEnabled = mythicMusicEnabled,
                        onCinematicsEnabledChange = onCinematicsEnabledChange,
                        onSoundEnabledChange = onSoundEnabledChange,
                        onMythicMusicEnabledChange = onMythicMusicEnabledChange
                    )
                }
            }}
        if (playerClass.isNotBlank()) {
            AwakeningBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onOpenBestiary = { showBestiaryDialog = true }
            )
        }
        if (showBestiaryDialog) MythicBestiaryDialog(onDismiss = { showBestiaryDialog = false })
        AwakeningPerformanceDialogs(
            showHistory = showPerformanceHistory,
            showEntry = showPerformanceDialog,
            history = performanceHistory,
            onDismissHistory = { showPerformanceHistory = false },
            onDismissEntry = { showPerformanceDialog = false },
            onSave = { pushups, squats, plank, mobility ->
                onSavePerformance(pushups, squats, plank, mobility)
                showPerformanceDialog = false
            }
        )
        if (showBattle) BattleCinematic(battleDay, totalXp, playerClass, equippedRelic, relicMasteryPoints(relicMastery, equippedRelic), mythicRelics.split("|").count { it.isNotBlank() }, selectedTowerId, selectedTowerFloor, divineSeals, mythicMusicEnabled, (1 + totalPushups / 10 + totalSquats / 20).coerceAtMost(99), (1 + totalPlankSeconds / 30).coerceAtMost(99), (1 + totalMobilityMinutes).coerceAtMost(99), attributeStrength, attributeEndurance, attributeAgility, onBattleVictory)
        if (showTowers) MythicTowerDialog(towerProgress, divineSeals, onDismiss = onCloseTowers, onEnter = onEnterTower)
        if (showReward) RewardCinematic(rewardTitle, rewardBody, rewardXp, rewardKind, soundEnabled, onDismissReward)
        if (playerClass.isBlank()) {
            AwakeningClassSelectionScreen(onClassSelected = onClassSelected)
        }
        }
    }
}

