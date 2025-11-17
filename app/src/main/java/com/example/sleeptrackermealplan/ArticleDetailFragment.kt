package com.example.sleeptrackermealplan

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebViewClient
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.data.Article // <-- NEW IMPORT
import com.example.sleeptrackermealplan.databinding.FragmentArticleDetailBinding

class ArticleDetailFragment : Fragment() {

    private var _binding: FragmentArticleDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArticleDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- 1. Get the Article object passed from the previous screen ---
        val article = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("selectedArticle", Article::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable("selectedArticle")
        }

        // If something went wrong and we didn't get an article, just go back
        if (article == null) {
            findNavController().popBackStack()
            return
        }

        // --- 2. Setup Toolbar with the article's title ---
        binding.toolbar.title = article.title
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        // --- 3. Load the correct URL from the article object ---
        binding.webView.webViewClient = WebViewClient()
        binding.webView.loadUrl(article.articleUrl)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}