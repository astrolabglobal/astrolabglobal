package com.example.numerology

import kotlin.math.abs

enum class BirthGender(val label: String) {
  MALE("Male / पुरुष"),
  FEMALE("Female / महिला"),
}

enum class BusinessFocus(val labelEn: String, val labelHi: String, val preferredTargets: List<Int>) {
  GENERAL("General / Trade", "व्यापार / सामान्य", listOf(6, 5, 1, 3)),
  TECHNOLOGY("Tech / Digital / Global", "टेक / डिजिटल / वैश्विक", listOf(9, 6, 1, 5)),
  PROPERTY("Real Estate / Infra / Land", "प्रॉपर्टी / निर्माण", listOf(4, 8, 1, 3)),
  LUXURY_ARTS("Luxury / Fashion / Beauty", "लग्जरी / कला / सौंदर्य", listOf(5, 3, 6, 1)),
  WELLNESS_EDU("Education / Healing / Advice", "शिक्षा / स्वास्थ्य / परामर्श", listOf(3, 7, 2, 1)),
  FINANCE("Finance / Accounts / Law", "वित्त / अकाउंट्स / कानून", listOf(6, 8, 3, 1)),
}

data class NumberVibrationProfile(
  val number: Int,
  val titleEn: String,
  val titleHi: String,
  val archetypeEn: String,
  val archetypeHi: String,
  val luckyColorName: String,
  val colorHex: Long,
  val luckyDayEn: String,
  val luckyDayHi: String,
  val directionEn: String,
  val elementEn: String,
  val friendlyNumbers: List<Int>,
  val neutralNumbers: List<Int>,
  val cautionNumbers: List<Int>,
  val coreTraitsEn: String,
  val coreTraitsHi: String,
  val lifePathGuidanceEn: String,
  val lifePathGuidanceHi: String,
  val missingRemedyEn: String,
  val missingRemedyHi: String,
  val repeatRemedyEn: String,
  val repeatRemedyHi: String,
  val bestCareersEn: String,
  val crystalMetalEn: String,
)

data class PlaneAnalysis(
  val id: String,
  val nameEn: String,
  val nameHi: String,
  val numbers: List<Int>,
  val presentCount: Int,
  val strengthPercent: Int,
  val colorHex: Long,
  val meaningEn: String,
  val meaningHi: String,
)

data class MobileNumberEvaluation(
  val rawNumber: String,
  val digitsOnly: String,
  val compoundTotal: Int,
  val reducedTotal: Int,
  val lastFourTotal: Int,
  val scorePercent: Int,
  val verdictEn: String,
  val verdictHi: String,
  val digitHighlightsEn: List<String>,
  val suggestedNumbers: List<MobileSuggestion>,
)

data class MobileSuggestion(
  val sampleNumber: String,
  val endingPattern: String,
  val compoundSum: Int,
  val singleSum: Int,
  val matchScore: Int,
  val reasonEn: String,
)

data class NameEvaluation(
  val inputName: String,
  val chaldeanCompound: Int,
  val chaldeanSingle: Int,
  val pythagoreanSingle: Int,
  val compatibilityPercent: Int,
  val verdictEn: String,
  val verdictHi: String,
  val tuningTipsEn: List<String>,
  val suggestedPatterns: List<NameSuggestion>,
)

data class NameSuggestion(
  val title: String,
  val compoundValue: Int,
  val singleValue: Int,
  val noteEn: String,
)

data class LifeAreaScore(
  val labelEn: String,
  val labelHi: String,
  val scorePercent: Int,
  val colorHex: Long,
)

data class NumerologyReport(
  val fullName: String,
  val businessName: String,
  val businessFocus: BusinessFocus,
  val day: Int,
  val month: Int,
  val year: Int,
  val gender: BirthGender,
  val driverNumber: Int,
  val conductorNumber: Int,
  val kuaNumber: Int,
  val personalYearNumber: Int,
  val driverConductorHarmonyPercent: Int,
  val loShuCounts: Map<Int, Int>,
  val presentNumbers: List<Int>,
  val missingNumbers: List<Int>,
  val repeatingNumbers: List<Pair<Int, Int>>,
  val numberEnergyScores: Map<Int, Int>,
  val planes: List<PlaneAnalysis>,
  val lifeAreas: List<LifeAreaScore>,
  val mobileEval: MobileNumberEvaluation,
  val personalNameEval: NameEvaluation,
  val businessNameEval: NameEvaluation,
  val executiveSummaryEn: String,
  val executiveSummaryHi: String,
  val luckySummaryLine: String,
)

/**
 * Proprietary Numerology & Lo Shu Grid engine tuned exclusively to the app's researched
 * planetary vibration profiles.
 *
 * Wording safeguard: Number 4 is driven internally by active drive/courage/land/technical
 * energy without naming any conflicting planet label, and 5/6/9 use pure vibration essence
 * descriptors so every report remains cohesive and conflict-free.
 */
object NumerologyEngine {

  // Standard Lo Shu Grid display order (top-left to bottom-right)
  val LO_SHU_GRID_ORDER: List<Int> = listOf(4, 9, 2, 3, 5, 7, 8, 1, 6)

  // Chaldean letter-to-number sound vibration chart
  private val CHALDEAN_MAP = mapOf(
    'A' to 1, 'I' to 1, 'J' to 1, 'Q' to 1, 'Y' to 1,
    'B' to 2, 'K' to 2, 'R' to 2,
    'C' to 3, 'G' to 3, 'L' to 3, 'S' to 3,
    'D' to 4, 'M' to 4, 'T' to 4,
    'E' to 5, 'H' to 5, 'N' to 5, 'X' to 5,
    'U' to 6, 'V' to 6, 'W' to 6,
    'O' to 7, 'Z' to 7,
    'F' to 8, 'P' to 8,
  )

  private val PYTHAGOREAN_MAP = mapOf(
    'A' to 1, 'J' to 1, 'S' to 1,
    'B' to 2, 'K' to 2, 'T' to 2,
    'C' to 3, 'L' to 3, 'U' to 3,
    'D' to 4, 'M' to 4, 'V' to 4,
    'E' to 5, 'N' to 5, 'W' to 5,
    'F' to 6, 'O' to 6, 'X' to 6,
    'G' to 7, 'P' to 7, 'Y' to 7,
    'H' to 8, 'Q' to 8, 'Z' to 8,
    'I' to 9, 'R' to 9,
  )

