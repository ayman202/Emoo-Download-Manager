package com.emoodownloadmanager.emoo.desktop.cli.download.add.http

import com.emoodownloadmanager.emoo.desktop.cli.download.add.shared.BaseNewDownload
import com.emoodownloadmanager.emoo.integration.model.HttpDownloadCredentialsFromIntegration
import com.emoodownloadmanager.emoo.integration.model.IDownloadCredentialsFromIntegration

class NewHttpDownload : BaseNewDownload("http") {
    val link by linkOption()
    val headers by headersOption()

    override fun createDownload(): IDownloadCredentialsFromIntegration {
        return HttpDownloadCredentialsFromIntegration(
            link = link,
            headers = headers.toMap(),
            downloadPage = downloadPage,
        )
    }
}
