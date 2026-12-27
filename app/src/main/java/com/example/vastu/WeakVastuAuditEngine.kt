package com.example.vastu

import com.example.astrology.SavedPredictiveReport
import java.util.Locale
import java.util.UUID

enum class StairsDirection(val labelEn: String, val labelHi: String) {
  CLOCKWISE("Clockwise (Right Turn Ascending)", "दक्षिणावर्त (ऊपर चढ़ते समय दाईं ओर मुड़ना)"),
  ANTICLOCKWISE("Anticlockwise (Left Turn Ascending)", "वामावर्त (ऊपर चढ़ते समय बाईं ओर मुड़ना)"),
}

enum class VastuItemType(
  val titleEn: String,
  val titleHi: String,
  val guideNoteEn: String = "",
  val guideNoteHi: String = "",
  val isEntryGate: Boolean = false,
  val isRepeatable: Boolean = true,
  val idealZones: Set<String> = emptySet(),
  val avoidZones: Set<String> = emptySet(),
) {
  MAIN_ENTRY(
    titleEn = "Main Entry",
    titleHi = "मुख्य प्रवेश द्वार",
    guideNoteEn = "Stand INSIDE the home facing OUT toward the main gate and hold the phone flat.",
    guideNoteHi = "घर के अंदर खड़े होकर मुख्य द्वार की ओर मुंह करें और फोन को सीधा (फ्लैट) रखें।",
    isEntryGate = true,
    isRepeatable = false,
  ),
  OTHER_ENTRY(
    titleEn = "Other Entry Gate",
    titleHi = "अन्य प्रवेश द्वार",
    guideNoteEn = "Stand INSIDE facing OUT toward this secondary gate.",
    guideNoteHi = "अंदर से इस अन्य द्वार की ओर मुंह करके डिग्री लें।",
    isEntryGate = true,
    isRepeatable = true,
  ),
  BEDROOM(
    titleEn = "Bed",
    titleHi = "बेड (बिस्तर)",
    idealZones = setOf("SW", "S", "NW", "W", "NNW"),
    avoidZones = setOf("ESE", "SSW", "WNW", "NE", "SE"),
  ),
  TOILET(
    titleEn = "Toilet Seat",
    titleHi = "टॉयलेट सीट",
    idealZones = setOf("SSW", "WNW", "ESE"),
    avoidZones = setOf("NE", "NNE", "N", "SW", "SE", "E", "WSW", "W"),
  ),
  BATHROOM_TAPS(
    titleEn = "Bathroom Taps",
    titleHi = "बाथरूम नल (पानी के स्रोत)",
    idealZones = setOf("N", "NNE", "NE", "ENE", "E", "NW"),
    avoidZones = setOf("SE", "SSE", "S", "SW"),
  ),
  KITCHEN_TAPS(
    titleEn = "Kitchen Taps",
    titleHi = "रसोई के नल / सिंक",
    idealZones = setOf("N", "NNE", "NE", "E", "NW"),
    avoidZones = setOf("SE", "SSE", "S", "SW"),
  ),
  KITCHEN_BURNER(
    titleEn = "Kitchen Burner (Stove)",
    titleHi = "रसोई का चूल्हा / बर्नर",
    idealZones = setOf("SE", "SSE", "S", "E"),
    avoidZones = setOf("N", "NNE", "NE", "SW", "WNW", "SSW"),
  ),
  MANDIR(
    titleEn = "Prayer Place / Mandir",
    titleHi = "पूजा स्थान / मंदिर",
    idealZones = setOf("NE", "NNE", "E", "N", "W"),
    avoidZones = setOf("SSW", "SW", "SE", "WNW", "ESE", "S"),
  ),
  INVERTER(
    titleEn = "Inverter",
    titleHi = "इन्वर्टर",
    idealZones = setOf("SE", "SSE", "S", "NW"),
    avoidZones = setOf("NE", "NNE", "N", "SW"),
  ),
  WATER_TANK(
    titleEn = "Water Tank",
    titleHi = "पानी की टंकी",
    guideNoteEn = "Take compass reading from the GROUND FLOOR standing directly beneath/in line with the tank.",
    guideNoteHi = "भूतल (ग्राउंड फ्लोर) से टंकी की सही दिशा में खड़े होकर डिग्री लें।",
    idealZones = setOf("W", "NW", "SW", "S", "N", "NE"),
    avoidZones = setOf("SE", "SSE", "ESE"),
  ),
  GENERATOR(
    titleEn = "Generator",
    titleHi = "जनरेटर",
    guideNoteEn = "Take compass reading from the GROUND FLOOR facing the generator placement from center.",
    guideNoteHi = "भूतल (ग्राउंड फ्लोर) के केंद्र से जनरेटर की दिशा की डिग्री लें।",
    idealZones = setOf("SE", "SSE", "NW", "S"),
    avoidZones = setOf("NE", "NNE", "N", "SW", "WSW"),
  ),
  REFRIGERATOR(
    titleEn = "Refrigerator",
    titleHi = "रेफ्रिजरेटर (फ्रिज)",
    idealZones = setOf("SE", "SSE", "W", "NW", "S"),
    avoidZones = setOf("NE", "NNE", "SW"),
  ),
  CLOTHES_PRESS(
    titleEn = "Clothes Press Area",
    titleHi = "कपड़े प्रेस करने की जगह",
    idealZones = setOf("SE", "SSE", "ESE", "NW", "W"),
    avoidZones = setOf("NE", "NNE", "SW"),
  ),
  STUDY_TABLE(
    titleEn = "Study Table",
    titleHi = "अध्ययन मेज (स्टडी टेबल)",
    idealZones = setOf("WSW", "NE", "E", "N", "W"),
    avoidZones = setOf("SSW", "WNW", "ESE", "SE"),
  ),
  SERVANT_ROOM(
    titleEn = "Servant Room",
    titleHi = "नौकर कक्ष (सर्वेंट रूम)",
    idealZones = setOf("NW", "SE", "WNW", "ENE"),
    avoidZones = setOf("SW", "NE", "NNE"),
  ),
  GUEST_ROOM_TABLE(
    titleEn = "Guest Room Table",
    titleHi = "गेस्ट रूम टेबल",
    idealZones = setOf("NW", "ENE", "E", "W"),
    avoidZones = setOf("SW", "SSW", "WNW"),
  ),
  DINING_TABLE(
    titleEn = "Dining Table",
    titleHi = "डाइनिंग टेबल",
    idealZones = setOf("W", "E", "ENE", "NW", "S", "SSE"),
    avoidZones = setOf("SSW", "WNW", "NE", "SW"),
  ),
  STORE(
    titleEn = "Store Room",
    titleHi = "स्टोर रूम",
    idealZones = setOf("SW", "S", "W", "NW", "SSW"),
    avoidZones = setOf("NE", "NNE", "N", "E"),
  ),
  PARKING(
    titleEn = "Parking Vehicle Place",
    titleHi = "वाहन पार्किंग स्थान",
    idealZones = setOf("NW", "SE", "ENE", "E", "N", "W"),
    avoidZones = setOf("NE", "SW", "SSW"),
  ),
  MEDICINES(
    titleEn = "Medicines Store Area",
    titleHi = "दवाइयाँ रखने का स्थान",
    idealZones = setOf("NNE", "NE", "N", "E"),
    avoidZones = setOf("SSW", "SW", "SE", "WNW", "ESE"),
  ),
  GYM(
    titleEn = "Gym / Workout Area",
    titleHi = "जिम / व्यायाम क्षेत्र",
    idealZones = setOf("SSE", "S", "SE", "NW", "W"),
    avoidZones = setOf("NE", "NNE", "SSW", "WNW"),
  ),
  HEAVY_GOODS(
    titleEn = "Heavy Goods",
    titleHi = "भारी सामान",
    idealZones = setOf("SW", "S", "W", "SSW"),
    avoidZones = setOf("NE", "NNE", "N", "ENE", "E"),
  ),
  MIRROR(
    titleEn = "Looking Mirror",
    titleHi = "दर्पण (शीशा)",
    idealZones = setOf("N", "NNE", "NE", "E", "ENE", "NNW"),
    avoidZones = setOf("SE", "SSE", "S", "SW", "SSW"),
  ),
  STAIRS(
    titleEn = "Stairs",
    titleHi = "सीढ़ियाँ (जीना)",
    guideNoteEn = "Select Clockwise or Anticlockwise ascending direction (animated guide shown).",
    guideNoteHi = "सीढ़ियाँ ऊपर चढ़ते समय दक्षिणावर्त (Clockwise) या वामावर्त (Anticlockwise) चुनें।",
    idealZones = setOf("SW", "S", "W", "SSE", "NW"),
    avoidZones = setOf("NE", "NNE", "N", "ENE"),
  ),
  CORNER_EXTENDED(
    titleEn = "Corner Extended",
    titleHi = "कोना बढ़ा हुआ",
    guideNoteEn = "A corner that protrudes OUTSIDE your home's normal rectangle. Watch the animated guide & measure its compass degree from center.",
    guideNoteHi = "घर की सामान्य चौकोर सीमा से बाहर निकला कोना। एनिमेटेड गाइड देखें और केंद्र से इस कोने की डिग्री लें।",
    isRepeatable = true,
    idealZones = setOf("NE", "NNE", "ENE"),
    avoidZones = setOf("SE", "SSE", "SW", "SSW", "WSW", "NW", "WNW", "NNW"),
  ),
  CORNER_CUT(
    titleEn = "Corner Cut",
    titleHi = "कोना कटा हुआ",
    guideNoteEn = "A missing corner notched INSIDE your home's normal rectangle. Watch the animated guide & measure its compass degree from center.",
    guideNoteHi = "घर की सामान्य चौकोर सीमा से अंदर की ओर कटा/गायब कोना। एनिमेटेड गाइड देखें और केंद्र से इसकी डिग्री लें।",
    isRepeatable = true,
    idealZones = emptySet(),
    avoidZones = setOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"),
  ),
  OTHER(
    titleEn = "Others",
    titleHi = "अन्य (कृपया लिखें)",
    guideNoteEn = "Tap to specify the item name before capturing its degree.",
    guideNoteHi = "डिग्री लेने से पहले कृपया वस्तु/स्थान का नाम लिखें।",
    idealZones = setOf("N", "NE", "E", "SW", "W", "NW"),
    avoidZones = setOf("SSW", "WNW", "ESE"),
  ),
}

