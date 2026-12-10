package com.emoodownloadmanager.emoo.android.ui.configurable.android.item

import com.emoodownloadmanager.emoo.android.pages.onboarding.permissions.AppPermission
import com.emoodownloadmanager.emoo.shared.ui.configurable.Configurable
import com.emoodownloadmanager.emoo.shared.util.EmptyStringSource
import com.emoodownloadmanager.emoo.util.compose.StringSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class PermissionConfigurable(
    title: StringSource,
    description: StringSource,
    backedBy: MutableStateFlow<AppPermission>,
    describe: () -> StringSource = { EmptyStringSource },
    enabled: StateFlow<Boolean> = DefaultEnabledValue,
    visible: StateFlow<Boolean> = DefaultVisibleValue,
) : Configurable<AppPermission>(
    title = title,
    description = description,
    backedBy = backedBy,
    describe = {
        describe()
    },
    enabled = enabled,
    visible = visible,
) {
    object Key : Configurable.Key

    override fun getKey() = Key
}
