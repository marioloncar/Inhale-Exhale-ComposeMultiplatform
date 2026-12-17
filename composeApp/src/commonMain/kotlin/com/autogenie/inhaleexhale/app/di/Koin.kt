package com.autogenie.inhaleexhale.app.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

private var isStarted = false

/** Starts Koin once. Called from the Android Application and the iOS view controller. */
fun initKoin(config: KoinAppDeclaration = {}) {
    if (isStarted) return
    isStarted = true
    startKoin {
        config()
        modules(platformModule, dataModule, viewModelModule)
    }
}
