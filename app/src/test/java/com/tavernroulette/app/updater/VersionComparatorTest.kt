package com.tavernroulette.app.updater

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun `newer remote tag returns true`() {
        assertTrue(VersionComparator.isNewerVersion("v1.0.1", "1.0.0"))
        assertTrue(VersionComparator.isNewerVersion("v2.0.0", "1.9.9"))
        assertTrue(VersionComparator.isNewerVersion("1.2.0", "1.1.5"))
    }

    @Test
    fun `equal or older remote tag returns false`() {
        assertFalse(VersionComparator.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(VersionComparator.isNewerVersion("v0.9.9", "1.0.0"))
        assertFalse(VersionComparator.isNewerVersion("1.0.0-beta", "1.0.0"))
    }
}
