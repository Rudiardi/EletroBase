package com.eletrobase.core

import org.junit.Assert.assertEquals
import org.junit.Test

class UnitsTest {

    @Test
    fun conversoesPotencia() {
        assertEquals(7.35499, Units.cvToKw(10.0), 1e-6)
        assertEquals(10.0, Units.kwToCv(7.35499), 1e-6)
        assertEquals(7.45699872, Units.hpToKw(10.0), 1e-6)
        assertEquals(10.0, Units.kwToHp(7.45699872), 1e-6)
    }

    @Test
    fun conversoesSecaoKcmil() {
        assertEquals(126.675, Units.kcmilToMm2(250.0), 1e-2)
        assertEquals(250.0, Units.mm2ToKcmil(126.675), 1e-2)
    }

    @Test
    fun serieAwg() {
        assertEquals(5.2622, Units.awgToMm2(10.0), 1e-3)
        // A fórmula AWG contínua aplicada a -3 (4/0) resulta em 107,2193 mm².
        assertEquals(107.2193, Units.awgToMm2(-3.0), 1e-2)
        assertEquals(10.0, Units.mm2ToAwg(5.2622), 1e-3)
    }

    @Test
    fun secaoInvalidaLancaExcecao() {
        org.junit.Assert.assertThrows(CalcException::class.java) { Units.mm2ToAwg(0.0) }
    }
}
