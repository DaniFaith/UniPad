package com.unipad.app.repository

import androidx.lifecycle.LiveData
import com.unipad.app.dao.ReservationDao
import com.unipad.app.entities.Reservation

class ReservationRepository(private val reservationDao: ReservationDao) {

    suspend fun createReservation(reservation: Reservation): Long {
        return reservationDao.createReservation(reservation)
    }

    fun getReservationsByUser(userId: Int): LiveData<List<Reservation>> {
        return reservationDao.getReservationsByUser(userId)
    }

    suspend fun getUserReservation(userId: Int, listingId: Int): Reservation? {
        return reservationDao.getUserReservation(userId, listingId)
    }

    suspend fun isListingReserved(listingId: Int): Boolean {
        return reservationDao.getReservationCount(listingId) > 0
    }
}