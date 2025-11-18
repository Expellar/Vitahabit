package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf // <-- NEW IMPORT
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.data.FoodItem
import com.example.sleeptrackermealplan.databinding.FragmentFoodSelectionBinding

class FoodSelectionFragment : Fragment() {

    private var _binding: FragmentFoodSelectionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MealPlanViewModel by activityViewModels()

    private lateinit var mealType: String
    private lateinit var adapter: FoodSelectionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            mealType = it.getString("mealType") ?: "Breakfast"
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFoodSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupUI() {
        binding.toolbar.setNavigationOnClickListener { findNavController().popBackStack() }
        binding.headerTitle.text = "Meal Plan - $mealType"
        binding.headerDate.text = "Select your meal"
    }

    private fun setupRecyclerView() {
        adapter = FoodSelectionAdapter { foodItem ->
            // --- THIS IS THE FIX ---
            // Instead of saving, we now navigate to the detail screen
            // and pass both the food item and the meal type
            val bundle = bundleOf(
                "selectedFood" to foodItem,
                "mealType" to mealType
            )
            findNavController().navigate(R.id.action_foodSelectionFragment_to_recipeDetailFragment, bundle)
        }
        binding.foodListRecyclerview.adapter = adapter
    }

    private fun observeViewModel() {
        when (mealType) {
            "Breakfast" -> viewModel.breakfastOptions.observe(viewLifecycleOwner) { adapter.submitList(it) }
            "Lunch" -> viewModel.lunchOptions.observe(viewLifecycleOwner) { adapter.submitList(it) }
            "Dinner" -> viewModel.dinnerOptions.observe(viewLifecycleOwner) { adapter.submitList(it) }
        }
    }

    // --- THIS FUNCTION IS NO LONGER NEEDED HERE ---
    // private fun onFoodSelected(foodItem: FoodItem) { ... }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}