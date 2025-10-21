package com.example.sleeptrackermealplan

import android.app.Activity // <-- NEW IMPORT
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts // <-- NEW IMPORT
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.databinding.FragmentLoginBinding
import com.example.sleeptrackermealplan.AuthViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn // <-- NEW IMPORT
import com.google.android.gms.auth.api.signin.GoogleSignInClient // <-- NEW IMPORT
import com.google.android.gms.auth.api.signin.GoogleSignInOptions // <-- NEW IMPORT
import com.google.android.gms.common.api.ApiException // <-- NEW IMPORT

class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    // --- NEW: PROPERTIES FOR GOOGLE SIGN-IN ---
    private lateinit var googleSignInClient: GoogleSignInClient

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                // Google Sign In was successful, get the token
                val account = task.getResult(ApiException::class.java)!!
                // Pass the token to your ViewModel
                viewModel.signInWithGoogle(account.idToken!!)
            } catch (e: ApiException) {
                // Google Sign In failed
                Toast.makeText(requireContext(), "Google Sign In Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    // --- END OF NEW PROPERTIES ---

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)

        // --- NEW: CONFIGURE GOOGLE SIGN-IN OPTIONS ---
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id)) // Gets token from your config
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)
        // --- END OF NEW CONFIGURATION ---

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.nextButton.setOnClickListener {
            val email = binding.emailField.text.toString().trim()
            val password = binding.passwordField.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                viewModel.loginUser(email, password)
            } else {
                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tabSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signUpContainerFragment)
        }

        // --- NEW: GOOGLE AND X BUTTON CLICK LISTENERS ---
        // !! IMPORTANT: Change 'googleButton' and 'xButton' to the actual IDs from your fragment_login.xml !!

        binding.googleButton.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }

//        binding.xButton.setOnClickListener {
//            Toast.makeText(requireContext(), "X/Twitter login not implemented yet.", Toast.LENGTH_SHORT).show()
//        }
        // --- END OF NEW CLICK LISTENERS ---


        viewModel.authResult.observe(viewLifecycleOwner) { result ->
            if (result.success) {
                Toast.makeText(requireContext(), "Login Successful!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_loginFragment_to_checkInFragment)
            } else {
                Toast.makeText(requireContext(), "Login Failed: ${result.error}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}