package com.example.astrology

import com.example.data.WaitingListEntity

enum class SampleReportType(
  val titleEn: String,
  val titleHi: String,
) {
  KUNDLI("Weak Kundli Report (Sample)", "कमजोर कुंडली रिपोर्ट (नमूना)"),
  VASTU("Weak Vastu 16/32 Audit (Sample)", "कमजोर वास्तु 16/32 रिपोर्ट (नमूना)"),
  PALMISTRY("Palmistry & Lal Kitab (Sample)", "हस्तरेखा एवं लाल किताब (नमूना)"),
  NUMEROLOGY("Numerology & Lo Shu Grid (Sample)", "अंक ज्योतिष एवं लो-शु ग्रिड (नमूना)"),
}

data class FamilyPackageEligibility(
  val groupId: String,
  val isQualified: Boolean,
  val qualifyingEntries: List<WaitingListEntity>,
  val bestWindowCount: Int,
  val isReportGenerated: Boolean,
  val isRecordsLocked: Boolean,
  val reportPairIdPrefix: String,
) {
  val kundliVastuReportId: String get() = "${reportPairIdPrefix}_kundli_vastu"
  val bonusPalmistryReportId: String get() = "${reportPairIdPrefix}_bonus_palmistry"
}

/**
 * Evaluates whether a Group ID has purchased at least 5 packages of 3 months or above
 * (>= 84 days) within a single 24-hour window, manages the pre-generation lock state
 * on those 5 package records, and builds the combined Kundli/Vastu Remedies report
 * plus the bonus Palmistry report.
 */
object FamilyPackageEngine {

  const val REQUIRED_PACKAGE_COUNT = 5
  const val MIN_DURATION_DAYS = 84 // 3 Months Pack (84 days) or above (6M / 1Y)
  const val WINDOW_24H_MILLIS = 24L * 60L * 60L * 1000L

  const val ELIGIBILITY_MESSAGE_EN =
    "Complete report is only available for 3 Months or above Family Package (5 packages) purchasers — " +
      "unlocked automatically when 5 packages of 3M or above duration are purchased within 24 hours."

  const val ELIGIBILITY_MESSAGE_HI =
    "पूर्ण रिपोर्ट केवल 3 महीने या उससे अधिक के फैमिली पैकेज (5 पैकेज) खरीदारों के लिए उपलब्ध है — " +
      "जब 24 घंटे के भीतर 3M या अधिक अवधि के 5 पैकेज खरीदे जाएँ।"

  fun evaluateEligibility(
    entries: List<WaitingListEntity>,
    userEmail: String,
    savedReports: List<SavedPredictiveReport>,
  ): FamilyPackageEligibility {
    val groupId = GroupPromoterEngine.groupIdFromEmail(userEmail)
    val prefix = "family_pkg_${groupId.lowercase()}"
    val eligibleDurationEntries = entries
      .filter { entry ->
        val entryGid = GroupPromoterEngine.resolveEntryGroupId(entry)
        entryGid.equals(groupId, ignoreCase = true) && entry.durationDays >= MIN_DURATION_DAYS
      }
      .sortedBy { it.registeredAtMillis }

    var bestWindow: List<WaitingListEntity> = emptyList()
    var left = 0
    for (right in eligibleDurationEntries.indices) {
      while (eligibleDurationEntries[right].registeredAtMillis -
        eligibleDurationEntries[left].registeredAtMillis > WINDOW_24H_MILLIS
      ) {
        left++
      }
      val windowSize = right - left + 1
      if (windowSize > bestWindow.size) {
        bestWindow = eligibleDurationEntries.subList(left, right + 1)
      }
    }

    val isQualified = bestWindow.size >= REQUIRED_PACKAGE_COUNT
    val lockedFive = if (isQualified) bestWindow.take(REQUIRED_PACKAGE_COUNT) else emptyList()
    val hasKundliVastu = savedReports.any { it.id == "${prefix}_kundli_vastu" }
    val hasPalmistry = savedReports.any { it.id == "${prefix}_bonus_palmistry" }
    val isGenerated = hasKundliVastu && hasPalmistry

    return FamilyPackageEligibility(
      groupId = groupId,
      isQualified = isQualified,
      qualifyingEntries = lockedFive,
      bestWindowCount = bestWindow.size.coerceAtMost(REQUIRED_PACKAGE_COUNT),
      isReportGenerated = isGenerated,
      isRecordsLocked = isQualified && !isGenerated,
      reportPairIdPrefix = prefix,
    )
  }

