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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lilyxgame.c.R
import com.lilyxgame.c.domain.MasqueradeRanks
import com.lilyxgame.c.presentation.AppViewModel
import com.lilyxgame.c.ui.components.FramedProgressBar
import com.lilyxgame.c.ui.components.ImageTextButton
import com.lilyxgame.c.ui.components.PanelBox
import com.lilyxgame.c.ui.theme.Gold
import com.lilyxgame.c.ui.theme.GoldBright
import com.lilyxgame.c.ui.theme.NeonMagenta
import com.lilyxgame.c.ui.theme.NeonViolet
import com.lilyxgame.c.ui.theme.TextCream
import com.lilyxgame.c.ui.theme.TextLavender
import com.lilyxgame.c.ui.theme.VaultNight
import com.lilyxgame.c.ui.theme.withGlow
import org.koin.androidx.compose.koinViewModel

private val cardShape = RoundedCornerShape(16.dp)
private val cardColor = Color(0xB2200E3C)

/** Cosmetic profile frames unlocked by Masquerade Rank rewards. */
private val frameStyles = mapOf(
    "classic" to ("Classic" to Color(0xFF8A6BB0)),
    "velvet" to ("Velvet" to Color(0xFFB03A6E)),
    "gilded" to ("Gilded" to Gold),
    "crown" to ("Crown" to GoldBright),
    "joker" to ("Joker" to NeonMagenta),
    "legend" to ("Legend" to NeonViolet)
)

// ----------------------------------------------------------------- profile

@Composable
fun ProfileScreen(onBack: () -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()
    val rank = MasqueradeRanks.rankFor(save.xp)
    val next = MasqueradeRanks.nextRank(save.xp)
    val frameColor = frameStyles[save.selectedFrame]?.second ?: Color(0xFF8A6BB0)

    MetaScreen("MASQUERADE RANK", onBack) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(frameColor.copy(alpha = 0.55f), Color.Transparent)))
                    .border(4.dp, frameColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🎭", style = MaterialTheme.typography.displayLarge)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                rank.title,
                style = MaterialTheme.typography.displayMedium.withGlow(NeonViolet, 14f),
                color = GoldBright,
                textAlign = TextAlign.Center
            )
            Text(
                "Rank ${rank.index + 1} of ${MasqueradeRanks.all.size}",
                style = MaterialTheme.typography.labelMedium,
                color = TextLavender
            )
            Spacer(Modifier.height(6.dp))
            FramedProgressBar(
                fraction = MasqueradeRanks.progressToNext(save.xp),
                modifier = Modifier.fillMaxWidth(0.7f)
            )
            Text(
                if (next != null) "${save.xp} / ${next.xpRequired} XP → ${next.title}"
                else "${save.xp} XP · the ladder is conquered!",
                style = MaterialTheme.typography.labelMedium,
                color = TextCream
            )

            Spacer(Modifier.height(14.dp))
            StatStrip(
                listOf(
                    "★ Stars" to save.progress.totalStars.toString(),
                    "Victories" to save.stats.victories.toString(),
                    "Win streak" to save.winStreak.toString(),
                    "Perfect" to save.stats.perfectLevels.toString()
                )
            )

            Spacer(Modifier.height(16.dp))
            Text("PROFILE FRAMES", style = MaterialTheme.typography.titleMedium, color = GoldBright)
            Text(
                "Earned through Masquerade Ranks",
                style = MaterialTheme.typography.labelSmall,
                color = TextLavender
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                for ((id, style) in frameStyles) {
                    val (name, color) = style
                    val unlocked = id in save.unlockedFrames
                    val selected = id == save.selectedFrame
                    val interaction = remember { MutableInteractionSource() }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable(interaction, null, enabled = unlocked) {
                            viewModel.selectFrame(id)
                        }
                    ) {
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = if (unlocked) 0.5f else 0.12f))
                                .border(
                                    if (selected) 3.dp else 1.dp,
                                    if (selected) TextCream else color,
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!unlocked) Text("🔒", style = MaterialTheme.typography.labelMedium)
                        }
                        Text(
                            name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) TextCream else TextLavender
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("RANK LADDER", style = MaterialTheme.typography.titleMedium, color = GoldBright)
            Spacer(Modifier.height(6.dp))
            for (r in MasqueradeRanks.all) {
                val reached = save.xp >= r.xpRequired
                Row(
                    Modifier
                        .fillMaxWidth(0.94f)
                        .padding(vertical = 3.dp)
                        .clip(cardShape)
                        .background(if (r.index == rank.index) Color(0xB23A215E) else cardColor)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (reached) "✓" else "•",
                        color = if (reached) Gold else TextLavender,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.width(24.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            r.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (reached) GoldBright else TextCream
                        )
                        val rewardText = r.reward.describe().joinToString(" · ")
                        if (rewardText.isNotEmpty()) {
                            Text(rewardText, style = MaterialTheme.typography.labelSmall, color = TextLavender)
                        }
                    }
                    Text(
                        "${r.xpRequired} XP",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextLavender
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatStrip(stats: List<Pair<String, String>>) {
    Row(
        Modifier
            .fillMaxWidth(0.94f)
            .clip(cardShape)
            .background(cardColor)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        for ((label, value) in stats) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(value, style = MaterialTheme.typography.titleLarge, color = GoldBright)
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextLavender)
            }
        }
    }
}

