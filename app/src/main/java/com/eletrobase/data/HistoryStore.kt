package com.eletrobase.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Registro imutável de um cálculo salvo no histórico local. */
data class CalcRecord(
    val id: Long,
    val timestamp: Long,
    val toolId: String,
    val toolTitle: String,
    val inputsSummary: String,
    val resultSummary: String
)

/**
 * Persistência local do histórico em JSON (filesDir/history.json).
 * Armazenamento 100% offline, no próprio aparelho; o usuário pode apagar tudo.
 */
class HistoryStore(private val context: Context) {

    private fun file(): File = File(context.filesDir, FILE_NAME)

    fun load(): MutableList<CalcRecord> {
        val records = mutableListOf<CalcRecord>()
        val f = file()
        if (!f.exists()) return records
        try {
            val array = JSONArray(f.readText())
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                records.add(
                    CalcRecord(
                        id = o.getLong("id"),
                        timestamp = o.getLong("timestamp"),
                        toolId = o.getString("toolId"),
                        toolTitle = o.getString("toolTitle"),
                        inputsSummary = o.getString("inputsSummary"),
                        resultSummary = o.getString("resultSummary")
                    )
                )
            }
        } catch (_: Exception) {
            // Arquivo ilegível/corrompido: começa um histórico novo em vez de falhar.
        }
        return records
    }

    fun append(record: CalcRecord) {
        val records = load()
        records.add(record)
        val array = JSONArray()
        records.forEach {
            array.put(
                JSONObject()
                    .put("id", it.id)
                    .put("timestamp", it.timestamp)
                    .put("toolId", it.toolId)
                    .put("toolTitle", it.toolTitle)
                    .put("inputsSummary", it.inputsSummary)
                    .put("resultSummary", it.resultSummary)
            )
        }
        file().writeText(array.toString())
    }

    fun clear() {
        file().delete()
    }

    companion object {
        private const val FILE_NAME = "history.json"
    }
}
