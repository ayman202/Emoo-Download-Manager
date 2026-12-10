package com.emoodownloadmanager.emoo.shared.util.downloaderror.definederrors

import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.util.SizeAndSpeedUnitProvider
import com.emoodownloadmanager.emoo.shared.util.convertPositiveSizeToHumanReadable
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorReason
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorMapper
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorMapper.Companion.createErrorReason
import com.emoodownloadmanager.emoo.downloader.exception.NoSpaceInStorageException
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.compose.asStringSourceWithARgs
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class NotEnoughStorageAvailableExceptionMapper : DownloadErrorMapper, KoinComponent {
    private val sizeUnitProvider: SizeAndSpeedUnitProvider by inject()
    override fun accept(throwable: Throwable): Boolean {
        return throwable is NoSpaceInStorageException
    }

    override fun getReason(throwable: Throwable): DownloadErrorReason {
        throwable as NoSpaceInStorageException
        val required = convertPositiveSizeToHumanReadable(
            throwable.required,
            sizeUnitProvider.sizeUnit.value,
        ).getString()
        val available = convertPositiveSizeToHumanReadable(
            throwable.available,
            sizeUnitProvider.sizeUnit.value,
        ).getString()

        return createErrorReason(
            title = Res.string.download_error_reason_no_space_title.asStringSource().getString(),
            description = Res.string.download_error_reason_no_space_description.asStringSourceWithARgs(
                Res.string.download_error_reason_no_space_description_createArgs(
                    required = required,
                    available = available,
                )
            ).getString(),
            suggestion = Res.string.download_error_reason_no_space_suggestion.asStringSource().getString(),
            throwable = throwable,
        )
    }
}
