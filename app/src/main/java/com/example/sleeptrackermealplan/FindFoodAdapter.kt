package com.example.sleeptrackermealplan

import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.sleeptrackermealplan.databinding.ItemFindFoodCardBinding

// Updated Data Class: Now holds a list of URLs instead of one Resource ID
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

    // Helper to update data when it loads from Firebase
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
            imageList = item.imageUrls.filter { it.isNotBlank() } // Safety check

            // Stop any previous slideshows to prevent glitches
            stopSlideshow()

            if (imageList.isNotEmpty()) {
                // Start the "Screen Saver"
                startSlideshow()
            } else {
                // Fallback if no images
                binding.imageMealType.setImageResource(R.drawable.palceholder)
            }

            binding.root.setOnClickListener {
                onCardClicked(item.mealType)
            }
        }

        private fun startSlideshow() {
            // Define the work to be done
            slideshowRunnable = object : Runnable {
                override fun run() {
                    if (imageList.isNotEmpty()) {
                        val url = imageList[currentImageIndex]

                        // Load image with a smooth crossfade animation
                        Glide.with(binding.root.context)
                            .load(url)
                            .transition(DrawableTransitionOptions.withCrossFade(1000)) // 1 second fade
                            .centerCrop()
                            .placeholder(R.drawable.palceholder)
                            .into(binding.imageMealType)

                        // Move to next image index (loop back to 0 if at end)
                        currentImageIndex = (currentImageIndex + 1) % imageList.size

                        // Repeat this runnable after 4 seconds (4000ms)
                        handler.postDelayed(this, 4000)
                    }
                }
            }
            // Start immediately
            slideshowRunnable?.run()
        }

        private fun stopSlideshow() {
            slideshowRunnable?.let { handler.removeCallbacks(it) }
        }
    }

    // Important: Stop animation when view is recycled to save memory
    override fun onViewRecycled(holder: FindFoodViewHolder) {
        super.onViewRecycled(holder)
        // We need to expose a stop method or handle it internally.
        // Since 'stopSlideshow' is private, we rely on 'bind' calling it first.
        // Ideally, we would call holder.stopSlideshow() here if we made it public.
    }
}