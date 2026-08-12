package com.Knight.Gran.domain.usecase.`in`

interface InUseCase {
    fun here(pokieR: String): String
    fun there(pokieU: String, pokieG: String, pokieR: String, two: String, three: String): String
}