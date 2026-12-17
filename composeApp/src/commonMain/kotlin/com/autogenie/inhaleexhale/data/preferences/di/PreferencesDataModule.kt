package com.autogenie.inhaleexhale.data.preferences.di

import com.autogenie.inhaleexhale.data.preferences.PreferencesRepositoryImpl
import com.autogenie.inhaleexhale.data.preferences.source.local.PreferencesLocalSource
import com.autogenie.inhaleexhale.data.preferences.source.local.PreferencesLocalSourceImpl
import com.autogenie.inhaleexhale.domain.preferences.PreferencesRepository
import org.koin.dsl.module

val preferencesDataModule = module {

    single<PreferencesLocalSource> { PreferencesLocalSourceImpl(get()) }
    single<PreferencesRepository> { PreferencesRepositoryImpl(get()) }
}
