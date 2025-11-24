package com.example.sleeptrackermealplan

import android.graphics.PorterDuff
import android.media.MediaPlayer
import android.os.Bundle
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
import java.util.Date

class ActiveSleepFragment : Fragment() {

    private var _binding: FragmentActiveSleepBinding? = null
    private val binding get() = _binding!!

    private var startTime: Date? = null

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
    }

    private fun setupSoundClicks() {
        // Map the layout to the sound file and name
        val options = listOf(
            Triple(binding.optionNature, R.raw.nature, "Nature"),
            Triple(binding.optionRain, R.raw.rain, "Rain"),
            Triple(binding.optionFocus, R.raw.focus, "Focus"),
            Triple(binding.optionMeditation, R.raw.meditation, "Meditation"),
            Triple(binding.optionCalm, R.raw.calm, "Calm")
        )

        for ((layout, rawResId, name) in options) {
            layout.setOnClickListener {
                // 1. Update UI Highlight
                highlightSelectedSound(layout)

                // 2. Update Title
                binding.textSoundName.text = "$name · Relax"

                // 3. Play Sound
                playSound(rawResId)
            }
        }
    }

    private fun highlightSelectedSound(newSelection: LinearLayout) {
        val orange = ContextCompat.getColor(requireContext(), R.color.orange) // Or #F0A837
        val grey = ContextCompat.getColor(requireContext(), android.R.color.darker_gray) // Or #AEAEB2

        // Reset previous selection to grey
        selectedSoundLayout?.let {
            val icon = it.getChildAt(0) as ImageView
            val text = it.getChildAt(1) as TextView
            icon.setColorFilter(grey, PorterDuff.Mode.SRC_IN)
            text.setTextColor(grey)
        }

        // Set new selection to orange
        val newIcon = newSelection.getChildAt(0) as ImageView
        val newText = newSelection.getChildAt(1) as TextView
        newIcon.setColorFilter(orange, PorterDuff.Mode.SRC_IN)
        newText.setTextColor(orange)

        selectedSoundLayout = newSelection
    }

    private fun playSound(resId: Int) {
        // Stop previous sound if playing
        stopSound()

        // Create and start new sound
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
            // Logic to stop timer would go here
            true
        }
        popup.show()
    }

    private fun stopSleepingAndSave() {
        stopSound() // Stop music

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
                    Toast.makeText(context, "Sleep saved: ${String.format("%.1f", durationHours)} hrs", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } catch (e: Exception) {
                    Toast.makeText(context, "Error saving sleep", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopSound() // Ensure sound stops when leaving screen
        _binding = null
    }
}