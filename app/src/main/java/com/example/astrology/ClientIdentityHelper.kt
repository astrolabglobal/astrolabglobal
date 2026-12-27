package com.example.astrology

import com.example.data.WaitingListEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Generates unique readable Client IDs (e.g., AST-26-481K2) and formats/extracts
 * structured metadata inside notes/birthDetails so both Room and Firestore remain
 * 100% compatible with existing schema rules.
 */
object ClientIdentityHelper {

  const val CLIENT_ID_PREFIX = "Client ID:"
  const val BIRTH_ACCURACY_PREFIX = "Birth Accuracy:"
  const val CLIENT_PHOTO_PREFIX = "Client Photo:"
  const val PACKAGE_REPORT_PREFIX = "Package Report:"
  const val GROUP_ID_PREFIX = "Group ID:"
  const val GROUP_EMAIL_PREFIX = "Group Email:"
  const val PROMOTER_REF_PREFIX = "Promoter Ref:"
  const val REFERRER_NAME_PREFIX = "Referrer Name:"
  const val REFERRER_COLUMN_PREFIX = "Referrer Column:"
  const val REPEAT_PACKAGE_PREFIX = "Repeat Package:"
  const val RECORD_KEY_PREFIX = "Record Key:"
  const val TESTIMONY_PREFIX = "Testimony:"

  fun generateClientId(
    personName: String,
    phoneNumber: String = "",
    timestampMillis: Long = System.currentTimeMillis(),
  ): String {
    val yy = SimpleDateFormat("yy", Locale.US).format(Date(timestampMillis))
    val cleanName = personName.uppercase(Locale.US).filter { it.isLetterOrDigit() }
    val nameCode = cleanName.take(2).padEnd(2, 'X')
    val seed = "${personName.trim().lowercase(Locale.US)}|${phoneNumber.filter(Char::isDigit)}|$timestampMillis"
    val hashNum = (abs(seed.hashCode()) % 9000) + 1000
    return "AST-$yy-$nameCode$hashNum"
  }

  /**
   * Extracts an existing Client ID from an entry's notes or deterministically builds one
   * for legacy records so every Master DB card always shows a unique ID.
   */
  fun resolveClientId(entry: WaitingListEntity): String {
    extractField(entry.notes, CLIENT_ID_PREFIX)?.let { if (it.isNotBlank()) return it }
    extractField(entry.birthDetails, CLIENT_ID_PREFIX)?.let { if (it.isNotBlank()) return it }
    return if (entry.serialNumber != null) {
      "AST-PKG-${entry.serialNumber}"
    } else {
      val cleanName = entry.personName.uppercase(Locale.US).filter { it.isLetterOrDigit() }.take(2).padEnd(2, 'X')
      val hash = (abs("${entry.id}|${entry.personName}|${entry.registeredAtMillis}".hashCode()) % 9000) + 1000
      "AST-$cleanName-$hash"
    }
  }

  fun extractField(source: String, prefix: String): String? {
    return source.lineSequence()
      .map { it.trim() }
      .firstOrNull { it.startsWith(prefix, ignoreCase = true) }
      ?.substringAfter(prefix)
      ?.trim()
      ?.takeIf { it.isNotBlank() }
  }

