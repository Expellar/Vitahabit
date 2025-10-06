package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sleeptrackermealplan.data.Post
import com.example.sleeptrackermealplan.databinding.FragmentPostListBinding

class PostListFragment : Fragment() {

    private var _binding: FragmentPostListBinding? = null
    private val binding get() = _binding!!

    private val postViewModel: PostViewModel by activityViewModels()
    private var listType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Read the argument when the fragment is created
        arguments?.let {
            listType = it.getString(ARG_LIST_TYPE)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val postAdapter = PostAdapter { postId ->
            postViewModel.toggleLike(postId)
        }

        binding.postsRecyclerview.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = postAdapter
        }

        // Observe the 'posts' LiveData from the ViewModel
        postViewModel.posts.observe(viewLifecycleOwner) { allPosts ->
            // Filter the posts based on the listType argument
            val filteredPosts = when (listType) {
                "liked_posts" -> allPosts.filter { it.isLiked }
                "my_posts" -> allPosts // Assuming all posts are "my" posts for now
                else -> allPosts // For community tabs
            }
            postAdapter.submitList(filteredPosts)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_LIST_TYPE = "list_type"

        /**
         * Factory method to create a new instance of this fragment with arguments.
         */
        @JvmStatic
        fun newInstance(listType: String) =
            PostListFragment().apply {
                arguments = bundleOf(ARG_LIST_TYPE to listType)
            }
    }
}

