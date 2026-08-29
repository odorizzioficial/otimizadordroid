package com.otimizadordroid.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FluxDarkScheme = darkColorScheme(
    primary = FluxColors.Primary,
    onPrimary = FluxColors.OnPrimary,
    primaryContainer = FluxColors.PrimaryContainer,
    onPrimaryContainer = FluxColors.OnPrimaryContainer,
    secondary = FluxColors.Secondary,
    onSecondary = FluxColors.OnSecondary,
    secondaryContainer = FluxColors.SecondaryContainer,
    onSecondaryContainer = FluxColors.OnSecondaryContainer,
    tertiary = FluxColors.Tertiary,
    onTertiary = FluxColors.OnTertiary,
    tertiaryContainer = FluxColors.TertiaryContainer,
    onTertiaryContainer = FluxColors.OnTertiaryContainer,
    background = FluxColors.Background,
    onBackground = FluxColors.OnBackground,
    surface = FluxColors.Surface,
    onSurface = FluxColors.OnSurface,
    surfaceVariant = FluxColors.SurfaceContainerHighest,
    onSurfaceVariant = FluxColors.OnSurfaceVariant,
    surfaceDim = FluxColors.SurfaceDim,
    surfaceBright = FluxColors.SurfaceBright,
    surfaceContainerLowest = FluxColors.SurfaceContainerLowest,
    surfaceContainerLow = FluxColors.SurfaceContainerLow,
    surfaceContainer = FluxColors.SurfaceContainer,
    surfaceContainerHigh = FluxColors.SurfaceContainerHigh,
    surfaceContainerHighest = FluxColors.SurfaceContainerHighest,
    outline = FluxColors.Outline,
    outlineVariant = FluxColors.OutlineVariant,
    error = FluxColors.Error,
    onError = FluxColors.OnError,
    errorContainer = FluxColors.ErrorContainer,
    onErrorContainer = FluxColors.OnErrorContainer
)

private val FluxLightScheme = lightColorScheme(
    primary = FluxColors.LightPrimary,
    onPrimary = FluxColors.LightOnPrimary,
    primaryContainer = FluxColors.LightPrimaryContainer,
    onPrimaryContainer = FluxColors.LightOnPrimaryContainer,
    secondary = FluxColors.LightSecondary,
    onSecondary = FluxColors.LightOnSecondary,
    secondaryContainer = FluxColors.LightSecondaryContainer,
    onSecondaryContainer = FluxColors.LightOnSecondaryContainer,
    tertiary = FluxColors.LightTertiary,
    onTertiary = FluxColors.LightOnTertiary,
    tertiaryContainer = FluxColors.LightTertiaryContainer,
    onTertiaryContainer = FluxColors.LightOnTertiaryContainer,
    background = FluxColors.LightBackground,
    onBackground = FluxColors.LightOnBackground,
    surface = FluxColors.LightSurface,
    onSurface = FluxColors.LightOnSurface,
    surfaceVariant = FluxColors.LightSurfaceContainerHighest,
    onSurfaceVariant = FluxColors.LightOnSurfaceVariant,
    surfaceDim = FluxColors.LightSurfaceDim,
    surfaceBright = FluxColors.LightSurfaceBright,
    surfaceContainerLowest = FluxColors.LightSurfaceContainerLowest,
    surfaceContainerLow = FluxColors.LightSurfaceContainerLow,
    surfaceContainer = FluxColors.LightSurfaceContainer,
    surfaceContainerHigh = FluxColors.LightSurfaceContainerHigh,
    surfaceContainerHighest = FluxColors.LightSurfaceContainerHighest,
    outline = FluxColors.LightOutline,
    outlineVariant = FluxColors.LightOutlineVariant,
    error = FluxColors.LightError,
    onError = FluxColors.LightOnError,
    errorContainer = FluxColors.LightErrorContainer,
    onErrorContainer = FluxColors.LightOnErrorContainer
)

@Composable
fun OtimizadorDroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FluxDarkScheme else FluxLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = FluxTypography,
        content = content
    )
}
