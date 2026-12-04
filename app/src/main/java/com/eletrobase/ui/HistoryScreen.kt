package com.eletrobase.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eletrobase.data.CalcRecord
import com.eletrobase.ui.components.TechCard
import com.eletrobase.ui.theme.Cyan
import com.eletrobase.ui.theme.Muted
import com.eletrobase.ui.theme.Red
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(records: List<CalcRecord>, onClear: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Histórico", style = MaterialTheme.typography.titleLarge)
            if (records.isNotEmpty()) {
                TextButton(
                    onClick = onClear,
                    modifier = Modifier.semantics { contentDescription = "Limpar histórico de cálculos" }
                ) {
                    Text("Limpar", color = Red)
                }
            }
        }
        if (records.isEmpty()) {
            Text("Nenhum cálculo salvo ainda.", color = Muted, modifier = Modifier.padding(20.dp))
        } else {
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(records) { record ->
                    TechCard(record.toolTitle) {
                        Text(
                            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
                                .format(Date(record.timestamp)),
                            color = Muted,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(record.resultSummary, color = Cyan, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                        Text(record.inputsSummary, color = Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
