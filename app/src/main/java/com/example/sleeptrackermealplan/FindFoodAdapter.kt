package com.example.sleeptrackermealplan

import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.sleeptrackermealplan.databinding.ItemFindFoodCardBinding

data class FindFoodItem(
    val mealType: String,
    val imageUrls: List<String> = emptyList()
)

class FindFoodAdapter(
    private var items: List<FindFoodItem>,
    private val onCardClicked: (mealType: String) -> Unit
) : RecyclerView.Adapter<FindFoodAdapter.FindFoodViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FindFoodViewHolder {
        val binding = ItemFindFoodCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FindFoodViewHolder(binding, onCardClicked)
    }

    override fun onBindViewHolder(holder: FindFoodViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<FindFoodItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class FindFoodViewHolder(
        private val binding: ItemFindFoodCardBinding,
        private val onCardClicked: (mealType: String) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val handler = Handler(Looper.getMainLooper())
        private var currentImageIndex = 0
        private var imageList: List<String> = emptyList()
        private var slideshowRunnable: Runnable? = null

        fun bind(item: FindFoodItem) {
            binding.textMealType.text = item.mealType
            imageList = item.imageUrls.filter { it.isNotBlank() }

            stopSlideshow()

            if (imageList.isNotEmpty()) {
                // Start the slideshow immediately with the first image
                loadImage(imageList[0], false) // False = no animation for first load
                startSlideshow()
            } else {
                binding.imageMealType.setImageResource(R.drawable.palceholder)
            }

            binding.root.setOnClickListener {
                onCardClicked(item.mealType)
            }
        }

        private fun startSlideshow() {
            slideshowRunnable = object : Runnable {
                override fun run() {
                    if (imageList.size > 1) {
                        currentImageIndex = (currentImageIndex + 1) % imageList.size
                        loadImage(imageList[currentImageIndex], true) // True = animate

                        // Schedule next slide in 4 seconds
                        handler.postDelayed(this, 4000)
                    }
                }
            }
            // Start the timer for the *next* slide
            handler.postDelayed(slideshowRunnable!!, 4000)
        }

        private fun loadImage(url: String, animate: Boolean) {
            if (animate) {
                // 1. Load the new image into a temporary target
                Glide.with(binding.root.context)
                    .load(url)
                    .diskCacheStrategy(DiskCacheStrategy.ALL) // Ensure it caches
                    .centerCrop()
                    .into(object : com.bumptech.glide.request.target.CustomTarget<android.graphics.drawable.Drawable>() {
                        override fun onResourceReady(resource: android.graphics.drawable.Drawable, transition: com.bumptech.glide.request.transition.Transition<in android.graphics.drawable.Drawable>?) {
                            // 2. Perform manual crossfade
                            binding.imageMealType.animate().alpha(0f).setDuration(300).withEndAction {
                                binding.imageMealType.setImageDrawable(resource)
                                binding.imageMealType.animate().alpha(1f).setDuration(300).start()
                            }.start()
                        }
                        override fun onLoadCleared(placeholder: android.graphics.drawable.Drawable?) {}
                    })
            } else {
                // Just load directly (first load)
                Glide.with(binding.root.context)
                    .load(url)
                    .centerCrop()
                    .placeholder(R.drawable.palceholder)
                    .into(binding.imageMealType)
            }
        }

        private fun stopSlideshow() {
            slideshowRunnable?.let { handler.removeCallbacks(it) }
        }
    }
}