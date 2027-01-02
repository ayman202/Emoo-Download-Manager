package com.emoodownloadmanager.emoo.android.pages.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment.Companion.Unbounded
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobStatus
import com.emoodownloadmanager.emoo.downloader.monitor.CompletedDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.IDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.ProcessingDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.statusOrFinished
import com.emoodownloadmanager.emoo.downloader.utils.ExceptionUtils
import com.emoodownloadmanager.emoo.shared.singledownloadpage.createStatusStringWithReason
import com.emoodownloadmanager.emoo.shared.ui.widget.CheckBox
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.util.*
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorReason
import com.emoodownloadmanager.emoo.shared.util.ui.*
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.periodUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private const val PROGRESS_HEIGHT = 7

@Composable
private fun statusAccentColor(status: DownloadJobStatus): Color {
    return when (status) {
        is DownloadJobStatus.Finished -> myColors.success
        is DownloadJobStatus.Canceled -> if (ExceptionUtils.isNormalCancellation(status.e)) {
            myColors.warning
        } else {
            myColors.error
        }
        DownloadJobStatus.IDLE -> myColors.warning
        is DownloadJobStatus.Retrying -> myColors.error
        is DownloadJobStatus.PreparingFile -> myColors.info
        DownloadJobStatus.Resuming,
        DownloadJobStatus.Downloading,
            -> myColors.primary
    }
}

private fun itemPercent(itemState: IDownloadItemState): Int? {
    return when (itemState) {
        is CompletedDownloadItemState -> 100
        is ProcessingDownloadItemState -> when (val status = itemState.status) {
            is DownloadJobStatus.PreparingFile -> status.percent
            else -> itemState.percent
        }
    }
}

