package com.example.astrology

import com.example.data.WaitingListEntity
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.zip.Inflater

enum class PaymentMatchSource(val label: String) {
  NONE("Not Matched in Manual Feed or PDF"),
  PDF_UPLOAD("Matched from PDF Uploaded File"),
  MANUAL_FEED("Matched with Manual Feed Data"),
  BOTH("Matched: Manual Feed & PDF Uploaded File"),
}

data class UpiMatchItem(
  val entryId: Long,
  val personName: String,
  val packageTitle: String,
  val priceLabel: String,
  val referenceToken: String,
  val matched: Boolean,
  val alreadyConfirmed: Boolean,
  val isDuplicate: Boolean = false,
  val assignedSerialNumber: Int? = null,
  val matchSource: PaymentMatchSource = PaymentMatchSource.NONE,
)

sealed interface PdfMatchResult {
  data class Success(
    val extractedCharCount: Int,
    val normalizedText: String,
    val items: List<UpiMatchItem>,
    val newlyConfirmedCount: Int,
    val duplicateCount: Int = 0,
  ) : PdfMatchResult

  data class Error(val message: String) : PdfMatchResult
}

data class TicketVerificationResult(
  val refMatchedInManual: Boolean,
  val refMatchedInPdf: Boolean,
  val manualAmountInr: Int?,
  val pdfAmountsFound: List<Int>,
  val detectedAmountInr: Int?,
  val singleAmountMatched: Boolean,
  val isFivePackageBundle: Boolean,
  val matchSourceLabel: String,
  val summaryMessage: String,
) {
  val refMatchedAny: Boolean
    get() = refMatchedInManual || refMatchedInPdf
}

/**
 * Extracts readable text from PDF payment/bank statements offline using built-in
 * FlateDecode decompression and matches saved UPI reference numbers from My Master Database.
 */
object PdfStatementMatcher {
  const val STARTING_GREEN_SERIAL = 1009

  private val STREAM_START = "stream".toByteArray(Charsets.ISO_8859_1)
  private val STREAM_END = "endstream".toByteArray(Charsets.ISO_8859_1)
  private val GPAY_STATEMENT_EXACT_REGEX = Regex("^gpay_statement_.+\\..+_.+\\..+$")

  /**
   * Matches the pattern `gpay_statement_*.*_*.*` (case-insensitive).
   */
  fun isGpayStatementExactPattern(displayName: String): Boolean {
    return GPAY_STATEMENT_EXACT_REGEX.matches(displayName.trim().lowercase(Locale.US))
  }

  /**
   * Matches any uploaded file named `gpay_statement_*` (including `gpay_statement_*.*_*.*`).
   */
  fun isGpayStatementFileName(displayName: String): Boolean {
    val lower = displayName.trim().lowercase(Locale.US)
    return isGpayStatementExactPattern(lower) || lower.startsWith("gpay_statement_")
  }

  /**
   * Computes the next green package serial number, always starting from 1009.
   */
  fun nextGreenSerialNumber(existingMaxSerial: Int?): Int {
    return maxOf(existingMaxSerial ?: 0, STARTING_GREEN_SERIAL - 1) + 1
  }

  /**
   * Pulls the raw UPI reference token out of a stored paymentReference string
   * (e.g., "Ref: 435612345678" -> "435612345678").
   */
  fun extractReferenceToken(rawPaymentRef: String): String {
    val trimmed = rawPaymentRef.trim()
    if (trimmed.isEmpty()) return ""

    // Split on "·" separator if combined with other metadata
    val segments = trimmed.split("·").map { it.trim() }
    for (segment in segments) {
      val lower = segment.lowercase(Locale.US)
      if (lower.startsWith("ref:")) {
        return segment.substring(4).trim()
      }
      if (lower.startsWith("gpay txn:")) {
        return segment.substring(9).trim()
      }
      if (lower.startsWith("utr:")) {
        return segment.substring(4).trim()
      }
    }
    return segments.firstOrNull().orEmpty()
  }

  /**
   * Normalizes text for resilient matching across PDF line wraps and spaces.
   */
  fun normalizeForSearch(input: String): String {
    return input
      .uppercase(Locale.US)
      .replace(Regex("[\\s\\u00A0-]+"), "")
  }

  /**
   * Checks whether a package purchaser's entered UPI reference matches a manually
   * recorded UPI reference from the GPay payment PDF.
   */
  fun matchesReference(purchaserRef: String, manualRef: String): Boolean {
    val purchaserNorm = normalizeForSearch(extractReferenceToken(purchaserRef))
    val manualNorm = normalizeForSearch(extractReferenceToken(manualRef))
    if (purchaserNorm.length < 4 || manualNorm.length < 4) return false
    return purchaserNorm == manualNorm
  }

