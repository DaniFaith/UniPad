package com.unipad.app.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.unipad.app.R
import com.unipad.app.adapters.ReservationsAdapter
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.FragmentLandlordReservationsBinding
import com.unipad.app.entities.Listing
import com.unipad.app.entities.Reservation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LandlordReservationsFragment : Fragment() {

    private var _binding: FragmentLandlordReservationsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferences: SharedPreferences
    private var landlordId: Int = 0
    private lateinit var adapter: ReservationsAdapter
    private val reservationsList = mutableListOf<Pair<Reservation, Listing?>>()
    private var isLoading = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLandlordReservationsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        landlordId = sharedPreferences.getInt("userId", 0)

        Log.d("LandlordReservations", "Landlord ID: $landlordId")

        setupRecyclerView()
        loadReservations()
    }

    override fun onResume() {
        super.onResume()
        loadReservations()
    }

    private fun setupRecyclerView() {
        adapter = ReservationsAdapter(reservationsList)
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@LandlordReservationsFragment.adapter
        }
    }

    private fun loadReservations() {
        if (isLoading) return
        isLoading = true

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val database = AppDatabase.getDatabase(requireContext())
                val reservationDao = database.reservationDao()
                val listingDao = database.listingDao()

                // Get all listings owned by this landlord
                val landlordListings = listingDao.getListingsByLandlord(landlordId).value ?: emptyList()

                Log.d("LandlordReservations", "Landlord has ${landlordListings.size} listings")

                reservationsList.clear()

                // For each listing, get reservations
                for (listing in landlordListings) {
                    val reservations = reservationDao.getReservationsByListing(listing.id)
                    Log.d("LandlordReservations", "Listing '${listing.title}' has ${reservations.size} reservations")

                    for (reservation in reservations) {
                        reservationsList.add(Pair(reservation, listing))
                    }
                }

                Log.d("LandlordReservations", "Total reservations: ${reservationsList.size}")

                withContext(Dispatchers.Main) {
                    adapter.updateReservations(reservationsList)

                    if (reservationsList.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.recyclerView.visibility = View.GONE
                        binding.tvEmpty.text = "No reservations yet.\nWhen students reserve your properties, they will appear here."
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.recyclerView.visibility = View.VISIBLE
                        Toast.makeText(requireContext(), "✓ ${reservationsList.size} reservation(s) found", Toast.LENGTH_SHORT).show()
                    }
                    isLoading = false
                }
            } catch (e: Exception) {
                Log.e("LandlordReservations", "Error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    isLoading = false
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}