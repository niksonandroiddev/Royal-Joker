package com.lilyxgame.c.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilyxgame.c.audio.HapticsManager
import com.lilyxgame.c.audio.SoundManager
import com.lilyxgame.c.data.SaveRepository
import com.lilyxgame.c.domain.BoosterType
import com.lilyxgame.c.domain.GameClock
import com.lilyxgame.c.domain.MasqueradeRanks
import com.lilyxgame.c.domain.MetaProgression
import com.lilyxgame.c.domain.WinStreak
import com.lilyxgame.c.game.engine.BoardStep
import com.lilyxgame.c.game.engine.ChainValidator
import com.lilyxgame.c.game.engine.GameEngine
import com.lilyxgame.c.game.engine.LinkResult
import com.lilyxgame.c.game.engine.MoveEvents
import com.lilyxgame.c.game.engine.MoveFinder
import com.lilyxgame.c.game.engine.ObjectiveStatus
import com.lilyxgame.c.game.engine.ObjectiveEngine
import com.lilyxgame.c.game.engine.ScoreEngine
import com.lilyxgame.c.game.level.LevelConfig
import com.lilyxgame.c.game.level.Levels
import com.lilyxgame.c.game.model.Board
import com.lilyxgame.c.game.model.JewelColor
import com.lilyxgame.c.game.model.LockType
import com.lilyxgame.c.game.model.Piece
import com.lilyxgame.c.game.model.Position
import com.lilyxgame.c.game.model.SpecialType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GamePhase { INTRO, PLAYING, SHOWTIME, ENDING, VICTORY, DEFEAT, PAUSED }

/** Everything the victory/defeat overlays need to celebrate. */
data class LevelSummary(
    val victory: Boolean,
    val stars: Int,
    val score: Int,
    val movesBonus: Int,
    val xpGained: Int,
    val ranksGained: List<MasqueradeRanks.Rank>,
    val newAchievements: List<com.lilyxgame.c.domain.AchievementId>,
    val completedChallenges: Int,
    val winStreak: Int,
    val streakLabel: String?,
    val isNewBestScore: Boolean
)

data class GameUiState(
    val level: LevelConfig,
    val board: Board,
    val movesLeft: Int,
    val score: Int = 0,
    val meter: Int = 0,
    val objectives: List<ObjectiveStatus> = emptyList(),
    val selection: List<Position> = emptyList(),
    val selectionColor: JewelColor? = null,
    val loopClosed: Boolean = false,
    val resolving: Boolean = false,
    val phase: GamePhase = GamePhase.INTRO,
    val armedBooster: BoosterType? = null,
    val boosterIntro: BoosterType? = null,
    val boosterCounts: Map<BoosterType, Int> = emptyMap(),
    val boosterNotice: String? = null,
    val hint: List<Position>? = null,
    val summary: LevelSummary? = null,
    val extraMovesOffer: Boolean = false,
    val showtimeCount: Int = 0,
    val pendingSpecialAt: Position? = null
)

/** One-shot effects for sounds, haptics, particles and popups. */
sealed class GameFx {
    data class Step(val step: BoardStep) : GameFx()
    data class SelectTick(val index: Int, val position: Position, val color: JewelColor?) : GameFx()
    data class Deselect(val index: Int) : GameFx()
    data object InvalidLink : GameFx()
    data object LoopClosed : GameFx()
    data class ChainReleased(val size: Int) : GameFx()
    data object ShowtimeBegin : GameFx()
    data object OutOfMovesWarning : GameFx()
    data object BoosterUsed : GameFx()
}

