package com.autogenie.inhaleexhale.app.di

import com.autogenie.inhaleexhale.core.coroutines.ApplicationScope
import com.autogenie.inhaleexhale.data.history.di.historyDataModule
import com.autogenie.inhaleexhale.data.preferences.di.preferencesDataModule
import com.autogenie.inhaleexhale.data.trainings.di.trainingsDataModule
import com.autogenie.inhaleexhale.feature.builder.di.builderFeatureModule
import com.autogenie.inhaleexhale.feature.exercise.di.exerciseFeatureModule
import com.autogenie.inhaleexhale.feature.home.di.homeFeatureModule
import com.autogenie.inhaleexhale.feature.progress.di.progressFeatureModule
import com.autogenie.inhaleexhale.feature.settings.di.settingsFeatureModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

private var isStarted = false

/** Starts Koin once. Called from the Android Application and the iOS view controller. */
fun initKoin(config: KoinAppDeclaration = {}) {
    if (isStarted) return
    isStarted = true
    startKoin {
        config()
        modules(
            module { single { ApplicationScope() } },
            platformModule,
            trainingsDataModule,
            preferencesDataModule,
            historyDataModule,
            homeFeatureModule,
            exerciseFeatureModule,
            progressFeatureModule,
            settingsFeatureModule,
            builderFeatureModule,
        )
    }
}
