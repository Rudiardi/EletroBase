package com.eletrobase.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eletrobase.core.ENGINE_VERSION
import com.eletrobase.core.Tool
import com.eletrobase.data.CalcRecord
import com.eletrobase.data.HistoryStore
import com.eletrobase.ui.theme.Green
import com.eletrobase.ui.theme.Ink
import com.eletrobase.ui.theme.Muted
import com.eletrobase.ui.theme.Navy
import com.eletrobase.ui.theme.Panel

@Composable
fun App(store: HistoryStore) {
    var page by remember { mutableStateOf("Ferramentas") }
    var selected by remember { mutableStateOf<Tool?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val history = remember(refresh) { store.load().sortedByDescending { it.timestamp } }

    Scaffold(
        containerColor = Navy,
        bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Ferramentas", "Histórico").forEach { label ->
                    NavigationBarItem(
                        selected = page == label,
                        onClick = { page = label; selected = null },
                        icon = {
                            Text(
                                if (label == "Ferramentas") "▦" else "◷",
                                fontSize = 20.sp,
                                modifier = Modifier.semantics {
                                    contentDescription = if (label == "Ferramentas") {
                                        "Acessar ferramentas"
                                    } else {
                                        "Acessar histórico"
                                    }
                                }
                            )
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { inset ->
        Column(Modifier.fillMaxSize().padding(inset)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("EletroBase", color = Ink, style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
                    Text("ENGENHARIA ELÉTRICA  •  OFFLINE", color = Green, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                }
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                Text("MOTOR " + ENGINE_VERSION, color = Muted, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
            }
            when {
                selected != null -> CalculatorScreen(
                    tool = selected!!,
                    onBack = { selected = null }
                ) { tool, raw, out ->
                    val summary = raw.entries.joinToString(" • ") { it.key + ": " + it.value }
                    val now = System.currentTimeMillis()
                    store.append(
                        CalcRecord(
                            now, now, tool.id, tool.title, summary,
                            out.primaryLabel + ": " + out.primaryValue
                        )
                    )
                    refresh++
                }
                page == "Ferramentas" -> HomeScreen { selected = it }
                else -> HistoryScreen(history) { store.clear(); refresh++ }
            }
        }
    }
}
