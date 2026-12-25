package com.autogenie.inhaleexhale.data.history.di

import com.autogenie.inhaleexhale.data.database.AppDatabase
import com.autogenie.inhaleexhale.data.history.SessionHistoryRepositoryImpl
import com.autogenie.inhaleexhale.domain.history.SessionHistoryRepository
import org.koin.dsl.module

/** Needs an `AppDatabase` from the platform module. */
val historyDataModule = module {

    single { get<AppDatabase>().sessionDao() }
    single<SessionHistoryRepository> { SessionHistoryRepositoryImpl(get()) }
}
