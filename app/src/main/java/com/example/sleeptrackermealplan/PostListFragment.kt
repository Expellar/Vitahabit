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
import com.google.firebase.auth.ktx.auth // Import this
import com.google.firebase.ktx.Firebase     // Import this

class PostListFragment : Fragment() {

    private var _binding: FragmentPostListBinding? = null
    private val binding get() = _binding!!

    private val postViewModel: PostViewModel by activityViewModels()
    private var listType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

            // Get the current logged-in user's ID
            val currentUserId = Firebase.auth.currentUser?.uid

            val filteredPosts = when (listType) {
                "liked_posts" -> allPosts.filter { it.isLiked }

                // --- FIXED LOGIC HERE ---
                // We now filter to show only posts where the post's userId matches the current user
                "my_posts" -> allPosts.filter { it.userId == currentUserId }

                else -> allPosts // For community tabs (shows everyone)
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

        @JvmStatic
        fun newInstance(listType: String) =
            PostListFragment().apply {
                arguments = bundleOf(ARG_LIST_TYPE to listType)
            }
    }
}