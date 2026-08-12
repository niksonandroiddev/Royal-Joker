package com.Knight.Gran.domain.usecase.pokie

import com.Knight.Gran.ui.views.screens.launch.LaunchEvent


interface PokieUseCase {
    suspend fun pokie(): LaunchEvent
}