  private val PROFILES: Map<Int, NumberVibrationProfile> = mapOf(
    1 to NumberVibrationProfile(
      number = 1,
      titleEn = "Number 1 · Leadership & Authority",
      titleHi = "अंक 1 · नेतृत्व और तेज",
      archetypeEn = "Sun Vitality · Sovereign Drive",
      archetypeHi = "सूर्य ऊर्जा · आत्मविश्वास और नेतृत्व",
      luckyColorName = "Gold / Saffron Orange",
      colorHex = 0xFFF5A623,
      luckyDayEn = "Sunday",
      luckyDayHi = "रविवार",
      directionEn = "East",
      elementEn = "Solar Fire",
      friendlyNumbers = listOf(1, 2, 3, 4, 6, 9),
      neutralNumbers = listOf(5, 7),
      cautionNumbers = listOf(8),
      coreTraitsEn = "Natural command, pioneering vision, strong willpower, self-respect, and ability to lift an entire family or enterprise.",
      coreTraitsHi = "स्वाभाविक नेतृत्व, दूरदृष्टि, मजबूत इच्छाशक्ति और परिवार या संस्था को आगे बढ़ाने की क्षमता।",
      lifePathGuidanceEn = "Build visible authority early. Keep commitments transparent, respect elders and mentors, and channel pride into generous leadership.",
      lifePathGuidanceHi = "पारदर्शी कार्यशैली रखें, वरिष्ठों का सम्मान करें और अपने आत्मविश्वास को रचनात्मक नेतृत्व में बदलें।",
      missingRemedyEn = "Offer morning water in a copper vessel facing East, keep a warm golden accent in the East zone, and wear sunrise orange or copper.",
      missingRemedyHi = "प्रातः पूर्व दिशा की ओर तांबे के लोटे से सूर्य को जल अर्पित करें और पूर्व दिशा में सुनहरा प्रकाश/रंग रखें।",
      repeatRemedyEn = "Practice humility before major decisions, pause 24 hours before reacting to criticism, and donate wheat or jaggery on Sunday.",
      repeatRemedyHi = "बड़े निर्णयों से पहले विनम्रता रखें और रविवार को गेहूँ या गुड़ का दान करें।",
      bestCareersEn = "Executive leadership, Government, Entrepreneurship, Medicine, Public Advisory",
      crystalMetalEn = "Gold / Copper / Ruby tone",
    ),
    2 to NumberVibrationProfile(
      number = 2,
      titleEn = "Number 2 · Intuition & Harmony",
      titleHi = "अंक 2 · अंतर्ज्ञान और सौहार्द",
      archetypeEn = "Lunar Flow · Emotional Intelligence",
      archetypeHi = "चंद्र ऊर्जा · संवेदनशीलता और संतुलन",
      luckyColorName = "Pearl White / Soft Silver",
      colorHex = 0xFF64B5F6,
      luckyDayEn = "Monday",
      luckyDayHi = "सोमवार",
      directionEn = "North-West",
      elementEn = "Pure Water",
      friendlyNumbers = listOf(1, 2, 3, 5, 6),
      neutralNumbers = listOf(4, 7),
      cautionNumbers = listOf(8, 9),
      coreTraitsEn = "Deep empathy, diplomatic grace, creative imagination, partnership magnetism, and acute reading of people.",
      coreTraitsHi = "गहरी संवेदनशीलता, कूटनीतिक सूझबूझ, रचनात्मक कल्पना और लोगों के मन को समझने की शक्ति।",
      lifePathGuidanceEn = "Pair intuition with written timelines so emotions never sway business deals. Stay hydrated and protect quiet evening rest.",
      lifePathGuidanceHi = "अंतर्ज्ञान के साथ लिखित योजना रखें ताकि भावनाएँ वित्तीय निर्णयों को प्रभावित न करें।",
      missingRemedyEn = "Drink water from a silver glass or keep a silver coin in your wallet, honor your mother/elders, and place a clean water bowl in the North-West.",
      missingRemedyHi = "चाँदी के गिलास में जल पिएँ, पर्स में चौकोर चाँदी रखें और माता/बुजुर्गों का आशीर्वाद लें।",
      repeatRemedyEn = "Avoid overthinking late at night, practice 10 minutes of rhythmic breathwork daily, and donate white rice or milk on Monday.",
      repeatRemedyHi = "रात्रि में अधिक चिंतन से बचें, प्राणायाम करें और सोमवार को सफेद चावल या दूध का दान करें।",
      bestCareersEn = "Counselling, Hospitality, Healthcare, Design, HR, Water/Liquid Trade",
      crystalMetalEn = "Silver / Pearl / Moonstone tone",
    ),
    3 to NumberVibrationProfile(
      number = 3,
      titleEn = "Number 3 · Wisdom & Expansion",
      titleHi = "अंक 3 · ज्ञान और विस्तार",
      archetypeEn = "Guru Wisdom · Dharma & Prosperity",
      archetypeHi = "गुरु ऊर्जा · विवेक, शिक्षा और उन्नति",
      luckyColorName = "Saffron Yellow / Turmeric Gold",
      colorHex = 0xFFFFC107,
      luckyDayEn = "Thursday",
      luckyDayHi = "गुरुवार",
      directionEn = "North-East",
      elementEn = "Sacred Wood",
      friendlyNumbers = listOf(1, 2, 3, 4, 7, 9),
      neutralNumbers = listOf(5, 6),
      cautionNumbers = listOf(8),
      coreTraitsEn = "Expansive wisdom, ethical judgment, mentoring charisma, optimism, financial foresight, and respect across communities.",
      coreTraitsHi = "व्यापक ज्ञान, नैतिक विवेक, मार्गदर्शन क्षमता, आशावाद और दीर्घकालिक समृद्धि।",
      lifePathGuidanceEn = "Invest steadily in learning, certification, and ethical partnerships. Teaching others multiplies your own prosperity rapidly.",
      lifePathGuidanceHi = "शिक्षा, नैतिक साझेदारी और दूसरों के मार्गदर्शन से आपका भाग्य तेजी से बढ़ता है।",
      missingRemedyEn = "Apply a subtle saffron/turmeric tilak on Thursdays, keep a small yellow notebook or crystal in the North-East, and study inspiring wisdom daily.",
      missingRemedyHi = "गुरुवार को केसर/हल्दी का तिलक लगाएँ और उत्तर-पूर्व दिशा में पीला रंग या पावन पुस्तक रखें।",
      repeatRemedyEn = "Stay grounded on promises without over-committing; donate chana dal or yellow sweets on Thursday and honor teachers.",
      repeatRemedyHi = "अधिक वादों से बचें और गुरुवार को चना दाल या पीली मिठाई दान करें।",
      bestCareersEn = "Teaching, Consulting, Finance Advisory, Law, Spiritual Leadership, Publishing",
      crystalMetalEn = "Yellow Gold / Citrine / Yellow Sapphire tone",
    ),
    // Internally tuned for action/courage/land/technical energy — NO conflicting planet name printed anywhere.
    4 to NumberVibrationProfile(
      number = 4,
      titleEn = "Number 4 · Action, Drive & Courage",
      titleHi = "अंक 4 · साहस, कर्म और ऊर्जा",
      archetypeEn = "Dynamic Fire · Strength & Precision",
      archetypeHi = "सक्रिय अग्नि ऊर्जा · दृढ़ता, भूमि और तकनीकी शक्ति",
      luckyColorName = "Coral Red / Terracotta",
      colorHex = 0xFFE55353,
      luckyDayEn = "Early Morning Power Window",
      luckyDayHi = "प्रातः सक्रिय ऊर्जा समय",
      directionEn = "South",
      elementEn = "Active Fire",
      friendlyNumbers = listOf(1, 2, 3, 6, 7),
      neutralNumbers = listOf(4, 5),
      cautionNumbers = listOf(8, 9),
      coreTraitsEn = "Fearless execution, razor focus under pressure, natural command over physical assets, property, engineering, and crisis turnaround.",
      coreTraitsHi = "निडर कार्यक्षमता, संकट में धैर्य, भूमि/प्रॉपर्टी एवं तकनीकी क्षेत्रों में दक्षता और तीव्र निर्णय शक्ति।",
      lifePathGuidanceEn = "Direct strong energy into structured fitness, timely milestones, and courageous problem-solving. Calm speech multiplies your wins.",
      lifePathGuidanceHi = "अपनी प्रबल ऊर्जा को नियमित व्यायाम, समयबद्ध लक्ष्य और शांत वाणी के साथ दिशा दें।",
      missingRemedyEn = "Keep a warm terracotta/copper decor piece in the South zone, wear a touch of coral or deep red in the morning, and engage in brisk sunrise walks.",
      missingRemedyHi = "दक्षिण दिशा में तांबे या टेराकोटा की वस्तु रखें और प्रातः लाल/कोरल रंग व नियमित व्यायाम का प्रयोग करें।",
      repeatRemedyEn = "Cool excess impatience with 5 minutes of slow exhale breathing, avoid impulsive arguments, and donate red lentils (masoor dal) weekly.",
      repeatRemedyHi = "जल्दबाजी व क्रोध पर नियंत्रण रखें, शांत श्वास अभ्यास करें और सप्ताह में एक बार मसूर दाल का दान करें।",
      bestCareersEn = "Real Estate, Engineering, Defense, Surgery, Manufacturing, Sports, Logistics",
      crystalMetalEn = "Copper / Terracotta / Garnet tone",
    ),
    // Internally tuned for luxury/harmony/arts/relationship/comfort energy — pure descriptor wording.
    5 to NumberVibrationProfile(
      number = 5,
      titleEn = "Number 5 · Harmony, Luxury & Grace",
      titleHi = "अंक 5 · सौंदर्य, संतुलन और समृद्धि",
      archetypeEn = "Refined Aesthetics · Heart & Comfort",
      archetypeHi = "सौंदर्य, कला, आकर्षण और सुख-सुविधा ऊर्जा",
      luckyColorName = "Lotus Pink / Pure White",
      colorHex = 0xFFEC407A,
      luckyDayEn = "Evening Harmony Window",
      luckyDayHi = "सांय सौहार्द एवं कला समय",
      directionEn = "South-East",
      elementEn = "Radiant Silk",
      friendlyNumbers = listOf(1, 2, 6, 8, 9),
      neutralNumbers = listOf(3, 4, 5),
      cautionNumbers = listOf(7),
      coreTraitsEn = "Magnetic charm, elevated taste, artistic fluency, relationship grace, hospitality talent, and natural pull toward comfort and fine quality.",
      coreTraitsHi = "आकर्षक व्यक्तित्व, उच्च रुचि, कलात्मक समझ, मधुर संबंध और सुख-समृद्धि को आकर्षित करने की क्षमता।",
      lifePathGuidanceEn = "Keep living and working spaces spotless, fragrant, and well-lit. Balance indulgence with disciplined long-term asset building.",
      lifePathGuidanceHi = "घर और कार्यस्थल को स्वच्छ, सुगंधित और सुव्यवस्थित रखें; विलासिता के साथ बचत भी संतुलित रखें।",
      missingRemedyEn = "Place a clean glass bowl with fresh white flowers or rose quartz in the South-East, use gentle natural fragrance, and dress neatly each evening.",
      missingRemedyHi = "दक्षिण-पूर्व में ताजे सफेद फूल या रोज क्वार्ट्ज रखें, सौम्य सुगंध का प्रयोग करें और स्वच्छ व आकर्षक वस्त्र पहनें।",
      repeatRemedyEn = "Avoid impulse luxury spending, maintain clear emotional boundaries, and donate white sweets or curd to needy families weekly.",
      repeatRemedyHi = "अनावश्यक खर्च पर संयम रखें और सप्ताह में एक बार सफेद मिठाई या दही का दान करें।",
      bestCareersEn = "Fashion, Luxury Retail, Interiors, Media, Hospitality, Automobiles, Beauty & Events",
      crystalMetalEn = "Silver / Rose Quartz / White Opal tone",
    ),
    // Internally tuned for intellect/business/communication/trade/accounts energy — pure descriptor wording.
    6 to NumberVibrationProfile(
      number = 6,
      titleEn = "Number 6 · Intellect, Trade & Speech",
      titleHi = "अंक 6 · बुद्धि, व्यापार और संवाद",
      archetypeEn = "Analytical Clarity · Commerce & Wit",
      archetypeHi = "तीव्र बुद्धि, संवाद कौशल, गणना और व्यापारिक समझ",
      luckyColorName = "Emerald Green / Fresh Mint",
      colorHex = 0xFF26A69A,
      luckyDayEn = "Mid-Day Clarity Window",
      luckyDayHi = "दोपहर निर्णय एवं व्यापार समय",
      directionEn = "North",
      elementEn = "Living Breeze",
      friendlyNumbers = listOf(1, 2, 4, 5, 6, 8, 9),
      neutralNumbers = listOf(3, 7),
      cautionNumbers = emptyList(),
      coreTraitsEn = "Sharp calculation, persuasive communication, multi-tasking agility, commercial instinct, writing fluency, and fast negotiation skill.",
      coreTraitsHi = "तेज गणना, प्रभावी संवाद, व्यापारिक सूझबूझ, लेखन क्षमता और त्वरित निर्णय कौशल।",
      lifePathGuidanceEn = "Document every agreement cleanly, keep accounts reconciled weekly, and leverage writing, digital marketing, or advisory skills.",
      lifePathGuidanceHi = "सभी अनुबंध लिखित रखें, सप्ताह में एक बार हिसाब जाँचें और संवाद/लेखन कौशल का लाभ उठाएँ।",
      missingRemedyEn = "Keep healthy green indoor plants in the North zone, write daily priorities in a green-ink notebook, and wear emerald green tones during key meetings.",
      missingRemedyHi = "उत्तर दिशा में हरे पौधे रखें, मुख्य बैठकों में हरा रंग धारण करें और दैनिक लक्ष्य लिखकर तय करें।",
      repeatRemedyEn = "Pause mental chatter with journaling, finish one priority before opening three new ones, and feed green fodder or donate green moong weekly.",
      repeatRemedyHi = "एक समय में एक मुख्य कार्य पूरा करें और सप्ताह में एक बार हरी मूंग या गाय को हरा चारा दें।",
      bestCareersEn = "Business & Trading, Accounting, Software, Marketing, Journalism, Brokerage, Law",
      crystalMetalEn = "Green Aventurine / Emerald tone / Brass pen",
    ),
    7 to NumberVibrationProfile(
      number = 7,
      titleEn = "Number 7 · Research & Spiritual Insight",
      titleHi = "अंक 7 · शोध और आध्यात्मिक अंतर्दृष्टि",
      archetypeEn = "Ketu Depth · Intuition & Truth",
      archetypeHi = "केतु ऊर्जा · गूढ़ ज्ञान, ध्यान और अनुसंधान",
      luckyColorName = "Smoky Grey / Mystic Violet",
      colorHex = 0xFF7E57C2,
      luckyDayEn = "Thursday / Sunday",
      luckyDayHi = "गुरुवार / रविवार",
      directionEn = "North-East / South-West",
      elementEn = "Ether Mist",
      friendlyNumbers = listOf(1, 3, 4, 6, 7),
      neutralNumbers = listOf(2, 8, 9),
      cautionNumbers = listOf(5),
      coreTraitsEn = "Deep investigative mind, quiet spiritual sensitivity, pattern recognition, loyalty to truth, and mastery in niche expertise.",
      coreTraitsHi = "गहन शोध क्षमता, आध्यात्मिक संवेदनशीलता, सत्य के प्रति निष्ठा और विशेषज्ञता की शक्ति।",
      lifePathGuidanceEn = "Trust verified data and inner stillness equally. Protect alone-time for deep work without completely isolating from family.",
      lifePathGuidanceHi = "तथ्यों और अंतर्ज्ञान दोनों का संतुलन रखें और परिवार से जुड़े रहते हुए एकांत में गहरा अध्ययन करें।",
      missingRemedyEn = "Spend 10 minutes in silent morning meditation, hang a subtle metal wind chime near a window, and feed stray dogs with kindness weekly.",
      missingRemedyHi = "प्रातः 10 मिनट मौन ध्यान करें और सप्ताह में एक बार श्वान (कुत्ते) को भोजन दें।",
      repeatRemedyEn = "Guard against cynicism or over-withdrawal; ground yourself in physical routine, sunlight, and community service.",
      repeatRemedyHi = "अत्यधिक एकांत या संदेह से बचें और नियमित धूप, व्यायाम व सेवा कार्य अपनाएँ।",
      bestCareersEn = "Research, Analytics, Astrology/Vastu, Coding, Healing, Philosophy, Audit",
      crystalMetalEn = "Cat's Eye vibe / Amethyst / Silver",
    ),
    8 to NumberVibrationProfile(
      number = 8,
      titleEn = "Number 8 · Karma, Discipline & Scale",
      titleHi = "अंक 8 · कर्म, अनुशासन और स्थायित्व",
      archetypeEn = "Shani Justice · Endurance & Empire",
      archetypeHi = "शनि ऊर्जा · न्याय, धैर्य और दीर्घकालिक सफलता",
      luckyColorName = "Royal Navy / Midnight Indigo",
      colorHex = 0xFF3949AB,
      luckyDayEn = "Saturday",
      luckyDayHi = "शनिवार",
      directionEn = "West",
      elementEn = "Deep Earth",
      friendlyNumbers = listOf(5, 6, 8, 9),
      neutralNumbers = listOf(7),
      cautionNumbers = listOf(1, 2, 3, 4),
      coreTraitsEn = "Unbreakable grit, fairness, organizational mastery, compounding wealth through patience, and capacity to govern huge responsibilities.",
      coreTraitsHi = "अटूट धैर्य, न्यायप्रियता, प्रबंधन कौशल और समय के साथ स्थायी साम्राज्य बनाने की शक्ति।",
      lifePathGuidanceEn = "Play the long game with spotless ethics. Never cut corners on taxes, staff wages, or promises—patience yields compounding rewards.",
      lifePathGuidanceHi = "ईमानदारी, समयपालन और कर्मचारियों के सम्मान से दीर्घकालिक सफलता सुनिश्चित होती है।",
      missingRemedyEn = "Organize the West zone cleanly with zero clutter, follow a fixed wake-up schedule, and light a mustard oil diya facing West on Saturday evening.",
      missingRemedyHi = "पश्चिम दिशा को साफ-सुथरा रखें, नियमित दिनचर्या अपनाएँ और शनिवार शाम सरसों तेल का दीपक जलाएँ।",
      repeatRemedyEn = "Soften perfectionism with warmth toward loved ones; serve underprivileged workers and donate black sesame or oil on Saturday.",
      repeatRemedyHi = "अत्यधिक कठोरता से बचें और शनिवार को जरूरतमंदों की सेवा या काले तिल का दान करें।",
      bestCareersEn = "Corporate Governance, Law, Banking, Industry, Mining, Supply Chain, Infrastructure",
      crystalMetalEn = "Iron / Steel / Blue Sapphire tone",
    ),
    // Internally tuned for bold ambition/global tech/breakthrough/magnetic rise — pure descriptor wording.
    9 to NumberVibrationProfile(
      number = 9,
      titleEn = "Number 9 · Breakthrough & Global Scale",
      titleHi = "अंक 9 · नवाचार, विस्तार और प्रभाव",
      archetypeEn = "Magnetic Strategy · Bold Transformation",
      archetypeHi = "तीव्र महत्वाकांक्षा, वैश्विक सोच और असाधारण परिवर्तन शक्ति",
      luckyColorName = "Electric Indigo / Deep Cyan",
      colorHex = 0xFF00ACC1,
      luckyDayEn = "Twilight Focus Window",
      luckyDayHi = "संध्या ध्यान एवं योजना समय",
      directionEn = "South-West / North",
      elementEn = "Electric Sky",
      friendlyNumbers = listOf(1, 3, 5, 6, 8, 9),
      neutralNumbers = listOf(7),
      cautionNumbers = listOf(2, 4),
      coreTraitsEn = "Breakthrough ambition, magnetic public presence, comfort with cutting-edge technology, global thinking, and rapid reinvention.",
      coreTraitsHi = "असाधारण महत्वाकांक्षा, आकर्षक जन-प्रभाव, आधुनिक तकनीक की समझ और त्वरित विस्तार क्षमता।",
      lifePathGuidanceEn = "Pair bold innovation with strict financial verification and grounded mentors. Channel restlessness into scalable digital or global projects.",
      lifePathGuidanceHi = "बड़े प्रयोगों के साथ वित्तीय जाँच और अनुभवी मार्गदर्शकों का साथ अवश्य रखें।",
      missingRemedyEn = "Keep a solid square silver piece in your wallet, declutter electronic cables in your workspace, and feed birds grains in the morning.",
      missingRemedyHi = "पर्स में चौकोर चाँदी का टुकड़ा रखें, कार्यस्थल की उलझी तारें व्यवस्थित रखें और पक्षियों को दाना डालें।",
      repeatRemedyEn = "Anchor ambitions in sleep hygiene and truth; avoid overnight hype traps and practice daily grounding silence with family.",
      repeatRemedyHi = "अफवाहों या शॉर्टकट से बचें, नियमित नींद रखें और परिवार के साथ शांत समय बिताएँ।",
      bestCareersEn = "AI & Emerging Tech, Aviation, Foreign Trade, Media, Brand Strategy, Politics, Scale-ups",
      crystalMetalEn = "Silver / Hessonite tone / Labradorite",
    ),
  )

