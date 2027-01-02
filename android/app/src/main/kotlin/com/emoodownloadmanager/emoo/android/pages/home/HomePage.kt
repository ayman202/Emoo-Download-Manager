package com.emoodownloadmanager.emoo.android.pages.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.roundToIntRect
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.emoodownloadmanager.emoo.android.pages.enterurl.EnterNewURLPage
import com.emoodownloadmanager.emoo.android.pages.home.sections.DownloadQRDialog
import com.emoodownloadmanager.emoo.android.pages.home.sections.sort.RenderSortMenu
import com.emoodownloadmanager.emoo.android.pages.qrcode.rememberQrCodeScannerLauncher
import com.emoodownloadmanager.emoo.android.ui.menu.RenderMenuInSinglePage
import com.emoodownloadmanager.emoo.android.ui.page.PageFooter
import com.emoodownloadmanager.emoo.android.ui.page.PageUi
import com.emoodownloadmanager.emoo.android.ui.page.rememberHeaderAlpha
import com.emoodownloadmanager.emoo.android.util.AndroidIntentUtils
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.pages.home.BaseHomeComponent
import com.emoodownloadmanager.emoo.shared.pages.home.CategoryDeletePromptState
import com.emoodownloadmanager.emoo.shared.pages.home.ConfirmPromptState
import com.emoodownloadmanager.emoo.shared.pages.home.DeletePromptState
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.ui.widget.rememberMyComponentCustomRectPositionProvider
import com.emoodownloadmanager.emoo.shared.util.LocalSpeedUnit
import com.emoodownloadmanager.emoo.shared.util.OnFullyDismissed
import com.emoodownloadmanager.emoo.shared.util.ResponsiveDialog
import com.emoodownloadmanager.emoo.shared.util.convertPositiveSpeedToHumanReadable
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.mvi.HandleEffects
import com.emoodownloadmanager.emoo.shared.util.rememberChild
import com.emoodownloadmanager.emoo.shared.util.rememberResponsiveDialogState
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.compose.modifiers.silentClickable
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource
import kotlinx.coroutines.launch


