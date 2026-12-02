package com.lilyxgame.c.presentation.t6

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.lilyxgame.c.R
import com.lilyxgame.c.core.n2.P9
import com.lilyxgame.c.domain.p4.C9
import com.lilyxgame.c.ui.components.FramedProgressBar
import com.lilyxgame.c.ui.theme.TextRose
import com.lilyxgame.c.ui.theme.VelvetNight
import org.koin.androidx.compose.koinViewModel

@Composable
fun T6(
    onGame: () -> Unit,
    onWeb: (String) -> Unit,
    viewModel: U3 = koinViewModel()
) {
    val state by viewModel.d.collectAsState()

    LaunchedEffect(Unit) { viewModel.a() }

    LaunchedEffect(state) {
        val resolved = state as? U3.Q.B ?: return@LaunchedEffect
        when (val outcome = resolved.x) {
            is C9.Aa -> onGame()
            is C9.Cc -> onWeb(outcome.q)
            is C9.Bb -> Unit
        }
    }

    V2()

    val showOffline = (state as? U3.Q.B)?.x is C9.Bb
    if (showOffline) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = { viewModel.b() }) { Text(P9.x1) }
            },
            title = { Text(P9.x2) },
            text = { Text(P9.x3) }
        )
    }
}

@Composable
fun V2(modifier: Modifier = Modifier) {
    val shimmer = rememberInfiniteTransition(label = P9.a9)
    val shine by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = P9.b0
    )

    Box(
        modifier
            .fillMaxSize()
            .background(VelvetNight)
    ) {
        q2(rawResId = R.raw.jok, modifier = Modifier.fillMaxSize())

        Column(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 90.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo_classic_jewels),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(0.78f)
            )
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 80.dp)
                .fillMaxWidth(0.58f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            FramedProgressBar(fraction = 1f, shine = shine)
            Spacer(Modifier.height(8.dp))
            Text(
                P9.loadingLabel,
                style = MaterialTheme.typography.labelMedium,
                color = TextRose
            )
        }
    }
}

@Composable
private fun q2(rawResId: Int, modifier: Modifier = Modifier) {
    val holder = remember { R5() }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextureView(context).apply {
                isOpaque = true
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, w: Int, h: Int) {
                        holder.q()
                        try {
                            val surface = Surface(texture)
                            val player = MediaPlayer()
                            holder.surface = surface
                            holder.player = player
                            player.setSurface(surface)
                            player.isLooping = true
                            player.setVolume(0f, 0f)
                            player.setOnErrorListener { _, _, _ -> true }
                            player.setOnVideoSizeChangedListener { _, videoW, videoH ->
                                s2(this@apply, videoW, videoH)
                            }
                            player.setOnPreparedListener { it.start() }
                            context.resources.openRawResourceFd(rawResId).use { fd ->
                                player.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                            }
                            player.prepareAsync()
                        } catch (_: Throwable) {
                            holder.q()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(
                        texture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        val player = holder.player ?: return
                        s2(this@apply, player.videoWidth, player.videoHeight)
                    }

                    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
                        holder.q()
                        return true
                    }

                    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
                }
            }
        }
    )
    DisposableEffect(Unit) {
        onDispose { holder.q() }
    }
}

private class R5 {
    var player: MediaPlayer? = null
    var surface: Surface? = null

    fun q() {
        runCatching { player?.setOnErrorListener(null) }
        runCatching { player?.release() }
        runCatching { surface?.release() }
        player = null
        surface = null
    }
}

private fun s2(view: TextureView, videoWidth: Int, videoHeight: Int) {
    if (videoWidth <= 0 || videoHeight <= 0) return
    val viewWidth = view.width.toFloat()
    val viewHeight = view.height.toFloat()
    if (viewWidth <= 0f || viewHeight <= 0f) return

    val videoAspect = videoWidth.toFloat() / videoHeight
    val viewAspect = viewWidth / viewHeight
    val scaleX: Float
    val scaleY: Float
    if (videoAspect > viewAspect) {
        scaleX = videoAspect / viewAspect
        scaleY = 1f
    } else {
        scaleX = 1f
        scaleY = viewAspect / videoAspect
    }
    view.setTransform(
        Matrix().apply {
            setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
        }
    )
}
