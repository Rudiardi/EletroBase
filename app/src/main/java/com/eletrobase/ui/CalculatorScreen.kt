package com.eletrobase.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eletrobase.core.CalcException
import com.eletrobase.core.CalcOutput
import com.eletrobase.core.FieldSpec
import com.eletrobase.core.Inputs
import com.eletrobase.core.Tool
import com.eletrobase.ui.components.SelectableOrCustomField
import com.eletrobase.ui.components.TechCard
import com.eletrobase.ui.theme.Amber
import com.eletrobase.ui.theme.Cyan
import com.eletrobase.ui.theme.Edge
import com.eletrobase.ui.theme.Ink
import com.eletrobase.ui.theme.Muted
import com.eletrobase.ui.theme.Red
import com.eletrobase.ui.theme.Yellow

@Composable
fun CalculatorScreen(
    tool: Tool,
    onBack: () -> Unit,
    onSave: (Tool, Map<String, String>, CalcOutput) -> Unit
) {
    val values = remember(tool.id) {
        mutableStateMapOf<String, String>().apply { tool.fields.forEach { put(it.key, "") } }
    }
    val selectedOptions = remember(tool.id) { mutableStateMapOf<String, String>() }
    val expandedOptions = remember(tool.id) { mutableStateMapOf<String, Boolean>() }
    var result by remember(tool.id) { mutableStateOf<CalcOutput?>(null) }
    var error by remember(tool.id) { mutableStateOf<String?>(null) }
    var saved by remember(tool.id) { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("‹ VOLTAR", color = Amber) }
            Text(tool.title, color = Ink, style = MaterialTheme.typography.titleLarge)
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TechCard("DADOS DE ENTRADA") {
                    tool.fields.forEach { field ->
                        if (field.options.isNotEmpty()) {
                            SelectableOrCustomField(
                                field = field,
                                value = values[field.key] ?: "",
                                selectedOption = selectedOptions[field.key] ?: "",
                                expanded = expandedOptions[field.key] == true,
                                onValueChange = {
                                    values[field.key] = it
                                    result = null
                                    error = null
                                    saved = false
                                },
                                onOptionSelected = { option ->
                                    selectedOptions[field.key] = option
                                    values[field.key] = option
                                    expandedOptions[field.key] = false
                                    result = null
                                    error = null
                                    saved = false
                                },
                                onCustomSelected = {
                                    selectedOptions[field.key] = "__custom__"
                                    values[field.key] = ""
                                    expandedOptions[field.key] = false
                                    result = null
                                    error = null
                                    saved = false
                                },
                                onExpandedChange = { expandedOptions[field.key] = it }
                            )
                        } else {
                            OutlinedTextField(
                                value = values[field.key] ?: "",
                                onValueChange = {
                                    values[field.key] = it
                                    result = null
                                    error = null
                                    saved = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 7.dp)
                                    .semantics { contentDescription = field.label },
                                label = { Text(field.label) },
                                suffix = {
                                    Text(field.unit, color = Cyan, fontFamily = FontFamily.Monospace)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Amber,
                                    unfocusedBorderColor = Edge,
                                    focusedLabelColor = Amber,
                                    cursorColor = Amber
                                )
                            )
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        try {
                            result = tool.compute(Inputs(values.toMap()))
                            error = null
                            saved = false
                        } catch (e: CalcException) {
                            result = null
                            error = e.message ?: "Verifique os dados informados."
                        } catch (_: Exception) {
                            result = null
                            error = "Não foi possível concluir o cálculo. Revise os valores."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .semantics { contentDescription = "Executar cálculo" },
                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = com.eletrobase.ui.theme.Navy)
                ) {
                    Text("CALCULAR")
                }
            }
            if (error != null) {
                item { Text(error!!, color = Red, modifier = Modifier.padding(8.dp)) }
            }
            result?.let { out ->
                item {
                    TechCard("RESULTADO  •  " + out.verdict.rotulo) {
                        Text(out.primaryLabel, color = Muted, style = MaterialTheme.typography.labelMedium)
                        Text(out.primaryValue, color = Ink, fontFamily = FontFamily.Monospace, fontSize = 28.sp)
                        out.details.forEach { pair ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(pair.first, color = Muted)
                                Text(pair.second, color = Cyan, fontFamily = FontFamily.Monospace)
                            }
                        }
                        out.alerts.forEach { Text("• " + it, color = Yellow, style = MaterialTheme.typography.bodySmall) }
                    }
                }
                item {
                    TechCard("MEMÓRIA DE CÁLCULO") {
                        Text("FÓRMULA", color = Cyan, style = MaterialTheme.typography.labelMedium)
                        Text(out.formula, color = Ink)
                        Spacer(Modifier.height(6.dp))
                        Text("PREMISSAS", color = Cyan, style = MaterialTheme.typography.labelMedium)
                        out.premises.forEach {
                            Text("• " + it, color = Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("FONTE E LIMITAÇÕES", color = Cyan, style = MaterialTheme.typography.labelMedium)
                        Text(out.source, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { onSave(tool, values.toMap(), out); saved = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .semantics { contentDescription = "Salvar cálculo no histórico" },
                        border = BorderStroke(1.dp, Amber)
                    ) {
                        Text(if (saved) "SALVO NO HISTÓRICO" else "SALVAR NO HISTÓRICO", color = Amber)
                    }
                }
            }
        }
    }
}
