package com.example.sleeptrackermealplan

import android.content.Context
import android.graphics.PorterDuff
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.sleeptrackermealplan.data.SleepSession
import com.example.sleeptrackermealplan.databinding.FragmentActiveSleepBinding
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ActiveSleepFragment : Fragment() {

    private var _binding: FragmentActiveSleepBinding? = null
    private val binding get() = _binding!!

    private var startTime: Date? = null

    // Timer Logic
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var timerRunnable: Runnable

    // Audio Player
    private var mediaPlayer: MediaPlayer? = null
    private var selectedSoundLayout: LinearLayout? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentActiveSleepBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        startTime = Date()
        view.keepScreenOn = true

        binding.btnBack.setOnClickListener { findNavController().popBackStack() }
        binding.btnStopSleeping.setOnClickListener { stopSleepingAndSave() }
        binding.textPlayDuration.setOnClickListener { showDurationMenu(it) }

        setupSoundClicks()

        // --- NEW: Load the Alarm Time from Settings ---
        loadSavedAlarmTime()

        startTimer()
    }

    private fun loadSavedAlarmTime() {
        val sharedPrefs = requireContext().getSharedPreferences("AlarmPrefs", Context.MODE_PRIVATE)
        val savedHour = sharedPrefs.getInt("ALARM_HOUR", 6) // Default 6
        val savedMinute = sharedPrefs.getInt("ALARM_MINUTE", 30) // Default 30

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, savedHour)
        calendar.set(Calendar.MINUTE, savedMinute)

        val format = java.text.SimpleDateFormat("hh:mm a", Locale.getDefault())
        binding.textWakeTime.text = format.format(calendar.time)
    }

    private fun startTimer() {
        timerRunnable = object : Runnable {
            override fun run() {
                val current = Date()
                val start = startTime ?: return

                val diff = current.time - start.time
                val seconds = (diff / 1000) % 60
                val minutes = (diff / (1000 * 60)) % 60
                val hours = (diff / (1000 * 60 * 60))

                binding.textSleepTimer.text = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)

                handler.postDelayed(this, 1000)
            }
        }
        handler.post(timerRunnable)
    }

    private fun stopTimer() {
        handler.removeCallbacks(timerRunnable)
    }

    private fun setupSoundClicks() {
        val options = listOf(
            Triple(binding.optionNature, R.raw.nature, "Nature"),
            Triple(binding.optionRain, R.raw.rain, "Rain"),
            Triple(binding.optionFocus, R.raw.focus, "Focus"),
            Triple(binding.optionMeditation, R.raw.meditation, "Meditation"),
            Triple(binding.optionCalm, R.raw.calm, "Calm")
        )

        for ((layout, rawResId, name) in options) {
            layout.setOnClickListener {
                highlightSelectedSound(layout)
                binding.textSoundName.text = "$name · Relax"
                playSound(rawResId)
            }
        }
    }

    private fun highlightSelectedSound(newSelection: LinearLayout) {
        val orange = ContextCompat.getColor(requireContext(), R.color.orange)
        val grey = ContextCompat.getColor(requireContext(), android.R.color.darker_gray)

        selectedSoundLayout?.let {
            val icon = it.getChildAt(0) as ImageView
            val text = it.getChildAt(1) as TextView
            icon.setColorFilter(grey, PorterDuff.Mode.SRC_IN)
            text.setTextColor(grey)
        }

        val newIcon = newSelection.getChildAt(0) as ImageView
        val newText = newSelection.getChildAt(1) as TextView
        newIcon.setColorFilter(orange, PorterDuff.Mode.SRC_IN)
        newText.setTextColor(orange)

        selectedSoundLayout = newSelection
    }

    private fun playSound(resId: Int) {
        stopSound()
        mediaPlayer = MediaPlayer.create(requireContext(), resId)
        mediaPlayer?.isLooping = true
        mediaPlayer?.start()
    }

    private fun stopSound() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun showDurationMenu(view: View) {
        val popup = PopupMenu(requireContext(), view)
        popup.menu.add("15 Minutes")
        popup.menu.add("30 Minutes")
        popup.menu.add("1 Hour")
        popup.menu.add("Always")

        popup.setOnMenuItemClickListener { item ->
            binding.textPlayDuration.text = "Play for ${item.title}"
            true
        }
        popup.show()
    }

    private fun stopSleepingAndSave() {
        stopSound()
        stopTimer()

        val endTime = Date()
        val start = startTime ?: return

        val diffMillis = endTime.time - start.time
        val durationHours = diffMillis.toDouble() / (1000 * 60 * 60)
        val score = ((durationHours / 8.0) * 100).toInt().coerceIn(0, 100)

        val session = SleepSession(
            startTime = start,
            endTime = endTime,
            durationHours = durationHours,
            sleepScore = score
        )

        val userId = Firebase.auth.currentUser?.uid
        if (userId != null) {
            val db = FirebaseFirestore.getInstance()
            lifecycleScope.launch {
                try {
                    db.collection("users").document(userId)
                        .collection("sleepSessions")
                        .add(session)
                    Toast.makeText(context, "Sleep saved", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } catch (e: Exception) {
                    Toast.makeText(context, "Error saving", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopSound()
        stopTimer()
        _binding = null
    }
}