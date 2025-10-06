package com.example.sleeptrackermealplan.repository

import com.example.sleeptrackermealplan.data.Article
import com.example.sleeptrackermealplan.data.UserProfile
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

class LibraryRepository {

    private val firestore = FirebaseFirestore.getInstance()

    suspend fun getUserProfile(): UserProfile? {
        val userId = Firebase.auth.currentUser?.uid ?: return null
        return try {
            firestore.collection("users").document(userId).get().await()
                .toObject(UserProfile::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getFeaturedArticles(): List<Article> {
        return try {
            firestore.collection("articles").limit(2).get().await()
                .toObjects(Article::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}