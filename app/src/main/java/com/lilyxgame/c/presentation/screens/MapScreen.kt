package com.lilyxgame.c.presentation.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lilyxgame.c.R
import com.lilyxgame.c.domain.StarChests
import com.lilyxgame.c.game.level.Chapters
import com.lilyxgame.c.game.level.Levels
import com.lilyxgame.c.presentation.AppViewModel
import com.lilyxgame.c.ui.components.CircleGlyphButton
import com.lilyxgame.c.ui.components.StarRow
import com.lilyxgame.c.ui.theme.CardVelvet
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.TextRose
import com.lilyxgame.c.ui.theme.VelvetNight
import com.lilyxgame.c.ui.theme.TextGlow
import com.lilyxgame.c.ui.theme.withGlow
import org.koin.androidx.compose.koinViewModel


@Composable
fun MapScreen(onBack: () -> Unit, onPlayLevel: (Int) -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()
    val celebration by viewModel.celebration.collectAsState()
    val progress = save.progress
    val listState = rememberLazyListState()

    val pulse = rememberInfiniteTransition(label = "mapPulse")
    val nodePulse by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "nodePulse"
    )


    LaunchedEffect(Unit) {
        val current = progress.currentLevel
        val chapterIndex = (current - 1) / Chapters.LEVELS_PER_CHAPTER
        val row = (current - 1 - chapterIndex * Chapters.LEVELS_PER_CHAPTER) / 2
        listState.scrollToItem((chapterIndex * 7 + row).coerceAtLeast(0))
    }

    Box(Modifier.fillMaxSize().background(VelvetNight)) {
        Image(
            painter = painterResource(R.drawable.bg_vault_map),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = 0.55f
        )



        Box(Modifier.fillMaxSize().background(Color(0x8C1B0410)))

        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircleGlyphButton("‹", onBack, Modifier.width(42.dp), fontScale = 1.3f)
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardVelvet)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("★", color = Gold, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${progress.totalStars} / ${Levels.COUNT * 3}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextCream
                    )
                }
            }


            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (chest in StarChests.all) {
                    val claimed = chest.starsRequired in save.claimedStarChests
                    val claimable = !claimed && progress.totalStars >= chest.starsRequired
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable(interaction, null, enabled = claimable) {
                            viewModel.claimStarChest(chest.starsRequired)
                        }
                    ) {
                        Image(
                            painter = painterResource(
                                if (claimed) R.drawable.reward_chest_open else R.drawable.reward_chest_closed
                            ),
                            contentDescription = "Chest at ${chest.starsRequired} stars",
                            modifier = Modifier
                                .size(44.dp)
                                .graphicsLayer {
                                    if (claimable) {
                                        scaleX = nodePulse
                                        scaleY = nodePulse
                                    }
                                    alpha = if (claimed) 0.75f else if (claimable) 1f else 0.45f
                                }
                        )
                        Text(
                            "★${chest.starsRequired}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (claimable) GoldBright else TextRose
                        )
                    }
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (chapter in Chapters.all) {
                    val unlocked = progress.isChapterUnlocked(chapter.index)
                    item(key = "chapter_${chapter.index}") {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp, bottom = 2.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(CardVelvet)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Chapter ${chapter.index + 1} — ${chapter.name}",
                                style = MaterialTheme.typography.titleLarge.withGlow(TextGlow, 10f),
                                color = if (unlocked) GoldBright else TextRose,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                if (unlocked) chapter.tagline
                                else "Locked — needs ${chapter.starsRequired}★ and the previous vault",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextRose,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "${progress.completedInChapter(chapter.index)}/${Chapters.LEVELS_PER_CHAPTER} cleared",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextRose.copy(alpha = 0.85f)
                            )
                        }
                    }
                    val first = chapter.index * Chapters.LEVELS_PER_CHAPTER + 1
                    items((0 until Chapters.LEVELS_PER_CHAPTER / 2).toList(),
                        key = { "row_${chapter.index}_$it" }) { rowIndex ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (i in 0 until 2) {
                                val levelId = first + rowIndex * 2 + i
                                LevelNode(
                                    levelId = levelId,
                                    stars = progress.starsFor(levelId),
                                    unlocked = progress.isUnlocked(levelId),
                                    isCurrent = levelId == progress.currentLevel,
                                    pulse = nodePulse,
                                    onClick = { onPlayLevel(levelId) }
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(30.dp)) }
            }
        }

        CelebrationDialog(celebration) { viewModel.dismissCelebration() }
    }
}

@Composable
private fun LevelNode(
    levelId: Int,
    stars: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    pulse: Float,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val level = Levels.byId(levelId)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(150.dp)
            .graphicsLayer {
                if (isCurrent) {
                    scaleX = pulse
                    scaleY = pulse
                }
                alpha = if (unlocked) 1f else 0.45f
            }
            .clickable(interaction, null, enabled = unlocked, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(R.drawable.ui_level_pedestal),
                contentDescription = "Level $levelId",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(480f / 190f),
                contentScale = ContentScale.Fit
            )

            Text(
                text = if (unlocked) levelId.toString() else "🔒",
                style = MaterialTheme.typography.displayMedium.withGlow(TextGlow, 8f),
                color = if (isCurrent) GoldBright else TextCream,
                modifier = Modifier.padding(bottom = 18.dp)
            )
        }
        StarRow(stars, starSize = 16.dp)
        Text(
            level.name,
            style = MaterialTheme.typography.labelSmall.withGlow(TextGlow, 6f),
            color = if (unlocked) TextCream else TextRose,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
