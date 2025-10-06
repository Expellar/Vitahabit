package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.databinding.FragmentDailyReviewBinding
import java.text.SimpleDateFormat
import java.util.Locale

class DailyReviewFragment : Fragment() {

    private var _binding: FragmentDailyReviewBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DailyReviewViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDailyReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dateString = arguments?.getString("selectedDate") ?: ""
        val parser = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        val date = parser.parse(dateString)

        binding.toolbar.title = "Review for $dateString"
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        if (date != null) {
            viewModel.loadDataForDate(date)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.dailySummary.observe(viewLifecycleOwner) { summary ->
            binding.textSleepScoreValue.text = summary.sleepScore.toString()
            binding.textCalorieIntakeValue.text = "${summary.calorieIntake} kcal"

            // Format the new counts into a single string
            val mealText = "B: ${summary.breakfastCount}, L: ${summary.lunchCount}, D: ${summary.dinnerCount}"
            binding.textHealthyMealsValue.text = mealText
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}