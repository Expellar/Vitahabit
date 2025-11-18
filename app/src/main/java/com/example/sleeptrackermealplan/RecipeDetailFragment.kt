package com.example.sleeptrackermealplan

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.data.DailyMealPlan
import com.example.sleeptrackermealplan.data.FoodItem
import com.example.sleeptrackermealplan.databinding.FragmentRecipeDetailBinding

class RecipeDetailFragment : Fragment() {

    private var _binding: FragmentRecipeDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MealPlanViewModel by activityViewModels()

    private var foodItem: FoodItem? = null
    private var mealType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            foodItem = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                it.getParcelable("selectedFood", FoodItem::class.java)
            } else {
                @Suppress("DEPRECATION")
                it.getParcelable("selectedFood")
            }
            mealType = it.getString("mealType")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRecipeDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Fill the UI with the food data
        foodItem?.let { food ->
            binding.foodTitle.text = food.name
            binding.foodCalories.text = "${food.calories} kcal"
            binding.ingredientsList.text = "Ingredients are listed in the instructions."
            binding.instructionsList.text = food.recipeText

            Glide.with(this)
                .load(food.imageUrl)
                .centerCrop()
                .placeholder(R.drawable.palceholder)
                .into(binding.foodImage)

            // --- NEW: Enable/Disable Video Button ---
            // If there's no video URL, disable the button
            if (food.videoUrl.isBlank()) {
                binding.btnViewVideo.isEnabled = false
                binding.btnViewVideo.alpha = 0.5f
            }
        }

        // Set up click listeners
        binding.imageBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnAddToLibrary.setOnClickListener {
            saveAndGoBack()
        }

        // --- NEW: VIDEO BUTTON CLICK LISTENER ---
        binding.btnViewVideo.setOnClickListener {
            foodItem?.videoUrl?.let { url ->
                if (url.isNotBlank()) {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(requireContext(), "No application can handle this request.", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(requireContext(), "No video available.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun saveAndGoBack() {
        if (foodItem == null || mealType == null) {
            findNavController().popBackStack()
            return
        }

        val dateKey = viewModel.currentDateKey
        val currentPlan = viewModel.selectedDailyPlan.value ?: DailyMealPlan()

        val newPlan = when (mealType) {
            "Breakfast" -> currentPlan.copy(breakfastId = foodItem!!.id)
            "Lunch" -> currentPlan.copy(lunchId = foodItem!!.id)
            "Dinner" -> currentPlan.copy(dinnerId = foodItem!!.id)
            else -> currentPlan
        }

        viewModel.savePlanForDate(dateKey, newPlan)
        // Go all the way back to the main meal plan screen
        findNavController().popBackStack(R.id.nav_meal_plan, false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}