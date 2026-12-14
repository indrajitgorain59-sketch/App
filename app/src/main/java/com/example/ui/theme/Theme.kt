package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = TerracottaSecondaryLight,
    onSecondary = OnTerracottaLight,
    secondaryContainer = TerracottaContainerLight,
    onSecondaryContainer = OnTerracottaContainerLight,
    tertiary = IndigoTertiaryLight,
    onTertiary = OnIndigoLight,
    tertiaryContainer = IndigoContainerLight,
    onTertiaryContainer = OnIndigoContainerLight,
    background = IvoryBackgroundLight,
    onBackground = CharcoalOnBackgroundLight,
    surface = CreamSurfaceLight,
    onSurface = CharcoalOnBackgroundLight,
    surfaceVariant = ParchmentSurfaceVariantLight,
    onSurfaceVariant = SlateOnSurfaceVariantLight,
    surfaceContainerLowest = CardWhiteLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = CardWhiteLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = WarmOutlineLight,
    outlineVariant = WarmOutlineLight.copy(alpha = 0.6f)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = TerracottaSecondaryDark,
    onSecondary = OnTerracottaDark,
    secondaryContainer = TerracottaContainerDark,
    onSecondaryContainer = OnTerracottaContainerDark,
    tertiary = IndigoTertiaryDark,
    onTertiary = OnIndigoDark,
    tertiaryContainer = IndigoContainerDark,
    onTertiaryContainer = OnIndigoContainerDark,
    background = MidnightBackgroundDark,
    onBackground = CrispOnBackgroundDark,
    surface = MidnightSurfaceDark,
    onSurface = CrispOnBackgroundDark,
    surfaceVariant = MidnightSurfaceVariantDark,
    onSurfaceVariant = MutedOnSurfaceVariantDark,
    surfaceContainerLowest = MidnightBackgroundDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = MidnightSurfaceDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = MidnightOutlineDark,
    outlineVariant = MidnightOutlineDark.copy(alpha = 0.6f)
)

val SkilloraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun SkilloraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SkilloraTypography,
        shapes = SkilloraShapes,
        content = content
    )
}