  fun buildFamilyKundliVastuReport(
    eligibility: FamilyPackageEligibility,
    promoterId: String,
    nowMillis: Long = System.currentTimeMillis(),
  ): SavedPredictiveReport {
    val names = eligibility.qualifyingEntries.mapIndexed { idx, e ->
      "${idx + 1}. ${e.personName} (${e.packageTitle})"
    }
    val summaryNames = eligibility.qualifyingEntries.joinToString(", ") { it.personName }
    val remedies = listOf(
      "Lal Kitab Family Remedy / लाल किताब पारिवारिक उपाय: Donate yellow sweets / chana dal on Thursday and keep mustard oil diya facing West on Saturday / गुरुवार को चने की दाल दान करें और शनिवार को सरसों तेल का दीपक जलाएँ।",
      "Vastu 16-Zone Balance / वास्तु 16-दिशा संतुलन: Place rock salt bowl in NE/SW defect corners & brass Swastika at Main Entry / उत्तर-पूर्व या दक्षिण-पश्चिम दोष में सेंधा नमक रखें व मुख्य द्वार पर स्वस्तिक लगाएँ।",
      "MahaVastu & Feng Shui / महावास्तु एवं फेंगशुई: Apply copper/red strip at South gate defect & hang a 6-rod hollow metal wind chime / दक्षिण द्वार पर तांबे की पट्टी और 6-रॉड विंड चाइम लगाएँ।",
    )
    return SavedPredictiveReport(
      id = eligibility.kundliVastuReportId,
      chartId = -1L,
      clientName = "Family Pack (5) · ${eligibility.groupId}",
      groupId = eligibility.groupId,
      promoterId = promoterId,
      birthSummary = "5 Packages (3M+ within 24h): $summaryNames",
      generatedAtMillis = nowMillis,
      savedAtMillis = nowMillis,
      redProblemsCount = 5,
      greenSupportCount = 10,
      tickedProblemIds = listOf("family_saturn", "family_rahu", "family_main_entry", "family_toilet"),
      tickedProblemTitles = names,
      remediesSummary = remedies,
      fullSummaryText = buildString {
        appendLine("ASTROLABLE — FAMILY PACKAGE (5x 3M+) KUNDLI & VASTU REPORT WITH REMEDIES")
        appendLine("फैमिली पैकेज (5 पैकेज · 3M+ / 24 घंटे) कुंडली व वास्तु रिपोर्ट एवं उपाय")
        appendLine("Group ID: ${eligibility.groupId} | Promoter ID: ${promoterId.ifBlank { "Pending" }}")
        appendLine()
        appendLine("UNLOCKED 5 PACKAGE RECORDS / अनलॉक किए गए 5 पैकेज:")
        names.forEach { appendLine("• $it") }
        appendLine()
        appendLine("REMEDIES / उपाय:")
        remedies.forEach { appendLine("• $it") }
      }.trim(),
    )
  }

  fun buildBonusPalmistryReport(
    eligibility: FamilyPackageEligibility,
    promoterId: String,
    nowMillis: Long = System.currentTimeMillis(),
  ): SavedPredictiveReport {
    val members = eligibility.qualifyingEntries.mapIndexed { idx, e ->
      val mountFocus = when (idx % 5) {
        0 -> "Jupiter Mount (Guru) & Fate Line — Career growth / गुरु पर्वत व भाग्य रेखा"
        1 -> "Sun Mount (Surya) & Heart Line — Respect & peace / सूर्य पर्वत व हृदय रेखा"
        2 -> "Mercury Mount (Budh) & Business Line — Trade income / बुध पर्वत व व्यापार रेखा"
        3 -> "Venus Mount (Shukra) & Life Line — Health & harmony / शुक्र पर्वत व जीवन रेखा"
        else -> "Moon Mount (Chandra) & Mind Line — Intuition & travel / चंद्र पर्वत व मस्तिष्क रेखा"
      }
      "${idx + 1}. ${e.personName}: $mountFocus"
    }
    val remedies = listOf(
      "Lal Kitab Palmistry — House 1 & 9 (Jupiter): Offer saffron tilak on forehead every Thursday / गुरुवार को केसर तिलक लगाएँ।",
      "Lal Kitab Palmistry — House 2 & 11 (Rahu/Sun): Keep a solid square silver piece & drink water in copper vessel / चौकोर चाँदी का टुकड़ा रखें व तांबे के लोटे से जल पिएँ।",
      "Vedic Hastasamudrika: Morning sunlight pranayama & charity of green fodder on Wednesday / बुधवार को गाय को हरा चारा खिलाएँ।",
    )
    return SavedPredictiveReport(
      id = eligibility.bonusPalmistryReportId,
      chartId = -1L,
      clientName = "BONUS PALMISTRY (5) · ${eligibility.groupId}",
      groupId = eligibility.groupId,
      promoterId = promoterId,
      birthSummary = "Bonus Palmistry Report for 5 Family Packages (3M+ / 24h)",
      generatedAtMillis = nowMillis,
      savedAtMillis = nowMillis,
      redProblemsCount = 2,
      greenSupportCount = 8,
      tickedProblemIds = listOf("bonus_palm_jupiter", "bonus_palm_fate", "bonus_palm_lal_kitab"),
      tickedProblemTitles = members,
      remediesSummary = remedies,
      fullSummaryText = buildString {
        appendLine("ASTROLABLE — BONUS PALMISTRY & LAL KITAB REPORT (5 PACKAGES)")
        appendLine("बोनस हस्तरेखा एवं लाल किताब रिपोर्ट (5 पैकेज)")
        appendLine("Group ID: ${eligibility.groupId} | Promoter ID: ${promoterId.ifBlank { "Pending" }}")
        appendLine()
        appendLine("5-MEMBER PALMISTRY OVERVIEW / 5 सदस्यों का हस्तरेखा विवरण:")
        members.forEach { appendLine("• $it") }
        appendLine()
        appendLine("LAL KITAB & HASTASAMUDRIKA REMEDIES / उपाय:")
        remedies.forEach { appendLine("• $it") }
      }.trim(),
    )
  }
}
