package com.example.ui.components

import java.util.Locale

enum class TutorialLanguage(
  val code: String,
  val nativeLabel: String,
  val locale: Locale,
) {
  HI("hi", "हिंदी", Locale("hi", "IN")),
  EN("en", "English", Locale("en", "IN")),
  PA("pa", "ਪੰਜਾਬੀ", Locale("pa", "IN")),
  MR("mr", "मराठी", Locale("mr", "IN")),
  GU("gu", "ગુજરાતી", Locale("gu", "IN")),
  BN("bn", "বাংলা", Locale("bn", "IN")),
  TA("ta", "தமிழ்", Locale("ta", "IN")),
  TE("te", "తెలుగు", Locale("te", "IN")),
  KN("kn", "ಕನ್ನಡ", Locale("kn", "IN")),
  ML("ml", "മലയാളം", Locale("ml", "IN")),
  UR("ur", "اردو", Locale("ur", "IN")),
  ES("es", "Español", Locale("es", "ES")),
}

data class TutorialSceneCopy(
  val badge: String,
  val title: String,
  val subtitle: String,
  val bullets: List<String> = emptyList(),
  val footer: String = "",
)

data class TutorialLanguagePack(
  val dialogTitle: String,
  val playLabel: String,
  val pauseLabel: String,
  val replayLabel: String,
  val nextLabel: String,
  val prevLabel: String,
  val voiceOnLabel: String,
  val voiceOffLabel: String,
  val ctaButton: String,
  val tenantLabel: String,
  val landlordLabel: String,
  val friendlyLabel: String,
  val hostileLabel: String,
  val lagnaUnit: String,
  val moonUnit: String,
  val sunUnit: String,
  val dayEq: String,
  val monthEq: String,
  val yearEq: String,
  val samplePlanTitle: String,
  val samplePlanDesc: String,
  val family3mTitle: String,
  val family3mDesc: String,
  val scenes: List<TutorialSceneCopy>,
)

object HowItWorksTutorialContent {

  val DEFAULT_LANGUAGE: TutorialLanguage = TutorialLanguage.HI
  const val SCENE_COUNT = 5

