package com.emoodownloadmanager.emoo.android.storage

import androidx.datastore.core.DataStore
import com.emoodownloadmanager.emoo.android.pages.home.HomePageStateToPersist
import com.emoodownloadmanager.emoo.android.pages.home.sortBy
import com.emoodownloadmanager.emoo.shared.util.ConfigBaseSettingsByJson

class HomePageStorage(
    dataStore: DataStore<HomePageStateToPersist>,
) : ConfigBaseSettingsByJson<HomePageStateToPersist>(
    dataStore = dataStore,
) {
    val sortBy = from(HomePageStateToPersist.sortBy)
}
