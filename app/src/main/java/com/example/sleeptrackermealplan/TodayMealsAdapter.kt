package com.example.sleeptrackermealplan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sleeptrackermealplan.databinding.ItemTodayMealBinding

// Placeholder data model
data class PlaceholderMeal(val name: String, val calories: String)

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
        }
    }
}