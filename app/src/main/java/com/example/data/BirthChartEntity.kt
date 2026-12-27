package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.astrology.BirthChartMeta

@Entity(tableName = "birth_charts")
data class BirthChartEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val year: Int,
  val month: Int,
  val day: Int,
  val hour: Int,
  val minute: Int,
  val utcOffsetMinutes: Int,
  val latitude: Double,
  val longitude: Double,
  val locationName: String,
  val notes: String = "",
  val createdAtMillis: Long = System.currentTimeMillis(),
  val ownerUserId: String = "",
  val phoneNumber: String = "",
) {
  fun toMeta(): BirthChartMeta = BirthChartMeta(
    id = id,
    name = name,
    year = year,
    month = month,
    day = day,
    hour = hour,
    minute = minute,
    utcOffsetMinutes = utcOffsetMinutes,
    latitude = latitude,
    longitude = longitude,
    locationName = locationName,
    notes = notes,
    phoneNumber = phoneNumber,
    isCurrentSky = false,
  )

  companion object {
    fun fromMeta(meta: BirthChartMeta, ownerUserId: String = ""): BirthChartEntity = BirthChartEntity(
      id = if (meta.id > 0L) meta.id else 0L,
      name = meta.name.trim(),
      year = meta.year,
      month = meta.month,
      day = meta.day,
      hour = meta.hour,
      minute = meta.minute,
      utcOffsetMinutes = meta.utcOffsetMinutes,
      latitude = meta.latitude,
      longitude = meta.longitude,
      locationName = meta.locationName.trim(),
      notes = meta.notes.trim(),
      ownerUserId = ownerUserId,
      phoneNumber = meta.phoneNumber.trim(),
    )
  }
}
