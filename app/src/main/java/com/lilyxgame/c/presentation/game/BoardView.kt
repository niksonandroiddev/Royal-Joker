package com.lilyxgame.c.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.LockType
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType
import com.lilyxgame.c.ui.assets.GameSprites
import com.lilyxgame.c.ui.assets.accent
import com.lilyxgame.c.ui.components.drawSprite
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.NeonMagenta
import kotlin.math.hypot

/**
 * The 7x8 vault board: layered cells, animated pieces, selection trail,
 * obstacles, hint pulses and gesture input. All coordinates flow from one
 * measured cell size so the board scales to any portrait screen.
 */
@Composable
fun BoardView(
    state: GameUiState,
    sprites: GameSprites,
    onDragStart: (Position) -> Unit,
    onDragOver: (Position) -> Unit,
    onDragEnd: () -> Unit,
    onTap: (Position) -> Unit,
    modifier: Modifier = Modifier
) {
    val board = state.board
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(board.cols.toFloat() / board.rows)
    ) {
        val density = LocalDensity.current
        val cellPx = with(density) { maxWidth.toPx() } / board.cols
        val pulse = rememberInfiniteTransition(label = "boardPulse")
        val specialPulse by pulse.animateFloat(
            initialValue = 0.97f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
            label = "specialPulse"
        )
        val hintPulse by pulse.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.9f,
            animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
            label = "hintPulse"
        )
        val trailPhase by pulse.animateFloat(
            initialValue = 0f,
            targetValue = 40f,
            animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
            label = "trailPhase"
        )

        fun cellCenter(pos: Position) = Offset(
            (pos.col + 0.5f) * cellPx,
            (pos.row + 0.5f) * cellPx
        )

        fun positionAt(offset: Offset, coreOnly: Boolean): Position? {
            val col = (offset.x / cellPx).toInt()
            val row = (offset.y / cellPx).toInt()
            if (col !in 0 until board.cols || row !in 0 until board.rows) return null
            val pos = Position(col, row)
            if (coreOnly) {
                val center = cellCenter(pos)
                if (hypot(offset.x - center.x, offset.y - center.y) > cellPx * 0.42f) return null
            }
            return pos
        }

        // ------------------------------------------------ 1. cells + tiles
        Canvas(Modifier.fillMaxSize()) {
            for (row in 0 until board.rows) for (col in 0 until board.cols) {
                val cell = board[col, row]
                val topLeft = Offset(col * cellPx + cellPx * 0.03f, row * cellPx + cellPx * 0.03f)
                val cellSize = Size(cellPx * 0.94f, cellPx * 0.94f)
                drawRoundRect(
                    color = if ((row + col) % 2 == 0) Color(0x14FFFFFF) else Color(0x0AFFFFFF),
                    topLeft = topLeft,
                    size = cellSize,
                    cornerRadius = CornerRadius(cellPx * 0.16f)
                )
                if (cell.tileHp > 0) {
                    drawImage(
                        image = sprites.crackedTile,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(sprites.crackedTile.width, sprites.crackedTile.height),
                        dstOffset = IntOffset(topLeft.x.toInt(), topLeft.y.toInt()),
                        dstSize = IntSize(cellSize.width.toInt(), cellSize.height.toInt()),
                        alpha = if (cell.tileHp >= 2) 1f else 0.55f
                    )
                }
            }
        }

        // ------------------------------------------------ 2. hint pulses
        val hint = state.hint
        if (hint != null && state.selection.isEmpty()) {
            Canvas(Modifier.fillMaxSize()) {
                for (pos in hint) {
                    drawRoundRect(
                        color = GoldBright.copy(alpha = hintPulse * 0.5f),
                        topLeft = Offset(pos.col * cellPx + cellPx * 0.05f, pos.row * cellPx + cellPx * 0.05f),
                        size = Size(cellPx * 0.9f, cellPx * 0.9f),
                        cornerRadius = CornerRadius(cellPx * 0.2f),
                        style = Stroke(width = cellPx * 0.06f)
                    )
                }
            }
        }

        // ------------------------------------------------ 3. pieces
        Box(Modifier.fillMaxSize().clipToBounds()) {
            board.forEach { pos, cell ->
                val piece = cell.piece ?: return@forEach
                key(piece.id) {
                    PieceView(
                        pieceId = piece.id,
                        piece = piece.piece,
                        target = cellCenter(pos),
                        cellPx = cellPx,
                        sprites = sprites,
                        selected = pos in state.selection,
                        selectionIndex = state.selection.indexOf(pos),
                        specialPulse = specialPulse
                    )
                }
            }
        }

        // ------------------------------------------------ 4. locks
        Canvas(Modifier.fillMaxSize()) {
            board.forEach { pos, cell ->
                if (!cell.isLocked) return@forEach
                val topLeft = IntOffset(
                    (pos.col * cellPx + cellPx * 0.02f).toInt(),
                    (pos.row * cellPx + cellPx * 0.02f).toInt()
                )
                val dst = IntSize((cellPx * 0.96f).toInt(), (cellPx * 0.96f).toInt())
                when (cell.lock) {
                    LockType.CHAIN -> drawImage(
                        image = sprites.chainLock,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(sprites.chainLock.width, sprites.chainLock.height),
                        dstOffset = topLeft,
                        dstSize = dst
                    )

                    LockType.PADLOCK -> drawImage(
                        image = sprites.padlock,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(sprites.padlock.width, sprites.padlock.height),
                        dstOffset = topLeft,
                        dstSize = dst,
                        alpha = if (cell.lockHp >= LockType.PADLOCK.maxHp) 1f else 0.62f
                    )

                    null -> {}
                }
            }
        }

        // ------------------------------------------------ 5. selection trail
        val selection = state.selection
        if (selection.isNotEmpty()) {
            val accentColor = state.selectionColor?.accent ?: GoldBright
            Canvas(Modifier.fillMaxSize()) {
                if (selection.size > 1) {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        val first = cellCenter(selection.first())
                        moveTo(first.x, first.y)
                        for (i in 1 until selection.size) {
                            val p = cellCenter(selection[i])
                            lineTo(p.x, p.y)
                        }
                        if (state.loopClosed) {
                            val f = cellCenter(selection.first())
                            lineTo(f.x, f.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = accentColor.copy(alpha = 0.35f),
                        style = Stroke(width = cellPx * 0.34f, cap = StrokeCap.Round,
                            join = androidx.compose.ui.graphics.StrokeJoin.Round)
                    )
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = 0.8f),
                        style = Stroke(
                            width = cellPx * 0.08f,
                            cap = StrokeCap.Round,
                            join = androidx.compose.ui.graphics.StrokeJoin.Round,
                            pathEffect = PathEffect.dashPathEffect(
                                floatArrayOf(cellPx * 0.22f, cellPx * 0.18f), trailPhase
                            )
                        )
                    )
                }
                // Glow ring on every selected jewel.
                for (pos in selection) {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.45f),
                        radius = cellPx * 0.5f,
                        center = cellCenter(pos),
                        style = Stroke(width = cellPx * 0.07f)
                    )
                }
                if (state.loopClosed) {
                    drawCircle(
                        color = NeonMagenta.copy(alpha = 0.5f + hintPulse * 0.3f),
                        radius = cellPx * 0.62f,
                        center = cellCenter(selection.first()),
                        style = Stroke(width = cellPx * 0.09f)
                    )
                }
            }
        }

        // ------------------------------------------------ 6. armed booster tint
        if (state.armedBooster != null) {
            Canvas(Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = Gold.copy(alpha = 0.35f),
                    cornerRadius = CornerRadius(cellPx * 0.2f),
                    style = Stroke(
                        width = cellPx * 0.1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 18f), trailPhase)
                    )
                )
            }
        }

        // ------------------------------------------------ 7. input
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(board.cols, board.rows) {
                    detectTapGestures { offset ->
                        positionAt(offset, coreOnly = false)?.let(onTap)
                    }
                }
                .pointerInput(board.cols, board.rows) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            positionAt(offset, coreOnly = false)?.let(onDragStart)
                        },
                        onDrag = { change, _ ->
                            positionAt(change.position, coreOnly = true)?.let(onDragOver)
                        },
                        onDragEnd = { onDragEnd() },
                        onDragCancel = { onDragEnd() }
                    )
                }
        )
    }
}