  fun withClientMetadata(
    existingNotes: String,
    clientId: String,
    packageTitle: String = "",
    birthAccuracyNote: String = "",
    clientPhotoPath: String = "",
    groupId: String = "",
    groupEmail: String = "",
    promoterRef: String = "",
    referrerName: String = "",
    referrerColumn: String = "",
    repeatPackageLabel: String = "",
    recordKey: String = "",
    testimony: String = "",
  ): String {
    val cleanedLines = existingNotes.lineSequence()
      .map { it.trim() }
      .filter { line ->
        line.isNotBlank() &&
          !line.startsWith(CLIENT_ID_PREFIX, ignoreCase = true) &&
          (birthAccuracyNote.isBlank() || !line.startsWith(BIRTH_ACCURACY_PREFIX, ignoreCase = true)) &&
          (clientPhotoPath.isBlank() || !line.startsWith(CLIENT_PHOTO_PREFIX, ignoreCase = true)) &&
          (packageTitle.isBlank() || !line.startsWith(PACKAGE_REPORT_PREFIX, ignoreCase = true)) &&
          (groupId.isBlank() || !line.startsWith(GROUP_ID_PREFIX, ignoreCase = true)) &&
          (groupEmail.isBlank() || !line.startsWith(GROUP_EMAIL_PREFIX, ignoreCase = true)) &&
          (promoterRef.isBlank() || !line.startsWith(PROMOTER_REF_PREFIX, ignoreCase = true)) &&
          (referrerName.isBlank() || !line.startsWith(REFERRER_NAME_PREFIX, ignoreCase = true)) &&
          (referrerColumn.isBlank() || !line.startsWith(REFERRER_COLUMN_PREFIX, ignoreCase = true)) &&
          (repeatPackageLabel.isBlank() || !line.startsWith(REPEAT_PACKAGE_PREFIX, ignoreCase = true)) &&
          (recordKey.isBlank() || !line.startsWith(RECORD_KEY_PREFIX, ignoreCase = true)) &&
          (testimony.isBlank() || !line.startsWith(TESTIMONY_PREFIX, ignoreCase = true))
      }
      .toList()

    return buildString {
      append("$CLIENT_ID_PREFIX $clientId")
      if (groupId.isNotBlank()) {
        append("\n$GROUP_ID_PREFIX $groupId")
      }
      if (groupEmail.isNotBlank()) {
        append("\n$GROUP_EMAIL_PREFIX $groupEmail")
      }
      if (promoterRef.isNotBlank()) {
        append("\n$PROMOTER_REF_PREFIX $promoterRef")
      }
      if (referrerName.isNotBlank()) {
        append("\n$REFERRER_NAME_PREFIX $referrerName")
      }
      if (referrerColumn.isNotBlank()) {
        append("\n$REFERRER_COLUMN_PREFIX $referrerColumn")
      }
      if (repeatPackageLabel.isNotBlank()) {
        append("\n$REPEAT_PACKAGE_PREFIX $repeatPackageLabel")
      }
      if (recordKey.isNotBlank()) {
        append("\n$RECORD_KEY_PREFIX $recordKey")
      }
      if (testimony.isNotBlank()) {
        append("\n$TESTIMONY_PREFIX ${testimony.replace("\n", " ").trim()}")
      }
      if (packageTitle.isNotBlank()) {
        append("\n$PACKAGE_REPORT_PREFIX $packageTitle")
      }
      if (birthAccuracyNote.isNotBlank()) {
        append("\n$BIRTH_ACCURACY_PREFIX $birthAccuracyNote")
      }
      if (clientPhotoPath.isNotBlank()) {
        append("\n$CLIENT_PHOTO_PREFIX $clientPhotoPath")
      }
      if (cleanedLines.isNotEmpty()) {
        append("\n")
        append(cleanedLines.joinToString("\n"))
      }
    }.take(980)
  }

  fun appendPromoterRefToNotes(
    existingNotes: String,
    promoterRef: String,
  ): String {
    val cleanRef = promoterRef.trim().uppercase(Locale.US)
    val preserved = existingNotes.lineSequence()
      .map { it.trim() }
      .filter { it.isNotBlank() && !it.startsWith(PROMOTER_REF_PREFIX, ignoreCase = true) }
      .toList()

    return buildString {
      if (cleanRef.isNotBlank()) {
        append("$PROMOTER_REF_PREFIX $cleanRef")
      }
      if (preserved.isNotEmpty()) {
        if (isNotEmpty()) append("\n")
        append(preserved.joinToString("\n"))
      }
    }.take(950)
  }

  fun appendBirthAccuracyToNotes(
    existingNotes: String,
    accuracyLabel: String,
    clientPhotoPath: String? = null,
  ): String {
    val preserved = existingNotes.lineSequence()
      .map { it.trim() }
      .filter {
        it.isNotBlank() &&
          !it.startsWith(BIRTH_ACCURACY_PREFIX, ignoreCase = true) &&
          !it.startsWith(CLIENT_PHOTO_PREFIX, ignoreCase = true)
      }
      .toList()

    return buildString {
      append("$BIRTH_ACCURACY_PREFIX $accuracyLabel")
      if (!clientPhotoPath.isNullOrBlank()) {
        append("\n$CLIENT_PHOTO_PREFIX $clientPhotoPath")
      }
      if (preserved.isNotEmpty()) {
        append("\n")
        append(preserved.joinToString("\n"))
      }
    }.take(950)
  }
}
