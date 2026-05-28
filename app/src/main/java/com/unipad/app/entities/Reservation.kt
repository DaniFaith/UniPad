package com.unipad.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reservations")
data class Reservation(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val listingId: Int,
    val receiptNumber: String,
    val paymentStatus: String,
    val amount: Double,
    val depositAmount: Double,
    val paymentDate: String,
    val reservationDate: String,
    val moveInDate: String
)