package com.emoodownloadmanager.emoo.shared.util.ondownloadcompletion

import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem

interface OnDownloadCompletionAction {
    suspend fun onDownloadCompleted(downloadItem: IDownloadItem)
}
