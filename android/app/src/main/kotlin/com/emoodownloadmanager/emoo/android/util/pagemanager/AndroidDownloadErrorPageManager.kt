package com.emoodownloadmanager.emoo.android.util.pagemanager

import android.content.Context
import android.content.Intent
import com.emoodownloadmanager.emoo.android.pages.downloaderror.DownloadErrorActivity
import com.emoodownloadmanager.emoo.shared.downloaderror.DownloadErrorComponent
import com.emoodownloadmanager.emoo.shared.pagemanager.DownloadErrorDialogManager
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorReason
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem
import kotlinx.serialization.json.Json

class AndroidDownloadErrorPageManager(
    private val openIntent: (Intent) -> Unit,
    private val context: Context,
    private val json: Json,
) : DownloadErrorDialogManager {
    override fun openDownloadErrorDialog(
        downloadItem: IDownloadItem,
        reason: DownloadErrorReason
    ) {
        openIntent(
            DownloadErrorActivity.createIntent(
                context,
                DownloadErrorComponent.DownloadErrorConfig(
                    downloadItem = downloadItem,
                    errorReason = reason,
                ),
                json = json,
            )
        )
    }

    override fun closeDownloadErrorDialog() {
        // On Android, DownloadErrorActivity is a separate Activity and closes itself.
    }
}