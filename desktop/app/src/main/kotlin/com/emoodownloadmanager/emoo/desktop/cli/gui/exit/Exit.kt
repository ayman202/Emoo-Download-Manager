package com.emoodownloadmanager.emoo.desktop.cli.gui.exit

import com.emoodownloadmanager.emoo.desktop.AppArguments
import com.emoodownloadmanager.emoo.desktop.utils.singleInstance.SingleInstanceManager
import com.github.ajalt.clikt.command.SuspendingCliktCommand

class Exit : SuspendingCliktCommand(AppArguments.Commands.EXIT) {
    override suspend fun run() {
        val singleInstance = SingleInstanceManager.get()
        runCatching {
            singleInstance.singleInstanceService().useService {
                it.exit()
            }
        }
    }
}
