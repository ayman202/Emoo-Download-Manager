package com.emoodownloadmanager.emoo.shared.pages.enterurl

import com.emoodownloadmanager.emoo.shared.downloaderinui.TADownloaderInUI

sealed interface DownloaderSelection {
    data object Auto : DownloaderSelection
    data class Fixed(
        val downloaderInUi: TADownloaderInUI,
    ) : DownloaderSelection
}
