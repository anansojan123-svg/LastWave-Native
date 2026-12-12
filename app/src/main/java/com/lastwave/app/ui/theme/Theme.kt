package com.lastwave.app.ui.theme

import android.app.Activity
import android.content.res.Configuration
import android.os.Build
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.createFontFamilyResolver
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.lastwave.app.data.repository.ThemeUiState

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.staticCompositionLocalOf
import com.lastwave.app.data.local.ThemeMode

/** Shared composition local indicating whether the active theme is dark mode. */
val LocalIsDarkTheme = staticCompositionLocalOf { true }
/** Shared composition local indicating whether bottom navigation tabs are hidden. */
val LocalHideNavTabs = staticCompositionLocalOf { false }
/** Settings "Use Bold Font": every text, lyrics included, drawn heavier. */
val LocalUseBoldFont = staticCompositionLocalOf { false }

/** Swallows every haptic request; provided app-wide when Settings > Haptic Feedback is off. */
private object SilentHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

private const val THEME_TRANSITION_MS = 600

/**
 * ColorOS 17 / latest iOS surface language over the artwork-derived accent:
 * true-black (or grouped-grey in light) backgrounds, neutral layered greys
 * for cards and sheets, hairline outlines, and secondary-label grey text.
 * The accent colours still follow the playing artwork; only the neutral
 * surfaces are pinned, so the app reads calm and glassy instead of tinted
 * Material. No real-time blur is added — translucency is faked with these
 * flat layers to protect scroll smoothness.
 */
private fun flowColorScheme(scheme: ColorScheme, isDark: Boolean): ColorScheme =
    if (isDark) scheme.copy(
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF0A0A0C),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF2C2C2E),
        onSurfaceVariant = Color(0xFF98989F),
        surfaceTint = Color(0xFF0A0A0C),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFF232325),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        outline = Color(0xFF38383A),
        outlineVariant = Color(0xFF2C2C2E),
    ) else scheme.copy(
        background = Color(0xFFF2F2F7),
        onBackground = Color(0xFF000000),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF000000),
        surfaceVariant = Color(0xFFE9E9EE),
        onSurfaceVariant = Color(0xFF6C6C70),
        surfaceTint = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF2F2F7),
        surfaceContainer = Color(0xFFFFFFFF),
        surfaceContainerHigh = Color(0xFFE9E9EE),
        surfaceContainerHighest = Color(0xFFDCDCE2),
        outline = Color(0xFFC6C6C8),
        outlineVariant = Color(0xFFE3E3E8),
    )

@Composable
private fun animateColorScheme(target: ColorScheme): ColorScheme {
    @Composable
    fun a(color: Color) = animateColorAsState(color, tween(THEME_TRANSITION_MS), label = "themeColor").value
    return target.copy(
        primary = a(target.primary),
        onPrimary = a(target.onPrimary),
        primaryContainer = a(target.primaryContainer),
        onPrimaryContainer = a(target.onPrimaryContainer),
        inversePrimary = a(target.inversePrimary),
        secondary = a(target.secondary),
        onSecondary = a(target.onSecondary),
        secondaryContainer = a(target.secondaryContainer),
        onSecondaryContainer = a(target.onSecondaryContainer),
        tertiary = a(target.tertiary),
        onTertiary = a(target.onTertiary),
        tertiaryContainer = a(target.tertiaryContainer),
        onTertiaryContainer = a(target.onTertiaryContainer),
        background = a(target.background),
        onBackground = a(target.onBackground),
        surface = a(target.surface),
        onSurface = a(target.onSurface),
        surfaceVariant = a(target.surfaceVariant),
        onSurfaceVariant = a(target.onSurfaceVariant),
        surfaceTint = a(target.surfaceTint),
        surfaceContainerLowest = a(target.surfaceContainerLowest),
        surfaceContainerLow = a(target.surfaceContainerLow),
        surfaceContainer = a(target.surfaceContainer),
        surfaceContainerHigh = a(target.surfaceContainerHigh),
        surfaceContainerHighest = a(target.surfaceContainerHighest),
        outline = a(target.outline),
        outlineVariant = a(target.outlineVariant),
    )
}

