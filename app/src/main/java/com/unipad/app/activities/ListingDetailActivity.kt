package com.unipad.app.activities

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.google.android.material.tabs.TabLayoutMediator
import com.unipad.app.R
import com.unipad.app.adapters.ImagePagerAdapter
import com.unipad.app.dao.BankingDetails
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.ActivityListingDetailBinding
import com.unipad.app.entities.Payment
import com.unipad.app.entities.Reservation
import com.unipad.app.notifications.NotificationHelper
import com.unipad.app.repository.ListingRepository
import com.unipad.app.repository.PaymentRepository
import com.unipad.app.repository.ReservationRepository
import com.unipad.app.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class ListingDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListingDetailBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var listingRepository: ListingRepository
    private lateinit var reservationRepository: ReservationRepository
    private lateinit var paymentRepository: PaymentRepository
    private lateinit var userRepository: UserRepository
    private lateinit var notificationHelper: NotificationHelper

    private var listingId: Int = 0
    private var userId: Int = 0
    private var currentUserRole: String = ""
    private var currentListingTitle: String = ""
    private var currentListingPrice: Double = 0.0
    private var currentListingDeposit: Double = 0.0
    private var currentListingAvailableDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListingDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        userId = sharedPreferences.getInt("userId", 0)
        currentUserRole = sharedPreferences.getString("userRole", "") ?: ""
        listingId = intent.getIntExtra("listing_id", 0)

        notificationHelper = NotificationHelper(this)
        notificationHelper.createNotificationChannels()

        Log.d("ListingDetail", "UserId: $userId, ListingId: $listingId, Role: $currentUserRole")

        val listingDao = AppDatabase.getDatabase(this).listingDao()
        val reservationDao = AppDatabase.getDatabase(this).reservationDao()
        val paymentDao = AppDatabase.getDatabase(this).paymentDao()
        val userDao = AppDatabase.getDatabase(this).userDao()

        listingRepository = ListingRepository(listingDao)
        reservationRepository = ReservationRepository(reservationDao)
        paymentRepository = PaymentRepository(paymentDao)
        userRepository = UserRepository(userDao)

        loadListingDetails()
        setupClickListeners()
    }

    private fun loadListingDetails() {
        lifecycleScope.launch {
            val listing = listingRepository.getListingById(listingId)
            listing?.let {
                currentListingTitle = it.title
                currentListingPrice = it.price
                currentListingDeposit = it.deposit
                currentListingAvailableDate = it.availableDate

                binding.tvTitle.text = it.title
                binding.tvLocation.text = it.location
                binding.tvPrice.text = "BWP ${it.price}/month"
                binding.tvType.text = it.type
                binding.tvBedrooms.text = "${it.bedrooms} bedrooms"
                binding.tvBathrooms.text = "${it.bathrooms} bathrooms"
                binding.tvSize.text = "${it.size} sqm"
                binding.tvAmenities.text = it.amenities
                binding.tvDescription.text = it.description
                binding.tvDeposit.text = "Deposit: BWP ${it.deposit}"
                binding.tvAvailableDate.text = "Available: ${it.availableDate}"

                setupImageSlider(it.imageUrls)

                // Check if already reserved by current user
                val existingReservation = reservationRepository.getUserReservation(userId, listingId)
                if (existingReservation != null) {
                    binding.btnReserve.isEnabled = false
                    binding.btnReserve.text = "Already Reserved by You"
                } else if (it.reserved) {
                    binding.btnReserve.isEnabled = false
                    binding.btnReserve.text = "Already Reserved"
                }
            }
        }
    }

    private fun setupImageSlider(imageUrls: List<String>) {
        if (imageUrls.isEmpty()) {
            Glide.with(this)
                .load(R.drawable.house_placeholder)
                .into(binding.ivMainImage)
            binding.tabDots.visibility = android.view.View.GONE
            binding.viewPager.visibility = android.view.View.GONE
            binding.ivMainImage.visibility = android.view.View.VISIBLE
        } else if (imageUrls.size == 1) {
            Glide.with(this)
                .load(imageUrls[0])
                .placeholder(R.drawable.house_placeholder)
                .into(binding.ivMainImage)
            binding.tabDots.visibility = android.view.View.GONE
            binding.viewPager.visibility = android.view.View.GONE
            binding.ivMainImage.visibility = android.view.View.VISIBLE
        } else {
            binding.ivMainImage.visibility = android.view.View.GONE
            binding.viewPager.visibility = android.view.View.VISIBLE
            binding.tabDots.visibility = android.view.View.VISIBLE

            val adapter = ImagePagerAdapter(this, imageUrls)
            binding.viewPager.adapter = adapter

            TabLayoutMediator(binding.tabDots, binding.viewPager) { _, _ ->
                // No text needed for dots
            }.attach()
        }
    }

    private fun setupClickListeners() {
        binding.btnReserve.setOnClickListener {
            if (currentUserRole == "STUDENT") {
                checkBankingDetailsAndProceed()
            } else {
                Toast.makeText(this, "Only students can make reservations", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnContactLandlord.setOnClickListener {
            startChat()
        }
    }

    private fun checkBankingDetailsAndProceed() {
        lifecycleScope.launch(Dispatchers.IO) {
            val userDao = AppDatabase.getDatabase(this@ListingDetailActivity).userDao()
            val bankingDetails = userDao.getBankingDetails(userId)

            withContext(Dispatchers.Main) {
                if (bankingDetails?.cardNumber == null && bankingDetails?.bankName == null) {
                    AlertDialog.Builder(this@ListingDetailActivity)
                        .setTitle("Banking Details Required")
                        .setMessage("Please add your banking details before making a deposit.")
                        .setPositiveButton("Add Now") { _, _ ->
                            startActivity(Intent(this@ListingDetailActivity, BankingDetailsActivity::class.java))
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                } else {
                    showPaymentConfirmationDialog(bankingDetails)
                }
            }
        }
    }

    private fun showPaymentConfirmationDialog(bankingDetails: BankingDetails?) {
        val paymentMethod = if (bankingDetails?.cardNumber != null) {
            "Card ending in ${bankingDetails.cardNumber.takeLast(4)}"
        } else {
            "Bank Account: ${bankingDetails?.bankName}"
        }

        AlertDialog.Builder(this)
            .setTitle("Confirm Reservation")
            .setMessage("""
                Reservation Details:
                • Property: $currentListingTitle
                • Monthly Rent: BWP $currentListingPrice
                • Deposit Required: BWP $currentListingDeposit
                • Payment Method: $paymentMethod
                
                Do you want to proceed with the reservation?
            """.trimIndent())
            .setPositiveButton("Confirm Reservation") { _, _ ->
                createReservationAndReceipt()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun createReservationAndReceipt() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val listing = listingRepository.getListingById(listingId)
                listing?.let {
                    // Check if already reserved
                    val existingReservation = reservationRepository.getUserReservation(userId, listingId)
                    if (existingReservation != null) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@ListingDetailActivity, "You have already reserved this room!", Toast.LENGTH_SHORT).show()
                        }
                        return@launch
                    }

                    if (it.reserved) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@ListingDetailActivity, "This room is already reserved by someone else!", Toast.LENGTH_SHORT).show()
                        }
                        return@launch
                    }

                    val receiptNumber = "UNI-${System.currentTimeMillis()}"
                    val currentDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

                    Log.d("RESERVATION", "=== CREATING RESERVATION ===")
                    Log.d("RESERVATION", "UserId: $userId")
                    Log.d("RESERVATION", "ListingId: $listingId")
                    Log.d("RESERVATION", "ReceiptNumber: $receiptNumber")

                    // Get student info for notification
                    val userDao = AppDatabase.getDatabase(this@ListingDetailActivity).userDao()
                    val student = userDao.getUserById(userId)
                    val landlord = userDao.getUserById(it.landlordId)

                    // Create reservation
                    val reservation = Reservation(
                        userId = userId,
                        listingId = listingId,
                        receiptNumber = receiptNumber,
                        paymentStatus = "PAID",
                        amount = it.price,
                        depositAmount = it.deposit,
                        paymentDate = currentDate,
                        reservationDate = currentDate,
                        moveInDate = it.availableDate
                    )

                    // Save to database
                    val reservationDao = AppDatabase.getDatabase(this@ListingDetailActivity).reservationDao()
                    val reservationId = reservationDao.createReservation(reservation)

                    Log.d("RESERVATION", "Reservation saved with ID: $reservationId")

                    if (reservationId > 0) {
                        // Create payment record
                        val payment = Payment(
                            userId = userId,
                            listingId = listingId,
                            amount = it.deposit,
                            paymentMethod = "Credit Card",
                            transactionId = "TXN${System.currentTimeMillis()}",
                            receiptNumber = receiptNumber,
                            paymentDate = currentDate,
                            status = "COMPLETED"
                        )
                        paymentRepository.insertPayment(payment)

                        // Update listing as reserved
                        listingRepository.reserveListing(listingId, userId, currentDate)

                        // Send notification to landlord
                        if (landlord != null) {
                            notificationHelper.sendPaymentNotification(
                                landlordId = landlord.id,
                                propertyTitle = it.title,
                                amount = it.deposit,
                                receiptNumber = receiptNumber
                            )
                            Log.d("NOTIFICATION", "Payment notification sent to landlord: ${landlord.fullName}")
                        }

                        // Send confirmation to student
                        if (student != null) {
                            notificationHelper.sendPaymentConfirmationToStudent(
                                studentId = student.id,
                                propertyTitle = it.title,
                                amount = it.deposit,
                                receiptNumber = receiptNumber
                            )
                            Log.d("NOTIFICATION", "Payment confirmation sent to student: ${student.fullName}")
                        }

                        withContext(Dispatchers.Main) {
                            showReceiptAfterReservation(receiptNumber, it.deposit, it.title, it.availableDate, currentDate)
                            Toast.makeText(this@ListingDetailActivity, "✓ Reservation successful! Receipt saved.", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Log.e("RESERVATION", "Failed to save reservation - ID was 0")
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@ListingDetailActivity, "Failed to create reservation. Please try again.", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("RESERVATION", "Error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ListingDetailActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showReceiptAfterReservation(receiptNumber: String, amount: Double, propertyTitle: String, moveInDate: String, paymentDate: String) {
        val formattedDate = if (paymentDate.length >= 16) paymentDate.substring(0, 16) else paymentDate

        AlertDialog.Builder(this)
            .setTitle("🧾 OFFICIAL PAYMENT RECEIPT")
            .setMessage("""
                
                ═══════════════════════════════════════
                      UNIPAD RESERVATION RECEIPT
                ═══════════════════════════════════════
                
                ┌─────────────────────────────────────┐
                │         RECEIPT INFORMATION         │
                └─────────────────────────────────────┘
                
                Receipt Number: $receiptNumber
                Transaction Date: $formattedDate
                
                ┌─────────────────────────────────────┐
                │          PROPERTY DETAILS           │
                └─────────────────────────────────────┘
                
                Property: $propertyTitle
                Move-in Date: $moveInDate
                
                ┌─────────────────────────────────────┐
                │           PAYMENT DETAILS           │
                └─────────────────────────────────────┘
                
                Deposit Paid: BWP ${String.format("%.2f", amount)}
                Monthly Rent: BWP ${String.format("%.2f", currentListingPrice)}
                Payment Status: COMPLETED
                
                ═══════════════════════════════════════
                The landlord has been notified of your
                reservation and payment.
                ═══════════════════════════════════════
                
                Thank you for choosing UniPad!
            """.trimIndent())
            .setPositiveButton("View in My Reservations") { _, _ ->
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("navigate_to", "reservations")
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Close") { _, _ ->
                finish()
            }
            .show()
    }

    private fun startChat() {
        lifecycleScope.launch {
            val listing = listingRepository.getListingById(listingId)
            listing?.let {
                val landlord = userRepository.getUserById(it.landlordId)
                landlord?.let { landlordUser ->
                    val intent = Intent(this@ListingDetailActivity, ChatActivity::class.java)
                    intent.putExtra("user_id", landlordUser.id)
                    intent.putExtra("user_name", landlordUser.fullName)
                    startActivity(intent)
                }
            }
        }
    }
}