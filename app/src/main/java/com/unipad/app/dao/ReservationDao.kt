package com.unipad.app.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.unipad.app.entities.Reservation

@Dao
interface ReservationDao {

    @Insert
    suspend fun createReservation(reservation: Reservation): Long

    @Query("SELECT * FROM reservations WHERE userId = :userId ORDER BY id DESC")
    fun getReservationsByUser(userId: Int): LiveData<List<Reservation>>

    @Query("SELECT * FROM reservations WHERE listingId IN (SELECT id FROM listings WHERE landlordId = :landlordId) ORDER BY id DESC")
    fun getReservationsByLandlord(landlordId: Int): LiveData<List<Reservation>>

    @Query("SELECT * FROM reservations WHERE listingId = :listingId")
    suspend fun getReservationsByListing(listingId: Int): List<Reservation>

    @Query("SELECT * FROM reservations WHERE userId = :userId AND listingId = :listingId")
    suspend fun getUserReservation(userId: Int, listingId: Int): Reservation?

    @Query("SELECT COUNT(*) FROM reservations WHERE listingId = :listingId")
    suspend fun getReservationCount(listingId: Int): Int

    @Query("SELECT * FROM reservations")
    suspend fun getAllReservations(): List<Reservation>

    @Query("DELETE FROM reservations WHERE id = :reservationId")
    suspend fun deleteReservation(reservationId: Int)
}