package com.example.util

import android.media.AudioManager
import android.media.ToneGenerator

enum class SoundCue { OK, WARN, POP }

class SoundEffects {
    private var generator: ToneGenerator? = null

    private fun ensureGenerator(): ToneGenerator? {
        if (generator == null) {
            generator = runCatching {
                ToneGenerator(AudioManager.STREAM_MUSIC, 45)
            }.getOrNull()
        }
        return generator
    }

    fun play(cue: SoundCue, enabled: Boolean) {
        if (!enabled) return
        runCatching {
            val tone = when (cue) {
                SoundCue.OK -> ToneGenerator.TONE_PROP_ACK
                SoundCue.WARN -> ToneGenerator.TONE_PROP_NACK
                SoundCue.POP -> ToneGenerator.TONE_PROP_BEEP
            }
            val duration = when (cue) {
                SoundCue.OK -> 140
                SoundCue.WARN -> 170
                SoundCue.POP -> 75
            }
            ensureGenerator()?.startTone(tone, duration)
        }
    }

    fun release() {
        runCatching { generator?.release() }
        generator = null
    }
}
