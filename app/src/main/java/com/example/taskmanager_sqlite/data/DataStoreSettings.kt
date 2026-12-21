package com.example.taskmanager_sqlite.data

import android.content.Context
import androidx.compose.ui.input.key.Key
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStoreSettings by preferencesDataStore(name = "task_settings")
private object KeySettings {
    val USER_NAME = stringPreferencesKey("user_name")
    val ONLY_NOT_COMPLETED = booleanPreferencesKey("only_not_completed")
}

class DataStoreSettings(private val context: Context) {
    val userName: Flow<String> = context.dataStoreSettings.data.map { preferences ->
        preferences[KeySettings.USER_NAME] ?: ""
    }
    val onlyNotCompleted: Flow<Boolean> = context.dataStoreSettings.data.map { preferences ->
        preferences[KeySettings.ONLY_NOT_COMPLETED] ?: true
    }

    suspend fun saveUserName(name: String) {
        context.dataStoreSettings.edit { preferences ->
            preferences[KeySettings.USER_NAME] = name.trim()
        }
    }

    suspend fun saveOnlyNotCompleted(value: Boolean) {
        context.dataStoreSettings.edit { preferences ->
            preferences[KeySettings.ONLY_NOT_COMPLETED] = value
        }
    }
}