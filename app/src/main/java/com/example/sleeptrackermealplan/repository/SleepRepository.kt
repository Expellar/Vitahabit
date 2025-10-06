package com.example.sleeptrackermealplan.repository

import com.example.sleeptrackermealplan.data.SleepSession
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class SleepRepository {

    private val firestore = FirebaseFirestore.getInstance()

    // This function now dynamically gets the collection for the logged-in user
    private fun getCollection() = Firebase.auth.currentUser?.uid?.let { uid ->
        firestore.collection("users").document(uid).collection("sleepSessions")
    }

    suspend fun addSleepSession(session: SleepSession) {
        try {
            getCollection()?.add(session)?.await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun getAllSleepSessions(): List<SleepSession> {
        return try {
            getCollection()?.orderBy("startTime", Query.Direction.DESCENDING)?.get()?.await()
                ?.toObjects(SleepSession::class.java) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}