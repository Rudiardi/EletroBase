package com.eletrobase.data

import org.junit.Assert.*
import org.junit.Test

class BoardElectricalModelsTest {
    @Test fun breakerGetsExplicitInputAndOutputTerminalsPerPole() {
        val component = BoardComponent(1, "Disjuntor", "QF1", 0.2f, 0.2f, poles = 3)
        val terminals = BoardTerminalFactory.forComponent(component)
        assertEquals(6, terminals.size)
        assertEquals(listOf("Entrada 1", "Saída 1", "Entrada 2", "Saída 2", "Entrada 3", "Saída 3"), terminals.map { it.name })
        assertEquals(6, terminals.map { it.id }.distinct().size)
    }

    @Test fun cableStoresBothEndpointIdsColorGaugeAndRoute() {
        val cable = BoardCable("W1", "1", "1-p1-out", "2", "2-p1-in",
            ConductorColor.LIGHT_BLUE, 2.5, listOf(BoardPoint(0.5f, 0.2f)))
        assertEquals("1", cable.fromDeviceId)
        assertEquals("2-p1-in", cable.toTerminalId)
        assertEquals(2.5, cable.gaugeMm2, 0.0)
        assertTrue(cable.renderedStrokeDp() > 0f)
    }

    @Test fun orthogonalRoutingCreatesOneCornerAndGridSnapAligns() {
        val route = BoardRouting.orthogonalRoute(BoardPoint(0.1f, 0.2f), BoardPoint(0.8f, 0.9f))
        assertEquals(1, route.size)
        assertEquals(0.8f, route.single().x, 0.0001f)
        assertEquals(0.2f, route.single().y, 0.0001f)
        val snapped = BoardRouting.snap(BoardPoint(0.23f, 0.46f), 0.1f)
        assertEquals(0.2f, snapped.x, 0.0001f)
        assertEquals(0.5f, snapped.y, 0.0001f)
    }

    @Test fun stepRoutingSupportsUndo() {
        val start = listOf(BoardPoint(0.5f, 0.5f))
        val next = BoardRouting.appendStep(start, RouteDirection.UP, 0.1f)
        assertEquals(0.4f, next.last().y, 0.0001f)
        assertEquals(start, BoardRouting.undoStep(next))
    }

    @Test fun projectRejectsCableWithUnknownTerminal() {
        val a = BoardComponent(1, "Disjuntor", "QF1", 0.1f, 0.1f)
        val b = BoardComponent(2, "Disjuntor", "QF2", 0.2f, 0.2f)
        val terminals = BoardTerminalFactory.forComponent(a) + BoardTerminalFactory.forComponent(b)
        val cable = BoardCable("W1", "1", "1-p1-out", "2", "not-a-terminal", ConductorColor.BLACK, 1.5)
        assertThrows(IllegalArgumentException::class.java) {
            BoardProject("p", "Projeto", 1L, components = listOf(a,b), terminals = terminals, cables = listOf(cable))
        }
    }
}
