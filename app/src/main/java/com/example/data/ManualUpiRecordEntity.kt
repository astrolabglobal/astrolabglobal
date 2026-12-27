package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "manual_upi_records")
data class ManualUpiRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val upiReference: String,
  val normalizedRef: String,
  val payerName: String = "",
  val amountLabel: String = "",
  val paymentDate: String = "",
  val notes: String = "",
  val sourcePdfName: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
)
