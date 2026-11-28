package com.ignitescience.academy.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RoyalBlue = Color(0xFF2563EB)
val DeepPurple = Color(0xFF6D28D9)
val SoftPurpleContainer = Color(0xFFEDE9FE)
val SoftBlueContainer = Color(0xFFDBEAFE)
val PureWhite = Color(0xFFFFFFFF)
val CoolCanvas = Color(0xFFF8FAFC)
val SlateInk = Color(0xFF0F172A)

private val LightColors = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = PureWhite,
    primaryContainer = SoftBlueContainer,
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = DeepPurple,
    onSecondary = PureWhite,
    secondaryContainer = SoftPurpleContainer,
    onSecondaryContainer = Color(0xFF4C1D95),
    background = CoolCanvas,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = Color(0xFFF1F5F9),
    outline = Color(0xFFE2E8F0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF4C1D95),
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF111827),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B),
    outline = Color(0xFF334155)
)

@Composable
fun IgniteAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
