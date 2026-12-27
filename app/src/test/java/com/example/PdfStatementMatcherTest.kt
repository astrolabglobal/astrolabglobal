package com.example

import com.example.astrology.PaymentMatchSource
import com.example.astrology.PdfMatchResult
import com.example.astrology.PdfStatementMatcher
import com.example.data.WaitingListEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.Deflater

class PdfStatementMatcherTest {

  private fun compressFlate(text: String): ByteArray {
    val deflater = Deflater()
    deflater.setInput(text.toByteArray(Charsets.ISO_8859_1))
    deflater.finish()
    val bos = ByteArrayOutputStream()
    val buf = ByteArray(1024)
    while (!deflater.finished()) {
      val n = deflater.deflate(buf)
      bos.write(buf, 0, n)
    }
    deflater.end()
    return bos.toByteArray()
  }

  private fun buildMinimalPdf(contentOperatorText: String): ByteArray {
    val compressed = compressFlate(contentOperatorText)
    val bos = ByteArrayOutputStream()
    bos.write("%PDF-1.4\n1 0 obj\n<< /Filter /FlateDecode >>\nstream\n".toByteArray(Charsets.ISO_8859_1))
    bos.write(compressed)
    bos.write("\nendstream\nendobj\n%%EOF".toByteArray(Charsets.ISO_8859_1))
    return bos.toByteArray()
  }

  @Test
  fun extractsRawTokenFromStoredPaymentReference() {
    assertEquals("435612345678", PdfStatementMatcher.extractReferenceToken("Ref: 435612345678"))
    assertEquals("TXN998877", PdfStatementMatcher.extractReferenceToken("GPay Txn: TXN998877 · From: a@okaxis"))
    assertEquals("UTR554433", PdfStatementMatcher.extractReferenceToken("UTR554433"))
  }

  @Test
  fun matchesSavedStarterPackReferenceInsideCompressedPdf() {
    val pdfBytes = buildMinimalPdf("BT (UPI Payment Rs 200 Ref 435612345678 to 888healthcaresystems@okicici) Tj ET")

    val matchedEntry = WaitingListEntity(
      id = 1L,
      personName = "Rohan Verma",
      birthDetails = "10 May 1994",
      packageId = "starter",
      packageTitle = "1. Starter Pack · 2 Weeks",
      priceLabel = "Rs 200",
      durationDays = 14,
      paymentConfirmed = false,
      paymentReference = "Ref: 435612345678",
    )
    val missingEntry = WaitingListEntity(
      id = 2L,
      personName = "Priya Nair",
      birthDetails = "22 Jan 1996",
      packageId = "starter",
      packageTitle = "1. Starter Pack · 2 Weeks",
      priceLabel = "Rs 200",
      durationDays = 14,
      paymentConfirmed = false,
      paymentReference = "Ref: 999900001111",
    )

    val result = PdfStatementMatcher.matchEntriesAgainstPdfBytes(pdfBytes, listOf(matchedEntry, missingEntry))
    assertTrue(result is PdfMatchResult.Success)
    val success = result as PdfMatchResult.Success
    assertEquals(2, success.items.size)
    assertEquals(1, success.newlyConfirmedCount)
    assertTrue(success.items[0].matched)
    assertFalse(success.items[1].matched)
  }

  @Test
  fun matchesManualUpiReferenceIgnoringPrefixSpacesAndCase() {
    assertTrue(PdfStatementMatcher.matchesReference("Ref: 4356 1234 5678", "435612345678"))
    assertTrue(PdfStatementMatcher.matchesReference("utr: abcd1234ef", "ABCD 1234 EF"))
    assertFalse(PdfStatementMatcher.matchesReference("Ref: 435612345678", "435612345679"))
    assertFalse(PdfStatementMatcher.matchesReference("123", "123"))

    val found = PdfStatementMatcher.findMatchingNormalizedRef(
      purchaserRef = "Ref: 4356 1234 5678",
      manualNormalizedRefs = listOf("999900001111", "435612345678"),
    )
    assertEquals("435612345678", found)
  }

