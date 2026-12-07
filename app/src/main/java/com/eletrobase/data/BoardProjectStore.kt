package com.eletrobase.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Repositório offline de múltiplos projetos. Migra automaticamente o quadro
 * legado salvo em SharedPreferences, sem descartar os componentes existentes.
 */
class BoardProjectStore(private val context: Context) {
    private val file = File(context.filesDir, FILE_NAME)

    @Synchronized
    fun loadAll(): List<BoardProject> {
        if (!file.exists()) return migrateLegacyProject()
        return runCatching {
            val array = JSONArray(file.readText())
            (0 until array.length()).map { decodeProject(array.getJSONObject(it)) }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun save(project: BoardProject) {
        val projects = loadAll().filterNot { it.id == project.id } + project
        writeAll(projects.sortedByDescending { it.updatedAt })
    }

    @Synchronized
    fun delete(projectId: String) {
        writeAll(loadAll().filterNot { it.id == projectId })
    }

    private fun migrateLegacyProject(): List<BoardProject> {
        val prefs = context.getSharedPreferences("board_editor", Context.MODE_PRIVATE)
        val raw = prefs.getString("board_parts", null) ?: return emptyList()
        val migrated = runCatching {
            val old = JSONArray(raw)
            val parts = (0 until old.length()).map { i ->
                val o = old.getJSONObject(i)
                val type = o.optString("type", "Disjuntor")
                BoardComponent(
                    id = o.optLong("id", i.toLong() + 1L).coerceAtLeast(1L),
                    type = type,
                    name = o.optString("name", type),
                    x = o.optDouble("x", 0.08).toFloat().coerceIn(0f, 1f),
                    y = o.optDouble("y", 0.22).toFloat().coerceIn(0f, 1f),
                    ratedCurrentA = o.optString("rating", "").replace(',', '.').toDoubleOrNull(),
                    circuitId = o.optString("circuit", ""),
                    poles = o.optString("poles", "1P").filter { it.isDigit() }.toIntOrNull()?.coerceIn(1, 4) ?: 1,
                    tripCurve = o.optString("curve", "C"),
                    cableSectionMm2 = o.optString("cable", "").replace("mm²", "").trim().replace(',', '.').toDoubleOrNull()
                )
            }
            val project = BoardProject(
                id = "legacy-${System.currentTimeMillis()}",
                name = prefs.getString("board_name", "Quadro migrado") ?: "Quadro migrado",
                updatedAt = System.currentTimeMillis(),
                components = parts
            )
            writeAll(listOf(project))
            listOf(project)
        }.getOrDefault(emptyList())
        return migrated
    }

    private fun writeAll(projects: List<BoardProject>) {
        val array = JSONArray()
        projects.forEach { p ->
            val rails = JSONArray()
            p.rails.forEach { rails.put(JSONObject().put("id", it.id).put("row", it.row).put("moduleCount", it.moduleCount)) }
            val components = JSONArray()
            p.components.forEach { c ->
                val props = JSONObject()
                c.technicalProperties.forEach { (key, value) -> props.put(key, value) }
                components.put(JSONObject()
                    .put("id", c.id).put("type", c.type).put("name", c.name)
                    .put("x", c.x.toDouble()).put("y", c.y.toDouble())
                    .put("moduleWidth", c.moduleWidth)
                    .put("ratedCurrentA", c.ratedCurrentA ?: JSONObject.NULL)
                    .put("circuitId", c.circuitId).put("poles", c.poles)
                    .put("tripCurve", c.tripCurve)
                    .put("cableSectionMm2", c.cableSectionMm2 ?: JSONObject.NULL)
                    .put("technicalProperties", props))
            }
            array.put(JSONObject()
                .put("id", p.id).put("name", p.name).put("updatedAt", p.updatedAt)
                .put("enclosure", JSONObject()
                    .put("widthMm", p.enclosure.widthMm).put("heightMm", p.enclosure.heightMm)
                    .put("rows", p.enclosure.rows).put("modulesPerRow", p.enclosure.modulesPerRow)
                    .put("hasNeutralBar", p.enclosure.hasNeutralBar)
                    .put("hasProtectiveEarthBar", p.enclosure.hasProtectiveEarthBar))
                .put("rails", rails).put("components", components))
        }
        val temp = File(context.filesDir, "$FILE_NAME.tmp")
        temp.writeText(array.toString())
        if (file.exists()) file.delete()
        check(temp.renameTo(file)) { "Não foi possível salvar os projetos de quadros." }
    }

    private fun decodeProject(o: JSONObject): BoardProject {
        val e = o.optJSONObject("enclosure") ?: JSONObject()
        val enclosure = BoardEnclosure(
            e.optInt("widthMm", 400), e.optInt("heightMm", 500),
            e.optInt("rows", 2), e.optInt("modulesPerRow", 18),
            e.optBoolean("hasNeutralBar", true), e.optBoolean("hasProtectiveEarthBar", true)
        )
        val railArray = o.optJSONArray("rails") ?: JSONArray()
        val rails = (0 until railArray.length()).map { i ->
            val r = railArray.getJSONObject(i)
            BoardRail(r.optString("id", "rail-${i + 1}"), r.optInt("row", i), r.optInt("moduleCount", enclosure.modulesPerRow))
        }.ifEmpty { (0 until enclosure.rows).map { BoardRail("rail-${it + 1}", it, enclosure.modulesPerRow) } }
        val componentArray = o.optJSONArray("components") ?: JSONArray()
        val components = (0 until componentArray.length()).map { i ->
            val c = componentArray.getJSONObject(i)
            val propsJson = c.optJSONObject("technicalProperties") ?: JSONObject()
            val props = propsJson.keys().asSequence().associateWith { propsJson.optString(it) }
            BoardComponent(
                c.optLong("id", i.toLong() + 1L), c.optString("type", "Personalizado"),
                c.optString("name", "Componente"), c.optDouble("x", 0.08).toFloat().coerceIn(0f, 1f),
                c.optDouble("y", 0.22).toFloat().coerceIn(0f, 1f), c.optInt("moduleWidth", BoardDeviceCatalog.definition(c.optString("type")).widthModules),
                c.optDouble("ratedCurrentA", Double.NaN).takeIf { it.isFinite() },
                c.optString("circuitId", ""), c.optInt("poles", 1).coerceIn(1, 4),
                c.optString("tripCurve", "C"),
                c.optDouble("cableSectionMm2", Double.NaN).takeIf { it.isFinite() }, props
            )
        }
        return BoardProject(o.getString("id"), o.optString("name", "Quadro"), o.optLong("updatedAt"), enclosure, rails, components)
    }

    companion object { private const val FILE_NAME = "board_projects.json" }
}
