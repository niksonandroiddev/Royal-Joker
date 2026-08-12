package com.lilyxgame.c.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.IOException

val Context.jewelsDataStore: DataStore<Preferences> by preferencesDataStore("classic_jewels_save")

/**
 * Single source of truth for all persisted state. One JSON blob under one key,
 * updated atomically; corrupted content decodes to safe defaults.
 */
class SaveRepository(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope
) {
    private val key = stringPreferencesKey("save_v1")

    val save: StateFlow<SaveData> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs -> SaveCodec.decode(prefs[key]) }
        .stateIn(scope, SharingStarted.Eagerly, SaveData())

    /** Suspends until the on-disk save has actually been read once. */
    suspend fun awaitLoaded(): SaveData {
        val prefs = runCatching { dataStore.data.first() }.getOrNull()
        return SaveCodec.decode(prefs?.get(key))
    }

    suspend fun update(transform: (SaveData) -> SaveData) {
        dataStore.edit { prefs ->
            val current = SaveCodec.decode(prefs[key])
            prefs[key] = SaveCodec.encode(transform(current))
        }
    }

    /** Atomic update that also returns a computed result (rank-ups, rewards, ...). */
    suspend fun <R> updateWithResult(transform: (SaveData) -> Pair<SaveData, R>): R {
        var result: R? = null
        dataStore.edit { prefs ->
            val current = SaveCodec.decode(prefs[key])
            val (next, r) = transform(current)
            result = r
            prefs[key] = SaveCodec.encode(next)
        }
        @Suppress("UNCHECKED_CAST")
        return result as R
    }
}
