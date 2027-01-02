package com.emoodownloadmanager.emoo.desktop.pages.home.sections.category

import androidx.compose.animation.*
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.onClick
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.desktop.pages.home.dropDownloadItemsHere
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.pages.home.category.DownloadStatusCategoryFilter
import com.emoodownloadmanager.emoo.shared.ui.widget.DelayedTooltipPopup
import com.emoodownloadmanager.emoo.shared.ui.widget.ExpandableItem
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.util.category.Category
import com.emoodownloadmanager.emoo.shared.util.category.rememberIconPainter
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.mySpacings
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource
import com.emoodownloadmanager.emoo.util.ifThen
import sh.calvin.reorderable.ReorderableColumn
import sh.calvin.reorderable.ReorderableListItemScope


@Composable
private fun ReorderableListItemScope.CategoryFilterItem(
    modifier: Modifier,
    category: Category,
    isSelected: Boolean,
    onItemsDropped: (ids: List<Long>) -> Unit,
    onClick: () -> Unit,
    isDragging: Boolean,
) {
    var isDraggingOnMe by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shouldShowDragIcon = isHovered && !isDraggingOnMe || isDragging
    val itemShape = RoundedCornerShape(10.dp)
    Box(
        modifier
            .padding(horizontal = 4.dp)
            .clip(itemShape)
            .dropDownloadItemsHere(
                onDragIn = { isDraggingOnMe = true },
                onDragDone = { isDraggingOnMe = false },
                onItemsDropped = onItemsDropped,
            )
            .hoverable(interactionSource)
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
                onClick = onClick
            ),
    ) {
        if (isDraggingOnMe) {
            DelayedTooltipPopup(
                {},
                myStringResource(Res.string.move_to_this_category),
            )
        }
        Row(
            modifier = Modifier
                .padding(start = 24.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WithContentAlpha(if (isSelected) 1f else 0.78f) {
                val iconPainter = category.rememberIconPainter()
                MyIcon(
                    iconPainter ?: MyIcons.folder,
                    null,
                    Modifier.size(16.dp),
                    tint = if (isSelected) myColors.primary else myColors.onSurface,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    category.name,
                    Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = myTextSizes.base,
                    color = if (isSelected) myColors.primary else myColors.onSurface,
                )
                AnimatedVisibility(
                    visible = shouldShowDragIcon,
                ) {
                    MyIcon(
                        MyIcons.grip,
                        null,
                        Modifier
                            .draggableHandle()
                            .size(16.dp)
                            .alpha(
                                if (isDragging) 1f else 0.5f
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun StatusFilterItem(
    isExpanded: Boolean,
    onRequestExpand: (Boolean) -> Unit,
    currentTypeCategoryFilter: Category?,
    currentStatusCategoryFilter: DownloadStatusCategoryFilter?,
    statusFilter: DownloadStatusCategoryFilter,
    categories: List<Category>,
    onCategoryReorderRequest: (index: Int, delta: Int) -> Unit,
    onItemsDroppedInCategory: (category: Category, downloadIds: List<Long>) -> Unit,
    onFilterChange: (
        typeFilter: Category?,
    ) -> Unit,
    onRequestOpenOptionMenu: (Category?) -> Unit,
) {
    val isStatusSelected = currentStatusCategoryFilter == statusFilter
    val isSelected = isStatusSelected && currentTypeCategoryFilter == null
    val headerShape = RoundedCornerShape(10.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    ExpandableItem(
        modifier = Modifier
            .onClick(
                matcher = PointerMatcher.mouse(PointerButton.Secondary),
            ) {
                onRequestOpenOptionMenu(null)
            },
        isExpanded = isExpanded,
        header = {
            Box(
                Modifier
                    .padding(vertical = 1.dp)
                    .clip(headerShape)
                    .hoverable(interactionSource)
                    .height(IntrinsicSize.Max)
                    .background(
                        when {
                            isSelected -> myColors.primary / 0.14f
                            isHovered -> myColors.onSurface / 0.06f
                            else -> Color.Transparent
                        }
                    )
                    .selectable(
                        selected = isSelected,
                        onClick = {
                            if (!isExpanded) {
                                onRequestExpand(true)
                            }
                            onFilterChange(null)
                        }
                    )
            ) {
                Row(
                    Modifier
                        .padding(vertical = 6.dp, horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WithContentAlpha(if (isSelected) 1f else 0.82f) {
                        MyIcon(
                            statusFilter.icon,
                            null,
                            Modifier.size(mySpacings.iconSize),
                            tint = if (isSelected) myColors.primary else myColors.onSurface,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            statusFilter.name.rememberString(),
                            Modifier.weight(1f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = myTextSizes.base,
                            color = if (isSelected) myColors.primary else myColors.onSurface,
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
                                    onRequestExpand(!isExpanded)
                                }
                                .padding(5.dp)
                                .rotate(if (isExpanded) 0f else 180f)
                        )
                    }
                }
            }
        },
        body = {
            ReorderableColumn(
                list = categories,
                onSettle = { from, to ->
                    onCategoryReorderRequest(from, to - from)
                },
            ) { _, category, isDragging ->
                key(category.id) {
                    ReorderableItem {
                        CategoryFilterItem(
                            modifier = Modifier
                                .onClick(
                                    matcher = PointerMatcher.mouse(PointerButton.Secondary),
                                ) {
                                    onRequestOpenOptionMenu(category)
                                },
                            category = category,
                            isSelected = isStatusSelected && currentTypeCategoryFilter == category,
                            onItemsDropped = {
                                onItemsDroppedInCategory(category, it)
                            },
                            onClick = {
                                onFilterChange(category)
                            },
                            isDragging = isDragging,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                }
            }
        }
    )
}