data class VastuCheckedItem(
  val id: String = UUID.randomUUID().toString(),
  val type: VastuItemType,
  val instanceNumber: Int = 1,
  val customLabel: String = "",
  val degree: Float? = null,
  val accuracyIsGreen: Boolean = false,
  val accuracyLabel: String = "",
  val stairsDirection: StairsDirection? = null,
) {
  val displayLabel: String
    get() {
      val base = if (type == VastuItemType.OTHER && customLabel.isNotBlank()) {
        customLabel.trim()
      } else {
        type.titleEn
      }
      return if (instanceNumber > 1 || (type.isRepeatable && base.equals("Toilet Seat", ignoreCase = true))) {
        "$base $instanceNumber"
      } else {
        base
      }
    }

  val hasDegree: Boolean
    get() = degree != null
}

data class FavorableDirectionOption(
  val labelEn: String,
  val labelHi: String,
  val degreeRangeText: String,
  val centerDegree: Float,
  val priorityRank: Int,
  val reasonEn: String,
  val reasonHi: String,
)

data class VastuAuditFinding(
  val id: String,
  val itemLabel: String,
  val type: VastuItemType,
  val degree: Float,
  val accuracyIsGreen: Boolean,
  val accuracyLabel: String,
  val zone: VastuZoneInfo,
  val entryGate: VastuEntryGate?,
  val stairsDirection: StairsDirection?,
  val isProblem: Boolean, // true = Red, false = Green
  val statusTag: String,
  val vedicOutput: String,
  val mahaVastuOutput: String,
  val remedyVedic: String,
  val remedyMahaVastu: String,
  val remedyFengShui: String,
  val favorableOptions: List<FavorableDirectionOption> = emptyList(),
)

data class RequiredVastuProduct(
  val id: String,
  val categoryId: String,
  val categoryTitle: String,
  val productName: String,
  val varietyLabel: String,
  val quantity: Int,
  val directionCode: String,
  val reasonEn: String,
  val reasonHi: String,
  val optionNote: String = "",
  val isFallbackIfCantShift: Boolean = false,
  val isUniversal: Boolean = false,
  val isStrongNegativity: Boolean = false,
)

data class WeakVastuAuditReport(
  val id: String = UUID.randomUUID().toString(),
  val clientName: String,
  val generatedAtMillis: Long = System.currentTimeMillis(),
  val findings: List<VastuAuditFinding>,
  val recommendedProducts: List<RequiredVastuProduct> = emptyList(),
) {
  val redProblems: List<VastuAuditFinding>
    get() = findings.filter { it.isProblem }

  val greenSupport: List<VastuAuditFinding>
    get() = findings.filter { !it.isProblem }

  val entryGateFindings: List<VastuAuditFinding>
    get() = findings.filter { it.entryGate != null }
}

object WeakVastuAuditEngine {

  /** Normalize any angle to [0, 360). */
  fun normalizeDegree(deg: Float): Float = ((deg % 360f) + 360f) % 360f

