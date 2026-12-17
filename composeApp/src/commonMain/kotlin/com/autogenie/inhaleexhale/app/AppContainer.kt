package com.autogenie.inhaleexhale.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.autogenie.inhaleexhale.data.trainings.source.generator.FallbackExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.generator.RuleBasedExerciseGenerator
import com.autogenie.inhaleexhale.domain.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.preferences.PreferencesRepositoryImpl
import com.autogenie.inhaleexhale.data.preferences.source.PreferencesLocalSource
import com.autogenie.inhaleexhale.data.preferences.source.PreferencesLocalSourceImpl
import com.autogenie.inhaleexhale.domain.repository.PreferencesRepository
import com.autogenie.inhaleexhale.data.trainings.TrainingsRepositoryImpl
import com.autogenie.inhaleexhale.data.trainings.source.TrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.TrainingsLocalSourceImpl
import com.autogenie.inhaleexhale.domain.repository.TrainingsRepository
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

    private val trainingsRemoteSource: TrainingsLocalSource by lazy {
        TrainingsLocalSourceImpl()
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
