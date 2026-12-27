package com.awakening.calisthenics

/**
 * Répartition des points de caractéristique du personnage.
 *
 * Deux points sont accordés à chaque niveau gagné après le niveau 1.
 * Les valeurs sont persistées par l'écran qui consomme ce modèle ; cette
 * classe reste pure afin de rendre les règles faciles à vérifier.
 */
internal data class CharacterAttributes(
    val strength: Int = 0,
    val endurance: Int = 0,
    val agility: Int = 0
) {
    val spentPoints: Int get() = strength + endurance + agility

    fun allocate(attribute: CharacterAttribute, amount: Int = 1): CharacterAttributes? {
        if (amount <= 0) return null
        return when (attribute) {
            CharacterAttribute.STRENGTH -> copy(strength = strength + amount)
            CharacterAttribute.ENDURANCE -> copy(endurance = endurance + amount)
            CharacterAttribute.AGILITY -> copy(agility = agility + amount)
        }
    }

    fun refund(attribute: CharacterAttribute, amount: Int = 1): CharacterAttributes? {
        if (amount <= 0) return null
        return when (attribute) {
            CharacterAttribute.STRENGTH -> if (strength >= amount) copy(strength = strength - amount) else null
            CharacterAttribute.ENDURANCE -> if (endurance >= amount) copy(endurance = endurance - amount) else null
            CharacterAttribute.AGILITY -> if (agility >= amount) copy(agility = agility - amount) else null
        }
    }

    fun isValidFor(level: Int): Boolean =
        strength >= 0 && endurance >= 0 && agility >= 0 &&
            spentPoints <= earnedAttributePoints(level)
}

internal enum class CharacterAttribute {
    STRENGTH,
    ENDURANCE,
    AGILITY
}

/** Deux points par niveau, sans points initiaux au niveau 1. */
internal fun earnedAttributePoints(level: Int): Int =
    ((level.coerceAtLeast(1) - 1) * 2)

/** Bonus volontairement plafonnés pour préserver l'équilibre du combat. */
internal fun CharacterAttributes.damageMultiplier(): Float =
    1f + (strength.coerceAtLeast(0).coerceAtMost(20) * 0.0075f)

internal fun CharacterAttributes.bonusMaxHealth(): Int =
    endurance.coerceAtLeast(0).coerceAtMost(20) * 3

internal fun CharacterAttributes.dodgeBonusMeters(): Float =
    agility.coerceAtLeast(0).coerceAtMost(20) * 0.005f

internal fun CharacterAttributes.remainingPoints(level: Int): Int =
    (earnedAttributePoints(level) - spentPoints).coerceAtLeast(0)
