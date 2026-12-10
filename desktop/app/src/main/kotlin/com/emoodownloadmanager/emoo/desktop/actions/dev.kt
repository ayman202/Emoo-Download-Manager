package com.emoodownloadmanager.emoo.desktop.actions

import com.emoodownloadmanager.emoo.desktop.AppComponent
import com.emoodownloadmanager.emoo.desktop.di.Di
import com.emoodownloadmanager.emoo.desktop.pages.poweractionalert.PowerActionComponent
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.ui.widget.MessageDialogType
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.action.createDummyExceptionAction
import com.emoodownloadmanager.emoo.shared.action.createDummyMessageAction
import com.emoodownloadmanager.emoo.util.compose.action.AnAction
import com.emoodownloadmanager.emoo.util.compose.action.MenuItem
import com.emoodownloadmanager.emoo.util.compose.action.simpleAction
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.desktop.poweraction.PowerActionConfig
import org.koin.core.component.get

private val appComponent = Di.get<AppComponent>()
val dummyMessage = createDummyMessageAction(appComponent)
val dummyException = createDummyExceptionAction()
val shutdown = simpleAction(
    Res.string.shutdown_now.asStringSource(),
    MyIcons.exit,
) {
    appComponent.initiatePowerAction(
        PowerActionConfig(PowerActionConfig.Type.Shutdown, false),
        PowerActionComponent.PowerActionReason.Unknown
    )
}
