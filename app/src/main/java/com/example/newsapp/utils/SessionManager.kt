package com.example.newsapp.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.newsapp.domain.model.User
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val USER_KEY = stringPreferencesKey("user_data")

    init {
        // Load user from DataStore on initialization
        CoroutineScope(Dispatchers.IO).launch {
            val userData = context.dataStore.data.map { preferences ->
                preferences[USER_KEY]
            }.first()

            userData?.let {
                try {
                    val user = gson.fromJson(it, User::class.java)
                    _currentUser.value = user
                } catch (e: Exception) {
                    // Handle parsing error
                }
            }
        }
    }

    suspend fun login(user: User) {
        _currentUser.value = user
        context.dataStore.edit { preferences ->
            preferences[USER_KEY] = gson.toJson(user)
        }
    }

    suspend fun logout() {
        _currentUser.value = null
        context.dataStore.edit { preferences ->
            preferences.remove(USER_KEY)
        }
    }

    fun isAdmin(): Boolean {
        return _currentUser.value?.role == com.example.newsapp.domain.model.UserRole.ADMIN
    }

    fun isLoggedIn(): Boolean {
        return _currentUser.value != null
    }
}
