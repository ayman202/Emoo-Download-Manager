package com.emoodownloadmanager.emoo.shared.downloaderinui.add

import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloadSize
import com.emoodownloadmanager.emoo.shared.downloaderinui.LinkChecker
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.downloader.connection.IResponseInfo
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadItem
import kotlinx.coroutines.CoroutineScope

interface NewDownloadInputsFactory<
        TDownloadItem : IDownloadItem,
        TCredentials : IDownloadCredentials,
        TResponseInfoType : IResponseInfo,
        TDownloadSize : DownloadSize,
        TLinkChecker : LinkChecker<TCredentials, TResponseInfoType, TDownloadSize>,
        TNewDownloadInputs : NewDownloadInputs<
                TDownloadItem,
                TCredentials,
                TResponseInfoType,
                TDownloadSize,
                TLinkChecker,
                >
        > {
    fun createNewDownloadInputs(
        initialCredentials: TCredentials,
        initialFolder: String,
        initialName: String,
        downloadSystem: DownloadSystem,
        scope: CoroutineScope
    ): TNewDownloadInputs
}
