package com.Knight.Gran.domain.usecase.sev

import com.Knight.Gran.data.repo.datastore.DataStoreRepo
import com.Knight.Gran.domain.usecase.k.KUseCase
import com.Knight.Gran.ui.views.screens.launch.LaunchEvent

class SevUseCaseImpl(
    private val dataStoreRepo: DataStoreRepo,
    private val kUseCase: KUseCase
) : SevUseCase {
    override suspend fun sev(): LaunchEvent {
        val pokie = dataStoreRepo.getPokie()
        return if (pokie.isNotBlank()) {
            LaunchEvent.E(pokie)
        } else {
            kUseCase.k()
        }
    }
}