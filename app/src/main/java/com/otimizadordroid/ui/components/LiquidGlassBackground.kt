package com.otimizadordroid.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay

/**
 * The app's "Liquid Glass" backdrop: a couple of large, very slow-moving soft color
 * blobs behind the content, which is what gives the translucent cards their sense of
 * depth (similar to the reference screenshot's nebula/starfield look) without any real
 * GPU blur-behind work - that's genuinely expensive and would need an extra rendering
 * library to do correctly. This is just 2 radial gradients whose center points drift
 * slowly.
 *
 * PERFORMANCE NOTE: this used to drive the drift value with animateFloat, which ticks
 * on every single display frame (so up to 90-120 times/second on high refresh-rate
 * phones) - redrawing two near-fullscreen radial gradients that often, forever, behind
 * every screen in the app, for a 24-second animation cycle where consecutive frames
 * move by a fraction of a pixel. None of that redraw work was ever visible; it was
 * pure GPU/battery cost. Ticking the position manually about 12 times/second instead
 * looks completely identical (the eye can't tell 12 vs 120 steps across a 24-second
 * drift) while cutting that redraw cost by roughly 5-10x - this is very likely the
 * single biggest thing making the whole app feel less smooth than it should.
 *
 * When [enabled] is false (user turned "Efeito Vidro" off in Aparência for a lighter,
 * flat look) this renders as a single flat background color and animates nothing.
 */
@Composable
fun LiquidGlassBackground(enabled: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme

    if (!enabled) {
        Box(modifier = modifier.background(scheme.background))
        return
    }

    var drift by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val cycleMs = 24000f
        val startNanos = System.nanoTime()
        while (true) {
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000f
            val phase = (elapsedMs % (cycleMs * 2f)) / cycleMs
            drift = if (phase <= 1f) phase else 2f - phase // ping-pong 0 -> 1 -> 0
            delay(80) // ~12 updates/sec - plenty for a 24s drift, a fraction of native refresh rate
        }
    }

    val blobA = scheme.primary.copy(alpha = 0.16f)
    val blobB = scheme.secondary.copy(alpha = 0.14f)

    Canvas(modifier = modifier.fillMaxSize()) {
        // Base flat color first, so the effect is additive shading rather than a
        // full repaint - keeps contrast/readability identical to the flat mode.
        drawRect(color = scheme.background)

        val w = size.width
        val h = size.height

        val centerA = Offset(w * (0.2f + 0.15f * drift), h * (0.15f + 0.1f * drift))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(blobA, Color.Transparent),
                center = centerA,
                radius = w * 0.9f
            ),
            radius = w * 0.9f,
            center = centerA
        )

        val centerB = Offset(w * (0.85f - 0.15f * drift), h * (0.8f - 0.12f * drift))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(blobB, Color.Transparent),
                center = centerB,
                radius = w * 0.95f
            ),
            radius = w * 0.95f,
            center = centerB
        )
    }
}
