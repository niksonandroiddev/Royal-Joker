package com.Knight.Gran.ui.views.screens.launch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Knight.Gran.domain.usecase.ven.VenUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class LaunchViewModel(
    private val venUseCase: VenUseCase
) : ViewModel() {

    private val _event = MutableSharedFlow<LaunchEvent>(replay = 1)
    val event = _event.asSharedFlow()

    init {
        ikEvent()
    }

    private fun ikEvent() {
        viewModelScope.launch {
            val ik = venUseCase.ven()
            _event.emit(ik)
        }
    }
}
