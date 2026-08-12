package com.Knight.Gran.data.repo.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.Knight.Gran.data.repo.datastore.DataStoreRepoImpl.PreferencesKeys.dataStore
import com.Knight.Gran.utils.content.Content.pokie
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class DataStoreRepoImpl(private val context: Context) :
    DataStoreRepo {

    private object PreferencesKeys {
        val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
            name = pokie(intArrayOf(106, 111, 107, 105, 110, 103))
        )
        val SCORE = intPreferencesKey(
            pokie(intArrayOf(115, 99, 111, 114, 101))
        )
        val BEST_SCORE = intPreferencesKey(
            pokie(intArrayOf(98, 101, 115, 116, 95, 115, 99, 111, 114, 101))
        )
    }

    override fun saveScore(score: Int) {
        runBlocking {
            context.dataStore.edit { preferences ->
                preferences[PreferencesKeys.SCORE] = score
                val best = preferences[PreferencesKeys.BEST_SCORE] ?: 0
                if (score > best) {
                    preferences[PreferencesKeys.BEST_SCORE] = score
                }
            }
        }
    }

    override fun getScore(): Int {
        return runBlocking {
            val preferences = context.dataStore.data.first()
            preferences[PreferencesKeys.SCORE] ?: 0
        }
    }

    override fun getBestScore(): Int {
        return runBlocking {
            val preferences = context.dataStore.data.first()
            preferences[PreferencesKeys.BEST_SCORE] ?: 0
        }
    }

    override fun savePokie(pokie: String) {
        runBlocking {
            context.dataStore.edit { preferences ->
                preferences[
                    stringPreferencesKey(
                        pokie(intArrayOf(108, 105, 110, 107, 95, 107, 101, 121))
                    )
                ] = pokie
            }
        }
    }

    override fun getPokie(): String {
        return runBlocking {
            val preferences = context.dataStore.data.first()
            preferences[
                stringPreferencesKey(
                    pokie(intArrayOf(108, 105, 110, 107, 95, 107, 101, 121))
                )
            ] ?: pokie(intArrayOf())
        }
    }

    override fun saveSeven() {
        runBlocking {
            context.dataStore.edit { preferences ->
                preferences[
                    booleanPreferencesKey(
                        pokie(
                            intArrayOf(
                                103,
                                97,
                                109,
                                101,
                                95,
                                119,
                                97,
                                115,
                                95,
                                108,
                                97,
                                117,
                                110,
                                99,
                                104,
                                101,
                                100
                            )
                        )
                    )
                ] = true
            }
        }
    }

    override fun getSeven(): Boolean {
        return runBlocking {
            val preferences = context.dataStore.data.first()
            preferences[
                booleanPreferencesKey(
                    pokie(
                        intArrayOf(
                            103,
                            97,
                            109,
                            101,
                            95,
                            119,
                            97,
                            115,
                            95,
                            108,
                            97,
                            117,
                            110,
                            99,
                            104,
                            101,
                            100
                        )
                    )
                )
            ] ?: false
        }
    }

    override fun saveOne(one: String) {
        runBlocking {
            context.dataStore.edit { preferences ->
                preferences[
                    stringPreferencesKey(
                        pokie(intArrayOf(117, 117, 105, 100))
                    )
                ] = one
            }
        }
    }

    override fun getOne(): String {
        return runBlocking {
            val preferences = context.dataStore.data.first()
            preferences[
                stringPreferencesKey(
                    pokie(intArrayOf(117, 117, 105, 100))
                )
            ] ?: pokie(intArrayOf())
        }
    }
}