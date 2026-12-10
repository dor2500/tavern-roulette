package com.tavernroulette.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tavernroulette.app.domain.model.ChamberOutcomeType
import com.tavernroulette.app.domain.model.Player
import com.tavernroulette.app.ui.theme.TavernColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural dark mahogany tavern table background with wood grain, spilled drink rings,
 * and warm pub-neon ambient glow.
 */
@Composable
fun TavernTableBackground(
    tensionMultiplier: Int = 1,
    modifier: Modifier = Modifier
) {
    val pulse by rememberInfiniteTransition(label = "ambient").animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        // Base mahogany gradient
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    TavernColors.TableWoodLight,
                    TavernColors.TableWoodMid,
                    TavernColors.DeepMahogany
                ),
                center = Offset(size.width * 0.5f, size.height * 0.44f),
                radius = size.maxDimension * 0.72f
            )
        )

        // Wood plank seams & grain lines
        val plankCount = 7
        val plankWidth = size.width / plankCount
        for (i in 1 until plankCount) {
            val x = i * plankWidth
            drawLine(
                color = Color.Black.copy(alpha = 0.35f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 2.5f
            )
            drawLine(
                color = TavernColors.NeonAmber.copy(alpha = 0.04f),
                start = Offset(x + 2f, 0f),
                end = Offset(x + 2f, size.height),
                strokeWidth = 1f
            )
        }

        // Subtle spilled drink ring stains on the table
        drawCircle(
            color = TavernColors.NeonAmber.copy(alpha = 0.06f),
            radius = size.minDimension * 0.14f,
            center = Offset(size.width * 0.2f, size.height * 0.22f),
            style = Stroke(width = 6f)
        )
        drawCircle(
            color = TavernColors.NeonCrimson.copy(alpha = 0.05f),
            radius = size.minDimension * 0.11f,
            center = Offset(size.width * 0.82f, size.height * 0.75f),
            style = Stroke(width = 4f)
        )

        // Tension-reactive neon rim glow
        val tensionColor = when {
            tensionMultiplier >= 4 -> TavernColors.NeonCrimson
            tensionMultiplier >= 2 -> TavernColors.NeonAmber
            else -> TavernColors.BrassGold
        }
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    tensionColor.copy(alpha = pulse * 0.28f),
                    Color.Transparent
                ),
                center = Offset(size.width * 0.5f, size.height * 0.45f),
                radius = size.minDimension * 0.55f
            ),
            radius = size.minDimension * 0.55f,
            center = Offset(size.width * 0.5f, size.height * 0.45f)
        )
    }
}

/**
 * Interactive 6-to-12 chamber Shot-Revolver cylinder with metallic bevels,
 * glowing chambers, top firing pin, and swipe-to-spin angular velocity detection.
 */
