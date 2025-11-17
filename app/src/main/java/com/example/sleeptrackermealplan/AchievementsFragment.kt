package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.sleeptrackermealplan.databinding.FragmentAchievementsBinding

class AchievementsFragment : Fragment() {

    private var _binding: FragmentAchievementsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AchievementsViewModel by viewModels()
    private lateinit var achievementAdapter: FullAchievementAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAchievementsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupRecyclerView()
        observeAchievements()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupRecyclerView() {
        achievementAdapter = FullAchievementAdapter()
        binding.achievementsRecyclerview.apply {
            layoutManager = GridLayoutManager(context, 3) // 3 columns
            adapter = achievementAdapter
        }
    }

    private fun observeAchievements() {
        viewModel.achievements.observe(viewLifecycleOwner) { achievements ->

            // --- ADD THIS LINE FOR DEBUGGING ---
            android.util.Log.d("ACHIEVEMENT_DEBUG", "Is first achievement unlocked? ${achievements.firstOrNull()?.isUnlocked}")
            // --- END OF DEBUG LINE ---

            achievementAdapter.submitList(achievements)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
