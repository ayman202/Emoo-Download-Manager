package com.emoodownloadmanager.emoo.shared.storage

import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.util.compose.StringSource
import com.emoodownloadmanager.emoo.util.compose.asStringSource

enum class SpeedLimitMode {
    Disabled,
    Enabled,
    EnabledWhenBessy,
}

fun SpeedLimitMode.asShortStringSource(): StringSource = when (this) {
    SpeedLimitMode.Disabled -> Res.string.disabled
    SpeedLimitMode.Enabled -> Res.string.enabled
    SpeedLimitMode.EnabledWhenBessy -> Res.string.enabled_when_bessy
}.asStringSource()
fun SpeedLimitMode.asLongStringSource(): StringSource = when (this) {
    SpeedLimitMode.Disabled -> Res.string.unlimited
    SpeedLimitMode.Enabled -> Res.string.limited
    SpeedLimitMode.EnabledWhenBessy -> Res.string.settings_global_speed_limiter_enabled_describe_when_bessy
}.asStringSource()
