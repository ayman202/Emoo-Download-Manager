package com.emoodownloadmanager.emoo.desktop.pages.videoquality

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.ytdlp.VideoDownloadService
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.ui.widget.NotificationType
import com.emoodownloadmanager.emoo.shared.ui.widget.ShowNotification
import com.emoodownloadmanager.emoo.util.compose.asStringSource

/**
 * A notification with the live progress of every video that yt-dlp is downloading (HLS, DASH, or merged video+audio).
 * Each one disappears by itself when the video is finished.
 */
@Composable
fun VideoJobsNotification(
    appComponent: AppComponent,
) {
    val jobs by appComponent.videoJobs.collectAsState()
    jobs.forEach { job ->
        key(job.id) {
            ShowNotification(
                title = Res.string.video_job_title.asStringSource(),
                description = formatJobDescription(job).asStringSource(),
                type = NotificationType.Loading(job.percent),
                tag = "video-job-${job.id}",
            )
        }
    }
}

private fun formatJobDescription(job: VideoDownloadService.ActiveVideoJob): String {
    val details = buildList {
        add("${job.percent}%")
        val downloaded = job.downloadedBytes?.let(::formatBytes)
        val total = job.totalBytes?.let(::formatBytes)
        if (downloaded != null && total != null) {
            add("$downloaded / $total")
        } else if (downloaded != null) {
            add(downloaded)
        }
        job.speedBytesPerSecond?.takeIf { it > 0 }?.let { add("${formatBytes(it)}/s") }
        job.etaSeconds?.takeIf { it >= 0 }?.let { add(formatEta(it)) }
    }.joinToString(" · ")
    return "${job.title} - $details"
}

private fun formatBytes(bytes: Long): String = when {
    bytes < 1024L -> "$bytes B"
    bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
    bytes < 1024L * 1024L * 1024L -> "%.1f MB".format(bytes / 1024.0 / 1024.0)
    else -> "%.2f GB".format(bytes / 1024.0 / 1024.0 / 1024.0)
}

private fun formatEta(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}