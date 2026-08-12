package com.lilyxgame.c.game.engine

import com.lilyxgame.c.game.level.Objective
import com.lilyxgame.c.game.model.SpecialType

/** Live progress for one objective. */
data class ObjectiveStatus(
    val objective: Objective,
    val progress: Int,
    val justCompleted: Boolean
) {
    val done: Boolean get() = progress >= objective.target
    val fraction: Float get() = (progress.toFloat() / objective.target).coerceIn(0f, 1f)
}

/**
 * Tracks a level's objectives against the stream of [MoveEvents].
 */
class ObjectiveEngine(private val objectives: List<Objective>) {

    private val progress = IntArray(objectives.size)
    private val completedFlags = BooleanArray(objectives.size)
    private var lastJustCompleted = emptySet<Int>()

    fun onEvents(events: MoveEvents, totalScore: Int) {
        val justCompleted = mutableSetOf<Int>()
        objectives.forEachIndexed { i, objective ->
            val before = progress[i]
            progress[i] = when (objective) {
                is Objective.CollectJewels ->
                    before + (events.jewelsCleared[objective.color] ?: 0)
                is Objective.ReachScore -> totalScore
                is Objective.ClearTiles -> before + events.tilesBroken
                is Objective.BreakChains -> before + events.chainsBroken
                is Objective.OpenLocks -> before + events.locksOpened
                is Objective.OpenEnvelopes -> before + events.envelopesOpened
                is Objective.DeliverChests -> before + events.chestsDelivered
                is Objective.CreateSpecials -> before + createdOfType(events, objective.type)
                is Objective.ActivateShowtime -> before
            }.coerceAtMost(objective.target)
            if (!completedFlags[i] && progress[i] >= objective.target) {
                completedFlags[i] = true
                justCompleted += i
            }
        }
        lastJustCompleted = justCompleted
    }

    fun onShowtime() {
        val justCompleted = mutableSetOf<Int>()
        objectives.forEachIndexed { i, objective ->
            if (objective is Objective.ActivateShowtime && progress[i] < objective.target) {
                progress[i] = (progress[i] + 1).coerceAtMost(objective.target)
                if (!completedFlags[i] && progress[i] >= objective.target) {
                    completedFlags[i] = true
                    justCompleted += i
                }
            }
        }
        lastJustCompleted = justCompleted
    }

    private fun createdOfType(events: MoveEvents, type: SpecialType?): Int =
        if (type == null) events.totalSpecialsCreated
        else events.specialsCreated[type] ?: 0

    fun statuses(): List<ObjectiveStatus> = objectives.mapIndexed { i, objective ->
        ObjectiveStatus(objective, progress[i], i in lastJustCompleted)
    }

    val allComplete: Boolean
        get() = objectives.indices.all { progress[it] >= objectives[it].target }
}
