package com.awakening.calisthenics

import java.time.LocalDate

/**
 * Règles métier pures de progression, de spécialisation et de maîtrise.
 *
 * Ce fichier ne dépend pas de l'interface Compose : les règles peuvent être
 * vérifiées indépendamment et réutilisées par les différents écrans.
 */
internal fun adaptiveWorkoutTargets(serialized: String): List<Int> {
    val recent = performanceHistoryEntries(serialized).take(7)
    val defaults = listOf(24, 36, 60, 5)
    return defaults.mapIndexed { index, fallback ->
        val values = recent.mapNotNull { it.getOrNull(index + 1)?.toIntOrNull() }.filter { it > 0 }
        if (values.isEmpty()) fallback else {
            val baseline = values.average()
            val increment = if (index == 2) 5.0 else 1.0
            val proposed = kotlin.math.ceil(baseline * 1.05).toInt().coerceAtLeast((baseline + increment).toInt())
            val safeCap = kotlin.math.ceil(baseline * 1.10).toInt().coerceAtLeast(proposed)
            proposed.coerceAtMost(safeCap).coerceAtLeast(1)
        }
    }
}


internal data class PhysicalSpecialization(val title: String, val focus: String, val score: Int, val attribute: String)

internal data class SpecializationCombatBonus(
    val damageMultiplier: Float = 1f,
    val incomingDamageMultiplier: Float = 1f,
    val dodgeDistanceBonus: Float = 0f,
    val counterDamageBonus: Int = 0,
    val parryHealBonus: Int = 0,
    val hitHealRatio: Float = 0f
)

internal data class RelicSynergyBonus(
    val damageMultiplier: Float = 1f,
    val incomingDamageMultiplier: Float = 1f,
    val dodgeDistanceBonus: Float = 0f,
    val hitHealRatio: Float = 0f
)

/** Synergies mesurées entre la relique équipée et la voie physique dominante. */
internal fun relicSpecializationSynergy(relicPower: String, attribute: String, tier: Int): RelicSynergyBonus {
    val rank = tier.coerceIn(0, 3).toFloat()
    val step = rank / 3f
    return when (relicPower) {
        "solar" -> if (attribute == "ENDURANCE") RelicSynergyBonus(incomingDamageMultiplier = 1f - 0.045f * step) else RelicSynergyBonus()
        "dragon" -> if (attribute == "MOBILITÉ") RelicSynergyBonus(dodgeDistanceBonus = 0.42f * step) else RelicSynergyBonus()
        "yggdrasil" -> if (attribute == "ENDURANCE") RelicSynergyBonus(hitHealRatio = 0.045f * step) else RelicSynergyBonus()
        "menhir" -> if (attribute == "ENDURANCE") RelicSynergyBonus(incomingDamageMultiplier = 1f - 0.035f * step) else RelicSynergyBonus()
        "jaguar" -> if (attribute == "FORCE") RelicSynergyBonus(damageMultiplier = 1f + 0.045f * step) else RelicSynergyBonus()
        "babylon" -> if (attribute == "FORCE") RelicSynergyBonus(damageMultiplier = 1f + 0.04f * step) else RelicSynergyBonus()
        "lotus" -> if (attribute == "ENDURANCE") RelicSynergyBonus(hitHealRatio = 0.04f * step) else RelicSynergyBonus()
        "bakunawa" -> if (attribute == "FORCE") RelicSynergyBonus(hitHealRatio = 0.04f * step) else RelicSynergyBonus()
        "mask" -> if (attribute == "MOBILITÉ") RelicSynergyBonus(dodgeDistanceBonus = 0.30f * step) else RelicSynergyBonus()
        "olympus" -> if (attribute == "FORCE") RelicSynergyBonus(damageMultiplier = 1f + 0.035f * step) else RelicSynergyBonus()
        else -> RelicSynergyBonus()
    }
}

/** Bonus de combat propres à chaque combinaison classe / voie physique. */
internal fun specializationCombatBonus(playerClass: String, attribute: String, tier: Int): SpecializationCombatBonus {
    val rank = tier.coerceIn(0, 3).toFloat()
    return when (playerClass) {
        "Mage" -> when (attribute) {
            "FORCE" -> SpecializationCombatBonus(damageMultiplier = 1f + rank * 0.035f)
            "ENDURANCE" -> SpecializationCombatBonus(incomingDamageMultiplier = 1f - rank * 0.035f)
            else -> SpecializationCombatBonus(dodgeDistanceBonus = rank * 0.16f)
        }
        "Guerrier" -> when (attribute) {
            "FORCE" -> SpecializationCombatBonus(damageMultiplier = 1f + rank * 0.03f)
            "ENDURANCE" -> SpecializationCombatBonus(incomingDamageMultiplier = 1f - rank * 0.04f)
            else -> SpecializationCombatBonus(dodgeDistanceBonus = rank * 0.10f, counterDamageBonus = (rank * 2f).toInt())
        }
        "Chevalier de la mort" -> when (attribute) {
            "FORCE" -> SpecializationCombatBonus(damageMultiplier = 1f + rank * 0.025f, hitHealRatio = rank * 0.02f)
            "ENDURANCE" -> SpecializationCombatBonus(incomingDamageMultiplier = 1f - rank * 0.03f)
            else -> SpecializationCombatBonus(dodgeDistanceBonus = rank * 0.14f, hitHealRatio = rank * 0.01f)
        }
        "Voleur" -> when (attribute) {
            "FORCE" -> SpecializationCombatBonus(damageMultiplier = 1f + rank * 0.025f)
            "ENDURANCE" -> SpecializationCombatBonus(incomingDamageMultiplier = 1f - rank * 0.02f, parryHealBonus = (rank * 2f).toInt())
            else -> SpecializationCombatBonus(damageMultiplier = 1f + rank * 0.01f, dodgeDistanceBonus = rank * 0.20f)
        }
        else -> SpecializationCombatBonus()
    }
}

