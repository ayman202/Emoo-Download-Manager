package com.emoodownloadmanager.emoo.desktop.pages.queue

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.v2.rememberWindowState
import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.window.custom.CustomWindow
import com.emoodownloadmanager.emoo.desktop.window.custom.rememberWindowController
import com.emoodownloadmanager.emoo.shared.util.mvi.HandleEffects
import com.emoodownloadmanager.emoo.shared.util.rememberChild
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource

@Composable
fun QueuesWindow(appComponent: AppComponent) {
    appComponent.showQueuesSlot.rememberChild()?.let {
        QueuesWindow(it)
    }
}


@Composable
private fun QueuesWindow(queuesComponent: QueuesComponent) {
    val state = rememberWindowState()
    CustomWindow(
        state = state,
        onCloseRequest = queuesComponent.close,
        windowController = rememberWindowController(
            title = myStringResource(Res.string.queues),
        ),
    ) {
        HandleEffects(queuesComponent) {
            if (it == QueuesComponentEffects.ToFront) {
                state.requestMinimized(false)
                window.toFront()
            }
        }
        QueuePage(queuesComponent)
    }
}
