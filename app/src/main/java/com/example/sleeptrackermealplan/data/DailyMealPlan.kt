// In file: data/DailyMealPlan.kt
package com.example.sleeptrackermealplan.data

data class DailyMealPlan(
    val breakfastId: String? = null,
    val lunchId: String? = null,
    val dinnerId: String? = null
) {
    // An empty constructor is required by Firestore
    constructor() : this(null, null, null)

    // Helper to check if any meal has been selected
    fun isNotEmpty(): Boolean {
        return breakfastId != null || lunchId != null || dinnerId != null
    }

    // Helper to get a list of all non-null IDs for the day
    fun getFoodIds(): List<String> {
        return listOfNotNull(breakfastId, lunchId, dinnerId)
    }
}