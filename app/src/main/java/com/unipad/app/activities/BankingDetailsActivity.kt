package com.unipad.app.activities

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.unipad.app.R
import com.unipad.app.dao.BankingDetails
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.ActivityBankingDetailsBinding
import kotlinx.coroutines.launch

class BankingDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBankingDetailsBinding
    private lateinit var sharedPreferences: SharedPreferences
    private var userId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBankingDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        userId = sharedPreferences.getInt("userId", 0)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Banking Details"

        loadBankingDetails()
        setupClickListeners()
        setupTabSwitching()
    }

    private fun setupTabSwitching() {
        // Initially select card details
        selectCardDetailsTab()

        binding.btnCardDetails.setOnClickListener {
            selectCardDetailsTab()
        }

        binding.btnBankDetails.setOnClickListener {
            selectBankDetailsTab()
        }
    }

    private fun selectCardDetailsTab() {
        // Update tab colors
        binding.btnCardDetails.setTextColor(ContextCompat.getColor(this, R.color.purple_500))
        binding.btnBankDetails.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))

        // Show/hide layouts
        binding.layoutCardDetails.visibility = View.VISIBLE
        binding.layoutBankDetails.visibility = View.GONE
    }

    private fun selectBankDetailsTab() {
        // Update tab colors
        binding.btnCardDetails.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
        binding.btnBankDetails.setTextColor(ContextCompat.getColor(this, R.color.purple_500))

        // Show/hide layouts
        binding.layoutCardDetails.visibility = View.GONE
        binding.layoutBankDetails.visibility = View.VISIBLE
    }

    private fun loadBankingDetails() {
        lifecycleScope.launch {
            val userDao = AppDatabase.getDatabase(this@BankingDetailsActivity).userDao()
            val bankingDetails = userDao.getBankingDetails(userId)

            bankingDetails?.let {
                // Load card details
                binding.etCardNumber.setText(it.cardNumber?.let { card ->
                    if (card.contains("*")) card else ""
                } ?: "")
                binding.etCardExpiry.setText(it.cardExpiry ?: "")
                binding.etCardHolderName.setText(it.cardHolderName ?: "")

                // Load bank details
                binding.etBankName.setText(it.bankName ?: "")
                binding.etAccountNumber.setText(it.accountNumber ?: "")

                // Get user for account holder name
                val user = userDao.getUserById(userId)
                binding.etAccountHolderName.setText(user?.fullName ?: "")
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnSaveCard.setOnClickListener {
            saveCardDetails()
        }

        binding.btnSaveBank.setOnClickListener {
            saveBankDetails()
        }
    }

    private fun saveCardDetails() {
        val cardNumber = binding.etCardNumber.text.toString().trim()
        val cardExpiry = binding.etCardExpiry.text.toString().trim()
        val cardCvv = binding.etCardCvv.text.toString().trim()
        val cardHolderName = binding.etCardHolderName.text.toString().trim()

        if (cardNumber.isEmpty() || cardExpiry.isEmpty() || cardCvv.isEmpty() || cardHolderName.isEmpty()) {
            Toast.makeText(this, "Please fill all card details", Toast.LENGTH_SHORT).show()
            return
        }

        if (cardNumber.length < 15) {
            Toast.makeText(this, "Please enter a valid card number", Toast.LENGTH_SHORT).show()
            return
        }

        if (!cardExpiry.matches(Regex("^(0[1-9]|1[0-2])/([0-9]{2})$"))) {
            Toast.makeText(this, "Please enter valid expiry date (MM/YY)", Toast.LENGTH_SHORT).show()
            return
        }

        if (cardCvv.length < 3) {
            Toast.makeText(this, "Please enter a valid CVV", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val userDao = AppDatabase.getDatabase(this@BankingDetailsActivity).userDao()

                // Get existing bank details to preserve them
                val existingDetails = userDao.getBankingDetails(userId)

                userDao.updateBankingDetails(
                    userId = userId,
                    cardNumber = maskCardNumber(cardNumber),
                    cardExpiry = cardExpiry,
                    cardCvv = "***",
                    cardHolderName = cardHolderName,
                    bankName = existingDetails?.bankName,
                    accountNumber = existingDetails?.accountNumber
                )

                Toast.makeText(this@BankingDetailsActivity, "Card details saved successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@BankingDetailsActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveBankDetails() {
        val bankName = binding.etBankName.text.toString().trim()
        val accountNumber = binding.etAccountNumber.text.toString().trim()
        val accountHolderName = binding.etAccountHolderName.text.toString().trim()

        if (bankName.isEmpty() || accountNumber.isEmpty() || accountHolderName.isEmpty()) {
            Toast.makeText(this, "Please fill all bank details", Toast.LENGTH_SHORT).show()
            return
        }

        if (accountNumber.length < 10) {
            Toast.makeText(this, "Please enter a valid account number", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val userDao = AppDatabase.getDatabase(this@BankingDetailsActivity).userDao()

                // Get existing card details to preserve them
                val existingDetails = userDao.getBankingDetails(userId)

                userDao.updateBankingDetails(
                    userId = userId,
                    cardNumber = existingDetails?.cardNumber,
                    cardExpiry = existingDetails?.cardExpiry,
                    cardCvv = existingDetails?.cardNumber?.let { "***" },
                    cardHolderName = existingDetails?.cardHolderName,
                    bankName = bankName,
                    accountNumber = accountNumber
                )

                Toast.makeText(this@BankingDetailsActivity, "Bank details saved successfully!", Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@BankingDetailsActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun maskCardNumber(cardNumber: String): String {
        return if (cardNumber.length > 4) {
            "**** **** **** ${cardNumber.takeLast(4)}"
        } else {
            cardNumber
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}