package com.example.palmistry

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.abs

private const val TAG = "PalmistryAnalyzer"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
  "unavailable",
  "overloaded",
  "high demand",
  "resource exhausted",
  "resource_exhausted",
  "quota",
  "rate limit",
  "too many requests",
  "deadline exceeded",
)

enum class PalmistryTraditionMode(
  val titleEn: String,
  val titleHi: String,
  val promptInstruction: String,
) {
  ALL_IN_ONE(
    titleEn = "All-in-One Complete",
    titleHi = "सम्पूर्ण (वैदिक+लाल किताब)",
    promptInstruction = "Give a balanced complete master reading covering Vedic Hastasamudrika, Cheiro, Lal Kitab Palmistry, Business vs Job verdict, Marriage lines, Children lines, and Wrist Bracelets (Manibandh).",
  ),
  LAL_KITAB(
    titleEn = "Lal Kitab Palmistry",
    titleHi = "लाल किताब हस्तरेखा",
    promptInstruction = "Prioritize DEEP Lal Kitab Palmistry: map the mounts, lines, and center plain of the palm to Lal Kitab planetary houses (Khane 1–12), Pakka Ghar strength, ancestral/karmic Rin indications, and authentic safe Lal Kitab Totke/Upay remedies, while still filling all other required schema fields concisely.",
  ),
  FAMILY_LINES(
    titleEn = "Marriage, Children & Bracelets",
    titleHi = "विवाह, संतान व मणिबंध",
    promptInstruction = "Prioritize DEEP analysis of Vivah Rekha (Marriage/Union lines), Santan Rekha (Children lines + Venus base marks), and Manibandh (Wrist Bracelets / Rascettes rings 1–4) with honest clarity assessment, while filling all other required schema fields concisely.",
  ),
  CAREER_VERDICT(
    titleEn = "Business vs Job",
    titleHi = "व्यापार या नौकरी",
    promptInstruction = "Prioritize DEEP Business vs Job career verdict: evaluate Mercury/Budh line, thumb willpower vs logic phalanx, Sun line, Money Triangle, Head line slope, Fate line origin (Moon vs Life line), Jupiter & Saturn balance, exact suitability percentages, and top sectors.",
  ),
  VEDIC_CLASSIC(
    titleEn = "Vedic Hastasamudrika",
    titleHi = "वैदिक हस्तसामुद्रिक",
    promptInstruction = "Prioritize DEEP classical Vedic Samudrika Shastra analysis of the 6 major lines, 7 mounts (Parvat), auspicious marks (Matsya, Trishul, Lotus, Triangle, Mystic Cross), and age-band timing milestones.",
  ),
}

data class PalmSection(
  val title: String,
  val hindiTitle: String,
  val observation: String,
  val observationHi: String,
  val meaning: String,
  val meaningHi: String,
)

data class BusinessVsJobVerdict(
  val recommendation: String, // BUSINESS, JOB, HYBRID, UNCLEAR
  val businessScore: Int,
  val jobScore: Int,
  val headlineEn: String,
  val headlineHi: String,
  val reasoningEn: String,
  val reasoningHi: String,
  val bestSectorsEn: List<String>,
  val bestSectorsHi: List<String>,
)

data class MarriageLinesReading(
  val lineCountNoteEn: String,
  val lineCountNoteHi: String,
  val timingEstimateEn: String,
  val timingEstimateHi: String,
  val qualityAndHarmonyEn: String,
  val qualityAndHarmonyHi: String,
)

data class ChildrenLinesReading(
  val countAndVisibilityEn: String,
  val countAndVisibilityHi: String,
  val vitalityAndBondEn: String,
  val vitalityAndBondHi: String,
)

data class BraceletLinesReading(
  val visibleRingsNoteEn: String,
  val visibleRingsNoteHi: String,
  val firstRingHealthEn: String,
  val firstRingHealthHi: String,
  val secondRingWealthEn: String,
  val secondRingWealthHi: String,
  val thirdRingFameEn: String,
  val thirdRingFameHi: String,
  val fourthRingBlessingEn: String,
  val fourthRingBlessingHi: String,
)

data class LalKitabPalmistryReading(
  val overviewEn: String,
  val overviewHi: String,
  val houseHighlightsEn: List<String>,
  val houseHighlightsHi: List<String>,
  val karmicRinEn: String,
  val karmicRinHi: String,
  val remediesEn: List<String>,
  val remediesHi: List<String>,
)

