package com.unipad.app.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.unipad.app.entities.Payment

@Dao
interface PaymentDao {

    @Insert
    suspend fun insertPayment(payment: Payment): Long

    @Query("SELECT * FROM payments WHERE userId = :userId")
    suspend fun getPaymentsByUser(userId: Int): List<Payment>

    @Query("SELECT * FROM payments WHERE receiptNumber = :receiptNumber")
    suspend fun getPaymentByReceipt(receiptNumber: String): Payment?
}