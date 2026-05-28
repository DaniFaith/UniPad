package com.unipad.app.activities

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.unipad.app.R
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.ActivityAddListingBinding
import com.unipad.app.entities.Listing
import kotlinx.coroutines.launch

class AddListingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddListingBinding
    private lateinit var sharedPreferences: SharedPreferences
    private val propertyTypes = arrayOf("Single Room", "Studio", "1 Bedroom", "2 Bedroom", "3 Bedroom", "Apartment", "Townhouse")
    private val imageUris = mutableListOf<Uri>()
    private val imageViews = mutableListOf<ImageView>()

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddListingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)

        setupSpinner()
        setupClickListeners()
        setupImagePicker()

        // Debug - show current landlord ID
        val landlordId = sharedPreferences.getInt("userId", 0)
        val landlordEmail = sharedPreferences.getString("userEmail", "")
        Log.d("AddListing", "Current landlord ID: $landlordId, Email: $landlordEmail")
        Toast.makeText(this, "Adding listing as Landlord ID: $landlordId", Toast.LENGTH_LONG).show()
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

    private fun updateImageCountText() {
        binding.tvImageCount.text = "${imageUris.size} image(s) selected"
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

    private fun setupClickListeners() {
        binding.btnSubmit.setOnClickListener {
            submitListing()
        }
    }

    private fun submitListing() {
        val title = binding.etTitle.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val price = binding.etPrice.text.toString().toDoubleOrNull()
        val deposit = binding.etDeposit.text.toString().toDoubleOrNull()
        val type = binding.etType.text.toString()
        val bedrooms = binding.etBedrooms.text.toString().toIntOrNull() ?: 1
        val bathrooms = binding.etBathrooms.text.toString().toIntOrNull() ?: 1
        val size = binding.etSize.text.toString().toIntOrNull() ?: 50
        val amenities = binding.etAmenities.text.toString()
        val availableDate = binding.etAvailableDate.text.toString()
        val description = binding.etDescription.text.toString()

        // IMPORTANT: Get the current logged-in landlord's ID
        val landlordId = sharedPreferences.getInt("userId", 0)
        val landlordEmail = sharedPreferences.getString("userEmail", "")

        Log.d("AddListing", "=== SUBMITTING LISTING ===")
        Log.d("AddListing", "Landlord ID from SharedPreferences: $landlordId")
        Log.d("AddListing", "Landlord Email: $landlordEmail")

        if (title.isEmpty() || location.isEmpty() || price == null || deposit == null || type.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (landlordId == 0) {
            Toast.makeText(this, "Error: Not logged in as landlord. Please logout and login again.", Toast.LENGTH_LONG).show()
            return
        }

        if (imageUris.isEmpty()) {
            Toast.makeText(this, "Please add at least one image", Toast.LENGTH_SHORT).show()
            return
        }

        // Convert URIs to string URLs
        val imageUrlStrings = imageUris.map { it.toString() }

        val listing = Listing(
            title = title,
            location = location,
            price = price,
            type = type,
            amenities = amenities,
            availableDate = availableDate,
            deposit = deposit,
            imageUrls = imageUrlStrings,
            landlordId = landlordId,  // This MUST be the logged-in landlord's ID
            description = description,
            bedrooms = bedrooms,
            bathrooms = bathrooms,
            size = size,
            reserved = false,
            reservedBy = null,
            reservedDate = null
        )

        lifecycleScope.launch {
            try {
                val listingDao = AppDatabase.getDatabase(this@AddListingActivity).listingDao()
                val newId = listingDao.insertListing(listing)

                Log.d("AddListing", "Listing inserted successfully!")
                Log.d("AddListing", "New Listing ID: $newId")
                Log.d("AddListing", "LandlordId in listing: ${listing.landlordId}")

                Toast.makeText(this@AddListingActivity, "✓ Listing added successfully with ${imageUris.size} images!", Toast.LENGTH_LONG).show()

                // Force a small delay before finishing to ensure database write completes
                kotlinx.coroutines.delay(500)
                finish()
            } catch (e: Exception) {
                Log.e("AddListing", "Error: ${e.message}", e)
                Toast.makeText(this@AddListingActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}