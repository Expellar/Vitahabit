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
import androidx.viewpager2.widget.ViewPager2
import com.example.sleeptrackermealplan.databinding.FragmentSignUpContainerBinding
import com.google.android.material.tabs.TabLayoutMediator

class SignUpContainerFragment : Fragment() {

    private var _binding: FragmentSignUpContainerBinding? = null
    private val binding get() = _binding!!

    private val signUpViewModel: SignUpViewModel by activityViewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    private val stepTitles = listOf(
        "CREATE YOUR ACCOUNT",
        "GENDER",
        "BIRTH DATE",
        "SLEEP CHALLENGE",
        "GOAL",
        "SLEEP GOAL",
        "NUTRITION CHALLENGE",
        "DAILY INTAKE"
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSignUpContainerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPager.isUserInputEnabled = false
        binding.viewPager.adapter = SignUpPagerAdapter(this)

        // --- THIS LINE HAS BEEN REMOVED ---
        // TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateHeaderText(position)

                if (position == (binding.viewPager.adapter?.itemCount ?: 0) - 1) {
                    binding.nextButton.text = "Finish"
                    binding.nextButton.setIconResource(0) // Remove icon
                } else {
                    binding.nextButton.text = "Next"
                    binding.nextButton.setIconResource(R.drawable.ic_arrow_forward_black) // Add icon back
                }
            }
        })

        updateHeaderText(0)

        binding.nextButton.setOnClickListener {
            val currentItem = binding.viewPager.currentItem
            val totalItems = binding.viewPager.adapter?.itemCount ?: 0

            if (currentItem < totalItems - 1) {
                binding.viewPager.currentItem = currentItem + 1
            } else {
                val email = signUpViewModel.email
                val password = signUpViewModel.password

                if (email.isNullOrBlank() || password.isNullOrBlank()) {
                    Toast.makeText(requireContext(), "Email and password are required.", Toast.LENGTH_SHORT).show()
                    binding.viewPager.currentItem = 0
                    return@setOnClickListener
                }

                authViewModel.signUpAndCreateProfile(email, password, signUpViewModel)
            }
        }

        binding.backButton.setOnClickListener {
            if (binding.viewPager.currentItem > 0) {
                binding.viewPager.currentItem = binding.viewPager.currentItem - 1
            } else {
                findNavController().popBackStack()
            }
        }

        authViewModel.authResult.observe(viewLifecycleOwner) { result ->
            if (result.success) {
                Toast.makeText(requireContext(), "Welcome!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_signUpContainerFragment_to_checkInFragment)
            } else {
                Toast.makeText(requireContext(), "Sign up failed: ${result.error}", Toast.LENGTH_LONG).show()
                binding.viewPager.currentItem = 0
            }
        }
    }

    private fun updateHeaderText(position: Int) {
        val totalSteps = binding.viewPager.adapter?.itemCount ?: 0
        binding.textStepHeader.text = "${stepTitles[position]} (${position + 1}/$totalSteps)"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private inner class SignUpPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
        override fun getItemCount(): Int = 8

        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> SignUpStepCredentialsFragment()
                1 -> SignUpStepGenderFragment()
                2 -> SignUpStepBirthDateFragment()
                3 -> SignUpStepSleepChallengeFragment()
                4 -> SignUpStepGoalFragment()
                5 -> SignUpStepWakeUpFragment()
                6 -> SignUpStepMealChallengeFragment()
                7 -> SignUpStepIntakeFragment()
                else -> throw IllegalStateException("Invalid position")
            }
        }
    }
}