package com.emoodownloadmanager.emoo.android.action

import com.emoodownloadmanager.emoo.android.util.pagemanager.IBrowserPageManager
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.util.compose.action.AnAction
import com.emoodownloadmanager.emoo.util.compose.action.simpleAction
import com.emoodownloadmanager.emoo.util.compose.asStringSource

fun createOpenBrowserAction(
    browserPageManager: IBrowserPageManager,
): AnAction {
    return simpleAction(
        Res.string.browser.asStringSource(),
        MyIcons.earth,
    ) {
        browserPageManager.openBrowser(null)
    }
}
