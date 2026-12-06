package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val FactlandColorScheme = darkColorScheme(
    primary = NeonCrimson,
    onPrimary = PureWhite,
    primaryContainer = DeepCrimson,
    onPrimaryContainer = PureWhite,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = ObsidianElevated,
    onSecondaryContainer = PureWhite,
    tertiary = NeonCrimson,
    onTertiary = PureWhite,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = ObsidianCard,
    onSurface = PureWhite,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = MutedGray,
    outline = DividerDark,
    outlineVariant = DividerDark,
    error = NeonCrimson,
    onError = PureWhite,
)

val FactlandShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val LocalAnimationsEnabled = staticCompositionLocalOf { true }
val LocalCompactCards = staticCompositionLocalOf { false }

@Composable
fun FactlandTheme(
    fontScale: Float = 1.0f,
    lineHeightMultiplier: Float = 1.0f,
    animationsEnabled: Boolean = true,
    compactCards: Boolean = false,
    content: @Composable () -> Unit,
) {
    val typography = createFactlandTypography(fontScale, lineHeightMultiplier)
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalAnimationsEnabled provides animationsEnabled,
        LocalCompactCards provides compactCards,
    ) {
        MaterialTheme(
            colorScheme = FactlandColorScheme,
            typography = typography,
            shapes = FactlandShapes,
            content = content,
        )
    }
}
