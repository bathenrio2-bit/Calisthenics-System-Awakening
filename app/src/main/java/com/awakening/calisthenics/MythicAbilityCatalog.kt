package com.awakening.calisthenics

import android.content.Context
import org.json.JSONObject

internal data class MythicCombatAbility(
    val name: String,
    val role: String,
    val effect: String,
    val phase: Int,
    val cooldownSeconds: Int,
    val energyCost: Int
)

internal object MythicAbilityCatalog {
    fun load(context: Context, deityName: String): List<MythicCombatAbility> {
        return try {
            val json = context.assets.open("models/mythic_model_manifest.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val deities = JSONObject(json).getJSONArray("deities")
            for (index in 0 until deities.length()) {
                val deity = deities.getJSONObject(index)
                if (!deity.optString("deity").equals(deityName, ignoreCase = true)) continue
                val profiles = deity.optJSONArray("abilityProfiles") ?: return emptyList()
                return (0 until profiles.length()).mapNotNull { abilityIndex ->
                    val ability = profiles.optJSONObject(abilityIndex) ?: return@mapNotNull null
                    MythicCombatAbility(
                        name = ability.optString("name"),
                        role = ability.optString("role"),
                        effect = ability.optString("effect"),
                        phase = ability.optInt("phase", 1).coerceIn(1, 3),
                        cooldownSeconds = ability.optInt("cooldownSeconds", 8).coerceAtLeast(1),
                        energyCost = ability.optInt("energyCost", 12).coerceAtLeast(1)
                    )
                }
            }
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}
