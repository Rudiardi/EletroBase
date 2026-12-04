package com.eletrobase.core

/**
 * Versão do motor de cálculo. Todo cálculo salvo no histórico registra esta versão,
 * permitindo reproduzir resultados antigos.
 */
const val ENGINE_VERSION = "1.2.0"

/**
 * Veredito técnico exibido no cartão de resultado.
 * Diferencia cálculo analítico de veredicto de conformidade.
 */
enum class Verdict(val rotulo: String) {
    ANALITICO("CÁLCULO ANALÍTICO"),
    CONFORME("CONFORME"),
    ATENCAO("ESTIMATIVA / ATENÇÃO"),
    NAO_CONFORME("NÃO CONFORME")
}

/** Erro de entrada/validação. Sempre tem mensagem amigável ao usuário. */
class CalcException(message: String) : Exception(message)

/**
 * Resultado rastreável de um cálculo: valor principal, detalhes,
 * fórmula, premissas, alertas e fonte técnica declarada.
 */
data class CalcOutput(
    val verdict: Verdict,
    val primaryLabel: String,
    val primaryValue: String,
    val details: List<Pair<String, String>>,
    val formula: String,
    val premises: List<String>,
    val alerts: List<String>,
    val source: String
)

/** Especificação de um campo de entrada da ferramenta. */
data class FieldOption(val value: String, val label: String)
data class FieldSpec(
    val key: String,
    val label: String,
    val unit: String,
    val required: Boolean = true,
    val options: List<FieldOption> = emptyList()
)

/**
 * Leitor validado das entradas do usuário. Converte vírgula decimal,
 * rejeita textos e diferencia campos obrigatórios de opcionais.
 */
class Inputs(private val raw: Map<String, String>) {

    fun required(name: String): Double {
        val text = raw[name]?.trim() ?: ""
        if (text.isEmpty()) throw CalcException("Preencha o campo \"$name\".")
        return parse(name, text)
    }

    fun optional(name: String): Double? {
        val text = raw[name]?.trim() ?: ""
        if (text.isEmpty()) return null
        return parse(name, text)
    }

    private fun parse(name: String, text: String): Double {
        val value = text.replace(',', '.').toDoubleOrNull()
            ?: throw CalcException("Valor inválido em \"$name\": \"$text\".")
        if (!value.isFinite()) throw CalcException("Valor não finito em \"$name\".")
        return value
    }
}

/**
 * Definição de uma ferramenta: identificação, campos e função de cálculo.
 * A função recebe [Inputs] validados e devolve [CalcOutput] rastreável.
 */
data class Tool(
    val id: String,
    val title: String,
    val subtitle: String,
    val group: String,
    val fields: List<FieldSpec>,
    val compute: (Inputs) -> CalcOutput
)
