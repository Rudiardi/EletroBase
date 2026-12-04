package com.eletrobase.core

import kotlin.math.sqrt

/**
 * Pré-dimensionamento rastreável. Não seleciona automaticamente um elo:
 * a corrente nominal e os pontos de inrush não substituem as curvas TCC.
 */
object FuseLinkSizing {
    val familyOptions = listOf(
        FieldOption("H", "Tipo H"),
        FieldOption("K", "Tipo K"),
        FieldOption("T", "Tipo T")
    )

    val currentOptions = listOf(1, 2, 3, 5, 6, 8, 10, 12, 15, 20, 25, 30, 40, 50, 65, 80, 100, 140, 200)
        .map { FieldOption(it.toString(), "$it A") }

    private val currentsByFamily = mapOf(
        "H" to setOf(1, 2, 3, 5, 8),
        "K" to setOf(1, 2, 3, 5, 6, 8, 10, 12, 15, 20, 25, 30, 40, 50, 65, 80, 100, 140, 200),
        "T" to setOf(6, 8, 10, 12, 15, 20, 25, 30, 40, 50, 65, 80, 100, 140, 200)
    )

    fun calculate(x: Inputs): CalcOutput {
        val system = x.required("system")
        if (system != 1.0 && system != 3.0) {
            throw CalcException("Sistema deve ser 1 (monofásico) ou 3 (trifásico).")
        }
        val ratingKva = Validators.positive("Potência nominal", x.required("rating"))
        val primaryVoltage = Validators.positive("Tensão primária", x.required("primary"))
        val secondaryVoltage = Validators.positive("Tensão secundária", x.required("secondary"))
        val impedance = Validators.inRange("Impedância percentual", x.required("impedance"), 0.01, 100.0)
        val family = x.required("family").toIntOrNull()?.let { it.toString() }
            ?: x.required("family").toIntOrNull()?.toString()
        val familyCode = x.required("family").toString()
        if (familyCode !in currentsByFamily.keys) throw CalcException("Selecione um elo tipo H, K ou T.")
        val linkCurrentValue = Validators.positive("Corrente nominal do elo", x.required("link"))
        if (linkCurrentValue % 1.0 != 0.0) throw CalcException("A corrente nominal do elo deve ser inteira.")
        val linkCurrent = linkCurrentValue.toInt()
        if (linkCurrent !in currentsByFamily.getValue(familyCode)) {
            throw CalcException("A corrente selecionada não consta no catálogo comercial do tipo $familyCode.")
        }

        val phaseFactor = if (system == 1.0) 1.0 else sqrt(3.0)
        val apparentPower = ratingKva * 1000.0
        val primaryCurrent = apparentPower / (phaseFactor * primaryVoltage)
        val secondaryCurrent = apparentPower / (phaseFactor * secondaryVoltage)
        val secondaryFault = secondaryCurrent * 100.0 / impedance
        val primaryFault = primaryCurrent * 100.0 / impedance
        val inrushAt100ms = 12.0 * primaryCurrent
        val inrushAt10ms = 25.0 * primaryCurrent
        val linkToLoadRatio = linkCurrent / primaryCurrent
        val locale = java.util.Locale("pt", "BR")
        fun fmt(value: Double) = String.format(locale, "%.3f", value)
        val loadCheck = if (linkCurrentValue >= primaryCurrent) {
            "Elo informado acima da corrente nominal calculada do transformador"
        } else {
            "ALERTA: elo informado abaixo da corrente nominal calculada do transformador"
        }

        return CalcOutput(
            verdict = Verdict.ATENCAO,
            primaryLabel = "Corrente nominal primária do transformador",
            primaryValue = fmt(primaryCurrent) + " A",
            details = listOf(
                "Corrente nominal secundária" to (fmt(secondaryCurrent) + " A"),
                "Família do elo informada" to "Tipo $familyCode",
                "Corrente nominal do elo informada" to "$linkCurrent A",
                "Relação elo / corrente primária" to (fmt(linkToLoadRatio) + " ×"),
                "Curto-circuito secundário estimado" to (fmt(secondaryFault) + " A"),
                "Curto-circuito referido ao primário" to (fmt(primaryFault) + " A"),
                "Ponto de inrush de referência (100 ms)" to (fmt(inrushAt100ms) + " A",
                "Ponto de inrush de referência (10 ms)" to (fmt(inrushAt10ms) + " A"
            ),
            formula = "Ip = S / (k × Vp); Is = S / (k × Vs); Icc ≈ In × 100 / Z%",
            premises = listOf(
                loadCheck,
                "Pontos de 12 × In em 100 ms e 25 × In em 10 ms são referências usuais de triagem, não substituem a corrente de magnetização real do fabricante.",
                "A estimativa de curto-circuito considera impedância percentual de placa e fonte primária ideal; não inclui impedância da rede, cabos ou conexões.",
                "A indicação não é uma aprovação nem uma recomendação automática do elo."
            ),
            alerts = listOf(
                "ALERTA: compare a curva de mínima fusão do elo com os pontos de energização e a curva de suportabilidade/dano do transformador.",
                "ALERTA: confira a curva de interrupção total, coordenação com proteções a jusante e a montante, carga de emergência e capacidade de interrupção do conjunto chave-fusível.",
                "ALERTA: elos H, K e T têm características tempo-corrente diferentes; não escolha apenas pela relação entre corrente nominal do elo e corrente do transformador."
            ),
            source = "Pré-dimensionamento elétrico. A seleção final depende das curvas tempo-corrente do fabricante, dados do transformador e critérios da concessionária/projeto."
        )
    }
}
