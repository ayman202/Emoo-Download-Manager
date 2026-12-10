package com.emoodownloadmanager.emoo.shared.pages.home.category

import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadStatus
import com.emoodownloadmanager.emoo.downloader.monitor.IDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.statusOrFinished
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.StringSource

class DownloadStatusCategoryFilterByList(
    name: StringSource,
    icon: IconSource,
    val acceptedStatus: List<DownloadStatus>,
) : DownloadStatusCategoryFilter(name, icon) {
    override fun accept(iDownloadStatus: IDownloadItemState): Boolean {
        return iDownloadStatus
            .statusOrFinished()
            .asDownloadStatus() in acceptedStatus
    }
}
