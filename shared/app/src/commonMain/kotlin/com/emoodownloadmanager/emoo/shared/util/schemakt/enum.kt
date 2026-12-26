package com.emoodownloadmanager.emoo.shared.util.schemakt

import io.github.emoo.schemakt.S
import io.github.emoo.schemakt.Schema
import io.github.emoo.schemakt.schema.modifier.catch
import io.github.emoo.schemakt.schema.modifier.transform
import io.github.emoo.schemakt.schema.primitive.string

inline fun <reified T : Enum<T>> S.enum(): Schema<T> {
    return S.string().transform { enumValueOf<T>(it) }
}

