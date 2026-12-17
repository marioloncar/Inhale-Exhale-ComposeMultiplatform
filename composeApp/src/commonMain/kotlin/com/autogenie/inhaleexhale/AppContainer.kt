package com.autogenie.inhaleexhale

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.autogenie.inhaleexhale.data.generator.data.FallbackExerciseGenerator
import com.autogenie.inhaleexhale.data.generator.data.RuleBasedExerciseGenerator
import com.autogenie.inhaleexhale.data.generator.domain.ExerciseGenerator
import com.autogenie.inhaleexhale.data.preferences.data.PreferencesRepositoryImpl
import com.autogenie.inhaleexhale.data.preferences.data.source.local.PreferencesLocalSource
import com.autogenie.inhaleexhale.data.preferences.data.source.local.PreferencesLocalSourceImpl
import com.autogenie.inhaleexhale.data.preferences.domain.PreferencesRepository
import com.autogenie.inhaleexhale.data.trainings.data.TrainingsRepositoryImpl
import com.autogenie.inhaleexhale.data.trainings.data.source.remote.TrainingsRemoteSource
import com.autogenie.inhaleexhale.data.trainings.data.source.remote.TrainingsRemoteSourceImpl
import com.autogenie.inhaleexhale.data.trainings.domain.TrainingsRepository
import kotlinx.coroutines.flow.first

object AppContainer {

    lateinit var userPreferences: DataStore<Preferences>

    private var onDeviceGenerator: ExerciseGenerator? = null

    /**
     * @param onDeviceGenerator platform AI generator (Gemini Nano on Android).
     * Null on platforms without one; the rule-based generator is used instead.
     */
    fun initialize(
        dataStore: DataStore<Preferences>,
        onDeviceGenerator: ExerciseGenerator? = null,
    ) {
        userPreferences = dataStore
        this.onDeviceGenerator = onDeviceGenerator
    }

    private val trainingsRemoteSource: TrainingsRemoteSource by lazy {
        TrainingsRemoteSourceImpl()
    }

    val trainingsRepository: TrainingsRepository by lazy {
        TrainingsRepositoryImpl(trainingsRemoteSource)
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepositoryImpl(preferencesLocalSource)
    }

    /** On-device AI first, then a keyword-based pick that works everywhere. */
    val exerciseGenerator: ExerciseGenerator by lazy {
        FallbackExerciseGenerator(
            listOfNotNull(
                onDeviceGenerator,
                RuleBasedExerciseGenerator { trainingsRepository.trainings().first() },
            )
        )
    }

    private val preferencesLocalSource: PreferencesLocalSource by lazy {
        PreferencesLocalSourceImpl(userPreferences)
    }
}
