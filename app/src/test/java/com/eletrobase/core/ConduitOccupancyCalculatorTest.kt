package com.eletrobase.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test

class ConduitOccupancyCalculatorTest {
    @Test fun applies53PercentForOneCable() {
        val result = ConduitOccupancyCalculator.calculate(listOf(ConduitCableEntry(1, 4.0)), 10.0)
        assertEquals(53.0, result.maximumOccupancyPercent, 0.0)
    }

    @Test fun applies31PercentForTwoCables() {
        val result = ConduitOccupancyCalculator.calculate(listOf(ConduitCableEntry(2, 4.0)), 20.0)
        assertEquals(31.0, result.maximumOccupancyPercent, 0.0)
    }

    @Test fun applies40PercentForThreeOrMoreCables() {
        val result = ConduitOccupancyCalculator.calculate(listOf(ConduitCableEntry(2, 4.0), ConduitCableEntry(1, 6.0)), 20.0)
        assertEquals(40.0, result.maximumOccupancyPercent, 0.0)
        assertEquals(3, result.cableCount)
    }

    @Test fun sumsDifferentCableDiametersAndQuantities() {
        val result = ConduitOccupancyCalculator.calculate(
            listOf(ConduitCableEntry(2, 4.0), ConduitCableEntry(3, 6.0)), 25.0
        )
        val expectedArea = 2 * Math.PI * 4.0 * 4.0 / 4 + 3 * Math.PI * 6.0 * 6.0 / 4
        assertEquals(expectedArea, result.occupiedAreaMm2, 1e-9)
    }

    @Test fun identifiesInsufficientConduit() {
        val result = ConduitOccupancyCalculator.calculate(listOf(ConduitCableEntry(4, 8.0)), 20.0)
        assertFalse(result.fits)
        assertTrue(result.minimumInternalDiameterMm > 20.0)
    }

    @Test fun rejectsInvalidDimensionsAndQuantities() {
        assertThrows(CalcException::class.java) { ConduitOccupancyCalculator.calculate(listOf(ConduitCableEntry(0, 4.0)), 20.0) }
        assertThrows(CalcException::class.java) { ConduitOccupancyCalculator.calculate(listOf(ConduitCableEntry(1, 4.0)), 0.0) }
        assertThrows(CalcException::class.java) { ConduitOccupancyCalculator.calculate(listOf(ConduitCableEntry(1, 22.0)), 20.0) }
    }
}
