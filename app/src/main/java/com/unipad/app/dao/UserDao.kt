package com.unipad.app.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.unipad.app.entities.User

// Banking details data class
data class BankingDetails(
    val cardNumber: String? = null,
    val cardExpiry: String? = null,
    val cardHolderName: String? = null,
    val bankName: String? = null,
    val accountNumber: String? = null
)

@Dao
interface UserDao {

    @Insert
    suspend fun registerUser(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    suspend fun loginUser(email: String, password: String): User?

    @Query("SELECT * FROM users WHERE email = :email")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): User?

    @Query("SELECT * FROM users WHERE role = 'STUDENT'")
    suspend fun getAllStudents(): List<User>

    @Query("SELECT * FROM users WHERE role = 'LANDLORD'")
    suspend fun getAllLandlords(): List<User>

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT COUNT(*) FROM users WHERE role = 'STUDENT'")
    suspend fun getStudentCount(): Int

    // Banking details methods
    @Query("SELECT cardNumber, cardExpiry, cardHolderName, bankName, accountNumber FROM users WHERE id = :userId AND role = 'STUDENT'")
    suspend fun getBankingDetails(userId: Int): BankingDetails?

    @Query("UPDATE users SET cardNumber = :cardNumber, cardExpiry = :cardExpiry, cardCvv = :cardCvv, cardHolderName = :cardHolderName, bankName = :bankName, accountNumber = :accountNumber WHERE id = :userId")
    suspend fun updateBankingDetails(
        userId: Int,
        cardNumber: String?,
        cardExpiry: String?,
        cardCvv: String?,
        cardHolderName: String?,
        bankName: String?,
        accountNumber: String?
    )
}