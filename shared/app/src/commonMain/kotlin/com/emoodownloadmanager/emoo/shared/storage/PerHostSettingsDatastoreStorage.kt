package com.emoodownloadmanager.emoo.shared.storage

import androidx.datastore.core.DataStore
import com.emoodownloadmanager.emoo.shared.util.ConfigBaseSettingsByJson
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.IPerHostSettingsStorage
import com.emoodownloadmanager.emoo.shared.util.perhostsettings.PerHostSettingsItem
import kotlinx.coroutines.flow.MutableStateFlow

class PerHostSettingsDatastoreStorage(
    dataStore: DataStore<List<PerHostSettingsItem>>,
) : IPerHostSettingsStorage, ConfigBaseSettingsByJson<List<PerHostSettingsItem>>(dataStore) {
    override val perHostSettingsFlow: MutableStateFlow<List<PerHostSettingsItem>> = data
}
