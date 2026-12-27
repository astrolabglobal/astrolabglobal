package com.example.astrology

import com.example.data.WaitingListEntity
import java.net.URLEncoder
import java.util.Locale
import kotlin.math.abs

/**
 * Rank tiers for the Astrolabe Group ID & Promoter referral scheme.
 */
enum class PromoterRank(
  val titleEn: String,
  val titleHi: String,
  val commissionPercent: Int,
) {
  MEMBER("Member", "सदस्य", 0),
  PROMOTER("Promoter", "प्रमोटर", 10),
  SOCIETY_HELPER("Society Helper", "सोसाइटी हेल्पर", 20),
  LIFE_CHANGER("Life Changer", "लाइफ चेंजर", 30),
}

data class ReferralRecordItem(
  val entryId: Long,
  val clientId: String,
  val refereeName: String,
  val packageTitle: String,
  val packagePriceInr: Int,
  val durationDays: Int,
  val referralSequence: Int,
  val commissionPercent: Int,
  val bonusAmountInr: Int,
  val giftCouponCode: String,
  val isConfirmed: Boolean,
  val isSchemeEligible: Boolean,
  val registeredAtMillis: Long,
  val statusLabel: String,
)

data class BoundReferralLink(
  val senderPromoterId: String,
  val senderName: String,
  val boundAtMillis: Long = System.currentTimeMillis(),
)

data class RepeatPackageRecord(
  val recordKey: String,
  val recordLabel: String,
  val isVastu: Boolean,
  val entry: WaitingListEntity,
  val repeatCycle: Int,
  val previousPackageTitle: String,
  val testimony: String,
  val referrerId: String,
  val referrerName: String,
  val isSchemeEligible3mPlus: Boolean,
)

data class GroupPromoterSummary(
  val groupId: String,
  val email: String,
  val purchasedUnderGroupCount: Int,
  val isQualifiedPromoter: Boolean,
  val promoterId: String?,
  val rank: PromoterRank,
  val referredRecords: List<ReferralRecordItem>,
  val qualifiedReferredCount: Int,
  val totalBonusEarnedInr: Int,
  val pendingBonusInr: Int,
  val memberNames: List<String>,
  val hasCompletedCycleAndRepeated3m: Boolean = false,
  val isFamilyDirect3mPlusEligible: Boolean = false,
  val isRankDisplayVisible: Boolean = false,
  val isFullyQualifiedPromoterWithLink: Boolean = false,
  val referenceLink: String? = null,
  val repeatHistory: List<RepeatPackageRecord> = emptyList(),
  val selfDisplayName: String = "",
)

/**
 * Deterministic engine for Gmail-based Group IDs, Promoter qualification (5+ packages),
 * Promoter ID assignment, commission tiers (10% / 20% / 30% as complementary gift coupons),
 * and referral tracking across both Client Home and Master DB.
 */
object GroupPromoterEngine {

  const val MIN_PACKAGES_FOR_PROMOTER = 5
  const val SOCIETY_HELPER_THRESHOLD = 10
  const val LIFE_CHANGER_THRESHOLD = 30
  const val UNASSIGNED_GROUP_ID = "GRP-UNASSIGNED"
  const val REFERRAL_LINK_BASE_URL = "https://ais-pre-7uwcytu4if7lhrkk5as5ny-671337399863.asia-southeast1.run.app/"

  const val DISCLAIMER_ENGLISH =
    "Disclaimer: This is a complementary gift coupon and can be cancelled or stopped without prior notice."

  const val DISCLAIMER_HINDI =
    "अस्वीकरण: यह एक मानार्थ (Complementary) गिफ्ट कूपन है और बिना पूर्व सूचना के रद्द या बंद किया जा सकता है।"

  fun buildReferenceLink(promoterId: String, senderName: String = ""): String {
    val cleanId = promoterId.trim().uppercase(Locale.US)
    val encodedName = if (senderName.isNotBlank()) {
      URLEncoder.encode(senderName.trim(), "UTF-8")
    } else ""
    return if (encodedName.isNotBlank()) {
      "${REFERRAL_LINK_BASE_URL}?ref=$cleanId&name=$encodedName"
    } else {
      "${REFERRAL_LINK_BASE_URL}?ref=$cleanId"
    }
  }

  fun parseReferralLink(raw: String): BoundReferralLink? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null

