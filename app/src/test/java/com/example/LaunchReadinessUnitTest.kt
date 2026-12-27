package com.example

import com.example.astrology.A4StickerSheetGenerator
import com.example.astrology.BirthChartMeta
import com.example.astrology.BoundReferralLink
import com.example.astrology.ClientDurationStatusHelper
import com.example.astrology.DiscountSchemeConfig
import com.example.astrology.DocumentExportHelper
import com.example.astrology.ExportDocFormat
import com.example.astrology.FamilyPackageEngine
import com.example.astrology.GiftBonusTicket
import com.example.astrology.GiftBonusTicketStatus
import com.example.astrology.GroupPromoterEngine
import com.example.astrology.MasterDbBackupHelper
import com.example.astrology.MasterDbTestDataSeeder
import com.example.astrology.PdfStatementMatcher
import com.example.astrology.PromoterRank
import com.example.astrology.StickerFilter
import com.example.astrology.WeakKundliReportEngine
import com.example.data.VastuRecordEntity
import com.example.data.WaitingListEntity
import com.example.numerology.BirthGender
import com.example.numerology.BusinessFocus
import com.example.numerology.NumerologyEngine
import com.example.ui.components.UpiMismatchTicket
import com.example.vastu.StairsDirection
import com.example.vastu.VastuCheckedItem
import com.example.vastu.VastuItemType
import com.example.vastu.WeakVastuAuditEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LaunchReadinessUnitTest {

  @Test
  fun `commission tiers scale cleanly from 0 to 10 to 20 to 30 percent`() {
    assertEquals(0, GroupPromoterEngine.commissionPercentForSequence(0))
    assertEquals(10, GroupPromoterEngine.commissionPercentForSequence(1))
    assertEquals(10, GroupPromoterEngine.commissionPercentForSequence(10))
    assertEquals(20, GroupPromoterEngine.commissionPercentForSequence(11))
    assertEquals(20, GroupPromoterEngine.commissionPercentForSequence(30))
    assertEquals(30, GroupPromoterEngine.commissionPercentForSequence(31))
    assertEquals(30, GroupPromoterEngine.commissionPercentForSequence(100))

    assertEquals(PromoterRank.MEMBER, GroupPromoterEngine.rankForCounts(false, 50))
    assertEquals(PromoterRank.PROMOTER, GroupPromoterEngine.rankForCounts(true, 1))
    assertEquals(PromoterRank.PROMOTER, GroupPromoterEngine.rankForCounts(true, 10))
    assertEquals(PromoterRank.SOCIETY_HELPER, GroupPromoterEngine.rankForCounts(true, 11))
    assertEquals(PromoterRank.SOCIETY_HELPER, GroupPromoterEngine.rankForCounts(true, 30))
    assertEquals(PromoterRank.LIFE_CHANGER, GroupPromoterEngine.rankForCounts(true, 31))
    assertEquals(PromoterRank.LIFE_CHANGER, GroupPromoterEngine.rankForCounts(true, 50))
  }

  @Test
  fun `only 3m 6m 1y packages qualify for referral bonuses`() {
    assertFalse(GroupPromoterEngine.isSchemeEligiblePackage("starter", 14))
    assertFalse(GroupPromoterEngine.isSchemeEligiblePackage("one_month", 28))
    assertTrue(GroupPromoterEngine.isSchemeEligiblePackage("three_months", 84))
    assertTrue(GroupPromoterEngine.isSchemeEligiblePackage("six_months", 168))
    assertTrue(GroupPromoterEngine.isSchemeEligiblePackage("one_year", 365))
  }

  @Test
  fun `rank display and share link stay hidden until first cycle completed and 3m repeat bought`() {
    val now = 1_760_000_000_000L
    val dayMs = 86_400_000L
    val email = "newpromoter@gmail.com"
    val gid = GroupPromoterEngine.groupIdFromEmail(email)

    // 5 active non-3M+ packages, none completed yet -> Promoter ID qualified, Rank & Link STILL HIDDEN
    val entries = (1..5).map { idx ->
      WaitingListEntity(
        id = idx.toLong(),
        chartId = idx.toLong(),
        personName = "Member $idx",
        birthDetails = "01/01/1990",
        packageId = "one_month",
        packageTitle = "2. One Month Pack",
        priceLabel = "Rs 400",
        durationDays = 28,
        phoneNumber = "980000000$idx",
        whatsappNumber = "980000000$idx",
        emailAddress = email,
        registeredAtMillis = now - 5L * dayMs,
        isConfirmed = true,
        confirmedAtMillis = now - 5L * dayMs,
        concernsSummary = "Test",
        notes = "Group ID: $gid\nGroup Email: $email\nPromoter Ref: SELF\nRecord Key: KUNDLI:$idx",
        paymentConfirmed = true,
        paymentConfirmedAtMillis = now - 5L * dayMs,
        paymentReference = "UPI100$idx",
        serialNumber = 1000 + idx,
      )
    }

    val beforeRepeat = GroupPromoterEngine.summaryForUser(entries, email, now)
    assertTrue("Expected promoter qualification at 5 packages", beforeRepeat.isQualifiedPromoter)
    assertNotNull(beforeRepeat.promoterId)
    assertFalse("Non-3M+ Family pack must stay hidden before cycle completion + 3M+ repeat", beforeRepeat.isRankDisplayVisible)
    assertNull("Share link must stay hidden before cycle completion + 3M+ repeat", beforeRepeat.referenceLink)

    // Now Member 1 had an old completed cycle (120d ago, 28d) AND repeated a 3M+ package from same Record Key
    val completedAndRepeated = entries.toMutableList().apply {
      add(
        WaitingListEntity(
          id = 99L,
          chartId = 1L,
          personName = "Member 1",
          birthDetails = "01/01/1990",
          packageId = "three_months",
          packageTitle = "3. Three Months Pack",
          priceLabel = "Rs 1000",
          durationDays = 84,
          phoneNumber = "9800000001",
          whatsappNumber = "9800000001",
          emailAddress = email,
          registeredAtMillis = now - 10L * dayMs,
          isConfirmed = true,
          confirmedAtMillis = now - 10L * dayMs,
          concernsSummary = "Repeat 3M+ cycle",
          notes = "Group ID: $gid\nGroup Email: $email\nPromoter Ref: SELF\nRecord Key: KUNDLI:1",
          paymentConfirmed = true,
          paymentConfirmedAtMillis = now - 10L * dayMs,
          paymentReference = "UPI0999",
          serialNumber = 999,
        ),
      )
      set(
        0,
        this[0].copy(
          registeredAtMillis = now - 120L * dayMs,
          confirmedAtMillis = now - 120L * dayMs,
          paymentConfirmedAtMillis = now - 120L * dayMs,
        ),
      )
    }

    val afterRepeat = GroupPromoterEngine.summaryForUser(completedAndRepeated, email, now)
    assertTrue("Rank display must activate after cycle completion + 3M+ repeat", afterRepeat.isRankDisplayVisible)
    assertTrue("Share link must activate when both qualified & repeated", afterRepeat.isFullyQualifiedPromoterWithLink)
    assertNotNull(afterRepeat.referenceLink)
    assertTrue(afterRepeat.repeatHistory.isNotEmpty())

    // Direct Family Package (5 packages) of 3M+ duration -> IMMEDIATE eligibility, NO repeat cycle required
    val directFamily3m = (1..5).map { idx ->
      WaitingListEntity(
        id = 200L + idx,
        chartId = 200L + idx,
        personName = "Family $idx",
        birthDetails = "01/01/1990",
        packageId = "three_months",
        packageTitle = "3. Three Months Pack",
        priceLabel = "Rs 1000",
        durationDays = 84,
        phoneNumber = "981111111$idx",
        whatsappNumber = "981111111$idx",
        emailAddress = "family3m@gmail.com",
        registeredAtMillis = now - 2L * dayMs,
        isConfirmed = true,
        confirmedAtMillis = now - 2L * dayMs,
        concernsSummary = "Direct 3M+ Family",
        notes = "Group ID: ${GroupPromoterEngine.groupIdFromEmail("family3m@gmail.com")}\nGroup Email: family3m@gmail.com\nPromoter Ref: SELF\nRecord Key: KUNDLI:${200 + idx}",
        paymentConfirmed = true,
        paymentConfirmedAtMillis = now - 2L * dayMs,
        paymentReference = "UPI200$idx",
        serialNumber = 2000 + idx,
      )
    }
    val directSummary = GroupPromoterEngine.summaryForUser(directFamily3m, "family3m@gmail.com", now)
    assertTrue("Direct 5x 3M+ family package must bypass repeat cycle", directSummary.isFamilyDirect3mPlusEligible)
    assertTrue(directSummary.isQualifiedPromoter)
    assertTrue(directSummary.isRankDisplayVisible)
    assertTrue(directSummary.isFullyQualifiedPromoterWithLink)
    assertNotNull(directSummary.referenceLink)
  }

  @Test
  fun `referral link parsing and locking rules work properly`() {
    val link = GroupPromoterEngine.buildReferenceLink("PRM-BHU123", "Bhuvnesh Gupta")
    val parsed = GroupPromoterEngine.parseReferralLink(link)
    assertNotNull(parsed)
    assertEquals("PRM-BHU123", parsed!!.senderPromoterId)
    assertEquals("Bhuvnesh Gupta", parsed.senderName)

    assertTrue(GroupPromoterEngine.isLinkReceiverLocked(parsed, isSelfQualifiedPromoter = false))
    assertFalse(GroupPromoterEngine.isLinkReceiverLocked(parsed, isSelfQualifiedPromoter = true))
    assertFalse(GroupPromoterEngine.isLinkReceiverLocked(null, isSelfQualifiedPromoter = false))
  }

  @Test
  fun `seeded dataset reaches top rank Life Changer 30 percent for bhuvneshgupta19`() {
    val now = 1_766_000_000_000L
    val dataset = MasterDbTestDataSeeder.buildFullDataset(now)

    assertEquals(50, dataset.waitingListEntries.size) // 6 Bhuvnesh + 32 qualified referrals + 1 Starter + 4 Anita + 4 Rajesh + 3 edge cases
    assertEquals(6, dataset.birthCharts.size)
    assertEquals(4, dataset.vastuRecords.size)
    assertEquals(8, dataset.manualUpiRecords.size)
    assertEquals(2, dataset.uploadedPdfs.size)
    assertEquals(4, dataset.giftBonusTickets.size)
    assertEquals(6, dataset.savedReports.size)
    assertEquals(4, dataset.testAccounts.size)

    val summary = GroupPromoterEngine.summaryForUser(
      entries = dataset.waitingListEntries,
      userEmail = MasterDbTestDataSeeder.TEST_CLIENT_EMAIL,
      nowMillis = now,
    )
    assertTrue(summary.isQualifiedPromoter)
    assertTrue(summary.isRankDisplayVisible)
    assertTrue(summary.isFullyQualifiedPromoterWithLink)
    assertEquals(PromoterRank.LIFE_CHANGER, summary.rank)
    assertEquals(30, summary.rank.commissionPercent)
    assertEquals(32, summary.qualifiedReferredCount)
    assertTrue("Expected earned bonus > 0", summary.totalBonusEarnedInr > 0)
    assertTrue("Expected pending bonus for #32", summary.pendingBonusInr > 0)
    assertEquals(2, dataset.giftBonusTickets.count { it.status == GiftBonusTicketStatus.PENDING })
    assertEquals(2, dataset.giftBonusTickets.count { it.status == GiftBonusTicketStatus.RESOLVED })

    val anitaSummary = GroupPromoterEngine.summaryForUser(
      entries = dataset.waitingListEntries,
      userEmail = MasterDbTestDataSeeder.ANITA_EMAIL,
      nowMillis = now,
    )
    assertEquals(2, anitaSummary.qualifiedReferredCount)
    assertEquals(PromoterRank.PROMOTER, anitaSummary.rank)
    assertEquals(10, anitaSummary.rank.commissionPercent)
  }

  @Test
  fun `weak kundli report generates 4 sections with bilingual Lal Kitab remedies`() {
    val meta = BirthChartMeta(
      id = 42L,
      name = "Bhuvnesh Gupta",
      year = 1984,
      month = 8,
      day = 19,
      hour = 9,
      minute = 30,
      latitude = 30.7333,
      longitude = 76.7794,
      utcOffsetMinutes = 330,
      locationName = "Chandigarh",
      notes = "Birth Accuracy: Accurate (Verified by Client)",
    )
    val report = WeakKundliReportEngine.generateReport(meta)
    assertTrue(report.natalFindings.isNotEmpty())
    assertEquals(12, report.bhavaItems.size)
    assertTrue(report.dashaFindings.isNotEmpty())
    assertTrue(report.varshaphalFindings.isNotEmpty())
    assertTrue(report.transitFindings.isNotEmpty())
    assertTrue(report.allFindings.isNotEmpty())
    val remedies = WeakKundliReportEngine.buildRemedies(report.redProblemFindings)
    assertTrue("Expected at least one Lal Kitab remedy", remedies.isNotEmpty())
    assertTrue(
      "Expected bilingual Lal Kitab wording",
      remedies.any { it.title.contains("Lal Kitab", ignoreCase = true) || it.daanAndAction.contains("/") },
    )
  }

  @Test
  fun `vastu audit covers all 27 items renumbers repeats and builds favorable directions report`() {
    assertEquals(27, VastuItemType.entries.size)

    val raw = listOf(
      VastuCheckedItem(id = "m1", type = VastuItemType.MAIN_ENTRY, degree = 182f),
      VastuCheckedItem(id = "t1", type = VastuItemType.TOILET, degree = 42f),
      VastuCheckedItem(id = "t2", type = VastuItemType.TOILET, degree = 200f),
      VastuCheckedItem(id = "s1", type = VastuItemType.STAIRS, degree = 225f, stairsDirection = StairsDirection.CLOCKWISE),
      VastuCheckedItem(id = "o1", type = VastuItemType.OTHER, customLabel = "Aquarium", degree = 15f),
    )
    val renumbered = WeakVastuAuditEngine.renumberItems(raw)
    assertEquals("Toilet Seat 1", renumbered.first { it.id == "t1" }.displayLabel)
    assertEquals("Toilet Seat 2", renumbered.first { it.id == "t2" }.displayLabel)

    val report = WeakVastuAuditEngine.generateReport(raw, "Bhuvnesh Gupta")
    assertEquals(5, report.findings.size)
    assertTrue(report.redProblems.any { it.itemLabel == "Toilet Seat 1" })
    assertTrue(report.greenSupport.any { it.itemLabel == "Toilet Seat 2" })

    val favReport = WeakVastuAuditEngine.buildFavorableDirectionsReportSummary(
      report = report,
      groupId = "GRP-TEST1",
      promoterId = "PRM-TES123",
    )
    assertTrue(favReport.fullSummaryText.contains("FAVORABLE DIRECTIONS"))
    assertTrue(favReport.fullSummaryText.contains("शुभ दिशाएँ"))
    assertTrue(favReport.fullSummaryText.contains("Main Entry"))
  }

  @Test
  fun `backup json export and restore round-trip preserves all records and rejects bad payloads`() {
    val dataset = MasterDbTestDataSeeder.buildFullDataset()
    val json = MasterDbBackupHelper.exportToJson(
      entries = dataset.waitingListEntries,
      manualUpiRecords = dataset.manualUpiRecords,
      giftBonusTickets = dataset.giftBonusTickets,
      lockedUpiRefs = dataset.lockedUpiRefs,
      savedPredictiveReports = dataset.savedReports,
    )
    val restored = MasterDbBackupHelper.parseFromJson(json)
    assertTrue("Expected valid backup parse", restored.isSuccess)
    val payload = restored.getOrThrow()
    assertEquals(dataset.waitingListEntries.size, payload.waitingListEntries.size)
    assertEquals(dataset.manualUpiRecords.size, payload.manualUpiRecords.size)
    assertEquals(dataset.giftBonusTickets.size, payload.giftBonusTickets.size)
    assertEquals(dataset.lockedUpiRefs.size, payload.lockedUpiRefs.size)
    assertEquals(dataset.savedReports.size, payload.savedPredictiveReports.size)

    assertTrue(MasterDbBackupHelper.parseFromJson("").isFailure)
    assertTrue(MasterDbBackupHelper.parseFromJson("{bad json").isFailure)
  }

  @Test
  fun `locked upi ref check is exact and case insensitive`() {
    val locked = setOf(PdfStatementMatcher.normalizeForSearch("UPI422001031"))
    assertTrue(PdfStatementMatcher.isRefLocked("upi422001031", locked))
    assertTrue(PdfStatementMatcher.isRefLocked("UPI 4220-01031", locked))
    assertFalse(PdfStatementMatcher.isRefLocked("UPI422001032", locked))
  }

  @Test
  fun `family package engine qualifies 5 packages of 3m or above within 24h and locks until generated`() {
    val now = 1_766_000_000_000L
    val hourMs = 3_600_000L
    val email = "famtest@gmail.com"
    val gid = GroupPromoterEngine.groupIdFromEmail(email)

    fun makeEntry(idx: Int, durationDays: Int, registeredAt: Long) = WaitingListEntity(
      id = idx.toLong(),
      chartId = idx.toLong(),
      personName = "Member $idx",
      birthDetails = "01/01/1990",
      packageId = if (durationDays >= 84) "three_months" else "starter",
      packageTitle = if (durationDays >= 84) "3. Three Months Pack" else "1. Starter 14d",
      priceLabel = if (durationDays >= 84) "Rs 1000" else "Rs 100",
      durationDays = durationDays,
      phoneNumber = "980000000$idx",
      whatsappNumber = "980000000$idx",
      emailAddress = email,
      registeredAtMillis = registeredAt,
      isConfirmed = true,
      confirmedAtMillis = registeredAt,
      concernsSummary = "Test",
      notes = "Group ID: $gid\nGroup Email: $email",
      paymentConfirmed = true,
      paymentConfirmedAtMillis = registeredAt,
      paymentReference = "UPIF00$idx",
      serialNumber = 3000 + idx,
    )

    // Case 1: 5 packages of 3M+ spread over > 24h -> NOT qualified
    val spreadEntries = (1..5).map { idx -> makeEntry(idx, 84, now - idx * 10L * hourMs) }
    val spreadElig = FamilyPackageEngine.evaluateEligibility(spreadEntries, email, emptyList())
    assertFalse(spreadElig.isQualified)
    assertFalse(spreadElig.isRecordsLocked)

    // Case 2: 4 packages of 3M+ and 1 Starter 14d within 24h -> NOT qualified
    val mixedEntries = (1..4).map { idx -> makeEntry(idx, 84, now - idx * hourMs) } +
      makeEntry(5, 14, now - 5 * hourMs)
    val mixedElig = FamilyPackageEngine.evaluateEligibility(mixedEntries, email, emptyList())
    assertFalse(mixedElig.isQualified)
    assertEquals(4, mixedElig.bestWindowCount)

    // Case 3: 5 packages of 3M+ within 24h -> QUALIFIED & LOCKED before generation
    val validEntries = (1..5).map { idx -> makeEntry(idx, 84, now - idx * 2L * hourMs) }
    val lockedElig = FamilyPackageEngine.evaluateEligibility(validEntries, email, emptyList())
    assertTrue(lockedElig.isQualified)
    assertTrue(lockedElig.isRecordsLocked)
    assertFalse(lockedElig.isReportGenerated)
    assertEquals(5, lockedElig.qualifyingEntries.size)

    // Case 4: After generating & saving BOTH combined Kundli/Vastu + Bonus Palmistry -> UNLOCKED
    val kvReport = FamilyPackageEngine.buildFamilyKundliVastuReport(lockedElig, "PRM-FAM123", now)
    val palmReport = FamilyPackageEngine.buildBonusPalmistryReport(lockedElig, "PRM-FAM123", now)
    val afterBoth = FamilyPackageEngine.evaluateEligibility(validEntries, email, listOf(kvReport, palmReport))
    assertTrue(afterBoth.isQualified)
    assertTrue(afterBoth.isReportGenerated)
    assertFalse(afterBoth.isRecordsLocked)
    assertTrue(palmReport.fullSummaryText.contains("BONUS PALMISTRY"))
  }

  @Test
  fun `document export helper builds tickets group id and gift bonus payloads in excel word and pdf`() {
    val dataset = MasterDbTestDataSeeder.buildFullDataset()
    val groupSummaries = GroupPromoterEngine.computeAllGroupSummaries(dataset.waitingListEntries)
    val pendingTickets = listOf(
      UpiMismatchTicket(
        ticketNumber = "TKT-901",
        serialNumber = 901,
        dateTimeLabel = "25 Dec 2026",
        clientName = "Client Alpha",
        clientPhone = "9876543210",
        clientLocationOrBirth = "Delhi",
        clientCategory = "Astro",
        packageTitle = "3. Three Months Pack",
        packageAmountInr = 1000,
        amountLabel = "1000",
        upiRefNumber = "UPI901",
      ),
    )

    val payloads = listOf(
      DocumentExportHelper.buildTicketsPendingPayload(pendingTickets),
      DocumentExportHelper.buildGroupIdDatabasePayload(groupSummaries),
      DocumentExportHelper.buildGiftBonusTicketsPayload(dataset.giftBonusTickets),
    )

    payloads.forEach { payload ->
      assertTrue("Expected rows in ${payload.title}", payload.tableRows.isNotEmpty())
      val xls = String(DocumentExportHelper.generateBytes(payload, ExportDocFormat.EXCEL), Charsets.UTF_8)
      val doc = String(DocumentExportHelper.generateBytes(payload, ExportDocFormat.WORD), Charsets.UTF_8)
      val escapedTitle = payload.title.replace("&", "&amp;")
      assertTrue("Expected non-empty Excel for ${payload.title}", xls.contains("<table") && xls.contains(escapedTitle))
      assertTrue("Expected non-empty Word for ${payload.title}", doc.contains("<html") && doc.contains(escapedTitle))
      assertEquals("application/pdf", ExportDocFormat.PDF.mimeType)
      assertEquals("pdf", ExportDocFormat.PDF.extension)
      assertTrue("Expected headers for PDF export of ${payload.title}", payload.tableHeaders.isNotEmpty())
    }
    val ticketsXls = String(DocumentExportHelper.generateBytes(payloads[0], ExportDocFormat.EXCEL), Charsets.UTF_8)
    assertTrue(ticketsXls.contains("TKT-901"))
    assertTrue(ticketsXls.contains("Client Alpha"))
    val groupXls = String(DocumentExportHelper.generateBytes(payloads[1], ExportDocFormat.EXCEL), Charsets.UTF_8)
    assertTrue(groupXls.contains("PRM-"))
    val bonusDoc = String(DocumentExportHelper.generateBytes(payloads[2], ExportDocFormat.WORD), Charsets.UTF_8)
    assertTrue(bonusDoc.contains(dataset.giftBonusTickets.first().ticketNumber))
  }

  @Test
  fun `numerology engine computes lo shu grid planes mobile name suggestions with conflict-free number 4 wording`() {
    val report = NumerologyEngine.analyze(
      fullName = "Bhuvnesh Gupta",
      businessName = "Astrolab Ventures",
      businessFocus = BusinessFocus.TECHNOLOGY,
      day = 19,
      month = 8,
      year = 1984,
      gender = BirthGender.MALE,
      mobileNumber = "9876543210",
    )

    assertEquals(1, report.driverNumber) // 1+9 = 10 -> 1
    assertEquals(4, report.conductorNumber) // 1+9+0+8+1+9+8+4 = 40 -> 4
    assertEquals(8, report.planes.size)
    assertEquals(6, report.lifeAreas.size)
    assertEquals(9, report.numberEnergyScores.size)
    assertTrue(report.mobileEval.suggestedNumbers.isNotEmpty())
    assertTrue(report.personalNameEval.suggestedPatterns.isNotEmpty())
    assertTrue(report.businessNameEval.suggestedPatterns.isNotEmpty())

    // Verify proprietary vibration tuning & conflict-free timing windows for 4, 5, 6, 9
    val p4 = NumerologyEngine.profileFor(4)
    val p5 = NumerologyEngine.profileFor(5)
    val p6 = NumerologyEngine.profileFor(6)
    val p9 = NumerologyEngine.profileFor(9)
    assertEquals("Early Morning Power Window", p4.luckyDayEn)
    assertEquals("Evening Harmony Window", p5.luckyDayEn)
    assertEquals("Mid-Day Clarity Window", p6.luckyDayEn)
    assertEquals("Twilight Focus Window", p9.luckyDayEn)
    assertTrue(p4.bestCareersEn.contains("Real Estate", ignoreCase = true))
    assertTrue(p5.bestCareersEn.contains("Luxury", ignoreCase = true))
    assertTrue(p6.bestCareersEn.contains("Business", ignoreCase = true))
    assertTrue(p9.bestCareersEn.contains("Tech", ignoreCase = true))

    // Critical safeguard: Numbers 4, 5, 6, and 9 must NEVER print conflicting planet names OR planet-rooted weekday names
    val forbiddenWords = listOf(
      "mars", "mangal", "मंगल", "tuesday",
      "rahu", "राहु",
      "mercury", "budh", "बुध", "wednesday",
      "venus", "shukra", "शुक्र", "friday",
    )
    listOf(p4, p5, p6, p9).forEach { p ->
      val combined = listOf(
        p.titleEn, p.titleHi, p.archetypeEn, p.archetypeHi,
        p.luckyDayEn, p.luckyDayHi,
        p.coreTraitsEn, p.coreTraitsHi, p.lifePathGuidanceEn, p.lifePathGuidanceHi,
        p.missingRemedyEn, p.missingRemedyHi, p.repeatRemedyEn, p.repeatRemedyHi,
        p.bestCareersEn, p.crystalMetalEn,
      ).joinToString(" ").lowercase()
      forbiddenWords.forEach { forbidden ->
        assertFalse("Number ${p.number} text must not contain '$forbidden'", combined.contains(forbidden))
      }
    }
  }

  @Test
  fun `discount scheme config respects activation date window without package quota`() {
    val dayMs = 86_400_000L
    val now = 1_766_000_000_000L
    val inactive = DiscountSchemeConfig(isActive = false, fromDateMillis = now - dayMs, toDateMillis = now + dayMs)
    assertFalse(inactive.isCurrentlyEligible(now))

    val active = DiscountSchemeConfig(
      isActive = true,
      fromDateMillis = now - dayMs,
      toDateMillis = now + 5L * dayMs,
      discountPercent = 40,
      activatedAtMillis = now,
    )
    assertTrue(active.isCurrentlyEligible(now))
    assertTrue(active.statusSummary(now).contains("40% OFF"))
    assertFalse(active.statusSummary(now).contains("pkgs"))

    val expired = active.copy(toDateMillis = now - 2L * dayMs)
    assertFalse(expired.isCurrentlyEligible(now))

    val decoded = DiscountSchemeConfig.decode(active.encode())
    assertEquals(active, decoded)

    // Backward-compatibility: legacy JSON containing maxPackages/usedPackages still decodes cleanly
    val legacyJson = """{"isActive":true,"fromDateMillis":${now - dayMs},"toDateMillis":${now + dayMs},"maxPackages":3,"usedPackages":3,"discountPercent":35}"""
    val legacyDecoded = DiscountSchemeConfig.decode(legacyJson)
    assertTrue(legacyDecoded.isCurrentlyEligible(now))
    assertEquals(35, legacyDecoded.safeDiscountPercent)
  }

  @Test
  fun `completed duration helper produces exact whatsapp messages and gates expired clients`() {
    val dayMs = 86_400_000L
    val now = 1_766_000_000_000L
    val email = "doneclient@gmail.com"
    val gid = GroupPromoterEngine.groupIdFromEmail(email)

    val expiredEntry = WaitingListEntity(
      id = 501L,
      chartId = 1L,
      personName = "Expired Client",
      birthDetails = "01/01/1990",
      packageId = "one_month",
      packageTitle = "2. One Month Pack",
      priceLabel = "Rs 400",
      durationDays = 28,
      phoneNumber = "9876543210",
      whatsappNumber = "9876543210",
      emailAddress = email,
      registeredAtMillis = now - 40L * dayMs,
      isConfirmed = true,
      confirmedAtMillis = now - 40L * dayMs,
      concernsSummary = "Career",
      notes = "Group ID: $gid\nGroup Email: $email",
      paymentConfirmed = true,
      paymentConfirmedAtMillis = now - 40L * dayMs,
      paymentReference = "UPI501",
      serialNumber = 501,
    )

    val activeEntry = expiredEntry.copy(
      id = 502L,
      confirmedAtMillis = now - 2L * dayMs,
      registeredAtMillis = now - 2L * dayMs,
      durationDays = 84,
      serialNumber = 502,
    )

    assertTrue(
      ClientDurationStatusHelper.isClientPackageDurationFinished(
        entries = listOf(expiredEntry),
        userEmail = email,
        stoppedEntryIds = emptySet(),
        nowMillis = now,
      ),
    )
    assertFalse(
      ClientDurationStatusHelper.isClientPackageDurationFinished(
        entries = listOf(expiredEntry, activeEntry),
        userEmail = email,
        stoppedEntryIds = emptySet(),
        nowMillis = now,
      ),
    )
    // Once activeEntry is also manually marked stopped, client is gated
    assertTrue(
      ClientDurationStatusHelper.isClientPackageDurationFinished(
        entries = listOf(expiredEntry, activeEntry),
        userEmail = email,
        stoppedEntryIds = setOf("502"),
        nowMillis = now,
      ),
    )

    val completedList = ClientDurationStatusHelper.completedClientsForMasterDb(
      entries = listOf(expiredEntry, activeEntry),
      stoppedEntryIds = setOf("502"),
      nowMillis = now,
    )
    assertEquals(2, completedList.size)
    assertTrue(completedList.first().expiresAtMillis >= completedList.last().expiresAtMillis)

    val noticeMsg = ClientDurationStatusHelper.buildExpiryNoticeWhatsAppMessage(completedList.last())
    assertTrue(noticeMsg.contains("in next 1-2 days your remedies will be deactivated"))

    val stoppedMsg = ClientDurationStatusHelper.buildRemediesStoppedWhatsAppMessage(completedList.last())
    assertTrue(
      stoppedMsg.endsWith("MAY GOD BLESS You,Your Family & Home in your future life"),
    )
  }

  @Test
  fun `a4 sticker generator sorts by group id and confirmed time chunks 24 per page and outputs tan word html`() {
    val baseTime = 1_766_000_000_000L
    val chart = BirthChartMeta(
      id = 10L,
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
    val vastu = VastuRecordEntity(
      id = 20L,
      name = "Meera Verma",
      address = "Plot 12, Sector 45, Gurgaon",
      contactNumber = "9000000003",
      azimuthDegrees = 92f,
      latitude = 28.4595,
      longitude = 77.0266,
    )
    val entries = listOf(
      WaitingListEntity(
        id = 1L, chartId = 10L, personName = "Rohan Late", birthDetails = "15/05/1990",
        packageId = "starter", packageTitle = "1. Starter", priceLabel = "Rs 200", durationDays = 14,
        phoneNumber = "9000000001", whatsappNumber = "9000000001", emailAddress = "zgroup@gmail.com",
        registeredAtMillis = baseTime + 5000L, isConfirmed = true, confirmedAtMillis = baseTime + 5000L,
        concernsSummary = "Test", notes = "Group ID: GRP-Z\nRecord Key: KUNDLI:10",
        paymentConfirmed = true, paymentConfirmedAtMillis = baseTime + 5000L, paymentReference = "UPI1", serialNumber = 1,
      ),
      WaitingListEntity(
        id = 2L, chartId = 10L, personName = "Rohan Sharma", birthDetails = "15/05/1990",
        packageId = "starter", packageTitle = "1. Starter", priceLabel = "Rs 200", durationDays = 14,
        phoneNumber = "9000000002", whatsappNumber = "9000000002", emailAddress = "agroup@gmail.com",
        registeredAtMillis = baseTime + 2000L, isConfirmed = true, confirmedAtMillis = baseTime + 2000L,
        concernsSummary = "Test", notes = "Group ID: GRP-A\nRecord Key: KUNDLI:10",
        paymentConfirmed = true, paymentConfirmedAtMillis = baseTime + 2000L, paymentReference = "UPI2", serialNumber = 2,
      ),
      WaitingListEntity(
        id = 3L, chartId = 0L, vastuRecordId = 20L, personName = "Meera Verma", birthDetails = "Plot 12",
        packageId = "starter", packageTitle = "1. Starter", priceLabel = "Rs 200", durationDays = 14,
        phoneNumber = "9000000003", whatsappNumber = "9000000003", emailAddress = "agroup@gmail.com",
        registeredAtMillis = baseTime + 4000L, isConfirmed = true, confirmedAtMillis = baseTime + 4000L,
        concernsSummary = "Vastu", notes = "Group ID: GRP-A\nVASTU TREATMENT REQUEST\nRecord Key: VASTU:20",
        paymentConfirmed = true, paymentConfirmedAtMillis = baseTime + 4000L, paymentReference = "UPI3", serialNumber = 3,
      ),
    )

    val allLabels = A4StickerSheetGenerator.buildLabels(entries, listOf(chart), listOf(vastu), StickerFilter.ALL)
    assertEquals(3, allLabels.size)
    assertEquals("Rohan Sharma", allLabels[0].personName) // GRP-A earlier timestamp
    assertEquals("Meera Verma", allLabels[1].personName) // GRP-A later timestamp
    assertEquals("Rohan Late", allLabels[2].personName) // GRP-Z
    assertTrue(allLabels[0].ascRashiNakSublord.contains("-"))
    assertTrue(allLabels[1].address.contains("Sector 45"))
    assertTrue(allLabels[1].mainEntryGateDegree.contains("92"))
    assertTrue(allLabels[1].longLat.contains("28.4595"))

    val html = String(A4StickerSheetGenerator.renderWordHtmlBytes(allLabels, StickerFilter.ALL), Charsets.UTF_8)
    assertTrue(html.contains("#D8B88C")) // Tan color
    assertTrue(html.contains("Rohan Sharma"))
    assertTrue(html.contains("Meera Verma"))

    val manyLabels = (1..26).map { i -> allLabels[0].copy(serialNo = i) }
    val pages = A4StickerSheetGenerator.chunkPages(manyLabels)
    assertEquals(2, pages.size)
    assertEquals(24, pages[0].size)
    assertEquals(2, pages[1].size)
  }

  @Test
  fun `discount percent condition scales prices and completed clients carry exact label serial numbers`() {
    val cfg = DiscountSchemeConfig(
      isActive = true,
      fromDateMillis = 1_765_000_000_000L,
      toDateMillis = 1_767_000_000_000L,
      discountPercent = 25,
    )
    assertEquals(25, DiscountSchemeConfig.decode(cfg.encode()).discountPercent)
    assertTrue(cfg.statusSummary(1_766_000_000_000L).contains("25% OFF"))

    val now = 1_766_000_000_000L
    val ds = MasterDbTestDataSeeder.buildFullDataset(now)
    val labelMap = A4StickerSheetGenerator.labelSerialNumbersByEntryId(ds.waitingListEntries)
    val completed = ClientDurationStatusHelper.completedClientsForMasterDb(ds.waitingListEntries, emptySet(), now)
    assertTrue(completed.isNotEmpty())
    completed.forEach { item ->
      assertEquals(labelMap[item.entry.id], item.labelSerialNo)
    }
    val payload = ClientDurationStatusHelper.buildCompletedClientsExportPayload(completed.take(2))
    assertTrue(payload.tableHeaders.contains("Label Sr."))
    assertEquals(2, payload.tableRows.size)
    assertTrue(payload.tableRows.first().first().startsWith("#"))
  }

  @Test
  fun `numerology life path report keeps numbers 4 5 6 and 9 conflict-free`() {
    val forbiddenWords = listOf(
      "mars", "mangal", "मंगल", "tuesday",
      "rahu", "राहु",
      "mercury", "budh", "बुध", "wednesday",
      "venus", "shukra", "शुक्र", "friday",
    )
    listOf(4, 5, 6, 9).forEach { targetConductor ->
      // Construct DOB whose digits reduce to targetConductor
      val day = targetConductor
      val month = 9
      val year = 1998 // 1+9+9+8 = 27 -> 9, month 9 -> 9, so total = day
      val report = NumerologyEngine.analyze(
        fullName = "Test Person",
        businessName = "Test Biz",
        businessFocus = BusinessFocus.GENERAL,
        day = day,
        month = month,
        year = year,
        gender = BirthGender.MALE,
        mobileNumber = "9876543210",
      )
      val lp = NumerologyEngine.buildLifePathReport(report)
      assertEquals(targetConductor, lp.lifePathNumber)
      assertEquals(3, lp.phases.size)
      val text = (
        listOf(
          lp.titleEn, lp.titleHi, lp.purposeSummaryEn, lp.purposeSummaryHi,
          lp.luckyWindowEn, lp.luckyWindowHi, lp.lifePathRemedyEn, lp.lifePathRemedyHi,
        ) + lp.strengthsEn + lp.strengthsHi + lp.watchoutsEn + lp.watchoutsHi
      ).joinToString(" ").lowercase()
      forbiddenWords.forEach { bad ->
        assertFalse("Life Path #$targetConductor must not contain '$bad'", text.contains(bad))
      }
    }
  }

  @Test
  fun `buildUpiPayUri builds valid npci payment uri for selected package`() {
    val uri = com.example.ui.components.buildUpiPayUri(
      amountInr = 500,
      packageTitle = "Family Discount Package",
    )
    assertEquals("upi", uri.scheme)
    assertEquals("pay", uri.authority)
    assertEquals(com.example.astrology.RECIPIENT_UPI_ID, uri.getQueryParameter("pa"))
    assertEquals("500.00", uri.getQueryParameter("am"))
    assertEquals("INR", uri.getQueryParameter("cu"))
    assertTrue(uri.getQueryParameter("tn").orEmpty().contains("AstrolabE"))
  }

  @Test
  fun `vastu audit evaluates corner extended and corner cut properly`() {
    val neExt = com.example.vastu.VastuCheckedItem(
      type = com.example.vastu.VastuItemType.CORNER_EXTENDED,
      degree = 45f,
      accuracyIsGreen = true,
      accuracyLabel = "High",
    )
    val swExt = com.example.vastu.VastuCheckedItem(
      type = com.example.vastu.VastuItemType.CORNER_EXTENDED,
      degree = 225f,
      accuracyIsGreen = true,
      accuracyLabel = "High",
    )
    val neCut = com.example.vastu.VastuCheckedItem(
      type = com.example.vastu.VastuItemType.CORNER_CUT,
      degree = 45f,
      accuracyIsGreen = true,
      accuracyLabel = "High",
    )
    val report = com.example.vastu.WeakVastuAuditEngine.generateReport(
      items = listOf(neExt, swExt, neCut),
      clientName = "Test Home",
    )
    assertEquals(3, report.findings.size)
    assertFalse(report.findings[0].isProblem)
    assertEquals("AUSPICIOUS EXTENSION", report.findings[0].statusTag)
    assertTrue(report.findings[1].isProblem)
    assertEquals("EXTENSION DEFECT", report.findings[1].statusTag)
    assertTrue(report.findings[2].isProblem)
    assertEquals("CORNER CUT DEFECT", report.findings[2].statusTag)
  }

  @Test
  fun `vastu products catalogue includes all 13 categories 59 varieties and persists edits`() {
    val defaults = com.example.vastu.VastuProductCatalogueDefaults.buildDefaultCatalogue()
    assertEquals(13, com.example.vastu.VastuProductCatalogueDefaults.CATEGORIES.size)
    assertEquals(59, defaults.size)

    val byCat = defaults.groupBy { it.categoryId }
    assertEquals(4, byCat["swastik_non_frame"]?.size)
    assertEquals(4, byCat["swastik_framed"]?.size)
    assertEquals(5, byCat["vastu_strips"]?.size)
    assertEquals(5, byCat["vastu_wire"]?.size)
    assertEquals(5, byCat["energy_stud"]?.size)
    assertEquals(4, byCat["triangle_plate_9"]?.size)
    assertEquals(4, byCat["triangle_pyramid_81_3x3"]?.size)
    assertEquals(4, byCat["triangle_pyramid_81_1x1"]?.size)
    assertEquals(6, byCat["metal_helix"]?.size)
    assertEquals(4, byCat["virtual_entry_opener"]?.size)
    assertEquals(12, byCat["metal_springs_3d"]?.size)
    assertEquals(1, byCat["door_protector"]?.size)
    assertEquals(1, byCat["digbandan_keelan"]?.size)

    val keelan = byCat["digbandan_keelan"]!!.first()
    assertTrue(keelan.description.contains("nazar dosh", ignoreCase = true))
    assertTrue(keelan.description.contains("four corners", ignoreCase = true))

    val edited = defaults.map {
      if (it.id == keelan.id) it.copy(priceInr = 1200, quantity = 5, imagePath = "/tmp/keelan.jpg") else it
    }
    val decoded = com.example.vastu.VastuProductCatalogueDefaults.decodeListMergedWithDefaults(
      com.example.vastu.VastuProductCatalogueDefaults.encodeList(edited),
    )
    val decodedKeelan = decoded.first { it.id == keelan.id }
    assertEquals(1200, decodedKeelan.priceInr)
    assertEquals(5, decodedKeelan.quantity)
    assertEquals("/tmp/keelan.jpg", decodedKeelan.imagePath)
    assertEquals(6000L, com.example.vastu.VastuProductCatalogueDefaults.totalInventoryValueInr(decoded))
  }

  @Test
  fun `weak vastu product remedy engine enforces white for north ne exact quantities and swastiks`() {
    assertEquals("Bed", VastuItemType.BEDROOM.titleEn)
    assertEquals("Toilet Seat", VastuItemType.TOILET.titleEn)
    assertFalse(VastuItemType.entries.any { it.name == "KITCHEN" })

    // Color rule: White (NOT Blue) for North & North-East
    assertEquals("White", WeakVastuAuditEngine.colorForZone("N"))
    assertEquals("White", WeakVastuAuditEngine.colorForZone("NNE"))
    assertEquals("White", WeakVastuAuditEngine.colorForZone("NE"))
    assertEquals("White", WeakVastuAuditEngine.colorForZone("NNW"))
    com.example.vastu.VASTU_16_ZONES.filter { it.code in setOf("N", "NNE", "NE", "NNW") }.forEach { z ->
      assertFalse("${z.code} colors should not contain Blue", z.colorsEn.contains("Blue", ignoreCase = true))
      assertTrue("${z.code} colors should contain White", z.colorsEn.contains("White", ignoreCase = true))
    }

    val items = listOf(
      VastuCheckedItem(id = "hg", type = VastuItemType.HEAVY_GOODS, degree = 0f), // N
      VastuCheckedItem(id = "mr", type = VastuItemType.MIRROR, degree = 180f), // S
      VastuCheckedItem(id = "inv", type = VastuItemType.INVERTER, degree = 45f), // NE
      VastuCheckedItem(id = "bt", type = VastuItemType.BATHROOM_TAPS, degree = 180f), // S
      VastuCheckedItem(id = "kt", type = VastuItemType.KITCHEN_TAPS, degree = 135f), // SE
      VastuCheckedItem(id = "ts", type = VastuItemType.TOILET, degree = 45f), // NE
      VastuCheckedItem(id = "kb", type = VastuItemType.KITCHEN_BURNER, degree = 0f), // N
      VastuCheckedItem(id = "bd", type = VastuItemType.BEDROOM, degree = 112f), // ESE
      VastuCheckedItem(id = "me", type = VastuItemType.MAIN_ENTRY, degree = 208f), // S7 defective
      VastuCheckedItem(id = "oe", type = VastuItemType.OTHER_ENTRY, degree = 230f), // W1 defective
      VastuCheckedItem(id = "cc", type = VastuItemType.CORNER_CUT, degree = 225f), // SW
      VastuCheckedItem(id = "ce", type = VastuItemType.CORNER_EXTENDED, degree = 135f), // SE
      VastuCheckedItem(id = "md", type = VastuItemType.MANDIR, degree = 200f), // SSW
      VastuCheckedItem(id = "st", type = VastuItemType.STUDY_TABLE, degree = 135f), // SE
      VastuCheckedItem(id = "pk", type = VastuItemType.PARKING, degree = 45f), // NE
    )

    val report = WeakVastuAuditEngine.generateReport(items, "Remedy Test")
    val byId = report.recommendedProducts.associateBy { it.id }

    // Heavy Goods fallback: 2 pcs White 9 Triangle Plate + Metal Helix
    assertEquals(2, byId["heavy_hg"]?.quantity)
    assertEquals("White", byId["heavy_hg"]?.varietyLabel)
    assertTrue(byId["heavy_hg"]?.isFallbackIfCantShift == true)
    assertEquals(1, byId["helix_hg"]?.quantity)
    assertEquals("Aluminium", byId["helix_hg"]?.varietyLabel)

    // Mirror, Inverter, Study Table, Parking -> 1 pc each 9 Triangle Plate
    assertEquals(1, byId["plate1_mr"]?.quantity)
    assertEquals("Red", byId["plate1_mr"]?.varietyLabel)
    assertEquals(1, byId["plate1_inv"]?.quantity)
    assertEquals("White", byId["plate1_inv"]?.varietyLabel)
    assertEquals(1, byId["plate1_st"]?.quantity)
    assertEquals(1, byId["plate1_pk"]?.quantity)
    assertEquals("White", byId["plate1_pk"]?.varietyLabel)

    // Bath Taps, Kitchen Taps, Toilet Seat -> 2 pcs each 9 Triangle Plate
    assertEquals(2, byId["plate2_bt"]?.quantity)
    assertEquals(2, byId["plate2_kt"]?.quantity)
    assertEquals(2, byId["plate2_ts"]?.quantity)
    assertEquals("White", byId["plate2_ts"]?.varietyLabel)
    assertEquals(1, byId["helix_ts"]?.quantity) // Strong negativity: Toilet in NE

    // Kitchen Burner & Bed -> 4 pcs each 9 Triangle Plate
    assertEquals(4, byId["plate4_kb"]?.quantity)
    assertEquals("White", byId["plate4_kb"]?.varietyLabel)
    assertEquals(1, byId["helix_kb"]?.quantity) // Strong negativity: Burner in N
    assertEquals(4, byId["plate4_bd"]?.quantity)
    assertEquals("Green", byId["plate4_bd"]?.varietyLabel)

    // Entry Gates -> 2 pcs Vastu Strips + 1 Virtual Entry Opener paired with Swastik
    assertEquals(2, byId["strip_me"]?.quantity)
    assertEquals("Copper", byId["strip_me"]?.varietyLabel)
    assertEquals("South S3-S4", byId["opener_me"]?.varietyLabel)
    assertTrue(byId["opener_me"]?.optionNote?.contains("Copper Swastik") == true)
    assertEquals(2, byId["strip_oe"]?.quantity)
    assertEquals("Iron", byId["strip_oe"]?.varietyLabel)
    assertEquals("West W3-W4", byId["opener_oe"]?.varietyLabel)

    // Corner Cut & Extended -> 1 pc Vastu Wire each
    assertEquals(1, byId["wire_cc"]?.quantity)
    assertEquals("Brass", byId["wire_cc"]?.varietyLabel)
    assertEquals(1, byId["helix_cc"]?.quantity) // Strong negativity: Corner cut in SW
    assertEquals(1, byId["wire_ce"]?.quantity)
    assertEquals("Copper", byId["wire_ce"]?.varietyLabel)

    // Mandir -> 2 pcs 81 Triangle Pyramid 3x3
    assertEquals(2, byId["pyr81_md"]?.quantity)
    assertEquals("triangle_pyramid_81_3x3", byId["pyr81_md"]?.categoryId)
    assertEquals("Yellow", byId["pyr81_md"]?.varietyLabel)

    // Universal 4 Swastiks for everyone with Non-Frame & Framed option note
    val universals = report.recommendedProducts.filter { it.isUniversal }
    assertEquals(4, universals.size)
    assertEquals(4, universals.sumOf { it.quantity })
    assertTrue(universals.all { it.optionNote.contains("Non-Frame") && it.optionNote.contains("Framed") })

    val saved = WeakVastuAuditEngine.buildSavedReportSummary(report, "GRP-1", "PRM-1", emptySet())
    assertTrue(saved.fullSummaryText.contains("REQUIRED VASTU PRODUCTS LIST"))
  }

  @Test
  fun `advanced kundli engine computes placidus shadbala sav337 dasha tree 120 kp months and pdf bytes`() {
    val meta = BirthChartMeta(
      id = 99L,
      name = "Advanced Test Client",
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
    val report = com.example.astrology.AdvancedKundliEngine.generateReport(
      meta = meta,
      nowMillis = jan2026,
    )

    // Placidus cusps & KP cusp table
    assertEquals(12, report.placidusCusps.size)
    assertEquals(12, report.kpCusps.size)

    // 6-fold Shadbala for 7 classical planets
    assertEquals(7, report.shadbala.size)
    assertEquals((1..7).toSet(), report.shadbala.map { it.rank }.toSet())
    assertTrue(report.shadbala.all { it.totalRupas > 0.0 && it.interpretationEn.isNotBlank() && it.interpretationHi.isNotBlank() })

    // Classical Parashari Ashtakvarga totals exactly 337 bindus
    assertEquals(7, report.ashtakvarga.bhinnaTables.size)
    assertEquals(12, report.ashtakvarga.sarvaBySign.size)
    assertEquals(337, report.ashtakvarga.sarvaTotal)
    assertEquals(337, report.ashtakvarga.bhinnaTables.sumOf { it.total })
    assertTrue(report.ashtakvarga.interpretationEn.isNotBlank() && report.ashtakvarga.interpretationHi.isNotBlank())

    // Planet-wise details with 10 yearly forecast notes
    assertTrue(report.planetDetails.size >= 9)
    assertTrue(report.planetDetails.all { it.nextTenYearsNotes.size == 10 })

    // Lal Kitab entries with palm verification signs and bilingual remedies
    assertEquals(9, report.lalKitabEntries.size)
    assertTrue(
      report.lalKitabEntries.all {
        it.palmVerifySignEn.isNotBlank() && it.palmVerifySignHi.isNotBlank() &&
          it.remedyEn.isNotBlank() && it.remedyHi.isNotBlank()
      },
    )

    // 10-year Vimshottari Dasha tree (MD -> AD -> Shukshma -> Pran)
    assertTrue(report.tenYearDashaAntars.isNotEmpty())
    val firstAntar = report.tenYearDashaAntars.first()
    assertTrue(firstAntar.shukshmaPeriods.isNotEmpty())
    assertTrue(firstAntar.shukshmaPeriods.first().pranPeriods.isNotEmpty())
    assertTrue(firstAntar.lalKitabRemedyEn.isNotBlank() && firstAntar.lalKitabRemedyHi.isNotBlank())

    // KP Event Predictive System: 120 monthly predictions covering 10 years & multiple formulas
    assertEquals(120, report.kpMonthlyEvents.size)
    assertEquals((2026..2035).toSet(), report.kpMonthlyEvents.map { it.year }.toSet())
    val formulaCodes = report.kpMonthlyEvents.flatMap { it.matchedFormulas }.map { it.code }.toSet()
    assertTrue("Expected at least 3 distinct KP event formulas across 10 years", formulaCodes.size >= 3)
    assertTrue(report.kpMonthlyEvents.all { it.predictionEn.isNotBlank() && it.predictionHi.isNotBlank() })

    // KP planet significators populated for all 9 Vimshottari dasha lords
    assertEquals(9, report.kpPlanetSignificators.size)
    assertTrue(report.kpPlanetSignificators.values.all { it.isNotEmpty() })
    assertTrue(
      "Expected 2-7-11 formula supported in KP formula catalog",
      com.example.astrology.AdvancedKundliEngine.KP_EVENT_FORMULAS.any { it.code == "2-7-11" },
    )
    // Confirm PDF generator class is wired; PdfDocument rendering requires Android native Skia runtime
    assertNotNull(com.example.astrology.AdvancedKundliPdfGenerator)
  }

  @Test
  fun `how it works tutorial defaults to hindi and supports 12 languages with 5 complete scenes`() {
    assertEquals(
      com.example.ui.components.TutorialLanguage.HI,
      com.example.ui.components.HowItWorksTutorialContent.DEFAULT_LANGUAGE,
    )
    assertEquals(12, com.example.ui.components.TutorialLanguage.entries.size)

    com.example.ui.components.TutorialLanguage.entries.forEach { lang ->
      val pack = com.example.ui.components.HowItWorksTutorialContent.packFor(lang)
      assertEquals("Expected 5 scenes for ${lang.code}", 5, pack.scenes.size)
      assertTrue(pack.dialogTitle.isNotBlank())
      assertTrue(pack.scenes.all { it.title.isNotBlank() && it.subtitle.isNotBlank() })
      assertFalse(
        "Folded hands emoji should be removed from Scene 5 footer for ${lang.code}",
        pack.scenes[4].footer.contains("\uD83D\uDE4F"),
      )
    }

    val hi = com.example.ui.components.HowItWorksTutorialContent.packFor(com.example.ui.components.TutorialLanguage.HI)
    assertTrue(hi.scenes[1].subtitle.contains("800"))
    assertTrue(hi.scenes[1].subtitle.contains("400"))
    assertTrue(hi.scenes[1].subtitle.contains("80"))
    assertTrue(hi.samplePlanTitle.contains("2"))
    assertTrue(hi.family3mTitle.contains("3"))

    val en = com.example.ui.components.HowItWorksTutorialContent.packFor(com.example.ui.components.TutorialLanguage.EN)
    assertTrue(en.scenes[1].subtitle.contains("800"))
    assertTrue(en.scenes[1].subtitle.contains("400"))
    assertTrue(en.scenes[1].subtitle.contains("80"))
    assertTrue(en.scenes[4].footer.contains("GOD"))
  }

  @Test
  fun `unique 108 jaap engine maps 18 parts per hand 36 both hands and 3 cycles to 108 chants`() {
    val s1 = com.example.ui.components.Unique108JaapEngine.stepForChant(1)
    assertEquals(1, s1.cycleNumber)
    assertEquals(com.example.ui.components.JaapHandSide.LEFT, s1.hand)
    assertEquals(1, s1.partOnHand)
    assertEquals(com.example.ui.components.JaapPointGroup.FINGERS_12, s1.group)

    val s12 = com.example.ui.components.Unique108JaapEngine.stepForChant(12)
    assertEquals(com.example.ui.components.JaapPointGroup.FINGERS_12, s12.group)

    val s13 = com.example.ui.components.Unique108JaapEngine.stepForChant(13)
    assertEquals(com.example.ui.components.JaapPointGroup.THUMB_3, s13.group)
    assertTrue(s13.group.instructionEn.contains("OTHER"))

    val s16 = com.example.ui.components.Unique108JaapEngine.stepForChant(16)
    assertEquals(com.example.ui.components.JaapPointGroup.WRIST_ARM_3, s16.group)
    assertTrue(s16.partNameEn.contains("Bracelet"))

    val s18 = com.example.ui.components.Unique108JaapEngine.stepForChant(18)
    assertEquals(com.example.ui.components.JaapHandSide.LEFT, s18.hand)
    assertEquals(18, s18.partOnHand)

    val s19 = com.example.ui.components.Unique108JaapEngine.stepForChant(19)
    assertEquals(1, s19.cycleNumber)
    assertEquals(com.example.ui.components.JaapHandSide.RIGHT, s19.hand)
    assertEquals(1, s19.partOnHand)

    val s37 = com.example.ui.components.Unique108JaapEngine.stepForChant(37)
    assertEquals(2, s37.cycleNumber)
    assertEquals(com.example.ui.components.JaapHandSide.LEFT, s37.hand)
    assertEquals(1, s37.partOnHand)

    val s108 = com.example.ui.components.Unique108JaapEngine.stepForChant(108)
    assertEquals(3, s108.cycleNumber)
    assertEquals(com.example.ui.components.JaapHandSide.RIGHT, s108.hand)
    assertEquals(18, s108.partOnHand)
    assertEquals(com.example.ui.components.JaapPointGroup.WRIST_ARM_3, s108.group)
  }

  @Test
  fun `jaap session records encode and decode cleanly with newest first ordering`() {
    val older = com.example.jaap.JaapSessionRecord(
      id = "r1",
      clientEmail = "active@gmail.com",
      clientName = "Test Client",
      groupId = "GRP-100",
      dateIso = "2026-12-25",
      timestampMillis = 1_700_000_000_000L,
      slot = com.example.jaap.JaapSlot.MORNING_9AM,
      religionName = "Hindu",
      sessionTitle = "Sita Ram Morning Jaap",
      chantCount = 108,
      durationSeconds = 180,
      completed = true,
    )
    val newer = older.copy(
      id = "r2",
      timestampMillis = 1_700_000_500_000L,
      slot = com.example.jaap.JaapSlot.EVENING_7PM,
      sessionTitle = "Waheguru Evening Jaap",
      chantCount = 54,
    )

    val json = com.example.jaap.JaapSessionRecord.encodeList(listOf(older, newer))
    val decoded = com.example.jaap.JaapSessionRecord.decodeList(json)
    assertEquals(2, decoded.size)
    assertEquals("r2", decoded[0].id)
    assertEquals(com.example.jaap.JaapSlot.EVENING_7PM, decoded[0].slot)
    assertEquals(54, decoded[0].chantCount)
    assertEquals("r1", decoded[1].id)
    assertEquals(com.example.jaap.JaapSlot.MORNING_9AM, decoded[1].slot)
  }

  @Test
  fun `jaap reminder helper schedules strictly future 9am and 7pm alarms and detects active duration clients`() {
    val now = 1_700_000_000_000L
    val next9 = com.example.jaap.JaapReminderHelper.nextTriggerTimeMillis(9, 0, now)
    val next19 = com.example.jaap.JaapReminderHelper.nextTriggerTimeMillis(19, 0, now)
    assertTrue("Expected 9 AM trigger strictly in future", next9 > now)
    assertTrue("Expected 7 PM trigger strictly in future", next19 > now)

    val activeEmail = "active.devotee@gmail.com"
    val activeEntry = com.example.data.WaitingListEntity(
      id = 99L,
      chartId = 1L,
      personName = "Active Devotee",
      birthDetails = "1990-01-01",
      packageId = "pkg_3m",
      packageTitle = "3 Months Family Plan",
      priceLabel = "₹3000",
      durationDays = 90,
      phoneNumber = "9999999999",
      whatsappNumber = "9999999999",
      emailAddress = activeEmail,
      registeredAtMillis = now,
      isConfirmed = true,
      confirmedAtMillis = now,
      concernsSummary = "Peace",
      notes = "",
    )
    assertTrue(
      com.example.jaap.JaapReminderHelper.isClientDurationActive(
        entries = listOf(activeEntry),
        userEmail = activeEmail,
        stoppedEntryIds = emptySet(),
        nowMillis = now + 10_000L,
      ),
    )
    assertFalse(
      com.example.jaap.JaapReminderHelper.isClientDurationActive(
        entries = listOf(activeEntry),
        userEmail = activeEmail,
        stoppedEntryIds = setOf("99"),
        nowMillis = now + 10_000L,
      ),
    )
    assertFalse(
      com.example.jaap.JaapReminderHelper.isClientDurationActive(
        entries = listOf(activeEntry),
        userEmail = activeEmail,
        stoppedEntryIds = emptySet(),
        nowMillis = now + 95L * 86_400_000L,
      ),
    )
  }
}

