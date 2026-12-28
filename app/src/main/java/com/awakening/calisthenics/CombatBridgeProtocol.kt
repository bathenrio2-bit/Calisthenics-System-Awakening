package com.awakening.calisthenics

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/** Stable identifiers shared by the native host and the Unreal runtime. */
internal enum class AwakeningCombatClass(val wireId: String) {
    MAGE("mage"),
    WARRIOR("warrior"),
    DEATH_KNIGHT("death_knight"),
    THIEF("thief");

    companion object {
        fun fromExistingLabel(label: String): AwakeningCombatClass? = when (
            label.trim().lowercase(Locale.ROOT)
        ) {
            "mage" -> MAGE
            "guerrier", "warrior" -> WARRIOR
            "chevalier de la mort", "death knight", "death_knight", "deathknight" -> DEATH_KNIGHT
            "voleur", "thief" -> THIEF
            else -> null
        }
    }
}

internal data class CombatPlayerSnapshot(
    val classId: AwakeningCombatClass,
    val level: Int,
    val totalXp: Int,
    val strength: Int,
    val endurance: Int,
    val agility: Int,
    val equippedRelicId: String = ""
) {
    fun isValid(): Boolean =
        level >= 1 && totalXp >= 0 &&
            strength >= 0 && endurance >= 0 && agility >= 0
}

internal data class CombatStartRequest(
    val encounterId: String,
    val day: Int,
    val player: CombatPlayerSnapshot,
    val towerId: String,
    val floor: Int,
    val deityId: String,
    val displayName: String,
    val assetPath: String,
    val musicEnabled: Boolean,
    val qualityTier: String = "auto"
) {
    fun toProtocolJson(messageId: String): String? {
        if (encounterId.isBlank() || messageId.isBlank() || day < 1 ||
            !player.isValid() || towerId.isBlank() || floor < 1 ||
            deityId.isBlank() || displayName.isBlank() || assetPath.isBlank()
        ) return null

        val playerJson = JSONObject()
            .put("classId", player.classId.wireId)
            .put("level", player.level)
            .put("totalXp", player.totalXp)
            .put("strength", player.strength)
            .put("endurance", player.endurance)
            .put("agility", player.agility)
            .put("equippedRelicId", player.equippedRelicId)

        val payload = JSONObject()
            .put("encounterId", encounterId)
            .put("day", day)
            .put("player", playerJson)
            .put("tower", JSONObject().put("towerId", towerId).put("floor", floor))
            .put(
                "boss",
                JSONObject()
                    .put("deityId", deityId)
                    .put("displayName", displayName)
                    .put("assetPath", assetPath)
            )
            .put(
                "settings",
                JSONObject().put("musicEnabled", musicEnabled).put("qualityTier", qualityTier)
            )

        return JSONObject()
            .put("protocolVersion", PROTOCOL_VERSION)
            .put("messageId", messageId)
            .put("type", "StartEncounter")
            .put("payload", payload)
            .toString()
    }
}

internal data class CombatFinishedResult(
    val messageId: String,
    val encounterId: String,
    val bossId: String,
    val outcome: Outcome,
    val durationMs: Long,
    val usedAbilities: List<String>
) {
    enum class Outcome(val wireValue: String) {
        VICTORY("victory"),
        DEFEAT("defeat"),
        ABANDONED("abandoned");

        companion object {
            fun fromWire(value: String): Outcome? = entries.firstOrNull { it.wireValue == value }
        }
    }

    companion object {
        fun parse(json: String): CombatFinishedResult? = runCatching {
            val envelope = JSONObject(json)
            require(envelope.getInt("protocolVersion") == PROTOCOL_VERSION)
            require(envelope.getString("type") == "EncounterFinished")
            val messageId = envelope.getString("messageId")
            val payload = envelope.getJSONObject("payload")
            val outcome = Outcome.fromWire(payload.getString("outcome"))
                ?: return null
            val duration = payload.optLong("durationMs", -1L)
            val abilitiesJson = payload.optJSONArray("usedAbilities") ?: JSONArray()
            val abilities = buildList {
                for (index in 0 until abilitiesJson.length()) {
                    val id = abilitiesJson.optString(index).trim()
                    if (id.isNotEmpty()) add(id)
                }
            }
            require(messageId.isNotBlank())
            require(payload.getString("encounterId").isNotBlank())
            require(payload.getString("bossId").isNotBlank())
            require(duration >= 0L)
            CombatFinishedResult(
                messageId = messageId,
                encounterId = payload.getString("encounterId"),
                bossId = payload.getString("bossId"),
                outcome = outcome,
                durationMs = duration,
                usedAbilities = abilities
            )
        }.getOrNull()
    }
}

internal const val PROTOCOL_VERSION = 1
