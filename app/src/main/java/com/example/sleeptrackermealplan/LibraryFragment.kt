package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
    private val libraryViewModel: LibraryViewModel by viewModels() // Keep this for articles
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

    private fun setupArticleRecyclerView() {
        articleAdapter = ArticleAdapter { article ->
            findNavController().navigate(R.id.action_library_to_articleDetail)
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
                binding.memberTitle.text = it.status ?: "Community Member" // Use a default value
                if (it.avatarUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(it.avatarUrl)
                        .circleCrop()
                        .placeholder(R.drawable.palceholder) // Add a placeholder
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
