package com.emoodownloadmanager.emoo.desktop.cli.nativemessaging.uninstall

import com.emoodownloadmanager.emoo.desktop.AppArguments
import com.emoodownloadmanager.emoo.desktop.nativemessaging.NativeMessaging
import com.emoodownloadmanager.emoo.desktop.nativemessaging.host.NativeMessagingHostLauncher
import com.github.ajalt.clikt.command.SuspendingCliktCommand
import com.github.ajalt.clikt.core.Context
import kotlinx.serialization.json.Json

class NativeMessagingUninstallCommand : SuspendingCliktCommand(
    "uninstall"
) {

    override fun help(context: Context): String = "Uninstalls the native messaging host manifest file"

    override suspend fun run() {
        NativeMessaging.getDefault(Json).uninstallManifests()
    }
}
