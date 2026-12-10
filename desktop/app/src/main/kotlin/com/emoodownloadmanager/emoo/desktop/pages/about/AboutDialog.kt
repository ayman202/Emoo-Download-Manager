package com.emoodownloadmanager.emoo.desktop.pages.about

import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.window.custom.CustomWindow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.v2.WindowBoundsProvider
import androidx.compose.ui.window.v2.WindowPositionProvider
import androidx.compose.ui.window.v2.WindowSizeProvider
import androidx.compose.ui.window.v2.rememberWindowState
import com.emoodownloadmanager.emoo.desktop.window.custom.WindowIcon
import com.emoodownloadmanager.emoo.desktop.window.custom.rememberWindowController
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.theme.LocalUiScale
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource
import com.emoodownloadmanager.emoo.util.desktop.screen.applyUiScale

@Composable
fun ShowAboutDialog(appComponent: AppComponent) {
    if (appComponent.showAboutPage.collectAsState().value) {
        AboutDialog(
            onClose = {
                appComponent.closeAbout()
            },
            onRequestShowOpenSourceLibraries = {
                appComponent.openOpenSourceLibrariesPage()
            },
            onRequestShowTranslators = {
                appComponent.openTranslatorsPage()
            }
        )
    }
}

@Composable
fun AboutDialog(
    onClose: () -> Unit,
    onRequestShowOpenSourceLibraries: () -> Unit,
    onRequestShowTranslators: () -> Unit,
) {
    CustomWindow(
        resizable = false,
        onRequestToggleMaximize = null,
        alwaysOnTop = false,
        onRequestMinimize = null,
        state = rememberWindowState(
            initialBoundsProvider = WindowBoundsProvider(
                sizeProvider = WindowSizeProvider.Fixed(
                    DpSize(600.dp, 310.dp)
                        .applyUiScale(LocalUiScale.current)
                ),
                positionProvider = WindowPositionProvider.CenteredOnScreen
            ),
        ),
        onCloseRequest = onClose,
        windowController = rememberWindowController(
            title = myStringResource(Res.string.about),
        ),
    ) {
        WindowIcon(MyIcons.info)
        AboutPage(
            onRequestShowOpenSourceLibraries = onRequestShowOpenSourceLibraries,
            onRequestShowTranslators = onRequestShowTranslators
        )
    }
}