  /**
   * Finds the first matching normalized manual UPI reference for a purchaser's entered reference.
   */
  fun findMatchingNormalizedRef(
    purchaserRef: String,
    manualNormalizedRefs: Collection<String>,
  ): String? {
    val tokenNorm = normalizeForSearch(extractReferenceToken(purchaserRef))
    if (tokenNorm.length < 4) return null
    return manualNormalizedRefs.firstOrNull { candidate ->
      val candNorm = normalizeForSearch(candidate)
      candNorm.length >= 4 && candNorm == tokenNorm
    }
  }

  /**
   * Checks whether a raw UPI reference number is locked after a 100% exact match.
   */
  fun isRefLocked(rawRef: String, lockedNormalizedRefs: Set<String>): Boolean {
    if (lockedNormalizedRefs.isEmpty()) return false
    val norm = normalizeForSearch(extractReferenceToken(rawRef))
    return norm.length >= 4 && norm in lockedNormalizedRefs
  }

  /**
   * Verifies a pending support ticket's UPI reference number and amount against both
   * manual GPay records and extracted text from uploaded GPay / bank statement PDFs.
   * Detects the Rs 500 discounted 5-package bundle (5 x Rs 100 Vastu/Astro) whenever the
   * UPI reference matches but the amount does not match a single package price.
   */
  fun verifyTicketAgainstSources(
    pdfBytesList: List<ByteArray>,
    manualRefsAndAmounts: List<Pair<String, String>>,
    ticketUpiRef: String,
    ticketAmountInr: Int,
    singlePackageAmountInr: Int,
  ): TicketVerificationResult {
    val tokenNorm = normalizeForSearch(extractReferenceToken(ticketUpiRef))
    if (tokenNorm.length < 4) {
      return TicketVerificationResult(
        refMatchedInManual = false,
        refMatchedInPdf = false,
        manualAmountInr = null,
        pdfAmountsFound = emptyList(),
        detectedAmountInr = null,
        singleAmountMatched = false,
        isFivePackageBundle = false,
        matchSourceLabel = "Invalid UPI Ref",
        summaryMessage = "Ticket UPI Ref No is too short to verify.",
      )
    }

    // 1. Check manual GPay payment records
    val matchedManual = manualRefsAndAmounts.firstOrNull { (ref, _) ->
      matchesReference(ticketUpiRef, ref)
    }
    val refInManual = matchedManual != null
    val manualAmt = matchedManual?.second?.let { parseAmountInt(it) }

    // 2. Check uploaded GPay / bank statement PDF bytes
    val combinedText = StringBuilder()
    for (bytes in pdfBytesList) {
      if (bytes.isEmpty()) continue
      val header = String(bytes.copyOfRange(0, minOf(1024, bytes.size)), Charsets.ISO_8859_1)
      val extracted = if (!header.contains("%PDF-")) {
        String(bytes, Charsets.UTF_8)
      } else {
        extractTextFromPdfBytes(bytes)
      }
      if (extracted.isNotBlank()) {
        combinedText.append(extracted).append('\n')
      }
    }
    val mergedRawText = combinedText.toString()
    val mergedCompact = normalizeForSearch(mergedRawText)
    val refInPdf = mergedCompact.contains(tokenNorm)
    val pdfAmounts = if (refInPdf) extractAmountsNearRef(mergedRawText, tokenNorm) else emptyList()

    if (!refInManual && !refInPdf) {
      return TicketVerificationResult(
        refMatchedInManual = false,
        refMatchedInPdf = false,
        manualAmountInr = null,
        pdfAmountsFound = emptyList(),
        detectedAmountInr = null,
        singleAmountMatched = false,
        isFivePackageBundle = false,
        matchSourceLabel = "Not Matched",
        summaryMessage = "UPI Ref No $tokenNorm not found yet in uploaded GPay records or bank statement PDFs.",
      )
    }

    val sourceLabel = when {
      refInManual && refInPdf -> "Both (GPay Records & PDF)"
      refInManual -> "GPay Payment Details"
      else -> "Uploaded Statement PDF"
    }

    val detectedAmt = manualAmt?.takeIf { it > 0 }
      ?: pdfAmounts.firstOrNull { it == 500 }
      ?: pdfAmounts.firstOrNull { it == singlePackageAmountInr && singlePackageAmountInr > 0 }
      ?: pdfAmounts.firstOrNull { it == ticketAmountInr && ticketAmountInr > 0 }
      ?: pdfAmounts.firstOrNull()

    val isBundle500 = detectedAmt == 500 ||
      ticketAmountInr == 500 ||
      (detectedAmt != null && singlePackageAmountInr > 0 && detectedAmt != singlePackageAmountInr && detectedAmt > 0)

    val expectedSingle = if (singlePackageAmountInr > 0) singlePackageAmountInr else ticketAmountInr
    val singleMatched = !isBundle500 && (
      detectedAmt == null ||
        expectedSingle <= 0 ||
        detectedAmt == expectedSingle ||
        pdfAmounts.contains(expectedSingle)
      )

    val summary = when {
      isBundle500 -> {
        val amtText = if (detectedAmt != null && detectedAmt > 0) "Rs $detectedAmt" else "Rs 500"
        "UPI Ref matched in $sourceLabel, amount ($amtText) indicates discounted 5-package payment (5 × Rs 100 Vastu/Astro). Match this same UPI Ref No 5 times."
      }
      singleMatched -> {
        val amtText = detectedAmt?.let { " · Rs $it" }.orEmpty()
        "UPI Ref & single package amount verified in $sourceLabel$amtText."
      }
      else -> {
        "UPI Ref matched in $sourceLabel, but amount needs verification."
      }
    }

    return TicketVerificationResult(
      refMatchedInManual = refInManual,
      refMatchedInPdf = refInPdf,
      manualAmountInr = manualAmt,
      pdfAmountsFound = pdfAmounts,
      detectedAmountInr = detectedAmt,
      singleAmountMatched = singleMatched,
      isFivePackageBundle = isBundle500,
      matchSourceLabel = sourceLabel,
      summaryMessage = summary,
    )
  }

