package com.awakening.calisthenics

import android.content.SharedPreferences

internal data class AwakeningProgressSnapshot(
    val completed: Boolean,
    val totalXp: Int,
    val bonusXp: Int,
    val streak: Int,
    val disciplineRank: Int,
    val lastWorkoutDate: String?,
    val towerProgress: String,
    val divineSeals: String,
    val completedSessions: Int,
    val bestiaryStartDate: String?,
    val totalPushups: Int,
    val totalSquats: Int,
    val totalPlankSeconds: Int,
    val totalMobilityMinutes: Int,
    val lastPerformanceDate: String,
    val performanceHistory: String,
    val cinematicsEnabled: Boolean,
    val soundEnabled: Boolean,
    val mythicMusicEnabled: Boolean,
    val playerClass: String,
    val mythicRelics: String,
    val equippedRelic: String,
    val relicMastery: String,
    val bossCodex: String,
    val attributeStrength: Int,
    val attributeEndurance: Int,
    val attributeAgility: Int
)

internal fun loadAwakeningProgress(prefs: SharedPreferences): AwakeningProgressSnapshot {
    val completed = prefs.getBoolean("day1_done", false)
    return AwakeningProgressSnapshot(
        completed = completed,
        totalXp = prefs.getInt("total_xp", if (completed) 120 else 0),
        bonusXp = prefs.getInt("bonus_xp", 0),
        streak = prefs.getInt("streak", if (completed) 1 else 0),
        disciplineRank = prefs.getInt("discipline_rank", 1),
        lastWorkoutDate = prefs.getString("last_workout_date", if (completed) java.time.LocalDate.now().toString() else null),
        towerProgress = prefs.getString("tower_progress", "") ?: "",
        divineSeals = prefs.getString("divine_seals", "") ?: "",
        completedSessions = prefs.getInt("completed_sessions", 0),
        bestiaryStartDate = prefs.getString("bestiary_cycle_start", null),
        totalPushups = prefs.getInt("performance_pushups", 0),
        totalSquats = prefs.getInt("performance_squats", 0),
        totalPlankSeconds = prefs.getInt("performance_plank_seconds", 0),
        totalMobilityMinutes = prefs.getInt("performance_mobility_minutes", 0),
        lastPerformanceDate = prefs.getString("performance_last_date", "") ?: "",
        performanceHistory = prefs.getString("performance_history", "") ?: "",
        cinematicsEnabled = prefs.getBoolean("cinematics_enabled", true),
        soundEnabled = prefs.getBoolean("sound_enabled", true),
        mythicMusicEnabled = prefs.getBoolean("mythic_music_enabled", true),
        playerClass = prefs.getString("player_class", "") ?: "",
        mythicRelics = prefs.getString("mythic_relics", "") ?: "",
        equippedRelic = prefs.getString("equipped_mythic_relic", "") ?: "",
        relicMastery = prefs.getString("relic_mastery", "") ?: "",
        bossCodex = prefs.getString("boss_codex", "") ?: "",
        attributeStrength = prefs.getInt("attribute_strength", 0),
        attributeEndurance = prefs.getInt("attribute_endurance", 0),
        attributeAgility = prefs.getInt("attribute_agility", 0)
    )
}
