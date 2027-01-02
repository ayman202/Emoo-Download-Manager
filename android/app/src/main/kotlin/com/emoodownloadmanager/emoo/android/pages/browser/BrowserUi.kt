package com.emoodownloadmanager.emoo.android.pages.browser

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.android.pages.browser.bookmark.BookmarkList
import com.emoodownloadmanager.emoo.android.pages.browser.bookmark.EditBookmarkSheet
import com.emoodownloadmanager.emoo.android.storage.BrowserBookmark
import com.emoodownloadmanager.emoo.android.ui.SheetHeader
import com.emoodownloadmanager.emoo.android.ui.SheetTitle
import com.emoodownloadmanager.emoo.android.ui.SheetUI
import com.emoodownloadmanager.emoo.android.ui.menu.RenderMenuInSheet
import com.emoodownloadmanager.emoo.android.ui.page.PageUi
import com.emoodownloadmanager.emoo.android.ui.widget.LoadingState
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.ui.widget.ActionButton
import com.emoodownloadmanager.emoo.shared.ui.widget.MyTextField
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.ui.widget.TransparentIconActionButton
import com.emoodownloadmanager.emoo.shared.util.ClipboardUtil
import com.emoodownloadmanager.emoo.shared.util.ResponsiveDialog
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.rememberResponsiveDialogState
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentColor
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.mySpacings
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource
import java.net.URI

private fun extractDisplayHost(url: String?): String? {
    if (url.isNullOrBlank()) return null
    return runCatching {
        URI(url).host?.removePrefix("www.")?.takeIf { it.isNotBlank() }
    }.getOrNull()
}

@Composable
fun BrowserPage(
    browserComponent: BrowserComponent,
) {
    val scope = rememberCoroutineScope()
    val viewRegistry = remember {
        WebViewRegistry(scope, browserComponent)
    }
    DisposableEffect(viewRegistry) {
        onDispose {
            viewRegistry.disposeAll()
        }
    }
    val tabs by browserComponent.tabs.collectAsState()
    val bookmarks by browserComponent.bookmarks.collectAsState()
    val tab = tabs.activeTab
    val tabWebViewHolder = remember(tab?.tabId) {
        tab?.let {
            viewRegistry.getWebViewHolder(it)
        }
    }
    val currentUrl = tabWebViewHolder?.tab?.tabState?.lastLoadedUrl
    val currentTitle = tabWebViewHolder?.tab?.tabState?.pageTitle
    val isCurrentBookmarked = remember(bookmarks, currentUrl) {
        !currentUrl.isNullOrBlank() && bookmarks.any { it.url == currentUrl }
    }

    BackHandler(tabs.tabsSize > 1) {
        tab?.let {
            browserComponent.closeTab(tab.tabId)
        }
    }
    BackHandler(tabWebViewHolder?.navigator?.canGoBack ?: false) {
        tabWebViewHolder?.webView?.goBack()
    }
    LaunchedEffect(tabs) {
        viewRegistry.onTabsUpdated(tabs)
    }

    PageUi(
        modifier = Modifier
            .fillMaxSize()
            .background(myColors.background),
        header = {
            BrowserTopBar(
                title = currentTitle,
                url = currentUrl,
                isBookmarked = isCurrentBookmarked,
                canBookmark = !currentUrl.isNullOrBlank(),
                onToggleBookmark = {
                    if (!currentUrl.isNullOrBlank()) {
                        if (isCurrentBookmarked) {
                            browserComponent.removeBookmark(currentUrl)
                        } else {
                            browserComponent.promptAddBookmark(
                                BrowserBookmark(
                                    url = currentUrl,
                                    title = currentTitle?.takeIf { it.isNotBlank() }
                                        ?: extractDisplayHost(currentUrl)
                                        ?: currentUrl,
                                )
                            )
                        }
                    }
                },
                onNewTab = {
                    browserComponent.newTab()
                },
            )
        },
        footer = {
            BrowserBottomDock(
                browserComponent = browserComponent,
                currentWebViewHolder = tabWebViewHolder,
                tabs = tabs,
                loadingState = tab?.tabState?.loadingState,
            )
        }
    ) { contentParams ->
        AnimatedContent(
            targetState = tabWebViewHolder,
            transitionSpec = {
                (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.985f)) togetherWith
                        fadeOut(tween(180))
            },
            label = "browser_content",
        ) { activeHolder ->
            if (activeHolder != null) {
                EmooDMWebView(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(myColors.background)
                        .padding(contentParams.paddingValues),
                    webViewHolder = activeHolder,
                )
            } else {
                EmptyPage(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(myColors.background)
                        .padding(contentParams.paddingValues),
                    bookmarks = bookmarks,
                    onRequestOpenUrlFromClipboard = {
                        ClipboardUtil.read()?.let {
                            browserComponent.newTab(
                                browserComponent.createNewUrlFor(it)
                            )
                        }
                    },
                    onRequestOpenBookmarks = {
                        browserComponent.setShowBookmarkList(true)
                    },
                    onBookmarkClick = { bookmark ->
                        val newLink = browserComponent.createNewUrlFor(bookmark.url)
                        browserComponent.newTab(newLink)
                    },
                )
            }
        }
    }

    RenderMenuInSheet(
        browserComponent.contextMenu.collectAsState().value,
        browserComponent::closeContextMenu,
    )
    BookmarkList(
        visible = browserComponent.showBookmarkList.collectAsState().value,
        onDismissRequest = {
            browserComponent.setShowBookmarkList(false)
        },
        onRemoveBookmarkRequest = {
            browserComponent.removeBookmark(it.url)
        },
        onBookmarkClick = {
            browserComponent.setShowBookmarkList(false)
            val newLink = browserComponent.createNewUrlFor(it.url)
            tabWebViewHolder
                ?.navigator
                ?.loadUrl(newLink)
                ?: browserComponent.newTab(newLink)
        },
        bookmarks = bookmarks,
        onRequestEditBookmark = browserComponent::promptEditBookmark,
        onRequestNewBookmark = {
            browserComponent.promptAddBookmark(BrowserBookmark("", ""))
        },
    )
    val editBookmarkState by browserComponent.editBookmarkState.collectAsState()
    editBookmarkState?.let { s ->
        EditBookmarkSheet(
            state = s,
            onSave = {
                browserComponent.addToBookmarks(
                    it,
                    if (s.editMode) s.initialValue else null,
                )
                browserComponent.dismissEditBookmark()
            },
            onCancel = {
                browserComponent.dismissEditBookmark()
            }
        )
    }
    RenderMenuInSheet(
        browserComponent.mainMenu.collectAsState().value,
        browserComponent::closeMainMenu,
    )
}

