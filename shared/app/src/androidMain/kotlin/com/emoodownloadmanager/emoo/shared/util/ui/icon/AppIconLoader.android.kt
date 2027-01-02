package com.emoodownloadmanager.emoo.shared.util.ui.icon

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.contants.ICON_PROTOCOL

internal actual fun loadAppIconSource(): IconSource {
    return try {
        val stream = IconSource::class.java.getResourceAsStream(APP_ICON_RESOURCE_PATH)
            ?: Thread.currentThread().contextClassLoader
                ?.getResourceAsStream(APP_ICON_RESOURCE_PATH.removePrefix("/"))
            ?: return fallbackAppIconSource()
        val bitmap = stream.use { BitmapFactory.decodeStream(it) } ?: return fallbackAppIconSource()
        IconSource.PainterIconSource(
            value = BitmapPainter(bitmap.asImageBitmap()),
            requiredTint = false,
            uri = "$ICON_PROTOCOL:appIcon",
        )
    } catch (_: Throwable) {
        fallbackAppIconSource()
    }
}