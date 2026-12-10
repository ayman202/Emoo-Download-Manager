package com.emoodownloadmanager.emoo.shared.util

import com.emoodownloadmanager.emoo.downloader.utils.IDiskStat
import java.io.File

actual typealias PlatformDiskStat = AndroidDiskStat

class AndroidDiskStat : IDiskStat {
    override fun getRemainingSpace(path: File): Long {
        return path.freeSpace
    }
}
