package com.emoodownloadmanager.emoo.shared.util.schemakt

import io.github.emoo.schemakt.Schema

fun Schema.Companion.initializeForEmooDM() {
    Schema.Settings.defaultStrict = false
}