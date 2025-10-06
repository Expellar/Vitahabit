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

class EditProfileViewModel(private val userRepository: UserRepository) : ViewModel() {
    private val auth = Firebase.auth

    private val _userProfile = MutableLiveData<UserProfile?>()
    val userProfile: LiveData<UserProfile?> = _userProfile

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _saveSuccess = MutableLiveData(false)
    val saveSuccess: LiveData<Boolean> = _saveSuccess

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    init {
        loadCurrentUser()
    }

    private fun loadCurrentUser() {
        auth.currentUser?.uid?.let { uid ->
            viewModelScope.launch {
                _isLoading.value = true
                _userProfile.value = userRepository.getUserProfile()
                _isLoading.value = false
            }
        }
    }

    // ✅ FIXED: This function is now much simpler.
    fun saveProfile(newName: String, newUsername: String, newAvatarUrl: String?) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Use the newly selected avatar URL, or keep the old one if none was selected.
                val finalAvatarUrl = newAvatarUrl ?: _userProfile.value?.avatarUrl ?: ""

                val updatedData = mapOf(
                    "name" to newName,
                    "username" to newUsername,
                    "avatarUrl" to finalAvatarUrl
                )

                userRepository.updateUserProfile(updatedData)
                _saveSuccess.value = true

            } catch (e: Exception) {
                _error.value = "Failed to update profile: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}

