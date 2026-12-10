package com.emoodownloadmanager.emoo.downloader.downloaditem.hls

import io.lindstrom.m3u8.model.MediaPlaylist
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobExtraConfig

data class HLSDownloadJobExtraConfig(
    val hlsManifest: MediaPlaylist? = null
) : DownloadJobExtraConfig
