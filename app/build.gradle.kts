package com.ashraf.downloader.engine

import android.content.Context
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import com.yausername.youtubedl_android.mapper.VideoInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

enum class DownloadFormat { MP4, MP3 }

enum class VideoQuality(val labelAr: String, val labelEn: String, val maxHeight: Int) {
    Q_4K("جودة فائقة (4K)", "Ultra HD (4K)", 2160),
    Q_1080P("جودة عالية (1080p)", "Full HD (1080p)", 1080),
    Q_720P("جودة متوسطة (720p)", "HD (720p)", 720),
    Q_480P("جودة قياسية (480p)", "SD (480p)", 480)
}

object DownloadEngine {

    fun init(context: Context) {
        YoutubeDL.getInstance().init(context)
        FFmpeg.getInstance().init(context)
    }

    suspend fun updateEngine(context: Context) = withContext(Dispatchers.IO) {
        YoutubeDL.getInstance().updateYoutubeDL(context, YoutubeDL.UpdateChannel.NIGHTLY)
    }

    suspend fun extractInfo(url: String): VideoInfo = withContext(Dispatchers.IO) {
        val request = YoutubeDLRequest(url).apply {
            addOption("--no-playlist")
            addOption("--no-check-certificates")
        }
        YoutubeDL.getInstance().getInfo(request)
    }

    suspend fun download(
        url: String,
        outputDir: File,
        format: DownloadFormat,
        quality: VideoQuality,
        onProgress: (progress: Float, etaSeconds: Long, line: String) -> Unit
    ) = withContext(Dispatchers.IO) {
        if (!outputDir.exists()) outputDir.mkdirs()

        val request = YoutubeDLRequest(url).apply {
            addOption("-o", "${outputDir.absolutePath}/%(title).80s.%(ext)s")
            addOption("--no-mtime")
            addOption("--no-playlist")
            addOption("--add-metadata")

            if (format == DownloadFormat.MP3) {
                addOption("-x")
                addOption("--audio-format", "mp3")
                addOption("--audio-quality", "0")
                addOption("--embed-thumbnail")
            } else {
                addOption(
                    "-f",
                    "bestvideo[height<=${quality.maxHeight}][ext=mp4]+bestaudio[ext=m4a]/" +
                        "bestvideo[height<=${quality.maxHeight}]+bestaudio/" +
                        "best[height<=${quality.maxHeight}]/best"
                )
                addOption("--merge-output-format", "mp4")
            }
        }

        YoutubeDL.getInstance().execute(request, null) { progress, etaInSeconds, line ->
            onProgress(progress, etaInSeconds, line)
        }
    }
}
