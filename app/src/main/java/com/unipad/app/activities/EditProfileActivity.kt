package com.unipad.app.activities

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.unipad.app.R
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.ActivityEditProfileBinding
import com.unipad.app.repository.UserRepository
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var userRepository: UserRepository
    private var userId: Int = 0
    private var userRole: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        userId = sharedPreferences.getInt("userId", 0)
        userRole = sharedPreferences.getString("userRole", "") ?: ""

        val userDao = AppDatabase.getDatabase(this).userDao()
        userRepository = UserRepository(userDao)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Edit Profile"

        loadUserData()
        setupClickListeners()
    }

    private fun loadUserData() {
        lifecycleScope.launch {
            try {
                val user = userRepository.getUserById(userId)
                user?.let {
                    binding.etFullName.setText(it.fullName)
                    binding.etPhone.setText(it.phone)
                    binding.etEmail.setText(it.email)
                    binding.etEmail.isEnabled = false // Email cannot be changed

                    // Show bank details section only for students
                    if (userRole == "STUDENT") {
                        showBankDetailsSection(true)

                        // Load existing banking details
                        val userDao = AppDatabase.getDatabase(this@EditProfileActivity).userDao()
                        val bankingDetails = userDao.getBankingDetails(userId)
                        bankingDetails?.let {
                            binding.etCardNumber.setText(it.cardNumber ?: "")
                            binding.etCardExpiry.setText(it.cardExpiry ?: "")
                            binding.etCardHolderName.setText(it.cardHolderName ?: "")
                            binding.etBankName.setText(it.bankName ?: "")
                            binding.etAccountNumber.setText(it.accountNumber ?: "")
                        }
                    } else {
                        showBankDetailsSection(false)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditProfileActivity, "Error loading profile: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showBankDetailsSection(show: Boolean) {
        val visibility = if (show) View.VISIBLE else View.GONE
        binding.dividerBankDetails.visibility = visibility
        binding.tvBankDetailsTitle.visibility = visibility
        binding.tilCardNumber.visibility = visibility
        binding.llCardExpiryCvv.visibility = visibility
        binding.tilCardHolderName.visibility = visibility
        binding.tilBankName.visibility = visibility
        binding.tilAccountNumber.visibility = visibility
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            saveProfile()
        }
    }

    private fun saveProfile() {
        lifecycleScope.launch {
            try {
                val user = userRepository.getUserById(userId)
                user?.let {
                    val updatedUser = it.copy(
                        fullName = binding.etFullName.text.toString(),
                        phone = binding.etPhone.text.toString()
                    )
                    userRepository.updateUser(updatedUser)

                    // Save banking details only for students
                    if (userRole == "STUDENT") {
                        val cardNumber = binding.etCardNumber.text.toString().takeIf { it.isNotEmpty() }
                        val cardExpiry = binding.etCardExpiry.text.toString().takeIf { it.isNotEmpty() }
                        val cardCvv = "***" // CVV is not stored for security
                        val cardHolderName = binding.etCardHolderName.text.toString().takeIf { it.isNotEmpty() }
                        val bankName = binding.etBankName.text.toString().takeIf { it.isNotEmpty() }
                        val accountNumber = binding.etAccountNumber.text.toString().takeIf { it.isNotEmpty() }

                        val userDao = AppDatabase.getDatabase(this@EditProfileActivity).userDao()
                        userDao.updateBankingDetails(
                            userId = userId,
                            cardNumber = cardNumber,
                            cardExpiry = cardExpiry,
                            cardCvv = cardCvv,
                            cardHolderName = cardHolderName,
                            bankName = bankName,
                            accountNumber = accountNumber
                        )
                    }

                    // Update shared preferences with new name
                    sharedPreferences.edit().putString("userName", updatedUser.fullName).apply()

                    Toast.makeText(this@EditProfileActivity, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditProfileActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}