class GameViewModel(
    private val levelId: Int,
    private val repository: SaveRepository,
    private val clock: GameClock,
    private val soundManager: SoundManager,
    private val hapticsManager: HapticsManager
) : ViewModel() {

    private val level: LevelConfig = Levels.byId(levelId)
    private var engine = GameEngine(level)
    private var objectiveEngine = ObjectiveEngine(level.objectives)

    private val _state = MutableStateFlow(
        GameUiState(
            level = level,
            board = engine.createBoard(),
            movesLeft = level.moves,
            objectives = ObjectiveEngine(level.objectives).statuses()
        )
    )
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _fx = MutableSharedFlow<GameFx>(extraBufferCapacity = 128)
    val fx: SharedFlow<GameFx> = _fx.asSharedFlow()

    // Whole-level accumulation for meta progression.
    private val totals = MoveEvents()
    private val bestChainByColor = mutableMapOf<JewelColor, Int>()
    private var boostersUsedThisLevel = 0
    private var showtimes = 0
    private var levelFinished = false

    private var hintJob: Job? = null

    init {
        _state.update { it.copy(objectives = objectiveEngine.statuses()) }
        viewModelScope.launch {
            repository.save.collect { save ->
                _state.update { it.copy(boosterCounts = save.boosters.counts) }
            }
        }
    }

    // ------------------------------------------------------------ lifecycle

    fun beginPlaying() {
        if (_state.value.phase == GamePhase.INTRO) {
            _state.update { it.copy(phase = GamePhase.PLAYING) }
            scheduleHint()
        }
    }

    fun pause() {
        if (_state.value.phase == GamePhase.PLAYING) {
            _state.update { it.copy(phase = GamePhase.PAUSED) }
        }
    }

    fun resume() {
        if (_state.value.phase == GamePhase.PAUSED) {
            _state.update { it.copy(phase = GamePhase.PLAYING) }
            scheduleHint()
        }
    }

    fun restart() {
        engine = GameEngine(level)
        objectiveEngine = ObjectiveEngine(level.objectives)
        resetTotals()
        levelFinished = false
        showtimes = 0
        boostersUsedThisLevel = 0
        _state.update {
            GameUiState(
                level = level,
                board = engine.createBoard(),
                movesLeft = level.moves,
                phase = GamePhase.PLAYING,
                boosterCounts = it.boosterCounts,
                objectives = objectiveEngine.statuses()
            )
        }
        scheduleHint()
    }

    private fun resetTotals() {
        totals.jewelsCleared.clear()
        totals.chainLength = 0
        totals.closedLoop = false
        totals.specialsCreated.clear()
        totals.specialsActivated.clear()
        totals.combosPerformed = 0
        totals.comboNames.clear()
        totals.tilesBroken = 0
        totals.chainsBroken = 0
        totals.locksOpened = 0
        totals.envelopesOpened = 0
        totals.chestsDelivered = 0
        totals.cascades = 0
        totals.scoreGained = 0
        totals.meterGained = 0
        totals.boardShuffled = false
        bestChainByColor.clear()
    }

    // ------------------------------------------------------------ selection

    fun onDragStart(pos: Position) {
        val s = _state.value
        if (s.phase != GamePhase.PLAYING || s.resolving) return
        if (s.armedBooster != null) return
        if (!ChainValidator.startChain(s.board, pos)) return
        clearHint()
        _state.update {
            it.copy(
                selection = listOf(pos),
                selectionColor = it.board.colorAt(pos),
                loopClosed = false
            )
        }
        emitFx(GameFx.SelectTick(0, pos, s.board.colorAt(pos)))
    }

    fun onDragOver(pos: Position) {
        val s = _state.value
        if (s.selection.isEmpty() || s.resolving || s.loopClosed) return
        when (ChainValidator.evaluate(s.board, s.selection, pos)) {
            LinkResult.EXTEND -> {
                val selection = s.selection + pos
                _state.update {
                    it.copy(
                        selection = selection,
                        selectionColor = it.selectionColor ?: it.board.colorAt(pos)
                    )
                }
                emitFx(GameFx.SelectTick(selection.size - 1, pos, s.board.colorAt(pos)))
            }

            LinkResult.BACKTRACK -> {
                val selection = s.selection.dropLast(1)
                _state.update {
                    it.copy(
                        selection = selection,
                        selectionColor = if (selection.isEmpty()) null
                        else ChainValidator.chainColor(it.board, selection)
                    )
                }
                emitFx(GameFx.Deselect(selection.size))
            }

            LinkResult.CLOSE_LOOP -> {
                _state.update { it.copy(loopClosed = true) }
                emitFx(GameFx.LoopClosed)
            }

            LinkResult.REJECT -> {
                if (pos !in s.selection && pos.isAdjacent(s.selection.last()) &&
                    s.board.isSelectable(pos)
                ) {
                    emitFx(GameFx.InvalidLink)
                }
            }
        }
    }

    fun onDragEnd() {
        val s = _state.value
        val selection = s.selection
        val loop = s.loopClosed
        if (selection.isEmpty()) return
        if (!ChainValidator.isValidChain(s.board, selection)) {
            _state.update { it.copy(selection = emptyList(), selectionColor = null, loopClosed = false) }
            if (selection.size > 1) emitFx(GameFx.InvalidLink)
            scheduleHint()
            return
        }
        val chainColor = ChainValidator.chainColor(s.board, selection)
        if (chainColor != null) {
            bestChainByColor[chainColor] =
                maxOf(bestChainByColor[chainColor] ?: 0, selection.size)
        }
        _state.update { it.copy(selection = emptyList(), selectionColor = null, loopClosed = false) }
        val resolution = engine.resolveChain(s.board, selection, loop) ?: return
        emitFx(GameFx.ChainReleased(selection.size))
        playResolution(resolution, costsMove = true)
    }

    // ----------------------------------------------------------------- taps

    fun onCellTap(pos: Position) {
        val s = _state.value
        if (s.phase != GamePhase.PLAYING || s.resolving) return
        clearHint()
        val armed = s.armedBooster
        if (armed != null) {
            applyTargetedBooster(armed, pos)
            return
        }
        val piece = s.board[pos].piece?.piece
        if (piece is Piece.Special && !s.board[pos].isLocked) {
            val resolution = engine.resolveSpecialTap(s.board, pos) ?: return
            _state.update { it.copy(pendingSpecialAt = pos) }
            playResolution(resolution, costsMove = true)
        } else {
            scheduleHint()
        }
    }

    // ------------------------------------------------------------- boosters

    fun onBoosterSlotTap(type: BoosterType) {
        val s = _state.value
        if (s.phase != GamePhase.PLAYING || s.resolving) return
        if (s.armedBooster == type) {
            _state.update { it.copy(armedBooster = null, boosterNotice = null) }
            return
        }
        if ((s.boosterCounts[type] ?: 0) <= 0) {
            _state.update { it.copy(boosterNotice = "No ${type.displayName} charges left — earn more from gifts and challenges!") }
            return
        }
        viewModelScope.launch {
            val seen = repository.save.value.settings.seenBoosterIntros
            if (type !in seen) {
                _state.update { it.copy(boosterIntro = type) }
            } else {
                armBooster(type)
            }
        }
    }

    fun confirmBoosterIntro() {
        val type = _state.value.boosterIntro ?: return
        viewModelScope.launch {
            repository.update { data ->
                data.copy(settings = data.settings.copy(seenBoosterIntros = data.settings.seenBoosterIntros + type))
            }
        }
        _state.update { it.copy(boosterIntro = null) }
        armBooster(type)
    }

    fun dismissBoosterIntro() {
        _state.update { it.copy(boosterIntro = null) }
    }

    fun dismissBoosterNotice() {
        _state.update { it.copy(boosterNotice = null) }
    }

    private fun armBooster(type: BoosterType) {
        val s = _state.value
        when (type) {
            BoosterType.EXTRA_MOVES -> consumeBoosterAnd(type) {
                _state.update { it.copy(movesLeft = it.movesLeft + 5, extraMovesOffer = false) }
            }

            BoosterType.SHUFFLE_CARDS -> consumeBoosterAnd(type) {
                val resolution = engine.applyShuffleBooster(_state.value.board)
                playResolution(resolution, costsMove = false)
            }

            BoosterType.GOLDEN_KEY -> {
                if (s.board.cells.none { it.isLocked }) {
                    _state.update { it.copy(boosterNotice = "No locks on the board — the Golden Key stays in your pocket.") }
                } else {
                    _state.update { it.copy(armedBooster = type, boosterNotice = "Tap a padlock or chain to open it.") }
                }
            }

            BoosterType.ROYAL_HAMMER ->
                _state.update { it.copy(armedBooster = type, boosterNotice = "Tap any cell to smash it.") }

            BoosterType.COLOR_FAN ->
                _state.update { it.copy(armedBooster = type, boosterNotice = "Tap a jewel to sweep its whole color away.") }
        }
    }

    private fun applyTargetedBooster(type: BoosterType, pos: Position) {
        val board = _state.value.board
        val resolution = when (type) {
            BoosterType.GOLDEN_KEY -> engine.applyKey(board, pos)
            BoosterType.ROYAL_HAMMER -> engine.applyHammer(board, pos)
            BoosterType.COLOR_FAN -> board.colorAt(pos)?.let { engine.applyColorFan(board, it) }
            else -> null
        }
        if (resolution == null) {
            // Invalid target: keep the charge, stay armed so the player can retry.
            emitFx(GameFx.InvalidLink)
            return
        }
        _state.update { it.copy(armedBooster = null, boosterNotice = null) }
        consumeBoosterAnd(type) {
            playResolution(resolution, costsMove = false)
        }
    }

    private fun consumeBoosterAnd(type: BoosterType, then: () -> Unit) {
        viewModelScope.launch {
            val consumed = repository.updateWithResult { data ->
                val next = MetaProgression.useBooster(data, type)
                if (next == null) data to false else next to true
            }
            if (consumed) {
                boostersUsedThisLevel++
                emitFx(GameFx.BoosterUsed)
                then()
            } else {
                _state.update { it.copy(armedBooster = null, boosterNotice = null) }
            }
        }
    }

    fun cancelBooster() {
        _state.update { it.copy(armedBooster = null, boosterNotice = null) }
    }

    // --------------------------------------------------------- resolution

    private fun stepDelay(step: BoardStep): Long = when (step) {
        is BoardStep.Clear -> if (step.cascadeDepth > 0) 420L else 300L
        is BoardStep.SpecialSpawn -> 240L
        is BoardStep.ObstacleHit -> 220L
        is BoardStep.EnvelopeOpened -> 300L
        is BoardStep.Gravity -> 300L
        is BoardStep.ChestDelivered -> 480L
        is BoardStep.Shuffle -> 500L
    }

    private fun playResolution(resolution: GameEngine.Resolution, costsMove: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(resolving = true, hint = null) }
            if (costsMove) {
                _state.update { it.copy(movesLeft = (it.movesLeft - 1).coerceAtLeast(0)) }
            }

            for (step in resolution.steps) {
                _state.update { it.copy(board = step.boardAfter) }
                emitFx(GameFx.Step(step))
                delay(stepDelay(step))
            }

            val events = resolution.events
            totals.merge(events)
            val newScore = _state.value.score + events.scoreGained
            val newMeter = (_state.value.meter + events.meterGained)
            objectiveEngine.onEvents(events, newScore)
            _state.update {
                it.copy(
                    score = newScore,
                    meter = newMeter.coerceAtMost(ScoreEngine.METER_MAX),
                    objectives = objectiveEngine.statuses(),
                    board = resolution.finalBoard,
                    pendingSpecialAt = null
                )
            }

            // Joker Showtime when the meter fills.
            if (newMeter >= ScoreEngine.METER_MAX && _state.value.phase == GamePhase.PLAYING &&
                !objectiveEngine.allComplete
            ) {
                runShowtime()
            }

            _state.update { it.copy(resolving = false) }
            checkEndConditions()
            scheduleHint()
        }
    }

    private suspend fun runShowtime() {
        _state.update { it.copy(phase = GamePhase.SHOWTIME, meter = ScoreEngine.METER_MAX) }
        emitFx(GameFx.ShowtimeBegin)
        showtimes++
        objectiveEngine.onShowtime()
        delay(1900L) // the theatrical overlay plays
        _state.update { it.copy(meter = 0) }

        val resolution = engine.resolveShowtime(_state.value.board)
        for (step in resolution.steps) {
            _state.update { it.copy(board = step.boardAfter) }
            emitFx(GameFx.Step(step))
            delay(stepDelay(step))
        }
        val events = resolution.events
        totals.merge(events)
        val newScore = _state.value.score + events.scoreGained
        objectiveEngine.onEvents(events, newScore)
        _state.update {
            it.copy(
                score = newScore,
                objectives = objectiveEngine.statuses(),
                board = resolution.finalBoard,
                phase = GamePhase.PLAYING
            )
        }
    }

    private fun checkEndConditions() {
        val s = _state.value
        if (levelFinished || s.phase != GamePhase.PLAYING) return
        if (objectiveEngine.allComplete) {
            finishLevel(victory = true)
            return
        }
        if (s.movesLeft <= 0) {
            if ((s.boosterCounts[BoosterType.EXTRA_MOVES] ?: 0) > 0 && !s.extraMovesOffer) {
                _state.update { it.copy(extraMovesOffer = true) }
                emitFx(GameFx.OutOfMovesWarning)
            } else {
                finishLevel(victory = false)
            }
        } else if (s.movesLeft <= 3) {
            emitFx(GameFx.OutOfMovesWarning)
        }
    }

    fun acceptExtraMovesOffer() {
        if (!_state.value.extraMovesOffer) return
        onExtraMovesConsumed()
    }

    private fun onExtraMovesConsumed() {
        consumeBoosterAnd(BoosterType.EXTRA_MOVES) {
            _state.update { it.copy(movesLeft = it.movesLeft + 5, extraMovesOffer = false) }
        }
    }

    fun declineExtraMovesOffer() {
        _state.update { it.copy(extraMovesOffer = false) }
        finishLevel(victory = false)
    }

    private fun finishLevel(victory: Boolean) {
        if (levelFinished) return
        levelFinished = true
        viewModelScope.launch {
            _state.update { it.copy(phase = GamePhase.ENDING) }

            var movesBonus = 0
            if (victory && _state.value.movesLeft > 0) {
                movesBonus = _state.value.movesLeft * ScoreEngine.UNUSED_MOVE_BONUS
                delay(350)
                _state.update { it.copy(score = it.score + movesBonus, movesLeft = 0) }
                delay(500)
            }

            val finalScore = _state.value.score
            val stars = ScoreEngine.starsFor(finalScore, level.starScores, victory)
            val previousBest = repository.save.value.progress.bestScoreFor(levelId)
            val streakBefore = repository.save.value.winStreak

            val outcome = repository.updateWithResult { data ->
                val result = MetaProgression.applyLevelEnd(
                    save = data,
                    levelId = levelId,
                    victory = victory,
                    stars = stars,
                    score = finalScore,
                    totals = totals,
                    bestChainByColor = bestChainByColor,
                    showtimes = showtimes,
                    boostersUsed = boostersUsedThisLevel,
                    today = clock.todayEpochDay()
                )
                result.save to result
            }

            _state.update {
                it.copy(
                    phase = if (victory) GamePhase.VICTORY else GamePhase.DEFEAT,
                    summary = LevelSummary(
                        victory = victory,
                        stars = stars,
                        score = finalScore,
                        movesBonus = movesBonus,
                        xpGained = outcome.xpGained,
                        ranksGained = outcome.ranksGained,
                        newAchievements = outcome.newAchievements,
                        completedChallenges = outcome.completedChallenges.size,
                        winStreak = outcome.winStreak,
                        streakLabel = WinStreak.label(if (victory) streakBefore + 1 else 0),
                        isNewBestScore = victory && finalScore > previousBest && previousBest > 0
                    )
                )
            }
        }
    }

    // ----------------------------------------------------------------- hint

    private fun scheduleHint() {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(7000)
            val s = _state.value
            if (s.phase == GamePhase.PLAYING && !s.resolving && s.selection.isEmpty()) {
                _state.update { it.copy(hint = MoveFinder.findChain(it.board)) }
            }
        }
    }

    private fun clearHint() {
        hintJob?.cancel()
        if (_state.value.hint != null) _state.update { it.copy(hint = null) }
    }

    private fun emitFx(fx: GameFx) {
        _fx.tryEmit(fx)
    }

    val hasNextLevel: Boolean get() = levelId < Levels.COUNT

    companion object {
        /** How full the meter is, 0..1, for the HUD. */
        fun meterFraction(meter: Int): Float = meter.toFloat() / ScoreEngine.METER_MAX
    }
}