  fun profileFor(number: Int): NumberVibrationProfile =
    PROFILES[number.coerceIn(1, 9)] ?: PROFILES.getValue(1)

  fun reduceToSingleDigit(raw: Int): Int {
    var n = abs(raw)
    if (n == 0) return 0
    while (n > 9) {
      var sum = 0
      var temp = n
      while (temp > 0) {
        sum += temp % 10
        temp /= 10
      }
      n = sum
    }
    return n
  }

  fun sumDigits(text: String): Int =
    text.filter { it.isDigit() }.sumOf { it - '0' }

  fun chaldeanCompound(name: String): Int =
    name.uppercase().sumOf { CHALDEAN_MAP[it] ?: 0 }

  fun pythagoreanCompound(name: String): Int =
    name.uppercase().sumOf { PYTHAGOREAN_MAP[it] ?: 0 }

  fun calculateKuaNumber(year: Int, gender: BirthGender): Int {
    val reducedYear = reduceToSingleDigit(year).coerceIn(1, 9)
    val raw = if (gender == BirthGender.MALE) {
      val diff = 11 - reducedYear
      if (diff <= 0) diff + 9 else diff
    } else {
      reducedYear + 4
    }
    var kua = reduceToSingleDigit(raw)
    if (kua == 5) kua = if (gender == BirthGender.MALE) 2 else 8
    return kua.coerceIn(1, 9)
  }

