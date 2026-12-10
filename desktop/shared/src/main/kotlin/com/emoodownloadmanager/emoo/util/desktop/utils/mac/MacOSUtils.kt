package com.emoodownloadmanager.emoo.util.desktop.utils.mac

import com.emoodownloadmanager.emoo.util.desktop.DesktopUtils
import com.emoodownloadmanager.emoo.util.desktop.poweraction.PowerAction
import com.emoodownloadmanager.emoo.util.desktop.poweraction.PowerActionMac
import com.emoodownloadmanager.emoo.util.execAndWait

class MacOSUtils : DesktopUtils {
    private val powerActionForMac = PowerActionMac()
    override fun openSystemProxySettings() {
        val commands = listOf(
            arrayOf("open", "x-apple.systempreferences:com.apple.Network-Settings.extension"),
            arrayOf("open", "/System/Library/PreferencePanes/Network.prefPane"),
            arrayOf("open", "/System/Preferences/Network")
        )

        for (command in commands) {
            if (execAndWait(command)) return
        }
    }

    override fun powerAction(): PowerAction {
        return powerActionForMac
    }
}
