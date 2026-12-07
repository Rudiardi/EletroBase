package com.eletrobase.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardProjectModelsTest {
    @Test fun deviceCatalogUsesDifferentDinWidths() {
        assertEquals(1, BoardDeviceCatalog.definition("Disjuntor").widthModules)
        assertEquals(2, BoardDeviceCatalog.definition("DR").widthModules)
        assertEquals(2, BoardDeviceCatalog.definition("DPS").widthModules)
        assertEquals(2, BoardDeviceCatalog.definition("Contator").widthModules)
    }

    @Test fun dpsHasVoltageAndDischargePropertiesInsteadOfGenericAmpereRating() {
        val properties = BoardDeviceCatalog.definition("DPS").editableProperties
        assertTrue(properties.contains("ucVolts"))
        assertTrue(properties.contains("nominalDischargeCurrentKa"))
        assertTrue(properties.contains("protectionLevelKv"))
        assertTrue(!properties.contains("ratedCurrentA"))
    }

    @Test fun defaultProjectCreatesRailsMatchingEnclosure() {
        val project = BoardProject("test", "Quadro teste", 1L, BoardEnclosure(rows = 3, modulesPerRow = 24))
        assertEquals(3, project.rails.size)
        assertTrue(project.rails.all { it.moduleCount == 24 })
    }

    @Test fun projectKeepsPhysicalAndElectricalComponentProperties() {
        val component = BoardComponent(
            id = 1L, type = "Disjuntor", name = "QF1", x = 0.2f, y = 0.3f,
            ratedCurrentA = 20.0, circuitId = "C1", poles = 2, tripCurve = "C",
            cableSectionMm2 = 2.5
        )
        val project = BoardProject("test", "Quadro teste", 1L, components = listOf(component))
        assertEquals(2, project.components.single().poles)
        assertEquals(20.0, project.components.single().ratedCurrentA!!, 0.001)
        assertEquals(1, project.components.single().moduleWidth)
    }
}
