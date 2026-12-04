package com.eletrobase.core

/** Validações comuns de faixa e sinal, com mensagens em português. */
object Validators {

    fun positive(name: String, value: Double): Double {
        if (value <= 0.0) {
            throw CalcException("\"$name\" deve ser maior que zero (recebido: $value).")
        }
        return value
    }

    fun fraction01(name: String, value: Double): Double {
        if (value <= 0.0 || value >= 1.0) {
            throw CalcException("\"$name\" deve estar entre 0 e 1 (recebido: $value).")
        }
        return value
    }

    fun inRange(name: String, value: Double, min: Double, max: Double): Double {
        if (value < min || value > max) {
            throw CalcException("\"$name\" deve estar entre $min e $max (recebido: $value).")
        }
        return value
    }
}
