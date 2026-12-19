package ru.nedumayy.fitnesstrainer.app.presentation.meditation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.activity.OnBackPressedCallback
import androidx.navigation.fragment.findNavController
import android.os.CountDownTimer
import ru.nedumayy.fitnesstrainer.R
import ru.nedumayy.fitnesstrainer.databinding.FragmentMeditationBinding

class MeditationFragment : Fragment() {
    private var _binding: FragmentMeditationBinding? = null
    private val binding get() = _binding ?: error("FragmentMeditationBinding is unavailable")
    private var timer: CountDownTimer? = null
    private var selectedMinutes = DEFAULT_SESSION_MINUTES
    private var remainingMillis = DEFAULT_SESSION_MINUTES * MILLIS_PER_MINUTE
    private var isRunning = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMeditationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.meditationToolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_meditation_home) {
                returnToDashboard()
                true
            } else false
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() = returnToDashboard()
            })
        binding.meditationMinutesPicker.minValue = MIN_SESSION_MINUTES
        binding.meditationMinutesPicker.maxValue = MAX_SESSION_MINUTES
        binding.meditationMinutesPicker.value = DEFAULT_SESSION_MINUTES
        binding.meditationMinutesPicker.wrapSelectorWheel = false
        binding.meditationMinutesPicker.setOnValueChangedListener { _, _, newValue ->
            selectedMinutes = newValue
            if (!isRunning) {
                remainingMillis = selectedMinutes * MILLIS_PER_MINUTE
                binding.meditationStartButton.setText(R.string.meditation_start)
                binding.meditationGuidance.setText(R.string.meditation_guidance)
                renderTimer()
            }
        }
        binding.meditationStartButton.setOnClickListener {
            if (isRunning) pauseSession() else startSession()
        }
        binding.meditationResetButton.setOnClickListener { resetSession() }
        renderTimer()
    }

    private fun startSession() {
        if (remainingMillis <= 0L) remainingMillis = selectedMinutes * MILLIS_PER_MINUTE
        isRunning = true
        binding.meditationMinutesPicker.isEnabled = false
        binding.meditationStartButton.setText(R.string.meditation_pause)
        binding.meditationGuidance.setText(R.string.meditation_guidance_active)
        timer = object : CountDownTimer(remainingMillis, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                renderTimer()
            }

            override fun onFinish() {
                remainingMillis = 0L
                isRunning = false
                binding.meditationMinutesPicker.isEnabled = true
                renderTimer()
                binding.meditationStartButton.setText(R.string.meditation_start)
                binding.meditationGuidance.setText(R.string.meditation_complete)
                Toast.makeText(requireContext(), R.string.meditation_complete, Toast.LENGTH_SHORT).show()
            }
        }.start()
    }

    private fun pauseSession() {
        timer?.cancel()
        timer = null
        isRunning = false
        binding.meditationMinutesPicker.isEnabled = true
        binding.meditationStartButton.setText(R.string.meditation_resume)
        binding.meditationGuidance.setText(R.string.meditation_guidance)
    }

    private fun resetSession() {
        timer?.cancel()
        timer = null
        isRunning = false
        remainingMillis = selectedMinutes * MILLIS_PER_MINUTE
        binding.meditationMinutesPicker.isEnabled = true
        binding.meditationStartButton.setText(R.string.meditation_start)
        binding.meditationGuidance.setText(R.string.meditation_guidance)
        renderTimer()
    }

    private fun renderTimer() {
        val seconds = remainingMillis / 1000L
        binding.meditationTimer.text = String.format(java.util.Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60)
    }

    private fun returnToDashboard() {
        val navController = findNavController()
        if (!navController.popBackStack(R.id.dashboardFragment, false)) {
            navController.navigate(R.id.dashboardFragment)
        }
    }

    override fun onDestroyView() {
        timer?.cancel()
        timer = null
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val DEFAULT_SESSION_MINUTES = 5
        private const val MIN_SESSION_MINUTES = 1
        private const val MAX_SESSION_MINUTES = 60
        private const val MILLIS_PER_MINUTE = 60 * 1000L
    }
}
