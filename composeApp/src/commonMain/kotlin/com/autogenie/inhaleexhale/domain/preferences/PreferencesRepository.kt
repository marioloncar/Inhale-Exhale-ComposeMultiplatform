package com.autogenie.inhaleexhale.domain.preferences

import com.autogenie.inhaleexhale.domain.preferences.model.UserData
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {

    fun observeUserData(): Flow<UserData>

    fun observeAvailableThemes(): Flow<Map<String, List<String>>>

    suspend fun setTheme(id: String)

    suspend fun setInfiniteCycle(infinite: Boolean)
}
