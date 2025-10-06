package com.example.sleeptrackermealplan
//
//import android.os.Bundle
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.Toast
//import androidx.fragment.app.Fragment
//import androidx.fragment.app.viewModels
//import androidx.navigation.fragment.findNavController
//import com.example.sleeptrackermealplan.R
//import com.example.sleeptrackermealplan.databinding.FragmentSignUpBinding
//
//class SignUpFragment : Fragment() {
//
//    private var _binding: FragmentSignUpBinding? = null
//    private val binding get() = _binding!!
//
//    private val authViewModel: AuthViewModel by viewModels()
//
//    override fun onCreateView(
//        inflater: LayoutInflater, container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View {
//        _binding = FragmentSignUpBinding.inflate(inflater, container, false)
//        return binding.root
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        binding.signUpButton.setOnClickListener {
//            val email = binding.emailField.text.toString().trim()
//            val password = binding.passwordField.text.toString().trim()
//
//            if (email.isNotEmpty() && password.isNotEmpty()) {
//                // --- THIS IS THE FIX ---
//                // We create a temporary, empty SignUpViewModel to pass the default profile data.
//                // This allows us to use the correct, powerful function from your AuthViewModel.
//                val defaultProfileData = SignUpViewModel()
//                authViewModel.signUpAndCreateProfile(email, password, defaultProfileData)
//                // --- END OF FIX ---
//            } else {
//                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
//            }
//        }
//
//        binding.tabLogin.setOnClickListener {
//            findNavController().navigateUp() // Go back to the login screen
//        }
//
//        authViewModel.authResult.observe(viewLifecycleOwner) { result ->
//            if (result.success) {
//                Toast.makeText(requireContext(), "Sign Up Successful!", Toast.LENGTH_SHORT).show()
//                // Make sure this action exists in your nav_graph.xml
//                findNavController().navigate(R.id.action_signUpFragment_to_signUpContainerFragment)
//            } else {
//                Toast.makeText(requireContext(), "Sign Up Failed: ${result.error}", Toast.LENGTH_LONG).show()
//            }
//        }
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        _binding = null
//    }
//}
//
