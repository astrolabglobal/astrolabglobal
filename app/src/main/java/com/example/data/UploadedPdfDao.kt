package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UploadedPdfDao {
  @Query("SELECT * FROM uploaded_payment_pdfs ORDER BY serialNumber DESC")
  fun getAllPdfs(): Flow<List<UploadedPdfEntity>>

  @Query("SELECT * FROM uploaded_payment_pdfs ORDER BY serialNumber DESC LIMIT 1")
  suspend fun getLatestPdf(): UploadedPdfEntity?

  @Query("SELECT MAX(serialNumber) FROM uploaded_payment_pdfs")
  suspend fun getMaxSerialNumber(): Int?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPdf(pdf: UploadedPdfEntity): Long

  @Query("DELETE FROM uploaded_payment_pdfs WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM uploaded_payment_pdfs")
  suspend fun deleteAll()
}
