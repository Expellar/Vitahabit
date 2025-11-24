package com.example.sleeptrackermealplan

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.data.SleepSession
import com.example.sleeptrackermealplan.databinding.FragmentSleepTrackerProgressBinding
import com.example.sleeptrackermealplan.repository.UserRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SleepTrackerProgressFragment : Fragment() {

    private var _binding: FragmentSleepTrackerProgressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SleepTrackerProgressViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSleepTrackerProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.loadData()

        setupExpandableCard()
        updateScheduleCards() // <-- NEW: Update the countdowns
        observeViewModel()
    }

    private fun setupExpandableCard() {
        binding.buttonCheckSchedule.setOnClickListener {
            val v = binding.layoutExpandedComparison
            if (v.visibility == View.VISIBLE) {
                v.visibility = View.GONE
                binding.buttonCheckSchedule.text = "Check"
            } else {
                val today = viewModel.todaySession.value?.durationHours ?: 0.0
                val yesterday = viewModel.yesterdaySession.value?.durationHours ?: 0.0

                binding.textTodayDuration.text = "${String.format("%.1f", today)} hrs"
                binding.textYesterdayDuration.text = "${String.format("%.1f", yesterday)} hrs"

                v.alpha = 0f
                v.visibility = View.VISIBLE
                v.animate().alpha(1f).setDuration(300).start()
                binding.buttonCheckSchedule.text = "Close"
            }
        }
    }

    // --- NEW FUNCTION TO CALCULATE COUNTDOWNS ---
    private fun updateScheduleCards() {
        // Default Target Times (9:00 PM and 6:00 AM)
        val bedtimeHour = 21
        val bedtimeMinute = 0
        val alarmHour = 6
        val alarmMinute = 0

        // 1. Calculate Bedtime
        val now = Calendar.getInstance()
        val bedtime = Calendar.getInstance()
        bedtime.set(Calendar.HOUR_OF_DAY, bedtimeHour)
        bedtime.set(Calendar.MINUTE, bedtimeMinute)
        bedtime.set(Calendar.SECOND, 0)

        if (bedtime.before(now)) {
            bedtime.add(Calendar.DAY_OF_YEAR, 1) // If 9pm passed, target 9pm tomorrow
        }

        val diffBedtime = bedtime.timeInMillis - now.timeInMillis
        val bedHours = diffBedtime / (1000 * 60 * 60)
        val bedMins = (diffBedtime / (1000 * 60)) % 60

        binding.textBedtimeTime.text = "Bedtime, ${String.format("%02d:%02d", bedtimeHour, bedtimeMinute)}pm"
        binding.textBedtimeCountdown.text = "in ${bedHours}hours ${bedMins}minutes"

        // 2. Calculate Alarm
        val alarm = Calendar.getInstance()
        alarm.set(Calendar.HOUR_OF_DAY, alarmHour)
        alarm.set(Calendar.MINUTE, alarmMinute)
        alarm.set(Calendar.SECOND, 0)

        // Alarm is usually for the next morning
        if (alarm.before(now)) {
            alarm.add(Calendar.DAY_OF_YEAR, 1)
        }

        val diffAlarm = alarm.timeInMillis - now.timeInMillis
        val alarmHours = diffAlarm / (1000 * 60 * 60)
        val alarmMins = (diffAlarm / (1000 * 60)) % 60

        binding.textAlarmTime.text = "Alarm, ${String.format("%02d:%02d", alarmHour, alarmMinute)}am"
        binding.textAlarmCountdown.text = "in ${alarmHours}hours ${alarmMins}minutes"
    }

    private fun observeViewModel() {
        viewModel.weeklySleepData.observe(viewLifecycleOwner) { sleepHoursList ->
            binding.sleepGraph.sleepData = sleepHoursList
        }

        viewModel.todaySession.observe(viewLifecycleOwner) { session ->
            if (session != null) {
                binding.textSleepScore.text = "Sleep Score: ${session.sleepScore}"
            } else {
                binding.textSleepScore.text = "Sleep Score: --"
            }
        }

        viewModel.comparisonText.observe(viewLifecycleOwner) { text ->
            binding.textComparison.text = text
            if (text.contains("Better") || text.contains("increase")) {
                binding.textComparison.setTextColor(Color.parseColor("#4CAF50"))
            } else if (text.contains("Less") || text.contains("decrease")) {
                binding.textComparison.setTextColor(Color.parseColor("#F44336"))
            } else {
                binding.textComparison.setTextColor(Color.LTGRAY)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class SleepTrackerProgressViewModel : ViewModel() {
    private val repository = UserRepository()

    val weeklySleepData = MutableLiveData<List<Float>>()
    val todaySession = MutableLiveData<SleepSession?>()
    val yesterdaySession = MutableLiveData<SleepSession?>()
    val comparisonText = MutableLiveData<String>()

    fun loadData() {
        viewModelScope.launch {
            val today = Date()
            val calendar = Calendar.getInstance()

            // 1. Get Today's Data
            val todayData = repository.getSleepSessionForDay(today)
            todaySession.value = todayData

            // 2. Get Yesterday's Data
            calendar.time = today
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayData = repository.getSleepSessionForDay(calendar.time)
            yesterdaySession.value = yesterdayData

            // Calculate Comparison
            val todayHours = todayData?.durationHours ?: 0.0
            val yesterdayHours = yesterdayData?.durationHours ?: 0.0
            val diff = todayHours - yesterdayHours

            if (todayData == null) {
                comparisonText.value = "No sleep data for today."
            } else if (diff > 0) {
                comparisonText.value = "Better than yesterday! (+${String.format("%.1f", diff)} hrs)"
            } else if (diff < 0) {
                comparisonText.value = "Less than yesterday (${String.format("%.1f", diff)} hrs)"
            } else {
                comparisonText.value = "Same as yesterday"
            }

            // 3. Get Last 7 Days for Graph
            val weekData = mutableListOf<Float>()
            calendar.time = today
            calendar.add(Calendar.DAY_OF_YEAR, -6)

            for (i in 0..6) {
                val session = repository.getSleepSessionForDay(calendar.time)
                weekData.add(session?.durationHours?.toFloat() ?: 0f)
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            weeklySleepData.value = weekData
        }
    }
}