package com.example.nammashasane.data.dao

import androidx.room.*
import com.example.nammashasane.data.entity.Shasane
import kotlinx.coroutines.flow.Flow

@Dao
interface ShasaneDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShasane(shasane: Shasane)

    // --- NEW: Added Update Function ---
    @Update
    suspend fun updateShasane(shasane: Shasane)

    @Query("SELECT * FROM shasane_table ORDER BY id DESC")
    fun getAllShasanes(): Flow<List<Shasane>>

    @Query("SELECT * FROM shasane_table WHERE id = :id")
    suspend fun getShasaneById(id: Int): Shasane?

    @Query("SELECT * FROM shasane_table WHERE title LIKE '%' || :searchQuery || '%' OR description LIKE '%' || :searchQuery || '%'")
    fun searchShasanes(searchQuery: String): Flow<List<Shasane>>

    @Delete
    suspend fun delete(shasane: Shasane)
}