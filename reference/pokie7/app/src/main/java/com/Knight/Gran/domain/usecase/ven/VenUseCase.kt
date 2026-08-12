package com.Knight.Gran.domain.usecase.ven

import com.Knight.Gran.ui.views.screens.launch.LaunchEvent


interface VenUseCase {
    suspend fun ven(): LaunchEvent
}