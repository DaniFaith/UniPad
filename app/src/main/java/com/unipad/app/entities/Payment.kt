package com.unipad.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val listingId: Int,
    val amount: Double,
    val paymentMethod: String,
    val transactionId: String,
    val receiptNumber: String,
    val paymentDate: String,
    val status: String
)