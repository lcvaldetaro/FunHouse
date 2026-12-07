package com.gepetto.funhouse.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import club.gepetto.composeutils.GcTheme
import club.gepetto.composeutils.image.GcIcon
import club.gepetto.composeutils.isCompact
import club.gepetto.composeutils.isSystemInLandscape
import club.gepetto.composeutils.sysBackgroundColor
import club.gepetto.composeutils.sysForegroundColor
import com.funhouse.shared.common.generated.resources.*
import com.gepetto.funhouse.Constants
import com.gepetto.funhouse.intentprocessors.FunHouseAction
import com.gepetto.funhouse.models.MenuOption
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FunHouseTopBar(
    label: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    hasBackArrow: Boolean = false,
    hasExitButton: Boolean = false,
    hasMenuIcon: Boolean = false,
    foregroundColor: Color = sysForegroundColor(),
    backgroundColor: Color = Color.Transparent,
    menuOptions: List<MenuOption> = emptyList(),
    onClickAction: (FunHouseAction) -> Unit = {},
) {
    val landscape = isSystemInLandscape()
    val startPadding = if (landscape) 18.dp else 30.dp
    val displayLabel = if (subtitle != null && landscape) label.replace("\n", " ") else label

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val compactWidth = isCompact()
        Row(
            modifier = Modifier
                .padding(start = startPadding)
                .background(color = backgroundColor)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasBackArrow) {
                Icon(
                    painter = painterResource(Res.drawable.backarrow),
                    contentDescription = stringResource(Res.string.back),
                    modifier = Modifier
                        .width(Constants.ICON_SIZE)
                        .height(Constants.ICON_SIZE)
                        .clickable { onClickAction(FunHouseAction.BackClicked) },
                    tint = foregroundColor
                )
            } else {
                Spacer(Modifier.size(Constants.ICON_SIZE))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = displayLabel,
                    textAlign = TextAlign.Center,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = foregroundColor,
                    maxLines = if (subtitle != null && landscape) 1 else Int.MAX_VALUE,
                    overflow = if (subtitle != null && landscape) TextOverflow.Ellipsis else TextOverflow.Clip
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = if (compactWidth) 12.sp else 14.sp,
                        maxLines = if (landscape) 1 else 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        color = foregroundColor
                    )
                }
            }

            if (hasExitButton) {
                GcIcon(
                    imageResourceRes = Res.drawable.poweroff,
                    contentDescription = stringResource(Res.string.exit),
                    size = 48.dp,
                    onClick = { onClickAction(FunHouseAction.BackClicked) }
                )
            } else {
                Spacer(Modifier.size(48.dp))
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun FunHouseTopBarWithoutSubtitlePreview() {
    GcTheme {
        Surface(color = sysBackgroundColor()) {
            FunHouseTopBar(
                label = "Fun House Multi Player",
                hasBackArrow = true
            )
        }
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun FunHouseTopBarWithSubtitlePreview() {
    GcTheme {
        Surface(color = sysBackgroundColor()) {
            FunHouseTopBar(
                label = "Space Station Aegis\nMulti Player",
                subtitle = "Hosting · 192.168.1.23:8082 · 2 players",
                hasBackArrow = true
            )
        }
    }
}
