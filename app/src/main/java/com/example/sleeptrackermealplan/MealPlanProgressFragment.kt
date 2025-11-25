package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sleeptrackermealplan.databinding.FragmentMealPlanProgressBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MealPlanProgressFragment : Fragment() {

    private var _binding: FragmentMealPlanProgressBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MealPlanViewModel by activityViewModels()
    private lateinit var findFoodAdapter: FindFoodAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMealPlanProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        binding.cardNoPlans.setOnClickListener {
            findNavController().navigate(R.id.action_mealPlanProgressFragment_to_nav_meal_plan)
        }

        setupTodayMealsList()
        setupFindFoodList()

        val dateArg = arguments?.getString("selectedDate")
        if (dateArg != null) {
            viewModel.loadPlanForDate(dateArg)
        } else {
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            viewModel.loadPlanForDate(todayKey)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.selectedDailyPlan.observe(viewLifecycleOwner) { plan ->
            val mealsList = mutableListOf<PlaceholderMeal>()

            // Variables for calorie calculation
            var breakfastCal = 0
            var lunchCal = 0
            var dinnerCal = 0

            // --- FIXED: Passing food.imageUrl to the list ---
            viewModel.breakfastOptions.value?.find { it.id == plan?.breakfastId }?.let { food ->
                mealsList.add(PlaceholderMeal("${food.name} (Breakfast)", "${food.calories} kcal", food.imageUrl))
                breakfastCal = food.calories
            }
            viewModel.lunchOptions.value?.find { it.id == plan?.lunchId }?.let { food ->
                mealsList.add(PlaceholderMeal("${food.name} (Lunch)", "${food.calories} kcal", food.imageUrl))
                lunchCal = food.calories
            }
            viewModel.dinnerOptions.value?.find { it.id == plan?.dinnerId }?.let { food ->
                mealsList.add(PlaceholderMeal("${food.name} (Dinner)", "${food.calories} kcal", food.imageUrl))
                dinnerCal = food.calories
            }

            // --- UPDATE CALORIE BARS ---
            updateCalorieUI(breakfastCal, lunchCal, dinnerCal)

            // --- UPDATE LIST ---
            if (mealsList.isEmpty()) {
                binding.cardNoPlans.visibility = View.VISIBLE
                binding.recyclerViewTodayMeals.visibility = View.GONE
            } else {
                binding.cardNoPlans.visibility = View.GONE
                binding.recyclerViewTodayMeals.visibility = View.VISIBLE
                val adapter = TodayMealsAdapter(mealsList)
                binding.recyclerViewTodayMeals.adapter = adapter
            }
        }

        viewModel.breakfastOptions.observe(viewLifecycleOwner) { updateFindFoodCards() }
        viewModel.lunchOptions.observe(viewLifecycleOwner) { updateFindFoodCards() }
        viewModel.dinnerOptions.observe(viewLifecycleOwner) { updateFindFoodCards() }
    }

    private fun updateCalorieUI(breakfast: Int, lunch: Int, dinner: Int) {
        val dailyGoal = 2000
        val total = breakfast + lunch + dinner

        binding.totalCaloriesValue.text = "$total / $dailyGoal kcal"

        binding.progressBreakfast.max = 800
        binding.progressBreakfast.progress = breakfast
        binding.textBreakfastCal.text = "$breakfast kcal"

        binding.progressLunch.max = 1000
        binding.progressLunch.progress = lunch
        binding.textLunchCal.text = "$lunch kcal"

        binding.progressDinner.max = 1000
        binding.progressDinner.progress = dinner
        binding.textDinnerCal.text = "$dinner kcal"
    }

    private fun setupFindFoodList() {
        val initialItems = listOf(
            FindFoodItem("Breakfast", emptyList()),
            FindFoodItem("Lunch", emptyList()),
            FindFoodItem("Dinner", emptyList())
        )
        findFoodAdapter = FindFoodAdapter(initialItems) { mealType ->
            val bundle = bundleOf("mealType" to mealType)
            findNavController().navigate(R.id.action_mealPlanProgressFragment_to_foodSelectionFragment, bundle)
        }
        binding.recyclerViewFindFood.adapter = findFoodAdapter
        binding.recyclerViewFindFood.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
    }

    private fun updateFindFoodCards() {
        val breakfastUrls = viewModel.breakfastOptions.value?.map { it.imageUrl } ?: emptyList()
        val lunchUrls = viewModel.lunchOptions.value?.map { it.imageUrl } ?: emptyList()
        val dinnerUrls = viewModel.dinnerOptions.value?.map { it.imageUrl } ?: emptyList()

        val updatedItems = listOf(
            FindFoodItem("Breakfast", breakfastUrls),
            FindFoodItem("Lunch", lunchUrls),
            FindFoodItem("Dinner", dinnerUrls)
        )
        findFoodAdapter.updateData(updatedItems)
    }

    private fun setupTodayMealsList() {
        binding.recyclerViewTodayMeals.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewTodayMeals.isNestedScrollingEnabled = false
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}