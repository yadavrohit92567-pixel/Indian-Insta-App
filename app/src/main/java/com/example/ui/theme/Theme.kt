package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IndianInstaColorScheme =
  lightColorScheme(
    primary = SaffronOrange,
    onPrimary = PureWhite,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = SaffronOrangeDeep,
    secondary = IndiaGreen,
    onSecondary = PureWhite,
    secondaryContainer = IndiaGreenContainer,
    onSecondaryContainer = IndiaGreenDeep,
    tertiary = AshokaNavy,
    onTertiary = PureWhite,
    background = IvoryCanvas,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = SoftWarmSurface,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = IvoryCanvas,
    surfaceContainer = SoftWarmSurface,
    surfaceContainerHigh = PureWhite,
    outline = CrispDivider,
    outlineVariant = CrispDivider,
    error = ErrorCrimson,
    onError = PureWhite,
  )

private val IndianInstaShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
  )

@Composable
fun IndianInstaTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = IndianInstaColorScheme,
    typography = IndianInstaTypography,
    shapes = IndianInstaShapes,
    content = content,
  )
}
