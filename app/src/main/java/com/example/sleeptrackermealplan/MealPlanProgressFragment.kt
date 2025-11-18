package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.databinding.FragmentMealPlanProgressBinding
// TODO: You will need to create a ViewModel for this screen
// import androidx.fragment.app.viewModels

class MealPlanProgressFragment : Fragment() {

    private var _binding: FragmentMealPlanProgressBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMealPlanProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        // TODO: Setup calendar (copy from ProgressFragment)
        // TODO: Observe ViewModel for nutrient data and update progress bars
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}