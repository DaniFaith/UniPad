package com.unipad.app.repository

import androidx.lifecycle.LiveData
import com.unipad.app.dao.ListingDao
import com.unipad.app.entities.Listing

class ListingRepository(private val listingDao: ListingDao) {

    fun getAllListings(): LiveData<List<Listing>> {
        return listingDao.getAllListings()
    }

    fun getAvailableListings(): LiveData<List<Listing>> {
        return listingDao.getAvailableListings()
    }

    suspend fun getListingById(listingId: Int): Listing? {
        return listingDao.getListingById(listingId)
    }

    fun getListingsByLandlord(landlordId: Int): LiveData<List<Listing>> {
        return listingDao.getListingsByLandlord(landlordId)
    }

    fun filterByLocation(location: String): LiveData<List<Listing>> {
        return listingDao.filterByLocation(location)
    }

    fun filterByPrice(price: Double): LiveData<List<Listing>> {
        return listingDao.filterByPrice(price)
    }

    fun filterByType(type: String): LiveData<List<Listing>> {
        return listingDao.filterByType(type)
    }

    fun filterByPriceRange(minPrice: Double, maxPrice: Double): LiveData<List<Listing>> {
        return listingDao.filterByPriceRange(minPrice, maxPrice)
    }

    suspend fun addListing(listing: Listing): Long {
        return listingDao.insertListing(listing)
    }

    suspend fun updateListing(listing: Listing) {
        listingDao.updateListing(listing)
    }

    suspend fun reserveListing(listingId: Int, userId: Int, date: String) {
        listingDao.reserveListing(listingId, userId, date)
    }

    suspend fun insertMultipleListings(listings: List<Listing>) {
        listingDao.insertMultipleListings(listings)
    }
}