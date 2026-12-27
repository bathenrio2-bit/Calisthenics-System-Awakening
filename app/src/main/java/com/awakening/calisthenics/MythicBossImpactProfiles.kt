package com.awakening.calisthenics

/**
 * Profil de réaction déterministe d'un boss.
 *
 * Chaque identité de divinité produit ses propres résistances et sa propre signature
 * directionnelle. Les valeurs sont calculées depuis le nom, la culture et le panthéon :
 * aucun boss ne dépend d'un profil partagé par simple catégorie visuelle.
 */
internal data class MythicBossImpactProfile(
    val identityKey: String,
    val archetype: String,
    val lightKnockback: Float,
    val heavyKnockback: Float,
    val counterKnockback: Float,
    val divineKnockback: Float,
    val lightStagger: Float,
    val heavyStagger: Float,
    val counterStagger: Float,
    val breachImpulse: Float,
    val breachStagger: Float,
    val lateralBias: Float,
    val turnImpulse: Float,
    val recovery: Float,
    val adaptationStyle: String,
    val adaptationThreshold: Int,
    val adaptationDamage: Int,
    val adaptiveGuardMultiplier: Float,
    val sidestepDistance: Float,
    val interruptStagger: Float
) {
    fun knockbackFor(kind: String): Float = when (kind) {
        "HEAVY" -> heavyKnockback
        "COUNTER" -> counterKnockback
        "DIVINE" -> divineKnockback
        else -> lightKnockback
    }

    fun staggerFor(kind: String): Float = when (kind) {
        "HEAVY" -> heavyStagger
        "COUNTER" -> counterStagger
        else -> lightStagger
    }
}

internal object MythicBossImpactProfiles {
    private val adaptationStyles = arrayOf("PUNISH", "EVADE", "GUARD", "INTERRUPT")
    private val archetypes = arrayOf(
        "TITAN", "DUELLISTE", "SPECTRE", "COLOSSAL", "PRÉDATEUR",
        "GARDIEN", "ÉLÉMENTAIRE", "TRICKSTER", "SERPENTIN", "SENTINELLE",
        "BERSERKER", "ORACLE"
    )

    private fun unit(seed: Int, salt: Int): Float {
        var value = seed xor (salt * 0x45d9f3b)
        value = (value xor (value ushr 16)) * 0x45d9f3b
        value = (value xor (value ushr 16)) * 0x45d9f3b
        value = value xor (value ushr 16)
        return (value ushr 8).toFloat() / 0x00FFFFFF.toFloat()
    }

    fun resolve(name: String, culture: String, pantheon: String): MythicBossImpactProfile {
        val identity = "$pantheon|$culture|$name".trim().lowercase()
        val seed = identity.fold(0x811C9DC5.toInt()) { hash, char ->
            (hash xor char.code) * 0x01000193
        }
        fun range(salt: Int, min: Float, max: Float) = min + (max - min) * unit(seed, salt)
        return MythicBossImpactProfile(
            identityKey = identity,
            archetype = archetypes[(unit(seed, 1) * archetypes.size).toInt().coerceIn(0, archetypes.lastIndex)],
            lightKnockback = range(2, 0.58f, 1.18f),
            heavyKnockback = range(3, 0.72f, 1.42f),
            counterKnockback = range(4, 0.78f, 1.48f),
            divineKnockback = range(5, 0.66f, 1.32f),
            lightStagger = range(6, 0.48f, 1.08f),
            heavyStagger = range(7, 0.58f, 1.38f),
            counterStagger = range(8, 0.62f, 1.42f),
            breachImpulse = range(9, 1.12f, 1.48f),
            breachStagger = range(10, 1.12f, 1.52f),
            lateralBias = range(11, -0.34f, 0.34f),
            turnImpulse = range(12, 0.10f, 0.34f) * if (unit(seed, 13) >= 0.5f) 1f else -1f,
            recovery = range(14, 0.78f, 1.34f),
            adaptationStyle = adaptationStyles[(unit(seed, 15) * adaptationStyles.size).toInt().coerceIn(0, adaptationStyles.lastIndex)],
            adaptationThreshold = 2 + (unit(seed, 16) * 3f).toInt(),
            adaptationDamage = 3 + (unit(seed, 17) * 5f).toInt(),
            adaptiveGuardMultiplier = range(18, 0.72f, 0.90f),
            sidestepDistance = range(19, 0.34f, 0.82f),
            interruptStagger = range(20, 0.48f, 0.76f)
        )
    }
}
