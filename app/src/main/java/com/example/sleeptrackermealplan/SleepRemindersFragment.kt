package com.example.sleeptrackermealplan

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.databinding.FragmentSleepRemindersBinding
import java.util.Calendar
import java.util.Locale

class SleepRemindersFragment : Fragment() {

    private var _binding: FragmentSleepRemindersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSleepRemindersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imageBack.setOnClickListener { findNavController().navigateUp() }

        loadSavedTimes()

        // Setup Wake-up (Connects to Main Alarm)
        binding.textTimeWakeup.setOnClickListener { pickTimeForWakeup() }
        binding.switchWakeup.setOnCheckedChangeListener { _, isChecked ->
            val prefs = requireContext().getSharedPreferences("AlarmPrefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("ALARM_ON", isChecked).apply()

            if (isChecked) {
                val h = prefs.getInt("ALARM_HOUR", 6)
                val m = prefs.getInt("ALARM_MINUTE", 30)
                scheduleAlarm(h, m)
            } else {
                cancelAlarm()
            }
        }

        // Setup Bedtime (Just visual/local pref for now)
        binding.textTimeBedtime.setOnClickListener { pickTimeForBedtime() }
    }

    private fun loadSavedTimes() {
        val prefs = requireContext().getSharedPreferences("AlarmPrefs", Context.MODE_PRIVATE)

        // Load Wakeup (Shared with SleepTracker)
        val wHour = prefs.getInt("ALARM_HOUR", 6)
        val wMinute = prefs.getInt("ALARM_MINUTE", 30)
        binding.textTimeWakeup.text = formatTime(wHour, wMinute)
        binding.switchWakeup.isChecked = prefs.getBoolean("ALARM_ON", true)

        // Load Bedtime
        val bHour = prefs.getInt("BEDTIME_HOUR", 22)
        val bMinute = prefs.getInt("BEDTIME_MINUTE", 30)
        binding.textTimeBedtime.text = formatTime(bHour, bMinute)
    }

    private fun pickTimeForWakeup() {
        val prefs = requireContext().getSharedPreferences("AlarmPrefs", Context.MODE_PRIVATE)
        val currentHour = prefs.getInt("ALARM_HOUR", 6)
        val currentMinute = prefs.getInt("ALARM_MINUTE", 30)

        TimePickerDialog(requireContext(), { _, h, m ->
            // Save to SHARED prefs so other screens see it
            prefs.edit()
                .putInt("ALARM_HOUR", h)
                .putInt("ALARM_MINUTE", m)
                .putBoolean("ALARM_ON", true)
                .apply()

            binding.textTimeWakeup.text = formatTime(h, m)
            binding.switchWakeup.isChecked = true
            scheduleAlarm(h, m)
        }, currentHour, currentMinute, false).show()
    }

    private fun pickTimeForBedtime() {
        val prefs = requireContext().getSharedPreferences("AlarmPrefs", Context.MODE_PRIVATE)
        val currentHour = prefs.getInt("BEDTIME_HOUR", 22)
        val currentMinute = prefs.getInt("BEDTIME_MINUTE", 30)

        TimePickerDialog(requireContext(), { _, h, m ->
            prefs.edit().putInt("BEDTIME_HOUR", h).putInt("BEDTIME_MINUTE", m).apply()
            binding.textTimeBedtime.text = formatTime(h, m)
        }, currentHour, currentMinute, false).show()
    }

    private fun scheduleAlarm(hour: Int, minute: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            putExtra("EXTRA_TITLE", "Good Morning!")
            putExtra("EXTRA_MESSAGE", "Time to wake up and start your day.")
            putExtra("EXTRA_ID", 100) // Unique ID for Wakeup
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
            Toast.makeText(context, "Wake-up alarm set!", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(context, "Permission required", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cancelAlarm() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), 100, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        Toast.makeText(context, "Alarm cancelled", Toast.LENGTH_SHORT).show()
    }

    private fun formatTime(hour: Int, minute: Int): String {
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        return java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(c.time)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}