data class PalmClarityCheckResult(
  val isClear: Boolean,
  val confidencePercent: Int,
  val reasonEn: String,
  val reasonHi: String,
)

data class PalmistryReport(
  val modeUsed: PalmistryTraditionMode,
  val photoClarityNote: String,
  val photoClarityNoteHi: String,
  val handElementAndShape: String,
  val handElementAndShapeHi: String,
  val dominantHandComparison: String,
  val dominantHandComparisonHi: String,
  val businessVsJob: BusinessVsJobVerdict,
  val marriageLines: MarriageLinesReading,
  val childrenLines: ChildrenLinesReading,
  val braceletLines: BraceletLinesReading,
  val lalKitab: LalKitabPalmistryReading,
  val majorLines: List<PalmSection>,
  val additionalLines: List<PalmSection>,
  val mountsAnalysis: List<PalmSection>,
  val specialMarks: List<String>,
  val specialMarksHi: List<String>,
  val careerAndWealth: String,
  val careerAndWealthHi: String,
  val relationshipsAndFamily: String,
  val relationshipsAndFamilyHi: String,
  val healthAndVitality: String,
  val healthAndVitalityHi: String,
  val timingMilestones: String,
  val timingMilestonesHi: String,
  val remediesEn: List<String>,
  val remediesHi: List<String>,
  val hindiSummary: String,
  val englishSummary: String,
)

object PalmistryAnalyzer {

  private val sectionSchema = Schema.obj(
    properties = mapOf(
      "title" to Schema.string(description = "Name of the line or mount in English"),
      "hindiTitle" to Schema.string(description = "Traditional Sanskrit/Hindi name in Devanagari"),
      "observation" to Schema.string(description = "Specific visual observation seen in photos in English (1 crisp sentence)"),
      "observationHi" to Schema.string(description = "Same observation in Hindi (Devanagari)"),
      "meaning" to Schema.string(description = "Accurate classical interpretation in English (1-2 crisp sentences)"),
      "meaningHi" to Schema.string(description = "Same interpretation in natural Hindi (Devanagari)"),
    ),
  )

  private val businessVsJobSchema = Schema.obj(
    properties = mapOf(
      "recommendation" to Schema.enumeration(
        values = listOf("BUSINESS", "JOB", "HYBRID", "UNCLEAR"),
        description = "Best career mode based on Mercury line, Sun line, thumb, Money Triangle, Head & Fate lines",
      ),
      "businessScore" to Schema.integer(description = "Suitability score for independent business/entrepreneurship from 0 to 100"),
      "jobScore" to Schema.integer(description = "Suitability score for salaried/corporate/government job from 0 to 100"),
      "headlineEn" to Schema.string(description = "Short crisp verdict headline in English"),
      "headlineHi" to Schema.string(description = "Same verdict headline in Hindi (Devanagari)"),
      "reasoningEn" to Schema.string(description = "Specific palm-evidence reasoning comparing Business vs Job in English"),
      "reasoningHi" to Schema.string(description = "Same reasoning in Hindi (Devanagari)"),
      "bestSectorsEn" to Schema.array(items = Schema.string(), description = "3 to 4 best suited career/business sectors in English"),
      "bestSectorsHi" to Schema.array(items = Schema.string(), description = "Same 3 to 4 sectors in Hindi (Devanagari)"),
    ),
  )

  private val marriageLinesSchema = Schema.obj(
    properties = mapOf(
      "lineCountNoteEn" to Schema.string(description = "Horizontal Vivah Rekha count/visibility on Mercury edge below little finger in English; honestly note if edge is unclear"),
      "lineCountNoteHi" to Schema.string(description = "Same observation in Hindi (Devanagari)"),
      "timingEstimateEn" to Schema.string(description = "Approximate age band(s) from Heart line toward little finger base in English"),
      "timingEstimateHi" to Schema.string(description = "Same timing estimate in Hindi (Devanagari)"),
      "qualityAndHarmonyEn" to Schema.string(description = "Depth, straightness, forks/islands, partner harmony & union stability in English"),
      "qualityAndHarmonyHi" to Schema.string(description = "Same quality & harmony reading in Hindi (Devanagari)"),
    ),
  )

