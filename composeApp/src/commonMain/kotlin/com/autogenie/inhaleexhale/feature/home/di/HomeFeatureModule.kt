package com.autogenie.inhaleexhale.feature.home.di

import com.autogenie.inhaleexhale.feature.home.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val homeFeatureModule = module {

    viewModelOf(::HomeViewModel)
}
