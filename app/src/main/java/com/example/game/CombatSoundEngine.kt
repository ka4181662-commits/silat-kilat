package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class CombatSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050
    @Volatile
    var enabled: Boolean = true

    private val buffers: Map<CombatSoundEvent, ShortArray> by lazy {
        mapOf(
            CombatSoundEvent.LIGHT_HIT to generateImpact(0.11f, 190f, 55f, 0.55f, 0.72f),
            CombatSoundEvent.HEAVY_HIT to generateImpact(0.19f, 140f, 34f, 0.75f, 0.92f),
            CombatSoundEvent.BLOCK to generateMetallicClang(0.14f, 640f, 0.65f),
            CombatSoundEvent.WHOOSH to generateWhoosh(0.13f, 0.35f),
            CombatSoundEvent.SPECIAL_FIRE to generateFireBurst(0.32f, 0.78f),
            CombatSoundEvent.SPECIAL_WIND to generateWindSlash(0.28f, 0.68f),
            CombatSoundEvent.SPECIAL_LIGHTNING to generateLightningCrack(0.26f, 0.80f),
            CombatSoundEvent.SPECIAL_EARTH to generateEarthSlam(0.36f, 0.88f),
            CombatSoundEvent.ULTIMATE_ROAR to generateUltimateRoar(0.58f, 0.92f),
            CombatSoundEvent.ROUND_GONG to generateGong(0.75f, 138f, 0.78f),
            CombatSoundEvent.KO_CHIME to generateGong(0.95f, 92f, 0.88f)
        )
    }

    fun play(event: CombatSoundEvent) {
        if (!enabled) return
        val pcm = buffers[event] ?: return
        scope.launch {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(pcm.size * 2)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun generateImpact(duration: Float, fStart: Float, fEnd: Float, noiseMix: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = fStart + (fEnd - fStart) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-t * 9.5)
            val tone = sin(phase)
            val noise = Random.nextFloat() * 2f - 1f
            val sample = ((tone * (1f - noiseMix) + noise * noiseMix) * env * gain).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateMetallicClang(duration: Float, baseFreq: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val norm = i.toFloat() / count
            val env = exp(-norm * 10.0)
            val wave = sin(2.0 * PI * baseFreq * t) * 0.55 +
                sin(2.0 * PI * baseFreq * 1.49 * t) * 0.3 +
                sin(2.0 * PI * baseFreq * 2.71 * t) * 0.15
            val sample = (wave * env * gain).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateWhoosh(duration: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var prev = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = sin(PI * t)
            val raw = Random.nextFloat() * 2f - 1f
            prev = prev * 0.68f + raw * 0.32f
            val sample = (prev * env * gain * 1.4).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateFireBurst(duration: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var prev = 0f
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = exp(-t * 4.2) * (1.0 - exp(-t * 40.0))
            val raw = Random.nextFloat() * 2f - 1f
            prev = prev * 0.78f + raw * 0.22f
            val freq = 160f - 90f * t
            phase += 2.0 * PI * freq / sampleRate
            val sample = ((prev * 0.72 + sin(phase) * 0.28) * env * gain * 1.5).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateWindSlash(duration: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        var prev = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = sin(PI * t.toDouble()).let { it * it }
            val freq = 920f - 620f * t
            phase += 2.0 * PI * freq / sampleRate
            val raw = Random.nextFloat() * 2f - 1f
            prev = prev * 0.45f + raw * 0.55f
            val sample = ((sin(phase) * 0.35 + prev * 0.65) * env * gain).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateLightningCrack(duration: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = exp(-t * 6.5)
            val freq = 1800f - 1450f * t + sin(t * 90f) * 280f
            phase += 2.0 * PI * freq / sampleRate
            val noise = (Random.nextFloat() * 2f - 1f) * (if (t < 0.25f) 1f else 0.4f)
            val sample = ((sin(phase) * 0.4 + noise * 0.6) * env * gain).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateEarthSlam(duration: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        var prev = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = exp(-t * 5.0)
            val freq = 95f - 58f * t
            phase += 2.0 * PI * freq / sampleRate
            val raw = Random.nextFloat() * 2f - 1f
            prev = prev * 0.84f + raw * 0.16f
            val sample = ((sin(phase) * 0.65 + prev * 0.35) * env * gain).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateUltimateRoar(duration: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase1 = 0.0
        var phase2 = 0.0
        var prev = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val env = (1.0 - exp(-t * 25.0)) * exp(-t * 2.8)
            val f1 = 110f + 130f * (1f - t)
            val f2 = 55f + 40f * sin(t * 14f)
            phase1 += 2.0 * PI * f1 / sampleRate
            phase2 += 2.0 * PI * f2 / sampleRate
            val raw = Random.nextFloat() * 2f - 1f
            prev = prev * 0.72f + raw * 0.28f
            val wave = sin(phase1) * 0.35 + sin(phase2) * 0.35 + prev * 0.4
            val sample = (wave * env * gain).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateGong(duration: Float, baseFreq: Float, gain: Float): ShortArray {
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val norm = i.toFloat() / count
            val env = exp(-norm * 3.1)
            val wave = sin(2.0 * PI * baseFreq * t) * 0.55 +
                sin(2.0 * PI * baseFreq * 1.51 * t) * 0.22 +
                sin(2.0 * PI * baseFreq * 2.03 * t) * 0.14 +
                sin(2.0 * PI * baseFreq * 2.74 * t) * 0.09
            val sample = (wave * env * gain).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
