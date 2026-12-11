package com.emoodownloadmanager.emoo.android.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.emoodownloadmanager.emoo.android.ui.configurable.comon.CommonConfigurableRenderersForAndroid
import com.emoodownloadmanager.emoo.android.ui.configurable.comon.ConfigurableRenderersForAndroid
import com.emoodownloadmanager.emoo.android.util.AppInfo
import com.emoodownloadmanager.emoo.shared.repository.BaseAppRepository
import com.emoodownloadmanager.emoo.shared.storage.appsettings.BaseAppSettingsStorage
import com.emoodownloadmanager.emoo.shared.ui.ProvideCommonSettings
import com.emoodownloadmanager.emoo.shared.ui.ProvideSizeUnits
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableRendererRegistry
import com.emoodownloadmanager.emoo.shared.ui.theme.EmooDownloaderTheme
import com.emoodownloadmanager.emoo.shared.ui.theme.ThemeManager
import com.emoodownloadmanager.emoo.shared.ui.widget.NotificationManager
import com.emoodownloadmanager.emoo.shared.ui.widget.ProvideLanguageManager
import com.emoodownloadmanager.emoo.shared.ui.widget.ProvideNotificationManager
import com.emoodownloadmanager.emoo.shared.util.PopUpContainer
import com.emoodownloadmanager.emoo.shared.util.ResponsiveBox
import com.emoodownloadmanager.emoo.shared.util.ui.ProvideDebugInfo
import com.emoodownloadmanager.emoo.util.compose.IIconResolver
import com.emoodownloadmanager.emoo.util.compose.localizationmanager.LanguageManager
import kotlin.collections.component1
import kotlin.collections.component2

@Composable
fun EmooDownloadManagerApplicationContent(
    languageManager: LanguageManager,
    themeManager: ThemeManager,
    appSettingsStorage: BaseAppSettingsStorage,
    iconResolver: IIconResolver,
    appRepository: BaseAppRepository,
    notificationManager: NotificationManager,
    content: @Composable () -> Unit,
) {
    val configurableRendererRegistry = remember {
        ConfigurableRendererRegistry {
            listOf(
                CommonConfigurableRenderersForAndroid,
                ConfigurableRenderersForAndroid
            ).forEach {
                it.getAllRenderers().forEach { (key, renderer) ->
                    this.register(key, renderer)
                }
            }
        }
    }
    ProvideDebugInfo(AppInfo.isInDebugMode) {
        ProvideLanguageManager(languageManager) {
            ProvideCommonSettings(
                appSettings = appSettingsStorage,
                iconProvider = iconResolver,
                configurableRendererRegistry = configurableRendererRegistry,
            ) {
                ProvideNotificationManager(notificationManager) {
                    val myColors by themeManager.currentThemeColor.collectAsState()
                    val uiScale by appSettingsStorage.uiScale.collectAsState()
                    EmooDownloaderTheme(
                        myColors = myColors,
                        fontFamily = null,
                        uiScale = uiScale,
                    ) {
                        ResponsiveBox {
                            ProvideSizeUnits(
                                appRepository
                            ) {
                                PopUpContainer {
                                    content()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
