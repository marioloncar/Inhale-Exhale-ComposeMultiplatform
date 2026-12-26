package com.autogenie.inhaleexhale.feature.builder.di

import com.autogenie.inhaleexhale.feature.builder.BuilderViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val builderFeatureModule = module {

    viewModel { (exerciseId: String) -> BuilderViewModel(exerciseId, get(), get()) }
}