@Composable
fun ShotRevolverCylinder(
    chamberCount: Int,
    chambersLoaded: List<Boolean>,
    angleDeg: Float,
    revealChambers: Boolean,
    peekChamberIndex: Int? = null,
    triggerProgress: Float = 0f,
    canSpin: Boolean = true,
    onSwipeSpin: (velocityDegPerSec: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var lastTouchAngle by remember { mutableFloatStateOf(0f) }
    var accumulatedDelta by remember { mutableFloatStateOf(0f) }
    var lastMoveTime by remember { mutableFloatStateOf(0f) }
    var lastAngularVel by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier.pointerInput(canSpin) {
            if (!canSpin) return@pointerInput
            detectDragGestures(
                onDragStart = { offset ->
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    lastTouchAngle = Math.toDegrees(atan2((offset.y - cy).toDouble(), (offset.x - cx).toDouble())).toFloat()
                    accumulatedDelta = 0f
                    lastMoveTime = System.nanoTime().toFloat()
                    lastAngularVel = 0f
                },
                onDrag = { change, _ ->
                    change.consume()
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val currentAngle = Math.toDegrees(
                        atan2((change.position.y - cy).toDouble(), (change.position.x - cx).toDouble())
                    ).toFloat()
                    var delta = currentAngle - lastTouchAngle
                    if (delta > 180f) delta -= 360f
                    if (delta < -180f) delta += 360f
                    val now = System.nanoTime().toFloat()
                    val dtSec = ((now - lastMoveTime) / 1_000_000_000f).coerceAtLeast(0.008f)
                    lastAngularVel = (delta / dtSec).coerceIn(-3400f, 3400f)
                    accumulatedDelta += delta
                    lastTouchAngle = currentAngle
                    lastMoveTime = now
                },
                onDragEnd = {
                    val vel = if (kotlin.math.abs(lastAngularVel) > 150f) {
                        lastAngularVel
                    } else if (accumulatedDelta >= 0f) {
                        1200f
                    } else {
                        -1200f
                    }
                    onSwipeSpin(vel)
                }
            )
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.44f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Drop shadow under cylinder
            drawCircle(
                color = Color.Black.copy(alpha = 0.65f),
                radius = radius * 1.06f,
                center = center + Offset(0f, 10f)
            )

            rotate(degrees = angleDeg, pivot = center) {
                // Outer steel body
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            TavernColors.SteelLight,
                            TavernColors.SteelDark,
                            Color(0xFF14171C)
                        ),
                        center = center - Offset(radius * 0.25f, radius * 0.25f),
                        radius = radius * 1.3f
                    ),
                    radius = radius,
                    center = center
                )

                // Brass outer rim
                drawCircle(
                    color = TavernColors.BrassGold.copy(alpha = 0.85f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 5f)
                )

                // Fluted notches between chambers
                val safeCount = chamberCount.coerceIn(6, 12)
                val stepRad = (2.0 * PI / safeCount)
                val chamberOrbit = radius * 0.62f
                val chamberRadius = (radius * 0.22f) * (6f / safeCount).coerceAtLeast(0.55f)

                for (i in 0 until safeCount) {
                    val theta = -PI / 2.0 + i * stepRad
                    val cx = center.x + (chamberOrbit * cos(theta)).toFloat()
                    val cy = center.y + (chamberOrbit * sin(theta)).toFloat()
                    val chamberCenter = Offset(cx, cy)

                    val isLoaded = chambersLoaded.getOrElse(i) { false }
                    val showLoaded = (revealChambers || peekChamberIndex == i) && isLoaded

                    // Chamber recess
                    drawCircle(
                        color = Color(0xFF0C0D10),
                        radius = chamberRadius,
                        center = chamberCenter
                    )

                    if (showLoaded) {
                        // Glowing Crimson Shot Shell
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    TavernColors.NeonCrimsonBright,
                                    TavernColors.NeonCrimson,
                                    Color(0xFF7F0000)
                                ),
                                center = chamberCenter,
                                radius = chamberRadius * 0.85f
                            ),
                            radius = chamberRadius * 0.82f,
                            center = chamberCenter
                        )
                        drawCircle(
                            color = TavernColors.BrassGold,
                            radius = chamberRadius * 0.34f,
                            center = chamberCenter
                        )
                    } else {
                        // Empty / hidden metallic inner ring
                        drawCircle(
                            color = if (peekChamberIndex == i) TavernColors.NeonEmerald else TavernColors.SteelLight.copy(alpha = 0.55f),
                            radius = chamberRadius * 0.88f,
                            center = chamberCenter,
                            style = Stroke(width = if (peekChamberIndex == i) 4f else 2f)
                        )
                    }

                    // Outer flute scallop
                    val notchAngle = theta + stepRad / 2.0
                    val nx = center.x + (radius * 0.96f * cos(notchAngle)).toFloat()
                    val ny = center.y + (radius * 0.96f * sin(notchAngle)).toFloat()
                    drawCircle(
                        color = TavernColors.DeepMahogany.copy(alpha = 0.7f),
                        radius = chamberRadius * 0.3f,
                        center = Offset(nx, ny)
                    )
                }

                // Center extractor star / hub
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(TavernColors.NeonAmberGlow, TavernColors.BrassGold, Color(0xFF5D4037)),
                        center = center,
                        radius = radius * 0.22f
                    ),
                    radius = radius * 0.21f,
                    center = center
                )
                drawCircle(
                    color = TavernColors.DeepMahogany,
                    radius = radius * 0.08f,
                    center = center
                )
            }

            // Top Hammer / Firing Pin Indicator (static at 12 o'clock)
            val pinY = center.y - radius - 14f + (triggerProgress * 12f)
            val pinPath = Path().apply {
                moveTo(center.x - 14f, pinY - 18f)
                lineTo(center.x + 14f, pinY - 18f)
                lineTo(center.x, pinY + 8f)
                close()
            }
            drawPath(
                path = pinPath,
                color = if (triggerProgress > 0.05f) TavernColors.NeonCrimsonBright else TavernColors.NeonAmber
            )
        }
    }
}

