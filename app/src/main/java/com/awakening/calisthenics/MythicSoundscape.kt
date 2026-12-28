package com.awakening.calisthenics

/** Composition procédurale originale et déterministe pour chaque divinité. */
internal object MythicSoundscape {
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
