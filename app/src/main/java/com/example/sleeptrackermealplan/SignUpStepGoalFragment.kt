package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.sleeptrackermealplan.R
import com.example.sleeptrackermealplan.databinding.FragmentSignUpStepGoalBinding

class SignUpStepGoalFragment : Fragment() {
    private var _binding: FragmentSignUpStepGoalBinding? = null
    private val binding get() = _binding!!

    // Get the shared ViewModel to save the user's choice
    private val viewModel: SignUpViewModel by activityViewModels()
    private var selectedButton: Button? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpStepGoalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val buttons = listOf(
            binding.buttonGoal1,
            binding.buttonGoal2,
            binding.buttonGoal3,
            binding.buttonGoal4
        )

        buttons.forEach { button ->
            button.setOnClickListener {
                onOptionSelected(button, buttons)
            }
        }
    }

    private fun onOptionSelected(clickedButton: Button, allButtons: List<Button>) {
        // Reset the previously selected button to its default state
        selectedButton?.apply {
            background.setTint(ContextCompat.getColor(requireContext(), R.color.dark_card_background))
            setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
        }

        // Highlight the newly clicked button
        clickedButton.apply {
            background.setTint(ContextCompat.getColor(requireContext(), R.color.orange))
            setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
        }

        // Save the choice
        selectedButton = clickedButton
        viewModel.goal = clickedButton.text.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

