package com.awakening.calisthenics

import android.content.SharedPreferences

internal data class AwakeningAttributeAllocationResult(
    val attributes: CharacterAttributes,
    val allocated: Boolean
)

internal fun allocateAwakeningAttribute(
    prefs: SharedPreferences,
    totalXp: Int,
    current: CharacterAttributes,
    attribute: CharacterAttribute
): AwakeningAttributeAllocationResult {
    val level = playerProgression(totalXp).level
    val currentValue = when (attribute) {
        CharacterAttribute.STRENGTH -> current.strength
        CharacterAttribute.ENDURANCE -> current.endurance
        CharacterAttribute.AGILITY -> current.agility
    }
    if (current.remainingPoints(level) <= 0 || currentValue >= 20) {
        return AwakeningAttributeAllocationResult(current, false)
    }

    val updated = current.allocate(attribute) ?: return AwakeningAttributeAllocationResult(current, false)
    if (!updated.isValidFor(level)) {
        return AwakeningAttributeAllocationResult(current, false)
    }

    prefs.edit()
        .putInt("attribute_strength", updated.strength)
        .putInt("attribute_endurance", updated.endurance)
        .putInt("attribute_agility", updated.agility)
        .apply()

    return AwakeningAttributeAllocationResult(updated, true)
}
