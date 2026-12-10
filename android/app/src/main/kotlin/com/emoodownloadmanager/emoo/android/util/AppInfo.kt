package com.emoodownloadmanager.emoo.android.util

import android.app.Application
import com.emoodownloadmanager.emoo.android.BuildConfig
import com.emoodownloadmanager.emoo.shared.util.AppVersion
import com.emoodownloadmanager.emoo.shared.util.SharedConstants
import com.emoodownloadmanager.emoo.util.platform.Platform
import okio.Path.Companion.toOkioPath

object AppInfo {
    val isInDebugMode: Boolean = BuildConfig.DEBUG
    lateinit var context: Application
    fun init(context: Application) {
        this.context = context
    }

    val platform = Platform.Android
    val version = AppVersion.get()

    val definedPaths by lazy {
        AndroidDefinedPaths(
            dataDir = context.filesDir.resolve(
                SharedConstants.dataDirName
            ).toOkioPath()
        )
    }
}