    // Handle URL query params (?ref=...&name=...) or astrolabe://ref/PRM-XXXX?name=...
    val refMatch = Regex("[?&]ref=([A-Za-z0-9-]+)", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.getOrNull(1)
      ?: Regex("astrolabe://ref/([A-Za-z0-9-]+)", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.getOrNull(1)
      ?: if (Regex("^PRM-[A-Za-z0-9]{3,}$", RegexOption.IGNORE_CASE).matches(trimmed)) trimmed else null

    val cleanId = refMatch?.trim()?.uppercase(Locale.US)?.take(24) ?: return null
    val rawName = Regex("[?&]name=([^&]+)", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.getOrNull(1).orEmpty()
    val decodedName = try {
      if (rawName.isNotBlank()) java.net.URLDecoder.decode(rawName, "UTF-8").trim().take(60) else ""
    } catch (_: Exception) {
      rawName.replace("+", " ").trim().take(60)
    }

    return BoundReferralLink(
      senderPromoterId = cleanId,
      senderName = decodedName.ifBlank { "Astrolabe Promoter ($cleanId)" },
      boundAtMillis = System.currentTimeMillis(),
    )
  }

  fun isLinkReceiverLocked(
    boundLink: BoundReferralLink?,
    isSelfQualifiedPromoter: Boolean,
  ): Boolean =
    boundLink != null &&
      boundLink.senderPromoterId.isNotBlank() &&
      !isSelfQualifiedPromoter

  fun recordKeyForEntry(entry: WaitingListEntity): String {
    ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.RECORD_KEY_PREFIX)
      ?.takeIf { it.isNotBlank() }
      ?.let { return it.trim().uppercase(Locale.US) }
    return if (PackageLockHelper.isVastuEntry(entry)) {
      if (entry.vastuRecordId > 0L) "VASTU:${entry.vastuRecordId}"
      else "VASTU-NAME:${entry.personName.trim().uppercase(Locale.US)}"
    } else {
      if (entry.chartId > 0L) "KUNDLI:${entry.chartId}"
      else "KUNDLI-NAME:${entry.personName.trim().uppercase(Locale.US)}"
    }
  }

  fun recordKeyForNewPurchase(
    isVastu: Boolean,
    chartId: Long,
    vastuRecordId: Long,
    personName: String,
  ): String = if (isVastu) {
    if (vastuRecordId > 0L) "VASTU:$vastuRecordId"
    else "VASTU-NAME:${personName.trim().uppercase(Locale.US)}"
  } else {
    if (chartId > 0L) "KUNDLI:$chartId"
    else "KUNDLI-NAME:${personName.trim().uppercase(Locale.US)}"
  }

  /**
   * Returns (priorCount, hasCompletedPriorCycle) for the given record so purchase flow can detect
   * repeat packages and trigger the Testimony popup for 3M/6M/1Y repeats.
   */
  fun inspectPriorRecordHistory(
    recordKey: String,
    allEntries: List<WaitingListEntity>,
    nowMillis: Long,
  ): Pair<Int, Boolean> {
    val matching = allEntries.filter { recordKeyForEntry(it) == recordKey }
    val hasCompletedPrior = matching.any { entry ->
      val startMillis = if (entry.isConfirmed && entry.confirmedAtMillis != null) {
        entry.confirmedAtMillis
      } else {
        entry.registeredAtMillis
      }
      SolutionClockCalculator.snapshot(startMillis, entry.durationDays, nowMillis).isCompleted
    }
    return matching.size to hasCompletedPrior
  }

  fun groupIdFromEmail(email: String): String {
    val normalized = email.trim().lowercase(Locale.US)
    if (normalized.isBlank()) return UNASSIGNED_GROUP_ID
    val hash = (abs(normalized.hashCode()) % 9000) + 1000
    val localPart = normalized.substringBefore("@").filter { it.isLetterOrDigit() }.uppercase(Locale.US)
    val prefix = localPart.take(3).padEnd(3, 'G')
    return "GRP-$prefix$hash"
  }

  fun promoterIdForGroup(groupId: String): String {
    val clean = groupId.trim().uppercase(Locale.US)
    if (clean.isBlank() || clean == UNASSIGNED_GROUP_ID) return "PRM-0000"
    val suffix = clean.removePrefix("GRP-").filter { it.isLetterOrDigit() }
    val hash = (abs("PROMOTER|$clean".hashCode()) % 900) + 100
    val tag = suffix.take(3).padEnd(3, 'P')
    return "PRM-$tag$hash"
  }

  fun isSchemeEligiblePackage(packageId: String, durationDays: Int): Boolean {
    val idLower = packageId.lowercase(Locale.US)
    return idLower == "three_months" ||
      idLower == "six_months" ||
      idLower == "one_year" ||
      durationDays >= 84
  }

  fun commissionPercentForSequence(oneBasedSequence: Int): Int = when {
    oneBasedSequence <= 0 -> 0
    oneBasedSequence <= SOCIETY_HELPER_THRESHOLD -> 10
    oneBasedSequence <= LIFE_CHANGER_THRESHOLD -> 20
    else -> 30
  }

  fun rankForCounts(
    isQualifiedPromoter: Boolean,
    qualifiedReferredCount: Int,
  ): PromoterRank = when {
    !isQualifiedPromoter -> PromoterRank.MEMBER
    qualifiedReferredCount > LIFE_CHANGER_THRESHOLD -> PromoterRank.LIFE_CHANGER // 31+ = 30%
    qualifiedReferredCount > SOCIETY_HELPER_THRESHOLD -> PromoterRank.SOCIETY_HELPER // 11-30 = 20%
    else -> PromoterRank.PROMOTER // 0-10 = 10%
  }

  fun resolveEntryGroupEmail(entry: WaitingListEntity): String {
    ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.GROUP_EMAIL_PREFIX)
      ?.takeIf { it.isNotBlank() }
      ?.let { return it.trim().lowercase(Locale.US) }
    return entry.emailAddress.trim().lowercase(Locale.US)
  }

