package com.eletrobase.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eletrobase.core.ENGINE_VERSION
import com.eletrobase.core.Tool
import com.eletrobase.data.CalcRecord
import com.eletrobase.data.HistoryStore

@Composable
fun App(store: HistoryStore) {
    var page by remember { mutableStateOf("Ferramentas") }
    var selected by remember { mutableStateOf<Tool?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    val history = remember(refresh) { store.load().sortedByDescending { it.timestamp } }

    BackHandler(enabled = selected != null) { selected = null }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).clip(RoundedCornerShape(28.dp)),
                tonalElevation = 4.dp
            ) {
                listOf("Ferramentas", "Quadros", "Histórico").forEach { label ->
                    val isSelected = page == label
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { page = label; selected = null },
                        icon = {
                            Text(when (label) { "Ferramentas" -> "⌂"; "Quadros" -> "▦"; else -> "◷" }, fontSize = 21.sp)
                        },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { inset ->
        Box(Modifier.fillMaxSize().padding(inset)) {
            when {
                selected?.id == "fill" -> ConduitCalculatorScreen(
                    tool = selected!!,
                    onSave = { tool, raw, out ->
                        val summary = raw.entries.joinToString(" • ") { it.key + ": " + it.value }
                        val now = System.currentTimeMillis()
                        store.append(CalcRecord(now, now, tool.id, tool.title, summary, out.primaryLabel + ": " + out.primaryValue))
                        refresh++
                    }
                )
                selected != null -> CalculatorScreen(
                    tool = selected!!,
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
                page == "Quadros" -> BoardEditorScreen()
                else -> HistoryScreen(history) { store.clear(); refresh++ }
            }
        }
    }
}