/**
 * Wraps the whole app. Supports System Default, Light, and Dark modes.
 * Kyant0 Backdrop captures underlying content into a hardware-accelerated layer
 * shared app-wide; screens add their own sibling sources for local content
 * (nav bar, player, headers).
 */
@Composable
fun LastWaveTheme(
    themeState: ThemeUiState,
    content: @Composable () -> Unit,
) {
    val isSystemDark = isSystemInDarkTheme()
    val isDark = when (themeState.themeMode) {
        ThemeMode.SYSTEM -> isSystemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    // ThemeRepository resolves the scheme (now-playing artwork, else wallpaper
    // Monet on S+), so the UI, widgets and notification agree. Animated so
    // the theme glides between songs instead of jumping.
    val activeColorScheme = flowColorScheme(
        animateColorScheme(
            if (isDark) themeState.darkColorScheme else themeState.lightColorScheme,
        ),
        isDark,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            runCatching {
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    window.isStatusBarContrastEnforced = false
                    window.isNavigationBarContrastEnforced = false
                }
            }
        }
    }

    MaterialExpressiveTheme(
        colorScheme = activeColorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = when {
            !themeState.useCustomFont -> if (themeState.useBoldFont) SystemBoldTypography else SystemTypography
            themeState.useBoldFont -> LastWaveBoldTypography
            else -> LastWaveTypography
        },
        shapes = LastWaveShapes,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            // Settings > Haptic Feedback gates every LocalHapticFeedback call in
            // the app from this single point (the system "touch feedback"
            // setting still applies on top when it is on).
            val systemHaptics = LocalHapticFeedback.current
            val appHaptics = remember(systemHaptics, themeState.uiHaptics) {
                if (themeState.uiHaptics) systemHaptics else SilentHapticFeedback
            }
            // The system font has real weights, so Android's own "Bold text"
            // adjustment thickens it everywhere, even text with an explicit
            // fontWeight. Not used for the app font: its stroke is set by the
            // wght axis above, and adjusting the requested weight would only
            // fake-bold it on top.
            val context = LocalContext.current
            val defaultFontResolver = LocalFontFamilyResolver.current
            val fontResolver = remember(context, themeState.useBoldFont, themeState.useCustomFont, defaultFontResolver) {
                if (themeState.useBoldFont && !themeState.useCustomFont &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ) {
                    val config = Configuration(context.resources.configuration).apply {
                        fontWeightAdjustment = BOLD_FONT_BOOST.toInt()
                    }
                    createFontFamilyResolver(context.createConfigurationContext(config))
                } else {
                    defaultFontResolver
                }
            }
            CompositionLocalProvider(
                LocalDensity provides rememberFittedDensity(),
                LocalFontFamilyResolver provides fontResolver,
                LocalHapticFeedback provides appHaptics,
                LocalLiquidGlass provides themeState.liquidGlass,
                LocalMd3NavBar provides themeState.md3NavBar,
                LocalHideNavTabs provides themeState.hideNavTabs,
                LocalUseBoldFont provides themeState.useBoldFont,
                LocalIsDarkTheme provides isDark,
            ) {
                content()
            }
        }
    }
}

private const val MAX_FONT_SCALE = 1.3f
private const val MIN_LAYOUT_WIDTH_DP = 360f

/**
 * Layouts use fixed dp boxes, so huge system font or a very narrow screen
 * (old phones, large "Display size") overflowed them. Cap the font scale and
 * lay narrow screens out as 360dp wide. Normal setups get the system density untouched.
 */
@Composable
private fun rememberFittedDensity(): Density {
    val density = LocalDensity.current
    val widthDp = LocalConfiguration.current.screenWidthDp.toFloat()
    val shrink = if (widthDp > 0f && widthDp < MIN_LAYOUT_WIDTH_DP) widthDp / MIN_LAYOUT_WIDTH_DP else 1f
    if (shrink == 1f && density.fontScale <= MAX_FONT_SCALE) return density
    return remember(density, shrink) {
        Density(density.density * shrink, density.fontScale.coerceAtMost(MAX_FONT_SCALE))
    }
}
