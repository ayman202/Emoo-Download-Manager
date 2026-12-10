package com.emoodownloadmanager.emoo.shared.util.schemakt

import io.github.amir1376.schemakt.Schema

fun Schema.Companion.initializeForEmooDM() {
    Schema.Settings.defaultStrict = false
}