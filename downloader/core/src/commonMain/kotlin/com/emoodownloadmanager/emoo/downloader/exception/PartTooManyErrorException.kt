package com.emoodownloadmanager.emoo.downloader.exception

import com.emoodownloadmanager.emoo.downloader.part.DownloadPart

class PartTooManyErrorException(
    part: DownloadPart,
    override val cause: Throwable
) : Exception(
        "this part $part have too many errors",
    cause,
)
