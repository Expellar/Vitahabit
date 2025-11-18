package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.DailyMealPlan
import com.example.sleeptrackermealplan.data.FoodItem
import com.example.sleeptrackermealplan.repository.MealPlanRepository
import kotlinx.coroutines.launch

class MealPlanViewModel : ViewModel() {

    private val repository = MealPlanRepository()

    private val _breakfastOptions = MutableLiveData<List<FoodItem>>()
    val breakfastOptions: LiveData<List<FoodItem>> = _breakfastOptions

    private val _lunchOptions = MutableLiveData<List<FoodItem>>()
    val lunchOptions: LiveData<List<FoodItem>> = _lunchOptions

    private val _dinnerOptions = MutableLiveData<List<FoodItem>>()
    val dinnerOptions: LiveData<List<FoodItem>> = _dinnerOptions

    private val _selectedDailyPlan = MutableLiveData<DailyMealPlan?>()
    val selectedDailyPlan: LiveData<DailyMealPlan?> = _selectedDailyPlan

    // --- NEW: This will store the currently viewed date string ---
    var currentDateKey: String = ""
        private set // Only this ViewModel can change it

    init {
        loadAllMealOptions()
    }

    private fun loadAllMealOptions() {
        viewModelScope.launch {
            _breakfastOptions.value = repository.getFoodOptions("breakfast")
            _lunchOptions.value = repository.getFoodOptions("lunch")
            _dinnerOptions.value = repository.getFoodOptions("dinner")
        }
    }

    fun loadPlanForDate(date: String) {
        // --- NEW: Save the date key when we load ---
        currentDateKey = date
        viewModelScope.launch {
            _selectedDailyPlan.value = repository.getDailyMealPlan(date)
        }
    }

    fun savePlanForDate(date: String, plan: DailyMealPlan) {
        viewModelScope.launch {
            repository.saveDailyMealPlan(date, plan)
            _selectedDailyPlan.value = plan
        }
    }
}