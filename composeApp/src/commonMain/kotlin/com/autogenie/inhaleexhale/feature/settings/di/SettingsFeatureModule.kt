package com.autogenie.inhaleexhale.feature.settings.di

import com.autogenie.inhaleexhale.feature.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsFeatureModule = module {

    viewModelOf(::SettingsViewModel)
}
