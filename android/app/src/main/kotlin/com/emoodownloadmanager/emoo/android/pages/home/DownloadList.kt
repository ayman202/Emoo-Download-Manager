package com.emoodownloadmanager.emoo.android.pages.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.downloader.monitor.IDownloadItemState
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.util.FileIconProvider
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorReason
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource


@Composable
fun DownloadList(
    downloadList: List<IDownloadItemState>,
    selectionList: List<Long>,
    onItemSelectionChange: (Long, Boolean) -> Unit,
    onItemClicked: (IDownloadItemState) -> Unit,
    fileIconProvider: FileIconProvider,
    onNewSelection: (List<Long>) -> Unit,
    lazyListState: LazyListState,
    modifier: Modifier,
    contentPadding: PaddingValues,
    downloadErrorReasons: Map<Long, DownloadErrorReason>,
) {

    fun newSelection(ids: List<Long>, isSelected: Boolean) {
        onNewSelection(ids.filter { isSelected })
    }

    fun changeAllSelection(isSelected: Boolean) {
        newSelection(downloadList.map { it.id }, isSelected)
    }

    val isInSelectMode = selectionList.isNotEmpty()
    BackHandler(
        isInSelectMode
    ) {
        changeAllSelection(false)
    }
    val listPadding = PaddingValues(
        start = 12.dp,
        end = 12.dp,
        top = contentPadding.calculateTopPadding() + 8.dp,
        bottom = contentPadding.calculateBottomPadding() + 14.dp,
    )
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = listPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(
                items = downloadList,
                key = { _, item -> item.id }
            ) { _, item ->
                Column(
                    modifier = Modifier.animateItem()
                ) {
                    RenderDownloadItem(
                        downloadItem = item,
                        errorReason = downloadErrorReasons[item.id],
                        checked = if (isInSelectMode) {
                            item.id in selectionList
                        } else {
                            null
                        },
                        onClick = {
                            if (isInSelectMode) {
                                val wasInSelections = item.id in selectionList
                                onItemSelectionChange(item.id, !wasInSelections)
                            } else {
                                onItemClicked(item)
                            }
                        },
                        onLongClick = {
                            val wasInSelections = item.id in selectionList
                            onItemSelectionChange(item.id, !wasInSelections)
                        },
                        fileIconProvider = fileIconProvider,
                        modifier = Modifier,
                    )
                }
            }
        }
        if (downloadList.isEmpty()) {
            Box(
                Modifier
                    .padding(horizontal = 32.dp)
                    .fillMaxSize()
            ) {
                val cardShape = RoundedCornerShape(24.dp)
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(cardShape)
                        .background(myColors.surface / 0.72f)
                        .border(1.dp, myColors.onSurface / 0.08f, cardShape)
                        .padding(horizontal = 32.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(myColors.primary / 0.14f)
                            .border(1.dp, myColors.primary / 0.25f, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        MyIcon(
                            MyIcons.download,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp),
                            tint = myColors.primary,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    WithContentAlpha(0.85f) {
                        Text(
                            text = myStringResource(Res.string.list_is_empty),
                            fontSize = myTextSizes.base,
                            fontWeight = FontWeight.SemiBold,
                            color = myColors.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}