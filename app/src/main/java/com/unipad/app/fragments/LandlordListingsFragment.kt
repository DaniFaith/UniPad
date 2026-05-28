package com.unipad.app.fragments

import android.content.Context
import android.content.Intent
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
import com.unipad.app.activities.AddListingActivity
import com.unipad.app.activities.EditListingActivity
import com.unipad.app.adapters.LandlordListingsAdapter
import com.unipad.app.databinding.FragmentLandlordListingsBinding
import com.unipad.app.database.AppDatabase
import com.unipad.app.entities.Listing
import kotlinx.coroutines.launch

class LandlordListingsFragment : Fragment() {

    private var _binding: FragmentLandlordListingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var sharedPreferences: SharedPreferences
    private var landlordId: Int = 0
    private lateinit var listingsAdapter: LandlordListingsAdapter
    private var listingsList = mutableListOf<Listing>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLandlordListingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences("UniPadPrefs", Context.MODE_PRIVATE)
        landlordId = sharedPreferences.getInt("userId", 0)

        Log.d("LandlordListings", "Landlord ID: $landlordId")

        setupRecyclerView()
        loadListings()

        binding.fabAddListing.setOnClickListener {
            startActivity(Intent(requireContext(), AddListingActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadListings()
    }

    private fun setupRecyclerView() {
        listingsAdapter = LandlordListingsAdapter(listingsList) { listing ->
            val intent = Intent(requireContext(), EditListingActivity::class.java)
            intent.putExtra("listing_id", listing.id)
            startActivity(intent)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = listingsAdapter
        }
    }

    private fun loadListings() {
        lifecycleScope.launch {
            try {
                val listingDao = AppDatabase.getDatabase(requireContext()).listingDao()

                // Get listings for this landlord only
                val listings = listingDao.getListingsByLandlord(landlordId).value ?: emptyList()

                Log.d("LandlordListings", "Found ${listings.size} listings for landlord $landlordId")

                listingsList.clear()
                listingsList.addAll(listings)
                listingsAdapter.updateListings(listingsList)

                if (listingsList.isEmpty()) {
                    binding.emptyContainer.visibility = View.VISIBLE
                    binding.recyclerView.visibility = View.GONE
                } else {
                    binding.emptyContainer.visibility = View.GONE
                    binding.recyclerView.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                Log.e("LandlordListings", "Error: ${e.message}", e)
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}