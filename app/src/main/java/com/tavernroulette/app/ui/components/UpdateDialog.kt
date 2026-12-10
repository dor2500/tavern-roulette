package com.tavernroulette.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tavernroulette.app.ui.strings.TavernStrings
import com.tavernroulette.app.ui.theme.TavernColors
import com.tavernroulette.app.updater.GitHubRelease

@Composable
fun UpdateDialog(
    strings: TavernStrings,
    release: GitHubRelease,
    hasApkAsset: Boolean,
    downloadFraction: Float?,
    errorMessage: String?,
    onDownloadAndInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (downloadFraction == null) onDismiss() },
        containerColor = TavernColors.CardSurface,
        title = {
            Text(
                text = "${strings.updateAvailable} (${release.tagName})",
                color = TavernColors.NeonAmber
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (release.body.isNotBlank()) {
                    Text(
                        text = release.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TavernColors.TextPrimary
                    )
                }
                if (downloadFraction != null) {
                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { downloadFraction },
                        modifier = Modifier.fillMaxWidth(),
                        color = TavernColors.NeonEmerald
                    )
                }
                if (errorMessage != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(errorMessage, color = TavernColors.NeonCrimsonBright)
                }
            }
        },
        confirmButton = {
            if (hasApkAsset && downloadFraction == null) {
                Button(
                    onClick = onDownloadAndInstall,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TavernColors.NeonEmerald,
                        contentColor = TavernColors.DeepMahogany
                    )
                ) {
                    Text(strings.downloadAndInstall)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = downloadFraction == null) {
                Text(strings.later, color = TavernColors.TextSecondary)
            }
        }
    )
}
