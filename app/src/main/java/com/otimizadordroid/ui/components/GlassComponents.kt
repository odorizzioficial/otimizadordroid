package com.otimizadordroid.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** User-adjustable "how see-through the glass looks" (0.1f-0.9f), set in Configurações
 *  > Aparência and provided app-wide from MainActivity - GlassCard reads this instead
 *  of a fixed constant so the slider actually changes every card's look at once. */
val LocalGlassOpacity = compositionLocalOf { 0.35f }

/** Whether "Efeito Vidro" is on - when off, GlassCard renders as a plain, mostly solid
 *  card (no sheen gradient, no gradient border) instead of skipping just the animated
 *  background. That's both a simpler look and genuinely cheaper to draw, which is the
 *  whole point of the toggle for older/weaker phones. */
val LocalGlassEffectsEnabled = compositionLocalOf { true }

/** The translucent glass container used for almost every surface in the app. Includes
 *  a soft diagonal sheen (a classic glass/frosted-panel highlight) for a bit of real
 *  depth without needing actual backdrop blur, which isn't something Compose supports
 *  natively without a third-party rendering library. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    active: Boolean = false,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val opacity = LocalGlassOpacity.current
    val glassEnabled = LocalGlassEffectsEnabled.current

    // GlassCard is used everywhere (every list row, every settings section), so during
    // scrolling or frequent recomposition it was rebuilding these Brush/Color objects
    // every single time even though they only ever depend on `active`, the current
    // color scheme and the user's opacity preference. remember(...) here means they're
    // computed once and reused until one of those actually changes.
    val borderBrush = remember(active, scheme, glassEnabled) {
        when {
            !glassEnabled -> SolidColor(scheme.outlineVariant.copy(alpha = 0.4f))
            active -> Brush.linearGradient(listOf(scheme.primaryContainer.copy(alpha = 0.6f), Color.Transparent))
            else -> Brush.linearGradient(listOf(scheme.onSurface.copy(alpha = 0.15f), Color.Transparent))
        }
    }
    val bg = remember(active, scheme, opacity, glassEnabled) {
        when {
            // Flat, mostly-opaque solid color - no alpha blending math needed per
            // frame, the simplest/lightest thing GlassCard can draw.
            !glassEnabled -> scheme.surfaceContainerHigh
            active -> scheme.primaryContainer.copy(alpha = opacity * 0.29f)
            else -> scheme.surfaceContainerHighest.copy(alpha = opacity)
        }
    }
    val sheenBrush = remember(scheme) {
        Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent, Color.Transparent),
            start = Offset(0f, 0f),
            end = Offset(600f, 600f)
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(bg)
            .then(if (glassEnabled) Modifier.background(sheenBrush) else Modifier)
            .border(1.dp, borderBrush, RoundedCornerShape(cornerRadius))
            .then(
                when {
                    onLongClick != null -> Modifier.combinedClickable(onClick = onClick ?: {}, onLongClick = onLongClick)
                    onClick != null -> Modifier.clickable { onClick() }
                    else -> Modifier
                }
            )
            .padding(20.dp)
    ) {
        content()
    }
}

/** Small pill-shaped status tag, e.g. "CPU: Estável". */
@Composable
fun GlassChip(text: String, modifier: Modifier = Modifier, tint: Color? = null) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(scheme.surfaceContainerHighest.copy(alpha = 0.8f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = tint ?: scheme.primary
        )
    }
}

/** Primary CTA: cyan-to-blue gradient pill button with an outer glow. */
@Composable
fun GlowButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(scheme.primaryContainer, scheme.secondaryContainer)
                )
            )
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onPrimaryContainer
        )
    }
}

/** Secondary (outline) pill button, e.g. "Nova Otimização" / "Pausar Otimização". */
@Composable
fun GlassButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(scheme.surfaceContainerHigh.copy(alpha = 0.7f))
            .border(1.dp, scheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(50))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = MaterialTheme.typography.titleMedium, color = scheme.onSurface)
    }
}

/** Flat progress track with a glowing cyan-to-blue fill, "fluid" pulse while active. */
@Composable
fun LiquidProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    animated: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme

    // Only spin up the infinite animation when actually needed (animated == true).
    // Previously this ran unconditionally, meaning every progress bar on screen -
    // including idle "Aguardando..." rows - kept animating and repainting forever,
    // wasting CPU/battery even when nothing was happening.
    val pulseAlpha = if (animated) {
        val infiniteTransition = rememberInfiniteTransition(label = "liquid-pulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.6f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
            label = "pulse-alpha"
        )
        alpha
    } else {
        1f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(50))
            .background(scheme.surfaceContainerHigh)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            scheme.primaryContainer.copy(alpha = if (animated) pulseAlpha else 1f),
                            scheme.secondaryContainer
                        )
                    )
                )
        )
    }
}
