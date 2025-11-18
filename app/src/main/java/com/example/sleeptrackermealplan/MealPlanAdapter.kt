package com.example.sleeptrackermealplan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.data.FoodItem
import com.example.sleeptrackermealplan.databinding.ListItemMealPlanCardBinding

// A helper class to hold the data for each row
data class MealPlanItem(
    val mealType: String,
    val foodItem: FoodItem?
)

class MealPlanAdapter(
    // This will tell the fragment to navigate to the selection screen
    private val onMealCardClicked: (mealType: String) -> Unit
) : RecyclerView.Adapter<MealPlanAdapter.MealPlanViewHolder>() {

    // A list to hold the 3 items: Breakfast, Lunch, Dinner
    private val meals = mutableListOf<MealPlanItem>()

    // This function lets the fragment update the list
    fun setMeals(breakfast: FoodItem?, lunch: FoodItem?, dinner: FoodItem?) {
        meals.clear()
        meals.add(MealPlanItem("Breakfast", breakfast))
        meals.add(MealPlanItem("Lunch", lunch))
        meals.add(MealPlanItem("Dinner", dinner))
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealPlanViewHolder {
        val binding = ListItemMealPlanCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MealPlanViewHolder(binding, onMealCardClicked)
    }

    override fun onBindViewHolder(holder: MealPlanViewHolder, position: Int) {
        holder.bind(meals[position])
    }

    override fun getItemCount() = meals.size

    class MealPlanViewHolder(
        private val binding: ListItemMealPlanCardBinding,
        private val onMealCardClicked: (mealType: String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(mealPlanItem: MealPlanItem) {
            binding.mealTypeTitle.text = mealPlanItem.mealType

            val food = mealPlanItem.foodItem
            if (food != null) {
                // A meal has been selected
                binding.mealName.text = food.name
                binding.mealCalories.text = "${food.calories} kcal"
                binding.mealCalories.visibility = View.VISIBLE

                Glide.with(binding.root.context)
                    .load(food.imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.palceholder)
                    .into(binding.mealImage)
            } else {
                // No meal selected, show default
                binding.mealName.text = "Select Meal"
                binding.mealCalories.visibility = View.GONE
                binding.mealImage.setImageResource(R.drawable.palceholder) // Or 0
            }

            // Set the click listener on the whole card
            binding.root.setOnClickListener {
                onMealCardClicked(mealPlanItem.mealType)
            }
        }
    }
}