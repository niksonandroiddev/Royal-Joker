package com.lilyxgame.c.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilyxgame.c.audio.HapticsManager
import com.lilyxgame.c.audio.SoundManager
import com.lilyxgame.c.data.SaveData
import com.lilyxgame.c.data.SaveRepository
import com.lilyxgame.c.domain.BoosterType
import com.lilyxgame.c.domain.DailyChallengeGenerator
import com.lilyxgame.c.domain.GameClock
import com.lilyxgame.c.domain.MetaProgression
import com.lilyxgame.c.domain.MilestoneId
import com.lilyxgame.c.domain.RewardBundle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** A reward the UI should celebrate (gift claim, chest, milestone...). */
data class RewardCelebration(val title: String, val reward: RewardBundle)

/**
 * Shared view-model for all meta screens (menu, map, collection, profile...).
 * Gameplay has its own [com.lilyxgame.c.presentation.game.GameViewModel].
 */
class AppViewModel(
    private val repository: SaveRepository,
    private val clock: GameClock,
    private val soundManager: SoundManager,
    private val hapticsManager: HapticsManager
) : ViewModel() {

    val save: StateFlow<SaveData> = repository.save

    private val _celebration = MutableStateFlow<RewardCelebration?>(null)
    val celebration: StateFlow<RewardCelebration?> = _celebration.asStateFlow()

    val today: Long get() = clock.todayEpochDay()

    init {
        // Keep audio/haptics gates in sync with settings.
        viewModelScope.launch {
            repository.save.collect { data ->
                soundManager.soundEnabled = data.settings.soundEnabled
                hapticsManager.enabled = data.settings.hapticsEnabled
            }
        }
        // Roll daily challenges forward on app start.
        viewModelScope.launch {
            repository.update { data ->
                data.copy(
                    dailyChallenges = DailyChallengeGenerator.refreshed(
                        data.dailyChallenges, clock.todayEpochDay()
                    )
                )
            }
        }
    }

    fun dismissCelebration() {
        _celebration.value = null
    }

    // ------------------------------------------------------------- settings

    fun setMusic(enabled: Boolean) = updateSettings { it.copy(musicEnabled = enabled) }
    fun setSound(enabled: Boolean) = updateSettings { it.copy(soundEnabled = enabled) }
    fun setHaptics(enabled: Boolean) = updateSettings { it.copy(hapticsEnabled = enabled) }
    fun markHowToPlaySeen() = updateSettings { it.copy(seenHowToPlay = true) }

    private fun updateSettings(transform: (com.lilyxgame.c.domain.GameSettings) -> com.lilyxgame.c.domain.GameSettings) {
        viewModelScope.launch {
            repository.update { it.copy(settings = transform(it.settings)) }
        }
    }

    fun selectFrame(frameId: String) {
        viewModelScope.launch {
            repository.update { data ->
                if (frameId in data.unlockedFrames) data.copy(selectedFrame = frameId) else data
            }
        }
    }

    // --------------------------------------------------------------- claims

    fun claimDailyGift() {
        viewModelScope.launch {
            val reward = repository.updateWithResult { data ->
                MetaProgression.claimDailyGift(data, clock.todayEpochDay())
                    ?: (data to null)
            }
            if (reward != null) _celebration.value = RewardCelebration("Daily Gift", reward)
        }
    }

    fun claimChallenge(index: Int) {
        viewModelScope.launch {
            val reward = repository.updateWithResult { data ->
                MetaProgression.claimChallenge(data, index, clock.todayEpochDay())
                    ?: (data to null)
            }
            if (reward != null) _celebration.value = RewardCelebration("Challenge Complete", reward)
        }
    }

    fun claimStarChest(starsRequired: Int) {
        viewModelScope.launch {
            val reward = repository.updateWithResult { data ->
                MetaProgression.claimStarChest(data, starsRequired) ?: (data to null)
            }
            if (reward != null) _celebration.value = RewardCelebration("Milestone Chest", reward)
        }
    }

    fun claimMilestone(id: MilestoneId) {
        viewModelScope.launch {
            val reward = repository.updateWithResult { data ->
                MetaProgression.claimMilestone(data, id) ?: (data to null)
            }
            if (reward != null) _celebration.value = RewardCelebration(id.title, reward)
        }
    }

    // ---------------------------------------------------------------- audio

    fun click() {
        soundManager.play(com.lilyxgame.c.audio.Sfx.CLICK)
    }
}
