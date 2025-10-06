package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.sleeptrackermealplan.databinding.FragmentSignUpCalorieIntakeProteinIntakeBinding

class SignUpStepIntakeFragment : Fragment() {
    private var _binding: FragmentSignUpCalorieIntakeProteinIntakeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SignUpViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpCalorieIntakeProteinIntakeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.editTextCalories.doAfterTextChanged {
            viewModel.dailyCalories = it.toString().toIntOrNull()
        }
        binding.editTextProtein.doAfterTextChanged {
            viewModel.dailyProtein = it.toString().toIntOrNull()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}