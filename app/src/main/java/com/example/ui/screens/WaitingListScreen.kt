package com.example.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.astrology.ClientDurationStatusHelper
import com.example.astrology.ClientIdentityHelper
import com.example.astrology.DiscountSchemeConfig
import com.example.astrology.DocumentExportHelper
import com.example.astrology.GiftBonusTicket
import com.example.astrology.GiftBonusTicketStatus
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.GroupPromoterSummary
import com.example.astrology.PdfMatchResult
import com.example.data.SettingsDataStore
import com.example.ui.components.A4StickerLabelDialog
import com.example.ui.components.CompletedDurationClientsDialog
import com.example.ui.components.DiscountSchemeAdminDialog
import com.example.ui.components.VastuProductsCatalogueDialog
import com.example.vastu.VastuProductCatalogueDefaults
import com.example.astrology.PdfStatementMatcher
import com.example.astrology.PromoterRank
import com.example.astrology.SolutionClockCalculator
import java.io.File
import com.example.data.ManualUpiRecordEntity
import com.example.data.UploadedPdfEntity
import com.example.data.WaitingListEntity
import com.example.ui.AstroUiState
import com.example.ui.components.CelestialCard
import com.example.ui.components.ConfirmationDispatchDialog
import com.example.ui.components.EditContactDetailsDialog
import com.example.ui.components.EmfEnergyTestDialog
import com.example.ui.components.ExportFormatDialog
import com.example.ui.components.GiftBonusTicketsDialog
import com.example.ui.components.GroupIdDatabaseDialog
import com.example.ui.components.JointPaymentDialog
import com.example.ui.components.LaptopPdfUploadDialog
import com.example.ui.components.LiveSolutionClockBanner
import com.example.ui.components.ManualUpiRecordsDialog
import com.example.ui.components.MasterDbPredictiveReportsDialog
import com.example.ui.components.ParentUpdateAvailableBanner
import com.example.ui.components.PdfSearchResultsDialog
import com.example.ui.components.TestAccountsGuideDialog
import com.example.ui.components.TicketsPendingDialog
import com.example.ui.components.UpiTicketStatus
import com.example.ui.components.UpiTicketStore
import com.example.ui.components.launchEmail
import com.example.ui.components.launchSms
import com.example.ui.components.launchWhatsApp
import com.example.ui.components.rememberCurrentEpochMillis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.PaymentYellow
import com.example.ui.theme.PaymentYellowContainer
import com.example.ui.theme.PaymentYellowText
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer

