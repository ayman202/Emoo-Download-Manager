package com.emoodownloadmanager.emoo.shared.util.ui.icon

import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.contants.ICON_PROTOCOL
import javax.imageio.ImageIO

internal actual fun loadAppIconSource(): IconSource {
    return try {
        val stream = IconSource::class.java.getResourceAsStream(APP_ICON_RESOURCE_PATH)
            ?: Thread.currentThread().contextClassLoader
                ?.getResourceAsStream(APP_ICON_RESOURCE_PATH.removePrefix("/"))
            ?: return fallbackAppIconSource()
        val bufferedImage = stream.use { ImageIO.read(it) } ?: return fallbackAppIconSource()
        IconSource.PainterIconSource(
            value = BitmapPainter(bufferedImage.toComposeImageBitmap()),
            requiredTint = false,
            uri = "$ICON_PROTOCOL:appIcon",
        )
    } catch (_: Throwable) {
        fallbackAppIconSource()
    }
}