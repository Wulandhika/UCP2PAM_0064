package com.example.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FarmColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = PureWhite,
    primaryContainer = SageGreen,
    onPrimaryContainer = DarkForest,

    secondary = EarthBrown,
    onSecondary = PureWhite,
    secondaryContainer = LightBrown,
    onSecondaryContainer = EarthBrown,

    tertiary = LeafGreen,
    onTertiary = PureWhite,

    background = Cream,
    onBackground = TextDark,

    surface = WarmWhite,
    onSurface = TextDark,
    surfaceVariant = LightSage,
    onSurfaceVariant = TextSecondary,

    outline = BorderColor,
    error = ErrorRed,
    onError = PureWhite
)

@Composable
fun TernakkuTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FarmColorScheme,
        typography = Typography,
        content = content
    )
}