internal fun physicalSpecialization(playerClass: String, strength: Int, endurance: Int, mobility: Int): PhysicalSpecialization {
    val attributes = listOf("FORCE" to strength, "ENDURANCE" to endurance, "MOBILITÉ" to mobility)
    val dominant = attributes.maxByOrNull { it.second } ?: ("FORCE" to 1)
    val title = when (playerClass) {
        "Mage" -> when (dominant.first) {
            "FORCE" -> "MAGE DE BATAILLE"
            "ENDURANCE" -> "ARCHIMAGE DU TEMPS LONG"
            else -> "TISSEUR DE FLUX"
        }
        "Guerrier" -> when (dominant.first) {
            "FORCE" -> "BRISEUR DE LIGNES"
            "ENDURANCE" -> "REMpart INÉBRANLABLE"
            else -> "DUELLISTE D'ACIER"
        }
        "Chevalier de la mort" -> when (dominant.first) {
            "FORCE" -> "EXÉCUTEUR NÉCROTIQUE"
            "ENDURANCE" -> "GARDE DU TOMBEAU"
            else -> "FANTÔME DES CRYPTES"
        }
        "Voleur" -> when (dominant.first) {
            "FORCE" -> "LAME ASSASSINE"
            "ENDURANCE" -> "CHASSEUR INFATIGABLE"
            else -> "OMBRE INSaisissable"
        }
        else -> "ÉVEIL PHYSIQUE"
    }
    val focus = when (dominant.first) {
        "FORCE" -> "La force est ton aptitude dominante."
        "ENDURANCE" -> "L'endurance est ton aptitude dominante."
        else -> "La mobilité est ton aptitude dominante."
    }
    return PhysicalSpecialization(title, focus, dominant.second, dominant.first)
}

internal fun specializationRank(score: Int): Pair<String, Int> = when {
    score >= 50 -> "MAÎTRISE" to 50
    score >= 25 -> "CONFIRMÉ" to 50
    score >= 10 -> "ÉVEILLÉ" to 25
    else -> "APPRENTI" to 10
}

internal fun performanceHistoryEntries(serialized: String): List<List<String>> =
    serialized.split("|").mapNotNull { row ->
        val fields = row.split(",")
        if (fields.size == 5 && runCatching { LocalDate.parse(fields[0]) }.isSuccess) fields else null
    }.sortedByDescending { it[0] }

internal fun relicCollectionRank(count: Int): Int = when {
    count >= 10 -> 3
    count >= 6 -> 2
    count >= 3 -> 1
    else -> 0
}

internal fun relicCollectionDescription(count: Int): String = when (relicCollectionRank(count)) {
    3 -> "CONCORDANCE III • +10 % dégâts • +10 PV maximum"
    2 -> "CONCORDANCE II • +6 % dégâts • +5 PV maximum"
    1 -> "CONCORDANCE I • +3 % dégâts"
    else -> "Trouve 3 reliques pour éveiller la Concordance mythique."
}

internal fun bossCodexEntries(serialized: String): List<Pair<String, Int>> =
    serialized.split("|").mapNotNull { entry ->
        val name = entry.substringBefore("=")
        val wins = entry.substringAfter("=", "").toIntOrNull()
        if (name.isNotBlank() && wins != null && wins > 0) name to wins else null
    }

internal fun bossCodexTitle(totalWins: Int): String = when {
    totalWins >= 20 -> "FLÉAU DES TITANS"
    totalWins >= 10 -> "BRISEUR DE LÉGENDES"
    totalWins >= 5 -> "CHASSEUR MYTHIQUE"
    totalWins >= 1 -> "INITIÉ DU BESTIAIRE"
    else -> "AUCUN BOSS VAINCU"
}

internal fun bossMasteryRank(wins: Int): Int = when {
    wins >= 20 -> 5
    wins >= 10 -> 4
    wins >= 5 -> 3
    wins >= 3 -> 2
    wins >= 1 -> 1
    else -> 0
}

internal fun bossMasteryLabel(wins: Int): String = when (bossMasteryRank(wins)) {
    5 -> "FLÉAU"
    4 -> "LÉGENDAIRE"
    3 -> "VÉTÉRAN"
    2 -> "CONFIRMÉ"
    1 -> "INITIÉ"
    else -> "INCONNU"
}

internal fun bossMasteryProgress(wins: Int): Float = when {
    wins >= 20 -> 1f
    wins >= 10 -> (wins - 10) / 10f
    wins >= 5 -> (wins - 5) / 5f
    wins >= 3 -> (wins - 3) / 2f
    else -> wins.coerceAtLeast(0) / 3f
}

internal fun bossMasteryNextMilestone(wins: Int): String = when {
    wins >= 20 -> "Maîtrise maximale atteinte"
    wins >= 10 -> "Prochain rang : 20 victoires"
    wins >= 5 -> "Prochain rang : 10 victoires"
    wins >= 3 -> "Prochain rang : 5 victoires"
    wins >= 1 -> "Prochain rang : 3 victoires"
    else -> "Première victoire requise"
}

internal fun bossBountyPercent(wins: Int): Int = when {
    wins >= 20 -> 20
    wins >= 10 -> 15
    wins >= 5 -> 10
    wins >= 3 -> 5
    else -> 0
}

