package com.unipad.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.unipad.app.R
import com.unipad.app.activities.ListingDetailActivity
import com.unipad.app.adapters.ListingAdapter
import com.unipad.app.database.AppDatabase
import com.unipad.app.databinding.FragmentHomeBinding
import com.unipad.app.entities.Listing
import com.unipad.app.entities.SavedFilter
import com.unipad.app.notifications.NotificationHelper
import com.unipad.app.repository.ListingRepository
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var listingRepository: ListingRepository
    private lateinit var adapter: ListingAdapter
    private lateinit var notificationHelper: NotificationHelper
    private var allListings = listOf<Listing>()
    private var currentMinPrice: Double? = null
    private var currentMaxPrice: Double? = null
    private var currentLocation: String? = null
    private var currentPropertyType: String? = null
    private var currentAvailableDate: String? = null
    private var lastCheckedFilterCount = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        notificationHelper = NotificationHelper(requireContext())
        notificationHelper.createNotificationChannels()

        val listingDao = AppDatabase.getDatabase(requireContext()).listingDao()
        listingRepository = ListingRepository(listingDao)

        setupRecyclerView()
        loadListings()
        setupSearchView()
        setupFilterButton()
        checkSavedFiltersForMatches()
    }

    private fun setupFilterButton() {
        binding.ivFilter.setOnClickListener {
            val filterDialog = FilterDialogFragment()
            filterDialog.setOnFilterAppliedListener { minPrice, maxPrice, location, propertyType, availableDate ->
                currentMinPrice = minPrice
                currentMaxPrice = maxPrice
                currentLocation = location
                currentPropertyType = propertyType
                currentAvailableDate = availableDate
                applyFilters()
            }
            filterDialog.show(parentFragmentManager, "FilterDialog")
        }

        binding.ivSavedFilters.setOnClickListener {
            val savedFiltersFragment = SavedFiltersFragment()
            savedFiltersFragment.setOnFilterSelectedListener { filter ->
                applySavedFilter(filter)
            }
            savedFiltersFragment.show(parentFragmentManager, "SavedFilters")
        }
    }

    private fun applySavedFilter(filter: SavedFilter) {
        currentMinPrice = filter.minPrice
        currentMaxPrice = filter.maxPrice
        currentLocation = filter.location
        currentPropertyType = filter.propertyType
        currentAvailableDate = filter.availableFromDate
        applyFilters()
        Toast.makeText(requireContext(), "Applied filter: ${filter.filterName}", Toast.LENGTH_SHORT).show()
    }

    private fun applyFilters() {
        var filtered = allListings

        // Filter by price range
        currentMinPrice?.let { min ->
            filtered = filtered.filter { it.price >= min }
        }
        currentMaxPrice?.let { max ->
            filtered = filtered.filter { it.price <= max }
        }

        // Filter by location
        currentLocation?.let { location ->
            filtered = filtered.filter { it.location.contains(location, ignoreCase = true) }
        }

        // Filter by property type
        currentPropertyType?.let { type ->
            filtered = filtered.filter { it.type.equals(type, ignoreCase = true) }
        }

        // Filter by availability date
        currentAvailableDate?.let { date ->
            filtered = filtered.filter { it.availableDate >= date }
        }

        adapter.submitList(filtered)
        binding.tvTotalCount.text = "${filtered.size} listings found"

        val filterCount = listOf(
            currentMinPrice, currentMaxPrice, currentLocation, currentPropertyType, currentAvailableDate
        ).count { it != null }

        if (filterCount > 0) {
            Toast.makeText(requireContext(), "Filtered: ${filtered.size} listings found", Toast.LENGTH_SHORT).show()
        } else {
            binding.tvTotalCount.text = "${allListings.size} total listings"
        }
    }

    private fun setupRecyclerView() {
        adapter = ListingAdapter { listing ->
            val intent = android.content.Intent(requireContext(), ListingDetailActivity::class.java)
            intent.putExtra("listing_id", listing.id)
            startActivity(intent)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomeFragment.adapter
        }
    }

    private fun loadListings() {
        listingRepository.getAllListings().observe(viewLifecycleOwner) { listings ->
            allListings = listings
            adapter.submitList(listings)
            binding.tvTotalCount.text = "${listings.size} total listings"
            checkNewListingsAgainstSavedFilters(listings)
        }
    }

    private fun checkNewListingsAgainstSavedFilters(newListings: List<Listing>) {
        lifecycleScope.launch {
            val sharedPreferences = requireContext().getSharedPreferences("UniPadPrefs", android.content.Context.MODE_PRIVATE)
            val userId = sharedPreferences.getInt("userId", 0)

            val filterDao = AppDatabase.getDatabase(requireContext()).savedFilterDao()
            val savedFilters = filterDao.getFiltersByUser(userId)

            for (filter in savedFilters) {
                if (filter.notifyWhenAvailable) {
                    val matches = checkFilterMatch(filter, newListings)
                    if (matches.isNotEmpty() && matches.size > lastCheckedFilterCount) {
                        if (matches.size == 1) {
                            val match = matches[0]
                            notificationHelper.sendFilterMatchNotification(filter.filterName, 1, match.title, match.price)
                        } else {
                            notificationHelper.sendMultipleMatchesNotification(filter.filterName, matches.size)
                        }
                    }
                }
            }
            lastCheckedFilterCount = newListings.size
        }
    }

    private suspend fun checkFilterMatch(filter: SavedFilter, listings: List<Listing>): List<Listing> {
        var matches = listings

        filter.minPrice?.let { min ->
            matches = matches.filter { it.price >= min }
        }
        filter.maxPrice?.let { max ->
            matches = matches.filter { it.price <= max }
        }
        filter.location?.let { location ->
            matches = matches.filter { it.location.contains(location, ignoreCase = true) }
        }
        filter.propertyType?.let { type ->
            matches = matches.filter { it.type.equals(type, ignoreCase = true) }
        }
        filter.availableFromDate?.let { date ->
            matches = matches.filter { it.availableDate >= date }
        }

        return matches
    }

    private fun checkSavedFiltersForMatches() {
        lifecycleScope.launch {
            val sharedPreferences = requireContext().getSharedPreferences("UniPadPrefs", android.content.Context.MODE_PRIVATE)
            val userId = sharedPreferences.getInt("userId", 0)

            val filterDao = AppDatabase.getDatabase(requireContext()).savedFilterDao()
            val savedFilters = filterDao.getFiltersByUser(userId)

            for (filter in savedFilters) {
                if (filter.notifyWhenAvailable) {
                    val matches = checkFilterMatch(filter, allListings)
                    if (matches.isNotEmpty()) {
                        if (matches.size == 1) {
                            val match = matches[0]
                            notificationHelper.sendFilterMatchNotification(filter.filterName, 1, match.title, match.price)
                        } else {
                            notificationHelper.sendMultipleMatchesNotification(filter.filterName, matches.size)
                        }
                    }
                }
            }
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { searchByLocation(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let {
                    if (it.isEmpty()) {
                        applyFilters()
                    } else {
                        searchByLocation(it)
                    }
                }
                return true
            }
        })
    }

    private fun searchByLocation(query: String) {
        val filtered = allListings.filter { it.location.contains(query, ignoreCase = true) }
        adapter.submitList(filtered)
        binding.tvTotalCount.text = "${filtered.size} listings found for '$query'"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}