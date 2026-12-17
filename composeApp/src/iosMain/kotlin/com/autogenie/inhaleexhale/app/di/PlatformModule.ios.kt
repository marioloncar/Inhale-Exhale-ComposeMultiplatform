package com.autogenie.inhaleexhale.app.di

import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.platform.IosSpeechPlayer
import com.autogenie.inhaleexhale.platform.SpeechPlayer
import com.autogenie.inhaleexhale.platform.createDataStore
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { createDataStore() }
    single<SpeechPlayer> { IosSpeechPlayer() }
    // Apple Foundation Models isn't wired up yet, so iOS uses the keyword fallback.
    single<List<ExerciseGenerator>>(named(ON_DEVICE_GENERATORS)) { emptyList() }
}
