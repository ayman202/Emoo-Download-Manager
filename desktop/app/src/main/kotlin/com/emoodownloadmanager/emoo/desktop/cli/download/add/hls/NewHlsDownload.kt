package com.emoodownloadmanager.emoo.desktop.cli.download.add.hls

import com.emoodownloadmanager.emoo.desktop.cli.download.add.shared.BaseNewDownload
import com.emoodownloadmanager.emoo.integration.model.HLSDownloadCredentialsFromIntegration
import com.emoodownloadmanager.emoo.integration.model.IDownloadCredentialsFromIntegration

class NewHlsDownload : BaseNewDownload("hls") {

    val link by linkOption()
    val headers by headersOption()


    override fun createDownload(): IDownloadCredentialsFromIntegration {
        return HLSDownloadCredentialsFromIntegration(
            link = link,
            headers = headers.toMap(),
            downloadPage = downloadPage,
        )
    }
}
