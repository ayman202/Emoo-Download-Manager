package com.emoodownloadmanager.emoo.android.util

import com.emoodownloadmanager.emoo.shared.ui.theme.ThemeManager
import com.emoodownloadmanager.emoo.util.compose.localizationmanager.LanguageManager
import com.emoodownloadmanager.emoo.util.guardedEntry
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object AndroidUi : KoinComponent {
    val themeManager: ThemeManager by inject()
    val languageManager: LanguageManager by inject()
    private var booted = guardedEntry()
    fun boot() {
        booted.action {
            themeManager.boot()
            languageManager.boot()
        }
    }
}
