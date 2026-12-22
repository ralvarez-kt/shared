package dev.ralva.shared

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import java.io.IOException

/** DataStore-backed implementation of the shared [KeyValueStorage] port. */
public class DataStoreStorage(
    private val dataStore: DataStore<Preferences>,
) : KeyValueStorage {
    override suspend fun readString(key: String): String? =
        dataStore.data
            .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
            .first()[stringPreferencesKey(key)]

    override suspend fun writeString(
        key: String,
        value: String,
    ) {
        dataStore.edit { prefs -> prefs[stringPreferencesKey(key)] = value }
    }

    override suspend fun writeBoolean(
        key: String,
        value: Boolean,
    ) {
        dataStore.edit { prefs -> prefs[booleanPreferencesKey(key)] = value }
    }

    override suspend fun readBoolean(
        key: String,
        defaultValue: Boolean,
    ): Boolean =
        dataStore.data
            .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
            .first()[booleanPreferencesKey(key)] ?: defaultValue

    override suspend fun remove(vararg keys: String) {
        dataStore.edit { prefs ->
            keys.forEach { key ->
                prefs.remove(stringPreferencesKey(key))
                prefs.remove(booleanPreferencesKey(key))
            }
        }
    }
}

/** Wraps this preferences DataStore as a shared [KeyValueStorage]. */
public fun DataStore<Preferences>.asKeyValueStorage(): KeyValueStorage = DataStoreStorage(this)
