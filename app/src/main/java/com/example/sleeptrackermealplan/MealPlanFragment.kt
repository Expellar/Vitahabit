package com.example.sleeptrackermealplan

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.fragment.app.activityViewModels // <-- ADD THIS IMPORT
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.data.CalendarDate
import com.example.sleeptrackermealplan.data.FoodItem
import com.example.sleeptrackermealplan.databinding.FragmentMealPlanBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class MealPlanFragment : Fragment() {

    private var _binding: FragmentMealPlanBinding? = null
    private val binding get() = _binding!!

    // --- THIS LINE IS NOW FIXED ---
    private val viewModel: MealPlanViewModel by activityViewModels()

    private var selectedDate: Calendar = Calendar.getInstance()
    private lateinit var dateAdapter: DateAdapter
    private val calendarDates = mutableListOf<CalendarDate>()
    private val daysInPast = 365

    private lateinit var mealPlanAdapter: MealPlanAdapter

    private var isInitialLoad = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMealPlanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCalendar()
        setupMealPlanList()
        setupClickListeners()
        observeViewModel()

        if (isInitialLoad) {
            loadPlanForDate(selectedDate)
            isInitialLoad = false
        }
    }

    private fun observeViewModel() {
        viewModel.selectedDailyPlan.observe(viewLifecycleOwner) { plan ->
            val breakfast = viewModel.breakfastOptions.value?.find { it.id == plan?.breakfastId }
            val lunch = viewModel.lunchOptions.value?.find { it.id == plan?.lunchId }
            val dinner = viewModel.dinnerOptions.value?.find { it.id == plan?.dinnerId }

            mealPlanAdapter.setMeals(breakfast, lunch, dinner)
        }

        viewModel.breakfastOptions.observe(viewLifecycleOwner) { updateMealPlanAdapter() }
        viewModel.lunchOptions.observe(viewLifecycleOwner) { updateMealPlanAdapter() }
        viewModel.dinnerOptions.observe(viewLifecycleOwner) { updateMealPlanAdapter() }
    }

    private fun updateMealPlanAdapter() {
        val plan = viewModel.selectedDailyPlan.value
        val breakfast = viewModel.breakfastOptions.value?.find { it.id == plan?.breakfastId }
        val lunch = viewModel.lunchOptions.value?.find { it.id == plan?.lunchId }
        val dinner = viewModel.dinnerOptions.value?.find { it.id == plan?.dinnerId }

        if (::mealPlanAdapter.isInitialized) {
            mealPlanAdapter.setMeals(breakfast, lunch, dinner)
        }
    }

    private fun setupMealPlanList() {
        mealPlanAdapter = MealPlanAdapter { mealType ->
            val bundle = bundleOf("mealType" to mealType)
            findNavController().navigate(R.id.action_mealPlanFragment_to_foodSelectionFragment, bundle)
        }
        binding.mealPlanListRecyclerview.adapter = mealPlanAdapter
    }

    private fun setupClickListeners() {
        binding.btnOpenCalendar.setOnClickListener { showDatePickerDialog() }

        binding.btnSetReminders.setOnClickListener {
            findNavController().navigate(R.id.action_mealPlanFragment_to_mealRemindersFragment)
        }

        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun onDateSelected(calendar: Calendar) {
        selectedDate = calendar
        loadPlanForDate(calendar)
        updateDateTitle(calendar)
    }

    private fun loadPlanForDate(calendar: Calendar) {
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
        viewModel.loadPlanForDate(dateKey)
    }

    private fun showDatePickerDialog() {
        val today = selectedDate
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val newSelectedCalendar = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                updateCalendarSelection(newSelectedCalendar)
            },
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateCalendarSelection(newDate: Calendar) {
        val startDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysInPast) }
        val diff = newDate.timeInMillis - startDate.timeInMillis
        val days = TimeUnit.MILLISECONDS.toDays(diff).toInt()
        if (days in 0 until calendarDates.size) {
            calendarDates.find { it.isSelected }?.isSelected = false
            calendarDates[days].isSelected = true
            dateAdapter.notifyDataSetChanged()
            binding.recyclerViewCalendar.scrollToPosition(days)
            onDateSelected(newDate)
        }
    }

    private fun setupCalendar() {
        calendarDates.clear()
        val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysInPast) }
        repeat(daysInPast * 2) {
            val isToday = it == daysInPast
            calendarDates.add(CalendarDate(calendar.clone() as Calendar, isSelected = isToday))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        dateAdapter = DateAdapter(calendarDates) { date -> onDateSelected(date.calendar) }
        binding.recyclerViewCalendar.adapter = dateAdapter
        binding.recyclerViewCalendar.scrollToPosition(daysInPast)
    }

    private fun updateDateTitle(calendar: Calendar) {
        val titleFormat = if (isToday(calendar)) {
            SimpleDateFormat("'Today' dd MMMM yyyy", Locale.getDefault())
        } else {
            SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        }
        binding.textDateTitle.text = titleFormat.format(calendar.time)
    }

    private fun isToday(calendar: Calendar): Boolean {
        val today = Calendar.getInstance()
        return calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}