package com.autogenie.inhaleexhale.data.trainings.source.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlin.random.Random

const val CUSTOM_TRAINING_ID_PREFIX = "custom_"

/** Stores the exercises the user built. */
interface CustomTrainingsLocalSource {

    fun observeTrainings(): Flow<List<TrainingDto>>

    /** Adds [training] at the top, or replaces the one with the same id where it is. */
    suspend fun save(training: TrainingDto)

    suspend fun delete(id: String)

    fun newId(): String = CUSTOM_TRAINING_ID_PREFIX + Random.nextLong(0, Long.MAX_VALUE).toString(36)
}

class CustomTrainingsLocalSourceImpl(
    private val dataStore: DataStore<Preferences>,
) : CustomTrainingsLocalSource {

    private val json = Json { ignoreUnknownKeys = true }

    override fun observeTrainings(): Flow<List<TrainingDto>> =
        dataStore.data.map { prefs -> decode(prefs[KEY_CUSTOM]) }

    override suspend fun save(training: TrainingDto) = update { saved ->
        if (saved.any { it.id == training.id }) {
            saved.map { if (it.id == training.id) training else it }
        } else {
            listOf(training) + saved
        }
    }

    override suspend fun delete(id: String) = update { saved -> saved.filterNot { it.id == id } }

    private suspend fun update(transform: (List<TrainingDto>) -> List<TrainingDto>) {
        dataStore.edit { prefs ->
            prefs[KEY_CUSTOM] = json.encodeToString(transform(decode(prefs[KEY_CUSTOM])))
        }
    }

    private fun decode(value: String?): List<TrainingDto> =
        value?.let { runCatching { json.decodeFromString<List<TrainingDto>>(it) }.getOrNull() }.orEmpty()

    private companion object {
        val KEY_CUSTOM = stringPreferencesKey("custom_trainings")
    }
}
