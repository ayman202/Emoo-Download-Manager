package com.emoodownloadmanager.emoo.android

import android.app.Application
import co.touchlab.kermit.Severity
import com.emoodownloadmanager.emoo.android.di.Di
import com.emoodownloadmanager.emoo.android.util.EmooDMAppManager
import com.emoodownloadmanager.emoo.android.util.AndroidGlobalExceptionHandler
import com.emoodownloadmanager.emoo.android.util.AppInfo
import com.emoodownloadmanager.emoo.shared.ApplicationBackgroundTracker
import com.emoodownloadmanager.emoo.shared.repository.BaseAppRepository
import com.emoodownloadmanager.emoo.shared.util.appinfo.PreviousVersion
import com.emoodownloadmanager.emoo.shared.util.schemakt.initializeForEmooDM
import io.github.amir1376.schemakt.Schema
import com.emoodownloadmanager.emoo.util.logger.AppLogger
import kotlinx.coroutines.CoroutineScope
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class EmooDMApp : Application(), KoinComponent {
    val appManager: EmooDMAppManager by inject()
    val appRepository: BaseAppRepository by inject()
    val previousVersion: PreviousVersion by inject()
    val scope: CoroutineScope by inject()
    override fun onCreate() {
        super.onCreate()
        AppInfo.init(this)
        AppLogger.init(
            writeToConsole = true,
            logFilePath = null,
            minSeverity = Severity.Verbose,
        )
        Di.boot(this)
        Schema.initializeForEmooDM()
        ApplicationBackgroundTracker.boot(this)
        appRepository.boot()
        previousVersion.boot()
        Thread.setDefaultUncaughtExceptionHandler(
            AndroidGlobalExceptionHandler(
                this,
                Thread.getDefaultUncaughtExceptionHandler(),
            )
        )
        appManager.boot()
    }
}
