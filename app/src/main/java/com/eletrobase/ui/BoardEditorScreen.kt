package com.eletrobase.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

private data class BoardPart(
    val id: Long,
    val type: String,
    val name: String,
    val rating: String = "",
    val circuit: String = "",
    val input: String = "",
    val output: String = ""
)

@Composable
fun BoardEditorScreen() {
    val context = LocalContext.current
    val preferences = remember { context.getSharedPreferences("board_editor", 0) }
    var boardName by remember { mutableStateOf(preferences.getString("board_name", "Meu quadro") ?: "Meu quadro") }
    val parts = remember {
        mutableStateListOf<BoardPart>().apply {
            val saved = preferences.getString("board_parts", "[]") ?: "[]"
            runCatching {
                val array = JSONArray(saved)
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(BoardPart(
                        id = item.optLong("id", index.toLong() + 1),
                        type = item.optString("type", "Disjuntor"),
                        name = item.optString("name", ""),
                        rating = item.optString("rating", ""),
                        circuit = item.optString("circuit", ""),
                        input = item.optString("input", ""),
                        output = item.optString("output", "")
                    ))
                }
            }
        }
    }
    var nextId by remember { mutableStateOf((parts.maxOfOrNull { it.id } ?: 0L) + 1L) }
    val save: () -> Unit = {
        val array = JSONArray()
        parts.forEach { part ->
            array.put(JSONObject()
                .put("id", part.id)
                .put("type", part.type)
                .put("name", part.name)
                .put("rating", part.rating)
                .put("circuit", part.circuit)
                .put("input", part.input)
                .put("output", part.output))
        }
        preferences.edit()
            .putString("board_name", boardName)
            .putString("board_parts", array.toString())
            .apply()
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text("Montador de quadros", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Monte e edite a disposição dos componentes e identifique as ligações do seu quadro.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Projeto", fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(value = boardName, onValueChange = { boardName = it },
                            modifier = Modifier.fillMaxWidth(), label = { Text("Nome do quadro") }, singleLine = true)
                        Text("Adicionar componente", fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                parts.add(BoardPart(nextId, "Disjuntor", "Disjuntor " + (parts.size + 1)))
                                nextId++
                                save()
                            }, modifier = Modifier.weight(1f)) { Text("+ Disjuntor") }
                            OutlinedButton(onClick = {
                                parts.add(BoardPart(nextId, "DR", "Interruptor DR"))
                                nextId++
                                save()
                            }, modifier = Modifier.weight(1f)) { Text("+ DR") }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                parts.add(BoardPart(nextId, "DPS", "DPS"))
                                nextId++
                                save()
                            }, modifier = Modifier.weight(1f)) { Text("+ DPS") }
                            OutlinedButton(onClick = {
                                parts.add(BoardPart(nextId, "Barramento", "Barramento"))
                                nextId++
                                save()
                            }, modifier = Modifier.weight(1f)) { Text("+ Barramento") }
                        }
                        Button(onClick = save, modifier = Modifier.fillMaxWidth()) { Text("Salvar projeto neste dispositivo") }
                    }
                }
            }
            item {
                Text("Trilho DIN • " + parts.size + " componentes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Edite os dados abaixo e use as setas para reorganizar os componentes no trilho.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (parts.isEmpty()) {
                item {
                    Card {
                        Text("Seu quadro está vazio. Adicione disjuntores, DR, DPS ou barramentos para começar.",
                            modifier = Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            itemsIndexed(parts, key = { _, part -> part.id }) { index, part ->
                Card(shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text((index + 1).toString() + ". " + part.type,
                                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text("Posição no trilho DIN", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row {
                                TextButton(enabled = index > 0, onClick = {
                                    val current = parts.removeAt(index)
                                    parts.add(index - 1, current)
                                    save()
                                }) { Text("↑") }
                                TextButton(enabled = index < parts.lastIndex, onClick = {
                                    val current = parts.removeAt(index)
                                    parts.add(index + 1, current)
                                    save()
                                }) { Text("↓") }
                                TextButton(onClick = { parts.removeAt(index); save() }) {
                                    Text("Remover", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        OutlinedTextField(value = part.name, onValueChange = { parts[index] = part.copy(name = it) },
                            modifier = Modifier.fillMaxWidth(), label = { Text("Identificação") }, singleLine = true)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = part.rating, onValueChange = { parts[index] = part.copy(rating = it) },
                                modifier = Modifier.weight(1f), label = { Text("Corrente nominal") },
                                singleLine = true, suffix = { Text("A") })
                            OutlinedTextField(value = part.circuit, onValueChange = { parts[index] = part.copy(circuit = it) },
                                modifier = Modifier.weight(1f), label = { Text("Circuito") }, singleLine = true)
                        }
                        OutlinedTextField(value = part.input, onValueChange = { parts[index] = part.copy(input = it) },
                            modifier = Modifier.fillMaxWidth(), label = { Text("Ligação de entrada / origem") }, singleLine = true)
                        OutlinedTextField(value = part.output, onValueChange = { parts[index] = part.copy(output = it) },
                            modifier = Modifier.fillMaxWidth(), label = { Text("Ligação de saída / destino") }, singleLine = true)
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text("Esta primeira etapa permite organizar e editar componentes e registrar ligações. A representação gráfica de fiação, validações elétricas automáticas e exportação técnica serão implementadas nas próximas etapas.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = save, modifier = Modifier.fillMaxWidth()) { Text("Salvar alterações") }
            }
        }
    }
}
