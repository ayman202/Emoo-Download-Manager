package com.emoodownloadmanager.emoo.shared.singledownloadpage

import androidx.compose.runtime.Immutable
import com.emoodownloadmanager.emoo.util.compose.StringSource

@Immutable
data class SingleDownloadPagePropertyItem(
    val name: StringSource,
    val value: StringSource,
    val valueState: ValueType = ValueType.Normal,
) {
    enum class ValueType { Normal, Error, Success }
}
