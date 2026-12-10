package com.emoodownloadmanager.emoo.shared.storage.impl

import androidx.datastore.core.DataStore
import com.emoodownloadmanager.emoo.shared.storage.DnsSettings
import com.emoodownloadmanager.emoo.shared.storage.IDNSSettingsStorage
import com.emoodownloadmanager.emoo.shared.util.ConfigBaseSettingsByJson
import com.emoodownloadmanager.emoo.shared.util.dns.DNSOption
import com.emoodownloadmanager.emoo.shared.util.dns.DnsOptionProvider
import com.emoodownloadmanager.emoo.shared.util.dns.toDnsOptionOrDefault
import com.emoodownloadmanager.emoo.util.singleEntryCache
import kotlinx.coroutines.flow.MutableStateFlow

class DNSStorage(
    dataStore: DataStore<DnsSettings>,
) : IDNSSettingsStorage,
    ConfigBaseSettingsByJson<DnsSettings>(dataStore),
    DnsOptionProvider {
    override val dnsSettingsFlow: MutableStateFlow<DnsSettings> = data

    val lastCachedValue = singleEntryCache<DnsSettings, DNSOption>()
    override fun getDNSOption(): DNSOption {
        return lastCachedValue.getOrCreate(dnsSettingsFlow.value) {
            it.toDnsOptionOrDefault()
        }
    }
}
