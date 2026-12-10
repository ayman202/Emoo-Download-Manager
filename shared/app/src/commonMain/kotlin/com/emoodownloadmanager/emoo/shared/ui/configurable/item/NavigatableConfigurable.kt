package com.emoodownloadmanager.emoo.shared.ui.configurable.item

import com.emoodownloadmanager.emoo.shared.ui.configurable.Configurable
import com.emoodownloadmanager.emoo.shared.util.EmptyStringSource
import com.emoodownloadmanager.emoo.util.compose.StringSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class NavigatableConfigurable(
    title: StringSource,
    description: StringSource,
    val onRequestNavigate: () -> Unit,
    enabled: StateFlow<Boolean> = DefaultEnabledValue,
    visible: StateFlow<Boolean> = DefaultVisibleValue,
) : Configurable<Unit>(
    title = title,
    description = description,
    backedBy = MutableStateFlow(Unit),
    describe = { EmptyStringSource },
    enabled = enabled,
    visible = visible,
) {
    object Key : Configurable.Key

    override fun getKey() = Key
}
