package com.emoodownloadmanager.emoo.shared.pages.home

import com.emoodownloadmanager.emoo.util.compose.StringSource

data class CopyDownloadAsQRCode(
    val title: StringSource,
    val qrCode: String,
)
