package com.xaesthetic.app.presentation.camera

import com.xaesthetic.app.domain.FloatValueRange
import com.xaesthetic.app.domain.IntValueRange
import com.xaesthetic.app.domain.LongValueRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProRulerTicksTest {
    @Test
    fun isoValues_filtersToDeviceRange() {
        val values = ProRulerTicks.isoValues(IntValueRange(min = 100, max = 1600))
        assertTrue(values.all { it in 100..1600 })
        assertEquals(100, values.first())
        assertEquals(1600, values.last())
    }

    @Test
    fun shutterValuesNs_includesStandardStops() {
        val values = ProRulerTicks.shutterValuesNs(
            LongValueRange(min = 1_000_000L, max = 1_000_000_000L),
        )
        assertTrue(values.contains(1_000_000_000L / 125))
        assertTrue(values.contains(1_000_000_000L / 60))
    }

    @Test
    fun nearestIndex_picksClosestIso() {
        val values = listOf(100, 200, 400, 800, 1600)
        assertEquals(2, ProRulerTicks.nearestIndex(values, 350))
        assertEquals(4, ProRulerTicks.nearestIndex(values, 1500))
    }

    @Test
    fun evValues_stepsByCompensationStep() {
        val values = ProRulerTicks.evValues(FloatValueRange(min = -2f, max = 2f), step = 0.5f)
        assertEquals(listOf(-2f, -1.5f, -1f, -0.5f, 0f, 0.5f, 1f, 1.5f, 2f), values)
    }
}
