package com.example.sleeptrackermealplan.data

data class DailyMealPlan(
    val breakfastId: String? = null,
    val lunchId: String? = null,
    val dinnerId: String? = null
) {
    // An empty constructor is required by Firestore
    constructor() : this(null, null, null)

    fun isNotEmpty(): Boolean {
        return breakfastId != null || lunchId != null || dinnerId != null
    }

    fun getFoodIds(): List<String> {
        return listOfNotNull(breakfastId, lunchId, dinnerId)
    }
}