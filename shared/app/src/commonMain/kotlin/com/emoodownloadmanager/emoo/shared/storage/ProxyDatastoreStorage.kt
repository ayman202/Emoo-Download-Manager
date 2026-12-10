package com.emoodownloadmanager.emoo.shared.storage

import androidx.datastore.core.DataStore
import com.emoodownloadmanager.emoo.shared.util.ConfigBaseSettingsByJson
import com.emoodownloadmanager.emoo.shared.util.proxy.IProxyStorage
import com.emoodownloadmanager.emoo.shared.util.proxy.ProxyData

class ProxyDatastoreStorage(
    dataStore: DataStore<ProxyData>,
) : IProxyStorage, ConfigBaseSettingsByJson<ProxyData>(dataStore) {
    override val proxyDataFlow = data
}
