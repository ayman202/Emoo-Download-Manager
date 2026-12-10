package com.emoodownloadmanager.emoo.desktop.cli.nativemessaging

import com.emoodownloadmanager.emoo.desktop.AppArguments
import com.emoodownloadmanager.emoo.desktop.cli.nativemessaging.install.NativeMessagingInstallCommand
import com.emoodownloadmanager.emoo.desktop.cli.nativemessaging.run.NativeMessagingRunRunCommand
import com.emoodownloadmanager.emoo.desktop.cli.nativemessaging.uninstall.NativeMessagingUninstallCommand
import com.github.ajalt.clikt.command.SuspendingCliktCommand
import com.github.ajalt.clikt.core.subcommands

class NativeMessagingCommand : SuspendingCliktCommand(
    "native-messaging"
) {

    init {
        subcommands(
            NativeMessagingInstallCommand(),
            NativeMessagingUninstallCommand(),
            NativeMessagingRunRunCommand(),
        )
    }

    override suspend fun run() = Unit
}

