package com.autogenie.inhaleexhale.app.di

import com.autogenie.inhaleexhale.core.network.NetworkMonitor
import com.autogenie.inhaleexhale.core.network.PathNetworkMonitor
import com.autogenie.inhaleexhale.core.platform.IosSpeechPlayer
import com.autogenie.inhaleexhale.core.platform.SpeechPlayer
import com.autogenie.inhaleexhale.core.platform.createDataStore
import com.autogenie.inhaleexhale.data.database.buildDatabase
import com.autogenie.inhaleexhale.data.database.createDatabaseBuilder
import com.autogenie.inhaleexhale.data.trainings.di.ON_DEVICE_GENERATORS
import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { createDataStore() }
    single { buildDatabase(createDatabaseBuilder()) }
    single<SpeechPlayer> { IosSpeechPlayer() }
    single<NetworkMonitor> { PathNetworkMonitor() }
    // Apple Foundation Models isn't wired up yet, so iOS uses the keyword fallback.
    single<List<ExerciseGenerator>>(named(ON_DEVICE_GENERATORS)) { emptyList() }
}
