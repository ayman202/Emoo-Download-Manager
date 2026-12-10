package com.emoodownloadmanager.emoo.shared.storage.impl

import androidx.datastore.core.DataStore
import com.emoodownloadmanager.emoo.shared.storage.ILastSavedLocationsStorage
import com.emoodownloadmanager.emoo.shared.storage.ISelectQueueStorage
import com.emoodownloadmanager.emoo.shared.storage.SelectQueueSettings
import com.emoodownloadmanager.emoo.shared.util.ConfigBaseSettingsByJson
import kotlinx.coroutines.flow.MutableStateFlow

class SelectQueueStorage(
    dataStore: DataStore<SelectQueueSettings>
) : ConfigBaseSettingsByJson<SelectQueueSettings>(dataStore), ISelectQueueStorage {
    override val selectQueueSettings: MutableStateFlow<SelectQueueSettings> = data
}
