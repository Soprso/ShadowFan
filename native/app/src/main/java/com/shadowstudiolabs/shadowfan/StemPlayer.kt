package com.shadowstudiolabs.shadowfan

import android.content.Context
import android.media.*
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.nio.ByteOrder
import kotlin.math.roundToInt

// Matches tools/render_audio.py. Decode once per selection; the mixer loops the
// PCM region without seeking, restarting a decoder, or waking a refill thread.
private const val RATE = 24_000
private const val FRAMES = 655_360
private const val GUARD = 12_288

private suspend fun decode(context: Context, resource: Int): Array<ShortArray> {
    val extractor = MediaExtractor()
    val pcm = Array(2) { ShortArray(FRAMES) }
    try {
        context.resources.openRawResourceFd(resource).use {
            extractor.setDataSource(it.fileDescriptor, it.startOffset, it.length)
        }
        extractor.selectTrack(0)
        val format = extractor.getTrackFormat(0)
        val decoder = MediaCodec.createDecoderByType(MediaFormat.MIMETYPE_AUDIO_VORBIS)
        try {
            decoder.configure(format,null,null,0)
            decoder.start()
            var frame = -GUARD
            var ended = false
            val info = MediaCodec.BufferInfo()
            while (frame < FRAMES) {
                currentCoroutineContext().ensureActive()
                if (!ended) {
                    val input = decoder.dequeueInputBuffer(5000)
                    if (input >= 0) {
                        val size = extractor.readSampleData(decoder.getInputBuffer(input)!!,0)
                        if (size < 0) {
                            decoder.queueInputBuffer(input,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            ended = true
                        } else {
                            decoder.queueInputBuffer(input,0,size,extractor.sampleTime,0)
                            extractor.advance()
                        }
                    }
                }
                val output = decoder.dequeueOutputBuffer(info,5000)
                if (output == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val actual = decoder.outputFormat
                    check(actual.getInteger(MediaFormat.KEY_CHANNEL_COUNT) == 2 &&
                        actual.getInteger(MediaFormat.KEY_SAMPLE_RATE) == RATE &&
                        (!actual.containsKey(MediaFormat.KEY_PCM_ENCODING) ||
                            actual.getInteger(MediaFormat.KEY_PCM_ENCODING) == AudioFormat.ENCODING_PCM_16BIT))
                }
                if (output >= 0) {
                    if (info.size > 0) {
                        val outputBuffer = decoder.getOutputBuffer(output)!!
                        outputBuffer.position(info.offset)
                        val samples = outputBuffer.slice().order(ByteOrder.nativeOrder()).asShortBuffer()
                        while (samples.remaining() >= 2 && frame < FRAMES) {
                            val body = samples.get()
                            val air = samples.get()
                            if (frame >= 0) {
                                pcm[0][frame] = body
                                pcm[1][frame] = air
                            }
                            frame++
                        }
                    }
                    decoder.releaseOutputBuffer(output,false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                }
            }
            check(frame == FRAMES) { "Incomplete fan loop" }
        } finally {
            decoder.release()
        }
    } finally {
        extractor.release()
    }
    return pcm
}

private fun track(samples: ShortArray): AudioTrack {
    val audio = AudioTrack.Builder()
        .setAudioAttributes(mediaAttributes)
        .setAudioFormat(AudioFormat.Builder().setSampleRate(RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
        .setTransferMode(AudioTrack.MODE_STATIC)
        .setBufferSizeInBytes(FRAMES*2)
        .build()
    try {
        check(audio.write(samples,0,FRAMES) == FRAMES)
        check(audio.setLoopPoints(0,FRAMES,-1) == AudioTrack.SUCCESS)
        return audio
    } catch (e: Exception) {
        audio.release()
        throw e
    }
}

internal class StemPlayer private constructor(
    private val body: AudioTrack, private val air: AudioTrack
) {
    companion object {
        suspend fun prepare(context: Context, resource: Int): StemPlayer {
            val samples = decode(context,resource)
            val body = track(samples[0])
            try {
                return StemPlayer(body,track(samples[1]))
            } catch (e: Exception) {
                body.release()
                throw e
            }
        }
    }

    private var independentPitch = true
    private var playing = false

    fun update(volume: Float, intensity: Float, params: PlaybackParams?) {
        body.setVolume(volume)
        air.setVolume(volume*intensity)
        if (params != null) {
            if (independentPitch) {
                try {
                    body.playbackParams = params
                    air.playbackParams = params
                } catch (_: IllegalArgumentException) {
                    independentPitch = false
                }
            }
            if (!independentPitch) {
                val rate = (RATE*params.pitch).roundToInt()
                body.setPlaybackRate(rate)
                air.setPlaybackRate(rate)
            }
        }
        if (!playing) {
            body.play()
            air.play()
            playing = true
        }
    }

    fun release() {
        body.release()
        air.release()
    }
}
