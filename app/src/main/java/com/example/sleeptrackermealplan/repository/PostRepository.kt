package com.example.sleeptrackermealplan.repository

import android.util.Log
import com.example.sleeptrackermealplan.data.Post
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * A repository to handle all data operations related to Posts.
 * This is the single source of truth for post data in the app.
 */
class PostRepository {

    // Firestore reference
    private val db = FirebaseFirestore.getInstance()
    private val postCollection = db.collection("posts")

    /**
     * Fetches all posts from Firestore, ordered by the newest first.
     */
    suspend fun getAllPosts(): List<Post> {
        return try {
            val snapshot = postCollection
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            snapshot.toObjects(Post::class.java)
        } catch (e: Exception) {
            Log.e("PostRepository", "Error fetching posts", e)
            emptyList()
        }
    }

    /**
     * Adds a new post to both:
     *  1️⃣ The global "posts" collection
     *  2️⃣ The user's subcollection "users/{uid}/posts"
     */
    suspend fun addPost(post: Post) {
        try {
            val userId = post.userId
            if (userId.isEmpty()) {
                Log.e("PostRepository", "Cannot add post: userId is empty.")
                return
            }

            // References for both locations
            val postRef = db.collection("posts").document(post.id)
            val userPostRef = db.collection("users")
                .document(userId)
                .collection("posts")
                .document(post.id)

            // Use a WriteBatch to commit both writes atomically
            val batch = db.batch()
            val postData = hashMapOf(
                "id" to post.id,
                "userId" to post.userId,
                "userName" to post.userName,
                "userAvatarUrl" to post.userAvatarUrl,
                "timestamp" to FieldValue.serverTimestamp(),
                "postContent" to post.postContent,
                "imageUrl" to post.imageUrl,
                "isLiked" to post.isLiked
            )

            batch.set(postRef, postData)
            batch.set(userPostRef, postData)
            batch.commit().await()

            Log.d("PostRepository", "Post successfully saved to both collections.")
        } catch (e: Exception) {
            Log.e("PostRepository", "Error adding post", e)
        }
    }
}
