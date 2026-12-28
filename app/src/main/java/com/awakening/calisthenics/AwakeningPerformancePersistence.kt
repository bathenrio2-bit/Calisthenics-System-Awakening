package com.awakening.calisthenics

import android.content.SharedPreferences
import java.time.LocalDate

internal data class AwakeningPerformanceRecord(
    val pushups: Int,
    val squats: Int,
    val plankSeconds: Int,
    val mobilityMinutes: Int,
    val lastPerformanceDate: String,
    val performanceHistory: String,
    val alreadyRecordedToday: Boolean
)

internal fun saveAwakeningPerformance(
    prefs: SharedPreferences,
    today: LocalDate,
    pushups: Int,
    squats: Int,
    plankSeconds: Int,
    mobilityMinutes: Int,
    totalPushups: Int,
    totalSquats: Int,
    totalPlankSeconds: Int,
    totalMobilityMinutes: Int,
    lastPerformanceDate: String,
    performanceHistory: String
): AwakeningPerformanceRecord {
    if (lastPerformanceDate == today.toString()) {
        return AwakeningPerformanceRecord(
            totalPushups, totalSquats, totalPlankSeconds, totalMobilityMinutes,
            lastPerformanceDate, performanceHistory, true
        )
    }

    val updatedPushups = totalPushups + pushups
    val updatedSquats = totalSquats + squats
    val updatedPlankSeconds = totalPlankSeconds + plankSeconds
    val updatedMobilityMinutes = totalMobilityMinutes + mobilityMinutes
    val updatedDate = today.toString()
    val updatedHistory = (performanceHistory.split("|").filter { it.isNotBlank() } +
        "${today},${pushups},${squats},${plankSeconds},${mobilityMinutes}")
        .takeLast(30).joinToString("|")

    prefs.edit()
        .putInt("performance_pushups", updatedPushups)
        .putInt("performance_squats", updatedSquats)
        .putInt("performance_plank_seconds", updatedPlankSeconds)
        .putInt("performance_mobility_minutes", updatedMobilityMinutes)
        .putString("performance_last_date", updatedDate)
        .putString("performance_history", updatedHistory)
        .apply()

    return AwakeningPerformanceRecord(
        updatedPushups, updatedSquats, updatedPlankSeconds, updatedMobilityMinutes,
        updatedDate, updatedHistory, false
    )
}
