package com.eletrobase.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.eletrobase.core.FieldSpec

private const val CUSTOM_OPTION = "__custom__"

@Composable
fun SelectableOrCustomField(
    field: FieldSpec,
    value: String,
    selectedOption: String,
    expanded: Boolean,
    onValueChange: (String) -> Unit,
    onOptionSelected: (String) -> Unit,
    onCustomSelected: () -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val custom = selectedOption == CUSTOM_OPTION
    val selectedLabel = field.options.firstOrNull { it.value == selectedOption }?.label ?: ""

    Box(modifier.fillMaxWidth().padding(top = 6.dp)) {
        OutlinedTextField(
            value = if (custom) value else selectedLabel,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().clickable { onExpandedChange(true) },
            readOnly = !custom,
            label = { Text(field.label, softWrap = true) },
            singleLine = false,
            maxLines = 2,
            suffix = {
                if (field.unit.isNotBlank()) {
                    Text(field.unit, color = MaterialTheme.colorScheme.secondary, fontFamily = FontFamily.Monospace)
                }
            },
            trailingIcon = {
                TextButton(onClick = { onExpandedChange(true) }) {
                    Text("⌄", color = MaterialTheme.colorScheme.primary)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            field.options.take(4).forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label, softWrap = true, maxLines = 3) },
                    onClick = { onOptionSelected(option.value) }
                )
            }
            DropdownMenuItem(
                text = { Text("Personalizado", color = MaterialTheme.colorScheme.primary) },
                onClick = onCustomSelected
            )
        }
    }
}
