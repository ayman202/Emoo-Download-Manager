package com.emoodownloadmanager.emoo.desktop.storage

import com.emoodownloadmanager.emoo.shared.storage.IExtraQueueSettings
import com.emoodownloadmanager.emoo.util.desktop.poweraction.ContainsPowerActionConfigOnFinish
import com.emoodownloadmanager.emoo.util.desktop.poweraction.PowerActionConfig
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

@Serializable
data class DesktopExtraQueueSettings(
    override val id: Long,
    val powerActionTypeOnFinish: PowerActionConfig.Type? = null,
    val powerActionUseForceOnFinish: Boolean = false,
) : IExtraQueueSettings, ContainsPowerActionConfigOnFinish {

    override fun getPowerActionConfigOnFinish() = powerActionTypeOnFinish?.let {
        PowerActionConfig(
            powerActionTypeOnFinish,
            powerActionUseForceOnFinish,
        )
    }

    companion object : IExtraQueueSettings.DataClassDefinitions<DesktopExtraQueueSettings> {
        override fun createDefault(id: Long) = DesktopExtraQueueSettings(id)
        override val serializer: KSerializer<DesktopExtraQueueSettings> = DesktopExtraQueueSettings.serializer()
    }
}
