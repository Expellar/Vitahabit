package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.SleepSession
import com.example.sleeptrackermealplan.repository.SleepRepository
import kotlinx.coroutines.launch
import java.util.Date
import java.util.concurrent.TimeUnit

class SleepViewModel : ViewModel() {

    private val repository = SleepRepository()

    private val _sleepSessions = MutableLiveData<List<SleepSession>>()
    val sleepSessions: LiveData<List<SleepSession>> = _sleepSessions

    private val _averageSleepScore = MutableLiveData<Int>()
    val averageSleepScore: LiveData<Int> = _averageSleepScore

    private val _isSleepSessionOngoing = MutableLiveData<Boolean>()
    val isSleepSessionOngoing: LiveData<Boolean> = _isSleepSessionOngoing

    private var ongoingSessionStart: Date? = null

    init {
        loadAllSessions()
    }

    private fun loadAllSessions() {
        viewModelScope.launch {
            val sessions = repository.getAllSleepSessions()
            _sleepSessions.value = sessions
            calculateAverages(sessions)
        }
    }

    fun startSleepSession() {
        // Prevent starting a new session if one is already running
        if (ongoingSessionStart == null) {
            ongoingSessionStart = Date()
            _isSleepSessionOngoing.value = true
        }
    }

    fun stopSleepSession() {
        // Only stop if a session was started
        ongoingSessionStart?.let { startTime ->
            val endTime = Date()
            viewModelScope.launch {
                val durationMillis = endTime.time - startTime.time
                // Avoid negative duration if clock changes
                if (durationMillis > 0) {
                    val durationHours = durationMillis / (1000.0 * 60 * 60)

                    val sleepScore = when {
                        durationHours >= 9 -> 95
                        durationHours >= 8 -> 100
                        durationHours >= 7 -> 90
                        durationHours >= 6 -> 75
                        else -> 60
                    }

                    val newSession = SleepSession(
                        startTime = startTime,
                        endTime = endTime,
                        durationHours = durationHours,
                        sleepScore = sleepScore
                    )
                    repository.addSleepSession(newSession)
                    loadAllSessions() // Refresh data from Firestore
                }
                ongoingSessionStart = null // Reset for the next session
                _isSleepSessionOngoing.value = false
            }
        }
    }

    private fun calculateAverages(sessions: List<SleepSession>) {
        if (sessions.isNotEmpty()) {
            _averageSleepScore.value = sessions.map { it.sleepScore }.average().toInt()
        } else {
            _averageSleepScore.value = 0
        }
    }
}

