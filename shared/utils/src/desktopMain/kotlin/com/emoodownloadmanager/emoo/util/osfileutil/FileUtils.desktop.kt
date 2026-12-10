package com.emoodownloadmanager.emoo.util.osfileutil

import com.emoodownloadmanager.emoo.util.platform.Platform
import com.emoodownloadmanager.emoo.util.platform.asDesktop

actual fun getPlatformFileUtil(): FileUtils {
    return when (Platform.asDesktop()) {
        Platform.Desktop.Windows -> WindowsFileUtils()
        Platform.Desktop.Linux -> LinuxFileUtils()
        Platform.Desktop.MacOS -> MacOsFileUtils()
    }
}
