package com.vraudiowebview.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Plays a short looping melody generated in code, so the demo needs no audio file
 * and no network. Exposes [audioSessionId] for the visualizers.
 */
class DemoTonePlayer {

    private val bufferSize = AudioTrack.getMinBufferSize(
        SAMPLE_RATE,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT,
    ).coerceAtLeast(SAMPLE_RATE / 10 * 2)

    private val track: AudioTrack = AudioTrack.Builder()
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
        )
        .setAudioFormat(
            AudioFormat.Builder()
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .build(),
        )
        .setBufferSizeInBytes(bufferSize)
        .setTransferMode(AudioTrack.MODE_STREAM)
        .build()

    @Volatile
    private var running = false
    private var thread: Thread? = null

    val audioSessionId: Int get() = track.audioSessionId
    val isPlaying: Boolean get() = running

    fun start() {
        if (running) return
        running = true
        track.play()
        thread = Thread({ writeLoop() }, "DemoTonePlayer").also { it.start() }
    }

    fun stop() {
        if (!running) return
        running = false
        thread?.join(500)
        thread = null
        track.pause()
        track.flush()
    }

    fun release() {
        stop()
        track.release()
    }

    private fun writeLoop() {
        val noteSamples = SAMPLE_RATE * NOTE_MS / 1000
        val buffer = ShortArray(noteSamples)
        var note = 0
        while (running) {
            val freq = MELODY[note % MELODY.size]
            val kick = note % 2 == 0
            for (i in 0 until noteSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                // Melody: quick attack, slow decay so the bars visibly pulse per note.
                val env = (i.toDouble() / 400).coerceAtMost(1.0) * (1.0 - i.toDouble() / noteSamples)
                var s = (sin(2 * PI * freq * t) + 0.4 * sin(2 * PI * freq * 2 * t) + 0.2 * sin(2 * PI * freq * 3 * t)) * env * 0.35
                // Kick drum on every other note, so beat-driven visualizers fire.
                if (kick && t < 0.18) s += sin(2 * PI * (55 + 90 * (1 - t / 0.18)) * t) * (1 - t / 0.18) * 0.6
                // Short hi-hat noise on the off-beat for the high bands.
                val hat = t - 0.15
                if (hat in 0.0..0.04) s += (Random.nextDouble() * 2 - 1) * (1 - hat / 0.04) * 0.12
                buffer[i] = (s.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.9).toInt().toShort()
            }
            track.write(buffer, 0, buffer.size)
            note++
        }
    }

    private companion object {
        const val SAMPLE_RATE = 44_100
        const val NOTE_MS = 300
        val MELODY = doubleArrayOf(261.63, 329.63, 392.00, 523.25, 392.00, 329.63, 293.66, 349.23)
    }
}
