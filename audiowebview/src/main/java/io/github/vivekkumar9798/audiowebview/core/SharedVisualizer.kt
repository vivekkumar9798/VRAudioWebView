package io.github.vivekkumar9798.audiowebview.core

import android.media.audiofx.Visualizer

internal object SharedVisualizer {
    interface Listener {
        fun onWaveform(bytes: ByteArray)
        fun onFft(bytes: ByteArray)
    }

    private class Entry(val visualizer: Visualizer) {
        val listeners = LinkedHashSet<Listener>()
    }

    private val sessions = HashMap<Int, Entry>()

    fun attach(audioSessionId: Int, listener: Listener): Visualizer {
        val entry = sessions.getOrPut(audioSessionId) { Entry(create(audioSessionId)) }
        entry.listeners += listener
        return entry.visualizer
    }

    fun detach(audioSessionId: Int, listener: Listener) {
        val entry = sessions[audioSessionId] ?: return
        entry.listeners -= listener
        if (entry.listeners.isEmpty()) {
            sessions.remove(audioSessionId)
            try {
                entry.visualizer.enabled = false
            } catch (_: RuntimeException) {
            } finally {
                entry.visualizer.release()
            }
        }
    }

    private fun create(audioSessionId: Int): Visualizer {
        val visualizer = Visualizer(audioSessionId)
        try {
            visualizer.enabled = false
            visualizer.captureSize = Visualizer.getCaptureSizeRange()[1]
            visualizer.setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(v: Visualizer?, data: ByteArray?, rate: Int) {
                        val bytes = data ?: return
                        listeners(audioSessionId).forEach { it.onWaveform(bytes) }
                    }

                    override fun onFftDataCapture(v: Visualizer?, fft: ByteArray?, rate: Int) {
                        val bytes = fft ?: return
                        listeners(audioSessionId).forEach { it.onFft(bytes) }
                    }
                },
                Visualizer.getMaxCaptureRate(),
                true,
                true,
            )
            visualizer.enabled = true
        } catch (e: RuntimeException) {
            visualizer.release()
            throw e
        }
        return visualizer
    }

    private fun listeners(audioSessionId: Int): List<Listener> =
        sessions[audioSessionId]?.listeners?.toList().orEmpty()
}
