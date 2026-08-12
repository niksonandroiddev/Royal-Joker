package com.lilyxgame.c.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.lilyxgame.c.R
import com.lilyxgame.c.ui.assets.Sprite
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.MeterGradient
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.VaultNight
import com.lilyxgame.c.ui.theme.withGlow
import kotlin.math.roundToInt

/** Guard against rapid double-taps anywhere in the UI. */
@Composable
fun rememberDebounced(intervalMs: Long = 450L, action: () -> Unit): () -> Unit {
    val lastClick = remember { mutableLongStateOf(0L) }
    return {
        val now = System.currentTimeMillis()
        if (now - lastClick.longValue >= intervalMs) {
            lastClick.longValue = now
            action()
        }
    }
}

@Composable
fun ImageTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
    fontScale: Float = 1f
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.93f else 1f,
        animationSpec = spring(stiffness = 900f),
        label = "buttonScale"
    )
    val debounced = rememberDebounced(action = onClick)
    val aspect = if (primary) 659f / 255f else 404f / 212f
    Box(
        modifier = modifier
            .aspectRatio(aspect)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = debounced
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(
                if (primary) R.drawable.ui_button_primary else R.drawable.ui_button_secondary
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge.withGlow(VaultNight, 8f),
            color = TextCream,
            fontSize = MaterialTheme.typography.titleLarge.fontSize * fontScale,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .offset(y = (-2).dp)
        )
    }
}

@Composable
fun CircleGlyphButton(
    glyph: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glyphColor: Color = GoldBright,
    enabled: Boolean = true,
    fontScale: Float = 1f
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.88f else 1f,
        animationSpec = spring(stiffness = 900f),
        label = "circleScale"
    )
    val debounced = rememberDebounced(action = onClick)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = debounced
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ui_button_circle),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
        Text(
            text = glyph,
            style = MaterialTheme.typography.titleLarge.withGlow(VaultNight, 6f),
            fontSize = MaterialTheme.typography.titleLarge.fontSize * fontScale,
            color = glyphColor
        )
    }
}

/** The gold ribbon with a serif title, used as a screen/dialog header. */
@Composable
fun RibbonTitle(text: String, modifier: Modifier = Modifier, fontScale: Float = 1f) {
    Box(modifier = modifier.aspectRatio(367f / 183f), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.ui_title_ribbon),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
        // Long titles shrink instead of wrapping outside the ribbon.
        val lengthScale = (10f / text.length.coerceAtLeast(1)).coerceIn(0.55f, 1f)
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge.withGlow(VaultNight, 8f),
            fontSize = MaterialTheme.typography.titleLarge.fontSize * fontScale * lengthScale,
            color = TextCream,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .offset(y = 2.dp)
        )
    }
}

/** Dark ornate capsule for HUD values (score, moves, meter...). */
@Composable
fun HudCapsule(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
    content: @Composable () -> Unit
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.ui_hud_capsule),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
        Box(Modifier.padding(contentPadding), contentAlignment = Alignment.Center) { content() }
    }
}

/**
 * The ornate purple dialog panel. The frame art stretches with the panel, so
 * content is inset by *fractions* of the final size — the crown ornament owns
 * roughly the top seventh of the art at any scale.
 */
@Composable
fun PanelBox(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(R.drawable.ui_dialog_panel),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds
        )
        Box(
            Modifier.layout { measurable, constraints ->
                val topFrac = 0.185f
                val bottomFrac = 0.115f
                val sideFrac = 0.10f
                val maxWidth = constraints.maxWidth
                val innerWidth = (maxWidth * (1f - 2f * sideFrac)).toInt()
                val placeable = measurable.measure(
                    constraints.copy(minWidth = 0, maxWidth = innerWidth, minHeight = 0)
                )
                val panelHeight = (placeable.height / (1f - topFrac - bottomFrac)).toInt()
                layout(maxWidth, panelHeight) {
                    placeable.place(
                        (maxWidth - placeable.width) / 2,
                        (panelHeight * topFrac).toInt()
                    )
                }
            }
        ) { content() }
    }
}

/** Progress bar with the supplied jeweled frame and an animated shine. */
@Composable
fun FramedProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    fillBrush: androidx.compose.ui.graphics.Brush = MeterGradient,
    shine: Float = -1f
) {
    Box(modifier = modifier.aspectRatio(370f / 89f)) {
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    // Inner track area inside the frame art.
                    val left = size.width * 0.075f
                    val right = size.width * 0.925f
                    val top = size.height * 0.30f
                    val bottom = size.height * 0.72f
                    val radius = (bottom - top) / 2f
                    drawRoundRect(
                        color = Color(0x66120524),
                        topLeft = Offset(left, top),
                        size = androidx.compose.ui.geometry.Size(right - left, bottom - top),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
                    )
                    val f = fraction.coerceIn(0f, 1f)
                    if (f > 0.01f) {
                        val width = (right - left) * f
                        drawRoundRect(
                            brush = fillBrush,
                            topLeft = Offset(left, top),
                            size = androidx.compose.ui.geometry.Size(width, bottom - top),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
                        )
                        if (shine in 0f..1f) {
                            val x = left + width * shine
                            drawRoundRect(
                                color = Color(0x88FFFFFF),
                                topLeft = Offset(x - 6f, top),
                                size = androidx.compose.ui.geometry.Size(12f, bottom - top),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f)
                            )
                        }
                    }
                }
        )
        Image(
            painter = painterResource(R.drawable.ui_progress_frame),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )
    }
}

/** Simple star glyphs row (level nodes, dialogs, lists). */
@Composable
fun StarRow(
    stars: Int,
    modifier: Modifier = Modifier,
    starSize: Dp = 18.dp,
    spacing: Dp = 2.dp
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(spacing)) {
        repeat(3) { index ->
            Text(
                text = "★",
                fontSize = androidx.compose.ui.unit.TextUnit(
                    starSize.value, androidx.compose.ui.unit.TextUnitType.Sp
                ),
                color = if (index < stars) Gold else Color(0x50FFFFFF),
                style = MaterialTheme.typography.labelLarge.withGlow(
                    if (index < stars) Color(0xAA7A4A00) else Color.Transparent, 6f
                )
            )
        }
    }
}

/** Draw a cropped sprite region scaled to fit, centered. */
fun DrawScope.drawSprite(
    sprite: Sprite,
    dstSize: Float,
    center: Offset,
    alpha: Float = 1f
) {
    val aspect = sprite.aspect
    val (w, h) = if (aspect >= 1f) dstSize to dstSize / aspect else dstSize * aspect to dstSize
    drawImage(
        image = sprite.bitmap,
        srcOffset = sprite.srcOffset,
        srcSize = sprite.srcSize,
        dstOffset = IntOffset(
            (center.x - w / 2f).roundToInt(),
            (center.y - h / 2f).roundToInt()
        ),
        dstSize = IntSize(w.roundToInt(), h.roundToInt()),
        alpha = alpha,
        filterQuality = FilterQuality.Medium
    )
}

/** A sprite as a standalone composable (objective chips, dialogs). */
@Composable
fun SpriteIcon(sprite: Sprite, modifier: Modifier = Modifier, alpha: Float = 1f) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .drawBehind {
                drawSprite(sprite, size.minDimension, Offset(size.width / 2f, size.height / 2f), alpha)
            }
    )
}
