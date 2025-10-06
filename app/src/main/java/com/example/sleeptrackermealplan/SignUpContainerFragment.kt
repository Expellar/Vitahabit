package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.sleeptrackermealplan.R
import com.example.sleeptrackermealplan.databinding.FragmentSignUpContainerBinding
import com.google.android.material.tabs.TabLayoutMediator

class SignUpContainerFragment : Fragment() {

    private var _binding: FragmentSignUpContainerBinding? = null
    private val binding get() = _binding!!

    private val signUpViewModel: SignUpViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpContainerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPager.isUserInputEnabled = false
        binding.viewPager.adapter = SignUpPagerAdapter(this)
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()

        binding.nextButton.setOnClickListener {
            val currentItem = binding.viewPager.currentItem
            val totalItems = binding.viewPager.adapter?.itemCount ?: 0

            if (currentItem < totalItems - 1) {
                binding.viewPager.currentItem = currentItem + 1
            } else {
                // This is the final step. All data has been collected.
                val email = signUpViewModel.email
                val password = signUpViewModel.password

                if (email.isNullOrBlank() || password.isNullOrBlank()) {
                    Toast.makeText(requireContext(), "Email and password are required.", Toast.LENGTH_SHORT).show()
                    binding.viewPager.currentItem = 0 // Go back to the first step
                    return@setOnClickListener
                }

                // Now, create the user and their profile in one go.
                authViewModel.signUpAndCreateProfile(email, password, signUpViewModel)
            }
        }

        binding.backButton.setOnClickListener {
            if (binding.viewPager.currentItem > 0) {
                binding.viewPager.currentItem = binding.viewPager.currentItem - 1
            } else {
                findNavController().popBackStack() // Go back to the login screen
            }
        }

        authViewModel.authResult.observe(viewLifecycleOwner) { result ->
            if (result.success) {
                Toast.makeText(requireContext(), "Welcome!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_signUpContainerFragment_to_checkInFragment)
            } else {
                Toast.makeText(requireContext(), "Sign up failed: ${result.error}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private inner class SignUpPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int = 8 // Now we have 5 steps

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> SignUpStepCredentialsFragment() // New first step
                1 -> SignUpStepGenderFragment()
                2 -> SignUpStepBirthDateFragment() // Changed from Age to BirthDate
                3 -> SignUpStepGoalFragment()
                4 -> SignUpStepSleepChallengeFragment()
                5 -> SignUpStepWakeUpFragment()
                6 -> SignUpStepMealChallengeFragment()
                7 -> SignUpStepIntakeFragment()
                else -> throw IllegalStateException("Invalid position")
            }
        }
    }
}

