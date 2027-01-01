package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.astrology.AstroChart
import com.example.astrology.AstroSettings
import com.example.astrology.BirthChartMeta
import com.example.astrology.BoundReferralLink
import com.example.astrology.ChartAspect
import com.example.astrology.DiscountClockCalculator
import com.example.astrology.DiscountState
import com.example.astrology.EphemerisEngine
import com.example.astrology.GiftBonusTicket
import com.example.astrology.GiftBonusTicketStatus
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.MasterDbBackupHelper
import com.example.astrology.MasterDbTestDataSeeder
import com.example.astrology.PlanetPosition
import com.example.astrology.SavedPredictiveReport
import com.example.astrology.SynastryResult
import android.util.Log
import com.example.astrology.PdfStatementMatcher
import com.example.cloud.CloudSyncRepository
import com.example.cloud.SharedChartDoc
import com.example.data.AstroRepository
import com.example.data.ManualUpiRecordEntity
import com.example.data.UploadedPdfEntity
import com.example.data.VastuRecordEntity
import com.example.data.WaitingListEntity
import com.example.vastu.VastuFormData
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class AstroUiState(
  val settings: AstroSettings = AstroSettings(),
  val savedCharts: List<BirthChartMeta> = emptyList(),
  val activeChartMeta: BirthChartMeta = EphemerisEngine.currentSkyMeta(),
  val activeChart: AstroChart = EphemerisEngine.calculateChart(activeChartMeta, settings),
  val transitEpochMillis: Long = System.currentTimeMillis(),
  val transitChart: AstroChart = activeChart,
  val transitAspectsToActive: List<ChartAspect> = emptyList(),
  val synastryChartAId: Long = -1L,
  val synastryChartBId: Long = -1L,
  val synastryResult: SynastryResult? = null,
  val selectedPlanet: PlanetPosition? = null,
  val selectedAspect: ChartAspect? = null,
  val editorTarget: BirthChartMeta? = null,
  val showChartEditor: Boolean = false,
  val showSettingsSheet: Boolean = false,
  val postSavePromptName: String? = null,
  val showDiagnosisSheet: Boolean = false,
  val searchQuery: String = "",
  val waitingListEntries: List<WaitingListEntity> = emptyList(),
  val manualUpiRecords: List<ManualUpiRecordEntity> = emptyList(),
  val uploadedPdfs: List<UploadedPdfEntity> = emptyList(),
  val merchantUpiId: String = "",
  val paymentPdfUri: String = "",
  val paymentPdfName: String = "",
  val isParentMode: Boolean = false,
  val currentUserEmail: String = "",
  val sharedCharts: List<SharedChartDoc> = emptyList(),
  val cloudMasterDbDocs: List<com.example.cloud.MasterDbCloudDoc> = emptyList(),
  val unseenUserChartsCount: Int = 0,
  val cloudError: String? = null,
  val syncStatusMessage: String? = null,
  val discountState: DiscountState = DiscountState(),
  val vastuRecords: List<VastuRecordEntity> = emptyList(),
  val boundReferralLink: BoundReferralLink? = null,
  val giftBonusTickets: List<GiftBonusTicket> = emptyList(),
  val lockedUpiRefs: Set<String> = emptySet(),
  val savedPredictiveReports: List<SavedPredictiveReport> = emptyList(),
)