  fun resolveEntryGroupId(entry: WaitingListEntity): String {
    ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.GROUP_ID_PREFIX)
      ?.takeIf { it.isNotBlank() }
      ?.let { return it.trim().uppercase(Locale.US) }
    val email = resolveEntryGroupEmail(entry)
    return if (email.isNotBlank()) groupIdFromEmail(email) else UNASSIGNED_GROUP_ID
  }

  fun resolveEntryPromoterRef(entry: WaitingListEntity): String {
    ClientIdentityHelper.extractField(entry.notes, ClientIdentityHelper.PROMOTER_REF_PREFIX)
      ?.takeIf { it.isNotBlank() }
      ?.let { return it.trim().uppercase(Locale.US) }
    ClientIdentityHelper.extractField(entry.birthDetails, ClientIdentityHelper.PROMOTER_REF_PREFIX)
      ?.takeIf { it.isNotBlank() }
      ?.let { return it.trim().uppercase(Locale.US) }
    return ""
  }

  fun extractPackageAmountInr(entry: WaitingListEntity): Int {
    SOLUTION_PACKAGES.firstOrNull { it.id.equals(entry.packageId, ignoreCase = true) }
      ?.let { pkg ->
        val parsed = entry.priceLabel.filter(Char::isDigit).toIntOrNull()
        return if (parsed != null && parsed > 0) parsed else pkg.amountInr
      }
    return entry.priceLabel.filter(Char::isDigit).toIntOrNull() ?: 0
  }

  fun generateGiftCouponCode(
    promoterId: String,
    sequence: Int,
    entryId: Long,
  ): String {
    val cleanPromoter = promoterId.removePrefix("PRM-").filter { it.isLetterOrDigit() }.take(4).padEnd(4, 'A')
    val hash = (abs("$promoterId|$sequence|$entryId".hashCode()) % 900) + 100
    val seqStr = sequence.toString().padStart(2, '0')
    return "GFT-$cleanPromoter-$seqStr$hash"
  }

  fun summaryForUser(
    entries: List<WaitingListEntity>,
    userEmail: String,
    nowMillis: Long = System.currentTimeMillis(),
  ): GroupPromoterSummary {
    val cleanEmail = userEmail.trim().lowercase(Locale.US)
    val groupId = groupIdFromEmail(cleanEmail)
    return buildGroupSummary(
      groupId = groupId,
      email = cleanEmail,
      allEntries = entries,
      nowMillis = nowMillis,
    )
  }

  fun computeAllGroupSummaries(
    entries: List<WaitingListEntity>,
    currentUserEmail: String = "",
    nowMillis: Long = System.currentTimeMillis(),
  ): List<GroupPromoterSummary> {
    val groupedById = linkedMapOf<String, MutableList<WaitingListEntity>>()
    entries.forEach { entry ->
      val gid = resolveEntryGroupId(entry)
      groupedById.getOrPut(gid) { mutableListOf() }.add(entry)
    }
    if (currentUserEmail.isNotBlank()) {
      val myGid = groupIdFromEmail(currentUserEmail)
      groupedById.getOrPut(myGid) { mutableListOf() }
    }

    return groupedById.map { (gid, groupEntries) ->
      val email = groupEntries.firstNotNullOfOrNull { resolveEntryGroupEmail(it).takeIf(String::isNotBlank) }
        ?: if (currentUserEmail.isNotBlank() && groupIdFromEmail(currentUserEmail) == gid) {
          currentUserEmail.trim().lowercase(Locale.US)
        } else {
          ""
        }
      buildGroupSummary(
        groupId = gid,
        email = email,
        allEntries = entries,
        nowMillis = nowMillis,
      )
    }.sortedWith(
      compareByDescending<GroupPromoterSummary> { it.isQualifiedPromoter }
        .thenByDescending { it.hasCompletedCycleAndRepeated3m }
        .thenByDescending { it.qualifiedReferredCount }
        .thenByDescending { it.purchasedUnderGroupCount }
        .thenBy { it.groupId },
    )
  }

  private fun buildGroupSummary(
    groupId: String,
    email: String,
    allEntries: List<WaitingListEntity>,
    nowMillis: Long,
  ): GroupPromoterSummary {
    val groupEntries = if (groupId == UNASSIGNED_GROUP_ID) {
      allEntries.filter { resolveEntryGroupId(it) == UNASSIGNED_GROUP_ID }
    } else {
      allEntries.filter { resolveEntryGroupId(it).equals(groupId, ignoreCase = true) }
    }

    val purchasedCount = groupEntries.size
    val threeMonthPlusCount = groupEntries.count { isSchemeEligiblePackage(it.packageId, it.durationDays) }
    val isFamilyDirect3mPlusEligible = groupId != UNASSIGNED_GROUP_ID &&
      threeMonthPlusCount >= MIN_PACKAGES_FOR_PROMOTER
    val isQualified = groupId != UNASSIGNED_GROUP_ID &&
      (purchasedCount >= MIN_PACKAGES_FOR_PROMOTER || isFamilyDirect3mPlusEligible)
    val promoterId = if (isQualified) promoterIdForGroup(groupId) else null

    // Compute repeat history from the same record within this group (backend commission tracking always runs)
    val repeatHistory = mutableListOf<RepeatPackageRecord>()
    var hasCompletedFirstCycleAndRepeated3m = false
    val entriesByRecord = groupEntries.groupBy { recordKeyForEntry(it) }
    entriesByRecord.forEach { (recordKey, records) ->
      val sorted = records.sortedBy { it.registeredAtMillis }
      if (sorted.size >= 2) {
        val first = sorted.first()
        val firstStart = if (first.isConfirmed && first.confirmedAtMillis != null) {
          first.confirmedAtMillis
        } else {
          first.registeredAtMillis
        }
        val firstCompleted = SolutionClockCalculator.snapshot(firstStart, first.durationDays, nowMillis).isCompleted

        for (i in 1 until sorted.size) {
          val current = sorted[i]
          val previous = sorted[i - 1]
          val prevStart = if (previous.isConfirmed && previous.confirmedAtMillis != null) {
            previous.confirmedAtMillis
          } else {
            previous.registeredAtMillis
          }
          val prevCompleted = SolutionClockCalculator.snapshot(prevStart, previous.durationDays, nowMillis).isCompleted
          val is3mPlus = isSchemeEligiblePackage(current.packageId, current.durationDays)
          if ((firstCompleted || prevCompleted) && is3mPlus) {
            hasCompletedFirstCycleAndRepeated3m = true
          }
          val testimony = ClientIdentityHelper.extractField(current.notes, ClientIdentityHelper.TESTIMONY_PREFIX).orEmpty()
          val refName = ClientIdentityHelper.extractField(current.notes, ClientIdentityHelper.REFERRER_NAME_PREFIX).orEmpty()
          val refId = resolveEntryPromoterRef(current)
          repeatHistory.add(
            RepeatPackageRecord(
              recordKey = recordKey,
              recordLabel = current.personName.ifBlank { recordKey },
              isVastu = PackageLockHelper.isVastuEntry(current),
              entry = current,
              repeatCycle = i + 1,
              previousPackageTitle = previous.packageTitle,
              testimony = testimony,
              referrerId = refId,
              referrerName = refName,
              isSchemeEligible3mPlus = is3mPlus,
            ),
          )
        }
      }
    }

    val referredEntries = if (promoterId != null) {
      allEntries
        .filter { entry ->
          val ref = resolveEntryPromoterRef(entry)
          ref.isNotBlank() && ref != "SELF" && ref.equals(promoterId, ignoreCase = true)
        }
        .sortedBy { it.registeredAtMillis }
    } else {
      emptyList()
    }

    var sequenceCounter = 0
    val referralRecords = referredEntries.map { entry ->
      val eligible = isSchemeEligiblePackage(entry.packageId, entry.durationDays)
      val seq = if (eligible) {
        sequenceCounter += 1
        sequenceCounter
      } else {
        0
      }
      val priceInr = extractPackageAmountInr(entry)
      val pct = if (eligible) commissionPercentForSequence(seq) else 0
      val bonusInr = if (eligible) ((priceInr * pct) / 100) else 0
      val couponCode = if (eligible && promoterId != null) {
        generateGiftCouponCode(promoterId, seq, entry.id)
      } else {
        "N/A"
      }
      val isVerified = entry.paymentConfirmed || entry.isConfirmed
      val statusText = when {
        !eligible -> "Not Eligible (Only 3M/6M/1Y)"
        isVerified -> "Gift Coupon Active"
        else -> "Pending Confirmation"
      }

      ReferralRecordItem(
        entryId = entry.id,
        clientId = ClientIdentityHelper.resolveClientId(entry),
        refereeName = entry.personName,
        packageTitle = entry.packageTitle,
        packagePriceInr = priceInr,
        durationDays = entry.durationDays,
        referralSequence = seq,
        commissionPercent = pct,
        bonusAmountInr = bonusInr,
        giftCouponCode = couponCode,
        isConfirmed = isVerified,
        isSchemeEligible = eligible,
        registeredAtMillis = entry.registeredAtMillis,
        statusLabel = statusText,
      )
    }

    val eligibleRecords = referralRecords.filter { it.isSchemeEligible }
    val qualifiedReferredCount = eligibleRecords.size
    val totalEarned = eligibleRecords.filter { it.isConfirmed }.sumOf { it.bonusAmountInr }
    val pendingBonus = eligibleRecords.filter { !it.isConfirmed }.sumOf { it.bonusAmountInr }
    val rank = rankForCounts(isQualified, qualifiedReferredCount)
    val memberNames = groupEntries.map { it.personName.trim() }.filter { it.isNotBlank() }.distinct()
    val selfDisplayName = memberNames.firstOrNull()
      ?: email.substringBefore("@").replaceFirstChar { it.uppercaseChar() }.ifBlank { "Astrolabe Client" }
    val rankDisplayUnlocked = hasCompletedFirstCycleAndRepeated3m || isFamilyDirect3mPlusEligible
    val isFullyQualifiedWithLink = isQualified && rankDisplayUnlocked && promoterId != null
    val referenceLink = if (isFullyQualifiedWithLink && promoterId != null) {
      buildReferenceLink(promoterId, selfDisplayName)
    } else {
      null
    }

    return GroupPromoterSummary(
      groupId = groupId,
      email = email,
      purchasedUnderGroupCount = purchasedCount,
      isQualifiedPromoter = isQualified,
      promoterId = promoterId,
      rank = rank,
      referredRecords = referralRecords.reversed(),
      qualifiedReferredCount = qualifiedReferredCount,
      totalBonusEarnedInr = totalEarned,
      pendingBonusInr = pendingBonus,
      memberNames = memberNames,
      hasCompletedCycleAndRepeated3m = hasCompletedFirstCycleAndRepeated3m,
      isFamilyDirect3mPlusEligible = isFamilyDirect3mPlusEligible,
      isRankDisplayVisible = rankDisplayUnlocked,
      isFullyQualifiedPromoterWithLink = isFullyQualifiedWithLink,
      referenceLink = referenceLink,
      repeatHistory = repeatHistory.sortedByDescending { it.entry.registeredAtMillis },
      selfDisplayName = selfDisplayName,
    )
  }
}
