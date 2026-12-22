package com.lastwave.app.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import com.lastwave.app.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The full-screen "this screen is loading" state, shared across Genres and
 * Search (and anywhere else a whole screen — not just one row or button —
 * is waiting on a first load). Uses Material 3 Expressive's morphing
 * [ContainedLoadingIndicator].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveLoadingIndicator(message: String? = null, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // The app logo itself, breathing while the screen loads.
            val pulse by rememberInfiniteTransition(label = "logoPulse").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1100),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "logoPulseValue",
            )
            val spin by rememberInfiniteTransition(label = "logoSpin").animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 3200, easing = androidx.compose.animation.core.LinearEasing),
                ),
                label = "logoSpinValue",
            )
            Icon(
                painter = painterResource(R.drawable.ic_launcher_logo),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(84.dp).graphicsLayer {
                    val scale = 0.92f + 0.13f * pulse
                    scaleX = scale
                    scaleY = scale
                    alpha = 0.65f + 0.35f * pulse
                    rotationZ = spin
                },
            )
            if (!message.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Compact shared loader for pagination, buttons and row-level work. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveInlineLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 22.dp,
    @Suppress("UNUSED_PARAMETER") strokeWidth: Dp = 2.5.dp,
) {
    // Hidden but still composed (e.g. the mini player under the full player): keep the space, stop the loop.
    if (!LocalAmbientAnimationsActive.current) {
        Spacer(modifier.size(size))
        return
    }
    LoadingIndicator(
        modifier = modifier.size(size),
        color = color,
    )
}