  fun compatibilityScore(a: Int, b: Int): Int {
    if (a == 0 || b == 0) return 55
    val pa = profileFor(a)
    val pb = profileFor(b)
    return when {
      a == b -> 92
      b in pa.friendlyNumbers && a in pb.friendlyNumbers -> 90
      b in pa.friendlyNumbers || a in pb.friendlyNumbers -> 78
      b in pa.cautionNumbers && a in pb.cautionNumbers -> 38
      b in pa.cautionNumbers || a in pb.cautionNumbers -> 52
      else -> 68
    }
  }

  fun analyze(
    fullName: String,
    businessName: String,
    businessFocus: BusinessFocus,
    day: Int,
    month: Int,
    year: Int,
    gender: BirthGender,
    mobileNumber: String,
    currentYear: Int = 2026,
  ): NumerologyReport {
    val safeDay = day.coerceIn(1, 31)
    val safeMonth = month.coerceIn(1, 12)
    val safeYear = year.coerceIn(1900, 2100)

    val driver = reduceToSingleDigit(safeDay).coerceIn(1, 9)
    val dobString = "%02d%02d%04d".format(safeDay, safeMonth, safeYear)
    val conductor = reduceToSingleDigit(sumDigits(dobString)).coerceIn(1, 9)
    val kua = calculateKuaNumber(safeYear, gender)
    val personalYear = reduceToSingleDigit(safeDay + safeMonth + currentYear).coerceIn(1, 9)

    // Lo Shu Grid digit frequencies: full DOB + Driver (if two-digit day) + Conductor + Kua
    val counts = (1..9).associateWith { 0 }.toMutableMap()
    dobString.forEach { ch ->
      val d = ch - '0'
      if (d in 1..9) counts[d] = (counts[d] ?: 0) + 1
    }
    if (safeDay > 9 && safeDay % 10 != 0) {
      counts[driver] = (counts[driver] ?: 0) + 1
    }
    counts[conductor] = (counts[conductor] ?: 0) + 1
    counts[kua] = (counts[kua] ?: 0) + 1

    val present = (1..9).filter { (counts[it] ?: 0) > 0 }
    val missing = (1..9).filter { (counts[it] ?: 0) == 0 }
    val repeating = (1..9).mapNotNull { n ->
      val c = counts[n] ?: 0
      if (c >= 2) n to c else null
    }

    val driverConductorHarmony = compatibilityScore(driver, conductor)

    // Energy score bar (0..100) per number 1..9
    val energyScores = (1..9).associateWith { n ->
      val count = counts[n] ?: 0
      val base = when {
        count == 0 -> 18
        count == 1 -> 74
        count == 2 -> 92
        count == 3 -> 84
        else -> 68
      }
      val bonus = (if (n == driver) 10 else 0) + (if (n == conductor) 10 else 0) + (if (n == kua) 5 else 0)
      (base + bonus).coerceIn(15, 100)
    }

    val planes = listOf(
      buildPlane("mental", "Mental Plane", "मानसिक तल", listOf(4, 9, 2), counts, 0xFF00ACC1,
        "Sharp strategy, memory, courage & breakthrough ideas.", "तीव्र स्मरण शक्ति, रणनीति और नवाचार।"),
      buildPlane("emotional", "Emotional Plane", "भावनात्मक तल", listOf(3, 5, 7), counts, 0xFFEC407A,
        "Wisdom, grace, artistic balance & deep intuition.", "विवेक, कलात्मक सौंदर्य और अंतर्ज्ञान।"),
      buildPlane("practical", "Practical Plane", "व्यावहारिक तल", listOf(8, 1, 6), counts, 0xFF26A69A,
        "Discipline, leadership & commercial execution.", "अनुशासन, नेतृत्व और व्यापारिक दक्षता।"),
      buildPlane("thought", "Thought Plane", "विचार तल", listOf(4, 3, 8), counts, 0xFFFFC107,
        "Courageous planning, wisdom & long-term endurance.", "साहसिक योजना, विवेक और धैर्य।"),
      buildPlane("will", "Will Plane", "संकल्प तल", listOf(9, 5, 1), counts, 0xFFF5A623,
        "Ambitious drive, magnetic poise & self-command.", "महत्वाकांक्षा, सौम्य प्रभाव और संकल्प शक्ति।"),
      buildPlane("action", "Action Plane", "कर्म तल", listOf(2, 7, 6), counts, 0xFF7E57C2,
        "Adaptive sensing, research depth & swift trade action.", "त्वरित निर्णय, शोध और व्यापारिक गति।"),
      buildPlane("golden", "Golden Yog (4-5-6)", "स्वर्ण योग (4-5-6)", listOf(4, 5, 6), counts, 0xFFD4AF37,
        "Drive + luxury harmony + commercial intellect for peak prosperity.", "साहस + सौंदर्य + व्यापारिक बुद्धि का महायोग।"),
      buildPlane("silver", "Silver Yog (2-5-8)", "रजत योग (2-5-8)", listOf(2, 5, 8), counts, 0xFF64B5F6,
        "Property stability, graceful relations & lasting material reserves.", "स्थायी संपत्ति, संतुलन और बचत शक्ति।"),
    )

    val lifeAreas = listOf(
      LifeAreaScore("Leadership", "नेतृत्व", avgEnergy(energyScores, 1, 4, 9), 0xFFF5A623),
      LifeAreaScore("Wealth & Trade", "धन व व्यापार", avgEnergy(energyScores, 6, 3, 8), 0xFF26A69A),
      LifeAreaScore("Love & Harmony", "संबंध व सुख", avgEnergy(energyScores, 5, 2, 6), 0xFFEC407A),
      LifeAreaScore("Intuition", "अंतर्ज्ञान", avgEnergy(energyScores, 2, 7, 3), 0xFF7E57C2),
      LifeAreaScore("Vitality & Action", "ऊर्जा व साहस", avgEnergy(energyScores, 4, 1, 9), 0xFFE55353),
      LifeAreaScore("Stability", "स्थिरता व धैर्य", avgEnergy(energyScores, 8, 2, 4), 0xFF3949AB),
    )

    val mobileEval = evaluateMobileNumber(mobileNumber, driver, conductor, missing)
    val personalNameEval = evaluateName(
      inputName = fullName.trim().ifBlank { "Sample Client" },
      driver = driver,
      conductor = conductor,
      missing = missing,
      isBusiness = false,
      focus = businessFocus,
    )
    val businessNameEval = evaluateName(
      inputName = businessName.trim().ifBlank { "Your Venture" },
      driver = driver,
      conductor = conductor,
      missing = missing,
      isBusiness = true,
      focus = businessFocus,
    )

    val dProf = profileFor(driver)
    val cProf = profileFor(conductor)
    val executiveEn =
      "Driver $driver (${dProf.archetypeEn}) paired with Conductor $conductor (${cProf.archetypeEn}) gives " +
        "$driverConductorHarmony% core synergy. Your grid holds ${present.size}/9 active vibrations " +
        "with ${missing.size} missing zone(s) to balance through targeted colors, directions, and daily habits."
    val executiveHi =
      "मूलांक $driver (${dProf.archetypeHi}) और भाग्यांक $conductor (${cProf.archetypeHi}) का सामंजस्य $driverConductorHarmony% है। " +
        "आपकी लो-शु ग्रिड में ${present.size}/9 अंक सक्रिय हैं और ${missing.size} लुप्त अंकों के लिए विशेष उपाय दिए गए हैं।"
    val luckyLine = "Lucky Colors: ${dProf.luckyColorName} · ${cProf.luckyColorName} | Timing: ${dProf.luckyDayEn} & ${cProf.luckyDayEn} | Personal Year $currentYear: #$personalYear"

    return NumerologyReport(
      fullName = fullName.trim().ifBlank { "Sample Client" },
      businessName = businessName.trim().ifBlank { "Your Venture" },
      businessFocus = businessFocus,
      day = safeDay,
      month = safeMonth,
      year = safeYear,
      gender = gender,
      driverNumber = driver,
      conductorNumber = conductor,
      kuaNumber = kua,
      personalYearNumber = personalYear,
      driverConductorHarmonyPercent = driverConductorHarmony,
      loShuCounts = counts,
      presentNumbers = present,
      missingNumbers = missing,
      repeatingNumbers = repeating,
      numberEnergyScores = energyScores,
      planes = planes,
      lifeAreas = lifeAreas,
      mobileEval = mobileEval,
      personalNameEval = personalNameEval,
      businessNameEval = businessNameEval,
      executiveSummaryEn = executiveEn,
      executiveSummaryHi = executiveHi,
      luckySummaryLine = luckyLine,
    )
  }

