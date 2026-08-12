package com.Knight.Gran.domain.usecase.`in`


import com.Knight.Gran.utils.content.Content.encode
import com.Knight.Gran.utils.content.Content.pokie
import com.Knight.Gran.utils.content.Content.seven

class InUseCaseImpl: InUseCase {
    override fun here(pokieR: String): String {
        if (pokieR.isBlank()) return pokie(intArrayOf())
        return if (pokieR.contains(
                pokie(
                    intArrayOf(
                        117,
                        116,
                        109,
                        95,
                        115,
                        111,
                        117,
                        114,
                        99,
                        101,
                        61,
                        103,
                        111,
                        111,
                        103,
                        108,
                        101,
                        45,
                        112,
                        108,
                        97,
                        121,
                        38,
                        117,
                        116,
                        109,
                        95,
                        109,
                        101,
                        100,
                        105,
                        117,
                        109,
                        61,
                        111,
                        114,
                        103,
                        97,
                        110,
                        105,
                        99
                    )
                )
            )
        ) {
            pokie(intArrayOf())
        } else {
            encode(pokieR)
        }
    }

    override fun there(pokieU: String, pokieG: String, pokieR: String, two: String, three: String): String {
        val seven = buildList {
            if (pokieG.isNotBlank()) add(three + pokie(intArrayOf(95, 103, 61)) + pokieG)
            if (pokieU.isNotBlank()) add(three + pokie(intArrayOf(95, 117, 61)) + pokieU)
            if (pokieR.isNotBlank()) add(three + pokie(intArrayOf(95, 114, 61)) + pokieR)
        }
        if (seven.isEmpty()) return pokie(intArrayOf())
        return seven(seven.joinToString(pokie(intArrayOf(38))), two)
    }
}