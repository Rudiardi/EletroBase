package com.eletrobase.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardLoadAnalyzerTest {
    @Test fun calculatesSinglePhaseLoadCurrent() {
        val load = BoardLoad("L1", 1, "Tomadas", 2200.0, 220.0, powerFactor = 1.0,
            circuitId = "C1", terminalId = "LOAD-1")
        assertEquals(10.0, load.designCurrentA(), 0.0001)
    }

    @Test fun calculatesThreePhaseLoadCurrent() {
        val load = BoardLoad("L1", 1, "Motor", 11000.0, 380.0, phases = 3,
            powerFactor = 1.0, efficiency = 1.0, circuitId = "C1", terminalId = "LOAD-1")
        assertEquals(11000.0 / (kotlin.math.sqrt(3.0) * 380.0), load.designCurrentA(), 0.0001)
    }

    @Test fun doesNotApproveWhenCableOrBreakerDataIsMissing() {
        val load = BoardLoad("L1", 1, "Carga", 2200.0, 220.0, powerFactor = 1.0,
            circuitId = "C1", terminalId = "LOAD-1")
        val result = BoardLoadAnalyzer.analyze(BoardCircuitDesign("C1", listOf(load), null, null))
        assertEquals(BoardCheckStatus.INCONCLUSIVE, result.overallStatus)
        assertTrue(result.checks.all { it.status == BoardCheckStatus.INCONCLUSIVE })
    }

    @Test fun flagsCurrentAboveConductorAndBreakerLimits() {
        val load = BoardLoad("L1", 1, "Carga", 4400.0, 220.0, powerFactor = 1.0,
            circuitId = "C1", terminalId = "LOAD-1")
        val result = BoardLoadAnalyzer.analyze(BoardCircuitDesign("C1", listOf(load), 15.0, 16.0, 20.0))
        assertEquals(BoardCheckStatus.FAIL, result.overallStatus)
        assertEquals(BoardCheckStatus.FAIL, result.checks[0].status)
    }

    @Test fun appliesDemandFactorBeforeSummingCircuitLoads() {
        val load = BoardLoad("L1", 1, "Carga", 4400.0, 220.0, powerFactor = 1.0,
            demandFactor = 0.5, circuitId = "C1", terminalId = "LOAD-1")
        val result = BoardLoadAnalyzer.analyze(BoardCircuitDesign("C1", listOf(load), 15.0, 16.0))
        assertEquals(10.0, result.designCurrentA, 0.0001)
    }
}
