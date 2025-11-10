package com.example.sleeptrackermealplan.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.sleeptrackermealplan.NotificationHelper
import com.example.sleeptrackermealplan.R
import com.example.sleeptrackermealplan.data.AchievementDetail
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private object MasterAchievements {
    val list = listOf(
        AchievementDetail(
            id = "first_login",
            title = "Login Pertama",
            description = "Berhasil login untuk pertama kali.",
            iconResId = R.drawable.ic_achievement_calendar_tick, // Corrected from iconRes
            isUnlocked = false
        ),
        AchievementDetail(
            id = "new_user",
            title = "Selamat Bergabung!",
            description = "Berhasil membuat akun baru.",
            iconResId = R.drawable.ic_achievement_calendar_tick, // Corrected from iconRes
            isUnlocked = false
        ),
        AchievementDetail(
            id = "early_bird",
            title = "Early Bird",
            description = "Bangun sebelum jam 7 pagi selama 3 hari.",
            iconResId = R.drawable.ic_achievement_moon, // Corrected from iconRes
            isUnlocked = false
        ),
        AchievementDetail(
            id = "night_owl",
            title = "Night Owl",
            description = "Tidur 8 jam atau lebih dalam satu malam.",
            iconResId = R.drawable.ic_achievement_moon, // Corrected from iconRes
            isUnlocked = false
        )
    )
}

@Singleton
class AchievementRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val prefsName = "achievement_prefs"
    private val prefs: SharedPreferences = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    fun getAllAchievements(): List<AchievementDetail> {
        return MasterAchievements.list.map { achievement ->
            val isUnlocked = prefs.getBoolean(achievement.id, false)
            achievement.copy(isUnlocked = isUnlocked)
        }
    }

    fun unlockAchievement(id: String) {
        val isAlreadyUnlocked = prefs.getBoolean(id, false)
        if (isAlreadyUnlocked) {
            return
        }

        val achievement = MasterAchievements.list.find { it.id == id } ?: return

        NotificationHelper.createNotificationChannel(context)
        NotificationHelper.sendAchievementNotification(
            context,
            "Achievement Terbuka: ${achievement.title}",
            achievement.description
        )

        prefs.edit().apply {
            putBoolean(achievement.id, true)
            apply()
        }
    }
}