@Composable
fun HomePage(component: HomeComponent) {
    val selectionList by component.selectionList.collectAsState()
    val density = LocalDensity.current
    var contentPaddingValues by remember {
        mutableStateOf(PaddingValues.Zero)
    }
    val topPaddingInDp = contentPaddingValues.calculateTopPadding()
    val bottomPaddingInDp = contentPaddingValues.calculateBottomPadding()
    var showDeletePromptState by remember {
        mutableStateOf(null as DeletePromptState?)
    }
    var showDeleteCategoryPromptState by remember {
        mutableStateOf(null as CategoryDeletePromptState?)
    }
    var showConfirmPrompt by remember {
        mutableStateOf(null as ConfirmPromptState?)
    }
    val lazyListState = rememberLazyListState()
    val downloadList by component.sortedDownloadList.collectAsState()
    val activeCount by component.activeDownloadCountFlow.collectAsState()
    val globalSpeed by component.globalSpeedFlow.collectAsState(0L)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val direction = LocalLayoutDirection.current
    val qrCodeScannerLaunch = rememberQrCodeScannerLauncher {
        component.onQRCodeScanned(it)
    }
    HandleEffects(component) { effect ->
        when (effect) {
            is BaseHomeComponent.Effects.Common -> {
                when (effect) {
                    is BaseHomeComponent.Effects.Common.DeleteItems -> {
                        if (effect.list.isNotEmpty()) {
                            showDeletePromptState = DeletePromptState(
                                downloadList = effect.list,
                                finishedCount = effect.finishedCount,
                                unfinishedCount = effect.unfinishedCount,
                            )
                        }
                    }

                    is BaseHomeComponent.Effects.Common.DeleteCategory -> {
                        showDeleteCategoryPromptState = CategoryDeletePromptState(effect.category)
                    }

                    is BaseHomeComponent.Effects.Common.AutoCategorize -> {
                        showConfirmPrompt = ConfirmPromptState(
                            title = Res.string.confirm_auto_categorize_downloads_title.asStringSource(),
                            description = Res.string.confirm_auto_categorize_downloads_description.asStringSource(),
                            onConfirm = component::onConfirmAutoCategorize
                        )
                    }

                    is BaseHomeComponent.Effects.Common.ResetCategoriesToDefault -> {
                        showConfirmPrompt = ConfirmPromptState(
                            title = Res.string.confirm_reset_to_default_categories_title.asStringSource(),
                            description = Res.string.confirm_reset_to_default_categories_description.asStringSource(),
                            onConfirm = component::onConfirmResetCategories
                        )
                    }

                    is BaseHomeComponent.Effects.Common.ScrollToDownloadItem -> {
                        val id = effect.downloadId
                        val positionOrNull = downloadList
                            .indexOfFirst { it.id == id }
                            .takeIf { it != -1 }

                        positionOrNull?.let { index ->
                            if (effect.skipIfVisible) {
                                val isVisible = lazyListState.layoutInfo.visibleItemsInfo.any {
                                    it.index == index
                                }
                                if (isVisible) {
                                    return@let
                                }
                            }
                            coroutineScope.launch {
                                lazyListState.scrollToItem(index)
                            }
                        }
                    }
                }
            }

            is HomeComponent.Effects -> {
                when (effect) {
                    is HomeComponent.Effects.ShareFiles -> {
                        AndroidIntentUtils.shareFiles(context, effect.files)
                    }
                    is HomeComponent.Effects.ScanQRCode -> {
                        qrCodeScannerLaunch()
                    }
                }
            }
            else -> {}
        }
    }
    val isOverlayVisible by component.isOverlayVisible.collectAsState()
    Box(
        Modifier.fillMaxSize()
    ) {
        PageUi(
            header = {
                val headerAlpha = rememberHeaderAlpha(
                    lazyListState,
                    density.run {
                        topPaddingInDp.toPx()
                    },
                ).value
                FloatingHomeHeader(
                    scrollFraction = headerAlpha,
                    activeCount = activeCount,
                    totalCount = downloadList.size,
                    globalSpeed = globalSpeed,
                )
            },
            footer = {
                PageFooter {
                    Footer(
                        Modifier,
                        component,
                    )
                }
            },
        ) { params ->
            contentPaddingValues = params.paddingValues
            Box {
                Column(
                    Modifier
                        .fillMaxSize()
                        .background(myColors.background),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DownloadList(
                        downloadList = downloadList,
                        selectionList = selectionList,
                        onItemSelectionChange = { id, checked ->
                            component.onItemSelectionChange(id, checked)
                        },
                        onItemClicked = {
                            component.onItemClicked(it)
                        },
                        fileIconProvider = component.fileIconProvider,
                        onNewSelection = {
                            component.newSelection(ids = it)
                        },
                        lazyListState = lazyListState,
                        modifier = Modifier
                            .weight(1f),
                        contentPadding = params.paddingValues,
                        downloadErrorReasons = component.failedDownloads.collectAsState().value,
                    )
                }
                AnimatedVisibility(
                    isOverlayVisible,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .fillMaxSize()
                            .background(
                                Color.Black.copy(alpha = 0.5f),
                            )
                            .silentClickable {
                                component.onOverlayClicked()
                            }
                    )
                }
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(bottomPaddingInDp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    myColors.background / 0.92f,
                                )
                            )
                        )
                )
            }
        }
        RenderAboveBottonNavigation(
            component, Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = contentPaddingValues.calculateLeftPadding(direction),
                    end = contentPaddingValues.calculateRightPadding(direction),
                )
                .padding(horizontal = 16.dp)
                .statusBarsPadding()
                .padding(bottom = bottomPaddingInDp)
        )
    }

    val enterNewURLComponent = component.enterNewLinkSlot.rememberChild()
    val state = rememberResponsiveDialogState(false)
    LaunchedEffect(enterNewURLComponent) {
        if (enterNewURLComponent == null) {
            state.hide()
        } else {
            state.show()
        }
    }
    state.OnFullyDismissed {
        component.closeEnterNewURLWindow()
    }
    val onDismissEnterNewURLComponent = {
        state.hide()
    }
    ResponsiveDialog(
        state = state,
        onDismiss = onDismissEnterNewURLComponent
    ) {
        enterNewURLComponent?.let {
            EnterNewURLPage(it, onDismissEnterNewURLComponent)
        }
    }
    RenderPrompts(
        component = component,
        showDeletePromptState = showDeletePromptState,
        showDeleteCategoryPrompt = showDeleteCategoryPromptState,
        showConfirmPrompt = showConfirmPrompt,
        closeConfirmPrompt = {
            showConfirmPrompt = null
        },
        closeDeleteCategoryPrompt = {
            showDeleteCategoryPromptState = null
        },
        closeDeletePrompt = {
            showDeletePromptState = null
        },
    )

    val showQRCode by component.copyQRCodeScreen.collectAsState()
    showQRCode?.let {
        DownloadQRDialog(
            data = it,
            onClose = component::closeQRCodeScreen
        )
    }
}

