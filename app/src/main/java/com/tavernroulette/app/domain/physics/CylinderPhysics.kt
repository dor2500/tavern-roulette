package com.tavernroulette.app.domain.physics

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Pure physics & chamber math for the Shot-Revolver cylinder.
 * Keeps spin deceleration, chamber snapping, and live-bullet distribution deterministic and testable.
 */
object CylinderPhysics {

    /**
     * Generates a shuffled boolean list of size [chamberCount] with [loadedCount] live chambers.
     */
    fun generateChambers(
        chamberCount: Int,
        loadedCount: Int,
        random: Random = Random.Default
    ): List<Boolean> {
        val safeCount = chamberCount.coerceIn(6, 12)
        val safeLoaded = loadedCount.coerceIn(1, safeCount - 1)
        return List(safeCount) { index -> index < safeLoaded }.shuffled(random)
    }

    /**
     * Computes target final angle in degrees given current angle and swipe angular velocity,
     * snapping cleanly to the center of the landed chamber.
     */
    fun computeSpinTarget(
        currentAngleDeg: Float,
        velocityDegPerSec: Float,
        chamberCount: Int,
        frictionDegPerSec2: Float = 720f
    ): Pair<Float, Int> {
        val safeCount = chamberCount.coerceIn(6, 12)
        val stepDeg = 360f / safeCount
        val clampedVel = velocityDegPerSec.coerceIn(-3600f, 3600f)
        val effectiveVel = if (abs(clampedVel) < 420f) {
            if (clampedVel >= 0f) 900f else -900f
        } else {
            clampedVel
        }
        // d = v^2 / (2 * a)
        val travelDeg = (effectiveVel * abs(effectiveVel)) / (2f * frictionDegPerSec2)
        val rawTarget = currentAngleDeg + travelDeg
        val snappedSteps = (rawTarget / stepDeg).roundToInt()
        val snappedAngle = snappedSteps * stepDeg
        val normalized = ((snappedAngle % 360f) + 360f) % 360f
        val chamberIndex = (((360f - normalized) / stepDeg).roundToInt() % safeCount + safeCount) % safeCount
        return snappedAngle to chamberIndex
    }

    /**
     * Advances to the next sequential chamber index (for when player pulls trigger without re-spinning).
     */
    fun nextChamber(currentChamber: Int, chamberCount: Int): Int {
        val safeCount = chamberCount.coerceIn(6, 12)
        return (currentChamber + 1) % safeCount
    }

    /**
     * Calculates angle in degrees corresponding to a specific chamber index at the top firing pin.
     */
    fun angleForChamber(chamberIndex: Int, chamberCount: Int): Float {
        val safeCount = chamberCount.coerceIn(6, 12)
        val stepDeg = 360f / safeCount
        return ((safeCount - (chamberIndex % safeCount)) % safeCount) * stepDeg
    }
}
