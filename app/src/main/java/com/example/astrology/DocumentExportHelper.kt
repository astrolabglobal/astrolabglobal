package com.example.astrology

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.WaitingListEntity
import com.example.ui.components.UpiMismatchTicket
import java.io.ByteArrayOutputStream
import java.io.File

enum class ExportDocFormat(
  val label: String,
  val extension: String,
  val mimeType: String,
) {
  EXCEL("Excel (.xls)", "xls", "application/vnd.ms-excel"),
  WORD("Word (.doc)", "doc", "application/msword"),
  PDF("PDF (.pdf)", "pdf", "application/pdf"),
}

data class ExportPayload(
  val baseFileName: String,
  val title: String,
  val subtitle: String,
  val sections: List<Pair<String, List<Pair<String, String>>>>,
  val tableTitle: String? = null,
  val tableHeaders: List<String> = emptyList(),
  val tableRows: List<List<String>> = emptyList(),
  val footerNote: String = "",
)

/**
 * Generates portable Excel (.xls), Word (.doc), and PDF (.pdf) files with zero extra
 * dependencies, supporting both Storage Access Framework Save-to-Device/Laptop and
 * FileProvider Share intents.
 */
object DocumentExportHelper {

  fun buildMasterRecordPayload(
    entry: WaitingListEntity,
    groupSummary: GroupPromoterSummary?,
    isRefLocked: Boolean,
  ): ExportPayload {
    val clientId = ClientIdentityHelper.resolveClientId(entry)
    val groupId = GroupPromoterEngine.resolveEntryGroupId(entry)
    val promoterRef = GroupPromoterEngine.resolveEntryPromoterRef(entry)
    val birthAccuracy = ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.BIRTH_ACCURACY_PREFIX)
    val reportLabel = ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.PACKAGE_REPORT_PREFIX)
    val repeatLabel = ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.REPEAT_PACKAGE_PREFIX)
    val referrerCol = ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.REFERRER_COLUMN_PREFIX)
    val testimony = ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.TESTIMONY_PREFIX)
    val isVastu = entry.vastuRecordId >= 0L || entry.notes.trimStart().startsWith("VASTU TREATMENT REQUEST")

    val safeName = sanitizeFileName(entry.personName.ifBlank { clientId })

    val identityRows = buildList {
      add("Client ID" to clientId)
      add("Name" to entry.personName)
      add("Type" to if (isVastu) "Vastu" else "Astrology / Kundli")
      add("Group ID" to groupId)
      if (groupSummary?.isQualifiedPromoter == true) {
        add("Promoter ID" to (groupSummary.promoterId ?: "Pending"))
        add("Rank" to "${groupSummary.rank.titleEn} (${groupSummary.rank.commissionPercent}%)")
      }
      if (!referrerCol.isNullOrBlank()) {
        add("Referrer Column" to referrerCol)
      } else if (promoterRef.isNotBlank()) {
        add("Promoter Ref" to promoterRef)
      }
      if (!repeatLabel.isNullOrBlank()) add("Repeat Package" to repeatLabel)
      if (entry.serialNumber != null) add("Serial Number" to "#${entry.serialNumber}")
    }

    val packageRows = buildList {
      add("Package" to entry.packageTitle)
      if (!reportLabel.isNullOrBlank()) add("Report" to reportLabel)
      add("Price" to entry.priceLabel)
      add("Duration" to "${entry.durationDays} days")
      add("Registered On" to SolutionClockCalculator.formatDateTime(entry.registeredAtMillis))
      add(
        "Payment Status" to when {
          entry.paymentConfirmed -> "Confirmed${entry.paymentConfirmedAtMillis?.let { " on ${SolutionClockCalculator.formatDateTime(it)}" }.orEmpty()}"
          entry.isDuplicateRef -> "Duplicate UPI Ref (Rejected)"
          else -> "Pending Verification"
        },
      )
      add("UPI Reference" to entry.paymentReference.ifBlank { "Not provided" })
      add("UPI Ref Lock" to if (isRefLocked) "LOCKED (100% Matched · Used)" else "Open")
      add(
        "Confirmation Tick" to if (entry.isConfirmed) {
          "Confirmed on ${SolutionClockCalculator.formatDateTime(entry.confirmedAtMillis ?: entry.registeredAtMillis)}"
        } else {
          "Pending Tick"
        },
      )
    }

    val contactRows = listOf(
      "Phone" to entry.phoneNumber.ifBlank { "Not provided" },
      "WhatsApp" to entry.whatsappNumber.ifBlank { "Not provided" },
      "Email" to entry.emailAddress.ifBlank { "Not provided" },
      "Details" to entry.birthDetails.ifBlank { "Not provided" },
    )

    val extraRows = buildList {
      if (!birthAccuracy.isNullOrBlank()) add("Birth Accuracy" to birthAccuracy)
      if (entry.concernsSummary.isNotBlank()) add("Concerns" to entry.concernsSummary)
      if (!testimony.isNullOrBlank()) add("Testimony" to testimony)
      if (entry.notes.isNotBlank()) add("Notes" to entry.notes)
    }

    return ExportPayload(
      baseFileName = "Astrolabe_Record_${safeName}_$clientId",
      title = "Astrolab△E — Master DB Client Record",
      subtitle = "Client ID: $clientId · ${entry.personName} · Exported ${SolutionClockCalculator.formatDateTime(System.currentTimeMillis())}",
      sections = buildList {
        add("Client Identity & Group" to identityRows)
        add("Package & Payment Status" to packageRows)
        add("Contact & Property / Birth Details" to contactRows)
        if (extraRows.isNotEmpty()) add("Concerns, Testimony & Notes" to extraRows)
      },
      footerNote = "Generated from Astrolab△E My Master Database. May God Bless You.",
    )
  }

  fun buildCommissionReportPayload(
    summary: GroupPromoterSummary,
    clientTickets: List<GiftBonusTicket>,
  ): ExportPayload {
    val safeId = sanitizeFileName(summary.promoterId ?: summary.groupId)
    val overviewRows = listOf(
      "Client / Group Name" to summary.selfDisplayName.ifBlank { summary.groupId },
      "Group ID" to summary.groupId,
      "Promoter ID" to (summary.promoterId ?: "Not Assigned"),
      "Current Rank" to "${summary.rank.titleEn} (${summary.rank.commissionPercent}%)",
      "Qualified Referred Packages (3M/6M/1Y)" to summary.qualifiedReferredCount.toString(),
      "Active Gift Bonus Earned" to "Rs ${summary.totalBonusEarnedInr}",
      "Pending Bonus" to "Rs ${summary.pendingBonusInr}",
      "Report Date" to SolutionClockCalculator.formatDateTime(System.currentTimeMillis()),
    )

    val refRows = summary.referredRecords.map { item ->
      listOf(
        if (item.referralSequence > 0) "#${item.referralSequence}" else "-",
        item.refereeName,
        item.clientId,
        item.packageTitle,
        "Rs ${item.packagePriceInr}",
        if (item.isSchemeEligible) "${item.commissionPercent}%" else "0%",
        "Rs ${item.bonusAmountInr}",
        if (item.isSchemeEligible) item.giftCouponCode else "-",
        item.statusLabel,
      )
    }

    val ticketRows = clientTickets.map { t ->
      "${t.ticketNumber} (${t.status.label})" to "Rs ${t.requestedAmountInr} · Ref: ${t.paymentUpiRefNo.ifBlank { "Pending" }} · ${t.couponCodesSummary}"
    }

    return ExportPayload(
      baseFileName = "Astrolabe_Commission_Report_$safeId",
      title = "Astrolab△E — Commission & Gift Bonus Report",
      subtitle = "Promoter ID: ${summary.promoterId ?: "Pending"} · Group ID: ${summary.groupId}",
      sections = buildList {
        add("Promoter Summary" to overviewRows)
        if (ticketRows.isNotEmpty()) add("Gift Bonus Requests / Tickets" to ticketRows)
      },
      tableTitle = "Referred Packages History (${summary.referredRecords.size})",
      tableHeaders = listOf("#", "Name", "Client ID", "Package", "Price", "Rate", "Bonus", "Coupon", "Status"),
      tableRows = refRows,
      footerNote = GroupPromoterEngine.DISCLAIMER_ENGLISH,
    )
  }

  fun buildPredictiveReportPayload(report: SavedPredictiveReport): ExportPayload {
    val safeName = sanitizeFileName(report.clientName.ifBlank { report.groupId })
    val overviewRows = listOf(
      "Client Name" to report.clientName,
      "Group ID" to report.groupId,
      "Promoter ID" to report.promoterId.ifBlank { "N/A" },
      "Birth Data" to report.birthSummary,
      "Generated On" to SolutionClockCalculator.formatDateTime(report.generatedAtMillis),
      "Saved On" to SolutionClockCalculator.formatDateTime(report.savedAtMillis),
      "Problems Found (Red)" to report.redProblemsCount.toString(),
      "Supportive Factors (Green)" to report.greenSupportCount.toString(),
      "Ticked Matching Problems" to report.tickedProblemTitles.size.toString(),
    )
    val tickedRows = if (report.tickedProblemTitles.isEmpty()) {
      listOf("Selection" to "No specific problems ticked")
    } else {
      report.tickedProblemTitles.mapIndexed { i, title -> "Problem #${i + 1}" to title }
    }
    val remedyRows = if (report.remediesSummary.isEmpty()) {
      listOf("Remedies" to "Standard sattvic discipline")
    } else {
      report.remediesSummary.mapIndexed { i, text -> "Remedy #${i + 1}" to text }
    }
    return ExportPayload(
      baseFileName = "Astrolabe_WeakKundli_Report_$safeName",
      title = "Astrolab△E — Weak Kundli Predictive Report",
      subtitle = "${report.clientName} · ${report.birthSummary}",
      sections = listOf(
        "Report Overview" to overviewRows,
        "Client-Ticked Matching Problems" to tickedRows,
        "Suggested Vedic Remedies" to remedyRows,
        "Collective Summary" to listOf("Details" to report.fullSummaryText),
      ),
      footerNote = "Generated using Rashi, Nakshatra & KP Sub-Lord analysis. May God Bless You.",
    )
  }

  fun buildTicketsPendingPayload(tickets: List<UpiMismatchTicket>): ExportPayload {
    val rows = tickets.map { t ->
      listOf(
        t.ticketNumber,
        t.dateTimeLabel,
        t.clientName.ifBlank { "-" },
        t.clientPhone.ifBlank { "-" },
        t.packageTitle,
        t.upiRefNumber.ifBlank { "-" },
        t.amountLabel.ifBlank { "Rs ${t.packageAmountInr}" },
        t.status.name,
        t.matchedSource.ifBlank { "-" },
      )
    }
    return ExportPayload(
      baseFileName = "Astrolabe_Tickets_Pending_Report",
      title = "Astrolab△E — Tickets Pending Verification Report",
      subtitle = "Total Tickets: ${tickets.size} · Exported ${SolutionClockCalculator.formatDateTime(System.currentTimeMillis())}",
      sections = listOf(
        "Summary" to listOf(
          "Total Tickets" to tickets.size.toString(),
          "Pending / Partial" to tickets.count { it.status.name != "CONFIRMED" }.toString(),
          "Confirmed" to tickets.count { it.status.name == "CONFIRMED" }.toString(),
        ),
      ),
      tableTitle = "All Tickets (${tickets.size})",
      tableHeaders = listOf("Ticket #", "Date", "Client", "Phone", "Package", "UPI Ref", "Amount", "Status", "Source"),
      tableRows = rows,
      footerNote = "Generated from Astrolab△E Master Database (Tickets Pending Verification).",
    )
  }

  fun buildGroupIdDatabasePayload(summaries: List<GroupPromoterSummary>): ExportPayload {
    val qualified = summaries.count { it.isQualifiedPromoter }
    val totalBonus = summaries.sumOf { it.totalBonusEarnedInr }
    val totalPending = summaries.sumOf { it.pendingBonusInr }
    val rows = summaries.map { g ->
      listOf(
        g.groupId,
        g.email.ifBlank { "-" },
        g.purchasedUnderGroupCount.toString(),
        if (g.isQualifiedPromoter) (g.promoterId ?: "Qualified") else "Not Yet",
        "${g.rank.titleEn} (${g.rank.commissionPercent}%)",
        g.qualifiedReferredCount.toString(),
        "Rs ${g.totalBonusEarnedInr}",
        "Rs ${g.pendingBonusInr}",
      )
    }
    return ExportPayload(
      baseFileName = "Astrolabe_Group_ID_Promoter_DB",
      title = "Astrolab△E — Group ID & Promoter Database",
      subtitle = "Groups: ${summaries.size} · Qualified Promoters: $qualified · Active Bonus: Rs $totalBonus",
      sections = listOf(
        "Database Summary" to listOf(
          "Total Groups" to summaries.size.toString(),
          "Qualified Promoters (5+ pkgs)" to qualified.toString(),
          "Total Active Gift Bonus" to "Rs $totalBonus",
          "Total Pending Bonus" to "Rs $totalPending",
          "Exported On" to SolutionClockCalculator.formatDateTime(System.currentTimeMillis()),
        ),
      ),
      tableTitle = "All Group IDs & Promoters (${summaries.size})",
      tableHeaders = listOf("Group ID", "Gmail", "Own Pkgs", "Promoter ID", "Rank", "Refs", "Earned", "Pending"),
      tableRows = rows,
      footerNote = GroupPromoterEngine.DISCLAIMER_ENGLISH,
    )
  }

  fun buildGiftBonusTicketsPayload(tickets: List<GiftBonusTicket>): ExportPayload {
    val pending = tickets.count { it.status == GiftBonusTicketStatus.PENDING }
    val resolved = tickets.count { it.status == GiftBonusTicketStatus.RESOLVED }
    val rows = tickets.map { t ->
      listOf(
        t.ticketNumber,
        t.clientName,
        t.groupId,
        t.promoterId.ifBlank { "-" },
        t.whatsappNumber,
        "Rs ${t.requestedAmountInr}",
        t.clientUpiId,
        t.status.label,
        t.paymentUpiRefNo.ifBlank { "Pending" },
      )
    }
    return ExportPayload(
      baseFileName = "Astrolabe_Gift_Bonus_Tickets_Report",
      title = "Astrolab△E — Gift Bonus Tickets Report",
      subtitle = "Total: ${tickets.size} · Pending: $pending · Resolved: $resolved",
      sections = listOf(
        "Ticket Summary" to listOf(
          "Total Gift Bonus Tickets" to tickets.size.toString(),
          "Pending Payouts" to pending.toString(),
          "Resolved Payouts" to resolved.toString(),
          "Total Requested Amount" to "Rs ${tickets.sumOf { it.requestedAmountInr }}",
          "Exported On" to SolutionClockCalculator.formatDateTime(System.currentTimeMillis()),
        ),
      ),
      tableTitle = "All Gift Bonus Requests (${tickets.size})",
      tableHeaders = listOf("Ticket #", "Client", "Group ID", "Promoter", "WhatsApp", "Amount", "UPI ID", "Status", "Payment Ref"),
      tableRows = rows,
      footerNote = GroupPromoterEngine.DISCLAIMER_ENGLISH,
    )
  }

  fun generateBytes(payload: ExportPayload, format: ExportDocFormat): ByteArray {
    return when (format) {
      ExportDocFormat.EXCEL -> buildHtmlDocument(payload, isExcel = true).toByteArray(Charsets.UTF_8)
      ExportDocFormat.WORD -> buildHtmlDocument(payload, isExcel = false).toByteArray(Charsets.UTF_8)
      ExportDocFormat.PDF -> buildPdfBytes(payload)
    }
  }

  fun writeToUri(context: Context, uri: Uri, bytes: ByteArray): Result<Unit> {
    return try {
      val out = context.contentResolver.openOutputStream(uri)
        ?: return Result.failure(IllegalStateException("Could not open destination file."))
      out.use { it.write(bytes) }
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  fun createShareIntent(
    context: Context,
    payload: ExportPayload,
    format: ExportDocFormat,
  ): Result<Intent> {
    return try {
      val dir = File(context.cacheDir, "exports").apply { mkdirs() }
      val file = File(dir, "${payload.baseFileName}.${format.extension}")
      file.writeBytes(generateBytes(payload, format))
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      val intent = Intent(Intent.ACTION_SEND).apply {
        type = format.mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, payload.title)
        putExtra(Intent.EXTRA_TEXT, "${payload.title}\n${payload.subtitle}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      Result.success(Intent.createChooser(intent, "Send ${format.label} to Laptop / Share"))
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  fun sharePdfOnWhatsApp(
    context: Context,
    payload: ExportPayload,
    whatsappPhone: String = "",
    messageText: String = "",
  ): Result<Unit> = shareRawPdfOnWhatsApp(
    context = context,
    fileName = "${payload.baseFileName}.pdf",
    pdfBytes = generateBytes(payload, ExportDocFormat.PDF),
    title = payload.title,
    messageText = messageText.ifBlank { "${payload.title}\n${payload.subtitle}" },
    whatsappPhone = whatsappPhone,
  )

  fun shareRawPdfOnWhatsApp(
    context: Context,
    fileName: String,
    pdfBytes: ByteArray,
    title: String,
    messageText: String,
    whatsappPhone: String = "",
  ): Result<Unit> {
    return try {
      val dir = File(context.cacheDir, "exports").apply { mkdirs() }
      val safeName = if (fileName.endsWith(".pdf", ignoreCase = true)) fileName else "$fileName.pdf"
      val file = File(dir, safeName)
      file.writeBytes(pdfBytes)
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

      val cleanDigits = whatsappPhone.filter { it.isDigit() }
      val baseIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, messageText)
        if (cleanDigits.length >= 10) {
          val jid = if (cleanDigits.length == 10) "91$cleanDigits@s.whatsapp.net" else "$cleanDigits@s.whatsapp.net"
          putExtra("jid", jid)
        }
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }

      val pm = context.packageManager
      val waPkg = listOf("com.whatsapp", "com.whatsapp.w4b").firstOrNull { pkg ->
        runCatching { pm.getPackageInfo(pkg, 0) }.isSuccess
      }
      val launchIntent = if (waPkg != null) {
        Intent(baseIntent).apply { setPackage(waPkg) }
      } else {
        Intent.createChooser(baseIntent, "Send PDF via WhatsApp / Share")
      }
      launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(launchIntent)
      Result.success(Unit)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  private fun buildHtmlDocument(payload: ExportPayload, isExcel: Boolean): String {
    val esc = ::escapeHtml
    val sb = StringBuilder()
    sb.append("<html><head><meta charset=\"utf-8\">")
    if (isExcel) {
      sb.append(
        "<style>" +
          "table{border-collapse:collapse;width:100%;font-family:Arial,sans-serif;font-size:12px;margin-bottom:14px;}" +
          "th,td{border:1px solid #888;padding:6px 8px;text-align:left;vertical-align:top;}" +
          "th{background:#EDE7F6;font-weight:bold;}" +
          ".sec{background:#F5EFE0;font-weight:bold;font-size:13px;}" +
          "</style>",
      )
    } else {
      sb.append(
        "<style>" +
          "body{font-family:Georgia,serif;color:#1C1C1C;margin:24px;}" +
          "h1{color:#4A148C;font-size:20px;margin-bottom:4px;}" +
          "p.sub{color:#555;font-size:12px;margin-top:0;}" +
          "h2{color:#7B5B14;font-size:14px;border-bottom:1px solid #D4B46A;padding-bottom:3px;margin-top:16px;}" +
          "table{border-collapse:collapse;width:100%;font-size:12px;margin-top:6px;}" +
          "th,td{border:1px solid #CCC;padding:6px 8px;text-align:left;vertical-align:top;}" +
          "th{background:#F3E5F5;font-weight:bold;}" +
          ".foot{margin-top:20px;font-size:11px;color:#8E2424;}" +
          "</style>",
      )
    }
    sb.append("</head><body>")
    sb.append("<h1>${esc(payload.title)}</h1>")
    sb.append("<p class=\"sub\">${esc(payload.subtitle)}</p>")

    payload.sections.forEach { (sectionTitle, rows) ->
      if (isExcel) {
        sb.append("<table><tr><th colspan=\"2\" class=\"sec\">${esc(sectionTitle)}</th></tr>")
      } else {
        sb.append("<h2>${esc(sectionTitle)}</h2><table>")
      }
      rows.forEach { (k, v) ->
        sb.append("<tr><td style=\"width:32%;font-weight:bold;\">${esc(k)}</td><td>${esc(v).replace("\n", "<br>")}</td></tr>")
      }
      sb.append("</table>")
    }

    if (!payload.tableTitle.isNullOrBlank() && payload.tableHeaders.isNotEmpty()) {
      if (isExcel) {
        sb.append("<table><tr><th colspan=\"${payload.tableHeaders.size}\" class=\"sec\">${esc(payload.tableTitle)}</th></tr><tr>")
      } else {
        sb.append("<h2>${esc(payload.tableTitle)}</h2><table><tr>")
      }
      payload.tableHeaders.forEach { h -> sb.append("<th>${esc(h)}</th>") }
      sb.append("</tr>")
      if (payload.tableRows.isEmpty()) {
        sb.append("<tr><td colspan=\"${payload.tableHeaders.size}\">No records yet.</td></tr>")
      } else {
        payload.tableRows.forEach { row ->
          sb.append("<tr>")
          row.forEach { cell -> sb.append("<td>${esc(cell)}</td>") }
          sb.append("</tr>")
        }
      }
      sb.append("</table>")
    }

    if (payload.footerNote.isNotBlank()) {
      sb.append("<p class=\"foot\">${esc(payload.footerNote)}</p>")
    }
    sb.append("</body></html>")
    return sb.toString()
  }

  private fun buildPdfBytes(payload: ExportPayload): ByteArray {
    val pageW = 595
    val pageH = 842
    val margin = 36f
    val maxTextW = pageW - margin * 2

    val doc = PdfDocument()
    var pageNum = 1
    var page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
    var canvas = page.canvas
    var y = 44f

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(74, 20, 140)
      textSize = 16f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.DKGRAY
      textSize = 9.5f
    }
    val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(123, 91, 20)
      textSize = 11.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.BLACK
      textSize = 9.5f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(34, 34, 34)
      textSize = 9.5f
    }
    val linePaint = Paint().apply {
      color = Color.rgb(212, 180, 106)
      strokeWidth = 1f
    }
    val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.rgb(150, 30, 30)
      textSize = 8.5f
    }

    fun ensureSpace(needed: Float) {
      if (y + needed > pageH - 42f) {
        doc.finishPage(page)
        pageNum += 1
        page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
        canvas = page.canvas
        y = 42f
      }
    }

    fun drawWrapped(text: String, paint: Paint, x: Float, width: Float, lineHeight: Float) {
      val paragraphs = text.split("\n")
      for (para in paragraphs) {
        val words = para.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) {
          y += lineHeight * 0.5f
          continue
        }
        var current = ""
        for (w in words) {
          val candidate = if (current.isEmpty()) w else "$current $w"
          if (paint.measureText(candidate) <= width) {
            current = candidate
          } else {
            ensureSpace(lineHeight)
            canvas.drawText(current, x, y, paint)
            y += lineHeight
            current = w
          }
        }
        if (current.isNotEmpty()) {
          ensureSpace(lineHeight)
          canvas.drawText(current, x, y, paint)
          y += lineHeight
        }
      }
    }

    canvas.drawText(payload.title, margin, y, titlePaint)
    y += 16f
    drawWrapped(payload.subtitle, subPaint, margin, maxTextW, 12f)
    y += 4f
    canvas.drawLine(margin, y, pageW - margin, y, linePaint)
    y += 14f

    payload.sections.forEach { (secTitle, rows) ->
      ensureSpace(24f)
      canvas.drawText(secTitle, margin, y, secPaint)
      y += 4f
      canvas.drawLine(margin, y, pageW - margin, y, linePaint)
      y += 12f
      rows.forEach { (k, v) ->
        ensureSpace(14f)
        val label = "$k: "
        canvas.drawText(label, margin, y, keyPaint)
        val valX = margin + 150f
        if (keyPaint.measureText(label) < 146f) {
          val startY = y
          drawWrapped(v, bodyPaint, valX, maxTextW - 150f, 12f)
          if (y == startY) y += 12f
        } else {
          y += 12f
          drawWrapped(v, bodyPaint, margin + 12f, maxTextW - 12f, 12f)
        }
      }
      y += 8f
    }

    if (!payload.tableTitle.isNullOrBlank() && payload.tableHeaders.isNotEmpty()) {
      ensureSpace(28f)
      canvas.drawText(payload.tableTitle, margin, y, secPaint)
      y += 4f
      canvas.drawLine(margin, y, pageW - margin, y, linePaint)
      y += 12f
      val headerLine = payload.tableHeaders.joinToString(" | ")
      drawWrapped(headerLine, keyPaint, margin, maxTextW, 12f)
      y += 2f
      if (payload.tableRows.isEmpty()) {
        drawWrapped("No records yet.", bodyPaint, margin, maxTextW, 12f)
      } else {
        payload.tableRows.forEach { row ->
          drawWrapped(row.joinToString(" | "), bodyPaint, margin, maxTextW, 12f)
        }
      }
      y += 8f
    }

    if (payload.footerNote.isNotBlank()) {
      ensureSpace(22f)
      canvas.drawLine(margin, y, pageW - margin, y, linePaint)
      y += 12f
      drawWrapped(payload.footerNote, footPaint, margin, maxTextW, 11f)
    }

    doc.finishPage(page)
    val bos = ByteArrayOutputStream()
    doc.writeTo(bos)
    doc.close()
    return bos.toByteArray()
  }

  private fun sanitizeFileName(raw: String): String {
    return raw.trim()
      .replace(Regex("[^A-Za-z0-9_-]+"), "_")
      .trim('_')
      .take(40)
      .ifBlank { "record" }
  }

  private fun escapeHtml(raw: String): String {
    return raw
      .replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
  }
}
