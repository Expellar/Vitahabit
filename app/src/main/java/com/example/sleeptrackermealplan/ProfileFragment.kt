package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.data.Post
import com.example.sleeptrackermealplan.data.UserProfile
import com.example.sleeptrackermealplan.databinding.FragmentLibraryProfileBinding
import com.example.sleeptrackermealplan.repository.UserRepository
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentLibraryProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel(UserRepository()) as T
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLibraryProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupViewPager()
        setupClickListeners()
        observeViewModel()
    }

    // ✅ NEW: This function will run every time you return to this screen.
    override fun onResume() {
        super.onResume()
        // Reloads the data to show any changes you made on the Edit Profile screen.
        viewModel.loadProfileAndPosts()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
    }

    private fun setupViewPager() {
        // ✅ FIXED: Changed requireActivity() to `this` to match your ProfilePagerAdapter.
        binding.viewPager.adapter = ProfilePagerAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = if (position == 0) "My Posts" else "Likes"
        }.attach()
    }

    private fun setupClickListeners() {
        binding.editProfileButton.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_editProfileFragment)
        }
    }

    private fun observeViewModel() {
        viewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.profileName.text = it.name
                binding.profileUsername.text = if (it.username.isNotEmpty()) "@${it.username}" else ""
                binding.postsStat.text = "${it.postsCount}\nPosts"
                binding.likesStat.text = "${it.likesCount}\nLikes"

                if (it.avatarUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(it.avatarUrl)
                        .circleCrop()
                        .into(binding.profileAvatar)
                } else {
                    binding.profileAvatar.setImageResource(R.drawable.palceholder)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


// --- This Pager Adapter is now inside the ProfileFragment file ---
// --- It's good practice to keep it separate, but this works too. ---
class ProfilePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            // Uses your factory method to tell the list which posts to show
            0 -> PostListFragment.newInstance("my_posts")
            1 -> PostListFragment.newInstance("liked_posts")
            else -> throw IllegalStateException("Invalid position: $position")
        }
    }
}


// --- ViewModel for this screen ---
class ProfileViewModel(private val userRepository: UserRepository) : ViewModel() {
    private val auth = Firebase.auth

    private val _userProfile = MutableLiveData<UserProfile?>()
    val userProfile: LiveData<UserProfile?> = _userProfile

    private val _userPosts = MutableLiveData<List<Post>>()
    val userPosts: LiveData<List<Post>> = _userPosts

    init {
        loadProfileAndPosts()
    }

    // Function to reload data, useful after editing the profile
    fun loadProfileAndPosts() {
        auth.currentUser?.uid?.let { uid ->
            viewModelScope.launch {
                val profile = userRepository.getUserProfile()
                val posts = userRepository.getUserPosts()

                // Update the profile with the correct post count and likes
                val likesCount = posts.count { it.isLiked }
                _userProfile.value = profile?.copy(postsCount = posts.size, likesCount = likesCount)
                _userPosts.value = posts
            }
        }
    }
}

