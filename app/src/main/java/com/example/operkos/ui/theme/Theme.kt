package com.example.operkos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// UBAH 1: skema warna terang memakai palet hijau tosca OperKos
private val LightColorScheme = lightColorScheme(
    primary = ToscaPrimary,
    onPrimary = ToscaOnPrimary,
    primaryContainer = ToscaPrimaryContainer,
    onPrimaryContainer = ToscaOnPrimaryContainer,
    secondary = ToscaSecondary,
    onSecondary = ToscaOnSecondary,
    secondaryContainer = ToscaSecondaryContainer,
    onSecondaryContainer = ToscaOnSecondaryContainer,
    tertiary = ToscaTertiary,
    onTertiary = ToscaOnTertiary,
    tertiaryContainer = ToscaTertiaryContainer,
    onTertiaryContainer = ToscaOnTertiaryContainer,
    error = ToscaError,
    onError = ToscaOnError,
    errorContainer = ToscaErrorContainer,
    onErrorContainer = ToscaOnErrorContainer,
    background = ToscaBackground,
    onBackground = ToscaOnBackground,
    surface = ToscaBackground,
    onSurface = ToscaOnBackground,
    surfaceVariant = ToscaSurfaceVariant,
    onSurfaceVariant = ToscaOnSurfaceVariant,
    outline = ToscaOutline,
    outlineVariant = ToscaOutlineVariant,
    surfaceContainerLowest = ToscaSurfaceLowest,
    surfaceContainerLow = ToscaSurfaceLow,
    surfaceContainer = ToscaSurfaceContainer,
    surfaceContainerHigh = ToscaSurfaceHigh,
    surfaceContainerHighest = ToscaSurfaceHighest
)

// UBAH 2: skema warna gelap, dipakai bila HP memakai mode gelap
private val DarkColorScheme = darkColorScheme(
    primary = ToscaPrimaryDark,
    onPrimary = ToscaOnPrimaryDark,
    primaryContainer = ToscaPrimaryContainerDark,
    onPrimaryContainer = ToscaOnPrimaryContainerDark,
    secondary = ToscaSecondaryDark,
    onSecondary = ToscaOnSecondaryDark,
    secondaryContainer = ToscaSecondaryContainerDark,
    onSecondaryContainer = ToscaOnSecondaryContainerDark,
    tertiary = ToscaTertiaryDark,
    onTertiary = ToscaOnTertiaryDark,
    tertiaryContainer = ToscaTertiaryContainerDark,
    onTertiaryContainer = ToscaOnTertiaryContainerDark,
    error = ToscaErrorDark,
    onError = ToscaOnErrorDark,
    errorContainer = ToscaErrorContainerDark,
    onErrorContainer = ToscaOnErrorContainerDark,
    background = ToscaBackgroundDark,
    onBackground = ToscaOnBackgroundDark,
    surface = ToscaBackgroundDark,
    onSurface = ToscaOnBackgroundDark,
    surfaceVariant = ToscaSurfaceVariantDark,
    onSurfaceVariant = ToscaOnSurfaceVariantDark,
    outline = ToscaOutlineDark,
    outlineVariant = ToscaOutlineVariantDark,
    surfaceContainerLowest = ToscaSurfaceLowestDark,
    surfaceContainerLow = ToscaSurfaceLowDark,
    surfaceContainer = ToscaSurfaceContainerDark,
    surfaceContainerHigh = ToscaSurfaceHighDark,
    surfaceContainerHighest = ToscaSurfaceHighestDark
)

// UBAH 3: dynamic color (warna mengikuti wallpaper HP) dimatikan,
// supaya tampilan OperKos sama di semua perangkat
@Composable
fun OperKosTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}