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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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

private const val THEME_TRANSITION_MS = 250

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
        primary = Color(0xFF0A84FF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFF0B2A4A),
        onPrimaryContainer = Color(0xFFBFE0FF),
        secondary = Color(0xFF64D2FF),
        onSecondary = Color(0xFF00222E),
        secondaryContainer = Color(0xFF12303A),
        onSecondaryContainer = Color(0xFFBDEBFF),
        tertiary = Color(0xFFFF375F),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFF4A0E1E),
        onTertiaryContainer = Color(0xFFFFC7D3),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF0A0A0C),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF3A3A3C),
        onSurfaceVariant = Color(0xFF98989F),
        surfaceTint = Color(0xFF0A0A0C),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFF232325),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        outline = Color(0xFF8E8E93),
        outlineVariant = Color(0xFF2C2C2E),
    ) else scheme.copy(
        primary = Color(0xFF007AFF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD6EBFF),
        onPrimaryContainer = Color(0xFF003A75),
        secondary = Color(0xFF32ADE6),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD9F2FC),
        onSecondaryContainer = Color(0xFF00455E),
        tertiary = Color(0xFFFF2D55),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFD9E1),
        onTertiaryContainer = Color(0xFF75001C),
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
        outline = Color(0xFFA7A7AC),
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
                Box(modifier = Modifier.fillMaxSize()) {
                    content()
                    // Drawn above the screens (which paint opaque backgrounds)
                    // at low alpha; Canvas takes no touch input, so taps pass
                    // through to the UI underneath.
                    if (isDark) ButterflyBackground()
                }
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

/**
 * Original glowing-butterfly backdrop (inspired by the user's reference,
 * drawn natively — no copied artwork). Static on purpose: a slow ambient
 * image behind the UI with zero per-frame cost, so it cannot add jitter.
 * Sits low in the frame, dimmed, with faint orbital rings.
 */
@Composable
private fun ButterflyBackground() {
    // Slow wing flap + glow breathing, like the reference. One float drives
    // the whole canvas; nothing else recomposes.
    val transition = rememberInfiniteTransition(label = "butterfly")
    val flap by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "butterflyFlap",
    )
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.72f
        val wingW = w * 0.40f * (0.80f + 0.20f * flap)
        val wingH = h * 0.20f
        // Orbital rings
        listOf(0.30f, 0.42f, 0.55f).forEachIndexed { i, f ->
            drawCircle(
                color = Color(0xFF3D6BFF).copy(alpha = 0.10f - i * 0.025f),
                radius = w * f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2f),
            )
        }
        // Wings: mirrored bezier shapes, ice-blue core to deep blue edge
        for (side in listOf(-1f, 1f)) {
            val upper = Path().apply {
                moveTo(cx, cy)
                cubicTo(
                    cx + side * wingW * 0.25f, cy - wingH * 1.15f,
                    cx + side * wingW * 0.95f, cy - wingH * 1.05f,
                    cx + side * wingW, cy - wingH * 0.25f,
                )
                cubicTo(
                    cx + side * wingW * 0.80f, cy + wingH * 0.30f,
                    cx + side * wingW * 0.30f, cy + wingH * 0.25f,
                    cx, cy,
                )
                close()
            }
            val lower = Path().apply {
                moveTo(cx, cy + wingH * 0.12f)
                cubicTo(
                    cx + side * wingW * 0.55f, cy + wingH * 0.30f,
                    cx + side * wingW * 0.78f, cy + wingH * 0.95f,
                    cx + side * wingW * 0.42f, cy + wingH * 1.25f,
                )
                cubicTo(
                    cx + side * wingW * 0.15f, cy + wingH * 1.05f,
                    cx + side * wingW * 0.05f, cy + wingH * 0.55f,
                    cx, cy + wingH * 0.12f,
                )
                close()
            }
            val brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFBFE3FF).copy(alpha = 0.22f),
                    Color(0xFF4D8DFF).copy(alpha = 0.13f),
                    Color(0xFF1B2A6B).copy(alpha = 0.05f),
                ),
                center = Offset(cx, cy),
                radius = wingW * 1.15f,
            )
            drawPath(upper, brush)
            drawPath(lower, brush)
            drawPath(upper, Color(0xFF9CC8FF).copy(alpha = 0.28f), style = Stroke(width = 1.4f))
            drawPath(lower, Color(0xFF9CC8FF).copy(alpha = 0.22f), style = Stroke(width = 1.4f))
        }
        // Body + glow core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFE8F4FF).copy(alpha = 0.38f + 0.22f * flap), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.16f,
            ),
            radius = w * 0.16f,
            center = Offset(cx, cy),
        )
        drawLine(
            color = Color(0xFFDCEEFF).copy(alpha = 0.65f),
            start = Offset(cx, cy - wingH * 0.55f),
            end = Offset(cx, cy + wingH * 0.95f),
            strokeWidth = 3f,
        )
    }
}
