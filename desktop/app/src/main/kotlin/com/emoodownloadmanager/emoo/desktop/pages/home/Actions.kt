package com.emoodownloadmanager.emoo.desktop.pages.home

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.ui.widget.Tooltip
import com.emoodownloadmanager.emoo.shared.ui.widget.menu.custom.MyDropDown
import com.emoodownloadmanager.emoo.shared.ui.widget.menu.custom.SubMenu
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.ui.MultiplatformHorizontalScrollbar
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentColor
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.needScroll
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.StringSource
import com.emoodownloadmanager.emoo.util.compose.action.MenuItem
import com.emoodownloadmanager.emoo.util.ifThen

@Composable
fun Actions(
    list: List<MenuItem>,
    showLabels: Boolean,
) {
    val scrollState = rememberScrollState()
    Column {
        Row(
            Modifier
                .height(IntrinsicSize.Max)
                .horizontalScroll(scrollState),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            for (a in list) {
                when (a) {
                    MenuItem.Separator -> {
                        Spacer(
                            Modifier
                                .padding(horizontal = 4.dp)
                                .height(22.dp)
                                .width(1.dp)
                                .background(myColors.onSurface / 0.14f)
                        )
                    }

                    is MenuItem.SingleItem -> {
                        ActionButton(Modifier, a, showLabels)
                    }

                    is MenuItem.SubMenu -> {
                        GroupActionButton(Modifier, a, showLabels)
                    }
                }
            }
        }
        val adapter = rememberScrollbarAdapter(scrollState)
        if (adapter.needScroll()) {
            MultiplatformHorizontalScrollbar(
                adapter = adapter,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
            )
        }
    }
}

@Composable
private fun ActionButton(
    modifier: Modifier = Modifier,
    action: MenuItem.SingleItem,
    showLabels: Boolean,
) {
    val enabled by action.isEnabled.collectAsState()
    Column(modifier) {
        ActionIconWithLabel(
            title = action.title.collectAsState().value,
            icon = action.icon.collectAsState().value,
            showLabels = showLabels,
            onClick = {
                action()
            },
            enabled = enabled
        )
    }
}

@Composable
private fun GroupActionButton(
    modifier: Modifier = Modifier,
    action: MenuItem.SubMenu,
    showLabels: Boolean,
) {
    val enabled by action.isEnabled.collectAsState()
    var showSubMenu by remember { mutableStateOf(false) }
    Column(modifier) {
        ActionIconWithLabel(
            title = action.title.collectAsState().value,
            icon = action.icon.collectAsState().value,
            showLabels = showLabels,
            onClick = {
                showSubMenu = !showSubMenu
            },
            enabled = enabled
        )
        val close = {
            showSubMenu = false
        }
        if (enabled && showSubMenu) {
            MyDropDown(onDismissRequest = close) {
                val items by action.items.collectAsState()
                SubMenu(subMenu = items, onRequestClose = close)
            }
        }
    }
}

@Composable
private fun ActionIconWithLabel(
    title: StringSource,
    icon: IconSource?,
    showLabels: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(10.dp)
    OptionalTooltip(
        title.takeIf { !showLabels },
    ) {
        Column(
            modifier = Modifier
                .clip(shape)
                .hoverable(interactionSource)
                .background(
                    if (isHovered && enabled) {
                        myColors.onSurface / 0.08f
                    } else {
                        Color.Transparent
                    }
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick,
                )
                .ifThen(!enabled) {
                    alpha(0.45f)
                }
                .padding(
                    horizontal = if (showLabels) 10.dp else 10.dp,
                    vertical = if (showLabels) 6.dp else 8.dp,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WithContentColor(myColors.onBackground) {
                WithContentAlpha(1f) {
                    icon?.let {
                        val iconSize = if (showLabels) 16.dp else 20.dp
                        MyIcon(
                            icon = it,
                            contentDescription = null,
                            modifier = Modifier.size(iconSize)
                        )
                    }
                    if (showLabels) {
                        Spacer(Modifier.size(3.dp))
                        Text(title.rememberString(), maxLines = 1, fontSize = myTextSizes.xs)
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionalTooltip(
    tooltip: StringSource?,
    content: @Composable () -> Unit
) {
    if (tooltip != null) {
        Tooltip(tooltip) {
            content()
        }
    } else {
        content()
    }
}