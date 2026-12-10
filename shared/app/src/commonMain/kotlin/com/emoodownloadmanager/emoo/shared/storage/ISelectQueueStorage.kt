package com.emoodownloadmanager.emoo.shared.storage

import com.emoodownloadmanager.emoo.downloader.queue.DefaultQueueInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.Serializable

interface ISelectQueueStorage {
    val selectQueueSettings: MutableStateFlow<SelectQueueSettings>
}

@Serializable
data class SelectQueueSettings(
    val queue: Long? = DefaultQueueInfo.ID,
    val startQueue: Boolean = false,
)
