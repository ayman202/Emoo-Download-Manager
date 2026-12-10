package com.emoodownloadmanager.emoo.shared.downloaderinui

import com.emoodownloadmanager.emoo.shared.downloaderinui.add.NewDownloadInputs
import com.emoodownloadmanager.emoo.shared.downloaderinui.add.NewDownloadInputsFactory
import com.emoodownloadmanager.emoo.shared.downloaderinui.add.NewDownloadUiChecker
import com.emoodownloadmanager.emoo.shared.downloaderinui.edit.EditDownloadCheckerFactory
import com.emoodownloadmanager.emoo.shared.downloaderinui.edit.EditDownloadInputs
import com.emoodownloadmanager.emoo.shared.downloaderinui.edit.EditDownloadInputsFactory
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.downloader.Downloader
import com.emoodownloadmanager.emoo.downloader.connection.IResponseInfo
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJob
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem
import com.emoodownloadmanager.emoo.downloader.monitor.CompletedDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.DownloadItemStateFactory
import com.emoodownloadmanager.emoo.downloader.monitor.ProcessingDownloadItemFactoryInputs
import com.emoodownloadmanager.emoo.downloader.monitor.ProcessingDownloadItemState
import com.emoodownloadmanager.emoo.util.compose.StringSource
import kotlinx.coroutines.CoroutineScope

/**
 * This is a class that represent a downloader implementation details tight to the Application not just the downloader logic
 * including ui, component factories and every thing that app need work with
 */
abstract class DownloaderInUi<
        TCredentials : IDownloadCredentials,
        TResponseInfo : IResponseInfo,
        TDownloadSize : DownloadSize,
        TLinkChecker : LinkChecker<TCredentials, TResponseInfo, TDownloadSize>,
        TDownloadItem : IDownloadItem,
        TNewDownloadInputs : NewDownloadInputs<TDownloadItem, TCredentials, TResponseInfo, TDownloadSize, TLinkChecker>,
        TEditDownloadInputs : EditDownloadInputs<TDownloadItem, TCredentials, TResponseInfo, TDownloadSize, TLinkChecker, TCredentialAndItemMapper>,
        TCredentialAndItemMapper : CredentialAndItemMapper<TCredentials, TDownloadItem>,
        TDownloadJob : DownloadJob,
        TDownloader : Downloader<TDownloadItem, TDownloadJob, TCredentials>
        >(
    val downloader: TDownloader
) :
    LinkCheckerFactory<TCredentials, TResponseInfo, TDownloadSize, TLinkChecker>,
    EditDownloadCheckerFactory<TDownloadItem, TCredentials, TResponseInfo, TDownloadSize, TLinkChecker>,
    NewDownloadInputsFactory<TDownloadItem, TCredentials, TResponseInfo, TDownloadSize, TLinkChecker, TNewDownloadInputs>,
    EditDownloadInputsFactory<TDownloadItem, TCredentials, TResponseInfo, TDownloadSize, TLinkChecker, TCredentialAndItemMapper, TEditDownloadInputs>,
    DownloadItemStateFactory<TDownloadItem, TDownloadJob> {
    abstract fun newDownloadUiChecker(
        initialCredentials: TCredentials,
        initialFolder: String,
        initialName: String,
        downloadSystem: DownloadSystem,
        scope: CoroutineScope,
    ): NewDownloadUiChecker<TCredentials, TResponseInfo, TDownloadSize, TLinkChecker>


    abstract fun acceptDownloadCredentials(item: IDownloadCredentials): Boolean
    abstract fun supportsThisLink(link: String): Boolean
    abstract fun createMinimumCredentials(link: String): TCredentials
    abstract fun createBareDownloadItem(
        credentials: TCredentials,
        basicDownloadItem: BasicDownloadItem
    ): TDownloadItem

    abstract override fun createProcessingDownloadItemState(
        props: ProcessingDownloadItemFactoryInputs<TDownloadJob>,
    ): ProcessingDownloadItemState

    override fun createCompletedDownloadItemState(
        downloadItem: TDownloadItem,
    ): CompletedDownloadItemState {
        return CompletedDownloadItemState.fromDownloadItem(downloadItem)
    }

    abstract val name: StringSource
}