  private fun buildPlane(
    id: String,
    nameEn: String,
    nameHi: String,
    nums: List<Int>,
    counts: Map<Int, Int>,
    colorHex: Long,
    meaningEn: String,
    meaningHi: String,
  ): PlaneAnalysis {
    val present = nums.count { (counts[it] ?: 0) > 0 }
    val pct = when (present) {
      3 -> 100
      2 -> 68
      1 -> 36
      else -> 12
    }
    return PlaneAnalysis(id, nameEn, nameHi, nums, present, pct, colorHex, meaningEn, meaningHi)
  }

  private fun avgEnergy(map: Map<Int, Int>, a: Int, b: Int, c: Int): Int =
    (((map[a] ?: 50) + (map[b] ?: 50) + (map[c] ?: 50)) / 3).coerceIn(15, 100)

  private fun evaluateMobileNumber(
    raw: String,
    driver: Int,
    conductor: Int,
    missing: List<Int>,
  ): MobileNumberEvaluation {
    val digits = raw.filter { it.isDigit() }.takeLast(10)
    val compound = if (digits.isNotEmpty()) sumDigits(digits) else 0
    val single = if (compound > 0) reduceToSingleDigit(compound) else 0
    val lastFour = if (digits.length >= 4) sumDigits(digits.takeLast(4)) else compound
    val lastFourSingle = reduceToSingleDigit(lastFour)

    val compatDriver = compatibilityScore(single, driver)
    val compatCond = compatibilityScore(single, conductor)
    val missingBonus = digits.count { (it - '0') in missing }.coerceAtMost(3) * 4
    val zeroPenalty = if (digits.endsWith("0")) 12 else 0
    val repeat888Penalty = if (digits.contains("888") || digits.contains("444")) 8 else 0
    val score = if (digits.length < 10) {
      64
    } else {
      ((compatDriver * 0.45 + compatCond * 0.45) + missingBonus - zeroPenalty - repeat888Penalty)
        .toInt()
        .coerceIn(28, 98)
    }

    val verdictEn = when {
      digits.length < 10 -> "Enter your 10-digit mobile number to score it. Below are top-matched numbers for your Driver $driver & Conductor $conductor."
      score >= 82 -> "Highly auspicious mobile vibration ($single) strongly supporting your Driver $driver & Conductor $conductor."
      score >= 65 -> "Supportive balanced number ($single). Tuning the last 4 digits can unlock even stronger trade & harmony flow."
      else -> "Challenging friction detected with total $single. Consider switching or adding a secondary SIM aligned to your suggested numbers."
    }
    val verdictHi = when {
      digits.length < 10 -> "अपने 10 अंकों के मोबाइल नंबर की जाँच करें या नीचे दिए गए शुभ सुझाव अपनाएँ।"
      score >= 82 -> "यह मोबाइल नंबर (योग $single) आपके मूलांक $driver और भाग्यांक $conductor के लिए अत्यंत शुभ है।"
      score >= 65 -> "यह मध्यम व संतुलित नंबर है; अंतिम 4 अंकों में सुधार से लाभ बढ़ सकता है।"
      else -> "इस नंबर में ऊर्जा घर्षण है; नीचे दिए गए अनुकूल कुल योग वाला नंबर अपनाना बेहतर रहेगा।"
    }

    val highlights = mutableListOf<String>()
    if (digits.isNotEmpty()) {
      highlights.add("Compound Total: $compound → Core Vibration: $single (${profileFor(single.coerceIn(1, 9)).luckyColorName})")
      highlights.add("Last 4 Digits Energy: $lastFour → $lastFourSingle (Governs daily calls & closing deals)")
      val freq = (1..9).mapNotNull { d ->
        val c = digits.count { it == ('0' + d) }
        if (c >= 3) "Digit $d repeats $c× — balance its energy" else null
      }
      highlights.addAll(freq)
      val coversMissing = missing.filter { m -> digits.contains('0' + m) }
      if (coversMissing.isNotEmpty()) {
        highlights.add("Fills Missing Grid Numbers: ${coversMissing.joinToString(", ")}")
      }
    }

    val preferredTotals = (profileFor(driver).friendlyNumbers + profileFor(conductor).friendlyNumbers)
      .distinct()
      .sortedByDescending { compatibilityScore(it, driver) + compatibilityScore(it, conductor) }
      .take(4)

    val fillPool = (missing + listOf(6, 5, 1, 3)).distinct()
    val suggestions = preferredTotals.flatMapIndexed { i, target ->
      listOf(0, 1).map { variant ->
        val a = fillPool[(i + variant) % fillPool.size]
        val b = fillPool[(i + variant + 1) % fillPool.size]
        val c = target
        val d = ((a + b + c) % 9).let { if (it == 0) 9 else it }
        val basePrefix = "9${(a + 1).coerceAtMost(9)}$b$c${(target % 9).let { if (it == 0) 6 else it }}6"
        val partial = "$basePrefix$a$b$c$d"
        val sum = sumDigits(partial)
        val delta = (target - reduceToSingleDigit(sum) + 9) % 9
        val tunedLast = ((partial.last() - '0') + delta).let { if (it > 9) it - 9 else if (it == 0) 9 else it }
        val finalNum = partial.dropLast(1) + tunedLast
        val fSum = sumDigits(finalNum)
        val fSingle = reduceToSingleDigit(fSum)
        val mScore = ((compatibilityScore(fSingle, driver) + compatibilityScore(fSingle, conductor)) / 2 + 6).coerceIn(80, 98)
        MobileSuggestion(
          sampleNumber = "${finalNum.take(5)}-${finalNum.drop(5)}",
          endingPattern = finalNum.takeLast(4),
          compoundSum = fSum,
          singleSum = fSingle,
          matchScore = mScore,
          reasonEn = "Total $fSum→$fSingle · ${profileFor(fSingle).archetypeEn.substringBefore("·").trim()}",
        )
      }
    }.take(6)

    return MobileNumberEvaluation(
      rawNumber = raw,
      digitsOnly = digits,
      compoundTotal = compound,
      reducedTotal = single,
      lastFourTotal = lastFour,
      scorePercent = score,
      verdictEn = verdictEn,
      verdictHi = verdictHi,
      digitHighlightsEn = highlights,
      suggestedNumbers = suggestions,
    )
  }

