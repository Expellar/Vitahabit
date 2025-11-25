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
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.databinding.FragmentMealRemindersBinding
import java.util.Calendar
import java.util.Locale

class MealRemindersFragment : Fragment() {

    private var _binding: FragmentMealRemindersBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMealRemindersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imageBack.setOnClickListener { findNavController().navigateUp() }

        loadSavedTimes()

        // Setup Pickers
        binding.textTimeBreakfast.setOnClickListener { pickTime("BREAKFAST", binding.textTimeBreakfast, 200) }
        binding.textTimeLunch.setOnClickListener { pickTime("LUNCH", binding.textTimeLunch, 201) }
        binding.textTimeDinner.setOnClickListener { pickTime("DINNER", binding.textTimeDinner, 202) }

        // Setup Switches
        binding.switchBreakfast.setOnCheckedChangeListener { _, isChecked -> toggleAlarm("BREAKFAST", isChecked, 200) }
        binding.switchLunch.setOnCheckedChangeListener { _, isChecked -> toggleAlarm("LUNCH", isChecked, 201) }
        binding.switchDinner.setOnCheckedChangeListener { _, isChecked -> toggleAlarm("DINNER", isChecked, 202) }
    }

    private fun loadSavedTimes() {
        val prefs = requireContext().getSharedPreferences("MealPrefs", Context.MODE_PRIVATE)

        binding.textTimeBreakfast.text = formatTime(prefs.getInt("BREAKFAST_H", 8), prefs.getInt("BREAKFAST_M", 0))
        binding.switchBreakfast.isChecked = prefs.getBoolean("BREAKFAST_ON", true)

        binding.textTimeLunch.text = formatTime(prefs.getInt("LUNCH_H", 13), prefs.getInt("LUNCH_M", 0))
        binding.switchLunch.isChecked = prefs.getBoolean("LUNCH_ON", true)

        binding.textTimeDinner.text = formatTime(prefs.getInt("DINNER_H", 19), prefs.getInt("DINNER_M", 0))
        binding.switchDinner.isChecked = prefs.getBoolean("DINNER_ON", true)
    }

    private fun pickTime(keyPrefix: String, textView: TextView, alarmId: Int) {
        val prefs = requireContext().getSharedPreferences("MealPrefs", Context.MODE_PRIVATE)
        val curH = prefs.getInt("${keyPrefix}_H", 8)
        val curM = prefs.getInt("${keyPrefix}_M", 0)

        TimePickerDialog(requireContext(), { _, h, m ->
            prefs.edit()
                .putInt("${keyPrefix}_H", h)
                .putInt("${keyPrefix}_M", m)
                .putBoolean("${keyPrefix}_ON", true)
                .apply()

            textView.text = formatTime(h, m)
            // Auto-enable switch UI if user picks a time
            when(keyPrefix) {
                "BREAKFAST" -> binding.switchBreakfast.isChecked = true
                "LUNCH" -> binding.switchLunch.isChecked = true
                "DINNER" -> binding.switchDinner.isChecked = true
            }
            scheduleMealAlarm(keyPrefix, h, m, alarmId)

        }, curH, curM, false).show()
    }

    private fun toggleAlarm(keyPrefix: String, isChecked: Boolean, alarmId: Int) {
        val prefs = requireContext().getSharedPreferences("MealPrefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("${keyPrefix}_ON", isChecked).apply()

        if (isChecked) {
            val h = prefs.getInt("${keyPrefix}_H", 8)
            val m = prefs.getInt("${keyPrefix}_M", 0)
            scheduleMealAlarm(keyPrefix, h, m, alarmId)
        } else {
            cancelMealAlarm(alarmId)
        }
    }

    private fun scheduleMealAlarm(type: String, hour: Int, minute: Int, alarmId: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            putExtra("EXTRA_TITLE", "Meal Reminder")
            putExtra("EXTRA_MESSAGE", "Time for your $type meal!")
            putExtra("EXTRA_ID", alarmId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), alarmId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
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
            Toast.makeText(context, "$type reminder set!", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(context, "Permission needed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cancelMealAlarm(alarmId: Int) {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), alarmId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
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