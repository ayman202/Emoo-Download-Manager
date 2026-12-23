package com.emoodownloadmanager.emoo.util.osfileutil

import com.emoodownloadmanager.emoo.util.execAndWait
import java.io.File

internal class MacOsFileUtils : DesktopFileUtils() {
    override fun openFileInternal(file: File): Boolean {
        return execAndWait(arrayOf("open", file.path))
    }

    override fun openWithFileInternal(file: File): Boolean {
        return false
    }

    override fun openFolderOfFileInternal(file: File): Boolean {
        return execAndWait(arrayOf("open", "-R", file.path))
    }

    override fun openFolderInternal(folder: File): Boolean {
        return execAndWait(arrayOf("open", folder.path))
    }

    override val isOpenFileWithSupported: Boolean = false
}