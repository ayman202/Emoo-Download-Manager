package com.emoodownloadmanager.emoo.util.desktop.poweraction

import com.emoodownloadmanager.emoo.util.execAndWait

class PowerActionLinux : PowerAction {
    override fun initiate(config: PowerActionConfig): Boolean {
        return when (config.type) {
            PowerActionConfig.Type.Shutdown -> shutdown(config.force)
            PowerActionConfig.Type.Hibernate -> hibernate()
            PowerActionConfig.Type.Sleep -> sleep()
        }
    }

    private fun shutdown(force: Boolean): Boolean {
        val commands = listOf(
            arrayOf(
                "dbus-send", "--system", "--print-reply",
                "--dest=org.freedesktop.login1",
                "/org/freedesktop/login1",
                "org.freedesktop.login1.Manager.PowerOff",
                "boolean:true",
            ),
            arrayOf(
                "systemctl", "poweroff"
            ),
        )
        return runAny(commands)
    }

    private fun hibernate(): Boolean {
        val commands = listOf(
            arrayOf(
                "dbus-send", "--system", "--print-reply",
                "--dest=org.freedesktop.login1",
                "/org/freedesktop/login1",
                "org.freedesktop.login1.Manager.Hibernate",
                "boolean:true",
            ),
            arrayOf(
                "systemctl", "hibernate"
            ),
        )
        return runAny(commands)
    }

    private fun sleep(): Boolean {
        val commands = listOf(
            arrayOf(
                "dbus-send", "--system", "--print-reply",
                "--dest=org.freedesktop.login1",
                "/org/freedesktop/login1",
                "org.freedesktop.login1.Manager.Suspend",
                "boolean:true",
            ),
            arrayOf(
                "systemctl", "suspend"
            ),
        )
        return runAny(commands)
    }

    private fun runAny(commands: List<Array<String>>): Boolean {
        return commands.any { command ->
            runCatching {
                execAndWait(command)
            }.getOrElse { false }
        }
    }
}