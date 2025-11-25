package com.example.sleeptrackermealplan

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.databinding.FragmentSoundsSettingsBinding

class SoundsSettingsFragment : Fragment() {

    private var _binding: FragmentSoundsSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSoundsSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imageBack.setOnClickListener { findNavController().navigateUp() }

        val prefs = requireContext().getSharedPreferences("AppSettings", Context.MODE_PRIVATE)

        // --- LOAD SLEEP SETTINGS ---
        // 0 = Sound & Vibrate, 1 = Sound Only, 2 = Off
        when (prefs.getInt("sound_sleep_mode", 0)) {
            0 -> binding.radioSleepSoundVibration.isChecked = true
            1 -> binding.radioSleepSoundOnly.isChecked = true
            2 -> binding.radioSleepOff.isChecked = true
        }

        // --- LOAD MEAL SETTINGS ---
        when (prefs.getInt("sound_meal_mode", 0)) {
            0 -> binding.radioMealSoundVibration.isChecked = true
            1 -> binding.radioMealSoundOnly.isChecked = true
            2 -> binding.radioMealOff.isChecked = true
        }

        // --- SAVE LISTENERS ---
        binding.radiogroupSleepAlarm.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.radio_sleep_sound_vibration -> 0
                R.id.radio_sleep_sound_only -> 1
                else -> 2 // Off
            }
            prefs.edit().putInt("sound_sleep_mode", mode).apply()
        }

        binding.radiogroupMealReminder.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.radio_meal_sound_vibration -> 0
                R.id.radio_meal_sound_only -> 1
                else -> 2 // Off
            }
            prefs.edit().putInt("sound_meal_mode", mode).apply()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}