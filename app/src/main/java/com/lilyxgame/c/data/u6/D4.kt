package com.lilyxgame.c.data.u6

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lilyxgame.c.core.n2.P9
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

private val Context.x4: DataStore<Preferences> by preferencesDataStore(name = P9.a7)

class D4(context: Context) {

    private val store: DataStore<Preferences> = context.x4

    private val p = booleanPreferencesKey(P9.a8)
    private val q = stringPreferencesKey(P9.a9)
    private val r = stringPreferencesKey(P9.b0)
    private val s = intPreferencesKey(P9.b1)

    private suspend fun z(): Preferences =
        store.data.catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }.first()

    suspend fun a(): Boolean = z()[p] ?: false





    suspend fun b() {
        store.edit { prefs ->
            val revision = prefs[s] ?: 0
            if (revision < NEXT) {
                prefs[p] = false
                prefs[q] = ""
                prefs[s] = NEXT
            }
        }
    }

    suspend fun c(): String? = z()[q]

    suspend fun d(link: String) {
        store.edit { it[q] = link }
    }

    suspend fun e() {
        store.edit { prefs ->
            prefs[p] = true
            prefs[q] = ""
        }
    }


    suspend fun h(fallback: String): String {
        val existing = z()[r]
        if (!existing.isNullOrBlank()) return existing
        store.edit { prefs -> prefs[r] = fallback }
        return fallback
    }

    suspend fun i(): String? = z()[r]?.takeIf { it.isNotBlank() }

    private companion object {
        const val NEXT = 8
    }
}
