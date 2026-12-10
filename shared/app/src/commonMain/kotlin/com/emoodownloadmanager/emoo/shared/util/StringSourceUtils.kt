package com.emoodownloadmanager.emoo.shared.util

import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.util.compose.asStringSource

val EmptyStringSource = "".asStringSource()

fun Boolean.asToggledStringSource() = when (this) {
    true -> Res.string.enabled
    false -> Res.string.disabled
}.asStringSource()
