package com.lilyxgame.c.presentation.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lilyxgame.c.R
import com.lilyxgame.c.data.SaveRepository
import com.lilyxgame.c.ui.components.FramedProgressBar
import com.lilyxgame.c.ui.theme.TextLavender
import com.lilyxgame.c.ui.theme.VaultNight
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

/** Animated splash: the logo lands with a bounce while the save loads. */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val repository: SaveRepository = koinInject()
    val logoScale = remember { Animatable(0.55f) }
    val logoAlpha = remember { Animatable(0f) }
    val shimmer = rememberInfiniteTransition(label = "splashShimmer")
    val progress by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "splashProgress"
    )

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(400))
    }
    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, tween(750, easing = EaseOutBack))
        repository.awaitLoaded()
        delay(900)
        onFinished()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(VaultNight)
    ) {
        Image(
            painter = painterResource(R.drawable.bg_main_menu),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.5f
        )
        Column(
            Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.logo_classic_jewels),
                contentDescription = "Classic Jewels",
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "MASQUERADE HEIST",
                style = MaterialTheme.typography.labelLarge,
                color = TextLavender,
                modifier = Modifier.graphicsLayer { alpha = logoAlpha.value }
            )
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 70.dp)
                .fillMaxWidth(0.55f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FramedProgressBar(fraction = 1f, shine = progress)
            Text(
                "Opening the vault…",
                style = MaterialTheme.typography.labelMedium,
                color = TextLavender,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}
