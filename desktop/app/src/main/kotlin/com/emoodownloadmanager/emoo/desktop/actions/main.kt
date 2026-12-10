package com.emoodownloadmanager.emoo.desktop.actions

import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.shared.util.SharedConstants
import com.emoodownloadmanager.emoo.desktop.di.Di
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.desktop.utils.AppInfo
import com.emoodownloadmanager.emoo.desktop.utils.DesktopEntryCreator
import com.emoodownloadmanager.emoo.desktop.utils.isAppInstalled
import com.emoodownloadmanager.emoo.desktop.window.Browser
import com.emoodownloadmanager.emoo.util.compose.action.MenuItem
import com.emoodownloadmanager.emoo.util.compose.action.buildMenu
import com.emoodownloadmanager.emoo.util.compose.action.simpleAction
import com.emoodownloadmanager.emoo.shared.util.getIcon
import com.emoodownloadmanager.emoo.shared.util.getName
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.action.createCheckForUpdateAction
import com.emoodownloadmanager.emoo.shared.action.createDownloadFromClipboardAction
import com.emoodownloadmanager.emoo.shared.action.createNewDownloadAction
import com.emoodownloadmanager.emoo.shared.action.createNewQueueAction
import com.emoodownloadmanager.emoo.shared.action.createOpenAboutPage
import com.emoodownloadmanager.emoo.shared.action.createOpenBatchDownloadAction
import com.emoodownloadmanager.emoo.shared.action.createOpenOpenSourceThirdPartyLibrariesPage
import com.emoodownloadmanager.emoo.shared.action.createOpenQueuesAction
import com.emoodownloadmanager.emoo.shared.action.createOpenSettingsAction
import com.emoodownloadmanager.emoo.shared.action.createOpenTranslatorsPageAction
import com.emoodownloadmanager.emoo.shared.action.createPerHostSettingsPage
import com.emoodownloadmanager.emoo.shared.action.createRequestExitAction
import com.emoodownloadmanager.emoo.shared.action.createSpeedLimitGroupAction
import com.emoodownloadmanager.emoo.shared.action.createStartQueueGroupAction
import com.emoodownloadmanager.emoo.shared.action.createStopQueueGroupAction
import com.emoodownloadmanager.emoo.downloader.queue.activeQueuesFlow
import com.emoodownloadmanager.emoo.util.URLOpener
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.desktop.PlatformAppActivator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import org.koin.core.component.get

private val appComponent = Di.get<AppComponent>()
private val scope = Di.get<CoroutineScope>()
private val downloadSystem = appComponent.downloadSystem

private val activeQueuesFlow = downloadSystem
    .queueManager
    .activeQueuesFlow()
    .stateIn(
        scope,
        SharingStarted.WhileSubscribed(),
        emptyList()
    )

// desktop
val stopAllAction = createDesktopStopAllAction(scope, downloadSystem, appComponent, activeQueuesFlow)
val newDownloadAction = createNewDownloadAction(appComponent)
val newDownloadFromClipboardAction = createDownloadFromClipboardAction(appComponent)
val createDesktopEntryAction = simpleAction(
    Res.string.create_desktop_entry.asStringSource(),
    MyIcons.applicationFile,
    checkEnable = MutableStateFlow(AppInfo.isAppInstalled())
) {
    DesktopEntryCreator.createLinuxDesktopEntry()
}
val showDownloadList = simpleAction(
    Res.string.show_downloads.asStringSource(),
    MyIcons.download,
) {
    PlatformAppActivator.active()
    appComponent.openHome()
}
val browserIntegrations = MenuItem.SubMenu(
    title = Res.string.download_browser_integration.asStringSource(),
    icon = MyIcons.download,
    items = buildMenu {
        for (browserExtension in SharedConstants.browserIntegrations) {
            item(
                title = browserExtension.type.getName().asStringSource(),
                icon = browserExtension.type.getIcon(),
                onClick = {
                    val browser = Browser.getBrowserByType(browserExtension.type)
                    val success = browser?.openLink(browserExtension.url) == true
                    if (!success) {
                        URLOpener.openUrl(browserExtension.url)
                    }
                }
            )
        }
    }
)


// commonUsage but with desktop implementations
val newQueueAction = createNewQueueAction(scope, appComponent)
val openQueuesAction = createOpenQueuesAction(appComponent)
val openTranslators = createOpenTranslatorsPageAction(appComponent)
val openAboutAction = createOpenAboutPage(appComponent)
val checkForUpdateAction = createCheckForUpdateAction(appComponent.updater)
val gotoSettingsAction = createOpenSettingsAction(appComponent)
val useSpeedLimiterAction = createSpeedLimitGroupAction(appComponent.appRepository)
val perHostSettings = createPerHostSettingsPage(appComponent)
val requestExitAction = createRequestExitAction(scope, appComponent)
val startQueueGroupAction = createStartQueueGroupAction(scope, appComponent.downloadSystem.queueManager)
val stopQueueGroupAction = createStopQueueGroupAction(scope, activeQueuesFlow)
val batchDownloadAction = createOpenBatchDownloadAction(appComponent)
val openOpenSourceThirdPartyLibraries = createOpenOpenSourceThirdPartyLibrariesPage(appComponent)
