package com.emoodownloadmanager.emoo.desktop.storage

import com.emoodownloadmanager.emoo.shared.storage.IExtraDownloadItemSettings
import com.emoodownloadmanager.emoo.util.desktop.poweraction.ContainsPowerActionConfigOnFinish
import com.emoodownloadmanager.emoo.util.desktop.poweraction.PowerActionConfig
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

@Serializable
data class DesktopExtraDownloadItemSettings(
    override val id: Long,
    val powerActionTypeOnFinish: PowerActionConfig.Type? = null,
    val powerActionUseForceOnFinish: Boolean = false,
) : IExtraDownloadItemSettings, ContainsPowerActionConfigOnFinish {

    override fun getPowerActionConfigOnFinish() = powerActionTypeOnFinish?.let {
        PowerActionConfig(
            powerActionTypeOnFinish,
            powerActionUseForceOnFinish,
        )
    }

    companion object : IExtraDownloadItemSettings.DataClassDefinitions<DesktopExtraDownloadItemSettings> {
        override fun createDefault(id: Long) = DesktopExtraDownloadItemSettings(id = id)
        override val serializer: KSerializer<DesktopExtraDownloadItemSettings> =
            DesktopExtraDownloadItemSettings.serializer()
    }
}
