package com.Knight.Gran.domain.usecase.ven

import com.Knight.Gran.data.repo.datastore.DataStoreRepo
import com.Knight.Gran.domain.usecase.pokie.PokieUseCase
import com.Knight.Gran.ui.views.screens.launch.LaunchEvent

class VenUseCaseImpl(
    private val dataStoreRepo: DataStoreRepo,
    private val pokieUseCase: PokieUseCase
) : VenUseCase {

    override suspend fun ven(): LaunchEvent {
        return if (dataStoreRepo.getSeven()) LaunchEvent.Po else pokieUseCase.pokie()
    }
}
