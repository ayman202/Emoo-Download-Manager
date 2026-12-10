package com.emoodownloadmanager.emoo.android.pages.enterurl

import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloaderInUiRegistry
import com.emoodownloadmanager.emoo.shared.pages.enterurl.BaseEnterNewURLComponent
import com.arkivanov.decompose.ComponentContext
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials

class AndroidEnterNewURLComponent(
    ctx: ComponentContext,
    config: AndroidEnterNewURLComponent.Config,
    downloaderInUiRegistry: DownloaderInUiRegistry,
    onCloseRequest: () -> Unit,
    onRequestFinished: (IDownloadCredentials) -> Unit,
) : BaseEnterNewURLComponent(
    ctx = ctx,
    config = config,
    downloaderInUiRegistry = downloaderInUiRegistry,
    onCloseRequest = onCloseRequest,
    onRequestFinished = onRequestFinished,
) {
    object Config : BaseEnterNewURLComponent.Config

    override val shouldFillWithClipboard: Boolean = false
}
