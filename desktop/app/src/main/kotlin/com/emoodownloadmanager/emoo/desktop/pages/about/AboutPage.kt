package com.emoodownloadmanager.emoo.desktop.pages.about

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.desktop.utils.AppInfo
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.ui.widget.ActionButton
import com.emoodownloadmanager.emoo.shared.ui.widget.IconActionButton
import com.emoodownloadmanager.emoo.shared.ui.widget.LinkText
import com.emoodownloadmanager.emoo.shared.ui.widget.Text
import com.emoodownloadmanager.emoo.shared.ui.widget.Tooltip
import com.emoodownloadmanager.emoo.shared.util.SharedConstants
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.ui.LocalContentColor
import com.emoodownloadmanager.emoo.shared.util.ui.WithContentAlpha
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.HttpUrlUtils
import com.emoodownloadmanager.emoo.util.URLOpener
import com.emoodownloadmanager.emoo.util.compose.IconSource
import com.emoodownloadmanager.emoo.util.compose.StringSource
import com.emoodownloadmanager.emoo.util.compose.asStringSource
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource

@Composable
fun AboutPage(
    onRequestShowOpenSourceLibraries: () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        myColors.background,
                        myColors.surface / 0.55f,
                        myColors.background,
                    )
                )
            )
    ) {
        AmbientGlowEffects()
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it / 14 },
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                HeroPanel(
                    modifier = Modifier
                        .width(248.dp)
                        .fillMaxHeight()
                        .padding(18.dp),
                )
                Box(
                    Modifier
                        .fillMaxHeight()
                        .padding(vertical = 22.dp)
                        .width(1.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    myColors.primary / 0f,
                                    myColors.onBackground / 0.14f,
                                    myColors.secondary / 0f,
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Spacer(Modifier.height(2.dp))
                        LuxuryAboutCard(
                            modifier = Modifier.fillMaxWidth(),
                            icon = MyIcons.openSource,
                            title = Res.string.powered_by_open_source_software.asStringSource(),
                            description = Res.string.view_the_open_source_licenses.asStringSource(),
                            onClick = onRequestShowOpenSourceLibraries,
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    val footerShape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(footerShape)
                            .border(1.dp, myColors.onBackground / 0.10f, footerShape)
                            .background(myColors.surface / 0.65f)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SocialSmallButton(
                                icon = MyIcons.earth,
                                title = Res.string.visit_the_project_website.asStringSource(),
                                onClick = { URLOpener.openUrl(SharedConstants.projectWebsite) },
                            )
                            SocialSmallButton(
                                icon = MyIcons.speaker,
                                title = Res.string.channel.asStringSource(),
                                onClick = { URLOpener.openUrl(SharedConstants.telegramChannelUrl) },
                            )
                            SocialSmallButton(
                                icon = MyIcons.group,
                                title = Res.string.group.asStringSource(),
                                onClick = { URLOpener.openUrl(SharedConstants.telegramGroupUrl) },
                            )
                        }
                        DonateButton()
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPanel(modifier: Modifier = Modifier) {
    val cardShape = RoundedCornerShape(22.dp)
    val iconShape = RoundedCornerShape(20.dp)
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    Column(
        modifier = modifier
            .clip(cardShape)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        myColors.primary / 0.45f,
                        myColors.onBackground / 0.08f,
                        myColors.secondary / 0.45f,
                    )
                ),
                shape = cardShape,
            )
            .background(myColors.surface / 0.72f)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(92.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                        .blur(20.dp, BlurredEdgeTreatment.Unbounded)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    myColors.primary / 0.40f,
                                    myColors.secondary / 0.10f,
                                )
                            )
                        )
                )
                Image(
                    painter = MyIcons.appIcon.rememberPainter(),
                    contentDescription = null,
                    modifier = Modifier
                        .shadow(16.dp, iconShape, spotColor = myColors.primary)
                        .clip(iconShape)
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(myColors.primary, myColors.secondary)),
                            iconShape,
                        )
                        .background(myColors.surface)
                        .padding(16.dp)
                        .size(48.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = AppInfo.displayName,
                fontSize = myTextSizes.lg,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            val badgeShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .clip(badgeShape)
                    .border(1.dp, myColors.primary / 0.4f, badgeShape)
                    .background(myColors.primary / 0.12f)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = myStringResource(
                        Res.string.version_n,
                        Res.string.version_n_createArgs(value = AppInfo.version.toString()),
                    ),
                    color = myColors.primary,
                    fontSize = myTextSizes.sm,
                    fontWeight = FontWeight.Medium,
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            WithContentAlpha(0.75f) {
                Text(
                    text = myStringResource(Res.string.developed_with_love_for_you),
                    fontSize = myTextSizes.sm,
                )
            }
            Spacer(Modifier.height(10.dp))
            val websiteUrl = SharedConstants.projectWebsite
            val websiteDisplayName = remember(websiteUrl) {
                HttpUrlUtils.getHost(websiteUrl) ?: websiteUrl
            }
            LinkText(
                text = websiteDisplayName,
                link = websiteUrl,
                showExternalIndicator = false,
            )
        }
    }
}

@Composable
private fun LuxuryAboutCard(
    modifier: Modifier = Modifier,
    icon: IconSource,
    title: StringSource,
    description: StringSource,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val borderColor by animateColorAsState(
        targetValue = if (isHovered) myColors.primary / 0.65f else myColors.onBackground / 0.10f,
        animationSpec = tween(220),
    )
    val bgColor by animateColorAsState(
        targetValue = if (isHovered) myColors.surface else myColors.surface / 0.65f,
        animationSpec = tween(220),
    )
    val scale by animateFloatAsState(
        targetValue = if (isHovered) 1.012f else 1f,
        animationSpec = tween(200, easing = FastOutSlowInEasing),
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .hoverable(interactionSource)
            .clip(shape)
            .border(1.dp, borderColor, shape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val iconBoxShape = RoundedCornerShape(12.dp)
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(iconBoxShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            myColors.primary / 0.22f,
                            myColors.secondary / 0.18f,
                        )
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.rememberString(),
                fontSize = myTextSizes.base,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(3.dp))
            WithContentAlpha(0.72f) {
                Text(
                    text = description.rememberString(),
                    fontSize = myTextSizes.sm,
                )
            }
        }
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
            icon = icon,
            contentDescription = title,
            onClick = onClick,
        )
    }
}

@Composable
private fun BoxScope.AmbientGlowEffects() {
    val transition = rememberInfiniteTransition()
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
    )

    Box(
        Modifier
            .align(Alignment.TopStart)
            .offset(x = (-60 + drift).dp, y = (-120).dp)
            .size(280.dp)
            .blur(64.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
            .clip(CircleShape)
            .background(myColors.primary / 0.18f)
    )
    Box(
        Modifier
            .align(Alignment.BottomEnd)
            .offset(x = (70 - drift).dp, y = 90.dp)
            .size(260.dp)
            .blur(64.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
            .clip(CircleShape)
            .background(myColors.secondary / 0.18f)
    )
}

@Composable
private fun DonateButton() {
    ActionButton(
        modifier = Modifier.wrapContentWidth(),
        backgroundColor = SolidColor(LocalContentColor.current / 0.06f),
        start = {
            MyIcon(
                icon = MyIcons.hearth,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = myColors.error,
            )
            Spacer(Modifier.width(6.dp))
        },
        text = myStringResource(Res.string.donate),
        onClick = {
            URLOpener.openUrl(SharedConstants.donateLink)
        },
    )
}