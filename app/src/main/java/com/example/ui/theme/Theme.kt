package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class ArenaExtendedColors(
    val freeFireAccent: Color,
    val freeFireContainer: Color,
    val bgmiAccent: Color,
    val bgmiContainer: Color,
    val victoryGold: Color,
    val emeraldSuccess: Color,
    val emeraldContainer: Color,
    val cardBorder: Color,
    val cardSurfaceElevated: Color,
)

private val DarkExtendedColors = ArenaExtendedColors(
    freeFireAccent = BlazingAmber,
    freeFireContainer = BlazingAmberContainer,
    bgmiAccent = ElectricCyan,
    bgmiContainer = ElectricCyanContainer,
    victoryGold = VictoryGold,
    emeraldSuccess = NeonEmerald,
    emeraldContainer = NeonEmeraldContainer,
    cardBorder = ArenaBorder,
    cardSurfaceElevated = ArenaSurfaceHighest,
)

private val LightExtendedColors = ArenaExtendedColors(
    freeFireAccent = AmberDeep,
    freeFireContainer = Color(0xFFFFE4D1),
    bgmiAccent = CyanDeep,
    bgmiContainer = Color(0xFFD6F7FB),
    victoryGold = Color(0xFFC68A00),
    emeraldSuccess = EmeraldDeep,
    emeraldContainer = Color(0xFFD6F7E5),
    cardBorder = LightBorder,
    cardSurfaceElevated = LightSurfaceVariant,
)

val LocalArenaColors = staticCompositionLocalOf { DarkExtendedColors }

private val ArenaDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = Color(0xFF001C22),
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = Color(0xFFD8FAFF),
    secondary = BlazingAmber,
    onSecondary = Color(0xFF240B00),
    secondaryContainer = BlazingAmberContainer,
    onSecondaryContainer = Color(0xFFFFE6D1),
    tertiary = VictoryGold,
    onTertiary = Color(0xFF241A00),
    background = ArenaVoid,
    onBackground = TextPrimaryDark,
    surface = ArenaSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainer = ArenaSurface,
    surfaceContainerHigh = ArenaSurfaceElevated,
    surfaceContainerHighest = ArenaSurfaceHighest,
    outline = ArenaBorder,
    error = CrimsonAlert,
    onError = Color(0xFF3A000E),
    errorContainer = CrimsonAlertContainer,
    onErrorContainer = Color(0xFFFFE5EA),
)

private val ArenaLightColorScheme = lightColorScheme(
    primary = CyanDeep,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F7FB),
    onPrimaryContainer = Color(0xFF00323A),
    secondary = AmberDeep,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE4D1),
    onSecondaryContainer = Color(0xFF3A1600),
    tertiary = Color(0xFFC68A00),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = Color(0xFFDCE4F0),
    outline = LightBorder,
    error = Color(0xFFBA1A3A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD9),
    onErrorContainer = Color(0xFF41000B),
)

object ArenaTheme {
    val extended: ArenaExtendedColors
        @Composable get() = LocalArenaColors.current
}

@Composable
fun EsportsArenaTheme(
    darkTheme: Boolean = true, // Signature dark esports arena look by default
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = darkTheme || systemDark
    val colorScheme = if (useDark) ArenaDarkColorScheme else ArenaLightColorScheme
    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDark
            }
        }
    }

    CompositionLocalProvider(LocalArenaColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ArenaTypography,
            content = content,
        )
    }
}
