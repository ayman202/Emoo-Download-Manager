package com.emoodownloadmanager.emoo.desktop.pages.enterurl

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.v2.WindowBoundsProvider
import androidx.compose.ui.window.v2.WindowPositionProvider
import androidx.compose.ui.window.v2.WindowSizeProvider
import androidx.compose.ui.window.v2.rememberWindowState
import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.window.custom.CustomWindow
import com.emoodownloadmanager.emoo.desktop.window.custom.rememberWindowController
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.util.mvi.HandleEffects
import com.emoodownloadmanager.emoo.shared.util.rememberChild
import com.emoodownloadmanager.emoo.shared.util.ui.theme.LocalUiScale
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource
import com.emoodownloadmanager.emoo.util.desktop.screen.applyUiScale

@Composable
fun EnterNewDownloadWindow(
    appComponent: AppComponent
) {
    val child = appComponent.enterNewURLWindowSlot.rememberChild()
    child?.let {
        EnterNewDownloadWindow(child)
    }
}

@Composable
private fun EnterNewDownloadWindow(
    component: DesktopEnterNewURLComponent,
) {
    val windowState = rememberWindowState(
        initialBoundsProvider = WindowBoundsProvider(
            sizeProvider = WindowSizeProvider.Fixed(
                size = DpSize(400.dp, 150.dp)
                    .applyUiScale(LocalUiScale.current),
            ),
            positionProvider = WindowPositionProvider.CenteredInScreenBounds
        )
    )
    CustomWindow(
        state = windowState,
        onCloseRequest = component::close,
        windowController = rememberWindowController(
            title = myStringResource(Res.string.new_download),
        ),
    ) {
        HandleEffects(component) {
            when (it) {
                DesktopEnterNewURLComponent.Effects.BringToFront -> {
                    windowState.requestMinimized(false)
                    window.toFront()
                }
                else -> {}
            }
        }
        EnterNewURLPage(
            component,
        )
    }
}

