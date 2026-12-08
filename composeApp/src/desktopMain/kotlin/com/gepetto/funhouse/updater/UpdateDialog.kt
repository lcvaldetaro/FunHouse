package com.gepetto.funhouse.updater

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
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
import com.funhouse.shared.common.generated.resources.update_available_message
import com.funhouse.shared.common.generated.resources.update_available_title
import com.funhouse.shared.common.generated.resources.update_btn_later
import com.funhouse.shared.common.generated.resources.update_btn_update
import com.funhouse.shared.common.generated.resources.update_downloading_message
import org.jetbrains.compose.resources.stringResource

/**
 * Prompts the desktop user when a newer FunHouse installer is available and displays
 * download progress while the installer is fetched.
 */
@Composable
fun UpdateDialog(
    newVersionName: String,
    isDownloading: Boolean = false,
    downloadProgress: Float? = null,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = sysForegroundColor()
    AlertDialog(
        modifier = modifier.border(width = 2.dp, color = textColor, shape = MaterialTheme.shapes.medium),
        containerColor = sysBackgroundColor(),
        onDismissRequest = { if (!isDownloading) onDismiss() },
        title = {
            Text(stringResource(Res.string.update_available_title), color = textColor)
        },
        text = {
            Column {
                if (isDownloading) {
                    Text(stringResource(Res.string.update_downloading_message, newVersionName), color = textColor)
                    Spacer(modifier = Modifier.height(12.dp))
                    if (downloadProgress != null) {
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Text(stringResource(Res.string.update_available_message, newVersionName), color = textColor)
                }
            }
        },
        confirmButton = {
            if (!isDownloading) {
                TextButton(onClick = onConfirm) {
                    Text(stringResource(Res.string.update_btn_update), color = textColor)
                }
            }
        },
        dismissButton = {
            if (!isDownloading) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(Res.string.update_btn_later), color = textColor)
                }
            }
        }
    )
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun UpdateDialogPromptPreview() {
    GcTheme {
        UpdateDialog(
            newVersionName = "2.1.68",
            isDownloading = false,
            onDismiss = {},
            onConfirm = {}
        )
    }
}

@PreviewLightDark
@Preview(name = "Landscape", widthDp = 800, heightDp = 480)
@Composable
private fun UpdateDialogDownloadingPreview() {
    GcTheme {
        UpdateDialog(
            newVersionName = "2.1.68",
            isDownloading = true,
            downloadProgress = 0.65f,
            onDismiss = {},
            onConfirm = {}
        )
    }
}
