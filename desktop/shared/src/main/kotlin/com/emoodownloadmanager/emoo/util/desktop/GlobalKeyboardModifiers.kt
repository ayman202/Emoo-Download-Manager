package com.emoodownloadmanager.emoo.util.desktop

import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.platform.WindowInfo
import com.emoodownloadmanager.emoo.util.platform.Platform
import com.emoodownloadmanager.emoo.util.platform.isMac

fun isCtrlPressed(windowInfo: WindowInfo): Boolean {
    val keyboardModifiers = windowInfo.keyboardModifiers
    return if (Platform.isMac()) {
        keyboardModifiers.isMetaPressed
    } else {
        keyboardModifiers.isCtrlPressed
    }
}

fun isShiftPressed(windowInfo: WindowInfo): Boolean {
    return windowInfo.keyboardModifiers.isShiftPressed
}