  fun packFor(lang: TutorialLanguage): TutorialLanguagePack = when (lang) {
    TutorialLanguage.HI -> TutorialLanguagePack(
      dialogTitle = "यह कैसे काम करता है — एनिमेटेड वीडियो",
      playLabel = "चलाएँ",
      pauseLabel = "रोकें",
      replayLabel = "फिर देखें",
      nextLabel = "अगला",
      prevLabel = "पिछला",
      voiceOnLabel = "आवाज़ चालू",
      voiceOffLabel = "आवाज़ बंद",
      ctaButton = "पैकेज चुनें और शुरू करें",
      tenantLabel = "किराएदार (ग्रह)",
      landlordLabel = "मकान मालिक (पद स्वामी)",
      friendlyLabel = "मित्रवत = शुभ फल",
      hostileLabel = "शत्रुता = कष्टकारी फल",
      lagnaUnit = "800 सेकंड / भाग",
      moonUnit = "400 मिनट / भाग",
      sunUnit = "80 घंटे / भाग",
      dayEq = "108 × 800 से. = 1 दिन",
      monthEq = "108 × 400 मि. = 1 महीना",
      yearEq = "108 × 80 घं. = 1 वर्ष",
      samplePlanTitle = "2 सप्ताह फैमिली सैंपल प्लान",
      samplePlanDesc = "50% डिस्काउंटेड (4 कुंडली + 1 वास्तु · ₹500) — शोध परखने का सबसे आसान तरीका।",
      family3mTitle = "3 माह फैमिली प्लान",
      family3mDesc = "84 दिनों के गहरे उपाय, दैनिक जाप और डायरेक्ट प्रमोटर पात्रता।",
      scenes = listOf(
        TutorialSceneCopy(
          badge = "दृश्य 1 · 108 कदमों का राशि चक्र",
          title = "9 ग्रह और लग्न 108 भागों में घूमते हैं",
          subtitle = "पूरा राशि चक्र 12 राशियों और 27 नक्षत्रों से मिलकर कुल 108 चरणों (पदों) में बँटा है। सूर्य, चंद्र, मंगल, बुध, गुरु, शुक्र, शनि, राहु, केतु और लग्न हर पल इन 108 घरों में आगे बढ़ते रहते हैं।",
          bullets = listOf(
            "12 राशियाँ × 9 पद = 108 वैज्ञानिक चरण",
            "लग्न और 9 ग्रह लगातार अपने-अपने कोण पर चलते हैं",
          ),
        ),
        TutorialSceneCopy(
          badge = "दृश्य 2 · वैज्ञानिक समय व मकान मालिक नियम",
          title = "800 सेकंड, 400 मिनट, 80 घंटे का अद्भुत गणित",
          subtitle = "लग्न 1 भाग में 800 सेकंड रहकर 1 दिन बनाता है, चंद्रमा 400 मिनट रहकर 1 महीना बनाता है, और सूर्य 80 घंटे रहकर 1 पूरा वर्ष बनाता है — यह ज्योतिष की अद्भुत वैज्ञानिक गणना है!",
          bullets = listOf(
            "हर 108 भाग एक घर है; उस भाग का स्वामी 'मकान मालिक' है और आने वाला ग्रह 'किराएदार' है।",
            "मित्रवत संबंध = सुखद व शुभ परिणाम · शत्रु संबंध = बाधाएँ और तनाव।",
            "9 ग्रह और लग्न मिलकर आपके जीवन की पूरी परिस्थिति तय करते हैं।",
          ),
        ),
        TutorialSceneCopy(
          badge = "दृश्य 3 · Astrolab△E की महा-एंट्री",
          title = "यहीं शुरू होती है Astrolab△E की भूमिका",
          subtitle = "हमारी अनूठी और वैज्ञानिक उपाय प्रणाली से हम सभी 108 घरों में किराएदार और मकान मालिक के संबंध को मज़बूत, शांत और सकारात्मक बनाते हैं।",
          bullets = listOf(
            "12 राशियों/भावों में 9 ग्रहों का सूक्ष्म संतुलन",
            "आपकी आस्था के अनुसार वैज्ञानिक नाम जाप तकनीक",
            "विशेष हवन सामग्री व धातुओं के साथ आध्यात्मिक हवन व वास्तु उपाय",
          ),
        ),
        TutorialSceneCopy(
          badge = "दृश्य 4 · ईश्वर का सैटेलाइट व Astrolab टावर",
          title = "खुशहाल घर को जोड़ें जीवन बदलने वाले रिचार्ज से",
          subtitle = "आपको बस Astrolab△E टावर से जुड़ना है — जो पहले से ही ईश्वर (GOD) के सहायक सैटेलाइट से जुड़ा है — हमारे जीवन बदलने वाले रिचार्ज प्लान्स के माध्यम से।",
          bullets = listOf(
            "सकारात्मक ऊर्जा तरंगें आपके घर, परिवार और जीवन में निरंतर प्रवाहित होती हैं।",
            "ज्योतिष + वास्तु + नाम जाप = ट्रायंगल ऑफ लाइफ सुरक्षा।",
          ),
        ),
        TutorialSceneCopy(
          badge = "दृश्य 5 · हमारे सभी 5 पैकेज",
          title = "हमारे सभी 5 पैकेज — 2 सप्ताह से 1 वर्ष तक",
          subtitle = "नीचे दिए गए सभी 5 जीवन बदलने वाले पैकेज देखें। अनुभव की शुरुआत के लिए 2 सप्ताह या 3 माह पैक अनुशंसित हैं।",
          footer = "हम पर और उस ईश्वर पर भरोसा रखें जिनकी कृपा से आप यह देख रहे हैं।",
        ),
      ),
    )

    TutorialLanguage.EN -> TutorialLanguagePack(
      dialogTitle = "How It Works — Animated Tutorial",
      playLabel = "Play",
      pauseLabel = "Pause",
      replayLabel = "Replay",
      nextLabel = "Next",
      prevLabel = "Prev",
      voiceOnLabel = "Voice On",
      voiceOffLabel = "Voice Off",
      ctaButton = "Choose Your Package Now",
      tenantLabel = "Tenant (Planet)",
      landlordLabel = "Landlord (Part Ruler)",
      friendlyLabel = "Friendly = Positive Results",
      hostileLabel = "Enemy = Tough Results",
      lagnaUnit = "800 Seconds / Part",
      moonUnit = "400 Minutes / Part",
      sunUnit = "80 Hours / Part",
      dayEq = "108 × 800s = 1 Day",
      monthEq = "108 × 400m = 1 Month",
      yearEq = "108 × 80h = 1 Year",
      samplePlanTitle = "2 Weeks Family Sample Plan",
      samplePlanDesc = "50% Discounted (4 Kundli + 1 Vastu · Rs 500) — ideal to experience our research.",
      family3mTitle = "3 Months Family Plan",
      family3mDesc = "84 days of deep remedies, daily jaap & direct promoter eligibility.",
      scenes = listOf(
        TutorialSceneCopy(
          badge = "Scene 1 · 108-Step Zodiac",
          title = "9 Planets & Lagna Move Through 108 Steps",
          subtitle = "The complete Zodiac divides into 12 Rashis and 27 Nakshatras — 108 exact cosmic steps. The 9 planets and Lagna continuously travel through these 108 homes.",
          bullets = listOf(
            "12 Rashis × 9 Padas = 108 scientific divisions",
            "Lagna and all 9 planets move at distinct harmonic speeds",
          ),
        ),
        TutorialSceneCopy(
          badge = "Scene 2 · Scientific Timing & Tenant–Landlord",
          title = "800 Sec, 400 Min, 80 Hrs — Pure Science",
          subtitle = "Lagna stays 800 seconds in 1 of 108 parts to form a Day, Moon stays 400 minutes to form a Month, and Sun stays 80 hours to form a Year.",
          bullets = listOf(
            "Each planet is a Tenant; each of the 108 parts is a Home owned by its Landlord planet.",
            "Friendly Tenant–Landlord = good results; unfriendly = struggles & delays.",
            "All 9 planets + Lagna collectively shape your life situation.",
          ),
        ),
        TutorialSceneCopy(
          badge = "Scene 3 · Astrolab△E Enters",
          title = "Here Comes Our Role",
          subtitle = "Through our unique scientific remedy system, we turn every one of the 108 Tenant–Landlord home relationships strong, harmonious, and positive.",
          bullets = listOf(
            "9-planet adjustments across all 12 Rashis & Bhavas",
            "Daily faith-aligned scientific Naam Jaap technique",
            "Spiritual Havans with special havan samagris, metals & Vastu corrections",
          ),
        ),
        TutorialSceneCopy(
          badge = "Scene 4 · GOD Satellite & Astrolab Tower",
          title = "Connect Your Home With Recharge Plans",
          subtitle = "All you have to do is connect with the Astrolab△E Tower — already linked with GOD's helping satellite — through our life-changing recharge plans.",
          bullets = listOf(
            "Continuous positive vibrations reach you, your family, and your home.",
            "Astrology + Vastu + Jaap = Triangle of Life protection.",
          ),
        ),
        TutorialSceneCopy(
          badge = "Scene 5 · All 5 Packages",
          title = "All 5 Recharge Plans — 2 Weeks to 1 Year",
          subtitle = "Explore all 5 plans below. We recommend beginning with the 2 Weeks Starter Pack or the 3 Months Pack for complete transformation.",
          footer = "Trust in us and in GOD, by whose grace you are watching this video.",
        ),
      ),
    )

    TutorialLanguage.PA -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "ਇਹ ਕਿਵੇਂ ਕੰਮ ਕਰਦਾ ਹੈ — ਵੀਡੀਓ",
      play = "ਚਲਾਓ", pause = "ਰੋਕੋ", replay = "ਦੁਬਾਰਾ", next = "ਅਗਲਾ", prev = "ਪਿਛਲਾ",
      voiceOn = "ਆਵਾਜ਼ ਚਾਲੂ", voiceOff = "ਆਵਾਜ਼ ਬੰਦ", cta = "ਪੈਕੇਜ ਚੁਣੋ",
      s1t = "9 ਗ੍ਰਹਿ ਅਤੇ ਲਗਨ 108 ਕਦਮਾਂ ਵਿੱਚ ਚਲਦੇ ਹਨ",
      s1b = "ਰਾਸ਼ੀ ਚੱਕਰ 12 ਰਾਸ਼ੀਆਂ ਅਤੇ 108 ਪਦਾਂ ਵਿੱਚ ਵੰਡਿਆ ਹੈ। 9 ਗ੍ਰਹਿ ਅਤੇ ਲਗਨ ਇਹਨਾਂ 108 ਘਰਾਂ ਵਿੱਚ ਘੁੰਮਦੇ ਹਨ।",
      s2t = "800 ਸਕਿੰਟ, 400 ਮਿੰਟ, 80 ਘੰਟੇ — ਵਿਗਿਆਨਕ ਜੋਤਿਸ਼",
      s2b = "ਲਗਨ 800 ਸਕਿੰਟ (1 ਦਿਨ), ਚੰਦਰਮਾ 400 ਮਿੰਟ (1 ਮਹੀਨਾ) ਅਤੇ ਸੂਰਜ 80 ਘੰਟੇ (1 ਸਾਲ) ਇੱਕ ਭਾਗ ਵਿੱਚ ਰਹਿੰਦਾ ਹੈ। ਗ੍ਰਹਿ ਕਿਰਾਏਦਾਰ ਹਨ ਤੇ ਭਾਗ ਦਾ ਸੁਆਮੀ ਮਕਾਨ ਮਾਲਕ।",
      s3t = "ਇੱਥੇ ਸ਼ੁਰੂ ਹੁੰਦੀ ਹੈ Astrolab△E ਦੀ ਭੂਮਿਕਾ",
      s3b = "ਅਸੀਂ 12 ਰਾਸ਼ੀਆਂ ਵਿੱਚ 9 ਗ੍ਰਹਿਆਂ ਦੇ ਸੁਮੇਲ, ਜਾਪ, ਹਵਨ ਸਮੱਗਰੀ ਤੇ ਧਾਤਾਂ ਦੇ ਉਪਾਅ ਨਾਲ 108 ਘਰਾਂ ਨੂੰ ਸਕਾਰਾਤਮਕ ਬਣਾਉਂਦੇ ਹਾਂ।",
      s4t = "ਰੱਬ ਦੇ ਸੈਟੇਲਾਈਟ ਤੇ Astrolab ਟਾਵਰ ਨਾਲ ਜੁੜੋ",
      s4b = "ਬਸ Astrolab△E ਟਾਵਰ ਨਾਲ ਸਾਡੇ ਰੀਚਾਰਜ ਪਲਾਨ ਰਾਹੀਂ ਜੁੜੋ ਜੋ ਰੱਬ ਦੇ ਸਹਾਇਕ ਸੈਟੇਲਾਈਟ ਨਾਲ ਜੁੜਿਆ ਹੈ।",
      s5t = "ਸਾਡੇ ਸਾਰੇ 5 ਪੈਕੇਜ — 2 ਹਫ਼ਤੇ ਤੋਂ 1 ਸਾਲ ਤੱਕ",
      s5f = "ਸਾਡੇ ਅਤੇ ਉਸ ਵਾਹਿਗੁਰੂ/ਰੱਬ ਉੱਤੇ ਭਰੋਸਾ ਰੱਖੋ ਜਿਸ ਦੀ ਕਿਰਪਾ ਨਾਲ ਤੁਸੀਂ ਇਹ ਵੀਡੀਓ ਦੇਖ ਰਹੇ ਹੋ।",
    )

