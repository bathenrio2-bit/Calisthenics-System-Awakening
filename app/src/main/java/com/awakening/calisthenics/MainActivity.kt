package com.awakening.calisthenics

import android.os.Bundle
import android.content.Context
import android.content.pm.ActivityInfo
import android.view.MotionEvent
import android.graphics.BitmapFactory
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import com.google.android.filament.Engine
import com.google.android.filament.Texture
import java.nio.ByteBuffer
import io.github.sceneview.SceneView
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Size
import io.github.sceneview.rememberCameraManipulator
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.material.setTexture
import io.github.sceneview.material.setParameter
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.CylinderNode
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val Night = Color(0xFF080D1B)
private val Panel = Color(0xFF111B31)
private val Blue = Color(0xFF48C8FF)
private val Purple = Color(0xFF9B7BFF)
private val Muted = Color(0xFF9AAAC5)


/** Composition procédurale originale et déterministe pour chaque divinité. */
private object MythicSoundscape {
    @Volatile private var activeTrack: android.media.AudioTrack? = null
    private val generation = java.util.concurrent.atomic.AtomicInteger(0)

    fun start(towerId: String, deityName: String, theme: String, floor: Int) {
        val token = generation.incrementAndGet()
        stopTrackOnly()
        Thread({
            val sampleRate = 11025
            val seconds = 12
            val count = sampleRate * seconds
            val seed = deityName.hashCode() xor (towerId.hashCode() * 31) xor (floor * 7919)
            val random = java.util.Random(seed.toLong())
            val root = when (theme) {
                "egypt" -> 110.0
                "nordic" -> 98.0
                "east_asian" -> 146.83
                "celtic" -> 130.81
                "indian" -> 123.47
                "ancient_east" -> 116.54
                "mesoamerican" -> 103.83
                "african" -> 130.81
                "tropical" -> 146.83
                else -> 138.59
            }
            val scale = when (theme) {
                "east_asian", "tropical" -> intArrayOf(0, 2, 4, 7, 9, 12, 14)
                "indian" -> intArrayOf(0, 2, 3, 7, 8, 10, 12)
                "egypt", "ancient_east" -> intArrayOf(0, 2, 5, 7, 8, 10, 12)
                "nordic", "gothic" -> intArrayOf(0, 2, 3, 5, 7, 8, 11, 12)
                else -> intArrayOf(0, 2, 4, 5, 7, 9, 11, 12)
            }
            val motif = IntArray(8) { scale[random.nextInt(scale.size)] }
            val pcm = ShortArray(count)
            val twoPi = Math.PI * 2.0
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val fade = (minOf(1.0, t / 1.8) * minOf(1.0, (seconds - t) / 1.8)).coerceAtLeast(0.0)
                val padFreq = root * 0.5
                val pad = kotlin.math.sin(twoPi * padFreq * t) * 0.12 +
                    kotlin.math.sin(twoPi * padFreq * 1.5 * t) * 0.055 +
                    kotlin.math.sin(twoPi * padFreq * 2.01 * t) * 0.025
                val pulse = 0.5 + 0.5 * kotlin.math.sin(twoPi * (0.12 + (floor % 4) * 0.025) * t)
                val beatIndex = (t / 1.5).toInt() % motif.size
                val noteFreq = root * Math.pow(2.0, motif[beatIndex] / 12.0)
                val local = t % 1.5
                val envelope = kotlin.math.exp(-local * 1.8) *
                    (0.5 + 0.5 * kotlin.math.sin(Math.PI * minOf(1.0, local / 1.5)))
                val phase = twoPi * noteFreq * t
                val bell = (kotlin.math.sin(phase) * 0.65 +
                    kotlin.math.sin(phase * 2.01) * 0.22 +
                    kotlin.math.sin(phase * 3.98) * 0.08) * envelope * 0.22
                val lowPulse = kotlin.math.sin(twoPi * root * 0.25 * t) * 0.055 * pulse
                pcm[i] = (((pad + bell + lowPulse) * fade * 0.72).coerceIn(-0.95, 0.95) *
                    Short.MAX_VALUE).toInt().toShort()
            }
            runCatching {
                val track = android.media.AudioTrack.Builder()
                    .setAudioAttributes(android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_GAME)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build())
                    .setAudioFormat(android.media.AudioFormat.Builder()
                        .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO).build())
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(android.media.AudioTrack.MODE_STATIC).build()
                val written = track.write(pcm, 0, pcm.size)
                if (written > 0) {
                    track.setLoopPoints(0, written, -1)
                    if (generation.get() == token) {
                        activeTrack = track
                        track.setVolume(0.24f)
                        track.play()
                    } else track.release()
                } else track.release()
            }
        }, "Awakening-Mythic-Music").start()
    }

    private fun stopTrackOnly() {
        val old = activeTrack
        activeTrack = null
        runCatching { old?.pause(); old?.flush(); old?.release() }
    }

    fun stop() {
        generation.incrementAndGet()
        stopTrackOnly()
    }
}

private fun loadArenaTexture(engine: Engine, context: Context, assetPath: String, srgb: Boolean = true): Texture? {
    return runCatching {
        // Les textures source peuvent être très grandes : on limite le côté le plus long
        // à 1024 px avant de créer le buffer CPU et la texture GPU.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, bounds) }
        var sampleSize = 1
        while (bounds.outWidth / sampleSize > 1024 || bounds.outHeight / sampleSize > 1024) {
            sampleSize *= 2
        }
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = context.assets.open(assetPath).use { BitmapFactory.decodeStream(it, null, decodeOptions) }
            ?: return null
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val buffer = ByteBuffer.allocateDirect(bitmap.width * bitmap.height * 4)
        pixels.forEach { pixel ->
            buffer.put(((pixel shr 16) and 0xFF).toByte())
            buffer.put(((pixel shr 8) and 0xFF).toByte())
            buffer.put((pixel and 0xFF).toByte())
            buffer.put(((pixel ushr 24) and 0xFF).toByte())
        }
        buffer.flip()
        val texture = Texture.Builder()
            .width(bitmap.width)
            .height(bitmap.height)
            .levels(1)
            .sampler(Texture.Sampler.SAMPLER_2D)
            .format(if (srgb) Texture.InternalFormat.SRGB8_A8 else Texture.InternalFormat.RGBA8)
            .build(engine)
        texture.setImage(
            engine, 0,
            Texture.PixelBufferDescriptor(buffer, Texture.Format.RGBA, Texture.Type.UBYTE)
        )
        bitmap.recycle()
        texture
    }.getOrNull()
}




private fun adaptiveWorkoutTargets(serialized: String): List<Int> {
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


private data class PhysicalSpecialization(val title: String, val focus: String, val score: Int, val attribute: String)

private data class SpecializationCombatBonus(
    val damageMultiplier: Float = 1f,
    val incomingDamageMultiplier: Float = 1f,
    val dodgeDistanceBonus: Float = 0f,
    val counterDamageBonus: Int = 0,
    val parryHealBonus: Int = 0,
    val hitHealRatio: Float = 0f
)

private data class RelicSynergyBonus(
    val damageMultiplier: Float = 1f,
    val incomingDamageMultiplier: Float = 1f,
    val dodgeDistanceBonus: Float = 0f,
    val hitHealRatio: Float = 0f
)

/** Synergies mesurées entre la relique équipée et la voie physique dominante. */
private fun relicSpecializationSynergy(relicPower: String, attribute: String, tier: Int): RelicSynergyBonus {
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
private fun specializationCombatBonus(playerClass: String, attribute: String, tier: Int): SpecializationCombatBonus {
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

private fun physicalSpecialization(playerClass: String, strength: Int, endurance: Int, mobility: Int): PhysicalSpecialization {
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

private fun specializationRank(score: Int): Pair<String, Int> = when {
    score >= 50 -> "MAÎTRISE" to 50
    score >= 25 -> "CONFIRMÉ" to 50
    score >= 10 -> "ÉVEILLÉ" to 25
    else -> "APPRENTI" to 10
}

private fun performanceHistoryEntries(serialized: String): List<List<String>> =
    serialized.split("|").mapNotNull { row ->
        val fields = row.split(",")
        if (fields.size == 5 && runCatching { LocalDate.parse(fields[0]) }.isSuccess) fields else null
    }.sortedByDescending { it[0] }

private fun relicCollectionRank(count: Int): Int = when {
    count >= 10 -> 3
    count >= 6 -> 2
    count >= 3 -> 1
    else -> 0
}

private fun relicCollectionDescription(count: Int): String = when (relicCollectionRank(count)) {
    3 -> "CONCORDANCE III • +10 % dégâts • +10 PV maximum"
    2 -> "CONCORDANCE II • +6 % dégâts • +5 PV maximum"
    1 -> "CONCORDANCE I • +3 % dégâts"
    else -> "Trouve 3 reliques pour éveiller la Concordance mythique."
}

private fun bossCodexEntries(serialized: String): List<Pair<String, Int>> =
    serialized.split("|").mapNotNull { entry ->
        val name = entry.substringBefore("=")
        val wins = entry.substringAfter("=", "").toIntOrNull()
        if (name.isNotBlank() && wins != null && wins > 0) name to wins else null
    }

private fun bossCodexTitle(totalWins: Int): String = when {
    totalWins >= 20 -> "FLÉAU DES TITANS"
    totalWins >= 10 -> "BRISEUR DE LÉGENDES"
    totalWins >= 5 -> "CHASSEUR MYTHIQUE"
    totalWins >= 1 -> "INITIÉ DU BESTIAIRE"
    else -> "AUCUN BOSS VAINCU"
}

private fun bossMasteryRank(wins: Int): Int = when {
    wins >= 20 -> 5
    wins >= 10 -> 4
    wins >= 5 -> 3
    wins >= 3 -> 2
    wins >= 1 -> 1
    else -> 0
}

private fun bossMasteryLabel(wins: Int): String = when (bossMasteryRank(wins)) {
    5 -> "FLÉAU"
    4 -> "LÉGENDAIRE"
    3 -> "VÉTÉRAN"
    2 -> "CONFIRMÉ"
    1 -> "INITIÉ"
    else -> "INCONNU"
}

private fun bossMasteryProgress(wins: Int): Float = when {
    wins >= 20 -> 1f
    wins >= 10 -> (wins - 10) / 10f
    wins >= 5 -> (wins - 5) / 5f
    wins >= 3 -> (wins - 3) / 2f
    else -> wins.coerceAtLeast(0) / 3f
}

private fun bossMasteryNextMilestone(wins: Int): String = when {
    wins >= 20 -> "Maîtrise maximale atteinte"
    wins >= 10 -> "Prochain rang : 20 victoires"
    wins >= 5 -> "Prochain rang : 10 victoires"
    wins >= 3 -> "Prochain rang : 5 victoires"
    wins >= 1 -> "Prochain rang : 3 victoires"
    else -> "Première victoire requise"
}

private fun bossBountyPercent(wins: Int): Int = when {
    wins >= 20 -> 20
    wins >= 10 -> 15
    wins >= 5 -> 10
    wins >= 3 -> 5
    else -> 0
}

private data class MythicTower(
    val id: String,
    val name: String,
    val culture: String,
    val theme: String,
    val symbol: String,
    val deities: List<Triple<String, String, String>>
)

private val mythicTowers = listOf(
    MythicTower("greek", "Tour de l'Olympe", "Mythologie grecque", "classical", "⚡", listOf(
        Triple("Zeus", "Mythologie grecque", "⚡"), Triple("Héra", "Mythologie grecque", "👑"), Triple("Poséidon", "Mythologie grecque", "🔱"),
        Triple("Athéna", "Mythologie grecque", "🦉"), Triple("Arès", "Mythologie grecque", "⚔️"), Triple("Apollon", "Mythologie grecque", "☀️"),
        Triple("Artémis", "Mythologie grecque", "🏹"), Triple("Déméter", "Mythologie grecque", "🌾"), Triple("Aphrodite", "Mythologie grecque", "🌹"),
        Triple("Hermès", "Mythologie grecque", "🪽"), Triple("Héphaïstos", "Mythologie grecque", "🔥"), Triple("Hadès", "Mythologie grecque", "💀")
    )),
    MythicTower("egypt", "Tour des Sables éternels", "Mythologie égyptienne", "egypt", "𓂀", listOf(
        Triple("Rê", "Mythologie égyptienne", "☀️"), Triple("Anubis", "Mythologie égyptienne", "🐺"), Triple("Osiris", "Mythologie égyptienne", "⚰️"),
        Triple("Isis", "Mythologie égyptienne", "🪽"), Triple("Horus", "Mythologie égyptienne", "🦅"), Triple("Seth", "Mythologie égyptienne", "🌪️"),
        Triple("Thot", "Mythologie égyptienne", "📜"), Triple("Bastet", "Mythologie égyptienne", "🐈"), Triple("Hathor", "Mythologie égyptienne", "🎶"),
        Triple("Sekhmet", "Mythologie égyptienne", "🦁"), Triple("Sobek", "Mythologie égyptienne", "🐊"), Triple("Amon", "Mythologie égyptienne", "👑")
    )),
    MythicTower("norse", "Tour des Neuf Royaumes", "Mythologie nordique", "nordic", "ᚱ", listOf(
        Triple("Odin", "Mythologie nordique", "🪶"), Triple("Thor", "Mythologie nordique", "🔨"), Triple("Loki", "Mythologie nordique", "🃏"),
        Triple("Freyja", "Mythologie nordique", "🐈"), Triple("Freyr", "Mythologie nordique", "🌿"), Triple("Týr", "Mythologie nordique", "⚔️"),
        Triple("Heimdall", "Mythologie nordique", "🌈"), Triple("Frigg", "Mythologie nordique", "👑"), Triple("Baldr", "Mythologie nordique", "✨"),
        Triple("Hel", "Mythologie nordique", "💀"), Triple("Njörd", "Mythologie nordique", "🌊"), Triple("Surtr", "Mythologie nordique", "🔥")
    )),
    MythicTower("japan", "Tour des Kami", "Mythologie japonaise", "east_asian", "⛩️", listOf(
        Triple("Amaterasu", "Mythologie japonaise", "☀️"), Triple("Tsukuyomi", "Mythologie japonaise", "🌙"), Triple("Susanoo", "Mythologie japonaise", "🌊"),
        Triple("Izanagi", "Mythologie japonaise", "🗡️"), Triple("Izanami", "Mythologie japonaise", "🖤"), Triple("Inari", "Mythologie japonaise", "🦊"),
        Triple("Raijin", "Mythologie japonaise", "⚡"), Triple("Fūjin", "Mythologie japonaise", "🌬️"), Triple("Hachiman", "Mythologie japonaise", "🏹"),
        Triple("Benzaiten", "Mythologie japonaise", "🎼"), Triple("Ōkuninushi", "Mythologie japonaise", "🌱"), Triple("Ryūjin", "Mythologie japonaise", "🐉")
    )),
    MythicTower("china", "Tour des Cieux célestes", "Mythologie chinoise", "east_asian", "🐉", listOf(
        Triple("Empereur de Jade", "Mythologie chinoise", "👑"), Triple("Nuwa", "Mythologie chinoise", "🐍"), Triple("Fuxi", "Mythologie chinoise", "☯️"),
        Triple("Shennong", "Mythologie chinoise", "🌿"), Triple("Xiwangmu", "Mythologie chinoise", "🍑"), Triple("Guanyin", "Mythologie chinoise", "🪷"),
        Triple("Nezha", "Mythologie chinoise", "🔥"), Triple("Erlang Shen", "Mythologie chinoise", "👁️"), Triple("Lei Gong", "Mythologie chinoise", "⚡"),
        Triple("Chang'e", "Mythologie chinoise", "🌙"), Triple("Gonggong", "Mythologie chinoise", "🌊"), Triple("Ao Guang", "Mythologie chinoise", "🐲")
    )),
    MythicTower("celtic", "Tour des anciens menhirs", "Mythologie celtique", "celtic", "☘️", listOf(
        Triple("Dagda", "Mythologie celtique", "🥁"), Triple("Morrigan", "Mythologie celtique", "🐦‍⬛"), Triple("Lugh", "Mythologie celtique", "☀️"),
        Triple("Brigid", "Mythologie celtique", "🔥"), Triple("Cernunnos", "Mythologie celtique", "🦌"), Triple("Nuada", "Mythologie celtique", "⚔️"),
        Triple("Manannán", "Mythologie celtique", "🌊"), Triple("Aengus", "Mythologie celtique", "💘"), Triple("Danu", "Mythologie celtique", "🌿"),
        Triple("Epona", "Mythologie celtique", "🐎"), Triple("Belenos", "Mythologie celtique", "☀️"), Triple("Balor", "Mythologie celtique", "👁️")
    )),
    MythicTower("slavic", "Tour des esprits anciens", "Mythologie slave", "gothic", "🌲", listOf(
        Triple("Perun", "Mythologie slave", "⚡"), Triple("Veles", "Mythologie slave", "🐍"), Triple("Mokosh", "Mythologie slave", "🧵"),
        Triple("Svarog", "Mythologie slave", "🔥"), Triple("Dazhbog", "Mythologie slave", "☀️"), Triple("Stribog", "Mythologie slave", "🌬️"),
        Triple("Morana", "Mythologie slave", "❄️"), Triple("Lada", "Mythologie slave", "🌸"), Triple("Jarilo", "Mythologie slave", "🌱"),
        Triple("Rod", "Mythologie slave", "✨"), Triple("Simargl", "Mythologie slave", "🐕"), Triple("Chernobog", "Mythologie slave", "🌑")
    )),
    MythicTower("hindu", "Tour du mont Meru", "Mythologie hindoue", "indian", "🪷", listOf(
        Triple("Brahma", "Mythologie hindoue", "📿"), Triple("Vishnu", "Mythologie hindoue", "🪷"), Triple("Shiva", "Mythologie hindoue", "🔱"),
        Triple("Lakshmi", "Mythologie hindoue", "🌺"), Triple("Saraswati", "Mythologie hindoue", "🎼"), Triple("Parvati", "Mythologie hindoue", "🌸"),
        Triple("Ganesha", "Mythologie hindoue", "🐘"), Triple("Kartikeya", "Mythologie hindoue", "🦚"), Triple("Hanuman", "Mythologie hindoue", "🐒"),
        Triple("Indra", "Mythologie hindoue", "⚡"), Triple("Kali", "Mythologie hindoue", "🗡️"), Triple("Yama", "Mythologie hindoue", "💀")
    )),
    MythicTower("mesopotamia", "Tour de Babylone", "Mythologie mésopotamienne", "ancient_east", "𒀭", listOf(
        Triple("Anu", "Mythologie mésopotamienne", "✨"), Triple("Enlil", "Mythologie mésopotamienne", "🌪️"), Triple("Enki", "Mythologie mésopotamienne", "🌊"),
        Triple("Inanna", "Mythologie mésopotamienne", "⭐"), Triple("Ereshkigal", "Mythologie mésopotamienne", "💀"), Triple("Nanna", "Mythologie mésopotamienne", "🌙"),
        Triple("Utu", "Mythologie mésopotamienne", "☀️"), Triple("Ninhursag", "Mythologie mésopotamienne", "🌿"), Triple("Nergal", "Mythologie mésopotamienne", "🔥"),
        Triple("Marduk", "Mythologie mésopotamienne", "🐉"), Triple("Tiamat", "Mythologie mésopotamienne", "🌊"), Triple("Ashur", "Mythologie mésopotamienne", "🦅")
    )),
    MythicTower("maya", "Tour des cités mayas", "Mythologie maya", "mesoamerican", "🌞", listOf(
        Triple("Itzamna", "Mythologie maya", "🐍"), Triple("Kukulkan", "Mythologie maya", "🐉"), Triple("Chaac", "Mythologie maya", "🌧️"),
        Triple("Ix Chel", "Mythologie maya", "🌙"), Triple("Ah Puch", "Mythologie maya", "💀"), Triple("Kinich Ahau", "Mythologie maya", "☀️"),
        Triple("Hun Hunahpu", "Mythologie maya", "🌽"), Triple("Ixbalanque", "Mythologie maya", "🐆"), Triple("Hunahpu", "Mythologie maya", "🏹"),
        Triple("Yum Kaax", "Mythologie maya", "🌽"), Triple("Ek Chuah", "Mythologie maya", "🦂"), Triple("Huracan", "Mythologie maya", "🌪️")
    )),
    MythicTower("yoruba", "Tour des Orishas", "Mythologie yoruba", "african", "🪘", listOf(
        Triple("Olodumare", "Mythologie yoruba", "✨"), Triple("Obatala", "Mythologie yoruba", "⚪"), Triple("Ogun", "Mythologie yoruba", "⚒️"),
        Triple("Shango", "Mythologie yoruba", "⚡"), Triple("Yemoja", "Mythologie yoruba", "🌊"), Triple("Oshun", "Mythologie yoruba", "🌻"),
        Triple("Oya", "Mythologie yoruba", "🌪️"), Triple("Eshu", "Mythologie yoruba", "🗝️"), Triple("Orunmila", "Mythologie yoruba", "📜"),
        Triple("Osanyin", "Mythologie yoruba", "🌿"), Triple("Babalu-Aye", "Mythologie yoruba", "🩹"), Triple("Olokun", "Mythologie yoruba", "🐚")
    )),
    MythicTower("polynesia", "Tour des océans primordiaux", "Mythologie polynésienne", "tropical", "🌊", listOf(
        Triple("Tangaroa", "Mythologie polynésienne", "🌊"), Triple("Tane", "Mythologie polynésienne", "🌳"), Triple("Tu", "Mythologie polynésienne", "⚔️"),
        Triple("Rongo", "Mythologie polynésienne", "🌾"), Triple("Haumia", "Mythologie polynésienne", "🌿"), Triple("Tawhirimatea", "Mythologie polynésienne", "🌬️"),
        Triple("Ruaumoko", "Mythologie polynésienne", "🌋"), Triple("Hina", "Mythologie polynésienne", "🌙"), Triple("Pele", "Mythologie hawaïenne", "🔥"),
        Triple("Kanaloa", "Mythologie hawaïenne", "🐙"), Triple("Lono", "Mythologie hawaïenne", "🌧️"), Triple("Maui", "Mythologie polynésienne", "🪝")
    ))
)

private fun divineSealIds(serialized: String): Set<String> =
    serialized.split("|").filter { it.isNotBlank() }.toSet()

private fun divineSealDamageBonus(serialized: String): Float =
    divineSealIds(serialized).count { it in setOf("greek", "japan", "slavic", "mesopotamia", "yoruba") } * 0.02f

private fun divineSealVitalityBonus(serialized: String): Int =
    divineSealIds(serialized).count { it in setOf("egypt", "china", "hindu", "polynesia") } * 3

private fun divineSealGuardBonus(serialized: String): Float =
    divineSealIds(serialized).count { it in setOf("norse", "celtic", "maya") } * 0.02f

private fun divineSealPassive(towerId: String): String = when (towerId) {
    "greek" -> "Ferveur de l'Olympe • dégâts +2 %"
    "egypt" -> "Souffle de Rê • vitalité +3 PV"
    "norse" -> "Rugissement d'Asgard • dégâts subis -2 %"
    "japan" -> "Grâce des Kami • dégâts +2 %"
    "china" -> "Mandat céleste • vitalité +3 PV"
    "celtic" -> "Bénédiction des menhirs • dégâts subis -2 %"
    "slavic" -> "Foudre de Perun • dégâts +2 %"
    "hindu" -> "Éveil du mont Meru • vitalité +3 PV"
    "mesopotamia" -> "Sagesse de Babylone • dégâts +2 %"
    "maya" -> "Protection des anciens • dégâts subis -2 %"
    "yoruba" -> "Force des Orishas • dégâts +2 %"
    "polynesia" -> "Vigueur des océans • vitalité +3 PV"
    else -> "Sceau divin"
}

private fun towerWins(serialized: String, towerId: String, floor: Int): Int =
    serialized.split("|").firstOrNull { it.substringBefore("=") == "$towerId:$floor" }
        ?.substringAfter("=")?.toIntOrNull()?.coerceAtLeast(0) ?: 0

private fun towerClearedFloors(serialized: String, towerId: String): Int =
    (1..12).count { floor -> towerWins(serialized, towerId, floor) > 0 }

private fun relicMasteryPoints(serialized: String, relic: String): Int =
    if (relic.isBlank()) 0 else serialized.split("|").firstOrNull { it.substringBefore("=") == relic }
        ?.substringAfter("=")?.toIntOrNull()?.coerceAtLeast(0) ?: 0

private fun relicMasteryLevel(points: Int): Int = when {
    points >= 9 -> 4
    points >= 5 -> 3
    points >= 2 -> 2
    else -> 1
}

private fun relicMasteryProgress(points: Int): Float = when {
    points >= 9 -> 1f
    points >= 5 -> (points - 5) / 4f
    points >= 2 -> (points - 2) / 3f
    else -> points / 2f
}

private fun relicMasteryLabel(points: Int): String {
    val roman = listOf("I", "II", "III", "IV")[relicMasteryLevel(points) - 1]
    return "MAÎTRISE $roman • $points victoire(s) de boss"
}

private fun relicPassiveDescription(relic: String, mastery: Int = 1): String {
    val rank = mastery.coerceIn(1, 4)
    return when (relic) {
    "Cœur solaire d'Amon" -> "+${18 + (rank - 1) * 4} PV maximum • survivabilité solaire"
    "Perle du dragon céleste" -> "+${"%.2f".format(0.35f + rank * 0.10f)} m de portée d'esquive"
    "Rune éternelle d'Yggdrasil" -> "−${4 + rank} dégâts reçus à chaque impact"
    "Serment des anciens menhirs" -> "+${6 + rank * 2} PV supplémentaires lors d'une parade parfaite"
    "Disque du soleil jaguar" -> "Les combos gagnent ${5 + rank} % de dégâts supplémentaires par frappe"
    "Sceau astral de Babylone" -> "+${15 + rank * 3} % de dégâts avec le pouvoir éveillé"
    "Lotus immortel de Vishnu" -> "Le pouvoir restaure aussi ${22 + rank * 3} % des dégâts infligés en PV"
    "Écaille sacrée du Bakunawa" -> "Les attaques de base rendent ${10 + rank * 2} % des dégâts en PV"
    "Masque ancestral des esprits" -> "+${6 + rank * 2} PV restaurés lors d'une esquive"
    "Lauriers d'or de l'Olympe" -> "+${8 + rank * 2} % de dégâts contre les boss"
    else -> "Aucun pouvoir passif identifié"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("awakening_progress", MODE_PRIVATE)
        setContent {
            var completed by rememberSaveable { mutableStateOf(prefs.getBoolean("day1_done", false)) }
            var totalXp by rememberSaveable { mutableIntStateOf(prefs.getInt("total_xp", if (completed) 120 else 0)) }
            var bonusXp by rememberSaveable { mutableIntStateOf(prefs.getInt("bonus_xp", 0)) }
            var streak by rememberSaveable { mutableIntStateOf(prefs.getInt("streak", if (completed) 1 else 0)) }
            var disciplineRank by rememberSaveable { mutableIntStateOf(prefs.getInt("discipline_rank", 1)) }
            var lastWorkoutDate by rememberSaveable { mutableStateOf(prefs.getString("last_workout_date", if (completed) LocalDate.now().toString() else null)) }
            var message by rememberSaveable { mutableStateOf("") }
            var showReward by rememberSaveable { mutableStateOf(false) }
            var showBattle by rememberSaveable { mutableStateOf(false) }
            var showTowers by rememberSaveable { mutableStateOf(false) }
            var selectedTowerId by rememberSaveable { mutableStateOf("") }
            var selectedTowerFloor by rememberSaveable { mutableIntStateOf(1) }
            var towerProgress by rememberSaveable { mutableStateOf(prefs.getString("tower_progress", "") ?: "") }
            var divineSeals by rememberSaveable { mutableStateOf(prefs.getString("divine_seals", "") ?: "") }
            var battleDay by rememberSaveable { mutableIntStateOf(prefs.getInt("completed_sessions", 0) + 1) }
            var bestiaryStartDate by rememberSaveable { mutableStateOf(prefs.getString("bestiary_cycle_start", null)) }
            var completedSessions by rememberSaveable { mutableIntStateOf(prefs.getInt("completed_sessions", 0)) }
            var totalPushups by rememberSaveable { mutableIntStateOf(prefs.getInt("performance_pushups", 0)) }
            var totalSquats by rememberSaveable { mutableIntStateOf(prefs.getInt("performance_squats", 0)) }
            var totalPlankSeconds by rememberSaveable { mutableIntStateOf(prefs.getInt("performance_plank_seconds", 0)) }
            var totalMobilityMinutes by rememberSaveable { mutableIntStateOf(prefs.getInt("performance_mobility_minutes", 0)) }
            var lastPerformanceDate by rememberSaveable { mutableStateOf(prefs.getString("performance_last_date", "") ?: "") }
            var performanceHistory by rememberSaveable { mutableStateOf(prefs.getString("performance_history", "") ?: "") }
            var rewardTitle by rememberSaveable { mutableStateOf("") }
            var rewardBody by rememberSaveable { mutableStateOf("") }
            var rewardXp by rememberSaveable { mutableIntStateOf(0) }
            var rewardKind by rememberSaveable { mutableStateOf("quest") }
            var cinematicsEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("cinematics_enabled", true)) }
            var soundEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("sound_enabled", true)) }
            var mythicMusicEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("mythic_music_enabled", true)) }
            var playerClass by rememberSaveable { mutableStateOf(prefs.getString("player_class", "") ?: "") }
            var mythicRelics by rememberSaveable { mutableStateOf(prefs.getString("mythic_relics", "") ?: "") }
            var equippedRelic by rememberSaveable { mutableStateOf(prefs.getString("equipped_mythic_relic", "") ?: "") }
            var relicMastery by rememberSaveable { mutableStateOf(prefs.getString("relic_mastery", "") ?: "") }
            var bossCodex by rememberSaveable { mutableStateOf(prefs.getString("boss_codex", "") ?: "") }
            var attributeStrength by rememberSaveable { mutableIntStateOf(prefs.getInt("attribute_strength", 0)) }
            var attributeEndurance by rememberSaveable { mutableIntStateOf(prefs.getInt("attribute_endurance", 0)) }
            var attributeAgility by rememberSaveable { mutableIntStateOf(prefs.getInt("attribute_agility", 0)) }

            val today = LocalDate.now()
            val lastDate = lastWorkoutDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            val daysAway = lastDate?.let { ChronoUnit.DAYS.between(it, today).toInt().coerceAtLeast(0) } ?: 0
            val bonusSuspended = lastDate != null && daysAway >= 3

            fun saveProgress() {
                prefs.edit()
                    .putBoolean("day1_done", completed)
                    .putInt("total_xp", totalXp)
                    .putInt("bonus_xp", bonusXp)
                    .putInt("streak", streak)
                    .putInt("discipline_rank", disciplineRank)
                    .putString("last_workout_date", lastWorkoutDate)
                    .putInt("completed_sessions", completedSessions)
                    .apply()
            }

            AwakeningScreen(
                completed, totalXp, bonusXp, streak, disciplineRank, daysAway,
                lastDate != null, bonusSuspended, message,
                rewardTitle = rewardTitle,
                rewardBody = rewardBody,
                rewardXp = rewardXp,
                rewardKind = rewardKind,
                showBattle = showBattle,
                battleDay = battleDay,
                completedSessions = completedSessions,
                totalPushups = totalPushups,
                totalSquats = totalSquats,
                totalPlankSeconds = totalPlankSeconds,
                totalMobilityMinutes = totalMobilityMinutes,
                lastPerformanceDate = lastPerformanceDate,
                performanceHistory = performanceHistory,
                playerClass = playerClass,
                mythicRelics = mythicRelics,
                equippedRelic = equippedRelic,
                relicMastery = relicMastery,
                bossCodex = bossCodex,
                attributeStrength = attributeStrength,
                attributeEndurance = attributeEndurance,
                attributeAgility = attributeAgility,
                onAllocateAttribute = { attribute ->
                    val level = playerProgression(totalXp).level
                    val remaining = earnedAttributePoints(level) - attributeStrength - attributeEndurance - attributeAgility
                    val currentValue = when (attribute) {
                        CharacterAttribute.STRENGTH -> attributeStrength
                        CharacterAttribute.ENDURANCE -> attributeEndurance
                        CharacterAttribute.AGILITY -> attributeAgility
                    }
                    if (remaining > 0 && currentValue < 20) {
                        when (attribute) {
                            CharacterAttribute.STRENGTH -> attributeStrength += 1
                            CharacterAttribute.ENDURANCE -> attributeEndurance += 1
                            CharacterAttribute.AGILITY -> attributeAgility += 1
                        }
                        prefs.edit().putInt("attribute_strength", attributeStrength)
                            .putInt("attribute_endurance", attributeEndurance)
                            .putInt("attribute_agility", attributeAgility).apply()
                    }
                },
                showTowers = showTowers,
                selectedTowerId = selectedTowerId,
                selectedTowerFloor = selectedTowerFloor,
                towerProgress = towerProgress,
                divineSeals = divineSeals,
                onOpenTowers = { showTowers = true },
                onCloseTowers = { showTowers = false },
                onEnterTower = { towerId, floor -> selectedTowerId = towerId; selectedTowerFloor = floor; showTowers = false; showBattle = true; showReward = false },
                onSavePerformance = { pushups, squats, plankSeconds, mobilityMinutes ->
                    if (lastPerformanceDate == today.toString()) {
                        message = "Tes performances du jour sont déjà enregistrées."
                    } else {
                        totalPushups += pushups
                        totalSquats += squats
                        totalPlankSeconds += plankSeconds
                        totalMobilityMinutes += mobilityMinutes
                        lastPerformanceDate = today.toString()
                        performanceHistory = (performanceHistory.split("|").filter { it.isNotBlank() } +
                            "${today},${pushups},${squats},${plankSeconds},${mobilityMinutes}")
                            .takeLast(30).joinToString("|")
                        prefs.edit()
                            .putInt("performance_pushups", totalPushups)
                            .putInt("performance_squats", totalSquats)
                            .putInt("performance_plank_seconds", totalPlankSeconds)
                            .putInt("performance_mobility_minutes", totalMobilityMinutes)
                            .putString("performance_last_date", lastPerformanceDate)
                            .putString("performance_history", performanceHistory)
                            .apply()
                        message = "Performances enregistrées : tes caractéristiques physiques sont actualisées."
                    }
                },
                onEquipRelic = { relic -> equippedRelic = relic; prefs.edit().putString("equipped_mythic_relic", relic).apply() },
                onClassSelected = { chosen -> playerClass = chosen; prefs.edit().putString("player_class", chosen).apply() },
                onBattleVictory = { gainedXp, relicName, bossName ->
                    val previousBossWins = if (bossName.isNotBlank()) bossCodexEntries(bossCodex).firstOrNull { it.first == bossName }?.second ?: 0 else 0
                    var towerBonusXp = 0
                    var towerRewardMessage = ""
                    if (selectedTowerId.isNotBlank()) {
                        val key = "$selectedTowerId:$selectedTowerFloor"
                        val previousFloorWins = towerWins(towerProgress, selectedTowerId, selectedTowerFloor)
                        val updated = previousFloorWins + 1
                        val entries = towerProgress.split("|").filter { it.contains("=") && it.substringBefore("=") != key }
                        towerProgress = (entries + "$key=$updated").joinToString("|")
                        prefs.edit().putString("tower_progress", towerProgress).apply()
                        if (previousFloorWins == 0) {
                            towerBonusXp += 60
                            towerRewardMessage = " Premier triomphe à cet étage : +60 XP."
                            if (selectedTowerFloor == 12) {
                                val towerTitle = mythicTowers.firstOrNull { it.id == selectedTowerId }?.name ?: "Tour mythique"
                                val sealEntries = divineSeals.split("|").filter { it.isNotBlank() }.toMutableSet()
                                if (sealEntries.add(selectedTowerId)) {
                                    divineSeals = sealEntries.joinToString("|")
                                    prefs.edit().putString("divine_seals", divineSeals).apply()
                                    towerBonusXp += 150
                                    towerRewardMessage += " SCEAU DIVIN OBTENU : $towerTitle (+150 XP)."
                                    if (sealEntries.size == mythicTowers.size) {
                                        towerBonusXp += 1500
                                        towerRewardMessage += " PANTHÉON ABSOLU ! Les 12 sceaux sont réunis : +1500 XP."
                                    }
                                }
                            }
                        }
                        val clearedBefore = towerClearedFloors(towerProgress, selectedTowerId)
                        if (clearedBefore == 12 && previousFloorWins == 0) {
                            towerBonusXp += 500
                            towerRewardMessage += " TOUR CONQUISE ! Récompense de panthéon : +500 XP."
                        }
                    }
                    val bountyPercent = bossBountyPercent(previousBossWins)
                    val bountyXp = if (bossName.isNotBlank()) gainedXp * bountyPercent / 100 else 0
                    val totalBattleXp = gainedXp + bountyXp + towerBonusXp
                    totalXp += totalBattleXp
                    if (relicName.isNotBlank() && !mythicRelics.split("|").contains(relicName)) {
                        mythicRelics = listOf(mythicRelics, relicName).filter { it.isNotBlank() }.joinToString("|")
                        prefs.edit().putString("mythic_relics", mythicRelics).apply()
                    }
                    val masteryGain = if (relicName.isNotBlank() && equippedRelic.isNotBlank()) 1 else 0
                    if (masteryGain > 0) {
                        val updatedPoints = relicMasteryPoints(relicMastery, equippedRelic) + masteryGain
                        val entries = relicMastery.split("|").filter { it.contains("=") && it.substringBefore("=") != equippedRelic }
                        relicMastery = (entries + "$equippedRelic=$updatedPoints").joinToString("|")
                        prefs.edit().putString("relic_mastery", relicMastery).apply()
                    }
                    rewardXp += totalBattleXp
                    if (bossName.isNotBlank()) {
                        val entries = bossCodexEntries(bossCodex).toMutableList()
                        entries.removeAll { it.first == bossName }
                        entries.add(bossName to (previousBossWins + 1))
                        bossCodex = entries.joinToString("|") { "${it.first}=${it.second}" }
                        prefs.edit().putString("boss_codex", bossCodex).apply()
                    }
                    rewardTitle = "MONSTRE VAINCU"
                    val bountyMessage = if (bountyXp > 0) " Contrat de chasse : +$bountyXp XP supplémentaires (prime +$bountyPercent %)." else if (bossName.isNotBlank()) " Contrat de chasse enregistré : prochaine prime débloquée après 3 victoires contre ce boss." else ""
                    rewardBody = if (relicName.isNotBlank()) "Boss vaincu ! Tu as découvert : $relicName. Cette relique mythique est conservée dans ta collection. ${if (masteryGain > 0) "Ta relique équipée gagne 1 point de maîtrise." else "Équipe une relique pour faire progresser son pouvoir lors de tes prochaines victoires contre un boss."}$bountyMessage$towerRewardMessage Ton butin et ton expérience sont sauvegardés." else "Le combat est remporté. Ton équipement et tes pouvoirs continueront d’évoluer avec ton expérience.$bountyMessage$towerRewardMessage"
                    saveProgress()
                    showBattle = false
                    showReward = cinematicsEnabled
                },
                cinematicsEnabled = cinematicsEnabled,
                soundEnabled = soundEnabled,
                mythicMusicEnabled = mythicMusicEnabled,
                onMythicMusicEnabledChange = { mythicMusicEnabled = it; prefs.edit().putBoolean("mythic_music_enabled", it).apply() },
                onCinematicsEnabledChange = { cinematicsEnabled = it; prefs.edit().putBoolean("cinematics_enabled", it).apply() },
                onSoundEnabledChange = { soundEnabled = it; prefs.edit().putBoolean("sound_enabled", it).apply() },
                showReward = showReward,
                onDismissReward = { showReward = false },
                onComplete = {
                    if (lastDate == today) {
                        message = "Séance déjà validée aujourd'hui. La récupération compte aussi."
                    } else {
                        val previousLevel = totalXp / 500
                        val previousRank = disciplineRank
                        val firstQuest = lastDate == null
                        when {
                            lastDate == null -> {
                                streak = 1
                                message = "Première séance enregistrée. Ton éveil commence."
                            }
                            daysAway in 3..5 -> {
                                streak = 1
                                bonusXp = 0
                                message = "Régularité interrompue : bonus remis à zéro. Tu repars sur une nouvelle série."
                            }
                            daysAway in 6..10 -> {
                                bonusXp = (bonusXp * 0.95f).toInt()
                                streak = 1
                                message = "Pénalité modérée : 5 % de l'XP bonus perdue. Les bonus reprennent avec ta reprise."
                            }
                            daysAway >= 11 -> {
                                totalXp = (totalXp * 0.90f).toInt()
                                bonusXp = 0
                                streak = 1
                                disciplineRank = (disciplineRank - 1).coerceAtLeast(1)
                                message = "Pénalité importante : 10 % de l'XP totale perdue et rang de discipline diminué. Tu peux reconstruire ta régularité."
                            }
                            else -> {
                                streak = if (daysAway == 1) streak + 1 else 1
                                message = "Bonne reprise. Ta régularité continue de progresser."
                            }
                        }
                        val rankEvolution = daysAway < 3 && streak > 0 && streak % 7 == 0
                        val specialReward = daysAway < 3 && streak > 0 && streak % 5 == 0
                        if (rankEvolution) disciplineRank += 1
                        totalXp += 120
                        if (daysAway < 3 && lastDate != null) {
                            bonusXp += 20
                            totalXp += 20
                        }
                        completed = true
                        lastWorkoutDate = today.toString()
                        if (bestiaryStartDate == null) {
                            bestiaryStartDate = today.toString()
                            prefs.edit().putString("bestiary_cycle_start", bestiaryStartDate).apply()
                        }
                        val bestiaryStart = runCatching { LocalDate.parse(bestiaryStartDate) }.getOrDefault(today)
                        battleDay = ChronoUnit.DAYS.between(bestiaryStart, today).toInt().coerceAtLeast(0) + 1
                        completedSessions += 1
                        saveProgress()
                        rewardXp = if (daysAway in 6..10) 120 else if (daysAway >= 11) 120 else if (daysAway in 3..5) 120 else if (lastDate != null) 140 else 120
                        when {
                            rankEvolution && disciplineRank > previousRank -> {
                                rewardKind = "rank"
                                rewardTitle = "ÉVOLUTION DU RANG !"
                                rewardBody = "Sept étapes de régularité franchies. Ton rang de discipline s’élève."
                            }
                            totalXp / 500 > previousLevel -> {
                                rewardKind = "level"
                                rewardTitle = "NOUVEAU NIVEAU !"
                                rewardBody = "Ton entraînement porte ses fruits. Un nouveau palier vient d'être atteint."
                            }
                            daysAway >= 11 -> {
                                rewardKind = "comeback"
                                rewardTitle = "ÉPREUVE SURMONTÉE"
                                rewardBody = "La pénalité importante est appliquée. Ta reprise marque le début de ta reconstruction."
                            }
                            daysAway in 3..10 -> {
                                rewardKind = "comeback"
                                rewardTitle = "REPRISE ENREGISTRÉE"
                                rewardBody = "Tu as repris le chemin de l'entraînement. Tes bonus de régularité pourront se reconstruire."
                            }
                            firstQuest -> {
                                rewardKind = "quest"
                                rewardTitle = "QUÊTE ACCOMPLIE"
                                rewardBody = "Le protocole est lancé. Ton éveil commence maintenant."
                            }
                            specialReward -> {
                                rewardKind = "special"
                                rewardTitle = "RÉCOMPENSE SPÉCIALE !"
                                rewardBody = "Une série de cinq séances vient d’être accomplie. Un bonus symbolique récompense ta constance."
                            }
                            else -> {
                                rewardKind = "standard"
                                rewardTitle = "RÉCOMPENSE OBTENUE"
                                rewardBody = "Ta discipline fait progresser ton personnage. Continue ainsi."
                            }
                        }
                        selectedTowerId = ""
                        showBattle = true
                        showReward = false
                    }
                }
            )
        }
    }
}

