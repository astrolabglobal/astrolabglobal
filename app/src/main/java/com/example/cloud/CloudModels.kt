package com.example.cloud

import android.util.Log
import androidx.annotation.Keep
import com.example.astrology.BirthChartMeta
import com.example.data.WaitingListEntity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

const val PARENT_ADMIN_EMAIL = "888healthcaresystems@gmail.com"

enum class OperationType(val value: String) {
  CREATE("create"),
  UPDATE("update"),
  DELETE("delete"),
  LIST("list"),
  GET("get"),
  WRITE("write"),
}

fun handleFirestoreError(
  exception: Throwable,
  operationType: OperationType,
  path: String?,
): String {
  val causes = generateSequence(exception) { it.cause }
  val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
    ?: causes.firstOrNull { it !is CancellationException }
    ?: exception

  val auth = FirebaseAuth.getInstance()
  val currentUser = auth.currentUser

  val providerInfoList = currentUser?.providerData?.map { provider ->
    JSONObject().apply {
      put("providerId", provider.providerId)
      put("email", provider.email)
    }
  } ?: emptyList()

  val authInfoJson = JSONObject().apply {
    put("userId", currentUser?.uid)
    put("email", currentUser?.email)
    put("emailVerified", currentUser?.isEmailVerified)
    put("tenantId", currentUser?.tenantId)
    put("providerInfo", JSONArray(providerInfoList))
  }

  val errorInfoJson = JSONObject().apply {
    put("error", rootError.message ?: rootError.toString())
    put("operationType", operationType.value)
    put("path", path)
    put("authInfo", authInfoJson)
  }

  val jsonString = errorInfoJson.toString()
  Log.e("FirestoreError", "Firestore Error: $jsonString")
  return jsonString
}

@Keep
@IgnoreExtraProperties
data class SharedChartDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val ownerEmail: String = "",
  val ownerName: String = "",
  val localChartId: Long = 0L,
  val name: String = "",
  val year: Long = 2000L,
  val month: Long = 1L,
  val day: Long = 1L,
  val hour: Long = 12L,
  val minute: Long = 0L,
  val utcOffsetMinutes: Long = 330L,
  val latitude: Double = 28.6139,
  val longitude: Double = 77.2090,
  val locationName: String = "",
  val notes: String = "",
  val seenByParent: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toBirthChartMeta(localId: Long = 0L): BirthChartMeta {
    val lines = notes.lines()
    val extractedPhone = lines
      .firstOrNull { it.trim().startsWith("WhatsApp Phone:", ignoreCase = true) }
      ?.substringAfter(":")
      ?.trim()
      .orEmpty()
    val cleanNotes = lines
      .filterNot { it.trim().startsWith("WhatsApp Phone:", ignoreCase = true) }
      .joinToString("\n")
      .trim()
    return BirthChartMeta(
      id = localId,
      name = name,
      year = year.toInt().coerceIn(1800, 2200),
      month = month.toInt().coerceIn(1, 12),
      day = day.toInt().coerceIn(1, 31),
      hour = hour.toInt().coerceIn(0, 23),
      minute = minute.toInt().coerceIn(0, 59),
      utcOffsetMinutes = utcOffsetMinutes.toInt().coerceIn(-840, 840),
      latitude = latitude.coerceIn(-90.0, 90.0),
      longitude = longitude.coerceIn(-180.0, 180.0),
      locationName = locationName,
      notes = buildString {
        if (cleanNotes.isNotBlank()) append(cleanNotes)
        if (ownerEmail.isNotBlank() && !cleanNotes.contains(ownerEmail)) {
          if (isNotEmpty()) append("\n")
          append("Synced from: ${ownerName.ifBlank { ownerEmail }} ($ownerEmail)")
        }
      },
      phoneNumber = extractedPhone,
      isCurrentSky = false,
    )
  }
}

@Keep
@IgnoreExtraProperties
data class MasterDbCloudDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val ownerEmail: String = "",
  val personName: String = "",
  val birthDetails: String = "",
  val packageId: String = "",
  val packageTitle: String = "",
  val priceLabel: String = "",
  val durationDays: Long = 14L,
  val phoneNumber: String = "",
  val whatsappNumber: String = "",
  val emailAddress: String = "",
  val concernsSummary: String = "",
  val notes: String = "",
  val paymentReference: String = "",
  val gpayNumber: String = "9855892912",
  val paymentConfirmed: Boolean = false,
  val paymentConfirmedAtMillis: Long = 0L,
  val confirmed: Boolean = false,
  val confirmedAtMillis: Long = 0L,
  val registeredAtMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toWaitingListEntity(syntheticId: Long): WaitingListEntity = WaitingListEntity(
    id = syntheticId,
    chartId = -1L,
    personName = personName.ifBlank { "Unnamed" },
    birthDetails = birthDetails,
    packageId = packageId.ifBlank { "starter" },
    packageTitle = packageTitle.ifBlank { "Starter Pack" },
    priceLabel = priceLabel,
    durationDays = durationDays.toInt().coerceIn(1, 366),
    phoneNumber = phoneNumber,
    whatsappNumber = whatsappNumber.ifBlank { phoneNumber },
    emailAddress = emailAddress.ifBlank { ownerEmail },
    registeredAtMillis = registeredAtMillis.takeIf { it > 0L } ?: (createdAt?.toDate()?.time ?: System.currentTimeMillis()),
    isConfirmed = confirmed,
    confirmedAtMillis = confirmedAtMillis.takeIf { it > 0L },
    concernsSummary = concernsSummary,
    notes = notes,
    paymentConfirmed = paymentConfirmed,
    paymentConfirmedAtMillis = paymentConfirmedAtMillis.takeIf { it > 0L },
    paymentReference = paymentReference,
    gpayNumber = gpayNumber.ifBlank { "9855892912" },
    isDuplicateRef = false,
    serialNumber = null,
    vastuRecordId = -1L,
  )
}

@Keep
@IgnoreExtraProperties
data class ManualUpiCloudDoc(
  @DocumentId val id: String = "",
  val upiReference: String = "",
  val normalizedRef: String = "",
  val payerName: String = "",
  val amountLabel: String = "",
  val paymentDate: String = "",
  val sourcePdfName: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
) {
  fun toManualUpiRecordEntity(syntheticId: Long): com.example.data.ManualUpiRecordEntity =
    com.example.data.ManualUpiRecordEntity(
      id = syntheticId,
      upiReference = upiReference,
      normalizedRef = normalizedRef.ifBlank { upiReference.uppercase().replace(Regex("[^A-Z0-9]"), "") },
      payerName = payerName,
      amountLabel = amountLabel,
      paymentDate = paymentDate,
      sourcePdfName = sourcePdfName,
      createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    )
}

@Keep
@IgnoreExtraProperties
data class MasterCommandDoc(
  @DocumentId val id: String = "",
  val commandId: String = "",
  val action: String = "",
  val issuedBy: String = "",
  val issuedAtMillis: Long = 0L,
  val note: String = "",
  @ServerTimestamp val updatedAt: Timestamp? = null,
)
