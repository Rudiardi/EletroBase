package com.eletrobase.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardBusbarHubTest {
    @Test fun busbarCreatesMultipleExplicitDerivationTerminals() {
        val hub = BoardBusbarHub("BARRA-N", "Barramento de neutro", ConductorRole.NEUTRAL,
            125.0, 8, BoardPoint(0.5f, 0.9f))
        val terminals = hub.terminals()
        assertEquals(8, terminals.size)
        assertTrue(terminals.all { it.deviceId == "BARRA-N" && it.role == ConductorRole.NEUTRAL })
        assertEquals(8, terminals.map { it.id }.distinct().size)
    }
}
