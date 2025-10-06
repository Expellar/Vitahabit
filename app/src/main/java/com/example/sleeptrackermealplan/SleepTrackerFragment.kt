package com.example.sleeptrackermealplan

import android.app.DatePickerDialog
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.data.CalendarDate
import com.example.sleeptrackermealplan.data.SleepSession
import com.example.sleeptrackermealplan.databinding.FragmentSleepTrackerBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class SleepTrackerFragment : Fragment() {

    private var _binding: FragmentSleepTrackerBinding? = null
    private val binding get() = _binding!!

    // Use the ViewModel to manage data
    private val viewModel: SleepViewModel by viewModels()

    private lateinit var dateAdapter: DateAdapter
    private val calendarDates = mutableListOf<CalendarDate>()
    private val daysInPast = 365

    private var mediaPlayer: MediaPlayer? = null
    private var selectedSoundOption: View? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSleepTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupCalendar()
        setupSoundOptions()
        setupClickListeners()
        observeViewModel()

        // Load initial data for today
        onDateSelected(Calendar.getInstance())
    }

    private fun observeViewModel() {
        // Observe the list of all sleep sessions
        viewModel.sleepSessions.observe(viewLifecycleOwner) { sessions ->
            // When the sessions update, refresh the UI for the currently selected date
            val selectedCalendar = calendarDates.find { it.isSelected }?.calendar ?: Calendar.getInstance()
            updateSleepUiForDate(selectedCalendar, sessions)
        }
    }

    private fun setupClickListeners() {
        binding.btnOpenCalendar.setOnClickListener { showDatePickerDialog() }
        binding.sleepButton.setOnClickListener {
            viewModel.startSleepSession()
        }
        binding.wakeUpButton.setOnClickListener {
            viewModel.stopSleepSession()
        }
        binding.btnSetSleepReminder.setOnClickListener {
            findNavController().navigate(R.id.action_sleepTrackerFragment_to_sleepRemindersFragment)
        }
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
    }

    private fun onDateSelected(calendar: Calendar) {
        // When a date is selected, update the UI with the relevant data
        viewModel.sleepSessions.value?.let {
            updateSleepUiForDate(calendar, it)
        }
    }

    private fun updateSleepUiForDate(selectedCal: Calendar, allSessions: List<SleepSession>) {
        val sessionForDate = allSessions.find {
            val sessionCal = Calendar.getInstance().apply { time = it.startTime ?: Date() }
            sessionCal.get(Calendar.YEAR) == selectedCal.get(Calendar.YEAR) &&
                    sessionCal.get(Calendar.DAY_OF_YEAR) == selectedCal.get(Calendar.DAY_OF_YEAR)
        }

        if (sessionForDate != null) {
            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
            binding.timeInBedValue.text = sessionForDate.startTime?.let { timeFormat.format(it) } ?: "--:--"
            binding.wakeUpValue.text = sessionForDate.endTime?.let { timeFormat.format(it) } ?: "--:--"
            binding.sleepTimeValue.text = "${String.format("%.1f", sessionForDate.durationHours)} HRS"
            binding.sleepScoreValue.text = sessionForDate.sleepScore.toString()
            binding.sleepScoreProgress.progress = sessionForDate.sleepScore
        } else {
            // No data for this date, reset UI
            binding.timeInBedValue.text = "--:--"
            binding.wakeUpValue.text = "--:--"
            binding.sleepTimeValue.text = "0.0 HRS"
            binding.sleepScoreValue.text = "0"
            binding.sleepScoreProgress.progress = 0
        }
    }

    // --- Sound Option Logic (Unchanged) ---
    private fun setupSoundOptions() {
        binding.optionNature.setOnClickListener { handleSoundSelection(it, R.raw.nature) }
        binding.optionRain.setOnClickListener { handleSoundSelection(it, R.raw.rain) }
        binding.optionFocus.setOnClickListener { handleSoundSelection(it, R.raw.focus) }
        binding.optionMeditation.setOnClickListener { handleSoundSelection(it, R.raw.meditation) }
        binding.optionCalm.setOnClickListener { handleSoundSelection(it, R.raw.calm) }
    }

    private fun handleSoundSelection(clickedView: View, soundResId: Int) {
        if (selectedSoundOption == clickedView) {
            stopSound()
            return
        }
        stopSound()
        mediaPlayer = MediaPlayer.create(requireContext(), soundResId)?.apply {
            isLooping = true
            start()
        }
        setSelectedSoundUI(clickedView as LinearLayout)
        selectedSoundOption = clickedView
    }

    private fun stopSound() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        resetSoundUI()
        selectedSoundOption = null
    }

    private fun setSelectedSoundUI(selectedLayout: LinearLayout) {
        (selectedLayout.getChildAt(0) as? ImageView)?.setColorFilter(ContextCompat.getColor(requireContext(), R.color.orange))
        (selectedLayout.getChildAt(1) as? TextView)?.setTextColor(ContextCompat.getColor(requireContext(), R.color.orange))
    }

    private fun resetSoundUI() {
        (selectedSoundOption as? LinearLayout)?.let {
            val grayColor = ContextCompat.getColor(requireContext(), R.color.gray_text)
            (it.getChildAt(0) as? ImageView)?.setColorFilter(grayColor)
            (it.getChildAt(1) as? TextView)?.setTextColor(grayColor)
        }
    }

    // --- Calendar Logic (Unchanged) ---
    private fun setupCalendar() {
        calendarDates.clear()
        val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysInPast) }
        repeat(daysInPast * 2) {
            val isToday = it == daysInPast
            calendarDates.add(CalendarDate(calendar.clone() as Calendar, isSelected = isToday))
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        dateAdapter = DateAdapter(calendarDates) { date -> onDateSelected(date.calendar) }
        binding.dateRecyclerView.adapter = dateAdapter
        binding.dateRecyclerView.scrollToPosition(daysInPast)
    }

    private fun showDatePickerDialog() {
        val today = calendarDates.find { it.isSelected }?.calendar ?: Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val newSelectedCalendar = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                updateCalendarSelection(newSelectedCalendar)
            },
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateCalendarSelection(newDate: Calendar) {
        val startDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -daysInPast) }
        val diff = newDate.timeInMillis - startDate.timeInMillis
        val days = TimeUnit.MILLISECONDS.toDays(diff).toInt()
        if (days in 0 until calendarDates.size) {
            calendarDates.find { it.isSelected }?.isSelected = false
            calendarDates[days].isSelected = true
            dateAdapter.notifyDataSetChanged() // Easier to just notify all
            binding.dateRecyclerView.scrollToPosition(days)
            onDateSelected(newDate)
        }
    }


    override fun onStop() {
        super.onStop()
        stopSound()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        mediaPlayer?.release()
        mediaPlayer = null
        _binding = null
    }
}
