package com.example.sleeptrackermealplan.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FoodItem(
    val id: String = "",
    val name: String = "",
    val calories: Int = 0,
    val imageUrl: String = "",
    val mealType: String = "",
    val recipeText: String = "",
    val videoUrl: String = ""
) : Parcelable