  /** Exact 16-zone MahaVastu / Vedic direction (22.5° each, North centered at 0°). */
  fun zoneForDegree(deg: Float): VastuZoneInfo {
    val norm = normalizeDegree(deg)
    val idx = (((norm + 11.25f) / 22.5f).toInt()) % 16
    return VASTU_16_ZONES[idx]
  }

  /**
   * Exact 32 Pada Main Entry Gate (11.25° each):
   * North = 315°–45° (N1–N8), East = 45°–135° (E1–E8),
   * South = 135°–225° (S1–S8), West = 225°–315° (W1–W8).
   */
  fun entryGateForDegree(deg: Float): VastuEntryGate {
    val norm = normalizeDegree(deg)
    val shifted = (norm + 45f) % 360f
    val idx = (shifted / 11.25f).toInt().coerceIn(0, 31)
    return VASTU_32_ENTRY_GATES[idx]
  }

  /** Assign sequential numbers (Toilet 1, Toilet 2, ...) whenever an item type repeats. */
  fun renumberItems(items: List<VastuCheckedItem>): List<VastuCheckedItem> {
    val countsByKey = mutableMapOf<String, Int>()
    val totalByKey = items.groupingBy { keyFor(it) }.eachCount()
    return items.map { item ->
      val key = keyFor(item)
      val nextNum = (countsByKey[key] ?: 0) + 1
      countsByKey[key] = nextNum
      val finalNum = if ((totalByKey[key] ?: 0) > 1) nextNum else 1
      item.copy(instanceNumber = finalNum)
    }
  }

  private fun keyFor(item: VastuCheckedItem): String =
    if (item.type == VastuItemType.OTHER) {
      "OTHER_${item.customLabel.trim().lowercase(Locale.US)}"
    } else {
      item.type.name
    }

  fun generateReport(
    items: List<VastuCheckedItem>,
    clientName: String,
  ): WeakVastuAuditReport {
    val numbered = renumberItems(items.filter { it.degree != null })
    val findings = numbered.map { evaluateItem(it) }
    val products = buildRequiredProductsList(findings)
    return WeakVastuAuditReport(
      clientName = clientName.ifBlank { "Client" },
      findings = findings,
      recommendedProducts = products,
    )
  }

  /** Color suggestion per 16-zone rule: White for North & North-East (NOT Blue). */
  fun colorForZone(zoneCode: String): String = when (zoneCode.uppercase(Locale.US)) {
    "N", "NNE", "NNW", "NE" -> "White"
    "ENE", "E", "ESE" -> "Green"
    "SE", "SSE", "S" -> "Red"
    "SSW", "SW", "WSW" -> "Yellow"
    else -> "White" // W, WNW, NW
  }

  /** Metal variety matching VastuProductCatalogueDefaults strips/wire/helix varieties. */
  fun metalForZone(zoneCode: String): String = when (zoneCode.uppercase(Locale.US)) {
    "N", "NNE", "NNW", "NE" -> "Aluminium"
    "ENE", "E", "ESE" -> "S.Steel"
    "SE", "SSE", "S" -> "Copper"
    "SSW", "SW", "WSW" -> "Brass"
    else -> "Iron" // W, WNW, NW
  }

  /** Swastik variety for each auspicious side (both Non-Frame & Framed available). */
  fun swastikVarietyForSide(side: String): String = when (side.uppercase(Locale.US)) {
    "N" -> "Aluminium Swastik"
    "E" -> "Stainless Steel Swastik"
    "S" -> "Copper Swastik"
    else -> "Brass Swastik"
  }

  /** Virtual Entry Opener variety matching VastuProductCatalogueDefaults. */
  fun virtualEntryOpenerVarietyForSide(side: String): String = when (side.uppercase(Locale.US)) {
    "N" -> "North N3-N4"
    "E" -> "East E3-E4"
    "S" -> "South S3-S4"
    else -> "West W3-W4"
  }

  private fun sideFromZone(zoneCode: String): String = when (zoneCode.uppercase(Locale.US)) {
    "NNW", "N", "NNE", "NE" -> "N"
    "ENE", "E", "ESE" -> "E"
    "SE", "SSE", "S", "SSW" -> "S"
    else -> "W"
  }

  /** Strong negativity trigger for Metal Helix remedy. */
  fun isStrongNegativity(finding: VastuAuditFinding): Boolean {
    if (!finding.isProblem) return false
    val z = finding.zone.code.uppercase(Locale.US)
    return when (finding.type) {
      VastuItemType.TOILET -> z in setOf("NE", "NNE", "N", "SW", "SE", "E")
      VastuItemType.HEAVY_GOODS -> z in setOf("N", "NNE", "NE", "ENE", "E")
      VastuItemType.KITCHEN_BURNER -> z in setOf("N", "NNE", "NE", "SW")
      VastuItemType.CORNER_CUT -> z in setOf("NE", "SW", "N", "SE")
      VastuItemType.MANDIR -> z in setOf("SSW", "SW", "WNW")
      VastuItemType.MAIN_ENTRY, VastuItemType.OTHER_ENTRY ->
        finding.entryGate?.status == GateStatus.INAUSPICIOUS && z in setOf("S", "SSW", "SW", "SE", "WNW")
      VastuItemType.STAIRS -> z in setOf("NE", "NNE", "N") ||
        (finding.stairsDirection == StairsDirection.ANTICLOCKWISE && z in finding.type.avoidZones)
      else -> false
    }
  }

