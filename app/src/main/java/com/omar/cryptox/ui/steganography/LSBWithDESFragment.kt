package com.omar.cryptox.ui.steganography

import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.omar.cryptox.R
import com.omar.cryptox.databinding.FragmentLsbWithDesBinding
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import android.util.Base64

class LSBWithDESFragment : Fragment() {
    private var _binding: FragmentLsbWithDesBinding? = null
    private val binding get() = _binding!!
    private var hideImageBitmap: Bitmap? = null
    private var extractImageBitmap: Bitmap? = null

    private val pickImageHideLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            hideImageBitmap = loadBitmapFromUri(it)
            binding.ivPreviewHide.setImageBitmap(hideImageBitmap)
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
        _binding = FragmentLsbWithDesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        binding.layoutResultButtons.visibility = View.GONE
    }

    private fun setupListeners() {
        with(binding) {
            btnUploadImage.setOnClickListener { pickImageForHiding() }
            btnHideData.setOnClickListener { hideData() }
            btnSave.setOnClickListener { saveImage() }
            btnShare.setOnClickListener { shareImage() }
            btnUploadImageExtract.setOnClickListener { pickImageForExtracting() }
            btnExtractData.setOnClickListener { extractData() }
            btnPsnrInfo.setOnClickListener { showPsnrInfoDialog() }
            btnGenerateKey.setOnClickListener { generateKey() }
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

    private fun generateKey() {
        val chars = ('A'..'Z') + ('a'..'z') + ('0'..'9')
        val key = (1..8).map { chars.random() }.joinToString("")
        binding.etKey.setText(key)
        showMessage(getString(R.string.des_success_key_generated))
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

        val key = binding.etKey.text?.toString() ?: run {
            showError(getString(R.string.des_error_key_length))
            return
        }

        if (key.length != 8) {
            showError(getString(R.string.des_error_key_length))
            return
        }

        try {
            // First encrypt the text using DES
            val encryptedText = DESHandler.encrypt(text, key)
            
            // Then hide the encrypted text in the image
            val (resultBitmap, psnr) = LSBEncoder.encode(bitmap, encryptedText)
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

        val key = binding.etKey.text?.toString() ?: run {
            showError(getString(R.string.des_error_key_length))
            return
        }

        if (key.length != 8) {
            showError(getString(R.string.des_error_key_length))
            return
        }

        try {
            // First extract the encrypted text from the image
            val encryptedText = LSBEncoder.decode(bitmap)
            
            // Then decrypt the text using DES
            val decryptedText = DESHandler.decrypt(encryptedText, key)
            
            binding.etExtractedText.setText(decryptedText)
            showMessage(getString(R.string.success_data_extracted))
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
            val filename = "LSB_DES_${System.currentTimeMillis()}.png"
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
            .setTitle(getString(R.string.lsb_des_psnr_info))
            .setMessage(
                getString(R.string.lsb_des_psnr_definition) + "\n\n" +
                getString(R.string.lsb_des_psnr_calculation) + "\n\n" +
                getString(R.string.lsb_des_psnr_good_values)
            )
            .setPositiveButton("OK", null)
            .create()
        
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

object DESHandler {
    private const val ALGORITHM = "DES"
    private const val TRANSFORMATION = "DES/ECB/PKCS5Padding"

    fun encrypt(text: String, key: String): String {
        val keySpec = SecretKeySpec(key.toByteArray(), ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keySpec)
        val encrypted = cipher.doFinal(text.toByteArray())
        return Base64.encodeToString(encrypted, Base64.DEFAULT)
    }

    fun decrypt(encryptedText: String, key: String): String {
        val keySpec = SecretKeySpec(key.toByteArray(), ALGORITHM)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keySpec)
        val decrypted = cipher.doFinal(Base64.decode(encryptedText, Base64.DEFAULT))
        return String(decrypted)
    }
} 