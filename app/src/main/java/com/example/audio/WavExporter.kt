package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import com.example.data.MasteringParams
import com.example.data.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class ExportedAudioResult(
    val file: File,
    val fileSizeBytes: Long,
    val durationSec: Float
)

object WavExporter {
    suspend fun exportSongToWav(
        context: Context,
        song: SongEntity,
        mastering: MasteringParams
    ): ExportedAudioResult = withContext(Dispatchers.IO) {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
            ?: File(context.filesDir, "exports")
        if (!dir.exists()) dir.mkdirs()

        val safeTitle = song.title.lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "studio_track" }
        val file = File(dir, "${safeTitle}_${System.currentTimeMillis() % 100000}.wav")

        val totalDur = song.durationSec.toFloat().coerceAtLeast(8f)
        val trimStart = mastering.trimStartSec.coerceIn(0f, totalDur - 1f)
        val trimEnd = mastering.trimEndSec.coerceIn(trimStart + 1f, totalDur)
        val exportDur = (trimEnd - trimStart).coerceIn(2f, 60f)

        val startSample = (trimStart * STUDIO_SAMPLE_RATE).toLong()
        val numFrames = (exportDur * STUDIO_SAMPLE_RATE).toInt()
        val channels = 2
        val bitsPerSample = 16
        val byteRate = STUDIO_SAMPLE_RATE * channels * bitsPerSample / 8
        val dataSize = numFrames * channels * bitsPerSample / 8

        val renderer = SongDspRenderer(song)

        BufferedOutputStream(FileOutputStream(file), 65536).use { out ->
            out.write(buildWavHeader(dataSize, STUDIO_SAMPLE_RATE, channels, bitsPerSample, byteRate))
            val chunkFrames = 2048
            val byteBuf = ByteBuffer.allocate(chunkFrames * 4).order(ByteOrder.LITTLE_ENDIAN)
            var frame = 0
            while (frame < numFrames) {
                byteBuf.clear()
                val count = minOf(chunkFrames, numFrames - frame)
                for (i in 0 until count) {
                    val (l, r) = renderer.renderFrame(
                        sampleIndex = startSample + frame + i,
                        durationSec = totalDur,
                        mastering = mastering
                    )
                    byteBuf.putShort((l.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort())
                    byteBuf.putShort((r.coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort())
                }
                out.write(byteBuf.array(), 0, count * 4)
                frame += count
            }
            out.flush()
        }

        ExportedAudioResult(
            file = file,
            fileSizeBytes = file.length(),
            durationSec = exportDur
        )
    }

    fun shareAudioFile(context: Context, file: File, title: String) {
        if (!file.exists()) return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "audio/wav"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "Created in Faltu Mein Gaana Banao — Likho Kuch Bhi, AI Se Gaana Banwao!")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Track"))
    }

    private fun buildWavHeader(
        dataSize: Int,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int,
        byteRate: Int
    ): ByteArray {
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray())
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray())
        header.put("fmt ".toByteArray())
        header.putInt(16) // PCM chunk size
        header.putShort(1.toShort()) // Audio format = PCM
        header.putShort(channels.toShort())
        header.putInt(sampleRate)
        header.putInt(byteRate)
        header.putShort((channels * bitsPerSample / 8).toShort())
        header.putShort(bitsPerSample.toShort())
        header.put("data".toByteArray())
        header.putInt(dataSize)
        return header.array()
    }
}
