package com.example.sleeptrackermealplan.repository

import com.example.sleeptrackermealplan.data.Post
import com.example.sleeptrackermealplan.data.SleepSession
import com.example.sleeptrackermealplan.data.UserProfile
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date

class UserRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val currentUserId = Firebase.auth.currentUser?.uid

    // Helper to get the current user's document reference
    private fun getUserDocument() = firestore.collection("users").document(currentUserId!!)

    // --- YOUR ORIGINAL FUNCTIONS (RESTORED AND UPDATED) ---

    // This is kept as is, as it's useful during the signup process
    suspend fun createUserProfile(uid: String, data: Map<String, Any?>) {
        try {
            firestore.collection("users").document(uid).set(data).await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    // Updated to get the UID automatically
    suspend fun getUserProfile(): UserProfile? {
        if (currentUserId == null) return null
        return try {
            getUserDocument().get().await().toObject(UserProfile::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // Updated to get the UID automatically
    suspend fun updateUserProfile(data: Map<String, Any?>) {
        if (currentUserId == null) return
        try {
            getUserDocument().set(data, SetOptions.merge()).await()
        } catch (e: Exception) {
            // Handle error, e.g., log it or show a message
        }
    }

    // Updated to get the UID automatically
    suspend fun getUserPosts(): List<Post> {
        if (currentUserId == null) return emptyList()
        return try {
            getUserDocument().collection("posts")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get().await().toObjects(Post::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- NEW FUNCTIONS FOR SLEEP DATA ---

    suspend fun getSleepSessions(startDate: Date): List<SleepSession> {
        if (currentUserId == null) return emptyList()
        return try {
            getUserDocument().collection("sleepSessions")
                .whereGreaterThanOrEqualTo("startTime", startDate)
                .orderBy("startTime", Query.Direction.DESCENDING)
                .get().await().toObjects(SleepSession::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getSleepSessionForDay(date: Date): SleepSession? {
        if (currentUserId == null) return null
        val startOfDay = getStartOfDay(date)
        val endOfDay = getEndOfDay(date)
        return try {
            getUserDocument().collection("sleepSessions")
                .whereGreaterThanOrEqualTo("startTime", startOfDay)
                .whereLessThanOrEqualTo("startTime", endOfDay)
                .limit(1)
                .get().await().toObjects(SleepSession::class.java).firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    // --- HELPER FUNCTIONS FOR DATES ---

    private fun getStartOfDay(date: Date): Date {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.time
    }

    private fun getEndOfDay(date: Date): Date {
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.time
    }
}