  /** Builds the complete itemized Required Vastu Products List from audit findings. */
  fun buildRequiredProductsList(findings: List<VastuAuditFinding>): List<RequiredVastuProduct> {
    val items = mutableListOf<RequiredVastuProduct>()

    findings.filter { it.isProblem }.forEach { f ->
      val zoneCode = f.zone.code
      val color = colorForZone(zoneCode)
      val metal = metalForZone(zoneCode)
      val side = f.entryGate?.side ?: sideFromZone(zoneCode)

      when (f.type) {
        VastuItemType.HEAVY_GOODS -> {
          items += RequiredVastuProduct(
            id = "heavy_${f.id}",
            categoryId = "triangle_plate_9",
            categoryTitle = "9 Triangle Plate",
            productName = "9 Triangle Plate (3×3 in)",
            varietyLabel = color,
            quantity = 2,
            directionCode = zoneCode,
            reasonEn = "${f.itemLabel} in $zoneCode — first shift to SW (225°). If shifting is not possible, install 2 pcs of $color 9 Triangle Plate.",
            reasonHi = "$zoneCode में भारी सामान — पहले दक्षिण-पश्चिम (SW · 225°) में शिफ्ट करें। संभव न हो तो 2 नग $color 9 त्रिकोण प्लेट लगाएँ।",
            optionNote = "Fallback if shifting is not possible",
            isFallbackIfCantShift = true,
          )
        }
        VastuItemType.MIRROR, VastuItemType.INVERTER, VastuItemType.STUDY_TABLE, VastuItemType.PARKING -> {
          items += RequiredVastuProduct(
            id = "plate1_${f.id}",
            categoryId = "triangle_plate_9",
            categoryTitle = "9 Triangle Plate",
            productName = "9 Triangle Plate (3×3 in)",
            varietyLabel = color,
            quantity = 1,
            directionCode = zoneCode,
            reasonEn = "${f.itemLabel} in wrong zone $zoneCode — place 1 pc nearby in $color color.",
            reasonHi = "गलत दिशा $zoneCode में ${f.type.titleHi} — पास में 1 नग $color 9 त्रिकोण प्लेट लगाएँ।",
          )
        }
        VastuItemType.BATHROOM_TAPS, VastuItemType.KITCHEN_TAPS, VastuItemType.TOILET -> {
          items += RequiredVastuProduct(
            id = "plate2_${f.id}",
            categoryId = "triangle_plate_9",
            categoryTitle = "9 Triangle Plate",
            productName = "9 Triangle Plate (3×3 in)",
            varietyLabel = color,
            quantity = 2,
            directionCode = zoneCode,
            reasonEn = "${f.itemLabel} in wrong zone $zoneCode — install 2 pcs in $color color.",
            reasonHi = "गलत दिशा $zoneCode में ${f.type.titleHi} — 2 नग $color 9 त्रिकोण प्लेट लगाएँ।",
          )
        }
        VastuItemType.KITCHEN_BURNER, VastuItemType.BEDROOM -> {
          items += RequiredVastuProduct(
            id = "plate4_${f.id}",
            categoryId = "triangle_plate_9",
            categoryTitle = "9 Triangle Plate",
            productName = "9 Triangle Plate (3×3 in)",
            varietyLabel = color,
            quantity = 4,
            directionCode = zoneCode,
            reasonEn = "${f.itemLabel} in wrong zone $zoneCode — install 4 pcs in $color color.",
            reasonHi = "गलत दिशा $zoneCode में ${f.type.titleHi} — 4 नग $color 9 त्रिकोण प्लेट लगाएँ।",
          )
        }
        VastuItemType.MANDIR -> {
          items += RequiredVastuProduct(
            id = "pyr81_${f.id}",
            categoryId = "triangle_pyramid_81_3x3",
            categoryTitle = "81 Triangle Pyramid (3×3)",
            productName = "81 Triangle Pyramid (3×3 in)",
            varietyLabel = color,
            quantity = 2,
            directionCode = zoneCode,
            reasonEn = "Wrong Puja / Mandir place in $zoneCode — place 2 pcs in $color color.",
            reasonHi = "गलत दिशा $zoneCode में पूजा स्थान/मंदिर — 2 नग $color 81 त्रिकोण पिरामिड (3×3) लगाएँ।",
          )
        }
        VastuItemType.MAIN_ENTRY, VastuItemType.OTHER_ENTRY -> {
          val sideMetal = when (side.uppercase(Locale.US)) {
            "N" -> "Aluminium"
            "E" -> "S.Steel"
            "S" -> "Copper"
            else -> "Iron"
          }
          val openerVariety = virtualEntryOpenerVarietyForSide(side)
          val pairedSwastik = swastikVarietyForSide(side)
          items += RequiredVastuProduct(
            id = "strip_${f.id}",
            categoryId = "vastu_strips",
            categoryTitle = "Vastu Strips",
            productName = "Vastu Strips (8 ft · 0.3 mm)",
            varietyLabel = sideMetal,
            quantity = 2,
            directionCode = f.entryGate?.code ?: zoneCode,
            reasonEn = "Defective ${f.itemLabel} (${f.entryGate?.code ?: zoneCode}) — block using 2 pcs $sideMetal Vastu Strips.",
            reasonHi = "दोषपूर्ण ${f.type.titleHi} (${f.entryGate?.code ?: zoneCode}) — 2 नग $sideMetal वास्तु स्ट्रिप से ब्लॉक करें।",
          )
          items += RequiredVastuProduct(
            id = "opener_${f.id}",
            categoryId = "virtual_entry_opener",
            categoryTitle = "Virtual Entry Opener",
            productName = "Virtual Entry Opener",
            varietyLabel = openerVariety,
            quantity = 1,
            directionCode = openerVariety,
            reasonEn = "Open auspicious energy for defective ${f.itemLabel} (${f.entryGate?.code ?: zoneCode}) paired with $pairedSwastik.",
            reasonHi = "दोषपूर्ण द्वार (${f.entryGate?.code ?: zoneCode}) हेतु $openerVariety वर्चुअल एंट्री ओपनर + $pairedSwastik लगाएँ।",
            optionNote = "Pair with $pairedSwastik (Non-Frame or Framed)",
          )
        }
        VastuItemType.CORNER_CUT, VastuItemType.CORNER_EXTENDED -> {
          val defectLabel = if (f.type == VastuItemType.CORNER_CUT) "Corner Cut" else "Corner Extended"
          items += RequiredVastuProduct(
            id = "wire_${f.id}",
            categoryId = "vastu_wire",
            categoryTitle = "Vastu Wire",
            productName = "Vastu Wire (20 ft · 0.3 mm)",
            varietyLabel = metal,
            quantity = 1,
            directionCode = zoneCode,
            reasonEn = "$defectLabel in $zoneCode — install 1 pc $metal Vastu Wire to balance boundary energy.",
            reasonHi = "$zoneCode में ${f.type.titleHi} — सीमा संतुलन के लिए 1 नग $metal वास्तु वायर लगाएँ।",
          )
        }
        else -> Unit
      }

      if (isStrongNegativity(f)) {
        items += RequiredVastuProduct(
          id = "helix_${f.id}",
          categoryId = "metal_helix",
          categoryTitle = "Metal Helix",
          productName = "Metal Helix",
          varietyLabel = metal,
          quantity = 1,
          directionCode = zoneCode,
          reasonEn = "Strong negativity (${f.itemLabel} in $zoneCode) — install 1 pc $metal Metal Helix.",
          reasonHi = "गंभीर नकारात्मकता ($zoneCode में ${f.type.titleHi}) — 1 नग $metal मेटल हेलिक्स लगाएँ।",
          isStrongNegativity = true,
        )
      }
    }

    // Universal recommendation for EVERY client: 4 Swastik for the 4 auspicious entry gate directions
    val universalGates = listOf(
      Triple("N", "North N3-N4", "Aluminium Swastik"),
      Triple("E", "East E3-E4", "Stainless Steel Swastik"),
      Triple("S", "South S3-S4", "Copper Swastik"),
      Triple("W", "West W3-W4", "Brass Swastik"),
    )
    universalGates.forEach { (side, gateDir, variety) ->
      items += RequiredVastuProduct(
        id = "universal_swastik_$side",
        categoryId = "swastik_non_frame",
        categoryTitle = "Swastik (Non Frame / Framed)",
        productName = "Swastik — Auspicious Gate",
        varietyLabel = variety,
        quantity = 1,
        directionCode = gateDir,
        reasonEn = "Recommended for everyone at auspicious entry $gateDir (total 4 Swastiks for home).",
        reasonHi = "सभी घरों के लिए शुभ द्वार $gateDir पर 1 स्वास्तिक (कुल 4 स्वास्तिक)।",
        optionNote = "Both options available: Non-Frame & Framed",
        isUniversal = true,
      )
    }

    return items
  }

