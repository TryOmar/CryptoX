package com.omar.cryptox.ui.settings

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewAnimationUtils
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentSettingsBinding
import com.omar.cryptox.utils.ThemeManager
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private var isAnimating = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupThemeSwitch()
    }

    private fun setupThemeSwitch() {
        binding.switchTheme.apply {
            isChecked = ThemeManager.isDarkMode(requireContext())
            setOnCheckedChangeListener { buttonView, isChecked ->
                if (isAnimating) return@setOnCheckedChangeListener
                try {
                    // Create an overlay view for the animation
                    val rootView = activity?.window?.decorView as ViewGroup
                    val overlayView = View(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        alpha = 0.4f  // Set 40% opacity
                        setBackgroundColor(if (isChecked) 
                            resources.getColor(android.R.color.black, null)
                            else resources.getColor(android.R.color.white, null))
                    }

                    // Get the switch position for the circular reveal
                    val switchRect = IntArray(2)
                    buttonView.getLocationInWindow(switchRect)
                    val cx = switchRect[0] + buttonView.width / 2
                    val cy = switchRect[1] + buttonView.height / 2

                    // Calculate the maximum radius
                    val maxRadius = hypot(
                        max(cx, rootView.width - cx).toFloat(),
                        max(cy, rootView.height - cy).toFloat()
                    ).roundToInt()

                    // Add overlay to the root view
                    rootView.addView(overlayView)
                    isAnimating = true

                    // Start circular reveal animation
                    ViewAnimationUtils.createCircularReveal(
                        overlayView,
                        cx, cy, 0f, maxRadius.toFloat()
                    ).apply {
                        duration = 500
                        interpolator = AccelerateDecelerateInterpolator()
                        doOnEnd {
                            // Change theme immediately after reveal
                            ThemeManager.setDarkMode(requireContext(), isChecked)
                            activity?.recreate()
                            
                            // Wait a bit for theme to apply, then start fade out
                            overlayView.postDelayed({
                                // Start fade out animation
                                ObjectAnimator.ofFloat(overlayView, "alpha", 0.4f, 0f).apply {
                                    duration = 400
                                    interpolator = LinearInterpolator()
                                    doOnEnd {
                                        rootView.removeView(overlayView)
                                        isAnimating = false
                                        showThemeChangedMessage()
                                    }
                                    start()
                                }
                            }, 200) // Small delay to ensure theme is applied
                        }
                        start()
                    }
                } catch (e: Exception) {
                    isAnimating = false
                    showError("Failed to change theme: ${e.message}")
                }
            }
        }
    }

    private fun showThemeChangedMessage() {
        try {
            Snackbar.make(
                binding.root,
                getString(R.string.theme_changed),
                Snackbar.LENGTH_SHORT
            ).show()
        } catch (e: Exception) {
            // Ignore snackbar errors
        }
    }

    private fun showError(message: String) {
        try {
            Snackbar.make(
                binding.root,
                message,
                Snackbar.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            // Ignore snackbar errors
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 