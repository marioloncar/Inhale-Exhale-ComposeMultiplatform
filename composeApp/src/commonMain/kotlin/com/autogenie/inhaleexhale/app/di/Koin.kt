package com.autogenie.inhaleexhale.app.di

import com.autogenie.inhaleexhale.data.preferences.di.preferencesDataModule
import com.autogenie.inhaleexhale.data.trainings.di.trainingsDataModule
import com.autogenie.inhaleexhale.feature.exercise.di.exerciseFeatureModule
import com.autogenie.inhaleexhale.feature.home.di.homeFeatureModule
import com.autogenie.inhaleexhale.feature.settings.di.settingsFeatureModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

private var isStarted = false

/** Starts Koin once. Called from the Android Application and the iOS view controller. */
fun initKoin(config: KoinAppDeclaration = {}) {
    if (isStarted) return
    isStarted = true
    startKoin {
        config()
        modules(
            platformModule,
            trainingsDataModule,
            preferencesDataModule,
            homeFeatureModule,
            exerciseFeatureModule,
            settingsFeatureModule,
        )
    }
}
