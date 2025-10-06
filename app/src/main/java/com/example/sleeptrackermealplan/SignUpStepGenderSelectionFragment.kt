package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.sleeptrackermealplan.R
import com.example.sleeptrackermealplan.databinding.FragmentSignUpGenderSelectionBinding
import com.google.android.material.card.MaterialCardView

class SignUpStepGenderFragment : Fragment() {
    private var _binding: FragmentSignUpGenderSelectionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SignUpViewModel by activityViewModels()
    private var selectedCard: MaterialCardView? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpGenderSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardFemale.setOnClickListener {
            onOptionSelected(it as MaterialCardView, "Female")
        }
        binding.cardMale.setOnClickListener {
            onOptionSelected(it as MaterialCardView, "Male")
        }
    }

    private fun onOptionSelected(clickedCard: MaterialCardView, gender: String) {
        // Reset previously selected card
        selectedCard?.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.dark_card_background))

        // Highlight new card
        clickedCard.setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.orange))

        selectedCard = clickedCard
        viewModel.gender = gender
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}