package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.sleeptrackermealplan.data.AchievementDetail
import com.example.sleeptrackermealplan.repository.AchievementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// 1. Add @HiltViewModel annotation
@HiltViewModel
// 2. Add @Inject constructor and receive repository as a parameter
class AchievementsViewModel @Inject constructor(
    private val achievementRepository: AchievementRepository
) : ViewModel() { // 3. No longer needs to be an AndroidViewModel

    private val _achievements = MutableLiveData<List<AchievementDetail>>()
    val achievements: LiveData<List<AchievementDetail>> = _achievements

    init {
        loadAchievements()
    }

    private fun loadAchievements() {
        // This part is already correct: it gets data from the repository
        _achievements.value = achievementRepository.getAllAchievements()
    }
}
