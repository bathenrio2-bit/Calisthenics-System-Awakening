package com.awakening.calisthenics

import java.time.LocalDate
import java.time.temporal.ChronoUnit

internal data class AwakeningAttendance(
    val lastWorkoutDate: LocalDate?,
    val daysAway: Int,
    val bonusSuspended: Boolean
)

internal fun calculateAwakeningAttendance(
    lastWorkoutDate: String?,
    today: LocalDate = LocalDate.now()
): AwakeningAttendance {
    val lastDate = lastWorkoutDate
        ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    val daysAway = lastDate
        ?.let { ChronoUnit.DAYS.between(it, today).toInt().coerceAtLeast(0) }
        ?: 0

    return AwakeningAttendance(
        lastWorkoutDate = lastDate,
        daysAway = daysAway,
        bonusSuspended = lastDate != null && daysAway >= 3
    )
}
