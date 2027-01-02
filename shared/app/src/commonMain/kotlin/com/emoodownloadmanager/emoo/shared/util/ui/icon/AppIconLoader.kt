package com.emoodownloadmanager.emoo.shared.util.ui.icon

import com.emoodownloadmanager.emoo.resources.icons.AppIcon
import com.emoodownloadmanager.emoo.resources.icons.EmooDMIcons
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.contants.ICON_PROTOCOL

internal const val APP_ICON_RESOURCE_PATH =
    "/com/emoodownloadmanager/emoo/resources/app_icon.png"

internal expect fun loadAppIconSource(): IconSource

internal fun fallbackAppIconSource(): IconSource {
    return IconSource.VectorIconSource(
        value = EmooDMIcons.AppIcon,
        requiredTint = false,
        uri = "$ICON_PROTOCOL:appIcon",
    )
}