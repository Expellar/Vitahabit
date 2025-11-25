package com.example.sleeptrackermealplan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.databinding.ItemTodayMealBinding

// Updated data model to include imageUrl
data class PlaceholderMeal(
    val name: String,
    val calories: String,
    val imageUrl: String? = null
)

class TodayMealsAdapter(private val items: List<PlaceholderMeal>) :
    RecyclerView.Adapter<TodayMealsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTodayMealBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    class ViewHolder(private val binding: ItemTodayMealBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: PlaceholderMeal) {
            binding.textMealName.text = item.name
            binding.textMealCalories.text = item.calories

            // Load Image using Glide
            if (!item.imageUrl.isNullOrEmpty()) {
                Glide.with(binding.root.context)
                    .load(item.imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.palceholder) // Ensure this drawable exists
                    .into(binding.imageMeal) // Assumes your ImageView ID is 'imageMeal'
            } else {
                binding.imageMeal.setImageResource(R.drawable.palceholder)
            }
        }
    }
}