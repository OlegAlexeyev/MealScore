package de.htw.mealscore.domain.repository

import de.htw.mealscore.domain.model.UserGoal
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val deviceId: Flow<String>
    val currentGoal: Flow<UserGoal>
    val lastSyncAt: Flow<Long>
    val serverBaseUrl: Flow<String>

    suspend fun setCurrentGoal(goal: UserGoal)
    suspend fun setLastSyncAt(timestamp: Long)
    suspend fun setServerBaseUrl(baseUrl: String)
}
