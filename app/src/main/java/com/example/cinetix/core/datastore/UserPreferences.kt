package com.example.cinetix.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.cinetix.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userSessionDataStore by preferencesDataStore(name = "cinetix_user_session")

class UserPreferences(private val context: Context) {

    private val IS_LOGGED_IN_KEY = booleanPreferencesKey("is_logged_in")
    private val USER_ID_KEY = stringPreferencesKey("user_id")
    private val FULL_NAME_KEY = stringPreferencesKey("full_name")
    private val PHONE_OR_EMAIL_KEY = stringPreferencesKey("phone_or_email")
    private val ROLE_KEY = stringPreferencesKey("user_role")
    private val REWARD_POINTS_KEY = intPreferencesKey("reward_points")

    val userSession: Flow<User?> = context.userSessionDataStore.data.map { preferences ->
        val isLoggedIn = preferences[IS_LOGGED_IN_KEY] ?: false
        if (isLoggedIn) {
            User(
                id = preferences[USER_ID_KEY] ?: "usr_001",
                fullName = preferences[FULL_NAME_KEY] ?: "User",
                phoneOrEmail = preferences[PHONE_OR_EMAIL_KEY] ?: "",
                role = preferences[ROLE_KEY] ?: "CUSTOMER",
                rewardPoints = preferences[REWARD_POINTS_KEY] ?: 120
            )
        } else {
            null
        }
    }

    val isLoggedIn: Flow<Boolean> = context.userSessionDataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN_KEY] ?: false
    }

    suspend fun saveUserSession(user: User) {
        context.userSessionDataStore.edit { preferences ->
            preferences[IS_LOGGED_IN_KEY] = true
            preferences[USER_ID_KEY] = user.id
            preferences[FULL_NAME_KEY] = user.fullName
            preferences[PHONE_OR_EMAIL_KEY] = user.phoneOrEmail
            preferences[ROLE_KEY] = user.role
            preferences[REWARD_POINTS_KEY] = user.rewardPoints
        }
    }

    suspend fun clearUserSession() {
        context.userSessionDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
