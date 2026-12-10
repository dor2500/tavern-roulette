package com.tavernroulette.app.domain.physics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CylinderPhysicsTest {

    @Test
    fun `generateChambers produces exact chamber and loaded counts`() {
        val chambers = CylinderPhysics.generateChambers(chamberCount = 8, loadedCount = 3, random = Random(42))
        assertEquals(8, chambers.size)
        assertEquals(3, chambers.count { it })
    }

    @Test
    fun `computeSpinTarget snaps cleanly to a valid chamber index`() {
        val (targetAngle, landedIndex) = CylinderPhysics.computeSpinTarget(
            currentAngleDeg = 0f,
            velocityDegPerSec = 1800f,
            chamberCount = 6
        )
        assertTrue(landedIndex in 0 until 6)
        assertEquals(0f, targetAngle % 60f, 0.01f)
    }

    @Test
    fun `nextChamber wraps around chamberCount`() {
        assertEquals(0, CylinderPhysics.nextChamber(currentChamber = 5, chamberCount = 6))
        assertEquals(3, CylinderPhysics.nextChamber(currentChamber = 2, chamberCount = 6))
    }
}
