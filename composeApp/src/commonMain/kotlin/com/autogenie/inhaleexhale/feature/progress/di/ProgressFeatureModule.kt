package com.autogenie.inhaleexhale.feature.progress.di

import com.autogenie.inhaleexhale.feature.progress.ProgressViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val progressFeatureModule = module {

    viewModelOf(::ProgressViewModel)
}
