// In file: DailyReviewViewModel.kt
package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.DailySummary
import com.example.sleeptrackermealplan.repository.MealPlanRepository
import com.example.sleeptrackermealplan.repository.UserRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DailyReviewViewModel : ViewModel() {

    private val userRepo = UserRepository()
    private val mealRepo = MealPlanRepository()

    private val _dailySummary = MutableLiveData<DailySummary>()
    val dailySummary: LiveData<DailySummary> = _dailySummary

    fun loadDataForDate(date: Date) {
        viewModelScope.launch {
            // Also fetch the sleep session for the day
            val sleepSession = userRepo.getSleepSessionForDay(date)

            // Format the date into the string ID used by your repository
            val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date)

            // Step 1: Get the meal plan with the IDs
            val dailyPlan = mealRepo.getDailyMealPlan(dateString)
            val foodIds = dailyPlan?.getFoodIds() ?: emptyList()

            // Step 2: Get the full FoodItem objects using the IDs
            val foodItems = mealRepo.getFoodItemsByIds(foodIds)

            // Step 3: Calculate the summary
            val summary = DailySummary(
                sleepScore = sleepSession?.sleepScore ?: 0,
                calorieIntake = foodItems.sumOf { it.calories },
                breakfastCount = if (dailyPlan?.breakfastId != null) 1 else 0,
                lunchCount = if (dailyPlan?.lunchId != null) 1 else 0,
                dinnerCount = if (dailyPlan?.dinnerId != null) 1 else 0
            )
            _dailySummary.postValue(summary)
        }
    }
}