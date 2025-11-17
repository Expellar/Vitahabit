package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf // <-- NEW IMPORT
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.databinding.FragmentLibraryBinding

class LibraryFragment : Fragment() {

    private var _binding: FragmentLibraryBinding? = null
    private val binding get() = _binding!!

    private val userViewModel: UserViewModel by activityViewModels()
    private val libraryViewModel: LibraryViewModel by viewModels()
    private lateinit var articleAdapter: ArticleAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLibraryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        userViewModel.fetchCurrentUserProfile()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupNavigation()
        setupArticleRecyclerView()
        observeViewModel()
    }

    private fun setupNavigation() {
        binding.viewProfileButton.setOnClickListener { findNavController().navigate(R.id.action_library_to_profile) }
        binding.communityCard.setOnClickListener { findNavController().navigate(R.id.action_library_to_community) }
        binding.rankingCard.setOnClickListener { findNavController().navigate(R.id.action_library_to_ranking) }
    }

    // --- THIS FUNCTION IS NOW UPDATED ---
    private fun setupArticleRecyclerView() {
        articleAdapter = ArticleAdapter { article ->
            // This 'article' object is the one the user clicked on.

            // --- THIS IS THE FIX ---
            // We create a "bundle" to pass the selected article to the next screen.
            val bundle = bundleOf("selectedArticle" to article)

            // Now we navigate AND pass the bundle
            findNavController().navigate(R.id.action_library_to_articleDetail, bundle)
        }
        binding.articlesRecyclerview.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = articleAdapter
        }
    }

    private fun observeViewModel() {
        userViewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.memberName.text = it.name
                binding.memberTitle.text = it.status ?: "Community Member"
                if (it.avatarUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(it.avatarUrl)
                        .circleCrop()
                        .placeholder(R.drawable.palceholder)
                        .into(binding.memberAvatar)
                } else {
                    binding.memberAvatar.setImageResource(R.drawable.palceholder)
                }
            }
        }

        libraryViewModel.featuredArticles.observe(viewLifecycleOwner) { articles ->
            articleAdapter.submitList(articles)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}