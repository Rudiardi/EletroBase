package com.eletrobase.data

data class BoardPoint(val x: Float, val y: Float) {
    init { require(x in 0f..1f && y in 0f..1f) }
}
enum class TerminalSide { TOP, BOTTOM, LEFT, RIGHT }
enum class ConductorRole { PHASE, NEUTRAL, PROTECTIVE_EARTH, RETURN, CONTROL, OTHER }
data class BoardTerminal(
    val id: String, val deviceId: String, val name: String,
    val role: ConductorRole, val side: TerminalSide, val position: BoardPoint, val poleIndex: Int = 1
) {
    init { require(id.isNotBlank() && deviceId.isNotBlank() && name.isNotBlank()); require(poleIndex in 1..4) }
}
enum class ConductorColor(val hex: Long, val label: String) {
    LIGHT_BLUE(0xFF40B8E8, "Azul-claro / neutro"), GREEN_YELLOW(0xFF58A64B, "Verde-amarelo / PE"),
    BLACK(0xFF252525, "Preto"), RED(0xFFE53935, "Vermelho"), WHITE(0xFFF4F4F4, "Branco"),
    GRAY(0xFF858B91, "Cinza"), BROWN(0xFF795548, "Marrom"), ORANGE(0xFFFF9800, "Laranja")
}
enum class CableRoutingMode { ORTHOGONAL_AUTO, STEP_BY_STEP, MANUAL }
data class BoardCable(
    val id: String, val fromDeviceId: String, val fromTerminalId: String,
    val toDeviceId: String, val toTerminalId: String, val color: ConductorColor, val gaugeMm2: Double,
    val waypoints: List<BoardPoint> = emptyList(),
    val routingMode: CableRoutingMode = CableRoutingMode.ORTHOGONAL_AUTO,
    val showGaugeLabel: Boolean = true
) {
    init {
        require(id.isNotBlank() && fromDeviceId.isNotBlank() && toDeviceId.isNotBlank())
        require(fromTerminalId.isNotBlank() && toTerminalId.isNotBlank())
        require(fromTerminalId != toTerminalId || fromDeviceId != toDeviceId)
        require(gaugeMm2 in listOf(0.75, 1.0, 1.5, 2.5, 4.0, 6.0, 10.0, 16.0, 25.0, 35.0, 50.0, 70.0, 95.0, 120.0, 150.0, 185.0, 240.0))
    }
    fun renderedStrokeDp(): Float = (1.2 + kotlin.math.sqrt(gaugeMm2) * 0.9).coerceIn(1.8, 9.0).toFloat()
}
data class BoardLabel(
    val id: String, val text: String, val position: BoardPoint,
    val textSizeSp: Float = 12f, val colorHex: Long = 0xFF252525
) { init { require(id.isNotBlank() && text.isNotBlank() && textSizeSp in 6f..72f) } }
data class BoardCircuitRow(
    val circuitNumber: String, val description: String, val breaker: String, val cableSectionMm2: Double
) { init { require(circuitNumber.isNotBlank()); require(cableSectionMm2 > 0.0) } }
data class BoardCircuitTable(val id: String, val position: BoardPoint, val rows: List<BoardCircuitRow>) {
    init { require(id.isNotBlank()) }
}
object BoardTerminalFactory {
    fun forComponent(component: BoardComponent): List<BoardTerminal> {
        val poles = component.poles.coerceIn(1, 4)
        val id = component.id.toString()
        val roles = listOf(ConductorRole.PHASE, ConductorRole.PHASE, ConductorRole.PHASE, ConductorRole.NEUTRAL)
        return buildList {
            repeat(poles) { pole ->
                val x = (pole + 1f) / (poles + 1f)
                add(BoardTerminal("$id-p${pole + 1}-in", id, "Entrada ${pole + 1}", roles[pole], TerminalSide.TOP, BoardPoint(x, 0f), pole + 1))
                add(BoardTerminal("$id-p${pole + 1}-out", id, "Saída ${pole + 1}", roles[pole], TerminalSide.BOTTOM, BoardPoint(x, 1f), pole + 1))
            }
        }
    }
}


/** Barramento é um nó de distribuição (hub), não um dispositivo de proteção. */
data class BoardBusbarHub(
    val id: String,
    val name: String,
    val role: ConductorRole,
    val ratedCurrentA: Double,
    val connectionCount: Int,
    val position: BoardPoint
) {
    init {
        require(id.isNotBlank() && name.isNotBlank())
        require(role == ConductorRole.PHASE || role == ConductorRole.NEUTRAL || role == ConductorRole.PROTECTIVE_EARTH)
        require(ratedCurrentA > 0.0 && connectionCount in 2..64)
    }

    fun terminals(): List<BoardTerminal> = (0 until connectionCount).map { index ->
        BoardTerminal(
            id = "${'$'}id-t${'$'}{index + 1}", deviceId = id,
            name = "Derivação ${'$'}{index + 1}", role = role,
            side = TerminalSide.TOP,
            position = BoardPoint((index + 1f) / (connectionCount + 1f), 0.5f)
        )
    }
}