  private fun parseAmountInt(raw: String): Int? {
    val cleaned = raw.trim().replace(",", "")
    val match = Regex("(\\d{2,6})(?:\\.\\d{1,2})?").find(cleaned) ?: return null
    return match.groupValues[1].toIntOrNull()?.takeIf { it > 0 }
  }

  private fun extractAmountsNearRef(rawText: String, normalizedRef: String): List<Int> {
    if (rawText.isBlank() || normalizedRef.length < 4) return emptyList()
    val found = linkedSetOf<Int>()
    // Build a regex that tolerates optional spaces between ref characters
    val fuzzyPattern = normalizedRef.map { Regex.escape(it.toString()) }.joinToString("\\s*")
    val refRegex = Regex(fuzzyPattern, RegexOption.IGNORE_CASE)
    val amountRegex = Regex("(?:₹|rs\\.?|inr)?\\s*(\\d{1,3}(?:,\\d{2,3})+|\\d{2,5})(?:\\.\\d{1,2})?", RegexOption.IGNORE_CASE)
    val knownAmounts = setOf(100, 200, 400, 500, 1000, 1800, 3000)

    refRegex.findAll(rawText).forEach { refMatch ->
      val start = (refMatch.range.first - 140).coerceAtLeast(0)
      val end = (refMatch.range.last + 140).coerceAtMost(rawText.length)
      val window = rawText.substring(start, end)
      amountRegex.findAll(window).forEach { amtMatch ->
        val rawNum = amtMatch.groupValues[1].replace(",", "")
        // Skip numbers that are part of the UPI ref itself
        if (normalizedRef.contains(rawNum) && rawNum.length >= 4) return@forEach
        val value = rawNum.toIntOrNull() ?: return@forEach
        if (value in knownAmounts || (amtMatch.value.contains(Regex("₹|rs|inr|\\.", RegexOption.IGNORE_CASE)) && value in 50..50000)) {
          found.add(value)
        }
      }
    }
    return found.toList()
  }

