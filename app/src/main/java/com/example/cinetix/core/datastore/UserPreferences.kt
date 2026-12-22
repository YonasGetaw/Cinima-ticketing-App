package com.example.cinetix.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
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
    private val AVATAR_URL_KEY = stringPreferencesKey("avatar_url")
    private val FAVORITE_MOVIES_KEY = stringSetPreferencesKey("favorite_movie_ids")
    private val READ_NOTIFICATIONS_KEY = stringSetPreferencesKey("read_notification_ids")
    private val NOTIFICATIONS_ENABLED_KEY = booleanPreferencesKey("notifications_enabled")

    val userSession: Flow<User?> = context.userSessionDataStore.data.map { preferences ->
        val isLoggedIn = preferences[IS_LOGGED_IN_KEY] ?: false
        if (isLoggedIn) {
            User(
                id = preferences[USER_ID_KEY] ?: "",
                fullName = preferences[FULL_NAME_KEY] ?: "User",
                phoneOrEmail = preferences[PHONE_OR_EMAIL_KEY] ?: "",
                role = preferences[ROLE_KEY] ?: "CUSTOMER",
                avatarUrl = preferences[AVATAR_URL_KEY]?.takeIf { it.isNotBlank() },
                rewardPoints = preferences[REWARD_POINTS_KEY] ?: 100
            )
        } else {
            null
        }
    }

    val isLoggedIn: Flow<Boolean> = context.userSessionDataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN_KEY] ?: false
    }

    val favoriteMovieIds: Flow<Set<String>> = context.userSessionDataStore.data.map { preferences ->
        preferences[FAVORITE_MOVIES_KEY] ?: emptySet()
    }

    val readNotificationIds: Flow<Set<String>> = context.userSessionDataStore.data.map { preferences ->
        preferences[READ_NOTIFICATIONS_KEY] ?: emptySet()
    }

    val notificationsEnabled: Flow<Boolean> = context.userSessionDataStore.data.map { preferences ->
        preferences[NOTIFICATIONS_ENABLED_KEY] ?: true
    }

    suspend fun saveUserSession(user: User) {
        context.userSessionDataStore.edit { preferences ->
            preferences[IS_LOGGED_IN_KEY] = true
            preferences[USER_ID_KEY] = user.id
            preferences[FULL_NAME_KEY] = user.fullName
            preferences[PHONE_OR_EMAIL_KEY] = user.phoneOrEmail
            preferences[ROLE_KEY] = user.role
            preferences[REWARD_POINTS_KEY] = user.rewardPoints
            preferences[AVATAR_URL_KEY] = user.avatarUrl.orEmpty()
        }
    }

    suspend fun toggleFavoriteMovie(movieId: String) {
        context.userSessionDataStore.edit { preferences ->
            val current = preferences[FAVORITE_MOVIES_KEY] ?: emptySet()
            preferences[FAVORITE_MOVIES_KEY] = if (movieId in current) current - movieId else current + movieId
        }
    }

    suspend fun setFavoriteMovies(ids: Set<String>) {
        context.userSessionDataStore.edit { preferences ->
            preferences[FAVORITE_MOVIES_KEY] = ids
        }
    }

    suspend fun markNotificationsRead(ids: Set<String>) {
        if (ids.isEmpty()) return
        context.userSessionDataStore.edit { preferences ->
            val current = preferences[READ_NOTIFICATIONS_KEY] ?: emptySet()
            preferences[READ_NOTIFICATIONS_KEY] = current + ids
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.userSessionDataStore.edit { preferences ->
            preferences[NOTIFICATIONS_ENABLED_KEY] = enabled
        }
    }

    suspend fun clearUserSession() {
        context.userSessionDataStore.edit { preferences ->
            preferences.remove(IS_LOGGED_IN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(FULL_NAME_KEY)
            preferences.remove(PHONE_OR_EMAIL_KEY)
            preferences.remove(ROLE_KEY)
            preferences.remove(REWARD_POINTS_KEY)
            preferences.remove(AVATAR_URL_KEY)
        }
    }
}
