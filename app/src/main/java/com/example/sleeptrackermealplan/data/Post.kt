package com.example.sleeptrackermealplan.data

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Post(
    val id: String = "",
    val userId: String = "", // ADD THIS FIELD to link the post to a user
    val userName: String = "",
    val userAvatarUrl: String? = null,
    val postContent: String = "",
    val imageUrl: String? = null,
    @ServerTimestamp val timestamp: Date? = null,
    var isLiked: Boolean = false
)