package com.emoodownloadmanager.emoo.util.compose.localizationmanager

import com.emoodownloadmanager.emoo.resources.contracts.MyLanguageResource

/**
 * at the moment we only use bundled strings
 */
class LanguageSourceProvider(
    val defaultLanguageResource: MyLanguageResource,
    val allLanguageResources: List<MyLanguageResource>,
)
