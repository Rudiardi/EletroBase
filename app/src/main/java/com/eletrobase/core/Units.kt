package com.eletrobase.core

import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

/**
 * Sistema de unidades: conversões explícitas de potência e seção de condutores.
 *
 * Fatores declarados:
 * - 1 CV = 735,499 W; 1 HP = 745,699872 W (fatores usuais de potência mecânica);
 * - 1 kcmil = 0,5067 mm²;
 * - série AWG pela progressão geométrica d(n) = 0,127 mm × 92^((36−n)/39).
 */
object Units {

    const val W_PER_CV = 735.499
    const val W_PER_HP = 745.699872
    const val MM2_PER_KCMIL = 0.5067

    fun cvToKw(cv: Double): Double = cv * W_PER_CV / 1000.0
    fun kwToCv(kw: Double): Double = kw * 1000.0 / W_PER_CV
    fun hpToKw(hp: Double): Double = hp * W_PER_HP / 1000.0
    fun kwToHp(kw: Double): Double = kw * 1000.0 / W_PER_HP

    fun kcmilToMm2(kcmil: Double): Double = kcmil * MM2_PER_KCMIL
    fun mm2ToKcmil(mm2: Double): Double = mm2 / MM2_PER_KCMIL

    private const val AWG_MIN_DIAMETER_MM = 0.127
    private const val AWG_RATIO = 92.0

    /** Área em mm² para um valor contínuo de bitola AWG (valores negativos indicam tamanhos aught, como 1/0, 2/0 e 3/0). */
    fun awgToMm2(awg: Double): Double {
        val d = AWG_MIN_DIAMETER_MM * AWG_RATIO.pow((36.0 - awg) / 39.0)
        return PI / 4.0 * d * d
    }

    /** Bitola AWG contínua equivalente a uma área em mm². */
    fun mm2ToAwg(mm2: Double): Double {
        if (mm2 <= 0.0) throw CalcException("A seção deve ser maior que zero (recebido: $mm2 mm²).")
        val d = sqrt(4.0 * mm2 / PI)
        return 36.0 - 39.0 * (ln(d / AWG_MIN_DIAMETER_MM) / ln(AWG_RATIO))
    }
}
