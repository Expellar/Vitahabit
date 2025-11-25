package com.example.sleeptrackermealplan

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.databinding.FragmentMyProfileBinding

class MyProfileFragment : Fragment() {

    private var _binding: FragmentMyProfileBinding? = null
    private val binding get() = _binding!!

    private val userViewModel: UserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backArrow.setOnClickListener {
            findNavController().navigateUp()
        }

        // --- CLICK LISTENERS FOR EDITING ---
        // Click Calories to Edit
        binding.valueCalories.setOnClickListener { showEditDialog("dailyCalories", "Daily Calories", InputType.TYPE_CLASS_NUMBER) }
        binding.labelCalories.setOnClickListener { showEditDialog("dailyCalories", "Daily Calories", InputType.TYPE_CLASS_NUMBER) }

        // Click Sleep Goal to Edit (Bonus)
        binding.valueSleepGoal.setOnClickListener { showEditDialog("sleepGoalHours", "Sleep Goal (Hours)", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL) }
        binding.labelSleepGoal.setOnClickListener { showEditDialog("sleepGoalHours", "Sleep Goal (Hours)", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL) }

        observeViewModel()

        // Fetch fresh data
        userViewModel.fetchCurrentUserProfile()
    }

    private fun observeViewModel() {
        userViewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.profileName.text = it.name
                if (it.avatarUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(it.avatarUrl)
                        .circleCrop()
                        .placeholder(R.drawable.palceholder)
                        .into(binding.profileImage)
                }

                binding.followingCount.text = "10"
                binding.followerCount.text = "50"

                binding.valueGender.text = it.gender
                binding.valueBirthdate.text = it.birthdate
                binding.valueCalories.text = "${it.dailyCalories} kcal"
                binding.valueSleepGoal.text = "${it.sleepGoalHours} hrs"
            }
        }
    }

    private fun showEditDialog(fieldKey: String, title: String, inputType: Int) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Edit $title")

        // Set up the input
        val input = EditText(requireContext())
        input.inputType = inputType

        // Add padding around the edit text
        val container = FrameLayout(requireContext())
        val params = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        params.leftMargin = 50
        params.rightMargin = 50
        input.layoutParams = params
        container.addView(input)

        builder.setView(container)

        // Set up the buttons
        builder.setPositiveButton("Save") { _, _ ->
            val text = input.text.toString()
            if (text.isNotEmpty()) {
                // Convert input based on what we are editing
                val value: Any = if (inputType == InputType.TYPE_CLASS_NUMBER) {
                    text.toIntOrNull() ?: 0
                } else {
                    text.toDoubleOrNull() ?: 0.0
                }

                userViewModel.updateUserProfileField(fieldKey, value)
                Toast.makeText(context, "Updating...", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.cancel() }

        builder.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}