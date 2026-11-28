package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp

val LocalReduceMotion = staticCompositionLocalOf { false }
val LocalMonoTextStyle = staticCompositionLocalOf { monoBodyStyle(false) }

private val WaeDarkColorScheme = darkColorScheme(
    primary = SignalCyan,
    onPrimary = VoidNavy,
    primaryContainer = SignalCyanDim,
    onPrimaryContainer = CoolWhite,
    secondary = SignalViolet,
    onSecondary = VoidNavy,
    secondaryContainer = SignalVioletDim,
    onSecondaryContainer = CoolWhite,
    tertiary = VerifiedTeal,
    onTertiary = VoidNavy,
    tertiaryContainer = VerifiedTealDim,
    onTertiaryContainer = CoolWhite,
    background = VoidNavy,
    onBackground = CoolWhite,
    surface = DeepSlate,
    onSurface = CoolWhite,
    surfaceVariant = ElevatedSlate,
    onSurfaceVariant = SlateMuted,
    outline = GlassBorder,
    outlineVariant = SubtleDivider,
    error = AlertCoral,
    onError = VoidNavy,
    errorContainer = AlertCoralDim,
    onErrorContainer = CoolWhite
)

private val WaeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WaeSignalTheme(
    reduceMotion: Boolean = false,
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    val typography = createWaeTypography(largeText)
    val monoStyle = monoBodyStyle(largeText)
    CompositionLocalProvider(
        LocalReduceMotion provides reduceMotion,
        LocalMonoTextStyle provides monoStyle
    ) {
        MaterialTheme(
            colorScheme = WaeDarkColorScheme,
            typography = typography,
            shapes = WaeShapes,
            content = content
        )
    }
}
