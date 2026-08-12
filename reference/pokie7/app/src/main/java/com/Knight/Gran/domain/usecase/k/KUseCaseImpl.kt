package com.Knight.Gran.domain.usecase.k

import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.Knight.Gran.data.repo.datastore.DataStoreRepo
import com.Knight.Gran.data.repo.seven.SevenService
import com.Knight.Gran.domain.usecase.po.PoUseCase
import com.Knight.Gran.domain.usecase.`in`.InUseCase
import com.Knight.Gran.ui.views.screens.launch.LaunchEvent
import com.Knight.Gran.utils.content.Content.pokie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class KUseCaseImpl(
    private val dataStoreRepo: DataStoreRepo,
    private val poUseCase: PoUseCase,
    private val strUseCase: InUseCase,
    private val sevenService: SevenService
) : KUseCase {

    private val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig

    init {
        val et = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 60
            fetchTimeoutInSeconds = 4
        }

        remoteConfig.setConfigSettingsAsync(et)

        remoteConfig.setDefaultsAsync(
            mapOf(
                pokie(intArrayOf(101, 108, 101, 109, 101, 110, 116, 49)) to pokie(intArrayOf(104, 116, 116, 112, 115, 58, 47, 47, 103, 111, 111, 103, 108, 101, 46, 99, 111, 109)),
                pokie(intArrayOf(101, 108, 101, 109, 101, 110, 116, 50)) to pokie(intArrayOf(56, 56, 56, 56, 56)),
                pokie(intArrayOf(101, 108, 101, 109, 101, 110, 116, 51)) to pokie(intArrayOf(113, 117, 105, 99, 107))
            )
        )
    }

    override suspend fun k(): LaunchEvent {
        val one = rem(pokie(intArrayOf(101, 108, 101, 109, 101, 110, 116, 49)))
        val two = rem(pokie(intArrayOf(101, 108, 101, 109, 101, 110, 116, 50)))
        val three = rem(pokie(intArrayOf(101, 108, 101, 109, 101, 110, 116, 51)))

        return po(one, two, three)
    }

    private suspend fun rem(value: String): String {
        return runCatching {
            remoteConfig.fetchAndActivate().await()
            remoteConfig.getString(value).trim()
        }.getOrElse {
            remoteConfig.getString(value).trim()
        }
    }

    private suspend fun po(one: String, two: String, three: String): LaunchEvent {
        val (pokieU, pokieG, pokieR) = poUseCase.po()

        val ones = dataStoreRepo.getOne().ifBlank {
            dataStoreRepo.saveOne(pokieU)
            pokieU
        }

        val s = strUseCase.here(pokieR)
        val po = one + pokie(intArrayOf(47)) + pokieU

        val seven = strUseCase.there(
            pokieG = pokieG,
            pokieU = ones,
            pokieR = pokieR,
            two = two,
            three = three
        )

        return when {
            s.isNotBlank() -> {
                val ev = ev(seven, one, three)

                if (ev) {
                    dataStoreRepo.savePokie(po)
                    LaunchEvent.E(po)
                } else {
                    LaunchEvent.Po
                }
            }

            else -> {
                dataStoreRepo.savePokie(po)
                LaunchEvent.E(po)
            }
        }
    }

    private suspend fun ev(string: String, one: String, three: String): Boolean {
        return withContext(Dispatchers.IO) {
            runCatching {
                sevenService.seven(
                    one,
                    mapOf(
                        three to string
                    )
                )
            }.getOrElse { false }
        }
    }
}