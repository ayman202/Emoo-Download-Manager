package com.emoodownloadmanager.emoo.shared.storage.appsettings

actual object PlatformDefaultSettings : DefaultAppSettings() {
    override val useSparseFileAllocation: Boolean get() = false

    val browserIconInLauncher: Boolean get() = false
    val onlyDownloadOnWifi: Boolean get() = false
}