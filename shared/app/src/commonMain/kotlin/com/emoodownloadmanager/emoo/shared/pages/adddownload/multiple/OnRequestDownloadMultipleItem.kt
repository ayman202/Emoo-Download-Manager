package com.emoodownloadmanager.emoo.shared.pages.adddownload.multiple

import com.emoodownloadmanager.emoo.shared.util.category.CategorySelectionMode
import com.emoodownloadmanager.emoo.downloader.NewDownloadItemProps
import kotlinx.coroutines.Deferred

fun interface OnRequestDownloadMultipleItem {
    operator fun invoke(
        items: List<NewDownloadItemProps>,
        categorySelectionMode: CategorySelectionMode?,
    ): Deferred<List<Long>>
}
