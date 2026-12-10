package com.emoodownloadmanager.emoo.util.desktop.utils.linux

import com.emoodownloadmanager.emoo.util.desktop.DesktopUtils
import com.emoodownloadmanager.emoo.util.desktop.poweraction.PowerAction
import com.emoodownloadmanager.emoo.util.desktop.poweraction.PowerActionLinux
import com.emoodownloadmanager.emoo.util.execAndWait

class LinuxUtils : DesktopUtils {
    private val powerActionForLinux = PowerActionLinux()
    override fun openSystemProxySettings() {
        val desktopEnv = System.getenv("XDG_CURRENT_DESKTOP")
        when {
            desktopEnv?.contains("GNOME") ?: false -> {
                execAndWait(
                    arrayOf(
                        "gnome-control-center network"
                    )
                )
            }

            desktopEnv?.contains("KDE") ?: false -> {
                execAndWait(
                    arrayOf(
                        "systemsettings5 proxy"
                    )
                )
            }

            else -> {
                println("Can't open System Proxy Settings: Unsupported desktop environment: $desktopEnv")
            }
        }
    }

    override fun powerAction(): PowerAction {
        return powerActionForLinux
    }
}
