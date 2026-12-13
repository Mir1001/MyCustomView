package com.um.feri.cs.pora.customview

import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun advanceUnits_halfTurn() {
        assertEquals(30.0, advanceUnits(0.0, 250, 500.0), 0.001)
    }

    @Test
    fun advanceUnits_wrapsAfterFullTurn() {
        assertEquals(15.0, advanceUnits(45.0, 250, 500.0), 0.001)
    }

    @Test
    fun advanceUnits_ignoresIdleOrInvalidFrames() {
        assertEquals(15.0, advanceUnits(15.0, 0, 500.0), 0.001)
        assertEquals(10.0, advanceUnits(10.0, 100, 0.0), 0.001)
        assertEquals(10.0, advanceUnits(10.0, -5, 500.0), 0.001)
    }
}