@Composable
fun WaitingListScreen(
  uiState: AstroUiState,
  onToggleConfirmed: (WaitingListEntity, Boolean, Long?) -> Unit,
  onUploadPaymentPdf: (uriString: String, displayName: String) -> Unit,
  onDeleteUploadedPdf: (id: Long) -> Unit = {},
  onConfirmPaymentFromPdf: (id: Long, confirmedAtMillis: Long, serialNumber: Int?) -> Unit,
  onMarkPaymentDuplicate: (id: Long) -> Unit,
  onAddManualUpiRecord: (ManualUpiRecordEntity, (List<String>) -> Unit) -> Unit,
  onDeleteManualUpiRecord: (Long) -> Unit,
  onMatchManualRecords: ((List<String>) -> Unit) -> Unit,
  onUpdateContactDetails: (id: Long, phone: String, whatsapp: String, email: String) -> Unit,
  onSyncParentDb: () -> Unit = {},
  onDeleteEntry: (Long) -> Unit,
  onOpenKundli: (Long) -> Unit,
  onExportBackupJson: () -> String = { "" },
  onRestoreBackupJson: (String, (Result<String>) -> Unit) -> Unit = { _, _ -> },
  onResolveGiftBonusTicket: (ticketId: String, paymentUpiRefNo: String, (GiftBonusTicket) -> Unit) -> Unit = { _, _, _ -> },
  onClearAndSeedTestData: ((String) -> Unit) -> Unit = {},
  onClearAllRecords: ((String) -> Unit) -> Unit = {},
  onCreateReconTestAndrToWeb: ((String) -> Unit) -> Unit = {},
  onCheckReconTestWebToAndr: ((String) -> Unit) -> Unit = {},
  onOpenWebsite: () -> Unit = {},
  onBackHome: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val nowMillis = rememberCurrentEpochMillis()
  var filterIndex by remember { mutableIntStateOf(0) }
  var searchQuery by remember { mutableStateOf("") }
  var dispatchTarget by remember { mutableStateOf<WaitingListEntity?>(null) }
  var contactEditTarget by remember { mutableStateOf<WaitingListEntity?>(null) }
  var exportRecordTarget by remember { mutableStateOf<WaitingListEntity?>(null) }
  var showManualUpiDialog by remember { mutableStateOf(false) }
  var showLaptopUploadDialog by remember { mutableStateOf(false) }
  var showTicketsPendingDialog by remember { mutableStateOf(false) }
  var showJointPaymentDialog by remember { mutableStateOf(false) }
  var showGroupIdDbDialog by remember { mutableStateOf(false) }
  var showGiftBonusTicketsDialog by remember { mutableStateOf(false) }
  var showPredictiveReportsDialog by remember { mutableStateOf(false) }
  var showCreateLabelDialog by remember { mutableStateOf(false) }
  var showDiscountSchemeDialog by remember { mutableStateOf(false) }
  var showCompletedClientsDialog by remember { mutableStateOf(false) }
  var showVastuCatalogueDialog by remember { mutableStateOf(false) }
  var showEmfEnergyTestDialog by remember { mutableStateOf(false) }
  var showSeedConfirmDialog by remember { mutableStateOf(false) }
  var showClearAllConfirmDialog by remember { mutableStateOf(false) }
  var reconTestStatus by remember { mutableStateOf("") }
  var showTestAccountsDialog by remember { mutableStateOf(false) }
  var advancedKundliTarget by remember { mutableStateOf<Pair<com.example.astrology.AdvancedKundliReport, String>?>(null) }
  var isSeedingData by remember { mutableStateOf(false) }
  var supportTickets by remember { mutableStateOf(UpiTicketStore.reconcileAll(context).first) }
  var isSearchingPdf by remember { mutableStateOf(false) }
  var pdfMatchResult by remember { mutableStateOf<PdfMatchResult?>(null) }
  var searchedPdfLabel by remember { mutableStateOf("") }

  val adminPrefsStore = remember(context) { SettingsDataStore(context.applicationContext) }
  val discountSchemeConfig by adminPrefsStore.discountSchemeConfigFlow.collectAsState(initial = DiscountSchemeConfig())
  val stoppedRemedyIds by adminPrefsStore.stoppedRemedyEntryIdsFlow.collectAsState(initial = emptySet())
  val vastuCatalogueItems by adminPrefsStore.vastuProductsCatalogueFlow.collectAsState(
    initial = remember { VastuProductCatalogueDefaults.buildDefaultCatalogue() },
  )
  val completedClients = remember(uiState.waitingListEntries, stoppedRemedyIds, nowMillis) {
    ClientDurationStatusHelper.completedClientsForMasterDb(
      entries = uiState.waitingListEntries,
      stoppedEntryIds = stoppedRemedyIds,
      nowMillis = nowMillis,
    )
  }

  val pendingBonusTicketsCount = uiState.giftBonusTickets.count {
    it.status == GiftBonusTicketStatus.PENDING
  }

  val backupLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json"),
  ) { uri: Uri? ->
    if (uri != null) {
      val json = onExportBackupJson()
      val res = DocumentExportHelper.writeToUri(context, uri, json.toByteArray(Charsets.UTF_8))
      Toast.makeText(
        context,
        if (res.isSuccess) "Master DB Backup saved successfully!" else "Backup failed: ${res.exceptionOrNull()?.message}",
        Toast.LENGTH_LONG,
      ).show()
    }
  }

  val restoreLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri: Uri? ->
    if (uri != null) {
      try {
        val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
        onRestoreBackupJson(raw) { result ->
          Toast.makeText(
            context,
            result.getOrElse { "Restore failed: ${it.message}" },
            Toast.LENGTH_LONG,
          ).show()
        }
      } catch (e: Exception) {
        Toast.makeText(context, "Could not read backup file: ${e.message}", Toast.LENGTH_LONG).show()
      }
    }
  }

  val openTicketsCount = supportTickets.count {
    it.status == UpiTicketStatus.PENDING || it.status == UpiTicketStatus.PARTIAL_BUNDLE
  }
  val activeJointCount = supportTickets.count {
    it.isJointPayment && it.status != UpiTicketStatus.CONFIRMED
  }
  val totalJointCount = supportTickets.count { it.isJointPayment }

  val pdfPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri: Uri? ->
    if (uri != null) {
      try {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      } catch (_: Exception) {
        // Persistable permission may not be offered by every provider
      }
      val displayName = resolveDocumentDisplayName(context, uri)
      onUploadPaymentPdf(uri.toString(), displayName)
      val nextSerial = (uiState.uploadedPdfs.maxOfOrNull { it.serialNumber } ?: 0) + 1
      Toast.makeText(context, "Uploaded #$nextSerial: $displayName", Toast.LENGTH_SHORT).show()
    }
  }

  val entries = uiState.waitingListEntries
  val storedPdfs = remember(uiState.uploadedPdfs, uiState.paymentPdfUri, uiState.paymentPdfName) {
    if (uiState.uploadedPdfs.isNotEmpty()) {
      uiState.uploadedPdfs
    } else if (uiState.paymentPdfUri.isNotBlank()) {
      listOf(
        UploadedPdfEntity(
          id = -1L,
          serialNumber = 1,
          uriString = uiState.paymentPdfUri,
          displayName = uiState.paymentPdfName.ifBlank { "payment_statement.pdf" },
          uploadedAtMillis = System.currentTimeMillis(),
        )
      )
    } else {
      emptyList()
    }
  }
  val pendingCount = entries.count { !it.isConfirmed }
  val confirmedCount = entries.count { it.isConfirmed }
  val yellowCount = entries.count { !it.paymentConfirmed && !it.isDuplicateRef }
  val greenCount = entries.count { it.paymentConfirmed }
  val redCount = entries.count { it.isDuplicateRef }
  val filtered = remember(entries, filterIndex, searchQuery) {
    val byStatus = when (filterIndex) {
      1 -> entries.filter { !it.isConfirmed }
      2 -> entries.filter { it.isConfirmed }
      else -> entries
    }
    val q = searchQuery.trim()
    if (q.isEmpty()) byStatus
    else byStatus.filter { e ->
      ClientIdentityHelper.resolveClientId(e).contains(q, ignoreCase = true) ||
        GroupPromoterEngine.resolveEntryGroupId(e).contains(q, ignoreCase = true) ||
        GroupPromoterEngine.resolveEntryPromoterRef(e).contains(q, ignoreCase = true) ||
        e.personName.contains(q, ignoreCase = true) ||
        e.phoneNumber.contains(q, ignoreCase = true) ||
        e.packageTitle.contains(q, ignoreCase = true)
    }
  }
  val groupSummaries = remember(entries, uiState.currentUserEmail) {
    GroupPromoterEngine.computeAllGroupSummaries(entries, uiState.currentUserEmail)
  }
  val groupSummaryById = remember(groupSummaries) {
    groupSummaries.associateBy { it.groupId.uppercase() }
  }
  val qualifiedPromotersCount = groupSummaries.count { it.isQualifiedPromoter }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianNight),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 640.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "MY MASTER DATABASE",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold,
              )
              Text(
                text = "My Master Database",
                style = MaterialTheme.typography.displayMedium,
                color = StarlightIvory,
              )
            }
            IconButton(
              onClick = onBackHome,
              modifier = Modifier.testTag("waiting_close_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close page",
                tint = StarlightMuted,
              )
            }
          }
          Text(
            text = "All GPay-confirmed records shift here with their concerned Kundli data and Confirmed tick button. Tick Confirmed to start the running clock and send WhatsApp, SMS & Email.",
            style = MaterialTheme.typography.bodySmall,
            color = StarlightMuted,
          )
        }
      }

      // Live Cloud Sync status & one-tap sync banner (Parent & Client modes)
      if (uiState.isParentMode || uiState.currentUserEmail.isNotBlank()) {
        item {
          ParentUpdateAvailableBanner(
            unseenCount = uiState.unseenUserChartsCount,
            totalSyncedCharts = uiState.sharedCharts.size,
            totalCloudMasterDb = uiState.cloudMasterDbDocs.size,
            errorMessage = uiState.cloudError,
            statusMessage = uiState.syncStatusMessage,
            onSyncNow = onSyncParentDb,
          )
        }
      }

      // Quick Database Controls right at the top of Master DB: Backup, Restore, Clear All & Optional Seed
      item {
        val hasRecords = uiState.waitingListEntries.isNotEmpty()
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MidnightSurface,
          border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.55f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Backup,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "DATABASE BACKUP, RESTORE & CLEAR",
                style = MaterialTheme.typography.labelSmall,
                color = ChampagneGold,
                fontWeight = FontWeight.Bold,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  backupLauncher.launch("Astrolabe_MasterDB_Backup_${System.currentTimeMillis()}.json")
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("master_db_backup_button"),
              ) {
                Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Backup DB", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
              }
              Button(
                onClick = {
                  restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = TrineTeal, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("master_db_restore_button"),
              ) {
                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Restore DB", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
              }
            }
            OutlinedButton(
              onClick = {
                val (syncedList, count) = UpiTicketStore.reconcileAll(context)
                supportTickets = syncedList
                Toast.makeText(
                  context,
                  "Reconciled $count UPI Ref group${if (count == 1) "" else "s"} both ways!",
                  Toast.LENGTH_LONG,
                ).show()
              },
              border = BorderStroke(1.2.dp, TrineTeal.copy(alpha = 0.85f)),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_reconcile_all_button"),
            ) {
              Icon(Icons.Default.Sync, contentDescription = null, tint = TrineTeal, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text("Reconcile All Tickets & Joint Payments", style = MaterialTheme.typography.labelMedium, color = TrineTeal, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = { showClearAllConfirmDialog = true },
                enabled = !isSeedingData,
                colors = ButtonDefaults.buttonColors(containerColor = SquareCopper, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("master_db_clear_all_button"),
              ) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Clear All Records", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              OutlinedButton(
                onClick = { showSeedConfirmDialog = true },
                enabled = !isSeedingData,
                border = BorderStroke(1.2.dp, PaymentGreen.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("master_db_load_test_data_button"),
              ) {
                if (isSeedingData) {
                  CircularProgressIndicator(
                    color = PaymentGreen,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp),
                  )
                } else {
                  Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = PaymentGreen, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                  text = if (isSeedingData) "Seeding..." else if (hasRecords) "Reseed (50)" else "Seed 50 (Test)",
                  style = MaterialTheme.typography.labelMedium,
                  color = PaymentGreen,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            Text(
              text = "Reconciliation Test (Android <-> Web)",
              style = MaterialTheme.typography.labelSmall,
              color = ChampagneGold,
              fontWeight = FontWeight.Bold,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  reconTestStatus = "Creating test record on Android & Cloud..."
                  onCreateReconTestAndrToWeb { msg -> reconTestStatus = msg }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TrineTeal, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("recon_test_andr_to_web_btn"),
              ) {
                Text(
                  text = "chk cr-andr--displ-w",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              OutlinedButton(
                onClick = {
                  reconTestStatus = "Checking Cloud DB for Web test record..."
                  onCheckReconTestWebToAndr { msg -> reconTestStatus = msg }
                },
                border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("recon_test_web_to_andr_btn"),
              ) {
                Text(
                  text = "chk cr-w--displ-andr",
                  style = MaterialTheme.typography.labelSmall,
                  color = ChampagneGold,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
            if (reconTestStatus.isNotBlank()) {
              Text(
                text = reconTestStatus,
                style = MaterialTheme.typography.bodySmall,
                color = if (reconTestStatus.startsWith("PASS")) PaymentGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      // 1. Upload Payment File & 2. Search UPI Reference actions card
      item {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = MidnightSurface,
          border = BorderStroke(1.dp, CelestialOutline),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.PictureAsPdf,
                contentDescription = null,
                tint = ChampagneGold,
                modifier = Modifier.size(18.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Payment Statement PDF Verification",
                  style = MaterialTheme.typography.titleSmall,
                  color = StarlightIvory,
                )
                Text(
                  text = if (storedPdfs.isNotEmpty()) {
                    "${storedPdfs.size} PDF file${if (storedPdfs.size == 1) "" else "s"} saved in Master DB"
                  } else {
                    "No PDF uploaded yet"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (storedPdfs.isNotEmpty()) TrineTeal else StarlightDim,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            // Persistent list of uploaded PDFs with separate serial number, date & time
            if (storedPdfs.isNotEmpty()) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("uploaded_pdfs_list"),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                storedPdfs.forEachIndexed { idx, pdf ->
                  val isLatest = idx == 0
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isLatest) GoldContainer else IndigoElevated,
                    border = BorderStroke(
                      1.dp,
                      if (isLatest) AntiqueBrass.copy(alpha = 0.7f) else CelestialOutlineSubtle,
                    ),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("uploaded_pdf_row_${pdf.serialNumber}"),
                  ) {
                    Row(
                      modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isLatest) TrineTeal else ChampagneGold,
                      ) {
                        Text(
                          text = "#${pdf.serialNumber}",
                          style = MaterialTheme.typography.labelSmall,
                          color = Color.White,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                      }
                      Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                      ) {
                        Text(
                          text = pdf.displayName,
                          style = MaterialTheme.typography.labelMedium,
                          color = StarlightIvory,
                          fontWeight = FontWeight.SemiBold,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = "Uploaded: ${SolutionClockCalculator.formatDateTime(pdf.uploadedAtMillis)}",
                          style = MaterialTheme.typography.labelSmall,
                          color = StarlightMuted,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                      if (isLatest) {
                        Surface(
                          shape = RoundedCornerShape(6.dp),
                          color = AntiqueBrass.copy(alpha = 0.2f),
                          border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.6f)),
                        ) {
                          Text(
                            text = "LATEST",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                          )
                        }
                      } else if (PdfStatementMatcher.isGpayStatementFileName(pdf.displayName)) {
                        Surface(
                          shape = RoundedCornerShape(6.dp),
                          color = PaymentGreenContainer,
                          border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.5f)),
                        ) {
                          Text(
                            text = "GPAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = PaymentGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                          )
                        }
                      }
                      IconButton(
                        onClick = {
                          deleteLaptopPdfIfOwned(context, pdf.uriString)
                          onDeleteUploadedPdf(pdf.id)
                          Toast.makeText(
                            context,
                            "Deleted #${pdf.serialNumber}: ${pdf.displayName}",
                            Toast.LENGTH_SHORT,
                          ).show()
                        },
                        modifier = Modifier.testTag("delete_uploaded_pdf_${pdf.serialNumber}"),
                      ) {
                        Icon(
                          imageVector = Icons.Default.Delete,
                          contentDescription = "Delete uploaded PDF ${pdf.displayName}",
                          tint = SquareCopper,
                          modifier = Modifier.size(20.dp),
                        )
                      }
                    }
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = { showLaptopUploadDialog = true },
                border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.75f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("upload_payment_file_button"),
              ) {
                Icon(Icons.Default.Laptop, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                  text = "1. Upload from Laptop",
                  style = MaterialTheme.typography.labelSmall,
                  color = ChampagneGold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Button(
                onClick = {
                  if (storedPdfs.isEmpty()) {
                    Toast.makeText(context, "Please upload a gpay_statement_*.*_*.* PDF file first.", Toast.LENGTH_SHORT).show()
                    return@Button
                  }
                  val exactMatches = storedPdfs.filter { PdfStatementMatcher.isGpayStatementExactPattern(it.displayName) }
                  val targetPdfs = if (exactMatches.isNotEmpty()) {
                    exactMatches
                  } else {
                    storedPdfs.filter { PdfStatementMatcher.isGpayStatementFileName(it.displayName) }
                  }
                  if (targetPdfs.isEmpty()) {
                    pdfMatchResult = PdfMatchResult.Error(
                      "No uploaded PDF matches gpay_statement_*.*_*.*. Please upload a Google Pay statement file named gpay_statement_*.*_*.* and search again.",
                    )
                    searchedPdfLabel = "gpay_statement_*.*_*.*"
                    return@Button
                  }
                  isSearchingPdf = true
                  scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                      val bytesList = mutableListOf<ByteArray>()
                      var readableCount = 0
                      val matchedNames = mutableListOf<String>()
                      for (pdf in targetPdfs) {
                        try {
                          val parsedUri = Uri.parse(pdf.uriString)
                          val bytes = if (parsedUri.scheme == "file" && !parsedUri.path.isNullOrBlank()) {
                            java.io.File(parsedUri.path!!).takeIf { it.exists() }?.readBytes()
                          } else {
                            context.contentResolver.openInputStream(parsedUri)?.use { it.readBytes() }
                          }
                          if (bytes != null && bytes.isNotEmpty()) {
                            bytesList.add(bytes)
                            matchedNames.add(pdf.displayName)
                            readableCount++
                          }
                        } catch (_: Exception) {
                          // Skip expired/moved older PDF while continuing to scan other gpay_statement files
                        }
                      }
                      if (bytesList.isEmpty()) {
                        Pair(
                          "gpay_statement_*.*_*.*",
                          PdfMatchResult.Error("Permission expired or files moved. Please tap Upload Payment File again."),
                        )
                      } else {
                        val label = if (readableCount == 1) {
                          matchedNames.first()
                        } else {
                          "$readableCount gpay_statement PDFs"
                        }
                        val manualRefs = uiState.manualUpiRecords.map { it.normalizedRef }
                        Pair(
                          label,
                          PdfStatementMatcher.matchEntriesAgainstMultiplePdfBytes(
                            pdfBytesList = bytesList,
                            entries = entries,
                            manualNormalizedRefs = manualRefs,
                            lockedNormalizedRefs = uiState.lockedUpiRefs,
                          ),
                        )
                      }
                    }
                    val result = outcome.second
                    if (result is PdfMatchResult.Success) {
                      val confirmedAt = System.currentTimeMillis()
                      result.items
                        .filter { it.matched && !it.alreadyConfirmed && !it.isDuplicate }
                        .forEach { item ->
                          onConfirmPaymentFromPdf(item.entryId, confirmedAt, item.assignedSerialNumber)
                        }
                      result.items
                        .filter { it.isDuplicate && !it.alreadyConfirmed }
                        .forEach { item ->
                          onMarkPaymentDuplicate(item.entryId)
                        }
                    }
                    isSearchingPdf = false
                    searchedPdfLabel = outcome.first
                    pdfMatchResult = result
                  }
                },
                enabled = !isSearchingPdf,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("search_upi_reference_button"),
              ) {
                if (isSearchingPdf) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Color.White,
                    strokeWidth = 2.dp,
                  )
                } else {
                  Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                  text = "2. Search UPI Reference",
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }

            // Subtle note / fallback option
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 36.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "लैपटॉप से सीधा PDF अपलोड (Wi-Fi / USB)",
                style = MaterialTheme.typography.labelSmall,
                color = StarlightDim,
                modifier = Modifier.weight(1f),
              )
              Row(
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { pdfPickerLauncher.launch(arrayOf("application/pdf")) }
                  .padding(horizontal = 8.dp)
                  .testTag("upload_from_phone_fallback_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.UploadFile,
                  contentDescription = null,
                  tint = StarlightMuted,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "Phone file",
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightMuted,
                )
              }
            }

            // Fill UPI Reference Records (manual entry from GPay payment PDF)
            Button(
              onClick = { showManualUpiDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = TrineTeal,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("fill_upi_records_button"),
            ) {
              Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = if (uiState.manualUpiRecords.isNotEmpty()) {
                  "Fill UPI Reference Records (${uiState.manualUpiRecords.size})"
                } else {
                  "Fill UPI Reference Records"
                },
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Tickets Pending button on Master DB
            Button(
              onClick = {
                supportTickets = UpiTicketStore.reconcileAll(context).first
                showTicketsPendingDialog = true
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (openTicketsCount > 0) SquareCopper else IndigoElevated,
                contentColor = if (openTicketsCount > 0) Color.White else StarlightIvory,
              ),
              border = if (openTicketsCount > 0) null else BorderStroke(1.dp, CelestialOutline),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("tickets_pending_button"),
            ) {
              Icon(
                imageVector = Icons.Default.ConfirmationNumber,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = if (openTicketsCount > 0) {
                  "Tickets Pending ($openTicketsCount)"
                } else if (supportTickets.isNotEmpty()) {
                  "Tickets Pending (0 · ${supportTickets.size} Total)"
                } else {
                  "Tickets Pending"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Joint Payment button on Master DB (shows % bar for received > package amounts, e.g. Rs 500 for Rs 100 pack)
            Button(
              onClick = {
                supportTickets = UpiTicketStore.reconcileAll(context).first
                showJointPaymentDialog = true
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (activeJointCount > 0) TrineTeal else IndigoElevated,
                contentColor = if (activeJointCount > 0) Color.White else StarlightIvory,
              ),
              border = if (activeJointCount > 0) null else BorderStroke(1.dp, CelestialOutline),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("joint_payment_button"),
            ) {
              Icon(
                imageVector = Icons.Default.AccountBalanceWallet,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = when {
                  activeJointCount > 0 -> "Joint Payment ($activeJointCount Active)"
                  totalJointCount > 0 -> "Joint Payment (0 Active · $totalJointCount Total)"
                  else -> "Joint Payment"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Group ID & Promoter DB button on Master DB
            Button(
              onClick = { showGroupIdDbDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6A1B9A),
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_group_id_button"),
            ) {
              Icon(
                imageVector = Icons.Default.Groups,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Group ID & Promoter DB (${groupSummaries.size} · $qualifiedPromotersCount Promoters)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Gift Bonus Tickets button on Master DB
            Button(
              onClick = { showGiftBonusTicketsDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (pendingBonusTicketsCount > 0) PaymentGreen else IndigoElevated,
                contentColor = if (pendingBonusTicketsCount > 0) Color.White else StarlightIvory,
              ),
              border = if (pendingBonusTicketsCount > 0) null else BorderStroke(1.dp, CelestialOutline),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_gift_bonus_tickets_button"),
            ) {
              Icon(Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = when {
                  pendingBonusTicketsCount > 0 -> "Gift Bonus Tickets ($pendingBonusTicketsCount Pending)"
                  uiState.giftBonusTickets.isNotEmpty() -> "Gift Bonus Tickets (0 Pending · ${uiState.giftBonusTickets.size} Total)"
                  else -> "Gift Bonus Tickets"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Saved Predictive Reports button on Master DB
            Button(
              onClick = { showPredictiveReportsDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (uiState.savedPredictiveReports.isNotEmpty()) TrineTeal else IndigoElevated,
                contentColor = if (uiState.savedPredictiveReports.isNotEmpty()) Color.White else StarlightIvory,
              ),
              border = if (uiState.savedPredictiveReports.isNotEmpty()) null else BorderStroke(1.dp, CelestialOutline),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_predictive_reports_button"),
            ) {
              Icon(Icons.Default.Insights, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Kundli & Vastu Reports (${uiState.savedPredictiveReports.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Create Label (A4 24-Label Tan Sticker Sheet) button on Master DB
            Button(
              onClick = { showCreateLabelDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF7A5230),
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_create_label_button"),
            ) {
              Icon(Icons.Default.Label, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Create Label (A4 · 24 Tan Stickers)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Discount Scheme Activate / Deactivate button on Master DB
            Button(
              onClick = { showDiscountSchemeDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (discountSchemeConfig.isCurrentlyEligible(nowMillis)) PaymentGreen else IndigoElevated,
                contentColor = if (discountSchemeConfig.isCurrentlyEligible(nowMillis)) Color.White else StarlightIvory,
              ),
              border = if (discountSchemeConfig.isCurrentlyEligible(nowMillis)) null else BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_discount_scheme_button"),
            ) {
              Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Discount Scheme · ${if (discountSchemeConfig.isActive) "ACTIVE" else "INACTIVE"}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Completed Duration Clients (time-based DB with WA notice & Remedies Stopped button)
            Button(
              onClick = { showCompletedClientsDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (completedClients.isNotEmpty()) SquareCopper else IndigoElevated,
                contentColor = if (completedClients.isNotEmpty()) Color.White else StarlightIvory,
              ),
              border = if (completedClients.isNotEmpty()) null else BorderStroke(1.dp, CelestialOutline),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_completed_clients_button"),
            ) {
              Icon(Icons.Default.EventBusy, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Completed Duration Clients (${completedClients.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Vastu Products Catalogue (13 categories · 59 SKU varieties with images, price, qty)
            Button(
              onClick = { showVastuCatalogueDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1A237E),
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_vastu_catalogue_button"),
            ) {
              Icon(Icons.Default.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Vastu Products Catalogue (13 Categories · ${vastuCatalogueItems.size} Items)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            // Test Energy (16-Zone Live EMF Magnetometer Scanner) button on Master DB
            Button(
              onClick = { showEmfEnergyTestDialog = true },
              colors = ButtonDefaults.buttonColors(
                containerColor = PaymentGreen,
                contentColor = Color.White,
              ),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_test_energy_button"),
            ) {
              Icon(Icons.Default.Sensors, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "Test Energy (16-Zone EMF Meter)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            OutlinedButton(
              onClick = { showTestAccountsDialog = true },
              border = BorderStroke(1.2.dp, TrineTeal.copy(alpha = 0.85f)),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_test_accounts_button"),
            ) {
              Icon(Icons.Default.Badge, contentDescription = null, tint = TrineTeal, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(8.dp))
              Text(
                "Test Accounts Guide · Ranks & IDs",
                style = MaterialTheme.typography.labelLarge,
                color = TrineTeal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }

            OutlinedButton(
              onClick = onOpenWebsite,
              border = BorderStroke(1.2.dp, AntiqueBrass.copy(alpha = 0.85f)),
              shape = RoundedCornerShape(12.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("master_db_open_website_button"),
            ) {
              Icon(Icons.Default.Language, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.size(8.dp))
              Text(
                "Official Website · Preview & Download HTML",
                style = MaterialTheme.typography.labelLarge,
                color = ChampagneGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Counts summary row: Yellow Pending | Green Verified (#1009+) | Red Duplicate
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SummaryCountCard(
            label = "Yellow · Pending",
            count = yellowCount.toString(),
            accent = PaymentYellowText,
            container = PaymentYellowContainer,
            modifier = Modifier.weight(1f),
          )
          SummaryCountCard(
            label = "Green · #1009+",
            count = greenCount.toString(),
            accent = PaymentGreen,
            container = PaymentGreenContainer,
            modifier = Modifier.weight(1f),
          )
          SummaryCountCard(
            label = "Red · Duplicate",
            count = redCount.toString(),
            accent = SquareCopper,
            container = SquareCopperContainer,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Search by Client ID, Name, Phone or Package
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search Client ID (AST-...), Name, Phone or Package") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Master Database", tint = ChampagneGold) },
          trailingIcon = if (searchQuery.isNotBlank()) {
            {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Default.Close, contentDescription = "Clear search", tint = StarlightMuted)
              }
            }
          } else null,
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ChampagneGold,
            unfocusedBorderColor = CelestialOutline,
            focusedTextColor = StarlightIvory,
            unfocusedTextColor = StarlightIvory,
            focusedContainerColor = MidnightSurface,
            unfocusedContainerColor = MidnightSurface,
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("master_db_search_input"),
        )
      }

      // Filter chips
      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val labels = listOf("All (${entries.size})", "Pending Tick ($pendingCount)", "Confirmed ($confirmedCount)")
          labels.forEachIndexed { idx, label ->
            val selected = filterIndex == idx
            FilterChip(
              selected = selected,
              onClick = { filterIndex = idx },
              label = { Text(label) },
              colors = FilterChipDefaults.filterChipColors(
                containerColor = IndigoElevated,
                labelColor = StarlightMuted,
                selectedContainerColor = GoldContainer,
                selectedLabelColor = ChampagneGold,
              ),
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = CelestialOutlineSubtle,
                selectedBorderColor = ChampagneGold.copy(alpha = 0.6f),
              ),
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
      }

      if (filtered.isEmpty()) {
        item {
          CelestialCard {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = ChampagneGold.copy(alpha = 0.7f),
                modifier = Modifier.size(36.dp),
              )
              Text(
                text = if (entries.isEmpty()) "Master Database Is Empty" else "No Records In This Filter",
                style = MaterialTheme.typography.titleLarge,
                color = StarlightIvory,
              )
              Text(
                text = "Select any of the 5 packages in a Kundli, pay via GPay at 9855892912, confirm payment (border turns green), and the record will shift directly into My Master Database here.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
            }
          }
        }
      } else {
        items(filtered, key = { it.id }) { entry ->
          val gid = GroupPromoterEngine.resolveEntryGroupId(entry).uppercase()
          WaitingListEntryCard(
            entry = entry,
            groupSummary = groupSummaryById[gid],
            isRefLocked = PdfStatementMatcher.isRefLocked(entry.paymentReference, uiState.lockedUpiRefs),
            nowMillis = nowMillis,
            onToggleConfirmed = { checked ->
              val confirmedAt = if (checked) System.currentTimeMillis() else null
              onToggleConfirmed(entry, checked, confirmedAt)
              if (checked) {
                dispatchTarget = entry.copy(isConfirmed = true, confirmedAtMillis = confirmedAt)
              }
            },
            onSendWhatsApp = {
              val msg = SolutionClockCalculator.buildConfirmationMessage(entry)
              launchWhatsApp(context, entry.whatsappNumber.ifBlank { entry.phoneNumber }, msg)
            },
            onSendSms = {
              val msg = SolutionClockCalculator.buildConfirmationMessage(entry)
              launchSms(context, entry.phoneNumber.ifBlank { entry.whatsappNumber }, msg)
            },
            onSendEmail = {
              val msg = SolutionClockCalculator.buildConfirmationMessage(entry)
              val subj = "Solution Confirmed — ${entry.personName} (${entry.durationDays} Days)"
              launchEmail(context, entry.emailAddress, subj, msg)
            },
            onDownloadRecord = { exportRecordTarget = entry },
            onOpenKundli = { onOpenKundli(entry.chartId) },
            onOpenAdvancedKundli = {
              val chartMeta = uiState.savedCharts.firstOrNull { it.id == entry.chartId }
                ?: uiState.savedCharts.firstOrNull { !it.isCurrentSky && it.name.equals(entry.personName, ignoreCase = true) }
                ?: uiState.savedCharts.firstOrNull { !it.isCurrentSky }
              if (chartMeta != null) {
                val adv = com.example.astrology.AdvancedKundliEngine.generateReport(chartMeta)
                val wa = entry.whatsappNumber.ifBlank { entry.phoneNumber }
                advancedKundliTarget = adv to wa
              } else {
                Toast.makeText(context, "Birth chart not found for ${entry.personName}.", Toast.LENGTH_SHORT).show()
              }
            },
            onSendKundliWhatsappPdf = {
              val chartMeta = uiState.savedCharts.firstOrNull { it.id == entry.chartId }
                ?: uiState.savedCharts.firstOrNull { !it.isCurrentSky && it.name.equals(entry.personName, ignoreCase = true) }
              val wa = entry.whatsappNumber.ifBlank { entry.phoneNumber }
              val res = if (chartMeta != null) {
                val adv = com.example.astrology.AdvancedKundliEngine.generateReport(chartMeta)
                val pdfBytes = com.example.astrology.AdvancedKundliPdfGenerator.buildPdfBytes(adv)
                val safe = entry.personName.replace(Regex("[^A-Za-z0-9_-]+"), "_").ifBlank { "client" }
                DocumentExportHelper.shareRawPdfOnWhatsApp(
                  context = context,
                  fileName = "Astrolabe_Kundli_Report_$safe.pdf",
                  pdfBytes = pdfBytes,
                  title = "Kundli Report — ${entry.personName}",
                  messageText = "Namaste ${entry.personName}, please find your Kundli Report PDF attached from Astrolab△E. May God Bless You.",
                  whatsappPhone = wa,
                )
              } else {
                DocumentExportHelper.sharePdfOnWhatsApp(
                  context = context,
                  payload = DocumentExportHelper.buildMasterRecordPayload(
                    entry = entry,
                    groupSummary = groupSummaryById[gid],
                    isRefLocked = PdfStatementMatcher.isRefLocked(entry.paymentReference, uiState.lockedUpiRefs),
                  ),
                  whatsappPhone = wa,
                  messageText = "Namaste ${entry.personName}, please find your record PDF attached from Astrolab△E. May God Bless You.",
                )
              }
              if (res.isFailure) {
                Toast.makeText(context, "Could not share PDF: ${res.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
              }
            },
            onAddContactDetails = { contactEditTarget = entry },
            onDeleteEntry = { onDeleteEntry(entry.id) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(10.dp)) }
    }
  }

  dispatchTarget?.let { confirmedEntry ->
    ConfirmationDispatchDialog(
      entry = confirmedEntry,
      onDismiss = { dispatchTarget = null },
      context = context,
    )
  }

  pdfMatchResult?.let { result ->
    PdfSearchResultsDialog(
      pdfName = searchedPdfLabel.ifBlank { uiState.paymentPdfName },
      result = result,
      onDismiss = { pdfMatchResult = null },
    )
  }

  if (showLaptopUploadDialog) {
    LaptopPdfUploadDialog(
      onPdfUploaded = { uriString, displayName ->
        onUploadPaymentPdf(uriString, displayName)
      },
      onDismiss = { showLaptopUploadDialog = false },
    )
  }

  if (showManualUpiDialog) {
    ManualUpiRecordsDialog(
      sourcePdfName = uiState.paymentPdfName,
      records = uiState.manualUpiRecords,
      entries = uiState.waitingListEntries,
      lockedUpiRefs = uiState.lockedUpiRefs,
      onAddRecord = onAddManualUpiRecord,
      onDeleteRecord = onDeleteManualUpiRecord,
      onMatchAll = onMatchManualRecords,
      onDismiss = { showManualUpiDialog = false },
    )
  }

  if (showTicketsPendingDialog) {
    TicketsPendingDialog(
      tickets = supportTickets,
      manualUpiRecords = uiState.manualUpiRecords,
      uploadedPdfs = storedPdfs,
      waitingListEntries = uiState.waitingListEntries,
      onTicketsChanged = { updated -> supportTickets = updated },
      onDismiss = { showTicketsPendingDialog = false },
    )
  }

  if (showJointPaymentDialog) {
    JointPaymentDialog(
      allTickets = supportTickets,
      waitingListEntries = uiState.waitingListEntries,
      onTicketsChanged = { updated -> supportTickets = updated },
      onDismiss = { showJointPaymentDialog = false },
    )
  }

  if (showGroupIdDbDialog) {
    GroupIdDatabaseDialog(
      groupSummaries = groupSummaries,
      onDismiss = { showGroupIdDbDialog = false },
    )
  }

  if (showGiftBonusTicketsDialog) {
    GiftBonusTicketsDialog(
      tickets = uiState.giftBonusTickets,
      lockedUpiRefs = uiState.lockedUpiRefs,
      onResolveTicket = onResolveGiftBonusTicket,
      onDismiss = { showGiftBonusTicketsDialog = false },
    )
  }

  if (showPredictiveReportsDialog) {
    MasterDbPredictiveReportsDialog(
      reports = uiState.savedPredictiveReports,
      savedCharts = uiState.savedCharts,
      waitingListEntries = uiState.waitingListEntries,
      onDismiss = { showPredictiveReportsDialog = false },
    )
  }

  if (showEmfEnergyTestDialog) {
    EmfEnergyTestDialog(
      onDismiss = { showEmfEnergyTestDialog = false },
    )
  }

  advancedKundliTarget?.let { (advReport, waPhone) ->
    com.example.ui.components.AdvancedKundliReportDialog(
      report = advReport,
      whatsappPhone = waPhone,
      onDismiss = { advancedKundliTarget = null },
    )
  }

  if (showCreateLabelDialog) {
    A4StickerLabelDialog(
      entries = uiState.waitingListEntries,
      savedCharts = uiState.savedCharts,
      vastuRecords = uiState.vastuRecords,
      onDismiss = { showCreateLabelDialog = false },
    )
  }

  if (showDiscountSchemeDialog) {
    DiscountSchemeAdminDialog(
      currentConfig = discountSchemeConfig,
      onSaveConfig = { updated ->
        scope.launch {
          adminPrefsStore.saveDiscountSchemeConfig(updated)
          Toast.makeText(
            context,
            if (updated.isActive) "Discount scheme activated!" else "Discount scheme deactivated.",
            Toast.LENGTH_SHORT,
          ).show()
          showDiscountSchemeDialog = false
        }
      },
      onDismiss = { showDiscountSchemeDialog = false },
    )
  }

  if (showCompletedClientsDialog) {
    CompletedDurationClientsDialog(
      items = completedClients,
      onMarkRemediesStopped = { item ->
        scope.launch {
          adminPrefsStore.markRemedyStopped(item.entry.id)
        }
      },
      onDismiss = { showCompletedClientsDialog = false },
    )
  }

  if (showVastuCatalogueDialog) {
    VastuProductsCatalogueDialog(
      initialItems = vastuCatalogueItems,
      onSaveCatalogue = { updated ->
        scope.launch {
          adminPrefsStore.saveVastuProductsCatalogue(updated)
          Toast.makeText(
            context,
            "Vastu Products Catalogue saved (${updated.size} items)!",
            Toast.LENGTH_SHORT,
          ).show()
          showVastuCatalogueDialog = false
        }
      },
      onDismiss = { showVastuCatalogueDialog = false },
    )
  }

  if (showTestAccountsDialog) {
    TestAccountsGuideDialog(onDismiss = { showTestAccountsDialog = false })
  }

  if (showSeedConfirmDialog) {
    val isReseed = uiState.waitingListEntries.isNotEmpty()
    AlertDialog(
      onDismissRequest = { showSeedConfirmDialog = false },
      containerColor = ObsidianNight,
      titleContentColor = StarlightIvory,
      textContentColor = StarlightMuted,
      title = {
        Text(
          if (isReseed) "Reseed All 50 Test Records?" else "Seed 50 End-to-End Test Records?",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          "This will cleanly reset existing local data (no duplicates) and load:\n" +
            "• 50 Master DB entries across all ranks (bhuvneshgupta19@gmail.com at Life Changer · 30%, Anita at 10%, Rajesh repeat progress, 1 Starter ineligible & 3 edge cases)\n" +
            "• 6 Birth Charts & 4 Vastu Audits\n" +
            "• 8 Manual UPI Ledger rows & 2 sample PDF statements\n" +
            "• 4 Gift Bonus Tickets & locked UPI references\n" +
            "• 6 saved bilingual Kundli (Lal Kitab) & Vastu reports",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showSeedConfirmDialog = false
            isSeedingData = true
            onClearAndSeedTestData { msg ->
              isSeedingData = false
              Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("confirm_load_test_data_button"),
        ) {
          Text(if (isReseed) "Reseed 50 Records" else "Seed 50 Records")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showSeedConfirmDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("Cancel", color = StarlightMuted)
        }
      },
    )
  }

  if (showClearAllConfirmDialog) {
    AlertDialog(
      onDismissRequest = { showClearAllConfirmDialog = false },
      containerColor = ObsidianNight,
      titleContentColor = StarlightIvory,
      textContentColor = StarlightMuted,
      title = {
        Text(
          "Clear All Records & Registered IDs?",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Text(
          "This will permanently delete all waiting list entries, birth charts, Vastu audits, manual UPI records, uploaded PDF statements, UPI mismatch & joint tickets, gift bonus tickets, bound referral/promoter IDs, discount clock state, Jaap logs, locked UPI references, and saved Kundli/Vastu reports. Consider tapping Backup DB first if you need to keep anything.",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showClearAllConfirmDialog = false
            isSeedingData = true
            UpiTicketStore.clearAll(context)
            supportTickets = emptyList()
            onClearAllRecords { msg ->
              isSeedingData = false
              Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = SquareCopper, contentColor = Color.White),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("confirm_clear_all_records_button"),
        ) {
          Text("Delete All")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showClearAllConfirmDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("Cancel", color = StarlightMuted)
        }
      },
    )
  }

  exportRecordTarget?.let { target ->
    val gid = GroupPromoterEngine.resolveEntryGroupId(target).uppercase()
    val payload = remember(target, uiState.lockedUpiRefs, groupSummaryById) {
      DocumentExportHelper.buildMasterRecordPayload(
        entry = target,
        groupSummary = groupSummaryById[gid],
        isRefLocked = PdfStatementMatcher.isRefLocked(target.paymentReference, uiState.lockedUpiRefs),
      )
    }
    ExportFormatDialog(
      dialogTitle = "Download Record · ${target.personName}",
      payload = payload,
      onDismiss = { exportRecordTarget = null },
    )
  }

  contactEditTarget?.let { target ->
    EditContactDetailsDialog(
      entry = target,
      onSave = { phone, wa, email ->
        onUpdateContactDetails(target.id, phone, wa, email)
        contactEditTarget = null
        Toast.makeText(context, "Contact details updated for ${target.personName}", Toast.LENGTH_SHORT).show()
      },
      onDismiss = { contactEditTarget = null },
    )
  }
}

@Composable
private fun SummaryCountCard(
  label: String,
  count: String,
  accent: Color,
  container: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = container,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = count,
        style = MaterialTheme.typography.headlineMedium,
        color = accent,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = StarlightMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun WaitingListEntryCard(
  entry: WaitingListEntity,
  groupSummary: GroupPromoterSummary?,
  isRefLocked: Boolean,
  nowMillis: Long,
  onToggleConfirmed: (Boolean) -> Unit,
  onSendWhatsApp: () -> Unit,
  onSendSms: () -> Unit,
  onSendEmail: () -> Unit,
  onDownloadRecord: () -> Unit,
  onOpenKundli: () -> Unit,
  onOpenAdvancedKundli: () -> Unit = {},
  onSendKundliWhatsappPdf: () -> Unit = {},
  onAddContactDetails: () -> Unit,
  onDeleteEntry: () -> Unit,
) {
  val borderColor = if (entry.isConfirmed) TrineTeal.copy(alpha = 0.55f) else CelestialOutline

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("waiting_entry_card_${entry.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Header: Name + Serial Number (when payment confirmed) or Delete button (only before payment confirmed)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        val uniqueClientId = remember(entry.id, entry.notes, entry.serialNumber, entry.personName) {
          ClientIdentityHelper.resolveClientId(entry)
        }
        val birthAccuracyNote = remember(entry.notes) {
          ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.BIRTH_ACCURACY_PREFIX)
        }
        val clientPhotoPath = remember(entry.notes) {
          ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.CLIENT_PHOTO_PREFIX)
        }
        val packageReportLabel = remember(entry.notes) {
          ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.PACKAGE_REPORT_PREFIX)
        }
        val entryGroupId = remember(entry.id, entry.notes, entry.emailAddress) {
          GroupPromoterEngine.resolveEntryGroupId(entry)
        }
        val entryPromoterRef = remember(entry.notes, entry.birthDetails) {
          GroupPromoterEngine.resolveEntryPromoterRef(entry)
        }
        val entryRepeatLabel = remember(entry.notes) {
          ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.REPEAT_PACKAGE_PREFIX)
        }
        val entryReferrerColumn = remember(entry.notes) {
          ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.REFERRER_COLUMN_PREFIX)
        }
        val entryTestimony = remember(entry.notes) {
          ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.TESTIMONY_PREFIX)
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = ChampagneGold.copy(alpha = 0.16f),
              border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
              modifier = Modifier.testTag("entry_client_id_badge_${entry.id}"),
            ) {
              Text(
                text = "ID: $uniqueClientId",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = ChampagneGold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            if (entryGroupId != GroupPromoterEngine.UNASSIGNED_GROUP_ID) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = TrineTeal.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, TrineTeal.copy(alpha = 0.5f)),
                modifier = Modifier.testTag("entry_group_id_badge_${entry.id}"),
              ) {
                Text(
                  text = entryGroupId,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = TrineTeal,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                )
              }
            }
          }
          if (!entryRepeatLabel.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = PaymentGreenContainer,
              border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.6f)),
              modifier = Modifier.testTag("entry_repeat_badge_${entry.id}"),
            ) {
              Text(
                text = "Repeat: $entryRepeatLabel",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PaymentGreen,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }
          if (!entryReferrerColumn.isNullOrBlank() || entryPromoterRef.isNotBlank() || (groupSummary != null && groupSummary.isQualifiedPromoter)) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val refChipText = entryReferrerColumn?.takeIf { it.isNotBlank() }?.let { "Referrer: $it" }
                ?: if (entryPromoterRef.isNotBlank()) "Promoter Ref: $entryPromoterRef" else ""
              if (refChipText.isNotBlank()) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = IndigoElevated,
                  border = BorderStroke(1.dp, CelestialOutline),
                ) {
                  Text(
                    text = refChipText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = StarlightIvory,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
              if (groupSummary != null && groupSummary.isQualifiedPromoter) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = when (groupSummary.rank) {
                    PromoterRank.LIFE_CHANGER -> Color(0xFF6A1B9A)
                    PromoterRank.SOCIETY_HELPER -> TrineTeal
                    else -> PaymentGreen
                  },
                ) {
                  Text(
                    text = "${groupSummary.rank.titleEn} · ${groupSummary.promoterId}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
            }
          }
          if (!entryTestimony.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = PaymentGreenContainer,
              border = BorderStroke(1.dp, PaymentGreen.copy(alpha = 0.45f)),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("entry_testimony_box_${entry.id}"),
            ) {
              Text(
                text = "Testimony: \"$entryTestimony\"",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = PaymentGreen,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
              )
            }
          }
          Text(
            text = entry.personName,
            style = MaterialTheme.typography.titleLarge,
            color = StarlightIvory,
          )
          Text(
            text = packageReportLabel?.let { "Report: $it" }
              ?: "${entry.packageTitle} · ${entry.priceLabel} (${entry.durationDays} days)",
            style = MaterialTheme.typography.labelMedium,
            color = ChampagneGold,
          )
          if (!birthAccuracyNote.isNullOrBlank()) {
            val isAccurate = birthAccuracyNote.startsWith("Accurate", ignoreCase = true)
            val isUnsure = birthAccuracyNote.contains("Unsure", ignoreCase = true)
            val pillColor = when {
              isAccurate -> PaymentGreen
              isUnsure -> SquareCopper
              else -> PaymentYellowText
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = pillColor.copy(alpha = 0.14f),
              border = BorderStroke(1.dp, pillColor.copy(alpha = 0.5f)),
            ) {
              Text(
                text = "Birth Status: $birthAccuracyNote",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = pillColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          if (!clientPhotoPath.isNullOrBlank()) {
            val photoBmp = remember(clientPhotoPath) {
              val f = File(clientPhotoPath)
              if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
            }
            if (photoBmp != null) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 2.dp),
              ) {
                Image(
                  bitmap = photoBmp,
                  contentDescription = "Client uploaded photo for ${entry.personName}",
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp)),
                )
                Text(
                  text = "Client photo attached (Month/Year reference)",
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightMuted,
                )
              }
            }
          }
        }
        if (entry.paymentConfirmed) {
          if (entry.serialNumber != null) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = PaymentGreen,
              modifier = Modifier.testTag("entry_serial_badge_${entry.id}"),
            ) {
              Text(
                text = "#${entry.serialNumber}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        } else {
          IconButton(
            onClick = onDeleteEntry,
            modifier = Modifier.testTag("delete_waiting_entry_${entry.id}"),
          ) {
            Icon(
              imageVector = Icons.Default.Delete,
              contentDescription = "Delete pending package ${entry.personName}",
              tint = SquareCopper,
            )
          }
        }
      }

      // Payment status column (Yellow Pending -> Green First-Come-First-Served / Red Duplicate Ref)
      val statusBg = when {
        entry.paymentConfirmed -> PaymentGreenContainer
        entry.isDuplicateRef -> SquareCopperContainer
        else -> PaymentYellowContainer
      }
      val statusBorder = when {
        entry.paymentConfirmed -> PaymentGreen
        entry.isDuplicateRef -> SquareCopper
        else -> PaymentYellow
      }
      val statusTextColor = when {
        entry.paymentConfirmed -> PaymentGreen
        entry.isDuplicateRef -> SquareCopper
        else -> PaymentYellowText
      }
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = statusBg,
        border = BorderStroke(1.4.dp, statusBorder),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("entry_payment_status_${entry.id}"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = when {
                entry.paymentConfirmed && entry.serialNumber != null ->
                  "GPay Payment Confirmed · Serial #${entry.serialNumber}"
                entry.paymentConfirmed ->
                  "GPay Payment Confirmed · ${entry.gpayNumber}"
                entry.isDuplicateRef ->
                  "Duplicate UPI Ref · Rejected (Already Claimed)"
                else ->
                  "Awaiting GPay Payment · ${entry.gpayNumber}"
              },
              style = MaterialTheme.typography.labelMedium,
              color = statusTextColor,
              fontWeight = FontWeight.Bold,
            )
            when {
              entry.paymentConfirmed && entry.paymentConfirmedAtMillis != null -> {
                Text(
                  text = buildString {
                    append("Confirmed on ${SolutionClockCalculator.formatDateTime(entry.paymentConfirmedAtMillis)}")
                    if (entry.paymentReference.isNotBlank()) append(" · ${entry.paymentReference}")
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightMuted,
                )
              }
              entry.isDuplicateRef -> {
                Text(
                  text = "Same UPI ${entry.paymentReference} was already used first-come-first-served.",
                  style = MaterialTheme.typography.labelSmall,
                  color = SquareCopper,
                )
              }
              entry.paymentReference.isNotBlank() -> {
                Text(
                  text = "Saved UPI ${entry.paymentReference} · Pending gpay_statement match",
                  style = MaterialTheme.typography.labelSmall,
                  color = StarlightMuted,
                )
              }
            }
            if (isRefLocked) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 2.dp),
              ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = SquareCopper, modifier = Modifier.size(12.dp))
                Text(
                  text = "UPI REF LOCKED · 100% MATCHED",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = SquareCopper,
                )
              }
            }
          }
          Text(
            text = entry.priceLabel,
            style = MaterialTheme.typography.titleSmall,
            color = statusTextColor,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      // Live running clock when confirmed
      if (entry.isConfirmed && entry.confirmedAtMillis != null) {
        LiveSolutionClockBanner(entry = entry, nowMillis = nowMillis)
      }

      // Structured fields
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = IndigoElevated,
        border = BorderStroke(1.dp, CelestialOutlineSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          val isVastuEntry = entry.vastuRecordId >= 0L ||
            entry.notes.trimStart().startsWith("VASTU TREATMENT REQUEST")
          if (isVastuEntry) {
            val vastuFields = remember(entry.birthDetails, entry.notes) {
              parseVastuEntryDetails(entry.birthDetails, entry.notes)
            }
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("entry_vastu_details_${entry.id}"),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Vastu Details / वास्तु विवरण",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ChampagneGold,
              )
              DetailFieldRow(label = "Address", value = vastuFields.address)
              DetailFieldRow(label = "Entry Gate Degree", value = vastuFields.entryGateDegree)
              DetailFieldRow(label = "Longitude", value = vastuFields.longitude)
              DetailFieldRow(label = "Latitude", value = vastuFields.latitude)
            }
          } else {
            DetailFieldRow(label = "Birth Details", value = entry.birthDetails)
          }
          DetailFieldRow(
            label = if (isVastuEntry) "Contact Number" else "Phone",
            value = entry.phoneNumber.ifBlank { "Not provided" },
            icon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp)) },
          )
          DetailFieldRow(
            label = "WhatsApp",
            value = entry.whatsappNumber.ifBlank { "Not provided" },
            icon = { Icon(Icons.Default.Chat, contentDescription = null, tint = TrineTeal, modifier = Modifier.size(14.dp)) },
          )
          DetailFieldRow(
            label = "Email",
            value = entry.emailAddress.ifBlank { "Not provided" },
            icon = { Icon(Icons.Default.Email, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(14.dp)) },
          )
          DetailFieldRow(
            label = "Date of Registration",
            value = SolutionClockCalculator.formatDateTime(entry.registeredAtMillis),
          )
          if (entry.concernsSummary.isNotBlank()) {
            DetailFieldRow(label = "Concerns", value = entry.concernsSummary)
          }
        }
      }

      // Add / Edit Contact Details button — removed completely after treatment confirmation
      if (!entry.isConfirmed) {
        Button(
          onClick = onAddContactDetails,
          enabled = entry.paymentConfirmed,
          colors = ButtonDefaults.buttonColors(
            containerColor = ChampagneGold,
            contentColor = Color.White,
            disabledContainerColor = IndigoElevated,
            disabledContentColor = StarlightDim,
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("entry_add_contact_button_${entry.id}"),
        ) {
          Icon(
            imageVector = if (entry.paymentConfirmed) Icons.Default.ContactPhone else Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(
            text = if (entry.paymentConfirmed) "Add Contact Details" else "Add Contact Details (Locked · Match UPI First)",
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      HorizontalDivider(color = CelestialOutlineSubtle)

      // Confirmed tick button row — locked once confirmed so edit removal is permanent
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .clip(RoundedCornerShape(12.dp))
          .then(
            if (!entry.isConfirmed) Modifier.clickable { onToggleConfirmed(true) }
            else Modifier
          )
          .testTag("confirm_tick_${entry.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (entry.isConfirmed) TrineTealContainer else GoldContainer,
        border = BorderStroke(
          1.dp,
          if (entry.isConfirmed) TrineTeal.copy(alpha = 0.6f) else AntiqueBrass.copy(alpha = 0.5f),
        ),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = entry.isConfirmed,
            onCheckedChange = if (!entry.isConfirmed) { checked -> if (checked) onToggleConfirmed(true) } else null,
            enabled = !entry.isConfirmed,
            colors = CheckboxDefaults.colors(
              checkedColor = TrineTeal,
              uncheckedColor = AntiqueBrass,
              checkmarkColor = Color.White,
              disabledCheckedColor = TrineTeal,
            ),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (entry.isConfirmed) "Confirmed · Record Locked" else "Confirmed (Tap to Confirm & Start Clock)",
              style = MaterialTheme.typography.titleSmall,
              color = if (entry.isConfirmed) TrineTeal else StarlightIvory,
            )
            Text(
              text = if (entry.isConfirmed) {
                "Ticked on ${SolutionClockCalculator.formatDateTime(entry.confirmedAtMillis ?: entry.registeredAtMillis)} · Editing disabled"
              } else {
                "Starts ${entry.durationDays}-day clock & opens WhatsApp, SMS, Email"
              },
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
        }
      }

      // Quick message dispatch buttons once confirmed
      if (entry.isConfirmed) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onSendWhatsApp,
            border = BorderStroke(1.dp, TrineTeal.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp),
          ) {
            Icon(Icons.Default.Chat, contentDescription = null, tint = TrineTeal, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("WhatsApp", style = MaterialTheme.typography.labelSmall, color = TrineTeal, maxLines = 1)
          }
          OutlinedButton(
            onClick = onSendSms,
            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp),
          ) {
            Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("SMS", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, maxLines = 1)
          }
          OutlinedButton(
            onClick = onSendEmail,
            border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp),
          ) {
            Icon(Icons.Default.Email, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("Email", style = MaterialTheme.typography.labelSmall, color = AntiqueBrass, maxLines = 1)
          }
        }
      }

      // Download record to laptop (Excel / Word / PDF) + optional Kundli shortcut
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onDownloadRecord,
          border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("download_entry_record_${entry.id}"),
        ) {
          Icon(Icons.Default.Download, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(4.dp))
          Text("Download (Excel / Word / PDF)", style = MaterialTheme.typography.labelSmall, color = ChampagneGold, maxLines = 1)
        }
        if (entry.chartId > 0L) {
          Row(
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable { onOpenKundli() }
              .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
            Text("Kundli", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
          }
        }
      }

      if (entry.chartId > 0L) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Button(
            onClick = onOpenAdvancedKundli,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFF4A148C),
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("open_advanced_kundli_entry_${entry.id}"),
          ) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("Advanced Kundli", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1)
          }
          Button(
            onClick = onSendKundliWhatsappPdf,
            colors = ButtonDefaults.buttonColors(
              containerColor = PaymentGreen,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("send_whatsapp_pdf_entry_${entry.id}"),
          ) {
            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.size(4.dp))
            Text("WhatsApp PDF", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1)
          }
        }
      }
    }
  }
}

@Composable
private fun DetailFieldRow(
  label: String,
  value: String,
  icon: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.Top,
  ) {
    if (icon != null) {
      Box(modifier = Modifier.padding(top = 2.dp)) { icon() }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = StarlightDim,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodySmall,
        color = StarlightIvory,
      )
    }
  }
}

private data class ParsedVastuDetails(
  val address: String,
  val entryGateDegree: String,
  val longitude: String,
  val latitude: String,
)

private fun parseVastuEntryDetails(birthDetails: String, notes: String): ParsedVastuDetails {
  val lines = (birthDetails.lines() + notes.lines()).map { it.trim() }.filter { it.isNotBlank() }

  fun findValue(vararg prefixes: String): String {
    for (prefix in prefixes) {
      val hit = lines.firstOrNull { it.startsWith(prefix, ignoreCase = true) }
      if (hit != null) {
        val value = hit.substringAfter(":").trim()
        if (value.isNotBlank()) return value
      }
    }
    return ""
  }

  val address = findValue("Address:")
  val gate = findValue("Entry Gate Degree:", "Main Door Facing:")
  var lon = findValue("Longitude:")
  var lat = findValue("Latitude:")

  if (lat.isBlank() || lon.isBlank()) {
    val coords = findValue("Coordinates:")
    if (coords.isNotBlank()) {
      if (lat.isBlank()) {
        lat = Regex("Lat\\s*([-0-9.]+)", RegexOption.IGNORE_CASE)
          .find(coords)?.groupValues?.getOrNull(1).orEmpty()
      }
      if (lon.isBlank()) {
        lon = Regex("Lon\\s*([-0-9.]+)", RegexOption.IGNORE_CASE)
          .find(coords)?.groupValues?.getOrNull(1).orEmpty()
      }
    }
  }

  return ParsedVastuDetails(
    address = address.ifBlank { "Not provided" },
    entryGateDegree = gate.ifBlank { "Not captured" },
    longitude = lon.ifBlank { "Not captured" },
    latitude = lat.ifBlank { "Not captured" },
  )
}

private fun resolveDocumentDisplayName(context: android.content.Context, uri: Uri): String {
  var name: String? = null
  try {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
      if (cursor.moveToFirst()) {
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0) {
          name = cursor.getString(idx)
        }
      }
    }
  } catch (_: Exception) {
    // Fall back to URI last segment
  }
  return name?.takeIf { it.isNotBlank() } ?: uri.lastPathSegment ?: "payment_statement.pdf"
}

private fun deleteLaptopPdfIfOwned(context: android.content.Context, uriString: String) {
  try {
    val parsed = Uri.parse(uriString)
    if (parsed.scheme == "file" && !parsed.path.isNullOrBlank()) {
      val file = java.io.File(parsed.path!!)
      val ownedDir = java.io.File(context.filesDir, com.example.network.LaptopPdfUploadServer.PDF_STORAGE_DIR)
        .canonicalPath
      if (file.canonicalPath.startsWith(ownedDir)) {
        file.delete()
      }
    }
  } catch (_: Exception) {
    // Ignore file cleanup errors safely
  }
}
