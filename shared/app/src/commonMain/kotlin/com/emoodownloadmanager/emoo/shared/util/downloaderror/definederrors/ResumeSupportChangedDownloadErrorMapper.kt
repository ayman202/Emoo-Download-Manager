package com.emoodownloadmanager.emoo.shared.util.downloaderror.definederrors

import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorMapper
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorMapper.Companion.createErrorReason
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorReason
import com.emoodownloadmanager.emoo.downloader.exception.ServerPartIsNotTheSameAsWeExpectException
import com.emoodownloadmanager.emoo.downloader.exception.ServerResumeSupportChangeException
import com.emoodownloadmanager.emoo.util.compose.asStringSource

object ResumeSupportChangedDownloadErrorMapper : DownloadErrorMapper {
    override fun accept(throwable: Throwable): Boolean {
        return throwable is ServerResumeSupportChangeException
    }

    override fun getReason(throwable: Throwable): DownloadErrorReason {
        return createErrorReason(
            title = Res.string.download_error_reason_server_resume_change_title.asStringSource().getString(),
            description = Res.string.download_error_reason_server_resume_change_description.asStringSource()
                .getString(),
            suggestion = Res.string.download_error_reason_server_resume_change_suggestion.asStringSource().getString(),
            throwable = throwable,
        )
    }
}
