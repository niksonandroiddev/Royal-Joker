package com.Knight.Gran.data.repo.pokie.pokieR

interface PokieR {
    suspend fun get(): String
}