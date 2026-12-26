package com.autogenie.inhaleexhale.app.di

import org.koin.core.module.Module

/**
 * Platform-specific dependencies. Each platform provides:
 * - `DataStore<Preferences>`
 * - `AppDatabase` (Room)
 * - `SpeechPlayer`
 * - `NetworkMonitor`
 * - `List<ExerciseGenerator>` named [ON_DEVICE_GENERATORS][com.autogenie.inhaleexhale.data.trainings.di.ON_DEVICE_GENERATORS] (empty if none)
 */
expect val platformModule: Module
