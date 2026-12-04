package com.eletrobase.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ValidatorsTest {

    @Test
    fun positivoAceitaPositivo() {
        assertEquals(5.0, Validators.positive("U", 5.0), 1e-12)
    }

    @Test
    fun positivoRejeitaZeroENegativo() {
        assertThrows(CalcException::class.java) { Validators.positive("U", 0.0) }
        assertThrows(CalcException::class.java) { Validators.positive("U", -1.0) }
    }

    @Test
    fun fracaoRejeitaLimites() {
        assertThrows(CalcException::class.java) { Validators.fraction01("fp", 0.0) }
        assertThrows(CalcException::class.java) { Validators.fraction01("fp", 1.0) }
        assertThrows(CalcException::class.java) { Validators.fraction01("fp", 1.5) }
    }

    @Test
    fun faixaFunciona() {
        assertEquals(50.0, Validators.inRange("I", 50.0, 10.0, 100.0), 1e-12)
        assertThrows(CalcException::class.java) { Validators.inRange("I", 5.0, 10.0, 100.0) }
    }

    @Test
    fun rejeitaValoresNaoFinitos() {
        assertThrows(CalcException::class.java) { Validators.positive("U", Double.NaN) }
        assertThrows(CalcException::class.java) { Validators.fraction01("fp", Double.POSITIVE_INFINITY) }
        assertThrows(CalcException::class.java) { Validators.inRange("I", Double.NaN, 0.0, 10.0) }
    }

    @Test
    fun rejeitaFaixaInvertidaOuNaoFinita() {
        assertThrows(CalcException::class.java) { Validators.inRange("I", 5.0, 10.0, 0.0) }
        assertThrows(CalcException::class.java) { Validators.inRange("I", 5.0, 0.0, Double.POSITIVE_INFINITY) }
    }
}
