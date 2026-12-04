package com.eletrobase.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eletrobase.core.Tool
import com.eletrobase.core.ToolCatalog
import com.eletrobase.ui.theme.Amber
import com.eletrobase.ui.theme.Cyan
import com.eletrobase.ui.theme.Edge
import com.eletrobase.ui.theme.Ink
import com.eletrobase.ui.theme.Muted
import com.eletrobase.ui.theme.Panel
import com.eletrobase.ui.theme.Variant
import java.util.Locale

@Composable
fun HomeScreen(onSelect: (Tool) -> Unit) {
    var search by remember { mutableStateOf("") }
    val list = ToolCatalog.all.filter {
        it.title.contains(search, true) || it.subtitle.contains(search, true) || it.group.contains(search, true)
    }
    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                .semantics { contentDescription = "Buscar cálculo ou ferramenta" },
            label = { Text("Buscar cálculo ou ferramenta") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Amber, unfocusedBorderColor = Edge)
        )
        Text("FERRAMENTAS DISPONÍVEIS", color = Muted, style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp))
        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list) { tool ->
                OutlinedCard(onClick = { onSelect(tool) },
                    modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Abrir calculadora: ${tool.title}" },
                    colors = CardDefaults.outlinedCardColors(containerColor = Panel),
                    border = BorderStroke(1.dp, Edge), shape = MaterialTheme.shapes.small) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = Variant, shape = MaterialTheme.shapes.small) {
                            Text("∑", color = Amber, fontSize = 22.sp, modifier = Modifier.padding(12.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                            Text(tool.title, color = Ink, style = MaterialTheme.typography.titleMedium)
                            Text(tool.subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
                            Text(tool.group.uppercase(Locale("pt", "BR")), color = Cyan, style = MaterialTheme.typography.labelSmall)
                        }
                        Text("›", color = Amber, fontSize = 28.sp)
                    }
                }
            }
            if (list.isEmpty()) item { Text("Nenhuma ferramenta encontrada.", color = Muted, modifier = Modifier.padding(16.dp)) }
        }
    }
}
