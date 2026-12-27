package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WaitingListDao {
  @Query("SELECT * FROM waiting_list ORDER BY isConfirmed ASC, registeredAtMillis DESC")
  fun getAllEntries(): Flow<List<WaitingListEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEntry(entry: WaitingListEntity): Long

  @Query("UPDATE waiting_list SET isConfirmed = :confirmed, confirmedAtMillis = :confirmedAtMillis WHERE id = :id")
  suspend fun updateConfirmation(id: Long, confirmed: Boolean, confirmedAtMillis: Long?)

  @Query("UPDATE waiting_list SET paymentConfirmed = :paymentConfirmed, paymentConfirmedAtMillis = :paymentConfirmedAtMillis WHERE id = :id")
  suspend fun updatePaymentConfirmation(id: Long, paymentConfirmed: Boolean, paymentConfirmedAtMillis: Long?)

  @Query("SELECT MAX(serialNumber) FROM waiting_list")
  suspend fun getMaxPackageSerialNumber(): Int?

  @Query("UPDATE waiting_list SET paymentConfirmed = 1, isDuplicateRef = 0, paymentConfirmedAtMillis = :paymentConfirmedAtMillis, serialNumber = :serialNumber WHERE id = :id")
  suspend fun updatePaymentConfirmedWithSerial(id: Long, paymentConfirmedAtMillis: Long, serialNumber: Int)

  @Query("UPDATE waiting_list SET paymentConfirmed = 0, isDuplicateRef = 1, paymentConfirmedAtMillis = NULL, serialNumber = NULL WHERE id = :id")
  suspend fun markPaymentDuplicate(id: Long)

  @Query("UPDATE waiting_list SET phoneNumber = :phoneNumber, whatsappNumber = :whatsappNumber, emailAddress = :emailAddress WHERE id = :id")
  suspend fun updateContactDetails(id: Long, phoneNumber: String, whatsappNumber: String, emailAddress: String)

  @Query("DELETE FROM waiting_list WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM waiting_list")
  suspend fun deleteAll()
}
