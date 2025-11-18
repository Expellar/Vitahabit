package com.example.sleeptrackermealplan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.data.FoodItem
import com.example.sleeptrackermealplan.databinding.ListItemFoodSelectionBinding

class FoodSelectionAdapter(
    private val onFoodClicked: (FoodItem) -> Unit
) : ListAdapter<FoodItem, FoodSelectionAdapter.FoodViewHolder>(FoodDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ListItemFoodSelectionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FoodViewHolder(binding, onFoodClicked)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class FoodViewHolder(
        private val binding: ListItemFoodSelectionBinding,
        private val onFoodClicked: (FoodItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(food: FoodItem) {
            binding.foodTitle.text = food.name
            binding.foodCalories.text = "${food.calories} kcal"

            Glide.with(binding.root.context)
                .load(food.imageUrl)
                .centerCrop()
                .placeholder(R.drawable.palceholder)
                .into(binding.foodImage)

            binding.root.setOnClickListener {
                onFoodClicked(food)
            }
        }
    }
}

class FoodDiffCallback : DiffUtil.ItemCallback<FoodItem>() {
    override fun areItemsTheSame(oldItem: FoodItem, newItem: FoodItem): Boolean {
        return oldItem.id == newItem.id
    }
    override fun areContentsTheSame(oldItem: FoodItem, newItem: FoodItem): Boolean {
        return oldItem == newItem
    }
}