package com.norvek.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.norvek.app.designsystem.AgColors

private val LightColorScheme = lightColorScheme(
    primary = AgColors.Black,
    onPrimary = AgColors.White,
    primaryContainer = AgColors.Gray100,
    onPrimaryContainer = AgColors.Black,
    secondary = AgColors.Accent,
    onSecondary = AgColors.White,
    secondaryContainer = AgColors.Accent.copy(alpha = 0.08f),
    onSecondaryContainer = AgColors.Accent,
    tertiary = AgColors.Gray600,
    onTertiary = AgColors.White,
    tertiaryContainer = AgColors.Gray100,
    onTertiaryContainer = AgColors.Black,
    error = AgColors.Error,
    onError = AgColors.White,
    errorContainer = AgColors.Error.copy(alpha = 0.08f),
    onErrorContainer = AgColors.Error,
    background = AgColors.White,
    onBackground = AgColors.Black,
    surface = AgColors.Surface,
    onSurface = AgColors.Black,
    surfaceVariant = AgColors.Gray100,
    onSurfaceVariant = AgColors.Gray600,
    outline = AgColors.Gray300,
    outlineVariant = AgColors.Border,
    inverseSurface = AgColors.Black,
    inverseOnSurface = AgColors.White,
    inversePrimary = AgColors.Gray300,
    surfaceContainerLowest = AgColors.White,
    surfaceContainerLow = AgColors.Surface,
    surfaceContainer = AgColors.Surface,
    surfaceContainerHigh = AgColors.Gray100,
    surfaceContainerHighest = AgColors.Gray200,
    scrim = AgColors.Black.copy(alpha = 0.32f),
)

private val DarkColorScheme = darkColorScheme(
    primary = AgColors.White,
    onPrimary = AgColors.Black,
    primaryContainer = AgColors.Gray800,
    onPrimaryContainer = AgColors.White,
    secondary = AgColors.Accent,
    onSecondary = AgColors.White,
    secondaryContainer = AgColors.Accent.copy(alpha = 0.15f),
    onSecondaryContainer = AgColors.Accent,
    tertiary = AgColors.Gray400,
    onTertiary = AgColors.Black,
    tertiaryContainer = AgColors.Gray800,
    onTertiaryContainer = AgColors.White,
    error = AgColors.Error,
    onError = AgColors.White,
    errorContainer = AgColors.Error.copy(alpha = 0.15f),
    onErrorContainer = AgColors.Error,
    background = AgColors.Black,
    onBackground = AgColors.White,
    surface = AgColors.Gray900,
    onSurface = AgColors.White,
    surfaceVariant = AgColors.Gray800,
    onSurfaceVariant = AgColors.Gray400,
    outline = AgColors.Gray600,
    outlineVariant = AgColors.Gray800,
    inverseSurface = AgColors.White,
    inverseOnSurface = AgColors.Black,
    inversePrimary = AgColors.Gray800,
    surfaceContainerLowest = AgColors.Black,
    surfaceContainerLow = AgColors.Gray900,
    surfaceContainer = AgColors.Gray900,
    surfaceContainerHigh = AgColors.Gray800,
    surfaceContainerHighest = AgColors.Gray700,
    scrim = AgColors.Black.copy(alpha = 0.40f),
)

@Composable
fun NorvekTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content,
    )
}
