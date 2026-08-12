package com.lilyxgame.c.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.currentStateAsState
import com.lilyxgame.c.game.engine.ClearFlair
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.NeonMagenta
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.VaultNight
import com.lilyxgame.c.ui.theme.withGlow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** One short-lived particle. Positions are in fraction-of-canvas units. */
internal class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val size: Float,
    var life: Float,
    val decay: Float,
    val gravity: Float,
    val spin: Float = 0f,
    var angle: Float = 0f,
    val rect: Boolean = false
)

/**
 * Lightweight shared particle system. Screens hold one [ParticleState] and call
 * [ParticleState.burst] / [ParticleState.confetti]; the overlay animates only
 * while particles are alive and pauses off-foreground.
 */
class ParticleState {
    internal val particles = mutableStateListOf<Particle>()
    internal var running by mutableStateOf(false)

    /** Radial burst of sparks at ([cx], [cy]) in 0..1 canvas fractions. */
    fun burst(cx: Float, cy: Float, color: Color, count: Int = 10, speed: Float = 0.35f) {
        repeat(count) {
            val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
            val velocity = speed * (0.3f + Random.nextFloat() * 0.7f)
            particles += Particle(
                x = cx, y = cy,
                vx = cos(angle) * velocity,
                vy = sin(angle) * velocity - 0.1f,
                color = color,
                size = 3f + Random.nextFloat() * 5f,
                life = 1f,
                decay = 1.6f + Random.nextFloat() * 1.2f,
                gravity = 0.55f
            )
        }
        running = true
    }

    /** Celebration confetti raining from the top. */
    fun confetti(count: Int = 60) {
        val colors = listOf(Gold, GoldBright, NeonMagenta, Color(0xFF7B4BFF), Color(0xFF3BD9FF), TextCream)
        repeat(count) {
            particles += Particle(
                x = Random.nextFloat(),
                y = -0.05f - Random.nextFloat() * 0.2f,
                vx = (Random.nextFloat() - 0.5f) * 0.15f,
                vy = 0.12f + Random.nextFloat() * 0.2f,
                color = colors.random(),
                size = 6f + Random.nextFloat() * 7f,
                life = 1f,
                decay = 0.28f + Random.nextFloat() * 0.15f,
                gravity = 0.12f,
                spin = (Random.nextFloat() - 0.5f) * 9f,
                rect = true
            )
        }
        running = true
    }

    fun clear() {
        particles.clear()
        running = false
    }
}

@Composable
fun ParticleOverlay(state: ParticleState, modifier: Modifier = Modifier) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var frame by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.running, lifecycle.value) {
        if (!state.running || !lifecycle.value.isAtLeast(Lifecycle.State.STARTED)) return@LaunchedEffect
        var last = 0L
        while (state.particles.isNotEmpty()) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0.016f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
                val iterator = state.particles.listIterator()
                while (iterator.hasNext()) {
                    val p = iterator.next()
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    p.vy += p.gravity * dt
                    p.angle += p.spin * dt
                    p.life -= p.decay * dt
                    if (p.life <= 0f || p.y > 1.2f) iterator.remove()
                }
                frame++
            }
        }
        state.running = false
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_EXPRESSION") frame
        for (p in state.particles) {
            val alpha = p.life.coerceIn(0f, 1f)
            val center = Offset(p.x * size.width, p.y * size.height)
            if (p.rect) {
                rotate(degrees = p.angle * 57.3f, pivot = center) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(center.x - p.size / 2f, center.y - p.size),
                        size = Size(p.size, p.size * 1.8f)
                    )
                }
            } else {
                drawCircle(p.color.copy(alpha = alpha), radius = p.size * p.life, center = center)
            }
        }
    }
}

// ------------------------------------------------------------- score popups

class ScorePopup(
    val id: Long,
    val text: String,
    val x: Float,
    val y: Float,
    val color: Color = GoldBright,
    val big: Boolean = false
)

class ScorePopupState {
    val popups = mutableStateListOf<ScorePopup>()
    private var nextId = 0L

    fun add(text: String, x: Float, y: Float, color: Color = GoldBright, big: Boolean = false) {
        popups += ScorePopup(nextId++, text, x, y, color, big)
    }
}

