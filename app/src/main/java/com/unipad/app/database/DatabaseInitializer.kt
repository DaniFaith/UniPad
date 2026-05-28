package com.unipad.app.database

import android.content.Context
import android.util.Log
import com.unipad.app.entities.Listing
import com.unipad.app.entities.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DatabaseInitializer {

    private const val TAG = "DatabaseInitializer"

    suspend fun initializeDatabase(context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val database = AppDatabase.getDatabase(context)
                val userDao = database.userDao()
                val listingDao = database.listingDao()

                // Check if users exist
                val existingLandlords = userDao.getAllLandlords()

                if (existingLandlords.isEmpty()) {
                    Log.d(TAG, "Seeding database for first time...")

                    // Insert 10 Landlords
                    insertLandlords(userDao)

                    // Insert 50 Students
                    insertStudents(userDao)

                    // Insert 50 Listings
                    insertListings(listingDao)

                    Log.d(TAG, "Database seeding complete! 10 Landlords, 50 Students, 50 Listings")
                } else {
                    Log.d(TAG, "Database already has data, skipping seed")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error initializing database: ${e.message}", e)
            }
        }
    }

    private suspend fun insertLandlords(userDao: com.unipad.app.dao.UserDao) {
        val landlords = listOf(
            User(0, "John Property", "john@property.com", "password123", "+26771000001", "LANDLORD"),
            User(0, "Sarah Homes", "sarah@homes.com", "password123", "+26771000002", "LANDLORD"),
            User(0, "Michael Realty", "michael@realty.com", "password123", "+26771000003", "LANDLORD"),
            User(0, "Lisa Apartments", "lisa@apt.com", "password123", "+26771000004", "LANDLORD"),
            User(0, "David Estates", "david@estates.com", "password123", "+26771000005", "LANDLORD"),
            User(0, "Emma Properties", "emma@props.com", "password123", "+26771000006", "LANDLORD"),
            User(0, "James Housing", "james@housing.com", "password123", "+26771000007", "LANDLORD"),
            User(0, "Olivia Rentals", "olivia@rentals.com", "password123", "+26771000008", "LANDLORD"),
            User(0, "William Spaces", "william@spaces.com", "password123", "+26771000009", "LANDLORD"),
            User(0, "Sophia Living", "sophia@living.com", "password123", "+26771000010", "LANDLORD")
        )

        landlords.forEach { landlord ->
            val id = userDao.registerUser(landlord)
            Log.d(TAG, "Inserted landlord: ${landlord.email} with ID: $id")
        }
    }

    private suspend fun insertStudents(userDao: com.unipad.app.dao.UserDao) {
        for (i in 1..50) {
            val student = User(
                fullName = "Student $i",
                email = "student$i@unipad.com",
                password = "password123",
                phone = "+2677${String.format("%07d", i)}",
                role = "STUDENT"
            )
            userDao.registerUser(student)
        }
        Log.d(TAG, "Inserted 50 students")
    }

    private suspend fun insertListings(listingDao: com.unipad.app.dao.ListingDao) {
        val allListings = getAllListings()
        listingDao.insertMultipleListings(allListings)
        Log.d(TAG, "Inserted ${allListings.size} listings")
    }

    private fun getAllListings(): List<Listing> {
        return listOf(
            // LANDLORD 1 (John Property) - Listings 1-5
            createListing(1, "Cozy Single Room near University of Botswana", "Block 8, Gaborone", 1200.0, "Single Room", "WiFi, Parking, Security", "2026-07-15", 1800.0, "Perfect for university students, walking distance to UB.", 0, 1, 25),
            createListing(1, "Modern 1 Bedroom Apartment - CBD View", "Gaborone CBD", 3500.0, "Apartment", "WiFi, Parking, Gym, Pool", "2026-08-05", 5250.0, "Located in the heart of CBD. Close to Square Mall.", 1, 1, 55),
            createListing(1, "Spacious 3 Bedroom Family Home", "Extension 14, Gaborone", 7500.0, "House", "WiFi, Parking, Garden, Security", "2026-09-05", 11250.0, "Stand-alone house with yard. Great for families.", 3, 2, 120),
            createListing(1, "Luxury Penthouse - Panoramic CBD Views", "Gaborone CBD", 10000.0, "Penthouse", "WiFi, Parking, Pool, Gym, Concierge", "2026-09-20", 15000.0, "Top floor with panoramic city views.", 2, 2, 120),
            createListing(1, "Eco-Friendly Sustainable Home", "Glen Valley, Gaborone", 9500.0, "House", "WiFi, Solar, Garden, Water Tank", "2026-10-01", 14250.0, "Sustainable living. Solar power and rainwater harvesting.", 3, 2, 150),

            // LANDLORD 2 (Sarah Homes) - Listings 6-10
            createListing(2, "Modern Bachelor Flat - Perfect for Singles", "Block 3, Gaborone", 2000.0, "Bachelor Flat", "WiFi, Parking, Air Conditioning", "2026-08-01", 3000.0, "Self-contained unit with private entrance.", 1, 1, 35),
            createListing(2, "Spacious 2 Bedroom Apartment", "Broadhurst, Gaborone", 4500.0, "Apartment", "WiFi, Parking, Security, Backup Power", "2026-08-10", 6750.0, "Family-friendly neighborhood. Near schools.", 2, 2, 75),
            createListing(2, "Modern Townhouse in Gated Community", "Phase 4, Gaborone", 6800.0, "Townhouse", "WiFi, Parking, Pool, Gym", "2026-08-22", 10200.0, "Gated community with clubhouse. 24/7 security.", 3, 2, 110),
            createListing(2, "Executive Townhouse - Phakalane Golf Estate", "Phakalane, Gaborone", 8500.0, "Townhouse", "WiFi, Parking, Pool, Garden, Backup Power", "2026-09-18", 12750.0, "Golf estate living. Includes club membership.", 3, 2, 140),
            createListing(2, "Unique Artist's Loft - Open Plan Living", "Village, Gaborone", 4500.0, "Loft", "WiFi, Parking, High Ceilings", "2026-09-08", 6750.0, "Converted warehouse space. Open plan living.", 1, 1, 80),

            // LANDLORD 3 (Michael Realty) - Listings 11-15
            createListing(3, "Student Studio - Near Botho University", "Phase 2, Gaborone", 2500.0, "Studio", "WiFi, Parking, Backup Power", "2026-07-20", 3750.0, "Fully furnished studio. Ideal for graduate students.", 1, 1, 40),
            createListing(3, "Executive Apartment - Fairgrounds", "Fairgrounds, Gaborone", 6000.0, "Apartment", "WiFi, Parking, Gym, Pool, 24/7 Security", "2026-09-01", 9000.0, "Luxury living in business district.", 2, 2, 85),
            createListing(3, "4 Bedroom Executive Mansion", "Phakalane, Gaborone", 12000.0, "House", "WiFi, Parking, Pool, Garden, Staff Quarters", "2026-09-10", 18000.0, "Luxury home on large plot. Staff quarters included.", 4, 3, 180),
            createListing(3, "5 Bedroom Grand Mansion", "Block 8, Gaborone", 18000.0, "House", "WiFi, Parking, Pool, Gym, Staff Quarters", "2026-10-15", 27000.0, "Ultimate luxury living. Solar panels and borehole.", 5, 4, 250),
            createListing(3, "Fully Serviced Corporate Apartment", "Fairgrounds, Gaborone", 7000.0, "Apartment", "WiFi, Parking, Gym, Pool, Housekeeping", "2026-09-15", 10500.0, "Perfect for expats. Weekly housekeeping included.", 2, 2, 85),

            // LANDLORD 4 (Lisa Apartments) - Listings 16-20
            createListing(4, "Budget Single Room - Near Tlokweng Border", "Tlokweng, Gaborone", 1000.0, "Single Room", "WiFi, Parking", "2026-07-25", 1500.0, "Budget-friendly room near Tlokweng Border.", 0, 1, 20),
            createListing(4, "2 Bedroom with Balcony - Riverwalk View", "Riverwalk, Gaborone", 5500.0, "Apartment", "WiFi, Parking, Pool, DSTV", "2026-08-15", 8250.0, "Walking distance to Riverwalk Mall.", 2, 2, 80),
            createListing(4, "Corner Townhouse - Extra Parking", "Block 9, Gaborone", 5500.0, "Townhouse", "WiFi, Parking, Garden", "2026-08-28", 8250.0, "Corner unit with extra parking.", 2, 2, 85),
            createListing(4, "Riverside Luxury Apartment", "Riverwalk, Gaborone", 7500.0, "Apartment", "WiFi, Parking, Pool, Gym", "2026-09-05", 11250.0, "Overlooking Notwane River.", 2, 2, 95),
            createListing(4, "2 Bedroom with Home Office Space", "Block 3, Gaborone", 4200.0, "Apartment", "WiFi, Parking, Security", "2026-09-20", 6300.0, "Includes small office space. Good for remote workers.", 2, 1, 70),

            // LANDLORD 5 (David Estates) - Listings 21-25
            createListing(5, "Shared House - Room Available", "Village, Gaborone", 1800.0, "Shared House", "WiFi, Parking, Security", "2026-08-05", 2700.0, "Room in a shared house. Common areas include lounge.", 1, 2, 30),
            createListing(5, "Affordable 2 Bedroom - Naledi", "Naledi, Gaborone", 3800.0, "Apartment", "WiFi, Parking, Security", "2026-08-20", 5700.0, "Well-maintained apartment. Prepaid utilities.", 2, 1, 65),
            createListing(5, "3 Bedroom Home with Large Yard", "Maruapula, Gaborone", 6500.0, "House", "WiFi, Parking, Garden, Security", "2026-09-01", 9750.0, "Spacious yard for kids to play.", 3, 2, 100),
            createListing(5, "Modern 3 Bedroom Villa - Glen Valley", "Glen Valley, Gaborone", 11000.0, "Villa", "WiFi, Parking, Pool, Garden, Backup Power", "2026-10-05", 16500.0, "Architect-designed home. High-end finishes.", 3, 2, 160),
            createListing(5, "Nature Retreat - Mokolodi", "Mokolodi, Gaborone", 13000.0, "Cottage", "WiFi, Parking, Garden, Fireplace", "2026-10-15", 19500.0, "Weekend getaway home. Close to nature reserve.", 2, 2, 100),

            // LANDLORD 6 (Emma Properties) - Listings 26-30
            createListing(6, "Charming Garden Cottage", "Mogoditshane, Gaborone", 2800.0, "Garden Cottage", "WiFi, Parking, Garden", "2026-08-10", 4200.0, "Private cottage with small garden. Pet-friendly.", 1, 1, 45),
            createListing(6, "Large 3 Bedroom Family Apartment", "Maruapula, Gaborone", 6500.0, "Apartment", "WiFi, Parking, Garden, Security", "2026-08-25", 9750.0, "Large family apartment with private garden.", 3, 2, 100),
            createListing(6, "Modern Cluster Home - New Development", "Glen Valley, Gaborone", 8500.0, "Townhouse", "WiFi, Parking, Pool, Gym", "2026-09-15", 12750.0, "New development. Modern finishes throughout.", 3, 2, 130),
            createListing(6, "Luxury Bachelor Pad - Fairgrounds", "Fairgrounds, Gaborone", 5500.0, "Bachelor Flat", "WiFi, Parking, Gym, Pool", "2026-09-10", 8250.0, "Perfect for single professionals.", 1, 1, 55),
            createListing(6, "Modern Container Home - Eco Friendly", "Old Naledi, Gaborone", 3500.0, "Container Home", "WiFi, Parking, Solar", "2026-09-25", 5250.0, "Unique eco-friendly container conversion.", 1, 1, 40),

            // LANDLORD 7 (James Housing) - Listings 31-35
            createListing(7, "1 Bedroom - Near BCA", "Block 6, Gaborone", 2500.0, "1 Bedroom", "WiFi, Parking, Security", "2026-07-18", 3750.0, "Close to Botswana College of Agriculture.", 1, 1, 50),
            createListing(7, "Modern 1 Bedroom with AC", "Block 7, Gaborone", 3200.0, "1 Bedroom", "WiFi, Parking, Air Conditioning", "2026-07-30", 4800.0, "Recently renovated. Close to shops.", 1, 1, 50),
            createListing(7, "2 Bedroom Starter Home", "Block 5, Gaborone", 4500.0, "House", "WiFi, Parking, Garden", "2026-08-20", 6750.0, "Perfect for young couples. Move-in ready.", 2, 1, 70),
            createListing(7, "4 Bedroom Home with Pool", "Extension 12, Gaborone", 12000.0, "House", "WiFi, Parking, Pool, Garden, Security", "2026-10-10", 18000.0, "Entertainer's dream. Large patio and pool.", 4, 3, 180),
            createListing(7, "Executive Guesthouse - Income Generator", "Phakalane, Gaborone", 9000.0, "Guesthouse", "WiFi, Parking, Pool, Backup Power", "2026-10-08", 13500.0, "Income-generating property. 4 ensuite bedrooms.", 4, 4, 200),

            // LANDLORD 8 (Olivia Rentals) - Listings 36-40
            createListing(8, "Budget Studio - Extension 12", "Extension 12, Gaborone", 1800.0, "Studio", "WiFi, Parking", "2026-08-15", 2700.0, "Simple but comfortable studio. Great for first-time renters.", 1, 1, 35),
            createListing(8, "2 Bedroom Near Airport", "Gaborone West", 4800.0, "Apartment", "WiFi, Parking, Security", "2026-08-12", 7200.0, "Convenient location near Sir Seretse Khama Airport.", 2, 2, 70),
            createListing(8, "3 Bedroom with Staff Quarters", "Broadhurst, Gaborone", 7500.0, "House", "WiFi, Parking, Garden, Security", "2026-09-08", 11250.0, "Includes separate staff room. Automated gate.", 3, 2, 110),
            createListing(8, "Modern Duplex - Two Stories", "Block 6, Gaborone", 7000.0, "Duplex", "WiFi, Parking, Garden", "2026-09-15", 10500.0, "Two-story home. Separate living and dining areas.", 3, 2, 120),
            createListing(8, "Retirement Villa - Single Level", "Broadhurst, Gaborone", 6500.0, "Villa", "WiFi, Parking, Garden, Security", "2026-10-01", 9750.0, "Single level. Wheelchair accessible.", 2, 2, 90),

            // LANDLORD 9 (William Spaces) - Listings 41-45
            createListing(9, "Student Room with Meals Included", "Bontleng, Gaborone", 1500.0, "Single Room", "WiFi, Parking, Meals Included", "2026-08-01", 2250.0, "Includes breakfast and dinner. Ideal for busy students.", 0, 1, 25),
            createListing(9, "Luxury Studio - Fairgrounds", "Fairgrounds, Gaborone", 4000.0, "Studio", "WiFi, Parking, Gym, Pool", "2026-08-08", 6000.0, "Modern studio in business district.", 1, 1, 45),
            createListing(9, "Luxury Apartment - Square Mall Area", "Square Mall, Gaborone", 8000.0, "Apartment", "WiFi, Parking, Pool, Gym, DSTV", "2026-09-25", 12000.0, "Walking distance to Square Mall.", 2, 2, 90),
            createListing(9, "Executive Suite - CBD", "Gaborone CBD", 6500.0, "Apartment", "WiFi, Parking, Gym, Pool, Smart Home", "2026-09-22", 9750.0, "High-end finishes. Smart home features.", 1, 1, 65),
            createListing(9, "6 Bedroom Multi-Generational Home", "Block 7, Gaborone", 16000.0, "House", "WiFi, Parking, Pool, Garden, Staff Quarters", "2026-11-01", 24000.0, "Two separate wings. Perfect for extended family.", 6, 4, 280),

            // LANDLORD 10 (Sophia Living) - Listings 46-50
            createListing(10, "Shared Student Apartment - Near UB", "Block 5, Gaborone", 2200.0, "Shared House", "WiFi, Parking, Pool", "2026-07-22", 3300.0, "Spacious 2-bedroom shared apartment.", 2, 2, 60),
            createListing(10, "1 Bedroom + Study - Near BUAN", "Sebele, Gaborone", 3500.0, "1 Bedroom", "WiFi, Parking, Backup Power", "2026-08-18", 5250.0, "Includes small study area.", 1, 1, 60),
            createListing(10, "3 Bedroom Townhouse - Village", "Village, Gaborone", 6500.0, "Townhouse", "WiFi, Parking, Garden, Backup Power", "2026-09-12", 9750.0, "Quiet street. Walking distance to Village Mall.", 3, 2, 105),
            createListing(10, "Luxury 4 Bedroom Villa - Mokolodi", "Mokolodi, Gaborone", 15000.0, "Villa", "WiFi, Parking, Pool, Gym, Garden", "2026-10-01", 22500.0, "Located near Mokolodi Nature Reserve.", 4, 3, 200),
            createListing(10, "CBD Corner Shop with Upstairs Flat", "Gaborone CBD", 8500.0, "Mixed Use", "WiFi, Parking, Security", "2026-10-10", 12750.0, "Business opportunity. Shop downstairs, flat upstairs.", 2, 2, 150)
        )
    }

    private fun createListing(
        landlordId: Int,
        title: String,
        location: String,
        price: Double,
        type: String,
        amenities: String,
        availableDate: String,
        deposit: Double,
        description: String,
        bedrooms: Int,
        bathrooms: Int,
        size: Int
    ): Listing {
        return Listing(
            title = title,
            location = location,
            price = price,
            type = type,
            amenities = amenities,
            availableDate = availableDate,
            deposit = deposit,
            imageUrls = emptyList(),
            landlordId = landlordId,
            description = description,
            bedrooms = bedrooms,
            bathrooms = bathrooms,
            size = size,
            reserved = false,
            reservedBy = null,
            reservedDate = null
        )
    }
}