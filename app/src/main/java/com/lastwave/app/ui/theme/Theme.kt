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
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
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
import com.lastwave.app.data.local.AppFont
import com.lastwave.app.data.local.ThemeMode

/** Shared composition local indicating whether the active theme is dark mode. */
val LocalIsDarkTheme = staticCompositionLocalOf { true }
/** Shared composition local indicating whether bottom navigation tabs are hidden. */
val LocalHideNavTabs = staticCompositionLocalOf { false }
/** Selected custom app typeface (Settings > Appearance > App Font). */
val LocalAppFont = staticCompositionLocalOf { AppFont.GOOGLE_SANS_FLEX }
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
    // Monet on S+), so the UI, widgets and notification agree. Not animated: the
    // scheme is a static local, so each animation frame recomposed the whole app
    // and froze the full player opening on a new song for ~0.5 s. an_crz neutral
    // surfaces are pinned over it via flowColorScheme.
    val activeColorScheme = flowColorScheme(
        if (isDark) themeState.darkColorScheme else themeState.lightColorScheme,
        isDark,
    )

    // A screen that paints its own surface (the full player) can state what its bar
    // icons need; this theme is still the one place that writes the window, so a
    // theme update re-applies the override instead of undoing it.
    val darkIconsOverride by SystemBarIconAppearance.darkIconsOverride.collectAsState()
    val darkIcons = darkIconsOverride ?: !isDark

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            runCatching {
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkIcons
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = darkIcons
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
        typography = appTypography(themeState.appFont, themeState.useBoldFont),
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
                LocalLiquidTabsNavBar provides themeState.liquidTabsNavBar,
                LocalHideNavTabs provides themeState.hideNavTabs,
                LocalAppFont provides themeState.appFont,
                LocalUseBoldFont provides themeState.useBoldFont,
                LocalIsDarkTheme provides isDark,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(
                                    androidx.compose.ui.input.pointer.PointerEventPass.Initial,
                                )
                                val change = event.changes.firstOrNull()
                                if (change != null && change.pressed && !change.previousPressed) {
                                    com.lastwave.app.ui.common.ExpressiveMotion.lastTouchX =
                                        (change.position.x / size.width).coerceIn(0f, 1f)
                                    com.lastwave.app.ui.common.ExpressiveMotion.lastTouchY =
                                        (change.position.y / size.height).coerceIn(0f, 1f)
                                }
                            }
                        }
                    },
                ) {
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
 * Starry universe backdrop: seeded stars with a slow twinkle, faint
 * nebula washes and an occasional shooting star. One float drives the
 * canvas; star positions are fixed by seed so nothing jumps.
 */
@Composable
private fun ButterflyBackground() {
    val transition = rememberInfiniteTransition(label = "universe")
    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "universeTwinkle",
    )
    val stars = remember {
        val random = kotlin.random.Random(42)
        List(220) {
            Triple(random.nextFloat(), random.nextFloat(), random.nextFloat())
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        // Nebula washes
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF2B1B69).copy(alpha = 0.20f), Color.Transparent),
                center = Offset(w * 0.22f, h * 0.18f), radius = w * 0.75f,
            ),
            radius = w * 0.75f, center = Offset(w * 0.22f, h * 0.18f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0B3D66).copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.55f), radius = w * 0.70f,
            ),
            radius = w * 0.70f, center = Offset(w * 0.85f, h * 0.55f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF4A0E2E).copy(alpha = 0.12f), Color.Transparent),
                center = Offset(w * 0.45f, h * 0.88f), radius = w * 0.65f,
            ),
            radius = w * 0.65f, center = Offset(w * 0.45f, h * 0.88f),
        )
        // Stars: size/alpha by seed, twinkle phase offset per star
        for ((fx, fy, seed) in stars) {
            val phase = (seed * 6.283f + twinkle * 6.283f)
            val glow = 0.55f + 0.45f * kotlin.math.sin(phase)
            val radius = 0.8f + seed * 1.9f
            val tint = when {
                seed > 0.92f -> Color(0xFFFFE3B3)
                seed > 0.80f -> Color(0xFFBFE3FF)
                else -> Color.White
            }
            drawCircle(
                color = tint.copy(alpha = (0.25f + 0.55f * seed) * glow),
                radius = radius,
                center = Offset(fx * w, fy * h),
            )
            if (seed > 0.94f) {
                drawCircle(
                    color = tint.copy(alpha = 0.10f * glow),
                    radius = radius * 4f,
                    center = Offset(fx * w, fy * h),
                )
            }
        }
        // Shooting star crossing during the last fifth of each cycle
        val shoot = ((twinkle - 0.8f) / 0.2f).coerceIn(0f, 1f)
        if (shoot > 0f) {
            val sx = w * (0.15f + 0.55f * shoot)
            val sy = h * (0.08f + 0.22f * shoot)
            drawLine(
                color = Color.White.copy(alpha = 0.55f * (1f - shoot)),
                start = Offset(sx, sy),
                end = Offset(sx - w * 0.14f, sy - h * 0.055f),
                strokeWidth = 2.2f,
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
        }
    }
}
