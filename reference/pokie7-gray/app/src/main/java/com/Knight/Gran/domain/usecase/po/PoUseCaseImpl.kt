package com.Knight.Gran.domain.usecase.po

import com.Knight.Gran.data.repo.pokie.pokieG.PokieG
import com.Knight.Gran.data.repo.pokie.pokieR.PokieR
import com.Knight.Gran.data.repo.pokie.pokieU.PokieU

class PoUseCaseImpl(
    private val pokieG: PokieG,
    private val pokieR: PokieR,
    private val pokieU: PokieU
): PoUseCase {
    override suspend fun po(): Triple<String, String, String> {
        return Triple(pokieU.get(), pokieG.get(), pokieR.get())
    }
}
