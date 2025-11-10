package com.example.sleeptrackermealplan

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.lifecycle.ViewModel
import com.example.sleeptrackermealplan.repository.AchievementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthViewModel(application: Application) : AndroidViewModel(application) {
// --- AKHIR PERUBAHAN ---

    private val auth: FirebaseAuth = Firebase.auth
    private val userRepository = UserRepository()
    private val achievementRepository: AchievementRepository // 1. Inject AchievementRepository
    private val _authResult = MutableLiveData<AuthResult>()
    val authResult: LiveData<AuthResult> = _authResult

    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email, password).await()

                // --- BARU ---
                // Panggil pemicu achievement SEBELUM memberi tahu UI
                checkAndTriggerLoginAchievement("first_login", "Achievement Terbuka!", "Selamat datang! Anda berhasil login.")
                // --- AKHIR BARU ---

                _authResult.value = AuthResult(success = true)
            } catch (e: Exception) {
                _authResult.value = AuthResult(success = false, error = e.message)
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential).await()

                // --- BARU ---
                // Panggil pemicu achievement SEBELUM memberi tahu UI
                checkAndTriggerLoginAchievement("first_login", "Achievement Terbuka!", "Selamat datang! Anda berhasil login.")
                // --- AKHIR BARU ---

                _authResult.value = AuthResult(success = true)
            } catch (e: Exception) {
                _authResult.value = AuthResult(success = false, error = e.message)
            }
        }
    }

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

                    // --- BARU ---
                    // Panggil pemicu achievement SEBELUM memberi tahu UI
                    // Kita gunakan ID dan pesan yang berbeda untuk pendaftaran
                    checkAndTriggerLoginAchievement("new_user", "Selamat Bergabung!", "Anda berhasil mendaftar dan membuat profil.")
                    // --- AKHIR BARU ---

                    _authResult.value = AuthResult(success = true)
                } else {
                    _authResult.value = AuthResult(success = false, error = "User creation failed.")
                }
            } catch (e: Exception) {
                _authResult.value = AuthResult(success = false, error = e.message)
            }
        }
    }

    // --- FUNGSI HELPER BARU ---
    fun onNewUserRegistered() {
        // 2. Use the repository to unlock the achievement
        achievementRepository.unlockAchievement("new_user")
    }

    fun onUserLoggedIn() {
        // 3. Use the repository to unlock another achievement
        achievementRepository.unlockAchievement("first_login")
    }
    private fun checkAndTriggerLoginAchievement(
        achievementId: String,
        title: String,
        description: String
    ) {
        // Dapatkan context dengan aman dari AndroidViewModel
        val context = getApplication<Application>().applicationContext

        // Kita gunakan SharedPreferences untuk menyimpan status achievement
        // Ganti ini dengan Firestore/UserRepository Anda jika sudah siap
        val prefsName = "achievement_prefs"
        val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

        val isAlreadyUnlocked = prefs.getBoolean(achievementId, false)

        if (!isAlreadyUnlocked) {
            // 1. Kirim Notifikasi
            // Pastikan Anda sudah membuat file NotificationHelper.kt dari jawaban saya sebelumnya
            NotificationHelper.createNotificationChannel(context)
            NotificationHelper.sendAchievementNotification(
                context,
                title,
                description
            )

            // 2. Simpan status agar tidak mengirim notifikasi lagi
            with(prefs.edit()) {
                putBoolean(achievementId, true)
                apply()
            }
        }
    }
    // --- AKHIR FUNGSI HELPER BARU ---
}

data class AuthResult(val success: Boolean, val error: String? = null)