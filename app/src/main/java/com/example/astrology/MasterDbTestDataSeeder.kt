package com.example.astrology

import com.example.data.BirthChartEntity
import com.example.data.ManualUpiRecordEntity
import com.example.data.UploadedPdfEntity
import com.example.data.VastuRecordEntity
import com.example.data.WaitingListEntity
import java.util.Locale

data class TestAccountGuide(
  val roleTitle: String,
  val name: String,
  val email: String,
  val groupId: String,
  val promoterId: String,
  val rankLabel: String,
  val signInType: String,
  val exploreHint: String,
)

data class MasterDbTestDataset(
  val waitingListEntries: List<WaitingListEntity>,
  val birthCharts: List<BirthChartEntity>,
  val vastuRecords: List<VastuRecordEntity>,
  val manualUpiRecords: List<ManualUpiRecordEntity>,
  val uploadedPdfs: List<UploadedPdfEntity>,
  val giftBonusTickets: List<GiftBonusTicket>,
  val lockedUpiRefs: Set<String>,
  val savedReports: List<SavedPredictiveReport>,
  val testAccounts: List<TestAccountGuide>,
  val promoterGroupId: String,
  val promoterId: String,
)

/**
 * Generates a realistic, deterministic 50-record end-to-end dataset covering every workflow:
 * - Parent Admin: 888healthcaresystems@gmail.com
 * - Primary Top-Rank Client / Promoter (30% Life Changer): bhuvneshgupta19@gmail.com
 * - Mid-Rank Demo Clients: anita.promoter10@gmail.com (10%), rajesh.helper20@gmail.com (Progress)
 * - 50 Master DB entries:
 *   6 Bhuvnesh own/family + 32 qualified referrals + 1 Starter ineligible
 *   + 4 Anita Kapoor + 4 Rajesh Malhotra + 3 edge cases (duplicate, unpaid waiting, commercial Vastu)
 * - Linked data: 6 Birth Charts, 4 Vastu Audits, 8 Manual UPI rows, 2 sample PDF metadata rows,
 *   4 Gift Bonus Tickets, locked UPI references, and 6 saved bilingual Kundli/Vastu reports.
 */
object MasterDbTestDataSeeder {

  const val PARENT_EMAIL = "888healthcaresystems@gmail.com"
  const val TEST_CLIENT_EMAIL = "bhuvneshgupta19@gmail.com"
  const val TEST_CLIENT_NAME = "Bhuvnesh Gupta"
  const val TEST_CLIENT_PHONE = "9876543210"

  const val ANITA_EMAIL = "anita.promoter10@gmail.com"
  const val ANITA_NAME = "Anita Kapoor"
  const val ANITA_PHONE = "9815501122"

  const val RAJESH_EMAIL = "rajesh.helper20@gmail.com"
  const val RAJESH_NAME = "Rajesh Malhotra"
  const val RAJESH_PHONE = "9815503344"

  private const val DAY_MS = 86_400_000L

  private val REFERRAL_NAMES = listOf(
    "Aarav Sharma", "Priya Verma", "Rakesh Jindal", "Neha Malhotra", "Vikram Kapoor",
    "Anjali Arora", "Sandeep Mehta", "Kavita Bansal", "Deepak Mittal", "Pooja Garg",
    "Amit Goel", "Ritu Aggarwal", "Manoj Khanna", "Swati Sood", "Rajesh Nair",
    "Nisha Sethi", "Karan Bhatia", "Meena Joshi", "Suresh Chauhan", "Divya Jain",
    "Harsh Tiwari", "Shalini Kapoor", "Gaurav Malhotra", "Seema Bedi", "Nitin Saxena",
    "Monika Grover", "Ashok Sharma", "Reema Arora", "Tarun Gupta", "Poonam Verma",
    "Vivek Bansal", "Komal Mehta",
  )

  fun buildFullDataset(
    nowMillis: Long = System.currentTimeMillis(),
    adminOwnerUserId: String = "",
  ): MasterDbTestDataset {
    val bhuvneshGid = GroupPromoterEngine.groupIdFromEmail(TEST_CLIENT_EMAIL)
    val bhuvneshPrmId = GroupPromoterEngine.promoterIdForGroup(bhuvneshGid)

    val anitaGid = GroupPromoterEngine.groupIdFromEmail(ANITA_EMAIL)
    val anitaPrmId = GroupPromoterEngine.promoterIdForGroup(anitaGid)

    val rajeshGid = GroupPromoterEngine.groupIdFromEmail(RAJESH_EMAIL)
    val rajeshPrmId = GroupPromoterEngine.promoterIdForGroup(rajeshGid)

    val entries = mutableListOf<WaitingListEntity>()
    val upiRecords = mutableListOf<ManualUpiRecordEntity>()
    val lockedRefs = mutableSetOf<String>()
    var serial = 1001

    // --- PART A: 6 Packages under Bhuvnesh's Group ID ---
    // 1. Completed Cycle 1 (120 days ago, 28 days)
    val c1Time = nowMillis - 120L * DAY_MS
    val c1Ref = "UPI4120000101"
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = TEST_CLIENT_NAME,
        birthDetails = "19/08/1984 · 09:30 · Chandigarh",
        packageId = "one_month",
        packageTitle = "2. One Month Pack",
        priceLabel = "Rs 400",
        durationDays = 28,
        phoneNumber = TEST_CLIENT_PHONE,
        whatsappNumber = TEST_CLIENT_PHONE,
        emailAddress = TEST_CLIENT_EMAIL,
        registeredAtMillis = c1Time,
        isConfirmed = true,
        confirmedAtMillis = c1Time,
        concernsSummary = "Career stability & mental clarity",
        notes = buildString {
          appendLine("Client ID: AST-26-BH1001")
          appendLine("Group ID: $bhuvneshGid")
          appendLine("Group Email: $TEST_CLIENT_EMAIL")
          appendLine("Promoter Ref: SELF")
          appendLine("Birth Accuracy: Accurate (Verified by Client)")
          appendLine("Record Key: KUNDLI-NAME:BHUVNESH GUPTA")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = c1Time,
        paymentReference = c1Ref,
        serialNumber = serial++,
      ),
    )
    lockedRefs.add(c1Ref)