@Composable
private fun BrowserTopBar(
    title: String?,
    url: String?,
    isBookmarked: Boolean,
    canBookmark: Boolean,
    onToggleBookmark: () -> Unit,
    onNewTab: () -> Unit,
) {
    val host = remember(url) { extractDisplayHost(url) }
    val borderColor = myColors.onSurface / if (myColors.isLight) 0.08f else 0.14f
    val bookmarkBg by animateColorAsState(
        targetValue = if (isBookmarked) myColors.primary / 0.16f else myColors.onSurface / 0.06f,
        animationSpec = tween(220),
        label = "bookmark_bg",
    )
    val bookmarkTint by animateColorAsState(
        targetValue = if (isBookmarked) myColors.primary else myColors.onSurface / 0.78f,
        animationSpec = tween(220),
        label = "bookmark_tint",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        myColors.background,
                        myColors.background / 0.94f,
                        myColors.background / 0f,
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (myColors.isLight) 6.dp else 10.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = myColors.primary / 0.10f,
                    spotColor = myColors.primary / 0.14f,
                )
                .clip(RoundedCornerShape(20.dp))
                .background(myColors.surface / if (myColors.isLight) 0.96f else 0.94f)
                .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(myColors.primaryGradient),
                contentAlignment = Alignment.Center,
            ) {
                MyIcon(
                    MyIcons.earth,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = myColors.onPrimaryGradient,
                )
            }
            Spacer(Modifier.width(10.dp))
            AnimatedContent(
                targetState = (title?.takeIf { it.isNotBlank() } ?: myStringResource(Res.string.browser)) to host,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 4 }) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 4 })
                },
                modifier = Modifier.weight(1f),
                label = "browser_header_title",
            ) { (displayTitle, displayHost) ->
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = displayTitle,
                        color = myColors.onSurface,
                        fontSize = myTextSizes.base,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!displayHost.isNullOrBlank()) {
                        Text(
                            text = displayHost,
                            color = myColors.onSurface / 0.55f,
                            fontSize = myTextSizes.xs,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            AnimatedVisibility(
                visible = canBookmark,
                enter = fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.8f),
                exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.8f),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(bookmarkBg)
                        .border(
                            1.dp,
                            if (isBookmarked) myColors.primary / 0.35f else Color.Transparent,
                            CircleShape,
                        )
                        .clickable(
                            role = Role.Button,
                            onClick = onToggleBookmark,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    MyIcon(
                        MyIcons.hearth,
                        contentDescription = myStringResource(
                            if (isBookmarked) Res.string.browser_remove_from_bookmarks
                            else Res.string.browser_add_to_bookmarks
                        ),
                        modifier = Modifier.size(18.dp),
                        tint = bookmarkTint,
                    )
                }
            }
            if (canBookmark) {
                Spacer(Modifier.width(6.dp))
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(myColors.onSurface / 0.06f)
                    .clickable(
                        role = Role.Button,
                        onClick = onNewTab,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                MyIcon(
                    MyIcons.add,
                    contentDescription = myStringResource(Res.string.browser_new_tab),
                    modifier = Modifier.size(18.dp),
                    tint = myColors.onSurface,
                )
            }
        }
    }
}

