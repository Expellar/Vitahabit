package com.example.sleeptrackermealplan.repository

import com.example.sleeptrackermealplan.data.DailyMealPlan
import com.example.sleeptrackermealplan.data.FoodItem
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MealPlanRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val foodItemsCollection = firestore.collection("fooditems")

    private fun getPlanCollection() = Firebase.auth.currentUser?.uid?.let { uid ->
        firestore.collection("users").document(uid).collection("mealPlans")
    }

    suspend fun getFoodOptions(mealType: String): List<FoodItem> {
        return try {
            foodItemsCollection.whereEqualTo("mealType", mealType.lowercase()).get().await()
                .toObjects(FoodItem::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getDailyMealPlan(date: String): DailyMealPlan? {
        return try {
            getPlanCollection()?.document(date)?.get()?.await()
                ?.toObject(DailyMealPlan::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveDailyMealPlan(date: String, plan: DailyMealPlan) {
        try {
            getPlanCollection()?.document(date)?.set(plan)?.await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun getRecentMealPlans(days: Int): List<DailyMealPlan?> {
        val plans = mutableListOf<DailyMealPlan?>()
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        for (i in 0 until days) {
            val dateString = dateFormat.format(calendar.time)
            val plan = getDailyMealPlan(dateString)
            plans.add(plan)
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        return plans
    }

    // --- THIS FUNCTION NEEDS TO BE INSIDE THE CLASS ---
    suspend fun getFoodItemsByIds(ids: List<String>): List<FoodItem> {
        if (ids.isEmpty()) return emptyList()
        return try {
            foodItemsCollection.whereIn("id", ids).get().await()
                .toObjects(FoodItem::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

} // <-- The function must be ABOVE this closing brace