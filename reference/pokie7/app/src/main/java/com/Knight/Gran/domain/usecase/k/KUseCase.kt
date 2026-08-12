package com.Knight.Gran.domain.usecase.k

import com.Knight.Gran.ui.views.screens.launch.LaunchEvent

interface KUseCase {
    suspend fun k(): LaunchEvent
}