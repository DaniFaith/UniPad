package com.unipad.app.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.unipad.app.entities.Listing

@Dao
interface ListingDao {

    @Insert
    suspend fun insertListing(listing: Listing): Long

    @Insert
    suspend fun insertMultipleListings(listings: List<Listing>)

    @Query("SELECT * FROM listings")
    fun getAllListings(): LiveData<List<Listing>>

    @Query("SELECT * FROM listings WHERE reserved = 0")
    fun getAvailableListings(): LiveData<List<Listing>>

    @Query("SELECT * FROM listings WHERE id = :listingId")
    suspend fun getListingById(listingId: Int): Listing?

    @Query("SELECT * FROM listings WHERE landlordId = :landlordId")
    fun getListingsByLandlord(landlordId: Int): LiveData<List<Listing>>

    @Query("SELECT * FROM listings WHERE location LIKE '%' || :location || '%'")
    fun filterByLocation(location: String): LiveData<List<Listing>>

    @Query("SELECT * FROM listings WHERE price <= :price")
    fun filterByPrice(price: Double): LiveData<List<Listing>>

    @Query("SELECT * FROM listings WHERE availableDate <= :date")
    fun filterByDate(date: String): LiveData<List<Listing>>

    @Query("SELECT * FROM listings WHERE type = :type")
    fun filterByType(type: String): LiveData<List<Listing>>

    @Query("SELECT * FROM listings WHERE bedrooms = :bedrooms")
    fun filterByBedrooms(bedrooms: Int): LiveData<List<Listing>>

    @Query("SELECT * FROM listings WHERE price BETWEEN :minPrice AND :maxPrice")
    fun filterByPriceRange(minPrice: Double, maxPrice: Double): LiveData<List<Listing>>

    @Update
    suspend fun updateListing(listing: Listing)

    // FIXED: Use 1 for true, 0 for false in SQLite
    @Query("UPDATE listings SET reserved = 1, reservedBy = :userId, reservedDate = :date WHERE id = :listingId")
    suspend fun reserveListing(listingId: Int, userId: Int, date: String)

    @Query("SELECT COUNT(*) FROM listings WHERE landlordId = :landlordId")
    suspend fun getListingCountByLandlord(landlordId: Int): Int
}