  private val childrenLinesSchema = Schema.obj(
    properties = mapOf(
      "countAndVisibilityEn" to Schema.string(description = "Vertical Santan Rekha rising from Marriage line & subtle Venus-base lines in English; honestly note photo clarity and never guarantee exact count or gender"),
      "countAndVisibilityHi" to Schema.string(description = "Same observation in Hindi (Devanagari)"),
      "vitalityAndBondEn" to Schema.string(description = "Strength, clarity, and parent-child bond indicators in English"),
      "vitalityAndBondHi" to Schema.string(description = "Same reading in Hindi (Devanagari)"),
    ),
  )

  private val braceletLinesSchema = Schema.obj(
    properties = mapOf(
      "visibleRingsNoteEn" to Schema.string(description = "Count and clarity of wrist bracelet (Manibandh/Rascette) lines visible in photos; honestly say if wrist is cropped out"),
      "visibleRingsNoteHi" to Schema.string(description = "Same wrist visibility note in Hindi (Devanagari)"),
      "firstRingHealthEn" to Schema.string(description = "1st Manibandh ring (vitality/constitution/flow) in English"),
      "firstRingHealthHi" to Schema.string(description = "1st ring reading in Hindi (Devanagari)"),
      "secondRingWealthEn" to Schema.string(description = "2nd Manibandh ring (wealth, property, financial stability) in English"),
      "secondRingWealthHi" to Schema.string(description = "2nd ring reading in Hindi (Devanagari)"),
      "thirdRingFameEn" to Schema.string(description = "3rd Manibandh ring (fame, social influence, fortune) in English"),
      "thirdRingFameHi" to Schema.string(description = "3rd ring reading in Hindi (Devanagari)"),
      "fourthRingBlessingEn" to Schema.string(description = "4th Manibandh ring (if visible, rare longevity/spiritual blessing) in English"),
      "fourthRingBlessingHi" to Schema.string(description = "4th ring reading in Hindi (Devanagari)"),
    ),
  )

  private val lalKitabSchema = Schema.obj(
    properties = mapOf(
      "overviewEn" to Schema.string(description = "Overview of hand-as-Kundli analysis per traditional Lal Kitab palmistry in English"),
      "overviewHi" to Schema.string(description = "Same overview in Hindi (Devanagari)"),
      "houseHighlightsEn" to Schema.array(
        items = Schema.string(),
        description = "4 to 6 Lal Kitab planetary house (Khana 1-12) mappings read directly from palm mounts/plain (e.g., Jupiter/Khana 2-5-9, Saturn/Khana 8-10-11, Sun/Khana 1-5, Mercury/Khana 7-12, Venus/Khana 7, Moon/Khana 4, Rahu/palm center, Ketu/wrist base)",
      ),
      "houseHighlightsHi" to Schema.array(
        items = Schema.string(),
        description = "Same 4 to 6 house highlights in Hindi (Devanagari)",
      ),
      "karmicRinEn" to Schema.string(description = "Gentle, non-fearful Lal Kitab ancestral/karmic debt (Rin) observations seen from cross-lines or weak mounts in English"),
      "karmicRinHi" to Schema.string(description = "Same karmic Rin reading in Hindi (Devanagari)"),
      "remediesEn" to Schema.array(
        items = Schema.string(),
        description = "3 to 5 safe, authentic, traditional Lal Kitab Upay/Totke remedies in English",
      ),
      "remediesHi" to Schema.array(
        items = Schema.string(),
        description = "Same 3 to 5 Lal Kitab Upay remedies in Hindi (Devanagari)",
      ),
    ),
  )