/**
 * Player seat around the table with custom avatar icon, active glow, shield badge,
 * and an animated shot glass that fills/empties.
 */
@Composable
fun RadialPlayerSeat(
    player: Player,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = Color(player.avatar.accentHex)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = if (isActive) accent.copy(alpha = 0.25f) else TavernColors.CardSurface.copy(alpha = 0.9f),
            shape = MaterialTheme.shapes.medium,
            tonalElevation = if (isActive) 8.dp else 2.dp,
            border = androidx.compose.foundation.BorderStroke(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) TavernColors.NeonAmber else accent.copy(alpha = 0.45f)
            )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.size(34.dp)) {
                        drawCircle(color = accent.copy(alpha = 0.28f))
                        drawCircle(
                            color = accent,
                            style = Stroke(width = 2.5f)
                        )
                        // Mini shot glass on the right of avatar
                        val glassLeft = size.width * 0.62f
                        val glassTop = size.height * 0.38f
                        val glassW = size.width * 0.34f
                        val glassH = size.height * 0.56f
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.22f),
                            topLeft = Offset(glassLeft, glassTop),
                            size = Size(glassW, glassH),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        val fillRatio = (1f - (player.shotsTaken % 4) * 0.22f).coerceIn(0.25f, 1f)
                        drawRoundRect(
                            color = TavernColors.NeonAmber,
                            topLeft = Offset(glassLeft + 1.5f, glassTop + glassH * (1f - fillRatio)),
                            size = Size(glassW - 3f, glassH * fillRatio),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                    Text(
                        text = player.name.take(1).uppercase(),
                        color = TavernColors.TextPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = player.name,
                    color = if (isActive) TavernColors.NeonAmberGlow else TavernColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append("🥃${player.shotsTaken}")
                        if (player.hasShield) append(" 🛡️")
                    },
                    color = TavernColors.TextSecondary,
                    fontSize = 10.sp
                )
            }
        }
    }
}

/**
 * Custom Canvas icon for every chamber outcome type.
 */
