package com.autogenie.inhaleexhale.data.trainings.di

import com.autogenie.inhaleexhale.data.trainings.TrainingsRepositoryImpl
import com.autogenie.inhaleexhale.data.trainings.mapper.toDomain
import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.generator.FallbackExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.generator.RuleBasedExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.local.CatalogCache
import com.autogenie.inhaleexhale.data.trainings.source.local.CatalogCacheImpl
import com.autogenie.inhaleexhale.data.trainings.source.local.CustomTrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.CustomTrainingsLocalSourceImpl
import com.autogenie.inhaleexhale.data.trainings.source.local.GeneratedTrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.GeneratedTrainingsLocalSourceImpl
import com.autogenie.inhaleexhale.data.trainings.source.local.TrainingsLocalSource
import com.autogenie.inhaleexhale.data.trainings.source.local.TrainingsLocalSourceImpl
import com.autogenie.inhaleexhale.data.trainings.source.remote.TrainingsRemoteSource
import com.autogenie.inhaleexhale.data.trainings.source.remote.TrainingsRemoteSourceImpl
import com.autogenie.inhaleexhale.domain.trainings.TrainingsRepository
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Qualifier for the platform's on-device AI generators (an empty list if the platform has none). */
const val ON_DEVICE_GENERATORS = "onDeviceGenerators"

val trainingsDataModule = module {

    single<TrainingsLocalSource> { TrainingsLocalSourceImpl() }
    single<GeneratedTrainingsLocalSource> { GeneratedTrainingsLocalSourceImpl(get()) }
    single<CustomTrainingsLocalSource> { CustomTrainingsLocalSourceImpl(get()) }
    single<CatalogCache> { CatalogCacheImpl(get()) }

    // The engine (OkHttp on Android, Darwin on iOS) is picked from the platform's dependencies.
    single {
        HttpClient {
            install(HttpTimeout) {
                connectTimeoutMillis = 10_000
                requestTimeoutMillis = 15_000
            }
        }
    }
    single<TrainingsRemoteSource> { TrainingsRemoteSourceImpl(get()) }

    // On-device AI first (if the platform has one), then keyword matching, which always works.
    single<ExerciseGenerator> {
        val localSource = get<TrainingsLocalSource>()
        val onDevice = get<List<ExerciseGenerator>>(named(ON_DEVICE_GENERATORS))
        FallbackExerciseGenerator(
            onDevice + RuleBasedExerciseGenerator { localSource.fetchTrainings().map { it.toDomain() } }
        )
    }

    single<TrainingsRepository> { TrainingsRepositoryImpl(get(), get(), get(), get(), get(), get()) }
}