// ----------------------------------------------------------------- records

@Composable
fun RecordsScreen(onBack: () -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()
    val s = save.stats

    MetaScreen("HALL OF RECORDS", onBack) {
        val records = listOf(
            Triple("💎", "Total jewels collected", s.totalJewels),
            Triple("⛓", "Longest chain", s.longestChain),
            Triple("🏆", "Highest level score", s.highestLevelScore),
            Triple("⚡", "Best single-move score", s.bestSingleMoveScore),
            Triple("🎇", "Cascades set off", s.cascadesTotal),
            Triple("🃏", "Special pieces created", s.specialsCreated),
            Triple("✨", "Special combos fused", s.specialCombos),
            Triple("🎭", "Showtimes triggered", s.showtimes),
            Triple("📦", "Chests delivered", s.chestsDelivered),
            Triple("🔓", "Padlocks opened", s.locksOpened),
            Triple("🧱", "Cracked tiles destroyed", s.tilesBroken),
            Triple("✉", "Envelopes unsealed", s.envelopesOpened),
            Triple("🔥", "Best win streak", s.bestWinStreak),
            Triple("🎯", "Victories", s.victories),
            Triple("🕹", "Heists attempted", s.gamesPlayed)
        )
        Spacer(Modifier.height(6.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(records.size) { index ->
                val (icon, label, value) = records[index]
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(cardColor)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(icon, style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(36.dp))
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextCream,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        value.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldBright
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

// ---------------------------------------------------------------- settings

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val viewModel: AppViewModel = koinViewModel()
    val save by viewModel.save.collectAsState()
    var showPrivacy by remember { mutableStateOf(false) }

    MetaScreen("SETTINGS", onBack) {
        Spacer(Modifier.height(10.dp))
        SettingRow("🎵", "Music", save.settings.musicEnabled) { viewModel.setMusic(it) }
        SettingRow("🔊", "Sound Effects", save.settings.soundEnabled) { viewModel.setSound(it) }
        SettingRow("📳", "Haptics", save.settings.hapticsEnabled) { viewModel.setHaptics(it) }
        Spacer(Modifier.height(18.dp))
        ImageTextButton(
            "PRIVACY POLICY",
            { showPrivacy = true },
            Modifier.fillMaxWidth(0.72f),
            primary = false,
            fontScale = 0.85f
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "Classic Jewels: Masquerade Heist v1.0\n" +
                "A fully offline, fictional puzzle game.\nNo purchases · no ads · no gambling.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextLavender,
            textAlign = TextAlign.Center
        )
    }

    if (showPrivacy) {
        val interaction = remember { MutableInteractionSource() }
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(0xC8100422))
                .clickable(interaction, null) {},
            contentAlignment = Alignment.Center
        ) {
            PanelBox(Modifier.fillMaxWidth(0.9f)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "PRIVACY POLICY",
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldBright
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(
                        Modifier
                            .height(280.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            "Classic Jewels: Masquerade Heist stores all of its data — level progress, " +
                                "stars, XP, collections, achievements, boosters and settings — only on this " +
                                "device, using local app storage.\n\n" +
                                "The game does not collect, transmit or share any personal information. " +
                                "It has no accounts, no analytics, no advertising and no network features.\n\n" +
                                "Uninstalling the app removes all stored data permanently.\n\n" +
                                "This is a fictional game: it contains no real-money mechanics, no wagering " +
                                "and no gambling of any kind.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextCream
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    ImageTextButton("CLOSE", { showPrivacy = false }, Modifier.fillMaxWidth(0.6f))
                }
            }
        }
    }
}

@Composable
private fun SettingRow(icon: String, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth(0.94f)
            .padding(vertical = 5.dp)
            .clip(cardShape)
            .background(cardColor)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(40.dp))
        Text(
            label,
            style = MaterialTheme.typography.titleMedium,
            color = TextCream,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GoldBright,
                checkedTrackColor = Color(0xFF57307E),
                uncheckedThumbColor = TextLavender,
                uncheckedTrackColor = VaultNight
            )
        )
    }
}
