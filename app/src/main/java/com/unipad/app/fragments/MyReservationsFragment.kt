package com.unipad.app.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.unipad.app.R
import com.unipad.app.adapters.ReservationsAdapter
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.FragmentReservationsBinding
import com.unipad.app.entities.Listing
import com.unipad.app.entities.Reservation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyReservationsFragment : androidx.fragment.app.Fragment() {

    private var _binding: FragmentReservationsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var adapter: ReservationsAdapter
    private val reservationsList = mutableListOf<Pair<Reservation, Listing?>>()

    companion object {
        private const val TAG = "MyReservations"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReservationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)

        setupRecyclerView()
        setupSwipeRefresh()
        setupDebugButton()

        // Load reservations
        loadReservations()
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume - Reloading reservations")
        loadReservations()
    }

    private fun setupRecyclerView() {
        adapter = ReservationsAdapter(reservationsList)
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            Log.d(TAG, "Swipe refresh - Reloading reservations")
            loadReservations()
        }
        binding.swipeRefresh.setColorSchemeColors(
            requireContext().getColor(R.color.purple_500)
        )
    }

    private fun setupDebugButton() {
        val debugBtn = Button(requireContext())
        debugBtn.text = "🔍 Check Database"
        debugBtn.setOnClickListener {
            checkDatabase()
        }
        (binding.root as? ViewGroup)?.addView(debugBtn)
    }

    private fun checkDatabase() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val userId = sharedPreferences.getInt("userId", 0)
                val database = AppDatabase.getDatabase(requireContext())
                val reservationDao = database.reservationDao()
                val listingDao = database.listingDao()

                val allReservations = reservationDao.getAllReservations()
                val myReservations = reservationDao.getReservationsByUser(userId).value

                val message = buildString {
                    appendLine("=== DATABASE CHECK ===")
                    appendLine("User ID: $userId")
                    appendLine("")
                    appendLine("Total Reservations in DB: ${allReservations.size}")
                    appendLine("")
                    allReservations.forEach { res ->
                        val listing = listingDao.getListingById(res.listingId)
                        appendLine("Reservation ID: ${res.id}")
                        appendLine("  UserId: ${res.userId}")
                        appendLine("  Listing: ${listing?.title ?: "Not Found"} (ID: ${res.listingId})")
                        appendLine("  Receipt: ${res.receiptNumber}")
                        appendLine("  Status: ${res.paymentStatus}")
                        appendLine("---")
                    }
                    appendLine("")
                    appendLine("My Reservations (UserId=$userId): ${myReservations?.size ?: 0}")
                }

                withContext(Dispatchers.Main) {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Database Info")
                        .setMessage(message)
                        .setPositiveButton("Refresh", null)
                        .show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error: ${e.message}", e)
            }
        }
    }

    private fun loadReservations() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val userId = sharedPreferences.getInt("userId", 0)

                Log.d(TAG, "========== LOADING RESERVATIONS ==========")
                Log.d(TAG, "Current User ID: $userId")

                if (userId == 0) {
                    withContext(Dispatchers.Main) {
                        showEmptyState("User not logged in.\nPlease login again.")
                        hideLoading()
                    }
                    return@launch
                }

                val database = AppDatabase.getDatabase(requireContext())
                val reservationDao = database.reservationDao()
                val listingDao = database.listingDao()

                // Get reservations for current user
                val reservations = reservationDao.getReservationsByUser(userId).value

                Log.d(TAG, "Reservations found: ${reservations?.size ?: 0}")

                if (reservations.isNullOrEmpty()) {
                    withContext(Dispatchers.Main) {
                        showEmptyState("No reservations yet.\n\nBrowse listings and make a reservation!\n\nYour User ID: $userId")
                        hideLoading()
                    }
                    return@launch
                }

                // Clear and rebuild list
                reservationsList.clear()

                for (reservation in reservations) {
                    Log.d(TAG, "Processing: Receipt=${reservation.receiptNumber}, ListingId=${reservation.listingId}")
                    val listing = listingDao.getListingById(reservation.listingId)
                    reservationsList.add(Pair(reservation, listing))
                }

                Log.d(TAG, "Final list size: ${reservationsList.size}")

                withContext(Dispatchers.Main) {
                    adapter.updateReservations(reservationsList)
                    hideLoading()

                    if (reservationsList.isEmpty()) {
                        showEmptyState("No reservations to display.")
                    } else {
                        showContent()
                        Toast.makeText(requireContext(), "✓ ${reservationsList.size} reservation(s) found", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error loading reservations: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    showEmptyState("Error: ${e.message}")
                    hideLoading()
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
        binding.tvEmpty.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.swipeRefresh.isRefreshing = false
    }

    private fun showEmptyState(message: String) {
        binding.tvEmpty.text = message
        binding.tvEmpty.visibility = View.VISIBLE
        binding.recyclerView.visibility = View.GONE
    }

    private fun showContent() {
        binding.tvEmpty.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}