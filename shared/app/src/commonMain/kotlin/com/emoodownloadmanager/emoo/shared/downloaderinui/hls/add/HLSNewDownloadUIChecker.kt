package com.emoodownloadmanager.emoo.shared.downloaderinui.hls.add

import com.emoodownloadmanager.emoo.shared.downloaderinui.DownloadSize
import com.emoodownloadmanager.emoo.shared.downloaderinui.add.NewDownloadUiChecker
import com.emoodownloadmanager.emoo.shared.downloaderinui.LinkCheckerFactory
import com.emoodownloadmanager.emoo.downloader.downloaditem.hls.HLSDownloadCredentials
import com.emoodownloadmanager.emoo.shared.downloaderinui.hls.HLSLinkChecker
import com.emoodownloadmanager.emoo.downloader.downloaditem.hls.HLSResponseInfo
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import kotlinx.coroutines.CoroutineScope

class HLSNewDownloadUIChecker(
    initCredentials: HLSDownloadCredentials,
    linkCheckerFactory: LinkCheckerFactory<HLSDownloadCredentials, HLSResponseInfo, DownloadSize.Duration, HLSLinkChecker>,
    initialFolder: String,
    initialName: String,
    downloadSystem: DownloadSystem,
    scope: CoroutineScope,
) : NewDownloadUiChecker<HLSDownloadCredentials, HLSResponseInfo, DownloadSize.Duration, HLSLinkChecker>(
    initialCredentials = initCredentials,
    linkCheckerFactory = linkCheckerFactory,
    initialFolder = initialFolder,
    initialName = initialName,
    downloadSystem = downloadSystem,
    scope = scope,
) {
}
