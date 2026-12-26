package com.autogenie.inhaleexhale.app.di

import com.autogenie.inhaleexhale.core.network.ConnectivityNetworkMonitor
import com.autogenie.inhaleexhale.core.network.NetworkMonitor
import com.autogenie.inhaleexhale.core.platform.AndroidSpeechPlayer
import com.autogenie.inhaleexhale.core.platform.SpeechPlayer
import com.autogenie.inhaleexhale.core.platform.createDataStore
import com.autogenie.inhaleexhale.data.database.buildDatabase
import com.autogenie.inhaleexhale.data.database.createDatabaseBuilder
import com.autogenie.inhaleexhale.data.trainings.di.ON_DEVICE_GENERATORS
import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.generator.GeminiNanoExerciseGenerator
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { createDataStore(androidContext()) }
    single { buildDatabase(createDatabaseBuilder(androidContext())) }
    single<SpeechPlayer> { AndroidSpeechPlayer(androidContext()) }
    single<NetworkMonitor> { ConnectivityNetworkMonitor(androidContext()) }
    single<List<ExerciseGenerator>>(named(ON_DEVICE_GENERATORS)) { listOf(GeminiNanoExerciseGenerator()) }
}