  fun matchEntriesAgainstPdfBytes(
    pdfBytes: ByteArray,
    entries: List<WaitingListEntity>,
    manualNormalizedRefs: Collection<String> = emptyList(),
    lockedNormalizedRefs: Collection<String> = emptySet(),
  ): PdfMatchResult {
    if (pdfBytes.isEmpty()) {
      return PdfMatchResult.Error("The selected PDF file is empty.")
    }

    val header = String(pdfBytes.copyOfRange(0, minOf(1024, pdfBytes.size)), Charsets.ISO_8859_1)
    if (!header.contains("%PDF-")) {
      // Allow plain-text / CSV exported statements if renamed to .pdf during testing
      val plainText = String(pdfBytes, Charsets.UTF_8)
      return buildResultFromText(plainText, entries, manualNormalizedRefs, lockedNormalizedRefs)
    }

    val extracted = extractTextFromPdfBytes(pdfBytes)
    if (extracted.isBlank() || extracted.replace(Regex("\\s+"), "").length < 4) {
      return PdfMatchResult.Error(
        "No readable text found in this PDF. It may be scanned/image-only or password-protected. Please upload a text-based Google Pay or bank statement PDF.",
      )
    }

    return buildResultFromText(extracted, entries, manualNormalizedRefs, lockedNormalizedRefs)
  }

  /**
   * Matches Master DB entries across all uploaded payment PDFs (latest and prior files combined)
   * and labels whether each client matched via manual feed data, uploaded PDF, or both.
   */
  fun matchEntriesAgainstMultiplePdfBytes(
    pdfBytesList: List<ByteArray>,
    entries: List<WaitingListEntity>,
    manualNormalizedRefs: Collection<String> = emptyList(),
    lockedNormalizedRefs: Collection<String> = emptySet(),
  ): PdfMatchResult {
    if (pdfBytesList.isEmpty()) {
      return PdfMatchResult.Error("No readable payment PDF files found.")
    }
    val combinedText = StringBuilder()
    for (bytes in pdfBytesList) {
      if (bytes.isEmpty()) continue
      val header = String(bytes.copyOfRange(0, minOf(1024, bytes.size)), Charsets.ISO_8859_1)
      val extracted = if (!header.contains("%PDF-")) {
        String(bytes, Charsets.UTF_8)
      } else {
        extractTextFromPdfBytes(bytes)
      }
      if (extracted.isNotBlank()) {
        combinedText.append(extracted).append('\n')
      }
    }
    val merged = combinedText.toString()
    if (merged.isBlank() || merged.replace(Regex("\\s+"), "").length < 4) {
      return PdfMatchResult.Error(
        "No readable text found in the uploaded PDF(s). They may be scanned/image-only or password-protected. Please upload text-based Google Pay or bank statement PDFs.",
      )
    }
    return buildResultFromText(merged, entries, manualNormalizedRefs, lockedNormalizedRefs)
  }