@Composable
fun RenderDownloadItem(
    checked: Boolean?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    downloadItem: IDownloadItemState,
    errorReason: DownloadErrorReason?,
    fileIconProvider: FileIconProvider,
    modifier: Modifier,
) {
    val cardShape = RoundedCornerShape(18.dp)
    val status = downloadItem.statusOrFinished()
    val accent = statusAccentColor(status)
    val isSelected = checked == true
    val borderColor = if (isSelected) {
        myColors.primary / 0.65f
    } else {
        myColors.onSurface / 0.08f
    }

    WithContentColor(myColors.onSurface) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(myColors.surface)
                .let {
                    if (isSelected) {
                        it.background(
                            myColors.selectionGradient(0.16f, 0.05f, myColors.primary)
                        )
                    } else {
                        it
                    }
                }
                .border(if (isSelected) 1.5.dp else 1.dp, borderColor, cardShape)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AnimatedVisibility(checked != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CheckBox(
                            value = isSelected,
                            onValueChange = { onLongClick() },
                            size = 18.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent / 0.12f)
                        .border(1.dp, accent / 0.22f, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    RenderFileIcon(
                        downloadItem = downloadItem,
                        fileIconProvider = fileIconProvider,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = downloadItem.name,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = myTextSizes.base,
                            color = myColors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        RenderPercentBadge(downloadItem, accent)
                    }
                    Spacer(Modifier.height(9.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RenderProgressBar(
                            downloadItem,
                            Modifier
                                .weight(1f)
                                .height(PROGRESS_HEIGHT.dp)
                        )
                        if (downloadItem is ProcessingDownloadItemState) {
                            Spacer(Modifier.width(6.dp))
                            RenderProgressLight(downloadItem)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            RenderSubTexts(downloadItem, errorReason)
        }
    }
}

@Composable
private fun RenderPercentBadge(
    itemState: IDownloadItemState,
    accent: Color,
) {
    val percent = itemPercent(itemState)
    val isFinished = itemState.statusOrFinished() is DownloadJobStatus.Finished
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(accent / 0.14f)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (isFinished) {
            MyIcon(
                MyIcons.check,
                contentDescription = null,
                modifier = Modifier.size(11.dp),
                tint = accent,
            )
        }
        Text(
            text = if (percent != null) "$percent%" else "•••",
            fontSize = myTextSizes.xs,
            fontWeight = FontWeight.Bold,
            color = accent,
            maxLines = 1,
        )
    }
}

@Composable
fun RenderProgressLight(itemState: IDownloadItemState) {
    val color = when (val status = itemState.statusOrFinished()) {
        is DownloadJobStatus.IsActive -> {
            myColors.primaryGradient
        }

        is DownloadJobStatus.CanBeResumed -> {
            if (status is DownloadJobStatus.Canceled && !ExceptionUtils.isNormalCancellation(status.e)) {
                myColors.errorGradient
            } else {
                myColors.warningGradient
            }
        }

        DownloadJobStatus.Finished -> {
            myColors.successGradient
        }
    }
    Box(
        modifier = Modifier
            .size(PROGRESS_HEIGHT.dp)
            .background(color, CircleShape),
    )
}

@Composable
fun RenderSubTexts(itemState: IDownloadItemState, errorReason: DownloadErrorReason?) {
    CompositionLocalProvider(
        LocalTextStyle provides LocalTextStyle.current.copy(fontSize = myTextSizes.xs),
        LocalContentAlpha provides 0.78f
    ) {
        Box(
            Modifier.fillMaxWidth()
        ) {
            RenderLeftSubText(itemState, Modifier.align(Alignment.CenterStart))
            RenderCenterSubText(itemState, errorReason, Modifier.align(Alignment.Center))
            RenderRightSubText(itemState, Modifier.align(Alignment.CenterEnd))
        }
    }
}

@Composable
private fun RenderEta(itemState: ProcessingDownloadItemState, modifier: Modifier) {
    val eta = remember(itemState.remainingTime) {
        itemState.remainingTime?.let {
            convertTimeRemainingToHumanReadable(
                it,
                TimeNames.ShortNames
            )
        }.orEmpty()
    }
    Text(eta, modifier, fontWeight = FontWeight.Medium)
}

@OptIn(ExperimentalTime::class)
@Composable
private fun RenderAddedTime(itemState: IDownloadItemState, modifier: Modifier) {
    var dateAddedString by remember { mutableStateOf("") }
    val useRelativeDateTime = LocalUseRelativeDateTime.current

    LaunchedEffect(
        itemState.dateAdded,
        useRelativeDateTime,
    ) {
        val instant = Instant.fromEpochMilliseconds(itemState.dateAdded)
        if (useRelativeDateTime) {
            while (isActive) {
                val now = Clock.System.now()
                val period = now.periodUntil(instant, TimeZone.UTC)
                val relativeTime = prettifyRelativeTime(period)
                dateAddedString = relativeTime
                delay(1.seconds)
            }
        } else {
            val dateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
            dateAddedString = dateTime.format(MyDateAndTimeFormats.fullDateTime)
        }
    }
    Text(dateAddedString, modifier)
}

@Composable
fun RenderRightSubText(itemState: IDownloadItemState, modifier: Modifier) {
    if (itemState is ProcessingDownloadItemState && itemState.status is DownloadJobStatus.IsActive) {
        RenderEta(itemState, modifier)
    } else {
        RenderAddedTime(itemState, modifier)
    }
}

@Composable
fun RenderCenterSubText(itemState: IDownloadItemState, errorReason: DownloadErrorReason?, modifier: Modifier) {
    if (itemState is ProcessingDownloadItemState) {
        if (itemState.status is DownloadJobStatus.IsActive) {
            RenderSpeed(itemState.speed, modifier)
        } else {
            RenderTextStatus(itemState, errorReason, modifier)
        }
    }
}

@Composable
fun RenderTextStatus(
    itemState: IDownloadItemState,
    errorReason: DownloadErrorReason?,
    modifier: Modifier,
) {
    val status = createStatusStringWithReason(itemState, errorReason)
    Text(
        status.rememberString(),
        color = if (errorReason != null) {
            myColors.error
        } else {
            LocalContentColor.current
        },
        fontWeight = if (errorReason != null) FontWeight.SemiBold else FontWeight.Medium,
        modifier = modifier,
    )
}

@Composable
fun RenderSpeed(speed: Long, modifier: Modifier) {
    val target = LocalSpeedUnit.current
    val speedString = remember(speed) {
        convertPositiveSpeedToHumanReadable(speed, target)
    }
    Text(
        text = speedString,
        color = myColors.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier,
    )
}

@Composable
fun RenderLeftSubText(itemState: IDownloadItemState, modifier: Modifier) {
    val totalSize = itemState.contentLength
    val sizeUnit = LocalSizeUnit.current
    val totalSizeString = remember(totalSize, sizeUnit) {
        convertPositiveSizeToHumanReadable(totalSize, sizeUnit, true)
    }
    val progress = (itemState as? ProcessingDownloadItemState)?.progress
    val progressStringOrNull = remember(progress, sizeUnit) {
        progress?.let {
            convertPositiveSizeToHumanReadable(progress, sizeUnit, true)
        }
    }
    val text = buildString {
        progressStringOrNull?.let {
            append(it.rememberString())
            append(" / ")
        }
        append(totalSizeString.rememberString())
    }
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (itemState is ProcessingDownloadItemState && itemState.supportResume == false) {
            MyIcon(
                MyIcons.pause,
                contentDescription = null,
                modifier = Modifier.size(12.dp),
                tint = myColors.error,
            )
            Spacer(Modifier.width(3.dp))
        }
        Text(text)
    }
}


@Composable
private fun RenderFileIcon(
    downloadItem: IDownloadItemState,
    fileIconProvider: FileIconProvider,
) {
    MyIcon(
        icon = fileIconProvider.rememberIcon(downloadItem.name),
        contentDescription = null,
        modifier = Modifier.size(22.dp),
    )
}

@Composable
private fun RenderProgressBar(
    itemState: IDownloadItemState,
    modifier: Modifier,
) {
    val progress = itemPercent(itemState)?.let {
        it / 100f
    }

    val status = itemState.statusOrFinished()
    val background = when (status) {
        is DownloadJobStatus.Finished -> myColors.successGradient
        is DownloadJobStatus.Canceled -> if (ExceptionUtils.isNormalCancellation(status.e)) {
            myColors.warningGradient
        } else {
            myColors.errorGradient
        }

        DownloadJobStatus.IDLE -> myColors.warningGradient
        is DownloadJobStatus.Retrying -> myColors.errorGradient
        is DownloadJobStatus.PreparingFile -> myColors.infoGradient
        DownloadJobStatus.Resuming,
        DownloadJobStatus.Downloading,
            -> myColors.primaryGradient
    }

    Box(
        modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(myColors.onBackground / 15)
    ) {
        progress?.let { p ->
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(background)
                    .fillMaxHeight()
                    .fillMaxWidth(
                        animateFloatAsState(
                            p,
                            tween(120, easing = LinearEasing)
                        ).value
                    )
            )
        }
        if (progress == null && status is DownloadJobStatus.IsActive) {
            val anim = rememberInfiniteTransition()
            val l = 2000
            val endPos by anim.animateFloat(
                0f,
                1f,
                infiniteRepeatable(tween(l), RepeatMode.Restart)
            )
            val width by anim.animateFloat(
                6f, 16f, infiniteRepeatable(
                    keyframes {
                        durationMillis = l
                        0f atFraction 0f
                        0.75f atFraction 0.25f
                        0f atFraction 1f
                    },
                    repeatMode = RepeatMode.Restart
                )
            )
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(endPos)
            ) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(background)
                        .fillMaxHeight()
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(width)
                )
            }
        }
    }
}

@Composable
private fun JetFade(modifier: Modifier) {
    val color = myColors.onContrast / 0.80f
    Box(
        modifier,
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            Modifier
                .blur(2.dp, edgeTreatment = Unbounded)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(color, Color.Transparent)
                    )
                )
        )
        Box(
            Modifier
                .blur(1.dp, edgeTreatment = Unbounded)
                .fillMaxHeight(0.6f)
                .fillMaxWidth(0.4f)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            color,
                        )
                    )
                )
        )
    }
}