package com.example.sleeptrackermealplan

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sleeptrackermealplan.data.CalendarDate
import com.example.sleeptrackermealplan.databinding.FragmentProgressBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class ProgressFragment : Fragment() {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!

    private lateinit var dateAdapter: DateAdapter
    private var selectedDate: Calendar = Calendar.getInstance()
    private val calendarDates = mutableListOf<CalendarDate>()
    private val daysInPast = 365

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCalendar()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.buttonViewMeal.setOnClickListener {
            findNavController().navigate(R.id.action_progressFragment_to_mealPlanProgressFragment)
        }

        binding.buttonViewSleep.setOnClickListener {
            findNavController().navigate(R.id.action_progressFragment_to_sleepTrackerProgressFragment)
        }

        // We can add the date picker back to the main calendar later if you need it
    }

    // --- All this calendar logic is copied from your MealPlanFragment ---

    private fun onDateSelected(calendar: Calendar) {
        selectedDate = calendar
        updateDateTitle(calendar)
        // TODO: Pass this date to a shared ViewModel
        // viewModel.setSelectedDate(calendar)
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
        return calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }

    private fun setupCalendar() {
        calendarDates.clear()
        val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysInPast) }
        repeat(daysInPast * 2) {
            val isToday = it == daysInPast
            calendarDates.add(CalendarDate(calendar.clone() as Calendar, isSelected = isToday))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        dateAdapter = DateAdapter(calendarDates) { date ->
            calendarDates.find { it.isSelected }?.isSelected = false
            date.isSelected = true
            dateAdapter.notifyDataSetChanged()
            onDateSelected(date.calendar)
        }

        binding.recyclerViewCalendar.adapter = dateAdapter
        binding.recyclerViewCalendar.scrollToPosition(daysInPast)
        onDateSelected(Calendar.getInstance())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}