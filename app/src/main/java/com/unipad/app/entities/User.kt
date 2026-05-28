package com.unipad.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val email: String,
    val password: String,
    val phone: String,
    val role: String, // STUDENT, LANDLORD
    val profileImage: String? = null,
    // Banking details for students
    val cardNumber: String? = null,
    val cardExpiry: String? = null,
    val cardCvv: String? = null,
    val cardHolderName: String? = null,
    val bankName: String? = null,
    val accountNumber: String? = null
)