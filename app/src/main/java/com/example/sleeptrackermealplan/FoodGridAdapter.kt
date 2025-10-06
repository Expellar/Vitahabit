package com.example.sleeptrackermealplan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.data.FoodItem
import com.example.sleeptrackermealplan.databinding.ItemFoodChoiceBinding

class FoodGridAdapter(
    private val foodItems: List<FoodItem>,
    private val onItemClicked: (FoodItem) -> Unit
) : RecyclerView.Adapter<FoodGridAdapter.FoodViewHolder>() {

    class FoodViewHolder(val binding: ItemFoodChoiceBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val binding = ItemFoodChoiceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val currentFoodItem = foodItems[position]

        if (currentFoodItem.imageUrl.isNotEmpty()) {
            Glide.with(holder.itemView.context)
                .load(currentFoodItem.imageUrl)
                .centerCrop()
                .into(holder.binding.imageFoodChoice)
        }

        holder.itemView.setOnClickListener {
            onItemClicked(currentFoodItem)
        }
    }

    override fun getItemCount() = foodItems.size
}

