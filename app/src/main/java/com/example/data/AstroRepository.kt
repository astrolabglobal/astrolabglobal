package com.example.data

import com.example.astrology.AstroSettings
import com.example.astrology.BirthChartMeta
import com.example.astrology.BoundReferralLink
import com.example.astrology.DiscountState
import com.example.astrology.GiftBonusTicket
import com.example.astrology.SavedPredictiveReport
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AstroRepository(
  private val dao: BirthChartDao,
  private val waitingListDao: WaitingListDao,
  private val manualUpiRecordDao: ManualUpiRecordDao,
  private val uploadedPdfDao: UploadedPdfDao,
  private val vastuRecordDao: VastuRecordDao,
  private val settingsStore: SettingsDataStore,
) {
  val savedCharts: Flow<List<BirthChartMeta>> = dao.getAllCharts().map { list ->
    list.map { it.toMeta() }
  }

  fun savedChartsForUser(userId: String): Flow<List<BirthChartMeta>> =
    dao.getChartsForUser(userId).map { list -> list.map { it.toMeta() } }

  val waitingListEntries: Flow<List<WaitingListEntity>> = waitingListDao.getAllEntries()
  val manualUpiRecords: Flow<List<ManualUpiRecordEntity>> = manualUpiRecordDao.getAllRecords()
  val uploadedPdfs: Flow<List<UploadedPdfEntity>> = uploadedPdfDao.getAllPdfs()
  val vastuRecords: Flow<List<VastuRecordEntity>> = vastuRecordDao.getAllRecords()

  fun vastuRecordsForUser(userId: String): Flow<List<VastuRecordEntity>> =
    vastuRecordDao.getRecordsForUser(userId)

  val settings: Flow<AstroSettings> = settingsStore.settingsFlow
  val activeChartId: Flow<Long> = settingsStore.activeChartIdFlow
  val merchantUpiId: Flow<String> = settingsStore.merchantUpiIdFlow
  val paymentPdf: Flow<Pair<String, String>> = settingsStore.paymentPdfFlow
  val discountState: Flow<DiscountState> = settingsStore.discountStateFlow
  val boundReferralLink: Flow<BoundReferralLink?> = settingsStore.boundReferralLinkFlow
  val giftBonusTickets: Flow<List<GiftBonusTicket>> = settingsStore.giftBonusTicketsFlow
  val lockedUpiRefs: Flow<Set<String>> = settingsStore.lockedUpiRefsFlow
  val savedPredictiveReports: Flow<List<SavedPredictiveReport>> = settingsStore.savedPredictiveReportsFlow
  val lastMasterCommandId: Flow<String> = settingsStore.lastMasterCommandIdFlow

  suspend fun saveChart(meta: BirthChartMeta, ownerUserId: String = ""): Long {
    return dao.upsertChart(BirthChartEntity.fromMeta(meta, ownerUserId))
  }

  suspend fun deleteChart(id: Long) {
    dao.deleteById(id)
  }

  suspend fun deleteChartForUser(id: Long, userId: String) {
    dao.deleteByIdForUser(id, userId)
  }

  suspend fun saveVastuRecord(record: VastuRecordEntity): Long {
    return vastuRecordDao.upsertRecord(record)
  }

  suspend fun deleteVastuRecord(id: Long) {
    vastuRecordDao.deleteById(id)
  }

  suspend fun deleteVastuRecordForUser(id: Long, userId: String) {
    vastuRecordDao.deleteByIdForUser(id, userId)
  }

  suspend fun addWaitingListEntry(entry: WaitingListEntity): Long {
    return waitingListDao.insertEntry(entry)
  }

  suspend fun setWaitingListConfirmation(id: Long, confirmed: Boolean, confirmedAtMillis: Long?) {
    waitingListDao.updateConfirmation(id, confirmed, confirmedAtMillis)
  }

  suspend fun setPaymentConfirmation(id: Long, paymentConfirmed: Boolean, paymentConfirmedAtMillis: Long?) {
    waitingListDao.updatePaymentConfirmation(id, paymentConfirmed, paymentConfirmedAtMillis)
  }

  suspend fun getMaxPackageSerialNumber(): Int? {
    return waitingListDao.getMaxPackageSerialNumber()
  }

  suspend fun confirmPaymentWithSerial(id: Long, confirmedAtMillis: Long, serialNumber: Int) {
    waitingListDao.updatePaymentConfirmedWithSerial(id, confirmedAtMillis, serialNumber)
  }

  suspend fun markPaymentDuplicate(id: Long) {
    waitingListDao.markPaymentDuplicate(id)
  }

  suspend fun updateContactDetails(id: Long, phoneNumber: String, whatsappNumber: String, emailAddress: String) {
    waitingListDao.updateContactDetails(id, phoneNumber, whatsappNumber, emailAddress)
  }

  suspend fun deleteWaitingListEntry(id: Long) {
    waitingListDao.deleteById(id)
  }

  suspend fun addManualUpiRecord(record: ManualUpiRecordEntity): Long {
    return manualUpiRecordDao.insertRecord(record)
  }

  suspend fun deleteManualUpiRecord(id: Long) {
    manualUpiRecordDao.deleteById(id)
  }

  suspend fun updateSettings(newSettings: AstroSettings) {
    settingsStore.updateSettings(newSettings)
  }

  suspend fun setActiveChartId(id: Long) {
    settingsStore.setActiveChartId(id)
  }

  suspend fun setMerchantUpiId(upiId: String) {
    settingsStore.setMerchantUpiId(upiId)
  }

  suspend fun setPaymentPdf(uriString: String, displayName: String) {
    settingsStore.setPaymentPdf(uriString, displayName)
  }

  suspend fun saveDiscountState(state: DiscountState) {
    settingsStore.saveDiscountState(state)
  }

  suspend fun saveBoundReferralLink(link: BoundReferralLink) {
    settingsStore.saveBoundReferralLink(link)
  }

  suspend fun saveGiftBonusTickets(tickets: List<GiftBonusTicket>) {
    settingsStore.saveGiftBonusTickets(tickets)
  }

  suspend fun addLockedUpiRef(normalizedRef: String) {
    settingsStore.addLockedUpiRef(normalizedRef)
  }

  suspend fun saveLockedUpiRefs(refs: Set<String>) {
    settingsStore.saveLockedUpiRefs(refs)
  }

  suspend fun savePredictiveReports(reports: List<SavedPredictiveReport>) {
    settingsStore.savePredictiveReports(reports)
  }

  suspend fun setLastMasterCommandId(commandId: String) {
    settingsStore.setLastMasterCommandId(commandId)
  }

  suspend fun clearAllMasterDbRecords() {
    waitingListDao.deleteAll()
    manualUpiRecordDao.deleteAll()
    uploadedPdfDao.deleteAll()
    dao.deleteAll()
    vastuRecordDao.deleteAll()
    settingsStore.setActiveChartId(-1L)
    settingsStore.setPaymentPdf("", "")
    settingsStore.saveDiscountState(DiscountState())
    settingsStore.clearBoundReferralLink()
    settingsStore.saveGiftBonusTickets(emptyList())
    settingsStore.saveLockedUpiRefs(emptySet())
    settingsStore.saveStoppedRemedyEntryIds(emptySet())
    settingsStore.saveJaapRecords(emptyList())
    settingsStore.savePredictiveReports(emptyList())
  }

  suspend fun addUploadedPdf(
    uriString: String,
    displayName: String,
    uploadedAtMillis: Long = System.currentTimeMillis(),
  ): UploadedPdfEntity {
    val nextSerial = (uploadedPdfDao.getMaxSerialNumber() ?: 0) + 1
    val entity = UploadedPdfEntity(
      serialNumber = nextSerial,
      uriString = uriString,
      displayName = displayName,
      uploadedAtMillis = uploadedAtMillis,
    )
    val insertedId = uploadedPdfDao.insertPdf(entity)
    return entity.copy(id = insertedId)
  }

  suspend fun deleteUploadedPdf(id: Long) {
    if (id > 0L) {
      uploadedPdfDao.deleteById(id)
    }
    val nextLatest = uploadedPdfDao.getLatestPdf()
    if (nextLatest != null) {
      settingsStore.setPaymentPdf(nextLatest.uriString, nextLatest.displayName)
    } else {
      settingsStore.setPaymentPdf("", "")
    }
  }
}
