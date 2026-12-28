package com.awakening.calisthenics

import android.content.SharedPreferences
import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal data class AwakeningTrainingCompletionResult(
    val completed: Boolean,
    val totalXp: Int,
    val bonusXp: Int,
    val streak: Int,
    val disciplineRank: Int,
    val lastWorkoutDate: String?,
    val bestiaryStartDate: String?,
    val battleDay: Int,
    val completedSessions: Int,
    val message: String,
    val rewardXp: Int,
    val rewardKind: String,
    val rewardTitle: String,
    val rewardBody: String,
    val showBattle: Boolean,
    val showReward: Boolean
)

internal fun processAwakeningTrainingCompletion(
    prefs: SharedPreferences,
    today: LocalDate,
    lastDate: LocalDate?,
    daysAway: Int,
    completed: Boolean,
    totalXp: Int,
    bonusXp: Int,
    streak: Int,
    disciplineRank: Int,
    lastWorkoutDate: String?,
    bestiaryStartDate: String?,
    battleDay: Int,
    completedSessions: Int,
    cinematicsEnabled: Boolean,
    rewardXp: Int,
    rewardKind: String,
    rewardTitle: String,
    rewardBody: String,
    showBattle: Boolean,
    showReward: Boolean
): AwakeningTrainingCompletionResult {
    if (lastDate == today) {
        return AwakeningTrainingCompletionResult(
            completed, totalXp, bonusXp, streak, disciplineRank, lastWorkoutDate,
            bestiaryStartDate, battleDay, completedSessions,
            "Séance déjà validée aujourd'hui. La récupération compte aussi.",
            rewardXp, rewardKind, rewardTitle, rewardBody, showBattle, showReward
        )
    }

    val previousLevel = totalXp / 500
    val previousRank = disciplineRank
    val firstQuest = lastDate == null
    var nextTotalXp = totalXp
    var nextBonusXp = bonusXp
    var nextStreak = streak
    var nextDisciplineRank = disciplineRank
    var nextMessage: String

    when {
        lastDate == null -> {
            nextStreak = 1
            nextMessage = "Première séance enregistrée. Ton éveil commence."
        }
        daysAway in 3..5 -> {
            nextStreak = 1
            nextBonusXp = 0
            nextMessage = "Régularité interrompue : bonus remis à zéro. Tu repars sur une nouvelle série."
        }
        daysAway in 6..10 -> {
            nextBonusXp = (nextBonusXp * 0.95f).toInt()
            nextStreak = 1
            nextMessage = "Pénalité modérée : 5 % de l'XP bonus perdue. Les bonus reprennent avec ta reprise."
        }
        daysAway >= 11 -> {
            nextTotalXp = (nextTotalXp * 0.90f).toInt()
            nextBonusXp = 0
            nextStreak = 1
            nextDisciplineRank = (nextDisciplineRank - 1).coerceAtLeast(1)
            nextMessage = "Pénalité importante : 10 % de l'XP totale perdue et rang de discipline diminué. Tu peux reconstruire ta régularité."
        }
        else -> {
            nextStreak = if (daysAway == 1) nextStreak + 1 else 1
            nextMessage = "Bonne reprise. Ta régularité continue de progresser."
        }
    }

    val rankEvolution = daysAway < 3 && nextStreak > 0 && nextStreak % 7 == 0
    val specialReward = daysAway < 3 && nextStreak > 0 && nextStreak % 5 == 0
    if (rankEvolution) nextDisciplineRank += 1
    nextTotalXp += 120
    if (daysAway < 3 && lastDate != null) {
        nextBonusXp += 20
        nextTotalXp += 20
    }

    val nextCompleted = true
    val nextLastWorkoutDate = today.toString()
    var nextBestiaryStartDate = bestiaryStartDate
    if (nextBestiaryStartDate == null) {
        nextBestiaryStartDate = today.toString()
        prefs.edit().putString("bestiary_cycle_start", nextBestiaryStartDate).apply()
    }
    val bestiaryStart = runCatching { LocalDate.parse(nextBestiaryStartDate) }.getOrDefault(today)
    val nextBattleDay = ChronoUnit.DAYS.between(bestiaryStart, today).toInt().coerceAtLeast(0) + 1
    val nextCompletedSessions = completedSessions + 1

    saveAwakeningProgress(
        prefs, nextCompleted, nextTotalXp, nextBonusXp, nextStreak,
        nextDisciplineRank, nextLastWorkoutDate, nextCompletedSessions
    )

    val nextRewardXp = if (daysAway in 3..10 || daysAway >= 11) 120
        else if (lastDate != null) 140 else 120
    val nextRewardKind: String
    val nextRewardTitle: String
    val nextRewardBody: String
    when {
        rankEvolution && nextDisciplineRank > previousRank -> {
            nextRewardKind = "rank"
            nextRewardTitle = "ÉVOLUTION DU RANG !"
            nextRewardBody = "Sept étapes de régularité franchies. Ton rang de discipline s’élève."
        }
        nextTotalXp / 500 > previousLevel -> {
            nextRewardKind = "level"
            nextRewardTitle = "NOUVEAU NIVEAU !"
            nextRewardBody = "Ton entraînement porte ses fruits. Un nouveau palier vient d'être atteint."
        }
        daysAway >= 11 -> {
            nextRewardKind = "comeback"
            nextRewardTitle = "ÉPREUVE SURMONTÉE"
            nextRewardBody = "La pénalité importante est appliquée. Ta reprise marque le début de ta reconstruction."
        }
        daysAway in 3..10 -> {
            nextRewardKind = "comeback"
            nextRewardTitle = "REPRISE ENREGISTRÉE"
            nextRewardBody = "Tu as repris le chemin de l'entraînement. Tes bonus de régularité pourront se reconstruire."
        }
        firstQuest -> {
            nextRewardKind = "quest"
            nextRewardTitle = "QUÊTE ACCOMPLIE"
            nextRewardBody = "Le protocole est lancé. Ton éveil commence maintenant."
        }
        specialReward -> {
            nextRewardKind = "special"
            nextRewardTitle = "RÉCOMPENSE SPÉCIALE !"
            nextRewardBody = "Une série de cinq séances vient d’être accomplie. Un bonus symbolique récompense ta constance."
        }
        else -> {
            nextRewardKind = "standard"
            nextRewardTitle = "RÉCOMPENSE OBTENUE"
            nextRewardBody = "Ta discipline fait progresser ton personnage. Continue ainsi."
        }
    }

    return AwakeningTrainingCompletionResult(
        nextCompleted, nextTotalXp, nextBonusXp, nextStreak, nextDisciplineRank,
        nextLastWorkoutDate, nextBestiaryStartDate, nextBattleDay, nextCompletedSessions,
        nextMessage, nextRewardXp, nextRewardKind, nextRewardTitle, nextRewardBody,
        true, cinematicsEnabled
    )
}
