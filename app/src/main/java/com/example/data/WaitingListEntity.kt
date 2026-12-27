package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "waiting_list")
data class WaitingListEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val chartId: Long = -1L,
  val personName: String,
  val birthDetails: String,
  val packageId: String,
  val packageTitle: String,
  val priceLabel: String,
  val durationDays: Int,
  val phoneNumber: String = "",
  val whatsappNumber: String = "",
  val emailAddress: String = "",
  val registeredAtMillis: Long = System.currentTimeMillis(),
  val isConfirmed: Boolean = false,
  val confirmedAtMillis: Long? = null,
  val concernsSummary: String = "",
  val notes: String = "",
  val paymentConfirmed: Boolean = false,
  val paymentConfirmedAtMillis: Long? = null,
  val paymentReference: String = "",
  val gpayNumber: String = "9855892912",
  val isDuplicateRef: Boolean = false,
  val serialNumber: Int? = null,
  val vastuRecordId: Long = -1L,
)
