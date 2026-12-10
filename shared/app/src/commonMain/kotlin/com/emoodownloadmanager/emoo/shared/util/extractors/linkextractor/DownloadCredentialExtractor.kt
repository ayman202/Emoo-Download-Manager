package com.emoodownloadmanager.emoo.shared.util.extractors.linkextractor

import com.emoodownloadmanager.emoo.shared.util.extractors.Extractor
import com.emoodownloadmanager.emoo.downloader.downloaditem.IDownloadCredentials


interface DownloadCredentialExtractor<T> : Extractor<T, List<IDownloadCredentials>> {
    override fun extract(input: T): List<IDownloadCredentials>
}

