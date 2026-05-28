package com.unipad.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_filters")
data class SavedFilter(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val filterName: String,
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val location: String? = null,
    val propertyType: String? = null,
    val bedrooms: Int? = null,
    val availableFromDate: String? = null,
    val createdAt: String = "",
    val notifyWhenAvailable: Boolean = true
)