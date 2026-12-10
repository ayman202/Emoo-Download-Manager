package com.emoodownloadmanager.emoo.shared.util.downloadlocation

import com.emoodownloadmanager.emoo.shared.util.SystemDownloadLocationProvider
import com.emoodownloadmanager.emoo.util.platform.Platform
import com.emoodownloadmanager.emoo.util.platform.asDesktop

actual fun getPlatformDownloadLocationProvider(): SystemDownloadLocationProvider {
    return when (Platform.asDesktop()) {
        Platform.Desktop.Windows -> WindowsDownloadLocationProvider()
        Platform.Desktop.Linux -> LinuxDownloadLocationProvider()
        Platform.Desktop.MacOS -> MacDownloadLocationProvider()
    }
}
