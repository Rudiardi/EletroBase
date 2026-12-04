package com.eletrobase.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eletrobase.core.CalcException
import com.eletrobase.core.CalcOutput
import com.eletrobase.core.Inputs
import com.eletrobase.core.Tool
import com.eletrobase.ui.components.SelectableOrCustomField
import com.eletrobase.ui.components.TechCard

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
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Text("‹ Voltar", color = MaterialTheme.colorScheme.primary)
            }
            Column(Modifier.weight(1f).padding(start = 4.dp)) {
                Text(tool.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TechCard("Dados de entrada") {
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
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                                    .semantics { contentDescription = field.label },
                                label = { Text(field.label) },
                                suffix = { if (field.unit.isNotBlank()) Text(field.unit, color = MaterialTheme.colorScheme.secondary, fontFamily = FontFamily.Monospace) },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                    cursorColor = MaterialTheme.colorScheme.primary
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
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                        .semantics { contentDescription = "Executar cálculo" },
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("Calcular", fontWeight = FontWeight.SemiBold)
                }
            }
            if (error != null) {
                item {
                    Text(
                        error!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                }
            }
            result?.let { out ->
                item {
                    TechCard("Resultado • " + out.verdict.rotulo) {
                        Text(out.primaryLabel, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                        Text(
                            out.primaryValue,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )
                        out.details.forEach { pair ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(pair.first, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(pair.second, color = MaterialTheme.colorScheme.onSurface, fontFamily = FontFamily.Monospace)
                            }
                        }
                        out.alerts.forEach {
                            Text("• $it", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    TechCard("Memória de cálculo") {
                        Text("FÓRMULA", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                        Text(out.formula, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(6.dp))
                        Text("PREMISSAS", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                        out.premises.forEach {
                            Text("• $it", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("FONTE E LIMITAÇÕES", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                        Text(out.source, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { onSave(tool, values.toMap(), out); saved = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp)
                            .semantics { contentDescription = "Salvar cálculo no histórico" },
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Text(if (saved) "Salvo no histórico ✓" else "Salvar no histórico")
                    }
                }
            }
        }
    }
}
