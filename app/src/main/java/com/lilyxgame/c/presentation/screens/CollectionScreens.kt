package com.lilyxgame.c.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lilyxgame.c.R
import com.lilyxgame.c.domain.Achievements
import com.lilyxgame.c.domain.AchievementId
import com.lilyxgame.c.domain.JewelMastery
import com.lilyxgame.c.domain.Milestones
import com.lilyxgame.c.domain.MilestoneId
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.presentation.AppViewModel
import com.lilyxgame.c.ui.assets.accent
import com.lilyxgame.c.ui.assets.drawableId
import com.lilyxgame.c.ui.components.FramedProgressBar
import com.lilyxgame.c.ui.components.ImageTextButton
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.NeonMagenta
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.TextLavender
import org.koin.androidx.compose.koinViewModel

private val cardShape = RoundedCornerShape(16.dp)
private val cardColor = Color(0xB2200E3C)

// ------------------------------------------------------------- collection

@Composable
fun CollectionScreen(onBack: () -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()

    MetaScreen("JEWEL COLLECTION", onBack) {
        Text(
            "${save.collection.discoveredCount}/${JewelColor.entries.size} discovered · " +
                "${save.collection.totalCollected} collection points",
            style = MaterialTheme.typography.labelMedium,
            color = TextLavender,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(JewelColor.entries.toList(), key = { it.name }) { color ->
                JewelCard(color, save.collection[color])
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun JewelCard(color: JewelColor, stats: com.lilyxgame.c.domain.JewelStats) {
    val discovered = stats.discovered
    Row(
        Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardColor)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(color.drawableId),
            contentDescription = color.displayName,
            modifier = Modifier.size(58.dp),
            colorFilter = if (discovered) null else ColorFilter.colorMatrix(
                ColorMatrix().apply { setToSaturation(0f) }
            ),
            alpha = if (discovered) 1f else 0.35f
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (discovered) color.displayName else "???",
                style = MaterialTheme.typography.titleMedium,
                color = if (discovered) GoldBright else TextLavender
            )
            Text(
                "${color.rarity.displayName} · ${JewelMastery.titleFor(stats.masteryLevel)}",
                style = MaterialTheme.typography.labelMedium,
                color = when (color.rarity) {
                    com.lilyxgame.c.game.model.JewelRarity.COMMON -> TextLavender
                    com.lilyxgame.c.game.model.JewelRarity.RARE -> Color(0xFF7BD9FF)
                    com.lilyxgame.c.game.model.JewelRarity.EPIC -> NeonMagenta
                    com.lilyxgame.c.game.model.JewelRarity.LEGENDARY -> Gold
                }
            )
            if (discovered) {
                Spacer(Modifier.height(4.dp))
                FramedProgressBar(
                    fraction = JewelMastery.progressToNext(stats.collected),
                    modifier = Modifier.fillMaxWidth(0.9f)
                )
                Text(
                    "Collected ${stats.collected}" +
                        (JewelMastery.nextThreshold(stats.collected)?.let { " / next mastery at $it" } ?: " · fully mastered!"),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextLavender
                )
            } else {
                Text(
                    "Find this jewel on later heists to discover it.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextLavender
                )
            }
        }
        if (discovered) {
            Column(horizontalAlignment = Alignment.End) {
                Text("BEST CHAIN", style = MaterialTheme.typography.labelSmall, color = TextLavender)
                Text(
                    stats.bestChain.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = color.accent
                )
            }
        }
    }
}

// ------------------------------------------------------------ achievements

@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()

    MetaScreen("ACHIEVEMENTS", onBack) {
        val unlockedCount = save.unlockedAchievements.size
        Text(
            "$unlockedCount/${AchievementId.entries.size} unlocked",
            style = MaterialTheme.typography.labelMedium,
            color = TextLavender
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(AchievementId.entries.toList(), key = { it.name }) { achievement ->
                val unlocked = achievement in save.unlockedAchievements
                val progress = Achievements.progressFor(achievement, save.stats)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(if (unlocked) Color(0xB23A215E) else cardColor)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (unlocked) "🏆" else "🎭",
                        style = MaterialTheme.typography.displayMedium,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            achievement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked) GoldBright else TextCream
                        )
                        Text(
                            achievement.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextLavender
                        )
                        Spacer(Modifier.height(4.dp))
                        FramedProgressBar(
                            fraction = progress.toFloat() / achievement.target,
                            modifier = Modifier.fillMaxWidth(0.85f)
                        )
                        Text(
                            if (unlocked) "Complete!" else "$progress / ${achievement.target}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) Gold else TextLavender
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

// -------------------------------------------------------------- challenges

@Composable
fun ChallengesScreen(onBack: () -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()
    val celebration by viewModel.celebration.collectAsState()
    var tab by remember { mutableStateOf(0) }

    Box(Modifier.fillMaxSize()) {
        MetaScreen("CHALLENGES", onBack) {
            Row(
                Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabChip("DAILY", tab == 0) { tab = 0 }
                TabChip("MILESTONES", tab == 1) { tab = 1 }
            }
            Spacer(Modifier.height(10.dp))

            if (tab == 0) {
                Text(
                    "Three fresh capers every day. Complete and claim!",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextLavender,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(save.dailyChallenges.challenges.size) { index ->
                        val challenge = save.dailyChallenges.challenges[index]
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(if (challenge.claimed) Color(0x80233318) else cardColor)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    challenge.description,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextCream
                                )
                                Spacer(Modifier.height(4.dp))
                                FramedProgressBar(
                                    fraction = challenge.fraction,
                                    modifier = Modifier.fillMaxWidth(0.85f)
                                )
                                Text(
                                    "${challenge.progress}/${challenge.target} · " +
                                        challenge.reward.describe().joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextLavender
                                )
                            }
                            when {
                                challenge.claimed -> Text("✓", style = MaterialTheme.typography.displayMedium, color = Gold)
                                challenge.done -> ImageTextButton(
                                    "CLAIM",
                                    { viewModel.claimChallenge(index) },
                                    Modifier.width(110.dp),
                                    primary = true,
                                    fontScale = 0.8f
                                )
                                else -> Text("…", style = MaterialTheme.typography.titleLarge, color = TextLavender)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(MilestoneId.entries.toList(), key = { it.name }) { milestone ->
                        val claimed = milestone in save.claimedMilestones
                        val progress = Milestones.progressFor(
                            milestone, save.stats, save.progress.totalStars,
                            { save.progress.completedInChapter(it) }, save.xp,
                            save.collection.masteredFamilies
                        )
                        val claimable = !claimed && progress >= milestone.target
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(if (claimed) Color(0x80233318) else cardColor)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(milestone.title, style = MaterialTheme.typography.titleMedium, color = TextCream)
                                Text(
                                    milestone.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextLavender
                                )
                                Spacer(Modifier.height(4.dp))
                                FramedProgressBar(
                                    fraction = progress.toFloat() / milestone.target,
                                    modifier = Modifier.fillMaxWidth(0.85f)
                                )
                                Text(
                                    "$progress/${milestone.target} · " +
                                        milestone.reward.describe().joinToString(" · "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextLavender
                                )
                            }
                            when {
                                claimed -> Text("✓", style = MaterialTheme.typography.displayMedium, color = Gold)
                                claimable -> ImageTextButton(
                                    "CLAIM",
                                    { viewModel.claimMilestone(milestone) },
                                    Modifier.width(110.dp),
                                    fontScale = 0.8f
                                )
                                else -> Spacer(Modifier.width(4.dp))
                            }
                        }
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                }
            }
        }
        CelebrationDialog(celebration) { viewModel.dismissCelebration() }
    }
}

@Composable
private fun TabChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFF57307E) else Color(0x66221040))
            .clickable(interaction, null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) GoldBright else TextLavender
        )
    }
}
