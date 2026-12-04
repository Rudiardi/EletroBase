package com.eletrobase.core

import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Sistema de unidades: conversões explícitas de potência e seção de condutores.
 *
 * Fatores declarados:
 * - 1 CV = 735,499 W; 1 HP = 745,699872 W;
 * - 1 kcmil = 0,5067 mm²;
 * - série AWG pela progressão geométrica d(n) = 0,127 mm × 92^((36−n)/39).
 */
object Units {

    const val W_PER_CV = 735.499
    const val W_PER_HP = 745.699872
    const val MM2_PER_KCMIL = 0.5067

    fun cvToKw(cv: Double): Double = finite(cv, "CV") * W_PER_CV / 1000.0
    fun kwToCv(kw: Double): Double = finite(kw, "kW") * 1000.0 / W_PER_CV
    fun hpToKw(hp: Double): Double = finite(hp, "HP") * W_PER_HP / 1000.0
    fun kwToHp(kw: Double): Double = finite(kw, "kW") * 1000.0 / W_PER_HP

    fun kcmilToMm2(kcmil: Double): Double = finite(kcmil, "kcmil") * MM2_PER_KCMIL
    fun mm2ToKcmil(mm2: Double): Double = finite(mm2, "mm²") / MM2_PER_KCMIL

    private const val AWG_MIN_DIAMETER_MM = 0.127
    private const val AWG_RATIO = 92.0

    /** Área em mm² para um valor contínuo de bitola AWG; valores negativos representam tamanhos aught (1/0, 2/0, 3/0 e 4/0). */
    fun awgToMm2(awg: Double): Double {
        finite(awg, "AWG")
        val d = AWG_MIN_DIAMETER_MM * AWG_RATIO.pow((36.0 - awg) / 39.0)
        return PI / 4.0 * d * d
    }

    /** Bitola AWG contínua equivalente a uma área em mm² positiva. */
    fun mm2ToAwg(mm2: Double): Double {
        finite(mm2, "mm²")
        if (mm2 <= 0.0) throw CalcException("A seção deve ser maior que zero (recebido: $mm2 mm²).")
        val d = sqrt(4.0 * mm2 / PI)
        return 36.0 - 39.0 * (ln(d / AWG_MIN_DIAMETER_MM) / ln(AWG_RATIO))
    }

    private fun finite(value: Double, name: String): Double {
        if (!value.isFinite()) throw CalcException("O valor de $name deve ser finito.")
        return value
    }
}
