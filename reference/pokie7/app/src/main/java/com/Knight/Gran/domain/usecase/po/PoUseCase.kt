package com.Knight.Gran.domain.usecase.po

interface PoUseCase {
    suspend fun po(): Triple<String, String, String>
}