  private fun evaluateName(
    inputName: String,
    driver: Int,
    conductor: Int,
    missing: List<Int>,
    isBusiness: Boolean,
    focus: BusinessFocus,
  ): NameEvaluation {
    val chCompound = chaldeanCompound(inputName)
    val chSingle = if (chCompound > 0) reduceToSingleDigit(chCompound) else 1
    val pyCompound = pythagoreanCompound(inputName)
    val pySingle = if (pyCompound > 0) reduceToSingleDigit(pyCompound) else 1

    val baseCompat = (compatibilityScore(chSingle, driver) + compatibilityScore(chSingle, conductor)) / 2
    val focusBonus = if (isBusiness && chSingle in focus.preferredTargets) 8 else 0
    val missingBonus = if (chSingle in missing) 6 else 0
    val compat = (baseCompat + focusBonus + missingBonus).coerceIn(32, 98)

    val label = if (isBusiness) "Business Name" else "Personal Name"
    val verdictEn = when {
      compat >= 82 -> "Strong $label vibration ($chCompound → $chSingle)! Harmonizes wonderfully with Driver $driver & Conductor $conductor."
      compat >= 66 -> "Balanced $label ($chCompound → $chSingle). A slight spelling shift toward your target total can boost growth."
      else -> "Friction detected in $label ($chCompound → $chSingle). Tuning spelling to a friendly total is strongly advised."
    }
    val verdictHi = when {
      compat >= 82 -> "यह नाम (योग $chCompound → $chSingle) आपके मूलांक व भाग्यांक से उत्तम तालमेल रखता है।"
      compat >= 66 -> "यह संतुलित नाम है; स्पेलिंग में हल्के सुधार से बेहतर परिणाम मिल सकते हैं।"
      else -> "नाम के योग ($chSingle) में घर्षण है; नीचे दिए गए अनुकूल योग के अनुसार स्पेलिंग सुधारें।"
    }

    val targets = (if (isBusiness) focus.preferredTargets else profileFor(driver).friendlyNumbers)
      .filter { compatibilityScore(it, conductor) >= 68 }
      .distinct()
      .take(4)
      .ifEmpty { listOf(1, 3, 5, 6) }

    val tips = mutableListOf(
      "Chaldean Sound Total: $chCompound → $chSingle | Pythagorean Rhythm: $pySingle",
      "Optimal Target Totals: ${targets.joinToString(", ")} (harmonized with Driver $driver & Conductor $conductor)",
    )
    if (missing.isNotEmpty()) {
      tips.add("Boosting missing Lo Shu number(s) ${missing.take(2).joinToString(", ")} inside brand taglines balances your grid.")
    }

    val cleanRoot = inputName.trim().split(Regex("\\s+")).firstOrNull().orEmpty().ifBlank { if (isBusiness) "Aura" else "Aarav" }
    val suffixes = if (isBusiness) {
      listOf("Global", "Core", "Edge", "Ventures", "Studios", "Hub", "Crest", "Works")
    } else {
      listOf("A", "AA", "I", "E", "N", "H")
    }

    val suggestions = targets.flatMapIndexed { idx, t ->
      val compoundCandidates = listOf(14, 15, 19, 21, 23, 24, 32, 33, 37, 41, 42, 46, 51)
        .filter { reduceToSingleDigit(it) == t }
        .take(2)
        .ifEmpty { listOf(18 + t) }
      compoundCandidates.mapIndexed { sIdx, targetCompound ->
        val title = if (isBusiness) {
          val suf = suffixes[(idx * 2 + sIdx) % suffixes.size]
          "$cleanRoot $suf"
        } else {
          val letter = suffixes[(idx + sIdx) % suffixes.size]
          val tuned = if (sIdx == 0) "$cleanRoot$letter" else "$cleanRoot ${letter}."
          tuned
        }
        val actualCompound = chaldeanCompound(title)
        val actualSingle = reduceToSingleDigit(actualCompound).coerceIn(1, 9)
        NameSuggestion(
          title = title,
          compoundValue = targetCompound,
          singleValue = t,
          noteEn = "Target $targetCompound→$t (${profileFor(t).archetypeEn.substringBefore("·").trim()}) · Current '$title' = $actualCompound→$actualSingle",
        )
      }
    }.take(6)

    return NameEvaluation(
      inputName = inputName,
      chaldeanCompound = chCompound,
      chaldeanSingle = chSingle,
      pythagoreanSingle = pySingle,
      compatibilityPercent = compat,
      verdictEn = verdictEn,
      verdictHi = verdictHi,
      tuningTipsEn = tips,
      suggestedPatterns = suggestions,
    )
  }

