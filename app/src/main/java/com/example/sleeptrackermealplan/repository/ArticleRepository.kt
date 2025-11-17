package com.example.sleeptrackermealplan.repository

import com.example.sleeptrackermealplan.data.Article
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ArticleRepository {

    private val firestore = FirebaseFirestore.getInstance()
    // This points to the "articles" collection you just showed me
    private val articlesCollection = firestore.collection("articles")

    suspend fun getAllArticles(): List<Article> {
        return try {
            // This gets all documents from the "articles" collection
            articlesCollection.get().await().toObjects(Article::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}