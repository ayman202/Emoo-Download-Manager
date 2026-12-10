package com.emoodownloadmanager.emoo.desktop.pages.addDownload.multiple

import com.emoodownloadmanager.emoo.shared.ui.widget.table.customtable.TableState
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.desktop.repository.AppRepository
import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloaderInUiRegistry
import com.emoodownloadmanager.emoo.shared.pagemanager.CategoryDialogManager
import com.emoodownloadmanager.emoo.shared.pages.adddownload.multiple.BaseAddMultiDownloadComponent
import com.emoodownloadmanager.emoo.shared.pages.adddownload.multiple.OnRequestAddMultipleItem
import com.emoodownloadmanager.emoo.shared.pages.adddownload.multiple.OnRequestDownloadMultipleItem
import com.emoodownloadmanager.emoo.shared.storage.ILastSavedLocationsStorage
import com.emoodownloadmanager.emoo.shared.storage.ISelectQueueStorage
import com.emoodownloadmanager.emoo.shared.util.FileIconProvider
import com.emoodownloadmanager.emoo.shared.util.category.CategoryManager
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.PerHostSettingsManager
import com.arkivanov.decompose.ComponentContext
import com.emoodownloadmanager.emoo.downloader.queue.QueueManager

class DesktopAddMultiDownloadComponent(
    ctx: ComponentContext,
    id: String,
    onRequestClose: () -> Unit,
    onRequestAddMultipleItem: OnRequestAddMultipleItem,
    onRequestDownloadMultipleItem: OnRequestDownloadMultipleItem,
    private val categoryDialogManager: CategoryDialogManager,
    lastSavedLocationsStorage: ILastSavedLocationsStorage,
    selectQueueStorage: ISelectQueueStorage,
    perHostSettingsManager: PerHostSettingsManager, downloadSystem: DownloadSystem,
    fileIconProvider: FileIconProvider,
    appRepository: AppRepository,
    downloaderInUiRegistry: DownloaderInUiRegistry,
    queueManager: QueueManager,
    categoryManager: CategoryManager,
) : BaseAddMultiDownloadComponent(
    ctx = ctx,
    id = id,
    lastSavedLocationsStorage = lastSavedLocationsStorage,
    selectQueueStorage = selectQueueStorage,
    onRequestAddMultipleItem = onRequestAddMultipleItem,
    onRequestDownloadMultipleItem = onRequestDownloadMultipleItem,
    onRequestClose = onRequestClose,
    perHostSettingsManager = perHostSettingsManager,
    downloadSystem = downloadSystem,
    appRepository = appRepository,
    fileIconProvider = fileIconProvider,
    downloaderInUiRegistry = downloaderInUiRegistry,
    queueManager = queueManager,
    categoryManager = categoryManager,
) {
    override fun getCategoryPageManager(): CategoryDialogManager {
        return categoryDialogManager
    }
    val tableState = TableState(
        cells = AddMultiItemTableCells.all(),
        forceVisibleCells = listOf(
            AddMultiItemTableCells.Check,
            AddMultiItemTableCells.Name,
        )
    )
}