  private fun buildResultFromText(
    extractedText: String,
    entries: List<WaitingListEntity>,
    manualNormalizedRefs: Collection<String> = emptyList(),
    lockedNormalizedRefs: Collection<String> = emptySet(),
  ): PdfMatchResult.Success {
    val normalizedPdf = normalizeForSearch(extractedText)
    val lockedNormSet = lockedNormalizedRefs
      .map { normalizeForSearch(extractReferenceToken(it)) }
      .filter { it.length >= 4 }
      .toSet()
    val manualNormSet = manualNormalizedRefs
      .map { normalizeForSearch(extractReferenceToken(it)) }
      .filter { it.length >= 4 && it !in lockedNormSet }
      .toSet()

    // First-come-first-served ordering: earliest registration time first, then lowest id.
    val fcfsEntries = entries.sortedWith(
      compareBy<WaitingListEntity> { it.registeredAtMillis }.thenBy { it.id },
    )

    // Seed already-confirmed (Green) entries and explicitly locked refs as claimed so
    // any 100%-matched UPI ref cannot be reused in future searches.
    val claimedNormalizedRefs = lockedNormSet.toMutableSet()
    for (entry in fcfsEntries) {
      if (entry.paymentConfirmed) {
        val norm = normalizeForSearch(extractReferenceToken(entry.paymentReference))
        if (norm.length >= 4) {
          claimedNormalizedRefs.add(norm)
        }
      }
    }

    var nextSerial = nextGreenSerialNumber(entries.mapNotNull { it.serialNumber }.maxOrNull())
    val items = mutableListOf<UpiMatchItem>()
    var newlyConfirmed = 0
    var duplicateCount = 0

    for (entry in fcfsEntries) {
      val token = extractReferenceToken(entry.paymentReference)
      if (token.isBlank()) continue
      val normalizedToken = normalizeForSearch(token)
      if (normalizedToken.length < 4) continue

      val foundInPdf = normalizedPdf.contains(normalizedToken)
      val foundInManual = manualNormSet.contains(normalizedToken)
      val source = when {
        foundInPdf && foundInManual -> PaymentMatchSource.BOTH
        foundInManual -> PaymentMatchSource.MANUAL_FEED
        foundInPdf -> PaymentMatchSource.PDF_UPLOAD
        else -> PaymentMatchSource.NONE
      }

      if (entry.paymentConfirmed) {
        // Already Green: retain existing status and serial number.
        val serial = entry.serialNumber ?: nextSerial++
        items.add(
          UpiMatchItem(
            entryId = entry.id,
            personName = entry.personName,
            packageTitle = entry.packageTitle,
            priceLabel = entry.priceLabel,
            referenceToken = token,
            matched = true,
            alreadyConfirmed = true,
            isDuplicate = false,
            assignedSerialNumber = serial,
            matchSource = source,
          ),
        )
        continue
      }

      if (foundInPdf || foundInManual) {
        if (claimedNormalizedRefs.contains(normalizedToken)) {
          // Same UPI reference already claimed first-come-first-served -> mark Red!
          duplicateCount += 1
          items.add(
            UpiMatchItem(
              entryId = entry.id,
              personName = entry.personName,
              packageTitle = entry.packageTitle,
              priceLabel = entry.priceLabel,
              referenceToken = token,
              matched = false,
              alreadyConfirmed = false,
              isDuplicate = true,
              assignedSerialNumber = null,
              matchSource = source,
            ),
          )
        } else {
          // First claimant -> mark Green and assign serial number starting from 1009!
          claimedNormalizedRefs.add(normalizedToken)
          val assignedSerial = nextSerial++
          newlyConfirmed += 1
          items.add(
            UpiMatchItem(
              entryId = entry.id,
              personName = entry.personName,
              packageTitle = entry.packageTitle,
              priceLabel = entry.priceLabel,
              referenceToken = token,
              matched = true,
              alreadyConfirmed = false,
              isDuplicate = false,
              assignedSerialNumber = assignedSerial,
              matchSource = source,
            ),
          )
        }
      } else {
        items.add(
          UpiMatchItem(
            entryId = entry.id,
            personName = entry.personName,
            packageTitle = entry.packageTitle,
            priceLabel = entry.priceLabel,
            referenceToken = token,
            matched = false,
            alreadyConfirmed = false,
            isDuplicate = entry.isDuplicateRef,
            assignedSerialNumber = null,
            matchSource = PaymentMatchSource.NONE,
          ),
        )
      }
    }

    return PdfMatchResult.Success(
      extractedCharCount = extractedText.length,
      normalizedText = normalizedPdf,
      items = items,
      newlyConfirmedCount = newlyConfirmed,
      duplicateCount = duplicateCount,
    )
  }

  /**
   * Decompresses FlateDecode streams inside a PDF and extracts readable text from literal
   * strings `(...)`, hex strings `<...>`, and plain ASCII fallback chunks.
   */
  fun extractTextFromPdfBytes(pdfBytes: ByteArray): String {
    val out = StringBuilder()

    // 1. Scan all stream ... endstream sections
    var pos = 0
    while (pos < pdfBytes.size) {
      val sIdx = indexOfBytes(pdfBytes, STREAM_START, pos)
      if (sIdx == -1) break

      // Advance past "stream" and optional \r\n or \n
      var dataStart = sIdx + STREAM_START.size
      if (dataStart < pdfBytes.size && pdfBytes[dataStart] == '\r'.code.toByte()) dataStart++
      if (dataStart < pdfBytes.size && pdfBytes[dataStart] == '\n'.code.toByte()) dataStart++

      val eIdx = indexOfBytes(pdfBytes, STREAM_END, dataStart)
      if (eIdx == -1) break

      var dataEnd = eIdx
      if (dataEnd > dataStart && pdfBytes[dataEnd - 1] == '\n'.code.toByte()) dataEnd--
      if (dataEnd > dataStart && pdfBytes[dataEnd - 1] == '\r'.code.toByte()) dataEnd--

      if (dataEnd > dataStart) {
        val rawStream = pdfBytes.copyOfRange(dataStart, dataEnd)
        val decodedStream = inflateStream(rawStream) ?: rawStream
        val streamText = String(decodedStream, Charsets.ISO_8859_1)
        val parsed = extractPdfOperatorsText(streamText)
        if (parsed.isNotBlank()) {
          out.append(parsed).append('\n')
        }
      }
      pos = eIdx + STREAM_END.size
    }

    // 2. Fallback: also pull direct literal/printable content in case of uncompressed simple PDFs
    val rawDoc = String(pdfBytes, Charsets.ISO_8859_1)
    if (out.length < 16) {
      out.append(extractPdfOperatorsText(rawDoc)).append('\n')
    }
    if (out.length < 16) {
      // Grab printable ASCII sequences (numbers / alphanumeric refs)
      Regex("[A-Za-z0-9@._:/-]{4,}").findAll(rawDoc).forEach { match ->
        out.append(match.value).append(' ')
      }
    }

    return out.toString()
  }

