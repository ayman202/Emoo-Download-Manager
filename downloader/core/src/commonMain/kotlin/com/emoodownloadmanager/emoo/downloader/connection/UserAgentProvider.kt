package com.emoodownloadmanager.emoo.downloader.connection

interface UserAgentProvider {
    fun getUserAgent(): String?
}
