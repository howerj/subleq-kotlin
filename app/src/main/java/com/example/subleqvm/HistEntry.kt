package com.example.subleqvm

import androidx.room.*
import java.io.Serializable

@Entity(tableName = "history_entries")
data class HistEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val line: String
) : Serializable

/*Usage:
val entry = HistEntry(line = "Baby fed 120ml via bottle")
HistDao.insert(entry)*/
