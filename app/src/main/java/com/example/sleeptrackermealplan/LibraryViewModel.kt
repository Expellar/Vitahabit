package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.Article
import com.example.sleeptrackermealplan.data.UserProfile
import com.example.sleeptrackermealplan.repository.LibraryRepository
import kotlinx.coroutines.launch

class LibraryViewModel : ViewModel() {

    private val repository = LibraryRepository()

    private val _userProfile = MutableLiveData<UserProfile>()
    val userProfile: LiveData<UserProfile> = _userProfile

    private val _featuredArticles = MutableLiveData<List<Article>>()
    val featuredArticles: LiveData<List<Article>> = _featuredArticles

    init {
        loadLibraryData()
    }

    private fun loadLibraryData() {
        viewModelScope.launch {
            _userProfile.value = repository.getUserProfile()
            _featuredArticles.value = repository.getFeaturedArticles()
        }
    }
}