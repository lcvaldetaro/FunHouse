package com.gepetto.funhouse.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import club.gepetto.composeutils.GcTheme
import club.gepetto.composeutils.QrCodeView
import club.gepetto.composeutils.isSystemInLandscape
import club.gepetto.composeutils.sysBackgroundColor
import club.gepetto.composeutils.sysForegroundColor
import com.funhouse.shared.common.generated.resources.Res
import com.funhouse.shared.common.generated.resources.mp_qr_dialog_close
import com.funhouse.shared.common.generated.resources.mp_qr_dialog_message
import com.funhouse.shared.common.generated.resources.mp_qr_dialog_title
import com.funhouse.shared.common.generated.resources.mp_qr_fab_desc
import com.funhouse.shared.common.generated.resources.mp_qr_invite_bar_text
import org.jetbrains.compose.resources.stringResource
import kotlin.math.min
import kotlin.math.round

private val MINI_QR_21 = arrayOf(
    "111111101011001111111",
    "100000100100101000001",
    "101110101110001011101",
    "101110100011001011101",
    "101110101001101011101",
    "100000100110001000001",
    "111111101010101111111",
    "000000001101000000000",
    "101101110010110110101",
    "010010001101001001010",
    "110111101011011101100",
    "001000010100100010011",
    "101110111011010110101",
    "000000001001101001010",
    "111111101110010110110",
    "100000100011001011001",
    "101110101100110100110",
    "101110100101101110011",
    "101110101010010011101",
    "100000101101101100010",
    "111111100110010110101",
)

private val FAB_SHAPE = RoundedCornerShape(12.dp)

@Composable
fun HostQrCodeFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fabDesc = stringResource(Res.string.mp_qr_fab_desc)
    FloatingActionButton(
        onClick = onClick,
        shape = FAB_SHAPE,
        containerColor = Color.White,
        contentColor = Color.Black,
        modifier = modifier
            .size(56.dp)
            .border(1.dp, Color.Black.copy(alpha = 0.25f), FAB_SHAPE)
            .semantics { contentDescription = fabDesc },
    ) {
        Canvas(modifier = Modifier.size(42.dp)) {
            val gridCount = MINI_QR_21.size
            val side = min(size.width, size.height)
            if (side <= 0f) return@Canvas

            val cell = side / gridCount
            val originX = (size.width - side) / 2f
            val originY = (size.height - side) / 2f

            fun edgeX(col: Int): Float = round(originX + col * cell)
            fun edgeY(row: Int): Float = round(originY + row * cell)

            drawRect(
                color = Color.White,
                topLeft = Offset(edgeX(0), edgeY(0)),
                size = Size(edgeX(gridCount) - edgeX(0), edgeY(gridCount) - edgeY(0)),
            )

            for (row in 0 until gridCount) {
                val y0 = edgeY(row)
                val y1 = edgeY(row + 1)
                val h = y1 - y0
                if (h <= 0f) continue
                val rowPattern = MINI_QR_21[row]
                for (col in 0 until gridCount) {
                    if (rowPattern[col] == '1') {
                        val x0 = edgeX(col)
                        val x1 = edgeX(col + 1)
                        val w = x1 - x0
                        if (w > 0f) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(x0, y0),
                                size = Size(w, h),
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Invite bar shown while hosting a multiplayer game with a shareable LAN address:
 * - In portrait, placed between `TerminalWindow` and `CommandLine` in place of the ad banner.
 * - In landscape, placed below `DirectionButtons` in the right-hand panel.
 *
 * Displays localized invite prompt text on the left and [HostQrCodeFab] on the right.
 */
@Composable
fun HostQrCodeInviteBar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = sysForegroundColor()
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = sysBackgroundColor(),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(Res.string.mp_qr_invite_bar_text),
                color = textColor,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
            HostQrCodeFab(onClick = onClick)
        }
    }
}

@Composable
fun HostQrCodeDialog(
    joinUrl: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = sysForegroundColor()
    val landscape = isSystemInLandscape()

    AlertDialog(
        modifier = modifier.border(
            width = 2.dp,
            color = textColor,
            shape = MaterialTheme.shapes.medium,
        ),
        containerColor = sysBackgroundColor(),
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.mp_qr_dialog_title),
                color = textColor,
            )
        },
        text = {
            if (landscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    QrCodeView(
                        data = joinUrl,
                        modifier = Modifier.size(168.dp),
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.mp_qr_dialog_message),
                            color = textColor,
                        )
                        Text(
                            text = joinUrl,
                            color = textColor,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.mp_qr_dialog_message),
                        color = textColor,
                        textAlign = TextAlign.Center,
                    )
                    QrCodeView(
                        data = joinUrl,
                        modifier = Modifier.size(220.dp),
                    )
                    Text(
                        text = joinUrl,
                        color = textColor,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.mp_qr_dialog_close),
                    color = textColor,
                )
            }
        },
    )
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun HostQrCodeFabPreview() {
    GcTheme {
        Surface(color = sysBackgroundColor()) {
            HostQrCodeFab(
                onClick = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun HostQrCodeInviteBarPreview() {
    GcTheme {
        Surface(color = sysBackgroundColor()) {
            HostQrCodeInviteBar(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
            )
        }
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun HostQrCodeDialogPreview() {
    GcTheme {
        HostQrCodeDialog(
            joinUrl = "http://gepetto.club/games/funhouse.html#ip=192.168.1.50&port=8082",
            onDismiss = {},
        )
    }
}
