package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class LiquidGlassTokens(
    val isDark: Boolean,
    val background: Color,
    val glassFill: Color,
    val glassFillSubtle: Color,
    val glassFillStrong: Color,
    val borderTop: Color,
    val borderBottom: Color,
    val highlightGlow: Color,
    val accentCyan: Color,
    val accentIndigo: Color,
    val accentGold: Color,
    val accentEmerald: Color,
    val accentCoral: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val navBarFill: Color
)

private val DarkLiquidGlassTokens = LiquidGlassTokens(
    isDark = true,
    background = ObsidianBg,
    glassFill = GlassFillDark,
    glassFillSubtle = GlassFillDarkSubtle,
    glassFillStrong = GlassFillDarkStrong,
    borderTop = GlassBorderTopDark,
    borderBottom = GlassBorderBottomDark,
    highlightGlow = GlassHighlightDark,
    accentCyan = PrismCyan,
    accentIndigo = PrismIndigo,
    accentGold = SaffronGold,
    accentEmerald = EmeraldShield,
    accentCoral = CoralAlert,
    textPrimary = TextOnDark,
    textSecondary = TextSecondaryDark,
    textTertiary = TextTertiaryDark,
    orbPrimary = Color(0x402B6CFF),
    orbSecondary = Color(0x3638D9FF),
    orbTertiary = Color(0x28FFB547),
    navBarFill = Color(0xCC0D1528)
)

private val LightLiquidGlassTokens = LiquidGlassTokens(
    isDark = false,
    background = PearlBg,
    glassFill = GlassFillLight,
    glassFillSubtle = GlassFillLightSubtle,
    glassFillStrong = GlassFillLightStrong,
    borderTop = GlassBorderTopLight,
    borderBottom = GlassBorderBottomLight,
    highlightGlow = GlassHighlightLight,
    accentCyan = PrismCyanDark,
    accentIndigo = PrismIndigoDark,
    accentGold = SaffronGoldDeep,
    accentEmerald = EmeraldDeep,
    accentCoral = CoralDeep,
    textPrimary = TextOnLight,
    textSecondary = TextSecondaryLight,
    textTertiary = TextTertiaryLight,
    orbPrimary = Color(0x2A38BDF8),
    orbSecondary = Color(0x226366F1),
    orbTertiary = Color(0x20F59E0B),
    navBarFill = Color(0xDCF8FAFF)
)

val LocalLiquidGlass = staticCompositionLocalOf { DarkLiquidGlassTokens }

private val DarkColorScheme = darkColorScheme(
    primary = PrismCyan,
    onPrimary = ObsidianBg,
    primaryContainer = Color(0xFF0E3A54),
    onPrimaryContainer = Color(0xFFBDF2FF),
    secondary = PrismIndigo,
    onSecondary = ObsidianBg,
    secondaryContainer = Color(0xFF212B5C),
    onSecondaryContainer = Color(0xFFD9DEFF),
    tertiary = SaffronGold,
    onTertiary = ObsidianBg,
    tertiaryContainer = Color(0xFF4B320B),
    onTertiaryContainer = Color(0xFFFFE5B8),
    background = ObsidianBg,
    onBackground = TextOnDark,
    surface = ObsidianSurface,
    onSurface = TextOnDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = Color(0x40FFFFFF),
    outlineVariant = Color(0x1EFFFFFF),
    error = CoralAlert,
    onError = Color(0xFF3A0710)
)

private val LightColorScheme = lightColorScheme(
    primary = PrismCyanDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3F2FC),
    onPrimaryContainer = Color(0xFF00283A),
    secondary = PrismIndigoDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E6FF),
    onSecondaryContainer = Color(0xFF101B5E),
    tertiary = SaffronGoldDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE9C7),
    onTertiaryContainer = Color(0xFF3A2000),
    background = PearlBg,
    onBackground = TextOnLight,
    surface = PearlSurface,
    onSurface = TextOnLight,
    surfaceVariant = PearlSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0x5564748B),
    outlineVariant = Color(0x2894A3B8),
    error = CoralDeep,
    onError = Color.White
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun KoshVaultTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val glassTokens = if (darkTheme) DarkLiquidGlassTokens else LightLiquidGlassTokens

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalLiquidGlass provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
