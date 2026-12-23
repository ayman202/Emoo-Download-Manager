package com.emoodownloadmanager.emoo.util.desktop.poweraction

import com.emoodownloadmanager.emoo.util.execAndWait

class PowerActionMac : PowerAction {
    override fun initiate(config: PowerActionConfig): Boolean {
        return when (config.type) {
            PowerActionConfig.Type.Shutdown -> shutdown(config.force)
            PowerActionConfig.Type.Hibernate -> false
            PowerActionConfig.Type.Sleep -> sleep()
        }
    }

    private fun shutdown(force: Boolean): Boolean {
        return execAndWait(
            arrayOf(
                "osascript", "-e", "tell application \"System Events\" to shut down"
            )
        )
    }

    private fun sleep(): Boolean {
        return execAndWait(
            arrayOf(
                "osascript", "-e", "tell application \"System Events\" to sleep"
            )
        ) || execAndWait(arrayOf("pmset", "sleepnow"))
    }
}