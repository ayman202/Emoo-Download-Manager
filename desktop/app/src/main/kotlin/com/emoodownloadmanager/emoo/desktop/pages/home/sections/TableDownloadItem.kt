package com.emoodownloadmanager.emoo.desktop.pages.home.sections

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.downloader.downloaditem.DownloadJobStatus
import com.emoodownloadmanager.emoo.downloader.monitor.CompletedDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.IDownloadItemState
import com.emoodownloadmanager.emoo.downloader.monitor.ProcessingDownloadItemState
import com.emoodownloadmanager.emoo.downloader.utils.ExceptionUtils
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.ui.widget.CheckBox
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.util.*
import com.emoodownloadmanager.emoo.shared.util.category.Category
import com.emoodownloadmanager.emoo.shared.util.downloaderror.DownloadErrorReason
import com.emoodownloadmanager.emoo.shared.util.ui.LocalContentColor
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.resources.MyStringResource
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.periodUntil
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

val LocalDownloadItemProperties =
    compositionLocalOf<DownloadItemProperties> { error("not provided download properties") }


data class DownloadItemProperties(
    val isSelected: Boolean,
    val iDownloadItemState: IDownloadItemState,
)


@Composable
private fun isSelected(): Boolean {
    return LocalDownloadItemProperties.current.isSelected
}


@Composable
fun CheckCell(
    onCheckedChange: (Long, Boolean) -> Unit,
    dItemState: IDownloadItemState,
) {
    val isChecked = isSelected()
    CheckBox(
        value = isChecked,
        onValueChange = {
            onCheckedChange(dItemState.id, it)
        },
        modifier = Modifier.focusProperties {
            canFocus = false
        },
        size = 13.dp,
    )
}

@Composable
fun NameCell(
    itemState: IDownloadItemState,
    category: Category?,
    fileIconProvider: FileIconProvider,
) {
    val fileIcon = fileIconProvider.rememberIcon(itemState.name)
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(myColors.surface)
                .border(1.dp, myColors.onSurface / 0.08f, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            MyIcon(
                icon = fileIcon,
                modifier = Modifier.size(16.dp),
                contentDescription = null,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = itemState.name,
                maxLines = 1,
                fontSize = myTextSizes.base,
                fontWeight = FontWeight.Medium,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                category?.name ?: myStringResource(Res.string.general),
                maxLines = 1,
                fontSize = myTextSizes.xs,
                color = LocalContentColor.current / 0.55f,
            )
        }
    }
}

