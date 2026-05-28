package com.unipad.app.activities

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.unipad.app.R
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.ActivityAddListingBinding
import com.unipad.app.entities.Listing
import kotlinx.coroutines.launch

class EditListingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddListingBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var listingId: Int = 0
    private lateinit var listing: Listing
    private val propertyTypes = arrayOf("Single Room", "Studio", "1 Bedroom", "2 Bedroom", "3 Bedroom", "Apartment", "Townhouse")
    private val imageUris = mutableListOf<Uri>()
    private val imageViews = mutableListOf<ImageView>()
    private var existingImageUrls = mutableListOf<String>()

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddListingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        listingId = intent.getIntExtra("listing_id", 0)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Edit Listing"

        setupSpinner()
        setupImagePicker()
        loadListing()
        setupClickListeners()
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, propertyTypes)
        binding.etType.setAdapter(adapter)
    }

    private fun setupImagePicker() {
        binding.btnAddImage.setOnClickListener {
            checkPermissionAndPickImage()
        }
    }

    private fun checkPermissionAndPickImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
                    PERMISSION_REQUEST_CODE
                )
            } else {
                openImagePicker()
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                    PERMISSION_REQUEST_CODE
                )
            } else {
                openImagePicker()
            }
        }
    }

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            if (data?.data != null) {
                val imageUri = data.data!!
                imageUris.add(imageUri)
                addImagePreview(imageUri)
            } else if (data?.clipData != null) {
                val clipData = data.clipData!!
                for (i in 0 until clipData.itemCount) {
                    val imageUri = clipData.getItemAt(i).uri
                    imageUris.add(imageUri)
                    addImagePreview(imageUri)
                }
            }
            updateImageCountText()
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        imagePickerLauncher.launch(intent)
    }

    private fun addImagePreview(imageUri: Uri) {
        val imageView = ImageView(this)
        val params = LinearLayout.LayoutParams(
            120,
            120
        ).apply {
            marginEnd = 16
            bottomMargin = 16
        }
        imageView.layoutParams = params
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP

        Glide.with(this)
            .load(imageUri)
            .centerCrop()
            .into(imageView)

        imageView.setOnLongClickListener {
            showRemoveImageDialog(imageView, imageUri)
            true
        }

        binding.imagesContainer.addView(imageView)
        imageViews.add(imageView)
    }

    private fun addExistingImagePreview(imageUrl: String) {
        val imageView = ImageView(this)
        val params = LinearLayout.LayoutParams(
            120,
            120
        ).apply {
            marginEnd = 16
            bottomMargin = 16
        }
        imageView.layoutParams = params
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP

        Glide.with(this)
            .load(imageUrl)
            .centerCrop()
            .into(imageView)

        imageView.setOnLongClickListener {
            showRemoveExistingImageDialog(imageView, imageUrl)
            true
        }

        binding.imagesContainer.addView(imageView)
        imageViews.add(imageView)
    }

    private fun showRemoveImageDialog(imageView: ImageView, imageUri: Uri) {
        AlertDialog.Builder(this)
            .setTitle("Remove Image")
            .setMessage("Do you want to remove this image?")
            .setPositiveButton("Remove") { _, _ ->
                binding.imagesContainer.removeView(imageView)
                imageUris.remove(imageUri)
                imageViews.remove(imageView)
                updateImageCountText()
                Toast.makeText(this, "Image removed", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showRemoveExistingImageDialog(imageView: ImageView, imageUrl: String) {
        AlertDialog.Builder(this)
            .setTitle("Remove Image")
            .setMessage("Do you want to remove this image?")
            .setPositiveButton("Remove") { _, _ ->
                binding.imagesContainer.removeView(imageView)
                existingImageUrls.remove(imageUrl)
                imageViews.remove(imageView)
                updateImageCountText()
                Toast.makeText(this, "Image removed", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateImageCountText() {
        val totalImages = existingImageUrls.size + imageUris.size
        binding.tvImageCount.text = "$totalImages image(s) selected"
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImagePicker()
            } else {
                Toast.makeText(this, "Permission denied. Cannot select images.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadListing() {
        lifecycleScope.launch {
            val listingDao = AppDatabase.getDatabase(this@EditListingActivity).listingDao()
            listing = listingDao.getListingById(listingId) ?: return@launch

            binding.etTitle.setText(listing.title)
            binding.etLocation.setText(listing.location)
            binding.etPrice.setText(listing.price.toString())
            binding.etDeposit.setText(listing.deposit.toString())
            binding.etType.setText(listing.type)
            binding.etBedrooms.setText(listing.bedrooms.toString())
            binding.etBathrooms.setText(listing.bathrooms.toString())
            binding.etSize.setText(listing.size.toString())
            binding.etAmenities.setText(listing.amenities)
            binding.etAvailableDate.setText(listing.availableDate)
            binding.etDescription.setText(listing.description)

            // Load existing images
            existingImageUrls.addAll(listing.imageUrls)
            for (imageUrl in existingImageUrls) {
                addExistingImagePreview(imageUrl)
            }
            updateImageCountText()
        }
    }

    private fun setupClickListeners() {
        binding.btnSubmit.text = "Update Listing"
        binding.btnSubmit.setOnClickListener {
            updateListing()
        }
    }

    private fun updateListing() {
        lifecycleScope.launch {
            try {
                // Combine existing image URLs with new image URIs (convert URIs to strings)
                val allImageUrls = existingImageUrls.toMutableList()
                allImageUrls.addAll(imageUris.map { it.toString() })

                val updatedListing = listing.copy(
                    title = binding.etTitle.text.toString(),
                    location = binding.etLocation.text.toString(),
                    price = binding.etPrice.text.toString().toDouble(),
                    deposit = binding.etDeposit.text.toString().toDouble(),
                    type = binding.etType.text.toString(),
                    bedrooms = binding.etBedrooms.text.toString().toInt(),
                    bathrooms = binding.etBathrooms.text.toString().toInt(),
                    size = binding.etSize.text.toString().toInt(),
                    amenities = binding.etAmenities.text.toString(),
                    availableDate = binding.etAvailableDate.text.toString(),
                    description = binding.etDescription.text.toString(),
                    imageUrls = allImageUrls
                )

                val listingDao = AppDatabase.getDatabase(this@EditListingActivity).listingDao()
                listingDao.updateListing(updatedListing)

                Toast.makeText(this@EditListingActivity, "Listing updated with ${allImageUrls.size} images!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@EditListingActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}