@Composable
private fun BrowserBottomDock(
    browserComponent: BrowserComponent,
    currentWebViewHolder: WebViewHolder?,
    tabs: EmooDMTabs,
    loadingState: LoadingState?,
) {
    val isLoading = loadingState is LoadingState.Loading
    val targetProgress = if (loadingState is LoadingState.Loading) {
        loadingState.progress.coerceIn(0.06f, 1f)
    } else {
        0f
    }
    val smoothProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "browser_progress",
    )
    val borderColor = myColors.onSurface / if (myColors.isLight) 0.09f else 0.15f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        myColors.background / 0f,
                        myColors.background / 0.92f,
                        myColors.background,
                    )
                )
            )
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (myColors.isLight) 10.dp else 16.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = myColors.primary / 0.12f,
                    spotColor = myColors.primary / 0.18f,
                )
                .clip(RoundedCornerShape(24.dp))
                .background(myColors.surface / if (myColors.isLight) 0.98f else 0.96f)
                .border(1.dp, borderColor, RoundedCornerShape(24.dp)),
        ) {
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(260)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(myColors.onSurface / 0.06f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(smoothProgress)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        myColors.primary,
                                        myColors.secondary,
                                        myColors.info,
                                    )
                                )
                            ),
                    )
                }
            }
            WithContentColor(myColors.onSurface) {
                AddressBar(
                    browserComponent = browserComponent,
                    currentWebViewHolder = currentWebViewHolder,
                    tabs = tabs,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun EmptyPage(
    modifier: Modifier,
    onRequestOpenUrlFromClipboard: () -> Unit,
    onRequestOpenBookmarks: () -> Unit,
    bookmarks: List<BrowserBookmark> = emptyList(),
    onBookmarkClick: (BrowserBookmark) -> Unit = {},
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                myColors.primary / 0.24f,
                                myColors.secondary / 0.08f,
                                Color.Transparent,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .shadow(
                            elevation = 14.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = myColors.primary / 0.35f,
                            spotColor = myColors.primary / 0.45f,
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .background(myColors.primaryGradient),
                    contentAlignment = Alignment.Center,
                ) {
                    MyIcon(
                        MyIcons.earth,
                        contentDescription = null,
                        modifier = Modifier.size(34.dp),
                        tint = myColors.onPrimaryGradient,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = myStringResource(Res.string.browser_no_tab_open),
                color = myColors.onBackground,
                fontSize = myTextSizes.xl,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(24.dp))
            Column(
                modifier = Modifier.widthIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ActionButton(
                    text = myStringResource(Res.string.browser_paste_and_go),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    onClick = onRequestOpenUrlFromClipboard,
                    backgroundColor = myColors.primaryGradient,
                    borderColor = SolidColor(Color.Transparent),
                    contentColor = myColors.onPrimaryGradient,
                    start = {
                        MyIcon(
                            MyIcons.paste,
                            null,
                            Modifier.size(mySpacings.iconSize),
                            tint = myColors.onPrimaryGradient,
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                )
                ActionButton(
                    text = myStringResource(Res.string.browser_bookmarks),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    onClick = onRequestOpenBookmarks,
                    backgroundColor = SolidColor(myColors.surface),
                    borderColor = SolidColor(myColors.onSurface / 0.12f),
                    contentColor = myColors.onSurface,
                    start = {
                        MyIcon(
                            MyIcons.hearth,
                            null,
                            Modifier.size(mySpacings.iconSize),
                            tint = myColors.primary,
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                )
            }
            if (bookmarks.isNotEmpty()) {
                Spacer(Modifier.height(28.dp))
                Text(
                    text = myStringResource(Res.string.browser_bookmarks),
                    color = myColors.onBackground / 0.58f,
                    fontSize = myTextSizes.sm,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    items(bookmarks.take(8), key = { it.url }) { bookmark ->
                        val label = bookmark.title.ifBlank {
                            extractDisplayHost(bookmark.url) ?: bookmark.url
                        }
                        val initial = remember(label) {
                            label.trim().firstOrNull()?.uppercase() ?: "•"
                        }
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(myColors.surface)
                                .border(
                                    1.dp,
                                    myColors.onSurface / 0.08f,
                                    RoundedCornerShape(18.dp),
                                )
                                .clickable(onClick = { onBookmarkClick(bookmark) })
                                .padding(horizontal = 8.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(myColors.primary / 0.14f),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = initial,
                                    color = myColors.primary,
                                    fontSize = myTextSizes.base,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = label,
                                color = myColors.onSurface,
                                fontSize = myTextSizes.xs,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddressBar(
    browserComponent: BrowserComponent,
    currentWebViewHolder: WebViewHolder?,
    tabs: EmooDMTabs,
    modifier: Modifier,
) {
    val webViewState = currentWebViewHolder?.tab?.tabState
    val navigator = currentWebViewHolder?.navigator
    val canGoBack = navigator?.canGoBack ?: false
    val canGoForward = navigator?.canGoForward ?: false
    val currentURL = webViewState?.lastLoadedUrl
    val currentTitle = webViewState?.pageTitle
    var isTabListVisible by remember { mutableStateOf(false) }

    var lastTabCount by remember { mutableStateOf(tabs.tabsSize) }
    var tabPulse by remember { mutableStateOf(false) }
    LaunchedEffect(tabs.tabsSize) {
        if (tabs.tabsSize != lastTabCount) {
            lastTabCount = tabs.tabsSize
            tabPulse = true
            kotlinx.coroutines.delay(160)
            tabPulse = false
        }
    }
    val tabBadgeScale by animateFloatAsState(
        targetValue = if (tabPulse) 1.14f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tab_badge_scale",
    )

    Column(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        AddressField(
            currentPageURL = currentURL,
            currentPageTitle = currentTitle,
            currentPageIcon = remember(webViewState?.pageIcon) {
                webViewState?.pageIcon?.asImageBitmap()
            },
            onNewPageRequested = {
                it?.let { text ->
                    val newLink = browserComponent.createNewUrlFor(text)
                    navigator
                        ?.loadUrl(newLink)
                        ?: browserComponent.newTab(newLink)
                }
            }
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(myColors.onSurface / 0.05f)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TransparentIconActionButton(
                    enabled = canGoBack,
                    icon = MyIcons.back,
                    contentDescription = Res.string.back.asStringSource(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    navigator?.navigateBack()
                }
                TransparentIconActionButton(
                    enabled = canGoForward,
                    icon = MyIcons.next,
                    contentDescription = Res.string.next.asStringSource(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    navigator?.navigateForward()
                }
                if (webViewState != null) {
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(20.dp)
                            .background(myColors.onSurface / 0.10f)
                    )
                    TransparentIconActionButton(
                        icon = if (webViewState.isLoading) MyIcons.close else MyIcons.refresh,
                        contentDescription = if (webViewState.isLoading) {
                            Res.string.close.asStringSource()
                        } else {
                            Res.string.refresh.asStringSource()
                        },
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        if (webViewState.isLoading) {
                            navigator?.stopLoading()
                        } else {
                            navigator?.reload()
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(myColors.onSurface / 0.05f)
                        .clickable(
                            role = Role.Button,
                            onClick = { browserComponent.setShowBookmarkList(true) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    MyIcon(
                        MyIcons.hearth,
                        contentDescription = myStringResource(Res.string.browser_bookmarks),
                        modifier = Modifier.size(18.dp),
                        tint = myColors.onSurface / 0.85f,
                    )
                }

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = tabBadgeScale
                            scaleY = tabBadgeScale
                        }
                        .sizeIn(minWidth = 38.dp, minHeight = 38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(myColors.primary / 0.12f)
                        .border(
                            1.5.dp,
                            myColors.primary / 0.45f,
                            RoundedCornerShape(12.dp),
                        )
                        .clickable(
                            role = Role.Button,
                            onClick = { isTabListVisible = !isTabListVisible },
                        )
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${tabs.tabsSize}",
                        color = myColors.primary,
                        fontSize = myTextSizes.sm,
                        maxLines = 1,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(myColors.onSurface / 0.05f)
                        .clickable(
                            role = Role.Button,
                            onClick = { browserComponent.openMainMenu() },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    MyIcon(
                        MyIcons.menu,
                        contentDescription = myStringResource(Res.string.menu),
                        modifier = Modifier.size(18.dp),
                        tint = myColors.onSurface,
                    )
                }
            }
        }
    }

    TabList(
        visible = isTabListVisible,
        onDismissRequest = {
            isTabListVisible = false
        },
        onCloseTabRequest = {
            browserComponent.closeTab(it.tabId)
        },
        onTabClick = {
            isTabListVisible = false
            browserComponent.switchTab(it.tabId)
        },
        onRequestNewTab = { requestedUrl ->
            isTabListVisible = false
            browserComponent.newTab(
                requestedUrl?.let {
                    browserComponent.createNewUrlFor(it)
                }
            )
        },
        tabs = tabs,
        currentTabId = currentWebViewHolder?.tab?.tabId,
    )
}

@Composable
private fun TabList(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    tabs: EmooDMTabs,
    onRequestNewTab: (String?) -> Unit,
    onTabClick: (EmooDMBrowserTab) -> Unit,
    onCloseTabRequest: (EmooDMBrowserTab) -> Unit,
    currentTabId: String?,
) {
    val responsiveState = rememberResponsiveDialogState(visible)
    LaunchedEffect(visible) {
        if (visible) {
            responsiveState.show()
        } else {
            responsiveState.hide()
        }
    }
    ResponsiveDialog(
        state = responsiveState,
        onDismiss = onDismissRequest
    ) {
        SheetUI(
            header = {
                SheetHeader(
                    headerTitle = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SheetTitle(
                                myStringResource(Res.string.browser_tabs),
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(myColors.primary / 0.14f)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "${tabs.tabsSize}",
                                    color = myColors.primary,
                                    fontSize = myTextSizes.xs,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    },
                    headerActions = {
                        TransparentIconActionButton(
                            MyIcons.paste,
                            Res.string.paste.asStringSource(),
                        ) {
                            onRequestNewTab(ClipboardUtil.read())
                        }
                        TransparentIconActionButton(
                            MyIcons.add,
                            Res.string.add.asStringSource(),
                        ) {
                            onRequestNewTab(null)
                        }
                        TransparentIconActionButton(
                            MyIcons.close,
                            Res.string.close.asStringSource(),
                        ) {
                            onDismissRequest()
                        }
                    }
                )
            }
        ) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(tabs.tabs, key = { it.tabId }) { tabItem ->
                    val isSelected = tabItem.tabId == currentTabId
                    val cardBg by animateColorAsState(
                        targetValue = if (isSelected) {
                            myColors.primary / 0.11f
                        } else {
                            myColors.onSurface / 0.04f
                        },
                        animationSpec = tween(200),
                        label = "tab_card_bg",
                    )
                    val cardBorder by animateColorAsState(
                        targetValue = if (isSelected) {
                            myColors.primary / 0.45f
                        } else {
                            myColors.onSurface / 0.08f
                        },
                        animationSpec = tween(200),
                        label = "tab_card_border",
                    )
                    val pageTitle = tabItem.tabState.pageTitle
                        ?.takeIf { it.isNotBlank() }
                        ?: extractDisplayHost(tabItem.tabState.lastLoadedUrl)
                        ?: tabItem.tabState.lastLoadedUrl
                        ?: "New Tab"
                    val pageHost = extractDisplayHost(tabItem.tabState.lastLoadedUrl)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(cardBg)
                            .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                            .clickable { onTabClick(tabItem) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(myColors.primary)
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        val websiteIconBitmap = remember(tabItem.tabState.pageIcon) {
                            tabItem.tabState.pageIcon?.asImageBitmap()
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(myColors.surface),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (websiteIconBitmap != null) {
                                Image(
                                    bitmap = websiteIconBitmap,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                MyIcon(
                                    MyIcons.earth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = if (isSelected) myColors.primary else myColors.onSurface / 0.65f,
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pageTitle,
                                color = myColors.onSurface,
                                fontSize = myTextSizes.base,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!pageHost.isNullOrBlank() && pageHost != pageTitle) {
                                Text(
                                    text = pageHost,
                                    color = myColors.onSurface / 0.55f,
                                    fontSize = myTextSizes.xs,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        WithContentAlpha(0.65f) {
                            TransparentIconActionButton(
                                MyIcons.close,
                                Res.string.browser_close_tab.asStringSource(),
                                shape = CircleShape,
                            ) {
                                onCloseTabRequest(tabItem)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddressField(
    currentPageIcon: ImageBitmap?,
    currentPageURL: String?,
    currentPageTitle: String?,
    onNewPageRequested: (String?) -> Unit,
) {
    val host = remember(currentPageURL) { extractDisplayHost(currentPageURL) }
    val title = currentPageTitle?.takeIf { it.isNotBlank() }
        ?: host
        ?: currentPageURL?.takeIf { it.isNotBlank() }
        ?: "Search or enter URL"
    val url = currentPageURL ?: ""
    val isSecure = remember(url) {
        url.startsWith("https://")
    }
    var isEditing by remember {
        mutableStateOf(false)
    }
    BackHandler(enabled = isEditing) {
        isEditing = false
    }
    val textFieldInteractionSource = remember { MutableInteractionSource() }
    val isFocused by textFieldInteractionSource.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        if (isFocused) {
            isEditing = true
        }
    }

    AnimatedContent(
        targetState = isEditing,
        transitionSpec = {
            (fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.98f)) togetherWith
                    fadeOut(tween(140))
        },
        label = "address_field_mode",
    ) { editing ->
        if (editing) {
            val fr = remember { FocusRequester() }
            LaunchedEffect(Unit) {
                fr.requestFocus()
            }
            var editingText by remember {
                mutableStateOf(url)
            }
            MyTextField(
                text = editingText,
                onTextChange = {
                    editingText = it
                },
                interactionSource = textFieldInteractionSource,
                placeholder = "https://...",
                shape = RoundedCornerShape(16.dp),
                background = myColors.onSurface / 0.06f,
                borderColor = myColors.primary / 0.45f,
                focusedBorderColor = myColors.primary,
                textPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .focusRequester(fr),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                ),
                keyboardActions = KeyboardActions(
                    onGo = {
                        isEditing = false
                        onNewPageRequested(editingText)
                    },
                ),
                end = {
                    MyIcon(
                        MyIcons.paste,
                        contentDescription = myStringResource(Res.string.paste),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                ClipboardUtil.read()?.let {
                                    editingText = it
                                }
                            }
                            .fillMaxHeight()
                            .padding(horizontal = 10.dp),
                        tint = myColors.primary,
                    )
                    MyIcon(
                        MyIcons.clear,
                        contentDescription = myStringResource(Res.string.close),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (editingText.isNotEmpty()) {
                                    editingText = ""
                                } else {
                                    isEditing = false
                                }
                            }
                            .fillMaxHeight()
                            .padding(horizontal = 10.dp),
                        tint = myColors.onSurface / 0.7f,
                    )
                },
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(myColors.onSurface / 0.06f)
                    .border(
                        1.dp,
                        myColors.onSurface / 0.08f,
                        RoundedCornerShape(16.dp),
                    )
                    .clickable {
                        isEditing = true
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSecure) myColors.success / 0.14f
                            else myColors.onSurface / 0.08f
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        currentPageIcon != null -> Image(
                            bitmap = currentPageIcon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )

                        isSecure -> MyIcon(
                            MyIcons.lock,
                            contentDescription = "HTTPS",
                            modifier = Modifier.size(15.dp),
                            tint = myColors.success,
                        )

                        else -> MyIcon(
                            MyIcons.earth,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = myColors.onSurface / 0.65f,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .wrapContentHeight(),
                ) {
                    Text(
                        text = title,
                        color = myColors.onSurface,
                        fontSize = myTextSizes.sm,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!host.isNullOrBlank() && host != title) {
                        Text(
                            text = host,
                            color = myColors.onSurface / 0.50f,
                            fontSize = myTextSizes.xs,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (isSecure && currentPageIcon != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(myColors.success / 0.12f)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    ) {
                        MyIcon(
                            MyIcons.lock,
                            contentDescription = "HTTPS",
                            modifier = Modifier.size(13.dp),
                            tint = myColors.success,
                        )
                    }
                }
            }
        }
    }
}