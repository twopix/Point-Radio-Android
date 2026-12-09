package com.pointradio.app.player

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Captures real-time Left & Right stereo PCM levels directly from ExoPlayer's audio pipeline
 * without requiring microphone/RECORD_AUDIO runtime permissions.
 */
@OptIn(UnstableApi::class)
object VuAudioMeterSink : TeeAudioProcessor.AudioBufferSink {

    @Volatile
    var leftLevel: Float = 0f
        private set

    @Volatile
    var rightLevel: Float = 0f
        private set

    @Volatile
    var peakTransient: Float = 0f
        private set

    @Volatile
    var isBassHit: Boolean = false
        private set

    private var channels: Int = 2
    private var encoding: Int = C.ENCODING_PCM_16BIT
    private var lowPassState: Float = 0f
    private var bassBaseline: Float = 0.14f

    override fun flush(sampleRateHz: Int, channelCount: Int, encoding: Int) {
        this.channels = max(1, channelCount)
        this.encoding = encoding
        reset()
    }

    fun reset() {
        leftLevel = 0f
        rightLevel = 0f
        peakTransient = 0f
        isBassHit = false
        lowPassState = 0f
        bassBaseline = 0.14f
    }

    override fun handleBuffer(buffer: ByteBuffer) {
        if (encoding != C.ENCODING_PCM_16BIT || buffer.remaining() < 4) return

        val dup = buffer.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN)
        val totalShorts = dup.remaining() / 2
        val ch = max(1, channels)
        val frameCount = totalShorts / ch
        if (frameCount <= 0) return

        var sumSqL = 0.0
        var sumSqR = 0.0
        var peakAll = 0f
        var bassAccum = 0.0

        for (i in 0 until frameCount) {
            val l = dup.short / 32768f
            val r = if (ch >= 2) dup.short / 32768f else l
            if (ch > 2) {
                repeat(ch - 2) { dup.short }
            }

            sumSqL += l * l
            sumSqR += r * r
            val absMax = max(abs(l), abs(r))
            if (absMax > peakAll) peakAll = absMax

            val mono = 0.5f * (l + r)
            lowPassState += 0.045f * (mono - lowPassState)
            bassAccum += abs(lowPassState)
        }

        val rmsL = sqrt(sumSqL / frameCount).toFloat()
        val rmsR = sqrt(sumSqR / frameCount).toFloat()

        leftLevel = rmsToVu(rmsL, peakAll)
        rightLevel = rmsToVu(rmsR, peakAll)
        peakTransient = peakAll

        val bassNow = (bassAccum / frameCount).toFloat() * 4.2f
        bassBaseline = bassBaseline * 0.92f + bassNow * 0.08f
        isBassHit = bassNow > 0.36f && bassNow > bassBaseline * 1.25f
    }

    private fun rmsToVu(rms: Float, peak: Float): Float {
        if (rms < 0.001f && peak < 0.003f) return 0f
        val db = 20f * log10(max(rms, 1e-4f))
        return min(1f, max(0.015f, (db + 36f) / 32f))
    }
}
