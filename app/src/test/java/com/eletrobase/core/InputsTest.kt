package com.eletrobase.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class InputsTest {

    @Test
    fun campoObrigatorioAusenteLancaExcecao() {
        assertThrows(CalcException::class.java) { Inputs(mapOf()).required("U") }
    }

    @Test
    fun aceitaVirgulaDecimal() {
        assertEquals(3.5, Inputs(mapOf("U" to "3,5")).required("U"), 1e-12)
    }

    @Test
    fun rejeitaTexto() {
        assertThrows(CalcException::class.java) { Inputs(mapOf("U" to "abc")).required("U") }
    }

    @Test
    fun opcionalVazioRetornaNull() {
        assertNull(Inputs(mapOf()).optional("U"))
        assertEquals(2.0, Inputs(mapOf("U" to "2")).optional("U")!!, 1e-12)
    }
}
