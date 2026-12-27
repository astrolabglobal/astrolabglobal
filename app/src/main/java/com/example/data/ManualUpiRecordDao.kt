package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ManualUpiRecordDao {
  @Query("SELECT * FROM manual_upi_records ORDER BY createdAtMillis DESC")
  fun getAllRecords(): Flow<List<ManualUpiRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRecord(record: ManualUpiRecordEntity): Long

  @Query("DELETE FROM manual_upi_records WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM manual_upi_records")
  suspend fun deleteAll()
}
