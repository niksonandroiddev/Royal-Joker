package com.lilyxgame.c.presentation.entry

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
import com.lilyxgame.c.domain.gate.Vt
import com.lilyxgame.c.ui.components.FramedProgressBar
import com.lilyxgame.c.ui.theme.TextLavender
import com.lilyxgame.c.ui.theme.VaultNight
import org.koin.androidx.compose.koinViewModel

/**
 * Launch entry point. Resolves the launch decision, then routes to the local
 * game, the offline notice, or the WebView. The visual (top logo + progress
 * bar over the launch video) is shared with the pre-page-ready WebView state.
 */
@Composable
fun EntryScreen(
    onGame: () -> Unit,
    onWeb: (String) -> Unit,
    viewModel: EntryViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.start() }

    LaunchedEffect(state) {
        val resolved = state as? EntryViewModel.State.Resolved ?: return@LaunchedEffect
        when (val outcome = resolved.outcome) {
            is Vt.Aa -> onGame()
            is Vt.Cc -> onWeb(outcome.target)
            is Vt.Bb -> Unit // handled by the dialog below
        }
    }

    EntryContent()

    val showOffline = (state as? EntryViewModel.State.Resolved)?.outcome is Vt.Bb
    if (showOffline) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = { viewModel.retry() }) { Text("Retry") }
            },
            title = { Text("No connection") },
            text = { Text("Please check your internet connection and try again.") }
        )
    }
}

/** Shared loading visual: launch video background, top logo, progress bar. */
@Composable
fun EntryContent(modifier: Modifier = Modifier) {
    val shimmer = rememberInfiniteTransition(label = "entryShimmer")
    val shine by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "entryShine"
    )

    Box(
        modifier
            .fillMaxSize()
            .background(VaultNight)
    ) {
        FullscreenVideo(rawResId = R.raw.jok, modifier = Modifier.fillMaxSize())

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
                "Loading…",
                style = MaterialTheme.typography.labelMedium,
                color = TextLavender
            )
        }
    }
}

/** Muted looping TextureView video with a true full-screen center crop. */
@Composable
private fun FullscreenVideo(rawResId: Int, modifier: Modifier = Modifier) {
    val holder = remember { VideoHolder() }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextureView(context).apply {
                isOpaque = true
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(texture: SurfaceTexture, w: Int, h: Int) {
                        holder.release()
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
                                centerCrop(this@apply, videoW, videoH)
                            }
                            player.setOnPreparedListener { it.start() }
                            context.resources.openRawResourceFd(rawResId).use { fd ->
                                player.setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                            }
                            player.prepareAsync()
                        } catch (_: Throwable) {
                            holder.release()
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(
                        texture: SurfaceTexture,
                        width: Int,
                        height: Int
                    ) {
                        val player = holder.player ?: return
                        centerCrop(this@apply, player.videoWidth, player.videoHeight)
                    }

                    override fun onSurfaceTextureDestroyed(texture: SurfaceTexture): Boolean {
                        holder.release()
                        return true
                    }

                    override fun onSurfaceTextureUpdated(texture: SurfaceTexture) = Unit
                }
            }
        }
    )
    DisposableEffect(Unit) {
        onDispose { holder.release() }
    }
}

private class VideoHolder {
    var player: MediaPlayer? = null
    var surface: Surface? = null

    fun release() {
        runCatching { player?.setOnErrorListener(null) }
        runCatching { player?.release() }
        runCatching { surface?.release() }
        player = null
        surface = null
    }
}

private fun centerCrop(view: TextureView, videoWidth: Int, videoHeight: Int) {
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
