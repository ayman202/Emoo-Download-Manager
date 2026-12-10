package com.emoodownloadmanager.emoo.resources

import com.emoodownloadmanager.emoo.resources.contracts.MyLanguageResource
import okio.FileSystem
import okio.Path.Companion.toPath

object EmooDMLanguageResources {
    private const val LOCALES_DIRECTORY = "com/emoodownloadmanager/emoo/resources/locales/"
    val defaultLanguageResource = run {
        val defaultName = "en_US"
        MyLanguageResource.BundledLanguageResource(
            language = defaultName,
            getData = suspend { ResourceUtil.readResourceAsByteArray("$LOCALES_DIRECTORY$defaultName.properties") }
        )
    }
    val languages: List<MyLanguageResource>
        get() = ResourceMap
            .files
            .filter { it.startsWith(LOCALES_DIRECTORY) }
            .map {
                MyLanguageResource.BundledLanguageResource(
                    language = it.split("/").last().split(".").first(),
                    getData = suspend { ResourceUtil.readResourceAsByteArray(it) }
                )
            }

}

internal object ResourceUtil {
    fun readResourceAsByteArray(path: String): ByteArray {
        return FileSystem.RESOURCES.read(path.toPath()) {
            readByteArray()
        }
    }

    fun readResourceAsString(path: String): String {
        return FileSystem.RESOURCES.read(path.toPath()) {
            readUtf8()
        }
    }
}



object EmooDMResources {
    fun getTranslatorsContent(): String {
        return ResourceUtil
            .readResourceAsString("com/emoodownloadmanager/emoo/resources/credits/translators.json")
    }
}
