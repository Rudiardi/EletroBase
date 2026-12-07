package com.eletrobase.data

import kotlin.math.sqrt

/** Carga elétrica conectável ao circuito. Potência ativa em watts. */
data class BoardLoad(
    val id: String,
    val number: Int,
    val name: String,
    val activePowerW: Double,
    val voltageV: Double,
    val phases: Int = 1,
    val powerFactor: Double = 0.92,
    val efficiency: Double = 1.0,
    val demandFactor: Double = 1.0,
    val circuitId: String,
    val terminalId: String
) {
    init {
        require(id.isNotBlank() && name.isNotBlank() && circuitId.isNotBlank() && terminalId.isNotBlank())
        require(number > 0 && activePowerW >= 0.0 && voltageV > 0.0)
        require(phases == 1 || phases == 2 || phases == 3)
        require(powerFactor in 0.01..1.0 && efficiency in 0.01..1.0 && demandFactor in 0.0..1.0)
    }

    fun designCurrentA(): Double {
        val denominator = if (phases == 3) sqrt(3.0) * voltageV * powerFactor * efficiency
            else voltageV * powerFactor * efficiency
        return activePowerW * demandFactor / denominator
    }
}

enum class BoardCheckStatus { OK, WARNING, FAIL, INCONCLUSIVE }

data class BoardCircuitDesign(
    val circuitId: String,
    val loads: List<BoardLoad>,
    val conductorAmpacityA: Double?,
    val breakerRatedCurrentA: Double?,
    val busbarRatedCurrentA: Double? = null,
    val breakerCurve: String? = null
)

data class BoardCheck(
    val item: String,
    val status: BoardCheckStatus,
    val measured: String,
    val criterion: String,
    val explanation: String
)

data class BoardCircuitAnalysis(
    val circuitId: String,
    val designCurrentA: Double,
    val checks: List<BoardCheck>
) {
    val overallStatus: BoardCheckStatus
        get() = when {
            checks.any { it.status == BoardCheckStatus.FAIL } -> BoardCheckStatus.FAIL
            checks.any { it.status == BoardCheckStatus.INCONCLUSIVE } -> BoardCheckStatus.INCONCLUSIVE
            checks.any { it.status == BoardCheckStatus.WARNING } -> BoardCheckStatus.WARNING
            else -> BoardCheckStatus.OK
        }
}

/**
 * Pré-análise em regime permanente. Não substitui dimensionamento normativo completo,
 * curvas tempo-corrente, curto-circuito ou coordenação seletiva.
 */
object BoardLoadAnalyzer {
    fun analyze(circuit: BoardCircuitDesign): BoardCircuitAnalysis {
        require(circuit.circuitId.isNotBlank())
        val current = circuit.loads.filter { it.circuitId == circuit.circuitId }.sumOf { it.designCurrentA() }
        val checks = listOf(
            capacityCheck("Condutor", current, circuit.conductorAmpacityA,
                "Capacidade de condução informada (Iz)", "Compare a corrente de projeto com Iz já corrigida por método de instalação, temperatura e agrupamento."),
            breakerCheck(current, circuit.breakerRatedCurrentA),
            capacityCheck("Barramento", current, circuit.busbarRatedCurrentA,
                "Corrente nominal informada do barramento", "Verificação simplificada da corrente permanente no barramento; conferir distribuição por fase e dados do fabricante.")
        )
        return BoardCircuitAnalysis(circuit.circuitId, current, checks)
    }

    private fun capacityCheck(item: String, current: Double, capacity: Double?, criterion: String, explanation: String): BoardCheck {
        if (capacity == null || capacity <= 0.0) return BoardCheck(item, BoardCheckStatus.INCONCLUSIVE,
            "%.2f A".format(current), criterion, "Informe $criterion para concluir. $explanation")
        return BoardCheck(item, if (current <= capacity) BoardCheckStatus.OK else BoardCheckStatus.FAIL,
            "%.2f A".format(current), "%.2f A".format(capacity),
            if (current <= capacity) "Corrente de projeto não supera o limite informado." else "Corrente de projeto supera o limite informado. $explanation")
    }

    private fun breakerCheck(current: Double, rated: Double?): BoardCheck {
        if (rated == null || rated <= 0.0) return BoardCheck("Disjuntor", BoardCheckStatus.INCONCLUSIVE,
            "%.2f A".format(current), "Corrente nominal e curva", "Informe In e curva do dispositivo. A checagem In ≥ Ib, isoladamente, não valida proteção contra sobrecarga nem curto-circuito.")
        return BoardCheck("Disjuntor", if (current <= rated) BoardCheckStatus.OK else BoardCheckStatus.FAIL,
            "%.2f A".format(current), "%.2f A".format(rated),
            if (current <= rated) "Ib não supera In. Ainda é necessário verificar curva, capacidade de interrupção, Iz e coordenação." else "Ib supera In; revise o dispositivo e o circuito.")
    }
}
