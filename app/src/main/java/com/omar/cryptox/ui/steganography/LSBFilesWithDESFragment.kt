package com.omar.cryptox.ui.steganography

import android.content.ContentValues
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
import com.omar.cryptox.databinding.FragmentLsbFilesWithDesBinding
import com.omar.cryptox.utils.DESHandler
import java.io.*

import kotlin.math.ln
import kotlin.math.pow


class LSBFilesWithDESFragment : Fragment() {
    private var _binding: FragmentLsbFilesWithDesBinding? = null
    private val binding get() = _binding!!
    private var hideImageBitmap: Bitmap? = null
    private var extractImageBitmap: Bitmap? = null
    private var selectedFileUri: Uri? = null
    private var selectedFileName: String? = null
    private var selectedFileSize: Long = 0
    private var selectedFileType: String? = null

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

    private val pickFileLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            selectedFileUri = it
            updateFileDetails(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLsbFilesWithDesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        binding.cardHideSection.visibility = View.VISIBLE
        binding.cardExtractSection.visibility = View.GONE
        binding.layoutResultButtons.visibility = View.GONE
        binding.layoutFileDetails.visibility = View.GONE
        binding.layoutExtractedFileDetails.visibility = View.GONE
    }

    private fun setupListeners() {
        with(binding) {
            toggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
                if (isChecked) {
                    when (checkedId) {
                        R.id.btnHideMode -> {
                            cardHideSection.visibility = View.VISIBLE
                            cardExtractSection.visibility = View.GONE
                        }
                        R.id.btnExtractMode -> {
                            cardHideSection.visibility = View.GONE
                            cardExtractSection.visibility = View.VISIBLE
                        }
                    }
                }
            }

            btnUploadImage.setOnClickListener { pickImageForHiding() }
            btnSelectFile.setOnClickListener { pickFile() }
            btnHideFile.setOnClickListener { hideFile() }
            btnSave.setOnClickListener { saveImage() }
            btnShare.setOnClickListener { shareImage() }
            btnUploadImageExtract.setOnClickListener { pickImageForExtracting() }
            btnExtractFile.setOnClickListener { extractFile() }
            btnDownloadFile.setOnClickListener { downloadExtractedFile() }
            btnPsnrInfo.setOnClickListener { showPsnrInfoDialog() }
            btnGenerateKey.setOnClickListener { generateKey() }
            btnImageInfo.setOnClickListener { showImageInfoDialog() }
        }
    }

    private fun generateKey() {
        val chars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        val key = (1..8).map { chars.random() }.joinToString("")
        binding.etKey.setText(key)
        showMessage(getString(R.string.des_success_key_generated))
    }

    private fun pickImageForHiding() {
        pickImageHideLauncher.launch("image/*")
    }

    private fun pickImageForExtracting() {
        pickImageExtractLauncher.launch("image/*")
    }

    private fun pickFile() {
        pickFileLauncher.launch("*/*")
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

    private fun updateFileDetails(uri: Uri) {
        try {
            val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
                    val sizeIndex = it.getColumnIndex(MediaStore.MediaColumns.SIZE)
                    val mimeIndex = it.getColumnIndex(MediaStore.MediaColumns.MIME_TYPE)

                    selectedFileName = if (nameIndex != -1) it.getString(nameIndex) else "Unknown"
                    selectedFileSize = if (sizeIndex != -1) it.getLong(sizeIndex) else 0
                    selectedFileType = if (mimeIndex != -1) it.getString(mimeIndex) else "Unknown"

                    binding.layoutFileDetails.visibility = View.VISIBLE
                    binding.tvFileName.text = getString(R.string.selected_file, selectedFileName)
                    binding.tvFileSize.text = getString(R.string.file_size, formatFileSize(selectedFileSize))
                    binding.tvFileType.text = getString(R.string.file_type, selectedFileType)
                }
            }
        } catch (e: Exception) {
            showError("Error reading file details: ${e.message}")
        }
    }

    private fun formatFileSize(size: Long): String {
        val units = arrayOf("B", "KB", "MB", "GB")
        var fileSize = size.toFloat()
        var unitIndex = 0
        while (fileSize > 1024 && unitIndex < units.size - 1) {
            fileSize /= 1024
            unitIndex++
        }
        return String.format("%.2f %s", fileSize, units[unitIndex])
    }

    private fun hideFile() {
        val bitmap = hideImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }

        val fileUri = selectedFileUri ?: run {
            showError(getString(R.string.error_no_file))
            return
        }

        val key = binding.etKey.text?.toString() ?: run {
            showError(getString(R.string.des_error_key_length))
            return
        }

        if (key.length != 8) {
            showError(getString(R.string.des_error_key_length))
            return
        }

        try {
            // Read file bytes
            val fileBytes = requireContext().contentResolver.openInputStream(fileUri)?.use { it.readBytes() }
                ?: throw IOException("Failed to read file")

            // Check if file is too large (accounting for encryption overhead)
            val maxBytes = calculateMaxTextLength(8)
            if (fileBytes.size > maxBytes - 2048) { // Reserve 2KB for metadata and encryption overhead
                showError(getString(R.string.error_file_too_large))
                return
            }

            // Create metadata with exact file size and encryption flag
            val metadata = buildString {
                append(fileBytes.size.toString()) // Original file size before encryption
                append("|")
                append(selectedFileName ?: "unknown")
                append("|")
                append(selectedFileType ?: "application/octet-stream")
                append("|")
                append("DES") // Add encryption flag
            }
            
            val metadataBytes = metadata.toByteArray()

            // Encrypt the file bytes using DES
            val encryptedBytes = DESHandler.encrypt(fileBytes, key.toByteArray())
            
            // Format: [metadata_length (8 bytes)][metadata][encrypted_content]
            val metadataLengthBytes = metadataBytes.size.toString().padStart(8, '0').toByteArray()
            val allBytes = ByteArray(metadataLengthBytes.size + metadataBytes.size + encryptedBytes.size).apply {
                metadataLengthBytes.copyInto(this, 0)
                metadataBytes.copyInto(this, metadataLengthBytes.size)
                encryptedBytes.copyInto(this, metadataLengthBytes.size + metadataBytes.size)
            }

            // Hide the bytes in the image
            val (resultBitmap, psnr) = LSBEncoder.encode(bitmap, allBytes)
            hideImageBitmap = resultBitmap
            binding.ivPreviewHide.setImageBitmap(resultBitmap)
            binding.layoutResultButtons.visibility = View.VISIBLE
            
            // Show PSNR value
            binding.tvImageQuality.visibility = View.VISIBLE
            binding.layoutPsnr.visibility = View.VISIBLE
            binding.tvPsnrValue.text = getString(R.string.psnr_value, psnr)
            
            showMessage(getString(R.string.file_hidden))
        } catch (e: Exception) {
            binding.layoutResultButtons.visibility = View.GONE
            binding.tvImageQuality.visibility = View.GONE
            binding.layoutPsnr.visibility = View.GONE
            showError(e.message ?: getString(R.string.error_processing))
        }
    }

    private fun extractFile() {
        val bitmap = extractImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }

        val key = binding.etKey.text?.toString() ?: run {
            showError(getString(R.string.des_error_key_length))
            return
        }

        if (key.length != 8) {
            showError(getString(R.string.des_error_key_length))
            return
        }

        try {
            // Extract all bytes from image
            val extractedBytes = LSBEncoder.decode(bitmap)

            // First 8 bytes contain the metadata length
            val metadataLength = String(extractedBytes.take(8).toByteArray()).toInt()
            if (metadataLength <= 0 || metadataLength > extractedBytes.size - 8) {
                throw IOException("Invalid metadata length - the image may not contain any hidden data")
            }
            
            // Next bytes are metadata
            val metadataBytes = extractedBytes.slice(8 until (8 + metadataLength)).toByteArray()
            val metadata = String(metadataBytes)
            val metadataParts = metadata.split("|")
            if (metadataParts.size != 4) { // Now expecting 4 parts including encryption flag
                throw IOException("Invalid metadata format - the image may not contain a valid hidden file")
            }
            
            val (fileSizeStr, fileName, fileType, encryptionType) = metadataParts
            if (encryptionType != "DES") {
                throw IOException("Invalid encryption type - this file was not encrypted with DES")
            }

            val originalFileSize = fileSizeStr.toInt()
            
            // Validate file size
            if (originalFileSize <= 0) {
                throw IOException("Invalid file size in metadata")
            }
            
            // Get encrypted bytes
            val encryptedBytes = extractedBytes.slice((8 + metadataLength) until extractedBytes.size).toByteArray()
            
            try {
                // Decrypt the file content
                val decryptedBytes = DESHandler.decrypt(encryptedBytes, key.toByteArray())
                
                // Verify decrypted size matches original
                if (decryptedBytes.size != originalFileSize) {
                    throw IOException("Decrypted file size mismatch: expected $originalFileSize but got ${decryptedBytes.size}")
                }

                // Update UI
                binding.layoutExtractedFileDetails.visibility = View.VISIBLE
                binding.tvExtractedFileName.text = getString(R.string.selected_file, fileName)
                binding.tvExtractedFileSize.text = getString(R.string.file_size, formatFileSize(originalFileSize.toLong()))

                // Store extracted data for download
                selectedFileName = fileName
                selectedFileSize = originalFileSize.toLong()
                selectedFileType = fileType
                selectedFileUri = saveToCache(decryptedBytes, fileName)

                showMessage(getString(R.string.file_extracted))
            } catch (e: IllegalArgumentException) {
                // Handle specific DES decryption errors
                throw IOException(e.message ?: "Failed to decrypt file")
            } catch (e: Exception) {
                throw IOException("Failed to decrypt file: ${e.message}")
            }
        } catch (e: Exception) {
            binding.layoutExtractedFileDetails.visibility = View.GONE
            showError(e.message ?: getString(R.string.error_invalid_image))
        }
    }

    private fun saveToCache(bytes: ByteArray, fileName: String): Uri {
        try {
            // Create a unique file name to avoid conflicts
            val uniqueFileName = "${System.currentTimeMillis()}_$fileName"
            val file = File(requireContext().cacheDir, uniqueFileName)
            
            // Write the bytes to the file
            FileOutputStream(file).use { it.write(bytes) }
            
            // Get content URI using FileProvider
            return FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            throw IOException("Failed to save file to cache: ${e.message}")
        }
    }

    private fun downloadExtractedFile() {
        try {
            val uri = selectedFileUri ?: throw IOException("No file URI available")
            val fileName = selectedFileName ?: throw IOException("No file name available")
            val mimeType = selectedFileType ?: "*/*"

            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val resolver = requireContext().contentResolver
            val downloadUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Failed to create MediaStore entry")

            resolver.openOutputStream(downloadUri)?.use { outputStream ->
                resolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.copyTo(outputStream)
                } ?: throw IOException("Failed to open input stream")
            } ?: throw IOException("Failed to open output stream")

            showMessage(getString(R.string.file_saved))
        } catch (e: Exception) {
            showError("Failed to save file: ${e.message}")
        }
    }

    private fun saveImage() {
        val bitmap = hideImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }
        
        try {
            val filename = "LSB_Files_DES_${System.currentTimeMillis()}.png"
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
        return (bitmap.width * bitmap.height * 3 * lsbBits) / 8
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 