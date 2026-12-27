package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BirthChartDao {
  @Query("SELECT * FROM birth_charts ORDER BY createdAtMillis DESC")
  fun getAllCharts(): Flow<List<BirthChartEntity>>

  @Query("SELECT * FROM birth_charts WHERE ownerUserId = :userId ORDER BY createdAtMillis DESC")
  fun getChartsForUser(userId: String): Flow<List<BirthChartEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertChart(chart: BirthChartEntity): Long

  @Query("DELETE FROM birth_charts WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM birth_charts WHERE id = :id AND ownerUserId = :userId")
  suspend fun deleteByIdForUser(id: Long, userId: String)

  @Query("DELETE FROM birth_charts")
  suspend fun deleteAll()
}
