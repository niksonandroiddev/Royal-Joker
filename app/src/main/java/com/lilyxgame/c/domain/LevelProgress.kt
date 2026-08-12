package com.lilyxgame.c.domain

import com.lilyxgame.c.game.level.Chapters
import com.lilyxgame.c.game.level.Levels

data class LevelResult(val stars: Int = 0, val bestScore: Int = 0)

/** Which levels are beaten, their stars and best scores. */
data class ProgressState(val results: Map<Int, LevelResult> = emptyMap()) {

    val totalStars: Int get() = results.values.sumOf { it.stars }

    fun starsFor(levelId: Int): Int = results[levelId]?.stars ?: 0

    fun bestScoreFor(levelId: Int): Int = results[levelId]?.bestScore ?: 0

    fun isCompleted(levelId: Int): Boolean = starsFor(levelId) > 0

    fun completedInChapter(chapterIndex: Int): Int {
        val first = chapterIndex * Chapters.LEVELS_PER_CHAPTER + 1
        return (first until first + Chapters.LEVELS_PER_CHAPTER).count { isCompleted(it) }
    }

    /** A level is playable when its predecessor is beaten and its chapter is open. */
    fun isUnlocked(levelId: Int): Boolean {
        if (levelId < 1 || levelId > Levels.COUNT) return false
        val chapter = Chapters.forLevel(levelId)
        if (totalStars < chapter.starsRequired) return false
        if (levelId == 1) return true
        return isCompleted(levelId - 1)
    }

    fun isChapterUnlocked(chapterIndex: Int): Boolean {
        val chapter = Chapters.all[chapterIndex]
        if (totalStars < chapter.starsRequired) return false
        if (chapterIndex == 0) return true
        val firstLevel = chapterIndex * Chapters.LEVELS_PER_CHAPTER + 1
        return isCompleted(firstLevel - 1)
    }

    /** The furthest playable level (the map scrolls here). */
    val currentLevel: Int
        get() = (1..Levels.COUNT).lastOrNull { isUnlocked(it) } ?: 1

    fun record(levelId: Int, stars: Int, score: Int): ProgressState {
        val before = results[levelId] ?: LevelResult()
        return copy(
            results = results + (levelId to LevelResult(
                stars = maxOf(before.stars, stars),
                bestScore = maxOf(before.bestScore, score)
            ))
        )
    }

    val perfectLevels: Int get() = results.values.count { it.stars >= 3 }
}

/** Player settings. Everything on by default. */
data class GameSettings(
    val musicEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    /** Booster explainer dialogs already shown. */
    val seenBoosterIntros: Set<BoosterType> = emptySet(),
    val seenHowToPlay: Boolean = false
)
