package com.Knight.Gran.domain.usecase.sev

import com.Knight.Gran.ui.views.screens.launch.LaunchEvent

interface SevUseCase {
    suspend fun sev(): LaunchEvent
}