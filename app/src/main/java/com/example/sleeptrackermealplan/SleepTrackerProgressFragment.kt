package com.example.sleeptrackermealplan

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.data.SleepSession
import com.example.sleeptrackermealplan.databinding.FragmentSleepTrackerProgressBinding
import com.example.sleeptrackermealplan.repository.UserRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SleepTrackerProgressFragment : Fragment() {

    private var _binding: FragmentSleepTrackerProgressBinding? = null
    private val binding get() = _binding!!

    // Use a dedicated ViewModel for this screen
    private val viewModel: SleepTrackerProgressViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSleepTrackerProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.setNavigationOnClickListener {
            findNavController().popBackStack()
        }

        // Get date from arguments
        val dateArg = arguments?.getString("selectedDate")

        // Load data
        val dateToLoad = if (dateArg != null) {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateArg)
        } else {
            Date()
        }

        if (dateToLoad != null) {
            viewModel.loadSleepForDate(dateToLoad)
        }

        // Observe data
        viewModel.sleepSession.observe(viewLifecycleOwner) { session ->
            if (session != null) {
                // Update UI with real data
                // binding.textSleepScore.text = session.sleepScore.toString()
                // binding.textSleepDuration.text = "${session.durationHours} hrs"
            } else {
                // Show empty state
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// --- SIMPLE VIEWMODEL FOR THIS SCREEN ---
class SleepTrackerProgressViewModel : ViewModel() {
    private val repository = UserRepository()
    val sleepSession = MutableLiveData<SleepSession?>()

    fun loadSleepForDate(date: Date) {
        viewModelScope.launch {
            val session = repository.getSleepSessionForDay(date)
            sleepSession.value = session
        }
    }
}