    // 2. Repeat Cycle 2 (20 days ago, 1 Year Pack) WITH Testimony -> activates Rank Display & Referral Link!
    val c2Time = nowMillis - 20L * DAY_MS
    val c2Ref = "UPI4120000102"
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = TEST_CLIENT_NAME,
        birthDetails = "19/08/1984 · 09:30 · Chandigarh",
        packageId = "one_year",
        packageTitle = "5. One Year Pack",
        priceLabel = "Rs 3000",
        durationDays = 365,
        phoneNumber = TEST_CLIENT_PHONE,
        whatsappNumber = TEST_CLIENT_PHONE,
        emailAddress = TEST_CLIENT_EMAIL,
        registeredAtMillis = c2Time,
        isConfirmed = true,
        confirmedAtMillis = c2Time,
        concernsSummary = "Business growth & family harmony",
        notes = buildString {
          appendLine("Client ID: AST-26-BH1002")
          appendLine("Group ID: $bhuvneshGid")
          appendLine("Group Email: $TEST_CLIENT_EMAIL")
          appendLine("Promoter Ref: SELF")
          appendLine("Referrer Name: $TEST_CLIENT_NAME")
          appendLine("Repeat Package: Cycle 2 (from 2. One Month Pack)")
          appendLine("Record Key: KUNDLI-NAME:BHUVNESH GUPTA")
          appendLine("Testimony: Feeling much calmer, debt pressure reduced and business cashflow improved significantly!")
          appendLine("Birth Accuracy: Accurate (Verified by Client)")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = c2Time,
        paymentReference = c2Ref,
        serialNumber = serial++,
      ),
    )
    lockedRefs.add(c2Ref)

    // 3. Home Vastu Residence package under Bhuvnesh's Group ID
    val vTime = nowMillis - 18L * DAY_MS
    val vRef = "UPI4120000103"
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        vastuRecordId = 501L,
        personName = "$TEST_CLIENT_NAME (Home Vastu)",
        birthDetails = "Vastu Residence · House 142, Sector 18, Chandigarh",
        packageId = "six_months",
        packageTitle = "4. Six Months Pack",
        priceLabel = "Rs 1800",
        durationDays = 168,
        phoneNumber = TEST_CLIENT_PHONE,
        whatsappNumber = TEST_CLIENT_PHONE,
        emailAddress = TEST_CLIENT_EMAIL,
        registeredAtMillis = vTime,
        isConfirmed = true,
        confirmedAtMillis = vTime,
        concernsSummary = "VASTU TREATMENT REQUEST · Main Entry & Kitchen balance",
        notes = buildString {
          appendLine("Client ID: AST-26-BV1003")
          appendLine("Group ID: $bhuvneshGid")
          appendLine("Group Email: $TEST_CLIENT_EMAIL")
          appendLine("Promoter Ref: SELF")
          appendLine("Record Key: VASTU:501")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = vTime,
        paymentReference = vRef,
        serialNumber = serial++,
      ),
    )
    lockedRefs.add(vRef)

    // 4 & 5. Family members under Bhuvnesh's Group ID (completes 5/5 Promoter qualification!)
    val famMembers = listOf(
      Triple("Sunita Gupta", "three_months", "Rs 1000" to 84),
      Triple("Rohan Gupta", "three_months", "Rs 1000" to 84),
    )
    famMembers.forEachIndexed { idx, (name, pkgId, priceDur) ->
      val t = nowMillis - (14L - idx * 4L) * DAY_MS
      val ref = "UPI412000010${4 + idx}"
      entries.add(
        WaitingListEntity(
          chartId = -1L,
          personName = name,
          birthDetails = "${10 + idx}/05/1990 · 07:15 · Chandigarh",
          packageId = pkgId,
          packageTitle = "3. Three Months Pack",
          priceLabel = priceDur.first,
          durationDays = priceDur.second,
          phoneNumber = TEST_CLIENT_PHONE,
          whatsappNumber = TEST_CLIENT_PHONE,
          emailAddress = TEST_CLIENT_EMAIL,
          registeredAtMillis = t,
          isConfirmed = true,
          confirmedAtMillis = t,
          concernsSummary = "Health, focus & prosperity",
          notes = buildString {
            appendLine("Client ID: AST-26-FG${1004 + idx}")
            appendLine("Group ID: $bhuvneshGid")
            appendLine("Group Email: $TEST_CLIENT_EMAIL")
            appendLine("Promoter Ref: SELF")
            appendLine("Birth Accuracy: Accurate (Verified by Client)")
          }.trim(),
          paymentConfirmed = true,
          paymentConfirmedAtMillis = t,
          paymentReference = ref,
          serialNumber = serial++,
        ),
      )
      lockedRefs.add(ref)
    }

    // 6. Commercial Vastu Office package under Bhuvnesh's Group ID
    val commVastuRef = "UPI4550000502"
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        vastuRecordId = 502L,
        personName = "Sector 17 Office (Commercial Vastu)",
        birthDetails = "Vastu Commercial · SCO 48, Sector 17, Chandigarh",
        packageId = "one_year",
        packageTitle = "5. One Year Pack",
        priceLabel = "Rs 3000",
        durationDays = 365,
        phoneNumber = TEST_CLIENT_PHONE,
        whatsappNumber = TEST_CLIENT_PHONE,
        emailAddress = TEST_CLIENT_EMAIL,
        registeredAtMillis = nowMillis - 12L * DAY_MS,
        isConfirmed = true,
        confirmedAtMillis = nowMillis - 12L * DAY_MS,
        concernsSummary = "VASTU COMMERCIAL · Reception, Cashier & Cabin alignment",
        notes = buildString {
          appendLine("Client ID: AST-26-VC5002")
          appendLine("Group ID: $bhuvneshGid")
          appendLine("Group Email: $TEST_CLIENT_EMAIL")
          appendLine("Promoter Ref: SELF")
          appendLine("Record Key: VASTU:502")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = nowMillis - 12L * DAY_MS,
        paymentReference = commVastuRef,
        serialNumber = serial++,
      ),
    )
    lockedRefs.add(commVastuRef)
    upiRecords.add(
      ManualUpiRecordEntity(
        upiReference = commVastuRef,
        normalizedRef = commVastuRef,
        payerName = "$TEST_CLIENT_NAME (Office)",
        amountLabel = "Rs 3000",
        paymentDate = "13 Dec 2026",
        notes = "Commercial Vastu office package verified",
        sourcePdfName = "Dec_2026_UPI_Settlement_Part2.pdf",
        createdAtMillis = nowMillis - 12L * DAY_MS,
      ),
    )

    // --- PART B: 32 Qualified Referred Packages under Bhuvnesh (1–10: 10%, 11–30: 20%, 31–32: 30% LIFE CHANGER!) ---
    val pkgs = listOf(
      Triple("three_months", "3. Three Months Pack", "Rs 1000" to 84),
      Triple("six_months", "4. Six Months Pack", "Rs 1800" to 168),
      Triple("one_year", "5. One Year Pack", "Rs 3000" to 365),
    )
    REFERRAL_NAMES.forEachIndexed { idx, refName ->
      val seq = idx + 1 // 1..32
      val isPendingLast = (seq == 32) // keep #32 pending so user can test matching & 30% pending bonus!
      val pkg = when (seq) {
        31 -> pkgs[2] // one_year -> Rs 3000 * 30% = Rs 900
        32 -> pkgs[1] // six_months -> Rs 1800 * 30% = Rs 540 (pending)
        else -> pkgs[idx % pkgs.size]
      }
      val regTime = nowMillis - (90L - seq * 2L).coerceAtLeast(1L) * DAY_MS
      val email = "${refName.lowercase(Locale.US).replace(" ", ".")}@gmail.com"
      val gid = GroupPromoterEngine.groupIdFromEmail(email)
      val phone = "98100${(10000 + seq * 137)}"
      val upiRef = "UPI42200${(1000 + seq)}"

      entries.add(
        WaitingListEntity(
          chartId = -1L,
          personName = refName,
          birthDetails = "${(seq % 27) + 1}/0${(seq % 9) + 1}/19${80 + (seq % 20)} · 10:20 · Delhi",
          packageId = pkg.first,
          packageTitle = pkg.second,
          priceLabel = pkg.third.first,
          durationDays = pkg.third.second,
          phoneNumber = phone,
          whatsappNumber = phone,
          emailAddress = email,
          registeredAtMillis = regTime,
          isConfirmed = !isPendingLast,
          confirmedAtMillis = if (!isPendingLast) regTime else null,
          concernsSummary = "Referred by $TEST_CLIENT_NAME ($bhuvneshPrmId) · Ref #$seq",
          notes = buildString {
            appendLine("Client ID: AST-26-RF${1000 + seq}")
            appendLine("Group ID: $gid")
            appendLine("Group Email: $email")
            appendLine("Promoter Ref: $bhuvneshPrmId")
            appendLine("Referrer Name: $TEST_CLIENT_NAME")
            appendLine("Birth Accuracy: Accurate (Verified by Client)")
          }.trim(),
          paymentConfirmed = !isPendingLast,
          paymentConfirmedAtMillis = if (!isPendingLast) regTime else null,
          paymentReference = upiRef,
          serialNumber = if (!isPendingLast) serial++ else null,
        ),
      )

      if (!isPendingLast && seq >= 29) {
        lockedRefs.add(upiRef)
      }
      if (seq >= 30) {
        upiRecords.add(
          ManualUpiRecordEntity(
            upiReference = upiRef,
            normalizedRef = upiRef,
            payerName = refName,
            amountLabel = pkg.third.first,
            paymentDate = "24 Dec 2026",
            notes = if (isPendingLast) "Ready for 100% match test (30% Life Changer bonus)" else "Verified test statement",
            sourcePdfName = "Dec_2026_Bank_Statement_Part1.pdf",
            createdAtMillis = regTime,
          ),
        )
      }
    }

    // --- PART C: 1 Short Ineligible Referral under Bhuvnesh ---
    val inelTime = nowMillis - 3L * DAY_MS
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = "Sanjay Test (Starter)",
        birthDetails = "05/03/1995 · 06:45 · Ludhiana",
        packageId = "starter",
        packageTitle = "1. Starter Pack · 2 Weeks",
        priceLabel = "Rs 200",
        durationDays = 14,
        phoneNumber = "9811122334",
        whatsappNumber = "9811122334",
        emailAddress = "sanjay.starter@gmail.com",
        registeredAtMillis = inelTime,
        isConfirmed = true,
        confirmedAtMillis = inelTime,
        concernsSummary = "Short trial pack (ineligible for referral bonus)",
        notes = buildString {
          appendLine("Client ID: AST-26-ST1099")
          appendLine("Group ID: ${GroupPromoterEngine.groupIdFromEmail("sanjay.starter@gmail.com")}")
          appendLine("Group Email: sanjay.starter@gmail.com")
          appendLine("Promoter Ref: $bhuvneshPrmId")
          appendLine("Referrer Name: $TEST_CLIENT_NAME")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = inelTime,
        paymentReference = "UPI422009999",
        serialNumber = serial++,
      ),
    )

    // --- PART D: Mid-Rank Demo Client — Anita Kapoor (4 records, Promoter 10%) ---
    val anitaRef1 = "UPI4330000201"
    val anitaRef2 = "UPI4330000202"
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = ANITA_NAME,
        birthDetails = "14/11/1988 · 08:10 · Jaipur",
        packageId = "one_month",
        packageTitle = "2. One Month Pack",
        priceLabel = "Rs 400",
        durationDays = 28,
        phoneNumber = ANITA_PHONE,
        whatsappNumber = ANITA_PHONE,
        emailAddress = ANITA_EMAIL,
        registeredAtMillis = nowMillis - 90L * DAY_MS,
        isConfirmed = true,
        confirmedAtMillis = nowMillis - 90L * DAY_MS,
        concernsSummary = "Family harmony & job growth",
        notes = buildString {
          appendLine("Client ID: AST-26-AN2001")
          appendLine("Group ID: $anitaGid")
          appendLine("Group Email: $ANITA_EMAIL")
          appendLine("Promoter Ref: SELF")
          appendLine("Birth Accuracy: Accurate (Verified by Client)")
          appendLine("Record Key: KUNDLI-NAME:ANITA KAPOOR")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = nowMillis - 90L * DAY_MS,
        paymentReference = anitaRef1,
        serialNumber = serial++,
      ),
    )
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = ANITA_NAME,
        birthDetails = "14/11/1988 · 08:10 · Jaipur",
        packageId = "three_months",
        packageTitle = "3. Three Months Pack",
        priceLabel = "Rs 1000",
        durationDays = 84,
        phoneNumber = ANITA_PHONE,
        whatsappNumber = ANITA_PHONE,
        emailAddress = ANITA_EMAIL,
        registeredAtMillis = nowMillis - 30L * DAY_MS,
        isConfirmed = true,
        confirmedAtMillis = nowMillis - 30L * DAY_MS,
        concernsSummary = "Repeat cycle · Confidence & income growth",
        notes = buildString {
          appendLine("Client ID: AST-26-AN2002")
          appendLine("Group ID: $anitaGid")
          appendLine("Group Email: $ANITA_EMAIL")
          appendLine("Promoter Ref: SELF")
          appendLine("Repeat Package: Cycle 2 (from 2. One Month Pack)")
          appendLine("Record Key: KUNDLI-NAME:ANITA KAPOOR")
          appendLine("Testimony: Very practical Lal Kitab guidance — peace at home improved within weeks!")
          appendLine("Birth Accuracy: Accurate (Verified by Client)")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = nowMillis - 30L * DAY_MS,
        paymentReference = anitaRef2,
        serialNumber = serial++,
      ),
    )
    lockedRefs.add(anitaRef1)
    lockedRefs.add(anitaRef2)
    upiRecords.add(
      ManualUpiRecordEntity(
        upiReference = anitaRef2,
        normalizedRef = anitaRef2,
        payerName = ANITA_NAME,
        amountLabel = "Rs 1000",
        paymentDate = "25 Nov 2026",
        notes = "Anita Repeat Cycle 2 verified",
        sourcePdfName = "Dec_2026_Bank_Statement_Part1.pdf",
        createdAtMillis = nowMillis - 30L * DAY_MS,
      ),
    )

    // 3–5. Anita's Retail Shop Vastu + 2 family packages (completes 5/5 Promoter qualification!)
    val anitaExtras = listOf(
      Triple("$ANITA_NAME (Retail Shop Vastu)", "three_months", "Rs 1000" to 84),
      Triple("Neha Kapoor", "three_months", "Rs 1000" to 84),
      Triple("Kunal Kapoor", "three_months", "Rs 1000" to 84),
    )
    anitaExtras.forEachIndexed { idx, (name, pkgId, priceDur) ->
      val ref = "UPI433000020${3 + idx}"
      val t = nowMillis - (26L - idx * 3L) * DAY_MS
      entries.add(
        WaitingListEntity(
          chartId = -1L,
          vastuRecordId = if (idx == 0) 503L else -1L,
          personName = name,
          birthDetails = if (idx == 0) "Vastu Shop · Shop 12, MI Road, Jaipur" else "${14 + idx}/08/1992 · 09:40 · Jaipur",
          packageId = pkgId,
          packageTitle = "3. Three Months Pack",
          priceLabel = priceDur.first,
          durationDays = priceDur.second,
          phoneNumber = ANITA_PHONE,
          whatsappNumber = ANITA_PHONE,
          emailAddress = ANITA_EMAIL,
          registeredAtMillis = t,
          isConfirmed = true,
          confirmedAtMillis = t,
          concernsSummary = if (idx == 0) "VASTU SHOP · Entrance & Cash Counter" else "Family harmony & health",
          notes = buildString {
            appendLine("Client ID: AST-26-AN${2003 + idx}")
            appendLine("Group ID: $anitaGid")
            appendLine("Group Email: $ANITA_EMAIL")
            appendLine("Promoter Ref: SELF")
          }.trim(),
          paymentConfirmed = true,
          paymentConfirmedAtMillis = t,
          paymentReference = ref,
          serialNumber = serial++,
        ),
      )
      lockedRefs.add(ref)
    }

    val anitaReferrals = listOf(
      Triple("Meera Sethi", "three_months", "Rs 1000" to 84),
      Triple("Vikramaditya Jain", "six_months", "Rs 1800" to 168),
    )
    anitaReferrals.forEachIndexed { idx, (name, pkgId, priceDur) ->
      val ref = "UPI43300002${10 + idx}"
      val email = "${name.lowercase(Locale.US).replace(" ", ".")}@gmail.com"
      val t = nowMillis - (22L - idx * 5L) * DAY_MS
      entries.add(
        WaitingListEntity(
          chartId = -1L,
          personName = name,
          birthDetails = "${12 + idx}/04/1991 · 11:15 · Jaipur",
          packageId = pkgId,
          packageTitle = if (pkgId == "six_months") "4. Six Months Pack" else "3. Three Months Pack",
          priceLabel = priceDur.first,
          durationDays = priceDur.second,
          phoneNumber = "98200${22000 + idx}",
          whatsappNumber = "98200${22000 + idx}",
          emailAddress = email,
          registeredAtMillis = t,
          isConfirmed = true,
          confirmedAtMillis = t,
          concernsSummary = "Referred by $ANITA_NAME ($anitaPrmId) · 10% tier demo",
          notes = buildString {
            appendLine("Client ID: AST-26-AR${2100 + idx}")
            appendLine("Group ID: ${GroupPromoterEngine.groupIdFromEmail(email)}")
            appendLine("Group Email: $email")
            appendLine("Promoter Ref: $anitaPrmId")
            appendLine("Referrer Name: $ANITA_NAME")
          }.trim(),
          paymentConfirmed = true,
          paymentConfirmedAtMillis = t,
          paymentReference = ref,
          serialNumber = serial++,
        ),
      )
      lockedRefs.add(ref)
    }

    // --- PART E: Mid-Rank Demo Client — Rajesh Malhotra (4 records, Repeat / Progress demo) ---
    val rajeshRef1 = "UPI4440000301"
    val rajeshRef2 = "UPI4440000302"
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = RAJESH_NAME,
        birthDetails = "03/02/1981 · 16:40 · Pune",
        packageId = "one_month",
        packageTitle = "2. One Month Pack",
        priceLabel = "Rs 400",
        durationDays = 28,
        phoneNumber = RAJESH_PHONE,
        whatsappNumber = RAJESH_PHONE,
        emailAddress = RAJESH_EMAIL,
        registeredAtMillis = nowMillis - 100L * DAY_MS,
        isConfirmed = true,
        confirmedAtMillis = nowMillis - 100L * DAY_MS,
        concernsSummary = "Partnership clarity & property timing",
        notes = buildString {
          appendLine("Client ID: AST-26-RJ3001")
          appendLine("Group ID: $rajeshGid")
          appendLine("Group Email: $RAJESH_EMAIL")
          appendLine("Promoter Ref: SELF")
          appendLine("Birth Accuracy: Accurate (Verified by Client)")
          appendLine("Record Key: KUNDLI-NAME:RAJESH MALHOTRA")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = nowMillis - 100L * DAY_MS,
        paymentReference = rajeshRef1,
        serialNumber = serial++,
      ),
    )
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = RAJESH_NAME,
        birthDetails = "03/02/1981 · 16:40 · Pune",
        packageId = "six_months",
        packageTitle = "4. Six Months Pack",
        priceLabel = "Rs 1800",
        durationDays = 168,
        phoneNumber = RAJESH_PHONE,
        whatsappNumber = RAJESH_PHONE,
        emailAddress = RAJESH_EMAIL,
        registeredAtMillis = nowMillis - 45L * DAY_MS,
        isConfirmed = true,
        confirmedAtMillis = nowMillis - 45L * DAY_MS,
        concernsSummary = "Repeat 6M · Business expansion & health",
        notes = buildString {
          appendLine("Client ID: AST-26-RJ3002")
          appendLine("Group ID: $rajeshGid")
          appendLine("Group Email: $RAJESH_EMAIL")
          appendLine("Promoter Ref: SELF")
          appendLine("Repeat Package: Cycle 2 (from 2. One Month Pack)")
          appendLine("Record Key: KUNDLI-NAME:RAJESH MALHOTRA")
          appendLine("Testimony: Accurate dasha timeline helped us close our Pune office lease smoothly.")
          appendLine("Birth Accuracy: Accurate (Verified by Client)")
        }.trim(),
        paymentConfirmed = true,
        paymentConfirmedAtMillis = nowMillis - 45L * DAY_MS,
        paymentReference = rajeshRef2,
        serialNumber = serial++,
      ),
    )
    lockedRefs.add(rajeshRef1)
    lockedRefs.add(rajeshRef2)
    upiRecords.add(
      ManualUpiRecordEntity(
        upiReference = rajeshRef2,
        normalizedRef = rajeshRef2,
        payerName = RAJESH_NAME,
        amountLabel = "Rs 1800",
        paymentDate = "10 Nov 2026",
        notes = "Rajesh Repeat 6M verified",
        sourcePdfName = "Dec_2026_UPI_Settlement_Part2.pdf",
        createdAtMillis = nowMillis - 45L * DAY_MS,
      ),
    )

    // --- PART F: 2 Edge-Case Records (Flagged Duplicate Ref, Unpaid Waiting) ---
    // 1. Flagged Duplicate UPI ref (collides with Bhuvnesh's locked c1Ref!)
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = "Karan Duplicate Test",
        birthDetails = "18/06/1990 · 13:00 · Noida",
        packageId = "three_months",
        packageTitle = "3. Three Months Pack",
        priceLabel = "Rs 1000",
        durationDays = 84,
        phoneNumber = "9811998877",
        whatsappNumber = "9811998877",
        emailAddress = "karan.duplicate@gmail.com",
        registeredAtMillis = nowMillis - 2L * DAY_MS,
        isConfirmed = false,
        confirmedAtMillis = null,
        concernsSummary = "Edge Case: Reused locked UPI Ref (Flagged Red Duplicate)",
        notes = buildString {
          appendLine("Client ID: AST-26-ED9001")
          appendLine("Group ID: ${GroupPromoterEngine.groupIdFromEmail("karan.duplicate@gmail.com")}")
          appendLine("Group Email: karan.duplicate@gmail.com")
          appendLine("Promoter Ref: SELF")
        }.trim(),
        paymentConfirmed = false,
        paymentConfirmedAtMillis = null,
        paymentReference = c1Ref,
        isDuplicateRef = true,
        serialNumber = null,
      ),
    )
    upiRecords.add(
      ManualUpiRecordEntity(
        upiReference = c1Ref,
        normalizedRef = c1Ref,
        payerName = "Karan Duplicate Test",
        amountLabel = "Rs 1000",
        paymentDate = "23 Dec 2026",
        notes = "Collision test — matches already locked $c1Ref",
        sourcePdfName = "Dec_2026_UPI_Settlement_Part2.pdf",
        createdAtMillis = nowMillis - 2L * DAY_MS,
      ),
    )

    // 2. Unpaid Waiting Record
    entries.add(
      WaitingListEntity(
        chartId = -1L,
        personName = "Devika Waiting Test",
        birthDetails = "27/09/1994 · 05:50 · Ambala",
        packageId = "one_month",
        packageTitle = "2. One Month Pack",
        priceLabel = "Rs 400",
        durationDays = 28,
        phoneNumber = "9811887766",
        whatsappNumber = "9811887766",
        emailAddress = "devika.waiting@gmail.com",
        registeredAtMillis = nowMillis - 1L * DAY_MS,
        isConfirmed = false,
        confirmedAtMillis = null,
        concernsSummary = "Edge Case: Unpaid waiting record (no UPI ref submitted yet)",
        notes = buildString {
          appendLine("Client ID: AST-26-ED9002")
          appendLine("Group ID: ${GroupPromoterEngine.groupIdFromEmail("devika.waiting@gmail.com")}")
          appendLine("Group Email: devika.waiting@gmail.com")
          appendLine("Promoter Ref: SELF")
        }.trim(),
        paymentConfirmed = false,
        paymentConfirmedAtMillis = null,
        paymentReference = "",
        serialNumber = null,
      ),
    )

    // --- PART G: 6 Saved Birth Charts (accurate birth data for Kundli/Dasha/Varshaphal/Transits) ---
    val birthCharts = listOf(
      BirthChartEntity(
        name = TEST_CLIENT_NAME,
        year = 1984, month = 8, day = 19, hour = 9, minute = 30, utcOffsetMinutes = 330,
        latitude = 30.7333, longitude = 76.7794, locationName = "Chandigarh, India",
        notes = "Accurate · Top-Rank Life Changer 30% test chart",
        createdAtMillis = nowMillis - 120L * DAY_MS,
        ownerUserId = adminOwnerUserId,
        phoneNumber = TEST_CLIENT_PHONE,
      ),
      BirthChartEntity(
        name = "Sunita Gupta",
        year = 1990, month = 5, day = 10, hour = 7, minute = 15, utcOffsetMinutes = 330,
        latitude = 30.7333, longitude = 76.7794, locationName = "Chandigarh, India",
        notes = "Accurate · Bhuvnesh Group family member",
        createdAtMillis = nowMillis - 14L * DAY_MS,
        ownerUserId = adminOwnerUserId,
        phoneNumber = TEST_CLIENT_PHONE,
      ),
      BirthChartEntity(
        name = "Rohan Gupta",
        year = 1991, month = 5, day = 11, hour = 7, minute = 45, utcOffsetMinutes = 330,
        latitude = 30.7333, longitude = 76.7794, locationName = "Chandigarh, India",
        notes = "Accurate · Bhuvnesh Group family member",
        createdAtMillis = nowMillis - 10L * DAY_MS,
        ownerUserId = adminOwnerUserId,
        phoneNumber = TEST_CLIENT_PHONE,
      ),
      BirthChartEntity(
        name = ANITA_NAME,
        year = 1988, month = 11, day = 14, hour = 8, minute = 10, utcOffsetMinutes = 330,
        latitude = 26.9124, longitude = 75.7873, locationName = "Jaipur, India",
        notes = "Accurate · Promoter 10% mid-rank demo chart",
        createdAtMillis = nowMillis - 90L * DAY_MS,
        ownerUserId = adminOwnerUserId,
        phoneNumber = ANITA_PHONE,
      ),
      BirthChartEntity(
        name = RAJESH_NAME,
        year = 1981, month = 2, day = 3, hour = 16, minute = 40, utcOffsetMinutes = 330,
        latitude = 18.5204, longitude = 73.8567, locationName = "Pune, India",
        notes = "Accurate · Repeat 6M progress demo chart",
        createdAtMillis = nowMillis - 100L * DAY_MS,
        ownerUserId = adminOwnerUserId,
        phoneNumber = RAJESH_PHONE,
      ),
      BirthChartEntity(
        name = "Aarav Sharma",
        year = 1994, month = 3, day = 18, hour = 10, minute = 20, utcOffsetMinutes = 330,
        latitude = 28.6139, longitude = 77.2090, locationName = "New Delhi, India",
        notes = "Accurate · Bhuvnesh Referral #1",
        createdAtMillis = nowMillis - 88L * DAY_MS,
        ownerUserId = adminOwnerUserId,
        phoneNumber = "9810010137",
      ),
    )

    // --- PART H: 4 Saved Vastu Property Audits ---
    val vastuRecords = listOf(
      VastuRecordEntity(
        id = 0L,
        ownerUserId = adminOwnerUserId,
        name = "$TEST_CLIENT_NAME · Home Residence",
        address = "House 142 | Ground | Sector 18 | Chandigarh | Punjab | India",
        contactNumber = TEST_CLIENT_PHONE,
        facingCode = "S",
        facingNameEn = "South (S5 Yama)",
        facingNameHi = "दक्षिण (S5 यम)",
        azimuthDegrees = 182.0f,
        accuracyLabelEn = "High Accuracy (Green)",
        latitude = 30.7333, longitude = 76.7794,
        createdAtMillis = nowMillis - 18L * DAY_MS,
      ),
      VastuRecordEntity(
        id = 0L,
        ownerUserId = adminOwnerUserId,
        name = "Sector 17 Commercial Office",
        address = "SCO 48 | 2nd Floor | Sector 17 Plaza | Chandigarh | Punjab | India",
        contactNumber = TEST_CLIENT_PHONE,
        facingCode = "E",
        facingNameEn = "East (E4 Indra)",
        facingNameHi = "पूर्व (E4 इंद्र)",
        azimuthDegrees = 86.0f,
        accuracyLabelEn = "High Accuracy (Green)",
        latitude = 30.7415, longitude = 76.7821,
        createdAtMillis = nowMillis - 12L * DAY_MS,
      ),
      VastuRecordEntity(
        id = 0L,
        ownerUserId = adminOwnerUserId,
        name = "Anita Kapoor · Retail Shop",
        address = "Shop 12 | Ground | MI Road | Jaipur | Rajasthan | India",
        contactNumber = ANITA_PHONE,
        facingCode = "N",
        facingNameEn = "North (N4 Bhallat)",
        facingNameHi = "उत्तर (N4 भल्लाट)",
        azimuthDegrees = 354.0f,
        accuracyLabelEn = "High Accuracy (Green)",
        latitude = 26.9157, longitude = 75.8190,
        createdAtMillis = nowMillis - 8L * DAY_MS,
      ),
      VastuRecordEntity(
        id = 0L,
        ownerUserId = adminOwnerUserId,
        name = "Rajesh Malhotra · Design Studio",
        address = "Unit 304 | 3rd Floor | Baner Road | Pune | Maharashtra | India",
        contactNumber = RAJESH_PHONE,
        facingCode = "W",
        facingNameEn = "West (W4 Pushpadanta)",
        facingNameHi = "पश्चिम (W4 पुष्पदंत)",
        azimuthDegrees = 268.0f,
        accuracyLabelEn = "Medium Accuracy (Yellow)",
        latitude = 18.5590, longitude = 73.7868,
        createdAtMillis = nowMillis - 6L * DAY_MS,
      ),
    )

    // --- PART I: 2 Sample Uploaded Payment PDF Statement Metadata Rows ---
    val uploadedPdfs = listOf(
      UploadedPdfEntity(
        serialNumber = 1,
        uriString = "seed://statement/dec_2026_part1",
        displayName = "Dec_2026_Bank_Statement_Part1.pdf (Seed Sample)",
        uploadedAtMillis = nowMillis - 4L * DAY_MS,
      ),
      UploadedPdfEntity(
        serialNumber = 2,
        uriString = "seed://statement/dec_2026_part2",
        displayName = "Dec_2026_UPI_Settlement_Part2.pdf (Seed Sample)",
        uploadedAtMillis = nowMillis - 1L * DAY_MS,
      ),
    )

    // --- PART J: 4 Gift Bonus Tickets (2 Pending + 2 Resolved with locked refs) ---
    val paidRef1 = "UPI4990007771"
    val paidRef2 = "UPI4990008882"
    lockedRefs.add(paidRef1)
    lockedRefs.add(paidRef2)
    upiRecords.add(
      ManualUpiRecordEntity(
        upiReference = paidRef1,
        normalizedRef = paidRef1,
        payerName = "AstrolabE Payout (Bhuvnesh)",
        amountLabel = "Rs 1000",
        paymentDate = "11 Dec 2026",
        notes = "Resolved Gift Bonus Ticket GB-000-2026",
        sourcePdfName = "Dec_2026_UPI_Settlement_Part2.pdf",
        createdAtMillis = nowMillis - 14L * DAY_MS,
      ),
    )

    val tickets = listOf(
      GiftBonusTicket(
        id = "ticket_test_pending_1",
        ticketNumber = "GB-001-2026",
        clientName = TEST_CLIENT_NAME,
        groupId = bhuvneshGid,
        promoterId = bhuvneshPrmId,
        clientEmail = TEST_CLIENT_EMAIL,
        whatsappNumber = TEST_CLIENT_PHONE,
        requestedAmountInr = 1500,
        couponCodesSummary = "GFT-LIFE-3101, GFT-LIFE-3002",
        clientUpiId = "bhuvneshgupta19@okaxis",
        clientNote = "Pending payout request — resolve with UPI ref to trigger WhatsApp!",
        status = GiftBonusTicketStatus.PENDING,
        createdAtMillis = nowMillis - 2L * DAY_MS,
      ),
      GiftBonusTicket(
        id = "ticket_test_pending_2",
        ticketNumber = "GB-002-2026",
        clientName = TEST_CLIENT_NAME,
        groupId = bhuvneshGid,
        promoterId = bhuvneshPrmId,
        clientEmail = TEST_CLIENT_EMAIL,
        whatsappNumber = TEST_CLIENT_PHONE,
        requestedAmountInr = 900,
        couponCodesSummary = "GFT-LIFE-3100",
        clientUpiId = "bhuvneshgupta19@okaxis",
        clientNote = "Referral #31 (30% Life Changer · Rs 3000 One Year Pack bonus)",
        status = GiftBonusTicketStatus.PENDING,
        createdAtMillis = nowMillis - 1L * DAY_MS,
      ),
      GiftBonusTicket(
        id = "ticket_test_resolved_1",
        ticketNumber = "GB-000-2026",
        clientName = TEST_CLIENT_NAME,
        groupId = bhuvneshGid,
        promoterId = bhuvneshPrmId,
        clientEmail = TEST_CLIENT_EMAIL,
        whatsappNumber = TEST_CLIENT_PHONE,
        requestedAmountInr = 1000,
        couponCodesSummary = "GFT-PROM-0101, GFT-PROM-0202",
        clientUpiId = "bhuvneshgupta19@okaxis",
        clientNote = "Initial promoter bonus payout",
        status = GiftBonusTicketStatus.RESOLVED,
        paymentUpiRefNo = paidRef1,
        createdAtMillis = nowMillis - 15L * DAY_MS,
        resolvedAtMillis = nowMillis - 14L * DAY_MS,
      ),
      GiftBonusTicket(
        id = "ticket_test_resolved_anita",
        ticketNumber = "GB-003-2026",
        clientName = ANITA_NAME,
        groupId = anitaGid,
        promoterId = anitaPrmId,
        clientEmail = ANITA_EMAIL,
        whatsappNumber = ANITA_PHONE,
        requestedAmountInr = 280,
        couponCodesSummary = "GFT-PROM-2101, GFT-PROM-2102",
        clientUpiId = "anita.kapoor@okhdfcbank",
        clientNote = "10% Promoter payout (Rs 100 + Rs 180)",
        status = GiftBonusTicketStatus.RESOLVED,
        paymentUpiRefNo = paidRef2,
        createdAtMillis = nowMillis - 9L * DAY_MS,
        resolvedAtMillis = nowMillis - 8L * DAY_MS,
      ),
    )

    // --- PART K: 6 Saved Bilingual Reports (Kundli Lal Kitab, Vastu 16/32, Favorable Directions) ---
    val reports = listOf(
      SavedPredictiveReport(
        id = "test_kundli_report_bhuvnesh",
        chartId = -1L,
        clientName = TEST_CLIENT_NAME,
        groupId = bhuvneshGid,
        promoterId = bhuvneshPrmId,
        birthSummary = "19/08/1984 · 09:30 · Chandigarh",
        generatedAtMillis = nowMillis - 5L * DAY_MS,
        savedAtMillis = nowMillis - 5L * DAY_MS,
        redProblemsCount = 4,
        greenSupportCount = 8,
        tickedProblemIds = listOf("natal_saturn", "transit_rahu"),
        tickedProblemTitles = listOf("Saturn (Shani) in 6th House", "Transit Rahu across Lagna"),
        remediesSummary = listOf(
          "Lal Kitab — Shani (Saturn) Upay / लाल किताब — शनि उपाय: Shadow donation (chhaya daan) & mustard oil diya on Saturday / शनिवार को सरसों तेल में छाया दान करें।",
          "Lal Kitab — Rahu Upay / लाल किताब — राहु उपाय: Keep square silver piece in wallet & feed birds bajra / बटुए में चाँदी का चौकोर टुकड़ा रखें और पक्षियों को बाजरा डालें।",
        ),
        fullSummaryText = buildString {
          appendLine("ASTROLABLE — WEAK KUNDLI PREDICTIVE REPORT / कमजोर कुंडली विश्लेषण रिपोर्ट")
          appendLine("Client / ग्राहक: $TEST_CLIENT_NAME | Group: $bhuvneshGid | Promoter: $bhuvneshPrmId")
          appendLine("Birth / जन्म: 19/08/1984 · 09:30 · Chandigarh (Accurate / सटीक)")
          appendLine("Problems (Red / समस्याएँ): 4 | Supportive (Green / सकारात्मक): 8")
          appendLine("SUGGESTED LAL KITAB REMEDIES / सुझाए गए लाल किताब उपाय:")
          appendLine("• Shani (शनि): See face in mustard oil bowl on Saturday & donate / छाया दान करें।")
          appendLine("• Rahu (राहु): Keep solid square silver piece in wallet / चाँदी का चौकोर टुकड़ा रखें।")
        }.trim(),
      ),
      SavedPredictiveReport(
        id = "test_vastu_report_bhuvnesh",
        chartId = -1L,
        clientName = TEST_CLIENT_NAME,
        groupId = bhuvneshGid,
        promoterId = bhuvneshPrmId,
        birthSummary = "VASTU 16-Zone & 32-Entry Audit (5 items)",
        generatedAtMillis = nowMillis - 3L * DAY_MS,
        savedAtMillis = nowMillis - 3L * DAY_MS,
        redProblemsCount = 2,
        greenSupportCount = 3,
        tickedProblemIds = listOf("toilet_1", "main_entry"),
        tickedProblemTitles = listOf("Toilet 1 (NE)", "Main Entry (S5)"),
        remediesSummary = listOf(
          "Toilet 1 (NE) — Vedic: Rock salt bowl | MahaVastu: 3-sided blue tape strip | Feng Shui: Lucky bamboo & crystal",
          "Main Entry (S5 Yama) — Vedic: Swastika & diya | MahaVastu: Red/copper strip | Feng Shui: 6-rod metal wind chime",
        ),
        fullSummaryText = buildString {
          appendLine("VASTU 16-ZONE & 32-ENTRY AUDIT REPORT / वास्तु 16-दिशा व 32-द्वार रिपोर्ट")
          appendLine("Client / ग्राहक: $TEST_CLIENT_NAME | Group: $bhuvneshGid | Promoter: $bhuvneshPrmId")
          appendLine("[RED] Main Entry (182° · S5 Yama) — Inauspicious / अशुभ")
          appendLine("[RED] Toilet 1 (42° · NE Ishanya) — Critical Defect / गंभीर दोष")
          appendLine("[GREEN] Toilet 2 (292° · WNW) — Balanced / संतुलित")
          appendLine("[GREEN] Kitchen Burner (136° · SE Agneya) — Optimal / उत्तम")
          appendLine("[GREEN] Master Bedroom (224° · SW Nairutya) — Optimal / उत्तम")
        }.trim(),
      ),
      SavedPredictiveReport(
        id = "test_vastu_favorable_bhuvnesh",
        chartId = -1L,
        clientName = TEST_CLIENT_NAME,
        groupId = bhuvneshGid,
        promoterId = bhuvneshPrmId,
        birthSummary = "VASTU Favorable Directions Guide (5 items)",
        generatedAtMillis = nowMillis - 2L * DAY_MS,
        savedAtMillis = nowMillis - 2L * DAY_MS,
        redProblemsCount = 0,
        greenSupportCount = 12,
        tickedProblemIds = emptyList(),
        tickedProblemTitles = listOf(
          "Main Entry → N4 Bhallat / E4 Indra",
          "Toilet 1 → SSW / WNW",
          "Kitchen Burner → SE / SSE",
        ),
        remediesSummary = listOf(
          "Main Entry: Best N4 Bhallat [348.8° – 360.0°] / E4 Indra [78.8° – 90.0°]",
          "Toilet 1: Best SSW [191.25° – 213.75°] / WNW [281.25° – 303.75°]",
          "Kitchen Burner: Best SE [123.75° – 146.25°]",
        ),
        fullSummaryText = buildString {
          appendLine("VASTU FAVORABLE DIRECTIONS & COMPASS GUIDE / शुभ दिशाएँ एवं कम्पास डिग्री गाइड")
          appendLine("Client / ग्राहक: $TEST_CLIENT_NAME")
          appendLine("1. Main Entry / मुख्य द्वार → N4 Bhallat [348.8°–360°], E4 Indra [78.8°–90°]")
          appendLine("2. Toilet / शौचालय → SSW [191.25°–213.75°], WNW [281.25°–303.75°]")
          appendLine("3. Kitchen Burner / चूल्हा → SE [123.75°–146.25°], SSE [146.25°–168.75°]")
        }.trim(),
      ),
      SavedPredictiveReport(
        id = "test_kundli_report_anita",
        chartId = -1L,
        clientName = ANITA_NAME,
        groupId = anitaGid,
        promoterId = anitaPrmId,
        birthSummary = "14/11/1988 · 08:10 · Jaipur",
        generatedAtMillis = nowMillis - 11L * DAY_MS,
        savedAtMillis = nowMillis - 11L * DAY_MS,
        redProblemsCount = 2,
        greenSupportCount = 10,
        tickedProblemIds = listOf("natal_mars"),
        tickedProblemTitles = listOf("Mars (Mangal) aspecting 4th House"),
        remediesSummary = listOf(
          "Lal Kitab — Mangal (Mars) Upay / मंगल उपाय: Keep honey in earthen pot & avoid anger on Tuesday / मंगलवार को मिट्टी के बर्तन में शहद रखें।",
        ),
        fullSummaryText = "ASTROLABLE — WEAK KUNDLI (LAL KITAB) / कमजोर कुंडली\nClient / ग्राहक: $ANITA_NAME | Group: $anitaGid\nProblems (Red): 2 | Support (Green): 10",
      ),
      SavedPredictiveReport(
        id = "test_vastu_report_anita",
        chartId = -1L,
        clientName = ANITA_NAME,
        groupId = anitaGid,
        promoterId = anitaPrmId,
        birthSummary = "VASTU 16-Zone Retail Shop Audit (3 items)",
        generatedAtMillis = nowMillis - 7L * DAY_MS,
        savedAtMillis = nowMillis - 7L * DAY_MS,
        redProblemsCount = 1,
        greenSupportCount = 2,
        tickedProblemIds = listOf("cash_counter"),
        tickedProblemTitles = listOf("Cash Counter placement (SE)"),
        remediesSummary = listOf(
          "Cash Counter — Vedic: Keep facing North | MahaVastu: Green plant accent in N zone",
        ),
        fullSummaryText = "VASTU RETAIL SHOP AUDIT / दुकान वास्तु रिपोर्ट\nClient / ग्राहक: $ANITA_NAME | N4 Bhallat Main Entry (354° Green)",
      ),
      SavedPredictiveReport(
        id = "test_kundli_report_rajesh",
        chartId = -1L,
        clientName = RAJESH_NAME,
        groupId = rajeshGid,
        promoterId = rajeshPrmId,
        birthSummary = "03/02/1981 · 16:40 · Pune",
        generatedAtMillis = nowMillis - 13L * DAY_MS,
        savedAtMillis = nowMillis - 13L * DAY_MS,
        redProblemsCount = 3,
        greenSupportCount = 9,
        tickedProblemIds = listOf("dasha_ketu"),
        tickedProblemTitles = listOf("Ketu Antardasha focus fluctuation"),
        remediesSummary = listOf(
          "Lal Kitab — Ketu Upay / केतु उपाय: Donate black-white blanket & feed stray dogs / काला-सफेद कंबल दान करें और कुत्तों को रोटी दें।",
        ),
        fullSummaryText = "ASTROLABLE — WEAK KUNDLI (LAL KITAB) / कमजोर कुंडली\nClient / ग्राहक: $RAJESH_NAME | Group: $rajeshGid\nProblems (Red): 3 | Support (Green): 9",
      ),
    )

    // --- PART L: In-App Test Accounts Explorer Guide ---
    val testAccounts = listOf(
      TestAccountGuide(
        roleTitle = "Parent Admin (Master DB)",
        name = "AstrolabE Admin",
        email = PARENT_EMAIL,
        groupId = "MASTER-ADMIN",
        promoterId = "N/A",
        rankLabel = "Full Access · Seed/Reseed/Resolve",
        signInType = "Real Google Sign-In",
        exploreHint = "All 50 records, Backup/Restore, Reseed (50), Tickets, PDF Statements, Duplicate Locks, Excel/Word/PDF exports.",
      ),
      TestAccountGuide(
        roleTitle = "Top-Rank Client (30%)",
        name = TEST_CLIENT_NAME,
        email = TEST_CLIENT_EMAIL,
        groupId = bhuvneshGid,
        promoterId = bhuvneshPrmId,
        rankLabel = "Life Changer · 30% (32 referrals)",
        signInType = "Real Google Sign-In",
        exploreHint = "Own 6 records (incl. 1Y repeat + testimony, Home & Office Vastu), 32 qualified referrals, 1 Starter ineligible, 2 Pending Tickets, 3 Saved Reports (Download Locked).",
      ),
      TestAccountGuide(
        roleTitle = "Mid-Rank Demo Client (10%)",
        name = ANITA_NAME,
        email = ANITA_EMAIL,
        groupId = anitaGid,
        promoterId = anitaPrmId,
        rankLabel = "Promoter · 10% (5/5 own + 2 referrals)",
        signInType = "Master DB Demo ID",
        exploreHint = "Inspect inside Master DB → Group ID Database: 5/5 qualified packages, repeat 3M with testimony, 2 qualified referrals, 1 resolved payout ticket, 2 saved reports.",
      ),
      TestAccountGuide(
        roleTitle = "Progress Demo Client",
        name = RAJESH_NAME,
        email = RAJESH_EMAIL,
        groupId = rajeshGid,
        promoterId = rajeshPrmId,
        rankLabel = "Member · Repeat 6M (2/5 own packages)",
        signInType = "Master DB Demo ID",
        exploreHint = "Inspect inside Master DB → Group ID Database: completed 1M + repeated 6M with testimony, 2/5 packages toward Promoter qualification, saved Kundli report.",
      ),
    )

    return MasterDbTestDataset(
      waitingListEntries = entries,
      birthCharts = birthCharts,
      vastuRecords = vastuRecords,
      manualUpiRecords = upiRecords,
      uploadedPdfs = uploadedPdfs,
      giftBonusTickets = tickets,
      lockedUpiRefs = lockedRefs,
      savedReports = reports,
      testAccounts = testAccounts,
      promoterGroupId = bhuvneshGid,
      promoterId = bhuvneshPrmId,
    )
  }
}
