package com.eletrobase.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eletrobase.core.CalcException
import com.eletrobase.core.CalcOutput
import com.eletrobase.core.ConduitCableEntry
import com.eletrobase.core.ConduitOccupancyCalculator
import com.eletrobase.core.Inputs
import com.eletrobase.core.Tool
import com.eletrobase.ui.components.TechCard

private data class CableDraft(var quantity: String = "1", var diameter: String = "")

@Composable
fun ConduitCalculatorScreen(
    tool: Tool,
    onBack: () -> Unit,
    onSave: (Tool, Map<String, String>, CalcOutput) -> Unit
) {
    val cables = remember { mutableStateListOf(CableDraft()) }
    var conduitType by remember { mutableStateOf("PVC rígido") }
    var nominal by remember { mutableStateOf("20 mm (1/2\")") }
    var internalDiameter by remember { mutableStateOf("") }
    var expandedType by remember { mutableStateOf(false) }
    var expandedNominal by remember { mutableStateOf(false) }
    var output by remember { mutableStateOf<CalcOutput?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }

    val types = listOf("PVC rígido", "PVC flexível corrugado", "Aço galvanizado", "Outro")
    val sizes = listOf("20 mm (1/2\")", "25 mm (3/4\")", "32 mm (1\")", "40 mm (1 1/4\")", "50 mm (1 1/2\")", "60 mm (2\")", "75 mm (2 1/2\")", "85 mm (3\")", "110 mm (4\")", "Outro / personalizado")

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ Voltar", color = MaterialTheme.colorScheme.primary) }
            Column(Modifier.weight(1f).padding(start = 4.dp)) {
                Text(tool.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Dimensionamento por taxa de ocupação", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TechCard("Dados dos cabos") {
                    Text("Informe cada tipo de cabo separadamente. Use o diâmetro externo com isolação/cobertura.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    cables.forEachIndexed { index, cable ->
                        Spacer(Modifier.height(8.dp))
                        Text("Cabo ${index + 1}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        BoxWithConstraints(Modifier.fillMaxWidth()) {
                            if (maxWidth < 360.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = cable.quantity,
                                        onValueChange = { cables[index] = cable.copy(quantity = it); output = null; saved = false },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Quantidade") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = MaterialTheme.shapes.medium
                                    )
                                    OutlinedTextField(
                                        value = cable.diameter,
                                        onValueChange = { cables[index] = cable.copy(diameter = it); output = null; saved = false },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Diâmetro externo") },
                                        suffix = { Text("mm", fontFamily = FontFamily.Monospace) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = MaterialTheme.shapes.medium
                                    )
                                    if (cables.size > 1) TextButton(onClick = { cables.removeAt(index); output = null; saved = false }) { Text("Remover cabo") }
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = cable.quantity,
                                        onValueChange = { cables[index] = cable.copy(quantity = it); output = null; saved = false },
                                        modifier = Modifier.weight(0.8f),
                                        label = { Text("Quantidade") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = MaterialTheme.shapes.medium
                                    )
                                    OutlinedTextField(
                                        value = cable.diameter,
                                        onValueChange = { cables[index] = cable.copy(diameter = it); output = null; saved = false },
                                        modifier = Modifier.weight(1.2f),
                                        label = { Text("Diâmetro externo") },
                                        suffix = { Text("mm", fontFamily = FontFamily.Monospace) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = MaterialTheme.shapes.medium
                                    )
                                    if (cables.size > 1) TextButton(onClick = { cables.removeAt(index); output = null; saved = false }) { Text("×") }
                                }
                            }
                        }
                    }
                    OutlinedButton(onClick = { if (cables.size < 20) cables.add(CableDraft()); output = null; saved = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("+ Adicionar cabo")
                    }
                    Text("Máximo de 20 tipos de cabo por cálculo.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                TechCard("Dados do eletroduto") {
                    Text("Tipo de eletroduto")
                    Column {
                        OutlinedButton(onClick = { expandedType = true }, modifier = Modifier.fillMaxWidth()) { Text(conduitType) }
                        DropdownMenu(expanded = expandedType, onDismissRequest = { expandedType = false }) {
                            types.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { conduitType = it; expandedType = false }) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Diâmetro nominal")
                    Column {
                        OutlinedButton(onClick = { expandedNominal = true }, modifier = Modifier.fillMaxWidth()) { Text(nominal) }
                        DropdownMenu(expanded = expandedNominal, onDismissRequest = { expandedNominal = false }) {
                            sizes.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { nominal = it; expandedNominal = false }) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = internalDiameter,
                        onValueChange = { internalDiameter = it; output = null; saved = false },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Diâmetro interno útil real") },
                        supportingText = { Text("Consulte o catálogo do fabricante. Não use o diâmetro nominal como se fosse o interno.") },
                        suffix = { Text("mm", fontFamily = FontFamily.Monospace) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = MaterialTheme.shapes.medium
                    )
                }
            }
            item {
                Button(onClick = {
                    try {
                        val parsed = cables.mapIndexed { index, cable ->
                            val quantity = cable.quantity.trim().toIntOrNull() ?: throw CalcException("Quantidade inválida no cabo ${index + 1}.")
                            val diameter = cable.diameter.trim().replace(',', '.').toDoubleOrNull() ?: throw CalcException("Informe o diâmetro externo do cabo ${index + 1}.")
                            ConduitCableEntry(quantity, diameter)
                        }
                        val inner = internalDiameter.trim().replace(',', '.').toDoubleOrNull() ?: throw CalcException("Informe o diâmetro interno útil do eletroduto.")
                        output = ConduitOccupancyCalculator.toCalcOutput(ConduitOccupancyCalculator.calculate(parsed, inner))
                        error = null
                        saved = false
                    } catch (e: CalcException) {
                        output = null
                        error = e.message
                    } catch (_: Exception) {
                        output = null
                        error = "Verifique os valores informados."
                    }
                }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = MaterialTheme.shapes.extraLarge) {
                    Text("Calcular ocupação", fontWeight = FontWeight.SemiBold)
                }
            }
            if (error != null) item { Text(error!!, color = MaterialTheme.colorScheme.error) }
            output?.let { out ->
                item {
                    TechCard("Resultado • ${out.verdict.rotulo}") {
                        Text(out.primaryLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(out.primaryValue, modifier = Modifier.fillMaxWidth(), fontSize = 28.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary, softWrap = true)
                        out.details.forEach { (label, value) ->
                            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(label, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.onSurfaceVariant, softWrap = true, style = MaterialTheme.typography.bodySmall)
                                Text(value, modifier = Modifier.fillMaxWidth(), fontFamily = FontFamily.Monospace, softWrap = true)
                            }
                        }
                    }
                }
                item {
                    TechCard("Memória de cálculo") {
                        Text(out.formula, modifier = Modifier.fillMaxWidth(), softWrap = true)
                        out.premises.forEach { Text("• $it", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, softWrap = true) }
                        out.alerts.forEach { Text("• $it", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary, softWrap = true) }
                        Text(out.source, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, softWrap = true)
                    }
                }
                item {
                    OutlinedButton(onClick = {
                        val raw = mutableMapOf("tipo_eletroduto" to conduitType, "diametro_nominal" to nominal, "diametro_interno_mm" to internalDiameter)
                        cables.forEachIndexed { index, cable ->
                            raw["cabo_${index + 1}_quantidade"] = cable.quantity
                            raw["cabo_${index + 1}_diametro_externo_mm"] = cable.diameter
                        }
                        onSave(tool, raw, out)
                        saved = true
                    }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = MaterialTheme.shapes.extraLarge) {
                        Text(if (saved) "Salvo no histórico ✓" else "Salvar no histórico")
                    }
                }
            }
        }
    }
}
