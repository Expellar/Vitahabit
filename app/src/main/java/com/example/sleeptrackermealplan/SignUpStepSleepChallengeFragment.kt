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
import com.example.sleeptrackermealplan.databinding.FragmentSignUpStepSleepChallengeBinding

class SignUpStepSleepChallengeFragment : Fragment() {
    private var _binding: FragmentSignUpStepSleepChallengeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SignUpViewModel by activityViewModels()
    private var selectedButton: Button? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpStepSleepChallengeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val buttons = listOf(
            binding.buttonSleep1,
            binding.buttonSleep2,
            binding.buttonSleep3,
            binding.buttonSleep4
        )

        buttons.forEach { button ->
            button.setOnClickListener {
                onOptionSelected(button)
            }
        }
    }

    private fun onOptionSelected(clickedButton: Button) {
        // Reset the previously selected button
        selectedButton?.apply {
            background.setTint(ContextCompat.getColor(requireContext(), R.color.dark_card_background))
            setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
        }

        // Highlight the new button
        clickedButton.apply {
            background.setTint(ContextCompat.getColor(requireContext(), R.color.orange))
            setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
        }

        // Save the choice
        selectedButton = clickedButton
        viewModel.sleepChallenge = clickedButton.text.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

