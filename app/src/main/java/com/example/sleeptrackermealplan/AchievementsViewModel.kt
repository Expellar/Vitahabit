package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.AchievementDetail
import com.example.sleeptrackermealplan.repository.UserRepository
import kotlinx.coroutines.launch

class AchievementsViewModel : ViewModel() {

    private val userRepository = UserRepository()
    private val _achievements = MutableLiveData<List<AchievementDetail>>()
    val achievements: LiveData<List<AchievementDetail>> = _achievements

    init {
        loadAchievements()
    }

    private fun loadAchievements() {
        viewModelScope.launch {
            // 1. Get the user's profile
            val user = userRepository.getUserProfile()

            // 2. Get the map of unlocked achievements from the profile
            // Since it doesn't exist yet, this will be an empty map
            val unlockedMap = user?.unlockedAchievements ?: emptyMap()

            // 3. This is your "master list" of all possible achievements
            val masterList = listOf(
                AchievementDetail("early_bird", "Early Bird", "Woke up before 7 AM for 3 days", R.drawable.ic_achievement_moon, false),
                AchievementDetail("night_owl", "Night Owl", "Got 8+ hours of sleep", R.drawable.ic_achievement_moon, false),
                AchievementDetail("sleep_master", "Sleep Master", "7 consecutive days of 8+ hours sleep", R.drawable.ic_achievement_moon, false),
                AchievementDetail("healthy_start", "Healthy Start", "Logged a healthy breakfast", R.drawable.ic_achievement_fork_knife, false),
                AchievementDetail("meal_planner", "Meal Plan Streak", "Planned meals for 7 consecutive days", R.drawable.ic_achievement_fork_knife, false),
                AchievementDetail("nutrition_pro", "Nutrition Pro", "Logged 50 healthy meals", R.drawable.ic_achievement_fork_knife, false),
                AchievementDetail("one_week_streak", "One Week Streak", "Logged in for 7 days in a row", R.drawable.ic_achievement_calendar_tick, false),
                AchievementDetail("perfect_month", "Perfect Month", "Logged in every day for a month", R.drawable.ic_achievement_calendar_tick, false),
                AchievementDetail("year_of_health", "Year of Health", "Logged in for 365 days", R.drawable.ic_achievement_calendar_tick, false)
            )

            // 4. Create the final list
            // It will check the unlockedMap, find nothing, and show all as 'false' (locked)
            val finalList = masterList.map { achievement ->
                achievement.copy(isUnlocked = unlockedMap.getOrDefault(achievement.id, false))
            }

            _achievements.value = finalList
        }
    }
}