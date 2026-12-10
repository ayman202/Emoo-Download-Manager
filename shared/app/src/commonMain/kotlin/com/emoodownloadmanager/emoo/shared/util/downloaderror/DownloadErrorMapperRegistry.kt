package com.emoodownloadmanager.emoo.shared.util.downloaderror

import com.emoodownloadmanager.emoo.downloader.exception.TooManyErrorException
import com.emoodownloadmanager.emoo.downloader.utils.ExceptionUtils
import com.emoodownloadmanager.emoo.util.ifThen


class DownloadErrorMapperRegistry(
    val exceptionMappers: List<DownloadErrorMapper>
) : IDownloadErrorMapperRegistry {

    override fun getReason(throwable: Throwable): DownloadErrorReason? {
        if (ExceptionUtils.isNormalCancellation(throwable)) {
            return null
        }
        val actualThrowable = throwable.ifThen(throwable is TooManyErrorException) {
            throwable.findActualDownloadErrorCause()
        }
        return exceptionMappers
            .asSequence()
            .filter {
                it.accept(actualThrowable)
            }.firstNotNullOfOrNull {
                runCatching {
                    it.getReason(actualThrowable)
                }.getOrNull()
            }
    }
}
