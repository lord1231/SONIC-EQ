package com.soniceq.audiotest

import android.media.audiofx.AudioEffect
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.os.Build

/**
 * Diagnostic only: probes whether this device exposes legacy global-mix effects.
 * Session 0 is deprecated by Android; this class never leaves an effect enabled.
 */
object GlobalAudioEffectProbe {
    data class Result(
        val equalizerDescriptorFound: Boolean,
        val bassBoostDescriptorFound: Boolean,
        val equalizerSessionZeroCreated: Boolean,
        val bassBoostSessionZeroCreated: Boolean,
        val notes: List<String>
    ) {
        fun summary(): String = buildString {
            appendLine("System-wide audio effect probe")
            appendLine("Android API: $api")
            appendLine("Equalizer effect advertised: $equalizerDescriptorFound")
            appendLine("BassBoost effect advertised: $bassBoostDescriptorFound")
            appendLine("Equalizer session-0 probe: $equalizerSessionZeroCreated")
            appendLine("BassBoost session-0 probe: $bassBoostSessionZeroCreated")
            notes.forEach { appendLine(it) }
            append("Note: session 0 is deprecated; successful creation does not guarantee other apps' audio is processed.")
        }
    }

    private val api: Int get() = Build.VERSION.SDK_INT

    fun run(): Result {
        val descriptors = try {
            AudioEffect.queryEffects()?.toList().orEmpty()
        } catch (t: Throwable) {
            emptyList()
        }
        val eqFound = descriptors.any { it.type == AudioEffect.EFFECT_TYPE_EQUALIZER }
        val bassFound = descriptors.any { it.type == AudioEffect.EFFECT_TYPE_BASS_BOOST }
        val notes = mutableListOf<String>()
        val eqCreated = probeEqualizer(notes)
        val bassCreated = probeBassBoost(notes)
        return Result(eqFound, bassFound, eqCreated, bassCreated, notes)
    }

    private fun probeEqualizer(notes: MutableList<String>): Boolean {
        var effect: Equalizer? = null
        return try {
            effect = Equalizer(0, 0)
            val available = effect.numberOfBands > 0
            notes += "Equalizer bands: ${effect.numberOfBands}"
            available
        } catch (t: Throwable) {
            notes += "Equalizer probe unavailable: ${t.javaClass.simpleName}: ${t.message.orEmpty()}"
            false
        } finally {
            try { effect?.enabled = false } catch (_: Throwable) { }
            try { effect?.release() } catch (_: Throwable) { }
        }
    }

    private fun probeBassBoost(notes: MutableList<String>): Boolean {
        var effect: BassBoost? = null
        return try {
            effect = BassBoost(0, 0)
            val supported = effect.strengthSupported
            notes += "BassBoost strength supported: $supported"
            supported
        } catch (t: Throwable) {
            notes += "BassBoost probe unavailable: ${t.javaClass.simpleName}: ${t.message.orEmpty()}"
            false
        } finally {
            try { effect?.enabled = false } catch (_: Throwable) { }
            try { effect?.release() } catch (_: Throwable) { }
        }
    }
}
