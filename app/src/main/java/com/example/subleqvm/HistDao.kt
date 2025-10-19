package com.example.subleqvm

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: HistEntry)

    @Query("SELECT * FROM history_entries ORDER BY timestamp DESC")
    fun getAll(): Flow<List<HistEntry>>

    @Query("DELETE FROM history_entries")
    suspend fun deleteAll()
}