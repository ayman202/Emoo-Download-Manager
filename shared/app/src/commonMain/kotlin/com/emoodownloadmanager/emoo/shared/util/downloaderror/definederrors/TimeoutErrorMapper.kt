package com.emoodownloadmanager.emoo.shared.util.downloaderror.definederrors

import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorMapper
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorMapper.Companion.createErrorReason
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorReason
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import java.net.SocketTimeoutException

object TimeoutErrorMapper : DownloadErrorMapper {
    override fun accept(throwable: Throwable): Boolean {
        return throwable is SocketTimeoutException
    }

    override fun getReason(throwable: Throwable): DownloadErrorReason {
        return createErrorReason(
            title = Res.string.download_error_reason_timeout_title.asStringSource().getString(),
            description = Res.string.download_error_reason_timeout_description.asStringSource().getString(),
            suggestion = Res.string.download_error_reason_timeout_suggestion.asStringSource().getString(),
            throwable = throwable,
        )
    }
}
