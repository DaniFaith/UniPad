package com.unipad.app.repository

import com.unipad.app.dao.PaymentDao
import com.unipad.app.entities.Payment

class PaymentRepository(private val paymentDao: PaymentDao) {

    suspend fun insertPayment(payment: Payment): Long {
        return paymentDao.insertPayment(payment)
    }

    suspend fun getPaymentsByUser(userId: Int): List<Payment> {
        return paymentDao.getPaymentsByUser(userId)
    }

    suspend fun getPaymentByReceipt(receiptNumber: String): Payment? {
        return paymentDao.getPaymentByReceipt(receiptNumber)
    }
}