  private fun evaluateItem(item: VastuCheckedItem): VastuAuditFinding {
    val deg = normalizeDegree(item.degree ?: 0f)
    val zone = zoneForDegree(deg)
    val gate = if (item.type.isEntryGate) entryGateForDegree(deg) else null

    // Special case: Entry gates use the 32-Pada table
    if (gate != null) {
      val isBad = gate.status == GateStatus.INAUSPICIOUS
      val isMixed = gate.status == GateStatus.MIXED
      val statusTag = when (gate.status) {
        GateStatus.AUSPICIOUS -> "AUSPICIOUS GATE"
        GateStatus.MIXED -> "MIXED GATE"
        GateStatus.INAUSPICIOUS -> "DEFECTIVE GATE"
      }
      val (remVedic, remMaha, remFeng) = gateRemedies(gate, zone)
      return VastuAuditFinding(
        id = item.id,
        itemLabel = item.displayLabel,
        type = item.type,
        degree = deg,
        accuracyIsGreen = item.accuracyIsGreen,
        accuracyLabel = item.accuracyLabel,
        zone = zone,
        entryGate = gate,
        stairsDirection = null,
        isProblem = isBad || isMixed,
        statusTag = statusTag,
        vedicOutput = "${gate.code} ${gate.deityEn} (${gate.deityHi}): ${gate.consequenceEn}\nहिंदी: ${gate.consequenceHi}",
        mahaVastuOutput = "Zone ${zone.code} (${zone.nameEn} / ${zone.nameHi} · ${zone.elementEn}): ${zone.attributeEn} / ${zone.attributeHi}. Gate: ${gate.code} (${gate.status.labelEn} / ${gate.status.labelHi}).",
        remedyVedic = remVedic,
        remedyMahaVastu = remMaha,
        remedyFengShui = remFeng,
        favorableOptions = favorableOptionsForType(item.type),
      )
    }

    // Special case: Stairs evaluate BOTH direction zone AND clockwise/anticlockwise turn
    if (item.type == VastuItemType.STAIRS) {
      val antiClockwise = item.stairsDirection == StairsDirection.ANTICLOCKWISE
      val zoneBad = zone.code in item.type.avoidZones
      val isProblem = antiClockwise || zoneBad
      val statusTag = when {
        antiClockwise && zoneBad -> "HIGH DEFECT (ZONE + TURN)"
        antiClockwise -> "ANTICLOCKWISE DEFECT"
        zoneBad -> "ZONE DEFECT"
        else -> "BALANCED STAIRS"
      }
      val turnText = item.stairsDirection?.let { "Turn: ${it.labelEn}." } ?: "Turn: Not specified."
      val vedic = buildString {
        append(turnText)
        append(" ")
        if (antiClockwise) {
          append("Anticlockwise stairs disturb Prana flow, causing career delays, fatigue, and family stress.")
        } else {
          append("Clockwise stairs support smooth ascending energy and steady progress.")
        }
        if (zoneBad) {
          append(" Placed in ${zone.code} (${zone.nameEn}) — heavy stairs block ${zone.attributeEn}.")
        }
      }
      val maha = "16-Zone ${zone.code} (${zone.elementEn}): ${
        if (isProblem) "Creates imbalance in ${zone.attributeEn}." else "Supports stability and grounding in ${zone.attributeEn}."
      }"
      val (rv, rm, rf) = itemRemedies(item.type, zone, isProblem, antiClockwise)
      return VastuAuditFinding(
        id = item.id,
        itemLabel = item.displayLabel,
        type = item.type,
        degree = deg,
        accuracyIsGreen = item.accuracyIsGreen,
        accuracyLabel = item.accuracyLabel,
        zone = zone,
        entryGate = null,
        stairsDirection = item.stairsDirection,
        isProblem = isProblem,
        statusTag = statusTag,
        vedicOutput = vedic,
        mahaVastuOutput = maha,
        remedyVedic = rv,
        remedyMahaVastu = rm,
        remedyFengShui = rf,
        favorableOptions = favorableOptionsForType(item.type),
      )
    }

    // Special case: Corner Extended & Corner Cut structural shape audit
    if (item.type == VastuItemType.CORNER_EXTENDED || item.type == VastuItemType.CORNER_CUT) {
      val isExtended = item.type == VastuItemType.CORNER_EXTENDED
      val isAuspiciousExt = isExtended && zone.code in item.type.idealZones
      val isProblem = !isAuspiciousExt
      val statusTag = when {
        isAuspiciousExt -> "AUSPICIOUS EXTENSION"
        isExtended -> "EXTENSION DEFECT"
        else -> "CORNER CUT DEFECT"
      }
      val vedicOutput = when {
        isAuspiciousExt -> "Extended ${zone.nameEn} (${zone.code}) is auspicious in Vedic Vastu — enhances wisdom, clarity, prosperity, and divine blessings.\nहिंदी: ${zone.nameHi} (${zone.code}) बढ़ा हुआ शुभ माना जाता है — ज्ञान, समृद्धि और सकारात्मक ऊर्जा बढ़ाता है।"
        isExtended -> "Extended ${zone.nameEn} (${zone.code}) creates excess ${zone.elementEn} energy and disturbs balance of ${zone.attributeEn}.\nहिंदी: ${zone.nameHi} (${zone.code}) बढ़ा होने से ${zone.elementHi} तत्व असंतुलित होता है और ${zone.attributeHi} प्रभावित होता है।"
        else -> "Cut/Missing ${zone.nameEn} (${zone.code}) weakens ${zone.elementEn} energy and creates deficiency in ${zone.attributeEn}.\nहिंदी: ${zone.nameHi} (${zone.code}) कटा या गायब होने से ${zone.attributeHi} में कमी और बाधाएँ आती हैं।"
      }
      val mahaVastuOutput = "MahaVastu Structural ${zone.code} (${zone.degrees}): ${zone.attributeEn} / ${zone.attributeHi} · Element: ${zone.elementEn} · Balancing colors: ${zone.colorsEn}."
      val (rv, rm, rf) = itemRemedies(item.type, zone, isProblem, false)
      return VastuAuditFinding(
        id = item.id,
        itemLabel = item.displayLabel,
        type = item.type,
        degree = deg,
        accuracyIsGreen = item.accuracyIsGreen,
        accuracyLabel = item.accuracyLabel,
        zone = zone,
        entryGate = null,
        stairsDirection = null,
        isProblem = isProblem,
        statusTag = statusTag,
        vedicOutput = vedicOutput,
        mahaVastuOutput = mahaVastuOutput,
        remedyVedic = rv,
        remedyMahaVastu = rm,
        remedyFengShui = rf,
        favorableOptions = favorableOptionsForType(item.type),
      )
    }

