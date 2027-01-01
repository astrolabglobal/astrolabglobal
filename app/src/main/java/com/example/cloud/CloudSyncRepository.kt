package com.example.cloud

import android.content.Context
import com.example.R
import com.example.astrology.BirthChartMeta
import com.example.data.ManualUpiRecordEntity
import com.example.data.WaitingListEntity
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSyncRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id),
    ),
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing cloud sync.")
  }

  fun isCurrentUserParent(): Boolean {
    val user = auth.currentUser ?: return false
    return user.isEmailVerified && user.email.equals(PARENT_ADMIN_EMAIL, ignoreCase = true)
  }

  fun observeSharedCharts(
    userId: String,
    isParent: Boolean,
    userEmail: String = auth.currentUser?.email.orEmpty(),
  ): Flow<List<SharedChartDoc>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val normEmail = userEmail.trim().lowercase()
    val mergedFlow: Flow<List<SharedChartDoc>> = if (isParent) {
      db.collection(COLLECTION_SHARED_CHARTS).snapshots().map { snapshot ->
        snapshot.toObjects(SharedChartDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
    } else {
      val uidFlow = db.collection(COLLECTION_SHARED_CHARTS)
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(SharedChartDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
      if (normEmail.isNotBlank() && auth.currentUser?.isEmailVerified == true) {
        val emailFlow = db.collection(COLLECTION_SHARED_CHARTS)
          .whereEqualTo("ownerEmail", normEmail)
          .snapshots()
          .map { snapshot ->
            snapshot.toObjects(SharedChartDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          }
          .catch { emit(emptyList()) }
        combine(uidFlow, emailFlow) { byUid, byEmail ->
          (byUid + byEmail).associateBy { it.id }.values.toList()
        }
      } else {
        uidFlow
      }
    }
    emitAll(
      mergedFlow
        .map { list -> list.sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L } }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_SHARED_CHARTS)
          }
          throw error
        },
    )
  }

  suspend fun upsertSharedChart(meta: BirthChartMeta, localId: Long): Result<Unit> {
    var docPath = COLLECTION_SHARED_CHARTS
    return try {
      val user = auth.currentUser ?: error("User must be signed in with Google before syncing.")
      val uid = user.uid
      val safeLocalId = localId.coerceAtLeast(0L)
      val docId = sanitizeDocId("${uid}_${safeLocalId}")
      val docRef = db.collection(COLLECTION_SHARED_CHARTS).document(docId)
      docPath = docRef.path

      val cleanName = meta.name.trim().take(120).ifEmpty { "Unnamed Chart" }
      val cleanLocation = meta.locationName.trim().take(200).ifEmpty { "Unknown Location" }
      val rawPhone = meta.phoneNumber.trim().take(40)
      val cleanNotes = buildString {
        if (rawPhone.isNotBlank()) {
          append("WhatsApp Phone: ")
          append(rawPhone)
        }
        val trimmedNotes = meta.notes.trim()
        if (trimmedNotes.isNotBlank() && !trimmedNotes.contains("WhatsApp Phone:", ignoreCase = true)) {
          if (isNotEmpty()) append("\n")
          append(trimmedNotes)
        } else if (trimmedNotes.isNotBlank() && rawPhone.isBlank()) {
          append(trimmedNotes)
        }
      }.take(2000)
      val ownerName = (user.displayName ?: "").trim().take(120)
      val ownerEmail = (user.email ?: "").trim().lowercase().take(200)

      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "ownerName" to ownerName,
            "name" to cleanName,
            "year" to meta.year.toLong().coerceIn(1800L, 2200L),
            "month" to meta.month.toLong().coerceIn(1L, 12L),
            "day" to meta.day.toLong().coerceIn(1L, 31L),
            "hour" to meta.hour.toLong().coerceIn(0L, 23L),
            "minute" to meta.minute.toLong().coerceIn(0L, 59L),
            "utcOffsetMinutes" to meta.utcOffsetMinutes.toLong().coerceIn(-840L, 840L),
            "latitude" to meta.latitude.coerceIn(-90.0, 90.0),
            "longitude" to meta.longitude.coerceIn(-180.0, 180.0),
            "locationName" to cleanLocation,
            "notes" to cleanNotes,
            "seenByParent" to false,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "ownerEmail" to ownerEmail,
            "ownerName" to ownerName,
            "localChartId" to safeLocalId,
            "name" to cleanName,
            "year" to meta.year.toLong().coerceIn(1800L, 2200L),
            "month" to meta.month.toLong().coerceIn(1L, 12L),
            "day" to meta.day.toLong().coerceIn(1L, 31L),
            "hour" to meta.hour.toLong().coerceIn(0L, 23L),
            "minute" to meta.minute.toLong().coerceIn(0L, 59L),
            "utcOffsetMinutes" to meta.utcOffsetMinutes.toLong().coerceIn(-840L, 840L),
            "latitude" to meta.latitude.coerceIn(-90.0, 90.0),
            "longitude" to meta.longitude.coerceIn(-180.0, 180.0),
            "locationName" to cleanLocation,
            "notes" to cleanNotes,
            "seenByParent" to false,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun markChartSeenByParent(chartDocId: String): Result<Unit> {
    var docPath = "$COLLECTION_SHARED_CHARTS/$chartDocId"
    return try {
      requireUserId()
      val docRef = db.collection(COLLECTION_SHARED_CHARTS).document(chartDocId)
      docPath = docRef.path
      docRef.update(
        mapOf(
          "seenByParent" to true,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteSharedChart(localChartId: Long): Result<Unit> {
    val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
    val docId = sanitizeDocId("${uid}_${localChartId.coerceAtLeast(0L)}")
    return deleteSharedChartByDocId(docId)
  }

  suspend fun deleteSharedChartByDocId(docId: String): Result<Unit> {
    if (auth.currentUser?.uid == null || docId.isBlank()) return Result.success(Unit)
    val docRef = db.collection(COLLECTION_SHARED_CHARTS).document(docId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path)
      Result.failure(e)
    }
  }

  fun observeMasterDb(
    userId: String,
    isParent: Boolean,
    userEmail: String = auth.currentUser?.email.orEmpty(),
  ): Flow<List<MasterDbCloudDoc>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val normEmail = userEmail.trim().lowercase()
    val mergedFlow: Flow<List<MasterDbCloudDoc>> = if (isParent) {
      db.collection(COLLECTION_MASTER_DB).snapshots().map { snapshot ->
        snapshot.toObjects(MasterDbCloudDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
      }
    } else {
      val uidFlow = db.collection(COLLECTION_MASTER_DB)
        .whereEqualTo("userId", userId)
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(MasterDbCloudDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
      if (normEmail.isNotBlank() && auth.currentUser?.isEmailVerified == true) {
        val ownerEmailFlow = db.collection(COLLECTION_MASTER_DB)
          .whereEqualTo("ownerEmail", normEmail)
          .snapshots()
          .map { snapshot ->
            snapshot.toObjects(MasterDbCloudDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          }
          .catch { emit(emptyList()) }
        val regEmailFlow = db.collection(COLLECTION_MASTER_DB)
          .whereEqualTo("emailAddress", normEmail)
          .snapshots()
          .map { snapshot ->
            snapshot.toObjects(MasterDbCloudDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          }
          .catch { emit(emptyList()) }
        combine(uidFlow, ownerEmailFlow, regEmailFlow) { byUid, byOwner, byReg ->
          (byUid + byOwner + byReg).associateBy { it.id }.values.toList()
        }
      } else {
        uidFlow
      }
    }
    emitAll(
      mergedFlow
        .map { list -> list.sortedByDescending { it.registeredAtMillis } }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_MASTER_DB)
          }
          throw error
        },
    )
  }

  suspend fun submitMasterDbEntry(entry: WaitingListEntity): Result<String> {
    var docPath = COLLECTION_MASTER_DB
    return try {
      val user = auth.currentUser ?: error("User must be signed in with Google before saving.")
      val docRef = db.collection(COLLECTION_MASTER_DB).document()
      docPath = docRef.path
      val isAdmin = isCurrentUserParent()
      val signedInEmail = (user.email ?: "").trim().lowercase()
      val rawEntryEmail = entry.emailAddress.trim().lowercase()
      val normalizedEmailAddress = rawEntryEmail.ifBlank { signedInEmail }.take(200)
      val normalizedOwnerEmail = (if (isAdmin) signedInEmail else signedInEmail.ifBlank { rawEntryEmail }).take(200)

      val payload = mapOf(
        "userId" to user.uid,
        "ownerEmail" to normalizedOwnerEmail,
        "personName" to entry.personName.trim().take(120).ifEmpty { "Unnamed" },
        "birthDetails" to entry.birthDetails.trim().take(400),
        "packageId" to entry.packageId.trim().take(40).ifEmpty { "starter" },
        "packageTitle" to entry.packageTitle.trim().take(100).ifEmpty { "Starter Pack" },
        "priceLabel" to entry.priceLabel.trim().take(40),
        "durationDays" to entry.durationDays.toLong().coerceIn(1L, 366L),
        "phoneNumber" to entry.phoneNumber.trim().take(40),
        "whatsappNumber" to entry.whatsappNumber.trim().take(40),
        "emailAddress" to normalizedEmailAddress,
        "concernsSummary" to entry.concernsSummary.trim().take(500),
        "notes" to entry.notes.trim().take(1000),
        "paymentReference" to entry.paymentReference.trim().take(120),
        "gpayNumber" to entry.gpayNumber.trim().take(40),
        "paymentConfirmed" to (if (isAdmin) entry.paymentConfirmed else false),
        "paymentConfirmedAtMillis" to (if (isAdmin) (entry.paymentConfirmedAtMillis ?: 0L).coerceAtLeast(0L) else 0L),
        "confirmed" to (if (isAdmin) entry.isConfirmed else false),
        "confirmedAtMillis" to (if (isAdmin) (entry.confirmedAtMillis ?: 0L).coerceAtLeast(0L) else 0L),
        "registeredAtMillis" to entry.registeredAtMillis.coerceAtLeast(0L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateMasterDbConfirmation(
    docId: String,
    confirmed: Boolean? = null,
    confirmedAtMillis: Long? = null,
    paymentConfirmed: Boolean? = null,
    paymentConfirmedAtMillis: Long? = null,
  ): Result<Unit> {
    if (!isCurrentUserParent() || docId.isBlank()) return Result.success(Unit)
    val docRef = db.collection(COLLECTION_MASTER_DB).document(docId)
    val patch = mutableMapOf<String, Any>(
      "updatedAt" to FieldValue.serverTimestamp(),
    )
    if (confirmed != null) patch["confirmed"] = confirmed
    if (confirmedAtMillis != null) patch["confirmedAtMillis"] = confirmedAtMillis.coerceAtLeast(0L)
    if (paymentConfirmed != null) patch["paymentConfirmed"] = paymentConfirmed
    if (paymentConfirmedAtMillis != null) patch["paymentConfirmedAtMillis"] = paymentConfirmedAtMillis.coerceAtLeast(0L)
    return try {
      docRef.update(patch).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path)
      Result.failure(e)
    }
  }

  suspend fun fetchMasterDbOnce(
    userId: String,
    isParent: Boolean,
    userEmail: String = auth.currentUser?.email.orEmpty(),
  ): Result<List<MasterDbCloudDoc>> {
    if (userId.isBlank()) return Result.success(emptyList())
    val normEmail = userEmail.trim().lowercase()
    return try {
      val docsById = linkedMapOf<String, MasterDbCloudDoc>()
      if (isParent) {
        val snapshot = db.collection(COLLECTION_MASTER_DB).get(com.google.firebase.firestore.Source.SERVER).await()
        snapshot.toObjects(MasterDbCloudDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          .forEach { docsById[it.id] = it }
      } else {
        val queries = mutableListOf(
          db.collection(COLLECTION_MASTER_DB).whereEqualTo("userId", userId),
        )
        if (normEmail.isNotBlank() && auth.currentUser?.isEmailVerified == true) {
          queries.add(db.collection(COLLECTION_MASTER_DB).whereEqualTo("ownerEmail", normEmail))
          queries.add(db.collection(COLLECTION_MASTER_DB).whereEqualTo("emailAddress", normEmail))
        }
        for (q in queries) {
          runCatching {
            q.get(com.google.firebase.firestore.Source.SERVER).await()
              .toObjects(MasterDbCloudDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
              .forEach { docsById[it.id] = it }
          }
        }
      }
      Result.success(docsById.values.sortedByDescending { it.registeredAtMillis })
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.LIST, COLLECTION_MASTER_DB)
      Result.failure(e)
    }
  }

  suspend fun updateMasterDbContactDetails(
    docId: String,
    phoneNumber: String,
    whatsappNumber: String,
    emailAddress: String,
  ): Result<Unit> {
    if (!isCurrentUserParent() || docId.isBlank()) return Result.success(Unit)
    val docRef = db.collection(COLLECTION_MASTER_DB).document(docId)
    return try {
      docRef.update(
        mapOf(
          "phoneNumber" to phoneNumber.trim().take(40),
          "whatsappNumber" to whatsappNumber.trim().take(40),
          "emailAddress" to emailAddress.trim().lowercase().take(200),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path)
      Result.failure(e)
    }
  }

  suspend fun normalizeMasterDbEmailsCloud(
    docId: String,
    ownerEmail: String,
    emailAddress: String,
  ): Result<Unit> {
    if (!isCurrentUserParent() || docId.isBlank()) return Result.success(Unit)
    val docRef = db.collection(COLLECTION_MASTER_DB).document(docId)
    return try {
      docRef.update(
        mapOf(
          "ownerEmail" to ownerEmail.trim().lowercase().take(200),
          "emailAddress" to emailAddress.trim().lowercase().take(200),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path)
      Result.failure(e)
    }
  }

  suspend fun normalizeSharedChartEmailCloud(
    docId: String,
    ownerEmail: String,
  ): Result<Unit> {
    if (!isCurrentUserParent() || docId.isBlank()) return Result.success(Unit)
    val docRef = db.collection(COLLECTION_SHARED_CHARTS).document(docId)
    return try {
      docRef.update(
        mapOf(
          "ownerEmail" to ownerEmail.trim().lowercase().take(200),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docRef.path)
      Result.failure(e)
    }
  }

  suspend fun deleteMasterDbEntry(docId: String): Result<Unit> {
    if (!isCurrentUserParent() || docId.isBlank()) return Result.success(Unit)
    val docRef = db.collection(COLLECTION_MASTER_DB).document(docId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path)
      Result.failure(e)
    }
  }

  fun observeManualUpiRecords(isParent: Boolean): Flow<List<ManualUpiCloudDoc>> = flow {
    if (!isParent) {
      emit(emptyList())
      return@flow
    }
    emitAll(
      db.collection(COLLECTION_MANUAL_UPI).snapshots()
        .map { snapshot ->
          snapshot.toObjects(ManualUpiCloudDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && isCurrentUserParent()) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, COLLECTION_MANUAL_UPI)
          }
          throw error
        },
    )
  }

  suspend fun addManualUpiRecordCloud(record: ManualUpiRecordEntity): Result<Unit> {
    if (!isCurrentUserParent()) return Result.success(Unit)
    val docId = sanitizeDocId("upi_${record.normalizedRef}")
    val docRef = db.collection(COLLECTION_MANUAL_UPI).document(docId)
    return try {
      docRef.set(
        mapOf(
          "upiReference" to record.upiReference.trim().take(120),
          "normalizedRef" to record.normalizedRef.trim().take(120),
          "payerName" to record.payerName.trim().take(120),
          "amountLabel" to record.amountLabel.trim().take(40),
          "paymentDate" to record.paymentDate.trim().take(120),
          "sourcePdfName" to record.sourcePdfName.trim().take(200),
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docRef.path)
      Result.failure(e)
    }
  }

  suspend fun deleteManualUpiRecordCloud(normalizedRef: String): Result<Unit> {
    if (!isCurrentUserParent()) return Result.success(Unit)
    val docId = sanitizeDocId("upi_$normalizedRef")
    val docRef = db.collection(COLLECTION_MANUAL_UPI).document(docId)
    return try {
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docRef.path)
      Result.failure(e)
    }
  }

  fun observeMasterCommand(isParent: Boolean): Flow<MasterCommandDoc?> = flow {
    if (!isParent) {
      emit(null)
      return@flow
    }
    emitAll(
      db.collection(COLLECTION_MASTER_CONTROL).document(DOC_LATEST_COMMAND).snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(MasterCommandDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && isCurrentUserParent()) {
            handleFirestoreError(exceptionToLog, OperationType.GET, "$COLLECTION_MASTER_CONTROL/$DOC_LATEST_COMMAND")
          }
          throw error
        },
    )
  }

  suspend fun publishMasterCommand(
    action: String,
    note: String = "",
    commandId: String = "and_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(8)}",
  ): Result<String> {
    if (!isCurrentUserParent()) return Result.failure(SecurityException("Parent admin access required."))
    val docRef = db.collection(COLLECTION_MASTER_CONTROL).document(DOC_LATEST_COMMAND)
    return try {
      docRef.set(
        mapOf(
          "commandId" to commandId.take(128),
          "action" to action.trim().uppercase(),
          "issuedBy" to "ANDROID",
          "issuedAtMillis" to System.currentTimeMillis(),
          "note" to note.trim().take(300),
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      ).await()
      Result.success(commandId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docRef.path)
      Result.failure(e)
    }
  }

  suspend fun clearAllCloudData(): Result<Int> {
    if (!isCurrentUserParent()) return Result.failure(SecurityException("Parent admin access required."))
    return try {
      var deleted = 0
      for (colName in listOf(COLLECTION_MASTER_DB, COLLECTION_SHARED_CHARTS, COLLECTION_MANUAL_UPI)) {
        val snap = db.collection(colName).get().await()
        for (doc in snap.documents) {
          doc.reference.delete().await()
          deleted++
        }
      }
      Result.success(deleted)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, "clearAllCloudData")
      Result.failure(e)
    }
  }

  private fun sanitizeDocId(raw: String): String {
    return raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "doc_0" }
  }

  companion object {
    const val COLLECTION_SHARED_CHARTS = "shared_charts"
    const val COLLECTION_MASTER_DB = "master_db"
    const val COLLECTION_MANUAL_UPI = "manual_upi_records"
    const val COLLECTION_MASTER_CONTROL = "master_control"
    const val DOC_LATEST_COMMAND = "latest_command"
  }
}
