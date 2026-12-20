package com.omar.cryptox.ui.about

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.databinding.FragmentAboutBinding

class AboutFragment : Fragment() {
    private var _binding: FragmentAboutBinding? = null
    private val binding get() = _binding!!

    companion object {
        const val URL_WEBSITE = "https://cryptox-x.vercel.app/"
        const val URL_PRIVACY = "https://cryptox-x.vercel.app/privacy"
        const val URL_DISCORD = "https://discord.gg/p7ccrzb8jM"
        const val URL_DONATE = "https://buymeacoffee.com/tryomar"
        const val URL_GITHUB = "https://github.com/TryOmar/CryptoX"
        const val URL_YOUTUBE = "https://youtu.be/sdryW-rBB_4"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupVersionInfo()
        setupLinks()
    }

    private fun setupVersionInfo() {
        try {
            val packageInfo = requireContext().packageManager.getPackageInfo(requireContext().packageName, 0)
            binding.tvVersion.text = "Version ${packageInfo.versionName}"
        } catch (e: PackageManager.NameNotFoundException) {
            binding.tvVersion.text = "Version 1.2.0"
        }
    }

    private fun setupLinks() {
        binding.btnWebsite.setOnClickListener { openUrl(URL_WEBSITE) }
        binding.btnDiscord.setOnClickListener { openUrl(URL_DISCORD) }
        binding.btnDonate.setOnClickListener { openUrl(URL_DONATE) }
        binding.btnYoutube.setOnClickListener { openUrl(URL_YOUTUBE) }
        binding.btnGithub.setOnClickListener { openUrl(URL_GITHUB) }
        binding.btnPrivacy.setOnClickListener { openUrl(URL_PRIVACY) }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            Snackbar.make(binding.root, "Could not open link: $url", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
