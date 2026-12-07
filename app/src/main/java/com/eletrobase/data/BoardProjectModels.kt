package com.eletrobase.data

/**
 * Modelo físico e lógico do editor de quadros. Coordenadas normalizadas (0..1)
 * permitem redimensionar a área sem alterar a posição relativa dos dispositivos.
 */
enum class BoardDeviceFamily {
    PROTECTION, CONTROL, DISTRIBUTION, MEASUREMENT, CUSTOM
}

data class BoardDeviceDefinition(
    val type: String,
    val family: BoardDeviceFamily,
    val widthModules: Int,
    val heightUnits: Int,
    val terminals: List<String>,
    val editableProperties: List<String>
)

object BoardDeviceCatalog {
    val all = listOf(
        BoardDeviceDefinition("Disjuntor", BoardDeviceFamily.PROTECTION, 1, 2,
            listOf("L_IN", "L_OUT"), listOf("ratedCurrentA", "poles", "tripCurve", "breakingCapacityKa", "circuitId", "cableSectionMm2")),
        BoardDeviceDefinition("DR", BoardDeviceFamily.PROTECTION, 2, 2,
            listOf("L_IN", "N_IN", "L_OUT", "N_OUT"), listOf("ratedCurrentA", "residualCurrentMa", "poles", "type", "circuitId")),
        BoardDeviceDefinition("DPS", BoardDeviceFamily.PROTECTION, 2, 2,
            listOf("L", "N", "PE"), listOf("ucVolts", "nominalDischargeCurrentKa", "maxDischargeCurrentKa", "protectionLevelKv", "poles", "type")),
        BoardDeviceDefinition("Barramento", BoardDeviceFamily.DISTRIBUTION, 1, 1,
            listOf("IN", "OUT_1", "OUT_2", "OUT_3", "OUT_4"), listOf("conductor", "ratedCurrentA", "ways")),
        BoardDeviceDefinition("Contator", BoardDeviceFamily.CONTROL, 2, 2,
            listOf("L1", "L2", "L3", "T1", "T2", "T3", "A1", "A2"), listOf("ratedCurrentA", "coilVoltageV", "poles", "utilizationCategory")),
        BoardDeviceDefinition("Relé", BoardDeviceFamily.CONTROL, 2, 2,
            listOf("L1", "L2", "L3", "T1", "T2", "T3"), listOf("adjustmentMinA", "adjustmentMaxA", "tripClass")),
        BoardDeviceDefinition("Personalizado", BoardDeviceFamily.CUSTOM, 1, 2,
            listOf("T1", "T2"), listOf("manufacturer", "model", "ratedCurrentA"))
    )

    fun definition(type: String): BoardDeviceDefinition =
        all.firstOrNull { it.type.equals(type, ignoreCase = true) } ?: all.last()
}

data class BoardEnclosure(
    val widthMm: Int = 400,
    val heightMm: Int = 500,
    val rows: Int = 2,
    val modulesPerRow: Int = 18,
    val hasNeutralBar: Boolean = true,
    val hasProtectiveEarthBar: Boolean = true
) {
    init {
        require(widthMm in 100..2000)
        require(heightMm in 100..2000)
        require(rows in 1..8)
        require(modulesPerRow in 2..72)
    }
}

data class BoardRail(
    val id: String,
    val row: Int,
    val moduleCount: Int,
    val widthMm: Int = moduleCount * 18
) {
    init { require(widthMm in 30..900) }
}

data class BoardComponent(
    val id: Long,
    val type: String,
    val name: String,
    val x: Float,
    val y: Float,
    val moduleWidth: Int = BoardDeviceCatalog.definition(type).widthModules,
    val ratedCurrentA: Double? = null,
    val circuitId: String = "",
    val poles: Int = 1,
    val tripCurve: String = "C",
    val cableSectionMm2: Double? = null,
    /** Parâmetros específicos do fabricante/dispositivo, com unidades no nome da chave. */
    val technicalProperties: Map<String, String> = emptyMap()
) {
    init {
        require(id > 0)
        require(x in 0f..1f && y in 0f..1f)
        require(moduleWidth in 1..12)
        require(poles in 1..4)
    }
}

data class BoardProject(
    val id: String,
    val name: String,
    val updatedAt: Long,
    val enclosure: BoardEnclosure = BoardEnclosure(),
    val rails: List<BoardRail> = (0 until enclosure.rows).map {
        BoardRail("rail-${it + 1}", it, enclosure.modulesPerRow)
    },
    val components: List<BoardComponent> = emptyList(),
    val terminals: List<BoardTerminal> = emptyList(),
    val cables: List<BoardCable> = emptyList(),
    val labels: List<BoardLabel> = emptyList(),
    val circuitTables: List<BoardCircuitTable> = emptyList()
) {
    init {
        require(id.isNotBlank())
        require(name.isNotBlank())
        require(rails.all { it.row in 0 until enclosure.rows && it.moduleCount in 1..72 })
        require(components.map { it.id }.distinct().size == components.size)
        require(terminals.map { it.id }.distinct().size == terminals.size)
        require(cables.map { it.id }.distinct().size == cables.size)
        val componentIds = components.map { it.id.toString() }.toSet()
        val terminalIds = terminals.map { it.id }.toSet()
        require(terminals.all { it.deviceId in componentIds })
        require(cables.all {
            it.fromDeviceId in componentIds && it.toDeviceId in componentIds &&
                it.fromTerminalId in terminalIds && it.toTerminalId in terminalIds
        })
    }
}
