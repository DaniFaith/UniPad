package com.unipad.app.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.unipad.app.entities.SavedFilter

@Dao
interface SavedFilterDao {

    @Insert
    suspend fun saveFilter(filter: SavedFilter): Long

    @Query("SELECT * FROM saved_filters WHERE userId = :userId ORDER BY id DESC")
    suspend fun getFiltersByUser(userId: Int): List<SavedFilter>

    @Query("SELECT * FROM saved_filters WHERE id = :filterId")
    suspend fun getFilterById(filterId: Int): SavedFilter?

    @Update
    suspend fun updateFilter(filter: SavedFilter)

    @Delete
    suspend fun deleteFilter(filter: SavedFilter)

    @Query("DELETE FROM saved_filters WHERE userId = :userId")
    suspend fun deleteAllFilters(userId: Int)
}