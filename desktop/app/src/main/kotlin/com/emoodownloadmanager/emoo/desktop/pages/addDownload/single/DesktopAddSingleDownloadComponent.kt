package com.emoodownloadmanager.emoo.desktop.pages.addDownload.single

import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloaderInUi
import com.emoodownloadmanager.emoo.shared.pagemanager.CategoryDialogManager
import com.emoodownloadmanager.emoo.shared.pagemanager.DownloadErrorDialogManager
import com.emoodownloadmanager.emoo.shared.pages.adddownload.AddDownloadCredentialsInUiProps
import com.emoodownloadmanager.emoo.shared.pages.adddownload.ImportOptions
import com.emoodownloadmanager.emoo.shared.pages.adddownload.single.BaseAddSingleDownloadComponent
import com.emoodownloadmanager.emoo.shared.pages.adddownload.single.OnRequestAddSingleItem
import com.emoodownloadmanager.emoo.shared.pages.adddownload.single.OnRequestDownloadSingleItem
import com.emoodownloadmanager.emoo.shared.repository.BaseAppRepository
import com.emoodownloadmanager.emoo.shared.storage.appsettings.BaseAppSettingsStorage
import com.emoodownloadmanager.emoo.shared.storage.ILastSavedLocationsStorage
import com.emoodownloadmanager.emoo.shared.storage.ISelectQueueStorage
import com.emoodownloadmanager.emoo.shared.util.DownloadItemOpener
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.shared.util.FileIconProvider
import com.emoodownloadmanager.emoo.shared.util.category.CategoryManager
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.PerHostSettingsManager
import com.arkivanov.decompose.ComponentContext
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobExtraConfig
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials
import com.emoodownloadmanager.emoo.downloader.queue.QueueManager
import kotlinx.coroutines.CoroutineScope

class DesktopAddSingleDownloadComponent(
    ctx: ComponentContext,
    onRequestClose: () -> Unit,
    onRequestDownload: OnRequestDownloadSingleItem,
    onRequestAddToQueue: OnRequestAddSingleItem,
    openExistingDownload: (Long) -> Unit,
    updateExistingDownloadCredentials: (Long, IDownloadCredentials, DownloadJobExtraConfig?) -> Unit,
    downloadItemOpener: DownloadItemOpener,
    lastSavedLocationsStorage: ILastSavedLocationsStorage,
    selectQueueStorage: ISelectQueueStorage,
    queueManager: QueueManager,
    categoryManager: CategoryManager,
    downloadSystem: DownloadSystem,
    appSettings: BaseAppSettingsStorage,
    iconProvider: FileIconProvider,
    appScope: CoroutineScope,
    appRepository: BaseAppRepository,
    perHostSettingsManager: PerHostSettingsManager,
    importOptions: ImportOptions,
    id: String,
    downloaderInUi: DownloaderInUi<IDownloadCredentials, *, *, *, *, *, *, *, *, *>,
    initialCredentials: AddDownloadCredentialsInUiProps,
    downloadErrorDialogManager: DownloadErrorDialogManager,
    private val categoryDialogManager: CategoryDialogManager,
) : BaseAddSingleDownloadComponent(
    ctx = ctx,
    onRequestClose = onRequestClose,
    onRequestDownload = onRequestDownload,
    onRequestAddToQueue = onRequestAddToQueue,
    openExistingDownload = openExistingDownload,
    updateExistingDownloadCredentials = updateExistingDownloadCredentials,
    downloadItemOpener = downloadItemOpener,
    lastSavedLocationsStorage = lastSavedLocationsStorage,
    selectQueueStorage = selectQueueStorage,
    importOptions = importOptions,
    id = id,
    downloaderInUi = downloaderInUi,
    initialCredentials = initialCredentials,
    queueManager = queueManager,
    categoryManager = categoryManager,
    downloadSystem = downloadSystem,
    appSettings = appSettings,
    iconProvider = iconProvider,
    downloadErrorDialogManager = downloadErrorDialogManager,
    appScope = appScope,
    appRepository = appRepository,
    perHostSettingsManager = perHostSettingsManager,
) {
    override fun getCategoryPageManager(): CategoryDialogManager {
        return categoryDialogManager
    }
}
