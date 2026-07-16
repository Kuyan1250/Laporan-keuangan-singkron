package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ProfessionalLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = TextInverse,
    primaryContainer = EmeraldTertiary,
    onPrimaryContainer = Color(0xFF001D36),
    secondary = EmeraldSecondary,
    onSecondary = TextInverse,
    tertiary = GoldSavings,
    onTertiary = TextInverse,
    background = SlateDarkBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFE0E2EC),
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    error = MoneyExpense,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We enforce the beautiful "Professional Polish" Light theme for consistency
    val colorScheme = ProfessionalLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
