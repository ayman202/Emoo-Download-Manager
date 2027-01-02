package com.emoodownloadmanager.emoo.desktop.pages.settings

import com.emoodownloadmanager.emoo.desktop.window.custom.CustomWindow
import com.emoodownloadmanager.emoo.shared.util.mvi.HandleEffects
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.v2.WindowBoundsProvider
import androidx.compose.ui.window.v2.WindowPositionProvider
import androidx.compose.ui.window.v2.WindowSizeProvider
import androidx.compose.ui.window.v2.rememberWindowState
import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.window.custom.isMinimizedOrNull
import com.emoodownloadmanager.emoo.desktop.window.custom.placementOrNull
import com.emoodownloadmanager.emoo.desktop.window.custom.sizeOrNull
import com.emoodownloadmanager.emoo.desktop.window.custom.rememberWindowController
import com.emoodownloadmanager.emoo.shared.settings.BaseSettingsComponent
import com.emoodownloadmanager.emoo.shared.util.rememberChild
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource

@Composable
fun SettingWindow(
    appComponent: AppComponent,
) {
    appComponent.showSettingSlot.rememberChild()?.let {
        SettingWindow(it, appComponent::closeSettings)
    }
}

@Composable
private fun SettingWindow(
    settingsComponent: DesktopSettingsComponent,
    onRequestCloseWindow: () -> Unit,
) {
    val windowState = rememberWindowState(
        initialBoundsProvider = WindowBoundsProvider(
            sizeProvider = WindowSizeProvider.Fixed(
                size = settingsComponent.windowSize.value,
            ),
            positionProvider = WindowPositionProvider.CenteredInScreenBounds
        )
    )
    LaunchedEffect(windowState.sizeOrNull) {
        if (windowState.isMinimizedOrNull == false && windowState.placementOrNull == WindowPlacement.Floating) {
            windowState.sizeOrNull?.let {
                settingsComponent.setWindowSize(it)
            }
        }
    }
    CustomWindow(
        state = windowState,
        onCloseRequest = {
            onRequestCloseWindow()
        },
        windowController = rememberWindowController(
            title = myStringResource(Res.string.settings),
        ),
    ) {
        HandleEffects(settingsComponent) {
            when (it) {
                is BaseSettingsComponent.Effects.Platform -> {
                    when (it as DesktopSettingsComponent.Effects) {
                        DesktopSettingsComponent.Effects.BringToFront -> {
                            windowState.requestMinimized(false)
                            window.toFront()
                        }
                    }
                }
            }
        }
//        Spacer(Modifier.fillMaxWidth().height(1.dp).background(myColors.surface))
        SettingsPage(settingsComponent, onRequestCloseWindow)
    }
}
