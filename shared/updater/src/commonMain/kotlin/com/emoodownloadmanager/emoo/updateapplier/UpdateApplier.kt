package com.emoodownloadmanager.emoo.updateapplier

import com.emoodownloadmanager.emoo.updatechecker.UpdateInfo

interface UpdateApplier {
    fun updateSupported(): Boolean
    suspend fun applyUpdate(updateInfo: UpdateInfo)
    suspend fun cleanup()
}