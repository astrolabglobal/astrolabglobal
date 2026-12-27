package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "uploaded_payment_pdfs")
data class UploadedPdfEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val serialNumber: Int,
  val uriString: String,
  val displayName: String,
  val uploadedAtMillis: Long = System.currentTimeMillis(),
)
