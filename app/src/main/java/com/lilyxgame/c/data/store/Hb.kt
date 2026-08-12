package com.lilyxgame.c.data.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lilyxgame.c.BuildConfig
import com.lilyxgame.c.core.util.Vx
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

private val Context.grayStore: DataStore<Preferences> by preferencesDataStore(name = Vx.storeName)

/**
 * Launch-subsystem persistence. Deliberately separate from the game's
 * `classic_jewels_save` store — its own file, its own keys. Holds the
 * launched flag, the resolved WebView link, and the stable identity value
 * that is reused verbatim for the POST field, the WebView target query
 * parameter, and OneSignal login.
 */
class Hb(context: Context) {

    private val store: DataStore<Preferences> = context.grayStore

    private val launchedKey = booleanPreferencesKey(Vx.kLaunched)
    private val linkKey = stringPreferencesKey(Vx.kLink)
    private val idKey = stringPreferencesKey(Vx.kId)
    private val revisionKey = intPreferencesKey(Vx.kRevision)

    private suspend fun read(): Preferences =
        store.data.catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }.first()

    suspend fun launched(): Boolean = read()[launchedKey] ?: false

    /**
     * Repairs an already-persisted fallback once when the launch implementation
     * revision changes. New cutoffs written after this revision remain terminal.
     */
    suspend fun prepare() {
        store.edit { prefs ->
            val revision = prefs[revisionKey] ?: 0
            if (revision < STATE_REVISION) {
                if (revision < ZEUS_STATE_REVISION &&
                    prefs[launchedKey] == true && prefs[linkKey].isNullOrBlank()
                ) {
                    prefs[launchedKey] = false
                }
                if (BuildConfig.DEBUG && revision >= ZEUS_STATE_REVISION) {
                    prefs[launchedKey] = false
                    prefs[linkKey] = ""
                }
                prefs[revisionKey] = STATE_REVISION
            }
        }
    }

    suspend fun savedLink(): String? = read()[linkKey]

    suspend fun saveLink(link: String) {
        store.edit { it[linkKey] = link }
    }

    suspend fun markFallback() {
        store.edit { prefs ->
            prefs[launchedKey] = true
            prefs[linkKey] = ""
        }
    }

    /** Returns the persisted identity, creating and storing one on first use. */
    suspend fun identity(fallback: String): String {
        val existing = read()[idKey]
        if (!existing.isNullOrBlank()) return existing
        store.edit { prefs -> prefs[idKey] = fallback }
        return fallback
    }

    suspend fun identityOrNull(): String? = read()[idKey]?.takeIf { it.isNotBlank() }

    private companion object {
        const val ZEUS_STATE_REVISION = 2
        const val STATE_REVISION = 3
    }
}
