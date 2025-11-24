package com.example.sleeptrackermealplan

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sleeptrackermealplan.data.DailyReview
import com.example.sleeptrackermealplan.data.ReviewStatus
import com.example.sleeptrackermealplan.databinding.FragmentProgressBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ProgressFragment : Fragment() {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProgressViewModel by viewModels()
    private lateinit var calendarAdapter: WeeklyReviewAdapter

    private var selectedDate: Calendar = Calendar.getInstance()
    private val daysInPast = 365

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCalendar()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupCalendar() {
        // Initialize adapter with click listener
        calendarAdapter = WeeklyReviewAdapter { dailyReview ->
            // 1. Update the selected date variable
            selectedDate = dailyReview.calendar
            updateDateTitle(selectedDate)

            // 2. VISUAL FIX: Update the list to show the new selection
            // We take the current list, create a new copy with updated 'isSelected' states
            val currentList = calendarAdapter.currentList
            val updatedList = currentList.map { item ->
                item.copy(isSelected = isSameDay(item.calendar, selectedDate))
            }
            calendarAdapter.submitList(updatedList)
        }

        binding.recyclerViewCalendar.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = calendarAdapter
        }
    }

    private fun setupClickListeners() {
        // Navigate to Meal Plan Progress
        binding.buttonViewMeal.setOnClickListener {
            navigateToProgress(R.id.action_progressFragment_to_mealPlanProgressFragment)
        }

        // Navigate to Sleep Tracker Progress
        binding.buttonViewSleep.setOnClickListener {
            navigateToProgress(R.id.action_progressFragment_to_sleepTrackerProgressFragment)
        }

        // --- CALENDAR ICON CLICK ---
        binding.btnOpenCalendar.setOnClickListener {
            showDatePickerDialog()
        }
    }

    private fun showDatePickerDialog() {
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                // Create a new calendar object for the picked date
                val newDate = Calendar.getInstance()
                newDate.set(year, month, dayOfMonth)

                // Update our selection
                selectedDate = newDate
                updateDateTitle(selectedDate)

                // Update the visual list (highlight the new date)
                val currentList = calendarAdapter.currentList
                val updatedList = currentList.map { item ->
                    item.copy(isSelected = isSameDay(item.calendar, selectedDate))
                }
                calendarAdapter.submitList(updatedList)

                // Scroll the RecyclerView to the picked date
                val index = updatedList.indexOfFirst { isSameDay(it.calendar, selectedDate) }
                if (index != -1) {
                    binding.recyclerViewCalendar.scrollToPosition(index)
                }
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        )
        // Optional: Limit the date picker range (e.g., can't pick future dates)
        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }

    private fun observeViewModel() {
        viewModel.yearlyReviewStatus.observe(viewLifecycleOwner) { statusMap ->
            val calendarList = mutableListOf<DailyReview>()
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -daysInPast)
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            // Generate dates
            for (i in 0..daysInPast) {
                val dateString = dateFormat.format(calendar.time)
                val status = statusMap[dateString] ?: ReviewStatus.OKAY

                // Check if this specific day matches our 'selectedDate'
                val isSelected = isSameDay(calendar, selectedDate)

                calendarList.add(DailyReview(calendar.clone() as Calendar, status, isSelected))
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }

            calendarAdapter.submitList(calendarList)

            // Scroll to the selected date (usually today) on first load
            val scrollIndex = calendarList.indexOfFirst { isSameDay(it.calendar, selectedDate) }
            if (scrollIndex != -1) {
                binding.recyclerViewCalendar.scrollToPosition(scrollIndex)
            }
        }
    }

    private fun navigateToProgress(actionId: Int) {
        val dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate.time)
        val bundle = bundleOf("selectedDate" to dateString)
        findNavController().navigate(actionId, bundle)
    }

    private fun updateDateTitle(calendar: Calendar) {
        val titleFormat = if (isToday(calendar)) {
            SimpleDateFormat("'Today,' MMMM d", Locale.getDefault())
        } else {
            SimpleDateFormat("MMMM d", Locale.getDefault())
        }
        binding.textDateTitle.text = titleFormat.format(calendar.time)
    }

    private fun isToday(calendar: Calendar): Boolean {
        val today = Calendar.getInstance()
        return isSameDay(calendar, today)
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}