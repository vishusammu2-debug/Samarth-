package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val NuetronDarkColorScheme = darkColorScheme(
    primary = NuetronElectricBlue,
    onPrimary = Color.White,
    primaryContainer = NuetronDeepSlate,
    onPrimaryContainer = NuetronIcyCyan,
    secondary = NuetronIcyCyan,
    onSecondary = NuetronObsidian,
    secondaryContainer = NuetronMidnightNavy,
    onSecondaryContainer = NuetronSilver,
    tertiary = NuetronViolet,
    onTertiary = Color.White,
    background = NuetronObsidian,
    onBackground = NuetronSilver,
    surface = NuetronMidnightNavy,
    onSurface = NuetronSilver,
    surfaceVariant = NuetronDeepSlate,
    onSurfaceVariant = NuetronMutedSilver,
    outline = NuetronGlassBorder,
    error = NuetronCrimson,
    onError = Color.White
)

@Composable
fun NuetronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NuetronDarkColorScheme,
        typography = NuetronTypography,
        content = content
    )
}

@Composable
fun NuetronBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    NuetronObsidian,
                    NuetronMidnightNavy,
                    NuetronObsidian
                )
            )
        ),
        content = content
    )
}

@Composable
fun NuetronGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = NuetronGlassBorder,
    containerColor: Color = NuetronGlassSurface,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp,
        content = content
    )
}
