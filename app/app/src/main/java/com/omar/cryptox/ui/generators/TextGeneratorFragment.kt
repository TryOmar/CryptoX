package com.omar.cryptox.ui.generators

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.databinding.FragmentTextGeneratorBinding
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

class TextGeneratorFragment : Fragment() {
    private var _binding: FragmentTextGeneratorBinding? = null
    private val binding get() = _binding!!
    private var generatedFile: File? = null

    private val loremIpsum = """
        Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.
        Sed ut perspiciatis unde omnis iste natus error sit voluptatem accusantium doloremque laudantium, totam rem aperiam, eaque ipsa quae ab illo inventore veritatis et quasi architecto beatae vitae dicta sunt explicabo. Nemo enim ipsam voluptatem quia voluptas sit aspernatur aut odit aut fugit, sed quia consequuntur magni dolores eos qui ratione voluptatem sequi nesciunt.
        Neque porro quisquam est, qui dolorem ipsum quia dolor sit amet, consectetur, adipisci velit, sed quia non numquam eius modi tempora incidunt ut labore et dolore magnam aliquam quaerat voluptatem.
    """.trimIndent().replace("\n", " ").split(" ").filter { it.isNotEmpty() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTextGeneratorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
    }

    private fun setupListeners() {
        binding.apply {
            btnGenerate.setOnClickListener { generateText() }
            btnCopy.setOnClickListener { copyToClipboard() }
            btnShare.setOnClickListener { shareFile() }
            btnDownload.setOnClickListener { downloadFile() }
        }
    }

    private fun generateText() {
        binding.apply {
            val lengthStr = etTextLength.text.toString()
            if (lengthStr.isEmpty()) {
                showError("Please enter text length")
                return
            }

            val length = lengthStr.toIntOrNull() ?: 0
            if (length < 1 || length > 5_000_000) {  // 5MB (approximately)
                showError("Length must be between 1 and 5,000,000 characters")
                return
            }

            // Generate text by selecting random words until we reach or exceed the desired length
            val generatedText = buildString {
                while (length > this.length) {
                    append(loremIpsum.random())
                    if (length > this.length) append(" ")
                }
            }.take(length)

            // Show/hide cards based on text length
            if (length > 1000) {
                cardResult.visibility = View.GONE
                cardDownload.visibility = View.VISIBLE
            } else {
                cardResult.visibility = View.VISIBLE
                cardDownload.visibility = View.VISIBLE
                tvGeneratedText.text = generatedText
                btnCopy.visibility = View.VISIBLE
            }

            // Always save to file
            saveToFile(generatedText)
        }
    }

    private fun saveToFile(text: String) {
        try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "lorem_${timestamp}.txt"
            val downloadsDir = requireContext().getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: requireContext().filesDir
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val file = File(downloadsDir, fileName)
            
            FileWriter(file).use { writer ->
                writer.write(text)
            }
            
            generatedFile = file
            binding.apply {
                tvFilePath.text = "File: ${file.name}\nSize: ${getFileSize(file)}\nLocation: ${file.parent}"
            }
        } catch (e: Exception) {
            showError("Failed to save file: ${e.message}")
        }
    }

    private fun getFileSize(file: File): String {
        val bytes = file.length()
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "%.1f KB".format(bytes / 1024.0)
            else -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
        }
    }

    private fun shareFile() {
        generatedFile?.let { file ->
            try {
                val uri = FileProvider.getUriForFile(
                    requireContext(),
                    "${requireContext().packageName}.provider",
                    file
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, "Share text file"))
            } catch (e: Exception) {
                showError("Failed to share file: ${e.message}")
            }
        }
    }

    private fun downloadFile() {
        generatedFile?.let {
            showMessage("File saved to: ${it.absolutePath}")
        }
    }

    private fun copyToClipboard() {
        val text = binding.tvGeneratedText.text.toString()
        if (text.isNotEmpty()) {
            val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Generated Text", text)
            clipboard.setPrimaryClip(clip)
            showMessage("Text copied to clipboard")
        }
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(requireContext().getColor(android.R.color.holo_red_dark))
            .setTextColor(requireContext().getColor(android.R.color.white))
            .show()
    }

    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 