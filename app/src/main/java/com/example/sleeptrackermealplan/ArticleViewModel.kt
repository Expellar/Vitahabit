package com.example.sleeptrackermealplan

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sleeptrackermealplan.data.Article
import com.example.sleeptrackermealplan.repository.ArticleRepository // <-- NEW IMPORT
import kotlinx.coroutines.launch // <-- NEW IMPORT

class ArticleViewModel : ViewModel() {

    private val _articles = MutableLiveData<List<Article>>()
    val articles: LiveData<List<Article>> = _articles

    // --- NEW: Add the repository ---
    private val repository = ArticleRepository()

    init {
        loadArticles()
    }

    private fun loadArticles() {
        // --- UPDATED: Load from Firestore ---
        viewModelScope.launch {
            val articleList = repository.getAllArticles()
            _articles.value = articleList
        }
    }
}