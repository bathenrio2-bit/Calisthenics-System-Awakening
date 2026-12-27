package com.awakening.calisthenics

/**
 * Combat tuning and visual identity for a deity's signature ability.
 * The deity-derived hue is stable across sessions; role tuning changes actual gameplay.
 */
internal data class MythicAbilitySignature(
    val color: Int,
    val damageMultiplier: Float,
    val healingBonus: Int,
    val mobilityDistance: Float,
    val controlDuration: Float,
    val knockback: Float,
    val visualStyle: Int
)

internal object MythicAbilityDynamics {
    fun resolve(deityName: String, ability: MythicCombatAbility): MythicAbilitySignature {
        val stableHash = deityName.lowercase().hashCode()
        val hue = ((stableHash.toLong() and 0x7fffffffL) % 360L).toFloat()
        val color = android.graphics.Color.HSVToColor(floatArrayOf(hue, 0.72f, 0.98f))
        val phaseScale = 1f + (ability.phase - 1) * 0.08f
        val role = ability.role.uppercase()
        val roleDamage = when (role) {
            "ASSAUT" -> 1.18f
            "CONTRÔLE" -> 0.86f
            "DÉFENSE" -> 0.58f
            "MOBILITÉ" -> 0.94f
            "SOUTIEN" -> 0.48f
            else -> 0.82f
        }
        val deityVariance = 0.96f + ((stableHash ushr 3) and 7) * 0.01f
        return MythicAbilitySignature(
            color = color,
            damageMultiplier = roleDamage * phaseScale * deityVariance,
            healingBonus = when (role) {
                "DÉFENSE" -> 2 + ability.phase
                "SOUTIEN" -> 4 + ability.phase * 2
                else -> 0
            },
            mobilityDistance = 1.05f + ability.phase * 0.22f + ((stableHash ushr 5) and 3) * 0.05f,
            controlDuration = 0.38f + ability.phase * 0.14f,
            knockback = 1.9f + ability.phase * 0.62f + ((stableHash ushr 7) and 3) * 0.12f,
            visualStyle = (ability.name.lowercase().hashCode() and 0x7fffffff) % 5
        )
    }
}
