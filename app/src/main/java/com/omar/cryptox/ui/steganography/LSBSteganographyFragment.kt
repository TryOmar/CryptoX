package com.omar.cryptox.ui.steganography

import android.content.ContentValues
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentLsbSteganographyBinding
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.ln
import kotlin.math.pow

class LSBSteganographyFragment : Fragment() {
    private var _binding: FragmentLsbSteganographyBinding? = null
    private val binding get() = _binding!!
    private var hideImageBitmap: Bitmap? = null
    private var extractImageBitmap: Bitmap? = null
    private var extractedFile: File? = null

    private val pickImageHideLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            hideImageBitmap = loadBitmapFromUri(it)
            binding.ivPreviewHide.setImageBitmap(hideImageBitmap)
            binding.layoutImageInfo.visibility = View.VISIBLE
        }
    }

    private val pickImageExtractLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            extractImageBitmap = loadBitmapFromUri(it)
            binding.ivPreviewExtract.setImageBitmap(extractImageBitmap)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLsbSteganographyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        setupInitialState()
    }

    private fun setupInitialState() {
        // Set initial visibility
        binding.layoutHideSection.visibility = View.VISIBLE
        binding.layoutExtractSection.visibility = View.GONE
        binding.layoutResultButtons.visibility = View.GONE
        
        // Ensure hide mode is selected by default
        binding.toggleGroup.check(R.id.btnHideMode)
    }

    private fun setupListeners() {
        with(binding) {
            // Add toggle group listener
            toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
                if (isChecked) {
                    when (checkedId) {
                        R.id.btnHideMode -> {
                            layoutHideSection.visibility = View.VISIBLE
                            layoutExtractSection.visibility = View.GONE
                            // Reset extract section when switching
                            etExtractedText.setText("")
                            ivPreviewExtract.setImageResource(R.drawable.image_placeholder_background)
                            extractImageBitmap = null
                        }
                        R.id.btnExtractMode -> {
                            layoutHideSection.visibility = View.GONE
                            layoutExtractSection.visibility = View.VISIBLE
                            // Reset hide section when switching
                            etHideText.setText("")
                            ivPreviewHide.setImageResource(R.drawable.image_placeholder_background)
                            hideImageBitmap = null
                            layoutResultButtons.visibility = View.GONE
                            layoutPsnr.visibility = View.GONE
                            tvImageQuality.visibility = View.GONE
                        }
                    }
                }
            }

            // Existing listeners
            btnUploadImage.setOnClickListener { pickImageForHiding() }
            btnHideData.setOnClickListener { hideData() }
            btnSave.setOnClickListener { saveImage() }
            btnShare.setOnClickListener { shareImage() }
            btnUploadImageExtract.setOnClickListener { pickImageForExtracting() }
            btnExtractData.setOnClickListener { extractData() }
            btnPsnrInfo.setOnClickListener { showPsnrInfoDialog() }
            btnImageInfo.setOnClickListener { showImageInfoDialog() }
            btnCopyExtracted.setOnClickListener { copyExtractedText() }
            btnSaveFile.setOnClickListener { saveExtractedFile() }
            btnShareFile.setOnClickListener { shareExtractedFile() }
        }
    }

    private fun pickImageForHiding() {
        pickImageHideLauncher.launch("image/*")
    }

    private fun pickImageForExtracting() {
        pickImageExtractLauncher.launch("image/*")
    }

    private fun loadBitmapFromUri(uri: Uri): Bitmap? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            showError(getString(R.string.error_invalid_image))
            null
        }
    }

    private fun hideData() {
        val bitmap = hideImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }

        val text = binding.etHideText.text?.toString() ?: run {
            showError(getString(R.string.error_no_text))
            return
        }

        val maxBytesAtFullCapacity = calculateMaxTextLength(8) // Calculate max capacity at 8 bits
        
        if (text.toByteArray().size > maxBytesAtFullCapacity) {
            showError("Text size (${formatSize(text.toByteArray().size.toLong())}) exceeds maximum image capacity (${formatSize(maxBytesAtFullCapacity.toLong())})")
            return
        }

        try {
            // Convert text to bytes and hide in image using selected LSB bits
            val (resultBitmap, psnr) = LSBEncoder.encode(bitmap, text.toByteArray())
            hideImageBitmap = resultBitmap
            binding.ivPreviewHide.setImageBitmap(resultBitmap)
            binding.layoutResultButtons.visibility = View.VISIBLE
            
            // Show PSNR value
            binding.tvImageQuality.visibility = View.VISIBLE
            binding.layoutPsnr.visibility = View.VISIBLE
            binding.tvPsnrValue.text = getString(R.string.psnr_value, psnr)
            
            showMessage(getString(R.string.success_data_hidden))
        } catch (e: Exception) {
            binding.layoutResultButtons.visibility = View.GONE
            binding.tvImageQuality.visibility = View.GONE
            binding.layoutPsnr.visibility = View.GONE
            showError(e.message ?: getString(R.string.error_processing))
        }
    }

    private fun extractData() {
        val bitmap = extractImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }

        try {
            // Extract bytes from image and convert to text
            val extractedBytes = LSBEncoder.decode(bitmap)
            val extractedText = String(extractedBytes)
            
            if (extractedText.length > 1000) {
                // Save large text as file
                val filename = "extracted_text_${System.currentTimeMillis()}.txt"
                val file = File(requireContext().cacheDir, filename)
                
                file.writeText(extractedText)
                extractedFile = file

                // Show file information
                binding.apply {
                    etExtractedText.setText("")  // Clear the text field
                    layoutFileInfo.visibility = View.VISIBLE
                    tvFileInfo.text = buildString {
                        appendLine("File: $filename")
                        appendLine("Size: ${formatSize(file.length())}")
                        appendLine("Location: ${file.parent}")
                    }
                    layoutFileActions.visibility = View.VISIBLE
                }
                showMessage(getString(R.string.text_saved_to_downloads, filename))
            } else {
                binding.apply {
                    etExtractedText.setText(extractedText)
                    layoutFileInfo.visibility = View.GONE
                    layoutFileActions.visibility = View.GONE
                }
                showMessage(getString(R.string.success_data_extracted))
            }
        } catch (e: Exception) {
            showError(e.message ?: getString(R.string.error_invalid_image))
        }
    }

    private fun saveImage() {
        val bitmap = hideImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }
        
        try {
            val filename = "LSB_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
            }

            val resolver = requireContext().contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Failed to create MediaStore entry")

            resolver.openOutputStream(uri)?.use { outputStream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                    throw IOException("Failed to save bitmap")
                }
            } ?: throw IOException("Failed to open output stream")

            showMessage(getString(R.string.success_image_saved))
        } catch (e: Exception) {
            showError("Failed to save image: ${e.message}")
        }
    }

    private fun shareImage() {
        val bitmap = hideImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }
        
        try {
            val cachePath = File(requireContext().cacheDir, "shared_images").apply {
                mkdirs()
            }
            
            val file = File(cachePath, "shared_image_${System.currentTimeMillis()}.png")
            
            FileOutputStream(file).use { outputStream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                    throw IOException("Failed to save bitmap")
                }
            }

            val contentUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Share Image"))
        } catch (e: Exception) {
            showError("Failed to share image: ${e.message}")
        }
    }

    private fun copyExtractedText() {
        val text = binding.etExtractedText.text?.toString()
        if (text.isNullOrEmpty()) {
            showError(getString(R.string.error_no_text_to_copy))
            return
        }
        
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Extracted Text", text)
        clipboard.setPrimaryClip(clip)
        showMessage(getString(R.string.text_copied))
    }

    private fun saveExtractedFile() {
        val file = extractedFile ?: return
        try {
            val filename = file.name
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = requireContext().contentResolver.insert(
                MediaStore.Files.getContentUri("external"),
                values
            ) ?: throw IOException("Failed to create file")

            requireContext().contentResolver.openOutputStream(uri)?.use { outputStream ->
                file.inputStream().use { input ->
                    input.copyTo(outputStream)
                }
            } ?: throw IOException("Failed to write to file")

            showMessage(getString(R.string.text_saved))
        } catch (e: Exception) {
            showError(getString(R.string.error_save_file, e.message))
        }
    }

    private fun shareExtractedFile() {
        val file = extractedFile ?: return
        try {
            val contentUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Share Text File"))
        } catch (e: Exception) {
            showError("Failed to share file: ${e.message}")
        }
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(resources.getColor(R.color.md_theme_light_error, null))
            .setTextColor(resources.getColor(R.color.white, null))
            .show()
    }

    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun showPsnrInfoDialog() {
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.psnr_info))
            .setMessage(
                getString(R.string.psnr_definition) + "\n\n" +
                getString(R.string.psnr_calculation) + "\n\n" +
                getString(R.string.psnr_good_values)
            )
            .setPositiveButton("OK", null)
            .create()
        
        dialog.show()
    }

    private fun showImageInfoDialog() {
        val bitmap = hideImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }

        val imageInfo = buildString {
            // Image Metadata
            appendLine(getString(R.string.image_dimensions, bitmap.width, bitmap.height))
            appendLine(getString(R.string.color_depth, "24-bit (RGB)"))
            appendLine(getString(R.string.file_format, "PNG"))
            
            val imageSizeBytes = bitmap.byteCount
            appendLine(getString(R.string.image_size, formatSize(imageSizeBytes.toLong())))
            appendLine() // Empty line for separation

            // LSB Capacity Information
            appendLine("LSB Capacity:")
            for (lsbBits in 1..8) {
                val maxBytes = calculateMaxTextLength(lsbBits)
                val formattedLength = formatNumber(maxBytes)
                val formattedSize = formatSize(maxBytes.toLong())
                appendLine(getString(R.string.lsb_capacity, lsbBits, formattedLength, formattedSize))
            }
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.image_info))
            .setMessage(imageInfo)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun formatSize(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val exp = (ln(bytes.toDouble()) / ln(1024.0)).toInt()
        val prefix = "KMGTPE"[exp - 1]
        return String.format("%.1f %sB", bytes / 1024.0.pow(exp.toDouble()), prefix)
    }

    private fun formatNumber(number: Int): String {
        return String.format("%,d", number)
    }

    private fun calculateMaxTextLength(lsbBits: Int): Int {
        val bitmap = hideImageBitmap ?: return 0
        return (bitmap.width * bitmap.height * 3 *  lsbBits) / 8
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 