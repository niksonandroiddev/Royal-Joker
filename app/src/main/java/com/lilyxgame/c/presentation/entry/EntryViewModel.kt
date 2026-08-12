package com.lilyxgame.c.presentation.entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lilyxgame.c.domain.gate.LaunchDecider
import com.lilyxgame.c.domain.gate.Vt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EntryViewModel(private val decider: LaunchDecider) : ViewModel() {

    sealed interface State {
        data object Loading : State
        data class Resolved(val outcome: Vt) : State
    }

    private val _state = MutableStateFlow<State>(State.Loading)
    val state: StateFlow<State> = _state.asStateFlow()

    private var started = false

    fun start() {
        if (started) return
        started = true
        viewModelScope.launch {
            val outcome = runCatching { decider.decide() }.getOrDefault(Vt.Aa)
            _state.value = State.Resolved(outcome)
        }
    }

    /** Re-run the decision after the offline notice. */
    fun retry() {
        started = false
        _state.value = State.Loading
        start()
    }
}
