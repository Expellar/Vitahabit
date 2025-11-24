package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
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

        // Setup lists
        setupTodayMealsList()
        setupFindFoodList()

        // --- NEW: Get the date passed from the previous screen ---
        val dateArg = arguments?.getString("selectedDate")

        if (dateArg != null) {
            // Load the specific date user selected
            viewModel.loadPlanForDate(dateArg)
            // Update title to show we are looking at history
            // binding.titleMealPlan.text = "Meal Plan ($dateArg)"
        } else {
            // Fallback to today
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            viewModel.loadPlanForDate(todayKey)
        }

        observeViewModel()
    }

    // ... (The rest of the file: observeViewModel, setupFindFoodList, etc. remains the same) ...
    // Ensure you copy the rest of the functions from the previous version I gave you.
    // I am omitting them here for brevity, but keep your existing logic for finding food/updating UI.

    private fun observeViewModel() {
        viewModel.selectedDailyPlan.observe(viewLifecycleOwner) { plan ->
            val mealsList = mutableListOf<PlaceholderMeal>()

            viewModel.breakfastOptions.value?.find { it.id == plan?.breakfastId }?.let { food ->
                mealsList.add(PlaceholderMeal("${food.name} (Breakfast)", "${food.calories} kcal"))
            }
            viewModel.lunchOptions.value?.find { it.id == plan?.lunchId }?.let { food ->
                mealsList.add(PlaceholderMeal("${food.name} (Lunch)", "${food.calories} kcal"))
            }
            viewModel.dinnerOptions.value?.find { it.id == plan?.dinnerId }?.let { food ->
                mealsList.add(PlaceholderMeal("${food.name} (Dinner)", "${food.calories} kcal"))
            }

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
        binding.recyclerViewFindFood.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext(), androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false)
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

    private fun setupTodayMealsList() { }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}