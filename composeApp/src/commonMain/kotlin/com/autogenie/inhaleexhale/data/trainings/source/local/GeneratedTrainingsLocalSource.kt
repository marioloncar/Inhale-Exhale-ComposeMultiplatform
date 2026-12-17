package com.autogenie.inhaleexhale.data.trainings.source.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

/** Stores AI-generated trainings so they survive app restarts. */
interface GeneratedTrainingsLocalSource {

    fun observeTrainings(): Flow<List<TrainingDto>>

    suspend fun save(training: TrainingDto)
}

class GeneratedTrainingsLocalSourceImpl(
    private val dataStore: DataStore<Preferences>,
) : GeneratedTrainingsLocalSource {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeTrainings(): Flow<List<TrainingDto>> =
        dataStore.data.map { prefs -> decode(prefs[KEY_GENERATED]) }

    override suspend fun save(training: TrainingDto) {
        dataStore.edit { prefs ->
            val updated = listOf(training) + decode(prefs[KEY_GENERATED])
                .filterNot { it.id == training.id }
                .take(MAX_SAVED - 1)
            prefs[KEY_GENERATED] = json.encodeToString(updated)
        }
    }

    private fun decode(value: String?): List<TrainingDto> =
        value?.let { runCatching { json.decodeFromString<List<TrainingDto>>(it) }.getOrNull() }.orEmpty()

    private companion object {
        val KEY_GENERATED = stringPreferencesKey("generated_trainings")
        const val MAX_SAVED = 20
    }
}
