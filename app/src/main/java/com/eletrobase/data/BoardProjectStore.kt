package com.eletrobase.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Armazenamento offline versionável dos projetos, incluindo toda a topologia da fiação. */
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
    fun delete(projectId: String) = writeAll(loadAll().filterNot { it.id == projectId })

    private fun migrateLegacyProject(): List<BoardProject> {
        val prefs = context.getSharedPreferences("board_editor", Context.MODE_PRIVATE)
        val raw = prefs.getString("board_parts", null) ?: return emptyList()
        return runCatching {
            val old = JSONArray(raw)
            val parts = (0 until old.length()).map { i ->
                val o = old.getJSONObject(i)
                val type = o.optString("type", "Disjuntor")
                BoardComponent(
                    id = o.optLong("id", i.toLong() + 1L).coerceAtLeast(1L),
                    type = type, name = o.optString("name", type),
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
                updatedAt = System.currentTimeMillis(), components = parts
            )
            writeAll(listOf(project))
            listOf(project)
        }.getOrDefault(emptyList())
    }

    private fun writeAll(projects: List<BoardProject>) {
        val array = JSONArray()
        projects.forEach { p ->
            val rails = JSONArray().apply {
                p.rails.forEach { put(JSONObject().put("id", it.id).put("row", it.row).put("moduleCount", it.moduleCount).put("widthMm", it.widthMm)) }
            }
            val components = JSONArray().apply {
                p.components.forEach { c ->
                    val props = JSONObject().apply { c.technicalProperties.forEach { (key, value) -> put(key, value) } }
                    put(JSONObject()
                        .put("id", c.id).put("type", c.type).put("name", c.name)
                        .put("x", c.x.toDouble()).put("y", c.y.toDouble()).put("moduleWidth", c.moduleWidth)
                        .put("ratedCurrentA", c.ratedCurrentA ?: JSONObject.NULL).put("circuitId", c.circuitId)
                        .put("poles", c.poles).put("tripCurve", c.tripCurve)
                        .put("cableSectionMm2", c.cableSectionMm2 ?: JSONObject.NULL).put("technicalProperties", props))
                }
            }
            val terminals = JSONArray().apply {
                p.terminals.forEach { t ->
                    put(JSONObject().put("id", t.id).put("deviceId", t.deviceId).put("name", t.name)
                        .put("role", t.role.name).put("side", t.side.name)
                        .put("x", t.position.x.toDouble()).put("y", t.position.y.toDouble()).put("poleIndex", t.poleIndex))
                }
            }
            val cables = JSONArray().apply {
                p.cables.forEach { c ->
                    val points = JSONArray().apply { c.waypoints.forEach { put(pointJson(it)) } }
                    put(JSONObject().put("id", c.id).put("fromDeviceId", c.fromDeviceId).put("fromTerminalId", c.fromTerminalId)
                        .put("toDeviceId", c.toDeviceId).put("toTerminalId", c.toTerminalId)
                        .put("color", c.color.name).put("gaugeMm2", c.gaugeMm2).put("waypoints", points)
                        .put("routingMode", c.routingMode.name).put("showGaugeLabel", c.showGaugeLabel))
                }
            }
            val labels = JSONArray().apply {
                p.labels.forEach { l ->
                    put(JSONObject().put("id", l.id).put("text", l.text).put("x", l.position.x.toDouble())
                        .put("y", l.position.y.toDouble()).put("textSizeSp", l.textSizeSp.toDouble()).put("colorHex", l.colorHex))
                }
            }
            val tables = JSONArray().apply {
                p.circuitTables.forEach { table ->
                    val rows = JSONArray().apply {
                        table.rows.forEach { row ->
                            put(JSONObject().put("circuitNumber", row.circuitNumber).put("description", row.description)
                                .put("breaker", row.breaker).put("cableSectionMm2", row.cableSectionMm2))
                        }
                    }
                    put(JSONObject().put("id", table.id).put("x", table.position.x.toDouble())
                        .put("y", table.position.y.toDouble()).put("rows", rows))
                }
            }
            array.put(JSONObject().put("id", p.id).put("name", p.name).put("updatedAt", p.updatedAt)
                .put("enclosure", JSONObject().put("widthMm", p.enclosure.widthMm).put("heightMm", p.enclosure.heightMm)
                    .put("rows", p.enclosure.rows).put("modulesPerRow", p.enclosure.modulesPerRow)
                    .put("hasNeutralBar", p.enclosure.hasNeutralBar).put("hasProtectiveEarthBar", p.enclosure.hasProtectiveEarthBar))
                .put("rails", rails).put("components", components).put("terminals", terminals)
                .put("cables", cables).put("labels", labels).put("circuitTables", tables))
        }
        val temp = File(context.filesDir, "$FILE_NAME.tmp")
        temp.writeText(array.toString())
        if (file.exists() && !file.delete()) error("Não foi possível substituir o arquivo anterior.")
        check(temp.renameTo(file)) { "Não foi possível salvar os projetos de quadros." }
    }

    private fun decodeProject(o: JSONObject): BoardProject {
        val e = o.optJSONObject("enclosure") ?: JSONObject()
        val enclosure = BoardEnclosure(e.optInt("widthMm", 400), e.optInt("heightMm", 500),
            e.optInt("rows", 2), e.optInt("modulesPerRow", 18),
            e.optBoolean("hasNeutralBar", true), e.optBoolean("hasProtectiveEarthBar", true))
        val railArray = o.optJSONArray("rails") ?: JSONArray()
        val rails = (0 until railArray.length()).map { i ->
            val r = railArray.getJSONObject(i)
            BoardRail(r.optString("id", "rail-${i + 1}"), r.optInt("row", i),
                r.optInt("moduleCount", enclosure.modulesPerRow), r.optInt("widthMm", r.optInt("moduleCount", enclosure.modulesPerRow) * 18))
        }.ifEmpty { (0 until enclosure.rows).map { BoardRail("rail-${it + 1}", it, enclosure.modulesPerRow) } }
        val componentArray = o.optJSONArray("components") ?: JSONArray()
        val components = (0 until componentArray.length()).map { i ->
            val c = componentArray.getJSONObject(i)
            val propsJson = c.optJSONObject("technicalProperties") ?: JSONObject()
            val props = propsJson.keys().asSequence().associateWith { propsJson.optString(it) }
            val type = c.optString("type", "Personalizado")
            BoardComponent(c.optLong("id", i.toLong() + 1L), type, c.optString("name", "Componente"),
                c.optDouble("x", 0.08).toFloat().coerceIn(0f, 1f), c.optDouble("y", 0.22).toFloat().coerceIn(0f, 1f),
                c.optInt("moduleWidth", BoardDeviceCatalog.definition(type).widthModules),
                c.optDouble("ratedCurrentA", Double.NaN).takeIf { it.isFinite() }, c.optString("circuitId", ""),
                c.optInt("poles", 1).coerceIn(1, 4), c.optString("tripCurve", "C"),
                c.optDouble("cableSectionMm2", Double.NaN).takeIf { it.isFinite() }, props)
        }
        val terminalArray = o.optJSONArray("terminals") ?: JSONArray()
        val terminals = (0 until terminalArray.length()).map { i ->
            val t = terminalArray.getJSONObject(i)
            BoardTerminal(t.getString("id"), t.getString("deviceId"), t.optString("name", "Terminal"),
                enumValue(t.optString("role"), ConductorRole.OTHER), enumValue(t.optString("side"), TerminalSide.TOP),
                BoardPoint(t.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f), t.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f)),
                t.optInt("poleIndex", 1).coerceIn(1, 4))
        }
        val cableArray = o.optJSONArray("cables") ?: JSONArray()
        val cables = (0 until cableArray.length()).map { i ->
            val c = cableArray.getJSONObject(i)
            val pts = c.optJSONArray("waypoints") ?: JSONArray()
            BoardCable(c.getString("id"), c.getString("fromDeviceId"), c.getString("fromTerminalId"),
                c.getString("toDeviceId"), c.getString("toTerminalId"),
                enumValue(c.optString("color"), ConductorColor.BLACK), c.optDouble("gaugeMm2", 2.5),
                (0 until pts.length()).map { decodePoint(pts.getJSONObject(it)) },
                enumValue(c.optString("routingMode"), CableRoutingMode.ORTHOGONAL_AUTO), c.optBoolean("showGaugeLabel", true))
        }
        val labelArray = o.optJSONArray("labels") ?: JSONArray()
        val labels = (0 until labelArray.length()).map { i ->
            val l = labelArray.getJSONObject(i)
            BoardLabel(l.getString("id"), l.optString("text", "Rótulo"),
                BoardPoint(l.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f), l.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f)),
                l.optDouble("textSizeSp", 12.0).toFloat(), l.optLong("colorHex", 0xFF252525))
        }
        val tableArray = o.optJSONArray("circuitTables") ?: JSONArray()
        val tables = (0 until tableArray.length()).map { i ->
            val table = tableArray.getJSONObject(i)
            val rowsJson = table.optJSONArray("rows") ?: JSONArray()
            val rows = (0 until rowsJson.length()).map { j ->
                val row = rowsJson.getJSONObject(j)
                BoardCircuitRow(row.optString("circuitNumber", "C${j + 1}"), row.optString("description", ""),
                    row.optString("breaker", ""), row.optDouble("cableSectionMm2", 2.5))
            }
            BoardCircuitTable(table.getString("id"),
                BoardPoint(table.optDouble("x", 0.5).toFloat().coerceIn(0f, 1f), table.optDouble("y", 0.5).toFloat().coerceIn(0f, 1f)), rows)
        }
        return BoardProject(o.getString("id"), o.optString("name", "Quadro"), o.optLong("updatedAt"),
            enclosure, rails, components, terminals, cables, labels, tables)
    }

    private fun pointJson(point: BoardPoint) = JSONObject().put("x", point.x.toDouble()).put("y", point.y.toDouble())
    private fun decodePoint(o: JSONObject) = BoardPoint(o.optDouble("x").toFloat().coerceIn(0f, 1f), o.optDouble("y").toFloat().coerceIn(0f, 1f))
    private inline fun <reified T : Enum<T>> enumValue(value: String, fallback: T): T =
        runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)

    companion object { private const val FILE_NAME = "board_projects.json" }
}
