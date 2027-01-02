package com.emoodownloadmanager.emoo.shared.ui.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.emoodownloadmanager.emoo.resources.Res
import com.emoodownloadmanager.emoo.shared.util.div
import com.emoodownloadmanager.emoo.shared.util.ui.icon.MyIcons
import com.emoodownloadmanager.emoo.shared.util.ui.myColors
import com.emoodownloadmanager.emoo.shared.util.ui.theme.myTextSizes
import com.emoodownloadmanager.emoo.shared.util.ui.widget.MyIcon
import com.emoodownloadmanager.emoo.util.compose.resources.myStringResource

@Composable
fun AddUrlButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier
            .clip(shape)
            .background(myColors.primaryGradient)
            .border(1.dp, myColors.onPrimaryGradient / 0.16f, shape)
            .clickable(onClick = onClick)
            .height(34.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MyIcon(
            MyIcons.link,
            null,
            Modifier.size(16.dp),
            tint = myColors.onPrimaryGradient,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            myStringResource(Res.string.new_download),
            maxLines = 1,
            fontSize = myTextSizes.sm,
            fontWeight = FontWeight.SemiBold,
            color = myColors.onPrimaryGradient,
        )
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(myColors.onPrimaryGradient / 0.22f)
                .padding(4.dp)
        ) {
            MyIcon(
                MyIcons.download,
                null,
                Modifier.size(12.dp),
                tint = myColors.onPrimaryGradient,
            )
        }
    }
}