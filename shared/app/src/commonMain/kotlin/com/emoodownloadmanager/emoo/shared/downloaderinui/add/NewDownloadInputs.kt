package com.emoodownloadmanager.emoo.shared.downloaderinui.add

import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloadSize
import com.emoodownloadmanager.emoo.shared.downloaderinui.LinkChecker
import com.emoodownloadmanager.emoo.shared.ui.configurable.Configurable
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.PerHostSettingsItem
import com.emoodownloadmanager.emoo.downloader.connection.IResponseInfo
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobExtraConfig
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem
import com.emoodownloadmanager.emoo.util.compose.StringSource
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.flow.mapStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

abstract class NewDownloadInputs<
        TDownloadItem : IDownloadItem,
        TCredentials : IDownloadCredentials,
        TResponseInfoType : IResponseInfo,
        TDownloadSize : DownloadSize,
        TLinkChecker : LinkChecker<TCredentials, TResponseInfoType, TDownloadSize>,
        >(
    val newDownloadUiChecker: NewDownloadUiChecker<TCredentials, TResponseInfoType, TDownloadSize, TLinkChecker>
) {
    val openedTime = System.currentTimeMillis()

    val name = newDownloadUiChecker.name
    val folder = newDownloadUiChecker.folder
    val credentials = newDownloadUiChecker.credentials
    val downloadSize = newDownloadUiChecker.downloadSize
    abstract val downloadItem: StateFlow<TDownloadItem>
    abstract val downloadJobConfig: StateFlow<DownloadJobExtraConfig?>
    abstract val configurableList: List<Configurable<*>>

    abstract fun applyHostSettingsToExtraConfig(extraConfig: PerHostSettingsItem)

    fun setCredentials(credentials: TCredentials) {
        newDownloadUiChecker.credentials.update { credentials }
    }

    abstract fun downloadSizeToStringSource(downloadSize: TDownloadSize): StringSource?

    val lengthStringFlow: StateFlow<StringSource> = downloadSize.mapStateFlow {
        it
            ?.let(::downloadSizeToStringSource)
            ?: Res.string.unknown.asStringSource()
    }

    fun getLengthString(): StringSource {
        return lengthStringFlow.value
    }

    fun getUniqueId(): NewDownloadInputsUniqueIdType = hashCode()
}
typealias TANewDownloadInputs = NewDownloadInputs<IDownloadItem, IDownloadCredentials, IResponseInfo, DownloadSize, LinkChecker<IDownloadCredentials, IResponseInfo, DownloadSize>>
typealias NewDownloadInputsUniqueIdType = Int