    TutorialLanguage.MR -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "हे कसे कार्य करते — अॅनिमेटेड व्हिडिओ",
      play = "सुरू", pause = "थांबवा", replay = "पुन्हा पहा", next = "पुढील", prev = "मागील",
      voiceOn = "आवाज चालू", voiceOff = "आवाज बंद", cta = "पॅकेज निवडा",
      s1t = "9 ग्रह आणि लग्न 108 टप्प्यांत फिरतात",
      s1b = "राशिचक्र 12 राशी आणि 108 चरणांमध्ये विभागलेले आहे. 9 ग्रह आणि लग्न या 108 घरांमधून मार्गक्रमण करतात.",
      s2t = "800 सेकंद, 400 मिनिटे, 80 तास — वैज्ञानिक ज्योतिष",
      s2b = "लग्न 800 सेकंद (1 दिवस), चंद्र 400 मिनिटे (1 महिना) आणि सूर्य 80 तास (1 वर्ष) एका भागात राहतो. ग्रह भाडेकरू आणि स्वामी घरमालक असतात.",
      s3t = "येथून सुरू होते Astrolab△E ची भूमिका",
      s3b = "12 राशींतील 9 ग्रह उपाय, नामजप, हवन सामग्री आणि धातूंच्या मदतीने आम्ही सर्व 108 संबंध सकारात्मक करतो.",
      s4t = "देवाच्या सॅटेलाइट आणि Astrolab टॉवरशी जोडा",
      s4b = "तुम्हाला फक्त आमच्या रिचार्ज प्लॅनद्वारे देवाच्या मदतीच्या सॅटेलाइटशी जोडलेल्या Astrolab△E टॉवरशी जोडायचे आहे.",
      s5t = "आमची सर्व 5 पॅकेजेस — 2 आठवडे ते 1 वर्ष",
      s5f = "आमच्यावर आणि ज्या देवाच्या कृपेने तुम्ही हा व्हिडिओ पाहत आहात त्यांच्यावर विश्वास ठेवा.",
    )

    TutorialLanguage.GU -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "આ કેવી રીતે કામ કરે છે — એનિમેટેડ વીડિયો",
      play = "ચલાવો", pause = "રોકો", replay = "ફરી જુઓ", next = "આગળ", prev = "પાછળ",
      voiceOn = "અવાજ ચાલુ", voiceOff = "અવાજ બંધ", cta = "પેકેજ પસંદ કરો",
      s1t = "9 ગ્રહો અને લગ્ન 108 પગલાંમાં ફરે છે",
      s1b = "સંપૂર્ણ રાશિચક્ર 12 રાશિઓ અને 108 પદોમાં વહેંચાયેલું છે. 9 ગ્રહો અને લગ્ન સતત આ 108 ઘરોમાં ફરે છે.",
      s2t = "800 સેકંડ, 400 મિનિટ, 80 કલાક — વૈજ્ઞાનિક જ્યોતિષ",
      s2b = "લગ્ન 800 સેકંડ (1 દિવસ), ચંદ્ર 400 મિનિટ (1 મહિનો) અને સૂર્ય 80 કલાક (1 વર્ષ) એક ભાગમાં રહે છે. ગ્રહ ભાડુઆત અને સ્વામી મકાનમાલિક છે.",
      s3t = "અહીંથી શરૂ થાય છે Astrolab△E ની ભૂમિકા",
      s3b = "9 ગ્રહ સંતુલન, જાપ, હવન સામગ્રી અને ધાતુઓના ઉપાયો દ્વારા અમે બધા 108 ઘરોને સકારાત્મક બનાવીએ છીએ.",
      s4t = "ભગવાનના સેટેલાઇટ અને Astrolab ટાવર સાથે જોડાઓ",
      s4b = "તમારે ફક્ત Astrolab△E ટાવર સાથે અમારા રિચાર્જ પ્લાન દ્વારા જોડાવાનું છે.",
      s5t = "અમારા બધા 5 પેકેજ — 2 અઠવાડિયાથી 1 વર્ષ",
      s5f = "અમારા અને એ પરમ ઈશ્વર પર વિશ્વાસ રાખો જેમની કૃપાથી તમે આ વીડિયો જોઈ રહ્યા છો.",
    )

    TutorialLanguage.BN -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "এটি কীভাবে কাজ করে — অ্যানিমেটেড ভিডিও",
      play = "চালান", pause = "থামান", replay = "আবার দেখুন", next = "পরবর্তী", prev = "পূর্ববর্তী",
      voiceOn = "শব্দ চালু", voiceOff = "শব্দ বন্ধ", cta = "প্যাকেজ বেছে নিন",
      s1t = "৯ গ্রহ ও লগ্ন ১০৮টি ধাপে রাশিচক্রে ঘোরে",
      s1b = "সম্পূর্ণ রাশিচক্র ১২টি রাশি এবং ১০৮টি পদে বিভক্ত। ৯ গ্রহ ও লগ্ন এই ১০৮টি ঘরে ক্রমাগত চলাচল করে।",
      s2t = "৮০০ সেকেন্ড, ৪০০ মিনিট, ৮০ ঘণ্টা — বৈজ্ঞানিক জ্যোতিষ",
      s2b = "লগ্ন ৮০০ সেকেন্ড (১ দিন), চন্দ্র ৪০০ মিনিট (১ মাস) এবং সূর্য ৮০ ঘণ্টা (১ বছর) এক ভাগে থাকে। গ্রহ হলো ভাড়াটিয়া ও অধিপতি হলো বাড়িওয়ালা।",
      s3t = "এখান থেকেই শুরু Astrolab△E-এর ভূমিকা",
      s3b = "১২ রাশিতে ৯ গ্রহের সামঞ্জস্য, জপ, হবন সামগ্রী ও ধাতুর প্রতিকারের মাধ্যমে আমরা ১০৮টি ঘরকেই শক্তিশালী করি।",
      s4t = "ঈশ্বরের স্যাটেলাইট ও Astrolab টাওয়ারে যুক্ত হোন",
      s4b = "শুধু আমাদের জীবন পরিবর্তনকারী রিচার্জ প্ল্যানের মাধ্যমে Astrolab△E টাওয়ারে যুক্ত হোন।",
      s5t = "আমাদের সব 5টি প্যাকেজ — 2 সপ্তাহ থেকে 1 বছর",
      s5f = "আমাদের ও সেই ঈশ্বরের ওপর বিশ্বাস রাখুন যাঁর কৃপায় আপনি এই ভিডিওটি দেখছেন।",
    )

    TutorialLanguage.TA -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "இது எவ்வாறு செயல்படுகிறது — காணொளி",
      play = "இயக்கு", pause = "நிறுத்து", replay = "மீண்டும்", next = "அடுத்து", prev = "முந்தைய",
      voiceOn = "குரல் ஆன்", voiceOff = "குரல் ஆஃப்", cta = "திட்டத்தைத் தேர்ந்தெடுக்கவும்",
      s1t = "9 கிரகங்களும் லக்னமும் 108 படிகளில் நகர்கின்றன",
      s1b = "ராசி சக்கரம் 12 ராசிகள் மற்றும் 108 பாதங்களாகப் பிரிக்கப்பட்டுள்ளது. 9 கிரகங்களும் லக்னமும் இந்த 108 வீடுகளில் நகர்கின்றன.",
      s2t = "800 வினாடிகள், 400 நிமிடங்கள், 80 மணிநேரம்",
      s2b = "லக்னம் 800 வினாடிகள் (1 நாள்), சந்திரன் 400 நிமிடங்கள் (1 மாதம்), சூரியன் 80 மணிநேரம் (1 ஆண்டு) தங்கும். கிரகம் வாடகைதாரர், அதிபதி வீட்டு உரிமையாளர்.",
      s3t = "Astrolab△E-இன் பங்கு இங்கே தொடங்குகிறது",
      s3b = "9 கிரக சீரமைப்பு, ஜெபம், ஹோமம் மற்றும் உலோகப் பரிகாரங்களால் 108 வீடுகளையும் வலுவாகவும் நேர்மறையாகவும் மாற்றுகிறோம்.",
      s4t = "இறைவனின் செயற்கைக்கோளுடன் இணையுங்கள்",
      s4b = "இறைவனின் உதவி செயற்கைக்கோளுடன் இணைந்துள்ள Astrolab△E டவருடன் எங்கள் ரீசார்ஜ் திட்டங்கள் மூலம் இணையுங்கள்.",
      s5t = "எங்கள் 5 திட்டங்களும் — 2 வாரம் முதல் 1 ஆண்டு வரை",
      s5f = "எங்களையும் இந்த காணொளியை உங்களுக்குக் காட்டும் இறைவனையும் நம்புங்கள்.",
    )

    TutorialLanguage.TE -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "ఇది ఎలా పనిచేస్తుంది — యానిమేటెడ్ వీడియో",
      play = "ప్లే", pause = "పాజ్", replay = "మళ్ళీ", next = "తరువాత", prev = "మునుపటి",
      voiceOn = "వాయిస్ ఆన్", voiceOff = "వాయిస్ ఆఫ్", cta = "ప్యాకేజీ ఎంచుకోండి",
      s1t = "9 గ్రహాలు మరియు లగ్నం 108 దశలలో తిరుగుతాయి",
      s1b = "రాశిచక్రం 12 రాశులు మరియు 108 పాదాలుగా విభజించబడింది. 9 గ్రహాలు మరియు లగ్నం ఈ 108 ఇళ్ళలో ప్రయాణిస్తాయి.",
      s2t = "800 సెకన్లు, 400 నిమిషాలు, 80 గంటలు",
      s2b = "లగ్నం 800 సెకన్లు (1 రోజు), చంద్రుడు 400 నిమిషాలు (1 నెల), సూర్యుడు 80 గంటలు (1 సంవత్సరం) ఉంటాయి. గ్రహం అద్దెదారు, అధిపతి ఇంటి యజమాని.",
      s3t = "ఇక్కడ మొదలవుతుంది Astrolab△E పాత్ర",
      s3b = "9 గ్రహ పరిహారాలు, జపం, హోమ సామగ్రి మరియు లోహాలతో మొత్తం 108 ఇళ్ళను సానుకూలంగా మారుస్తాము.",
      s4t = "దేవుని శాటిలైట్ మరియు Astrolab టవర్‌తో కనెక్ట్ కండి",
      s4b = "మా రీఛార్జ్ ప్లాన్ల ద్వారా దేవుని సహాయక శాటిలైట్‌తో అనుసంధానమైన Astrolab△E టవర్‌తో కనెక్ట్ అవ్వండి.",
      s5t = "మా అన్ని 5 ప్యాకేజీలు — 2 వారాల నుండి 1 సంవత్సరం వరకు",
      s5f = "మా మీద మరియు ఈ వీడియో చూపిస్తున్న ఆ దేవుని మీద నమ్మకం ఉంచండి.",
    )

    TutorialLanguage.KN -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "ಇದು ಹೇಗೆ ಕೆಲಸ ಮಾಡುತ್ತದೆ — ವೀಡಿಯೊ",
      play = "ಪ್ಲೇ", pause = "ವಿರಾಮ", replay = "ಮತ್ತೆ ನೋಡಿ", next = "ಮುಂದಿನ", prev = "ಹಿಂದಿನ",
      voiceOn = "ಧ್ವನಿ ಆನ್", voiceOff = "ಧ್ವನಿ ಆಫ್", cta = "ಪ್ಯಾಕೇಜ್ ಆಯ್ಕೆಮಾಡಿ",
      s1t = "9 ಗ್ರಹಗಳು ಮತ್ತು ಲಗ್ನ 108 ಹಂತಗಳಲ್ಲಿ ಚಲಿಸುತ್ತವೆ",
      s1b = "ರಾಶಿಚಕ್ರವು 12 ರಾಶಿಗಳು ಮತ್ತು 108 ಪಾದಗಳಾಗಿ ವಿಂಗಡಿಸಲ್ಪಟ್ಟಿದೆ. 9 ಗ್ರಹಗಳು ಮತ್ತು ಲಗ್ನ ಈ 108 ಮನೆಗಳಲ್ಲಿ ಚಲಿಸುತ್ತವೆ.",
      s2t = "800 ಸೆಕೆಂಡ್, 400 ನಿಮಿಷ, 80 ಗಂಟೆ — ವೈಜ್ಞಾನಿಕ ಜ್ಯೋತಿಷ್ಯ",
      s2b = "ಲಗ್ನ 800 ಸೆಕೆಂಡ್ (1 ದಿನ), ಚಂದ್ರ 400 ನಿಮಿಷ (1 ತಿಂಗಳು) ಮತ್ತು ಸೂರ್ಯ 80 ಗಂಟೆ (1 ವರ್ಷ) ಇರುತ್ತದೆ. ಗ್ರಹ ಬಾಡಿಗೆದಾರ, ಅಧಿಪತಿ ಮನೆ ಮಾಲೀಕ.",
      s3t = "Astrolab△E ಪಾತ್ರ ಇಲ್ಲಿ ಪ್ರಾರಂಭವಾಗುತ್ತದೆ",
      s3b = "9 ಗ್ರಹ ಹೊಂದಾಣಿಕೆ, ಜಪ, ಹೋಮ ಸಾಮಗ್ರಿ ಮತ್ತು ಲೋಹದ ಪರಿಹಾರಗಳಿಂದ ಎಲ್ಲಾ 108 ಮನೆಗಳನ್ನು ಬಲಪಡಿಸುತ್ತೇವೆ.",
      s4t = "ದೇವರ ಸ್ಯಾಟಲೈಟ್ ಮತ್ತು Astrolab ಟವರ್ ಜೊತೆ ಸಂಪರ್ಕಿಸಿ",
      s4b = "ನಮ್ಮ ರೀಚಾರ್ಜ್ ಯೋಜನೆಗಳ ಮೂಲಕ ದೇವರ ಸ್ಯಾಟಲೈಟ್‌ಗೆ ಸಂಪರ್ಕಗೊಂಡಿರುವ Astrolab△E ಟವರ್‌ಗೆ ಸಂಪರ್ಕಿಸಿ.",
      s5t = "ನಮ್ಮ ಎಲ್ಲಾ 5 ಪ್ಯಾಕೇಜ್‌ಗಳು — 2 ವಾರದಿಂದ 1 ವರ್ಷದವರೆಗೆ",
      s5f = "ನಮ್ಮ ಮೇಲೆ ಮತ್ತು ಈ ವೀಡಿಯೊ ತೋರಿಸುತ್ತಿರುವ ಆ ದೇವರ ಮೇಲೆ ನಂಬಿಕೆ ಇಡಿ.",
    )

    TutorialLanguage.ML -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "ഇത് എങ്ങനെ പ്രവർത്തിക്കുന്നു — വീഡിയോ",
      play = "പ്ലേ", pause = "നിർത്തുക", replay = "വീണ്ടും", next = "അടുത്തത്", prev = "മുൻപത്തേത്",
      voiceOn = "ശബ്ദം ഓൺ", voiceOff = "ശബ്ദം ഓഫ്", cta = "പാക്കേജ് തിരഞ്ഞെടുക്കുക",
      s1t = "9 ഗ്രഹങ്ങളും ലഗ്നവും 108 ഘട്ടങ്ങളിൽ സഞ്ചരിക്കുന്നു",
      s1b = "രാശിചക്രം 12 രാശികളും 108 പാദങ്ങളുമായി വിഭജിച്ചിരിക്കുന്നു. 9 ഗ്രഹങ്ങളും ലഗ്നവും ഈ 108 വീടുകളിൽ തുടർച്ചയായി നീങ്ങുന്നു.",
      s2t = "800 സെക്കൻഡ്, 400 മിനിറ്റ്, 80 മണിക്കൂർ",
      s2b = "ലഗ്നം 800 സെക്കൻഡ് (1 ദിവസം), ചന്ദ്രൻ 400 മിനിറ്റ് (1 മാസം), സൂര്യൻ 80 മണിക്കൂർ (1 വർഷം) നിൽക്കുന്നു. ഗ്രഹം വാടകക്കാരൻ, അധിപൻ വീട്ടുടമ.",
      s3t = "Astrolab△E യുടെ പങ്ക് ഇവിടെ തുടങ്ങുന്നു",
      s3b = "9 ഗ്രഹ ക്രമീകരണം, ജപം, ഹോമം, ലോഹങ്ങൾ എന്നിവയിലൂടെ എല്ലാ 108 വീടുകളും ശക്തവും അനുകൂലവുമാക്കുന്നു.",
      s4t = "ദൈവത്തിന്റെ സാറ്റലൈറ്റുമായും Astrolab ടവറുമായും ബന്ധിപ്പിക്കൂ",
      s4b = "ഞങ്ങളുടെ റീചാർജ് പ്ലാനുകളിലൂടെ ദൈവത്തിന്റെ സഹായ സാറ്റലൈറ്റുമായി ബന്ധിപ്പിച്ച Astrolab△E ടവറുമായി ചേരുക.",
      s5t = "ഞങ്ങളുടെ 5 പാക്കേജുകളും — 2 ആഴ്ച മുതൽ 1 വർഷം വരെ",
      s5f = "ഞങ്ങളിലും ഈ വീഡിയോ കാണിച്ചുതരുന്ന ദൈവത്തിലും വിശ്വസിക്കൂ.",
    )

    TutorialLanguage.UR -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "یہ کیسے کام کرتا ہے — اینیمیٹڈ ویڈیو",
      play = "چلائیں", pause = "روکیں", replay = "دوبارہ", next = "اگلا", prev = "پچھلا",
      voiceOn = "آواز آن", voiceOff = "آواز بند", cta = "پیکیج منتخب کریں",
      s1t = "9 سیارے اور لگن 108 مراحل میں گھومتے ہیں",
      s1b = "راشی چکر 12 راشیوں اور 108 حصوں میں تقسیم ہے۔ 9 سیارے اور لگن ان 108 گھروں میں سفر کرتے ہیں۔",
      s2t = "800 سیکنڈ، 400 منٹ، 80 گھنٹے — سائنسی علم نجوم",
      s2b = "لگن 800 سیکنڈ (1 دن)، چاند 400 منٹ (1 مہینہ) اور سورج 80 گھنٹے (1 سال) ایک حصے میں رہتا ہے۔ سیارہ کرایہ دار اور مالک مکان ہوتا ہے۔",
      s3t = "یہاں سے شروع ہوتا ہے Astrolab△E کا کردار",
      s3b = "9 سیاروں کے توازن، جاپ، ہون اور دھاتوں کے علاج سے ہم تمام 108 گھروں کو مضبوط اور مثبت بناتے ہیں۔",
      s4t = "خدا کے سیٹلائٹ اور Astrolab ٹاور سے جڑیں",
      s4b = "ہمارے ریچارج پلانز کے ذریعے خدا کے مددگار سیٹلائٹ سے جڑے Astrolab△E ٹاور سے جڑیں۔",
      s5t = "ہمارے تمام 5 پیکیجز — 2 ہفتے سے 1 سال تک",
      s5f = "ہم پر اور اس خدا پر بھروسہ رکھیں جس کی کرپا سے آپ یہ ویڈیو دیکھ رہے ہیں۔",
    )

    TutorialLanguage.ES -> buildLocalizedPack(
      lang = lang,
      dialogTitle = "Cómo Funciona — Video Animado",
      play = "Reproducir", pause = "Pausa", replay = "Repetir", next = "Siguiente", prev = "Anterior",
      voiceOn = "Voz Sí", voiceOff = "Voz No", cta = "Elegir Mi Paquete",
      s1t = "Los 9 Planetas y el Lagna en 108 Pasos",
      s1b = "El zodiaco se divide en 12 Rashis y 27 Nakshatras: 108 pasos exactos donde los 9 planetas y el Lagna se mueven continuamente.",
      s2t = "800 Seg, 400 Min, 80 Hrs — Astrología Científica",
      s2b = "Lagna permanece 800s (1 día), la Luna 400m (1 mes) y el Sol 80h (1 año). Cada planeta es inquilino y el regente es el propietario.",
      s3t = "Aquí Entra Astrolab△E",
      s3b = "Fortalecemos las 108 relaciones inquilino–propietario con ajustes planetarios, Jaap, Havans espirituales con samagris y metales.",
      s4t = "Conéctate a la Torre Astrolab y al Satélite Divino",
      s4b = "Conéctate a la torre Astrolab△E, unida al satélite de ayuda divina, mediante nuestros planes de recarga que transforman la vida.",
      s5t = "Todos los 5 Paquetes — De 2 Semanas a 1 Año",
      s5f = "Confía en nosotros y en DIOS, por cuya gracia estás viendo este video.",
    )
  }

  private fun buildLocalizedPack(
    lang: TutorialLanguage,
    dialogTitle: String,
    play: String,
    pause: String,
    replay: String,
    next: String,
    prev: String,
    voiceOn: String,
    voiceOff: String,
    cta: String,
    s1t: String,
    s1b: String,
    s2t: String,
    s2b: String,
    s3t: String,
    s3b: String,
    s4t: String,
    s4b: String,
    s5t: String,
    s5f: String,
  ): TutorialLanguagePack {
    val en = packFor(TutorialLanguage.EN)
    return en.copy(
      dialogTitle = dialogTitle,
      playLabel = play,
      pauseLabel = pause,
      replayLabel = replay,
      nextLabel = next,
      prevLabel = prev,
      voiceOnLabel = voiceOn,
      voiceOffLabel = voiceOff,
      ctaButton = cta,
      scenes = listOf(
        en.scenes[0].copy(title = s1t, subtitle = s1b),
        en.scenes[1].copy(title = s2t, subtitle = s2b),
        en.scenes[2].copy(title = s3t, subtitle = s3b),
        en.scenes[3].copy(title = s4t, subtitle = s4b),
        en.scenes[4].copy(title = s5t, footer = s5f),
      ),
    )
  }
}
