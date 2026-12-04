package com.eletrobase.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val Blue = Color(0xFF2563EB)
val BlueSoft = Color(0xFFDBEAFE)
val Cyan = Color(0xFF06B6D4)
val Amber = Color(0xFFF59E0B)
val BackgroundLight = Color(0xFFF5F8FC)
val SurfaceLight = Color(0xFFFFFFFF)
val InkLight = Color(0xFF0F172A)
val MutedLight = Color(0xFF64748B)
val BorderLight = Color(0xFFE2E8F0)
val Green = Color(0xFF16A34A)
val Red = Color(0xFFDC2626)

val LightColors = lightColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    primaryContainer = BlueSoft,
    onPrimaryContainer = Color(0xFF1E40AF),
    secondary = Cyan,
    onSecondary = Color.White,
    background = BackgroundLight,
    onBackground = InkLight,
    surface = SurfaceLight,
    onSurface = InkLight,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = MutedLight,
    outline = BorderLight,
    outlineVariant = Color(0xFFCBD5E1),
    error = Red,
    onError = Color.White
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF8BB5FF),
    onPrimary = Color(0xFF082B68),
    primaryContainer = Color(0xFF17418A),
    onPrimaryContainer = Color(0xFFDCE8FF),
    secondary = Color(0xFF67D9E8),
    onSecondary = Color(0xFF00363D),
    background = Color(0xFF0B1220),
    onBackground = Color(0xFFE5EDF8),
    surface = Color(0xFF111C2D),
    onSurface = Color(0xFFE5EDF8),
    surfaceVariant = Color(0xFF1B2A40),
    onSurfaceVariant = Color(0xFFA9B9CE),
    outline = Color(0xFF34465F),
    outlineVariant = Color(0xFF26364D),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF5F0000)
)

// Aliases mantidos para compatibilidade com componentes existentes.
val Navy = BackgroundLight
val Panel = SurfaceLight
val Variant = BlueSoft
val Edge = BorderLight
val Ink = InkLight
val Muted = MutedLight
val Yellow = Amber
