package com.emoodownloadmanager.emoo.android.pages.settings

import com.emoodownloadmanager.emoo.android.pages.onboarding.permissions.EmooDMPermissions
import com.emoodownloadmanager.emoo.android.storage.AppSettingsStorage
import com.emoodownloadmanager.emoo.android.ui.configurable.android.item.PermissionConfigurable
import com.emoodownloadmanager.emoo.android.util.pagemanager.PermissionsPageManager
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.ui.configurable.item.BooleanConfigurable
import com.emoodownloadmanager.emoo.shared.ui.configurable.item.NavigatableConfigurable
import com.emoodownloadmanager.emoo.shared.util.EmptyStringSource
import com.emoodownloadmanager.emoo.shared.util.asToggledStringSource
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import kotlinx.coroutines.flow.MutableStateFlow


object AndroidSettings {
    fun permissionSettings(
        permissionsPageManager: PermissionsPageManager
    ): NavigatableConfigurable {
        return NavigatableConfigurable(
            title = Res.string.permissions.asStringSource(),
            description = EmptyStringSource,
            onRequestNavigate = {
                permissionsPageManager.openPermissionsPage(false)
            },
        )
    }

    fun ignoreBatteryOptimizations(): PermissionConfigurable {
        val permission = EmooDMPermissions.BatteryOptimizationPermission
        return PermissionConfigurable(
            title = permission.title,
            description = permission.description,
            backedBy = MutableStateFlow(permission),
        )
    }
    fun cameraPermission(): PermissionConfigurable {
        val permission = EmooDMPermissions.cameraPermission
        return PermissionConfigurable(
            title = permission.title,
            description = permission.description,
            backedBy = MutableStateFlow(permission),
        )
    }

    fun browserIconInLauncher(
        appSettingsStorage: AppSettingsStorage
    ): BooleanConfigurable {
        return BooleanConfigurable(
            title = Res.string.settings_browser_in_launcher.asStringSource(),
            description = Res.string.settings_browser_in_launcher_description.asStringSource(),
            backedBy = appSettingsStorage.browserIconInLauncher,
            describe = {
                it.asToggledStringSource()
            }
        )

    }

    fun onlyDownloadOnWifi(
        appSettingsStorage: AppSettingsStorage
    ): BooleanConfigurable {
        return BooleanConfigurable(
            title = Res.string.settings_only_download_on_wifi.asStringSource(),
            description = Res.string.settings_only_download_on_wifi_description.asStringSource(),
            backedBy = appSettingsStorage.onlyDownloadOnWifi,
            describe = {
                it.asToggledStringSource()
            }
        )
    }
}
