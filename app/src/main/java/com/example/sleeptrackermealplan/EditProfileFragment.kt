package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.sleeptrackermealplan.repository.UserRepository
import com.example.sleeptrackermealplan.databinding.FragmentEditProfileBinding

class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditProfileViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return EditProfileViewModel(UserRepository()) as T
            }
        }
    }

    private var selectedAvatarUrl: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }

        // --- FIX IS HERE ---
        // We explicitly define the type as: (String) -> Unit
        // This tells Kotlin to ignore the result of the Glide command
        val onAvatarSelected: (String) -> Unit = { url ->
            selectedAvatarUrl = url
            Glide.with(this)
                .load(url)
                .circleCrop()
                .into(binding.profileAvatarEdit)
        }

        val showAvatarPicker = {
            val bottomSheet = AvatarPickerBottomSheetFragment(onAvatarSelected)
            bottomSheet.show(childFragmentManager, "AvatarPicker")
        }

        binding.profileAvatarEdit.setOnClickListener { showAvatarPicker() }
        binding.textChangePhoto.setOnClickListener { showAvatarPicker() }

        binding.saveButton.setOnClickListener {
            viewModel.saveProfile(
                newName = binding.nameEditText.text.toString(),
                newUsername = binding.usernameEditText.text.toString(),
                newAvatarUrl = selectedAvatarUrl
            )
        }
    }

    private fun observeViewModel() {
        viewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.nameEditText.setText(it.name)
                binding.usernameEditText.setText(it.username)
                if (it.avatarUrl.isNotEmpty()) {
                    Glide.with(this)
                        .load(it.avatarUrl)
                        .circleCrop()
                        .into(binding.profileAvatarEdit)
                }
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.isVisible = isLoading
            binding.saveButton.isEnabled = !isLoading
        }

        viewModel.saveSuccess.observe(viewLifecycleOwner) { isSuccess ->
            if (isSuccess) {
                Toast.makeText(context, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                findNavController().navigateUp()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMessage ->
            errorMessage?.let {
                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}