package com.emoodownloadmanager.emoo.desktop.pages.home.sections.queue

import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.PointerMatcher
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.onClick
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.desktop.pages.home.HomeComponent
import com.emoodownloadmanager.emoo.desktop.pages.home.dropDownloadItemsHere
import com.emoodownloadmanager.emoo.downloader.db.QueueModel
import com.emoodownloadmanager.emoo.downloader.queue.DownloadQueue
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.pages.home.queue.QueueActions
import com.emoodownloadmanager.emoo.shared.ui.widget.DelayedTooltipPopup
import com.emoodownloadmanager.emoo.shared.ui.widget.ExpandableItem
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.ui.widget.menu.custom.ShowOptionsInPopup
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.ui.LocalContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.LocalContentColor
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.mySpacings
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.action.MenuItem
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource
import com.emoodownloadmanager.emoo.util.ifThen

@Composable
internal fun QueuesSection(
    modifier: Modifier,
    component: HomeComponent,
) {
    val currentSelectedQueue = component.filterState.queueFilter
    val queues by component.queueManager.queues.collectAsState()
    val clipShape = RoundedCornerShape(16.dp)
    val showQueueOption by component.queueActions.collectAsState()

    fun showQueueOption(downloadQueue: DownloadQueue?) {
        component.showCategoryOptions(downloadQueue)
    }

    fun closeQueueOptions() {
        component.closeQueueOptions()
    }

    val (isExpanded, setExpanded) = remember { mutableStateOf(true) }
    val headerInteractionSource = remember { MutableInteractionSource() }
    val isHeaderHovered by headerInteractionSource.collectIsHoveredAsState()
    Column(
        modifier
            .padding(start = 16.dp)
            .clip(clipShape)
            .background(myColors.surface / 0.55f)
            .border(1.dp, myColors.onSurface / 0.08f, clipShape)
            .padding(6.dp),
    ) {
        ExpandableItem(
            isExpanded = isExpanded,
            modifier = Modifier
                .onClick(
                    matcher = PointerMatcher.mouse(PointerButton.Secondary),
                ) {
                    showQueueOption(null)
                },
            header = {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .hoverable(headerInteractionSource)
                        .background(
                            if (isHeaderHovered) myColors.onSurface / 0.06f else Color.Transparent
                        )
                        .height(IntrinsicSize.Max)
                        .clickable(
                            onClick = {
                                setExpanded(!isExpanded)
                            }
                        )
                ) {
                    Row(
                        Modifier.padding(vertical = 6.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WithContentAlpha(0.85f) {
                            MyIcon(
                                MyIcons.queue,
                                null,
                                Modifier.size(mySpacings.iconSize)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                myStringResource(Res.string.queues),
                                Modifier.weight(1f),
                                fontWeight = FontWeight.Medium,
                                fontSize = myTextSizes.base,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1,
                            )
                            MyIcon(
                                MyIcons.up,
                                null,
                                Modifier
                                    .fillMaxHeight()
                                    .wrapContentHeight()
                                    .clip(CircleShape)
                                    .size(22.dp)
                                    .clickable {
                                        setExpanded(!isExpanded)
                                    }
                                    .padding(5.dp)
                                    .rotate(if (isExpanded) 0f else 180f)
                            )
                        }
                    }
                }
            },
            body = {
                Column {
                    queues.forEachIndexed { index, queue ->
                        key(queue.id) {
                            QueueFilterItem(
                                modifier = Modifier
                                    .onClick(
                                        matcher = PointerMatcher.mouse(PointerButton.Secondary),
                                    ) {
                                        showQueueOption(queue)
                                    },
                                isSelected = currentSelectedQueue?.id == queue.id,
                                onSelect = {
                                    component.onQueueFilterChange(queue.queueModel.value)
                                },
                                onItemsDroppedInQueue = { downloadIds ->
                                    component.moveItemsToQueue(queue, downloadIds)
                                },
                                queueModel = queue.queueModel.collectAsState().value,
                                isActive = queue.activeFlow.collectAsState().value,
                                parentShape = clipShape,
                                isLast = queues.lastIndex == index
                            )
                        }
                    }
                }
            },
        )
    }
    showQueueOption?.let {
        QueueOption(
            queueOptionMenuState = it,
            onDismiss = {
                closeQueueOptions()
            }
        )
    }
}

@Composable
private fun QueueFilterItem(
    isSelected: Boolean,
    onSelect: () -> Unit,
    onItemsDroppedInQueue: (List<Long>) -> Unit,
    queueModel: QueueModel,
    isActive: Boolean,
    modifier: Modifier = Modifier,
    isLast: Boolean,
    parentShape: RoundedCornerShape,
) {
    var isDraggingOnMe by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val itemShape = RoundedCornerShape(10.dp)
    Box(
        modifier
            .padding(horizontal = 4.dp, vertical = 1.dp)
            .clip(itemShape)
            .hoverable(interactionSource)
            .dropDownloadItemsHere(
                onDragIn = { isDraggingOnMe = true },
                onDragDone = { isDraggingOnMe = false },
                onItemsDropped = onItemsDroppedInQueue,
            )
            .background(
                when {
                    isSelected -> myColors.primary / 0.14f
                    isHovered -> myColors.onSurface / 0.06f
                    else -> Color.Transparent
                }
            )
            .ifThen(isDraggingOnMe) {
                val infiniteTransition = rememberInfiniteTransition()
                val color by infiniteTransition.animateColor(
                    initialValue = myColors.primary,
                    targetValue = myColors.secondary,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )
                border(1.5.dp, color, itemShape)
            }
            .selectable(
                selected = isSelected,
                onClick = {
                    onSelect()
                }
            )
    ) {
        if (isDraggingOnMe) {
            DelayedTooltipPopup(
                {},
                myStringResource(Res.string.move_to_this_queue),
            )
        }
        Row(
            Modifier
                .padding(start = 24.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WithContentAlpha(if (isSelected) 1f else 0.78f) {
                MyIcon(
                    MyIcons.folder,
                    null,
                    Modifier.size(16.dp),
                    tint = if (isSelected) myColors.primary else myColors.onSurface,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    queueModel.name,
                    Modifier.weight(1f),
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = myTextSizes.base,
                    color = if (isSelected) myColors.primary else myColors.onSurface,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
                val badgeBg = animateColorAsState(
                    if (isActive) {
                        myColors.success / 0.16f
                    } else {
                        myColors.onSurface / 0.08f
                    }
                ).value
                val counterColor = animateColorAsState(
                    if (isActive) {
                        myColors.success
                    } else {
                        LocalContentColor.current / LocalContentAlpha.current
                    }
                ).value
                Text(
                    text = "${queueModel.queueItems.size}",
                    fontSize = myTextSizes.xs,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    color = counterColor
                )
            }
        }
    }
}

@Composable
private fun QueueOption(
    queueOptionMenuState: QueueActions,
    onDismiss: () -> Unit,
) {
    ShowOptionsInPopup(
        MenuItem.SubMenu(
            icon = MyIcons.queue,
            title = queueOptionMenuState.mainQueueModel?.name?.asStringSource() ?: Res.string.queues.asStringSource(),
            items = queueOptionMenuState.menu,
        ),
        onDismiss
    )
}