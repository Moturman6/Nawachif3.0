package com.example.ui.theme

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode

@Immutable
data class NawashefGlassColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val navBarBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val accent: Color,
    val accentSoft: Color
)

private val LightGlassPalette = NawashefGlassColors(
    isDark = false,
    bgTop = IceBlue,
    bgMid = AppBackgroundLight,
    bgBottom = Color(0xFFE7F1F7),
    orbPrimary = SkyBlue.copy(alpha = 0.14f),
    orbSecondary = PrimaryBlue.copy(alpha = 0.08f),
    glassSurface = LightGlassSurface,
    glassSurfaceElevated = LightGlassSurfaceElevated,
    glassBorderTop = LightGlassBorderTop,
    glassBorderBottom = LightGlassBorderBottom,
    navBarBackground = Color(0xF5FFFFFF),
    textPrimary = DarkText,
    textSecondary = SecondaryText,
    success = SuccessGreen,
    warning = WarningAmber,
    error = ErrorCoral,
    accent = PrimaryBlue,
    accentSoft = IceBlue
)

private val DarkGlassPalette = NawashefGlassColors(
    isDark = true,
    bgTop = DeepNavy,
    bgMid = MidnightNavy,
    bgBottom = Color(0xFF10324E),
    orbPrimary = PrimaryBlue.copy(alpha = 0.16f),
    orbSecondary = SkyBlue.copy(alpha = 0.09f),
    glassSurface = DarkGlassSurface,
    glassSurfaceElevated = DarkGlassSurfaceElevated,
    glassBorderTop = DarkGlassBorderTop,
    glassBorderBottom = DarkGlassBorderBottom,
    navBarBackground = Color(0xF00B263D),
    textPrimary = PureWhite,
    textSecondary = SecondaryTextDark,
    success = SuccessMint,
    warning = GoldPremium,
    error = Color(0xFFFF7582),
    accent = SkyBlue,
    accentSoft = Color(0xFF163D5C)
)

private val NawashefLightScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = PureWhite,
    primaryContainer = IceBlue,
    onPrimaryContainer = NavyBlue,
    secondary = NavyBlue,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFD5EBF5),
    onSecondaryContainer = DarkText,
    tertiary = SuccessGreen,
    onTertiary = PureWhite,
    background = AppBackgroundLight,
    onBackground = DarkText,
    surface = PureWhite,
    onSurface = DarkText,
    surfaceVariant = IceBlue,
    onSurfaceVariant = SecondaryText,
    outline = LightGlassBorderBottom,
    error = ErrorCoral,
    onError = PureWhite
)

private val NawashefDarkScheme = darkColorScheme(
    primary = SkyBlue,
    onPrimary = DeepNavy,
    primaryContainer = NavyBlue,
    onPrimaryContainer = IceBlue,
    secondary = PrimaryBlue,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFF144263),
    onSecondaryContainer = PureWhite,
    tertiary = SuccessMint,
    onTertiary = DeepNavy,
    background = DeepNavy,
    onBackground = PureWhite,
    surface = MidnightNavy,
    onSurface = PureWhite,
    surfaceVariant = NavyBlue,
    onSurfaceVariant = SecondaryTextDark,
    outline = DarkGlassBorderTop,
    error = Color(0xFFFF7582),
    onError = DeepNavy
)

val LocalGlassColors = staticCompositionLocalOf { LightGlassPalette }
val LocalReducedMotion = staticCompositionLocalOf { false }
val LocalIsArabic = staticCompositionLocalOf { true }

@Composable
fun NawashefTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.ARABIC,
    userReducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }

    val context = LocalContext.current
    val systemReduced = try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    } catch (_: Exception) {
        false
    }
    val reducedMotion = userReducedMotion || systemReduced

    val targetGlass = if (useDark) DarkGlassPalette else LightGlassPalette
    val animDuration = if (reducedMotion) 0 else 280

    val bgTop = animateColorAsState(targetGlass.bgTop, tween(animDuration), label = "bgTop").value
    val bgMid = animateColorAsState(targetGlass.bgMid, tween(animDuration), label = "bgMid").value
    val bgBottom = animateColorAsState(targetGlass.bgBottom, tween(animDuration), label = "bgBottom").value
    val glassSurface = animateColorAsState(targetGlass.glassSurface, tween(animDuration), label = "glassSurface").value
    val textPrimary = animateColorAsState(targetGlass.textPrimary, tween(animDuration), label = "textPrimary").value

    val animatedGlass = targetGlass.copy(
        bgTop = bgTop,
        bgMid = bgMid,
        bgBottom = bgBottom,
        glassSurface = glassSurface,
        textPrimary = textPrimary
    )

    val isArabic = when (language) {
        AppLanguage.ARABIC -> true
        AppLanguage.ENGLISH -> false
        AppLanguage.SYSTEM -> context.resources.configuration.locales[0]?.language == "ar"
    }

    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val colorScheme: ColorScheme = if (useDark) NawashefDarkScheme else NawashefLightScheme

    CompositionLocalProvider(
        LocalGlassColors provides animatedGlass,
        LocalReducedMotion provides reducedMotion,
        LocalIsArabic provides isArabic,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildNawashefTypography(isArabic),
            content = content
        )
    }
}
