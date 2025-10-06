package com.example.sleeptrackermealplan

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.data.CalendarDate
import com.example.sleeptrackermealplan.data.DailyMealPlan
import com.example.sleeptrackermealplan.data.FoodItem
import com.example.sleeptrackermealplan.databinding.FragmentMealPlanBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class MealPlanFragment : Fragment() {

    private var _binding: FragmentMealPlanBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MealPlanViewModel by viewModels()

    private enum class RightPanelState { TUTORIAL, SELECTION, DETAIL }
    private enum class MealType { BREAKFAST, LUNCH, DINNER }

    private var currentMealType: MealType = MealType.BREAKFAST
    private var selectedFoodItem: FoodItem? = null
    private var selectedDate: Calendar = Calendar.getInstance()
    private lateinit var dateAdapter: DateAdapter
    private val calendarDates = mutableListOf<CalendarDate>()
    private val daysInPast = 365

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMealPlanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCalendar()
        updateRightPanel(RightPanelState.TUTORIAL, false)
        setupClickListeners()
        observeViewModel()
        loadPlanForDate(selectedDate)
    }

    private fun observeViewModel() {
        viewModel.selectedDailyPlan.observe(viewLifecycleOwner) { plan ->
            updateMealPlanUI(plan)
        }
    }

// In MealPlanFragment.kt

// In MealPlanFragment.kt

    private fun setupClickListeners() {
        binding.btnOpenCalendar.setOnClickListener { showDatePickerDialog() }
        binding.cardBreakfast.setOnClickListener {
            currentMealType = MealType.BREAKFAST
            viewModel.breakfastOptions.value?.let { setupFoodSelection(it) }
        }
        binding.cardLunch.setOnClickListener {
            currentMealType = MealType.LUNCH
            viewModel.lunchOptions.value?.let { setupFoodSelection(it) }
        }
        binding.cardDinner.setOnClickListener {
            currentMealType = MealType.DINNER
            viewModel.dinnerOptions.value?.let { setupFoodSelection(it) }
        }

        // The Recipe button logic remains the same
        binding.btnViewRecipe.setOnClickListener {
            selectedFoodItem?.let { food ->
                if (food.recipeText.isNotBlank()) {
                    val recipeSheet = RecipeBottomSheetFragment.newInstance(food.name, food.recipeText)
                    recipeSheet.show(childFragmentManager, RecipeBottomSheetFragment.TAG)
                }
            }
        }

        // ✅ FIXED: This now opens the video URL from your database.
        binding.btnViewVideo.setOnClickListener {
            selectedFoodItem?.let { food ->
                // First, check if the videoUrl string is not empty
                if (food.videoUrl.isNotBlank()) {
                    try {
                        // Create an intent to open a web page or a specific app like YouTube
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(food.videoUrl))
                        startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        // This is a safeguard in case no app can handle the URL
                        Toast.makeText(requireContext(), "No application can handle this request.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "No video available for this item.", Toast.LENGTH_LONG).show()
                }
            }
        }

        binding.btnSetReminders.setOnClickListener {
            findNavController().navigate(R.id.action_mealPlanFragment_to_mealRemindersFragment)
        }
        binding.toolbar.setNavigationOnClickListener {
            if (binding.cardCookingTutorial.visibility == View.GONE) {
                updateRightPanel(RightPanelState.TUTORIAL)
            } else {
                findNavController().navigateUp()
            }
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

    private fun onFoodItemSelected(foodItem: FoodItem) {
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate.time)
        val currentPlan = viewModel.selectedDailyPlan.value ?: DailyMealPlan()

        val newPlan = when (currentMealType) {
            MealType.BREAKFAST -> currentPlan.copy(breakfastId = foodItem.id)
            MealType.LUNCH -> currentPlan.copy(lunchId = foodItem.id)
            MealType.DINNER -> currentPlan.copy(dinnerId = foodItem.id)
        }

        viewModel.savePlanForDate(dateKey, newPlan)
        selectedFoodItem = foodItem

        if (foodItem.imageUrl.isNotEmpty()) {
            Glide.with(this).load(foodItem.imageUrl).into(binding.imageRecipeHeader)
        }
        binding.textRecipeName.text = foodItem.name
        updateRightPanel(RightPanelState.DETAIL)
    }

    private fun updateMealPlanUI(plan: DailyMealPlan?) {
        // This seems complex but it's needed because the food options load asynchronously
        // We need to wait until both the plan and the food options are loaded before updating the UI
        val breakfast = viewModel.breakfastOptions.value?.find { it.id == plan?.breakfastId }
        val lunch = viewModel.lunchOptions.value?.find { it.id == plan?.lunchId }
        val dinner = viewModel.dinnerOptions.value?.find { it.id == plan?.dinnerId }

        updateMealCardUI(binding.imgBreakfast, binding.textBreakfastName, binding.textBreakfastCalories, breakfast)
        updateMealCardUI(binding.imgLunch, binding.textLunchName, binding.textLunchCalories, lunch)
        updateMealCardUI(binding.imgDinner, binding.textDinnerName, binding.textDinnerCalories, dinner)
    }

    private fun updateMealCardUI(imageView: ImageView, nameView: TextView, calView: TextView, foodItem: FoodItem?) {
        if (foodItem != null) {
            nameView.text = foodItem.name
            calView.text = if (foodItem.calories > 0) "${foodItem.calories}kcal" else ""
            if (foodItem.imageUrl.isNotEmpty()) {
                Glide.with(this).load(foodItem.imageUrl).centerCrop().into(imageView)
            } else {
                imageView.setImageResource(0) // Clear image if there is no URL
            }
        } else {
            nameView.text = "Select Meal"
            calView.text = ""
            imageView.setImageResource(0) // Clear image
        }
    }

    private fun setupFoodSelection(foodList: List<FoodItem>) {
        val adapter = FoodGridAdapter(foodList) { foodItem ->
            onFoodItemSelected(foodItem)
        }
        binding.recyclerViewFoodGrid.adapter = adapter
        updateRightPanel(RightPanelState.SELECTION)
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
        onDateSelected(Calendar.getInstance())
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

    private fun updateRightPanel(newState: RightPanelState, animate: Boolean = true) {
        val newView = when (newState) {
            RightPanelState.TUTORIAL -> binding.cardCookingTutorial
            RightPanelState.SELECTION -> binding.recyclerViewFoodGrid
            RightPanelState.DETAIL -> binding.cardRecipeDetail
        }
        val currentVisibleView = listOf(binding.cardCookingTutorial, binding.recyclerViewFoodGrid, binding.cardRecipeDetail)
            .find { it.visibility == View.VISIBLE }
        if (currentVisibleView == newView) return
        val animationDuration = if (animate) 300L else 0L
        val slideDistance = binding.rightColumnContainer.width.toFloat()
        currentVisibleView?.animate()
            ?.translationX(-slideDistance)?.alpha(0f)?.setDuration(animationDuration)
            ?.setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    currentVisibleView.visibility = View.GONE
                    currentVisibleView.translationX = 0f
                    currentVisibleView.alpha = 1f
                }
            })
        newView.translationX = slideDistance
        newView.alpha = 0f
        newView.visibility = View.VISIBLE
        newView.animate().translationX(0f).alpha(1f).setDuration(animationDuration).setListener(null)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}