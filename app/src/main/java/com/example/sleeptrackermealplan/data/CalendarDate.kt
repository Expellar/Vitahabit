package com.example.sleeptrackermealplan.data

import java.util.Calendar

/**
 * A simple data class to hold a Calendar instance and its selection state.
 */
data class CalendarDate(
    val calendar: Calendar,
    var isSelected: Boolean = false
)
