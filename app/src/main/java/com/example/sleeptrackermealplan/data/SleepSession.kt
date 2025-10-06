package com.example.sleeptrackermealplan.data

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

/**
 * Represents a single night of sleep recorded by the user.
 */
data class SleepSession(
    val id: String = "",
    @ServerTimestamp val startTime: Date? = null,
    @ServerTimestamp val endTime: Date? = null,
    val durationHours: Double = 0.0,
    val sleepScore: Int = 0 // A calculated score out of 100
)
