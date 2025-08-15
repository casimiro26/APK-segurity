package com.example.seguridadsrrobot.prefs

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class UserPrefs private constructor(private val context: Context) {
    private val KEY_CURRENT_USER_ID = longPreferencesKey("current_user_id")

    val currentUserId: Flow<Long?> = context.dataStore.data.map { prefs: Preferences ->
        prefs[KEY_CURRENT_USER_ID]
    }

    suspend fun setCurrentUserId(userId: Long) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CURRENT_USER_ID] = userId
        }
    }

    suspend fun clearCurrentUserId() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_CURRENT_USER_ID)
        }
    }

    companion object {
        fun get(context: Context): UserPrefs = UserPrefs(context.applicationContext)
    }
}