  private val reportSchema = Schema.obj(
    properties = mapOf(
      "photoClarityNote" to Schema.string(description = "Honest clarity check specifically mentioning main palm lines, little-finger side edge (Marriage/Children), and wrist (Bracelets) in English"),
      "photoClarityNoteHi" to Schema.string(description = "Same clarity check in Hindi (Devanagari)"),
      "handElementAndShape" to Schema.string(description = "Palm shape & element, fingers, and thumb angle/logic vs willpower phalanx in English"),
      "handElementAndShapeHi" to Schema.string(description = "Same in Hindi (Devanagari)"),
      "dominantHandComparison" to Schema.string(description = "Non-dominant (innate/past karma) vs dominant (active destiny) comparison in English"),
      "dominantHandComparisonHi" to Schema.string(description = "Same in Hindi (Devanagari)"),
      "businessVsJob" to businessVsJobSchema,
      "marriageLines" to marriageLinesSchema,
      "childrenLines" to childrenLinesSchema,
      "braceletLines" to braceletLinesSchema,
      "lalKitab" to lalKitabSchema,
      "majorLines" to Schema.array(
        items = sectionSchema,
        description = "6 key lines: Life, Head, Heart, Fate, Sun/Apollo, and Mercury/Business Line (English + Hindi)",
      ),
      "additionalLines" to Schema.array(
        items = sectionSchema,
        description = "8 secondary/detailed palm lines covering ALL life aspects: Travel Lines (Yatra Rekha), Education/Intelligence (Vidya Rekha), Intuition/Spiritual Line (Gyan Rekha), Property & Legacy Lines (Bhoomi/Paitrik Rekha), Mars/Guardian Protection Line (Mangal Rekha), Health/Vitality Line (Swasthya Rekha), Influence & Via Lasciva Line, and Multiple Income/Fame Branches (English + Hindi)",
      ),
      "mountsAnalysis" to Schema.array(
        items = sectionSchema,
        description = "7 mounts (Parvat): Jupiter, Saturn, Sun, Mercury, Venus, Mars, and Moon (English + Hindi)",
      ),
      "specialMarks" to Schema.array(items = Schema.string(), description = "3 to 6 observed auspicious/caution marks (e.g. Money Triangle, Fish, Star, Cross, Trident) in English"),
      "specialMarksHi" to Schema.array(items = Schema.string(), description = "Same marks in Hindi (Devanagari)"),
      "careerAndWealth" to Schema.string(description = "Wealth stability, Money Triangle, property & income flow in English"),
      "careerAndWealthHi" to Schema.string(description = "Same in Hindi (Devanagari)"),
      "relationshipsAndFamily" to Schema.string(description = "Broader relationship dynamics & family harmony in English"),
      "relationshipsAndFamilyHi" to Schema.string(description = "Same in Hindi (Devanagari)"),
      "healthAndVitality" to Schema.string(description = "Non-medical energy patterns & wellness balance in English"),
      "healthAndVitalityHi" to Schema.string(description = "Same in Hindi (Devanagari)"),
      "timingMilestones" to Schema.string(description = "Estimated age bands for career, marriage, and wealth transitions in English"),
      "timingMilestonesHi" to Schema.string(description = "Same timing milestones in Hindi (Devanagari)"),
      "remediesEn" to Schema.array(items = Schema.string(), description = "3 to 5 practical Vedic & lifestyle remedies in English"),
      "remediesHi" to Schema.array(items = Schema.string(), description = "Same 3 to 5 remedies in Hindi (Devanagari)"),
      "englishSummary" to Schema.string(description = "Clear 3-sentence overall summary in English"),
      "hindiSummary" to Schema.string(description = "Warm, clear 3-4 sentence overall summary in Hindi (Devanagari)"),
    ),
  )

  private fun createConfig(level: ThinkingLevel) = generationConfig {
    responseMimeType = "application/json"
    responseSchema = reportSchema
    maxOutputTokens = 8192
    thinkingConfig = thinkingConfig {
      thinkingLevel = level
    }
  }

  private val systemPrompt = content("system") {
    text(
      "You are a master scholar of classical Vedic Hastasamudrika Shastra, Cheiro/Western palmistry, " +
        "and traditional Lal Kitab Palmistry (hand-as-Kundli planetary house reading). " +
        "Examine ALL provided palm images carefully and objectively. " +
        "CRITICAL PRECISION RULES:\n" +
        "1. Every single field MUST be returned in BOTH accurate English and natural Hindi (Devanagari).\n" +
        "2. Cite real visual evidence only (depth, breaks, forks, islands, curvature, mount fullness, palm center/Rahu plain, wrist rings).\n" +
        "3. For Marriage lines (Vivah Rekha), Children lines (Santan Rekha), and Wrist Bracelets (Manibandh/Rascettes): " +
        "be 100% honest about photo framing — if the side edge or wrist is faint/cropped, explicitly state it and ask for a close-up instead of inventing lines. Never claim to predict exact child gender or guaranteed child count.\n" +
        "4. For Business vs Job verdict: weigh Mercury/Budh line, thumb willpower vs logic phalanx, Sun line, Money Triangle, Head line (straight vs sloping), Fate line origin (Moon vs Life line), and Jupiter/Saturn balance. Provide realistic percentages summing roughly around 100 (or nuanced high hybrid scores).\n" +
        "5. For Lal Kitab Palmistry: accurately map palm mounts/zones to Lal Kitab houses (Khane 1–12), note potential Rin (ancestral/karmic) indicators gently, and offer strictly safe, simple, non-harmful traditional Upay/remedies.\n" +
        "6. Always cover ALL 8 additionalLines: Travel Lines (Yatra Rekha on Moon mount / Life line branches), Education/Vidya Rekha (between Sun & Mercury), Intuition Line (Gyan Rekha), Property & Legacy Lines, Mars/Protection Line (Mangal Rekha inside Life line), Health/Vitality Line, Influence & Via Lasciva Line, and Multiple Income/Fame Branches. If a minor line is faint in photos, state it honestly.\n" +
        "7. Keep every prose field concise and crisp (1–2 high-signal sentences) so the complete bilingual JSON finishes cleanly inside the token limit without truncation. " +
        "Never give medical diagnoses, legal guarantees, or fatalistic claims.",
    )
  }

