package com.norvek.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.norvek.app.designsystem.Skin
import com.norvek.app.designsystem.TypeScale

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Normal,
        fontSize = TypeScale.giant,
        lineHeight = TypeScale.giant * 1.2f,
    ),
    displayMedium = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Normal,
        fontSize = TypeScale.huge,
        lineHeight = TypeScale.huge * 1.2f,
    ),
    displaySmall = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Normal,
        fontSize = TypeScale.xxxl,
        lineHeight = TypeScale.xxxl * 1.25f,
    ),
    headlineLarge = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.SemiBold,
        fontSize = TypeScale.xxxl,
        lineHeight = TypeScale.xxxl * 1.25f,
    ),
    headlineMedium = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.SemiBold,
        fontSize = TypeScale.xxl,
        lineHeight = TypeScale.xxl * 1.3f,
    ),
    headlineSmall = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.SemiBold,
        fontSize = TypeScale.xl,
        lineHeight = TypeScale.xl * 1.3f,
    ),
    titleLarge = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.SemiBold,
        fontSize = TypeScale.lg,
        lineHeight = TypeScale.lg * 1.3f,
    ),
    titleMedium = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.SemiBold,
        fontSize = TypeScale.base,
        lineHeight = TypeScale.base * 1.3f,
    ),
    titleSmall = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Medium,
        fontSize = TypeScale.sm,
        lineHeight = TypeScale.sm * 1.3f,
    ),
    bodyLarge = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Normal,
        fontSize = TypeScale.md,
        lineHeight = TypeScale.md * 1.7f,
    ),
    bodyMedium = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Normal,
        fontSize = TypeScale.base,
        lineHeight = TypeScale.base * 1.6f,
    ),
    bodySmall = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Normal,
        fontSize = TypeScale.sm,
        lineHeight = TypeScale.sm * 1.5f,
    ),
    labelLarge = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.SemiBold,
        fontSize = TypeScale.sm,
        lineHeight = TypeScale.sm * 1.2f,
    ),
    labelMedium = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Medium,
        fontSize = TypeScale.xs,
        lineHeight = TypeScale.xs * 1.2f,
    ),
    labelSmall = TextStyle(
        fontFamily = Skin.Typeface,
        fontWeight = FontWeight.Medium,
        fontSize = TypeScale.xs,
        lineHeight = TypeScale.xs * 1.2f,
    ),
)
