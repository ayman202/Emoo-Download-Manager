package com.emoodownloadmanager.emoo.desktop.pages.extenallibs

import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.window.custom.CustomWindow
import com.emoodownloadmanager.emoo.desktop.window.custom.rememberWindowController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.v2.WindowBoundsProvider
import androidx.compose.ui.window.v2.WindowSizeProvider
import androidx.compose.ui.window.v2.rememberWindowState
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.util.ui.theme.LocalUiScale
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource
import com.emoodownloadmanager.emoo.util.desktop.screen.applyUiScale

@Composable
fun ShowOpenSourceLibraries(appComponent: AppComponent) {
    ShowOpenSourceLibraries(
        visible = appComponent.showOpenSourceLibraries.collectAsState().value,
        onRequestClose = {
            appComponent.closeOpenSourceLibraries()
        }
    )
}

@Composable
fun ShowOpenSourceLibraries(
    visible: Boolean,
    onRequestClose: () -> Unit,
) {
    if (!visible) return
    CustomWindow(
        onCloseRequest = onRequestClose,
        state = rememberWindowState(
            initialBoundsProvider = WindowBoundsProvider(
                sizeProvider = WindowSizeProvider.Fixed(
                    size = DpSize(650.dp, 400.dp)
                        .applyUiScale(LocalUiScale.current)
                ),
            )
        ),
        windowController = rememberWindowController(
            title = myStringResource(Res.string.open_source_software_used_in_this_app),
        ),
    ) {
        ExternalLibsPage()
    }
}