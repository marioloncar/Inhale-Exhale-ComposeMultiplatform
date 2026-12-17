package com.autogenie.inhaleexhale.app.di

import com.autogenie.inhaleexhale.data.trainings.source.generator.ExerciseGenerator
import com.autogenie.inhaleexhale.data.trainings.source.generator.GeminiNanoExerciseGenerator
import com.autogenie.inhaleexhale.platform.AndroidSpeechPlayer
import com.autogenie.inhaleexhale.platform.SpeechPlayer
import com.autogenie.inhaleexhale.platform.createDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { createDataStore(androidContext()) }
    single<SpeechPlayer> { AndroidSpeechPlayer(androidContext()) }
    single<List<ExerciseGenerator>>(named(ON_DEVICE_GENERATORS)) { listOf(GeminiNanoExerciseGenerator()) }
}
