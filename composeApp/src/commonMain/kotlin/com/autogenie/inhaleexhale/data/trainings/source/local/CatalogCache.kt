package com.autogenie.inhaleexhale.data.trainings.source.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.autogenie.inhaleexhale.data.trainings.source.remote.dto.CatalogDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** The last catalog downloaded from the backend, so the app works offline after one successful fetch. */
interface CatalogCache {

    /** Null until a catalog has been downloaded (or if the stored copy can't be read). */
    fun observe(): Flow<CatalogDto?>

    suspend fun save(catalog: CatalogDto)
}

class CatalogCacheImpl(
    private val dataStore: DataStore<Preferences>,
) : CatalogCache {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observe(): Flow<CatalogDto?> = dataStore.data.map { prefs ->
        prefs[KEY_CATALOG]?.let { runCatching { json.decodeFromString<CatalogDto>(it) }.getOrNull() }
    }

    override suspend fun save(catalog: CatalogDto) {
        dataStore.edit { prefs -> prefs[KEY_CATALOG] = json.encodeToString(catalog) }
    }

    private companion object {
        val KEY_CATALOG = stringPreferencesKey("catalog_cache")
    }
}
