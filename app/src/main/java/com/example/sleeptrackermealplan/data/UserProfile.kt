package com.example.sleeptrackermealplan.data

import com.google.firebase.firestore.IgnoreExtraProperties

// This annotation helps Firestore ignore fields that aren't in your database yet
@IgnoreExtraProperties
data class UserProfile(
    val name: String = "User",
    val username: String = "",
    val status: String = "Community Member",
    val avatarUrl: String = "",
    val postsCount: Int = 0,
    val likesCount: Int = 0,
    val sleepGoalHours: Double = 8.0
)
