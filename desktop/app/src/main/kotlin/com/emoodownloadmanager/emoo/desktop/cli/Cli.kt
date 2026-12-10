package com.emoodownloadmanager.emoo.desktop.cli

import com.emoodownloadmanager.emoo.desktop.AppArguments
import com.emoodownloadmanager.emoo.desktop.cli.download.Download
import com.emoodownloadmanager.emoo.desktop.cli.gui.Gui
import com.emoodownloadmanager.emoo.desktop.cli.nativemessaging.NativeMessagingCommand
import com.emoodownloadmanager.emoo.desktop.utils.AppInfo
import com.emoodownloadmanager.emoo.desktop.utils.AppProperties
import com.emoodownloadmanager.emoo.desktop.utils.EntryType
import com.emoodownloadmanager.emoo.desktop.utils.EntrypointInitializer
import com.emoodownloadmanager.emoo.desktop.utils.isInDebugMode
import com.github.ajalt.clikt.command.SuspendingCliktCommand
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.versionOption
import com.emoodownloadmanager.emoo.util.logger.AppLogger

class Cli : SuspendingCliktCommand("EmooDownloadManagerCli") {

    val debug by option(AppArguments.Args.DEBUG).flag()

    init {
        versionOption(AppInfo.version.toString())
        subcommands(
            Gui(),
            Download(),
            NativeMessagingCommand(),
        )
    }

    override suspend fun run() {
        EntrypointInitializer.boot(
            debug = debug,
            entryType = EntryType.CLI,
        )
    }

}
