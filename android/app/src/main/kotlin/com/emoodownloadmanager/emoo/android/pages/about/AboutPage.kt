package com.emoodownloadmanager.emoo.android.pages.about

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.android.ui.page.PageFooter
import com.emoodownloadmanager.emoo.android.ui.page.PageHeader
import com.emoodownloadmanager.emoo.android.ui.page.PageTitle
import com.emoodownloadmanager.emoo.android.ui.page.PageUi
import com.emoodownloadmanager.emoo.android.ui.page.createAlphaForHeader
import com.emoodownloadmanager.emoo.android.util.compose.useBack
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.ui.widget.ActionButton
import com.emoodownloadmanager.emoo.shared.ui.widget.IconActionButton
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.ui.widget.Tooltip
import com.emoodownloadmanager.emoo.shared.ui.widget.TransparentIconActionButton
import com.emoodownloadmanager.emoo.shared.util.AppVersion
import com.emoodownloadmanager.emoo.shared.util.SharedConstants
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.mySpacings
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.HttpUrlUtils
import com.emoodownloadmanager.emoo.util.URLOpener
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.StringSource
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.compose.dpToPx
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource

@Composable
fun AboutPage(
    onRequestShowOpenSourceLibraries: () -> Unit,
) {
    val state = rememberScrollState()
    var paddings by remember { mutableStateOf(PaddingValues.Zero) }
    val headerAlpha = createAlphaForHeader(
        state.value.toFloat(),
        paddings.calculateTopPadding().dpToPx(LocalDensity.current),
    )
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    PageUi(
        header = {
            val onBack = useBack()
            PageHeader(
                leadingIcon = {
                    TransparentIconActionButton(
                        icon = MyIcons.back,
                        contentDescription = Res.string.back.asStringSource(),
                    ) {
                        onBack?.onBackPressed()
                    }
                },
                headerTitle = {
                    PageTitle(myStringResource(Res.string.about))
                },
                modifier = Modifier
                    .background(myColors.background.copy(alpha = headerAlpha * 0.82f))
                    .statusBarsPadding(),
            )
        },
        footer = {
            PageFooter {
                val cardShape = RoundedCornerShape(22.dp)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = mySpacings.largeSpace)
                        .padding(bottom = mySpacings.largeSpace)
                        .clip(cardShape)
                        .border(
                            1.dp,
                            Brush.linearGradient(
                                listOf(
                                    myColors.primary / 0.30f,
                                    myColors.onBackground / 0.08f,
                                    myColors.secondary / 0.30f,
                                )
                            ),
                            cardShape,
                        )
                        .background(myColors.surface / 0.90f),
                ) {
                    Spacer(Modifier.height(16.dp))
                    DevelopedWithLove(
                        Modifier
                            .fillMaxWidth()
                            .wrapContentWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    SocialAndLinks(
                        Modifier
                            .fillMaxWidth()
                            .wrapContentWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    Spacer(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .background(myColors.onBackground / 0.08f)
                            .height(1.dp),
                    )
                    MainWebsite(Modifier)
                }
            }
        },
    ) {
        paddings = it.paddingValues
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it / 16 },
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(state)
                    .padding(it.paddingValues)
                    .padding(horizontal = mySpacings.largeSpace),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Spacer(Modifier.height(8.dp))
                HeroCard(Modifier.fillMaxWidth())
                AboutPageListItemButton(
                    modifier = Modifier.fillMaxWidth(),
                    icon = MyIcons.openSource,
                    title = Res.string.powered_by_open_source_software.asStringSource(),
                    description = Res.string.view_the_open_source_licenses.asStringSource(),
                    onClick = onRequestShowOpenSourceLibraries,
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HeroCard(modifier: Modifier = Modifier) {
    val cardShape = RoundedCornerShape(26.dp)
    val iconShape = RoundedCornerShape(22.dp)
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(cardShape)
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        myColors.primary / 0.45f,
                        myColors.onBackground / 0.08f,
                        myColors.secondary / 0.45f,
                    )
                ),
                cardShape,
            )
            .background(
                Brush.verticalGradient(
                    listOf(
                        myColors.primary / 0.10f,
                        myColors.surface,
                    )
                )
            )
            .padding(horizontal = 24.dp, vertical = 32.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(104.dp)
                    .graphicsLayer {
                        scaleX = pulse
                        scaleY = pulse
                    }
                    .blur(22.dp, BlurredEdgeTreatment.Unbounded)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                myColors.primary / 0.42f,
                                myColors.secondary / 0.12f,
                            )
                        )
                    )
            )
            Image(
                MyIcons.appIcon.rememberPainter(),
                null,
                Modifier
                    .shadow(16.dp, iconShape, spotColor = myColors.primary)
                    .clip(iconShape)
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(myColors.primary, myColors.secondary)),
                        iconShape,
                    )
                    .background(myColors.surface)
                    .padding(16.dp)
                    .size(56.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            SharedConstants.appDisplayName,
            fontSize = myTextSizes.lg,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(8.dp))
        val pillShape = RoundedCornerShape(50)
        Box(
            modifier = Modifier
                .clip(pillShape)
                .border(1.dp, myColors.primary / 0.40f, pillShape)
                .background(myColors.primary / 0.12f)
                .padding(horizontal = 14.dp, vertical = 5.dp),
        ) {
            Text(
                myStringResource(
                    Res.string.version_n,
                    Res.string.version_n_createArgs(value = AppVersion.get().toString()),
                ),
                color = myColors.primary,
                fontSize = myTextSizes.sm,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun MainWebsite(modifier: Modifier) {
    val uriHandler = LocalUriHandler.current
    val websiteUrl = SharedConstants.projectWebsite
    val websiteDisplayName = remember(websiteUrl) {
        HttpUrlUtils.getHost(websiteUrl) ?: websiteUrl
    }
    Box(
        modifier
            .fillMaxWidth()
            .clickable { uriHandler.openUri(websiteUrl) }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = websiteDisplayName,
            color = myColors.primary,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun DevelopedWithLove(modifier: Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        WithContentAlpha(0.78f) {
            Text(
                myStringResource(Res.string.developed_with_love_for_you),
                Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
        DonateButton(Modifier)
    }
}

@Composable
private fun SocialAndLinks(modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.padding(horizontal = 8.dp),
    ) {
        SocialSmallButton(
            MyIcons.earth,
            Res.string.visit_the_project_website.asStringSource(),
            onClick = { URLOpener.openUrl(SharedConstants.projectWebsite) },
        )
        SocialSmallButton(
            MyIcons.speaker,
            Res.string.channel.asStringSource(),
            onClick = { URLOpener.openUrl(SharedConstants.telegramChannelUrl) },
        )
        SocialSmallButton(
            MyIcons.group,
            Res.string.group.asStringSource(),
            onClick = { URLOpener.openUrl(SharedConstants.telegramGroupUrl) },
        )
    }
}

@Composable
private fun SocialSmallButton(
    icon: IconSource,
    title: StringSource,
    onClick: () -> Unit,
) {
    Tooltip(title) {
        IconActionButton(
            icon,
            contentDescription = title,
            onClick = onClick,
        )
    }
}

@Composable
private fun AboutPageListItemButton(
    modifier: Modifier,
    icon: IconSource,
    title: StringSource,
    description: StringSource,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .clip(shape)
            .border(1.dp, myColors.onBackground / 0.12f, shape)
            .background(myColors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val iconBgShape = RoundedCornerShape(12.dp)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(iconBgShape)
                .background(
                    Brush.linearGradient(
                        listOf(myColors.primary / 0.22f, myColors.secondary / 0.18f)
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            MyIcon(
                icon = icon,
                contentDescription = null,
                tint = myColors.primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                title.rememberString(),
                fontSize = myTextSizes.base,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(3.dp))
            WithContentAlpha(0.72f) {
                Text(
                    description.rememberString(),
                    fontSize = myTextSizes.sm,
                )
            }
        }
    }
}

@Composable
private fun DonateButton(modifier: Modifier) {
    ActionButton(
        modifier = modifier,
        start = {
            MyIcon(
                MyIcons.hearth,
                null,
                modifier = Modifier.size(20.dp),
                tint = myColors.error,
            )
            Spacer(Modifier.width(8.dp))
        },
        text = myStringResource(Res.string.donate),
        onClick = { URLOpener.openUrl(SharedConstants.donateLink) },
    )
}