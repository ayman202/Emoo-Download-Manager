package com.emoodownloadmanager.emoo

import java.io.File

fun interface UpdateDownloadLocationProvider {
    fun getSaveLocation(): File
}