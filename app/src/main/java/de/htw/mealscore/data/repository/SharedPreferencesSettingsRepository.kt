package de.htw.mealscore.data.repository

import android.content.Context
import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.domain.repository.SettingsRepository
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedPreferencesSettingsRepository(
    context: Context,
) : SettingsRepository {

    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    private val deviceIdState = MutableStateFlow(loadOrCreateDeviceId())
    private val currentGoalState = MutableStateFlow(
        UserGoal.valueOf(preferences.getString(KEY_CURRENT_GOAL, UserGoal.BALANCED.name) ?: UserGoal.BALANCED.name),
    )
    private val lastSyncAtState = MutableStateFlow(preferences.getLong(KEY_LAST_SYNC_AT, 0L))
    private val serverBaseUrlState = MutableStateFlow(
        preferences.getString(KEY_SERVER_BASE_URL, DEFAULT_SERVER_BASE_URL) ?: DEFAULT_SERVER_BASE_URL,
    )

    override val deviceId: Flow<String> = deviceIdState.asStateFlow()
    override val currentGoal: Flow<UserGoal> = currentGoalState.asStateFlow()
    override val lastSyncAt: Flow<Long> = lastSyncAtState.asStateFlow()
    override val serverBaseUrl: Flow<String> = serverBaseUrlState.asStateFlow()

    override suspend fun setCurrentGoal(goal: UserGoal) {
        preferences.edit().putString(KEY_CURRENT_GOAL, goal.name).apply()
        currentGoalState.value = goal
    }

    override suspend fun setLastSyncAt(timestamp: Long) {
        preferences.edit().putLong(KEY_LAST_SYNC_AT, timestamp).apply()
        lastSyncAtState.value = timestamp
    }

    override suspend fun setServerBaseUrl(baseUrl: String) {
        require(baseUrl.isNotBlank()) { "Server-Adresse darf nicht leer sein." }
        preferences.edit().putString(KEY_SERVER_BASE_URL, baseUrl).apply()
        serverBaseUrlState.value = baseUrl
    }

    private fun loadOrCreateDeviceId(): String {
        val existing = preferences.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing

        val created = UUID.randomUUID().toString()
        preferences.edit().putString(KEY_DEVICE_ID, created).apply()
        return created
    }

    private companion object {
        private const val PREFERENCES_NAME = "mealscore_settings"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_CURRENT_GOAL = "current_goal"
        private const val KEY_LAST_SYNC_AT = "last_sync_at"
        private const val KEY_SERVER_BASE_URL = "server_base_url"
        private const val DEFAULT_SERVER_BASE_URL = "http://10.0.2.2:8080"
    }
}
