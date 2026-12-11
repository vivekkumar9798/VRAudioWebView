package io.github.vivekkumar9798.audiowebview.core

import android.media.audiofx.Visualizer

/**
 * Android lets only one Visualizer per audio session keep control: creating a second one
 * silences the first. So every view watching the same session shares one Visualizer here,
 * and it is released when the last view lets go.
 *
 * Call from the main thread only.
 */
internal object SharedVisualizer {

    interface Listener {
        fun onWaveform(bytes: ByteArray)
        fun onFft(bytes: ByteArray)
    }

    private class Entry(val visualizer: Visualizer) {
        val listeners = LinkedHashSet<Listener>()
    }

    private val sessions = HashMap<Int, Entry>()

    /** Registers [listener] on [audioSessionId]. Throws if the platform refuses the Visualizer. */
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
            entry.visualizer.enabled = false
            entry.visualizer.release()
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
