package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider // <-- NEW IMPORT
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth
    private val userRepository = UserRepository()

    private val _authResult = MutableLiveData<AuthResult>()
    val authResult: LiveData<AuthResult> = _authResult

    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password).await()
                _authResult.value = AuthResult(success = true)
            } catch (e: Exception) {
                _authResult.value = AuthResult(success = false, error = e.message)
            }
        }
    }

    // --- NEW FUNCTION FOR GOOGLE SIGN-IN ---
    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential).await()
                _authResult.value = AuthResult(success = true)
            } catch (e: Exception) {
                _authResult.value = AuthResult(success = false, error = e.message)
            }
        }
    }
    // --- END OF NEW FUNCTION ---

    fun signUpAndCreateProfile(email: String, password: String, signUpData: SignUpViewModel) {
        viewModelScope.launch {
            try {
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val firebaseUser = authResult.user

                if (firebaseUser != null) {
                    // Create a profile map with all the new data
                    val userProfileData = mapOf(
                        "email" to email,
                        "gender" to signUpData.gender,
                        "birthdate" to signUpData.birthDate,
                        "goal" to signUpData.goal,
                        "sleepChallenge" to signUpData.sleepChallenge,
                        "mealChallenge" to signUpData.mealChallenge,
                        "sleepGoalHours" to signUpData.sleepGoalHours,
                        "dailyCalories" to signUpData.dailyCalories,
                        "dailyProtein" to signUpData.dailyProtein
                    )
                    userRepository.createUserProfile(firebaseUser.uid, userProfileData)
                    _authResult.value = AuthResult(success = true)
                } else {
                    _authResult.value = AuthResult(success = false, error = "User creation failed.")
                }
            } catch (e: Exception) {
                _authResult.value = AuthResult(success = false, error = e.message)
            }
        }
    }
}

data class AuthResult(val success: Boolean, val error: String? = null)