@Composable
fun ScorePopupOverlay(state: ScorePopupState, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        for (popup in state.popups) {
            key(popup.id) {
                OnePopup(popup) { state.popups.remove(popup) }
            }
        }
    }
}


@Composable
private fun OnePopup(popup: ScorePopup, onDone: () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(popup.id) {
        progress.animateTo(1f, tween(if (popup.big) 950 else 750))
        onDone()
    }
    Box(Modifier.fillMaxSize()) {
        Text(
            text = popup.text,
            style = (if (popup.big) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge)
                .withGlow(VaultNight, 10f),
            color = popup.color,
            modifier = Modifier
                .align(Alignment.TopStart)
                .graphicsLayer {
                    val p = progress.value
                    alpha = when {
                        p < 0.15f -> p / 0.15f
                        p > 0.7f -> (1f - p) / 0.3f
                        else -> 1f
                    }
                    scaleX = 0.7f + 0.5f * (1f - (1f - p) * (1f - p))
                    scaleY = scaleX
                }
                .layoutFraction(popup.x, popup.y, progress.value)
        )
    }
}

/** Place by fractional coordinates, floating upward as [progress] advances. */
private fun Modifier.layoutFraction(fx: Float, fy: Float, progress: Float): Modifier =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(constraints.maxWidth, constraints.maxHeight) {
            val x = (fx * constraints.maxWidth - placeable.width / 2f).toInt()
            val y = (fy * constraints.maxHeight - placeable.height / 2f - progress * 60f).toInt()
            placeable.place(x, y)
        }
    }

// ------------------------------------------------------------- combo banner

/** Praise text for a clear step, or null for routine clears. */
fun flairLabel(flair: ClearFlair): String? = when (flair) {
    ClearFlair.NORMAL -> null
    ClearFlair.NICE -> "NICE!"
    ClearFlair.GREAT -> "GREAT!"
    ClearFlair.BRILLIANT -> "BRILLIANT!"
    ClearFlair.AMAZING -> "AMAZING!"
    ClearFlair.SPECTACULAR -> "SPECTACULAR!"
}

class BannerState {
    var text by mutableStateOf<String?>(null)
        private set
    var stamp by mutableIntStateOf(0)
        private set

    fun show(message: String) {
        text = message
        stamp++
    }
}

@Composable
fun ComboBannerOverlay(state: BannerState, modifier: Modifier = Modifier) {
    val text = state.text ?: return
    val progress = remember(state.stamp) { Animatable(0f) }
    LaunchedEffect(state.stamp) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(900, easing = EaseOutBack))
    }
    if (progress.value >= 1f) return
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.displayMedium.withGlow(NeonMagenta, 22f),
            color = GoldBright,
            textAlign = TextAlign.Center,
            modifier = Modifier.graphicsLayer {
                val p = progress.value
                scaleX = 0.4f + 0.8f * p.coerceAtMost(0.4f) / 0.4f + (p - 0.4f).coerceAtLeast(0f) * 0.1f
                scaleY = scaleX
                alpha = when {
                    p < 0.15f -> p / 0.15f
                    p > 0.75f -> ((1f - p) / 0.25f).coerceIn(0f, 1f)
                    else -> 1f
                }
                translationY = -40f * p
            }
        )
    }
}

// ---------------------------------------------------------- animated counter

@Composable
fun AnimatedCounter(
    value: Int,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = TextCream
) {
    val animated = remember { Animatable(value.toFloat()) }
    LaunchedEffect(value) {
        animated.animateTo(value.toFloat(), tween(450))
    }
    Text(
        text = animated.value.toInt().toString(),
        style = style,
        color = color,
        modifier = modifier
    )
}

// ------------------------------------------------------------------- shake

/** Screen-shake driven by a trigger counter; magnitude in pixels. */
@Composable
fun Modifier.shake(trigger: Int, magnitude: Float = 12f): Modifier {
    val offset = remember { Animatable(0f) }
    LaunchedEffect(trigger) {
        if (trigger == 0) return@LaunchedEffect
        offset.snapTo(1f)
        offset.animateTo(0f, tween(420))
    }
    return this.graphicsLayer {
        val decay = offset.value
        if (decay > 0.001f) {
            val angle = decay * 40f
            translationX = (sin(angle * 1.3f) * magnitude * decay)
            translationY = (cos(angle * 1.7f) * magnitude * 0.6f * decay)
        }
    }
}
