package com.autogenie.inhaleexhale.app.di

import com.autogenie.inhaleexhale.data.preferences.PreferencesRepositoryImpl
import com.autogenie.inhaleexhale.data.preferences.source.PreferencesLocalSource
import com.autogenie.inhaleexhale.data.preferences.source.PreferencesLocalSourceImpl
import com.autogenie.inhaleexhale.data.trainings.TrainingsRepositoryImpl
import com.autogenie.inhaleexhale.data.trainings.source.GeneratedTrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.GeneratedTrainingsLocalSourceImpl
import com.autogenie.inhaleexhale.data.trainings.source.TrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.TrainingsLocalSourceImpl
import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.generator.FallbackExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.generator.RuleBasedExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.toDomain
import com.autogenie.inhaleexhale.domain.repository.PreferencesRepository
import com.autogenie.inhaleexhale.domain.repository.TrainingsRepository
import com.autogenie.inhaleexhale.feature.exercise.ExerciseViewModel
import com.autogenie.inhaleexhale.feature.home.HomeViewModel
import com.autogenie.inhaleexhale.feature.settings.SettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Platform-specific dependencies. Each platform provides:
 * - `DataStore<Preferences>`
 * - `SpeechPlayer`
 * - `List<ExerciseGenerator>` named [ON_DEVICE_GENERATORS] (empty if none)
 */
expect val platformModule: Module

const val ON_DEVICE_GENERATORS = "onDeviceGenerators"

val dataModule = module {
    single<TrainingsLocalSource> { TrainingsLocalSourceImpl() }
    single<GeneratedTrainingsLocalSource> { GeneratedTrainingsLocalSourceImpl(get()) }
    single<PreferencesLocalSource> { PreferencesLocalSourceImpl(get()) }

    // On-device AI first (if the platform has one), then keyword matching, which always works.
    single<ExerciseGenerator> {
        val localSource = get<TrainingsLocalSource>()
        val onDevice = get<List<ExerciseGenerator>>(named(ON_DEVICE_GENERATORS))
        FallbackExerciseGenerator(
            onDevice + RuleBasedExerciseGenerator { localSource.fetchTrainings().map { it.toDomain() } }
        )
    }

    single<TrainingsRepository> { TrainingsRepositoryImpl(get(), get(), get()) }
    single<PreferencesRepository> { PreferencesRepositoryImpl(get()) }
}

val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::SettingsViewModel)
    viewModel { (exerciseId: String) -> ExerciseViewModel(exerciseId, get(), get(), get()) }
}
