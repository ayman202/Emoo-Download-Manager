package com.emoodownloadmanager.emoo.desktop.ui

import androidx.compose.runtime.*
import androidx.compose.ui.window.application
import com.emoodownloadmanager.emoo.desktop.AppArguments
import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.AppEffects
import com.emoodownloadmanager.emoo.desktop.actions.gotoSettingsAction
import com.emoodownloadmanager.emoo.desktop.actions.newDownloadFromClipboardAction
import com.emoodownloadmanager.emoo.desktop.actions.requestExitAction
import com.emoodownloadmanager.emoo.desktop.actions.showDownloadList
import com.emoodownloadmanager.emoo.desktop.actions.startQueueGroupAction
import com.emoodownloadmanager.emoo.desktop.actions.stopAllAction
import com.emoodownloadmanager.emoo.desktop.actions.stopQueueGroupAction
import com.emoodownloadmanager.emoo.desktop.actions.useSpeedLimiterAction
import com.emoodownloadmanager.emoo.desktop.pages.about.ShowAboutDialog
import com.emoodownloadmanager.emoo.desktop.pages.addDownload.ShowAddDownloadDialogs
import com.emoodownloadmanager.emoo.desktop.pages.batchdownload.BatchDownloadWindow
import com.emoodownloadmanager.emoo.desktop.pages.category.ShowCategoryDialogs
import com.emoodownloadmanager.emoo.desktop.pages.checksum.FileChecksumWindow
import com.emoodownloadmanager.emoo.desktop.pages.confirmexit.ConfirmExit
import com.emoodownloadmanager.emoo.desktop.pages.credits.translators.ShowTranslators
import com.emoodownloadmanager.emoo.desktop.pages.downloaderror.DownloadErrorDialog
import com.emoodownloadmanager.emoo.desktop.pages.editdownload.EditDownloadWindow
import com.emoodownloadmanager.emoo.desktop.pages.enterurl.EnterNewDownloadWindow
import com.emoodownloadmanager.emoo.desktop.pages.extenallibs.ShowOpenSourceLibraries
import com.emoodownloadmanager.emoo.desktop.pages.home.HomeWindow
import com.emoodownloadmanager.emoo.desktop.pages.newQueue.NewQueueDialog
import com.emoodownloadmanager.emoo.desktop.pages.perhostsettings.PerHostSettingsWindow
import com.emoodownloadmanager.emoo.desktop.pages.poweractionalert.PowerActionAlert
import com.emoodownloadmanager.emoo.desktop.pages.queue.QueuesWindow
import com.emoodownloadmanager.emoo.desktop.pages.settings.FontManager
import com.emoodownloadmanager.emoo.desktop.pages.settings.SettingWindow
import com.emoodownloadmanager.emoo.desktop.pages.singleDownloadPage.ShowDownloadDialogs
import com.emoodownloadmanager.emoo.desktop.pages.updater.ShowUpdaterDialog
import com.emoodownloadmanager.emoo.desktop.pages.videoquality.ToolDownloadNotification
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.CommonConfigurableRenderersForDesktop
import com.emoodownloadmanager.emoo.desktop.ui.configurable.platform.PlatformConfigurableRenderersForDesktop
import com.emoodownloadmanager.emoo.desktop.ui.widget.ShowMessageDialogs
import com.emoodownloadmanager.emoo.desktop.ui.widget.Tray
import com.emoodownloadmanager.emoo.desktop.utils.AppInfo
import com.emoodownloadmanager.emoo.desktop.utils.GlobalAppExceptionHandler
import com.emoodownloadmanager.emoo.desktop.utils.ProvideGlobalExceptionHandler
import com.emoodownloadmanager.emoo.desktop.utils.isInDebugMode
import com.emoodownloadmanager.emoo.shared.ui.ProvideCommonSettings
import com.emoodownloadmanager.emoo.shared.ui.ProvideSizeUnits
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableRendererRegistry
import com.emoodownloadmanager.emoo.shared.ui.theme.EmooDownloaderTheme
import com.emoodownloadmanager.emoo.shared.ui.theme.ThemeManager
import com.emoodownloadmanager.emoo.shared.ui.widget.NotificationManager
import com.emoodownloadmanager.emoo.shared.ui.widget.ProvideLanguageManager
import com.emoodownloadmanager.emoo.shared.ui.widget.ProvideNotificationManager
import com.emoodownloadmanager.emoo.shared.ui.widget.useNotification
import com.emoodownloadmanager.emoo.shared.util.mvi.HandleEffects
import com.emoodownloadmanager.emoo.shared.util.ui.ProvideDebugInfo
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.util.compose.action.buildMenu
import com.emoodownloadmanager.emoo.util.compose.localizationmanager.LanguageManager
import com.emoodownloadmanager.emoo.util.desktop.PlatformDockToggler
import com.emoodownloadmanager.emoo.util.desktop.mac.event.MacEventHandler
import com.emoodownloadmanager.emoo.util.platform.Platform
import com.emoodownloadmanager.emoo.util.platform.isMac
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import kotlin.time.Duration.Companion.seconds
import com.emoodownloadmanager.emoo.desktop.pages.videoquality.VideoQualityDialog
import com.emoodownloadmanager.emoo.desktop.pages.videoquality.VideoJobsNotification

