package com.emoodownloadmanager.emoo.util.desktop

import com.emoodownloadmanager.emoo.util.desktop.poweraction.PowerAction
import com.emoodownloadmanager.emoo.util.desktop.utils.linux.LinuxUtils
import com.emoodownloadmanager.emoo.util.desktop.utils.mac.MacOSUtils
import com.emoodownloadmanager.emoo.util.desktop.utils.windows.WindowsUtils
import com.emoodownloadmanager.emoo.util.platform.Platform


interface DesktopUtils {
    fun openSystemProxySettings()
    fun powerAction(): PowerAction

    companion object : DesktopUtils by getDesktopUtilOfCurrentOS()
}

private fun getDesktopUtilOfCurrentOS(): DesktopUtils {
    val platform = Platform.getCurrentPlatform() as Platform.Desktop
    return when (platform) {
        Platform.Desktop.Windows -> WindowsUtils()
        Platform.Desktop.MacOS -> MacOSUtils()
        Platform.Desktop.Linux -> LinuxUtils()
    }
}

