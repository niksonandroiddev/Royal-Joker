package com.Knight.Gran.domain.usecase.pokie

import com.Knight.Gran.data.repo.n.NRepo
import com.Knight.Gran.domain.usecase.sev.SevUseCase
import com.Knight.Gran.ui.views.screens.launch.LaunchEvent

class PokieUseCaseImpl(private val nRepo: NRepo, private val sevUseCase: SevUseCase) : PokieUseCase {
    override suspend fun pokie(): LaunchEvent {
        return if (!nRepo.n()) {
            LaunchEvent.Ki
        } else sevUseCase.sev()
    }
}