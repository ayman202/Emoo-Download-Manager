package com.emoodownloadmanager.emoo.desktop.actions.onevennts

import com.emoodownloadmanager.emoo.shared.storage.IExtraDownloadSettingsStorage
import com.emoodownloadmanager.emoo.shared.util.ondownloadcompletion.OnDownloadCompletionAction
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem

class CleanExtraSettingsOnDownloadFinish(
    private val storage: IExtraDownloadSettingsStorage<*>
) : OnDownloadCompletionAction {
    override suspend fun onDownloadCompleted(downloadItem: IDownloadItem) {
        storage.deleteExtraDownloadItemSettings(downloadItem.id)
    }
}