    // Standard 16-zone evaluation
    val isAvoid = zone.code in item.type.avoidZones
    val isIdeal = zone.code in item.type.idealZones
    val isProblem = isAvoid || (!isIdeal && item.type != VastuItemType.OTHER)
    val statusTag = when {
      isAvoid -> "CRITICAL DEFECT"
      isIdeal -> "OPTIMAL ZONE"
      else -> "MILD IMBALANCE"
    }
    val vedicOutput = when {
      isAvoid -> "${item.displayLabel} in ${zone.nameEn} (${zone.code}) clashes with ${zone.elementEn} and disturbs ${zone.attributeEn}.\nहिंदी: ${zone.nameHi} (${zone.code}) में ${item.type.titleHi} होने से ${zone.attributeHi} प्रभावित होता है।"
      isIdeal -> "${item.displayLabel} in ${zone.nameEn} (${zone.code}) harmonizes well with ${zone.elementEn}, enhancing ${zone.attributeEn}.\nहिंदी: ${zone.nameHi} (${zone.code}) में ${item.type.titleHi} शुभ है और ${zone.attributeHi} बढ़ाता है।"
      else -> "${item.displayLabel} in ${zone.nameEn} (${zone.code}) is neutral-to-weak; slight adjustment helps align ${zone.attributeEn}.\nहिंदी: ${zone.nameHi} (${zone.code}) में स्थिति मध्यम है; छोटा संतुलन ${zone.attributeHi} सुधारेगा।"
    }
    val mahaVastuOutput = "MahaVastu ${zone.code} (${zone.degrees}): ${zone.attributeEn} / ${zone.attributeHi} · Colors / रंग: ${zone.colorsEn}.\n${
      if (isProblem) "Avoid / बचें: ${zone.avoidEn} (${zone.avoidHi})" else "${zone.tipEn} | ${zone.tipHi}"
    }"
    val (rv, rm, rf) = itemRemedies(item.type, zone, isProblem, false)

    return VastuAuditFinding(
      id = item.id,
      itemLabel = item.displayLabel,
      type = item.type,
      degree = deg,
      accuracyIsGreen = item.accuracyIsGreen,
      accuracyLabel = item.accuracyLabel,
      zone = zone,
      entryGate = null,
      stairsDirection = null,
      isProblem = isProblem,
      statusTag = statusTag,
      vedicOutput = vedicOutput,
      mahaVastuOutput = mahaVastuOutput,
      remedyVedic = rv,
      remedyMahaVastu = rm,
      remedyFengShui = rf,
      favorableOptions = favorableOptionsForType(item.type),
    )
  }

  private fun gateRemedies(gate: VastuEntryGate, zone: VastuZoneInfo): Triple<String, String, String> {
    if (gate.status == GateStatus.AUSPICIOUS) {
      return Triple(
        "Keep threshold clean, well-lit, and decorate with fresh mango-leaf toran or brass Swastika.",
        "Maintain open light energy in ${zone.code}; keep zone clutter-free for uninterrupted ${zone.attributeEn}.",
        "Place a healthy green plant or welcome mat matching ${zone.elementEn} colors (${zone.colorsEn}).",
      )
    }
    val stripColor = when (gate.side) {
      "N" -> "white or aluminium"
      "E" -> "green or stainless steel"
      "S" -> "red/copper"
      else -> "white/iron"
    }
    val pairedSwastik = swastikVarietyForSide(gate.side)
    val openerVar = virtualEntryOpenerVarietyForSide(gate.side)
    return Triple(
      "Install 4 auspicious Swastiks (N3-N4 Aluminium, E3-E4 S.Steel, S3-S4 Copper, W3-W4 Brass — Non-Frame or Framed). For ${gate.code}, pair $openerVar Virtual Entry Opener with $pairedSwastik.",
      "Apply 2 pcs $stripColor Vastu Strips (8 ft · 0.3 mm) under the door frame to block ${gate.code} ${gate.deityEn} without breaking walls.",
      "Hang a small convex Bagua mirror outside or place a 6-rod metal wind chime / salt bowl by the doorway to deflect negative Chi.",
    )
  }

  private fun itemRemedies(
    type: VastuItemType,
    zone: VastuZoneInfo,
    isProblem: Boolean,
    antiClockwiseStairs: Boolean,
  ): Triple<String, String, String> {
    if (!isProblem) {
      return Triple(
        "Keep ${type.titleEn} neat, bright, and free of leakage or clutter to sustain Vedic harmony in ${zone.code}.",
        "Reinforce with ${colorForZone(zone.code)} accents (${zone.colorsEn}) aligned to ${zone.elementEn}.",
        "Maintain smooth Chi circulation with fresh air, soft lighting, and balanced décor.",
      )
    }
    val tape = elementTapeForZone(zone.elementEn)
    val plateColor = colorForZone(zone.code)
    val wireMetal = metalForZone(zone.code)
    val vedic = when (type) {
      VastuItemType.TOILET -> "Keep lid closed & door shut; install 2 pcs $plateColor 9 Triangle Plate (3×3) + rock salt bowl."
      VastuItemType.MANDIR -> "Place 2 pcs $plateColor 81 Triangle Pyramid (3×3); ensure idols face East or West and burn camphor daily."
      VastuItemType.KITCHEN_BURNER -> "Cook facing East; install 4 pcs $plateColor 9 Triangle Plate (3×3) to balance Fire in ${zone.code}."
      VastuItemType.BATHROOM_TAPS, VastuItemType.KITCHEN_TAPS -> "Stop any dripping immediately and install 2 pcs $plateColor 9 Triangle Plate (3×3)."
      VastuItemType.BEDROOM -> "Install 4 pcs $plateColor 9 Triangle Plate (3×3) under/near the Bed and avoid head toward North."
      VastuItemType.WATER_TANK -> "Keep tank tightly covered and leak-free; paint outer rim in $plateColor."
      VastuItemType.MIRROR -> "Install 1 pc $plateColor 9 Triangle Plate (3×3) nearby; cover mirror at night if facing bed."
      VastuItemType.INVERTER -> "Install 1 pc $plateColor 9 Triangle Plate (3×3) nearby to balance electrical fire energy."
      VastuItemType.STUDY_TABLE, VastuItemType.PARKING -> "Install 1 pc $plateColor 9 Triangle Plate (3×3) in ${zone.code} to stabilize focus and movement."
      VastuItemType.STAIRS -> if (antiClockwiseStairs) {
        "Install a pair of copper pyramids or bright warm lamps at every turn to lift descending Prana."
      } else {
        "Keep stairs clean, brightly lit, and free from storage underneath."
      }
      VastuItemType.HEAVY_GOODS -> "Shift heavy goods to SW (225°) using the compass arrow guide. If not possible, install 2 pcs $plateColor 9 Triangle Plate (3×3)."
      VastuItemType.STORE -> "Shift heaviest items toward SW/S/W; declutter unused broken objects immediately."
      VastuItemType.CORNER_EXTENDED -> "Install 1 pc $wireMetal Vastu Wire (20 ft · 0.3 mm) along the ${zone.code} boundary line to square off excess corner."
      VastuItemType.CORNER_CUT -> "Install 1 pc $wireMetal Vastu Wire (20 ft · 0.3 mm) along the cut edge and keep ${zone.code} bright to restore missing energy."
      else -> "Keep ${type.titleEn} spotless and energized with a mild brass diya/lamp aligned to ${zone.code}."
    }
    val helixExtra = if (
      (type == VastuItemType.TOILET && zone.code in setOf("NE", "NNE", "N", "SW", "SE", "E")) ||
      (type == VastuItemType.HEAVY_GOODS && zone.code in setOf("N", "NNE", "NE", "ENE", "E")) ||
      (type == VastuItemType.KITCHEN_BURNER && zone.code in setOf("N", "NNE", "NE", "SW")) ||
      (type == VastuItemType.CORNER_CUT && zone.code in setOf("NE", "SW", "N", "SE"))
    ) " Strong negativity detected: also add 1 pc $wireMetal Metal Helix." else ""
    val maha = when (type) {
      VastuItemType.TOILET -> "Apply a 3-sided $tape tape strip around the toilet seat base plus 2 pcs $plateColor 9 Triangle Plate.$helixExtra"
      VastuItemType.KITCHEN_BURNER -> "Place 4 pcs $plateColor 9 Triangle Plate with a balancing stone slab beneath the burner.$helixExtra"
      VastuItemType.STAIRS -> "Place a $tape balancing strip along the first & last riser and balance ${zone.code} using $plateColor tones.$helixExtra"
      VastuItemType.BEDROOM -> "Balance Bed with 4 pcs $plateColor 9 Triangle Plate and accent wall in $plateColor/$wireMetal."
      VastuItemType.CORNER_EXTENDED -> "Use 1 pc $wireMetal Vastu Wire across the inner line to virtually cut off extended ${zone.code}."
      VastuItemType.CORNER_CUT -> "Use 1 pc $wireMetal Vastu Wire along the cut edge and brighten ${zone.code} with $plateColor lighting.$helixExtra"
      VastuItemType.HEAVY_GOODS -> "Shift toward SW (225°); if fixed, apply 2 pcs $plateColor 9 Triangle Plate.$helixExtra"
      VastuItemType.MANDIR -> "Balance Mandir in ${zone.code} using 2 pcs $plateColor 81 Triangle Pyramid (3×3)."
      else -> "Use MahaVastu $plateColor color balancing (${zone.colorsEn}) and remove anti-element items (${zone.avoidEn}).$helixExtra"
    }
    val fengShui = when (type) {
      VastuItemType.TOILET -> "Keep wooden/ceramic jar with salt & lucky bamboo; hang a small faceted crystal sphere on frame."
      VastuItemType.MIRROR -> "Re-angle mirror to reflect light or plants; use Feng Shui oval wooden frame to soften sharp Chi."
      VastuItemType.STAIRS -> "Place a small upward-growing plant or warm uplight at the base and hang a faceted crystal at top landing."
      VastuItemType.KITCHEN_BURNER -> "Add a small wood element (herb pot) between sink and stove to harmonize Water & Fire."
      VastuItemType.INVERTER, VastuItemType.GENERATOR -> "Place a grounded ceramic pot or smooth river stones nearby to absorb excess electromagnetic Sha Chi."
      VastuItemType.PARKING -> "Keep lighting strong and pathway clear; use earthy mats to stabilize incoming vehicle Chi."
      VastuItemType.CORNER_EXTENDED -> "Add balancing $plateColor planters or a faceted crystal sphere along the inner boundary to harmonize extended Chi."
      VastuItemType.CORNER_CUT -> "Mount a mirror on the cut wall (virtually extending the space) with warm uplight and healthy greenery."
      else -> "Apply Five-Element Feng Shui cycle using $plateColor accents, soft lighting, and decluttering."
    }
    return Triple(vedic, maha, fengShui)
  }

  private fun centerDegreeForZone(code: String): Float {
    val idx = VASTU_16_ZONES.indexOfFirst { it.code == code }
    return if (idx >= 0) (idx * 22.5f) % 360f else 0f
  }

  /**
   * Returns ALL favorable compass directions & exact degree ranges available for an item type:
   * - For Entry Gates: all 9 auspicious 32-pada gates (N3/N4/N5, E3/E4, S3/S4, W3/W4)
   * - For all other items: all ideal 16-direction MahaVastu & Vedic zones with degree ranges
   */
  fun favorableOptionsForType(type: VastuItemType): List<FavorableDirectionOption> {
    if (type.isEntryGate) {
      return VASTU_32_ENTRY_GATES.mapIndexedNotNull { idx, g ->
        if (g.status != GateStatus.AUSPICIOUS) return@mapIndexedNotNull null
        val start = normalizeDegree(idx * 11.25f - 45f)
        val end = normalizeDegree(start + 11.25f)
        val center = normalizeDegree(start + 5.625f)
        FavorableDirectionOption(
          labelEn = "${g.code} · ${g.deityEn} (${g.side})",
          labelHi = "${g.code} · ${g.deityHi} (${g.side})",
          degreeRangeText = String.format(Locale.US, "%.1f° – %.1f°", start, end),
          centerDegree = center,
          priorityRank = when (g.code) {
            "N4", "E4", "S4", "W4" -> 1
            else -> 2
          },
          reasonEn = g.consequenceEn,
          reasonHi = g.consequenceHi,
        )
      }.sortedBy { it.priorityRank }
    }
    return type.idealZones.mapIndexedNotNull { idx, code ->
      val z = VASTU_16_ZONES.firstOrNull { it.code == code } ?: return@mapIndexedNotNull null
      FavorableDirectionOption(
        labelEn = "${z.code} · ${z.nameEn}",
        labelHi = "${z.code} · ${z.nameHi}",
        degreeRangeText = z.degrees,
        centerDegree = centerDegreeForZone(z.code),
        priorityRank = idx + 1,
        reasonEn = "${z.attributeEn} (${z.elementEn}) — ${z.tipEn}",
        reasonHi = "${z.attributeHi} (${z.elementHi}) — ${z.tipHi}",
      )
    }
  }

  /**
   * Generates a SEPARATE savable report listing all audited items' favorable compass directions
   * and exact degree ranges up to all available options (bilingual EN + HI).
   */
  fun buildFavorableDirectionsReportSummary(
    report: WeakVastuAuditReport,
    groupId: String,
    promoterId: String,
  ): SavedPredictiveReport {
    val lines = buildString {
      appendLine("VASTU FAVORABLE DIRECTIONS & COMPASS DEGREE GUIDE / शुभ दिशाएँ एवं कम्पास डिग्री गाइड")
      appendLine("Client / ग्राहक: ${report.clientName} | Group: $groupId | Promoter: ${promoterId.ifBlank { "N/A" }}")
      appendLine("Total Items Covered / कुल वस्तुएँ: ${report.findings.size}")
      appendLine()
      report.findings.forEach { f ->
        val options = f.favorableOptions.ifEmpty { favorableOptionsForType(f.type) }
        appendLine("▶ ${f.itemLabel} (${f.type.titleHi}) — Current / वर्तमान: ${f.degree.toInt()}° (${f.zone.code})")
        if (f.type == VastuItemType.STAIRS) {
          appendLine("   ★ Turn / मोड़: Clockwise (दक्षिणावर्त) ascending is auspicious / शुभ है।")
        }
        options.forEachIndexed { idx, opt ->
          appendLine("   ${idx + 1}. ${opt.labelEn} / ${opt.labelHi}  [${opt.degreeRangeText}]")
          appendLine("      • ${opt.reasonEn}")
          appendLine("      • ${opt.reasonHi}")
        }
        appendLine()
      }
    }.trim()

    return SavedPredictiveReport(
      id = "${report.id}_favorable",
      chartId = -1L,
      clientName = report.clientName,
      groupId = groupId,
      promoterId = promoterId,
      birthSummary = "VASTU Favorable Directions Guide (${report.findings.size} items)",
      generatedAtMillis = report.generatedAtMillis,
      redProblemsCount = 0,
      greenSupportCount = report.findings.sumOf { it.favorableOptions.ifEmpty { favorableOptionsForType(it.type) }.size },
      tickedProblemIds = emptyList(),
      tickedProblemTitles = report.findings.map {
        "${it.itemLabel} → ${it.favorableOptions.take(2).joinToString(" / ") { o -> o.labelEn }}"
      },
      remediesSummary = report.findings.map { f ->
        val best = f.favorableOptions.firstOrNull()
        "${f.itemLabel}: Best ${best?.labelEn ?: "—"} [${best?.degreeRangeText ?: "—"}]"
      },
      fullSummaryText = lines,
    )
  }

  private fun elementTapeForZone(elementEn: String): String = when {
    elementEn.startsWith("Water") -> "white (or aluminium)"
    elementEn.startsWith("Air") -> "green (or stainless steel)"
    elementEn.startsWith("Fire") -> "red (or copper)"
    elementEn.startsWith("Earth") -> "yellow (or brass)"
    else -> "white (or iron)"
  }

  fun buildSavedReportSummary(
    report: WeakVastuAuditReport,
    groupId: String,
    promoterId: String,
    tickedIds: Set<String>,
  ): SavedPredictiveReport {
    val ticked = report.redProblems.filter { it.id in tickedIds }
    val forRemedies = if (ticked.isNotEmpty()) ticked else report.redProblems
    val summary = buildString {
      appendLine("VASTU 16-ZONE & 32-ENTRY AUDIT REPORT")
      appendLine("Client: ${report.clientName} | Group: $groupId | Promoter: ${promoterId.ifBlank { "N/A" }}")
      appendLine("Items Audited: ${report.findings.size} | Red Defects: ${report.redProblems.size} | Green Balanced: ${report.greenSupport.size}")
      appendLine()
      if (report.entryGateFindings.isNotEmpty()) {
        appendLine("--- 32 ENTRY GATE RESULTS ---")
        report.entryGateFindings.forEach { f ->
          val g = f.entryGate!!
          appendLine("${f.itemLabel}: ${f.degree.toInt()}° · ${g.code} ${g.deityEn} (${g.status.labelEn}) — ${g.consequenceEn}")
        }
        appendLine()
      }
      appendLine("--- 16-DIRECTION FINDINGS ---")
      report.findings.forEach { f ->
        val mark = if (f.isProblem) "[RED]" else "[GREEN]"
        val tickMark = if (f.id in tickedIds) " ✓MATCHED" else ""
        appendLine("$mark ${f.itemLabel} (${f.degree.toInt()}° · ${f.zone.code})$tickMark — ${f.vedicOutput}")
      }
      appendLine()
      appendLine("--- REMEDIES (VEDIC / MAHAVASTU / FENG SHUI) ---")
      forRemedies.forEach { f ->
        appendLine("• ${f.itemLabel} (${f.zone.code}):")
        appendLine("   Vedic: ${f.remedyVedic}")
        appendLine("   MahaVastu: ${f.remedyMahaVastu}")
        appendLine("   Feng Shui: ${f.remedyFengShui}")
      }
      val products = report.recommendedProducts.ifEmpty { buildRequiredProductsList(report.findings) }
      if (products.isNotEmpty()) {
        appendLine()
        appendLine("--- REQUIRED VASTU PRODUCTS LIST ---")
        products.forEachIndexed { idx, p ->
          val note = if (p.optionNote.isNotBlank()) " [${p.optionNote}]" else ""
          appendLine("${idx + 1}. ${p.productName} · ${p.varietyLabel} × ${p.quantity} pc(s) (${p.directionCode})$note — ${p.reasonEn}")
        }
      }
    }
    return SavedPredictiveReport(
      id = report.id,
      chartId = -1L,
      clientName = report.clientName,
      groupId = groupId,
      promoterId = promoterId,
      birthSummary = "VASTU 16-Zone & 32-Entry Audit (${report.findings.size} items)",
      generatedAtMillis = report.generatedAtMillis,
      redProblemsCount = report.redProblems.size,
      greenSupportCount = report.greenSupport.size,
      tickedProblemIds = ticked.map { it.id },
      tickedProblemTitles = ticked.map { "${it.itemLabel} (${it.zone.code}${it.entryGate?.let { g -> " · ${g.code}" }.orEmpty()})" },
      remediesSummary = forRemedies.take(8).map {
        "${it.itemLabel} (${it.zone.code}) — Vedic: ${it.remedyVedic} | MahaVastu: ${it.remedyMahaVastu} | Feng Shui: ${it.remedyFengShui}"
      },
      fullSummaryText = summary,
    )
  }
}
