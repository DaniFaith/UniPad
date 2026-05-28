package com.unipad.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.unipad.app.utils.Converters

@Entity(tableName = "listings")
@TypeConverters(Converters::class)
data class Listing(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val location: String,
    val price: Double,
    val type: String,
    val amenities: String,
    val availableDate: String,
    val deposit: Double,
    val imageUrls: List<String> = emptyList(),  // Multiple image URLs
    val landlordId: Int,
    val description: String,
    val bedrooms: Int,
    val bathrooms: Int,
    val size: Int,
    val reserved: Boolean = false,
    val reservedBy: Int? = null,
    val reservedDate: String? = null
)