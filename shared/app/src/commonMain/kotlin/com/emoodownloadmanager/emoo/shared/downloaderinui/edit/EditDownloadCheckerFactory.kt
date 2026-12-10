package com.emoodownloadmanager.emoo.shared.downloaderinui.edit

import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloadSize
import com.emoodownloadmanager.emoo.shared.downloaderinui.LinkChecker
import com.emoodownloadmanager.emoo.downloader.connection.IResponseInfo
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

interface EditDownloadCheckerFactory<
        TDownloadItem : IDownloadItem,
        TCredentials : IDownloadCredentials,
        TResponseInfo : IResponseInfo,
        TDownloadSize : DownloadSize,
        TLinkChecker : LinkChecker<TCredentials, TResponseInfo, TDownloadSize>> {
    fun createEditDownloadChecker(
        currentDownloadItem: MutableStateFlow<TDownloadItem>,
        editedDownloadItem: MutableStateFlow<TDownloadItem>,
        linkChecker: TLinkChecker,
        conflictDetector: DownloadConflictDetector,
        scope: CoroutineScope,
    ): EditDownloadChecker<TDownloadItem, TCredentials, TResponseInfo, TDownloadSize, TLinkChecker>
}
