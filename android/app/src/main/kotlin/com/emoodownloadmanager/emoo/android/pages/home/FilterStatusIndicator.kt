package com.emoodownloadmanager.emoo.android.pages.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.modifiers.autoMirror

@Composable
fun FilterStatusIndicator(
    component: HomeComponent,
    modifier: Modifier,
    filterMode: HomeComponent.FilterMode.Status,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val filter = component.filterState
    val categoryName = filter.typeCategoryFilter?.name
    val itemShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .padding(vertical = 4.dp)
            .clip(itemShape)
            .clickable(onClick = onClick)
    ) {
        BottomNavigationSelectedIndicator(isSelected)
        StatusFilterSideButton(
            icon = MyIcons.back,
            modifier = Modifier
                .padding(start = 6.dp)
                .align(Alignment.CenterStart)
                .autoMirror()
        )
        SimplePager(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            pageCount = component.allStatuseFilters.size,
            currentPage = component.currentStatusIndexInList,
            onPageChanged = {
                component.switchToNewStatus(it)
            }
        ) {
            val status = component.allStatuseFilters[it]
            val statusName = status.name.rememberString()
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    statusName,
                    fontSize = myTextSizes.sm,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) myColors.primary else myColors.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                categoryName?.let { name ->
                    Spacer(Modifier.height(2.dp))
                    Text(
                        name,
                        fontSize = myTextSizes.xs,
                        color = myColors.primary,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(myColors.primary / 0.14f)
                            .padding(horizontal = 8.dp, vertical = 1.dp),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        StatusFilterSideButton(
            icon = MyIcons.next,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 6.dp)
                .autoMirror()
        )
    }
}

@Composable
fun QueueIndicator(
    modifier: Modifier,
    filterMode: HomeComponent.FilterMode.Queue,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val itemShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .padding(vertical = 4.dp)
            .clip(itemShape)
            .clickable(onClick = onClick)
            .fillMaxSize()
    ) {
        BottomNavigationSelectedIndicator(isSelected)
        Text(
            filterMode.queue.name,
            fontSize = myTextSizes.sm,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) myColors.primary else myColors.onSurface,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatusFilterSideButton(
    icon: IconSource,
    modifier: Modifier,
) {
    MyIcon(
        icon = icon,
        contentDescription = null,
        modifier = modifier
            .size(12.dp)
            .alpha(0.5f),
    )
}