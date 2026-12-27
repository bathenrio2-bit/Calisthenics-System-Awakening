package com.awakening.calisthenics

/**
 * Progression centrale du personnage.
 *
 * Le niveau reste compatible avec l'echelle XP historique (500 XP par niveau)
 * afin de ne pas invalider la progression deja enregistree.
 */
internal data class PlayerProgression(
    val level: Int,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int,
    val title: String,
    val progress: Float,
    val combatDamageMultiplier: Float,
    val bonusMaxHealth: Int
)

internal fun playerProgression(totalXp: Int): PlayerProgression {
    val safeXp = totalXp.coerceAtLeast(0)
    val level = safeXp / 500 + 1
    val xpIntoLevel = safeXp % 500
    val title = when {
        level >= 21 -> "LÉGENDE VIVANTE"
        level >= 16 -> "FLÉAU MYTHIQUE"
        level >= 11 -> "CHAMPION DES PANTHÉONS"
        level >= 7 -> "CHASSEUR DE DIVINITÉS"
        level >= 4 -> "ÉVEILLÉ"
        level >= 2 -> "COMBATTANT"
        else -> "NOVICE"
    }
    val masterySteps = (level - 1).coerceIn(0, 20)
    return PlayerProgression(
        level = level,
        xpIntoLevel = xpIntoLevel,
        xpForNextLevel = 500,
        title = title,
        progress = (xpIntoLevel / 500f).coerceIn(0f, 1f),
        combatDamageMultiplier = 1f + masterySteps * 0.0025f,
        bonusMaxHealth = masterySteps * 2
    )
}
