package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import com.example.vastu.VastuCaptureResult
import com.example.vastu.VastuFormData
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "vastu_records")
data class VastuRecordEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val ownerUserId: String = "",
  val name: String,
  val address: String,
  val contactNumber: String,
  val facingCode: String = "",
  val facingNameEn: String = "",
  val facingNameHi: String = "",
  val azimuthDegrees: Float = 0f,
  val accuracyLabelEn: String = "",
  val latitude: Double? = null,
  val longitude: Double? = null,
  val screenshotFilePath: String = "",
  val screenshotFileName: String = "",
  val savedToGallery: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
) {
  fun toFormData(): VastuFormData {
    val cap = if (screenshotFilePath.isNotBlank() || facingCode.isNotBlank()) {
      VastuCaptureResult(
        filePath = screenshotFilePath,
        fileName = screenshotFileName,
        savedToGallery = savedToGallery,
        azimuthDegrees = azimuthDegrees,
        facingCode = facingCode,
        facingNameEn = facingNameEn,
        facingNameHi = facingNameHi,
        accuracyLabelEn = accuracyLabelEn,
        latitude = latitude,
        longitude = longitude,
        timestampMillis = createdAtMillis,
      )
    } else {
      null
    }
    val parsed = VastuFormData.parseAddressParts(address)
    return VastuFormData(
      id = id,
      name = name,
      address = address,
      houseNo = parsed.houseNo,
      floor = parsed.floor,
      roadColony = parsed.roadColony,
      city = parsed.city,
      state = parsed.state,
      country = parsed.country,
      contactNumber = contactNumber,
      promoterMode = parsed.promoterMode,
      promoterId = parsed.promoterId,
      capture = cap,
    )
  }

  companion object {
    fun fromFormData(
      formData: VastuFormData,
      ownerUserId: String,
      nowMillis: Long = System.currentTimeMillis(),
    ): VastuRecordEntity {
      val cap = formData.capture
      return VastuRecordEntity(
        id = formData.id,
        ownerUserId = ownerUserId,
        name = formData.name.trim(),
        address = formData.composeFullAddress(),
        contactNumber = formData.contactNumber.trim(),
        facingCode = cap?.facingCode.orEmpty(),
        facingNameEn = cap?.facingNameEn.orEmpty(),
        facingNameHi = cap?.facingNameHi.orEmpty(),
        azimuthDegrees = cap?.azimuthDegrees ?: 0f,
        accuracyLabelEn = cap?.accuracyLabelEn.orEmpty(),
        latitude = cap?.latitude,
        longitude = cap?.longitude,
        screenshotFilePath = cap?.filePath.orEmpty(),
        screenshotFileName = cap?.fileName.orEmpty(),
        savedToGallery = cap?.savedToGallery ?: false,
        createdAtMillis = cap?.timestampMillis ?: nowMillis,
      )
    }
  }
}

@Dao
interface VastuRecordDao {
  @Query("SELECT * FROM vastu_records ORDER BY createdAtMillis DESC, id DESC")
  fun getAllRecords(): Flow<List<VastuRecordEntity>>

  @Query("SELECT * FROM vastu_records WHERE ownerUserId = :userId ORDER BY createdAtMillis DESC, id DESC")
  fun getRecordsForUser(userId: String): Flow<List<VastuRecordEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertRecord(record: VastuRecordEntity): Long

  @Query("DELETE FROM vastu_records WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM vastu_records WHERE id = :id AND ownerUserId = :userId")
  suspend fun deleteByIdForUser(id: Long, userId: String)

  @Query("DELETE FROM vastu_records")
  suspend fun deleteAll()
}
