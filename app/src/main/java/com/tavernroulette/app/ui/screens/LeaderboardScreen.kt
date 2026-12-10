package com.tavernroulette.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tavernroulette.app.domain.model.TableState
import com.tavernroulette.app.share.LeaderboardShareHelper
import com.tavernroulette.app.ui.components.ConfettiCelebrationOverlay
import com.tavernroulette.app.ui.components.TavernTableBackground
import com.tavernroulette.app.ui.strings.TavernStrings
import com.tavernroulette.app.ui.theme.TavernColors

@Composable
fun LeaderboardScreen(
    strings: TavernStrings,
    state: TableState,
    onBackToMenu: () -> Unit
) {
    val context = LocalContext.current
    val ranked = state.players.sortedByDescending { it.shotsTaken }
    val unlucky = ranked.firstOrNull()

    Box(modifier = Modifier.fillMaxSize()) {
        TavernTableBackground(tensionMultiplier = 2)
        ConfettiCelebrationOverlay(active = true, isPenaltyBurst = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = strings.leaderboardTitle,
                style = MaterialTheme.typography.displaySmall,
                color = TavernColors.NeonAmber
            )

            if (unlucky != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TavernColors.NeonCrimson.copy(alpha = 0.25f)),
                    border = androidx.compose.foundation.BorderStroke(2.dp, TavernColors.NeonCrimsonBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(strings.mostUnlucky, color = TavernColors.NeonCrimsonBright, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${unlucky.name} — 🥃 ${unlucky.shotsTaken} ${strings.shotsLabel}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                    }
                }
            }

            ranked.forEachIndexed { idx, player ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = TavernColors.CardSurface.copy(alpha = 0.92f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${idx + 1}. ${player.name}",
                            color = TavernColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "🥃 ${player.shotsTaken} ${strings.shotsLabel} • ✨ ${player.narrowEscapes} ${strings.escapesLabel}",
                            color = TavernColors.NeonAmberGlow,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    LeaderboardShareHelper.shareSessionResults(
                        context = context,
                        players = state.players,
                        roundCount = state.roundCount,
                        lang = strings.lang
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TavernColors.NeonEmerald, contentColor = TavernColors.DeepMahogany)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.shareResults, fontWeight = FontWeight.ExtraBold)
            }

            OutlinedButton(
                onClick = onBackToMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(strings.backToLobby, color = TavernColors.TextPrimary)
            }
        }
    }
}
