package com.example.sleeptrackermealplan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.data.Post
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class PostAdapter(private val onLikeClicked: (String) -> Unit) :
    ListAdapter<Post, PostAdapter.PostViewHolder>(PostDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_post, parent, false)
        return PostViewHolder(view)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = getItem(position)
        holder.bind(post, onLikeClicked)
    }

    class PostViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val userName: TextView = itemView.findViewById(R.id.user_name)
        private val postTimestamp: TextView = itemView.findViewById(R.id.post_timestamp)
        private val postContent: TextView = itemView.findViewById(R.id.post_content)
        private val postImage: ImageView = itemView.findViewById(R.id.post_image)
        private val userAvatar: ImageView = itemView.findViewById(R.id.user_avatar)
        private val likeButton: ImageButton = itemView.findViewById(R.id.like_button)

        fun bind(post: Post, onLikeClicked: (String) -> Unit) {
            userName.text = post.userName
            postContent.text = post.postContent
            postTimestamp.text = formatTimestamp(post.timestamp)

            Glide.with(itemView.context)
                .load(post.userAvatarUrl ?: R.drawable.palceholder)
                .circleCrop()
                .into(userAvatar)

            if (post.imageUrl != null && post.imageUrl.isNotEmpty()) {
                postImage.visibility = View.VISIBLE
                Glide.with(itemView.context)
                    .load(post.imageUrl)
                    .into(postImage)
            } else {
                postImage.visibility = View.GONE
            }

            val likeIconRes = if (post.isLiked) R.drawable.ic_like_filled else R.drawable.ic_like_outline
            val likeIconColor = if (post.isLiked) R.color.orange else android.R.color.darker_gray
            likeButton.setImageResource(likeIconRes)
            likeButton.setColorFilter(ContextCompat.getColor(itemView.context, likeIconColor))

            likeButton.setOnClickListener {
                onLikeClicked(post.id)
            }
        }

        // --- THIS IS THE FIX ---
        // The function now correctly accepts a Date? again
        private fun formatTimestamp(date: Date?): String {
            if (date == null) return "Just now" // Firestore timestamp might be null briefly
            val now = System.currentTimeMillis()
            val diff = now - date.time

            val seconds = TimeUnit.MILLISECONDS.toSeconds(diff)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
            val hours = TimeUnit.MILLISECONDS.toHours(diff)
            val days = TimeUnit.MILLISECONDS.toDays(diff)

            return when {
                seconds < 60 -> "Just now"
                minutes < 60 -> "$minutes minutes ago"
                hours < 24 -> "$hours hours ago"
                days < 7 -> "$days days ago"
                else -> SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)
            }
        }
    }
}

class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
    override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
        return oldItem == newItem
    }
}

