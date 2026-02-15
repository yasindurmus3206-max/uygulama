package com.ezberkolay.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ezber_progress")

data class ProgressState(
    val dailyGoal: Int = 10,
    val completedToday: Int = 0,
    val lastUpdatedDay: Long = 0L
)

class ProgressStore(private val context: Context) {
    private val dailyGoalKey = intPreferencesKey("daily_goal")
    private val completedTodayKey = intPreferencesKey("completed_today")
    private val lastUpdatedDayKey = longPreferencesKey("last_updated_day")

    val progress: Flow<ProgressState> = context.dataStore.data.map { pref ->
        ProgressState(
            dailyGoal = pref[dailyGoalKey] ?: 10,
            completedToday = pref[completedTodayKey] ?: 0,
            lastUpdatedDay = pref[lastUpdatedDayKey] ?: 0L
        )
    }

    suspend fun markCompleted(today: Long) {
        context.dataStore.edit { pref ->
            val savedDay = pref[lastUpdatedDayKey] ?: 0L
            if (savedDay != today) {
                pref[completedTodayKey] = 1
                pref[lastUpdatedDayKey] = today
            } else {
                val current = pref[completedTodayKey] ?: 0
                pref[completedTodayKey] = current + 1
            }
        }
    }

    suspend fun updateGoal(newGoal: Int) {
        context.dataStore.edit { pref -> pref[dailyGoalKey] = newGoal.coerceIn(1, 200) }
    }
}
