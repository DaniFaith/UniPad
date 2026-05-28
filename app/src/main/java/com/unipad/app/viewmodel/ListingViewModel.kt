package com.unipad.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unipad.app.entities.Listing
import com.unipad.app.repository.ListingRepository
import kotlinx.coroutines.launch

class ListingViewModel(private val repository: ListingRepository) : ViewModel() {

    val allListings: LiveData<List<Listing>> = repository.getAllListings()
    val availableListings: LiveData<List<Listing>> = repository.getAvailableListings()

    private val _filteredListings = MutableLiveData<List<Listing>>()
    val filteredListings: LiveData<List<Listing>> = _filteredListings

    private val _selectedListing = MutableLiveData<Listing?>()
    val selectedListing: LiveData<Listing?> = _selectedListing

    private val _reservationResult = MutableLiveData<Result<Unit>>()
    val reservationResult: LiveData<Result<Unit>> = _reservationResult

    fun loadListingDetails(listingId: Int) {
        viewModelScope.launch {
            val listing = repository.getListingById(listingId)
            _selectedListing.value = listing
        }
    }

    fun filterByLocation(location: String) {
        _filteredListings.value = repository.filterByLocation(location).value
    }

    fun filterByPrice(maxPrice: Double) {
        _filteredListings.value = repository.filterByPrice(maxPrice).value
    }

    fun reserveListing(listingId: Int, userId: Int, date: String) {
        viewModelScope.launch {
            try {
                repository.reserveListing(listingId, userId, date)
                _reservationResult.value = Result.success(Unit)
            } catch (e: Exception) {
                _reservationResult.value = Result.failure(e)
            }
        }
    }
}