@Composable
private fun FloatingHomeHeader(
    scrollFraction: Float,
    activeCount: Int,
    totalCount: Int,
    globalSpeed: Long,
) {
    val speedUnit = LocalSpeedUnit.current
    val speedText = remember(globalSpeed, speedUnit) {
        if (globalSpeed > 0L) {
            convertPositiveSpeedToHumanReadable(globalSpeed, speedUnit)
        } else {
            null
        }
    }
    val cardShape = RoundedCornerShape(22.dp)
    val bgAlpha = (0.88f + scrollFraction * 0.10f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        myColors.background / 0.94f,
                        myColors.background / 0.55f,
                        Color.Transparent,
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow((2f + scrollFraction * 6f).dp, cardShape)
                .clip(cardShape)
                .background(myColors.surface / bgAlpha)
                .border(1.dp, myColors.onSurface / 0.10f, cardShape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(myColors.background / 0.65f)
                    .border(1.dp, myColors.onSurface / 0.08f, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                MyIcon(
                    MyIcons.appIcon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = myStringResource(Res.string.app_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = myTextSizes.lg,
                    color = myColors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                WithContentAlpha(0.65f) {
                    val subtitle = if (activeCount > 0) {
                        "$activeCount ${myStringResource(Res.string.downloading)}"
                    } else {
                        "$totalCount"
                    }
                    Text(
                        text = subtitle,
                        fontSize = myTextSizes.xs,
                        color = if (activeCount > 0) myColors.primary else myColors.onSurface,
                        fontWeight = if (activeCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                    )
                }
            }
            AnimatedVisibility(
                visible = activeCount > 0 && speedText != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(myColors.primary / 0.14f)
                        .border(1.dp, myColors.primary / 0.30f, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    MyIcon(
                        MyIcons.speed,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = myColors.primary,
                    )
                    Text(
                        text = speedText.orEmpty(),
                        fontSize = myTextSizes.xs,
                        fontWeight = FontWeight.SemiBold,
                        color = myColors.primary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun Footer(
    modifier: Modifier,
    component: HomeComponent,
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val selectionList by component.selectionList.collectAsState()
        AnimatedContent(
            selectionList.isNotEmpty(),
            transitionSpec = {
                val enter = slideInVertically(tween()) { it } + fadeIn(tween())
                val exit = slideOutVertically(tween()) { it } + fadeOut(tween())
                enter togetherWith exit
            },
            modifier = Modifier
        ) { hasSelection ->
            val commonModifier = Modifier
                .navigationBarsPadding()
                .padding(bottom = 8.dp)
            if (hasSelection) {
                RenderDownloadOptions(
                    modifier = commonModifier,
                    component = component,
                )
            } else {
                BottomNavigation(
                    commonModifier,
                    component,
                )
            }
        }
    }
}

@Composable
fun RenderAboveBottonNavigation(component: HomeComponent, modifier: Modifier) {
    val enter = fadeIn() + expandIn { IntSize(it.width, 0) }
    val exit = fadeOut() + shrinkOut { IntSize(it.width, 0) }
    RenderSortMenu(component, modifier, enter, exit)
    RenderStatusFilterMenu(component, modifier, enter, exit)
}

@Composable
private fun RenderDownloadOptions(
    modifier: Modifier,
    component: HomeComponent,
) {
    val selection by component.selectionList.collectAsState()
    val downloadList by component.sortedDownloadList.collectAsState()
    val filterMode by component.filterMode
    val selectedQueue = (filterMode as? HomeComponent.FilterMode.Queue)?.queue
    SelectionMenuBox(
        modifier = modifier,
        options = component.downloadActions.androidMenu,
        onRequestClose = component::clearSelection,
        renderSubMenu = { optionMenuProps, onRequestClose ->
            val state = rememberResponsiveDialogState(false)
            val onDismiss = {
                state.hide()
            }
            LaunchedEffect(optionMenuProps) {
                if (optionMenuProps == null) {
                    state.hide()
                } else {
                    state.show()
                }
            }
            state.OnFullyDismissed {
                onRequestClose()
            }
            optionMenuProps?.let {
                Popup(
                    popupPositionProvider = rememberMyComponentCustomRectPositionProvider(
                        providedAnchorBounds = it.layoutCoordinates.boundsInWindow().roundToIntRect(),
                        anchor = Alignment.TopEnd,
                        alignment = Alignment.TopStart,
                        offset = DpOffset(0.dp, (-4).dp)
                    ),
                    properties = PopupProperties(
                        focusable = true,
                        dismissOnClickOutside = true,
                    ),
                    onDismissRequest = onDismiss,
                ) {
                    RenderMenuInSinglePage(
                        optionMenuProps.subMenu,
                        onDismiss,
                        Modifier.width(IntrinsicSize.Max)
                    )
                }
            }
        },
        onRequestSelectAll = component::selectAll,
        onRequestSelectInside = component::onRequestSelectInside,
        onRequestInvertSelection = component::onRequestInvertSelection,
        selectionCount = selection.size,
        total = downloadList.size,
        queueItemsMenu = selectedQueue?.let {
            QueueSelectedItemsMenuProps(
                queueName = it.name,
                onRequestQueueItemsUp = component::reorderQueueItemsUp,
                onRequestQueueItemsDown = component::reorderQueueItemsDown,
                onRequestRemoveItemsFromQueue = component::removeQueueItems,
            )
        }
    )
}