  /**
   * Builds a deep, bilingual Life Path Report strictly aligned with the app's researched
   * number vibration mapping (1–9) with conflict-free wording for numbers 4, 5, 6, and 9.
   */
  fun buildLifePathReport(report: NumerologyReport): LifePathReport {
    val lp = report.conductorNumber.coerceIn(1, 9)
    val driver = report.driverNumber.coerceIn(1, 9)
    val p = profileFor(lp)
    val dp = profileFor(driver)

    val phaseOneNumber = reduceToSingleDigit(report.month + report.day).coerceIn(1, 9)
    val phaseTwoNumber = reduceToSingleDigit(report.day + report.year).coerceIn(1, 9)
    val phaseThreeNumber = lp
    val p1 = profileFor(phaseOneNumber)
    val p2 = profileFor(phaseTwoNumber)
    val ageShift1 = (36 - lp).coerceIn(27, 35)
    val ageShift2 = ageShift1 + 9

    val strengthsEn = listOf(
      "Core Life Direction (#$lp): ${p.coreTraitsEn}",
      "Inner Operating Style (Driver #$driver): ${dp.coreTraitsEn}",
      "Natural Career Domains: ${p.bestCareersEn}",
      "Harmonized Synergy Score: ${report.driverConductorHarmonyPercent}% between daily instinct and long-term destiny",
    )
    val strengthsHi = listOf(
      "मुख्य जीवन दिशा (भाग्यांक #$lp): ${p.coreTraitsHi}",
      "आंतरिक कार्यशैली (मूलांक #$driver): ${dp.coreTraitsHi}",
      "अनुकूल कार्य क्षेत्र: ${p.bestCareersEn}",
      "मूलांक-भाग्यांक तालमेल: ${report.driverConductorHarmonyPercent}%",
    )

    val watchoutsEn = when (lp) {
      4 -> listOf(
        "Channel intense inner drive into clear milestones instead of hurried friction.",
        "Avoid impulsive decisions during high-stress deadlines; ground energy with physical discipline.",
      )
      5 -> listOf(
        "Balance comfort and refined taste with disciplined savings and written budgets.",
        "Keep clear boundaries in relationships so charm never blurs practical priorities.",
      )
      6 -> listOf(
        "Avoid mental overload from juggling too many parallel projects at once.",
        "Double-check written terms, figures, and contracts before final sign-off.",
      )
      9 -> listOf(
        "Verify bold ideas with grounded mentors and transparent financial audits.",
        "Protect nightly rest and stay centered amid fast-moving digital or global change.",
      )
      else -> listOf(
        "Honor your caution numbers (${p.cautionNumbers.joinToString(", ").ifEmpty { "None" }}) by pausing before major commitments.",
        "Stay balanced during Personal Year #${report.personalYearNumber} with steady daily discipline.",
      )
    }
    val watchoutsHi = when (lp) {
      4 -> listOf(
        "अपनी तीव्र ऊर्जा को जल्दबाजी के बजाय स्पष्ट लक्ष्यों और नियमित अनुशासन में लगाएँ।",
        "दबाव में त्वरित विवाद या भावनात्मक निर्णय लेने से बचें।",
      )
      5 -> listOf(
        "सुख-सुविधा और सौंदर्य के साथ नियमित बचत व लिखित बजट का संतुलन बनाए रखें।",
        "संबंधों में स्पष्ट सीमाएँ रखें ताकि व्यावहारिक लक्ष्य प्रभावित न हों।",
      )
      6 -> listOf(
        "एक साथ अनेक कार्य खोलकर मानसिक थकान से बचें; प्राथमिकता तय कर कार्य पूरा करें।",
        "किसी भी अनुबंध या वित्तीय सौदे पर हस्ताक्षर से पहले शर्तों की लिखित जाँच करें।",
      )
      9 -> listOf(
        "बड़े नवाचार या विस्तार से पहले अनुभवी मार्गदर्शकों और वित्तीय आँकड़ों की पुष्टि करें।",
        "तेज बदलाव के बीच नियमित नींद और पारिवारिक शांत समय सुरक्षित रखें।",
      )
      else -> listOf(
        "सावधानी वाले अंकों (${p.cautionNumbers.joinToString(", ").ifEmpty { "कोई नहीं" }}) के समय बड़े निर्णयों में धैर्य रखें।",
        "व्यक्तिगत वर्ष #${report.personalYearNumber} में नियमित दिनचर्या बनाए रखें।",
      )
    }

    val phases = listOf(
      LifePathPhase(
        titleEn = "Foundation Phase (Birth – Age $ageShift1)",
        titleHi = "नींव काल (जन्म से $ageShift1 वर्ष)",
        dominantNumber = phaseOneNumber,
        colorHex = p1.colorHex,
        focusEn = "${p1.titleEn} · Focus on learning skills, habit building, and shaping your core identity. Best timing: ${p1.luckyDayEn}.",
        focusHi = "${p1.titleHi} · कौशल विकास, अनुशासन और पहचान निर्माण पर ध्यान दें। उत्तम समय: ${p1.luckyDayHi}।",
      ),
      LifePathPhase(
        titleEn = "Expansion Phase (Age ${ageShift1 + 1} – $ageShift2)",
        titleHi = "विस्तार काल (${ageShift1 + 1} से $ageShift2 वर्ष)",
        dominantNumber = phaseTwoNumber,
        colorHex = p2.colorHex,
        focusEn = "${p2.titleEn} · Career acceleration, strategic partnerships, and wealth compounding. Best zone: ${p2.directionEn}.",
        focusHi = "${p2.titleHi} · करियर विस्तार, सही साझेदारी और संपत्ति निर्माण का चरण। अनुकूल दिशा: ${p2.directionEn}।",
      ),
      LifePathPhase(
        titleEn = "Mastery & Legacy Phase (Age ${ageShift2 + 1}+)",
        titleHi = "सिद्धि व विरासत काल (${ageShift2 + 1}+ वर्ष)",
        dominantNumber = phaseThreeNumber,
        colorHex = p.colorHex,
        focusEn = "${p.titleEn} · Fulfilling your true Life Path destiny, mentoring others, and enjoying lasting peace. Key remedy tone: ${p.crystalMetalEn}.",
        focusHi = "${p.titleHi} · वास्तविक जीवन उद्देश्य की पूर्ति, मार्गदर्शन और स्थायी शांति। सहायक तत्व: ${p.crystalMetalEn}।",
      ),
    )

    val personalYearProfile = profileFor(report.personalYearNumber.coerceIn(1, 9))

    return LifePathReport(
      lifePathNumber = lp,
      driverNumber = driver,
      titleEn = "Life Path #$lp · ${p.titleEn.substringAfter("·").trim()}",
      titleHi = "लाइफ पाथ #$lp · ${p.titleHi.substringAfter("·").trim()}",
      colorHex = p.colorHex,
      purposeSummaryEn = p.lifePathGuidanceEn,
      purposeSummaryHi = p.lifePathGuidanceHi,
      luckyWindowEn = p.luckyDayEn,
      luckyWindowHi = p.luckyDayHi,
      luckyColorEn = p.luckyColorName,
      luckyDirectionEn = p.directionEn,
      elementEn = p.elementEn,
      crystalMetalEn = p.crystalMetalEn,
      friendlyNumbers = p.friendlyNumbers,
      cautionNumbers = p.cautionNumbers,
      strengthsEn = strengthsEn,
      strengthsHi = strengthsHi,
      watchoutsEn = watchoutsEn,
      watchoutsHi = watchoutsHi,
      phases = phases,
      personalYearTitleEn = "Current Personal Year #${report.personalYearNumber} · ${personalYearProfile.titleEn.substringAfter("·").trim()}",
      personalYearGuidanceEn = personalYearProfile.lifePathGuidanceEn,
      personalYearGuidanceHi = personalYearProfile.lifePathGuidanceHi,
      lifePathRemedyEn = p.missingRemedyEn,
      lifePathRemedyHi = p.missingRemedyHi,
    )
  }
}

data class LifePathPhase(
  val titleEn: String,
  val titleHi: String,
  val dominantNumber: Int,
  val colorHex: Long,
  val focusEn: String,
  val focusHi: String,
)

data class LifePathReport(
  val lifePathNumber: Int,
  val driverNumber: Int,
  val titleEn: String,
  val titleHi: String,
  val colorHex: Long,
  val purposeSummaryEn: String,
  val purposeSummaryHi: String,
  val luckyWindowEn: String,
  val luckyWindowHi: String,
  val luckyColorEn: String,
  val luckyDirectionEn: String,
  val elementEn: String,
  val crystalMetalEn: String,
  val friendlyNumbers: List<Int>,
  val cautionNumbers: List<Int>,
  val strengthsEn: List<String>,
  val strengthsHi: List<String>,
  val watchoutsEn: List<String>,
  val watchoutsHi: List<String>,
  val phases: List<LifePathPhase>,
  val personalYearTitleEn: String,
  val personalYearGuidanceEn: String,
  val personalYearGuidanceHi: String,
  val lifePathRemedyEn: String,
  val lifePathRemedyHi: String,
)
