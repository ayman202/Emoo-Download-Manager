package com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.desktop.ui.configurable.ConfigTemplate
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.TitleAndDescription
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableUiProps
import com.emoodownloadmanager.emoo.shared.ui.configurable.item.NavigatableConfigurable
import com.emoodownloadmanager.emoo.shared.ui.widget.ActionButton
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource

object PerHostSettingsConfigurableRenderer : ConfigurableRenderer<NavigatableConfigurable> {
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
            modifier = configurableUiProps.modifier.padding(configurableUiProps.itemPaddingValues),
            title = {
                TitleAndDescription(cfg)
            },
            value = {
                ActionButton(
                    myStringResource(Res.string.change),
                    onClick = onRequestOpenConfigWindow,
                )
            },
        )
    }

}
