package com.eletrobase.core

import kotlin.math.PI
import kotlin.math.sqrt

data class ConduitCableEntry(val quantity: Int, val outsideDiameterMm: Double)

data class ConduitOccupancyResult(
    val cableCount: Int,
    val occupiedAreaMm2: Double,
    val conduitAreaMm2: Double,
    val occupancyPercent: Double,
    val maximumOccupancyPercent: Double,
    val minimumInternalDiameterMm: Double,
    val fits: Boolean
)

object ConduitOccupancyCalculator {
    // Diâmetro mínimo de passagem (gabarito) para eletroduto rígido roscável.
    // Referência dimensional conservadora; confirmar fabricante e classe do produto.
    private val minimumPassageByDn = mapOf(
        20 to 15.3, 25 to 20.2, 32 to 26.4, 40 to 34.8, 50 to 40.0,
        60 to 51.4, 75 to 65.7, 85 to 78.0, 110 to 101.1
    )

    fun minimumInternalDiameter(dnMm: Int): Double =
        minimumPassageByDn[dnMm] ?: throw CalcException("Diâmetro nominal não disponível na tabela de referência.")

    fun calculate(cables: List<ConduitCableEntry>, internalDiameterMm: Double): ConduitOccupancyResult {
        if (cables.isEmpty()) throw CalcException("Adicione pelo menos um tipo de cabo.")
        if (!internalDiameterMm.isFinite() || internalDiameterMm <= 0.0) {
            throw CalcException("O diâmetro interno útil deve ser maior que zero.")
        }
        cables.forEachIndexed { index, cable ->
            if (cable.quantity <= 0) throw CalcException("A quantidade do cabo ${index + 1} deve ser maior que zero.")
            if (!cable.outsideDiameterMm.isFinite() || cable.outsideDiameterMm <= 0.0) {
                throw CalcException("O diâmetro externo do cabo ${index + 1} deve ser maior que zero.")
            }
            if (cable.outsideDiameterMm >= internalDiameterMm) {
                throw CalcException("O diâmetro externo do cabo ${index + 1} deve ser menor que o diâmetro interno do eletroduto.")
            }
        }
        val count = cables.sumOf { it.quantity }
        val occupiedArea = cables.sumOf { it.quantity * PI * it.outsideDiameterMm * it.outsideDiameterMm / 4.0 }
        val conduitArea = PI * internalDiameterMm * internalDiameterMm / 4.0
        val limit = when (count) {
            1 -> 53.0
            2 -> 31.0
            else -> 40.0
        }
        val occupancy = occupiedArea / conduitArea * 100.0
        val minimumDiameter = sqrt(4.0 * occupiedArea / (PI * (limit / 100.0)))
        return ConduitOccupancyResult(
            cableCount = count,
            occupiedAreaMm2 = occupiedArea,
            conduitAreaMm2 = conduitArea,
            occupancyPercent = occupancy,
            maximumOccupancyPercent = limit,
            minimumInternalDiameterMm = minimumDiameter,
            fits = occupancy <= limit
        )
    }

    fun toCalcOutput(result: ConduitOccupancyResult): CalcOutput {
        val fmt = { value: Double -> String.format(java.util.Locale("pt", "BR"), "%.2f", value) }
        return CalcOutput(
            verdict = if (result.fits) Verdict.CONFORME else Verdict.NAO_CONFORME,
            primaryLabel = "Taxa de ocupação",
            primaryValue = fmt(result.occupancyPercent) + " %",
            details = listOf(
                "Quantidade total de cabos" to result.cableCount.toString(),
                "Área ocupada pelos cabos" to fmt(result.occupiedAreaMm2) + " mm²",
                "Área interna útil do eletroduto" to fmt(result.conduitAreaMm2) + " mm²",
                "Limite aplicável" to fmt(result.maximumOccupancyPercent) + " %",
                "Diâmetro interno mínimo calculado" to fmt(result.minimumInternalDiameterMm) + " mm"
            ),
            formula = "TO = (Σ [qtd × π × Dext² / 4] / [π × Dint² / 4]) × 100",
            premises = listOf(
                "Limite de ocupação conforme quantidade total: 53% (1 cabo), 31% (2 cabos) ou 40% (3 ou mais).",
                "Dext deve ser o diâmetro externo real do cabo, incluindo isolação/cobertura.",
                "Dint adotado é o diâmetro mínimo de passagem de referência para PVC rígido roscável; confirme a família e o fabricante."
            ),
            alerts = listOf(
                "ALERTA: diâmetros externos variam conforme fabricante, isolação e construção do cabo.",
                "ALERTA: a tabela usa passagem mínima de referência; confirme o modelo, classe e dimensões do fabricante, especialmente em eletrodutos flexíveis, metálicos ou PEAD.",
                "ALERTA: verifique também comprimento, curvas, facilidade de enfiação e demais requisitos da instalação."
            ),
            source = "Critério de taxa de ocupação da ABNT NBR 5410:2004, item 6.2.11.1.6. Ferramenta de apoio; não substitui o projeto nem a consulta à norma vigente."
        )
    }
}
