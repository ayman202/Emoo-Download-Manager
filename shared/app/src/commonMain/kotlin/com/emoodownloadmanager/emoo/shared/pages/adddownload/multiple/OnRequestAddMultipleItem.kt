package com.emoodownloadmanager.emoo.shared.pages.adddownload.multiple

import com.emoodownloadmanager.emoo.shared.util.category.CategorySelectionMode
import com.emoodownloadmanager.emoo.downloader.NewDownloadItemProps
import kotlinx.coroutines.Deferred

fun interface OnRequestAddMultipleItem {
    operator fun invoke(
        items: List<NewDownloadItemProps>,
        queueId: Long?,
        categorySelectionMode: CategorySelectionMode?,
    ): Deferred<List<Long>>
}
