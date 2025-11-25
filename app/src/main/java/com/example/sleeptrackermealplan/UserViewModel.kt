package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.UserProfile
import com.example.sleeptrackermealplan.repository.UserRepository
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

class UserViewModel : ViewModel() {
    private val userRepository = UserRepository()
    private val auth = Firebase.auth

    private val _userProfile = MutableLiveData<UserProfile?>()
    val userProfile: LiveData<UserProfile?> = _userProfile

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        fetchCurrentUserProfile()
    }

    fun fetchCurrentUserProfile() {
        auth.currentUser?.uid?.let { uid ->
            viewModelScope.launch {
                _isLoading.value = true
                try {
                    _userProfile.value = userRepository.getUserProfile()
                } catch (e: Exception) {
                    _userProfile.value = null
                } finally {
                    _isLoading.value = false
                }
            }
        }
    }

    // --- NEW FUNCTION TO UPDATE SINGLE FIELDS ---
    fun updateUserProfileField(field: String, value: Any) {
        auth.currentUser?.uid?.let {
            viewModelScope.launch {
                try {
                    // Update Firestore
                    userRepository.updateUserProfile(mapOf(field to value))
                    // Refresh data to update UI
                    fetchCurrentUserProfile()
                } catch (e: Exception) {
                    // Handle error (optional)
                }
            }
        }
    }
}