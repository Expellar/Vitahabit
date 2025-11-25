package com.example.sleeptrackermealplan.data

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserProfile(
    val name: String = "User",
    val username: String = "",
    val status: String = "Community Member",
    val avatarUrl: String = "",
    val postsCount: Int = 0,
    val likesCount: Int = 0,

    // --- NEW FIELDS ---
    val gender: String = "Not Specified",
    val birthdate: String = "--/--/--",
    val dailyCalories: Int = 2000,
    val sleepGoalHours: Double = 8.0,

    val unlockedAchievements: Map<String, Boolean> = emptyMap()
)