  @Test
  fun matchesEntriesAcrossMultipleUploadedPdfs() {
    val priorPdf = buildMinimalPdf("BT (UPI Payment Rs 200 Ref 111122223333) Tj ET")
    val latestPdf = buildMinimalPdf("BT (UPI Payment Rs 200 Ref 444455556666) Tj ET")

    val entryInPrior = WaitingListEntity(
      id = 1L,
      personName = "Aman Joshi",
      birthDetails = "12 Mar 1991",
      packageId = "starter",
      packageTitle = "1. Starter Pack · 2 Weeks",
      priceLabel = "Rs 200",
      durationDays = 14,
      paymentConfirmed = false,
      paymentReference = "Ref: 111122223333",
    )
    val entryInLatest = WaitingListEntity(
      id = 2L,
      personName = "Neha Kapoor",
      birthDetails = "08 Jul 1993",
      packageId = "starter",
      packageTitle = "1. Starter Pack · 2 Weeks",
      priceLabel = "Rs 200",
      durationDays = 14,
      paymentConfirmed = false,
      paymentReference = "Ref: 444455556666",
    )
    val missingEntry = WaitingListEntity(
      id = 3L,
      personName = "Karan Mehta",
      birthDetails = "19 Nov 1995",
      packageId = "starter",
      packageTitle = "1. Starter Pack · 2 Weeks",
      priceLabel = "Rs 200",
      durationDays = 14,
      paymentConfirmed = false,
      paymentReference = "Ref: 777788889999",
    )

    val result = PdfStatementMatcher.matchEntriesAgainstMultiplePdfBytes(
      pdfBytesList = listOf(latestPdf, priorPdf),
      entries = listOf(entryInPrior, entryInLatest, missingEntry),
    )
    assertTrue(result is PdfMatchResult.Success)
    val success = result as PdfMatchResult.Success
    assertEquals(2, success.newlyConfirmedCount)
    assertTrue(success.items.first { it.entryId == 1L }.matched)
    assertTrue(success.items.first { it.entryId == 2L }.matched)
    assertFalse(success.items.first { it.entryId == 3L }.matched)
  }

  @Test
  fun enforcesGpayStatementPatternAndFcfsGreenRedWithSerialStartingAt1009() {
    assertTrue(PdfStatementMatcher.isGpayStatementExactPattern("gpay_statement_2026.12_20.12.pdf"))
    assertTrue(PdfStatementMatcher.isGpayStatementExactPattern("gpay_statement_1.2_3.4"))
    assertTrue(PdfStatementMatcher.isGpayStatementFileName("gpay_statement_20250101_20250131.pdf"))
    assertFalse(PdfStatementMatcher.isGpayStatementFileName("random_statement.pdf"))

    val pdf = buildMinimalPdf("BT (UPI Ref 435612345678 Rs 200 · Ref 888877776666 Rs 200) Tj ET")

    val firstClaimant = WaitingListEntity(
      id = 1L,
      personName = "First Buyer",
      birthDetails = "01 Jan 1990",
      packageId = "starter",
      packageTitle = "1. Starter Pack",
      priceLabel = "Rs 200",
      durationDays = 14,
      registeredAtMillis = 1000L,
      paymentConfirmed = false,
      paymentReference = "Ref: 435612345678",
    )
    val duplicateClaimant = WaitingListEntity(
      id = 2L,
      personName = "Second Buyer Duplicate",
      birthDetails = "02 Jan 1990",
      packageId = "starter",
      packageTitle = "1. Starter Pack",
      priceLabel = "Rs 200",
      durationDays = 14,
      registeredAtMillis = 2000L,
      paymentConfirmed = false,
      paymentReference = "Ref: 435612345678",
    )
    val thirdUniqueBuyer = WaitingListEntity(
      id = 3L,
      personName = "Third Unique Buyer",
      birthDetails = "03 Jan 1990",
      packageId = "starter",
      packageTitle = "1. Starter Pack",
      priceLabel = "Rs 200",
      durationDays = 14,
      registeredAtMillis = 3000L,
      paymentConfirmed = false,
      paymentReference = "Ref: 888877776666",
    )

    // Deliberately pass out of order to verify FCFS sorting by registeredAtMillis
    val result = PdfStatementMatcher.matchEntriesAgainstMultiplePdfBytes(
      pdfBytesList = listOf(pdf),
      entries = listOf(thirdUniqueBuyer, duplicateClaimant, firstClaimant),
    )
    assertTrue(result is PdfMatchResult.Success)
    val success = result as PdfMatchResult.Success
    assertEquals(2, success.newlyConfirmedCount)
    assertEquals(1, success.duplicateCount)

    val firstRes = success.items.first { it.entryId == 1L }
    val dupRes = success.items.first { it.entryId == 2L }
    val thirdRes = success.items.first { it.entryId == 3L }

    assertTrue(firstRes.matched)
    assertFalse(firstRes.isDuplicate)
    assertEquals(1009, firstRes.assignedSerialNumber)

    assertFalse(dupRes.matched)
    assertTrue(dupRes.isDuplicate)
    assertEquals(null, dupRes.assignedSerialNumber)

    assertTrue(thirdRes.matched)
    assertFalse(thirdRes.isDuplicate)
    assertEquals(1010, thirdRes.assignedSerialNumber)

    // Re-run with first buyer already confirmed at #1009: must keep #1009 Green and second Red
    val rerun = PdfStatementMatcher.matchEntriesAgainstMultiplePdfBytes(
      pdfBytesList = listOf(pdf),
      entries = listOf(
        firstClaimant.copy(paymentConfirmed = true, serialNumber = 1009),
        duplicateClaimant,
        thirdUniqueBuyer.copy(paymentConfirmed = true, serialNumber = 1010),
      ),
    ) as PdfMatchResult.Success
    assertEquals(0, rerun.newlyConfirmedCount)
    assertEquals(1, rerun.duplicateCount)
    assertEquals(1009, rerun.items.first { it.entryId == 1L }.assignedSerialNumber)
    assertTrue(rerun.items.first { it.entryId == 2L }.isDuplicate)
    assertEquals(1010, rerun.items.first { it.entryId == 3L }.assignedSerialNumber)
  }

