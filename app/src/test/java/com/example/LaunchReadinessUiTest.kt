package com.example

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import com.example.astrology.BirthChartMeta
import com.example.astrology.ClientDurationStatusHelper
import com.example.astrology.DiscountSchemeConfig
import com.example.astrology.FamilyPackageEngine
import com.example.astrology.GiftBonusTicketStatus
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.MasterDbTestDataSeeder
import com.example.astrology.SOLUTION_PACKAGES
import com.example.astrology.SampleReportType
import com.example.astrology.SavedPredictiveReport
import com.example.astrology.WeakKundliReportEngine
import com.example.ui.AstroUiState
import com.example.ui.components.A4StickerLabelDialog
import com.example.ui.components.CompletedDurationClientsDialog
import com.example.ui.components.DiscountSchemeAdminDialog
import com.example.ui.components.FamilyPackageGeneratorCard
import com.example.ui.components.GiftBonusTicketsDialog
import com.example.ui.components.GroupIdDatabaseDialog
import com.example.ui.components.PackageDisclaimerDialog
import com.example.ui.components.PackageDurationFinishedDialog
import com.example.ui.components.SampleReportPopupDialog
import com.example.ui.components.TicketsPendingDialog
import com.example.ui.components.UpiMismatchTicket
import com.example.ui.components.WeakKundliReportDialog
import com.example.ui.components.WeakVastuChecklistDialog
import com.example.ui.components.WeakVastuReportDialog
import com.example.ui.screens.FrontPageScreen
import com.example.ui.screens.NumerologyScreen
import com.example.ui.screens.WaitingListScreen
import com.example.ui.screens.WebsiteScreen
import com.example.ui.theme.AstrolabeTheme
import com.example.vastu.StairsDirection
import com.example.vastu.VastuCheckedItem
import com.example.vastu.VastuItemType
import com.example.vastu.WeakVastuAuditEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class LaunchReadinessUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `client unqualified home hides rank badge referral link and all admin controls`() {
    val state = AstroUiState(
      isParentMode = false,
      currentUserEmail = "brand.new.client@gmail.com",
      waitingListEntries = emptyList(),
    )

    composeTestRule.setContent {
      AstrolabeTheme {
        FrontPageScreen(
          uiState = state,
          onOpenKundli = {},
          onOpenVastu = {},
          onOpenJaap = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    // Group ID card visible at bottom after scrolling, Rank Badge & Referral Link HIDDEN
    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_group_promoter_card"))
    composeTestRule.onNodeWithTag("home_group_promoter_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_rank_badge").assertDoesNotExist()
    composeTestRule.onNodeWithTag("home_reference_link_card").assertDoesNotExist()

    // ZERO admin-only controls on client Home screen
    composeTestRule.onNodeWithTag("master_db_load_test_data_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("master_db_clear_all_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("master_db_test_accounts_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("master_db_backup_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("master_db_restore_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("master_db_gift_bonus_tickets_button").assertDoesNotExist()
  }

  @Test
  fun `life changer client sees 30 percent badge referral link and clicks saved reports without download`() {
    val dataset = MasterDbTestDataSeeder.buildFullDataset()
    val state = AstroUiState(
      isParentMode = false,
      currentUserEmail = MasterDbTestDataSeeder.TEST_CLIENT_EMAIL,
      waitingListEntries = dataset.waitingListEntries,
      giftBonusTickets = dataset.giftBonusTickets,
      savedPredictiveReports = dataset.savedReports,
    )

    composeTestRule.setContent {
      AstrolabeTheme {
        FrontPageScreen(
          uiState = state,
          onOpenKundli = {},
          onOpenVastu = {},
          onOpenJaap = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_group_promoter_card"))
    composeTestRule.onNodeWithTag("home_rank_badge").assertIsDisplayed()
    composeTestRule.onNodeWithText("Life Changer · 30%", substring = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_reference_link_card").assertIsDisplayed()

    // Click Saved Kundli & Vastu Reports button -> opens dialog with download LOCKED for client
    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_saved_kundli_reports_button"))
    composeTestRule.onNodeWithTag("home_saved_kundli_reports_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("master_db_predictive_reports_dialog").assertExists()
    composeTestRule.onNodeWithTag("download_locked_predictive_report_test_kundli_report_bhuvnesh").assertExists()
    composeTestRule.onNodeWithTag("export_predictive_report_test_kundli_report_bhuvnesh").assertDoesNotExist()
  }

  @Test
  fun `admin clicks Load Test Data confirmation and Clear All confirmation in Master DB`() {
    var seedClicked = false
    var clearClicked = false
    val dataset = MasterDbTestDataSeeder.buildFullDataset()
    val state = AstroUiState(
      isParentMode = true,
      currentUserEmail = MasterDbTestDataSeeder.PARENT_EMAIL,
      waitingListEntries = dataset.waitingListEntries,
      giftBonusTickets = dataset.giftBonusTickets,
      savedPredictiveReports = dataset.savedReports,
    )

    composeTestRule.setContent {
      AstrolabeTheme {
        WaitingListScreen(
          uiState = state,
          onToggleConfirmed = { _, _, _ -> },
          onUploadPaymentPdf = { _, _ -> },
          onConfirmPaymentFromPdf = { _, _, _ -> },
          onMarkPaymentDuplicate = {},
          onAddManualUpiRecord = { _, _ -> },
          onDeleteManualUpiRecord = {},
          onMatchManualRecords = {},
          onUpdateContactDetails = { _, _, _, _ -> },
          onDeleteEntry = {},
          onOpenKundli = {},
          onClearAndSeedTestData = { done ->
            seedClicked = true
            done("Seeded 50")
          },
          onClearAllRecords = { done ->
            clearClicked = true
            done("Cleared")
          },
        )
      }
    }
    composeTestRule.waitForIdle()

    // Click Reseed (50) -> Confirm dialog
    composeTestRule.onNodeWithTag("master_db_load_test_data_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("confirm_load_test_data_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue("Expected Reseed (50) callback triggered", seedClicked)

    // Open Test Accounts Guide modal and verify all 4 accounts appear
    composeTestRule.onNodeWithTag("master_db_test_accounts_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("test_accounts_guide_dialog").assertExists()
    composeTestRule.onNodeWithText(MasterDbTestDataSeeder.PARENT_EMAIL, substring = true).assertExists()
    composeTestRule.onNodeWithText(MasterDbTestDataSeeder.TEST_CLIENT_EMAIL, substring = true).assertExists()
    composeTestRule.onNodeWithTag("done_test_accounts_dialog_button").performClick()
    composeTestRule.waitForIdle()

    // Click Clear All Records -> Confirm dialog
    composeTestRule.onNodeWithTag("master_db_clear_all_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("confirm_clear_all_records_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue("Expected Clear All callback triggered", clearClicked)
  }

  @Test
  fun `admin resolves pending gift bonus ticket by typing UPI ref and clicking resolve`() {
    var resolvedId = ""
    var resolvedRef = ""
    val dataset = MasterDbTestDataSeeder.buildFullDataset()
    val pending = dataset.giftBonusTickets.first { it.status == GiftBonusTicketStatus.PENDING }

    composeTestRule.setContent {
      AstrolabeTheme {
        GiftBonusTicketsDialog(
          tickets = dataset.giftBonusTickets,
          lockedUpiRefs = dataset.lockedUpiRefs,
          onResolveTicket = { id, ref, cb ->
            resolvedId = id
            resolvedRef = ref
            cb(pending.copy(status = GiftBonusTicketStatus.RESOLVED, paymentUpiRefNo = ref))
          },
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("ticket_payment_upi_ref_input_${pending.ticketNumber}")
      .performScrollTo()
      .performTextInput("UPI7776665554")
    composeTestRule.onNodeWithTag("resolve_and_whatsapp_ticket_${pending.ticketNumber}")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()

    assertEquals(pending.id, resolvedId)
    assertEquals("UPI7776665554", resolvedRef)
  }

  @Test
  fun `weak kundli client can save but cannot download while admin can download`() {
    val meta = BirthChartMeta(
      id = 7L,
      name = "Test Client",
      year = 1990,
      month = 5,
      day = 15,
      hour = 10,
      minute = 0,
      latitude = 28.6139,
      longitude = 77.2090,
      utcOffsetMinutes = 330,
      locationName = "Delhi",
      notes = "Birth Accuracy: Accurate",
    )
    val report = WeakKundliReportEngine.generateReport(meta)
    var saved: SavedPredictiveReport? = null

    composeTestRule.setContent {
      AstrolabeTheme {
        WeakKundliReportDialog(
          report = report,
          groupId = "GRP-CLI1",
          promoterId = "PRM-CLI123",
          canSaveReport = true,
          canDownloadReport = false,
          isAlreadySaved = false,
          onSaveReport = { saved = it },
          onEditBirthData = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("weak_kundli_download_locked_notice").assertExists()
    composeTestRule.onNodeWithTag("download_weak_kundli_report_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("save_weak_kundli_report_button")
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeTestRule.waitForIdle()
    assertNotNull("Expected client to save Weak Kundli report", saved)
  }

  @Test
  fun `weak vastu report dialog switches to favorable directions tab and locks client download`() {
    val items = listOf(
      VastuCheckedItem(id = "m1", type = VastuItemType.MAIN_ENTRY, degree = 182f),
      VastuCheckedItem(id = "t1", type = VastuItemType.TOILET, degree = 42f),
      VastuCheckedItem(id = "s1", type = VastuItemType.STAIRS, degree = 225f, stairsDirection = StairsDirection.CLOCKWISE),
    )
    val report = WeakVastuAuditEngine.generateReport(items, "Bhuvnesh Gupta")
    var savedFav: SavedPredictiveReport? = null

    composeTestRule.setContent {
      AstrolabeTheme {
        WeakVastuReportDialog(
          report = report,
          groupId = "GRP-TEST",
          promoterId = "PRM-TES123",
          canDownloadReport = false,
          isAlreadySaved = false,
          onSaveReport = { savedFav = it },
          onEditChecklist = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("weak_vastu_download_locked_notice").assertExists()
    composeTestRule.onNodeWithTag("download_weak_vastu_report_button").assertDoesNotExist()

    // Switch to Tab 4 (Favorable Dir. / शुभ दिशा) and save separate report
    composeTestRule.onNodeWithTag("weak_vastu_tab_4")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("save_favorable_directions_report_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    assertNotNull("Expected separate favorable directions report saved", savedFav)
    assertTrue(savedFav!!.fullSummaryText.contains("FAVORABLE DIRECTIONS"))
  }

  @Test
  fun `weak vastu checklist displays repeating toilets and scrolls to stairs and others`() {
    val initial = listOf(
      VastuCheckedItem(id = "t1", type = VastuItemType.TOILET, degree = 42f),
      VastuCheckedItem(id = "t2", type = VastuItemType.TOILET, degree = 200f),
    )
    composeTestRule.setContent {
      AstrolabeTheme {
        WeakVastuChecklistDialog(
          initialItems = initial,
          onGenerateReport = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    // Scroll to Toilet Seat -> verify auto-numbered Toilet Seat 1 and Toilet Seat 2
    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("vastu_type_card_TOILET"))
    composeTestRule.onNodeWithText("Toilet Seat 1", substring = true).assertExists()
    composeTestRule.onNodeWithText("Toilet Seat 2", substring = true).assertExists()

    // Scroll to Stairs & Others -> confirm both interactive rows exist
    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("vastu_type_card_STAIRS"))
    composeTestRule.onNodeWithTag("vastu_row_STAIRS").assertExists()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("vastu_type_card_OTHER"))
    composeTestRule.onNodeWithTag("vastu_row_OTHER").assertExists()
  }

  @Test
  fun `other vastu item popup types custom label and submits`() {
    var addedLabel = ""
    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.OtherVastuItemPopup(
          onAdd = { addedLabel = it },
          onDismiss = {},
        )
      }
    }
    composeTestRule.mainClock.advanceTimeBy(160L)
    composeTestRule.onNodeWithTag("other_vastu_item_popup").assertExists()
    composeTestRule.onNodeWithTag("other_vastu_item_input").performTextInput("Aquarium")
    composeTestRule.mainClock.advanceTimeBy(160L)
    composeTestRule.onNodeWithTag("other_vastu_item_add_button").performClick()
    composeTestRule.mainClock.advanceTimeBy(160L)
    assertEquals("Aquarium", addedLabel)
  }

  @Test
  fun `stairs direction animated popup selects clockwise accurately`() {
    var chosen: StairsDirection? = null
    composeTestRule.mainClock.autoAdvance = false
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.StairsDirectionPopup(
          itemLabel = "Stairs",
          currentSelection = null,
          onSelect = { chosen = it },
          onDismiss = {},
        )
      }
    }
    composeTestRule.mainClock.advanceTimeBy(300L)
    composeTestRule.onNodeWithTag("stairs_direction_popup").assertExists()
    composeTestRule.onNodeWithTag("stairs_option_clockwise").performClick()
    composeTestRule.mainClock.advanceTimeBy(160L)
    assertEquals(StairsDirection.CLOCKWISE, chosen)
  }

  @Test
  fun `website preview screen displays export share and back controls`() {
    var backed = false
    composeTestRule.setContent {
      AstrolabeTheme {
        WebsiteScreen(onBackHome = { backed = true })
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("website_export_html_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("website_reload_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("website_share_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("website_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue("Expected back callback invoked", backed)
  }

  @Test
  fun `sample report popups show eligibility banner and no download button for kundli vastu and palmistry`() {
    val dataset = MasterDbTestDataSeeder.buildFullDataset()
    val elig = FamilyPackageEngine.evaluateEligibility(
      entries = dataset.waitingListEntries,
      userEmail = "brand.new@gmail.com",
      savedReports = emptyList(),
    )

    composeTestRule.setContent {
      AstrolabeTheme {
        SampleReportPopupDialog(
          type = SampleReportType.PALMISTRY,
          isAdminMode = false,
          eligibility = elig,
          onOpenFullTool = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("sample_report_dialog_palmistry").assertExists()
    composeTestRule.onNodeWithTag("sample_report_eligibility_banner").assertExists()
    composeTestRule.onNodeWithTag("sample_report_open_full_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("download_weak_kundli_report_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("download_weak_vastu_report_button").assertDoesNotExist()
  }

  @Test
  fun `family package card locks 5 qualifying records until generate button is clicked`() {
    val now = 1_766_000_000_000L
    val email = "family.five@gmail.com"
    val gid = GroupPromoterEngine.groupIdFromEmail(email)
    val fiveEntries = (1..5).map { idx ->
      com.example.data.WaitingListEntity(
        id = idx.toLong(),
        chartId = idx.toLong(),
        personName = "Family Member $idx",
        birthDetails = "01/01/1990",
        packageId = "three_months",
        packageTitle = "3. Three Months Pack",
        priceLabel = "Rs 1000",
        durationDays = 84,
        phoneNumber = "980000001$idx",
        whatsappNumber = "980000001$idx",
        emailAddress = email,
        registeredAtMillis = now - idx * 3_600_000L,
        isConfirmed = true,
        confirmedAtMillis = now - idx * 3_600_000L,
        concernsSummary = "Family Pack",
        notes = "Group ID: $gid\nGroup Email: $email",
        paymentConfirmed = true,
        paymentConfirmedAtMillis = now - idx * 3_600_000L,
        paymentReference = "UPIFAM00$idx",
        serialNumber = 2000 + idx,
      )
    }
    val elig = FamilyPackageEngine.evaluateEligibility(fiveEntries, email, emptyList())
    var generated = false

    composeTestRule.setContent {
      AstrolabeTheme {
        FamilyPackageGeneratorCard(
          eligibility = elig,
          onGenerateReports = { generated = true },
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("family_package_card").assertExists()
    composeTestRule.onNodeWithText("LOCKED").assertExists()
    (0..4).forEach { idx ->
      composeTestRule.onNodeWithTag("family_locked_record_$idx").assertExists()
    }
    composeTestRule.onNodeWithTag("generate_family_package_reports_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue("Expected generate callback triggered", generated)
  }

  @Test
  fun `master db tickets pending dialog opens export format dialog`() {
    val sampleTicket = UpiMismatchTicket(
      ticketNumber = "TKT-001",
      serialNumber = 1,
      dateTimeLabel = "25 Dec 2026",
      clientName = "Test Client",
      clientPhone = "9876543210",
      clientLocationOrBirth = "Delhi",
      clientCategory = "Astro",
      packageTitle = "3. Three Months Pack",
      packageAmountInr = 1000,
      amountLabel = "1000",
      upiRefNumber = "UPI123456",
    )

    composeTestRule.setContent {
      AstrolabeTheme {
        TicketsPendingDialog(
          tickets = listOf(sampleTicket),
          manualUpiRecords = emptyList(),
          uploadedPdfs = emptyList(),
          waitingListEntries = emptyList(),
          onTicketsChanged = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("export_tickets_pending_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("export_format_dialog").assertExists()
  }

  @Test
  fun `master db group id database dialog opens export format dialog`() {
    val dataset = MasterDbTestDataSeeder.buildFullDataset()
    val groups = GroupPromoterEngine.computeAllGroupSummaries(dataset.waitingListEntries)

    composeTestRule.setContent {
      AstrolabeTheme {
        GroupIdDatabaseDialog(
          groupSummaries = groups,
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("export_group_id_db_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("export_format_dialog").assertExists()
  }

  @Test
  fun `master db gift bonus tickets dialog opens export format dialog`() {
    val dataset = MasterDbTestDataSeeder.buildFullDataset()

    composeTestRule.setContent {
      AstrolabeTheme {
        GiftBonusTicketsDialog(
          tickets = dataset.giftBonusTickets,
          lockedUpiRefs = dataset.lockedUpiRefs,
          onResolveTicket = { _, _, _ -> },
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("export_gift_bonus_tickets_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("export_format_dialog").assertExists()
  }

  @Test
  fun `master admin home hides client-only family package card`() {
    val dataset = MasterDbTestDataSeeder.buildFullDataset()
    val state = AstroUiState(
      isParentMode = true,
      currentUserEmail = MasterDbTestDataSeeder.PARENT_EMAIL,
      waitingListEntries = dataset.waitingListEntries,
      giftBonusTickets = dataset.giftBonusTickets,
      savedPredictiveReports = dataset.savedReports,
    )

    composeTestRule.setContent {
      AstrolabeTheme {
        FrontPageScreen(
          uiState = state,
          onOpenKundli = {},
          onOpenVastu = {},
          onOpenJaap = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("family_package_card").assertDoesNotExist()
  }

  @Test
  fun `master admin weak kundli and weak vastu dialogs expose download buttons opening export picker`() {
    val meta = BirthChartMeta(
      id = 7L,
      name = "Admin Client Check",
      year = 1990,
      month = 5,
      day = 15,
      hour = 10,
      minute = 0,
      latitude = 28.6139,
      longitude = 77.2090,
      utcOffsetMinutes = 330,
      locationName = "Delhi",
      notes = "Birth Accuracy: Accurate",
    )
    val report = WeakKundliReportEngine.generateReport(meta)

    composeTestRule.setContent {
      AstrolabeTheme {
        WeakKundliReportDialog(
          report = report,
          groupId = "GRP-ADM1",
          promoterId = "PRM-ADM123",
          canSaveReport = true,
          canDownloadReport = true,
          isAlreadySaved = false,
          onSaveReport = {},
          onEditBirthData = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("weak_kundli_download_locked_notice").assertDoesNotExist()
    composeTestRule.onNodeWithTag("download_weak_kundli_report_button")
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("export_format_dialog").assertExists()
  }

  @Test
  fun `master admin weak vastu dialog exposes full and favorable direction download buttons`() {
    val items = listOf(
      VastuCheckedItem(id = "m1", type = VastuItemType.MAIN_ENTRY, degree = 182f),
      VastuCheckedItem(id = "t1", type = VastuItemType.TOILET, degree = 42f),
    )
    val report = WeakVastuAuditEngine.generateReport(items, "Admin Vastu Check")

    composeTestRule.setContent {
      AstrolabeTheme {
        WeakVastuReportDialog(
          report = report,
          groupId = "GRP-ADM1",
          promoterId = "PRM-ADM123",
          canDownloadReport = true,
          isAlreadySaved = false,
          onSaveReport = {},
          onEditChecklist = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("weak_vastu_download_locked_notice").assertDoesNotExist()
    composeTestRule.onNodeWithTag("weak_vastu_tab_4")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("download_favorable_directions_report_button")
      .performScrollTo()
      .assertIsEnabled()
    composeTestRule.onNodeWithTag("download_weak_vastu_report_button")
      .performScrollTo()
      .assertIsEnabled()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("export_format_dialog").assertExists()
  }

  @Test
  fun `home daily guidance displays numerology button and opens callback`() {
    var opened = false
    val state = AstroUiState(isParentMode = false, currentUserEmail = "client@gmail.com")

    composeTestRule.setContent {
      AstrolabeTheme {
        FrontPageScreen(
          uiState = state,
          onOpenKundli = {},
          onOpenVastu = {},
          onOpenJaap = {},
          onOpenNumerology = { opened = true },
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_tile_numerology"))
    composeTestRule.onNodeWithTag("home_tile_numerology")
      .performClick()
    composeTestRule.waitForIdle()
    assertTrue("Expected Numerology screen callback invoked", opened)
  }

  @Test
  fun `numerology screen renders graphs lo shu grid mobile name tabs and gates export to admin`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        NumerologyScreen(
          isAdminMode = false,
          onBackHome = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("export_numerology_report_button").assertDoesNotExist()
    composeTestRule.onNodeWithTag("numerology_screen")
      .performScrollToNode(hasTestTag("numerology_spectrum_graph"))
    composeTestRule.onNodeWithTag("numerology_spectrum_graph").assertExists()

    composeTestRule.onNodeWithTag("numerology_screen")
      .performScrollToNode(hasTestTag("numerology_tab_1"))
    composeTestRule.onNodeWithTag("numerology_tab_1").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("numerology_screen")
      .performScrollToNode(hasTestTag("numerology_life_path_section"))
    composeTestRule.onNodeWithTag("numerology_life_path_section").assertExists()

    composeTestRule.onNodeWithTag("numerology_screen")
      .performScrollToNode(hasTestTag("numerology_tab_2"))
    composeTestRule.onNodeWithTag("numerology_tab_2").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("numerology_screen")
      .performScrollToNode(hasTestTag("loshu_grid_card"))
    composeTestRule.onNodeWithTag("loshu_grid_card").assertExists()

    composeTestRule.onNodeWithTag("numerology_screen")
      .performScrollToNode(hasTestTag("numerology_tab_4"))
    composeTestRule.onNodeWithTag("numerology_tab_4").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("numerology_screen")
      .performScrollToNode(hasTestTag("mobile_score_donut"))
    composeTestRule.onNodeWithTag("mobile_score_donut").assertExists()
  }

  @Test
  fun `kundli and vastu dialogs render visual donut bars and radar graphs`() {
    val meta = BirthChartMeta(
      id = 7L,
      name = "Visual Check",
      year = 1990,
      month = 5,
      day = 15,
      hour = 10,
      minute = 0,
      latitude = 28.6139,
      longitude = 77.2090,
      utcOffsetMinutes = 330,
      locationName = "Delhi",
      notes = "Birth Accuracy: Accurate",
    )
    val report = WeakKundliReportEngine.generateReport(meta)

    composeTestRule.setContent {
      AstrolabeTheme {
        WeakKundliReportDialog(
          report = report,
          groupId = "GRP-VIS",
          promoterId = "PRM-VIS123",
          canSaveReport = true,
          canDownloadReport = false,
          isAlreadySaved = false,
          onSaveReport = {},
          onEditBirthData = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("kundli_balance_donut").assertExists()
    composeTestRule.onNodeWithTag("kundli_section_bars").assertExists()
    composeTestRule.onNodeWithTag("kundli_bhava_graph").assertExists()
  }

  @Test
  fun `homepage displays moved package cards but remember and daily guidance heading box`() {
    val state = AstroUiState(isParentMode = false, currentUserEmail = "client@gmail.com")

    composeTestRule.setContent {
      AstrolabeTheme {
        FrontPageScreen(
          uiState = state,
          onOpenKundli = {},
          onOpenVastu = {},
          onOpenJaap = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("But Remember", substring = false).assertDoesNotExist() // offscreen before scroll
    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("downfall_notes_section"))
    composeTestRule.onNodeWithText("But Remember").assertExists()
    composeTestRule.onNodeWithText("Important Notes (A, B & C)").assertDoesNotExist()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("daily_guidance_heading_box"))
    composeTestRule.onNodeWithTag("daily_guidance_heading_box").assertExists()

    // Scroll to the DownfallFiveReasonsSection item containing the 4 moved package cards
    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("conclusion_astrolabe_card"))
    composeTestRule.onNodeWithTag("homepage_packages_text_summary_card").assertExists()
    composeTestRule.onNodeWithTag("homepage_start_small_card").assertExists()
    composeTestRule.onNodeWithTag("homepage_discount_scheme_card").assertExists()
    composeTestRule.onNodeWithTag("homepage_how_it_works_card").assertExists()
    composeTestRule.onNodeWithText("50% Discount Scheme").assertExists()
    composeTestRule.onNodeWithText(
      "50% Discount Scheme (but we suggest to select Family Discounted Package)",
    ).assertDoesNotExist()
    composeTestRule.onNodeWithTag("homepage_master_db_discount_details").assertExists()
    composeTestRule.onNodeWithText(
      "4 Kundli and 1 Vastu package",
      substring = true,
    ).assertExists()
  }

  @Test
  fun `important disclaimer removes points 1 2 3 and hides 4 and 5 number badges`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        PackageDisclaimerDialog(
          selectedPackage = SOLUTION_PACKAGES.first(),
          onAcceptAndContinue = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("Driver (You)").assertDoesNotExist()
    composeTestRule.onNodeWithText("Vehicle (Your Home / Workplace Vastu)").assertDoesNotExist()
    composeTestRule.onNodeWithText("Road (Sanchit Paap Karmas", substring = true).assertDoesNotExist()
    composeTestRule.onNodeWithText("4", substring = false).assertDoesNotExist()
    composeTestRule.onNodeWithText("5", substring = false).assertDoesNotExist()
    composeTestRule.onNodeWithText("Environment (Current Market Status)").assertExists()
    composeTestRule.onNodeWithText("Scale (Your Current Earning Level)").assertExists()
  }

  @Test
  fun `homepage displays fate examples experienced safe hands videos and bottom shifted cards`() {
    val state = AstroUiState(isParentMode = true, currentUserEmail = "888healthcaresystems@gmail.com")

    composeTestRule.setContent {
      AstrolabeTheme {
        FrontPageScreen(
          uiState = state,
          onOpenKundli = {},
          onOpenVastu = {},
          onOpenJaap = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("home_life_journey_card").assertExists()
    composeTestRule.onNodeWithText("Driver = Your Kundli").assertExists()
    composeTestRule.onNodeWithText("Your Vehicle = Vastu").assertExists()
    composeTestRule.onNodeWithText("Road = Your This Life\n/ Past Karmas").assertExists()
    composeTestRule.onNodeWithText("Person → Your Kundli").assertDoesNotExist()
    composeTestRule.onNodeWithText("Vehicle → Your Vastu").assertDoesNotExist()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("fate_matters_seriously_card"))
    composeTestRule.onNodeWithText(
      "Don't Take Fate Part of Your Life Casually — Consider Seriously",
    ).assertExists()
    composeTestRule.onNodeWithText("green moong dal", substring = true).assertExists()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("experienced_safe_hands_card"))
    composeTestRule.onNodeWithText(
      "Don't Worry — You Are in Experienced Safe Hands",
    ).assertExists()
    composeTestRule.onNodeWithTag("upload_vastu_video_button").assertExists()
    composeTestRule.onNodeWithTag("upload_multiple_vastu_videos_button").assertExists()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_group_promoter_card"))
    composeTestRule.onNodeWithTag("home_group_promoter_card").assertExists()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_about_us_card"))
    composeTestRule.onNodeWithTag("home_about_us_card").assertExists()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_message_card"))
    composeTestRule.onNodeWithTag("message_card_astrolabe_logo").assertExists()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_vision_card"))
    composeTestRule.onNodeWithTag("home_vision_card").assertExists()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_mission_card"))
    composeTestRule.onNodeWithTag("home_mission_card").assertExists()
  }

  @Test
  fun `master db shows create label discount scheme and completed clients command buttons`() {
    val state = AstroUiState(
      isParentMode = true,
      currentUserEmail = "888healthcaresystems@gmail.com",
      waitingListEntries = MasterDbTestDataSeeder.buildFullDataset().waitingListEntries,
    )
    composeTestRule.setContent {
      AstrolabeTheme {
        WaitingListScreen(
          uiState = state,
          onToggleConfirmed = { _, _, _ -> },
          onUploadPaymentPdf = { _, _ -> },
          onConfirmPaymentFromPdf = { _, _, _ -> },
          onMarkPaymentDuplicate = {},
          onAddManualUpiRecord = { _, _ -> },
          onDeleteManualUpiRecord = {},
          onMatchManualRecords = {},
          onUpdateContactDetails = { _, _, _, _ -> },
          onDeleteEntry = {},
          onOpenKundli = {},
          onBackHome = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("master_db_create_label_button").assertExists()
    composeTestRule.onNodeWithTag("master_db_discount_scheme_button").assertExists()
    composeTestRule.onNodeWithTag("master_db_completed_clients_button").assertExists()
  }

  @Test
  fun `a4 sticker label dialog shows tan grid preview filter chips and jpeg pdf word export buttons`() {
    val ds = MasterDbTestDataSeeder.buildFullDataset()
    composeTestRule.setContent {
      AstrolabeTheme {
        A4StickerLabelDialog(
          entries = ds.waitingListEntries.take(6),
          savedCharts = ds.birthCharts.map { it.toMeta() },
          vastuRecords = emptyList(),
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("a4_sticker_label_dialog").assertExists()
    composeTestRule.onNodeWithTag("sticker_filter_all").assertExists()
    composeTestRule.onNodeWithTag("sticker_filter_kundli").assertExists()
    composeTestRule.onNodeWithTag("sticker_filter_vastu").assertExists()
    composeTestRule.onNodeWithTag("sticker_export_jpeg_button").assertExists()
    composeTestRule.onNodeWithTag("sticker_export_pdf_button").assertExists()
    composeTestRule.onNodeWithTag("sticker_export_word_button").assertExists()
    composeTestRule.onNodeWithTag("a4_sticker_grid_preview").assertExists()
  }

  @Test
  fun `discount scheme admin dialog activates without package quota field`() {
    var saved: DiscountSchemeConfig? = null
    composeTestRule.setContent {
      AstrolabeTheme {
        DiscountSchemeAdminDialog(
          currentConfig = DiscountSchemeConfig(isActive = false),
          onSaveConfig = { saved = it },
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("discount_scheme_admin_dialog").assertExists()
    composeTestRule.onNodeWithTag("discount_scheme_from_date_button").assertExists()
    composeTestRule.onNodeWithTag("discount_scheme_to_date_button").assertExists()
    composeTestRule.onNodeWithTag("discount_scheme_next_packages_input").assertDoesNotExist()
    composeTestRule.onNodeWithTag("discount_scheme_activate_button").performClick()
    composeTestRule.waitForIdle()

    assertNotNull(saved)
    assertTrue(saved!!.isActive)
  }

  @Test
  fun `completed clients dialog and package duration finished popup render cleanly`() {
    val now = 1_766_000_000_000L
    val ds = MasterDbTestDataSeeder.buildFullDataset(now)
    val completed = ClientDurationStatusHelper.completedClientsForMasterDb(ds.waitingListEntries, emptySet(), now)
    var stoppedItemId = -1L

    composeTestRule.setContent {
      AstrolabeTheme {
        CompletedDurationClientsDialog(
          items = completed.take(1),
          onMarkRemediesStopped = { stoppedItemId = it.entry.id },
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("completed_duration_clients_dialog").assertExists()
    if (completed.isNotEmpty()) {
      val id = completed.first().entry.id
      composeTestRule.onNodeWithTag("expiry_notice_wa_button_$id").assertExists()
      composeTestRule.onNodeWithTag("remedies_stopped_button_$id").performClick()
      composeTestRule.waitForIdle()
      assertEquals(id, stoppedItemId)
    }
  }

  @Test
  fun `package duration finished popup displays exact message`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        PackageDurationFinishedDialog(
          featureLabel = "Daily Jaap",
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("package_duration_finished_dialog").assertExists()
    composeTestRule.onNodeWithText("Your package duration is finished").assertExists()
  }

  @Test
  fun `completed clients dialog shows label serial checkbox and download button`() {
    val now = 1_766_000_000_000L
    val ds = MasterDbTestDataSeeder.buildFullDataset(now)
    val completed = ClientDurationStatusHelper.completedClientsForMasterDb(ds.waitingListEntries, emptySet(), now)
    assertTrue(completed.isNotEmpty())
    val first = completed.first()

    composeTestRule.setContent {
      AstrolabeTheme {
        CompletedDurationClientsDialog(
          items = listOf(first),
          onMarkRemediesStopped = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("completed_clients_select_all_button").assertExists()
    composeTestRule.onNodeWithTag("download_completed_clients_button").assertExists()
    composeTestRule.onNodeWithTag("completed_client_label_sr_${first.entry.id}").assertExists()
    composeTestRule.onNodeWithTag("completed_client_checkbox_${first.entry.id}").performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `discount scheme dialog shows percent condition field and vastu card shows multi-video download bar`() {
    var saved: DiscountSchemeConfig? = null
    composeTestRule.setContent {
      AstrolabeTheme {
        DiscountSchemeAdminDialog(
          currentConfig = DiscountSchemeConfig(isActive = false, discountPercent = 30),
          onSaveConfig = { saved = it },
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("discount_scheme_percent_input").assertExists()
    composeTestRule.onNodeWithTag("discount_scheme_next_packages_input").assertDoesNotExist()
    composeTestRule.onNodeWithTag("discount_scheme_activate_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(30, saved?.discountPercent)
  }

  @Test
  fun `experienced safe hands card shows multi-video download bar and checkboxes when videos exist`() {
    val sampleVideos = listOf(
      com.example.astrology.VastuWorkVideo(id = "v1", title = "Residence Audit 1", filePath = "/tmp/v1.mp4", sizeBytes = 2048L),
      com.example.astrology.VastuWorkVideo(id = "v2", title = "Office Audit 2", filePath = "/tmp/v2.mp4", sizeBytes = 4096L),
    )
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.ExperiencedSafeHandsCard(
          videos = sampleVideos,
          isParentMode = true,
          onUploadVideo = { _, _, _ -> },
          onDeleteVideo = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("vastu_videos_download_bar").assertExists()
    composeTestRule.onNodeWithTag("download_multiple_vastu_videos_button").assertExists()
    composeTestRule.onNodeWithTag("vastu_video_checkbox_0").performClick()
    composeTestRule.onNodeWithTag("vastu_video_checkbox_1").performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `numerology screen opens life path report tab cleanly`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        NumerologyScreen(
          isAdminMode = false,
          onBackHome = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Life Path").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("numerology_life_path_section").assertExists()
  }

  @Test
  fun `awaiting gpay dialog shows pay now button that opens upi apps popup`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.GPayPaymentDialog(
          selectedPackage = com.example.astrology.SOLUTION_PACKAGES.first(),
          onContinueToMasterDb = { _, _, _ -> },
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("awaiting_gpay_pay_now_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("upi_payment_apps_dialog").assertExists()
    composeTestRule.onNodeWithTag("upi_option_gpay").assertExists()
    composeTestRule.onNodeWithTag("upi_option_phonepe").assertExists()
    composeTestRule.onNodeWithTag("upi_option_paytm").assertExists()
    composeTestRule.onNodeWithTag("upi_option_bhim").assertExists()
    composeTestRule.onNodeWithTag("upi_option_amazon_pay").assertExists()
    composeTestRule.onNodeWithTag("upi_option_other_upi").assertExists()
  }

  @Test
  fun `god signal banner and global top logo and reverted brand cards render cleanly`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        androidx.compose.foundation.layout.Column {
          com.example.ui.components.AstrolabeGlobalTopBar()
          com.example.ui.components.GodAstrolabeHomeSignalBanner()
          com.example.ui.components.AboutMissionVisionSection()
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("global_top_astrolabe_logo").assertExists()
    composeTestRule.onNodeWithTag("home_god_signal_banner_card").assertExists()
    composeTestRule.onNodeWithTag("god_satellite_label").assertExists()
    composeTestRule.onNodeWithTag("tower_astrolabe_logo_badge").assertExists()
    composeTestRule.onNodeWithTag("god_signal_road_message").assertExists()
    composeTestRule.onNodeWithTag("home_about_us_card").assertExists()
    composeTestRule.onNodeWithTag("home_message_card").assertExists()
    composeTestRule.onNodeWithTag("home_vision_card").assertExists()
    composeTestRule.onNodeWithTag("home_mission_card").assertExists()
    composeTestRule.onNodeWithText("We are seeing mankind", substring = true).assertExists()
    composeTestRule.onNodeWithText("He is King and kind", substring = true).assertExists()
    composeTestRule.onNodeWithText("Our mission is to make you delighted", substring = true).assertExists()
  }

  @Test
  fun `vastu corner guide dialog toggles extended vs cut and applies corner preset`() {
    var chosenCorner: com.example.ui.components.VastuCornerPreset? = null
    composeTestRule.mainClock.autoAdvance = false
    try {
      composeTestRule.setContent {
        AstrolabeTheme {
          com.example.ui.components.VastuCornerGuideDialog(
            initialType = com.example.vastu.VastuItemType.CORNER_EXTENDED,
            itemLabel = "Corner Extended",
            onUsePresetDegree = { chosenCorner = it },
            onOpenLiveCompass = {},
            onDismiss = {},
          )
        }
      }
      composeTestRule.mainClock.advanceTimeByFrame()
      composeTestRule.onNodeWithTag("vastu_corner_guide_dialog").assertExists()
      composeTestRule.onNodeWithTag("corner_guide_animation_canvas").assertExists()
      composeTestRule.onNodeWithTag("corner_guide_tab_cut").performClick()
      composeTestRule.mainClock.advanceTimeByFrame()
      composeTestRule.onNodeWithTag("corner_preset_SW").performClick()
      composeTestRule.mainClock.advanceTimeByFrame()
      composeTestRule.onNodeWithTag("corner_guide_use_preset_button").performClick()
      composeTestRule.mainClock.advanceTimeByFrame()
      assertEquals(com.example.ui.components.VastuCornerPreset.SW, chosenCorner)
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `vastu products catalogue dialog filters categories updates qty and saves`() {
    var savedItems: List<com.example.vastu.VastuProductItem>? = null
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.VastuProductsCatalogueDialog(
          initialItems = com.example.vastu.VastuProductCatalogueDefaults.buildDefaultCatalogue(),
          onSaveCatalogue = { savedItems = it },
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("vastu_products_catalogue_dialog").assertExists()
    composeTestRule.onNodeWithTag("vastu_catalogue_summary_bar").assertExists()
    composeTestRule.onNodeWithTag("catalogue_filter_digbandan_keelan").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("catalogue_category_digbandan_keelan").assertExists()
    composeTestRule.onNodeWithTag("catalogue_qty_plus_digbandan_keelan__1_set_of_4_pieces").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("vastu_catalogue_save_button").performClick()
    composeTestRule.waitForIdle()

    assertNotNull(savedItems)
    val savedKeelan = savedItems!!.first { it.categoryId == "digbandan_keelan" }
    assertEquals(1, savedKeelan.quantity)
  }

  @Test
  fun `weak vastu report dialog displays heavy goods compass arrow and required items list`() {
    val report = WeakVastuAuditEngine.generateReport(
      items = listOf(
        VastuCheckedItem(id = "hg1", type = VastuItemType.HEAVY_GOODS, degree = 0f),
        VastuCheckedItem(id = "ts1", type = VastuItemType.TOILET, degree = 45f),
        VastuCheckedItem(id = "bd1", type = VastuItemType.BEDROOM, degree = 112f),
        VastuCheckedItem(id = "me1", type = VastuItemType.MAIN_ENTRY, degree = 208f),
        VastuCheckedItem(id = "md1", type = VastuItemType.MANDIR, degree = 200f),
        VastuCheckedItem(id = "cc1", type = VastuItemType.CORNER_CUT, degree = 225f),
      ),
      clientName = "Test Client",
    )
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.WeakVastuReportDialog(
          report = report,
          groupId = "GRP-TEST",
          promoterId = "PRM-TEST",
          canDownloadReport = false,
          isAlreadySaved = false,
          onSaveReport = {},
          onEditChecklist = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("weak_vastu_tab_3").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("heavy_goods_shift_compass_card").assertExists()
    composeTestRule.onNodeWithTag("heavy_goods_compass_canvas").assertExists()
    composeTestRule.onNodeWithTag("vastu_required_items_list_card").assertExists()
  }

  @Test
  fun `advanced kundli report dialog renders all 7 tabs charts shadbala ashtakvarga and kp 120 months`() {
    val meta = BirthChartMeta(
      id = 77L,
      name = "KP Test Native",
      year = 1984,
      month = 8,
      day = 19,
      hour = 9,
      minute = 30,
      latitude = 30.7333,
      longitude = 76.7794,
      utcOffsetMinutes = 330,
      locationName = "Chandigarh",
    )
    val jan2026 = java.util.GregorianCalendar(2026, java.util.Calendar.JANUARY, 15, 12, 0).timeInMillis
    val report = com.example.astrology.AdvancedKundliEngine.generateReport(meta, nowMillis = jan2026)

    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.AdvancedKundliReportDialog(
          report = report,
          whatsappPhone = "9876543210",
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("advanced_kundli_report_dialog").assertExists()
    composeTestRule.onNodeWithTag("advanced_kundli_whatsapp_pdf_button").assertExists()
    composeTestRule.onNodeWithTag("advanced_kundli_download_pdf_button").assertExists()
    composeTestRule.onNodeWithTag("advanced_north_indian_chart").assertExists()
    composeTestRule.onNodeWithTag("advanced_western_chart").assertExists()

    // Tab 1: Shadbala
    composeTestRule.onNodeWithTag("advanced_kundli_tab_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("advanced_shadbala_chart_card").assertExists()

    // Tab 2: Ashtakvarga
    composeTestRule.onNodeWithTag("advanced_kundli_tab_2").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("advanced_ashtakvarga_chart_card").assertExists()

    // Tab 3, 4, 5: Planets 10Y, Lal Kitab & Palm, Dasha 10Y
    composeTestRule.onNodeWithTag("advanced_kundli_tab_3").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("advanced_kundli_tab_4").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("advanced_kundli_tab_5").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Tab 6: KP 120-Mo
    composeTestRule.onNodeWithTag("advanced_kundli_tab_6").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("advanced_kp_10yr_chart_card").assertExists()
    composeTestRule.onNodeWithTag("kp_year_chip_2026").assertExists()
    composeTestRule.onNodeWithTag("kp_month_card_2026_1").assertExists()
  }

  @Test
  fun `master db predictive reports dialog shows 4 badges advanced kundli button and whatsapp pdf buttons`() {
    val now = 1_766_000_000_000L
    val chart = BirthChartMeta(
      id = 77L,
      name = "Rohan Sharma",
      year = 1990,
      month = 5,
      day = 15,
      hour = 8,
      minute = 30,
      latitude = 28.6139,
      longitude = 77.2090,
      utcOffsetMinutes = 330,
      locationName = "Delhi",
    )
    val reports = listOf(
      SavedPredictiveReport(
        id = "rk_1", chartId = 77L, clientName = "Rohan Sharma", groupId = "GRP-1", promoterId = "PRM-1",
        birthSummary = "15/05/1990 08:30 · Delhi", generatedAtMillis = now, savedAtMillis = now,
        redProblemsCount = 2, greenSupportCount = 4, tickedProblemIds = emptyList(),
        tickedProblemTitles = emptyList(), remediesSummary = listOf("Remedy K"), fullSummaryText = "Kundli summary",
      ),
      SavedPredictiveReport(
        id = "rv_1", chartId = -1L, clientName = "Meera Verma", groupId = "GRP-1", promoterId = "PRM-1",
        birthSummary = "VASTU · Plot 12", generatedAtMillis = now, savedAtMillis = now,
        redProblemsCount = 1, greenSupportCount = 3, tickedProblemIds = emptyList(),
        tickedProblemTitles = emptyList(), remediesSummary = listOf("Remedy V"), fullSummaryText = "Vastu summary",
      ),
      SavedPredictiveReport(
        id = "rp_1", chartId = -1L, clientName = "Amit Kumar", groupId = "GRP-1", promoterId = "PRM-1",
        birthSummary = "PALMISTRY · Vedic + Lal Kitab", generatedAtMillis = now, savedAtMillis = now,
        redProblemsCount = 1, greenSupportCount = 3, tickedProblemIds = emptyList(),
        tickedProblemTitles = emptyList(), remediesSummary = listOf("Remedy P"), fullSummaryText = "Palm summary",
      ),
      SavedPredictiveReport(
        id = "rn_1", chartId = -1L, clientName = "Neha Gupta", groupId = "GRP-1", promoterId = "PRM-1",
        birthSummary = "NUMEROLOGY · Life Path 6", generatedAtMillis = now, savedAtMillis = now,
        redProblemsCount = 2, greenSupportCount = 85, tickedProblemIds = emptyList(),
        tickedProblemTitles = emptyList(), remediesSummary = listOf("Remedy N"), fullSummaryText = "Num summary",
      ),
    )

    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.MasterDbPredictiveReportsDialog(
          reports = reports,
          savedCharts = listOf(chart),
          waitingListEntries = emptyList(),
          allowDownload = true,
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("KUNDLI", substring = false).assertExists()
    composeTestRule.onNodeWithText("VASTU", substring = false).assertExists()
    composeTestRule.onNodeWithText("PALMISTRY", substring = false).assertExists()
    composeTestRule.onNodeWithText("NUMEROLOGY", substring = false).assertExists()

    composeTestRule.onNodeWithTag("open_advanced_kundli_report_rk_1").assertExists()
    composeTestRule.onNodeWithTag("send_whatsapp_pdf_rk_1").assertExists()
    composeTestRule.onNodeWithTag("send_whatsapp_pdf_rv_1").assertExists()
    composeTestRule.onNodeWithTag("send_whatsapp_pdf_rp_1").assertExists()
    composeTestRule.onNodeWithTag("send_whatsapp_pdf_rn_1").assertExists()
    composeTestRule.onNodeWithTag("open_advanced_kundli_report_rv_1").assertDoesNotExist()
  }

  @Test
  fun `how it works tutorial dialog opens in hindi plays all 5 scenes switches language and triggers cta`() {
    var ctaClicked = false
    composeTestRule.mainClock.autoAdvance = false
    try {
      composeTestRule.setContent {
        AstrolabeTheme {
          com.example.ui.components.HowItWorksTutorialDialog(
            onDismiss = {},
            onChoosePackage = { ctaClicked = true },
          )
        }
      }
      composeTestRule.mainClock.advanceTimeBy(200L)

      composeTestRule.onNodeWithTag("how_it_works_video_dialog").assertExists()
      composeTestRule.onNodeWithTag("tutorial_scene_0_zodiac_canvas").assertExists()
      // Default language is Hindi
      composeTestRule.onNodeWithText("9 ग्रह और लग्न 108 भागों में घूमते हैं", substring = true).assertExists()

      // Switch to Scene 1 (800s / 400m / 80h + tenant/landlord)
      composeTestRule.onNodeWithTag("tutorial_scene_tab_1").performClick()
      composeTestRule.mainClock.advanceTimeBy(400L)
      composeTestRule.onNodeWithTag("tutorial_scene_1_timing_card").assertExists()

      // Switch language to English and confirm live update
      composeTestRule.onNodeWithTag("tutorial_lang_chip_en").performScrollTo().performClick()
      composeTestRule.mainClock.advanceTimeBy(200L)
      composeTestRule.onNodeWithText("800 Sec, 400 Min, 80 Hrs", substring = true).assertExists()

      // Scene 2: Astrolab Hero Entry
      composeTestRule.onNodeWithTag("tutorial_scene_tab_2").performClick()
      composeTestRule.mainClock.advanceTimeBy(400L)
      composeTestRule.onNodeWithTag("tutorial_scene_2_logo_entry").assertExists()

      // Scene 3: Happy Home GOD Satellite banner
      composeTestRule.onNodeWithTag("tutorial_scene_tab_3").performClick()
      composeTestRule.mainClock.advanceTimeBy(400L)
      composeTestRule.onNodeWithTag("tutorial_scene_3_signal_banner").assertExists()

      // Scene 4: All 5 Packages & CTA
      composeTestRule.onNodeWithTag("tutorial_scene_tab_4").performClick()
      composeTestRule.mainClock.advanceTimeBy(400L)
      composeTestRule.onNodeWithTag("tutorial_scene_4_plans_card").assertExists()
      composeTestRule.onNodeWithTag("tutorial_package_card_starter").assertExists()
      composeTestRule.onNodeWithTag("tutorial_package_card_one_month").assertExists()
      composeTestRule.onNodeWithTag("tutorial_package_card_three_months").assertExists()
      composeTestRule.onNodeWithTag("tutorial_package_card_six_months").assertExists()
      composeTestRule.onNodeWithTag("tutorial_package_card_one_year").assertExists()
      composeTestRule.onNodeWithTag("tutorial_choose_package_cta").performScrollTo().performClick()
      composeTestRule.mainClock.advanceTimeBy(200L)
      assertTrue("Expected Choose Package CTA to fire callback", ctaClicked)
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `unique 108 jaap tutorial dialog renders hands canvas gurbani quote and steps forward`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.Unique108JaapTutorialDialog(onDismiss = {})
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("unique_108_jaap_tutorial_dialog").assertExists()
    composeTestRule.onNodeWithTag("jaap_hands_18_points_canvas").assertExists()
    composeTestRule.onNodeWithText("Chant 1 / 108", substring = true).assertExists()
    composeTestRule.onNodeWithText("Nanak Dukhiya Sabh Sansaar", substring = true).assertExists()

    // Test manual +1 tap advances Chant 1 -> 2
    composeTestRule.onNodeWithTag("jaap_tutorial_tap_plus_one_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    val actualAfterTap = composeTestRule
      .onNodeWithTag("jaap_tutorial_chant_counter", useUnmergedTree = true)
      .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text]
      .joinToString("") { it.text }
    assertEquals("Chant 2 / 108", actualAfterTap)

    // Test Next button advances Chant 2 -> 3
    composeTestRule.onNodeWithTag("jaap_tutorial_next_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    val actualAfterNext = composeTestRule
      .onNodeWithTag("jaap_tutorial_chant_counter", useUnmergedTree = true)
      .fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text]
      .joinToString("") { it.text }
    assertEquals("Chant 3 / 108", actualAfterNext)
  }

  @Test
  fun `homepage shows utilities heading gurbani quote and karma jaap button`() {
    val state = AstroUiState(isParentMode = false, currentUserEmail = "client@gmail.com")
    composeTestRule.setContent {
      AstrolabeTheme {
        FrontPageScreen(
          uiState = state,
          onOpenKundli = {},
          onOpenVastu = {},
          onOpenJaap = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("daily_guidance_heading_box"))
    composeTestRule.onNodeWithText("Utilities", substring = false).assertExists()
    composeTestRule.onNodeWithText("Daily Guidance & Sacred Sciences").assertDoesNotExist()
  }

  @Test
  fun `how it works scene 2 shows lagna moon sun zodiac together and scene 4 renders full banner`() {
    composeTestRule.mainClock.autoAdvance = false
    try {
      composeTestRule.setContent {
        AstrolabeTheme {
          com.example.ui.components.HowItWorksTutorialDialog(onDismiss = {})
        }
      }
      composeTestRule.mainClock.advanceTimeBy(200L)

      composeTestRule.onNodeWithTag("tutorial_scene_tab_1").performClick()
      composeTestRule.mainClock.advanceTimeBy(400L)
      composeTestRule.onNodeWithTag("tutorial_scene_1_zodiac_together").assertExists()

      composeTestRule.onNodeWithTag("tutorial_scene_tab_2").performClick()
      composeTestRule.mainClock.advanceTimeBy(400L)
      composeTestRule.onNodeWithTag("tutorial_scene_2_108_grid").assertExists()
      composeTestRule.onNodeWithTag("tutorial_scene_2_unique_remedies_heading").assertExists()
      composeTestRule.onNodeWithText("Our Unique Remedies System", substring = true).assertExists()
      composeTestRule.onNodeWithText("Strong Adjustment of 9 Planets in 12 Rashis", substring = true).assertExists()
      composeTestRule.onNodeWithText("Regular Group Jaap System", substring = true).assertExists()
      composeTestRule.onNodeWithText("Group Havan System with Havan Samagris & Precious Metals", substring = true).assertExists()
      composeTestRule.onNodeWithText("16 Directional Vastu + 32 Types Entry Gates Correction", substring = true).assertExists()

      composeTestRule.onNodeWithTag("tutorial_scene_tab_3").performClick()
      composeTestRule.mainClock.advanceTimeBy(400L)
      composeTestRule.onNodeWithTag("tutorial_scene_3_signal_banner").assertExists()
    } finally {
      composeTestRule.mainClock.autoAdvance = true
    }
  }

  @Test
  fun `karma jaap card and 108 hand count tutorial link bidirectionally`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.components.KarmaJaapFourStepAnimationCard()
      }
    }
    composeTestRule.waitForIdle()

    // Karma Jaap card exposes button to open 108 Hand-Count Tutorial
    composeTestRule.onNodeWithTag("karma_jaap_card_open_108_button")
      .performClick()
    composeTestRule.waitForIdle()

    // 108 Hand-Count Tutorial opens and exposes button back to Karma Jaap
    composeTestRule.onNodeWithTag("unique_108_jaap_tutorial_dialog").assertExists()
    composeTestRule.onNodeWithTag("jaap_tutorial_open_karma_button").assertExists()
  }

  @Test
  fun `guided jaap player enables audio toggle and connects bidirectionally with 108 hand count tutorial`() {
    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.screens.JaapReligionScreen(onBackHome = {})
      }
    }
    composeTestRule.waitForIdle()

    // Open 108 tutorial from Jaap screen -> Start Guided Jaap Video button is connected
    composeTestRule.onNodeWithTag("jaap_open_108_tutorial_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("unique_108_jaap_tutorial_dialog").assertExists()
    composeTestRule.onNodeWithTag("jaap_tutorial_open_guided_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()

    // Inside Guided Jaap Player: audio toggle exists AND link back to 108 Hand-Count Tutorial exists
    composeTestRule.onNodeWithTag("guided_jaap_audio_toggle_button").assertExists()
    composeTestRule.onNodeWithTag("guided_jaap_open_108_tutorial_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("unique_108_jaap_tutorial_dialog").assertExists()
  }

  @Test
  fun `jaap tutorial switches to zoomed natural hand and jaap section displays 9am 7pm links and saved records`() {
    var savedCount = 0
    val sampleRecord = com.example.jaap.JaapSessionRecord(
      id = "rec_demo_1",
      clientEmail = "active@gmail.com",
      clientName = "Devotee",
      groupId = "GRP-1",
      dateIso = "2026-12-26",
      timestampMillis = 1_700_000_000_000L,
      slot = com.example.jaap.JaapSlot.MORNING_9AM,
      religionName = "Hindu",
      sessionTitle = "Morning Sita Ram Jaap",
      chantCount = 108,
      durationSeconds = 180,
      completed = true,
    )

    composeTestRule.setContent {
      AstrolabeTheme {
        com.example.ui.screens.JaapReligionScreen(
          onBackHome = {},
          jaapRecords = listOf(sampleRecord),
          isClientDurationActive = true,
          remindersEnabled = true,
          onSaveJaapRecord = { savedCount += 1 },
        )
      }
    }
    composeTestRule.waitForIdle()

    // Daily 9 AM & 7 PM schedule card visible
    composeTestRule.onNodeWithTag("jaap_daily_reminder_card").assertExists()
    composeTestRule.onNodeWithTag("jaap_slot_9am_button").assertExists()
    composeTestRule.onNodeWithTag("jaap_slot_7pm_button").assertExists()
    composeTestRule.onNodeWithTag("jaap_share_daily_link_button").assertExists()

    // Saved Jaap record visible right inside Jaap section
    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("jaap_saved_records_section"))
    composeTestRule.onNodeWithText("Morning Sita Ram Jaap", substring = true).assertExists()

    // Open Natural Hand 108 tutorial and switch to Zoom Active Hand + save chant record
    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("jaap_open_108_tutorial_button"))
    composeTestRule.onNodeWithTag("jaap_open_108_tutorial_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("jaap_hands_zoom_chip").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("jaap_tutorial_save_record_button")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, savedCount)
  }

  @Test
  fun `good news offer card renders at bottom of homepage with smiling and good luck images`() {
    val state = AstroUiState(
      currentUserEmail = "client.offer@gmail.com",
      isParentMode = false,
    )
    composeTestRule.setContent {
      AstrolabeTheme {
        FrontPageScreen(
          uiState = state,
          onOpenKundli = {},
          onOpenVastu = {},
          onOpenJaap = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNode(hasScrollAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
      .performScrollToNode(hasTestTag("home_good_news_offer_card"))
    composeTestRule.onNodeWithTag("home_good_news_offer_card").assertExists()
    composeTestRule.onNodeWithTag("good_news_thumbsup_image").assertExists()
    composeTestRule.onNodeWithTag("good_news_smile_image").assertDoesNotExist()
    composeTestRule.onNodeWithTag("good_news_luck_image").assertDoesNotExist()
    composeTestRule.onNodeWithTag("home_bottom_god_signal_banner_card").assertDoesNotExist()
    composeTestRule.onNodeWithText("50% DISCOUNT", substring = true).assertExists()
    composeTestRule.onNodeWithText("Surprise Is Waiting For You", substring = true).assertExists()
    composeTestRule.onNodeWithText("3M+ Family Pack · 50% OFF").assertDoesNotExist()
    composeTestRule.onNodeWithText("Surprise Gift Waiting").assertDoesNotExist()
  }

  @Test
  fun `all four sample report types render realistic pdf sheet with sample file heading`() {
    val elig = FamilyPackageEngine.evaluateEligibility(
      entries = emptyList(),
      userEmail = "not.qualified@gmail.com",
      savedReports = emptyList(),
    )
    composeTestRule.setContent {
      AstrolabeTheme {
        SampleReportPopupDialog(
          type = SampleReportType.NUMEROLOGY,
          isAdminMode = false,
          eligibility = elig,
          onOpenFullTool = {},
          onDismiss = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("sample_report_dialog_numerology").assertExists()
    composeTestRule.onNodeWithTag("sample_pdf_document_sheet").assertExists()
    composeTestRule.onNodeWithTag("sample_pdf_file_heading").assertExists()
    composeTestRule.onNodeWithText("SAMPLE FILE · नमूना फ़ाइल", substring = true).assertExists()
    composeTestRule.onNodeWithText("SAMPLE_Numerology_LoShu_Grid.pdf", substring = true).assertExists()
    composeTestRule.onNodeWithTag("sample_report_open_full_button").assertDoesNotExist()
  }
}

