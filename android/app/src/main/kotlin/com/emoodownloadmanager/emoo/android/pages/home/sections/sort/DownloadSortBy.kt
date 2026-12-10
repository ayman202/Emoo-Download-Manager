package com.emoodownloadmanager.emoo.android.pages.home.sections.sort

import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.ui.widget.sort.ComparatorProvider
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.downloader.monitor.IDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.statusOrFinished
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.StringSource
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class DownloadSortBy(
    val selector: (IDownloadItemState) -> Comparable<*>,
    val icon: IconSource,
    val name: StringSource,
) : ComparatorProvider<IDownloadItemState> {
    override fun comparator(): Comparator<IDownloadItemState> {
        return compareBy(selector)
    }

    @Serializable
    @SerialName("name")
    object Name : DownloadSortBy(
        selector = { it.name },
        icon = MyIcons.alphabet,
        name = Res.string.name.asStringSource(),
    )

    @Serializable
    @SerialName("dateAdded")
    object DataAdded : DownloadSortBy(
        selector = { it.dateAdded },
        icon = MyIcons.clock,
        name = Res.string.date_added.asStringSource(),
    )

    @Serializable
    @SerialName("status")
    data object Status : DownloadSortBy(
        selector = { it.statusOrFinished().order },
        icon = MyIcons.info,
        name = Res.string.status.asStringSource(),
    )

    @Serializable
    @SerialName("size")
    data object Size : DownloadSortBy(
        selector = { it.contentLength },
        icon = MyIcons.data,
        name = Res.string.size.asStringSource(),
    )
}
