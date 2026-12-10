package com.emoodownloadmanager.emoo.desktop.ui.configurable.platform

import com.emoodownloadmanager.emoo.desktop.ui.configurable.platform.item.FontConfigurable
import com.emoodownloadmanager.emoo.shared.ui.configurable.item.ProxyConfigurable
import com.emoodownloadmanager.emoo.desktop.ui.configurable.platform.renderer.FontConfigurableRenderer
import com.emoodownloadmanager.emoo.desktop.ui.configurable.comon.renderer.ProxyConfigurableRenderer
import com.emoodownloadmanager.emoo.shared.ui.configurable.Configurable
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableRenderer
import com.emoodownloadmanager.emoo.shared.ui.configurable.ContainsConfigurableRenderers

data class DesktopConfigurableRenderers(
    val fontConfigurableRenderer: ConfigurableRenderer<FontConfigurable>,
) : ContainsConfigurableRenderers {
    override fun getAllRenderers(): Map<Configurable.Key, ConfigurableRenderer<*>> {
        return mapOf(
            FontConfigurable.Key to fontConfigurableRenderer,
        )
    }
}

val PlatformConfigurableRenderersForDesktop = DesktopConfigurableRenderers(
    fontConfigurableRenderer = FontConfigurableRenderer,
)