  @Test
  fun reportsMatchSourceForManualFeedPdfAndBoth() {
    val pdf = buildMinimalPdf("BT (UPI Ref 111111111111 Rs 200 · Ref 333333333333 Rs 200) Tj ET")

    val pdfOnly = WaitingListEntity(
      id = 10L,
      personName = "PDF Client",
      birthDetails = "01 Jan 1990",
      packageId = "starter",
      packageTitle = "1. Starter Pack",
      priceLabel = "Rs 200",
      durationDays = 14,
      registeredAtMillis = 1000L,
      paymentReference = "Ref: 111111111111",
    )
    val manualOnly = WaitingListEntity(
      id = 11L,
      personName = "Manual Client",
      birthDetails = "02 Jan 1990",
      packageId = "starter",
      packageTitle = "1. Starter Pack",
      priceLabel = "Rs 200",
      durationDays = 14,
      registeredAtMillis = 2000L,
      paymentReference = "Ref: 222222222222",
    )
    val bothSources = WaitingListEntity(
      id = 12L,
      personName = "Both Sources Client",
      birthDetails = "03 Jan 1990",
      packageId = "starter",
      packageTitle = "1. Starter Pack",
      priceLabel = "Rs 200",
      durationDays = 14,
      registeredAtMillis = 3000L,
      paymentReference = "Ref: 333333333333",
    )
    val unmatched = WaitingListEntity(
      id = 13L,
      personName = "Missing Client",
      birthDetails = "04 Jan 1990",
      packageId = "starter",
      packageTitle = "1. Starter Pack",
      priceLabel = "Rs 200",
      durationDays = 14,
      registeredAtMillis = 4000L,
      paymentReference = "Ref: 999999999999",
    )

    val result = PdfStatementMatcher.matchEntriesAgainstMultiplePdfBytes(
      pdfBytesList = listOf(pdf),
      entries = listOf(pdfOnly, manualOnly, bothSources, unmatched),
      manualNormalizedRefs = listOf("222222222222", "333333333333"),
    ) as PdfMatchResult.Success

    assertEquals(PaymentMatchSource.PDF_UPLOAD, result.items.first { it.entryId == 10L }.matchSource)
    assertEquals(PaymentMatchSource.MANUAL_FEED, result.items.first { it.entryId == 11L }.matchSource)
    assertEquals(PaymentMatchSource.BOTH, result.items.first { it.entryId == 12L }.matchSource)
    assertEquals(PaymentMatchSource.NONE, result.items.first { it.entryId == 13L }.matchSource)
  }
}
