package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.Post
import com.example.sleeptrackermealplan.repository.PostRepository
import kotlinx.coroutines.launch

class PostViewModel : ViewModel() {

    private val repository = PostRepository()

    private val _posts = MutableLiveData<List<Post>>()
    val posts: LiveData<List<Post>> = _posts

    init {
        loadPosts()
    }

    private fun loadPosts() {
        viewModelScope.launch {
            _posts.value = repository.getAllPosts()
        }
    }

    fun addPost(post: Post) {
        viewModelScope.launch {
            repository.addPost(post)
            loadPosts() // Refresh the list after adding
        }
    }

    // --- THIS FUNCTION WAS MISSING ---
    fun toggleLike(postId: String) {
        val currentList = _posts.value ?: return

        // Create a new list with the updated item
        val newList = currentList.map { post ->
            if (post.id == postId) {
                // Return a new copy of the post with the liked status toggled
                post.copy(isLiked = !post.isLiked)
            } else {
                // Return the original post if it's not the one we're looking for
                post
            }
        }
        // Update the LiveData with the new list to trigger a UI refresh
        _posts.value = newList

        // In a real app, you would also update this in your repository/database
        // viewModelScope.launch { repository.updateLikeStatus(postId, newStatus) }
    }
}

