package com.emoodownloadmanager.emoo.android.repository

import com.emoodownloadmanager.emoo.android.pages.browser.BrowserActivity
import com.emoodownloadmanager.emoo.android.storage.AppSettingsStorage
import com.emoodownloadmanager.emoo.shared.IApplicationBackgroundTracker
import com.emoodownloadmanager.emoo.shared.repository.BaseAppRepository
import com.emoodownloadmanager.emoo.shared.util.DownloadSystem
import com.emoodownloadmanager.emoo.shared.util.autoremove.RemovedDownloadsFromDiskTracker
import com.emoodownloadmanager.emoo.shared.util.category.CategoryManager
import com.emoodownloadmanager.emoo.shared.util.proxy.ProxyManager
import com.emoodownloadmanager.emoo.shared.util.systemusage.SystemUsageMonitor
import com.emoodownloadmanager.emoo.downloader.DownloadSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class AppRepository(
    scope: CoroutineScope,
    appSettings: AppSettingsStorage,
    proxyManager: ProxyManager,
    downloadSystem: DownloadSystem,
    downloadSettings: DownloadSettings,
    removedDownloadsFromDiskTracker: RemovedDownloadsFromDiskTracker,
    categoryManager: CategoryManager,
    appUsageMonitor: SystemUsageMonitor,
    backgroundTracker: IApplicationBackgroundTracker,
) : BaseAppRepository(
    scope = scope,
    appSettings = appSettings,
    proxyManager = proxyManager,
    downloadSystem = downloadSystem,
    downloadSettings = downloadSettings,
    removedDownloadsFromDiskTracker = removedDownloadsFromDiskTracker,
    categoryManager = categoryManager,
    appUsageMonitor = appUsageMonitor,
    backgroundTracker = backgroundTracker,
) {
    init {
        appSettings.browserIconInLauncher
            .debounce(500)
            .distinctUntilChanged()
            .onEach { enabled ->
                BrowserActivity.Companion.Launcher.setEnabled(enabled)
            }.launchIn(scope)
    }
}