object Ui : KoinComponent {
    val scope: CoroutineScope by inject()
    val appComponent: AppComponent = get()
    val themeManager: ThemeManager = get()
    val fontManager: FontManager = get()
    val languageManager: LanguageManager = get()
    val notificationManager: NotificationManager = get()
    fun boot(
        appArguments: AppArguments,
    ) {
        themeManager.boot()
        fontManager.boot()
        languageManager.boot()
        if (!appArguments.startSilent) {
            appComponent.openHome()
        }
        if (Platform.isMac()) {
            MacEventHandler.configure(
                onClickIcon = appComponent::activateHomeIfNotOpen,
                onAboutClick = {
                    appComponent.showAboutPage.value = true
                },
                onSettingsClick = appComponent::openSettings,
                onQuit = {
                    scope.launch { appComponent.requestExitApp() }
                }
            )
        }
    }

    fun start(
        globalAppExceptionHandler: GlobalAppExceptionHandler,
    ) {
        application {
            ProvideLocalProviders(
                languageManager = languageManager,
                appComponent = appComponent,
                themeManager = themeManager,
                fontManager = fontManager,
                globalAppExceptionHandler = globalAppExceptionHandler,
                notificationManager = notificationManager,
            ) {
                HandleEffectsForApp(appComponent)
                SystemTray(appComponent)

                HomeWindow(appComponent)
                SettingWindow(appComponent)
                QueuesWindow(appComponent)
                BatchDownloadWindow(appComponent)
                EditDownloadWindow(appComponent)
                EnterNewDownloadWindow(appComponent)
                ShowAddDownloadDialogs(appComponent)
                ShowDownloadDialogs(appComponent)
                ShowCategoryDialogs(appComponent)
                FileChecksumWindow(appComponent)
                ShowUpdaterDialog(appComponent.updater)
                ShowAboutDialog(appComponent)
                NewQueueDialog(appComponent)
                ShowMessageDialogs(appComponent)
                ShowOpenSourceLibraries(appComponent)
                ShowTranslators(appComponent)
                ConfirmExit(appComponent)
                PowerActionAlert(appComponent)
                PerHostSettingsWindow(appComponent)
                DownloadErrorDialog(appComponent)
                VideoQualityDialog(appComponent)
                ToolDownloadNotification(appComponent)
                VideoJobsNotification(appComponent)
            }
        }
    }
}

@Composable
private fun ProvideLocalProviders(
    languageManager: LanguageManager,
    themeManager: ThemeManager,
    fontManager: FontManager,
    appComponent: AppComponent,
    notificationManager: NotificationManager,
    globalAppExceptionHandler: GlobalAppExceptionHandler,
    content: @Composable () -> Unit
) {
    val theme by themeManager.currentThemeColor.collectAsState()
    val fontFamily by fontManager.currentFontFamily.collectAsState()
    val configurableRendererRegistry = remember {
        ConfigurableRendererRegistry {
            listOf(
                PlatformConfigurableRenderersForDesktop,
                CommonConfigurableRenderersForDesktop,
            ).forEach {
                it.getAllRenderers().forEach { (key, renderer) ->
                    this.register(key, renderer)
                }
            }
        }
    }
    ProvideDebugInfo(AppInfo.isInDebugMode()) {
        ProvideLanguageManager(languageManager) {
            ProvideCommonSettings(
                appSettings = appComponent.appSettings,
                configurableRendererRegistry = configurableRendererRegistry,
                iconProvider = appComponent.iconFromUriResolver
            ) {
                ProvideNotificationManager(notificationManager) {
                    EmooDownloaderTheme(
                        myColors = theme,
                        fontFamily = fontFamily,
                        uiScale = appComponent.uiScale.collectAsState().value
                    ) {
                        ProvideGlobalExceptionHandler(globalAppExceptionHandler) {
                            ProvideSizeUnits(appComponent.appRepository) {
                                content()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HandleEffectsForApp(appComponent: AppComponent) {
    val notificationManager = useNotification()
    val scope = rememberCoroutineScope()
    HandleEffects(appComponent) {
        when (it) {
            is AppEffects.SimpleNotificationNotification -> {
                scope.launch {
                    withTimeout(5.seconds) {
                        notificationManager.showNotification(it.notificationModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemTray(
    component: AppComponent,
) {
    val useSystemTray by component.useSystemTray.collectAsState()
    if (useSystemTray) {
        LaunchedEffect(Unit) { PlatformDockToggler.hide() }
        val menu = remember {
            buildMenu {
                +showDownloadList
                separator()
                +newDownloadFromClipboardAction
                separator()
                +startQueueGroupAction
                +stopQueueGroupAction
                +stopAllAction
                separator()
                +useSpeedLimiterAction
                +gotoSettingsAction
                separator()
                +requestExitAction
            }
        }
        Tray(
            icon = MyIcons.appIcon,
            tooltip = AppInfo.displayName,
            primaryAction = { showDownloadList.onClick() },
            menu = menu,
        )
    } else {
        LaunchedEffect(Unit) { PlatformDockToggler.show() }
    }
}
