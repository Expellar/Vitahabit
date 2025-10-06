package com.example.sleeptrackermealplan

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.sleeptrackermealplan.databinding.FragmentSignUpAgeBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SignUpStepBirthDateFragment : Fragment() {
    private var _binding: FragmentSignUpAgeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SignUpViewModel by activityViewModels()
    private val selectedDate = Calendar.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpAgeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set the initial date to 18 years ago for convenience
        selectedDate.add(Calendar.YEAR, -18)
        updateDateText()

        binding.datePickerText.setOnClickListener {
            showDatePickerDialog()
        }
    }

    private fun showDatePickerDialog() {
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            selectedDate.set(Calendar.YEAR, year)
            selectedDate.set(Calendar.MONTH, month)
            selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            updateDateText()
        }

        DatePickerDialog(
            requireContext(),
            dateSetListener,
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateText() {
        // Format the date as dd/MM/yy as requested
        val dateFormat = SimpleDateFormat("dd/MM/yy", Locale.getDefault())
        val dateString = dateFormat.format(selectedDate.time)
        binding.datePickerText.text = dateString

        // Save the formatted date string to the ViewModel
        viewModel.birthDate = dateString
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}