  private val primaryModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-4-hydrogen",
      generationConfig = createConfig(ThinkingLevel.LOW),
      systemInstruction = systemPrompt,
    )
  }

  private val fallbackModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = createConfig(ThinkingLevel.MINIMAL),
      systemInstruction = systemPrompt,
    )
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) return true
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T,
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary palmistry model timed out; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) throw e
      Log.w(TAG, "Primary palmistry model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  private val claritySchema = Schema.obj(
    properties = mapOf(
      "isClear" to Schema.boolean(description = "True ONLY if BOTH images clearly show open human palms with readable major lines, decent lighting, and sharp focus (not blurry, dark, occluded, or non-hand images)."),
      "confidencePercent" to Schema.integer(description = "Overall clarity confidence score from 0 to 100"),
      "reasonEn" to Schema.string(description = "Short 1-sentence reason explaining why the palm photos passed or failed clarity check in English"),
      "reasonHi" to Schema.string(description = "Same concise reason in Hindi (Devanagari)"),
    ),
  )

  private val clarityModel: GenerativeModel by lazy {
    Firebase.ai.generativeModel(
      modelName = "gemini-3.5-flash-lite",
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = claritySchema
        maxOutputTokens = 512
        thinkingConfig = thinkingConfig {
          thinkingLevel = ThinkingLevel.MINIMAL
        }
      },
      systemInstruction = content("system") {
        text(
          "You are a strict photo quality gatekeeper for palmistry analysis. " +
            "Return isClear=true ONLY if both IMAGE 1 and IMAGE 2 clearly show open human palms with visible major lines, good lighting, and acceptable sharpness. " +
            "If either image is blurry, too dark, overexposed, cropped heavily, showing the back of a hand, or NOT a human palm at all, return isClear=false and briefly explain what to retake.",
        )
      },
    )
  }

  private fun computeImageMetrics(bitmap: Bitmap): Pair<Double, Double> {
    val targetW = 160
    val targetH = ((bitmap.height.toFloat() / bitmap.width.coerceAtLeast(1)) * targetW).toInt().coerceIn(80, 240)
    val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    val pixels = IntArray(targetW * targetH)
    scaled.getPixels(pixels, 0, targetW, 0, 0, targetW, targetH)
    if (scaled !== bitmap) scaled.recycle()

    val gray = DoubleArray(pixels.size)
    var sumLum = 0.0
    for (i in pixels.indices) {
      val c = pixels[i]
      val r = (c shr 16) and 0xFF
      val g = (c shr 8) and 0xFF
      val b = c and 0xFF
      val lum = 0.299 * r + 0.587 * g + 0.114 * b
      gray[i] = lum
      sumLum += lum
    }
    val avgLum = sumLum / pixels.size.coerceAtLeast(1)

    // Average Laplacian magnitude for crispness/edge energy (palms with visible lines score higher)
    var edgeSum = 0.0
    var count = 0
    for (y in 1 until targetH - 1) {
      val row = y * targetW
      for (x in 1 until targetW - 1) {
        val idx = row + x
        val lap = 4.0 * gray[idx] - gray[idx - 1] - gray[idx + 1] - gray[idx - targetW] - gray[idx + targetW]
        edgeSum += abs(lap)
        count++
      }
    }
    val avgSharpness = if (count > 0) edgeSum / count else 0.0
    return avgLum to avgSharpness
  }

  suspend fun verifyPalmClarity(
    leftPalm: Bitmap,
    rightPalm: Bitmap,
    sideEdgeAndWrist: Bitmap? = null,
  ): PalmClarityCheckResult {
    // 1. Fast local luminance & sharpness gate
    val (lLum, lSharp) = computeImageMetrics(leftPalm)
    val (rLum, rSharp) = computeImageMetrics(rightPalm)
    val minSharp = minOf(lSharp, rSharp)
    val minLum = minOf(lLum, rLum)
    val maxLum = maxOf(lLum, rLum)

    if (minLum < 35.0) {
      return PalmClarityCheckResult(
        isClear = false,
        confidencePercent = 20,
        reasonEn = "Hand photo is too dark. Please retake in bright daylight.",
        reasonHi = "हथेली की फ़ोटो बहुत अंधेरी है। कृपया दिन की तेज़ रोशनी में दोबारा फ़ोटो लें।",
      )
    }
    if (maxLum > 240.0) {
      return PalmClarityCheckResult(
        isClear = false,
        confidencePercent = 25,
        reasonEn = "Hand photo is overexposed/too bright. Move away from direct glare.",
        reasonHi = "फ़ोटो में बहुत तेज़ चमक है। कृपया सीधी रोशनी/फ्लैश से बचकर दोबारा फ़ोटो लें।",
      )
    }
    if (minSharp < 5.2) {
      return PalmClarityCheckResult(
        isClear = false,
        confidencePercent = 30,
        reasonEn = "Hand lines look blurry or out of focus. Hold steady and retake.",
        reasonHi = "हथेली की रेखाएँ धुंधली हैं। कैमरा स्थिर रखकर स्पष्ट फ़ोटो लें।",
      )
    }

    // 2. Semantic AI verification that both images are clear, readable human palms
    return try {
      val prompt = content {
        text("IMAGE 1: LEFT HAND")
        image(leftPalm)
        text("IMAGE 2: RIGHT HAND")
        image(rightPalm)
        if (sideEdgeAndWrist != null) {
          text("IMAGE 3: OPTIONAL SIDE EDGE & WRIST CLOSE-UP")
          image(sideEdgeAndWrist)
        }
        text("Verify if IMAGE 1 and IMAGE 2 are clear, sharp, well-lit open human palms with readable lines.")
      }
      val raw = withTimeout(18_000L) {
        clarityModel.generateContent(prompt).text.orEmpty()
      }
      if (raw.isBlank()) {
        // Fallback to local metric decision only if AI returns empty
        val passed = minSharp >= 8.0 && minLum in 45.0..230.0
        PalmClarityCheckResult(
          isClear = passed,
          confidencePercent = if (passed) 78 else 40,
          reasonEn = if (passed) "Palm photos look clear and well-lit." else "Could not confirm palm line clarity. Please retake clearly.",
          reasonHi = if (passed) "दोनों हथेलियों की फ़ोटो स्पष्ट हैं।" else "रेखाओं की स्पष्टता पक्की नहीं हुई। कृपया साफ फ़ोटो लें।",
        )
      } else {
        val json = JSONObject(raw)
        PalmClarityCheckResult(
          isClear = json.optBoolean("isClear", false),
          confidencePercent = json.optInt("confidencePercent", 50).coerceIn(0, 100),
          reasonEn = json.optString("reasonEn", "Clarity check completed."),
          reasonHi = json.optString("reasonHi", "स्पष्टता जाँच पूर्ण।"),
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "AI clarity check unavailable; using strict local sharpness/exposure gate", e)
      val passed = minSharp >= 8.5 && minLum in 50.0..225.0 && maxLum <= 228.0
      PalmClarityCheckResult(
        isClear = passed,
        confidencePercent = if (passed) 75 else 42,
        reasonEn = if (passed) {
          "Clarity verified locally (good brightness & sharp lines)."
        } else {
          "Online clarity check unavailable and photo sharpness is borderline. Please retake in bright, steady light."
        },
        reasonHi = if (passed) {
          "फ़ोटो में रोशनी व स्पष्टता ठीक है — विश्लेषण के लिए तैयार।"
        } else {
          "फ़ोटो की स्पष्टता कम है। कृपया तेज़ रोशनी में स्थिर व साफ फ़ोटो लें।"
        },
      )
    }
  }

  suspend fun analyzeBothPalms(
    leftPalm: Bitmap,
    rightPalm: Bitmap,
    sideEdgeAndWrist: Bitmap? = null,
    dominantHand: String,
    mode: PalmistryTraditionMode = PalmistryTraditionMode.ALL_IN_ONE,
    focusQuestion: String,
    onProgress: (String) -> Unit = {},
  ): PalmistryReport {
    val questionLine = if (focusQuestion.isNotBlank()) {
      "The seeker's specific question/focus is: \"${focusQuestion.trim()}\". Address it directly in both English and Hindi."
    } else {
      "Provide a thorough full-life reading covering dharma, Business vs Job verdict, wealth, Marriage lines, Children lines, Wrist Bracelets, and Lal Kitab house analysis in both English and Hindi."
    }

    val prompt = content {
      text("IMAGE 1: LEFT HAND PALM (बायां हाथ)")
      image(leftPalm)
      text("IMAGE 2: RIGHT HAND PALM (दायां हाथ)")
      image(rightPalm)
      if (sideEdgeAndWrist != null) {
        text("IMAGE 3: CLOSE-UP OF LITTLE-FINGER SIDE EDGE & WRIST BRACELETS (कनिष्ठा किनारा एवं मणिबंध — विवाह, संतान व ब्रेसलेट रेखाओं हेतु)")
        image(sideEdgeAndWrist)
      }
      text(
        "The person is $dominantHand-dominant (so the $dominantHand hand reflects active destiny and present choices, while the opposite hand reflects inherited karma and innate traits).\n" +
          "Selected reading style: ${mode.titleEn} (${mode.titleHi}). ${mode.promptInstruction}\n" +
          "$questionLine\n" +
          "Fill every field in the JSON schema cleanly and concisely in BOTH English and Hindi (Devanagari).",
      )
    }

    val rawJson = runWithFallback { model ->
      val buffer = StringBuilder()
      var notifiedFirstChunk = false
      model.generateContentStream(prompt).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          buffer.append(delta)
          if (!notifiedFirstChunk) {
            notifiedFirstChunk = true
            onProgress("विवाह, संतान, मणिबंध, व्यापार/नौकरी व लाल किताब विश्लेषण तैयार हो रहा है…")
          }
        }
      }
      buffer.toString()
    }

    if (rawJson.isBlank()) {
      throw IllegalStateException("Analysis returned an empty response. Please try again with clearer palm photos.")
    }

    return parseReport(rawJson, mode)
  }

  private fun parseReport(
    jsonString: String,
    modeUsed: PalmistryTraditionMode,
  ): PalmistryReport {
    val json = JSONObject(jsonString)

    fun parseSections(key: String): List<PalmSection> {
      val arr = json.optJSONArray(key) ?: return emptyList()
      return (0 until arr.length()).mapNotNull { idx ->
        val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
        PalmSection(
          title = obj.optString("title", "Observation"),
          hindiTitle = obj.optString("hindiTitle", ""),
          observation = obj.optString("observation", ""),
          observationHi = obj.optString("observationHi", ""),
          meaning = obj.optString("meaning", ""),
          meaningHi = obj.optString("meaningHi", ""),
        )
      }
    }

    fun parseStrings(obj: JSONObject, key: String): List<String> {
      val arr = obj.optJSONArray(key) ?: return emptyList()
      return (0 until arr.length()).mapNotNull { idx ->
        arr.optString(idx).takeIf { it.isNotBlank() }
      }
    }

    val bvjObj = json.optJSONObject("businessVsJob")
    val businessVsJob = BusinessVsJobVerdict(
      recommendation = bvjObj?.optString("recommendation", "HYBRID") ?: "HYBRID",
      businessScore = (bvjObj?.optInt("businessScore", 50) ?: 50).coerceIn(0, 100),
      jobScore = (bvjObj?.optInt("jobScore", 50) ?: 50).coerceIn(0, 100),
      headlineEn = bvjObj?.optString("headlineEn").orEmpty(),
      headlineHi = bvjObj?.optString("headlineHi").orEmpty(),
      reasoningEn = bvjObj?.optString("reasoningEn").orEmpty(),
      reasoningHi = bvjObj?.optString("reasoningHi").orEmpty(),
      bestSectorsEn = bvjObj?.let { parseStrings(it, "bestSectorsEn") }.orEmpty(),
      bestSectorsHi = bvjObj?.let { parseStrings(it, "bestSectorsHi") }.orEmpty(),
    )

    val marObj = json.optJSONObject("marriageLines")
    val marriageLines = MarriageLinesReading(
      lineCountNoteEn = marObj?.optString("lineCountNoteEn").orEmpty(),
      lineCountNoteHi = marObj?.optString("lineCountNoteHi").orEmpty(),
      timingEstimateEn = marObj?.optString("timingEstimateEn").orEmpty(),
      timingEstimateHi = marObj?.optString("timingEstimateHi").orEmpty(),
      qualityAndHarmonyEn = marObj?.optString("qualityAndHarmonyEn").orEmpty(),
      qualityAndHarmonyHi = marObj?.optString("qualityAndHarmonyHi").orEmpty(),
    )

    val childObj = json.optJSONObject("childrenLines")
    val childrenLines = ChildrenLinesReading(
      countAndVisibilityEn = childObj?.optString("countAndVisibilityEn").orEmpty(),
      countAndVisibilityHi = childObj?.optString("countAndVisibilityHi").orEmpty(),
      vitalityAndBondEn = childObj?.optString("vitalityAndBondEn").orEmpty(),
      vitalityAndBondHi = childObj?.optString("vitalityAndBondHi").orEmpty(),
    )

    val bracObj = json.optJSONObject("braceletLines")
    val braceletLines = BraceletLinesReading(
      visibleRingsNoteEn = bracObj?.optString("visibleRingsNoteEn").orEmpty(),
      visibleRingsNoteHi = bracObj?.optString("visibleRingsNoteHi").orEmpty(),
      firstRingHealthEn = bracObj?.optString("firstRingHealthEn").orEmpty(),
      firstRingHealthHi = bracObj?.optString("firstRingHealthHi").orEmpty(),
      secondRingWealthEn = bracObj?.optString("secondRingWealthEn").orEmpty(),
      secondRingWealthHi = bracObj?.optString("secondRingWealthHi").orEmpty(),
      thirdRingFameEn = bracObj?.optString("thirdRingFameEn").orEmpty(),
      thirdRingFameHi = bracObj?.optString("thirdRingFameHi").orEmpty(),
      fourthRingBlessingEn = bracObj?.optString("fourthRingBlessingEn").orEmpty(),
      fourthRingBlessingHi = bracObj?.optString("fourthRingBlessingHi").orEmpty(),
    )

    val lkObj = json.optJSONObject("lalKitab")
    val lalKitab = LalKitabPalmistryReading(
      overviewEn = lkObj?.optString("overviewEn").orEmpty(),
      overviewHi = lkObj?.optString("overviewHi").orEmpty(),
      houseHighlightsEn = lkObj?.let { parseStrings(it, "houseHighlightsEn") }.orEmpty(),
      houseHighlightsHi = lkObj?.let { parseStrings(it, "houseHighlightsHi") }.orEmpty(),
      karmicRinEn = lkObj?.optString("karmicRinEn").orEmpty(),
      karmicRinHi = lkObj?.optString("karmicRinHi").orEmpty(),
      remediesEn = lkObj?.let { parseStrings(it, "remediesEn") }.orEmpty(),
      remediesHi = lkObj?.let { parseStrings(it, "remediesHi") }.orEmpty(),
    )

    return PalmistryReport(
      modeUsed = modeUsed,
      photoClarityNote = json.optString("photoClarityNote"),
      photoClarityNoteHi = json.optString("photoClarityNoteHi"),
      handElementAndShape = json.optString("handElementAndShape"),
      handElementAndShapeHi = json.optString("handElementAndShapeHi"),
      dominantHandComparison = json.optString("dominantHandComparison"),
      dominantHandComparisonHi = json.optString("dominantHandComparisonHi"),
      businessVsJob = businessVsJob,
      marriageLines = marriageLines,
      childrenLines = childrenLines,
      braceletLines = braceletLines,
      lalKitab = lalKitab,
      majorLines = parseSections("majorLines"),
      additionalLines = parseSections("additionalLines"),
      mountsAnalysis = parseSections("mountsAnalysis"),
      specialMarks = parseStrings(json, "specialMarks"),
      specialMarksHi = parseStrings(json, "specialMarksHi"),
      careerAndWealth = json.optString("careerAndWealth"),
      careerAndWealthHi = json.optString("careerAndWealthHi"),
      relationshipsAndFamily = json.optString("relationshipsAndFamily"),
      relationshipsAndFamilyHi = json.optString("relationshipsAndFamilyHi"),
      healthAndVitality = json.optString("healthAndVitality"),
      healthAndVitalityHi = json.optString("healthAndVitalityHi"),
      timingMilestones = json.optString("timingMilestones"),
      timingMilestonesHi = json.optString("timingMilestonesHi"),
      remediesEn = parseStrings(json, "remediesEn"),
      remediesHi = parseStrings(json, "remediesHi"),
      hindiSummary = json.optString("hindiSummary"),
      englishSummary = json.optString("englishSummary"),
    )
  }
}
