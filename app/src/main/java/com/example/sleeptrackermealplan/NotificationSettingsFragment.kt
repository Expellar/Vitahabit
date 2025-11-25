package com.example.sleeptrackermealplan

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.databinding.FragmentNotificationSettingsBinding

class NotificationSettingsFragment : Fragment() {

    private var _binding: FragmentNotificationSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotificationSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.imageBack.setOnClickListener { findNavController().navigateUp() }

        // 1. Load Saved Preferences
        val prefs = requireContext().getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        binding.switchBedtimeReminders.isChecked = prefs.getBoolean("notif_bedtime", true)
        binding.switchMealReminders.isChecked = prefs.getBoolean("notif_meal", true)

        // 2. Save Changes Listener
        binding.switchBedtimeReminders.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("notif_bedtime", isChecked).apply()
        }

        binding.switchMealReminders.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("notif_meal", isChecked).apply()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}