@Composable
fun TimeLeftCell(
    itemState: IDownloadItemState,
) {
    (itemState as? ProcessingDownloadItemState)?.remainingTime?.let { remaining ->
        Text(
            text = convertTimeRemainingToHumanReadable(remaining, TimeNames.ShortNames),
            maxLines = 1,
            fontSize = myTextSizes.base,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun DateAddedCell(
    itemState: IDownloadItemState,
) {
    DateCell(itemState, dateSelector = IDownloadItemState::dateAdded)
}

@Composable
fun DateStartedCell(
    itemState: IDownloadItemState,
) {
    DateCell(itemState, dateSelector = IDownloadItemState::startTime)
}

@Composable
fun DateFinishedCell(
    itemState: IDownloadItemState,
) {
    DateCell(itemState, dateSelector = IDownloadItemState::completeTime)
}

@Composable
fun DateCell(
    itemState: IDownloadItemState,
    dateSelector: (IDownloadItemState) -> Long
) {
    var dateString by remember { mutableStateOf("") }
    val useRelativeDateTime = LocalUseRelativeDateTime.current

    val date = dateSelector(itemState)
    LaunchedEffect(
        date,
        useRelativeDateTime,
    ) {
        if (date <= 0L) {
            dateString = ""
            return@LaunchedEffect
        }
        val instant = Instant.fromEpochMilliseconds(date)
        if (useRelativeDateTime) {
            while (isActive) {
                val now = Clock.System.now()
                val period = now.periodUntil(instant, TimeZone.UTC)
                val relativeTime = prettifyRelativeTime(period)
                dateString = relativeTime
                delay(1.seconds)
            }
        } else {
            val dateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
            dateString = dateTime.format(MyDateAndTimeFormats.fullDateTime)
        }
    }
    Text(
        text = dateString,
        maxLines = 1,
        fontSize = myTextSizes.base,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun LocationCell(
    itemState: IDownloadItemState,
) {
    Text(
        text = itemState.folder,
        maxLines = 1,
        fontSize = myTextSizes.base,
        overflow = TextOverflow.Ellipsis,
    )
}


@Composable
fun SpeedCell(
    itemState: IDownloadItemState,
) {
    (itemState as? ProcessingDownloadItemState)?.speed?.let { remaining ->
        if (itemState.status == DownloadJobStatus.Downloading) {
            Text(
                text = convertPositiveSpeedToHumanReadable(
                    remaining,
                    LocalSpeedUnit.current,
                ),
                maxLines = 1,
                fontSize = myTextSizes.base,
                fontWeight = FontWeight.SemiBold,
                color = myColors.primary,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SizeCell(
    item: IDownloadItemState,
) {
    item.contentLength.let {
        Text(
            convertPositiveSizeToHumanReadable(
                it,
                LocalSizeUnit.current
            ).rememberString(),
            maxLines = 1,
            fontSize = myTextSizes.base,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun StatusCell(
    itemState: IDownloadItemState,
    errorReason: DownloadErrorReason?,
) {
    when (itemState) {
        is ProcessingDownloadItemState -> {
            when (val status = itemState.status) {
                is DownloadJobStatus.Canceled -> {
                    ProgressAndPercent(
                        percent = itemState.percent,
                        status = if (ExceptionUtils.isNormalCancellation(status.e)) {
                            if (!itemState.gotAnyProgress) {
                                DownloadProgressStatus.Added
                            } else {
                                DownloadProgressStatus.Paused
                            }
                        } else {
                            DownloadProgressStatus.Error
                        },
                        gotAnyProgress = itemState.gotAnyProgress,
                        isWaiting = itemState.isWaiting,
                        errorReason = errorReason,
                    )
                }

                DownloadJobStatus.IDLE -> {
                    ProgressAndPercent(
                        percent = itemState.percent,
                        status = if (!itemState.gotAnyProgress) {
                            DownloadProgressStatus.Added
                        } else {
                            DownloadProgressStatus.Paused
                        },
                        gotAnyProgress = itemState.gotAnyProgress,
                        isWaiting = itemState.isWaiting,
                    )
                }

                DownloadJobStatus.Downloading -> {
                    ProgressAndPercent(
                        percent = itemState.percent,
                        status = DownloadProgressStatus.Downloading,
                        gotAnyProgress = itemState.gotAnyProgress,
                        isWaiting = itemState.isWaiting,
                    )
                }

                is DownloadJobStatus.PreparingFile -> {
                    ProgressAndPercent(
                        percent = status.percent,
                        status = DownloadProgressStatus.CreatingFile,
                        gotAnyProgress = itemState.gotAnyProgress,
                        isWaiting = itemState.isWaiting,
                    )
                }

                is DownloadJobStatus.Resuming -> {
                    ProgressAndPercent(
                        percent = itemState.percent,
                        status = DownloadProgressStatus.Resuming,
                        gotAnyProgress = itemState.gotAnyProgress,
                        isWaiting = itemState.isWaiting,
                    )
                }

                is DownloadJobStatus.Retrying -> {
                    ProgressAndPercent(
                        percent = itemState.percent,
                        status = DownloadProgressStatus.Retrying,
                        gotAnyProgress = itemState.gotAnyProgress,
                        isWaiting = itemState.isWaiting,
                    )
                }

                DownloadJobStatus.Finished -> StatusBadge(
                    myStringResource(itemState.status.toStringResource()),
                    myColors.success,
                )
            }
        }

        is CompletedDownloadItemState -> {
            StatusBadge(
                myStringResource(Res.string.finished),
                myColors.success,
            )
        }
    }
}

@Composable
private fun DownloadJobStatus.toStringResource(): MyStringResource {
    return when (this) {
        is DownloadJobStatus.Canceled -> Res.string.canceled
        DownloadJobStatus.Downloading -> Res.string.downloading
        DownloadJobStatus.Finished -> Res.string.finished
        DownloadJobStatus.IDLE -> Res.string.idle
        is DownloadJobStatus.PreparingFile -> Res.string.preparing_file
        DownloadJobStatus.Resuming -> Res.string.resuming
        is DownloadJobStatus.Retrying -> Res.string.retrying
    }
}

private fun DownloadProgressStatus.toStringResource(): MyStringResource {
    return when (this) {
        DownloadProgressStatus.Added -> Res.string.added
        DownloadProgressStatus.Error -> Res.string.error
        DownloadProgressStatus.Paused -> Res.string.paused
        DownloadProgressStatus.CreatingFile -> Res.string.creating_file
        DownloadProgressStatus.Resuming -> Res.string.resuming
        DownloadProgressStatus.Downloading -> Res.string.downloading
        DownloadProgressStatus.Retrying -> Res.string.retrying
    }
}

@Composable
private fun StatusBadge(
    string: String,
    color: Color,
) {
    Text(
        text = string,
        maxLines = 1,
        fontSize = myTextSizes.xs,
        fontWeight = FontWeight.SemiBold,
        overflow = TextOverflow.Ellipsis,
        color = color,
        modifier = Modifier
            .clip(CircleShape)
            .background(color / 0.14f)
            .border(1.dp, color / 0.25f, CircleShape)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
private fun SimpleStatus(
    string: String,
    color: Color = LocalContentColor.current,
    fontWeight: FontWeight = FontWeight.Medium,
) {
    Text(
        text = string,
        maxLines = 1,
        fontSize = myTextSizes.sm,
        fontWeight = fontWeight,
        overflow = TextOverflow.Ellipsis,
        color = color,
    )
}

private enum class DownloadProgressStatus {
    Added, Error, Paused, CreatingFile, Resuming, Downloading, Retrying
}

@Composable
private fun ProgressAndPercent(
    percent: Int?,
    status: DownloadProgressStatus,
    gotAnyProgress: Boolean,
    isWaiting: Boolean,
    errorReason: DownloadErrorReason? = null,
) {
    var isError = false
    val background = when (status) {
        DownloadProgressStatus.Error -> {
            isError = true
            myColors.errorGradient
        }

        DownloadProgressStatus.Paused, DownloadProgressStatus.Added -> myColors.warningGradient
        DownloadProgressStatus.CreatingFile -> myColors.infoGradient
        DownloadProgressStatus.Resuming -> myColors.infoGradient
        DownloadProgressStatus.Downloading -> myColors.primaryGradient
        DownloadProgressStatus.Retrying -> myColors.errorGradient
    }

    var statusString = myStringResource(
        if (isWaiting) {
            Res.string.waiting
        } else {
            status.toStringResource()
        }
    )
    if (isError && errorReason != null) {
        statusString = errorReason.title
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val statusText = if (gotAnyProgress) {
            "${percent ?: "."}%  $statusString"
        } else {
            statusString
        }
        SimpleStatus(
            string = statusText,
            color = if (isError) {
                myColors.error
            } else {
                LocalContentColor.current
            },
            fontWeight = if (isError || status == DownloadProgressStatus.Downloading) {
                FontWeight.SemiBold
            } else {
                FontWeight.Medium
            },
        )
        if (status != DownloadProgressStatus.Added) {
            ProgressStatus(percent, background)
        }
    }
}

@Composable
private fun ProgressStatus(
    percent: Int?,
    background: Brush = myColors.primaryGradient,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(myColors.onSurface / 0.12f)
    ) {
        if (percent != null) {
            val w = (percent / 100f).coerceIn(0f..1f)
            Spacer(
                Modifier
                    .height(6.dp)
                    .fillMaxWidth(
                        animateFloatAsState(
                            w,
                            tween(120)
                        ).value
                    )
                    .clip(CircleShape)
                    .background(background)
            )
        }
    }
}