package com.example.sleeptrackermealplan

import androidx.lifecycle.ViewModel

class SignUpViewModel : ViewModel() {
    // Credentials
    var email: String? = null
    var password: String? = null

    // User Profile Data
    var gender: String? = null
    var birthDate: String? = null // Changed from 'age'
    var goal: String? = null
    var sleepChallenge: String? = null
    var mealChallenge: String? = null
    var sleepGoalHours: Int = 8
    var dailyCalories: Int? = null
    var dailyProtein: Int? = null
}