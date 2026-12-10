package com.emoodownloadmanager.emoo.desktop.pages.editdownload

import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloaderInUiRegistry
import com.emoodownloadmanager.emoo.shared.pagemanager.DownloadErrorDialogManager
import com.emoodownloadmanager.emoo.shared.pages.editdownload.BaseEditDownloadComponent
import com.emoodownloadmanager.emoo.shared.util.mvi.ContainsEffects
import com.emoodownloadmanager.emoo.shared.util.mvi.supportEffects
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.shared.util.FileIconProvider
import com.arkivanov.decompose.ComponentContext
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobExtraConfig
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem
import kotlinx.coroutines.flow.*
import org.koin.core.component.KoinComponent

sealed interface EditDownloadPageEffects {
    data object BringToFront : EditDownloadPageEffects
}

class DesktopEditDownloadComponent(
    ctx: ComponentContext,
    onRequestClose: () -> Unit,
    downloadId: Long,
    acceptEdit: StateFlow<Boolean>,
    onEdited: ((IDownloadItem) -> Unit, DownloadJobExtraConfig?) -> Unit,
    downloadSystem: DownloadSystem,
    downloaderInUiRegistry: DownloaderInUiRegistry,
    iconProvider: FileIconProvider,
    downloadErrorDialogManager: DownloadErrorDialogManager,
) : BaseEditDownloadComponent(
    ctx = ctx,
    downloadSystem = downloadSystem,
    downloaderInUiRegistry = downloaderInUiRegistry,
    iconProvider = iconProvider,
    onEdited = onEdited,
    onRequestClose = onRequestClose,
    downloadId = downloadId,
    acceptEdit = acceptEdit,
    downloadErrorDialogManager = downloadErrorDialogManager,
),
    ContainsEffects<EditDownloadPageEffects> by supportEffects(),
    KoinComponent {
    fun bringToFront() {
        sendEffect(EditDownloadPageEffects.BringToFront)
    }
}
