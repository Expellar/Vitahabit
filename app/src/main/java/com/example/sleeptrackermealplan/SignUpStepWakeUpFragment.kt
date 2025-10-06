package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.sleeptrackermealplan.databinding.FragmentSignUpStepWakeUpBinding

class SignUpStepWakeUpFragment : Fragment() {
    private var _binding: FragmentSignUpStepWakeUpBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SignUpViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpStepWakeUpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize text with the value from the ViewModel
        updateHoursText()

        binding.buttonPlus.setOnClickListener {
            if (viewModel.sleepGoalHours < 12) {
                viewModel.sleepGoalHours++
                updateHoursText()
            }
        }

        binding.buttonMinus.setOnClickListener {
            if (viewModel.sleepGoalHours > 4) {
                viewModel.sleepGoalHours--
                updateHoursText()
            }
        }
    }

    private fun updateHoursText() {
        binding.textSleepGoal.text = viewModel.sleepGoalHours.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

