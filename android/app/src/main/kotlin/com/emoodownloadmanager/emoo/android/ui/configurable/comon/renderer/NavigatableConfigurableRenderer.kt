package com.emoodownloadmanager.emoo.android.ui.configurable.comon.renderer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import com.emoodownloadmanager.emoo.android.ui.configurable.ConfigTemplate
import com.emoodownloadmanager.emoo.android.ui.configurable.NextIcon
import com.emoodownloadmanager.emoo.android.ui.configurable.TitleAndDescription
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableRenderer
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableUiProps
import com.emoodownloadmanager.emoo.shared.ui.configurable.item.NavigatableConfigurable

object NavigatableConfigurableRenderer : ConfigurableRenderer<NavigatableConfigurable> {
    @Composable
    override fun RenderConfigurable(
        configurable: NavigatableConfigurable,
        configurableUiProps: ConfigurableUiProps
    ) {
        RenderPerHostSettingsConfigurable(
            cfg = configurable,
            configurableUiProps = configurableUiProps,
            onRequestOpenConfigWindow = configurable.onRequestNavigate,
        )
    }

    @Composable
    private fun RenderPerHostSettingsConfigurable(
        cfg: NavigatableConfigurable,
        configurableUiProps: ConfigurableUiProps,
        onRequestOpenConfigWindow: () -> Unit
    ) {
//    val value by cfg.stateFlow.collectAsState()
//    val setValue = cfg::set
//    val enabled = isConfigEnabled()

        ConfigTemplate(
            modifier = configurableUiProps.modifier
                .clickable {
                    onRequestOpenConfigWindow()
                }
                .padding(configurableUiProps.itemPaddingValues),
            title = {
                TitleAndDescription(cfg)
            },
            value = {
                NextIcon()
            },
        )
    }

}
