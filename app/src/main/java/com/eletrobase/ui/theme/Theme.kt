package com.eletrobase.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

@Composable
fun EletroBaseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Amber,
            onPrimary = Navy,
            secondary = Cyan,
            background = Navy,
            surface = Panel,
            surfaceVariant = Variant,
            onSurface = Ink,
            onSurfaceVariant = Muted,
            outline = Edge,
            error = Red
        ),
        content = content
    )
}
