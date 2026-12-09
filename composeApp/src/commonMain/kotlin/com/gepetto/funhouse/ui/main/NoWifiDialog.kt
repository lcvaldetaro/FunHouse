package com.gepetto.funhouse.ui.main

import androidx.compose.foundation.border
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import club.gepetto.composeutils.GcTheme
import club.gepetto.composeutils.sysBackgroundColor
import club.gepetto.composeutils.sysForegroundColor
import com.funhouse.shared.common.generated.resources.Res
import com.funhouse.shared.common.generated.resources.mp_no_wifi_message
import com.funhouse.shared.common.generated.resources.mp_no_wifi_ok
import com.funhouse.shared.common.generated.resources.mp_no_wifi_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun NoWifiDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = sysForegroundColor()
    AlertDialog(
        modifier = modifier.border(width = 2.dp, color = textColor, shape = MaterialTheme.shapes.medium),
        containerColor = sysBackgroundColor(),
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(Res.string.mp_no_wifi_title),
                color = textColor
            )
        },
        text = {
            Text(
                text = stringResource(Res.string.mp_no_wifi_message),
                color = textColor
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.mp_no_wifi_ok),
                    color = textColor
                )
            }
        }
    )
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun NoWifiDialogPreview() {
    GcTheme {
        NoWifiDialog(onDismiss = {})
    }
}
