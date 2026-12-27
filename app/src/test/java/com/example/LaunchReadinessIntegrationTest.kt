package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.astrology.GiftBonusTicketStatus
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.MasterDbTestDataSeeder
import com.example.astrology.PdfStatementMatcher
import com.example.astrology.PromoterRank
import com.example.data.AstroDatabase
import com.example.data.AstroRepository
import com.example.data.ManualUpiRecordEntity
import com.example.data.SettingsDataStore
import com.example.ui.AstroViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LaunchReadinessIntegrationTest {

  private lateinit var db: AstroDatabase
  private lateinit var repo: AstroRepository
  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() = runBlocking {
    Dispatchers.setMain(testDispatcher)
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, AstroDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    val store = SettingsDataStore(context)
    repo = AstroRepository(
      dao = db.birthChartDao(),
      waitingListDao = db.waitingListDao(),
      manualUpiRecordDao = db.manualUpiRecordDao(),
      uploadedPdfDao = db.uploadedPdfDao(),
      vastuRecordDao = db.vastuRecordDao(),
      settingsStore = store,
    )
    repo.clearAllMasterDbRecords()
    repo.setMerchantUpiId("")
  }

  @After
  fun tearDown() {
    db.close()
    Dispatchers.resetMain()
  }

  private fun newAdminVm() = AstroViewModel(
    repository = repo,
    cloudSync = null,
    currentUserId = "admin_uid",
    currentUserEmail = MasterDbTestDataSeeder.PARENT_EMAIL,
    isParentMode = true,
  )

  private fun newClientVm(uid: String, email: String) = AstroViewModel(
    repository = repo,
    cloudSync = null,
    currentUserId = uid,
    currentUserEmail = email,
    isParentMode = false,
  )

  @Test
  fun `admin seeds full suite and top rank client sees Life Changer 30 while unrelated client sees nothing`() = runBlocking {
    val adminVm = newAdminVm()
    val bhuvneshVm = newClientVm("bhuvnesh_uid", MasterDbTestDataSeeder.TEST_CLIENT_EMAIL)
    val strangerVm = newClientVm("stranger_uid", "stranger.client@gmail.com")

    val j1 = launch { adminVm.uiState.collect {} }
    val j2 = launch { bhuvneshVm.uiState.collect {} }
    val j3 = launch { strangerVm.uiState.collect {} }

    val seedDone = CompletableDeferred<String>()
    adminVm.clearAndSeedFullTestData { seedDone.complete(it) }
    val seedMessage = withTimeout(10_000) { seedDone.await() }
    assertTrue("Expected seed confirmation message, got: $seedMessage", seedMessage.contains("Life Changer 30%"))

    val adminState = withTimeout(10_000) {
      adminVm.uiState.first {
        it.waitingListEntries.size == 50 &&
          it.savedCharts.size == 6 &&
          it.vastuRecords.size == 4 &&
          it.manualUpiRecords.size == 8 &&
          it.uploadedPdfs.size == 2 &&
          it.giftBonusTickets.size == 4 &&
          it.savedPredictiveReports.size == 6
      }
    }
    assertEquals(50, adminState.waitingListEntries.size)

    // Reseed a SECOND time -> must stay strictly idempotent with zero duplicates
    val reseedDone = CompletableDeferred<String>()
    adminVm.clearAndSeedFullTestData { reseedDone.complete(it) }
    withTimeout(10_000) { reseedDone.await() }
    val afterReseed = withTimeout(10_000) {
      adminVm.uiState.first {
        it.waitingListEntries.size == 50 &&
          it.savedCharts.size == 6 &&
          it.vastuRecords.size == 4 &&
          it.manualUpiRecords.size == 8 &&
          it.uploadedPdfs.size == 2 &&
          it.giftBonusTickets.size == 4 &&
          it.savedPredictiveReports.size == 6
      }
    }
    assertEquals(50, afterReseed.waitingListEntries.size)

    // Bhuvnesh sees ONLY Bhuvnesh's own/family/commercial + referral entries (39), 3 tickets, 3 reports
    val bState = withTimeout(10_000) {
      bhuvneshVm.uiState.first {
        it.waitingListEntries.size == 39 &&
          it.giftBonusTickets.size == 3 &&
          it.savedPredictiveReports.size == 3
      }
    }
    val bSummary = GroupPromoterEngine.summaryForUser(bState.waitingListEntries, bState.currentUserEmail)
    assertEquals(PromoterRank.LIFE_CHANGER, bSummary.rank)
    assertEquals(30, bSummary.rank.commissionPercent)
    assertTrue(bSummary.isRankDisplayVisible)

    // Unrelated Client MUST see zero of Bhuvnesh's/Anita's/Rajesh's records, tickets, or reports
    val sState = withTimeout(10_000) {
      strangerVm.uiState.first { it.currentUserEmail == "stranger.client@gmail.com" }
    }
    assertEquals(0, sState.waitingListEntries.size)
    assertEquals(0, sState.giftBonusTickets.size)
    assertEquals(0, sState.savedPredictiveReports.size)
    assertEquals(0, sState.uploadedPdfs.size)
    assertEquals("", sState.paymentPdfName)

    j1.cancel(); j2.cancel(); j3.cancel()
  }

  @Test
  fun `client cannot perform any admin-only mutation`() = runBlocking {
    val adminVm = newAdminVm()
    val clientVm = newClientVm("client_uid", "regular.client@gmail.com")

    val j1 = launch { adminVm.uiState.collect {} }
    val j2 = launch { clientVm.uiState.collect {} }

    val seedDone = CompletableDeferred<String>()
    adminVm.clearAndSeedFullTestData { seedDone.complete(it) }
    withTimeout(10_000) { seedDone.await() }

    val seededAdminState = withTimeout(10_000) {
      adminVm.uiState.first { it.waitingListEntries.size == 50 && it.giftBonusTickets.size == 4 }
    }
    val pendingEntry = seededAdminState.waitingListEntries.first { !it.paymentConfirmed }
    val pendingTicket = seededAdminState.giftBonusTickets.first { it.status == GiftBonusTicketStatus.PENDING }

    // Attempt EVERY admin-only operation as Client -> ALL must be blocked!
    clientVm.clearAllMasterDbRecords()
    clientVm.clearAndSeedFullTestData()
    clientVm.deleteWaitingListEntry(pendingEntry.id)
    clientVm.confirmPaymentFromPdf(pendingEntry.id, System.currentTimeMillis(), 9999)
    clientVm.markPaymentDuplicate(pendingEntry.id)
    clientVm.resolveGiftBonusTicket(pendingTicket.id, "UPIHACK12345")
    clientVm.saveMerchantUpiId("hacker@upi")
    clientVm.savePaymentPdf("content://fake", "fake.pdf")
    clientVm.addManualUpiRecord(
      ManualUpiRecordEntity(
        upiReference = "UPIHACK9999",
        normalizedRef = "UPIHACK9999",
        payerName = "Hacker",
        amountLabel = "Rs 1000",
        paymentDate = "25 Dec 2026",
        notes = "Unauthorized",
        sourcePdfName = "fake.pdf",
        createdAtMillis = System.currentTimeMillis(),
      ),
    )
    clientVm.setShowSettingsSheet(true)
    assertEquals("", clientVm.exportMasterDbBackupJson())

    val restoreDeferred = CompletableDeferred<Result<String>>()
    clientVm.restoreMasterDbFromBackupJson("{}") { restoreDeferred.complete(it) }
    val restoreResult = withTimeout(5_000) { restoreDeferred.await() }

    assertTrue("Expected client restore failure", restoreResult.isFailure)
    assertFalse("Client must not open admin settings sheet", clientVm.uiState.value.showSettingsSheet)
    assertEquals(50, adminVm.uiState.value.waitingListEntries.size)
    assertFalse(
      "Pending entry must remain unconfirmed after client attack",
      adminVm.uiState.value.waitingListEntries.first { it.id == pendingEntry.id }.paymentConfirmed,
    )
    assertEquals(
      GiftBonusTicketStatus.PENDING,
      adminVm.uiState.value.giftBonusTickets.first { it.id == pendingTicket.id }.status,
    )
    assertEquals("", repo.merchantUpiId.first())
    assertEquals(2, repo.uploadedPdfs.first().size)

    j1.cancel(); j2.cancel()
  }

  @Test
  fun `gift bonus ticket submit resolve locks upi ref and backup restore recovers all data`() = runBlocking {
    val adminVm = newAdminVm()
    val clientVm = newClientVm("bhuvnesh_uid", MasterDbTestDataSeeder.TEST_CLIENT_EMAIL)

    val j1 = launch { adminVm.uiState.collect {} }
    val j2 = launch { clientVm.uiState.collect {} }

    val seedDone = CompletableDeferred<String>()
    adminVm.clearAndSeedFullTestData { seedDone.complete(it) }
    withTimeout(10_000) { seedDone.await() }
    withTimeout(10_000) {
      adminVm.uiState.first { it.waitingListEntries.size == 50 && it.giftBonusTickets.size == 4 }
    }
    withTimeout(10_000) {
      clientVm.uiState.first { it.giftBonusTickets.size == 3 }
    }

    // Client submits a new bonus ticket
    val createdDeferred = CompletableDeferred<String>()
    val gid = GroupPromoterEngine.groupIdFromEmail(MasterDbTestDataSeeder.TEST_CLIENT_EMAIL)
    clientVm.submitGiftBonusTicket(
      clientName = "Bhuvnesh Gupta",
      groupId = gid,
      promoterId = GroupPromoterEngine.promoterIdForGroup(gid),
      whatsappNumber = "9876543210",
      requestedAmountInr = 900,
      couponCodesSummary = "GFT-LIFE-9901",
      clientUpiId = "bhuvneshgupta19@okaxis",
      clientNote = "E2E test ticket",
    ) { createdDeferred.complete(it.id) }
    val createdTicketId = withTimeout(10_000) { createdDeferred.await() }
    assertTrue(createdTicketId.isNotBlank())

    withTimeout(10_000) { adminVm.uiState.first { it.giftBonusTickets.size == 5 } }

    // Admin resolves it with UPI ref -> ref becomes LOCKED
    val payoutRef = "UPI8887776665"
    val resolveDeferred = CompletableDeferred<Unit>()
    adminVm.resolveGiftBonusTicket(createdTicketId, payoutRef) { resolveDeferred.complete(Unit) }
    withTimeout(10_000) { resolveDeferred.await() }

    val afterResolve = withTimeout(10_000) {
      adminVm.uiState.first {
        it.giftBonusTickets.any { t -> t.id == createdTicketId && t.status == GiftBonusTicketStatus.RESOLVED } &&
          PdfStatementMatcher.isRefLocked(payoutRef, it.lockedUpiRefs)
      }
    }
    val resolvedTicket = afterResolve.giftBonusTickets.first { it.id == createdTicketId }
    assertEquals(GiftBonusTicketStatus.RESOLVED, resolvedTicket.status)
    assertEquals(payoutRef, resolvedTicket.paymentUpiRefNo)

    // Backup -> Clear All -> Restore round-trip
    val backupJson = adminVm.exportMasterDbBackupJson()
    assertTrue(backupJson.isNotBlank())

    val clearDone = CompletableDeferred<String>()
    adminVm.clearAllMasterDbRecords { clearDone.complete(it) }
    withTimeout(10_000) { clearDone.await() }
    withTimeout(10_000) {
      adminVm.uiState.first {
        it.waitingListEntries.isEmpty() &&
          it.giftBonusTickets.isEmpty() &&
          it.savedCharts.isEmpty() &&
          it.vastuRecords.isEmpty() &&
          it.uploadedPdfs.isEmpty()
      }
    }

    val restoreDeferred = CompletableDeferred<Result<String>>()
    adminVm.restoreMasterDbFromBackupJson(backupJson) { restoreDeferred.complete(it) }
    val restoreSummary = withTimeout(10_000) { restoreDeferred.await().getOrThrow() }

    assertTrue("Expected restore summary, got: $restoreSummary", restoreSummary.contains("Restored 50"))
    val restoredState = withTimeout(10_000) {
      adminVm.uiState.first {
        it.waitingListEntries.size == 50 &&
          it.giftBonusTickets.size == 5 &&
          it.savedPredictiveReports.size == 6
      }
    }
    assertTrue(PdfStatementMatcher.isRefLocked(payoutRef, restoredState.lockedUpiRefs))

    j1.cancel(); j2.cancel()
  }
}
