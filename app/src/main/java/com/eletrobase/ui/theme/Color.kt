package com.eletrobase.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val Blue = Color(0xFF536DDF)
val BlueSoft = Color(0xFFE8EDFF)
val Cyan = Color(0xFF7B72E8)
val Amber = Color(0xFFF2B96F)
val BackgroundLight = Color(0xFFF8F8FC)
val SurfaceLight = Color(0xFFFFFFFF)
val InkLight = Color(0xFF25233A)
val MutedLight = Color(0xFF77758B)
val BorderLight = Color(0xFFE8E7F0)
val Green = Color(0xFF299D78)
val Red = Color(0xFFCE4966)

val LightColors = lightColorScheme(
    primary=Blue,onPrimary=Color.White,primaryContainer=BlueSoft,onPrimaryContainer=Color(0xFF3E45A5),
    secondary=Cyan,onSecondary=Color.White,background=BackgroundLight,onBackground=InkLight,
    surface=SurfaceLight,onSurface=InkLight,surfaceVariant=Color(0xFFF1F0F8),
    onSurfaceVariant=MutedLight,outline=BorderLight,outlineVariant=Color(0xFFD8D5E8),
    error=Red,onError=Color.White
)
val DarkColors = darkColorScheme(
    primary=Color(0xFFB8A7FF),onPrimary=Color(0xFF27175D),primaryContainer=Color(0xFF49378D),
    onPrimaryContainer=Color(0xFFE9E2FF),secondary=Color(0xFF9EAEFF),onSecondary=Color(0xFF202C68),
    background=Color(0xFF11111B),onBackground=Color(0xFFECEAF5),surface=Color(0xFF1A1926),
    onSurface=Color(0xFFECEAF5),surfaceVariant=Color(0xFF292738),onSurfaceVariant=Color(0xFFB7B3C9),
    outline=Color(0xFF464257),outlineVariant=Color(0xFF383447),error=Color(0xFFFF8DA5),onError=Color(0xFF59001A)
)
val Navy=BackgroundLight
val Panel=SurfaceLight
val Variant=BlueSoft
val Edge=BorderLight
val Ink=InkLight
val Muted=MutedLight
val Yellow=Amber
