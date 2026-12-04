package com.eletrobase.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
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
        assertEquals(5.2611549545, Units.awgToMm2(10.0), 1e-9)
        assertEquals(107.219302577, Units.awgToMm2(-3.0), 1e-9)
        assertEquals(10.0, Units.mm2ToAwg(Units.awgToMm2(10.0)), 1e-10)
        assertEquals(-3.0, Units.mm2ToAwg(Units.awgToMm2(-3.0)), 1e-10)
    }

    @Test
    fun awgRejeitaValoresNaoFinitos() {
        assertThrows(CalcException::class.java) { Units.awgToMm2(Double.NaN) }
        assertThrows(CalcException::class.java) { Units.awgToMm2(Double.POSITIVE_INFINITY) }
        assertThrows(CalcException::class.java) { Units.mm2ToAwg(Double.NaN) }
        assertThrows(CalcException::class.java) { Units.mm2ToAwg(Double.POSITIVE_INFINITY) }
    }

    @Test
    fun conversoesRejeitamValoresNaoFinitos() {
        assertThrows(CalcException::class.java) { Units.cvToKw(Double.NaN) }
        assertThrows(CalcException::class.java) { Units.mm2ToKcmil(Double.POSITIVE_INFINITY) }
    }

    @Test
    fun secaoInvalidaLancaExcecao() {
        assertThrows(CalcException::class.java) { Units.mm2ToAwg(0.0) }
        assertThrows(CalcException::class.java) { Units.mm2ToAwg(-1.0) }
    }
}