@Composable
fun ChamberOutcomeIcon(
    outcomeType: ChamberOutcomeType,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        when (outcomeType) {
            ChamberOutcomeType.EMPTY_CLICK -> {
                drawCircle(color = TavernColors.NeonEmerald.copy(alpha = 0.2f))
                drawCircle(color = TavernColors.NeonEmerald, style = Stroke(width = 4f))
                drawLine(
                    color = TavernColors.NeonEmerald,
                    start = Offset(w * 0.28f, h * 0.52f),
                    end = Offset(w * 0.45f, h * 0.68f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = TavernColors.NeonEmerald,
                    start = Offset(w * 0.45f, h * 0.68f),
                    end = Offset(w * 0.74f, h * 0.34f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
            }
            ChamberOutcomeType.SHOT_DRINK, ChamberOutcomeType.DOUBLE_SHOT -> {
                val color = if (outcomeType == ChamberOutcomeType.DOUBLE_SHOT) {
                    TavernColors.NeonCrimsonBright
                } else {
                    TavernColors.NeonAmber
                }
                drawCircle(color = color.copy(alpha = 0.18f))
                drawShotGlass(
                    topLeft = Offset(w * 0.30f, h * 0.24f),
                    glassSize = Size(w * 0.40f, h * 0.54f),
                    liquidColor = color
                )
            }
            ChamberOutcomeType.WATERFALL -> {
                drawCircle(color = TavernColors.NeonCyan.copy(alpha = 0.2f))
                for (i in 0..2) {
                    val x = w * (0.30f + i * 0.20f)
                    drawLine(
                        color = TavernColors.NeonCyan,
                        start = Offset(x, h * 0.22f),
                        end = Offset(x, h * 0.78f),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }
            }
            ChamberOutcomeType.TRUTH_DARE -> {
                drawCircle(color = TavernColors.NeonCrimson.copy(alpha = 0.2f))
                drawRoundRect(
                    color = TavernColors.NeonAmber,
                    topLeft = Offset(w * 0.25f, h * 0.18f),
                    size = Size(w * 0.50f, h * 0.64f),
                    cornerRadius = CornerRadius(10f, 10f),
                    style = Stroke(width = 4f)
                )
                drawCircle(
                    color = TavernColors.NeonCrimsonBright,
                    radius = w * 0.10f,
                    center = Offset(w * 0.5f, h * 0.5f)
                )
            }
            ChamberOutcomeType.SHIELD_SKIP -> {
                drawCircle(color = TavernColors.BrassGold.copy(alpha = 0.2f))
                val shield = Path().apply {
                    moveTo(w * 0.5f, h * 0.18f)
                    lineTo(w * 0.78f, h * 0.30f)
                    lineTo(w * 0.72f, h * 0.66f)
                    lineTo(w * 0.5f, h * 0.84f)
                    lineTo(w * 0.28f, h * 0.66f)
                    lineTo(w * 0.22f, h * 0.30f)
                    close()
                }
                drawPath(shield, color = TavernColors.BrassGold, style = Stroke(width = 4.5f))
            }
        }
    }
}

private fun DrawScope.drawShotGlass(topLeft: Offset, glassSize: Size, liquidColor: Color) {
    val path = Path().apply {
        moveTo(topLeft.x, topLeft.y)
        lineTo(topLeft.x + glassSize.width, topLeft.y)
        lineTo(topLeft.x + glassSize.width * 0.85f, topLeft.y + glassSize.height)
        lineTo(topLeft.x + glassSize.width * 0.15f, topLeft.y + glassSize.height)
        close()
    }
    drawPath(path, color = liquidColor.copy(alpha = 0.75f))
    drawPath(path, color = Color.White.copy(alpha = 0.8f), style = Stroke(width = 3f))
}

/**
 * Full-screen celebratory confetti & spark burst overlay.
 */
@Composable
fun ConfettiCelebrationOverlay(
    active: Boolean,
    isPenaltyBurst: Boolean,
    modifier: Modifier = Modifier
) {
    if (!active) return
    val particles = remember(active, isPenaltyBurst) {
        val palette = if (isPenaltyBurst) {
            listOf(TavernColors.NeonCrimsonBright, TavernColors.NeonAmber, Color.White)
        } else {
            listOf(TavernColors.NeonEmerald, TavernColors.NeonAmberGlow, TavernColors.NeonCyan, Color.White)
        }
        List(42) {
            ConfettiParticle(
                xRatio = Random.nextFloat(),
                yStart = Random.nextFloat() * 0.3f,
                speedY = 0.45f + Random.nextFloat() * 0.7f,
                driftX = (Random.nextFloat() - 0.5f) * 0.25f,
                size = 6f + Random.nextFloat() * 10f,
                color = palette[it % palette.size]
            )
        }
    }
    val progress by rememberInfiniteTransition(label = "confetti").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "fall"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEach { p ->
            val x = ((p.xRatio + p.driftX * progress) * size.width)
            val y = ((p.yStart + p.speedY * progress) % 1.05f) * size.height
            drawRect(
                color = p.color.copy(alpha = (1f - progress * 0.6f).coerceIn(0.2f, 1f)),
                topLeft = Offset(x, y),
                size = Size(p.size, p.size * 0.6f)
            )
        }
    }
}

private data class ConfettiParticle(
    val xRatio: Float,
    val yStart: Float,
    val speedY: Float,
    val driftX: Float,
    val size: Float,
    val color: Color
)