@Composable
private fun AwakeningScreen(
    completed: Boolean, totalXp: Int, bonusXp: Int, streak: Int, disciplineRank: Int,
    daysAway: Int, hasWorkout: Boolean, bonusSuspended: Boolean, message: String,
    rewardTitle: String, rewardBody: String, rewardXp: Int, rewardKind: String,
    showBattle: Boolean, battleDay: Int, completedSessions: Int,
    totalPushups: Int, totalSquats: Int, totalPlankSeconds: Int, totalMobilityMinutes: Int, lastPerformanceDate: String, performanceHistory: String,
    playerClass: String, mythicRelics: String, equippedRelic: String, relicMastery: String, bossCodex: String,
    attributeStrength: Int, attributeEndurance: Int, attributeAgility: Int, onAllocateAttribute: (CharacterAttribute) -> Unit,
    showTowers: Boolean, selectedTowerId: String, selectedTowerFloor: Int, towerProgress: String, divineSeals: String, onOpenTowers: () -> Unit, onCloseTowers: () -> Unit, onEnterTower: (String, Int) -> Unit, onEquipRelic: (String) -> Unit, onClassSelected: (String) -> Unit, onBattleVictory: (Int, String, String) -> Unit,
    cinematicsEnabled: Boolean, soundEnabled: Boolean, mythicMusicEnabled: Boolean,
    onMythicMusicEnabledChange: (Boolean) -> Unit,
    onCinematicsEnabledChange: (Boolean) -> Unit, onSoundEnabledChange: (Boolean) -> Unit,
    onSavePerformance: (Int, Int, Int, Int) -> Unit,
    showReward: Boolean, onDismissReward: () -> Unit, onComplete: () -> Unit
) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Blue, secondary = Purple,
        onBackground = Color.White, onSurface = Color.White
    )) {
        var showPerformanceDialog by rememberSaveable { mutableStateOf(false) }
        var showBestiaryDialog by rememberSaveable { mutableStateOf(false) }
        val adaptiveTargets = remember(performanceHistory) { adaptiveWorkoutTargets(performanceHistory) }
        var showPerformanceHistory by rememberSaveable { mutableStateOf(false) }
        var selectedTab by rememberSaveable { mutableStateOf(0) }
        Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Night),
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                val pageTitle = when (selectedTab) {
                    0 -> "LE SANCTUAIRE"
                    1 -> "LA VOIE DE L'EFFORT"
                    2 -> "L'ARSENAL DES ÉVEILLÉS"
                    3 -> "LES TOURS MYTHIQUES"
                    else -> "L'HÉRITAGE"
                }
                val pageSubtitle = when (selectedTab) {
                    0 -> "Ton aventure prend forme ici."
                    1 -> "Chaque répétition forge ta progression."
                    2 -> "Affûte ton corps et équipe tes reliques."
                    3 -> "Affronte les épreuves et grave ta légende."
                    else -> "Tes exploits deviennent ton histoire."
                }
                val pageGlyph = when (selectedTab) {
                    0 -> "⌂"
                    1 -> "⚒"
                    2 -> "✦"
                    3 -> "♜"
                    else -> "♛"
                }
                val pageTint = when (selectedTab) {
                    0 -> Color(0xFF8FD6E8)
                    1 -> Color(0xFFFFB45C)
                    2 -> Color(0xFFB88CFF)
                    3 -> Color(0xFF68D6C7)
                    else -> Color(0xFFD8BC86)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        Modifier.fillMaxWidth().background(
                            Brush.linearGradient(
                                listOf(Color(0xFF17243A), Color(0xFF101522), pageTint.copy(alpha = 0.16f))
                            )
                        ).border(1.dp, pageTint.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
                            .padding(horizontal = 18.dp, vertical = 17.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Box(
                                Modifier.size(48.dp).background(pageTint.copy(alpha = 0.13f), RoundedCornerShape(15.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(pageGlyph, color = pageTint, fontSize = 25.sp, fontWeight = FontWeight.Black)
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(pageTitle, color = pageTint, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                                Text(pageSubtitle, color = Color(0xFFD2D8E2), fontSize = 12.sp)
                            }
                            Text("0${selectedTab + 1}", color = pageTint.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (selectedTab == 0) {
item {
                val classTint = when (playerClass) {
                    "Mage" -> Color(0xFF62B8FF)
                    "Guerrier" -> Color(0xFFFFB45C)
                    "Chevalier de la mort" -> Color(0xFF68D6C7)
                    "Voleur" -> Color(0xFFB88CFF)
                    else -> Blue
                }
                val progression = playerProgression(totalXp)
                val levelProgress = progression.progress
                val levelName = progression.title
                Box(
                    Modifier.fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF182B49), Color(0xFF111827), Color(0xFF29203D))),
                            RoundedCornerShape(26.dp)
                        )
                        .border(1.dp, classTint.copy(alpha = 0.38f), RoundedCornerShape(26.dp))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("CALISTHENICS SYSTEM", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                                Text("AWAKENING", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                Text("TON ÉVEIL NE FAIT QUE COMMENCER", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                            Surface(color = Color(0xFF0B1424).copy(alpha = 0.82f), shape = RoundedCornerShape(14.dp), border = androidx.compose.foundation.BorderStroke(1.dp, classTint.copy(alpha = 0.5f))) {
                                Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("NIVEAU", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    Text("${progression.level}", color = classTint, fontSize = 25.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(levelName, color = classTint, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                                Text(playerClass.uppercase(), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Black)
                                Text("HÉROS EN ÉVEIL", color = Muted, fontSize = 8.sp, letterSpacing = 1.sp)
                            }
                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("$totalXp XP", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                                Text("+$bonusXp XP bonus", color = Color(0xFF8FD6A8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text("${progression.xpForNextLevel - progression.xpIntoLevel} XP avant le niveau suivant", color = Muted, fontSize = 8.sp)
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("PROGRESSION DU NIVEAU", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                Text("${(levelProgress * 100).toInt()} %", color = classTint, fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = classTint,
                                trackColor = Color(0xFF34445C)
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("FORCE", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text((1 + completedSessions * 2).coerceAtMost(99).toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("ENDURANCE", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text((1 + completedSessions).coerceAtMost(99).toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("DISCIPLINE", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                Text(disciplineRank.toString().padStart(2, '0'), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Surface(color = Color(0xFF0B1424).copy(alpha = 0.72f), shape = RoundedCornerShape(12.dp)) {
                            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFFF9C58), modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(if (bonusSuspended) "REPRISE À ACCOMPLIR • BONUS EN PAUSE" else "SÉRIE : $streak SÉANCE(S)", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Text(if (bonusSuspended) "REPRENDRE" else "EN ROUTE", color = if (bonusSuspended) Color(0xFFFFB36B) else Color(0xFF8FD6A8), fontSize = 8.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
item {
                Card(colors = CardDefaults.cardColors(containerColor = if (bonusSuspended) Color(0xFF392B24) else Color(0xFF17233C)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (bonusSuspended) "DISCIPLINE • BONUS SUSPENDUS" else "DISCIPLINE • BONUS ACTIFS", color = if (bonusSuspended) Color(0xFFFFB36B) else Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(
                            when {
                                !hasWorkout -> "Enregistre ta première séance pour lancer ta progression."
                                bonusSuspended -> "$daysAway jours depuis la dernière séance. Les bonus de régularité sont suspendus jusqu'à ta reprise."
                                else -> "Série actuelle : $streak séance(s). Continue sur cette lancée."
                            },
                            color = Color.White, fontSize = 13.sp
                        )
                        Text("XP bonus de régularité : $bonusXp", color = Muted, fontSize = 12.sp)
                    }
                }
            }
item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalFireDepartment, null, tint = Color(0xFFFF9C58))
                    Spacer(Modifier.width(8.dp))
                    Text("QUÊTE PRINCIPALE", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17233C)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("PROTOCOLE — 30 JOURS", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("Le commencement", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Construis tes fondations : maîtrise du mouvement, régularité et récupération.", color = Muted, fontSize = 14.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Jour 1 sur 30", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(if (completed) "Terminé" else "À accomplir", color = if (completed) Blue else Muted, fontSize = 12.sp)
                        }
                        LinearProgressIndicator(progress = { if (completed) 1f else 0f }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Purple, trackColor = Color(0xFF2A3650))
                    }
                }
            }
            }
            if (selectedTab == 1) {
item {
Text("ENTRAÎNEMENT DU JOUR", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF132B3A)), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("OBJECTIFS ADAPTATIFS", color = Color(0xFF8FD6E8), fontWeight = FontWeight.Black, fontSize = 11.sp)
                                Text("Estimations basées sur tes 7 dernières journées renseignées. Progression douce, sans obligation de forcer.", color = Muted, fontSize = 10.sp)
                                Text("Pompes : ${adaptiveTargets[0]} répétitions au total", color = Color.White, fontSize = 11.sp)
                                Text("Squats : ${adaptiveTargets[1]} répétitions au total", color = Color.White, fontSize = 11.sp)
                                Text("Gainage : ${adaptiveTargets[2]} secondes au total", color = Color.White, fontSize = 11.sp)
                                Text("Mobilité : ${adaptiveTargets[3]} minutes", color = Color.White, fontSize = 11.sp)
                                Text("Ajustement indicatif d'environ 5 % par rapport à ta moyenne récente (plafond 10 %). Réduis ou arrête si douleur ou fatigue inhabituelle.", color = Color(0xFF9AAAC5), fontSize = 9.sp)
                            }
                        }
                        ExerciseRow("Pompes inclinées", "3 séries • 6 à 10 répétitions")
                        HorizontalDivider(color = Color(0xFF283650))
                        ExerciseRow("Squats au poids du corps", "3 séries • 12 répétitions")
                        HorizontalDivider(color = Color(0xFF283650))
                        ExerciseRow("Gainage", "3 séries • 15 à 25 secondes")
                        HorizontalDivider(color = Color(0xFF283650))
                        ExerciseRow("Mobilité des épaules", "5 minutes • contrôle lent")
                        OutlinedButton(
                            onClick = { showPerformanceDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = lastPerformanceDate != LocalDate.now().toString(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF8FD6E8))
                        ) {
                            Text(if (lastPerformanceDate == LocalDate.now().toString()) "PERFORMANCES DU JOUR ENREGISTRÉES" else "SAISIR MES PERFORMANCES RÉELLES", fontWeight = FontWeight.Bold)
                        }
                        Text("Total enregistré : $totalPushups pompes • $totalSquats squats • ${totalPlankSeconds}s gainage • ${totalMobilityMinutes} min mobilité", color = Muted, fontSize = 10.sp)
                        OutlinedButton(onClick = { showPerformanceHistory = true }, modifier = Modifier.fillMaxWidth(), enabled = performanceHistory.isNotBlank()) {
                            Text("CONSULTER MON HISTORIQUE SPORTIF", fontWeight = FontWeight.Bold)
                        }
                        FilledTonalButton(
                            onClick = onComplete, modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF173B58), contentColor = Blue)
                        ) {
                            Icon(Icons.Default.CheckCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (completed) "VALIDER LA SÉANCE SUIVANTE" else "VALIDER LA SÉANCE • +120 XP", fontWeight = FontWeight.Bold)
                        }
                        if (message.isNotBlank()) Text(message, color = Blue, fontSize = 12.sp)
                    }
                }
}
            }
            if (selectedTab == 2) {
                item {
                    CharacterAttributePanel(
                        level = playerProgression(totalXp).level,
                        strength = attributeStrength,
                        endurance = attributeEndurance,
                        agility = attributeAgility,
                        onAllocate = onAllocateAttribute
                    )
                }
item {
                val strength = (1 + totalPushups / 10 + totalSquats / 20).coerceAtMost(99)
                val endurance = (1 + totalPlankSeconds / 30).coerceAtMost(99)
                val mobility = (1 + totalMobilityMinutes).coerceAtMost(99)
                val specialization = physicalSpecialization(playerClass, strength, endurance, mobility)
                val rank = specializationRank(specialization.score)
                val classTint = when (playerClass) {
                    "Mage" -> Color(0xFF62B8FF)
                    "Guerrier" -> Color(0xFFFFB45C)
                    "Chevalier de la mort" -> Color(0xFF68D6C7)
                    "Voleur" -> Color(0xFFB88CFF)
                    else -> Blue
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF171D30)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Surface(
                            color = classTint.copy(alpha = 0.13f),
                            shape = RoundedCornerShape(15.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    Modifier.size(54.dp).background(classTint.copy(alpha = 0.18f), RoundedCornerShape(15.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        when (playerClass) {
                                            "Mage" -> "✧"
                                            "Guerrier" -> "⚔"
                                            "Chevalier de la mort" -> "☠"
                                            "Voleur" -> "♢"
                                            else -> "✦"
                                        },
                                        color = classTint, fontSize = 29.sp, fontWeight = FontWeight.Black
                                    )
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("VOIE D'ÉVEIL • ${playerClass.uppercase()}", color = classTint, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                    Text(specialization.title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black)
                                    Text(
                                        if (strength >= endurance && strength >= mobility) "SPÉCIALISATION FORCE"
                                        else if (endurance >= mobility) "SPÉCIALISATION ENDURANCE"
                                        else "SPÉCIALISATION MOBILITÉ",
                                        color = classTint, fontSize = 9.sp, fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Text(specialization.focus, color = Color(0xFFB9B2CB), fontSize = 10.sp)
                        Text("ATTRIBUTS DU HÉROS", color = Color(0xFFE7D8B8), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        listOf(
                            Triple("FORCE", strength, Color(0xFFFFB45C)),
                            Triple("ENDURANCE", endurance, Color(0xFF68D6C7)),
                            Triple("MOBILITÉ", mobility, Color(0xFFB88CFF))
                        ).forEach { attribute ->
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(attribute.first, color = Color(0xFFD8D5E2), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    Text("${attribute.second} / 99", color = attribute.third, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                }
                                LinearProgressIndicator(
                                    progress = { (attribute.second / 99f).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(5.dp),
                                    color = attribute.third, trackColor = Color(0xFF39334A)
                                )
                            }
                        }
                        Surface(color = Color(0xFF24243A), shape = RoundedCornerShape(13.dp)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("RANG DE SPÉCIALISATION", color = Color(0xFFE7D8B8), fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    Text(rank.first, color = classTint, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Puissance de voie", color = Color(0xFFB9B2CB), fontSize = 9.sp)
                                    Text("${specialization.score} / 99", color = classTint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(
                                    progress = { (specialization.score.toFloat() / rank.second).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(7.dp),
                                    color = classTint, trackColor = Color(0xFF39334A)
                                )
                                Text(
                                    when (rank.first) {
                                        "MAÎTRISE" -> "Voie maîtrisée. Continue à entretenir tes trois aptitudes."
                                        "CONFIRMÉ" -> "Prochain éveil au niveau 50 de cette aptitude dominante."
                                        "ÉVEILLÉ" -> "Prochain éveil au niveau 25 de cette aptitude dominante."
                                        else -> "Atteins le niveau 10 dans ton aptitude dominante pour éveiller cette voie."
                                    },
                                    color = Color(0xFFB9B2CB), fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
if (mythicRelics.isNotBlank()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF241B35)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("ARSENAL MYTHIQUE • ${mythicRelics.split("|").size} RELIQUE(S)", color = Color(0xFFD5B47D), fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
                            Text(relicCollectionDescription(mythicRelics.split("|").count { it.isNotBlank() }), color = Color(0xFFFFD166), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            LinearProgressIndicator(progress = { (mythicRelics.split("|").count { it.isNotBlank() } / 10f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF453A4F))
                            Surface(color = if (equippedRelic.isNotBlank()) Color(0xFF3A2D48) else Color(0xFF17233C), shape = RoundedCornerShape(12.dp)) {
                                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(if (equippedRelic.isNotBlank()) "RELIQUE ÉQUIPÉE" else "AUCUNE RELIQUE ÉQUIPÉE", color = Color(0xFFFFD166), fontSize = 10.sp, fontWeight = FontWeight.Black)
                                    Text(if (equippedRelic.isNotBlank()) equippedRelic else "Choisis un artefact pour renforcer ton héros.", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    if (equippedRelic.isNotBlank()) {
                                        val equippedPoints = relicMasteryPoints(relicMastery, equippedRelic)
                                        Text(relicPassiveDescription(equippedRelic, relicMasteryLevel(equippedPoints)), color = Color(0xFFB8E8D0), fontSize = 11.sp)
                                        Text(relicMasteryLabel(equippedPoints), color = Color(0xFFFFD166), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        LinearProgressIndicator(progress = { relicMasteryProgress(equippedPoints) }, modifier = Modifier.fillMaxWidth().height(5.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF453A4F))
                                    }
                                }
                            }
                            mythicRelics.split("|").filter { it.isNotBlank() }.forEach { relic ->
                                val points = relicMasteryPoints(relicMastery, relic)
                                val mastery = relicMasteryLevel(points)
                                val isEquipped = relic == equippedRelic
                                val relicTint = when (mastery) {
                                    4 -> Color(0xFFFFD166)
                                    3 -> Color(0xFFC6A7FF)
                                    2 -> Color(0xFF8FD6E8)
                                    else -> Color(0xFFB7C2D5)
                                }
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isEquipped) Color(0xFF3A2D48) else Color(0xFF171D2C)
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(11.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            color = relicTint.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(11.dp)
                                        ) {
                                            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                                Text("✦", color = relicTint, fontSize = 23.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    relic,
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Black,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isEquipped) {
                                                    Text("ÉQUIPÉE", color = Color(0xFFFFD166), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                                }
                                            }
                                            Text("RELIQUE MYTHIQUE • MAÎTRISE $mastery", color = relicTint, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            Text(
                                                relicPassiveDescription(relic, mastery),
                                                color = if (isEquipped) Color(0xFFB8E8D0) else Muted,
                                                fontSize = 9.sp
                                            )
                                            LinearProgressIndicator(
                                                progress = { relicMasteryProgress(points).coerceIn(0f, 1f) },
                                                modifier = Modifier.fillMaxWidth().height(4.dp),
                                                color = relicTint,
                                                trackColor = Color(0xFF453A4F)
                                            )
                                            Text("$points victoire(s) de boss • ${if (mastery == 4) "MAÎTRISE MAXIMALE" else "PROCHAIN RANG : ${mastery + 1}"}", color = Muted, fontSize = 8.sp)
                                        }
                                        FilledTonalButton(
                                            onClick = { onEquipRelic(if (isEquipped) "" else relic) },
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = if (isEquipped) Color(0xFF4A3036) else relicTint.copy(alpha = 0.18f),
                                                contentColor = if (isEquipped) Color(0xFFFFB4A8) else relicTint
                                            )
                                        ) {
                                            Text(if (isEquipped) "RETIRER" else "ÉQUIPER", fontSize = 8.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                            Text("Une seule relique peut être portée à la fois. Chaque victoire contre un boss fait progresser la maîtrise de la relique équipée. Les rangs II, III et IV renforcent son pouvoir.", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
            }
            if (selectedTab == 3) {
item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171D2C)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text("LES TOURS MYTHIQUES", color = Color(0xFFD5B47D), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp)
                        Text("12 mythologies • 12 divinités par tour • 144 défis", color = Muted, fontSize = 11.sp)
                        Text("Toutes les tours sont ouvertes dès maintenant, sans condition de niveau. Choisis librement une divinité à affronter.", color = Color(0xFFE0D6C7), fontSize = 12.sp)
                        FilledTonalButton(onClick = onOpenTowers, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF3B2C26), contentColor = Color(0xFFE7C58F))) {
                            Text("EXPLORER LES 12 TOURS", fontWeight = FontWeight.Black)
                        }
                    }
                }}
            }
            if (selectedTab == 4) {
item {
                val strength = (1 + totalPushups / 10 + totalSquats / 20).coerceAtMost(99)
                val endurance = (1 + totalPlankSeconds / 30).coerceAtMost(99)
                val mobility = (1 + totalMobilityMinutes).coerceAtMost(99)
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF142238)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Text("CARACTÉRISTIQUES PHYSIQUES", color = Color(0xFF8FD6E8), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                        Text("$completedSessions séance(s) validée(s) • performances cumulées", color = Muted, fontSize = 10.sp)
                        PhysicalAttributeRow("FORCE", strength, "$totalPushups pompes • $totalSquats squats cumulés")
                        PhysicalAttributeRow("ENDURANCE", endurance, "$totalPlankSeconds secondes de gainage cumulées")
                        PhysicalAttributeRow("MOBILITÉ", mobility, "$totalMobilityMinutes minutes cumulées")
                        Text("Les caractéristiques progressent désormais selon tes répétitions et durées réellement enregistrées.", color = Color(0xFF9BAFC6), fontSize = 10.sp)
                    }
                }
            }
item {
                val physicalMilestones = listOf(
                    Triple("POMPES", totalPushups, listOf(100, 500, 1500)),
                    Triple("SQUATS", totalSquats, listOf(150, 750, 2000)),
                    Triple("GAINAGE", totalPlankSeconds, listOf(300, 1800, 7200)),
                    Triple("MOBILITÉ", totalMobilityMinutes, listOf(30, 180, 600))
                )
                val milestoneNames = listOf(
                    listOf("POINGS ÉVEILLÉS", "POINGS D'ACIER", "FORCE LÉGENDAIRE"),
                    listOf("PAS DU COMBATTANT", "PILIER INÉBRANLABLE", "COLOSSE VÉTÉRAN"),
                    listOf("SOUFFLE CALME", "ROCHE VIVANTE", "VOLONTÉ INDOMPTABLE"),
                    listOf("CORPS DÉLIÉ", "DANSEUR DE GUERRE", "MAÎTRE DU FLUX")
                )
                val unlockedMilestones = physicalMilestones.sumOf { it.third.count { threshold -> it.second >= threshold } }
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF211F32)), shape = RoundedCornerShape(18.dp)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("MAÎTRISE DU CORPS", color = Color(0xFFE7C77E), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                            Text("$unlockedMilestones / 12", color = Color(0xFFE7C77E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Text("Des distinctions permanentes gagnées grâce à tes performances cumulées.", color = Color(0xFFB9B2CB), fontSize = 10.sp)
                        physicalMilestones.forEachIndexed { index, metric ->
                            val currentTier = metric.third.count { metric.second >= it }
                            val nextThreshold = metric.third.getOrNull(currentTier)
                            val progressStart = if (currentTier == 0) 0 else metric.third[currentTier - 1]
                            val progress = if (nextThreshold == null) 1f else ((metric.second - progressStart).toFloat() / (nextThreshold - progressStart).coerceAtLeast(1)).coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(metric.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(if (nextThreshold == null) "MAÎTRISE TOTALE" else "${metric.second} / $nextThreshold", color = Color(0xFFB9B2CB), fontSize = 9.sp)
                                }
                                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(5.dp), color = Color(0xFFD6AE63), trackColor = Color(0xFF39334A))
                                if (currentTier > 0) {
                                    Text("✓ ${milestoneNames[index][currentTier - 1]}", color = Color(0xFF8FD6A8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Text("Prochaine distinction : ${milestoneNames[index][0]}", color = Color(0xFFB9B2CB), fontSize = 9.sp)
                                }
                                if (currentTier > 0 && currentTier < 3) {
                                    Text("Ensuite : ${milestoneNames[index][currentTier]}", color = Color(0xFF9B91B5), fontSize = 8.sp)
                                }
                            }
                        }
                    }
                }
            }
if (bossCodex.isNotBlank()) {
                val codexEntries = bossCodexEntries(bossCodex).sortedByDescending { it.second }
                val totalBossWins = codexEntries.sumOf { it.second }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B202B)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("CODEX DES BOSS • ${codexEntries.size} / 10 ARCHÉTYPES", color = Color(0xFFD5B47D), fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
                            Text(bossCodexTitle(totalBossWins), color = Color(0xFFFFD166), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text("$totalBossWins victoire(s) mythique(s) enregistrée(s)", color = Muted, fontSize = 10.sp)
                            LinearProgressIndicator(progress = { (codexEntries.size / 10f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(4.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF343944))
                            codexEntries.forEach { (name, wins) ->
                                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        Text("×$wins", color = Color(0xFFFFD166), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(bossMasteryLabel(wins), color = Color(0xFFD5B47D), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                                        Text("PRIME +${bossBountyPercent(wins)} % XP", color = Color(0xFF8FD6A8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Text(bossMasteryNextMilestone(wins), color = Muted, fontSize = 9.sp)
                                    LinearProgressIndicator(progress = { bossMasteryProgress(wins).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(3.dp), color = Color(0xFFD5B47D), trackColor = Color(0xFF343944))
                                }
                            }
                        }
                    }
                }
            }
item {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101A2D)), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = Blue)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("RÈGLE DU SYSTÈME", color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Les jours de repos prévus et les pauses justifiées pour maladie ou blessure ne doivent pas déclencher de pénalité. La régularité avant l'intensité.", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
                SettingsCard(cinematicsEnabled, soundEnabled, mythicMusicEnabled, onCinematicsEnabledChange, onSoundEnabledChange, onMythicMusicEnabledChange)
                Text("AWAKENING • Un jour à la fois.", color = Muted, fontSize = 10.sp, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            }
            }
}
        if (playerClass.isNotBlank()) {
            NavigationBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                containerColor = Color(0xFF0D1526),
                contentColor = Color.White
            ) {
                val destinations = listOf(
                    Triple("Sanctuaire", "⌂", 0),
                    Triple("Entraîner", "⚒", 1),
                    Triple("Arsenal", "✦", 2),
                    Triple("Tours", "♜", 3),
                    Triple("Héritage", "♛", 4),
                    Triple("Bestiaire", "☼", 5)
                )
                destinations.forEach { destination ->
                    NavigationBarItem(
                        selected = selectedTab == destination.third,
                        onClick = { if (destination.third == 5) showBestiaryDialog = true else selectedTab = destination.third },
                        icon = { Text(destination.second, fontSize = 17.sp) },
                        label = { Text(destination.first, fontSize = 9.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF8FD6E8),
                            selectedTextColor = Color(0xFF8FD6E8),
                            indicatorColor = Color(0xFF20344F),
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
        if (showBestiaryDialog) MythicBestiaryDialog(onDismiss = { showBestiaryDialog = false })
        if (showPerformanceHistory) PerformanceHistoryDialog(
            history = performanceHistory,
            onDismiss = { showPerformanceHistory = false }
        )
        if (showPerformanceDialog) PerformanceEntryDialog(
            onDismiss = { showPerformanceDialog = false },
            onSave = { pushups, squats, plank, mobility ->
                onSavePerformance(pushups, squats, plank, mobility)
                showPerformanceDialog = false
            }
        )
        if (showBattle) BattleCinematic(battleDay, totalXp, playerClass, equippedRelic, relicMasteryPoints(relicMastery, equippedRelic), mythicRelics.split("|").count { it.isNotBlank() }, selectedTowerId, selectedTowerFloor, divineSeals, mythicMusicEnabled, (1 + totalPushups / 10 + totalSquats / 20).coerceAtMost(99), (1 + totalPlankSeconds / 30).coerceAtMost(99), (1 + totalMobilityMinutes).coerceAtMost(99), attributeStrength, attributeEndurance, attributeAgility, onBattleVictory)
        if (showTowers) MythicTowerDialog(towerProgress, divineSeals, onDismiss = onCloseTowers, onEnter = onEnterTower)
        if (showReward) RewardCinematic(rewardTitle, rewardBody, rewardXp, rewardKind, soundEnabled, onDismissReward)
        if (playerClass.isBlank()) {
            Box(Modifier.fillMaxSize().background(Color(0xFF08090D)).padding(22.dp), contentAlignment = Alignment.Center) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CHOISIS TA CLASSE", color = Color(0xFFD5B47D), fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("Ton choix façonnera ton style de combat.", color = Color(0xFFB7B0A5), fontSize = 12.sp)
                    val classChoices = listOf(Triple("Mage", "✦", "Maîtrise arcanique • portée et puissance magique"), Triple("Guerrier", "⚔", "Force brute • dégâts élevés et équilibre"), Triple("Chevalier de la mort", "☠", "Magie sombre • résistance et vol de vie"), Triple("Voleur", "◆", "Agilité • esquives rapides et coups critiques"))
                    classChoices.forEach { choice ->
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFF151B29)), shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(choice.second + "  " + choice.first.uppercase(), color = Color(0xFFE5C58F), fontSize = 16.sp, fontWeight = FontWeight.Black)
                                Text(choice.third, color = Color(0xFFB7B0A5), fontSize = 11.sp)
                                Button(onClick = { onClassSelected(choice.first) }, modifier = Modifier.fillMaxWidth()) { Text("CHOISIR " + choice.first.uppercase()) }
                            }
                        }
                    }
                    Text("Ce choix est conservé sur ton appareil.", color = Color(0xFF858B96), fontSize = 10.sp)
                }
            }
        }
        }
    }
}

@Composable
private fun RewardCinematic(title: String, body: String, xp: Int, kind: String, soundEnabled: Boolean, onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    LaunchedEffect(kind, soundEnabled) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (soundEnabled) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
                tone.startTone(if (kind == "level" || kind == "rank") ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_PROMPT, 260)
                delay(320)
                tone.release()
            }
        }
    }
    val transition = rememberInfiniteTransition(label = "reward_glow")
    val pulse = transition.animateFloat(
        initialValue = 0.97f, targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(850), RepeatMode.Reverse),
        label = "reward_pulse"
    )
    val accent = when (kind) {
        "level", "rank" -> Color(0xFFFFD166)
        "special" -> Color(0xFFC49BFF)
        "comeback" -> Color(0xFFFFA66B)
        else -> Blue
    }
    val emblem = when (kind) {
        "level" -> "⬆"
        "rank" -> "♛"
        "special" -> "✦"
        "comeback" -> "⚡"
        else -> "★"
    }
    Dialog(onDismissRequest = onDismiss) {
        AnimatedVisibility(visible = true, enter = fadeIn(tween(350)) + scaleIn(initialScale = 0.82f, animationSpec = tween(450))) {
            Card(
                modifier = Modifier.fillMaxWidth().graphicsLayer(scaleX = pulse.value, scaleY = pulse.value),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF101D36))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(82.dp).background(accent.copy(alpha = 0.12f), RoundedCornerShape(24.dp))) {
                        Text(emblem, color = accent, fontSize = 48.sp, fontWeight = FontWeight.Black)
                    }
                    Text("SYSTEM • ${kind.uppercase()}", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Text(body, color = Muted, fontSize = 14.sp)
                    Surface(color = Color(0xFF173B58), shape = RoundedCornerShape(14.dp)) {
                        Text("+$xp XP", color = Blue, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                    }
                    Text("AWAKENING", color = Muted, fontSize = 10.sp, letterSpacing = 3.sp)
                    FilledTonalButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("CONTINUER", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


@Composable
private fun SettingsCard(
    cinematicsEnabled: Boolean, soundEnabled: Boolean, mythicMusicEnabled: Boolean,
    onCinematicsEnabledChange: (Boolean) -> Unit, onSoundEnabledChange: (Boolean) -> Unit,
    onMythicMusicEnabledChange: (Boolean) -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("OPTIONS DES CINÉMATIQUES", color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Animations de récompense", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Afficher ou masquer les scènes spéciales.", color = Muted, fontSize = 11.sp)
                }
                Switch(checked = cinematicsEnabled, onCheckedChange = onCinematicsEnabledChange)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Effets sonores et vibrations", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Retour sonore et haptique lors des récompenses.", color = Muted, fontSize = 11.sp)
                }
                Switch(checked = soundEnabled, onCheckedChange = onSoundEnabledChange)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Bande-son des divinités", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Composition ambient originale propre à chaque divinité mythique.", color = Muted, fontSize = 11.sp)
                }
                Switch(checked = mythicMusicEnabled, onCheckedChange = onMythicMusicEnabledChange)
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PerformanceHistoryDialog(history: String, onDismiss: () -> Unit) {
    val entries = performanceHistoryEntries(history)
    val chronological = entries.reversed()
    val metrics = listOf(Triple("POMPES", 1, "répétitions"), Triple("SQUATS", 2, "répétitions"), Triple("GAINAGE", 3, "secondes"), Triple("MOBILITÉ", 4, "minutes"))
    fun value(row: List<String>, index: Int) = row.getOrNull(index)?.toIntOrNull() ?: 0
    fun average(rows: List<List<String>>, index: Int): Double = if (rows.isEmpty()) 0.0 else rows.sumOf { value(it, index) }.toDouble() / rows.size
    fun trend(index: Int): String {
        val recent = chronological.takeLast(7)
        val previous = chronological.dropLast(7).takeLast(7)
        if (recent.isEmpty() || previous.isEmpty()) return "Données insuffisantes pour comparer"
        val current = average(recent, index); val before = average(previous, index)
        if (before == 0.0) return if (current > 0) "En progression • premières données" else "Stable"
        val percent = ((current - before) / before * 100).toInt()
        return when { percent > 0 -> "↗ +$percent % vs période précédente"; percent < 0 -> "↘ $percent % vs période précédente"; else -> "→ Stable vs période précédente" }
    }
    AlertDialog(onDismissRequest = onDismiss, containerColor = Color(0xFF142238),
        title = { Text("ANALYSE DE MES PERFORMANCES", color = Color.White, fontWeight = FontWeight.Black) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Records personnels et évolution sur les journées enregistrées.", color = Muted, fontSize = 11.sp)
                if (entries.isEmpty()) Text("Aucune performance enregistrée pour le moment.", color = Muted) else {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2C45))) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("RECORDS PERSONNELS", color = Color(0xFFFFD166), fontWeight = FontWeight.Black, fontSize = 11.sp)
                            metrics.forEach { metric ->
                                val best = entries.maxOfOrNull { value(it, metric.second) } ?: 0
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(metric.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text("$best ${metric.third}", color = Color(0xFFFFD166), fontSize = 11.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2C45))) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("TENDANCE • 7 DERNIÈRES JOURNÉES", color = Color(0xFF8FD6E8), fontWeight = FontWeight.Black, fontSize = 11.sp)
                            metrics.forEach { metric ->
                                val recent = chronological.takeLast(7)
                                val maxValue = (recent.maxOfOrNull { value(it, metric.second) } ?: 0).coerceAtLeast(1)
                                val latest = recent.lastOrNull()?.let { value(it, metric.second) } ?: 0
                                val direction = trend(metric.second)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(metric.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        Text("Moy. ${"%.1f".format(java.util.Locale.FRANCE, average(recent, metric.second))} ${metric.third}", color = Muted, fontSize = 9.sp)
                                    }
                                    LinearProgressIndicator(progress = { (latest.toFloat() / maxValue).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp), color = Color(0xFF58AFCB), trackColor = Color(0xFF26384D))
                                    Text(direction, color = if (direction.startsWith("↗")) Color(0xFF8FD6A8) else if (direction.startsWith("↘")) Color(0xFFFFA18D) else Muted, fontSize = 9.sp)
                                }
                            }
                            Text("Comparaison des 7 dernières journées avec les 7 précédentes, si disponibles.", color = Muted, fontSize = 9.sp)
                        }
                    }
                    Text("HISTORIQUE RÉCENT", color = Color(0xFF8FD6E8), fontWeight = FontWeight.Black, fontSize = 11.sp)
                    entries.forEach { row ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2C45))) {
                            Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(runCatching { LocalDate.parse(row[0]).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrDefault(row[0]), color = Color(0xFF8FD6E8), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("${row[1]} pompes  •  ${row[2]} squats", color = Color.White, fontSize = 11.sp)
                                Text("Gainage : ${row[3]} s  •  Mobilité : ${row[4]} min", color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("FERMER", color = Color(0xFF8FD6E8)) } }
    )
}
@Composable
private fun PerformanceEntryDialog(
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, Int) -> Unit
) {
    var pushups by rememberSaveable { mutableStateOf("") }
    var squats by rememberSaveable { mutableStateOf("") }
    var plank by rememberSaveable { mutableStateOf("") }
    var mobility by rememberSaveable { mutableStateOf("5") }
    fun valid(value: String) = value.isBlank() || (value.toIntOrNull() ?: -1) in 0..9999
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF142238),
        title = { Text("PERFORMANCES DU JOUR", color = Color.White, fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("Saisis le total réellement effectué aujourd'hui. Laisse 0 si tu n'as pas réalisé l'exercice.", color = Color(0xFF9AAAC5), fontSize = 12.sp)
                OutlinedTextField(pushups, { if (valid(it)) pushups = it }, label = { Text("Pompes • répétitions") }, singleLine = true)
                OutlinedTextField(squats, { if (valid(it)) squats = it }, label = { Text("Squats • répétitions") }, singleLine = true)
                OutlinedTextField(plank, { if (valid(it)) plank = it }, label = { Text("Gainage • secondes") }, singleLine = true)
                OutlinedTextField(mobility, { if (valid(it)) mobility = it }, label = { Text("Mobilité • minutes") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(pushups.toIntOrNull() ?: 0, squats.toIntOrNull() ?: 0, plank.toIntOrNull() ?: 0, mobility.toIntOrNull() ?: 0)
            }) { Text("ENREGISTRER", color = Color(0xFF8FD6E8), fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("ANNULER", color = Color(0xFF9AAAC5)) } }
    )
}

@Composable
private fun PhysicalAttributeRow(name: String, value: Int, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
            Text(value.toString().padStart(2, '0'), color = Color(0xFF8FD6E8), fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
        LinearProgressIndicator(
            progress = { (value % 10).let { if (value >= 99) 1f else if (it == 0 && value > 1) 1f else it / 10f } },
            modifier = Modifier.fillMaxWidth().height(5.dp),
            color = Color(0xFF58AFCB),
            trackColor = Color(0xFF26384D)
        )
        Text(detail, color = Muted, fontSize = 9.sp)
    }
}

@Composable
private fun ExerciseRow(name: String, detail: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(Color(0xFF1C3452), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.FitnessCenter, null, tint = Blue, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(detail, color = Muted, fontSize = 11.sp)
        }
    }
}



@Composable
private fun MythicTowerDialog(
    progress: String,
    divineSeals: String,
    onDismiss: () -> Unit,
    onEnter: (String, Int) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.88f),
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0D121D),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8F7048))
        ) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("LES TOURS MYTHIQUES", color = Color(0xFFE2C18A), fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Text("12 panthéons • 144 divinités • accès libre", color = Muted, fontSize = 10.sp)
                        Text("SCEAUX DIVINS : ${divineSealIds(divineSeals).size} / 12 • BONUS PASSIFS ACTIFS", color = Color(0xFFD8B6FF), fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                    TextButton(onClick = onDismiss) { Text("FERMER", color = Color(0xFFD5B47D), fontSize = 10.sp) }
                }
                Text("Choisis une mythologie, puis le dieu ou la déesse de l'étage que tu souhaites défier. Aucun niveau minimum n'est requis.", color = Color(0xFFD0D2D8), fontSize = 11.sp)
                mythicTowers.forEach { tower ->
                    val towerAccent = when (tower.theme) {
                        "classical" -> Color(0xFFFFC56E)
                        "egypt" -> Color(0xFFE7B85C)
                        "nordic" -> Color(0xFF8CC9F0)
                        "east_asian" -> Color(0xFFEF8D83)
                        "celtic" -> Color(0xFF8CCB91)
                        "gothic" -> Color(0xFFB49AE8)
                        "indian" -> Color(0xFFE9A0C2)
                        "ancient_east" -> Color(0xFFD5A66F)
                        "mesoamerican" -> Color(0xFFE0C46C)
                        "african" -> Color(0xFFD99A68)
                        "tropical" -> Color(0xFF6FD4CF)
                        else -> Color(0xFFC5B38D)
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, towerAccent.copy(alpha = 0.42f), RoundedCornerShape(18.dp)),
                        colors = CardDefaults.cardColors(containerColor = towerAccent.copy(alpha = 0.075f)),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            val cleared = towerClearedFloors(progress, tower.id)
                            Box(
                                Modifier.fillMaxWidth().background(
                                    Brush.linearGradient(listOf(towerAccent.copy(alpha = 0.22f), Color(0xFF111827), towerAccent.copy(alpha = 0.08f))),
                                    RoundedCornerShape(14.dp)
                                ).padding(horizontal = 13.dp, vertical = 13.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(58.dp).background(towerAccent.copy(alpha = 0.15f), RoundedCornerShape(17.dp))
                                            .border(1.dp, towerAccent.copy(alpha = 0.48f), RoundedCornerShape(17.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(tower.symbol, fontSize = 31.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(tower.culture.uppercase(), color = towerAccent, fontSize = 8.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp)
                                        Text(tower.name, color = Color(0xFFF2E5CF), fontSize = 14.sp, fontWeight = FontWeight.Black)
                                        Text("12 DIVINITÉS • 12 ÉPREUVES", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("$cleared / 12", color = if (cleared == 12) Color(0xFFB8DDAA) else towerAccent, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                        Text(if (cleared == 12) "CONQUIS" else "PROGRESSION", color = Muted, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { cleared / 12f },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = towerAccent,
                                trackColor = Color(0xFF303A49)
                            )
                            if (tower.id in divineSealIds(divineSeals)) {
                                Text("✦ SCEAU OBTENU • ${divineSealPassive(tower.id)}", color = towerAccent, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text("Sceau verrouillé • vaincre la divinité du 12e étage", color = Muted, fontSize = 8.sp)
                            }
                            if (towerClearedFloors(progress, tower.id) == 12) {
                                Text("✦ PANTHÉON MAÎTRISÉ • RÉCOMPENSE DE 500 XP DÉJÀ OBTENUE", color = Color(0xFFB8DDAA), fontSize = 8.sp, fontWeight = FontWeight.Black)
                            } else {
                                Text("Premier succès par étage : +60 XP • conquête des 12 étages : +500 XP", color = Muted, fontSize = 8.sp)
                            }
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                tower.deities.forEachIndexed { index, deity ->
                                    val floor = index + 1
                                    val wins = towerWins(progress, tower.id, floor)
                                    OutlinedButton(
                                        onClick = { onEnter(tower.id, floor) },
                                        modifier = Modifier.width(116.dp).height(126.dp),
                                        contentPadding = PaddingValues(horizontal = 7.dp, vertical = 8.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = towerAccent.copy(alpha = if (wins > 0) 0.13f else 0.055f),
                                            contentColor = if (wins > 0) Color(0xFFB8DDAA) else Color(0xFFE0D5C4)
                                        ),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (wins > 0) Color(0xFF83B77A) else towerAccent.copy(alpha = 0.42f)
                                        ),
                                        shape = RoundedCornerShape(15.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("ÉTAGE $floor", color = towerAccent, fontSize = 7.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                                            Box(
                                                Modifier.size(43.dp)
                                                    .background(towerAccent.copy(alpha = 0.14f), CircleShape)
                                                    .border(1.dp, towerAccent.copy(alpha = 0.48f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(deity.third, fontSize = 23.sp)
                                            }
                                            Text(deity.first, fontSize = 10.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                            Text(if (wins > 0) "✓ $wins VICTOIRE(S)" else "DÉFI LIBRE", color = if (wins > 0) Color(0xFFB8DDAA) else Muted, fontSize = 7.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BattleCinematic(day: Int, playerXp: Int, playerClass: String, equippedRelic: String, relicMasteryPoints: Int, relicCollectionCount: Int, selectedTowerId: String, selectedTowerFloor: Int, divineSeals: String, mythicMusicEnabled: Boolean, physicalStrength: Int, physicalEndurance: Int, physicalMobility: Int, attributeStrength: Int, attributeEndurance: Int, attributeAgility: Int, onVictory: (Int, String, String) -> Unit) {
    val hostActivity = LocalContext.current as? ComponentActivity
    val skillContext = LocalContext.current
    val skillPreferences = remember(skillContext) { skillContext.getSharedPreferences("awakening_skills", Context.MODE_PRIVATE) }
    val mythicContext = LocalContext.current
    DisposableEffect(hostActivity) {
        val previousOrientation = hostActivity?.requestedOrientation
        hostActivity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onDispose {
            if (previousOrientation != null) hostActivity?.requestedOrientation = previousOrientation
        }
    }
    // Chaque collection représente un cycle de 30 jours. Les créatures sont renouvelées
    // automatiquement à partir de la date de départ du bestiaire, sans mise à jour de l'APK.
    val bestiarySeasons = listOf(
        listOf(
            Triple("Minotaure", "Grèce antique", "🐂"), Triple("Ammit", "Égypte ancienne", "🐊"),
            Triple("Tengu", "Japon", "👺"), Triple("Draugr", "Traditions nordiques", "💀"),
            Triple("Kelpie", "Traditions celtiques", "🐎"), Triple("Baba Yaga", "Traditions slaves", "🧙"),
            Triple("Jiangshi", "Chine", "🧟"), Triple("Manticore", "Perse antique", "🦂"),
            Triple("Arachne", "Grèce antique", "🕷️"), Triple("Kappa", "Japon", "🐢"),
            Triple("Anzû", "Mésopotamie", "🦅"), Triple("Banshee", "Traditions irlandaises", "👻"),
            Triple("Apep", "Égypte ancienne", "🐍"), Triple("Jörmungand", "Traditions nordiques", "🐉"),
            Triple("Rakshasa", "Traditions hindoues", "👹"), Triple("Qilin", "Chine", "🦌"),
            Triple("Camazotz", "Traditions mayas", "🦇"), Triple("Cipactli", "Traditions mexicas", "🐊"),
            Triple("Fomorien", "Traditions irlandaises", "🗿"), Triple("Nian", "Chine", "🦁"),
            Triple("Yamata-no-Orochi", "Japon", "🐍"), Triple("Fenrir", "Traditions nordiques", "🐺"),
            Triple("Griffon", "Méditerranée antique", "🦅"), Triple("Simurgh", "Perse", "🦚"),
            Triple("Typhon", "Grèce antique", "🌪️"), Triple("Léviathan", "Traditions proche-orientales", "🐋"),
            Triple("Roc", "Traditions arabes et persanes", "🦅"), Triple("Bakunawa", "Traditions philippines", "🐲"),
            Triple("Dragon impérial", "Chine", "🐉"), Triple("Surtr", "Traditions nordiques", "🔥")
        ),
        listOf(
            Triple("Nue", "Japon", "☁️"), Triple("Mokélé-Mbembé", "Traditions d'Afrique centrale", "🦕"),
            Triple("Adze", "Traditions ewe", "🦇"), Triple("Grootslang", "Afrique australe", "🐘"),
            Triple("Impundulu", "Traditions zouloues", "⚡"), Triple("Tokoloshe", "Traditions sotho", "👺"),
            Triple("Asanbosam", "Traditions akan", "🧛"), Triple("Ahuizotl", "Traditions mexicas", "🦦"),
            Triple("Cadejo", "Amérique centrale", "🐕"), Triple("La Llorona", "Folklore mexicain", "👻"),
            Triple("Mapinguari", "Traditions amazoniennes", "🦍"), Triple("Iara", "Traditions tupi", "🧜"),
            Triple("El Silbón", "Folklore vénézuélien", "💀"), Triple("Pishtaco", "Folklore andin", "🗡️"),
            Triple("Humbaba", "Mésopotamie", "🌲"), Triple("Lamassu", "Mésopotamie", "🪽"),
            Triple("Lamashtu", "Mésopotamie", "👹"), Triple("Pazuzu", "Mésopotamie", "🌬️"),
            Triple("Ghul", "Traditions arabes", "🧟"), Triple("Nasnas", "Folklore arabe", "🧌"),
            Triple("Alicanto", "Traditions chiliennes", "✨"), Triple("Culebrón", "Folklore chilien", "🐍"),
            Triple("Pukwudgie", "Traditions wampanoag", "🧝"), Triple("Wendigo", "Traditions algonquiennes", "🦌"),
            Triple("Thunderbird", "Traditions de peuples autochtones d'Amérique du Nord", "🦅"),
            Triple("Uktena", "Traditions cherokee", "🐉"), Triple("Amarok", "Traditions inuit", "🐺"),
            Triple("Tizheruk", "Folklore inuit", "🦎"), Triple("Qalupalik", "Traditions inuit", "🌊"),
            Triple("Mishipeshu", "Traditions anishinaabe", "🐆")
        ),
        listOf(
            Triple("Nuckelavee", "Traditions orcadiennes", "🐎"), Triple("Each-Uisge", "Traditions écossaises", "🌊"),
            Triple("Dullahan", "Folklore irlandais", "💀"), Triple("Black Annis", "Folklore anglais", "🧙"),
            Triple("Barghest", "Folklore anglais", "🐕"), Triple("Cockatrice", "Europe médiévale", "🐓"),
            Triple("Lindworm", "Europe centrale", "🐉"), Triple("Tatzelwurm", "Alpes", "🦎"),
            Triple("Basilic", "Traditions européennes", "🐍"), Triple("Strigoi", "Folklore roumain", "🧛"),
            Triple("Mora", "Folklore slave", "🌙"), Triple("Leshy", "Traditions slaves", "🌳"),
            Triple("Domovoï", "Traditions slaves", "🏚️"), Triple("Rusalka", "Traditions slaves", "🧜"),
            Triple("Vodyanoï", "Traditions slaves", "🌊"), Triple("Zmey Gorynych", "Traditions slaves", "🐲"),
            Triple("Alp", "Folklore germanique", "👤"), Triple("Wolpertinger", "Folklore bavarois", "🦌"),
            Triple("Fossegrim", "Folklore scandinave", "🎻"), Triple("Huldra", "Folklore scandinave", "🌲"),
            Triple("Mare", "Folklore germanique", "🌑"), Triple("Krampus", "Folklore alpin", "👹"),
            Triple("Troll des montagnes", "Traditions scandinaves", "🗿"), Triple("Bäckahäst", "Folklore suédois", "🐴"),
            Triple("Myrmécoléon", "Bestiaires médiévaux", "🦂"), Triple("Caladrius", "Bestiaires médiévaux", "🕊️"),
            Triple("Tarasque", "Folklore provençal", "🐲"), Triple("Vouivre", "Folklore franc-comtois", "🐍"),
            Triple("Drac", "Folklore occitan", "🐉"), Triple("Gargouille", "Folklore français", "🗿")
        ),
        listOf(
            Triple("Bakunawa", "Traditions philippines", "🐲"), Triple("Manananggal", "Folklore philippin", "🦇"),
            Triple("Aswang", "Folklore philippin", "👹"), Triple("Tikbalang", "Folklore philippin", "🐎"),
            Triple("Pontianak", "Folklore malais", "👻"), Triple("Penanggalan", "Folklore malais", "🧛"),
            Triple("Orang Minyak", "Folklore malais", "🖤"), Triple("Toyol", "Folklore malais", "👶"),
            Triple("Barong Landung", "Traditions balinaises", "🎭"), Triple("Rangda", "Traditions balinaises", "👹"),
            Triple("Leyak", "Folklore balinais", "🦉"), Triple("Naga", "Traditions d'Asie du Sud et du Sud-Est", "🐉"),
            Triple("Garuda", "Traditions hindoues et bouddhiques", "🦅"), Triple("Makara", "Traditions indiennes", "🐊"),
            Triple("Vetala", "Folklore indien", "🧟"), Triple("Brahmarakshasa", "Folklore indien", "👹"),
            Triple("Pishacha", "Traditions indiennes", "👤"), Triple("Karkadann", "Folklore persan", "🦏"),
            Triple("Hadhayosh", "Traditions iraniennes", "🐂"), Triple("Div", "Folklore persan", "👹"),
            Triple("Shadhavar", "Folklore persan", "🦌"), Triple("Manticore royale", "Folklore persan", "🦂"),
            Triple("Al", "Folklore arménien", "🌬️"), Triple("Deev", "Folklore caucasien", "👹"),
            Triple("Abaasy", "Traditions sakha", "🧌"), Triple("Charybde", "Mythologie grecque", "🌊"),
            Triple("Scylla", "Mythologie grecque", "🐙"), Triple("Empousa", "Mythologie grecque", "🔥"),
            Triple("Lamia", "Mythologie grecque", "🐍"), Triple("Orthros", "Mythologie grecque", "🐕")
        )
    )
    val cycleNumber = ((day - 1).coerceAtLeast(0) / 30)
    val seasonIndex = cycleNumber % bestiarySeasons.size
    val dayInSeason = (day - 1).coerceAtLeast(0) % 30
    val selectedTower = mythicTowers.firstOrNull { it.id == selectedTowerId }
    val monster = selectedTower?.deities?.getOrNull((selectedTowerFloor - 1).coerceIn(0, 11)) ?: bestiarySeasons[seasonIndex][dayInSeason]
    DisposableEffect(selectedTowerId, selectedTowerFloor, mythicMusicEnabled) {
        if (mythicMusicEnabled && selectedTower != null) {
            MythicSoundscape.start(selectedTower.id, monster.first, selectedTower.theme, selectedTowerFloor)
        } else {
            MythicSoundscape.stop()
        }
        onDispose { MythicSoundscape.stop() }
    }
    val monsterName = monster.first
    val deityAbilities = remember(mythicContext, monsterName, selectedTowerId, selectedTowerFloor) {
        MythicAbilityCatalog.load(mythicContext, monsterName)
    }
    val deityPowerIndex = if (selectedTower != null) (selectedTowerFloor - 1) % 4 else -1
    val deitySignatureName = when (deityPowerIndex) {
        0 -> "Foudre souveraine"
        1 -> "Moisson vitale"
        2 -> "Égide astrale"
        3 -> "Renaissance sacrée"
        else -> ""
    }
    val deitySignatureDescription = when (deityPowerIndex) {
        0 -> "Toutes les 4 attaques : +8 dégâts divins"
        1 -> "Toutes les 4 attaques : vole 12 PV au héros"
        2 -> "Toutes les 4 attaques : protège le dieu du prochain coup (-28 %)"
        3 -> "Toutes les 4 attaques : récupère 18 PV"
        else -> ""
    }
    val monsterCulture = if (selectedTower != null) selectedTower.culture else monster.second
    val monsterSymbol = monster.third
    val isBoss = selectedTower != null || dayInSeason >= 24
    val cultureKey = monsterCulture.lowercase()
    val arenaTheme = selectedTower?.theme ?: when {
        listOf("égypte", "egypt").any { cultureKey.contains(it) } -> "egypt"
        listOf("japon", "japanese", "chine", "chinois", "corée").any { cultureKey.contains(it) } -> "east_asian"
        listOf("nordique", "scandinave", "germanique", "alpin", "orcadien", "écossais").any { cultureKey.contains(it) } -> "nordic"
        listOf("celtique", "irlandais", "irland", "britannique", "anglais", "gallois").any { cultureKey.contains(it) } -> "celtic"
        listOf("maya", "mexic", "aztèque", "azte", "inca", "andin").any { cultureKey.contains(it) } -> "mesoamerican"
        listOf("mésopotam", "perse", "iran", "arabe", "proche-orient", "caucas").any { cultureKey.contains(it) } -> "ancient_east"
        listOf("hindou", "indien", "indienne", "indiennes", "sanskrit").any { cultureKey.contains(it) } -> "indian"
        listOf("philipp", "malais", "balinais", "indonés", "sud-est asiatique", "amazon", "tupi").any { cultureKey.contains(it) } -> "tropical"
        listOf("inuit", "arctique", "nord-américain").any { cultureKey.contains(it) } -> "arctic"
        listOf("afrique", "africain", "zoulou", "akan", "ewe", "sotho").any { cultureKey.contains(it) } -> "african"
        listOf("grèce", "grec", "méditerranée", "rome").any { cultureKey.contains(it) } -> "classical"
        else -> "gothic"
    }
    val arenaPalette = when (arenaTheme) {
        "egypt" -> listOf(Color(0xFF806044), Color(0xFFD5AD62), Color(0xFFFFB64D), Color(0xFF33271F))
        "east_asian" -> listOf(Color(0xFF24464A), Color(0xFF67B9A5), Color(0xFFDC6650), Color(0xFF142A32))
        "nordic" -> listOf(Color(0xFF40515E), Color(0xFF9ABBCB), Color(0xFF8BD7E8), Color(0xFF182630))
        "celtic" -> listOf(Color(0xFF354A38), Color(0xFF91A66A), Color(0xFFB4C878), Color(0xFF18251D))
        "mesoamerican" -> listOf(Color(0xFF59402F), Color(0xFFC17A4A), Color(0xFFE5B45C), Color(0xFF2D201C))
        "ancient_east" -> listOf(Color(0xFF454052), Color(0xFFB28A53), Color(0xFF6D9EB5), Color(0xFF211E2B))
        "indian" -> listOf(Color(0xFF56333A), Color(0xFFD5A64E), Color(0xFFE46D4F), Color(0xFF281B25))
        "tropical" -> listOf(Color(0xFF29483B), Color(0xFF78A66B), Color(0xFF62C6B0), Color(0xFF142820))
        "arctic" -> listOf(Color(0xFF3B5365), Color(0xFFA8CBD8), Color(0xFF8DE5F2), Color(0xFF182A3A))
        "african" -> listOf(Color(0xFF59432D), Color(0xFFC28B4B), Color(0xFFE1A85C), Color(0xFF2C2118))
        "classical" -> listOf(Color(0xFF57545A), Color(0xFFC8BFA9), Color(0xFFD9A85F), Color(0xFF29272B))
        else -> listOf(Color(0xFF343740), Color(0xFF858B9A), Color(0xFF9A657D), Color(0xFF17191E))
    }
    val bossAttackStyle = when {
        listOf("léviathan", "leviathan", "qalupalik", "mishipeshu", "charybde", "scylla", "bakunawa").any { monsterName.lowercase().contains(it) } -> "Marée"
        listOf("dragon", "bakunawa", "jormungand", "naga", "uktena", "lindworm", "zmey", "vouivre", "drac", "typhon", "hydra", "serpent").any { monsterName.lowercase().contains(it) } -> "Souffle"
        listOf("roc", "thunderbird", "garuda", "simurgh", "griffon", "anzu").any { monsterName.lowercase().contains(it) } -> "Plongeon"
        listOf("banshee", "wendigo", "draugr", "strigoi", "pontianak", "rangda", "vetala", "dullahan", "surtr", "empousa").any { monsterName.lowercase().contains(it) } -> "Malédiction"
        listOf("minotaure", "fenrir", "amarok", "orthros", "krampus", "troll", "hadhayosh", "karkadann").any { monsterName.lowercase().contains(it) } -> "Charge"
        else -> "Frappe lourde"
    }
    val bossSignatureName = when (bossAttackStyle) {
        "Souffle" -> "Fournaise primordiale"
        "Plongeon" -> "Châtiment céleste"
        "Marée" -> "Déluge abyssal"
        "Malédiction" -> "Sceau de damnation"
        "Charge" -> "Ruée du prédateur"
        else -> "Brise-garde colossale"
    }
    val bossSignatureTactic = when (bossAttackStyle) {
        "Souffle" -> "sors de sa ligne de mire avant l'explosion"
        "Plongeon" -> "esquive latéralement au dernier instant"
        "Marée" -> "recule pour échapper à la vague"
        "Malédiction" -> "pare l'incantation pour préserver ton combo"
        "Charge" -> "décale-toi de sa trajectoire"
        else -> "lève ta garde au signal d'impact"
    }
    val bossSignatureBonusDamage = when (bossAttackStyle) {
        "Souffle" -> 5
        "Plongeon" -> 3
        "Marée" -> 4
        "Malédiction" -> 2
        "Charge" -> 4
        else -> 3
    }
    // Une parade parfaite contre une ultime ouvre une fenêtre de riposte propre à l'archétype.
    val bossParryCounterDamage = when (bossAttackStyle) {
        "Souffle" -> 14
        "Plongeon" -> 12
        "Marée" -> 13
        "Malédiction" -> 11
        "Charge" -> 15
        else -> 12
    }
    // Chaque famille de boss possède une faiblesse exploitable par une classe précise.
    val bossWeaknessClass = when (bossAttackStyle) {
        "Souffle" -> "Mage"
        "Plongeon" -> "Voleur"
        "Marée" -> "Guerrier"
        "Malédiction" -> "Chevalier de la mort"
        "Charge" -> "Voleur"
        else -> "Guerrier"
    }
    val bossWeaknessMultiplier = if (isBoss && playerClass == bossWeaknessClass) 1.20f else 1f
    val bossWeaknessActive = isBoss && playerClass == bossWeaknessClass
    val bossWeaknessHint = if (bossWeaknessActive) " • FAIBLESSE EXPLOITÉE : +20 % de dégâts !" else ""
    // Signature tactique déterministe par divinité : chaque nom produit son propre
    // tempo, sa portée et sa puissance, sans ajouter de coût aléatoire ni toucher aux commandes.
    val deityCombatSeed = kotlin.math.abs(monsterName.hashCode())
    val deityAttackTempo = if (selectedTower != null) 0.88f + (deityCombatSeed % 25) / 100f else 1f
    val deityAttackForce = if (selectedTower != null) 0.92f + ((deityCombatSeed / 7) % 21) / 100f else 1f
    val deityAttackReach = if (selectedTower != null) 0.92f + ((deityCombatSeed / 13) % 17) / 100f else 1f
    val deityCombatSignature = when ((deityCombatSeed / 19) % 6) {
        0 -> "PRESSION"
        1 -> "POINTE"
        2 -> "ONDE"
        3 -> "FEINTE"
        4 -> "RUPTURE"
        else -> "POURSUITE"
    }
    val bossAttackRange = (if (isBoss && bossAttackStyle in listOf("Souffle", "Marée", "Malédiction", "Plongeon")) 4.1f else 2.15f) * deityAttackReach
    val bossLabel = if (isBoss) " • BOSS" else ""
    var showBossIntro by rememberSaveable(day, selectedTowerId, selectedTowerFloor) { mutableStateOf(isBoss) }
    LaunchedEffect(day, selectedTowerId, selectedTowerFloor, isBoss) {
        showBossIntro = isBoss
        if (isBoss) {
            delay(2600L)
            showBossIntro = false
        }
    }
    val rankLabel = if (dayInSeason < 6) "E" else if (dayInSeason < 13) "D" else if (dayInSeason < 20) "C" else if (dayInSeason < 25) "B" else "A"
    val evolution = when (playerXp) {
        in 0..499 -> "APPRENTI"
        in 500..1499 -> "COMBATTANT"
        in 1500..2999 -> "ÉVEILLÉ"
        in 3000..5999 -> "CHASSEUR"
        else -> "ÉLITE"
    }
    val classWeapon = when (playerClass) { "Mage" -> "Sceptre arcanique"; "Guerrier" -> "Épée de guerre"; "Chevalier de la mort" -> "Lame runique maudite"; "Voleur" -> "Dagues jumelles"; else -> "Arme" }
    val classPowerName = when (playerClass) { "Mage" -> "MÉTÉORE ARCANIQUE"; "Guerrier" -> "FRAPPE TITANESQUE"; "Chevalier de la mort" -> "DRAIN MORTEL"; "Voleur" -> "LAME FANTÔME"; else -> "POUVOIR" }
    val weapon = when (playerXp) {
        in 0..499 -> "Poings • style de base"
        in 500..1499 -> "Lame d'entraînement"
        in 1500..2999 -> "Épée runique"
        in 3000..5999 -> "Lame du chasseur"
        else -> "Arme éveillée"
    }
    // Chaque classe possède son propre parcours de cinq compétences.
    // Les paliers correspondent aux seuils de progression déjà utilisés par le combat.
    val skills = when (playerClass) {
        "Mage" -> listOf(
            Triple("Étincelle arcanique", 0, "Décharge magique à distance ; les frappes physiques sont moins puissantes."),
            Triple("Projectile astral", 500, "Débloque le MÉTÉORE ARCANIQUE et sa portée magique étendue."),
            Triple("Voile prismatique", 1500, "Le pouvoir marque la cible : la prochaine frappe profite de la Faille arcanique."),
            Triple("Nova stellaire", 3000, "Le pouvoir arcanique atteint son deuxième niveau de puissance."),
            Triple("Archimage primordial", 6000, "Libère la puissance maximale du météore arcanique.")
        )
        "Guerrier" -> listOf(
            Triple("Frappe brutale", 0, "Coups physiques renforcés et meilleure résistance naturelle."),
            Triple("Garde du rempart", 500, "Une parade réussie soigne et déclenche une riposte."),
            Triple("Brise-armure", 1500, "Les contres infligent davantage de dégâts."),
            Triple("Colère du titan", 3000, "Le pouvoir étourdit plus longtemps les gardiens et interrompt leur rythme."),
            Triple("Avatar de guerre", 6000, "Déchaîne la frappe titanesque à son plein potentiel.")
        )
        "Chevalier de la mort" -> listOf(
            Triple("Lame nécrotique", 0, "Chaque attaque absorbe une petite quantité de vie."),
            Triple("Sang maudit", 500, "Débloque le DRAIN MORTEL et sa régénération."),
            Triple("Moisson funeste", 1500, "Le chevalier profite de sa robustesse et de son vol de vie."),
            Triple("Marée des âmes", 3000, "Le drain devient plus puissant ; il s’intensifie lorsque tes PV sont bas."),
            Triple("Roi des damnés", 6000, "Le pouvoir nécrotique atteint sa forme ultime.")
        )
        else -> listOf(
            Triple("Lame furtive", 0, "Attaques rapides et chances de coup critique."),
            Triple("Entaille fantôme", 500, "Débloque la LAME FANTÔME, rapide et précise."),
            Triple("Pas de l'ombre", 1500, "Esquive améliorée et déplacement éclair."),
            Triple("Exécution", 3000, "Le pouvoir inflige des dégâts supplémentaires aux cibles affaiblies."),
            Triple("Spectre légendaire", 6000, "La lame fantôme libère toute sa puissance.")
        )
    }
    val baseHeroMaxHp = when (playerClass) { "Chevalier de la mort" -> 120; "Guerrier" -> 110; "Voleur" -> 95; else -> 85 }
    val relicEquipped = equippedRelic.isNotBlank()
    val relicRank = relicMasteryLevel(relicMasteryPoints)
    val relicPower = when (equippedRelic) {
        "Cœur solaire d'Amon" -> "solar"
        "Perle du dragon céleste" -> "dragon"
        "Rune éternelle d'Yggdrasil" -> "yggdrasil"
        "Serment des anciens menhirs" -> "menhir"
        "Disque du soleil jaguar" -> "jaguar"
        "Sceau astral de Babylone" -> "babylon"
        "Lotus immortel de Vishnu" -> "lotus"
        "Écaille sacrée du Bakunawa" -> "bakunawa"
        "Masque ancestral des esprits" -> "mask"
        "Lauriers d'or de l'Olympe" -> "olympus"
        else -> ""
    }
    val collectionRank = relicCollectionRank(relicCollectionCount)
    val collectionDamageMultiplier = 1f + collectionRank * 0.03f
    val collectionHpBonus = if (collectionRank >= 3) 10 else if (collectionRank == 2) 5 else 0
    val divineSealCount = divineSealIds(divineSeals).size
    val divineUltimateUnlocked = divineSealCount >= 3
    val divineUltimateName = when { divineSealCount >= 12 -> "CATACLYSME DU PANTHÉON"; divineSealCount >= 9 -> "JUGEMENT DES NEUF"; divineSealCount >= 6 -> "COLÈRE DES SIX"; divineSealCount >= 3 -> "ÉCLAT DIVIN"; else -> "ULTIME VERROUILLÉ" }
    val divineVitalityBonus = divineSealVitalityBonus(divineSeals)
    val divineDamageMultiplier = 1f + divineSealDamageBonus(divineSeals)
    val divineGuardMultiplier = 1f - divineSealGuardBonus(divineSeals)
    val physicalPath = physicalSpecialization(playerClass, physicalStrength, physicalEndurance, physicalMobility)
    // La voie choisie est propre à chaque classe et reste mémorisée entre les combats.
    var selectedSpecializationAttribute by rememberSaveable(playerClass) { mutableStateOf(physicalPath.attribute) }
    // Une compétence peut être équipée par classe ; le choix reste distinct entre les quatre archétypes.
    var selectedSkillName by rememberSaveable(playerClass) {
        mutableStateOf(skillPreferences.getString("equipped_skill_$playerClass", "") ?: "")
    }
    val selectedSpecializationScore = when (selectedSpecializationAttribute) {
        "FORCE" -> physicalStrength
        "ENDURANCE" -> physicalEndurance
        else -> physicalMobility
    }
    val activeSpecializationTitle = when (playerClass) {
        "Mage" -> when (selectedSpecializationAttribute) { "FORCE" -> "MAGE DE BATAILLE"; "ENDURANCE" -> "ARCHIMAGE DU TEMPS LONG"; else -> "TISSEUR DE FLUX" }
        "Guerrier" -> when (selectedSpecializationAttribute) { "FORCE" -> "BRISEUR DE LIGNES"; "ENDURANCE" -> "REMpart INÉBRANLABLE"; else -> "DUELLISTE D'ACIER" }
        "Chevalier de la mort" -> when (selectedSpecializationAttribute) { "FORCE" -> "EXÉCUTEUR NÉCROTIQUE"; "ENDURANCE" -> "GARDE DU TOMBEAU"; else -> "FANTÔME DES CRYPTES" }
        "Voleur" -> when (selectedSpecializationAttribute) { "FORCE" -> "LAME ASSASSINE"; "ENDURANCE" -> "CHASSEUR INFATIGABLE"; else -> "OMBRE INSAISISSABLE" }
        else -> physicalPath.title
    }
    val physicalTier = when { selectedSpecializationScore >= 50 -> 3; selectedSpecializationScore >= 25 -> 2; selectedSpecializationScore >= 10 -> 1; else -> 0 }
    val specializationBonus = specializationCombatBonus(playerClass, selectedSpecializationAttribute, physicalTier)
    val relicSynergyBonus = relicSpecializationSynergy(relicPower, selectedSpecializationAttribute, physicalTier)
    val characterProgression = playerProgression(playerXp)
    val allocatedAttributes = CharacterAttributes(attributeStrength, attributeEndurance, attributeAgility)
    val physicalDamageMultiplier = (if (selectedSpecializationAttribute == "FORCE") 1f + physicalTier * 0.02f else 1f) * specializationBonus.damageMultiplier * relicSynergyBonus.damageMultiplier * characterProgression.combatDamageMultiplier * allocatedAttributes.damageMultiplier()
    val physicalVitalityBonus = if (selectedSpecializationAttribute == "ENDURANCE") physicalTier * 4 else 0
    val physicalDodgeBonus = (if (selectedSpecializationAttribute == "MOBILITÉ") physicalTier * 0.12f else 0f) + specializationBonus.dodgeDistanceBonus + relicSynergyBonus.dodgeDistanceBonus + allocatedAttributes.dodgeBonusMeters()
    val incomingSpecializationMultiplier = specializationBonus.incomingDamageMultiplier * relicSynergyBonus.incomingDamageMultiplier
    val heroMaxHp = baseHeroMaxHp + characterProgression.bonusMaxHealth + allocatedAttributes.bonusMaxHealth() + collectionHpBonus + divineVitalityBonus + physicalVitalityBonus + if (relicPower == "solar") 18 + (relicRank - 1) * 4 else 0
    val towerFloorRank = if (selectedTower != null) selectedTowerFloor.coerceIn(1, 12) else 1
    // Chaque étage reçoit un affixe déterministe : les quatre mécaniques alternent dans chaque tour.
    val towerAffixIndex = if (selectedTower != null) (towerFloorRank - 1) % 4 else -1
    val towerAffixName = when (towerAffixIndex) {
        0 -> "BASTION"
        1 -> "FUREUR"
        2 -> "HÂTE"
        3 -> "FLÉAU"
        else -> ""
    }
    val towerAffixDescription = when (towerAffixIndex) {
        0 -> "Vitalité du gardien +25 %"
        1 -> "Dégâts ennemis +12 %"
        2 -> "Cadence des attaques +18 %"
        3 -> "Butin d'XP +20"
        else -> ""
    }
    val towerBaseHp = if (selectedTower != null) 100 + (towerFloorRank - 1) * 8 else 100
    val monsterMaxHp = (towerBaseHp * if (towerAffixIndex == 0) 1.25f else 1f).toInt()
    val towerDamageMultiplier = (if (selectedTower != null) 1f + (towerFloorRank - 1) * 0.025f else 1f) *
        if (towerAffixIndex == 1) 1.12f else 1f
    val towerAttackIntervalMultiplier = if (towerAffixIndex == 2) 0.82f else 1f
    val towerAffixReward = if (towerAffixIndex == 3) 20 else 0
    var monsterHp by rememberSaveable(day, selectedTowerId, selectedTowerFloor) { mutableIntStateOf(monsterMaxHp) }
    var heroHp by rememberSaveable(day, playerClass, equippedRelic, selectedTowerId, selectedTowerFloor, divineSeals) { mutableIntStateOf(heroMaxHp) }
    // Ressource tactique commune : les actions fortes doivent être choisies, pas spammées.
    val heroMaxStamina = 100
    var heroStamina by rememberSaveable(day, playerClass, selectedTowerId, selectedTowerFloor) { mutableIntStateOf(heroMaxStamina) }
    val mythicAbilityCooldowns = remember(day, selectedTowerId, selectedTowerFloor) { mutableStateListOf(0L, 0L, 0L) }
    var cooldownClock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(day, selectedTowerId, selectedTowerFloor, monsterHp, heroHp) {
        while (monsterHp > 0 && heroHp > 0) {
            cooldownClock = System.currentTimeMillis()
            delay(250L)
        }
    }
    var deityWardActive by rememberSaveable(day, selectedTowerId, selectedTowerFloor) { mutableStateOf(false) }
    var divineUltimateUsed by rememberSaveable(day, selectedTowerId, selectedTowerFloor) { mutableStateOf(false) }
    var deityAscended by rememberSaveable(day, selectedTowerId, selectedTowerFloor) { mutableStateOf(false) }
    var bossPhase by rememberSaveable(day, selectedTowerId, selectedTowerFloor) { mutableIntStateOf(1) }
    var combatBonus by rememberSaveable(day) { mutableIntStateOf(0) }
    var comboCount by rememberSaveable(day) { mutableIntStateOf(0) }
    var comboResetSerial by remember(day) { mutableIntStateOf(0) }
    var combatLog by rememberSaveable(day) { mutableStateOf("Le gardien approche dans les ruines.") }
    var lastSkillActivation by rememberSaveable(day, playerClass) { mutableStateOf("Aucune compétence déclenchée pour le moment.") }
    var skillActivationHistory by rememberSaveable(day, playerClass) { mutableStateOf(listOf<String>()) }
    var chosenAction by rememberSaveable(day) { mutableStateOf("Exploration") }
    var combatEffectKind by remember(day) { mutableStateOf("Attaque") }
    var activeMythicEffectColor by remember(day) { mutableIntStateOf(android.graphics.Color.rgb(150, 115, 255)) }
    var activeMythicEffectStyle by remember(day) { mutableIntStateOf(0) }
    // Stable ability-name signature selects a distinct impact motif for each mythic skill.
    var activeMythicEffectName by remember(day) { mutableStateOf("") }
    var combatEffectSerial by remember(day) { mutableIntStateOf(0) }
    var combatEffectProgress by remember(day) { mutableFloatStateOf(0f) }
    var joystickVector by remember { mutableStateOf(Offset.Zero) }
    var bossTargetLocked by remember(day) { mutableStateOf(false) }
    // Positions et vitesses conservées hors de l'état Compose : le déplacement est intégré
    // directement dans la boucle de rendu pour éviter les recompositions à chaque frame.
    val worldPosition = remember(day) { floatArrayOf(-0.95f, 0.35f) }
    val enemyPosition = remember(day) { floatArrayOf(0.95f, -0.55f) }
    // Impulsion physique appliquée au gardien après chaque impact du joueur.
    val enemyKnockback = remember(day) { floatArrayOf(0f, 0f) }
    // Court temps de déséquilibre après un impact : le gardien marque le coup avant de repartir.
    val enemyStagger = remember(day) { floatArrayOf(0f) }
    // Phase de reprise après le déséquilibre : le gardien retrouve progressivement son aplomb.
    val enemyRecoveryTimer = remember(day) { floatArrayOf(0f) }
    // Décalage angulaire bref : chaque boss pivote différemment sous l’impact.
    val enemyReactionYaw = remember(day) { floatArrayOf(0f) }
    val bossImpactProfile = remember(monsterName, monsterCulture, arenaTheme) {
        MythicBossImpactProfiles.resolve(monsterName, monsterCulture, arenaTheme)
    }
    val enemyMarkedTimer = remember(day) { floatArrayOf(0f) }
    // Réaction physique du chevalier lorsqu'une frappe ennemie atteint sa cible.
    val heroKnockback = remember(day) { floatArrayOf(0f, 0f) }
    val heroStagger = remember(day) { floatArrayOf(0f) }
    val heroDamageFlash = remember(day) { floatArrayOf(0f) }
    val movementVelocity = remember(day) { floatArrayOf(0f, 0f) }
    val cameraPosition = remember(day) { floatArrayOf(-0.95f, 2.85f, 4.85f) }
    // Impulsion de caméra brève pour donner du poids aux impacts sans perturber le suivi.
    val cameraShake = remember(day) { floatArrayOf(0f, 0f) }
    val facingDirection = remember(day) { floatArrayOf(0f, -1f) }
    // Angle visé et angle courant séparés pour lisser les rotations du chevalier.
    val heroYaw = remember(day) { floatArrayOf(kotlin.math.PI.toFloat()) }
    val previousFrameNanos = remember(day) { longArrayOf(0L) }
    var enemyAttackImpact by rememberSaveable(day) { mutableIntStateOf(0) }
    var enemyAttackActive by remember(day) { mutableStateOf(false) }
    var enemyAttackParried by remember(day) { mutableStateOf(false) }
    var perfectDodgeWindow by remember(day) { mutableStateOf(false) }
    var perfectDodgeSerial by remember(day) { mutableIntStateOf(0) }
    var showSkillTree by rememberSaveable(day) { mutableStateOf(false) }
    // Les boss peuvent éveiller des zones dangereuses dans leur sanctuaire.
    var bossHazardWarning by remember(day) { mutableStateOf(false) }
    var bossHazardActive by remember(day) { mutableStateOf(false) }
    var bossHazardSerial by remember(day) { mutableIntStateOf(0) }
    var bossExposed by remember(day) { mutableStateOf(false) }
    var bossExposureSerial by remember(day) { mutableIntStateOf(0) }
    // Le boss observe les habitudes du joueur et adapte brièvement ses ripostes.
    var bossLastPlayerAction by remember(day) { mutableStateOf("") }
    var bossRepeatedActionCount by remember(day) { mutableIntStateOf(0) }
    // La mémoire tactique du boss s'estompe si le joueur change de rythme.
    val bossPatternMemoryTimer = remember(day) { floatArrayOf(0f) }
    var bossAdaptiveGuardMultiplier by remember(day) { mutableFloatStateOf(1f) }
    val bossHazardPosition = remember(day) { floatArrayOf(-2.8f, -2.2f) }
    val haptic = LocalHapticFeedback.current
    // La vigueur revient progressivement hors des actions engagées et des impacts ennemis.
    LaunchedEffect(day) {
        while (monsterHp > 0 && heroHp > 0) {
            delay(180L)
            if (chosenAction == "Exploration" && !enemyAttackActive && heroStamina < heroMaxStamina) {
                heroStamina = (heroStamina + 1).coerceAtMost(heroMaxStamina)
            }
        }
    }
    fun updateBossPhase() {
        if (!isBoss || monsterHp <= 0) return
        val monsterHealthPercent = monsterHp.toFloat() / monsterMaxHp
        val nextPhase = when {
            monsterHealthPercent <= 0.33f -> 3
            monsterHealthPercent <= 0.66f -> 2
            else -> 1
        }
        if (nextPhase > bossPhase) {
            bossPhase = nextPhase
            combatLog = when (nextPhase) {
                2 -> "$monsterName se métamorphose ! Sa carapace se renforce et ses assauts s'accélèrent."
                else -> {
                    deityAscended = selectedTower != null
                    if (deityAscended) "$monsterName accomplit son ASCENSION DIVINE ! Son pouvoir signature atteint son apogée." else "$monsterName libère sa forme apocalyptique ! Survis à son déchaînement !"
                }
            }
            cameraShake[0] = 0.22f
            cameraShake[1] = 1f
            combatEffectKind = "BossPhase"
            combatEffectSerial += 1
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    // Les boss légendaires changent réellement de forme et de résistance à chaque seuil.
    val bossFormName = if (!isBoss) "" else when (bossPhase) {
        1 -> when (bossAttackStyle) {
            "Souffle" -> "ÉVEIL DU WYRM"
            "Plongeon" -> "ASCENSION CÉLESTE"
            "Marée" -> "ABYSSE ÉMERGENT"
            "Malédiction" -> "VOILE MAUDIT"
            "Charge" -> "INSTINCT PRIMITIF"
            else -> "CARAPACE ANCESTRALE"
        }
        2 -> when (bossAttackStyle) {
            "Souffle" -> "DRAGON DE LA FOURNAISE"
            "Plongeon" -> "JUGEMENT DES CIEUX"
            "Marée" -> "LÉVIATHAN DÉCHAÎNÉ"
            "Malédiction" -> "AVATAR DE LA RUINE"
            "Charge" -> "PRÉDATEUR SANGUINAIRE"
            else -> "TITAN EN FUREUR"
        }
        else -> when (bossAttackStyle) {
            "Souffle" -> "SOLEIL DÉVORANT"
            "Plongeon" -> "CATACLYSME CÉLESTE"
            "Marée" -> "MAELSTRÖM APOCALYPTIQUE"
            "Malédiction" -> "NÉANT INCARNÉ"
            "Charge" -> "FLÉAU DU MONDE"
            else -> "COLOSSE DE LA FIN"
        }
    }
    val bossFormDescription = when (bossPhase) {
        1 -> "Forme éveillée • observe ses attaques et prépare ta stratégie."
        2 -> "Métamorphose • défense renforcée, assauts accélérés et pression accrue."
        else -> "Forme apocalyptique • résistance extrême, ultimes plus fréquentes et assauts en chaîne."
    }
    val bossFormDamageMultiplier = when (bossPhase) { 1 -> 1f; 2 -> 0.92f; else -> 0.86f }
    val towerFloorReward = if (selectedTower != null) (towerFloorRank - 1) * 5 else 0
    val reward = 30 + combatBonus + (if (isBoss) 25 else 0) + towerFloorReward + towerAffixReward
    val gearTier = when (playerXp) { in 0..499 -> 1; in 500..1499 -> 2; in 1500..2999 -> 3; in 3000..5999 -> 4; else -> 5 }
    val gearLabel = listOf("Équipement du novice", "Épaulières renforcées", "Armure runique", "Armure du chasseur", "Panoplie éveillée")[gearTier - 1]
    var heroModelNode by remember { mutableStateOf<ModelNode?>(null) }
    var enemyModelNode by remember { mutableStateOf<ModelNode?>(null) }
    var heroClassOrnaments by remember { mutableStateOf<List<CylinderNode>>(emptyList()) }

    LaunchedEffect(perfectDodgeSerial) {
        if (perfectDodgeSerial > 0) {
            perfectDodgeWindow = true
            delay(720L)
            perfectDodgeWindow = false
        }
    }

    LaunchedEffect(day) {
        while (monsterHp > 0 && heroHp > 0) {
            delay(((if (isBoss) when (bossPhase) { 1 -> 1900L; 2 -> 1550L; else -> 1250L } else 2400L) * towerAttackIntervalMultiplier * deityAttackTempo).toLong().coerceAtLeast(700L))
            if (monsterHp > 0 && heroHp > 0) {
                val dx = worldPosition[0] - enemyPosition[0]
                val dz = worldPosition[1] - enemyPosition[1]
                val distance = kotlin.math.sqrt(dx * dx + dz * dz)
                if (distance < bossAttackRange) {
                    // Une attaque ultime signature survient périodiquement à partir de la phase II.
                    val bossUltimateStrike = isBoss && bossPhase >= 2 && (enemyAttackImpact + 1) % (if (bossPhase >= 3) 3 else 4) == 0
                    val deitySignatureTrigger = selectedTower != null && (enemyAttackImpact + 1) % 4 == 0
                    // Chaque divinité annonce périodiquement son pouvoir signature.
                    if (isBoss && bossRepeatedActionCount >= bossImpactProfile.adaptationThreshold &&
                        bossImpactProfile.adaptationStyle == "EVADE") {
                        val safeDistance = distance.coerceAtLeast(0.01f)
                        val side = if (bossImpactProfile.turnImpulse >= 0f) 1f else -1f
                        enemyPosition[0] += (-dz / safeDistance) * bossImpactProfile.sidestepDistance * side
                        enemyPosition[1] += (dx / safeDistance) * bossImpactProfile.sidestepDistance * side
                    }
                    enemyAttackActive = true
                    combatLog = if (deitySignatureTrigger) {
                        "$monsterName invoque son pouvoir divin : $deitySignatureName ! $deitySignatureDescription."
                    } else if (bossUltimateStrike) {
                        "$monsterName prépare $bossSignatureName ! $bossSignatureTactic."
                    } else if (!isBoss) {
                        "$monsterName pousse un rugissement et prépare une frappe ! Esquive maintenant."
                    } else if (bossRepeatedActionCount >= bossImpactProfile.adaptationThreshold) {
                        when (bossImpactProfile.adaptationStyle) {
                            "PUNISH" -> "$monsterName a anticipé ton enchaînement et prépare une riposte punitive !"
                            "EVADE" -> "$monsterName lit ton rythme et se prépare à esquiver ton prochain assaut !"
                            "GUARD" -> "$monsterName renforce sa garde contre ton attaque répétée !"
                            else -> "$monsterName attend ton prochain mouvement pour briser ton rythme !"
                        }
                    } else when (bossAttackStyle) {
                        "Souffle" -> "$monsterName aspire l'air : souffle dévastateur imminent !"
                        "Plongeon" -> "$monsterName prend son envol : prépare-toi à esquiver son plongeon !"
                        "Marée" -> "$monsterName rassemble les eaux : vague imminente, éloigne-toi !"
                        "Malédiction" -> "$monsterName libère une malédiction : romps la distance !"
                        "Charge" -> "$monsterName gratte le sol : charge imminente, esquive latéralement !"
                        else -> "$monsterName prépare une frappe écrasante ! Pare ou esquive."
                    }
                    delay(if (bossUltimateStrike) 1050L else if (isBoss && bossPhase == 3) 560 else if (isBoss && bossPhase == 2) 490 else 420)
                    enemyAttackImpact += 1
                    val impactDx = worldPosition[0] - enemyPosition[0]
                    val impactDz = worldPosition[1] - enemyPosition[1]
                    val impactDistance = kotlin.math.sqrt(impactDx * impactDx + impactDz * impactDz)
                    if (enemyAttackParried) {
                        if (bossUltimateStrike && monsterHp > 0) {
                            val counterDamage = (bossParryCounterDamage * if (bossPhase >= 3) 1.6f else 1f).toInt()
                            monsterHp = (monsterHp - counterDamage).coerceAtLeast(0)
                            combatLog = when (bossAttackStyle) {
                                "Souffle" -> "PARADE ARDENTE ! Tu traverses la Fournaise primordiale et frappes $monsterName : $counterDamage dégâts."
                                "Plongeon" -> "CONTRE CÉLESTE ! Tu punis le plongeon de $monsterName : $counterDamage dégâts."
                                "Marée" -> "BRISE-VAGUE ! Tu retournes le Déluge abyssal contre $monsterName : $counterDamage dégâts."
                                "Malédiction" -> "RUPTURE RUNIQUE ! Tu interromps le Sceau de damnation : $counterDamage dégâts."
                                "Charge" -> "CONTRE DU PRÉDATEUR ! Tu stoppes net la Ruée : $counterDamage dégâts."
                                else -> "RIPOSTE COLOSSALE ! Tu brises l'élan de $monsterName : $counterDamage dégâts."
                            }
                        } else {
                            combatLog = "Parade parfaite ! La frappe de $monsterName est déviée."
                        }
                    } else if (perfectDodgeWindow) {
                        perfectDodgeWindow = false
                        comboCount = (comboCount + 1).coerceAtMost(5)
                        comboResetSerial += 1
                        combatBonus += 8
                        if (isBoss) {
                            bossExposed = true
                            bossExposureSerial += 1
                            combatEffectKind = "BossExpose"
                            combatEffectSerial += 1
                        }
                        heroStamina = (heroStamina + 12).coerceAtMost(heroMaxStamina)
                        combatLog = if (isBoss) "ESQUIVE PARFAITE ! Tu traverses l'attaque de $monsterName : +12 vigueur et fenêtre de contre !" else "ESQUIVE PARFAITE ! Tu évites l'impact et récupères 12 vigueur."
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    } else if (monsterHp > 0 && heroHp > 0 && impactDistance < (if (isBoss) bossAttackRange + if (bossUltimateStrike) 1.15f else 0.35f else 2.45f)) {
                        val styleDamage = when (bossAttackStyle) {
                            "Souffle", "Marée" -> 3
                            "Plongeon", "Charge" -> 2
                            else -> 0
                        }
                        val classMitigation = when (playerClass) { "Guerrier" -> 2; "Chevalier de la mort" -> 4; "Voleur" -> 1; else -> 0 }
                        val relicMitigation = if (relicPower == "yggdrasil") 4 + relicRank else 0
                        val adaptationDamage = if (isBoss &&
                            bossRepeatedActionCount >= bossImpactProfile.adaptationThreshold &&
                            bossImpactProfile.adaptationStyle == "PUNISH") bossImpactProfile.adaptationDamage else 0
                        val ultimateDamage = if (bossUltimateStrike) 12 + bossSignatureBonusDamage else 0
                        val deityBonusDamage = if (deitySignatureTrigger && deityPowerIndex == 0) if (bossPhase >= 3) 12 else 8 else 0
                        val deityDrainDamage = if (deitySignatureTrigger && deityPowerIndex == 1) if (bossPhase >= 3) 18 else 12 else 0
                        val deityRageDamage = if (deitySignatureTrigger && deityPowerIndex == 3) 5 else 0
                        val relicGuard = 0
                        val rawIncomingDamage = (if (!isBoss) 9 else (when (bossPhase) { 1 -> 13; 2 -> 16; else -> 20 } + styleDamage + adaptationDamage + ultimateDamage + deityBonusDamage + deityDrainDamage + deityRageDamage))
                        val baseIncomingDamage = ((rawIncomingDamage * deityAttackForce).toInt() - classMitigation - relicMitigation).coerceAtLeast(1)
                        val incomingDamage = (baseIncomingDamage * towerDamageMultiplier * divineGuardMultiplier * incomingSpecializationMultiplier).toInt().coerceAtLeast(1)
                        heroHp = (heroHp - incomingDamage).coerceAtLeast(0)
                        if (deitySignatureTrigger) {
                            when (deityPowerIndex) {
                                1 -> monsterHp = (monsterHp + if (bossPhase >= 3) 18 else 12).coerceAtMost(monsterMaxHp)
                                2 -> deityWardActive = true
                                3 -> monsterHp = (monsterHp + if (bossPhase >= 3) 27 else 18).coerceAtMost(monsterMaxHp)
                            }
                        }
                        val recoilDistance = impactDistance.coerceAtLeast(0.01f)
                        val styleKnockback = if (bossAttackStyle == "Charge" || bossAttackStyle == "Plongeon") 2.0f else if (bossAttackStyle == "Souffle") 0.7f else 0f
                        heroKnockback[0] = impactDx / recoilDistance * (if (isBoss) 3.8f + styleKnockback else 3.0f)
                        heroKnockback[1] = impactDz / recoilDistance * (if (isBoss) 3.8f + styleKnockback else 3.0f)
                        heroStagger[0] = if (isBoss && bossRepeatedActionCount >= bossImpactProfile.adaptationThreshold &&
                            bossImpactProfile.adaptationStyle == "INTERRUPT") bossImpactProfile.interruptStagger
                        else if (isBoss && bossAttackStyle == "Frappe lourde") 0.58f else if (isBoss) 0.42f else 0.32f
                        if (bossUltimateStrike && bossAttackStyle == "Malédiction") {
                            comboCount = 0
                            combatLog = "$bossSignatureName brise ton enchaînement ! Reprends l'initiative."
                        }
                        if (bossUltimateStrike && bossAttackStyle == "Marée") {
                            monsterHp = (monsterHp + if (bossPhase >= 3) 10 else 6).coerceAtMost(monsterMaxHp)
                        }
                        heroDamageFlash[0] = 1f
                        facingDirection[0] = -impactDx / recoilDistance
                        facingDirection[1] = -impactDz / recoilDistance
                        cameraShake[0] = 0.15f
                        cameraShake[1] = 1f
                        combatLog = if (bossUltimateStrike && heroHp > 0) when (bossAttackStyle) {
                            "Malédiction" -> "$bossSignatureName te frappe : $incomingDamage dégâts et ton combo est brisé. La parade peut interrompre cette malédiction."
                            "Marée" -> "$bossSignatureName te frappe : $incomingDamage dégâts. Le boss absorbe une partie de ta force vitale."
                            "Charge" -> "$bossSignatureName te percute : $incomingDamage dégâts et projection brutale !"
                            "Plongeon" -> "$bossSignatureName s’abat sur toi : $incomingDamage dégâts et impact aérien !"
                            "Souffle" -> "$bossSignatureName te brûle : $incomingDamage dégâts. Sors de sa ligne avant la prochaine salve !"
                            else -> "$bossSignatureName fracasse ta garde : $incomingDamage dégâts. Prépare une parade parfaite."
                        } else if (heroHp > 0) "$monsterName te frappe ! Éloigne-toi ou esquive son attaque." else "Tu es tombé dans l'arène. Le gardien attend ton retour."
                        if (bossUltimateStrike) {
                            cameraShake[0] = 0.28f
                            cameraShake[1] = 1f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    } else if (monsterHp > 0 && heroHp > 0) {
                        combatLog = "Tu as évité la frappe de $monsterName."
                    }
                    // Les boss enchaînent leurs coups à partir de la phase II.
                    // Une parade réussie interrompt immédiatement toute la séquence.
                    val followUpCount = if (!isBoss) 0 else if (bossPhase >= 3) 2 else if (bossPhase == 2) 1 else 0
                    for (chainIndex in 1..followUpCount) {
                        if (enemyAttackParried || monsterHp <= 0 || heroHp <= 0) break
                        combatLog = if (bossPhase >= 3) {
                            "$monsterName poursuit son assaut ! Deuxième vague : esquive ou pare !"
                        } else {
                            "$monsterName enchaîne immédiatement ! Prépare une deuxième défense !"
                        }
                        delay(if (bossPhase >= 3) 340L else 430L)
                        if (enemyAttackParried || monsterHp <= 0 || heroHp <= 0) break
                        enemyAttackImpact += 1
                        val chainDx = worldPosition[0] - enemyPosition[0]
                        val chainDz = worldPosition[1] - enemyPosition[1]
                        val chainDistance = kotlin.math.sqrt(chainDx * chainDx + chainDz * chainDz)
                        if (chainDistance < bossAttackRange + 0.35f) {
                            val chainStyleDamage = when (bossAttackStyle) {
                                "Souffle", "Marée" -> 3
                                "Plongeon", "Charge" -> 2
                                else -> 0
                            }
                            val chainMitigation = when (playerClass) { "Guerrier" -> 2; "Chevalier de la mort" -> 4; "Voleur" -> 1; else -> 0 }
                            val baseChainDamage = ((when (bossPhase) { 1 -> 13; 2 -> 16; else -> 20 } + chainStyleDamage + if (bossRepeatedActionCount >= 3) 4 else 0) - chainMitigation).coerceAtLeast(1)
                            val chainDamage = (baseChainDamage * towerDamageMultiplier * incomingSpecializationMultiplier).toInt().coerceAtLeast(1)
                            heroHp = (heroHp - chainDamage).coerceAtLeast(0)
                            val chainDistanceSafe = chainDistance.coerceAtLeast(0.01f)
                            // La seconde vague conserve sa force, mais son mouvement dépend du boss.
                            val chainRecoil = when (bossAttackStyle) {
                                "Charge" -> 5.0f
                                "Plongeon" -> 4.5f
                                "Souffle" -> 2.8f
                                "Marée" -> -2.6f
                                else -> 3.8f
                            }
                            heroKnockback[0] = chainDx / chainDistanceSafe * chainRecoil
                            heroKnockback[1] = chainDz / chainDistanceSafe * chainRecoil
                            heroStagger[0] = if (bossAttackStyle == "Charge") 0.44f else 0.36f
                            if (bossAttackStyle == "Malédiction") comboCount = 0
                            heroDamageFlash[0] = 1f
                            cameraShake[0] = if (bossAttackStyle == "Charge" || bossAttackStyle == "Plongeon") 0.22f else 0.17f
                            cameraShake[1] = 1f
                            combatLog = when (bossAttackStyle) {
                                "Marée" -> "$monsterName déchaîne une vague qui t'aspire vers lui ! $chainDamage dégâts : éloigne-toi avant la prochaine vague."
                                "Charge" -> "$monsterName te percute dans son enchaînement ! $chainDamage dégâts et projection brutale."
                                "Plongeon" -> "$monsterName s'abat une seconde fois ! $chainDamage dégâts et onde de choc aérienne."
                                "Souffle" -> "$monsterName prolonge son souffle brûlant ! $chainDamage dégâts : sors de sa ligne."
                                "Malédiction" -> "$monsterName frappe avec une marque maudite ! $chainDamage dégâts et ton combo est brisé."
                                else -> "$monsterName te touche dans son enchaînement ! $chainDamage dégâts : brise son rythme avec une parade."
                            }
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else {
                            combatLog = "Tu as échappé au coup suivant de $monsterName !"
                        }
                    }
                    delay(480)
                    enemyAttackParried = false
                    enemyAttackActive = false
                } else {
                    combatLog = "$monsterName te traque dans les ruines. Garde tes distances."
                }
            }
        }
    }
    // Cycle de zones telluriques : avertissement lisible, activation, puis récupération.
    // Les quatre emplacements sont en périphérie et ne bloquent jamais les commandes tactiles.
    LaunchedEffect(day, isBoss) {
        if (isBoss) {
            val hazardSpots = listOf(
                -2.8f to -2.2f, 2.8f to -2.2f,
                -2.8f to 2.2f, 2.8f to 2.2f
            )
            while (monsterHp > 0 && heroHp > 0) {
                delay(if (bossPhase == 3) 4300L else if (bossPhase == 2) 5200L else 6500L)
                if (monsterHp <= 0 || heroHp <= 0) break
                val spot = hazardSpots[bossHazardSerial % hazardSpots.size]
                bossHazardPosition[0] = spot.first
                bossHazardPosition[1] = spot.second
                bossHazardWarning = true
                combatLog = "Le sanctuaire se fissure ! Une zone d'énergie va exploser : éloigne-toi."
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(1350L)
                if (monsterHp <= 0 || heroHp <= 0) break
                bossHazardWarning = false
                bossHazardActive = true
                val hazardDx = worldPosition[0] - bossHazardPosition[0]
                val hazardDz = worldPosition[1] - bossHazardPosition[1]
                val hazardDistance = kotlin.math.sqrt(hazardDx * hazardDx + hazardDz * hazardDz)
                if (hazardDistance < 1.55f) {
                    val baseDamage = when (bossPhase) { 1 -> 10; 2 -> 14; else -> 18 }
                    val damage = (baseDamage * towerDamageMultiplier * divineGuardMultiplier * incomingSpecializationMultiplier).toInt().coerceAtLeast(1)
                    heroHp = (heroHp - damage).coerceAtLeast(0)
                    val recoil = (hazardDistance.coerceAtLeast(0.25f))
                    heroKnockback[0] = hazardDx / recoil * 2.7f
                    heroKnockback[1] = hazardDz / recoil * 2.7f
                    heroStagger[0] = 0.3f
                    heroDamageFlash[0] = 1f
                    cameraShake[0] = 0.18f
                    cameraShake[1] = 1f
                    combatLog = "Déflagration du sanctuaire ! Tu subis $damage dégâts. Bouge avant le prochain sceau !"
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                } else {
                    bossExposed = true
                    bossExposureSerial += 1
                    combatLog = "ESQUIVE PARFAITE ! $monsterName est exposé : contre-attaque maintenant !"
                    combatEffectKind = "BossExpose"
                    combatEffectSerial += 1
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                delay(1150L)
                bossHazardActive = false
                bossHazardSerial += 1
            }
        }
        bossHazardWarning = false
        bossHazardActive = false
    }

    // Une esquive parfaite d’un sceau ouvre une fenêtre de contre-attaque limitée.
    LaunchedEffect(bossExposureSerial) {
        if (bossExposed) {
            delay(3200L)
            bossExposed = false
        }
    }

    // En combat, le chevalier garde naturellement son épée en position prête.
    // Les déplacements repassent sur les clips natifs Walk et Run.
    val joystickMagnitude = kotlin.math.sqrt(
        joystickVector.x * joystickVector.x + joystickVector.y * joystickVector.y
    )
    var heroLocomotion by remember(day) { mutableStateOf("Sword Idle") }
    var heroAnimationClip by remember(day) { mutableStateOf("") }
    var enemyLocomotion by remember(day) { mutableStateOf("Idle") }

    // Hystérésis légère : évite les bascules Walk/Run répétées lorsque le
    // joystick oscille autour d'un seuil.
    LaunchedEffect(joystickVector) {
        val nextLocomotion = when (heroLocomotion) {
            "Run" -> when {
                joystickMagnitude < 0.14f -> "Sword Idle"
                joystickMagnitude < 0.62f -> "Walk"
                else -> "Run"
            }
            "Walk" -> when {
                joystickMagnitude < 0.10f -> "Sword Idle"
                joystickMagnitude > 0.78f -> "Run"
                else -> "Walk"
            }
            else -> when {
                joystickMagnitude > 0.78f -> "Run"
                joystickMagnitude > 0.16f -> "Walk"
                else -> "Sword Idle"
            }
        }
        if (heroLocomotion != nextLocomotion) heroLocomotion = nextLocomotion
    }

    // Un seul clip de locomotion est lancé par changement d'état réel.
    // Les variations du joystick ne peuvent plus interrompre une action de combat.
    LaunchedEffect(heroLocomotion, chosenAction, heroModelNode) {
        if (chosenAction == "Exploration") {
            heroModelNode?.let { node ->
                if (heroAnimationClip != heroLocomotion) {
                    node.playingAnimations.clear()
                    node.playAnimation(heroLocomotion, loop = true)
                    heroAnimationClip = heroLocomotion
                }
            }
        }
    }

    // Les actions ont leur propre verrou temporel : une animation n'est lancée
    // qu'une fois, puis le chevalier revient à sa posture d'épée ou à sa marche.
    LaunchedEffect(chosenAction, heroModelNode) {
        val actionAtStart = chosenAction
        if (actionAtStart != "Exploration") {
            val clip = when (actionAtStart) {
                "Attaque" -> "Sword Slash"
                "Attaque lourde" -> "Sword Slash"
                "Parade" -> "Sword Block"
                "Pouvoir" -> "Sword Slash"
                "Esquive" -> "Run"
                else -> "Sword Idle"
            }
            heroModelNode?.let { node ->
                if (heroAnimationClip != clip) {
                    node.playingAnimations.clear()
                    node.playAnimation(clip, loop = actionAtStart == "Esquive")
                    heroAnimationClip = clip
                }
            }
            delay(
                when (actionAtStart) {
                    "Attaque" -> 1120
                    "Attaque lourde" -> 1380
                    "Parade" -> 980
                    "Pouvoir" -> 1280
                    "Esquive" -> 520
                    else -> 700
                }
            )
            if (chosenAction == actionAtStart) chosenAction = "Exploration"
        }
    }
    // L’état de clip est dérivé avant l’effet : une variation du joystick
    // ou de la poursuite ne redémarre jamais une attaque déjà en cours.
    val enemyAnimationState = when {
        monsterHp <= 0 -> "Die"
        enemyAttackActive && enemyAttackImpact > 0 -> "Attack"
        enemyAttackActive -> "Roar"
        else -> enemyLocomotion
    }
    LaunchedEffect(enemyAnimationState, enemyModelNode) {
        enemyModelNode?.let { node ->
            node.playingAnimations.clear()
            node.playAnimation(
                enemyAnimationState,
                loop = enemyAnimationState == "Idle" ||
                    enemyAnimationState == "Walk" ||
                    enemyAnimationState == "Run"
            )
        }
    }

    fun strike(action: String) {
        if (monsterHp <= 0 || heroHp <= 0 || chosenAction != "Exploration") return
        val mythicAbilityIndex = when (action) {
            "Pouvoir mythique 0" -> 0
            "Pouvoir mythique 1" -> 1
            "Pouvoir mythique 2" -> 2
            else -> -1
        }
        val selectedMythicAbility = deityAbilities.getOrNull(mythicAbilityIndex)
        if (mythicAbilityIndex >= 0) {
            if (selectedMythicAbility == null) {
                combatLog = "Cette divinité ne possède pas de capacité chargée."
                return
            }
            if (System.currentTimeMillis() < mythicAbilityCooldowns[mythicAbilityIndex]) {
                combatLog = "Pouvoir mythique en recharge."
                return
            }
        }
        val mythicMarkMultiplier = if (enemyMarkedTimer[0] > 0f) 1.22f else 1f
        fun applyBossImpact(dx: Float, dz: Float, distance: Float, baseForce: Float, baseStagger: Float, kind: String, breach: Boolean = false) {
            val profile = if (isBoss) bossImpactProfile else null
            val directionX = dx / distance
            val directionZ = dz / distance
            val force = baseForce * (profile?.knockbackFor(kind) ?: 1f) *
                (if (breach) (profile?.breachImpulse ?: 1.42f) else 1f)
            val lateral = (profile?.lateralBias ?: 0f) * baseForce * 0.16f
            enemyKnockback[0] = directionX * force - directionZ * lateral
            enemyKnockback[1] = directionZ * force + directionX * lateral
            val staggerScale = (profile?.staggerFor(kind) ?: 1f) *
                (if (breach) (profile?.breachStagger ?: 1.42f) else 1f)
            enemyStagger[0] = maxOf(enemyStagger[0], baseStagger * staggerScale)
            enemyRecoveryTimer[0] = maxOf(
                enemyRecoveryTimer[0],
                baseStagger * staggerScale + 0.72f * (profile?.recovery ?: 1f).coerceIn(0.65f, 1.45f)
            )
            if (profile != null) {
                val turnScale = if (kind == "HEAVY" || kind == "DIVINE") 1.35f else 1f
                enemyReactionYaw[0] = (enemyReactionYaw[0] + profile.turnImpulse * turnScale)
                    .coerceIn(-0.78f, 0.78f)
            }
        }
        val staminaCost = if (selectedMythicAbility != null) selectedMythicAbility.energyCost else when (action) {
            "Attaque" -> 8
            "Attaque lourde" -> 26
            "Parade" -> 14
            "Esquive" -> 22
            "Pouvoir" -> 30
            "Ultime divin" -> 45
            else -> 0
        }
        if (heroStamina < staminaCost) {
            combatLog = "Vigueur insuffisante : attends sa récupération avant cette action."
            return
        }
        heroStamina = (heroStamina - staminaCost).coerceAtLeast(0)
        if (isBoss) {
            if (bossLastPlayerAction == action) {
                bossRepeatedActionCount = (bossRepeatedActionCount + 1).coerceAtMost(5)
            } else {
                bossLastPlayerAction = action
                bossRepeatedActionCount = 1
            }
            bossPatternMemoryTimer[0] = 7.5f
            bossAdaptiveGuardMultiplier = if (
                bossRepeatedActionCount >= bossImpactProfile.adaptationThreshold &&
                bossImpactProfile.adaptationStyle == "GUARD"
            ) bossImpactProfile.adaptiveGuardMultiplier else 1f
        }
        when {
            mythicAbilityIndex >= 0 && selectedMythicAbility != null -> {
                val ability = selectedMythicAbility
                val dx = enemyPosition[0] - worldPosition[0]
                val dz = enemyPosition[1] - worldPosition[1]
                val distance = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
                val abilityRange = if (playerClass == "Mage" || ability.role == "CONTRÔLE") 5.2f else 3.8f
                if (distance > abilityRange) {
                    combatLog = "${ability.name} : rapproche-toi de la cible (portée ${abilityRange} m)."
                    heroStamina = (heroStamina + ability.energyCost).coerceAtMost(heroMaxStamina)
                } else {
                    val phaseMultiplier = when (ability.phase) { 1 -> 1.0f; 2 -> 1.25f; else -> 1.6f }
                    val signature = MythicAbilityDynamics.resolve(monsterName, ability)
                    val roleDamageMultiplier = when (ability.role) {
                        "ASSAUT" -> 1.0f
                        "CONTRÔLE" -> 0.72f
                        "DÉFENSE" -> 0.35f
                        "MOBILITÉ" -> 0.82f
                        "SOUTIEN" -> 0.25f
                        else -> 0.7f
                    }
                    val abilityDamage = (22f * phaseMultiplier * roleDamageMultiplier * signature.damageMultiplier *
                        collectionDamageMultiplier * divineDamageMultiplier * physicalDamageMultiplier *
                        bossWeaknessMultiplier * bossAdaptiveGuardMultiplier * if (isBoss && bossExposed) 1.5f else 1f).toInt().coerceAtLeast(1)
                    when (ability.role) {
                        "ASSAUT" -> enemyMarkedTimer[0] = maxOf(enemyMarkedTimer[0], 2.8f + ability.phase * 0.45f)
                        "DÉFENSE" -> {
                            heroHp = (heroHp + 8 + ability.phase * 4 + signature.healingBonus).coerceAtMost(heroMaxHp)
                            deityWardActive = true
                        }
                        "SOUTIEN" -> {
                            heroHp = (heroHp + 10 + ability.phase * 5 + signature.healingBonus).coerceAtMost(heroMaxHp)
                            heroStamina = (heroStamina + 8).coerceAtMost(heroMaxStamina)
                        }
                        "MOBILITÉ" -> {
                            worldPosition[0] = (worldPosition[0] + facingDirection[0] * signature.mobilityDistance).coerceIn(-4.8f, 4.8f)
                            worldPosition[1] = (worldPosition[1] + facingDirection[1] * signature.mobilityDistance).coerceIn(-4.2f, 4.2f)
                            enemyStagger[0] = 0.24f + ability.phase * 0.08f
                        }
                        "CONTRÔLE" -> {
                            enemyMarkedTimer[0] = maxOf(enemyMarkedTimer[0], 1.6f + ability.phase * 0.25f)
                            enemyStagger[0] = signature.controlDuration + ability.phase * 0.12f
                            bossExposed = isBoss
                            if (isBoss) bossExposureSerial += 1
                        }
                    }
                    if (ability.role == "ASSAUT" || ability.role == "CONTRÔLE" || ability.role == "MOBILITÉ") {
                        monsterHp = (monsterHp - abilityDamage).coerceAtLeast(0)
                        enemyKnockback[0] = dx / distance * signature.knockback
                        enemyKnockback[1] = dz / distance * signature.knockback
                    } else if (ability.role == "DÉFENSE" || ability.role == "SOUTIEN") {
                        monsterHp = (monsterHp - abilityDamage).coerceAtLeast(0)
                    }
                    enemyStagger[0] = maxOf(enemyStagger[0], 0.22f + ability.phase * 0.12f)
                    cameraShake[0] = 0.14f + ability.phase * 0.06f
                    cameraShake[1] = 1f
                    mythicAbilityCooldowns[mythicAbilityIndex] = System.currentTimeMillis() + ability.cooldownSeconds * 1000L
                    combatBonus += 5 + ability.phase * 2
                    comboCount = (comboCount + 1).coerceAtMost(5)
                    updateBossPhase()
                    combatLog = "${monsterName.uppercase()} • ${ability.name} : ${ability.effect.take(145)}"
                    activeMythicEffectColor = signature.color
                    activeMythicEffectStyle = signature.visualStyle
                    activeMythicEffectName = ability.name
                    combatEffectKind = "ClassPower"
                    combatEffectSerial += 1
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
            action == "Attaque" -> {
                val dx = enemyPosition[0] - worldPosition[0]
                val dz = enemyPosition[1] - worldPosition[1]
                val distance = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
                if (distance > 2.35f) {
                    combatLog = "Ta lame fend l'air : rapproche-toi du gardien."
                } else {
                    val strikeDuringBreach = enemyMarkedTimer[0] > 0f
                    val breachImpactMultiplier = if (strikeDuringBreach) 1.42f else 1f
                    applyBossImpact(dx, dz, distance, 3.2f, if (strikeDuringBreach) {
                        if (isBoss) 0.46f else 0.62f
                    } else 0.24f, "LIGHT", strikeDuringBreach)
                    cameraShake[0] = 0.12f
                    cameraShake[1] = 1f
                    val baseDamage = if (playerXp >= 3000) 28 else 21
                    val classDamage = when (playerClass) { "Guerrier" -> 1.35f; "Mage" -> 0.9f; "Voleur" -> 1.12f; else -> 1.0f }
                    comboCount = (comboCount + 1).coerceAtMost(5)
                    comboResetSerial += 1
                    val comboFinisher = comboCount >= 5
                    val critical = playerClass == "Voleur" &&
                        ((day + combatBonus) % 3 == 0 || (comboCount >= 3 && (day + combatBonus + comboCount) % 4 == 0))
                    val comboMultiplier = 1f + (comboCount - 1) * 0.07f
                    val classComboMultiplier = when (playerClass) {
                        "Guerrier" -> 1f + (comboCount - 1) * 0.035f
                        "Mage" -> 1f + (comboCount - 2).coerceAtLeast(0) * 0.045f
                        "Chevalier de la mort" -> 1f + (comboCount - 1) * 0.025f
                        "Voleur" -> 1f + (comboCount - 2).coerceAtLeast(0) * 0.03f
                        else -> 1f
                    }
                    val exposureMultiplier = if (isBoss && bossExposed) 1.5f else 1f
                    val relicDamageMultiplier = when (relicPower) {
                        "jaguar" -> 1f + (comboCount - 1) * (0.05f + relicRank * 0.01f)
                        "olympus" -> if (isBoss) 1f + (0.08f + relicRank * 0.02f) else 1f
                        else -> 1f
                    }
                    val deityWardMultiplier = if (deityWardActive) if (deityAscended) 0.60f else 0.72f else 1f
                    val finisherMultiplier = if (comboFinisher) 1.65f else 1f
                    val dealtDamage = (baseDamage * classDamage * comboMultiplier * classComboMultiplier * exposureMultiplier * mythicMarkMultiplier * relicDamageMultiplier * collectionDamageMultiplier * divineDamageMultiplier * physicalDamageMultiplier * deityWardMultiplier * (if (isBoss) bossFormDamageMultiplier else 1f) * bossWeaknessMultiplier * bossAdaptiveGuardMultiplier * finisherMultiplier * if (critical) 1.8f else 1f).toInt()
                    if (deityWardActive) {
                        deityWardActive = false
                        combatLog = "$monsterName dissipe une partie de ton impact avec son Égide astrale."
                    }
                    monsterHp = (monsterHp - dealtDamage).coerceAtLeast(0)
                    if (playerClass == "Chevalier de la mort") heroHp = (heroHp + 5).coerceAtMost(heroMaxHp)
                    val specializationHealing = specializationBonus.hitHealRatio + relicSynergyBonus.hitHealRatio
                    if (specializationHealing > 0f) heroHp = (heroHp + (dealtDamage * specializationHealing).toInt()).coerceAtMost(heroMaxHp)
                    if (relicPower == "bakunawa") heroHp = (heroHp + (dealtDamage * (0.10f + relicRank * 0.02f)).toInt()).coerceAtMost(heroMaxHp)
                    combatBonus += 4
                    combatLog = when {
                        comboFinisher -> "FINISSEUR ! Ta cinquième frappe brise la garde : $dealtDamage dégâts et +10 vigueur."
                        critical -> "COUP CRITIQUE ! La lame du voleur frappe un point vital. COMBO x$comboCount !"
                        comboCount >= 2 -> "COMBO x$comboCount ! +${(comboCount - 1) * 7}% de dégâts. L'enchaînement continue !"
                        playerClass == "Guerrier" -> "Frappe brutale ! Le gardien est écrasé par ta puissance."
                        playerClass == "Mage" -> "Éclat arcanique ! Une décharge magique atteint le gardien."
                        playerClass == "Chevalier de la mort" -> "Frappe nécrotique : tu absorbes une partie de la force vitale."
                        else -> "Impact ! Le gardien encaisse le coup."
                    } + (if (strikeDuringBreach) " FAILLE EXPLOITÉE : impact renforcé, garde brisée !" else "") + bossWeaknessHint
                    if (comboFinisher) {
                        heroStamina = (heroStamina + 10).coerceAtMost(heroMaxStamina)
                        enemyStagger[0] = if (isBoss) 0.58f else 0.46f
                        cameraShake[0] = 0.20f
                        cameraShake[1] = 1f
                        if (isBoss) {
                            bossExposed = true
                            bossExposureSerial += 1
                            combatEffectKind = "BossExpose"
                            combatEffectSerial += 1
                        }
                        comboCount = 0
                    }
                    updateBossPhase()
                }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            action == "Attaque lourde" -> {
                val dx = enemyPosition[0] - worldPosition[0]
                val dz = enemyPosition[1] - worldPosition[1]
                val distance = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
                if (distance > 2.65f) {
                    combatLog = "La frappe lourde manque sa cible : approche-toi avant de t'engager."
                } else {
                    val heavyClassMultiplier = when (playerClass) {
                        "Guerrier" -> 1.65f
                        "Mage" -> 0.92f
                        "Voleur" -> 1.18f
                        "Chevalier de la mort" -> 1.28f
                        else -> 1f
                    }
                    val comboMultiplier = 1f + (comboCount.coerceAtMost(4) * 0.045f)
                    val exposureMultiplier = if (isBoss && bossExposed) 1.5f else 1f
                    val heavyDamage = (42 * heavyClassMultiplier * comboMultiplier * exposureMultiplier * mythicMarkMultiplier * collectionDamageMultiplier * divineDamageMultiplier * physicalDamageMultiplier * bossWeaknessMultiplier * bossAdaptiveGuardMultiplier).toInt().coerceAtLeast(1)
                    monsterHp = (monsterHp - heavyDamage).coerceAtLeast(0)
                    applyBossImpact(dx, dz, distance, 4.8f, if (isBoss) 0.62f else 0.48f, "HEAVY", enemyMarkedTimer[0] > 0f)
                    cameraShake[0] = 0.22f
                    cameraShake[1] = 1f
                    comboCount = 0
                    combatBonus += 7
                    if (isBoss) {
                        bossExposed = true
                        bossExposureSerial += 1
                    }
                    combatLog = "FRAPPE LOURDE ! $heavyDamage dégâts, garde ébranlée et enchaînement converti en impact."
                    updateBossPhase()
                }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            action == "Parade" -> {
                val dx = enemyPosition[0] - worldPosition[0]
                val dz = enemyPosition[1] - worldPosition[1]
                val distance = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
                if (enemyAttackActive && distance < 2.8f) {
                    enemyAttackParried = true
                    applyBossImpact(dx, dz, distance, 2.8f, 0.38f, "COUNTER", enemyMarkedTimer[0] > 0f)
                    cameraShake[0] = 0.18f
                    cameraShake[1] = 1f
                    val classParryMultiplier = when (playerClass) {
                        "Mage" -> 1.35f
                        "Guerrier" -> 1.25f
                        "Chevalier de la mort" -> 1.15f
                        "Voleur" -> 1.20f
                        else -> 1f
                    }
                    val classParryHeal = if (playerClass == "Chevalier de la mort" && isBoss) 8 else 0
                    val guardHeal = (if (playerXp >= 500) 12 else 8) + (if (relicPower == "menhir") 6 + relicRank * 2 else 0) + specializationBonus.parryHealBonus + classParryHeal
                    val counterDamage = (((if (playerXp >= 1500) 18 else 12) * classParryMultiplier * mythicMarkMultiplier * divineDamageMultiplier * physicalDamageMultiplier).toInt() + specializationBonus.counterDamageBonus).coerceAtLeast(1)
                    heroHp = (heroHp + guardHeal).coerceAtMost(heroMaxHp)
                    monsterHp = (monsterHp - counterDamage).coerceAtLeast(0)
                    combatBonus += 6
                    if (isBoss) {
                        bossExposed = true
                        bossExposureSerial += 1
                        combatEffectKind = "BossExpose"
                        combatEffectSerial += 1
                        if (playerClass == "Guerrier") {
                            enemyKnockback[0] = dx / distance * 4.2f
                            enemyKnockback[1] = dz / distance * 4.2f
                            enemyStagger[0] = 0.72f
                        } else if (playerClass == "Voleur") {
                            enemyStagger[0] = 0.52f
                        }
                    }
                    bossRepeatedActionCount = 0
                    updateBossPhase()
                    combatLog = if (isBoss) when (playerClass) {
                        "Mage" -> "CONTRE ARCANIQUE ! Ta parade fracture la garde du boss : $counterDamage dégâts et ouverture."
                        "Guerrier" -> "RIPOSTE TITANESQUE ! Tu repousses et déséquilibres le boss : $counterDamage dégâts."
                        "Chevalier de la mort" -> "PARADE NÉCROTIQUE ! Tu absorbes l'énergie du boss, récupères $guardHeal PV et infliges $counterDamage dégâts."
                        "Voleur" -> "CONTRE DE L'OMBRE ! Tu exploites l'ouverture avec $counterDamage dégâts précis."
                        else -> "PARADE PARFAITE ! Le boss est vulnérable : profite de l'ouverture !"
                    } else "PARADE PARFAITE ! Contre immédiat : le gardien est repoussé."
                } else {
                    combatLog = "Garde levée trop tôt : attends le signal d'attaque pour parer."
                }
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            action == "Ultime divin" -> {
                if (!divineUltimateUnlocked) {
                    combatLog = "Réunis au moins 3 sceaux divins pour éveiller ton ultime."
                    return
                }
                if (divineUltimateUsed) {
                    combatLog = "L’ultime divin a déjà été libéré dans ce combat."
                    return
                }
                val dx = enemyPosition[0] - worldPosition[0]
                val dz = enemyPosition[1] - worldPosition[1]
                val distance = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
                if (distance > 4.8f) {
                    combatLog = "La puissance des sceaux ne peut atteindre le gardien : rapproche-toi."
                } else {
                    val tierMultiplier = when { divineSealCount >= 12 -> 1.65f; divineSealCount >= 9 -> 1.35f; else -> 1f }
                    val classMultiplier = when (playerClass) { "Mage" -> 1.35f; "Guerrier" -> 1.20f; "Voleur" -> 1.15f; else -> 1.25f }
                    val targetHealthRatio = monsterHp.toFloat() / monsterMaxHp.coerceAtLeast(1)
                    val classAwakeningMultiplier = when (playerClass) {
                        "Mage" -> 1.18f
                        "Guerrier" -> 1.08f
                        "Chevalier de la mort" -> 1.05f
                        "Voleur" -> if (targetHealthRatio <= 0.35f) 1.65f else 1.08f
                        else -> 1f
                    }
                    val baseDamage = 35 + divineSealCount * 7
                    val ultimateDamage = (baseDamage * tierMultiplier * classMultiplier * classAwakeningMultiplier * mythicMarkMultiplier * collectionDamageMultiplier * divineDamageMultiplier * physicalDamageMultiplier * bossWeaknessMultiplier).toInt().coerceAtLeast(1)
                    monsterHp = (monsterHp - ultimateDamage).coerceAtLeast(0)
                    if (divineSealCount >= 6) {
                        val healingRatio = if (divineSealCount >= 12) 0.35f else 0.20f
                        heroHp = (heroHp + (ultimateDamage * healingRatio).toInt()).coerceAtMost(heroMaxHp)
                    }
                    if (playerClass == "Chevalier de la mort") {
                        val necroticRebirth = (ultimateDamage * if (divineSealCount >= 9) 0.30f else 0.20f).toInt()
                        heroHp = (heroHp + necroticRebirth).coerceAtMost(heroMaxHp)
                    }
                    val ultimateForce = if (playerClass == "Guerrier") 10.0f else if (divineSealCount >= 9) 8.0f else 6.0f
                    val ultimateStagger = if (playerClass == "Guerrier") 1.65f else if (divineSealCount >= 12) 1.35f else 0.85f
                    applyBossImpact(dx, dz, distance, ultimateForce, ultimateStagger, "DIVINE", enemyMarkedTimer[0] > 0f)
                    cameraShake[0] = if (playerClass == "Guerrier") 0.58f else if (divineSealCount >= 12) 0.48f else 0.34f
                    cameraShake[1] = 1f
                    divineUltimateUsed = true
                    combatBonus += if (divineSealCount >= 12) 30 else if (divineSealCount >= 9) 22 else 15
                    updateBossPhase()
                    val divineTierName = when {
                        divineSealCount >= 12 -> "CATACLYSME DU PANTHÉON"
                        divineSealCount >= 9 -> "JUGEMENT DES NEUF"
                        divineSealCount >= 6 -> "COLÈRE DES SIX"
                        else -> "ÉCLAT DIVIN"
                    }
                    combatLog = when (playerClass) {
                        "Mage" -> "$divineTierName — NOVA CÉLESTE ! Une déflagration arcanique amplifiée frappe pour $ultimateDamage dégâts."
                        "Guerrier" -> "$divineTierName — RUPTURE TITANESQUE ! Le gardien est violemment projeté et étourdi."
                        "Chevalier de la mort" -> "$divineTierName — RENAISSANCE NÉCROTIQUE ! Tu absorbes l'essence vitale de ta cible."
                        "Voleur" -> if (targetHealthRatio <= 0.35f) "$divineTierName — EXÉCUTION DE L'OMBRE ! La cible affaiblie subit une sentence létale." else "$divineTierName — DANSE DU NÉANT ! Une frappe spectrale ouvre la garde."
                        else -> "$divineTierName ! Les sceaux libèrent $ultimateDamage dégâts sacrés."
                    } + bossWeaknessHint
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
            action == "Pouvoir" -> {
                if (playerXp < 500) {
                    combatLog = "Le pouvoir éveillé nécessite 500 XP."
                    return
                }
                val dx = enemyPosition[0] - worldPosition[0]
                val dz = enemyPosition[1] - worldPosition[1]
                val distance = kotlin.math.sqrt(dx * dx + dz * dz).coerceAtLeast(0.01f)
                val ultimateUnlocked = playerXp >= 6000
                val mobilityRangeBonus = if (selectedSpecializationAttribute == "MOBILITÉ") physicalTier * 0.25f else 0f
                val powerRange = (if (playerClass == "Mage") {
                    if (ultimateUnlocked) 6.2f else 5.2f
                } else 3.2f) + mobilityRangeBonus
                if (distance > powerRange) {
                    combatLog = if (playerClass == "Mage") "Ta magie ne trouve pas sa cible à cette distance." else "Le pouvoir se dissipe : rapproche-toi de ta cible."
                } else {
                val avatarAwakened = ultimateUnlocked
                val powerForce = if (avatarAwakened) 6.5f else 5.0f
                val knockbackForce = if (avatarAwakened && playerClass == "Guerrier") 8.5f else powerForce
                applyBossImpact(dx, dz, distance, knockbackForce,
                    if (avatarAwakened && playerClass == "Guerrier") 1.05f else 0.48f,
                    "DIVINE", enemyMarkedTimer[0] > 0f)
                cameraShake[0] = if (avatarAwakened) 0.32f else 0.24f
                cameraShake[1] = 1f
                val basePowerDamage = when { avatarAwakened -> 65; playerXp >= 3000 -> 52; else -> 32 }
                val classPowerMultiplier = when (playerClass) { "Mage" -> 1.55f; "Guerrier" -> 1.15f; "Voleur" -> 1.05f; else -> 1.0f }
                val ultimateMultiplier = if (!avatarAwakened) 1.0f else when (playerClass) {
                    "Mage" -> 1.25f
                    "Guerrier" -> 1.30f
                    "Chevalier de la mort" -> 1.0f
                    "Voleur" -> if (monsterHp <= 40) 1.75f else 1.12f
                    else -> 1.0f
                }
                val exposureMultiplier = if (isBoss && bossExposed) 1.5f else 1f
                val relicPowerMultiplier = if (relicPower == "babylon") 1f + 0.15f + relicRank * 0.03f else 1f
                val classComboPowerMultiplier = when (playerClass) {
                    "Mage" -> 1f + (comboCount - 1).coerceAtLeast(0) * 0.06f
                    "Guerrier" -> if (comboCount >= 3) 1.12f else 1f
                    "Chevalier de la mort" -> 1f + (comboCount - 1).coerceAtLeast(0) * 0.045f
                    "Voleur" -> if (comboCount >= 3) 1.15f else 1f
                    else -> 1f
                }
                val rogueExecuteMultiplier = if (playerClass == "Voleur" && monsterHp <= (monsterMaxHp * 0.35f).toInt()) 1.35f else 1f
                // La compétence équipée ajoute un effet mesurable au pouvoir actif de sa classe.
                val equippedSkillMultiplier = when (selectedSkillName) {
                    "Étincelle arcanique", "Frappe brutale", "Lame nécrotique", "Lame furtive" -> 1.05f
                    "Projectile astral", "Entaille fantôme" -> 1.12f
                    "Nova stellaire", "Moisson funeste", "Sang maudit" -> 1.18f
                    "Archimage primordial", "Avatar de guerre", "Roi des damnés", "Spectre légendaire" -> 1.25f
                    "Brise-armure", "Marée des âmes", "Garde du rempart" -> 1.15f
                    "Exécution" -> if (monsterHp <= (monsterMaxHp * 0.35f).toInt()) 1.22f else 1f
                    else -> 1f
                }
                val specializationPowerMultiplier = if (selectedSpecializationAttribute == "FORCE") 1f + physicalTier * 0.06f else 1f
                // Synergies propres à chaque compétence : la voie choisie renforce son rôle sans remplacer son effet de classe.
                val skillPathSynergyMultiplier = when {
                    selectedSpecializationAttribute == "FORCE" && selectedSkillName in setOf("Projectile astral", "Brise-armure", "Moisson funeste", "Exécution") -> 1f + physicalTier * 0.035f
                    selectedSpecializationAttribute == "ENDURANCE" && selectedSkillName in setOf("Voile prismatique", "Garde du rempart", "Sang maudit", "Marée des âmes") -> 1f + physicalTier * 0.025f
                    selectedSpecializationAttribute == "MOBILITÉ" && selectedSkillName in setOf("Nova stellaire", "Colère du titan", "Pas de l'ombre", "Spectre légendaire") -> 1f + physicalTier * 0.03f
                    else -> 1f
                }
                val powerDamage = (basePowerDamage * classPowerMultiplier * ultimateMultiplier * classComboPowerMultiplier * exposureMultiplier * mythicMarkMultiplier * relicPowerMultiplier * collectionDamageMultiplier * divineDamageMultiplier * physicalDamageMultiplier * bossWeaknessMultiplier * bossAdaptiveGuardMultiplier * rogueExecuteMultiplier * specializationPowerMultiplier * equippedSkillMultiplier * skillPathSynergyMultiplier).toInt()
                if (selectedSkillName.isNotBlank()) {
                    val skillBonusPercent = ((equippedSkillMultiplier * skillPathSynergyMultiplier - 1f) * 100f).toInt().coerceAtLeast(0)
                    lastSkillActivation = if (skillBonusPercent > 0) "$selectedSkillName déclenchée • +$skillBonusPercent % de puissance" else "$selectedSkillName déclenchée • effet de classe appliqué"
                }
                monsterHp = (monsterHp - powerDamage).coerceAtLeast(0)
                // Chaque voie transforme aussi le pouvoir actif : dégâts, survie ou contrôle.
                when (selectedSpecializationAttribute) {
                    "ENDURANCE" -> {
                        val specializationHeal = (heroMaxHp * (0.025f * physicalTier)).toInt()
                        heroHp = (heroHp + specializationHeal).coerceAtMost(heroMaxHp)
                    }
                    "MOBILITÉ" -> enemyStagger[0] = maxOf(enemyStagger[0], 0.18f * physicalTier)
                }
                when (playerClass) {
                    "Mage" -> enemyMarkedTimer[0] = maxOf(enemyMarkedTimer[0], if (avatarAwakened) 5.5f else 4.2f)
                    "Guerrier" -> enemyStagger[0] = maxOf(enemyStagger[0], if (avatarAwakened) 1.25f else 0.82f)
                    "Voleur" -> if (rogueExecuteMultiplier > 1f) cameraShake[0] = 0.34f
                }
                val hpBeforeSkillEffect = heroHp
                when (selectedSkillName) {
                    "Voile prismatique" -> enemyMarkedTimer[0] = maxOf(enemyMarkedTimer[0], 6.2f)
                    "Colère du titan" -> enemyStagger[0] = maxOf(enemyStagger[0], 1.65f)
                    "Pas de l'ombre" -> enemyStagger[0] = maxOf(enemyStagger[0], 0.55f)
                    "Garde du rempart" -> heroHp = (heroHp + (heroMaxHp * 0.06f).toInt()).coerceAtMost(heroMaxHp)
                    "Sang maudit" -> heroHp = (heroHp + (powerDamage * 0.10f).toInt()).coerceAtMost(heroMaxHp)
                    "Marée des âmes" -> heroHp = (heroHp + (powerDamage * 0.12f).toInt()).coerceAtMost(heroMaxHp)
                    else -> Unit
                }
                val skillHealing = (heroHp - hpBeforeSkillEffect).coerceAtLeast(0)
                lastSkillActivation = when (selectedSkillName) {
                    "Voile prismatique" -> "VOILE PRISMATIQUE • cible marquée pendant 6,2 s"
                    "Colère du titan" -> "COLÈRE DU TITAN • cible étourdie jusqu'à 1,65 s"
                    "Pas de l'ombre" -> "PAS DE L'OMBRE • interruption de la cible"
                    "Garde du rempart" -> "GARDE DU REMPART • +$skillHealing PV récupérés"
                    "Sang maudit" -> "SANG MAUDIT • +$skillHealing PV drainés"
                    "Marée des âmes" -> "MARÉE DES ÂMES • +$skillHealing PV absorbés"
                    else -> {
                        val skillBonusPercent = ((equippedSkillMultiplier * skillPathSynergyMultiplier - 1f) * 100f).toInt().coerceAtLeast(0)
                        if (skillBonusPercent > 0) "$selectedSkillName • +$skillBonusPercent % de puissance appliquée"
                        else "$selectedSkillName • effet de classe appliqué"
                    }
                }
                if (selectedSkillName.isNotBlank()) {
                    skillActivationHistory = (listOf(lastSkillActivation) + skillActivationHistory).take(3)
                }
                if (playerClass == "Chevalier de la mort") {
                    val lowHealthDrain = if (heroHp <= (heroMaxHp * 0.35f).toInt()) 0.12f else 0f
                    val drainRatio = (if (avatarAwakened) 0.45f else 0.28f) + (if (comboCount >= 3) 0.04f else 0f) + lowHealthDrain
                    heroHp = (heroHp + (powerDamage * drainRatio).toInt()).coerceAtMost(heroMaxHp)
                }
                if (relicPower == "lotus") heroHp = (heroHp + (powerDamage * (0.22f + relicRank * 0.03f)).toInt()).coerceAtMost(heroMaxHp)
                combatBonus += if (avatarAwakened) 12 else 8
                updateBossPhase()
                combatLog = when {
                    avatarAwakened && playerClass == "Mage" -> "NOVA STELLAIRE : une explosion arcanique déferle jusqu'à 6,2 mètres !"
                    avatarAwakened && playerClass == "Guerrier" -> "AVATAR DE GUERRE : frappe titanesque, projection renforcée et gardien étourdi !"
                    avatarAwakened && playerClass == "Chevalier de la mort" -> "ROI DES DAMNÉS : le drain mortel absorbe 45 % des dégâts infligés !"
                    avatarAwakened && playerClass == "Voleur" && monsterHp <= 0 -> "EXÉCUTION FANTÔME : ta lame achève le gardien dans une frappe dévastatrice !"
                    avatarAwakened && playerClass == "Voleur" && monsterHp <= 40 -> "EXÉCUTION : la cible affaiblie subit une frappe létale amplifiée !"
                    avatarAwakened && playerClass == "Voleur" -> "SPECTRE LÉGENDAIRE : une rafale de lames traverse la cible !"
                    playerClass == "Mage" -> "MÉTÉORE ARCANIQUE : une déflagration magique frappe à distance !"
                    playerClass == "Guerrier" -> "FRAPPE TITANESQUE : une onde de choc pulvérise les défenses !"
                    playerClass == "Chevalier de la mort" -> "DRAIN MORTEL : l'énergie vitale du gardien te régénère."
                    playerClass == "Voleur" -> "LAME FANTÔME : une attaque fulgurante traverse la cible."
                    else -> "Une onde runique déchire la brume."
                } + when (selectedSpecializationAttribute) {
                    "FORCE" -> if (physicalTier > 0) " • VOIE DE FORCE : +${physicalTier * 6}% de puissance." else ""
                    "ENDURANCE" -> if (physicalTier > 0) " • VOIE D'ENDURANCE : récupération de ${(heroMaxHp * 0.025f * physicalTier).toInt()} PV." else ""
                    else -> if (physicalTier > 0) " • VOIE DE MOBILITÉ : portée accrue et cible ralentie." else ""
                } + bossWeaknessHint + if (comboCount >= 3) when (playerClass) {
                    "Mage" -> " • SURCHARGE ARCANIQUE : +${(comboCount - 1) * 6}% de puissance."
                    "Guerrier" -> " • BRISER LIGNE : impact renforcé."
                    "Chevalier de la mort" -> " • FAIM NÉCROTIQUE : drain vital amplifié."
                    "Voleur" -> " • DANSE DES LAMES : exécution accélérée."
                    else -> ""
                } else ""
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
            }
            action == "Esquive" -> {
                if (enemyAttackActive) perfectDodgeSerial += 1
                val dodgeDistance = (if (playerClass == "Voleur") 1.8f else if (playerXp >= 1500) 1.3f else 0.9f) + physicalDodgeBonus + if (relicPower == "dragon") 0.35f + relicRank * 0.10f else 0f
                worldPosition[0] = (worldPosition[0] + facingDirection[0] * dodgeDistance).coerceIn(-4.8f, 4.8f)
                worldPosition[1] = (worldPosition[1] + facingDirection[1] * dodgeDistance).coerceIn(-4.2f, 4.2f)
                movementVelocity[0] = facingDirection[0] * if (playerXp >= 1500) 2.5f else 1.8f
                movementVelocity[1] = facingDirection[1] * if (playerXp >= 1500) 2.5f else 1.8f
                if (playerClass != "Mage") heroHp = (heroHp + if (playerXp >= 1500) 5 else 3).coerceAtMost(heroMaxHp)
                if (relicPower == "mask") heroHp = (heroHp + 6 + relicRank * 2).coerceAtMost(heroMaxHp)
                combatBonus += 3
                combatLog = "Tu esquives et te replaces sur le flanc."
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
        chosenAction = action
        combatEffectKind = when {
            action == "Attaque" || action == "Attaque lourde" -> "ClassAttack"
            action == "Pouvoir" || action == "Ultime divin" -> "ClassPower"
            else -> action
        }
        combatEffectSerial += 1
        if (monsterHp <= 0) combatLog = "$monsterName s'effondre. Le butin est à toi."
    }

    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF08090D))) {
            val engine = rememberEngine()
            val context = LocalContext.current
            val materialLoader = rememberMaterialLoader(engine)
            val arenaBasaltAlbedo = remember(engine, context) {
                loadArenaTexture(engine, context, "textures/arena_basalt_albedo.png", srgb = true)
            }
            val arenaBasaltNormal = remember(engine, context) {
                loadArenaTexture(engine, context, "textures/arena_basalt_normal.png", srgb = false)
            }
            val arenaBasaltRoughness = remember(engine, context) {
                loadArenaTexture(engine, context, "textures/arena_basalt_roughness.png", srgb = false)
            }
            val blackIronAlbedo = remember(engine, context) {
                loadArenaTexture(engine, context, "textures/arena_black_iron_albedo.png", srgb = true)
            }
            val blackIronNormal = remember(engine, context) {
                loadArenaTexture(engine, context, "textures/arena_black_iron_normal.png", srgb = false)
            }
            val blackIronRoughness = remember(engine, context) {
                loadArenaTexture(engine, context, "textures/arena_black_iron_roughness.png", srgb = false)
            }
            DisposableEffect(engine, arenaBasaltAlbedo, arenaBasaltNormal, arenaBasaltRoughness, blackIronAlbedo, blackIronNormal, blackIronRoughness) {
                onDispose {
                    listOfNotNull(arenaBasaltAlbedo, arenaBasaltNormal, arenaBasaltRoughness, blackIronAlbedo, blackIronNormal, blackIronRoughness).forEach { texture ->
                        runCatching { engine.destroyTexture(texture) }
                    }
                }
            }
            val basaltTextureMaterial = remember(materialLoader, arenaBasaltAlbedo) {
                arenaBasaltAlbedo?.let { texture ->
                    materialLoader.createTextureInstance(
                        texture, metallic = 0.16f, roughness = 0.94f, reflectance = 0.32f
                    )
                }
            }
            val arenaPbrMaterial = remember(
                materialLoader, arenaBasaltAlbedo, arenaBasaltNormal, arenaBasaltRoughness
            ) {
                if (arenaBasaltAlbedo != null && arenaBasaltNormal != null && arenaBasaltRoughness != null) {
                    runCatching {
                        val shader = materialLoader.createMaterial("materials/dark_fantasy_surface.filamat")
                        materialLoader.createInstance(shader).apply {
                            setTexture("albedoMap", arenaBasaltAlbedo)
                            setTexture("normalMap", arenaBasaltNormal)
                            setTexture("roughnessMap", arenaBasaltRoughness)
                            setParameter("metallicFactor", 0.14f)
                        }
                    }.getOrNull()
                } else null
            }
            val arenaSurfaceMaterial = arenaPbrMaterial ?: basaltTextureMaterial
            val modelLoader = rememberModelLoader(engine)
            val heroModel = rememberModelInstance(modelLoader, "models/awakening_hero.glb")
            val greekDeityModelPath = when (monsterName.lowercase()) {
                "zeus" -> "models/deities/greek/zeus.glb"
                "héra", "hera" -> "models/deities/greek/hera.glb"
                "poséidon", "poseidon" -> "models/deities/greek/poseidon.glb"
                "athéna", "athena" -> "models/deities/greek/athena.glb"
                "arès", "ares" -> "models/deities/greek/ares.glb"
                "apollon", "apollo" -> "models/deities/greek/apollon.glb"
                "artémis", "artemis" -> "models/deities/greek/artemis.glb"
                "déméter", "demeter" -> "models/deities/greek/demeter.glb"
                "aphrodite" -> "models/deities/greek/aphrodite.glb"
                "hermès", "hermes" -> "models/deities/greek/hermes.glb"
                "héphaïstos", "hephaistos", "hephaestus" -> "models/deities/greek/hephaistos.glb"
                "hadès", "hades" -> "models/deities/greek/hades.glb"
                else -> null
            }
            val pantheonDeityModelPaths = remember {
                mapOf(
                    "egypt" to listOf("models/deities/egypt/re.glb", "models/deities/egypt/anubis.glb", "models/deities/egypt/osiris.glb", "models/deities/egypt/isis.glb", "models/deities/egypt/horus.glb", "models/deities/egypt/seth.glb", "models/deities/egypt/thot.glb", "models/deities/egypt/bastet.glb", "models/deities/egypt/hathor.glb", "models/deities/egypt/sekhmet.glb", "models/deities/egypt/sobek.glb", "models/deities/egypt/amon.glb"),
                    "norse" to listOf("models/deities/norse/odin.glb", "models/deities/norse/thor.glb", "models/deities/norse/loki.glb", "models/deities/norse/freyja.glb", "models/deities/norse/freyr.glb", "models/deities/norse/tyr.glb", "models/deities/norse/heimdall.glb", "models/deities/norse/frigg.glb", "models/deities/norse/baldr.glb", "models/deities/norse/hel.glb", "models/deities/norse/njord.glb", "models/deities/norse/surtr.glb"),
                    "japan" to listOf("models/deities/japan/amaterasu.glb", "models/deities/japan/tsukuyomi.glb", "models/deities/japan/susanoo.glb", "models/deities/japan/izanagi.glb", "models/deities/japan/izanami.glb", "models/deities/japan/inari.glb", "models/deities/japan/raijin.glb", "models/deities/japan/fujin.glb", "models/deities/japan/hachiman.glb", "models/deities/japan/benzaiten.glb", "models/deities/japan/okuninushi.glb", "models/deities/japan/ryujin.glb"),
                    "china" to listOf("models/deities/china/empereur_de_jade.glb", "models/deities/china/nuwa.glb", "models/deities/china/fuxi.glb", "models/deities/china/shennong.glb", "models/deities/china/xiwangmu.glb", "models/deities/china/guanyin.glb", "models/deities/china/nezha.glb", "models/deities/china/erlang_shen.glb", "models/deities/china/lei_gong.glb", "models/deities/china/chang_e.glb", "models/deities/china/gonggong.glb", "models/deities/china/ao_guang.glb"),
                    "celtic" to listOf("models/deities/celtic/dagda.glb", "models/deities/celtic/morrigan.glb", "models/deities/celtic/lugh.glb", "models/deities/celtic/brigid.glb", "models/deities/celtic/cernunnos.glb", "models/deities/celtic/nuada.glb", "models/deities/celtic/manannan.glb", "models/deities/celtic/aengus.glb", "models/deities/celtic/danu.glb", "models/deities/celtic/epona.glb", "models/deities/celtic/belenos.glb", "models/deities/celtic/balor.glb"),
                    "slavic" to listOf("models/deities/slavic/perun.glb", "models/deities/slavic/veles.glb", "models/deities/slavic/mokosh.glb", "models/deities/slavic/svarog.glb", "models/deities/slavic/dazhbog.glb", "models/deities/slavic/stribog.glb", "models/deities/slavic/morana.glb", "models/deities/slavic/lada.glb", "models/deities/slavic/jarilo.glb", "models/deities/slavic/rod.glb", "models/deities/slavic/simargl.glb", "models/deities/slavic/chernobog.glb"),
                    "hindu" to listOf("models/deities/hindu/brahma.glb", "models/deities/hindu/vishnu.glb", "models/deities/hindu/shiva.glb", "models/deities/hindu/lakshmi.glb", "models/deities/hindu/saraswati.glb", "models/deities/hindu/parvati.glb", "models/deities/hindu/ganesha.glb", "models/deities/hindu/kartikeya.glb", "models/deities/hindu/hanuman.glb", "models/deities/hindu/indra.glb", "models/deities/hindu/kali.glb", "models/deities/hindu/yama.glb"),
                    "mesopotamia" to listOf("models/deities/mesopotamia/anu.glb", "models/deities/mesopotamia/enlil.glb", "models/deities/mesopotamia/enki.glb", "models/deities/mesopotamia/inanna.glb", "models/deities/mesopotamia/ereshkigal.glb", "models/deities/mesopotamia/nanna.glb", "models/deities/mesopotamia/utu.glb", "models/deities/mesopotamia/ninhursag.glb", "models/deities/mesopotamia/nergal.glb", "models/deities/mesopotamia/marduk.glb", "models/deities/mesopotamia/tiamat.glb", "models/deities/mesopotamia/ashur.glb"),
                    "maya" to listOf("models/deities/maya/itzamna.glb", "models/deities/maya/kukulkan.glb", "models/deities/maya/chaac.glb", "models/deities/maya/ix_chel.glb", "models/deities/maya/ah_puch.glb", "models/deities/maya/kinich_ahau.glb", "models/deities/maya/hun_hunahpu.glb", "models/deities/maya/ixbalanque.glb", "models/deities/maya/hunahpu.glb", "models/deities/maya/yum_kaax.glb", "models/deities/maya/ek_chuah.glb", "models/deities/maya/huracan.glb"),
                    "yoruba" to listOf("models/deities/yoruba/olodumare.glb", "models/deities/yoruba/obatala.glb", "models/deities/yoruba/ogun.glb", "models/deities/yoruba/shango.glb", "models/deities/yoruba/yemoja.glb", "models/deities/yoruba/oshun.glb", "models/deities/yoruba/oya.glb", "models/deities/yoruba/eshu.glb", "models/deities/yoruba/orunmila.glb", "models/deities/yoruba/osanyin.glb", "models/deities/yoruba/babalu_aye.glb", "models/deities/yoruba/olokun.glb"),
                    "polynesia" to listOf("models/deities/polynesia/tangaroa.glb", "models/deities/polynesia/tane.glb", "models/deities/polynesia/tu.glb", "models/deities/polynesia/rongo.glb", "models/deities/polynesia/haumia.glb", "models/deities/polynesia/tawhirimatea.glb", "models/deities/polynesia/ruaumoko.glb", "models/deities/polynesia/hina.glb", "models/deities/polynesia/pele.glb", "models/deities/polynesia/kanaloa.glb", "models/deities/polynesia/lono.glb", "models/deities/polynesia/maui.glb")
                )
            }
            val pantheonDeityModelPath = selectedTower?.let { tower ->
                pantheonDeityModelPaths[tower.id]?.getOrNull((selectedTowerFloor - 1).coerceIn(0, 11))
            }
            val bossModelPath = if (!isBoss) "models/mythic_brute.glb" else (greekDeityModelPath ?: pantheonDeityModelPath) ?: when (bossAttackStyle) {
                "Marée" -> "models/mythic_leviathan.glb"
                "Souffle" -> "models/mythic_dragon.glb"
                "Plongeon" -> "models/mythic_roc.glb"
                "Malédiction" -> "models/mythic_wraith.glb"
                "Charge" -> "models/mythic_minotaur.glb"
                else -> "models/mythic_titan.glb"
            }
            val selectedModelAssetExists = remember(context, bossModelPath) {
                runCatching { context.assets.open(bossModelPath).use { true } }.getOrDefault(false)
            }
            var modelLoadTimedOut by remember(bossModelPath) { mutableStateOf(false) }
            val enemyModel = rememberModelInstance(modelLoader, bossModelPath)
            LaunchedEffect(bossModelPath, enemyModel, selectedModelAssetExists) {
                modelLoadTimedOut = false
                if (enemyModel == null && selectedModelAssetExists) {
                    delay(10000)
                    if (enemyModel == null) modelLoadTimedOut = true
                }
            }
            val cameraNode = rememberCameraNode(engine)
            val floorMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF090B10), metallic = 0.12f, roughness = 0.92f)
            }
            val stoneMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF292B31), metallic = 0.22f, roughness = 0.86f)
            }
            val emberMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF713B32), metallic = 0.5f, roughness = 0.48f)
            }
            val ashMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF17191E), metallic = 0.08f, roughness = 0.96f)
            }
            val wornStoneMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF414047), metallic = 0.16f, roughness = 0.9f)
            }
            val basaltDetailMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF343740), metallic = 0.24f, roughness = 0.94f)
            }
            val silverVeinMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF69717A), metallic = 0.72f, roughness = 0.42f)
            }
            val runeMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF58352F), metallic = 0.62f, roughness = 0.52f)
            }
            val coldIronMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF202832), metallic = 0.78f, roughness = 0.38f)
            }
            val blackIronPbrMaterial = remember(materialLoader, blackIronAlbedo, blackIronNormal, blackIronRoughness) {
                if (blackIronAlbedo != null && blackIronNormal != null && blackIronRoughness != null) {
                    runCatching {
                        val shader = materialLoader.createMaterial("materials/dark_fantasy_surface.filamat")
                        materialLoader.createInstance(shader).apply {
                            setTexture("albedoMap", blackIronAlbedo)
                            setTexture("normalMap", blackIronNormal)
                            setTexture("roughnessMap", blackIronRoughness)
                            setParameter("metallicFactor", 0.86f)
                        }
                    }.getOrNull()
                } else null
            }
            val ironSurfaceMaterial = blackIronPbrMaterial ?: coldIronMaterial
            val obsidianMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF0B0D12), metallic = 0.32f, roughness = 0.72f)
            }
            val soulEmberMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF9A4935), metallic = 0.42f, roughness = 0.36f)
            }
            val paleAshMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFF59616B), metallic = 0.48f, roughness = 0.58f)
            }
            val moltenCoreMaterial = remember(materialLoader) {
                materialLoader.createColorInstance(Color(0xFFC65B32), metallic = 0.28f, roughness = 0.3f)
            }
            // Palette et matériaux d'architecture propres à la culture du monstre affronté.
            val arenaThemeStone = remember(materialLoader, arenaTheme) {
                materialLoader.createColorInstance(arenaPalette[0], metallic = 0.18f, roughness = 0.9f)
            }
            val arenaThemeAccent = remember(materialLoader, arenaTheme) {
                materialLoader.createColorInstance(arenaPalette[1], metallic = 0.48f, roughness = 0.62f)
            }
            val arenaThemeGlow = remember(materialLoader, arenaTheme) {
                materialLoader.createColorInstance(arenaPalette[2], metallic = 0.34f, roughness = 0.38f)
            }
            val arenaThemeGround = remember(materialLoader, arenaTheme) {
                materialLoader.createColorInstance(arenaPalette[3], metallic = 0.12f, roughness = 0.96f)
            }
            val classArmorMaterial = remember(materialLoader, playerClass) {
                val metalColor = when (playerClass) {
                    "Mage" -> Color(0xFF78BFFF)
                    "Guerrier" -> Color(0xFFD49A52)
                    "Chevalier de la mort" -> Color(0xFF55BFB0)
                    else -> Color(0xFF9D78D8)
                }
                materialLoader.createColorInstance(metalColor, metallic = 0.82f, roughness = 0.27f)
            }
            SceneView(
                modifier = Modifier.fillMaxSize(),
                engine = engine,
                materialLoader = materialLoader,
                modelLoader = modelLoader,
                cameraNode = cameraNode,
                cameraManipulator = null,
                onTouchEvent = { event, hitResult ->
                    if (event.actionMasked == MotionEvent.ACTION_UP && isBoss && hitResult?.node === enemyModelNode) {
                        bossTargetLocked = !bossTargetLocked
                        combatLog = if (bossTargetLocked) "CIBLE VERROUILLÉE : $monsterName" else "Verrouillage de cible désactivé."
                        true
                    } else false
                },
                onFrame = { frameNanos ->
                    val previous = previousFrameNanos[0]
                    previousFrameNanos[0] = frameNanos
                    if (previous != 0L) {
                        val dt = ((frameNanos - previous) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        heroStagger[0] = (heroStagger[0] - dt).coerceAtLeast(0f)
                        heroDamageFlash[0] = (heroDamageFlash[0] - dt * 2.8f).coerceAtLeast(0f)
                        val canControlHero = monsterHp > 0 && heroHp > 0 && heroStagger[0] <= 0f
                        // Les axes suivent maintenant directement le mouvement du pouce :
                        // droite = droite, haut = avancer, sans inversion des deux axes.
                        val inputX = if (canControlHero) joystickVector.x else 0f
                        val inputZ = if (canControlHero) joystickVector.y else 0f

                        // Accélération douce, suspension momentanée du contrôle pendant le choc.
                        val desiredX = inputX * 3.35f
                        val desiredZ = inputZ * 3.35f
                        val response = 1f - kotlin.math.exp(-13f * dt)
                        movementVelocity[0] += (desiredX - movementVelocity[0]) * response
                        movementVelocity[1] += (desiredZ - movementVelocity[1]) * response
                        worldPosition[0] = (worldPosition[0] + (movementVelocity[0] + heroKnockback[0]) * dt).coerceIn(-3.2f, 3.2f)
                        worldPosition[1] = (worldPosition[1] + (movementVelocity[1] + heroKnockback[1]) * dt).coerceIn(-2.8f, 2.8f)
                        val heroRecoilDamping = kotlin.math.exp(-8.5f * dt)
                        heroKnockback[0] *= heroRecoilDamping
                        heroKnockback[1] *= heroRecoilDamping
                        if (kotlin.math.abs(heroKnockback[0]) < 0.035f) heroKnockback[0] = 0f
                        if (kotlin.math.abs(heroKnockback[1]) < 0.035f) heroKnockback[1] = 0f

                        val inputLength = kotlin.math.sqrt(inputX * inputX + inputZ * inputZ)
                        if (bossTargetLocked && isBoss) {
                            val targetDx = enemyPosition[0] - worldPosition[0]
                            val targetDz = enemyPosition[1] - worldPosition[1]
                            val targetDistance = kotlin.math.sqrt(targetDx * targetDx + targetDz * targetDz).coerceAtLeast(0.001f)
                            facingDirection[0] = targetDx / targetDistance
                            facingDirection[1] = targetDz / targetDistance
                        } else if (inputLength > 0.12f) {
                            facingDirection[0] = inputX / inputLength
                            facingDirection[1] = inputZ / inputLength
                        }
                        // Rotation amortie : évite les changements brusques de direction.
                        val targetHeroYaw = kotlin.math.atan2(facingDirection[0], facingDirection[1])
                        val yawDelta = ((targetHeroYaw - heroYaw[0] + Math.PI.toFloat()) %
                            (2f * Math.PI.toFloat()) + (2f * Math.PI.toFloat())) %
                            (2f * Math.PI.toFloat()) - Math.PI.toFloat()
                        heroYaw[0] += yawDelta * (1f - kotlin.math.exp(-14f * dt))
                        heroModelNode?.let { hero ->
                            hero.position = Position(x = worldPosition[0], y = 0f, z = worldPosition[1])
                            hero.rotation = Rotation(y = Math.toDegrees(heroYaw[0].toDouble()).toFloat())
                        }
                        // Les pièces d'armure restent synchronisées avec le déplacement du héros.
                        val ornamentOffsets = when (playerClass) {
                            "Mage" -> listOf(Triple(-0.43f, 1.48f, -0.08f), Triple(0.43f, 1.48f, -0.08f), Triple(0f, 1.72f, -0.34f), Triple(0.62f, 0.98f, 0.12f), Triple(0.62f, 1.62f, 0.12f), Triple(0.62f, 0.82f, 0.12f))
                            "Guerrier" -> listOf(Triple(-0.48f, 1.38f, 0f), Triple(0.48f, 1.38f, 0f), Triple(0f, 1.58f, -0.28f), Triple(0.62f, 1.08f, 0.12f), Triple(0.62f, 0.72f, 0.12f), Triple(0.62f, 0.9f, 0.12f))
                            "Chevalier de la mort" -> listOf(Triple(-0.46f, 1.42f, -0.02f), Triple(0.46f, 1.42f, -0.02f), Triple(0f, 1.72f, -0.3f), Triple(0.62f, 1.02f, 0.12f), Triple(0.62f, 1.52f, 0.12f), Triple(0.62f, 1.42f, 0.12f))
                            else -> listOf(Triple(-0.38f, 0.96f, 0.12f), Triple(0.38f, 0.96f, 0.12f), Triple(0f, 1.45f, -0.28f), Triple(-0.55f, 0.92f, 0.16f), Triple(0.55f, 0.92f, 0.16f), Triple(0f, 1.12f, 0.18f))
                        }
                        heroClassOrnaments.forEachIndexed { index, ornament ->
                            val offset = ornamentOffsets[index.coerceAtMost(ornamentOffsets.lastIndex)]
                            val yaw = heroYaw[0]
                            val sideX = offset.first * kotlin.math.cos(yaw) + offset.third * kotlin.math.sin(yaw)
                            val sideZ = -offset.first * kotlin.math.sin(yaw) + offset.third * kotlin.math.cos(yaw)
                            ornament.position = Position(x = worldPosition[0] + sideX, y = offset.second, z = worldPosition[1] + sideZ)
                            val weaponCrosspiece = index == 4 || (playerClass == "Voleur" && index == 5)
                            ornament.rotation = Rotation(
                                x = if (playerClass == "Voleur") 1.18f else 0.18f,
                                y = Math.toDegrees(yaw.toDouble()).toFloat(),
                                z = if (weaponCrosspiece) 1.5708f else if (playerClass == "Mage" && index == 3) 0.12f else 0f
                            )
                        }

                        // Le gardien poursuit le joueur au lieu de rester figé à son point de départ.
                        val enemyDx = worldPosition[0] - enemyPosition[0]
                        val enemyDz = worldPosition[1] - enemyPosition[1]
                        val enemyDistance = kotlin.math.sqrt(enemyDx * enemyDx + enemyDz * enemyDz)
                        enemyStagger[0] = (enemyStagger[0] - dt).coerceAtLeast(0f)
                        enemyRecoveryTimer[0] = (enemyRecoveryTimer[0] - dt).coerceAtLeast(0f)
                        enemyMarkedTimer[0] = (enemyMarkedTimer[0] - dt).coerceAtLeast(0f)
                        if (isBoss && bossPatternMemoryTimer[0] > 0f) {
                            bossPatternMemoryTimer[0] = (bossPatternMemoryTimer[0] - dt).coerceAtLeast(0f)
                            if (bossPatternMemoryTimer[0] <= 0f) {
                                bossRepeatedActionCount = 0
                                bossLastPlayerAction = ""
                                bossAdaptiveGuardMultiplier = 1f
                            }
                        }
                        val knockbackMagnitude = kotlin.math.sqrt(enemyKnockback[0] * enemyKnockback[0] + enemyKnockback[1] * enemyKnockback[1])
                        if (enemyDistance > 1.65f && knockbackMagnitude < 0.35f && enemyStagger[0] <= 0f) {
                            val enemyStep = (1.35f * dt / enemyDistance).coerceAtMost(0.08f)
                            enemyPosition[0] += enemyDx * enemyStep
                            enemyPosition[1] += enemyDz * enemyStep
                        }
                        // Recul amorti : l'ennemi encaisse physiquement les coups puis reprend sa poursuite.
                        enemyPosition[0] += enemyKnockback[0] * dt
                        enemyPosition[1] += enemyKnockback[1] * dt
                        val knockbackDamping = kotlin.math.exp(-7.5f * bossImpactProfile.recovery * dt)
                        enemyKnockback[0] *= knockbackDamping
                        enemyKnockback[1] *= knockbackDamping
                        enemyReactionYaw[0] *= kotlin.math.exp(-5.8f * dt)
                        if (kotlin.math.abs(enemyReactionYaw[0]) < 0.008f) enemyReactionYaw[0] = 0f
                        if (kotlin.math.abs(enemyKnockback[0]) < 0.035f) enemyKnockback[0] = 0f
                        if (kotlin.math.abs(enemyKnockback[1]) < 0.035f) enemyKnockback[1] = 0f
                        val nextEnemyLocomotion = if (enemyDistance > 1.8f) "Run" else "Idle"
                        if (enemyLocomotion != nextEnemyLocomotion) enemyLocomotion = nextEnemyLocomotion
                        enemyModelNode?.let { enemy ->
                            // Le buste accuse le choc : inclinaison brève, amortie par le profil du boss.
                            val staggerWeight = (enemyStagger[0] / 0.72f).coerceIn(0f, 1f)
                            val recoveryWeight = if (enemyStagger[0] <= 0f) {
                                (enemyRecoveryTimer[0] / 0.72f).coerceIn(0f, 1f)
                            } else 0f
                            val recoilWave = kotlin.math.sin(frameNanos / 1_000_000.0 * 24.0).toFloat()
                            val recoilLean = staggerWeight * bossImpactProfile.recovery.coerceIn(0.65f, 1.45f) * 0.16f
                            val stanceReset = recoveryWeight * kotlin.math.sin(
                                (1f - recoveryWeight) * Math.PI.toFloat()
                            ) * 0.055f
                            enemy.position = Position(
                                x = enemyPosition[0],
                                y = staggerWeight * 0.035f * (1f + recoilWave * 0.35f) + stanceReset,
                                z = enemyPosition[1]
                            )
                            if (enemyDistance > 0.1f) {
                                enemy.rotation = Rotation(
                                    x = -recoilLean * (0.72f + recoilWave * 0.28f),
                                    y = Math.toDegrees(kotlin.math.atan2(
                                        enemyDx.toDouble(), enemyDz.toDouble()
                                    )).toFloat() + Math.toDegrees(enemyReactionYaw[0].toDouble()).toFloat(),
                                    z = bossImpactProfile.lateralBias.coerceIn(-1f, 1f) * recoilLean * 0.45f +
                                        recoveryWeight * recoilWave * 0.018f
                                )
                            }
                        }

                        // Caméra d'action à verrouillage souple : elle garde le chevalier
                        // au premier plan tout en intégrant le gardien dans le cadre.
                        val cameraTargetX = worldPosition[0] - facingDirection[0] * 4.9f
                        val cameraTargetZ = worldPosition[1] - facingDirection[1] * 4.9f
                        val cameraEase = 1f - kotlin.math.exp(-10.5f * dt)
                        cameraPosition[0] += (cameraTargetX - cameraPosition[0]) * cameraEase
                        cameraPosition[1] += (3.35f - cameraPosition[1]) * cameraEase
                        cameraPosition[2] += (cameraTargetZ - cameraPosition[2]) * cameraEase
                        cameraShake[0] *= kotlin.math.exp(-13f * dt)
                        val shakeWave = kotlin.math.sin(frameNanos / 1_000_000.0 * 58.0).toFloat() * cameraShake[0]
                        val shakeSide = kotlin.math.cos(frameNanos / 1_000_000.0 * 43.0).toFloat() * cameraShake[0] * 0.62f
                        val focusWeight = if (bossTargetLocked && isBoss) 0.62f else 0.22f
                        val combatFocusX = worldPosition[0] + (enemyPosition[0] - worldPosition[0]) * focusWeight
                        val combatFocusZ = worldPosition[1] + (enemyPosition[1] - worldPosition[1]) * focusWeight
                        cameraNode.lookAt(
                            eye = Position(cameraPosition[0] + shakeWave, cameraPosition[1] + shakeSide, cameraPosition[2] - shakeWave * 0.45f),
                            center = Position(combatFocusX, 1.05f, combatFocusZ),
                            up = Direction(0f, 1f, 0f)
                        )
                    }
                },
                mainLightNode = rememberMainLightNode(engine) { intensity = 22_000f }
            ) {
                // Socle de l'arène : plusieurs strates de pierre sombre et un cercle ancien.
                PlaneNode(size = Size(x = 22.5f, z = 22.5f), materialInstance = arenaThemeGround, position = Position(y = -0.42f))
                CylinderNode(radius = 6.225f, height = 0.51f, materialInstance = basaltTextureMaterial ?: ashMaterial, position = Position(y = -0.27f))
                CylinderNode(radius = 5.73f, height = 0.18f, materialInstance = arenaSurfaceMaterial ?: wornStoneMaterial, position = Position(y = -0.0225f))
                CylinderNode(radius = 5.325f, height = 0.0525f, materialInstance = arenaThemeAccent, position = Position(y = 0.0825f))
                CylinderNode(radius = 5.13f, height = 0.0375f, materialInstance = floorMaterial, position = Position(y = 0.1275f))
                CylinderNode(radius = 3.675f, height = 0.027f, materialInstance = stoneMaterial, position = Position(y = 0.1515f))

                // Anneaux concentriques de métal noir et de pierre taillée : le cercle devient un ancien sceau.
                CylinderNode(radius = 4.77f, height = 0.0675f, materialInstance = obsidianMaterial, position = Position(y = 0.168f))
                CylinderNode(radius = 4.53f, height = 0.039f, materialInstance = ironSurfaceMaterial, position = Position(y = 0.2175f))
                CylinderNode(radius = 4.365f, height = 0.027f, materialInstance = arenaThemeAccent, position = Position(y = 0.2445f))
                CylinderNode(radius = 4.08f, height = 0.033f, materialInstance = obsidianMaterial, position = Position(y = 0.267f))

                // Dalles brisées autour du sceau, avec des hauteurs alternées pour casser la répétition.
                repeat(20) { index ->
                    val angle = index * (2.0 * Math.PI / 20.0)
                    val radius = if (index % 4 == 0) 5.58f else 5.82f
                    val x = kotlin.math.cos(angle).toFloat() * radius
                    val z = kotlin.math.sin(angle).toFloat() * radius
                    val tileRadius = if (index % 3 == 0) 0.465f else 0.345f
                    CylinderNode(
                        radius = tileRadius,
                        height = if (index % 2 == 0) 0.195f else 0.1125f,
                        materialInstance = if (index % 3 == 0) ironSurfaceMaterial else wornStoneMaterial,
                        position = Position(x = x, y = 0.1125f, z = z)
                    )
                }

                // Dalles de basalte taillées à la main dans la couronne intérieure, avec joints et variations de matière.
                repeat(12) { index ->
                    val angle = index * (2.0 * Math.PI / 16.0) + 0.065
                    val radius = if (index % 2 == 0) 3.27f else 3.51f
                    val x = kotlin.math.cos(angle).toFloat() * radius
                    val z = kotlin.math.sin(angle).toFloat() * radius
                    CylinderNode(
                        radius = if (index % 4 == 0) 0.285f else 0.2175f,
                        height = 0.0525f,
                        materialInstance = if (index % 3 == 0) (arenaSurfaceMaterial ?: basaltDetailMaterial) else (arenaSurfaceMaterial ?: wornStoneMaterial),
                        position = Position(x = x, y = 0.1875f, z = z)
                    )
                    if (index % 3 == 0) {
                        CylinderNode(radius = 0.0675f, height = 0.033f, materialInstance = silverVeinMaterial,
                            position = Position(x = x * 1.5525f, y = 0.225f, z = z * 1.5525f))
                    }
                }

                // Marques runiques rouge braise incrustées dans le pourtour du cercle.
                repeat(16) { index ->
                    val angle = index * (2.0 * Math.PI / 12.0)
                    val x = kotlin.math.cos(angle).toFloat() * 4.965f
                    val z = kotlin.math.sin(angle).toFloat() * 4.965f
                    CylinderNode(
                        radius = if (index % 4 == 0) 0.1575f else 0.0975f,
                        height = 0.0525f,
                        materialInstance = soulEmberMaterial,
                        position = Position(x = x, y = 0.285f, z = z)
                    )
                }

                // Monolithes irréguliers : les hauteurs cassées évitent l'effet de colonnes uniformes.
                listOf(
                    Triple(-6.825f, -5.325f, 3.225f), Triple(-3.3f, -6.975f, 4.875f),
                    Triple(0.525f, -7.275f, 2.625f), Triple(5.025f, -6.225f, 5.7f),
                    Triple(6.975f, -2.175f, 3.825f), Triple(6.375f, 3.975f, 4.725f),
                    Triple(2.85f, 6.825f, 3f), Triple(-2.625f, 6.975f, 5.325f),
                    Triple(-6.675f, 3.525f, 4.05f), Triple(-7.2f, -1.125f, 2.775f)
                ).forEachIndexed { index, pillar ->
                    val (x, z, height) = pillar
                    CylinderNode(
                        radius = if (index % 3 == 0) 0.465f else 0.345f,
                        height = height,
                        materialInstance = if (index % 2 == 0) stoneMaterial else wornStoneMaterial,
                        position = Position(x = x, y = height * 0.75f - 0.03f, z = z)
                    )
                    CylinderNode(
                        radius = if (index % 3 == 0) 0.57f else 0.435f,
                        height = 0.24f,
                        materialInstance = ashMaterial,
                        position = Position(x = x, y = 0.09f, z = z)
                    )
                }

                // Éclats de pierre et fragments anguleux : un champ de débris moins répétitif autour du sceau.
                repeat(12) { index ->
                    val angle = index * (2.0 * Math.PI / 12.0) + 0.19
                    val radius = 3.825f + (index % 4) * 0.285f
                    val x = kotlin.math.cos(angle).toFloat() * radius
                    val z = kotlin.math.sin(angle).toFloat() * radius
                    CylinderNode(radius = 0.0825f + (index % 3) * 0.0375f, height = 0.18f + (index % 2) * 0.105f,
                        materialInstance = if (index % 2 == 0) basaltDetailMaterial else ashMaterial,
                        position = Position(x = x, y = 0.135f, z = z))
                }

                // Vestiges effondrés au sol, autour du cercle de combat.
                listOf(
                    Triple(-5.7f, -2.7f, 0.63f), Triple(-4.35f, 4.65f, 0.45f),
                    Triple(5.475f, 1.875f, 0.75f), Triple(4.125f, -4.5f, 0.51f),
                    Triple(-1.875f, -6f, 0.39f), Triple(6f, 5.325f, 0.57f)
                ).forEachIndexed { index, rubble ->
                    val (x, z, radius) = rubble
                    CylinderNode(
                        radius = radius,
                        height = 0.33f + (index % 3) * 0.105f,
                        materialInstance = if (index % 2 == 0) ashMaterial else wornStoneMaterial,
                        position = Position(x = x, y = 0.03f, z = z)
                    )
                }

                // Autels de braises et pierres runiques aux abords de l'arène.
                listOf(-4.2f, 0f, 4.2f).forEachIndexed { index, x ->
                    // Autels reconstruits en plusieurs pièces : socle, fût cerclé, coupe et cœur incandescent.
                    CylinderNode(radius = 0.51f, height = 0.24f, materialInstance = obsidianMaterial, position = Position(x = x, y = 0.12f, z = -4.725f))
                    CylinderNode(radius = 0.36f, height = 0.18f, materialInstance = ironSurfaceMaterial, position = Position(x = x, y = 0.285f, z = -4.725f))
                    CylinderNode(radius = 0.225f, height = 1.38f, materialInstance = ashMaterial, position = Position(x = x, y = 1.02f, z = -4.725f))
                    CylinderNode(radius = 0.285f, height = 0.1125f, materialInstance = paleAshMaterial, position = Position(x = x, y = 0.63f, z = -4.725f))
                    CylinderNode(radius = 0.405f, height = 0.195f, materialInstance = ironSurfaceMaterial, position = Position(x = x, y = 1.695f, z = -4.725f))
                    CylinderNode(radius = 0.255f, height = 0.24f, materialInstance = moltenCoreMaterial, position = Position(x = x, y = 1.905f, z = -4.725f))
                    CylinderNode(radius = 0.135f, height = 0.42f + (index % 2) * 0.12f, materialInstance = soulEmberMaterial, position = Position(x = x, y = 2.145f, z = -4.725f))
                }
                // Architecture procédurale inspirée de la mythologie et de la région du gardien.
                // Les silhouettes restent en périphérie pour préserver entièrement l'espace de combat.
                when (arenaTheme) {
                    "egypt" -> {
                        listOf(Triple(-5.4f, -5.8f, 4.2f), Triple(5.4f, -5.8f, 4.2f), Triple(-6.2f, 2.8f, 3.2f), Triple(6.2f, 2.8f, 3.2f)).forEach { (x, z, h) ->
                            CylinderNode(radius = 0.24f, height = h, materialInstance = arenaThemeStone, position = Position(x = x, y = h * 0.5f, z = z))
                            CylinderNode(radius = 0.38f, height = 0.22f, materialInstance = arenaThemeAccent, position = Position(x = x, y = h + 0.08f, z = z))
                        }
                        CylinderNode(radius = 1.15f, height = 0.16f, materialInstance = arenaThemeGlow, position = Position(x = 0f, y = 0.42f, z = -6.1f))
                    }
                    "east_asian" -> {
                        listOf(-5.8f, 5.8f).forEach { x ->
                            listOf(1.0f, 1.9f, 2.8f).forEachIndexed { tier, y ->
                                CylinderNode(radius = 0.92f - tier * 0.18f, height = 0.16f, materialInstance = arenaThemeAccent, position = Position(x = x, y = y, z = -5.8f))
                            }
                            CylinderNode(radius = 0.16f, height = 3.35f, materialInstance = arenaThemeStone, position = Position(x = x, y = 1.6f, z = -5.8f))
                        }
                        listOf(-4.8f, 4.8f).forEach { x ->
                            CylinderNode(radius = 0.18f, height = 2.7f, materialInstance = arenaThemeStone, position = Position(x = x, y = 1.35f, z = 5.7f))
                            CylinderNode(radius = 0.36f, height = 0.2f, materialInstance = arenaThemeGlow, position = Position(x = x, y = 2.72f, z = 5.7f))
                        }
                    }
                    "nordic", "arctic" -> {
                        repeat(7) { index ->
                            val angle = index * (Math.PI * 2.0 / 7.0)
                            val radius = 6.15f
                            val x = kotlin.math.cos(angle).toFloat() * radius
                            val z = kotlin.math.sin(angle).toFloat() * radius
                            val h = if (arenaTheme == "arctic") 2.8f + (index % 3) * 0.55f else 2.2f + (index % 4) * 0.62f
                            CylinderNode(radius = if (arenaTheme == "arctic") 0.22f else 0.34f, height = h, materialInstance = arenaThemeStone, position = Position(x = x, y = h * 0.5f, z = z))
                            CylinderNode(radius = 0.11f, height = 0.08f, materialInstance = arenaThemeGlow, position = Position(x = x, y = h + 0.05f, z = z))
                        }
                    }
                    "celtic" -> {
                        repeat(8) { index ->
                            val angle = index * (Math.PI * 2.0 / 8.0)
                            val x = kotlin.math.cos(angle).toFloat() * 6.0f
                            val z = kotlin.math.sin(angle).toFloat() * 6.0f
                            val h = 2.0f + (index % 3) * 0.48f
                            CylinderNode(radius = 0.38f, height = h, materialInstance = arenaThemeStone, position = Position(x = x, y = h * 0.5f, z = z))
                            CylinderNode(radius = 0.47f, height = 0.13f, materialInstance = arenaThemeAccent, position = Position(x = x, y = h + 0.04f, z = z))
                        }
                    }
                    "mesoamerican", "ancient_east" -> {
                        listOf(Triple(0f, -6.5f, 1.0f), Triple(-5.8f, -4.4f, 0.72f), Triple(5.8f, -4.4f, 0.72f)).forEach { (x, z, scale) ->
                            for (tier in 0..3) {
                                val radius = (1.05f - tier * 0.17f) * scale
                                CylinderNode(radius = radius, height = 0.42f * scale, materialInstance = if (tier % 2 == 0) arenaThemeStone else arenaThemeAccent, position = Position(x = x, y = 0.21f * scale + tier * 0.42f * scale, z = z))
                            }
                            CylinderNode(radius = 0.18f, height = 0.34f, materialInstance = arenaThemeGlow, position = Position(x = x, y = 1.85f * scale, z = z))
                        }
                    }
                    "indian" -> {
                        listOf(-5.7f, 5.7f).forEach { x ->
                            for (tier in 0..4) {
                                CylinderNode(radius = 0.72f - tier * 0.12f, height = 0.22f, materialInstance = if (tier % 2 == 0) arenaThemeAccent else arenaThemeStone, position = Position(x = x, y = 0.75f + tier * 0.25f, z = -5.9f))
                            }
                            CylinderNode(radius = 0.12f, height = 0.72f, materialInstance = arenaThemeGlow, position = Position(x = x, y = 2.05f, z = -5.9f))
                        }
                    }
                    "tropical" -> {
                        repeat(10) { index ->
                            val angle = index * (Math.PI * 2.0 / 10.0)
                            val x = kotlin.math.cos(angle).toFloat() * 6.6f
                            val z = kotlin.math.sin(angle).toFloat() * 6.6f
                            val h = 3.1f + (index % 3) * 0.7f
                            CylinderNode(radius = 0.19f + (index % 2) * 0.08f, height = h, materialInstance = arenaThemeStone, position = Position(x = x, y = h * 0.5f, z = z))
                            CylinderNode(radius = 0.62f, height = 0.24f, materialInstance = arenaThemeAccent, position = Position(x = x, y = h, z = z))
                        }
                    }
                    "african" -> {
                        repeat(6) { index ->
                            val x = if (index % 2 == 0) -6.1f else 6.1f
                            val z = -5.5f + (index / 2) * 2.5f
                            val h = 2.2f + (index % 3) * 0.55f
                            CylinderNode(radius = 0.34f, height = h, materialInstance = arenaThemeStone, position = Position(x = x, y = h * 0.5f, z = z))
                            CylinderNode(radius = 0.46f, height = 0.18f, materialInstance = arenaThemeGlow, position = Position(x = x, y = h + 0.08f, z = z))
                        }
                    }
                    "classical" -> {
                        listOf(-6.1f, -3.8f, 3.8f, 6.1f).forEach { x ->
                            CylinderNode(radius = 0.28f, height = 3.2f, materialInstance = arenaThemeStone, position = Position(x = x, y = 1.6f, z = -5.9f))
                            CylinderNode(radius = 0.48f, height = 0.24f, materialInstance = arenaThemeAccent, position = Position(x = x, y = 3.25f, z = -5.9f))
                            CylinderNode(radius = 0.38f, height = 0.18f, materialInstance = arenaThemeGlow, position = Position(x = x, y = 0.18f, z = -5.9f))
                        }
                    }
                    else -> {
                        repeat(6) { index ->
                            val angle = index * (Math.PI * 2.0 / 6.0)
                            val x = kotlin.math.cos(angle).toFloat() * 6.2f
                            val z = kotlin.math.sin(angle).toFloat() * 6.2f
                            val h = 2.8f + (index % 3) * 0.5f
                            CylinderNode(radius = 0.32f, height = h, materialInstance = arenaThemeStone, position = Position(x = x, y = h * 0.5f, z = z))
                            CylinderNode(radius = 0.46f, height = 0.16f, materialInstance = arenaThemeAccent, position = Position(x = x, y = h + 0.08f, z = z))
                        }
                    }
                }
                // Les boss reçoivent une couronne monumentale supplémentaire, teintée par leur mythologie.
                if (isBoss) {
                    repeat(8) { index ->
                        val angle = index * (Math.PI * 2.0 / 8.0)
                        val x = kotlin.math.cos(angle).toFloat() * 5.25f
                        val z = kotlin.math.sin(angle).toFloat() * 5.25f
                        CylinderNode(radius = 0.16f, height = 1.45f + (index % 3) * 0.38f, materialInstance = arenaThemeAccent, position = Position(x = x, y = 0.72f + (index % 3) * 0.19f, z = z))
                        CylinderNode(radius = 0.22f, height = 0.12f, materialInstance = arenaThemeGlow, position = Position(x = x, y = 1.48f + (index % 3) * 0.38f, z = z))
                    }
                }
                // Porte du sanctuaire : une arche monumentale apparaît uniquement pour les boss.
                // Elle reste derrière le gardien, hors de la trajectoire de combat.
                if (isBoss) {
                    listOf(-2.35f, 2.35f).forEach { x ->
                        CylinderNode(radius = 0.34f, height = 4.35f, materialInstance = arenaThemeStone, position = Position(x = x, y = 2.175f, z = -7.05f))
                        CylinderNode(radius = 0.48f, height = 0.24f, materialInstance = arenaThemeAccent, position = Position(x = x, y = 4.28f, z = -7.05f))
                        CylinderNode(radius = 0.22f, height = 0.38f, materialInstance = arenaThemeGlow, position = Position(x = x, y = 4.58f, z = -7.05f))
                    }
                    CylinderNode(radius = 0.29f, height = 4.95f, materialInstance = arenaThemeAccent,
                        position = Position(x = 0f, y = 4.12f, z = -7.05f), rotation = Rotation(z = 1.5708f))
                    CylinderNode(radius = 0.62f, height = 0.24f, materialInstance = arenaThemeGlow,
                        position = Position(x = 0f, y = 4.45f, z = -7.05f))
                    // Pierres de seuil gravées, aux deux pieds de l'arche.
                    listOf(-1.35f, 1.35f).forEach { x ->
                        CylinderNode(radius = 0.58f, height = 0.18f, materialInstance = arenaThemeAccent, position = Position(x = x, y = 0.12f, z = -6.72f))
                        CylinderNode(radius = 0.22f, height = 0.09f, materialInstance = arenaThemeGlow, position = Position(x = x, y = 0.255f, z = -6.72f))
                    }
                }

                // Sceau tellurique 3D : son anneau apparaît avant l'explosion.
                if (isBoss && (bossHazardWarning || bossHazardActive)) {
                    val hazardMaterial = if (bossHazardActive) arenaThemeGlow else arenaThemeAccent
                    CylinderNode(
                        radius = if (bossHazardActive) 1.5f else 1.38f,
                        height = 0.075f,
                        materialInstance = hazardMaterial,
                        position = Position(x = bossHazardPosition[0], y = if (bossHazardActive) 0.22f else 0.17f, z = bossHazardPosition[1])
                    )
                    CylinderNode(
                        radius = if (bossHazardActive) 0.38f else 0.24f,
                        height = 0.12f,
                        materialInstance = arenaThemeGlow,
                        position = Position(x = bossHazardPosition[0], y = 0.27f, z = bossHazardPosition[1])
                    )
                }

                heroModel?.let { model ->
                    ModelNode(
                        modelInstance = model, scaleToUnits = 1.82f,
                        position = Position(x = worldPosition[0], y = 0f, z = worldPosition[1]),
                        autoAnimate = true, apply = { heroModelNode = this }
                    )
                    // Armure et arme 3D propres à la classe : bâton arcanique, épée, lame maudite ou dagues.
                    val ornamentShape = when (playerClass) {
                        "Mage" -> listOf(0.105f to 0.48f, 0.105f to 0.48f, 0.075f to 0.34f, 0.045f to 0.82f, 0.16f to 0.22f, 0.085f to 0.24f)
                        "Guerrier" -> listOf(0.205f to 0.24f, 0.205f to 0.24f, 0.115f to 0.52f, 0.065f to 1.12f, 0.19f to 0.12f, 0.045f to 0.28f)
                        "Chevalier de la mort" -> listOf(0.145f to 0.52f, 0.145f to 0.52f, 0.12f to 0.62f, 0.055f to 1.18f, 0.22f to 0.18f, 0.105f to 0.42f)
                        else -> listOf(0.065f to 0.58f, 0.065f to 0.58f, 0.08f to 0.46f, 0.045f to 0.68f, 0.045f to 0.68f, 0.035f to 0.24f)
                    }
                    ornamentShape.forEachIndexed { index, shape ->
                        CylinderNode(
                            radius = shape.first,
                            height = shape.second,
                            materialInstance = classArmorMaterial,
                            position = Position(x = worldPosition[0], y = 1.3f, z = worldPosition[1]),
                            apply = { heroClassOrnaments = heroClassOrnaments + this }
                        )
                    }
                }
                enemyModel?.let { model ->
                    ModelNode(
                        modelInstance = model, scaleToUnits = if (isBoss) 2.68f else 2.12f,
                        position = Position(x = enemyPosition[0], y = 0f, z = enemyPosition[1]),
                        autoAnimate = true, apply = { enemyModelNode = this; isTouchable = true }
                    )
                }
            }

            // Brume, cendres et braises en surimpression : aucun coût de géométrie 3D supplémentaire.
            val atmosphereTransition = rememberInfiniteTransition(label = "arena_atmosphere")
            val atmospherePhase by atmosphereTransition.animateFloat(
                initialValue = 0f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(7200), RepeatMode.Restart),
                label = "atmosphere_phase"
            )
            LaunchedEffect(comboResetSerial) {
                if (comboResetSerial > 0) {
                    delay(2600)
                    comboCount = 0
                }
            }
            LaunchedEffect(combatEffectSerial) {
                if (combatEffectSerial > 0) {
                    for (frame in 0..20) {
                        combatEffectProgress = frame / 20f
                        delay(18)
                    }
                    combatEffectProgress = 0f
                }
            }
            val classAccent = when (playerClass) {
                "Mage" -> Color(0xFF72B8FF)
                "Guerrier" -> Color(0xFFFFB45E)
                "Chevalier de la mort" -> Color(0xFF62D6C1)
                "Voleur" -> Color(0xFFC28BFF)
                else -> Color(0xFFC6A77A)
            }
            val classSigil = when (playerClass) {
                "Mage" -> "✧"
                "Guerrier" -> "⬟"
                "Chevalier de la mort" -> "☠"
                "Voleur" -> "✦"
                else -> "◆"
            }
            Canvas(Modifier.fillMaxSize()) {
                // Signature visuelle persistante de la classe : halo et sceau dédiés.
                val sigilCenter = Offset(size.width * 0.5f, size.height * 0.69f)
                val sigilRadius = size.minDimension * 0.075f
                val sigilPulse = 0.5f + 0.5f * kotlin.math.sin(atmospherePhase * 6.283f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(classAccent.copy(alpha = 0.13f + sigilPulse * 0.08f), Color.Transparent),
                        center = sigilCenter,
                        radius = sigilRadius * 2.4f
                    ),
                    radius = sigilRadius * 2.4f,
                    center = sigilCenter
                )
                drawCircle(color = classAccent.copy(alpha = 0.22f + sigilPulse * 0.16f), radius = sigilRadius * (1.05f + sigilPulse * 0.035f), center = sigilCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8f))
                when (playerClass) {
                    "Mage" -> {
                        for (i in 0 until 8) {
                            val angle = i * (Math.PI / 4.0) + atmospherePhase * 0.22
                            drawLine(classAccent.copy(alpha = 0.42f), Offset(sigilCenter.x + kotlin.math.cos(angle).toFloat() * sigilRadius * 1.18f, sigilCenter.y + kotlin.math.sin(angle).toFloat() * sigilRadius * 1.18f), Offset(sigilCenter.x + kotlin.math.cos(angle).toFloat() * sigilRadius * 1.48f, sigilCenter.y + kotlin.math.sin(angle).toFloat() * sigilRadius * 1.48f), 2f)
                        }
                        drawCircle(classAccent.copy(alpha = 0.48f), sigilRadius * 0.22f, sigilCenter)
                    }
                    "Guerrier" -> {
                        for (i in 0 until 4) {
                            val angle = i * (Math.PI / 2.0) + Math.PI / 4.0
                            drawLine(classAccent.copy(alpha = 0.58f), Offset(sigilCenter.x + kotlin.math.cos(angle).toFloat() * sigilRadius * 0.35f, sigilCenter.y + kotlin.math.sin(angle).toFloat() * sigilRadius * 0.35f), Offset(sigilCenter.x + kotlin.math.cos(angle).toFloat() * sigilRadius * 1.35f, sigilCenter.y + kotlin.math.sin(angle).toFloat() * sigilRadius * 1.35f), 3f)
                        }
                    }
                    "Chevalier de la mort" -> {
                        drawCircle(classAccent.copy(alpha = 0.52f), sigilRadius * 0.48f, sigilCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.4f))
                        drawLine(classAccent.copy(alpha = 0.58f), Offset(sigilCenter.x - sigilRadius, sigilCenter.y), Offset(sigilCenter.x + sigilRadius, sigilCenter.y), 2.5f)
                        drawLine(classAccent.copy(alpha = 0.58f), Offset(sigilCenter.x, sigilCenter.y - sigilRadius), Offset(sigilCenter.x, sigilCenter.y + sigilRadius), 2.5f)
                    }
                    "Voleur" -> {
                        drawLine(classAccent.copy(alpha = 0.65f), Offset(sigilCenter.x - sigilRadius * 0.9f, sigilCenter.y + sigilRadius * 0.8f), Offset(sigilCenter.x + sigilRadius * 0.9f, sigilCenter.y - sigilRadius * 0.8f), 3f)
                        drawLine(classAccent.copy(alpha = 0.55f), Offset(sigilCenter.x - sigilRadius * 0.55f, sigilCenter.y - sigilRadius * 0.85f), Offset(sigilCenter.x + sigilRadius * 0.55f, sigilCenter.y + sigilRadius * 0.85f), 2f)
                    }
                }
                // Effets ambiants propres à chaque classe, animés sans géométrie 3D supplémentaire.
                when (playerClass) {
                    "Mage" -> {
                        for (i in 0 until 7) {
                            val angle = atmospherePhase * 6.283f + i * (Math.PI.toFloat() * 2f / 7f)
                            val orbit = sigilRadius * (1.45f + (i % 3) * 0.22f)
                            val point = Offset(sigilCenter.x + kotlin.math.cos(angle) * orbit, sigilCenter.y + kotlin.math.sin(angle) * orbit)
                            drawCircle(classAccent.copy(alpha = 0.65f), 2.2f + (i % 2), point)
                            drawLine(classAccent.copy(alpha = 0.20f), sigilCenter, point, 1f)
                        }
                    }
                    "Guerrier" -> {
                        for (i in 0 until 6) {
                            val drift = (atmospherePhase + i * 0.17f) % 1f
                            val x = sigilCenter.x + (i - 2.5f) * sigilRadius * 0.42f
                            val y = sigilCenter.y + sigilRadius * (1.65f + drift * 0.9f)
                            drawLine(classAccent.copy(alpha = (1f - drift) * 0.7f), Offset(x - 5f, y + 8f), Offset(x + 4f, y - 8f), 2.4f, cap = StrokeCap.Round)
                        }
                    }
                    "Chevalier de la mort" -> {
                        for (i in 0 until 5) {
                            val drift = (atmospherePhase + i * 0.2f) % 1f
                            val angle = i * 1.256f + atmospherePhase * 1.4f
                            val x = sigilCenter.x + kotlin.math.cos(angle) * sigilRadius * (1.5f + drift * 0.5f)
                            val y = sigilCenter.y + kotlin.math.sin(angle) * sigilRadius * (1.5f + drift * 0.5f)
                            drawCircle(classAccent.copy(alpha = (1f - drift) * 0.62f), 3f + drift * 2f, Offset(x, y))
                        }
                    }
                    "Voleur" -> {
                        for (i in 0 until 4) {
                            val drift = (atmospherePhase + i * 0.23f) % 1f
                            val x = sigilCenter.x + (i - 1.5f) * sigilRadius * 0.55f
                            val y = sigilCenter.y - sigilRadius * (1.8f - drift * 0.5f)
                            drawLine(classAccent.copy(alpha = (1f - drift) * 0.7f), Offset(x - 14f, y + 7f), Offset(x + 14f, y - 7f), 2f, cap = StrokeCap.Round)
                        }
                    }
                }
                // Particules d'ambiance propres à la mythologie de l'arène.
                // Leur trajectoire est déterministe et animée par atmospherePhase pour rester fluide.
                val themeParticleColor = arenaPalette[1]
                val themeGlowColor = arenaPalette[2]
                for (i in 0 until 34) {
                    val seed = i.toFloat()
                    val drift = (atmospherePhase * (0.72f + (i % 4) * 0.11f) + seed * 0.173f) % 1f
                    val baseX = size.width * ((seed * 0.618f + 0.04f) % 0.92f)
                    val sway = kotlin.math.sin(atmospherePhase * 6.283f + seed * 1.7f) * (8f + (i % 5) * 4f)
                    val x = baseX + sway
                    val y = size.height * (1f - drift)
                    val alpha = (0.18f + (1f - drift) * 0.48f).coerceIn(0f, 0.68f)
                    when (arenaTheme) {
                        "arctic", "nordic" -> {
                            drawCircle(Color(0xFFD9F2FF).copy(alpha = alpha), 1.2f + (i % 3) * 0.8f, Offset(x, y))
                        }
                        "egypt", "mesoamerican", "ancient_east" -> {
                            val sandX = x + kotlin.math.sin(atmospherePhase * 6.283f + seed) * 15f
                            drawCircle(themeGlowColor.copy(alpha = alpha * 0.72f), 1.1f + (i % 2) * 0.9f, Offset(sandX, y), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f))
                        }
                        "east_asian" -> {
                            val petalAngle = atmospherePhase * 4f + seed
                            val petal = Offset(x + kotlin.math.sin(petalAngle) * 13f, y)
                            rotate(degrees = (petalAngle * 28f) % 360f, pivot = petal) {
                                drawOval(Color(0xFFE9A4A7).copy(alpha = alpha), topLeft = Offset(petal.x - 2.2f, petal.y - 4f), size = androidx.compose.ui.geometry.Size(4.4f, 8f))
                            }
                        }
                        "celtic", "tropical", "african" -> {
                            val leafAngle = atmospherePhase * 5f + seed * 0.8f
                            val leaf = Offset(x + kotlin.math.cos(leafAngle) * 12f, y)
                            rotate(degrees = (leafAngle * 24f) % 360f, pivot = leaf) {
                                drawOval(themeParticleColor.copy(alpha = alpha), topLeft = Offset(leaf.x - 2f, leaf.y - 4.5f), size = androidx.compose.ui.geometry.Size(4f, 9f))
                            }
                        }
                        "indian" -> {
                            drawCircle(themeGlowColor.copy(alpha = alpha), 2f + (i % 3), Offset(x, y))
                            drawCircle(Color.White.copy(alpha = alpha * 0.45f), 1f, Offset(x, y))
                        }
                        else -> {
                            drawCircle(themeParticleColor.copy(alpha = alpha), 1.2f + (i % 3) * 0.65f, Offset(x, y))
                        }
                    }
                }
                // Teinte atmosphérique subtile : le décor influence aussi la lumière perçue.
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(themeGlowColor.copy(alpha = 0.075f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.43f),
                        radius = size.maxDimension * 0.72f
                    ),
                    size = size
                )
                // Voiles de brume froide au ras de l'écran.
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color(0x160D1722),
                        0.42f to Color.Transparent,
                        0.78f to Color(0x100F1820),
                        1f to Color(0x4205090D)
                    ),
                    size = size
                )
                // Éclairage cinématique froid sur les bords, réchauffé près des braises.
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color(0x263D536B),
                        0.18f to Color(0x12313E52),
                        0.5f to Color.Transparent,
                        0.82f to Color(0x10A34C32),
                        1f to Color(0x2C8B3F2B)
                    ),
                    size = size
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0x4402060B)),
                        center = Offset(size.width * 0.5f, size.height * 0.48f),
                        radius = size.maxDimension * 0.78f
                    ),
                    size = size
                )
                // Vignette rouge brève lorsque le chevalier subit un coup.
                if (heroDamageFlash[0] > 0f) {
                    drawRect(
                        color = Color(0xFF9E2525).copy(alpha = heroDamageFlash[0] * 0.24f),
                        size = size
                    )
                }
                // Aura évolutive du boss : chaque phase possède une signature lumineuse.
                if (isBoss && monsterHp > 0) {
                    val phasePulse = 0.5f + 0.5f * kotlin.math.sin(atmospherePhase * 6.283f)
                    val phaseColor = when (bossPhase) {
                        2 -> Color(0xFFFF743F)
                        3 -> Color(0xFFFFD06B)
                        else -> Color(0xFF9D5260)
                    }
                    val phaseCenter = Offset(size.width * 0.5f, size.height * 0.48f)
                    val phaseRadius = size.minDimension * (0.34f + phasePulse * 0.035f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(phaseColor.copy(alpha = 0.025f + phasePulse * 0.035f), Color.Transparent),
                            center = phaseCenter,
                            radius = phaseRadius
                        ),
                        radius = phaseRadius,
                        center = phaseCenter
                    )
                    // Le sanctuaire réagit aux trois phases : les anneaux runiques s'éveillent progressivement.
                    val awakening = when (bossPhase) { 3 -> 1f; 2 -> 0.68f; else -> 0.38f }
                    for (ring in 0 until 3) {
                        val ringRadius = phaseRadius * (0.48f + ring * 0.22f + phasePulse * 0.025f)
                        drawCircle(
                            color = arenaPalette[2].copy(alpha = (0.12f + phasePulse * 0.10f) * awakening),
                            radius = ringRadius,
                            center = phaseCenter,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f + ring * 0.7f)
                        )
                    }
                    for (i in 0 until 16) {
                        val angle = i * (Math.PI / 8.0) + atmospherePhase * (0.18 + bossPhase * 0.08)
                        val inner = phaseRadius * 0.62f
                        val outer = phaseRadius * (0.72f + phasePulse * 0.09f)
                        drawLine(
                            color = arenaPalette[2].copy(alpha = (0.12f + phasePulse * 0.16f) * awakening),
                            start = Offset(phaseCenter.x + kotlin.math.cos(angle).toFloat() * inner, phaseCenter.y + kotlin.math.sin(angle).toFloat() * inner),
                            end = Offset(phaseCenter.x + kotlin.math.cos(angle).toFloat() * outer, phaseCenter.y + kotlin.math.sin(angle).toFloat() * outer),
                            strokeWidth = 1.3f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                // Télégraphie visuelle propre aux boss : une menace lisible avant l'impact.
                if (isBoss && enemyAttackActive && enemyAttackImpact == 0) {
                    val pulse = 0.5f + 0.5f * kotlin.math.sin(atmospherePhase * 6.283f * 2f)
                    val warningColor = when (bossAttackStyle) {
                        "Souffle" -> Color(0xFFFF754D)
                        "Plongeon" -> Color(0xFFB7D9F2)
                        "Marée" -> Color(0xFF55C8D8)
                        "Malédiction" -> Color(0xFFB58BFF)
                        "Charge" -> Color(0xFFFFC16B)
                        else -> Color(0xFFE18B72)
                    }
                    val center = Offset(size.width * 0.5f, size.height * 0.52f)
                    val radius = size.minDimension * (0.16f + pulse * 0.035f)
                    drawCircle(
                        color = warningColor.copy(alpha = 0.10f + pulse * 0.13f),
                        radius = radius,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f + pulse * 2f)
                    )
                    for (i in 0 until 8) {
                        val angle = i * (Math.PI / 4.0) + atmospherePhase * 0.7
                        val inner = radius * 0.78f
                        val outer = radius * (1.08f + pulse * 0.18f)
                        drawLine(
                            color = warningColor.copy(alpha = 0.28f + pulse * 0.42f),
                            start = Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner),
                            end = Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer),
                            strokeWidth = 2f + pulse,
                            cap = StrokeCap.Round
                        )
                    }
                    // Chaque archétype de boss possède une signature de télégraphie distincte.
                    when (bossAttackStyle) {
                        "Souffle" -> {
                            for (i in -2..2) {
                                val spread = i * 0.19f
                                drawLine(
                                    warningColor.copy(alpha = 0.28f + pulse * 0.48f),
                                    Offset(center.x + spread * radius, center.y - radius * 0.18f),
                                    Offset(center.x + spread * radius * (2.1f + pulse), center.y + radius * (1.45f + pulse * 0.45f)),
                                    strokeWidth = if (i == 0) 4f else 2.2f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                        "Plongeon" -> {
                            for (i in -2..2) {
                                val x = center.x + i * radius * 0.34f
                                val drop = radius * (0.72f + pulse * 0.42f)
                                drawLine(
                                    warningColor.copy(alpha = 0.30f + pulse * 0.52f),
                                    Offset(x, center.y - drop),
                                    Offset(x, center.y + drop * 0.45f),
                                    strokeWidth = if (i == 0) 4f else 2f,
                                    cap = StrokeCap.Round
                                )
                                drawCircle(warningColor.copy(alpha = 0.34f + pulse * 0.40f), 3f + pulse * 3f, Offset(x, center.y + drop * 0.45f))
                            }
                        }
                        "Marée" -> {
                            for (i in 0..2) {
                                val waveRadius = radius * (0.72f + i * 0.30f + pulse * 0.08f)
                                drawArc(
                                    color = warningColor.copy(alpha = 0.26f + pulse * 0.42f),
                                    startAngle = 195f,
                                    sweepAngle = 150f,
                                    useCenter = false,
                                    topLeft = Offset(center.x - waveRadius, center.y - waveRadius * 0.52f),
                                    size = androidx.compose.ui.geometry.Size(waveRadius * 2f, waveRadius * 1.45f),
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2f + pulse)
                                )
                            }
                        }
                        "Malédiction" -> {
                            for (i in 0 until 6) {
                                val angle = i * (Math.PI / 3.0) - atmospherePhase * 1.2
                                val markRadius = radius * (0.82f + pulse * 0.12f)
                                val point = Offset(center.x + kotlin.math.cos(angle).toFloat() * markRadius, center.y + kotlin.math.sin(angle).toFloat() * markRadius)
                                drawCircle(warningColor.copy(alpha = 0.38f + pulse * 0.42f), 4f + pulse * 2f, point)
                                drawLine(warningColor.copy(alpha = 0.32f + pulse * 0.38f), center, point, 1.6f)
                            }
                        }
                        "Charge" -> {
                            for (i in -1..1) {
                                val y = center.y + i * radius * 0.38f
                                val reach = radius * (1.10f + pulse * 0.42f)
                                drawLine(warningColor.copy(alpha = 0.34f + pulse * 0.48f), Offset(center.x - reach, y - radius * 0.20f), Offset(center.x, y + radius * 0.20f), 3f, cap = StrokeCap.Round)
                                drawLine(warningColor.copy(alpha = 0.34f + pulse * 0.48f), Offset(center.x, y + radius * 0.20f), Offset(center.x + reach, y - radius * 0.20f), 3f, cap = StrokeCap.Round)
                            }
                        }
                    }
                    // Signature visuelle de l'adaptation : le joueur distingue le type de menace anticipée.
                    if (bossRepeatedActionCount >= bossImpactProfile.adaptationThreshold) {
                        val adaptationPulse = 0.5f + 0.5f * kotlin.math.sin(atmospherePhase * 6.283f * 3f)
                        when (bossImpactProfile.adaptationStyle) {
                            "GUARD" -> {
                                for (ring in 0..1) {
                                    drawCircle(
                                        color = Color(0xFF8FC6FF).copy(alpha = 0.30f + adaptationPulse * 0.32f),
                                        radius = radius * (0.62f + ring * 0.22f),
                                        center = center,
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f + adaptationPulse)
                                    )
                                }
                            }
                            "EVADE" -> {
                                for (side in listOf(-1f, 1f)) {
                                    drawArc(
                                        color = Color(0xFF9CE4D2).copy(alpha = 0.35f + adaptationPulse * 0.4f),
                                        startAngle = if (side < 0f) 115f else -65f,
                                        sweepAngle = 115f,
                                        useCenter = false,
                                        topLeft = Offset(center.x - radius * 1.18f, center.y - radius * 0.72f),
                                        size = androidx.compose.ui.geometry.Size(radius * 2.36f, radius * 1.44f),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f, cap = StrokeCap.Round)
                                    )
                                }
                            }
                            "PUNISH" -> {
                                drawLine(Color(0xFFFF6D65).copy(alpha = 0.45f + adaptationPulse * 0.45f), Offset(center.x - radius * 0.72f, center.y), Offset(center.x + radius * 0.72f, center.y), 3f)
                                drawLine(Color(0xFFFF6D65).copy(alpha = 0.45f + adaptationPulse * 0.45f), Offset(center.x, center.y - radius * 0.72f), Offset(center.x, center.y + radius * 0.72f), 3f)
                                drawCircle(Color(0xFFFF6D65).copy(alpha = 0.5f + adaptationPulse * 0.35f), radius * 0.24f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
                            }
                            "INTERRUPT" -> {
                                for (i in 0 until 6) {
                                    val angle = i * (Math.PI / 3.0) + atmospherePhase * 0.45
                                    val inner = radius * 0.52f
                                    val outer = radius * (0.94f + adaptationPulse * 0.18f)
                                    drawLine(
                                        Color(0xFFD8A8FF).copy(alpha = 0.42f + adaptationPulse * 0.42f),
                                        Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner),
                                        Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer),
                                        3f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
                // Braises lentes, réparties de façon déterministe pour éviter tout scintillement aléatoire.
                for (i in 0 until 26) {
                    val seed = i.toFloat()
                    val drift = (atmospherePhase + seed * 0.137f) % 1f
                    val x = size.width * ((seed * 0.371f + 0.08f) % 0.92f)
                    val y = size.height * (1f - drift)
                    val sway = kotlin.math.sin((atmospherePhase * 6.283f) + seed) * 9f
                    val radius = 1.2f + (i % 3) * 0.55f
                    drawCircle(
                        color = if (i % 4 == 0) Color(0x99E6A16A) else Color(0x668D5142),
                        radius = radius,
                        center = Offset(x + sway, y),
                        alpha = 0.35f + 0.45f * kotlin.math.abs(kotlin.math.sin(atmospherePhase * 6.283f + seed))
                    )
                }
                // Onde d'impact / sceau runique déclenché à chaque action de combat.
                if (combatEffectProgress > 0f) {
                    val p = combatEffectProgress
                    val center = Offset(size.width * 0.5f, size.height * 0.52f)
                    val isPower = combatEffectKind == "Pouvoir"
                    val isDodge = combatEffectKind == "Esquive"
                    val isParry = combatEffectKind == "Parade"
                    val isPhaseShift = combatEffectKind == "BossPhase"
                    val isClassAttack = combatEffectKind == "ClassAttack" || combatEffectKind == "ClassPower"
                    val isClassPower = combatEffectKind == "ClassPower"
                    val isAvatar = isPower && playerXp >= 6000
                    val glow = when {
                        isPhaseShift && bossPhase == 3 -> Color(0xFFFFD06B)
                        isPhaseShift -> Color(0xFFFF754D)
                        isClassPower && activeMythicEffectName.isNotBlank() -> Color(activeMythicEffectColor)
                        isClassAttack -> classAccent
                        isAvatar -> Color(0xFFFFD27A)
                        isPower -> Color(0xFFB18AFF)
                        isDodge -> Color(0xFFB9C9D0)
                        isParry -> Color(0xFF83C9C4)
                        else -> Color(0xFFFFB36B)
                    }
                    val radius = (34f + p * 210f)
                    drawCircle(
                        color = glow.copy(alpha = (1f - p) * 0.62f),
                        radius = radius,
                        center = center,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (isPower) 4f else 2.5f)
                    )
                    if (isPhaseShift) {
                        // Métamorphose du boss : trois ondes successives et des éclats radiaux.
                        for (ring in 0..2) {
                            val waveProgress = (p + ring * 0.19f).coerceIn(0f, 1f)
                            val waveRadius = 24f + waveProgress * (size.minDimension * 0.62f)
                            drawCircle(
                                color = glow.copy(alpha = (1f - waveProgress) * 0.62f),
                                radius = waveRadius,
                                center = center,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f - ring * 1.1f)
                            )
                        }
                        for (i in 0 until 18) {
                            val angle = i * (Math.PI * 2.0 / 18.0) + p * 0.42
                            val inner = 28f + p * 42f
                            val outer = 54f + p * (size.minDimension * 0.48f) + (i % 3) * 12f
                            drawLine(
                                glow.copy(alpha = (1f - p) * 0.88f),
                                Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner),
                                Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer),
                                if (i % 3 == 0) 4f else 2f,
                                cap = StrokeCap.Round
                            )
                        }
                        drawCircle(
                            color = Color.White.copy(alpha = (1f - p) * 0.34f),
                            radius = 18f + p * 34f,
                            center = center
                        )
                    }
                    if (isClassAttack) {
                        // Effets de frappe propres à chaque classe, dessinés sans géométrie 3D supplémentaire.
                        if (isClassPower) {
                            when (activeMythicEffectStyle) {
                                0 -> {
                                    // Couronne d'éclairs : arcs radiaux brisés.
                                    for (i in 0 until 8) {
                                        val angle = i * (Math.PI / 4.0) + p * 0.7
                                        val r1 = 32f + p * 42f
                                        val r2 = 68f + p * 150f
                                        val a = Offset(center.x + kotlin.math.cos(angle).toFloat() * r1, center.y + kotlin.math.sin(angle).toFloat() * r1)
                                        val b = Offset(center.x + kotlin.math.cos(angle + 0.12).toFloat() * (r1 + r2) * 0.5f, center.y + kotlin.math.sin(angle + 0.12).toFloat() * (r1 + r2) * 0.5f)
                                        val c = Offset(center.x + kotlin.math.cos(angle).toFloat() * r2, center.y + kotlin.math.sin(angle).toFloat() * r2)
                                        drawLine(glow.copy(alpha = (1f - p) * 0.9f), a, b, 3.5f, cap = StrokeCap.Round)
                                        drawLine(glow.copy(alpha = (1f - p) * 0.9f), b, c, 2.2f, cap = StrokeCap.Round)
                                    }
                                }
                                1 -> {
                                    // Égide : trois anneaux protecteurs concentriques.
                                    for (i in 0 until 3) drawCircle(glow.copy(alpha = (1f - p) * (0.72f - i * 0.16f)), 30f + i * 24f + p * 125f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f - i))
                                }
                                2 -> {
                                    // Onde : anneaux successifs décalés.
                                    for (i in 0 until 4) drawOval(glow.copy(alpha = (1f - p) * 0.75f), topLeft = Offset(center.x - 42f - p * 130f, center.y - 20f - i * 8f - p * 55f), size = androidx.compose.ui.geometry.Size(84f + p * 260f, 40f + p * 110f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                                }
                                3 -> {
                                    // Spirale : glyphes orbitaux.
                                    for (i in 0 until 10) {
                                        val angle = i * (Math.PI * 2.0 / 10.0) + p * 2.4
                                        val radius = 24f + p * 150f + i * 2f
                                        drawCircle(glow.copy(alpha = (1f - p) * 0.9f), 3f + (1f - p) * 3f, Offset(center.x + kotlin.math.cos(angle).toFloat() * radius, center.y + kotlin.math.sin(angle).toFloat() * radius))
                                    }
                                }
                                else -> {
                                    // Fracture : rayons croisés et impact central.
                                    for (i in 0 until 6) {
                                        val angle = i * (Math.PI / 3.0) + p * 0.25
                                        val reach = 42f + p * 190f
                                        drawLine(glow.copy(alpha = (1f - p) * 0.9f), Offset(center.x - kotlin.math.cos(angle).toFloat() * reach, center.y - kotlin.math.sin(angle).toFloat() * reach), Offset(center.x + kotlin.math.cos(angle).toFloat() * reach, center.y + kotlin.math.sin(angle).toFloat() * reach), 2.8f, cap = StrokeCap.Round)
                                    }
                                    drawCircle(glow.copy(alpha = (1f - p) * 0.6f), 16f + p * 42f, center)
                                }
                            }
                        } else {
                            when (playerClass) {
                                "Mage" -> {
                                    for (i in 0 until 3) {
                                        val r = 28f + i * 19f + p * 72f
                                        drawCircle(glow.copy(alpha = (1f - p) * (0.72f - i * 0.12f)), r, center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f - i * 0.5f))
                                    }
                                    for (i in 0 until 7) {
                                        val angle = i * (Math.PI * 2.0 / 7.0) + p * 1.8
                                        val r = 42f + p * 86f
                                        drawCircle(Color.White.copy(alpha = (1f - p) * 0.8f), 3f + (1f - p) * 2f, Offset(center.x + kotlin.math.cos(angle).toFloat() * r, center.y + kotlin.math.sin(angle).toFloat() * r))
                                    }
                                }
                                "Guerrier" -> {
                                    for (i in 0 until 3) {
                                        val y = (i - 1) * 17f
                                        drawLine(glow.copy(alpha = (1f - p) * 0.9f), Offset(center.x - 100f - p * 65f, center.y + y + 65f), Offset(center.x + 100f + p * 65f, center.y + y - 65f), 5f - p * 2f, cap = StrokeCap.Round)
                                    }
                                    for (i in 0 until 10) {
                                        val angle = i * (Math.PI / 5.0)
                                        val r = 35f + p * 100f
                                        drawLine(Color(0xFFFFE0A3).copy(alpha = (1f - p) * 0.8f), Offset(center.x + kotlin.math.cos(angle).toFloat() * 18f, center.y + kotlin.math.sin(angle).toFloat() * 18f), Offset(center.x + kotlin.math.cos(angle).toFloat() * r, center.y + kotlin.math.sin(angle).toFloat() * r), 2.4f, cap = StrokeCap.Round)
                                    }
                                }
                                "Chevalier de la mort" -> {
                                    for (i in 0 until 2) {
                                        val side = if (i == 0) -1f else 1f
                                        drawArc(glow.copy(alpha = (1f - p) * 0.9f), startAngle = if (i == 0) 205f else 25f, sweepAngle = 125f, useCenter = false, topLeft = Offset(center.x - (48f + p * 58f) + side * 13f, center.y - 48f - p * 35f), size = androidx.compose.ui.geometry.Size(96f + p * 116f, 96f + p * 70f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f - p * 2f))
                                    }
                                    for (i in 0 until 8) {
                                        val angle = i * (Math.PI / 4.0) - p * 1.2
                                        val r = 35f + p * 95f
                                        drawCircle(Color(0xFFB9FFF0).copy(alpha = (1f - p) * 0.8f), 2.5f, Offset(center.x + kotlin.math.cos(angle).toFloat() * r, center.y + kotlin.math.sin(angle).toFloat() * r))
                                    }
                                }
                                else -> {
                                    for (i in 0 until 3) {
                                        val y = (i - 1) * 24f
                                        val offset = (1f - p) * 38f
                                        drawLine(glow.copy(alpha = (1f - p) * 0.95f), Offset(center.x - 88f + offset, center.y + 55f + y), Offset(center.x + 88f + offset, center.y - 55f + y), 4f - p * 2f, cap = StrokeCap.Round)
                                    }
                                }
                            }
                            // Particules de signature : chaque classe laisse une empreinte distincte après l'impact.
                            when (playerClass) {
                                "Mage" -> {
                                    for (i in 0 until 6) {
                                        val angle = i * (Math.PI / 3.0) + p * 2.8
                                        val orbit = 26f + p * 92f
                                        val point = Offset(center.x + kotlin.math.cos(angle).toFloat() * orbit, center.y + kotlin.math.sin(angle).toFloat() * orbit)
                                        drawCircle(Color(0xFFD8C5FF).copy(alpha = (1f - p) * 0.88f), 2.2f + (1f - p) * 1.8f, point)
                                        drawLine(glow.copy(alpha = (1f - p) * 0.28f), center, point, 1f)
                                    }
                                }
                                "Guerrier" -> {
                                    for (i in 0 until 12) {
                                        val angle = i * (Math.PI / 6.0) + 0.35
                                        val inner = 18f + p * 34f
                                        val outer = 38f + p * (92f + (i % 3) * 18f)
                                        drawLine(Color(0xFFFFD18A).copy(alpha = (1f - p) * 0.82f), Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner), Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer), if (i % 3 == 0) 2.8f else 1.5f, cap = StrokeCap.Round)
                                    }
                                }
                                "Chevalier de la mort" -> {
                                    for (i in 0 until 7) {
                                        val drift = p * (48f + (i % 3) * 17f)
                                        val x = center.x + (i - 3) * 15f + kotlin.math.sin(p * 5f + i) * 9f
                                        val y = center.y - drift
                                        drawCircle(Color(0xFF9AF5D7).copy(alpha = (1f - p) * 0.82f), 2.2f + (i % 2), Offset(x, y))
                                        drawCircle(glow.copy(alpha = (1f - p) * 0.22f), 5f + (i % 2) * 2f, Offset(x, y))
                                    }
                                }
                                else -> {
                                    for (i in 0 until 3) {
                                        val lane = (i - 1) * 19f
                                        val sweep = p * 125f
                                        drawLine(Color(0xFFE7F2FF).copy(alpha = (1f - p) * 0.9f), Offset(center.x - 72f + sweep, center.y + lane + 34f), Offset(center.x + 72f + sweep, center.y + lane - 34f), if (i == 1) 3.2f else 1.8f, cap = StrokeCap.Round)
                                    }
                                }
                            }
                        }
                    } else if (isPhaseShift) {
                        // Déferlement runique lors du changement de phase du gardien.
                        drawRect(color = glow.copy(alpha = (1f - p) * 0.12f), size = size)
                        for (ring in 0 until 3) {
                            drawCircle(
                                color = glow.copy(alpha = (1f - p) * (0.72f - ring * 0.14f)),
                                radius = 30f + p * (150f + ring * 42f),
                                center = center,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = if (ring == 0) 4f else 2f)
                            )
                        }
                        for (i in 0 until 12) {
                            val angle = i * (Math.PI / 6.0) + p.toDouble() * 0.45
                            val inner = 38f + p * 48f
                            val outer = 78f + p * 180f
                            drawLine(
                                color = glow.copy(alpha = (1f - p) * 0.9f),
                                start = Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner),
                                end = Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer),
                                strokeWidth = if (i % 3 == 0) 3.2f else 1.8f,
                                cap = StrokeCap.Round
                            )
                        }
                    } else if (isPower) {
                        drawCircle(
                            color = if (isAvatar) Color(0x99FFD27A) else Color(0x66A88AFF),
                            radius = 22f + p * 115f,
                            center = center,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
                        )
                        // Marques radiales du sceau.
                        for (i in 0 until 8) {
                            val angle = i * (Math.PI / 4.0)
                            val inner = 28f + p * 45f
                            val outer = 48f + p * 155f
                            drawLine(
                                color = glow.copy(alpha = (1f - p) * 0.8f),
                                start = Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner),
                                end = Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer),
                                strokeWidth = 2f
                            )
                        }
                    } else if (isParry) {
                        // Deux anneaux de garde matérialisent la parade.
                        drawCircle(color = glow.copy(alpha = (1f - p) * 0.65f), radius = 24f + p * 90f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 5f))
                        drawCircle(color = glow.copy(alpha = (1f - p) * 0.45f), radius = 38f + p * 135f, center = center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8f))
                        for (i in 0 until 12) {
                            val angle = i * (Math.PI / 6.0)
                            drawLine(color = glow.copy(alpha = (1f - p) * 0.8f), start = Offset(center.x + kotlin.math.cos(angle).toFloat() * 30f, center.y + kotlin.math.sin(angle).toFloat() * 30f), end = Offset(center.x + kotlin.math.cos(angle).toFloat() * (48f + p * 65f), center.y + kotlin.math.sin(angle).toFloat() * (48f + p * 65f)), strokeWidth = 2.2f, cap = StrokeCap.Round)
                        }
                    } else if (isDodge) {
                        // Traînées horizontales froides pour la ruée d'esquive.
                        for (i in 0 until 7) {
                            val y = center.y + (i - 3) * 13f
                            drawLine(color = glow.copy(alpha = (1f - p) * 0.7f), start = Offset(center.x - 25f - p * 145f, y), end = Offset(center.x + 25f + p * 145f, y - (i - 3) * 4f), strokeWidth = if (i == 3) 3f else 1.4f, cap = StrokeCap.Round)
                        }
                    } else {
                        // Éclats courts qui s'éloignent du point d'impact.
                        for (i in 0 until 14) {
                            val angle = i * (Math.PI / 7.0) + p.toDouble() * 0.8
                            val inner = 18f + p * 35f
                            val outer = inner + (1f - p) * (24f + (i % 4) * 8f)
                            drawLine(
                                color = glow.copy(alpha = (1f - p) * 0.95f),
                                start = Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner),
                                end = Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer),
                                strokeWidth = if (i % 3 == 0) 3f else 1.7f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            // Présence évolutive du boss : chaque métamorphose possède son propre rythme.
            val bossPresenceTransition = rememberInfiniteTransition(label = "boss_phase_presence")
            val bossPresencePulse by bossPresenceTransition.animateFloat(
                initialValue = 0.965f,
                targetValue = if (bossPhase == 3) 1.045f else 1.025f,
                animationSpec = infiniteRepeatable(
                    tween(if (bossPhase == 1) 1900 else if (bossPhase == 2) 1050 else 620),
                    RepeatMode.Reverse
                ),
                label = "boss_presence_pulse"
            )
            val bossPresenceColor = when (bossPhase) {
                1 -> Color(0xFFD8C39A)
                2 -> Color(0xFFFF8058)
                else -> Color(0xFFFFC45C)
            }

            // HUD directement superposé à l'arène.
            Column(
                Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xDD08090D), Color.Transparent)))
                    .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("AWAKENING  •  TERRES OUBLIÉES", color = Color(0xFFC6A77A), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.4.sp)
                        Text(if (selectedTower != null) "${selectedTower.name.uppercase()} • ÉTAGE $selectedTowerFloor / 12" else "SAISON ${seasonIndex + 1}  /  JOUR ${dayInSeason + 1}", color = Color(0xFFB7B0A5), fontSize = 9.sp)
                    }
                    Text(if (isBoss) "BOSS • RANG $rankLabel" else "RANG $rankLabel", color = Color(0xFFD59B82), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text(monsterName.uppercase(), color = Color(0xFFE5DED2), fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                if (isBoss) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            when (bossPhase) { 1 -> "PHASE I • ÉVEIL"; 2 -> "PHASE II • FUREUR"; else -> "PHASE III • APOCALYPSE" },
                            color = when (bossPhase) { 1 -> Color(0xFFC6A77A); 2 -> Color(0xFFFF8B59); else -> Color(0xFFFFD06B) },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(" ${((monsterMaxHp - monsterHp).toFloat() / monsterMaxHp * 100).toInt()}% DÉGÂTS", color = Color(0xFFB7B0A5), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (isBoss) {
                    Text(
                        bossFormName,
                        modifier = Modifier.graphicsLayer {
                            scaleX = bossPresencePulse
                            scaleY = bossPresencePulse
                            alpha = 0.88f + (bossPresencePulse - 0.965f) * 1.5f
                        },
                        color = bossPresenceColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(bossFormDescription, color = bossPresenceColor.copy(alpha = 0.82f), fontSize = 8.sp)
                    if (bossRepeatedActionCount > 0) {
                        val adaptationProgress = (bossRepeatedActionCount.toFloat() / bossImpactProfile.adaptationThreshold.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val adaptationLabel = when (bossImpactProfile.adaptationStyle) {
                            "EVADE" -> "MOBILITÉ • prépare une esquive"
                            "PUNISH" -> "RIPOSTE • prépare une punition"
                            "GUARD" -> "GARDE • renforce sa défense"
                            "INTERRUPT" -> "RUPTURE • cherche à interrompre"
                            else -> "OBSERVATION • analyse ton rythme"
                        }
                        Text(
                            "LECTURE TACTIQUE • $adaptationLabel",
                            color = Color(0xFFFFC875),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.45.sp
                        )
                        LinearProgressIndicator(
                            progress = { adaptationProgress },
                            modifier = Modifier.fillMaxWidth().height(3.dp),
                            color = Color(0xFFE6A64D),
                            trackColor = Color(0xFF49382A)
                        )
                        Text(
                            "MÉMOIRE ${"%.1f".format(java.util.Locale.US, bossPatternMemoryTimer[0])} s • ${bossRepeatedActionCount}/${bossImpactProfile.adaptationThreshold} actions répétées",
                            color = Color(0xFFC9B49A),
                            fontSize = 7.sp
                        )
                    }
                }
                Text(monsterCulture, color = Color(0xFFB7B0A5), fontSize = 10.sp)
                Text("ENNEMI", color = Color(0xFFD58D80), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { (monsterHp.toFloat() / monsterMaxHp).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(7.dp), color = if (isBoss && bossPhase == 3) Color(0xFFFFB84D) else if (isBoss && bossPhase == 2) Color(0xFFFF7048) else Color(0xFF9D3D36), trackColor = Color(0xFF392B32))
                if (selectedTower != null) {
                    Text("ÉTAGE $towerFloorRank / 12 • MENACE +${((towerDamageMultiplier - 1f) * 100).toInt()} % • VITALITÉ $monsterMaxHp", color = Color(0xFFE0BD83), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    Text("AFFIXE : $towerAffixName • $towerAffixDescription", color = when (towerAffixIndex) { 0 -> Color(0xFF9FC7E8); 1 -> Color(0xFFFF8B68); 2 -> Color(0xFFC9A7F2); else -> Color(0xFFE7CB83) }, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    Text("POUVOIR DIVIN : $monsterName • $deitySignatureName", color = Color(0xFFD8B6FF), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    Text("PANTHÉON : $divineSealCount/12 • +${(divineSealDamageBonus(divineSeals) * 100).toInt()} % dégâts • +$divineVitalityBonus PV • -${(divineSealGuardBonus(divineSeals) * 100).toInt()} % dégâts subis", color = Color(0xFFE0C8F5), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    Text(if (divineUltimateUnlocked) "ULTIME : $divineUltimateName • ${if (divineUltimateUsed) "UTILISÉ" else "PRÊT"}" else "ULTIME DIVIN : ${3 - divineSealCount} sceau(x) restant(s) avant déblocage", color = Color(0xFFD8B6FF), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    Text(if (mythicMusicEnabled) "MÉLODIE SACRÉE • $monsterName" else "BANDE-SON MYTHIQUE DÉSACTIVÉE", color = Color(0xFFB7C7D9), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    Text(if (deityAscended) "ASCENSION DIVINE • pouvoir renforcé de 50 %" else deitySignatureDescription, color = if (deityAscended) Color(0xFFFFD166) else Color(0xFFC7BED8), fontSize = 7.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$classSigil  ${playerClass.uppercase()}  •  NIVEAU ${playerXp / 500 + 1}", color = classAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("${activeSpecializationTitle} • ${when (selectedSpecializationAttribute) { "FORCE" -> "+${physicalTier * 2}% dégâts"; "ENDURANCE" -> "+$physicalVitalityBonus PV max"; else -> "+${String.format(java.util.Locale.US, "%.2f", physicalDodgeBonus)} m esquive" }}", color = Color(0xFFD8C5A3), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    Text("$heroHp / $heroMaxHp", color = Color(0xFFE0D6C7), fontSize = 9.sp)
                }
                val arenaEquippedSkill = skills.firstOrNull { it.first == selectedSkillName }
                val arenaSkillSynergy = when {
                    selectedSpecializationAttribute == "FORCE" && selectedSkillName in setOf("Projectile astral", "Brise-armure", "Moisson funeste", "Exécution") -> "+${(physicalTier * 3.5f).toInt()} % FORCE"
                    selectedSpecializationAttribute == "ENDURANCE" && selectedSkillName in setOf("Voile prismatique", "Garde du rempart", "Sang maudit", "Marée des âmes") -> "+${(physicalTier * 2.5f).toInt()} % ENDURANCE"
                    selectedSpecializationAttribute == "MOBILITÉ" && selectedSkillName in setOf("Nova stellaire", "Colère du titan", "Pas de l'ombre", "Spectre légendaire") -> "+${(physicalTier * 3f).toInt()} % MOBILITÉ"
                    else -> ""
                }
                Row(
                    Modifier.fillMaxWidth()
                        .background(classAccent.copy(alpha = 0.09f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✦ ${arenaEquippedSkill?.first ?: "AUCUNE COMPÉTENCE"}", color = classAccent, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    Text(if (arenaSkillSynergy.isNotBlank()) "SYNERGIE $arenaSkillSynergy" else "COMPÉTENCE ÉQUIPÉE", color = Color(0xFFD8C5A3), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(progress = { (heroHp.toFloat() / heroMaxHp).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(6.dp), color = classAccent, trackColor = Color(0xFF303A32))
                if (selectedSkillName.isNotBlank()) {
                    Text(
                        lastSkillActivation,
                        modifier = Modifier.fillMaxWidth()
                            .background(classAccent.copy(alpha = 0.10f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                        color = classAccent,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                    if (skillActivationHistory.size > 1) {
                        Column(
                            Modifier.fillMaxWidth().padding(start = 2.dp, top = 3.dp, bottom = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("JOURNAL TACTIQUE • ACTIVATIONS RÉCENTES", color = Color(0xFF9A9DA5), fontSize = 6.sp, fontWeight = FontWeight.Black, letterSpacing = 0.45.sp)
                                Text("${skillActivationHistory.size - 1} ENREGISTRÉE(S)", color = classAccent.copy(alpha = 0.82f), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                            }
                            skillActivationHistory.drop(1).forEachIndexed { index, entry ->
                                Row(
                                    Modifier.fillMaxWidth()
                                        .background(Color(0x331A2029), RoundedCornerShape(5.dp))
                                        .border(0.5.dp, classAccent.copy(alpha = 0.18f), RoundedCornerShape(5.dp))
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("${index + 2}", color = classAccent.copy(alpha = 0.82f), fontSize = 7.sp, fontWeight = FontWeight.Black)
                                    Text(entry, modifier = Modifier.weight(1f), color = Color(0xFFB8BEC8), fontSize = 7.sp, maxLines = 2)
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("VIGUEUR • ACTIONS DE COMBAT", color = Color(0xFF9BD8C2), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    Text("$heroStamina / $heroMaxStamina", color = Color(0xFFD4E8DE), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(progress = { (heroStamina.toFloat() / heroMaxStamina).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(5.dp), color = Color(0xFF65C99A), trackColor = Color(0xFF263B35))
                TextButton(onClick = { showSkillTree = !showSkillTree }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(if (showSkillTree) "FERMER LES COMPÉTENCES" else "VOIR L’ARBRE DE COMPÉTENCES", color = classAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text(if (playerXp >= 6000) "ÉVEIL ULTIME ACTIF • ${when (playerClass) { "Mage" -> "NOVA STELLAIRE"; "Guerrier" -> "AVATAR DE GUERRE"; "Chevalier de la mort" -> "ROI DES DAMNÉS"; "Voleur" -> "SPECTRE LÉGENDAIRE"; else -> "POUVOIR ÉVEILLÉ" }}" else "ÉVEIL ULTIME : 6 000 XP", color = classAccent, fontSize = 9.sp, fontWeight = FontWeight.Black)
                Text("COMMANDES  •  JOYSTICK : DÉPLACER   •   ATTAQUER : FRAPPER", color = Color(0xFFE0D6C7), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("GARDER : PARRER   •   ESQUIVE : ÉVITER   •   ✦ POUVOIR : 500 XP", color = Color(0xFFB7B0A5), fontSize = 8.sp)
            }

            if (isBoss && monsterHp > 0 && heroHp > 0) {
                FilledTonalButton(
                    onClick = { bossTargetLocked = !bossTargetLocked },
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 20.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (bossTargetLocked) Color(0xFF6D3C22) else Color(0xCC202B3A),
                        contentColor = if (bossTargetLocked) Color(0xFFFFD18A) else Color(0xFFE0D6C7)
                    )
                ) { Text(if (bossTargetLocked) "◎ CIBLE VERROUILLÉE" else "◎ CIBLER ${monsterName.uppercase()}", fontSize = 9.sp, fontWeight = FontWeight.Black) }
            }

            // Indicateur de combo placé au centre bas, à distance des commandes tactiles.
            if (comboCount >= 2 && monsterHp > 0 && heroHp > 0) {
                Row(
                    Modifier.align(Alignment.BottomCenter).padding(bottom = 154.dp)
                        .background(classAccent.copy(alpha = 0.20f), RoundedCornerShape(12.dp))
                        .border(1.dp, classAccent.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("✦", color = classAccent, fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Column {
                        Text("COMBO x$comboCount", color = classAccent, fontSize = 13.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("+${(comboCount - 1) * 7}% DÉGÂTS • ENCHAÎNEMENT ACTIF", color = Color(0xFFE0D6C7), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // La faille mythique devient lisible : durée restante et bonus réellement actif.
            if (enemyMarkedTimer[0] > 0f && monsterHp > 0 && heroHp > 0) {
                val markRemaining = enemyMarkedTimer[0].coerceIn(0f, 5f)
                Row(
                    Modifier.align(Alignment.TopCenter).padding(top = 112.dp)
                        .background(Color(0xE52B1730), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE58BCE), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("✧", color = Color(0xFFFFA7E7), fontSize = 19.sp, fontWeight = FontWeight.Black)
                    Column(Modifier.width(150.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("FAILLE MYTHIQUE • +22 %", color = Color(0xFFFFC4ED), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.7.sp)
                        LinearProgressIndicator(
                            progress = { (markRemaining / 5f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(5.dp),
                            color = Color(0xFFE58BCE),
                            trackColor = Color(0xFF553044)
                        )
                        Text("FRAPPE MAINTENANT • ${"%.1f".format(java.util.Locale.US, markRemaining)} s", color = Color(0xFFF3D6E9), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Avertissement distinct pour les zones dangereuses du sanctuaire.
            if (isBoss && (bossHazardWarning || bossHazardActive)) {
                Row(
                    Modifier.align(Alignment.TopCenter).padding(top = 194.dp)
                        .background(Color(0xE52B1B26), RoundedCornerShape(10.dp))
                        .border(1.dp, arenaPalette[2].copy(alpha = 0.9f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(if (bossHazardActive) "✹" else "⚠", color = arenaPalette[2], fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Column {
                        Text(if (bossHazardActive) "DÉFLAGRATION !" else "ZONE INSTABLE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text(if (bossHazardActive) "ÉLOIGNE-TOI DU SCEAU" else "DÉPLACE-TOI IMMÉDIATEMENT", color = Color(0xFFFFD8C8), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Signal de danger immédiatement lisible pendant la télégraphie ennemie.
            if (enemyAttackActive && enemyAttackImpact == 0) {
                Row(
                    Modifier.align(Alignment.TopCenter).padding(top = 154.dp)
                        .background(Color(0xDD741F25), RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFFE7A18D), RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text("⚠", color = Color(0xFFFFD1B8), fontSize = 17.sp, fontWeight = FontWeight.Black)
                    Column {
                        Text("ATTAQUE IMMINENTE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        Text("PARE OU ESQUIVE", color = Color(0xFFFFD8C8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (showSkillTree) {
                Column(
                    Modifier.align(Alignment.Center).fillMaxWidth(0.86f)
                        .background(Color(0xF20D1017), RoundedCornerShape(18.dp))
                        .border(1.dp, classAccent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("ARBRE DU ${playerClass.uppercase()}", color = Color(0xFFD5B47D), fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text("Progression liée à ton expérience • ${playerXp} XP", color = Color(0xFFB7B0A5), fontSize = 10.sp)
                    val nextSkillUnlock = skills.firstOrNull { playerXp < it.second }
                    if (nextSkillUnlock != null) {
                        val previousSkillThreshold = skills.lastOrNull { playerXp >= it.second }?.second ?: 0
                        val unlockRange = (nextSkillUnlock.second - previousSkillThreshold).coerceAtLeast(1)
                        val unlockProgress = ((playerXp - previousSkillThreshold).toFloat() / unlockRange).coerceIn(0f, 1f)
                        Text("PROCHAIN DÉBLOCAGE : ${nextSkillUnlock.first} • encore ${nextSkillUnlock.second - playerXp} XP", color = Color(0xFFFFD18A), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        Box(Modifier.fillMaxWidth().height(5.dp).background(Color(0xFF30343D), RoundedCornerShape(8.dp))) {
                            Box(Modifier.fillMaxWidth(unlockProgress).fillMaxHeight().background(classAccent, RoundedCornerShape(8.dp)))
                        }
                    } else {
                        Text("ARBRE MAÎTRISÉ • toutes les compétences de cette classe sont débloquées", color = Color(0xFF9BC49A), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                    Text("SPÉCIALISATION ACTIVE : $activeSpecializationTitle", color = classAccent, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Text("COMPÉTENCE ÉQUIPÉE : ${selectedSkillName.ifBlank { "Aucune — choisis une compétence débloquée" }}", color = Color(0xFFD5B47D), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    val equippedSkillDetails = skills.firstOrNull { it.first == selectedSkillName }
                    if (equippedSkillDetails != null) {
                        Column(
                            Modifier.fillMaxWidth()
                                .background(classAccent.copy(alpha = 0.10f), RoundedCornerShape(9.dp))
                                .border(1.dp, classAccent.copy(alpha = 0.30f), RoundedCornerShape(9.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text("EFFET DE LA COMPÉTENCE ÉQUIPÉE", color = classAccent, fontSize = 8.sp, fontWeight = FontWeight.Black)
                            Text(equippedSkillDetails.first, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(equippedSkillDetails.third, color = Color(0xFFD0D5DC), fontSize = 8.sp)
                        }
                    } else {
                        Text("Équipe une compétence débloquée pour afficher ici son effet en combat.", color = Color(0xFF89909A), fontSize = 8.sp)
                    }
                    Text("Choisis une voie. Son bonus agit réellement pendant le combat ; chaque classe conserve son propre choix.", color = Color(0xFFB7B0A5), fontSize = 9.sp)
                    val equippedSkillSynergy = when {
                        selectedSpecializationAttribute == "FORCE" && selectedSkillName in setOf("Projectile astral", "Brise-armure", "Moisson funeste", "Exécution") -> "FORCE • +${(physicalTier * 3.5f).toInt()} % de dégâts sur cette compétence"
                        selectedSpecializationAttribute == "ENDURANCE" && selectedSkillName in setOf("Voile prismatique", "Garde du rempart", "Sang maudit", "Marée des âmes") -> "ENDURANCE • +${(physicalTier * 2.5f).toInt()} % de dégâts sur cette compétence"
                        selectedSpecializationAttribute == "MOBILITÉ" && selectedSkillName in setOf("Nova stellaire", "Colère du titan", "Pas de l'ombre", "Spectre légendaire") -> "MOBILITÉ • +${(physicalTier * 3f).toInt()} % de dégâts sur cette compétence"
                        else -> ""
                    }
                    if (equippedSkillSynergy.isNotBlank()) {
                        Text("SYNERGIE ACTIVE : $equippedSkillSynergy", color = Color(0xFF9BC49A), fontSize = 8.sp, fontWeight = FontWeight.Black)
                    } else {
                        Text("Aucune synergie directe pour cette combinaison : équipe une compétence adaptée à ta voie.", color = Color(0xFF89909A), fontSize = 8.sp)
                    }
                    Text(
                        when (selectedSpecializationAttribute) {
                            "FORCE" -> "CAPACITÉ AVANCÉE : le pouvoir actif gagne +6 % de dégâts par rang de voie."
                            "ENDURANCE" -> "CAPACITÉ AVANCÉE : le pouvoir actif restaure 2,5 % des PV max par rang."
                            else -> "CAPACITÉ AVANCÉE : le pouvoir gagne 0,25 m de portée et ralentit la cible par rang."
                        },
                        color = classAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("FORCE", "ENDURANCE", "MOBILITÉ").forEach { path ->
                            val pathScore = when (path) { "FORCE" -> physicalStrength; "ENDURANCE" -> physicalEndurance; else -> physicalMobility }
                            val pathSelected = selectedSpecializationAttribute == path
                            TextButton(
                                onClick = { selectedSpecializationAttribute = path },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 3.dp, vertical = 4.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(if (pathSelected) "◆ $path" else path, color = if (pathSelected) classAccent else Color(0xFFB7B0A5), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                    Text("$pathScore / 99", color = if (pathSelected) Color.White else Color(0xFF89909A), fontSize = 7.sp)
                                }
                            }
                        }
                    }
                    skills.forEachIndexed { index, skill ->
                        val unlocked = playerXp >= skill.second
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (unlocked) Color(0x332D493A) else Color(0x221F242D), RoundedCornerShape(9.dp))
                                .padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${index + 1}", color = Color(0xFFD5B47D), fontSize = 12.sp, fontWeight = FontWeight.Black)
                                Text(if (unlocked) "●" else "○", color = if (unlocked) Color(0xFF9BC49A) else Color(0xFF89909A), fontSize = 9.sp)
                            }
                            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                                Text(skill.first, color = if (unlocked) Color.White else Color(0xFF89909A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(skill.third, color = if (unlocked) Color(0xFFC9D2C9) else Color(0xFF777F89), fontSize = 8.sp)
                                Text(if (unlocked) "DÉBLOQUÉ" else "PALIER : ${skill.second} XP", color = if (unlocked) Color(0xFF9BC49A) else Color(0xFF89909A), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            if (unlocked) {
                                TextButton(
                                    onClick = {
                                        selectedSkillName = skill.first
                                        skillPreferences.edit().putString("equipped_skill_$playerClass", skill.first).apply()
                                    },
                                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(if (selectedSkillName == skill.first) "ÉQUIPÉE" else "ÉQUIPER", color = if (selectedSkillName == skill.first) classAccent else Color(0xFFD5B47D), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                }
                            } else {
                                Text("🔒", color = Color(0xFF89909A), fontSize = 13.sp)
                            }
                        }
                    }
                    Divider(color = Color(0x553F4651))
                    Text("CLASSE : ${playerClass.uppercase()}", color = Color(0xFFD5B47D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("ÉQUIPEMENT : $classWeapon • progression : $weapon", color = Color(0xFFE0D6C7), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("PALIER $gearTier / 5  •  $gearLabel", color = Color(0xFFD5B47D), fontSize = 9.sp)
                    TextButton(onClick = { showSkillTree = false }, modifier = Modifier.align(Alignment.End)) { Text("REPRENDRE LE COMBAT") }
                }
            }

            if (!selectedModelAssetExists || modelLoadTimedOut) {
                Text(
                    if (!selectedModelAssetExists) "MODÈLE INTROUVABLE : $bossModelPath"
                    else "ÉCHEC DU CHARGEMENT 3D : $monsterName",
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 54.dp, start = 16.dp, end = 16.dp)
                        .background(Color(0xDD481F25), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 9.dp),
                    color = Color(0xFFFFD8D8), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            } else if (enemyModel == null) {
                Text(
                    "CHARGEMENT DU MODÈLE : $monsterName",
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 54.dp)
                        .background(Color(0xAA111923), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                    color = Color(0xFFE5DED2), fontSize = 10.sp, fontWeight = FontWeight.SemiBold
                )
            }

            if (combatLog.isNotBlank()) {
                Text(combatLog, modifier = Modifier.align(Alignment.Center).padding(horizontal = 70.dp)
                    .background(Color(0x990A0B0E), RoundedCornerShape(10.dp)).padding(9.dp),
                    color = Color(0xFFE5DED2), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            // Joystick analogique tactile : le déplacement pilote la position du héros dans l'arène.
            Box(
                Modifier.align(Alignment.BottomStart).padding(start = 22.dp, bottom = 28.dp)
                    .size(124.dp).background(Color(0x663B3A39), CircleShape)
                    .pointerInput(day) {
                        detectDragGestures(
                            onDragEnd = { joystickVector = Offset.Zero },
                            onDragCancel = { joystickVector = Offset.Zero },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val next = joystickVector + Offset(dragAmount.x / 44f, dragAmount.y / 44f)
                                val length = kotlin.math.sqrt(next.x * next.x + next.y * next.y).coerceAtLeast(1f)
                                joystickVector = Offset(next.x / length, next.y / length)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier.offset(x = (joystickVector.x * 32f).dp, y = (joystickVector.y * 32f).dp)
                        .size(54.dp).background(Color(0x99C6A77A), CircleShape)
                )
                Text("MOVE", color = Color(0xFFE8DDC9), fontSize = 9.sp, fontWeight = FontWeight.Black)
            }

            Column(
                Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (selectedTower != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        deityAbilities.forEachIndexed { index, ability ->
                            val remaining = ((mythicAbilityCooldowns.getOrNull(index) ?: 0L) - cooldownClock).coerceAtLeast(0L)
                            val seconds = ((remaining + 999L) / 1000L).toInt()
                            FilledTonalButton(
                                onClick = { strike("Pouvoir mythique $index") },
                                enabled = monsterHp > 0 && heroHp > 0 && chosenAction == "Exploration" &&
                                    heroStamina >= ability.energyCost && remaining == 0L,
                                modifier = Modifier.weight(1f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 3.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (remaining > 0L) Color(0xFF252A35) else Color(0xFF49366B),
                                    contentColor = Color(0xFFE9D9FF)
                                )
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(ability.name.take(17).uppercase(), fontSize = 7.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                    Text(if (remaining > 0L) "${seconds}s" else "${ability.energyCost} ÉNERGIE", fontSize = 7.sp)
                                }
                            }
                        }
                    }
                }
                if (divineUltimateUnlocked) {
                    FilledTonalButton(
                        onClick = { strike("Ultime divin") },
                        enabled = monsterHp > 0 && heroHp > 0 && chosenAction == "Exploration" && !divineUltimateUsed,
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF5A347A), contentColor = Color(0xFFF0D7FF)),
                        modifier = Modifier.width(224.dp)
                    ) { Text(if (divineUltimateUsed) "ULTIME LIBÉRÉ" else "✦ $divineUltimateName", fontSize = 9.sp, fontWeight = FontWeight.Black) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                    FilledTonalButton(onClick = { strike("Pouvoir") }, enabled = monsterHp > 0 && heroHp > 0 && chosenAction == "Exploration" && playerXp >= 500, colors = ButtonDefaults.filledTonalButtonColors(containerColor = classAccent.copy(alpha = 0.24f), contentColor = classAccent)) { Text(if (playerXp >= 6000) "$classSigil ULTIME" else if (playerXp >= 500) "$classSigil $classPowerName" else "$classSigil 500 XP", fontSize = 8.sp, fontWeight = FontWeight.Bold) }
                    FilledTonalButton(onClick = { strike("Attaque lourde") }, enabled = monsterHp > 0 && heroHp > 0 && chosenAction == "Exploration" && heroStamina >= 26, colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0xFF70412F), contentColor = Color(0xFFFFD6B0))) { Text("LOURDE", fontSize = 9.sp) }
                    FilledTonalButton(onClick = { strike("Parade") }, enabled = monsterHp > 0 && heroHp > 0 && chosenAction == "Exploration") { Text("GARDER", fontSize = 9.sp) }
                    FilledTonalButton(onClick = { strike("Esquive") }, enabled = monsterHp > 0 && heroHp > 0 && chosenAction == "Exploration") { Text("ESQUIVE", fontSize = 9.sp) }
                }
                FilledTonalButton(
                    onClick = { strike("Attaque") },
                    enabled = monsterHp > 0 && heroHp > 0 && chosenAction == "Exploration",
                    modifier = Modifier.size(width = 164.dp, height = 58.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = classAccent.copy(alpha = 0.30f), contentColor = classAccent)
                ) { Text("ATTAQUER", fontWeight = FontWeight.Black, letterSpacing = 1.sp) }
            }

            AnimatedVisibility(
                visible = showBossIntro && isBoss && monsterHp > 0 && heroHp > 0,
                enter = fadeIn(animationSpec = tween(durationMillis = 450)) +
                    scaleIn(initialScale = 0.88f, animationSpec = tween(durationMillis = 550))
            ) {
                val bossIntroTransition = rememberInfiniteTransition(label = "boss_intro_aura")
                val bossSigilPulse by bossIntroTransition.animateFloat(
                    initialValue = 0.94f, targetValue = 1.06f,
                    animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                    label = "boss_sigil_pulse"
                )
                Box(
                    Modifier.align(Alignment.Center).fillMaxWidth(0.90f)
                        .background(Color(0xF20A0D16), RoundedCornerShape(24.dp))
                        .border(1.5.dp, arenaPalette[1].copy(alpha = 0.88f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 22.dp, vertical = 26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Text(if (selectedTower != null) "CONVOCATION DU PANTHÉON" else "UNE MENACE ÉMERGE", color = arenaPalette[1], fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Box(
                            Modifier.size(76.dp * bossSigilPulse)
                                .background(arenaPalette[1].copy(alpha = 0.13f + (bossSigilPulse - 0.94f) * 0.55f), CircleShape)
                                .border(1.dp, arenaPalette[1].copy(alpha = 0.65f + (bossSigilPulse - 0.94f) * 2.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(monsterSymbol, fontSize = 43.sp)
                        }
                        Text(monsterName.uppercase(), color = Color(0xFFF4E8D2), fontSize = 23.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp, textAlign = TextAlign.Center)
                        Text(monsterCulture.uppercase(), color = Color(0xFFB7B0A5), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp, textAlign = TextAlign.Center)
                        if (selectedTower != null) {
                            Text(selectedTower.name.uppercase(), color = arenaPalette[1], fontSize = 10.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
                            Text("ÉPREUVE $selectedTowerFloor / 12", color = Color(0xFFD8C5A3), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text("LE COMBAT MYTHIQUE COMMENCE", color = Color(0xFFFFD18A), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.1.sp, textAlign = TextAlign.Center)
                        Text("Prépare-toi à affronter sa puissance.", color = Color(0xFFB7B0A5), fontSize = 10.sp, textAlign = TextAlign.Center)
                    }
                }
            }

            if (monsterHp <= 0 || heroHp <= 0) {
                Column(
                    Modifier.align(Alignment.Center).background(Color(0xF20A0B0E), RoundedCornerShape(18.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(if (monsterHp <= 0) "VICTOIRE" else "VOUS ÊTES TOMBÉ", color = Color(0xFFD5B47D), fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Text(if (monsterHp <= 0) "$monsterName vaincu" else "Le gardien demeure dans l'arène.", color = Color.White, fontSize = 12.sp)
                    if (monsterHp <= 0) {
                        FilledTonalButton(onClick = {
                            val relic = if (isBoss) when (arenaTheme) {
                                "egypt" -> "Cœur solaire d'Amon"
                                "east_asian" -> "Perle du dragon céleste"
                                "nordic", "arctic" -> "Rune éternelle d'Yggdrasil"
                                "celtic" -> "Serment des anciens menhirs"
                                "mesoamerican" -> "Disque du soleil jaguar"
                                "ancient_east" -> "Sceau astral de Babylone"
                                "indian" -> "Lotus immortel de Vishnu"
                                "tropical" -> "Écaille sacrée du Bakunawa"
                                "african" -> "Masque ancestral des esprits"
                                "classical" -> "Lauriers d'or de l'Olympe"
                                else -> "Fragment du cœur abyssal"
                            } else ""
                            onVictory(reward, relic, if (isBoss) monsterName else "")
                        }) { Text(if (isBoss) "RÉCUPÉRER LE BUTIN MYTHIQUE • +$reward XP" else "RÉCUPÉRER LE BUTIN • +$reward XP") }
                    } else {
                        FilledTonalButton(onClick = {
                            heroHp = heroMaxHp
                            monsterHp = monsterMaxHp
                            worldPosition[0] = -1.45f
                            worldPosition[1] = 0.55f
                            enemyPosition[0] = 1.45f
                            enemyPosition[1] = -0.85f
                            enemyKnockback[0] = 0f
                            enemyKnockback[1] = 0f
                            movementVelocity[0] = 0f
                            movementVelocity[1] = 0f
                            combatBonus = 0
                            combatLog = "Tu te relèves. Le combat reprend."
                        }) { Text("SE RELEVER") }
                    }
                }
            }
        }
    }

}