  private fun inflateStream(data: ByteArray): ByteArray? {
    return tryInflate(data, nowrap = false) ?: tryInflate(data, nowrap = true)
  }

  private fun tryInflate(data: ByteArray, nowrap: Boolean): ByteArray? {
    val inflater = Inflater(nowrap)
    return try {
      inflater.setInput(data)
      val bos = ByteArrayOutputStream(data.size * 2)
      val buffer = ByteArray(4096)
      var safety = 0
      while (!inflater.finished() && safety < 2000) {
        val count = inflater.inflate(buffer)
        if (count == 0) {
          if (inflater.needsInput() || inflater.needsDictionary()) break
        } else {
          bos.write(buffer, 0, count)
        }
        safety++
      }
      val result = bos.toByteArray()
      if (result.isNotEmpty()) result else null
    } catch (_: Exception) {
      null
    } finally {
      inflater.end()
    }
  }

  /**
   * Decodes PDF string literals `(...)` and hex strings `<...>` commonly used inside Tj/TJ text operators.
   */
  private fun extractPdfOperatorsText(content: String): String {
    val sb = StringBuilder()
    var i = 0
    val n = content.length
    while (i < n) {
      val c = content[i]
      if (c == '(') {
        var depth = 1
        i++
        while (i < n && depth > 0) {
          val ch = content[i]
          when {
            ch == '\\' && i + 1 < n -> {
              i++
              val esc = content[i]
              when (esc) {
                'n' -> sb.append('\n')
                'r' -> sb.append('\r')
                't' -> sb.append('\t')
                'b', 'f' -> sb.append(' ')
                '(', ')', '\\' -> sb.append(esc)
                in '0'..'7' -> {
                  var oct = esc.toString()
                  var count = 1
                  while (count < 3 && i + 1 < n && content[i + 1] in '0'..'7') {
                    i++
                    oct += content[i]
                    count++
                  }
                  val code = oct.toIntOrNull(8)
                  if (code != null && code in 32..126) sb.append(code.toChar())
                }
                else -> sb.append(esc)
              }
            }
            ch == '(' -> {
              depth++
              sb.append(ch)
            }
            ch == ')' -> {
              depth--
              if (depth > 0) sb.append(ch)
            }
            else -> {
              if (ch.code in 32..126) sb.append(ch)
            }
          }
          i++
        }
        sb.append(' ')
      } else if (c == '<' && i + 1 < n && content[i + 1] != '<') {
        val end = content.indexOf('>', i + 1)
        if (end > i + 1 && end - i < 2048) {
          val hex = content.substring(i + 1, end).filter { it.isLetterOrDigit() }
          if (hex.length >= 2 && hex.length % 2 == 0) {
            val decoded = decodeHexString(hex)
            if (decoded.isNotBlank()) {
              sb.append(decoded).append(' ')
            }
          }
          i = end + 1
        } else {
          i++
        }
      } else {
        i++
      }
    }
    return sb.toString()
  }

  private fun decodeHexString(hex: String): String {
    val bytes = ByteArray(hex.length / 2)
    for (i in bytes.indices) {
      val hi = hex[i * 2].digitToIntOrNull(16) ?: return ""
      val lo = hex[i * 2 + 1].digitToIntOrNull(16) ?: return ""
      bytes[i] = ((hi shl 4) or lo).toByte()
    }
    // Check UTF-16BE BOM or even-length wide ASCII
    if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
      return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        .filter { it.code in 32..126 }
    }
    val printableCount = bytes.count { (it.toInt() and 0xFF) in 32..126 }
    return if (printableCount >= bytes.size * 0.7) {
      String(bytes, Charsets.ISO_8859_1)
    } else {
      ""
    }
  }

  private fun indexOfBytes(haystack: ByteArray, needle: ByteArray, fromIndex: Int): Int {
    if (needle.isEmpty()) return fromIndex
    val maxStart = haystack.size - needle.size
    var i = fromIndex.coerceAtLeast(0)
    while (i <= maxStart) {
      var found = true
      for (j in needle.indices) {
        if (haystack[i + j] != needle[j]) {
          found = false
          break
        }
      }
      if (found) return i
      i++
    }
    return -1
  }
}
