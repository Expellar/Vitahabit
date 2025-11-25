package com.example.sleeptrackermealplan

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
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
        setupAlarmLogic()   // Wake-up Alarm
        setupBedtimeLogic() // Bedtime Logic (NEW)

        observeViewModel()
    }

    // --- 1. BEDTIME LOGIC (NEW) ---
    private fun setupBedtimeLogic() {
        val sharedPrefs = requireContext().getSharedPreferences("AlarmPrefs", Context.MODE_PRIVATE)

        // Load saved data
        val savedHour = sharedPrefs.getInt("BEDTIME_HOUR", 21) // Default 9 PM
        val savedMinute = sharedPrefs.getInt("BEDTIME_MINUTE", 0)
        val isBedtimeOn = sharedPrefs.getBoolean("BEDTIME_ON", true)

        updateBedtimeUI(savedHour, savedMinute)
        binding.switchBedtime.isChecked = isBedtimeOn

        // Click Listener: Pick Time
        binding.cardBedtime.setOnClickListener {
            val currentHour = sharedPrefs.getInt("BEDTIME_HOUR", 21)
            val currentMinute = sharedPrefs.getInt("BEDTIME_MINUTE", 0)

            TimePickerDialog(requireContext(), { _, hour, minute ->
                sharedPrefs.edit()
                    .putInt("BEDTIME_HOUR", hour)
                    .putInt("BEDTIME_MINUTE", minute)
                    .putBoolean("BEDTIME_ON", true)
                    .apply()

                binding.switchBedtime.isChecked = true
                updateBedtimeUI(hour, minute)
                // In a real app, you would schedule a notification here
            }, currentHour, currentMinute, false).show()
        }

        // Switch Listener
        binding.switchBedtime.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit().putBoolean("BEDTIME_ON", isChecked).apply()
        }
    }

    private fun updateBedtimeUI(hour: Int, minute: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)

        // Format: "Bedtime, 09:30 PM"
        val format = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault())
        val timeString = format.format(calendar.time)
        binding.textBedtimeTime.text = "Bedtime, $timeString"

        // Calculate Countdown
        val now = Calendar.getInstance()
        val bedtime = Calendar.getInstance()
        bedtime.set(Calendar.HOUR_OF_DAY, hour)
        bedtime.set(Calendar.MINUTE, minute)
        bedtime.set(Calendar.SECOND, 0)

        if (bedtime.before(now)) {
            bedtime.add(Calendar.DAY_OF_YEAR, 1)
        }

        val diff = bedtime.timeInMillis - now.timeInMillis
        val hours = diff / (1000 * 60 * 60)
        val mins = (diff / (1000 * 60)) % 60

        binding.textBedtimeCountdown.text = "in ${hours}hours ${mins}minutes"
    }

    // --- 2. ALARM LOGIC (EXISTING) ---
    private fun setupAlarmLogic() {
        val sharedPrefs = requireContext().getSharedPreferences("AlarmPrefs", Context.MODE_PRIVATE)
        val savedHour = sharedPrefs.getInt("ALARM_HOUR", 6)
        val savedMinute = sharedPrefs.getInt("ALARM_MINUTE", 30)
        val isAlarmOn = sharedPrefs.getBoolean("ALARM_ON", true)

        updateAlarmUI(savedHour, savedMinute)
        binding.switchAlarm.isChecked = isAlarmOn

        binding.cardAlarm.setOnClickListener {
            val currentHour = sharedPrefs.getInt("ALARM_HOUR", 6)
            val currentMinute = sharedPrefs.getInt("ALARM_MINUTE", 30)

            TimePickerDialog(requireContext(), { _, hour, minute ->
                sharedPrefs.edit()
                    .putInt("ALARM_HOUR", hour)
                    .putInt("ALARM_MINUTE", minute)
                    .putBoolean("ALARM_ON", true)
                    .apply()

                binding.switchAlarm.isChecked = true
                updateAlarmUI(hour, minute)
                scheduleAlarm(hour, minute)

            }, currentHour, currentMinute, false).show()
        }

        binding.switchAlarm.setOnCheckedChangeListener { _, isChecked ->
            sharedPrefs.edit().putBoolean("ALARM_ON", isChecked).apply()
            if (isChecked) {
                val hour = sharedPrefs.getInt("ALARM_HOUR", 6)
                val minute = sharedPrefs.getInt("ALARM_MINUTE", 30)
                scheduleAlarm(hour, minute)
            } else {
                cancelAlarm()
            }
        }
    }

    private fun updateAlarmUI(hour: Int, minute: Int) {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)

        val format = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault())
        val timeString = format.format(calendar.time)
        binding.textAlarmTime.text = "Alarm, $timeString"

        // Countdown Logic
        val now = Calendar.getInstance()
        val alarm = Calendar.getInstance()
        alarm.set(Calendar.HOUR_OF_DAY, hour)
        alarm.set(Calendar.MINUTE, minute)
        alarm.set(Calendar.SECOND, 0)

        if (alarm.before(now)) {
            alarm.add(Calendar.DAY_OF_YEAR, 1)
        }

        val diff = alarm.timeInMillis - now.timeInMillis
        val hours = diff / (1000 * 60 * 60)
        val mins = (diff / (1000 * 60)) % 60

        binding.textAlarmCountdown.text = "in ${hours}hours ${mins}minutes"
    }

    private fun scheduleAlarm(hour: Int, minute: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            putExtra("EXTRA_TITLE", "Good Morning!")
            putExtra("EXTRA_MESSAGE", "Time to wake up!")
            putExtra("EXTRA_ID", 100)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), 100, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
        }

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            Toast.makeText(requireContext(), "Alarm set for ${calendar.time}", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(requireContext(), "Permission needed for exact alarm", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cancelAlarm() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), 100, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        Toast.makeText(requireContext(), "Alarm cancelled", Toast.LENGTH_SHORT).show()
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

            val todayData = repository.getSleepSessionForDay(today)
            todaySession.value = todayData

            calendar.time = today
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayData = repository.getSleepSessionForDay(calendar.time)
            yesterdaySession.value = yesterdayData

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