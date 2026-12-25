package com.autogenie.inhaleexhale.feature.exercise.di

import com.autogenie.inhaleexhale.feature.exercise.ExerciseViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val exerciseFeatureModule = module {

    viewModel { (exerciseId: String) -> ExerciseViewModel(exerciseId, get(), get(), get(), get(), get()) }
}
