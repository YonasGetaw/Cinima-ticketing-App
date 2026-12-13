package com.example.cinetix.presentation.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cinetix.core.datastore.UserPreferences
import com.example.cinetix.core.network.SupabaseClientModule
import com.example.cinetix.data.repository.SupabaseUserRepositoryImpl
import com.example.cinetix.data.repository.UserBookingStats
import com.example.cinetix.data.repository.UserRepository
import com.example.cinetix.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userProfile = MutableStateFlow<User?>(null)
    val userProfile: StateFlow<User?> = _userProfile.asStateFlow()

    private val _bookingStats = MutableStateFlow(UserBookingStats(0, 0, 0))
    val bookingStats: StateFlow<UserBookingStats> = _bookingStats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadProfileAndStats(userId: String) {
        viewModelScope.launch {
            _isLoading.value = true

            // Fetch live profile from Supabase
            userRepository.fetchUserProfile(userId).onSuccess { user ->
                _userProfile.value = user
            }

            // Fetch live booking stats from Supabase
            userRepository.fetchUserBookingStats(userId).onSuccess { stats ->
                _bookingStats.value = stats
            }

            _isLoading.value = false
        }
    }

    fun saveProfileToSupabase(updatedUser: User, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = userRepository.updateUserProfile(updatedUser)
            result.fold(
                onSuccess = { user ->
                    _userProfile.value = user
                    _isLoading.value = false
                    onComplete(true)
                },
                onFailure = {
                    _isLoading.value = false
                    onComplete(false)
                }
            )
        }
    }

    class Factory(
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val userPrefs = UserPreferences(context.applicationContext)
            val repo = SupabaseUserRepositoryImpl(SupabaseClientModule.client, userPrefs)
            return ProfileViewModel(repo) as T
        }
    }
}
