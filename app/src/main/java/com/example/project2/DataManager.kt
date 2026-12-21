package com.example.project2
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.log

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "loggedIn")
class DataManager(private val context: Context) {
    val loggedIn = booleanPreferencesKey("loggedIn")
    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[loggedIn] ?: false
        }

    suspend fun setLoggedIn(isLoggedIn: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[loggedIn] = isLoggedIn
        }
    }
}