class AstroViewModel(
  private val repository: AstroRepository,
  private val cloudSync: CloudSyncRepository? = null,
  private val currentUserId: String = "",
  private val currentUserEmail: String = "",
  private val isParentMode: Boolean = false,
) : ViewModel() {

  private val transitEpochMillis = MutableStateFlow(System.currentTimeMillis())
  private val synastryAId = MutableStateFlow(-1L)
  private val synastryBId = MutableStateFlow(-1L)
  private val selectedPlanet = MutableStateFlow<PlanetPosition?>(null)
  private val selectedAspect = MutableStateFlow<ChartAspect?>(null)
  private val editorTarget = MutableStateFlow<BirthChartMeta?>(null)
  private val showChartEditor = MutableStateFlow(false)
  private val showSettingsSheet = MutableStateFlow(false)
  private val postSavePromptName = MutableStateFlow<String?>(null)
  private val showDiagnosisSheet = MutableStateFlow(false)
  private val searchQuery = MutableStateFlow("")
  private val sharedChartsFlow = MutableStateFlow<List<SharedChartDoc>>(emptyList())
  private val cloudMasterDbFlow = MutableStateFlow<List<com.example.cloud.MasterDbCloudDoc>>(emptyList())
  private val cloudManualUpiFlow = MutableStateFlow<List<com.example.cloud.ManualUpiCloudDoc>>(emptyList())
  private var didAutoPushMasterDb = false
  private var didAutoPushManualUpi = false
  private val cloudErrorFlow = MutableStateFlow<String?>(null)
  private val syncStatusFlow = MutableStateFlow<String?>(null)

  private var didBackfillCloudEmails = false
  private var lastHandledCommandId = ""

  init {
    if (cloudSync != null && currentUserId.isNotBlank()) {
      viewModelScope.launch {
        cloudSync.observeSharedCharts(currentUserId, isParentMode, currentUserEmail)
          .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w("AstroVM", "Cloud chart sync listener error", rootError)
            cloudErrorFlow.value = rootError.message ?: "Cloud sync unavailable"
          }
          .collect { docs ->
            sharedChartsFlow.value = docs
            cloudErrorFlow.value = null
            if (isParentMode) {
              viewModelScope.launch { backfillExistingCloudChartEmails(docs) }
            }
          }
      }
      viewModelScope.launch {
        cloudSync.observeMasterDb(currentUserId, isParentMode, currentUserEmail)
          .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootErr = firestoreError ?: error
            Log.w("AstroVM", "Cloud master_db sync listener error", rootErr)
            cloudErrorFlow.value = "Master DB sync error: ${rootErr.message ?: "check sign-in & network"}"
          }
          .collect { docs ->
            cloudMasterDbFlow.value = docs
            if (!didAutoPushMasterDb) {
              didAutoPushMasterDb = true
              viewModelScope.launch {
                val (pushed, failed) = pushMissingLocalMasterDbToCloud(maxAutoBatch = 100)
                if (pushed > 0) {
                  syncStatusFlow.value = "Auto-synced $pushed local record(s) to Cloud Master DB."
                }
                if (failed > 0) {
                  cloudErrorFlow.value = "$failed local record(s) could not sync to Cloud. Tap Sync Now to retry."
                }
              }
            }
            if (isParentMode && !didBackfillCloudEmails && docs.isNotEmpty()) {
              didBackfillCloudEmails = true
              viewModelScope.launch {
                val updated = backfillExistingCloudMasterDbEmails(docs)
                if (updated > 0) {
                  syncStatusFlow.value = "Normalized registered email on $updated existing Cloud record(s)."
                }
              }
            }
            if (isParentMode && docs.isNotEmpty()) {
              viewModelScope.launch { reconcileCloudUpdatesIntoLocalRoom(docs) }
            }
          }
      }
      if (isParentMode) {
        viewModelScope.launch {
          cloudSync.observeManualUpiRecords(isParent = true)
            .catch { error ->
              val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              Log.w("AstroVM", "Cloud manual_upi_records sync listener error", firestoreError ?: error)
            }
            .collect { docs ->
              cloudManualUpiFlow.value = docs
              if (!didAutoPushManualUpi) {
                didAutoPushManualUpi = true
                viewModelScope.launch {
                  val pushed = pushMissingLocalManualUpiToCloud(maxAutoBatch = 50)
                  if (pushed > 0) {
                    syncStatusFlow.value = "Auto-synced $pushed UPI record(s) to Cloud."
                  }
                }
              }
            }
        }
        viewModelScope.launch {
          cloudSync.observeMasterCommand(isParent = true)
            .catch { error ->
              val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
              if (firestoreError == null && error is CancellationException) throw error
              Log.w("AstroVM", "Cloud master_control sync listener error", firestoreError ?: error)
            }
            .collect { cmd ->
              if (cmd != null) {
                handleIncomingMasterCommand(cmd)
              }
            }
        }
      }
    }
  }

  private suspend fun handleIncomingMasterCommand(cmd: com.example.cloud.MasterCommandDoc) {
    val cmdId = cmd.commandId.trim()
    if (cmdId.isBlank() || cmd.issuedBy.equals("ANDROID", ignoreCase = true)) return
    val persistedId = repository.lastMasterCommandId.first()
    if (cmdId == persistedId || cmdId == lastHandledCommandId) return
    lastHandledCommandId = cmdId
    repository.setLastMasterCommandId(cmdId)

    when (cmd.action.trim().uppercase()) {
      "CLEAR_ALL", "CLEAR_CLOUD", "RESEED_TEST_DATA" -> {
        if (isSeedingTestData.value) return
        isSeedingTestData.value = true
        try {
          repository.clearAllMasterDbRecords()
          synastryAId.value = -1L
          synastryBId.value = -1L
          selectedPlanet.value = null
          selectedAspect.value = null
          searchQuery.value = ""
          postSavePromptName.value = null
          if (cmd.action.equals("CLEAR_ALL", ignoreCase = true) || cmd.action.equals("CLEAR_CLOUD", ignoreCase = true)) {
            cloudMasterDbFlow.value = emptyList()
            sharedChartsFlow.value = emptyList()
            cloudManualUpiFlow.value = emptyList()
          }
          val label = if (cmd.action.equals("RESEED_TEST_DATA", ignoreCase = true)) {
            "Master Command from Website: Reseeding records from Cloud..."
          } else {
            "Master Command from Website: Cleared all records & synced!"
          }
          syncStatusFlow.value = label
        } finally {
          isSeedingTestData.value = false
        }
      }
      "SYNC_NOW" -> {
        syncUserChartsToParentDb()
      }
      "TOGGLE_WHATSAPP" -> {
        val stateLabel = if (cmd.note.equals("OFF", ignoreCase = true)) "PAUSED" else "ACTIVE"
        syncStatusFlow.value = "Master Command from Website: WhatsApp Auto-Launch $stateLabel."
      }
    }
  }

  private suspend fun publishMasterCommandSafe(action: String, note: String = "") {
    if (!isParentMode || cloudSync == null || currentUserId.isBlank()) return
    val cmdId = "and_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(8)}"
    lastHandledCommandId = cmdId
    repository.setLastMasterCommandId(cmdId)
    val res = cloudSync.publishMasterCommand(action = action, note = note, commandId = cmdId)
    if (res.isFailure) {
      cloudErrorFlow.value = "Master command broadcast failed: ${res.exceptionOrNull()?.message ?: "check network"}"
    }
  }

  private val chartsFlow = when {
    isParentMode -> repository.savedCharts
    currentUserId.isNotBlank() -> repository.savedChartsForUser(currentUserId)
    else -> flowOf(emptyList())
  }

  private val vastuRecordsFlow = when {
    isParentMode -> repository.vastuRecords
    currentUserId.isNotBlank() -> repository.vastuRecordsForUser(currentUserId)
    else -> flowOf(emptyList())
  }

  private val coreFlow = combine(
    repository.settings,
    chartsFlow,
    repository.activeChartId,
    transitEpochMillis,
    combine(synastryAId, synastryBId) { a, b -> a to b },
  ) { settings, savedCharts, activeId, transitMillis, synPair ->
    val currentSkyMeta = EphemerisEngine.currentSkyMeta(transitMillis)
    val activeMeta = savedCharts.firstOrNull { it.id == activeId } ?: currentSkyMeta
    val activeChart = EphemerisEngine.calculateChart(activeMeta, settings)
    val transitChart = EphemerisEngine.calculateChart(currentSkyMeta, settings)
    val transitAspects = if (!activeMeta.isCurrentSky) {
      EphemerisEngine.calculateTransitAspectsToNatal(transitChart, activeChart, settings)
    } else {
      transitChart.aspects
    }

    val chartAMeta = savedCharts.firstOrNull { it.id == synPair.first }
      ?: savedCharts.firstOrNull()
      ?: currentSkyMeta
    val chartBMeta = savedCharts.firstOrNull { it.id == synPair.second && it.id != chartAMeta.id }
      ?: savedCharts.firstOrNull { it.id != chartAMeta.id }
      ?: currentSkyMeta

    val synResult = if (chartAMeta.id != chartBMeta.id || savedCharts.isNotEmpty()) {
      val cA = EphemerisEngine.calculateChart(chartAMeta, settings)
      val cB = EphemerisEngine.calculateChart(chartBMeta, settings)
      EphemerisEngine.calculateSynastry(cA, cB, settings)
    } else {
      null
    }

    AstroUiState(
      settings = settings,
      savedCharts = savedCharts,
      activeChartMeta = activeMeta,
      activeChart = activeChart,
      transitEpochMillis = transitMillis,
      transitChart = transitChart,
      transitAspectsToActive = transitAspects,
      synastryChartAId = chartAMeta.id,
      synastryChartBId = chartBMeta.id,
      synastryResult = synResult,
    )
  }.flowOn(Dispatchers.Default)

  private data class DbExtras(
    val entries: List<WaitingListEntity>,
    val manualRecords: List<ManualUpiRecordEntity>,
    val uploadedPdfs: List<UploadedPdfEntity>,
    val merchantUpiId: String,
    val pdf: Pair<String, String>,
  )

  private data class CloudUiExtras(
    val sharedCharts: List<SharedChartDoc>,
    val cloudError: String?,
    val syncStatus: String?,
    val discountState: DiscountState,
    val vastuRecords: List<VastuRecordEntity>,
    val boundReferralLink: BoundReferralLink?,
    val giftBonusTickets: List<GiftBonusTicket>,
    val lockedUpiRefs: Set<String>,
    val savedPredictiveReports: List<SavedPredictiveReport>,
    val cloudMasterDbDocs: List<com.example.cloud.MasterDbCloudDoc> = emptyList(),
    val cloudManualUpiDocs: List<com.example.cloud.ManualUpiCloudDoc> = emptyList(),
  )

  val uiState: StateFlow<AstroUiState> = combine(
    combine(
      coreFlow,
      combine(
        repository.waitingListEntries,
        repository.manualUpiRecords,
        repository.uploadedPdfs,
        repository.merchantUpiId,
        repository.paymentPdf,
      ) { entries, manualRecords, uploadedPdfs, upi, pdf ->
        DbExtras(entries, manualRecords, uploadedPdfs, upi, pdf)
      },
      combine(selectedPlanet, selectedAspect) { p, a -> p to a },
      combine(editorTarget, showChartEditor, showSettingsSheet) { t, e, s -> Triple(t, e, s) },
      combine(postSavePromptName, showDiagnosisSheet, searchQuery) { p, d, q -> Triple(p, d, q) },
    ) { core, dbExtras, sel, modal, extra ->
      core.copy(
        waitingListEntries = dbExtras.entries,
        manualUpiRecords = dbExtras.manualRecords,
        uploadedPdfs = if (isParentMode) dbExtras.uploadedPdfs else emptyList(),
        merchantUpiId = dbExtras.merchantUpiId,
        paymentPdfUri = if (isParentMode) dbExtras.pdf.first else "",
        paymentPdfName = if (isParentMode) dbExtras.pdf.second else "",
        selectedPlanet = sel.first,
        selectedAspect = sel.second,
        editorTarget = modal.first,
        showChartEditor = modal.second,
        showSettingsSheet = modal.third,
        postSavePromptName = extra.first,
        showDiagnosisSheet = extra.second,
        searchQuery = extra.third,
      )
    },
    combine(
      sharedChartsFlow,
      cloudErrorFlow,
      syncStatusFlow,
      combine(
        repository.discountState,
        repository.boundReferralLink,
        repository.giftBonusTickets,
        repository.lockedUpiRefs,
        repository.savedPredictiveReports,
      ) { disc, refLink, tickets, lockedRefs, reports ->
        listOf(disc, refLink, tickets, lockedRefs, reports)
      },
      combine(vastuRecordsFlow, cloudMasterDbFlow, cloudManualUpiFlow) { vr, cm, cu -> Triple(vr, cm, cu) },
    ) { docs, err, msg, packed, vrAndCm ->
      @Suppress("UNCHECKED_CAST")
      CloudUiExtras(
        sharedCharts = docs,
        cloudError = err,
        syncStatus = msg,
        discountState = packed[0] as DiscountState,
        vastuRecords = vrAndCm.first,
        boundReferralLink = packed[1] as BoundReferralLink?,
        giftBonusTickets = packed[2] as List<GiftBonusTicket>,
        lockedUpiRefs = packed[3] as Set<String>,
        savedPredictiveReports = packed[4] as List<SavedPredictiveReport>,
        cloudMasterDbDocs = vrAndCm.second,
        cloudManualUpiDocs = vrAndCm.third,
      )
    },
  ) { base, cloud ->
    val unseen = if (isParentMode) {
      cloud.sharedCharts.count { !it.seenByParent }
    } else {
      0
    }
    val myGroupId = if (currentUserEmail.isNotBlank()) {
      GroupPromoterEngine.groupIdFromEmail(currentUserEmail)
    } else ""
    val myPromoterId = if (myGroupId.isNotBlank() && myGroupId != GroupPromoterEngine.UNASSIGNED_GROUP_ID) {
      GroupPromoterEngine.promoterIdForGroup(myGroupId)
    } else ""

    val cloudByKey = cloud.cloudMasterDbDocs.associateBy {
      "${it.personName.trim().lowercase()}|${it.registeredAtMillis}"
    }
    val cloudByRef = cloud.cloudMasterDbDocs
      .filter { it.paymentReference.trim().isNotBlank() }
      .associateBy { it.paymentReference.trim().uppercase() }
    val reconciledLocal = base.waitingListEntries.map { entry ->
      val key = "${entry.personName.trim().lowercase()}|${entry.registeredAtMillis}"
      val ref = entry.paymentReference.trim().uppercase()
      val match = cloudByKey[key] ?: (if (ref.isNotBlank()) cloudByRef[ref] else null)
      if (match != null) {
        entry.copy(
          paymentConfirmed = entry.paymentConfirmed || match.paymentConfirmed,
          paymentConfirmedAtMillis = maxOf(entry.paymentConfirmedAtMillis ?: 0L, match.paymentConfirmedAtMillis).takeIf { it > 0L },
          isConfirmed = entry.isConfirmed || match.confirmed,
          confirmedAtMillis = maxOf(entry.confirmedAtMillis ?: 0L, match.confirmedAtMillis).takeIf { it > 0L },
          phoneNumber = match.phoneNumber.ifBlank { entry.phoneNumber },
          whatsappNumber = match.whatsappNumber.ifBlank { entry.whatsappNumber },
          emailAddress = match.emailAddress.ifBlank { entry.emailAddress },
          paymentReference = match.paymentReference.ifBlank { entry.paymentReference },
          notes = match.notes.ifBlank { entry.notes },
        )
      } else {
        entry
      }
    }
    val localKeys = base.waitingListEntries.mapTo(mutableSetOf()) { entry ->
      "${entry.personName.trim().lowercase()}|${entry.registeredAtMillis}"
    }
    val localRefs = base.waitingListEntries
      .map { it.paymentReference.trim().uppercase() }
      .filter { it.isNotBlank() }
      .toSet()
    val cloudOnlyWaiting = cloud.cloudMasterDbDocs
      .filter { doc ->
        val key = "${doc.personName.trim().lowercase()}|${doc.registeredAtMillis}"
        val ref = doc.paymentReference.trim().uppercase()
        key !in localKeys && (ref.isBlank() || ref !in localRefs)
      }
      .map { doc ->
        val stableId = -((doc.id.hashCode().toLong() and 0x7FFF_FFFFL) + 1_000_000L)
        doc.toWaitingListEntity(stableId)
      }
    val mergedWaitingEntries = (reconciledLocal + cloudOnlyWaiting)
      .sortedByDescending { it.registeredAtMillis }

    val visibleWaitingEntries = if (isParentMode) {
      mergedWaitingEntries
    } else {
      val ownedChartIds = base.savedCharts.mapTo(mutableSetOf()) { it.id }
      val ownedVastuIds = cloud.vastuRecords.mapTo(mutableSetOf()) { it.id }
      mergedWaitingEntries.filter { entry ->
        val entryGid = GroupPromoterEngine.resolveEntryGroupId(entry)
        val entryRef = GroupPromoterEngine.resolveEntryPromoterRef(entry)
        val normMyEmail = currentUserEmail.trim().lowercase()
        (normMyEmail.isNotBlank() && entry.emailAddress.trim().lowercase() == normMyEmail) ||
          (entry.chartId > 0L && entry.chartId in ownedChartIds) ||
          (entry.vastuRecordId > 0L && entry.vastuRecordId in ownedVastuIds) ||
          (myGroupId.isNotBlank() && entryGid.equals(myGroupId, ignoreCase = true)) ||
          (myPromoterId.isNotBlank() && entryRef.equals(myPromoterId, ignoreCase = true))
      }
    }
    val visibleTickets = if (isParentMode) {
      cloud.giftBonusTickets
    } else {
      cloud.giftBonusTickets.filter { t ->
        (myGroupId.isNotBlank() && t.groupId.equals(myGroupId, ignoreCase = true)) ||
          (myPromoterId.isNotBlank() && t.promoterId.equals(myPromoterId, ignoreCase = true)) ||
          (currentUserEmail.isNotBlank() && t.clientEmail.equals(currentUserEmail, ignoreCase = true))
      }
    }
    val visibleReports = if (isParentMode) {
      cloud.savedPredictiveReports
    } else {
      cloud.savedPredictiveReports.filter { r ->
        myGroupId.isNotBlank() && r.groupId.equals(myGroupId, ignoreCase = true)
      }
    }
    val localUpiNorms = base.manualUpiRecords
      .mapTo(mutableSetOf()) { it.normalizedRef.trim().uppercase() }
    val cloudOnlyUpi = if (isParentMode) {
      cloud.cloudManualUpiDocs
        .filter { doc ->
          val norm = doc.normalizedRef.ifBlank {
            doc.upiReference.uppercase().replace(Regex("[^A-Z0-9]"), "")
          }.trim().uppercase()
          norm.isNotBlank() && norm !in localUpiNorms
        }
        .map { doc ->
          val stableId = -((doc.id.hashCode().toLong() and 0x7FFF_FFFFL) + 2_000_000L)
          doc.toManualUpiRecordEntity(stableId)
        }
    } else {
      emptyList()
    }
    val mergedManualUpiRecords = (base.manualUpiRecords + cloudOnlyUpi)
      .sortedByDescending { it.createdAtMillis }

    base.copy(
      waitingListEntries = visibleWaitingEntries,
      manualUpiRecords = mergedManualUpiRecords,
      isParentMode = isParentMode,
      currentUserEmail = currentUserEmail,
      sharedCharts = cloud.sharedCharts,
      cloudMasterDbDocs = cloud.cloudMasterDbDocs,
      unseenUserChartsCount = unseen,
      cloudError = cloud.cloudError,
      syncStatusMessage = cloud.syncStatus,
      discountState = cloud.discountState,
      vastuRecords = cloud.vastuRecords,
      boundReferralLink = cloud.boundReferralLink,
      giftBonusTickets = visibleTickets,
      lockedUpiRefs = cloud.lockedUpiRefs,
      savedPredictiveReports = visibleReports,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = AstroUiState(
      isParentMode = isParentMode,
      currentUserEmail = currentUserEmail,
    ),
  )

  fun selectChart(id: Long) {
    viewModelScope.launch {
      repository.setActiveChartId(id)
    }
  }

  fun selectSynastryA(id: Long) {
    synastryAId.value = id
  }

  fun selectSynastryB(id: Long) {
    synastryBId.value = id
  }

  fun swapSynastryCharts() {
    val a = uiState.value.synastryChartAId
    val b = uiState.value.synastryChartBId
    synastryAId.value = b
    synastryBId.value = a
  }

  fun stepTransitDays(days: Int) {
    val cal = Calendar.getInstance().apply {
      timeInMillis = transitEpochMillis.value
      add(Calendar.DAY_OF_YEAR, days)
    }
    transitEpochMillis.value = cal.timeInMillis
  }

  fun stepTransitMonths(months: Int) {
    val cal = Calendar.getInstance().apply {
      timeInMillis = transitEpochMillis.value
      add(Calendar.MONTH, months)
    }
    transitEpochMillis.value = cal.timeInMillis
  }

  fun resetTransitToNow() {
    transitEpochMillis.value = System.currentTimeMillis()
  }

  fun setTransitDate(year: Int, month: Int, day: Int) {
    val cal = Calendar.getInstance().apply {
      timeInMillis = transitEpochMillis.value
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, day)
    }
    transitEpochMillis.value = cal.timeInMillis
  }

  fun openPlanetDetail(position: PlanetPosition) {
    selectedAspect.value = null
    selectedPlanet.value = position
  }

  fun openAspectDetail(aspect: ChartAspect) {
    selectedPlanet.value = null
    selectedAspect.value = aspect
  }

  fun dismissDetailSheet() {
    selectedPlanet.value = null
    selectedAspect.value = null
  }

  fun openNewChartEditor() {
    editorTarget.value = null
    showChartEditor.value = true
  }

  fun openEditChartEditor(meta: BirthChartMeta) {
    val isLocked = uiState.value.waitingListEntries.any { it.chartId == meta.id && it.isConfirmed }
    if (isLocked) return
    editorTarget.value = meta
    showChartEditor.value = true
  }

  fun closeChartEditor() {
    showChartEditor.value = false
    editorTarget.value = null
  }

  fun saveBirthChart(meta: BirthChartMeta, makeActive: Boolean = true) {
    viewModelScope.launch {
      val isNewChart = meta.id == 0L
      val savedId = repository.saveChart(meta, ownerUserId = currentUserId)
      if (isNewChart) {
        val nextDiscount = DiscountClockCalculator.onDataSaved(
          state = uiState.value.discountState,
          nowMillis = System.currentTimeMillis(),
        )
        repository.saveDiscountState(nextDiscount)
      }
      if (makeActive) {
        repository.setActiveChartId(savedId)
      }
      if (synastryAId.value == -1L) {
        synastryAId.value = savedId
      } else if (synastryBId.value == -1L && synastryAId.value != savedId) {
        synastryBId.value = savedId
      }
      showChartEditor.value = false
      editorTarget.value = null
      postSavePromptName.value = meta.name.trim()

      // Sync saved natal chart to Cloud Firestore so Parent software receives a live update
      if (cloudSync != null && currentUserId.isNotBlank()) {
        val syncResult = cloudSync.upsertSharedChart(meta.copy(id = savedId), savedId)
        if (syncResult.isSuccess) {
          syncStatusFlow.value = if (isParentMode) {
            "Saved & synced \"${meta.name.trim()}\" to cloud."
          } else {
            "Saved & synced to Parent software."
          }
        } else {
          cloudErrorFlow.value = syncResult.exceptionOrNull()?.message ?: "Could not sync chart to cloud."
        }
      }
    }
  }

  fun dismissPostSavePrompt() {
    postSavePromptName.value = null
  }

  fun openDiagnosisSheet() {
    postSavePromptName.value = null
    val meta = uiState.value.activeChartMeta
    val activeLock = com.example.astrology.PackageLockHelper.kundliLockForChart(
      chartId = meta.id,
      isCurrentSky = meta.isCurrentSky,
      waitingListEntries = uiState.value.waitingListEntries,
      nowMillis = System.currentTimeMillis(),
    )
    if (activeLock != null) return
    showDiagnosisSheet.value = true
  }

  fun closeDiagnosisSheet() {
    showDiagnosisSheet.value = false
  }

  fun deleteBirthChart(id: Long) {
    val hasConfirmedPayment = uiState.value.waitingListEntries.any { it.chartId == id && it.paymentConfirmed }
    if (hasConfirmedPayment) return
    viewModelScope.launch {
      val target = uiState.value.savedCharts.firstOrNull { it.id == id }
      if (isParentMode) {
        repository.deleteChart(id)
      } else {
        repository.deleteChartForUser(id, currentUserId)
      }
      if (uiState.value.activeChartMeta.id == id) {
        repository.setActiveChartId(-1L)
      }
      if (synastryAId.value == id) synastryAId.value = -1L
      if (synastryBId.value == id) synastryBId.value = -1L
      if (cloudSync != null && currentUserId.isNotBlank()) {
        cloudSync.deleteSharedChart(id)
        if (target != null) {
          sharedChartsFlow.value
            .filter { doc ->
              doc.name.equals(target.name, ignoreCase = true) &&
                doc.year.toInt() == target.year &&
                doc.month.toInt() == target.month &&
                doc.day.toInt() == target.day &&
                (isParentMode || doc.userId == currentUserId)
            }
            .forEach { doc -> cloudSync.deleteSharedChartByDocId(doc.id) }
        }
      }
    }
  }

  fun recordDiscountEligibleSave() {
    viewModelScope.launch {
      val nextDiscount = DiscountClockCalculator.onDataSaved(
        state = uiState.value.discountState,
        nowMillis = System.currentTimeMillis(),
      )
      repository.saveDiscountState(nextDiscount)
    }
  }

  fun recordDiscountedPaymentCompleted() {
    viewModelScope.launch {
      val nextDiscount = DiscountClockCalculator.onDiscountedPaymentCompleted(
        state = uiState.value.discountState,
        nowMillis = System.currentTimeMillis(),
      )
      repository.saveDiscountState(nextDiscount)
    }
  }

  fun bindReferralLink(link: BoundReferralLink) {
    val current = uiState.value.boundReferralLink
    val mySummary = GroupPromoterEngine.summaryForUser(uiState.value.waitingListEntries, currentUserEmail)
    if (mySummary.promoterId != null && mySummary.promoterId.equals(link.senderPromoterId, ignoreCase = true)) {
      return
    }
    if (GroupPromoterEngine.isLinkReceiverLocked(current, mySummary.isQualifiedPromoter)) {
      return
    }
    viewModelScope.launch {
      repository.saveBoundReferralLink(link)
    }
  }

  fun saveVastuRecord(
    formData: VastuFormData,
    countForDiscount: Boolean = false,
    onSaved: (Long) -> Unit = {},
  ) {
    if (formData.id > 0L) {
      val isLocked = uiState.value.waitingListEntries.any { it.vastuRecordId == formData.id && it.isConfirmed }
      if (isLocked) return
    }
    viewModelScope.launch {
      val entity = VastuRecordEntity.fromFormData(formData, ownerUserId = currentUserId)
      val savedId = repository.saveVastuRecord(entity)
      if (countForDiscount) {
        val nextDiscount = DiscountClockCalculator.onDataSaved(
          state = uiState.value.discountState,
          nowMillis = System.currentTimeMillis(),
        )
        repository.saveDiscountState(nextDiscount)
      }
      onSaved(savedId)
    }
  }

  fun deleteVastuRecord(id: Long) {
    val hasConfirmedPayment = uiState.value.waitingListEntries.any { it.vastuRecordId == id && it.paymentConfirmed }
    if (hasConfirmedPayment) return
    viewModelScope.launch {
      if (isParentMode) {
        repository.deleteVastuRecord(id)
      } else {
        repository.deleteVastuRecordForUser(id, currentUserId)
      }
    }
  }

  fun addWaitingListEntry(entry: WaitingListEntity) {
    viewModelScope.launch {
      repository.addWaitingListEntry(entry)
      if (cloudSync != null && currentUserId.isNotBlank()) {
        val res = cloudSync.submitMasterDbEntry(entry)
        if (res.isSuccess) {
          cloudErrorFlow.value = null
          syncStatusFlow.value = "Saved & synced \"${entry.personName}\" to Cloud Master DB."
        } else {
          cloudErrorFlow.value = "Cloud save failed: ${res.exceptionOrNull()?.message ?: "check connection"}"
        }
      }
    }
  }

  private fun findMatchingCloudDocId(id: Long): String? {
    val docs = cloudMasterDbFlow.value
    if (docs.isEmpty()) return null
    if (id < 0L) {
      return docs.firstOrNull { doc ->
        val stableId = -((doc.id.hashCode().toLong() and 0x7FFF_FFFFL) + 1_000_000L)
        stableId == id
      }?.id
    }
    val entry = uiState.value.waitingListEntries.firstOrNull { it.id == id } ?: return null
    val key = "${entry.personName.trim().lowercase()}|${entry.registeredAtMillis}"
    val ref = entry.paymentReference.trim().uppercase()
    return docs.firstOrNull { doc ->
      "${doc.personName.trim().lowercase()}|${doc.registeredAtMillis}" == key ||
        (ref.isNotBlank() && doc.paymentReference.trim().uppercase() == ref)
    }?.id
  }

  private suspend fun backfillExistingCloudMasterDbEmails(
    docs: List<com.example.cloud.MasterDbCloudDoc>,
  ): Int {
    if (!isParentMode || cloudSync == null) return 0
    var fixed = 0
    for (doc in docs) {
      val rawOwner = doc.ownerEmail
      val rawAddr = doc.emailAddress
      val lowerOwner = rawOwner.trim().lowercase()
      val lowerAddr = rawAddr.trim().lowercase()
      val nextAddr = lowerAddr.ifBlank {
        if (lowerOwner.isNotBlank() && !lowerOwner.endsWith("@whatsapp.astrolabe")) lowerOwner else ""
      }
      val nextOwner = lowerOwner.ifBlank { nextAddr }
      if (nextOwner != rawOwner || nextAddr != rawAddr) {
        if (cloudSync.normalizeMasterDbEmailsCloud(doc.id, nextOwner, nextAddr).isSuccess) fixed++
      }
    }
    return fixed
  }

  private suspend fun backfillExistingCloudChartEmails(docs: List<SharedChartDoc>): Int {
    if (!isParentMode || cloudSync == null) return 0
    var fixed = 0
    for (doc in docs) {
      val lower = doc.ownerEmail.trim().lowercase()
      if (lower.isNotBlank() && lower != doc.ownerEmail) {
        if (cloudSync.normalizeSharedChartEmailCloud(doc.id, lower).isSuccess) fixed++
      }
    }
    return fixed
  }

  private suspend fun reconcileCloudUpdatesIntoLocalRoom(
    docs: List<com.example.cloud.MasterDbCloudDoc>,
  ) {
    val localEntries = repository.waitingListEntries.first()
    if (localEntries.isEmpty() || docs.isEmpty()) return
    val byKey = docs.associateBy { "${it.personName.trim().lowercase()}|${it.registeredAtMillis}" }
    val byRef = docs.filter { it.paymentReference.trim().isNotBlank() }
      .associateBy { it.paymentReference.trim().uppercase() }
    for (entry in localEntries) {
      if (entry.id <= 0L) continue
      val key = "${entry.personName.trim().lowercase()}|${entry.registeredAtMillis}"
      val ref = entry.paymentReference.trim().uppercase()
      val match = byKey[key] ?: (if (ref.isNotBlank()) byRef[ref] else null) ?: continue
      if (match.confirmed != entry.isConfirmed && match.confirmed) {
        repository.setWaitingListConfirmation(
          entry.id,
          true,
          match.confirmedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
        )
      }
      if (match.paymentConfirmed && !entry.paymentConfirmed) {
        val nextSerial = PdfStatementMatcher.nextGreenSerialNumber(repository.getMaxPackageSerialNumber())
        repository.confirmPaymentWithSerial(
          entry.id,
          match.paymentConfirmedAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis(),
          nextSerial,
        )
      }
      val nextPhone = match.phoneNumber.trim()
      val nextWa = match.whatsappNumber.trim()
      val nextEmail = match.emailAddress.trim().lowercase()
      if ((nextPhone.isNotBlank() && nextPhone != entry.phoneNumber) ||
        (nextWa.isNotBlank() && nextWa != entry.whatsappNumber) ||
        (nextEmail.isNotBlank() && nextEmail != entry.emailAddress.lowercase())
      ) {
        repository.updateContactDetails(
          entry.id,
          nextPhone.ifBlank { entry.phoneNumber },
          nextWa.ifBlank { entry.whatsappNumber },
          nextEmail.ifBlank { entry.emailAddress },
        )
      }
    }
  }

  private suspend fun pushMissingLocalMasterDbToCloud(maxAutoBatch: Int = 100): Pair<Int, Int> {
    if (cloudSync == null || currentUserId.isBlank()) return 0 to 0
    val normUserEmail = currentUserEmail.trim().lowercase()
    val localEntries = repository.waitingListEntries.first().filter { entry ->
      isParentMode || (normUserEmail.isNotBlank() && entry.emailAddress.trim().lowercase() == normUserEmail)
    }
    val cloudDocs = cloudMasterDbFlow.value
    val cloudKeys = cloudDocs.mapTo(mutableSetOf()) {
      "${it.personName.trim().lowercase()}|${it.registeredAtMillis}"
    }
    val cloudRefs = cloudDocs
      .map { it.paymentReference.trim().uppercase() }
      .filter { it.isNotBlank() }
      .toSet()
    val missing = localEntries.filter { entry ->
      val key = "${entry.personName.trim().lowercase()}|${entry.registeredAtMillis}"
      val ref = entry.paymentReference.trim().uppercase()
      key !in cloudKeys && (ref.isBlank() || ref !in cloudRefs)
    }.take(maxAutoBatch)
    var pushed = 0
    var failed = 0
    for (entry in missing) {
      val res = cloudSync.submitMasterDbEntry(entry)
      if (res.isSuccess) pushed++ else failed++
    }
    return pushed to failed
  }

  private suspend fun pushMissingLocalManualUpiToCloud(maxAutoBatch: Int = 50): Int {
    if (!isParentMode || cloudSync == null || currentUserId.isBlank()) return 0
    val localUpi = repository.manualUpiRecords.first()
    val cloudNorms = cloudManualUpiFlow.value.mapTo(mutableSetOf()) {
      it.normalizedRef.ifBlank { it.upiReference.uppercase().replace(Regex("[^A-Z0-9]"), "") }.trim().uppercase()
    }
    val missing = localUpi.filter { rec ->
      rec.normalizedRef.trim().uppercase() !in cloudNorms
    }.take(maxAutoBatch)
    var pushed = 0
    for (rec in missing) {
      if (cloudSync.addManualUpiRecordCloud(rec).isSuccess) pushed++
    }
    return pushed
  }

  fun syncUserChartsToParentDb() {
    if (cloudSync == null || currentUserId.isBlank()) return
    viewModelScope.launch {
      syncStatusFlow.value = "Syncing with Cloud Firestore..."
      val serverFetch = cloudSync.fetchMasterDbOnce(currentUserId, isParentMode, currentUserEmail)
      if (serverFetch.isSuccess) {
        val fetched = serverFetch.getOrThrow()
        cloudMasterDbFlow.value = fetched
        cloudErrorFlow.value = null
        if (isParentMode) {
          backfillExistingCloudMasterDbEmails(fetched)
          backfillExistingCloudChartEmails(sharedChartsFlow.value)
        }
      } else {
        cloudErrorFlow.value = "Cloud pull failed: ${serverFetch.exceptionOrNull()?.message ?: "check network"}"
      }
      var importedCount = 0
      val existingCharts = uiState.value.savedCharts
      for (doc in sharedChartsFlow.value) {
        val alreadyExists = existingCharts.any {
          it.name.equals(doc.name, ignoreCase = true) &&
            it.year == doc.year.toInt() &&
            it.month == doc.month.toInt() &&
            it.day == doc.day.toInt() &&
            it.hour == doc.hour.toInt() &&
            it.minute == doc.minute.toInt()
        }
        if (!alreadyExists) {
          repository.saveChart(doc.toBirthChartMeta(localId = 0L), ownerUserId = doc.userId)
          importedCount++
        }
        if (isParentMode && !doc.seenByParent) {
          cloudSync.markChartSeenByParent(doc.id)
        }
      }
      val (pushedEntries, failedEntries) = pushMissingLocalMasterDbToCloud(maxAutoBatch = 150)
      val pushedUpi = if (isParentMode) pushMissingLocalManualUpiToCloud(maxAutoBatch = 100) else 0
      if (failedEntries > 0) {
        cloudErrorFlow.value = "$failedEntries record(s) failed to push to Cloud."
      }
      val cloudCount = cloudMasterDbFlow.value.size
      syncStatusFlow.value = if (importedCount == 0 && pushedEntries == 0 && pushedUpi == 0) {
        "Synced with Cloud ($cloudCount Master DB · ${uiState.value.manualUpiRecords.size} UPI)."
      } else {
        "Merged Cloud DB: $cloudCount total · $pushedEntries pushed · $importedCount charts · $pushedUpi UPI."
      }
    }
  }

  fun dismissSyncStatus() {
    syncStatusFlow.value = null
    cloudErrorFlow.value = null
  }

  fun setWaitingListConfirmation(id: Long, confirmed: Boolean, confirmedAtMillis: Long?) {
    if (!isParentMode) return
    val alreadyConfirmed = uiState.value.waitingListEntries.any { it.id == id && it.isConfirmed }
    if (alreadyConfirmed && !confirmed) return
    viewModelScope.launch {
      if (id > 0L) {
        repository.setWaitingListConfirmation(id, confirmed, confirmedAtMillis)
      }
      findMatchingCloudDocId(id)?.let { docId ->
        val res = cloudSync?.updateMasterDbConfirmation(
          docId = docId,
          confirmed = confirmed,
          confirmedAtMillis = confirmedAtMillis ?: 0L,
        )
        if (res != null && res.isFailure) {
          cloudErrorFlow.value = "Cloud confirmation update failed: ${res.exceptionOrNull()?.message ?: "check network"}"
        }
      }
    }
  }

  fun deleteWaitingListEntry(id: Long) {
    if (!isParentMode) return
    val hasConfirmedPayment = uiState.value.waitingListEntries.any { it.id == id && it.paymentConfirmed }
    if (hasConfirmedPayment) return
    viewModelScope.launch {
      val cloudDocId = findMatchingCloudDocId(id)
      if (id > 0L) {
        repository.deleteWaitingListEntry(id)
      }
      if (cloudDocId != null) {
        cloudMasterDbFlow.value = cloudMasterDbFlow.value.filterNot { it.id == cloudDocId }
        val res = cloudSync?.deleteMasterDbEntry(cloudDocId)
        if (res != null && res.isFailure) {
          cloudErrorFlow.value = "Cloud delete failed: ${res.exceptionOrNull()?.message ?: "check network"}"
        }
      }
    }
  }

  fun saveMerchantUpiId(upiId: String) {
    if (!isParentMode) return
    viewModelScope.launch {
      repository.setMerchantUpiId(upiId)
    }
  }

  fun savePaymentPdf(uriString: String, displayName: String) {
    if (!isParentMode) return
    viewModelScope.launch {
      repository.addUploadedPdf(
        uriString = uriString,
        displayName = displayName,
        uploadedAtMillis = System.currentTimeMillis(),
      )
      repository.setPaymentPdf(uriString, displayName)
    }
  }

  fun deleteUploadedPdf(id: Long) {
    if (!isParentMode) return
    viewModelScope.launch {
      repository.deleteUploadedPdf(id)
    }
  }

  fun confirmPaymentFromPdf(id: Long, confirmedAtMillis: Long, serialNumber: Int? = null) {
    if (!isParentMode) return
    viewModelScope.launch {
      val assignedSerial = serialNumber
        ?: PdfStatementMatcher.nextGreenSerialNumber(repository.getMaxPackageSerialNumber())
      if (id > 0L) {
        repository.confirmPaymentWithSerial(
          id = id,
          confirmedAtMillis = confirmedAtMillis,
          serialNumber = assignedSerial,
        )
      }
      findMatchingCloudDocId(id)?.let { docId ->
        cloudSync?.updateMasterDbConfirmation(
          docId = docId,
          paymentConfirmed = true,
          paymentConfirmedAtMillis = confirmedAtMillis,
        )
      }
      // Lock the 100%-matched UPI reference number against all future searches
      val entry = uiState.value.waitingListEntries.firstOrNull { it.id == id }
      if (entry != null) {
        val norm = PdfStatementMatcher.normalizeForSearch(
          PdfStatementMatcher.extractReferenceToken(entry.paymentReference),
        )
        if (norm.length >= 4) {
          repository.addLockedUpiRef(norm)
        }
      }
    }
  }

  fun lockUpiRef(rawRef: String) {
    if (!isParentMode) return
    val norm = PdfStatementMatcher.normalizeForSearch(
      PdfStatementMatcher.extractReferenceToken(rawRef),
    )
    if (norm.length < 4) return
    viewModelScope.launch {
      repository.addLockedUpiRef(norm)
    }
  }

  fun markPaymentDuplicate(id: Long) {
    if (!isParentMode) return
    viewModelScope.launch {
      repository.markPaymentDuplicate(id)
    }
  }

  fun updateContactDetails(
    id: Long,
    phoneNumber: String,
    whatsappNumber: String,
    emailAddress: String,
  ) {
    if (!isParentMode) return
    viewModelScope.launch {
      if (id > 0L) {
        repository.updateContactDetails(id, phoneNumber, whatsappNumber, emailAddress)
      }
      findMatchingCloudDocId(id)?.let { docId ->
        cloudSync?.updateMasterDbContactDetails(
          docId = docId,
          phoneNumber = phoneNumber,
          whatsappNumber = whatsappNumber,
          emailAddress = emailAddress,
        )
      }
    }
  }

  fun addManualUpiRecord(
    record: ManualUpiRecordEntity,
    onMatchedPurchasers: (List<String>) -> Unit = {},
  ) {
    if (!isParentMode) return
    viewModelScope.launch {
      repository.addManualUpiRecord(record)
      cloudSync?.addManualUpiRecordCloud(record)
      val matchedNames = mutableListOf<String>()
      val now = System.currentTimeMillis()
      val fcfsEntries = uiState.value.waitingListEntries.sortedWith(
        compareBy<WaitingListEntity> { it.registeredAtMillis }.thenBy { it.id },
      )
      val recordNorm = PdfStatementMatcher.normalizeForSearch(
        PdfStatementMatcher.extractReferenceToken(record.upiReference),
      )
      val isAlreadyLocked = recordNorm in uiState.value.lockedUpiRefs
      var alreadyClaimed = isAlreadyLocked || fcfsEntries.any {
        it.paymentConfirmed &&
          PdfStatementMatcher.matchesReference(it.paymentReference, record.upiReference)
      }
      var nextSerial = PdfStatementMatcher.nextGreenSerialNumber(repository.getMaxPackageSerialNumber())
      for (entry in fcfsEntries) {
        if (!entry.paymentConfirmed &&
          recordNorm.length >= 4 &&
          PdfStatementMatcher.matchesReference(entry.paymentReference, record.upiReference)
        ) {
          if (alreadyClaimed) {
            if (entry.id > 0L) repository.markPaymentDuplicate(entry.id)
          } else {
            alreadyClaimed = true
            val assigned = nextSerial++
            if (entry.id > 0L) repository.confirmPaymentWithSerial(entry.id, now, assigned)
            findMatchingCloudDocId(entry.id)?.let { docId ->
              cloudSync?.updateMasterDbConfirmation(
                docId = docId,
                paymentConfirmed = true,
                paymentConfirmedAtMillis = now,
              )
            }
            repository.addLockedUpiRef(recordNorm)
            matchedNames.add("${entry.personName} (#$assigned)")
          }
        }
      }
      onMatchedPurchasers(matchedNames)
    }
  }

  fun deleteManualUpiRecord(id: Long) {
    if (!isParentMode) return
    viewModelScope.launch {
      val target = uiState.value.manualUpiRecords.firstOrNull { it.id == id }
      if (id > 0L) {
        repository.deleteManualUpiRecord(id)
      }
      val norm = target?.normalizedRef?.takeIf { it.isNotBlank() }
        ?: cloudManualUpiFlow.value.firstOrNull { doc ->
          val stableId = -((doc.id.hashCode().toLong() and 0x7FFF_FFFFL) + 2_000_000L)
          stableId == id
        }?.normalizedRef
      if (!norm.isNullOrBlank()) {
        cloudSync?.deleteManualUpiRecordCloud(norm)
      }
    }
  }

  fun matchManualRecordsAgainstMasterDb(onResult: (List<String>) -> Unit) {
    if (!isParentMode) return
    viewModelScope.launch {
      val lockedSet = uiState.value.lockedUpiRefs
      val manualNorms = uiState.value.manualUpiRecords
        .map { it.normalizedRef }
        .filter { it !in lockedSet }
      val matchedNames = mutableListOf<String>()
      val now = System.currentTimeMillis()
      val fcfsEntries = uiState.value.waitingListEntries.sortedWith(
        compareBy<WaitingListEntity> { it.registeredAtMillis }.thenBy { it.id },
      )
      val claimedNorms = lockedSet.toMutableSet()
      for (entry in fcfsEntries) {
        if (entry.paymentConfirmed) {
          val norm = PdfStatementMatcher.normalizeForSearch(
            PdfStatementMatcher.extractReferenceToken(entry.paymentReference),
          )
          if (norm.length >= 4) claimedNorms.add(norm)
        }
      }
      var nextSerial = PdfStatementMatcher.nextGreenSerialNumber(repository.getMaxPackageSerialNumber())
      for (entry in fcfsEntries) {
        if (entry.paymentConfirmed) continue
        val matchedNorm = PdfStatementMatcher.findMatchingNormalizedRef(entry.paymentReference, manualNorms)
        if (matchedNorm != null) {
          if (claimedNorms.contains(matchedNorm)) {
            if (entry.id > 0L) repository.markPaymentDuplicate(entry.id)
          } else {
            claimedNorms.add(matchedNorm)
            val assigned = nextSerial++
            if (entry.id > 0L) repository.confirmPaymentWithSerial(entry.id, now, assigned)
            findMatchingCloudDocId(entry.id)?.let { docId ->
              cloudSync?.updateMasterDbConfirmation(
                docId = docId,
                paymentConfirmed = true,
                paymentConfirmedAtMillis = now,
              )
            }
            repository.addLockedUpiRef(matchedNorm)
            matchedNames.add("${entry.personName} (#$assigned)")
          }
        }
      }
      onResult(matchedNames)
    }
  }

  fun submitGiftBonusTicket(
    clientName: String,
    groupId: String,
    promoterId: String,
    whatsappNumber: String,
    requestedAmountInr: Int,
    couponCodesSummary: String,
    clientUpiId: String,
    clientNote: String,
    onCreated: (GiftBonusTicket) -> Unit = {},
  ) {
    viewModelScope.launch {
      val existing = repository.giftBonusTickets.first()
      val ticket = GiftBonusTicket(
        ticketNumber = GiftBonusTicket.generateTicketNumber(existing.size),
        clientName = clientName.trim(),
        groupId = groupId.trim(),
        promoterId = promoterId.trim(),
        clientEmail = currentUserEmail.trim(),
        whatsappNumber = whatsappNumber.trim(),
        requestedAmountInr = requestedAmountInr,
        couponCodesSummary = couponCodesSummary.trim(),
        clientUpiId = clientUpiId.trim(),
        clientNote = clientNote.trim(),
        status = GiftBonusTicketStatus.PENDING,
      )
      val updated = listOf(ticket) + existing
      repository.saveGiftBonusTickets(updated)
      onCreated(ticket)
    }
  }

  fun resolveGiftBonusTicket(
    ticketId: String,
    paymentUpiRefNo: String,
    onResolved: (GiftBonusTicket) -> Unit = {},
  ) {
    if (!isParentMode) return
    val cleanRef = paymentUpiRefNo.trim()
    val normRef = PdfStatementMatcher.normalizeForSearch(
      PdfStatementMatcher.extractReferenceToken(cleanRef),
    )
    val now = System.currentTimeMillis()
    val existing = uiState.value.giftBonusTickets
    var resolvedTicket: GiftBonusTicket? = null
    val updated = existing.map { t ->
      if (t.id == ticketId) {
        val next = t.copy(
          status = GiftBonusTicketStatus.RESOLVED,
          paymentUpiRefNo = cleanRef,
          resolvedAtMillis = now,
        )
        resolvedTicket = next
        next
      } else {
        t
      }
    }
    if (resolvedTicket == null) return
    viewModelScope.launch {
      repository.saveGiftBonusTickets(updated)
      if (normRef.length >= 4) {
        repository.addLockedUpiRef(normRef)
      }
      resolvedTicket.let(onResolved)
    }
  }

  fun savePredictiveReport(
    report: SavedPredictiveReport,
    onSaved: () -> Unit = {},
  ) {
    viewModelScope.launch {
      val existing = repository.savedPredictiveReports.first()
      val updated = listOf(report) + existing.filterNot { it.id == report.id }
      repository.savePredictiveReports(updated)
      onSaved()
    }
  }

  fun exportMasterDbBackupJson(): String {
    if (!isParentMode) return ""
    val state = uiState.value
    return MasterDbBackupHelper.exportToJson(
      entries = state.waitingListEntries,
      manualUpiRecords = state.manualUpiRecords,
      giftBonusTickets = state.giftBonusTickets,
      lockedUpiRefs = state.lockedUpiRefs,
      savedPredictiveReports = state.savedPredictiveReports,
    )
  }

  fun restoreMasterDbFromBackupJson(
    rawJson: String,
    onResult: (Result<String>) -> Unit,
  ) {
    if (!isParentMode) {
      onResult(Result.failure(SecurityException("Only Master DB admin can restore backups.")))
      return
    }
    val parsed = MasterDbBackupHelper.parseFromJson(rawJson)
    if (parsed.isFailure) {
      onResult(Result.failure(parsed.exceptionOrNull() ?: IllegalArgumentException("Invalid backup file.")))
      return
    }
    val payload = parsed.getOrThrow()
    viewModelScope.launch {
      var addedEntries = 0
      val existingEntries = uiState.value.waitingListEntries
      val entryKeys = existingEntries.mapTo(mutableSetOf()) {
        "${it.personName.trim().lowercase()}|${it.registeredAtMillis}|${it.paymentReference.trim()}"
      }
      for (entry in payload.waitingListEntries) {
        val key = "${entry.personName.trim().lowercase()}|${entry.registeredAtMillis}|${entry.paymentReference.trim()}"
        if (key !in entryKeys) {
          repository.addWaitingListEntry(entry)
          if (cloudSync != null && currentUserId.isNotBlank()) {
            cloudSync.submitMasterDbEntry(entry)
          }
          entryKeys.add(key)
          addedEntries++
        }
      }

      var addedUpi = 0
      val existingUpiNorms = uiState.value.manualUpiRecords.mapTo(mutableSetOf()) { it.normalizedRef }
      for (rec in payload.manualUpiRecords) {
        if (rec.normalizedRef !in existingUpiNorms) {
          repository.addManualUpiRecord(rec)
          cloudSync?.addManualUpiRecordCloud(rec)
          existingUpiNorms.add(rec.normalizedRef)
          addedUpi++
        }
      }

      val existingTicketsById = uiState.value.giftBonusTickets.associateBy { it.id }.toMutableMap()
      var addedTickets = 0
      for (t in payload.giftBonusTickets) {
        if (t.id !in existingTicketsById) {
          existingTicketsById[t.id] = t
          addedTickets++
        }
      }
      val mergedTickets = existingTicketsById.values.sortedByDescending { it.createdAtMillis }
      repository.saveGiftBonusTickets(mergedTickets)

      val mergedLocked = uiState.value.lockedUpiRefs + payload.lockedUpiRefs
      repository.saveLockedUpiRefs(mergedLocked)

      val existingReportsById = uiState.value.savedPredictiveReports.associateBy { it.id }.toMutableMap()
      var addedReports = 0
      for (r in payload.savedPredictiveReports) {
        if (r.id !in existingReportsById) {
          existingReportsById[r.id] = r
          addedReports++
        }
      }
      val mergedReports = existingReportsById.values.sortedByDescending { it.savedAtMillis }
      repository.savePredictiveReports(mergedReports)

      if (addedEntries > 0 || addedUpi > 0) {
        publishMasterCommandSafe("SYNC_NOW", "Restored $addedEntries records, $addedUpi UPI from Android backup")
      }

      onResult(
        Result.success(
          "Restored $addedEntries record(s), $addedUpi UPI record(s), $addedTickets ticket(s), $addedReports report(s), ${payload.lockedUpiRefs.size} locked ref(s).",
        ),
      )
    }
  }

  private val isSeedingTestData = MutableStateFlow(false)

  fun clearAllMasterDbRecords(onDone: (String) -> Unit = {}) {
    if (!isParentMode) return
    if (isSeedingTestData.value) return
    viewModelScope.launch {
      isSeedingTestData.value = true
      try {
        repository.clearAllMasterDbRecords()
        synastryAId.value = -1L
        synastryBId.value = -1L
        selectedPlanet.value = null
        selectedAspect.value = null
        searchQuery.value = ""
        postSavePromptName.value = null
        var cloudDeleted = 0
        if (cloudSync != null && currentUserId.isNotBlank()) {
          val wipeRes = cloudSync.clearAllCloudData()
          if (wipeRes.isSuccess) {
            cloudDeleted = wipeRes.getOrThrow()
            cloudMasterDbFlow.value = emptyList()
            sharedChartsFlow.value = emptyList()
            cloudManualUpiFlow.value = emptyList()
          } else {
            cloudErrorFlow.value = "Cloud clear failed: ${wipeRes.exceptionOrNull()?.message ?: "check network"}"
          }
          publishMasterCommandSafe("CLEAR_ALL", "Cleared $cloudDeleted cloud docs from Android")
        }
        onDone("All Master DB records, Cloud DB ($cloudDeleted docs), charts, Vastu audits, PDFs, Jaap logs, tickets & reports cleared on Android & Website.")
      } finally {
        isSeedingTestData.value = false
      }
    }
  }

  fun clearAndSeedFullTestData(onDone: (String) -> Unit = {}) {
    if (!isParentMode) return
    if (isSeedingTestData.value) return
    viewModelScope.launch {
      isSeedingTestData.value = true
      try {
        if (cloudSync != null && currentUserId.isNotBlank()) {
          publishMasterCommandSafe("RESEED_TEST_DATA", "Reseeding full test dataset from Android")
          val wipeRes = cloudSync.clearAllCloudData()
          if (wipeRes.isSuccess) {
            cloudMasterDbFlow.value = emptyList()
            sharedChartsFlow.value = emptyList()
            cloudManualUpiFlow.value = emptyList()
          }
        }
        repository.clearAllMasterDbRecords()
        val dataset = MasterDbTestDataSeeder.buildFullDataset(adminOwnerUserId = currentUserId)
        for (entry in dataset.waitingListEntries) {
          repository.addWaitingListEntry(entry)
        }
        val savedChartIds = mutableListOf<Pair<Long, BirthChartMeta>>()
        for (chart in dataset.birthCharts) {
          val meta = chart.toMeta()
          val savedId = repository.saveChart(meta, ownerUserId = currentUserId)
          savedChartIds.add(savedId to meta.copy(id = savedId))
        }
        for (vastu in dataset.vastuRecords) {
          repository.saveVastuRecord(vastu.copy(ownerUserId = currentUserId))
        }
        for (upi in dataset.manualUpiRecords) {
          repository.addManualUpiRecord(upi)
        }
        for (pdf in dataset.uploadedPdfs) {
          repository.addUploadedPdf(
            uriString = pdf.uriString,
            displayName = pdf.displayName,
            uploadedAtMillis = pdf.uploadedAtMillis,
          )
        }
        dataset.uploadedPdfs.lastOrNull()?.let { latest ->
          repository.setPaymentPdf(latest.uriString, latest.displayName)
        }
        repository.saveGiftBonusTickets(dataset.giftBonusTickets)
        repository.saveLockedUpiRefs(dataset.lockedUpiRefs)
        repository.savePredictiveReports(dataset.savedReports)
        var cloudPushed = 0
        var chartsPushed = 0
        if (cloudSync != null && currentUserId.isNotBlank()) {
          for (entry in dataset.waitingListEntries) {
            if (cloudSync.submitMasterDbEntry(entry).isSuccess) cloudPushed++
          }
          for (upi in dataset.manualUpiRecords) {
            cloudSync.addManualUpiRecordCloud(upi)
          }
          for ((savedId, meta) in savedChartIds) {
            if (cloudSync.upsertSharedChart(meta, localId = savedId).isSuccess) {
              chartsPushed++
            }
          }
          publishMasterCommandSafe("SYNC_NOW", "Seeded $cloudPushed records & $chartsPushed charts from Android")
        }
        onDone(
          "Seeded ${dataset.waitingListEntries.size} records ($cloudPushed synced to Cloud), ${dataset.birthCharts.size} charts ($chartsPushed synced), " +
            "${dataset.vastuRecords.size} Vastu audits, ${dataset.manualUpiRecords.size} UPI rows, " +
            "${dataset.uploadedPdfs.size} PDFs, ${dataset.giftBonusTickets.size} tickets & " +
            "${dataset.savedReports.size} reports. Top rank: ${MasterDbTestDataSeeder.TEST_CLIENT_EMAIL} (Life Changer 30%).",
        )
      } finally {
        isSeedingTestData.value = false
      }
    }
  }

  fun createReconTestOnAndroid(onDone: (String) -> Unit = {}) {
    if (!isParentMode) {
      onDone("Owner access required.")
      return
    }
    viewModelScope.launch {
      val now = System.currentTimeMillis()
      val cal = java.util.Calendar.getInstance().apply { timeInMillis = now }
      val stamp = String.format(
        java.util.Locale.US,
        "%02d%02d%02d",
        cal.get(java.util.Calendar.HOUR_OF_DAY),
        cal.get(java.util.Calendar.MINUTE),
        cal.get(java.util.Calendar.SECOND),
      )
      val testName = "chk cr-andr--displ-w #$stamp"
      val email = currentUserEmail.trim().lowercase().ifBlank { com.example.cloud.PARENT_ADMIN_EMAIL }
      val entry = WaitingListEntity(
        personName = testName,
        birthDetails = "Reconciliation Test (Android -> Web) · #$stamp",
        packageId = "starter",
        packageTitle = "1. Starter Pack · 2 Weeks",
        priceLabel = "Test",
        durationDays = 14,
        phoneNumber = "9999900002",
        whatsappNumber = "9999900002",
        emailAddress = email,
        registeredAtMillis = now,
        isConfirmed = false,
        concernsSummary = "chk cr-andr--displ-w",
        notes = "RECON_TEST|FROM=ANDROID|STAMP=$stamp",
        paymentReference = "",
      )
      repository.addWaitingListEntry(entry)
      val pushRes = cloudSync?.submitMasterDbEntry(entry)
      if (pushRes != null && pushRes.isSuccess) {
        publishMasterCommandSafe("SYNC_NOW", "Reconciliation test $testName")
        val msg = "PASS Created \"$testName\" on Android & Cloud — click \"chk cr-andr--displ-w\" on Web Master DB!"
        syncStatusFlow.value = msg
        onDone(msg)
      } else {
        val err = pushRes?.exceptionOrNull()?.message ?: "cloud unavailable"
        val msg = "Saved locally, but Cloud push failed: $err"
        cloudErrorFlow.value = msg
        onDone(msg)
      }
    }
  }

  fun checkReconTestFromWebOnAndroid(onDone: (String) -> Unit = {}) {
    if (!isParentMode || cloudSync == null || currentUserId.isBlank()) {
      onDone("Sign in as Owner first.")
      return
    }
    viewModelScope.launch {
      val fetch = cloudSync.fetchMasterDbOnce(currentUserId, isParentMode, currentUserEmail)
      if (fetch.isFailure) {
        val msg = "Check failed: ${fetch.exceptionOrNull()?.message ?: "check network"}"
        cloudErrorFlow.value = msg
        onDone(msg)
        return@launch
      }
      val docs = fetch.getOrThrow()
      cloudMasterDbFlow.value = docs
      val hits = docs.filter {
        it.personName.contains("chk cr-w--displ-andr", ignoreCase = true) ||
          it.notes.contains("RECON_TEST|FROM=WEB", ignoreCase = true)
      }
      val msg = if (hits.isNotEmpty()) {
        "PASS: Found ${hits.size} Web test record(s) on Android DB — latest: \"${hits.first().personName}\""
      } else {
        "Not found yet on Android DB. Click \"chk cr-w--displ-andr\" on Web Master DB first, then tap this button again."
      }
      syncStatusFlow.value = msg
      onDone(msg)
    }
  }

  fun updateSettings(settings: AstroSettings) {
    viewModelScope.launch {
      repository.updateSettings(settings)
    }
  }

  fun setShowSettingsSheet(show: Boolean) {
    if (show && !isParentMode) return
    showSettingsSheet.value = show
  }

  fun updateSearchQuery(q: String) {
    searchQuery.value = q
  }

  companion object {
    fun factory(
      repository: AstroRepository,
      cloudSync: CloudSyncRepository? = null,
      currentUserId: String = "",
      currentUserEmail: String = "",
      isParentMode: Boolean = false,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return AstroViewModel(
            repository = repository,
            cloudSync = cloudSync,
            currentUserId = currentUserId,
            currentUserEmail = currentUserEmail,
            isParentMode = isParentMode,
          ) as T
        }
      }
  }
}
