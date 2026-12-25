package com.wavey.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wavey.ui.navigation.AppRouterViewModel
import com.wavey.ui.theme.WaveyPalette
import com.wavey.ui.theme.WaveyTypography
import com.wavey.ui.theme.fromHex

@Composable
internal fun QuickTile(
    label: String,
    c: HomeColors,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(c.tileFill)
            .border(1.dp, c.tileBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Text(
            text = label,
            style = WaveyTypography.body(14.5f, FontWeight.SemiBold),
            color = c.title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// MARK: Bottom Input
@Composable
internal fun HomeBottomInputBar(
    router: AppRouterViewModel,
    onSubmitImpulse: (String) -> Unit,
    c: HomeColors,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    fun submit() {
        val value = router.homeInput
        router.homeInput = ""
        onSubmitImpulse(value)
    }

    Row(
        modifier = modifier
            .clip(shape)
            .background(c.tileFill)
            .border(1.dp, if (router.isTalking) WaveyPalette.voiceOrange else c.tileBorder, shape)
            .padding(start = 12.dp, end = 7.dp, top = 7.dp, bottom = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 6.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (router.homeInput.isEmpty()) {
                Text("An Wavey schreiben …", style = WaveyTypography.body(15f), color = c.muted)
            }
            BasicTextField(
                value = router.homeInput,
                onValueChange = { router.homeInput = it },
                singleLine = true,
                textStyle = WaveyTypography.body(15f).copy(color = c.title),
                cursorBrush = SolidColor(WaveyPalette.petrol),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submit() }),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable { router.voiceModalOpen = true },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Mic,
                contentDescription = "Mit Wavey sprechen",
                tint = if (router.isTalking) WaveyPalette.voiceOrange else WaveyPalette.ochre,
                modifier = Modifier.size(20.dp),
            )
        }

        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Color.fromHex("#8CC8D2"))
                .clickable { submit() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.ArrowUpward, contentDescription = "Senden", tint = Color.fromHex("#14292D"), modifier = Modifier.size(20.dp))
        }
    }
}
