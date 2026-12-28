package com.awakening.calisthenics

import android.content.SharedPreferences

internal const val AWAKENING_PREFERENCES_NAME = "awakening_progress"

/** Persists the core training progression without changing its existing storage keys. */
internal fun saveAwakeningProgress(
    prefs: SharedPreferences,
    completed: Boolean,
    totalXp: Int,
    bonusXp: Int,
    streak: Int,
    disciplineRank: Int,
    lastWorkoutDate: String?,
    completedSessions: Int
) {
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