/**
 * One animated piece. Jewels fall in from above; specials pop in place.
 * Selection scales the piece up and lifts it visually above the board.
 */
@Composable
private fun PieceView(
    pieceId: Long,
    piece: Piece,
    target: Offset,
    cellPx: Float,
    sprites: GameSprites,
    selected: Boolean,
    selectionIndex: Int,
    specialPulse: Float
) {
    val isSpecial = piece is Piece.Special
    val offsetY = remember {
        Animatable(if (isSpecial) target.y else target.y - cellPx * 4f)
    }
    val offsetX = remember { Animatable(target.x) }
    val enterScale = remember { Animatable(if (isSpecial) 0.2f else 1f) }

    LaunchedEffect(target) {
        if (offsetX.value != target.x) {
            offsetX.animateTo(target.x, tween(220))
        }
        if (offsetY.value != target.y) {
            offsetY.animateTo(
                target.y,
                spring(dampingRatio = 0.62f, stiffness = 750f)
            )
        }
    }
    LaunchedEffect(pieceId) {
        if (isSpecial) enterScale.animateTo(1f, tween(320, easing = EaseOutBack))
    }

    val selectScale by animateFloatAsState(
        targetValue = if (selected) 1.16f else 1f,
        animationSpec = spring(stiffness = 1400f),
        label = "selectScale"
    )

    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .size(with(density) { cellPx.toDp() })
            .graphicsLayer {
                translationX = offsetX.value - cellPx / 2f
                translationY = offsetY.value - cellPx / 2f
                val idle = if (isSpecial) specialPulse else 1f
                scaleX = selectScale * enterScale.value * idle
                scaleY = selectScale * enterScale.value * idle
                shadowElevation = if (selected) 16f else 0f
            }
            .drawBehind {
                val center = Offset(size.width / 2f, size.height / 2f)
                val draw = size.minDimension * 0.92f
                when (piece) {
                    is Piece.Jewel -> drawSprite(sprites.jewel(piece.color), draw, center)
                    is Piece.Special -> drawSprite(sprites.special(piece.type), draw, center)
                    is Piece.Chest -> drawImageFit(sprites.chestClosed, draw, center)
                    is Piece.Envelope -> drawImageFit(sprites.envelope, draw, center)
                }
            }
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawImageFit(
    image: androidx.compose.ui.graphics.ImageBitmap,
    dstSize: Float,
    center: Offset
) {
    drawImage(
        image = image,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(image.width, image.height),
        dstOffset = IntOffset((center.x - dstSize / 2f).toInt(), (center.y - dstSize / 2f).toInt()),
        dstSize = IntSize(dstSize.toInt(), dstSize.toInt())
    )
}
