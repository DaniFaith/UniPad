package com.unipad.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.unipad.app.dao.*
import com.unipad.app.entities.*

@Database(
    entities = [
        User::class,
        Listing::class,
        Reservation::class,
        Message::class,
        Payment::class,
        SavedFilter::class
    ],
    version = 50,  // MAJOR INCREASE
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun listingDao(): ListingDao
    abstract fun reservationDao(): ReservationDao
    abstract fun messageDao(): MessageDao
    abstract fun paymentDao(): PaymentDao
    abstract fun savedFilterDao(): SavedFilterDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "unipad_database"
                )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries() // TEMPORARY - FOR TESTING ONLY
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}