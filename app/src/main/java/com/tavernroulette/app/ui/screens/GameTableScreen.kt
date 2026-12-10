package com.tavernroulette.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tavernroulette.app.domain.model.TablePhase
import com.tavernroulette.app.domain.model.TableState
import com.tavernroulette.app.ui.components.ChamberOutcomeIcon
import com.tavernroulette.app.ui.components.ConfettiCelebrationOverlay
import com.tavernroulette.app.ui.components.RadialPlayerSeat
import com.tavernroulette.app.ui.components.ShotRevolverCylinder
import com.tavernroulette.app.ui.components.TavernTableBackground
import com.tavernroulette.app.ui.strings.TavernStrings
import com.tavernroulette.app.ui.theme.TavernColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameTableScreen(
    strings: TavernStrings,
    state: TableState,
    peekChamberIndex: Int?,
    isClientMode: Boolean,
    onSwipeSpin: (Float) -> Unit,
    onStartTriggerHold: () -> Unit,
    onCancelTriggerHold: () -> Unit,
    onDrawChaosCard: () -> Unit,
    onNextTurn: () -> Unit,
    onEndSession: () -> Unit
) {
    val shakeOffset = remember { Animatable(0f) }
    val isLiveHitReveal = state.phase == TablePhase.REVEALING &&
        state.lastResolution?.isLiveHit == true &&
        !(state.lastResolution?.shieldUsed ?: false)

    LaunchedEffect(state.lastResolution?.timestampMs) {
        if (isLiveHitReveal) {
            val offsets = listOf(-18f, 18f, -14f, 14f, -8f, 8f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
    ) {
        TavernTableBackground(tensionMultiplier = state.tensionMultiplier)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top HUD bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = TavernColors.CardSurface.copy(alpha = 0.85f),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "${strings.roundLabel} ${state.roundCount} • ${strings.tensionLabel} x${state.tensionMultiplier}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = if (state.tensionMultiplier >= 3) TavernColors.NeonCrimsonBright else TavernColors.NeonAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                if (!isClientMode) {
                    OutlinedButton(onClick = onEndSession) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = TavernColors.NeonAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.endSession, color = TavernColors.TextPrimary, fontSize = 12.sp)
                    }
                }
            }

            // Active King's Rule banner if any
            state.activeRules.firstOrNull()?.let { rule ->
                Spacer(Modifier.height(6.dp))
                Surface(
                    color = TavernColors.NeonAmber.copy(alpha = 0.18f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "👑 ${if (strings.lang.isRtl) rule.titleHe else rule.titleEn} (${rule.remainingRounds})",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = TavernColors.NeonAmberGlow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Radial Tavern Table + Center Cylinder
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val density = LocalDensity.current
                val wPx = with(density) { maxWidth.toPx() }
                val hPx = with(density) { maxHeight.toPx() }
                val orbitRx = wPx * 0.37f
                val orbitRy = hPx * 0.37f

                state.players.forEachIndexed { index, player ->
                    val angleRad = -PI / 2.0 + (2.0 * PI * index / state.players.size.coerceAtLeast(1))
                    val xOff = (orbitRx * cos(angleRad)).roundToInt()
                    val yOff = (orbitRy * sin(angleRad)).roundToInt()
                    RadialPlayerSeat(
                        player = player,
                        isActive = index == state.currentPlayerIndex,
                        modifier = Modifier.offset { IntOffset(xOff, yOff) }
                    )
                }

                ShotRevolverCylinder(
                    chamberCount = state.houseRules.chamberCount,
                    chambersLoaded = state.chambersLoaded,
                    angleDeg = state.cylinderAngleDeg,
                    revealChambers = state.phase == TablePhase.REVEALING,
                    peekChamberIndex = peekChamberIndex,
                    triggerProgress = state.triggerProgress,
                    canSpin = state.phase == TablePhase.READY_TO_SPIN || state.phase == TablePhase.TRIGGER_ARMED,
                    onSwipeSpin = onSwipeSpin,
                    modifier = Modifier.size(188.dp)
                )
            }

            // Bottom Tactile Action Controls
            val currentName = state.currentPlayer?.name ?: ""
            Text(
                text = if (state.phase == TablePhase.READY_TO_SPIN) {
                    "$currentName — ${strings.swipeToSpin}"
                } else {
                    currentName
                },
                color = TavernColors.NeonAmberGlow,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(Modifier.height(8.dp))

            if (state.triggerProgress > 0.01f) {
                LinearProgressIndicator(
                    progress = { state.triggerProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = TavernColors.NeonCrimsonBright,
                    trackColor = TavernColors.CardSurface
                )
                Spacer(Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Hold-to-Pull Trigger Button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .background(
                            color = if (state.phase == TablePhase.TRIGGER_ARMED || state.phase == TablePhase.READY_TO_SPIN) {
                                TavernColors.NeonCrimson
                            } else {
                                TavernColors.CardSurface
                            },
                            shape = MaterialTheme.shapes.large
                        )
                        .pointerInput(state.phase) {
                            if (state.phase == TablePhase.TRIGGER_ARMED || state.phase == TablePhase.READY_TO_SPIN) {
                                detectTapGestures(
                                    onPress = {
                                        onStartTriggerHold()
                                        tryAwaitRelease()
                                        onCancelTriggerHold()
                                    }
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.holdTrigger,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }

                if (state.houseRules.chaosCardsEnabled) {
                    Button(
                        onClick = onDrawChaosCard,
                        enabled = state.phase == TablePhase.READY_TO_SPIN || state.phase == TablePhase.TRIGGER_ARMED,
                        modifier = Modifier.height(58.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TavernColors.NeonAmber,
                            contentColor = TavernColors.DeepMahogany
                        ),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(strings.drawChaosCard, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Full-Screen Confetti Overlay
        ConfettiCelebrationOverlay(
            active = state.phase == TablePhase.REVEALING,
            isPenaltyBurst = isLiveHitReveal
        )

        // Outcome Reveal Card Overlay
        val resolution = state.lastResolution
        if (state.phase == TablePhase.REVEALING && resolution != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TavernColors.CardSurface),
                    border = androidx.compose.foundation.BorderStroke(
                        2.dp,
                        if (resolution.isLiveHit && !resolution.shieldUsed) TavernColors.NeonCrimsonBright else TavernColors.NeonEmerald
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChamberOutcomeIcon(outcomeType = resolution.outcomeType, size = 72.dp)
                        Text(
                            text = when {
                                resolution.shieldUsed -> strings.shieldBlocked
                                resolution.isLiveHit -> strings.liveHitBanner
                                else -> strings.emptyClickBanner
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = if (resolution.isLiveHit && !resolution.shieldUsed) TavernColors.NeonCrimsonBright else TavernColors.NeonEmerald,
                            textAlign = TextAlign.Center
                        )

                        resolution.prompt?.let { prompt ->
                            Text(
                                text = prompt.localizedTitle(strings.lang),
                                style = MaterialTheme.typography.titleLarge,
                                color = TavernColors.NeonAmberGlow,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = prompt.localizedText(strings.lang),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TavernColors.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (resolution.shotsAdded > 0) {
                            Text(
                                text = "🥃 +${resolution.shotsAdded} ${strings.shotsLabel}",
                                color = TavernColors.NeonAmber,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }

                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = onNextTurn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TavernColors.NeonAmber,
                                contentColor = TavernColors.DeepMahogany
                            )
                        ) {
                            Text(strings.nextTurn, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}
