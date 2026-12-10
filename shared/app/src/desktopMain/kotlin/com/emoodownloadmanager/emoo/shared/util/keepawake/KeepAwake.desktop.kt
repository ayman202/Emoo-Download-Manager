package com.emoodownloadmanager.emoo.shared.util.keepawake

import com.emoodownloadmanager.emoo.util.platform.Platform
import com.emoodownloadmanager.emoo.util.platform.asDesktop

private val instance by lazy {
    when (Platform.asDesktop()) {
        Platform.Desktop.Windows -> WindowsKeepAwake()
        Platform.Desktop.MacOS -> MacKeepAwake()
        Platform.Desktop.Linux -> KeepAwake.NoOpKeepAwake()
    }
}

actual fun platformKeepAwake(): KeepAwake {
    return instance
}
