package com.omar.cryptox.ui.steganography

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentLsbSteganographyBinding
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class LSBSteganographyFragment : Fragment() {
    private var _binding: FragmentLsbSteganographyBinding? = null
    private val binding get() = _binding!!

    private var currentPhotoPath: String? = null
    private var hideImageBitmap: Bitmap? = null
    private var extractImageBitmap: Bitmap? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.all { it.value }) {
            // All permissions granted
            showMessage(getString(R.string.success_permissions_granted))
        } else {
            showError(getString(R.string.error_permissions))
        }
    }

    private val takePhotoLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoPath?.let { path ->
                hideImageBitmap = BitmapFactory.decodeFile(path)
                binding.ivPreviewHide.setImageBitmap(hideImageBitmap)
            }
        }
    }

    private val pickImageHideLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                hideImageBitmap = loadBitmapFromUri(uri)
                binding.ivPreviewHide.setImageBitmap(hideImageBitmap)
            }
        }
    }

    private val pickImageExtractLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                extractImageBitmap = loadBitmapFromUri(uri)
                binding.ivPreviewExtract.setImageBitmap(extractImageBitmap)
            }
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
        checkPermissions()
    }

    private fun setupListeners() {
        with(binding) {
            btnUploadImageHide.setOnClickListener { pickImageForHiding() }
            btnTakePhotoHide.setOnClickListener { takePhoto() }
            btnHideData.setOnClickListener { hideData() }
            btnSave.setOnClickListener { saveImage() }
            btnShare.setOnClickListener { shareImage() }
            btnUploadImageExtract.setOnClickListener { pickImageForExtracting() }
            btnExtractData.setOnClickListener { extractData() }
        }
    }

    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )

        if (permissions.any { permission ->
            ContextCompat.checkSelfPermission(
                requireContext(),
                permission
            ) != PackageManager.PERMISSION_GRANTED
        }) {
            requestPermissionLauncher.launch(permissions)
        }
    }

    private fun pickImageForHiding() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageHideLauncher.launch(intent)
    }

    private fun pickImageForExtracting() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageExtractLauncher.launch(intent)
    }

    private fun takePhoto() {
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { intent ->
            intent.resolveActivity(requireActivity().packageManager)?.also {
                val photoFile = createImageFile()
                photoFile?.also {
                    val photoURI: Uri = FileProvider.getUriForFile(
                        requireContext(),
                        "com.omar.cryptox.fileprovider",
                        it
                    )
                    intent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                    takePhotoLauncher.launch(intent)
                }
            }
        }
    }

    private fun createImageFile(): File? {
        return try {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val storageDir = requireContext().getExternalFilesDir(null)
            File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir).apply {
                currentPhotoPath = absolutePath
            }
        } catch (e: Exception) {
            showError("Error creating image file")
            null
        }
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

        try {
            val resultBitmap = LSBEncoder.encode(bitmap, text)
            hideImageBitmap = resultBitmap
            binding.ivPreviewHide.setImageBitmap(resultBitmap)
            binding.layoutResultButtons.visibility = View.VISIBLE
            showMessage(getString(R.string.success_data_hidden))
        } catch (e: Exception) {
            showError(e.message ?: getString(R.string.error_image_too_small))
        }
    }

    private fun extractData() {
        val bitmap = extractImageBitmap ?: run {
            showError(getString(R.string.error_no_image))
            return
        }

        try {
            val extractedText = LSBEncoder.decode(bitmap)
            binding.etExtractedText.setText(extractedText)
            showMessage(getString(R.string.success_data_extracted))
        } catch (e: Exception) {
            showError(e.message ?: getString(R.string.error_invalid_image))
        }
    }

    private fun saveImage() {
        val bitmap = hideImageBitmap ?: run {
            showError("No image to save")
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
            showError("No image to share")
            return
        }
        
        try {
            // Create directory if it doesn't exist
            val cachePath = File(requireContext().cacheDir, "shared_images").apply {
                mkdirs()
            }
            
            // Create temporary file
            val file = File(cachePath, "shared_image_${System.currentTimeMillis()}.png")
            
            // Save bitmap to file
            FileOutputStream(file).use { outputStream ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)) {
                    throw IOException("Failed to save bitmap")
                }
            }

            // Get content URI using FileProvider
            val contentUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )

            // Create and start share intent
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 