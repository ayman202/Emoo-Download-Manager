package com.emoodownloadmanager.emoo.android.ui.configurable.android

import com.emoodownloadmanager.emoo.android.ui.configurable.android.item.PermissionConfigurable
import com.emoodownloadmanager.emoo.shared.ui.configurable.Configurable
import com.emoodownloadmanager.emoo.shared.ui.configurable.ConfigurableRenderer
import com.emoodownloadmanager.emoo.shared.ui.configurable.ContainsConfigurableRenderers

data class AndroidConfigurableRenderers(
    val permissionConfigurableRenderers: ConfigurableRenderer<PermissionConfigurable>,
) : ContainsConfigurableRenderers {
    override fun getAllRenderers(): Map<Configurable.Key, ConfigurableRenderer<*>> {
        return mapOf(
            PermissionConfigurable.Key to permissionConfigurableRenderers,
        )
    }
}
