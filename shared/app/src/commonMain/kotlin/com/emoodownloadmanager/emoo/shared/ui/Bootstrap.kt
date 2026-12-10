package com.emoodownloadmanager.emoo.shared.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.emoodownloadmanager.emoo.shared.repository.BaseAppRepository
import com.emoodownloadmanager.emoo.shared.storage.appsettings.BaseAppSettingsStorage
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableRendererRegistry
import com.emoodownloadmanager.emoo.shared.ui.configurable.LocalConfigurationRendererRegistry
import com.emoodownloadmanager.emoo.shared.util.LocalUseRelativeDateTime
import com.emoodownloadmanager.emoo.shared.util.ProvideSizeAndSpeedUnit
import com.emoodownloadmanager.emoo.util.compose.IIconResolver
import com.emoodownloadmanager.emoo.util.compose.LocalIconFromUriResolver


@Composable
fun ProvideCommonSettings(
    appSettings: BaseAppSettingsStorage,
    iconProvider: IIconResolver,
    configurableRendererRegistry: ConfigurableRendererRegistry,
    content: @Composable () -> Unit,
) {
    val useNativeDateTime by appSettings.useRelativeDateTime.collectAsState()
    CompositionLocalProvider(
        LocalUseRelativeDateTime provides useNativeDateTime,
        LocalIconFromUriResolver provides iconProvider,
        LocalConfigurationRendererRegistry provides configurableRendererRegistry,
    ) {
        content()
    }
}

@Composable
fun ProvideSizeUnits(
    appRepository: BaseAppRepository,
    content: @Composable () -> Unit,
) {
    ProvideSizeAndSpeedUnit(
        sizeUnitConfig = appRepository.sizeUnit.collectAsState().value,
        speedUnitConfig = appRepository.speedUnit.collectAsState().value,
        content = content
    )
}
