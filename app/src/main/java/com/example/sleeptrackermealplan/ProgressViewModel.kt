package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.*
import com.example.sleeptrackermealplan.repository.MealPlanRepository
import com.example.sleeptrackermealplan.repository.UserRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ProgressViewModel : ViewModel() {

    private val userRepository = UserRepository()
    private val mealPlanRepository = MealPlanRepository()

    private val _progressStats = MutableLiveData<ProgressStats>()
    val progressStats: LiveData<ProgressStats> = _progressStats

    private val _achievements = MutableLiveData<List<Achievement>>()
    val achievements: LiveData<List<Achievement>> = _achievements

    private val _yearlyReviewStatus = MutableLiveData<Map<String, ReviewStatus>>()
    val yearlyReviewStatus: LiveData<Map<String, ReviewStatus>> = _yearlyReviewStatus

    init {
        loadDataForFragment()
    }

    private fun loadDataForFragment() {
        viewModelScope.launch {
            val user = userRepository.getUserProfile()
            val sleepGoal = user?.sleepGoalHours ?: 8.0

            val calendar = Calendar.getInstance()
            calendar.add(Calendar.YEAR, -1)
            val sleepSessions = userRepository.getSleepSessions(calendar.time)

            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val statusMap = mutableMapOf<String, ReviewStatus>()

            val sessionsByDay = sleepSessions.groupBy { dateFormat.format(it.startTime!!) }

            sessionsByDay.forEach { (dateString, sessions) ->
                val status = if (sessions.any { it.durationHours >= sleepGoal }) {
                    ReviewStatus.GOOD
                } else {
                    ReviewStatus.BAD
                }
                statusMap[dateString] = status
            }
            _yearlyReviewStatus.value = statusMap

            updatePeriod("1W")
            val recentMealPlans = mealPlanRepository.getRecentMealPlans(30)

            // --- PASS USER PROFILE TO LOADACHIEVEMENTS ---
            loadAchievements(sleepSessions, recentMealPlans, user)
        }
    }

    fun updatePeriod(period: String) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            when (period) {
                "1W" -> calendar.add(Calendar.DAY_OF_YEAR, -7)
                "1M" -> calendar.add(Calendar.MONTH, -1)
                "6M" -> calendar.add(Calendar.MONTH, -6)
                "1Y" -> calendar.add(Calendar.YEAR, -1)
                "All" -> calendar.add(Calendar.YEAR, -10)
            }
            val startDate = calendar.time
            val sleepSessionsInPeriod = userRepository.getSleepSessions(startDate)
            val user = userRepository.getUserProfile()

            if (sleepSessionsInPeriod.isNotEmpty()) {
                val avgScore = sleepSessionsInPeriod.map { it.sleepScore }.average().toInt()
                val avgHours = sleepSessionsInPeriod.map { it.durationHours }.average()
                val goalStreak = calculateGoalStreak(sleepSessionsInPeriod, user?.sleepGoalHours ?: 8.0)

                _progressStats.value = ProgressStats(
                    avgSleepScore = avgScore,
                    avgSleepHours = String.format("%.1f", avgHours).toDouble(),
                    goalStreak = goalStreak
                )
            } else {
                _progressStats.value = ProgressStats(0, 0.0, 0)
            }
        }
    }

    // --- THIS FUNCTION IS NOW UPDATED ---
    private fun loadAchievements(
        sleepSessions: List<SleepSession>,
        mealPlans: List<DailyMealPlan?>,
        user: UserProfile? // <-- Pass in the user profile
    ) {
        val unlockedMap = user?.unlockedAchievements ?: emptyMap()

        // 1. Calculate current status
        val sleepMasterUnlocked = calculateGoalStreak(sleepSessions, 8.0) >= 7
        val mealPlanStreakUnlocked = calculateMealPlanStreak(mealPlans) >= 7
        val oneWeekStreakUnlocked = calculateLoginStreak(sleepSessions) >= 7

        // 2. Check if newly unlocked and save to Firestore
        if (sleepMasterUnlocked && !unlockedMap.containsKey("sleep_master")) {
            viewModelScope.launch { userRepository.unlockAchievement("sleep_master") }
        }
        if (mealPlanStreakUnlocked && !unlockedMap.containsKey("meal_planner")) {
            viewModelScope.launch { userRepository.unlockAchievement("meal_planner") }
        }
        if (oneWeekStreakUnlocked && !unlockedMap.containsKey("one_week_streak")) {
            viewModelScope.launch { userRepository.unlockAchievement("one_week_streak") }
        }

        // 3. Update the UI. Show "unlocked" if it's unlocked *now* OR if it's already saved
        _achievements.value = listOf(
            Achievement(
                id = "sleep_master",
                iconResId = R.drawable.ic_achievement_moon,
                isUnlocked = sleepMasterUnlocked || unlockedMap.containsKey("sleep_master")
            ),
            Achievement(
                id = "meal_planner",
                iconResId = R.drawable.ic_achievement_fork_knife,
                isUnlocked = mealPlanStreakUnlocked || unlockedMap.containsKey("meal_planner")
            ),
            Achievement(
                id = "one_week_streak",
                iconResId = R.drawable.ic_achievement_calendar_tick,
                isUnlocked = oneWeekStreakUnlocked || unlockedMap.containsKey("one_week_streak")
            )
        )
    }

    private fun calculateMealPlanStreak(recentPlans: List<DailyMealPlan?>): Int {
        var streak = 0
        for (plan in recentPlans) {
            if (plan != null && plan.isNotEmpty()) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    private fun calculateGoalStreak(sessions: List<SleepSession>, goalHours: Double): Int {
        return sessions.take(7).count { it.durationHours >= goalHours }
    }

    private fun calculateLoginStreak(sessions: List<SleepSession>): Int {
        return sessions.mapNotNull { it.startTime }.distinctBy { it.day }.count()
    }
}