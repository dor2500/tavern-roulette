package com.tavernroulette.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tavernroulette.app.BuildConfig
import com.tavernroulette.app.ui.components.ShotRevolverCylinder
import com.tavernroulette.app.ui.components.TavernTableBackground
import com.tavernroulette.app.ui.strings.TavernStrings
import com.tavernroulette.app.ui.theme.TavernColors

@Composable
fun MainMenuScreen(
    strings: TavernStrings,
    onPassAndPlay: () -> Unit,
    onHostTable: () -> Unit,
    onJoinTable: () -> Unit,
    onHouseRules: () -> Unit,
    onSettings: () -> Unit,
    onCheckUpdates: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        TavernTableBackground(tensionMultiplier = 1)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.displaySmall,
                color = TavernColors.NeonAmber,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.appSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = TavernColors.TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))
            ShotRevolverCylinder(
                chamberCount = 6,
                chambersLoaded = listOf(true, false, false, true, false, false),
                angleDeg = 18f,
                revealChambers = true,
                canSpin = false,
                onSwipeSpin = {},
                modifier = Modifier.size(164.dp)
            )
            Spacer(Modifier.height(20.dp))

            MenuActionButton(
                title = strings.passAndPlay,
                icon = Icons.Default.Groups,
                containerColor = TavernColors.NeonAmber,
                contentColor = TavernColors.DeepMahogany,
                onClick = onPassAndPlay
            )
            Spacer(Modifier.height(12.dp))
            MenuActionButton(
                title = strings.hostTable,
                icon = Icons.Default.QrCode2,
                containerColor = TavernColors.NeonCrimson,
                contentColor = Color.White,
                onClick = onHostTable
            )
            Spacer(Modifier.height(12.dp))
            MenuActionButton(
                title = strings.joinTable,
                icon = Icons.Default.QrCodeScanner,
                containerColor = TavernColors.NeonEmerald,
                contentColor = TavernColors.DeepMahogany,
                onClick = onJoinTable
            )

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryMenuButton(
                    title = strings.houseRules,
                    icon = Icons.Default.Tune,
                    onClick = onHouseRules,
                    modifier = Modifier.weight(1f)
                )
                SecondaryMenuButton(
                    title = strings.settings,
                    icon = Icons.Default.Settings,
                    onClick = onSettings,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onCheckUpdates,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                border = BorderStroke(1.dp, TavernColors.NeonAmber.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = TavernColors.NeonAmber)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${strings.checkUpdates} (v${BuildConfig.VERSION_NAME})",
                    color = TavernColors.NeonAmberGlow,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MenuActionButton(
    title: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = MaterialTheme.shapes.large
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(10.dp))
        Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SecondaryMenuButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        border = BorderStroke(1.dp, TavernColors.TextSecondary.copy(alpha = 0.4f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Icon(icon, contentDescription = null, tint = TavernColors.TextPrimary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text = title, color = TavernColors.TextPrimary, maxLines = 1, fontSize = 13.sp)
    }
}
