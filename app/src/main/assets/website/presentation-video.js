/* Astrolab△E — Cinema-Grade 60fps HTML5 Canvas Presentation Video Engine
 * Mirrors Android HowItWorksTutorialDialog.kt & HowItWorksTutorialContent.kt EXACTLY:
 * - All 12 exact languages (HI, EN, PA, MR, GU, BN, TA, TE, KN, ML, UR, ES) with full localized scripts
 * - Scene transitions locked to Web Speech API utterance.onend + POST_SPEECH_PAUSE_MS (600ms)
 * - Caps progress bar at 95% while speaking so audio NEVER cuts off mid-sentence
 * - Word-calibrated fallback duration (words * 460ms, clamped 10s–26s) when voice is muted/unavailable
 * - Displays active Admin Discount Scheme % dynamically on Scene 5 when enabled
 */
(function (global) {
  "use strict";

  const POST_SPEECH_PAUSE_MS = 600;
  const SCENE_COUNT = 5;

  const ORBIT_BODIES = [
    { code: "Lg", color: "#FFFFFF", rFrac: 0.90, turns: 1.00, startDeg: 0 },
    { code: "Mo", color: "#E0F7FA", rFrac: 0.80, turns: 0.72, startDeg: 38 },
    { code: "Su", color: "#FFB300", rFrac: 0.71, turns: 0.38, startDeg: 95 },
    { code: "Me", color: "#81C784", rFrac: 0.63, turns: 0.56, startDeg: 140 },
    { code: "Ve", color: "#F48FB1", rFrac: 0.56, turns: 0.48, startDeg: 200 },
    { code: "Ma", color: "#FF7043", rFrac: 0.49, turns: 0.32, startDeg: 255 },
    { code: "Ju", color: "#FFEE58", rFrac: 0.42, turns: 0.20, startDeg: 305 },
    { code: "Sa", color: "#90CAF9", rFrac: 0.35, turns: 0.14, startDeg: 165 },
    { code: "Ra", color: "#B39DDB", rFrac: 0.28, turns: -0.18, startDeg: 60 },
    { code: "Ke", color: "#BCAAA4", rFrac: 0.28, turns: -0.18, startDeg: 240 }
  ];

  const RASHI_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];

  const BASE_PKGS = [
    { name: "Starter", days: "14d", base: 200, color: "#4CAF50" },
    { name: "1 Month", days: "28d", base: 400, color: "#4DD0E1" },
    { name: "3 Months", days: "84d", base: 1000, color: "#FFD54F" },
    { name: "6 Months", days: "168d", base: 1800, color: "#FFB300" },
    { name: "1 Year", days: "365d", base: 3000, color: "#FF7043" }
  ];

  const EN_BASE_SCENES = [
    {
      badge: "Scene 1 · 108-Step Zodiac",
      title: "9 Planets & Lagna Move Through 108 Steps",
      subtitle: "The complete Zodiac divides into 12 Rashis and 27 Nakshatras — 108 exact cosmic steps. The 9 planets and Lagna continuously travel through these 108 homes.",
      bullets: [
        "12 Rashis × 9 Padas = 108 scientific divisions",
        "Lagna and all 9 planets move at distinct harmonic speeds"
      ],
      footer: ""
    },
    {
      badge: "Scene 2 · Scientific Timing & Tenant–Landlord",
      title: "800 Sec, 400 Min, 80 Hrs — Pure Science",
      subtitle: "Lagna stays 800 seconds in 1 of 108 parts to form a Day, Moon stays 400 minutes to form a Month, and Sun stays 80 hours to form a Year.",
      bullets: [
        "Each planet is a Tenant; each of the 108 parts is a Home owned by its Landlord planet.",
        "Friendly Tenant–Landlord = good results; unfriendly = struggles & delays.",
        "All 9 planets + Lagna collectively shape your life situation."
      ],
      footer: ""
    },
    {
      badge: "Scene 3 · Astrolab△E Enters",
      title: "Here Comes Our Role",
      subtitle: "Through our unique scientific remedy system, we turn every one of the 108 Tenant–Landlord home relationships strong, harmonious, and positive.",
      bullets: [
        "9-planet adjustments across all 12 Rashis & Bhavas",
        "Daily faith-aligned scientific Naam Jaap technique",
        "Spiritual Havans with special havan samagris, metals & Vastu corrections"
      ],
      footer: ""
    },
    {
      badge: "Scene 4 · GOD Satellite & Astrolab Tower",
      title: "Connect Your Home With Recharge Plans",
      subtitle: "All you have to do is connect with the Astrolab△E Tower — already linked with GOD's helping satellite — through our life-changing recharge plans.",
      bullets: [
        "Continuous positive vibrations reach you, your family, and your home.",
        "Astrology + Vastu + Jaap = Triangle of Life protection."
      ],
      footer: ""
    },
    {
      badge: "Scene 5 · All 5 Packages",
      title: "All 5 Recharge Plans — 2 Weeks to 1 Year",
      subtitle: "Explore all 5 plans below. We recommend beginning with the 2 Weeks Starter Pack or the 3 Months Pack for complete transformation.",
      bullets: [
        "Starter (14d) Rs 200 · 1 Month (28d) Rs 400 · 3 Months (84d) Rs 1000 · 6 Months (168d) Rs 1800 · 1 Year (365d) Rs 3000"
      ],
      footer: "Trust in us and in GOD, by whose grace you are watching this video."
    }
  ];

  function buildLocPack(cfg) {
    return {
      code: cfg.code,
      label: cfg.label,
      ttsLang: cfg.ttsLang,
      play: cfg.play,
      pause: cfg.pause,
      replay: cfg.replay,
      next: cfg.next,
      prev: cfg.prev,
      voiceOn: cfg.voiceOn,
      voiceOff: cfg.voiceOff,
      scenes: [
        { ...EN_BASE_SCENES[0], badge: cfg.b1 || EN_BASE_SCENES[0].badge, title: cfg.s1t, subtitle: cfg.s1b },
        { ...EN_BASE_SCENES[1], badge: cfg.b2 || EN_BASE_SCENES[1].badge, title: cfg.s2t, subtitle: cfg.s2b },
        { ...EN_BASE_SCENES[2], badge: cfg.b3 || EN_BASE_SCENES[2].badge, title: cfg.s3t, subtitle: cfg.s3b },
        { ...EN_BASE_SCENES[3], badge: cfg.b4 || EN_BASE_SCENES[3].badge, title: cfg.s4t, subtitle: cfg.s4b },
        { ...EN_BASE_SCENES[4], badge: cfg.b5 || EN_BASE_SCENES[4].badge, title: cfg.s5t, subtitle: cfg.s5b || EN_BASE_SCENES[4].subtitle, footer: cfg.s5f }
      ]
    };
  }

  // Exact 12 language scripts matching HowItWorksTutorialContent.kt
  const LANG_PACKS = {
    hi: {
      code: "hi", label: "हिन्दी (Hindi)", ttsLang: "hi-IN",
      play: "चलाएँ", pause: "रोकें", replay: "दोबारा", next: "अगला", prev: "पिछला",
      voiceOn: "आवाज़ चालू", voiceOff: "आवाज़ बंद",
      scenes: [
        {
          badge: "दृश्य 1 · 108 कदमों वाला राशि चक्र",
          title: "9 ग्रह और लग्न 108 कदमों में चलते हैं",
          subtitle: "संपूर्ण राशि चक्र 12 राशियों और 27 नक्षत्रों — यानी 108 सटीक ब्रह्मांडीय कदमों में विभाजित है। लग्न और 9 ग्रह लगातार इन 108 घरों में यात्रा करते हैं।",
          bullets: ["12 राशियाँ × 9 पद = 108 वैज्ञानिक भाग", "लग्न और सभी 9 ग्रह अपनी-अपनी लय में गति करते हैं"],
          footer: ""
        },
        {
          badge: "दृश्य 2 · समय व किरायेदार–मकान मालिक विज्ञान",
          title: "800 सेकंड, 400 मिनट, 80 घंटे — शुद्ध विज्ञान",
          subtitle: "लग्न 108 में से 1 भाग में 800 सेकंड रहकर 1 दिन, चंद्रमा 400 मिनट रहकर 1 माह, और सूर्य 80 घंटे रहकर 1 वर्ष बनाता है।",
          bullets: [
            "हर ग्रह किरायेदार है और 108 भागों का स्वामी मकान मालिक है।",
            "मित्र भाव = सुखद परिणाम; शत्रु भाव = संघर्ष व देरी।",
            "सभी 9 ग्रह + लग्न मिलकर आपका जीवन रचते हैं।"
          ],
          footer: ""
        },
        {
          badge: "दृश्य 3 · Astrolab△E का आगमन",
          title: "यहाँ शुरू होती है हमारी भूमिका",
          subtitle: "हमारी वैज्ञानिक उपाय प्रणाली से हम सभी 108 किरायेदार–मकान मालिक संबंधों को सशक्त, संतुलित और सकारात्मक बनाते हैं।",
          bullets: [
            "12 राशियों और भावों में 9 ग्रहों का संतुलन",
            "धार्मिक आस्था अनुसार वैज्ञानिक नाम जाप तकनीक",
            "विशेष हवन सामग्री, धातु व वास्तु सुधार"
          ],
          footer: ""
        },
        {
          badge: "दृश्य 4 · ईश्वर का सैटेलाइट व Astrolab टावर",
          title: "खुशहाल घर को जोड़ें जीवन बदलने वाले रिचार्ज से",
          subtitle: "आपको बस Astrolab△E टावर से जुड़ना है — जो पहले से ही ईश्वर (GOD) के सहायक सैटेलाइट से जुड़ा है — हमारे जीवन बदलने वाले रिचार्ज प्लान्स के माध्यम से।",
          bullets: [
            "सकारात्मक ऊर्जा तरंगें आपके घर, परिवार और जीवन में निरंतर प्रवाहित होती हैं।",
            "ज्योतिष + वास्तु + नाम जाप = ट्रायंगल ऑफ लाइफ सुरक्षा।"
          ],
          footer: ""
        },
        {
          badge: "दृश्य 5 · हमारे सभी 5 पैकेज",
          title: "हमारे सभी 5 पैकेज — 2 सप्ताह से 1 वर्ष तक",
          subtitle: "नीचे दिए गए सभी 5 जीवन बदलने वाले पैकेज देखें। अनुभव की शुरुआत के लिए 2 सप्ताह या 3 माह पैक अनुशंसित हैं।",
          bullets: [
            "Starter (14 दिन) ₹200 · 1 माह (28 दिन) ₹400 · 3 माह (84 दिन) ₹1000 · 6 माह (168 दिन) ₹1800 · 1 वर्ष (365 दिन) ₹3000"
          ],
          footer: "हम पर और उस ईश्वर पर भरोसा रखें जिनकी कृपा से आप यह देख रहे हैं।"
        }
      ]
    },
    en: {
      code: "en", label: "English", ttsLang: "en-IN",
      play: "Play", pause: "Pause", replay: "Replay", next: "Next", prev: "Prev",
      voiceOn: "Voice On", voiceOff: "Voice Off",
      scenes: EN_BASE_SCENES
    },
    pa: buildLocPack({
      code: "pa", label: "ਪੰਜਾਬੀ (Punjabi)", ttsLang: "pa-IN",
      play: "ਚਲਾਓ", pause: "ਰੋਕੋ", replay: "ਦੁਬਾਰਾ", next: "ਅਗਲਾ", prev: "ਪਿਛਲਾ", voiceOn: "ਆਵਾਜ਼ ਚਾਲੂ", voiceOff: "ਆਵਾਜ਼ ਬੰਦ",
      s1t: "9 ਗ੍ਰਹਿ ਅਤੇ ਲਗਨ 108 ਕਦਮਾਂ ਵਿੱਚ ਚਲਦੇ ਹਨ",
      s1b: "ਰਾਸ਼ੀ ਚੱਕਰ 12 ਰਾਸ਼ੀਆਂ ਅਤੇ 108 ਪਦਾਂ ਵਿੱਚ ਵੰਡਿਆ ਹੈ। 9 ਗ੍ਰਹਿ ਅਤੇ ਲਗਨ ਇਹਨਾਂ 108 ਘਰਾਂ ਵਿੱਚ ਘੁੰਮਦੇ ਹਨ।",
      s2t: "800 ਸਕਿੰਟ, 400 ਮਿੰਟ, 80 ਘੰਟੇ — ਵਿਗਿਆਨਕ ਜੋਤਿਸ਼",
      s2b: "ਲਗਨ 800 ਸਕਿੰਟ (1 ਦਿਨ), ਚੰਦਰਮਾ 400 ਮਿੰਟ (1 ਮਹੀਨਾ) ਅਤੇ ਸੂਰਜ 80 ਘੰਟੇ (1 ਸਾਲ) ਇੱਕ ਭਾਗ ਵਿੱਚ ਰਹਿੰਦਾ ਹੈ। ਗ੍ਰਹਿ ਕਿਰਾਏਦਾਰ ਹਨ ਤੇ ਭਾਗ ਦਾ ਸੁਆਮੀ ਮਕਾਨ ਮਾਲਕ।",
      s3t: "ਇੱਥੇ ਸ਼ੁਰੂ ਹੁੰਦੀ ਹੈ Astrolab△E ਦੀ ਭੂਮਿਕਾ",
      s3b: "ਅਸੀਂ 12 ਰਾਸ਼ੀਆਂ ਵਿੱਚ 9 ਗ੍ਰਹਿਆਂ ਦੇ ਸੁਮੇਲ, ਜਾਪ, ਹਵਨ ਸਮੱਗਰੀ ਤੇ ਧਾਤਾਂ ਦੇ ਉਪਾਅ ਨਾਲ 108 ਘਰਾਂ ਨੂੰ ਸਕਾਰਾਤਮਕ ਬਣਾਉਂਦੇ ਹਾਂ।",
      s4t: "ਰੱਬ ਦੇ ਸੈਟੇਲਾਈਟ ਤੇ Astrolab ਟਾਵਰ ਨਾਲ ਜੁੜੋ",
      s4b: "ਬਸ Astrolab△E ਟਾਵਰ ਨਾਲ ਸਾਡੇ ਰੀਚਾਰਜ ਪਲਾਨ ਰਾਹੀਂ ਜੁੜੋ ਜੋ ਰੱਬ ਦੇ ਸਹਾਇਕ ਸੈਟੇਲਾਈਟ ਨਾਲ ਜੁੜਿਆ ਹੈ।",
      s5t: "ਸਾਡੇ ਸਾਰੇ 5 ਪੈਕੇਜ — 2 ਹਫ਼ਤੇ ਤੋਂ 1 ਸਾਲ ਤੱਕ",
      s5f: "ਸਾਡੇ ਅਤੇ ਉਸ ਵਾਹਿਗੁਰੂ/ਰੱਬ ਉੱਤੇ ਭਰੋਸਾ ਰੱਖੋ ਜਿਸ ਦੀ ਕਿਰਪਾ ਨਾਲ ਤੁਸੀਂ ਇਹ ਵੀਡੀਓ ਦੇਖ ਰਹੇ ਹੋ।"
    }),
    mr: buildLocPack({
      code: "mr", label: "मराठी (Marathi)", ttsLang: "mr-IN",
      play: "सुरू", pause: "थांबवा", replay: "पुन्हा पहा", next: "पुढील", prev: "मागील", voiceOn: "आवाज चालू", voiceOff: "आवाज बंद",
      s1t: "9 ग्रह आणि लग्न 108 टप्प्यांत फिरतात",
      s1b: "राशिचक्र 12 राशी आणि 108 चरणांमध्ये विभागलेले आहे. 9 ग्रह आणि लग्न या 108 घरांमधून मार्गक्रमण करतात.",
      s2t: "800 सेकंद, 400 मिनिटे, 80 तास — वैज्ञानिक ज्योतिष",
      s2b: "लग्न 800 सेकंद (1 दिवस), चंद्र 400 मिनिटे (1 महिना) आणि सूर्य 80 तास (1 वर्ष) एका भागात राहतो. ग्रह भाडेकरू आणि स्वामी घरमालक असतात.",
      s3t: "येथून सुरू होते Astrolab△E ची भूमिका",
      s3b: "12 राशींतील 9 ग्रह उपाय, नामजप, हवन सामग्री आणि धातूंच्या मदतीने आम्ही सर्व 108 संबंध सकारात्मक करतो.",
      s4t: "देवाच्या सॅटेलाइट आणि Astrolab टॉवरशी जोडा",
      s4b: "तुम्हाला फक्त आमच्या रिचार्ज प्लॅनद्वारे देवाच्या मदतीच्या सॅटेलाइटशी जोडलेल्या Astrolab△E टॉवरशी जोडायचे आहे.",
      s5t: "आमची सर्व 5 पॅकेजेस — 2 आठवडे ते 1 वर्ष",
      s5f: "आमच्यावर आणि ज्या देवाच्या कृपेने तुम्ही हा व्हिडिओ पाहत आहात त्यांच्यावर विश्वास ठेवा."
    }),
    gu: buildLocPack({
      code: "gu", label: "ગુજરાતી (Gujarati)", ttsLang: "gu-IN",
      play: "ચલાવો", pause: "રોકો", replay: "ફરી જુઓ", next: "આગળ", prev: "પાછળ", voiceOn: "અવાજ ચાલુ", voiceOff: "અવાજ બંધ",
      s1t: "9 ગ્રહો અને લગ્ન 108 પગલાંમાં ફરે છે",
      s1b: "સંપૂર્ણ રાશિચક્ર 12 રાશિઓ અને 108 પદોમાં વહેંચાયેલું છે. 9 ગ્રહો અને લગ્ન સતત આ 108 ઘરોમાં ફરે છે.",
      s2t: "800 સેકંડ, 400 મિનિટ, 80 કલાક — વૈજ્ઞાનિક જ્યોતિષ",
      s2b: "લગ્ન 800 સેકંડ (1 દિવસ), ચંદ્ર 400 મિનિટ (1 મહિનો) અને સૂર્ય 80 કલાક (1 વર્ષ) એક ભાગમાં રહે છે. ગ્રહ ભાડુઆત અને સ્વામી મકાનમાલિક છે.",
      s3t: "અહીંથી શરૂ થાય છે Astrolab△E ની ભૂમિકા",
      s3b: "9 ગ્રહ સંતુલન, જાપ, હવન સામગ્રી અને ધાતુઓના ઉપાયો દ્વારા અમે બધા 108 ઘરોને સકારાત્મક બનાવીએ છીએ.",
      s4t: "ભગવાનના સેટેલાઇટ અને Astrolab ટાવર સાથે જોડાઓ",
      s4b: "તમારે ફક્ત Astrolab△E ટાવર સાથે અમારા રિચાર્જ પ્લાન દ્વારા જોડાવાનું છે.",
      s5t: "અમારા બધા 5 પેકેજ — 2 અઠવાડિયાથી 1 વર્ષ",
      s5f: "અમારા અને એ પરમ ઈશ્વર પર વિશ્વાસ રાખો જેમની કૃપાથી તમે આ વીડિયો જોઈ રહ્યા છો."
    }),
    bn: buildLocPack({
      code: "bn", label: "বাংলা (Bengali)", ttsLang: "bn-IN",
      play: "চালান", pause: "থামান", replay: "আবার দেখুন", next: "পরবর্তী", prev: "পূর্ববর্তী", voiceOn: "শব্দ চালু", voiceOff: "শব্দ বন্ধ",
      s1t: "৯ গ্রহ ও লগ্ন ১০৮টি ধাপে রাশিচক্রে ঘোরে",
      s1b: "সম্পূর্ণ রাশিচক্র ১২টি রাশি এবং ১০৮টি পদে বিভক্ত। ৯ গ্রহ ও লগ্ন এই ১০৮টি ঘরে ক্রমাগত চলাচল করে।",
      s2t: "৮০০ সেকেন্ড, ৪০০ মিনিট, ৮০ ঘণ্টা — বৈজ্ঞানিক জ্যোতিষ",
      s2b: "লগ্ন ৮০০ সেকেন্ড (১ দিন), চন্দ্র ৪০০ মিনিট (১ মাস) এবং সূর্য ৮০ ঘণ্টা (১ বছর) এক ভাগে থাকে। গ্রহ হলো ভাড়াটিয়া ও অধিপতি হলো বাড়িওয়ালা।",
      s3t: "এখান থেকেই শুরু Astrolab△E-এর ভূমিকা",
      s3b: "১২ রাশিতে ৯ গ্রহের সামঞ্জস্য, জপ, হবন সামগ্রী ও ধাতুর প্রতিকারের মাধ্যমে আমরা ১০৮টি ঘরকেই শক্তিশালী করি।",
      s4t: "ঈশ্বরের স্যাটেলাইট ও Astrolab টাওয়ারে যুক্ত হোন",
      s4b: "শুধু আমাদের জীবন পরিবর্তনকারী রিচার্জ প্ল্যানের মাধ্যমে Astrolab△E টাওয়ারে যুক্ত হোন।",
      s5t: "আমাদের সব 5টি প্যাকেজ — 2 সপ্তাহ থেকে 1 বছর",
      s5f: "আমাদের ও সেই ঈশ্বরের ওপর বিশ্বাস রাখুন যাঁর কৃপায় আপনি এই ভিডিওটি দেখছেন।"
    }),
    ta: buildLocPack({
      code: "ta", label: "தமிழ் (Tamil)", ttsLang: "ta-IN",
      play: "இயக்கு", pause: "நிறுத்து", replay: "மீண்டும்", next: "அடுத்து", prev: "முந்தைய", voiceOn: "குரல் ஆன்", voiceOff: "குரல் ஆஃப்",
      s1t: "9 கிரகங்களும் லக்னமும் 108 படிகளில் நகர்கின்றன",
      s1b: "ராசி சக்கரம் 12 ராசிகள் மற்றும் 108 பாதங்களாகப் பிரிக்கப்பட்டுள்ளது. 9 கிரகங்களும் லக்னமும் இந்த 108 வீடுகளில் நகர்கின்றன.",
      s2t: "800 வினாடிகள், 400 நிமிடங்கள், 80 மணிநேரம்",
      s2b: "லக்னம் 800 வினாடிகள் (1 நாள்), சந்திரன் 400 நிமிடங்கள் (1 மாதம்), சூரியன் 80 மணிநேரம் (1 ஆண்டு) தங்கும். கிரகம் வாடகைதாரர், அதிபதி வீட்டு உரிமையாளர்.",
      s3t: "Astrolab△E-இன் பங்கு இங்கே தொடங்குகிறது",
      s3b: "9 கிரக சீரமைப்பு, ஜெபம், ஹோமம் மற்றும் உலோகப் பரிகாரங்களால் 108 வீடுகளையும் வலுவாகவும் நேர்மறையாகவும் மாற்றுகிறோம்.",
      s4t: "இறைவனின் செயற்கைக்கோளுடன் இணையுங்கள்",
      s4b: "இறைவனின் உதவி செயற்கைக்கோளுடன் இணைந்துள்ள Astrolab△E டவருடன் எங்கள் ரீசார்ஜ் திட்டங்கள் மூலம் இணையுங்கள்.",
      s5t: "எங்கள் 5 திட்டங்களும் — 2 வாரம் முதல் 1 ஆண்டு வரை",
      s5f: "எங்களையும் இந்த காணொளியை உங்களுக்குக் காட்டும் இறைவனையும் நம்புங்கள்."
    }),
    te: buildLocPack({
      code: "te", label: "తెలుగు (Telugu)", ttsLang: "te-IN",
      play: "ప్లే", pause: "పాజ్", replay: "మళ్ళీ", next: "తరువాత", prev: "మునుపటి", voiceOn: "వాయిస్ ఆన్", voiceOff: "వాయిస్ ఆఫ్",
      s1t: "9 గ్రహాలు మరియు లగ్నం 108 దశలలో తిరుగుతాయి",
      s1b: "రాశిచక్రం 12 రాశులు మరియు 108 పాదాలుగా విభజించబడింది. 9 గ్రహాలు మరియు లగ్నం ఈ 108 ఇళ్ళలో ప్రయాణిస్తాయి.",
      s2t: "800 సెకన్లు, 400 నిమిషాలు, 80 గంటలు",
      s2b: "లగ్నం 800 సెకన్లు (1 రోజు), చంద్రుడు 400 నిమిషాలు (1 నెల), సూర్యుడు 80 గంటలు (1 సంవత్సరం) ఉంటాయి. గ్రహం అద్దెదారు, అధిపతి ఇంటి యజమాని.",
      s3t: "ఇక్కడ మొదలవుతుంది Astrolab△E పాత్ర",
      s3b: "9 గ్రహ పరిహారాలు, జపం, హోమ సామగ్రి మరియు లోహాలతో మొత్తం 108 ఇళ్ళను సానుకూలంగా మారుస్తాము.",
      s4t: "దేవుని శాటిలైట్ మరియు Astrolab టవర్‌తో కనెక్ట్ కండి",
      s4b: "మా రీఛార్జ్ ప్లాన్ల ద్వారా దేవుని సహాయక శాటిలైట్‌తో అనుసంధానమైన Astrolab△E టవర్‌తో కనెక్ట్ అవ్వండి.",
      s5t: "మా అన్ని 5 ప్యాకేజీలు — 2 వారాల నుండి 1 సంవత్సరం వరకు",
      s5f: "మా మీద మరియు ఈ వీడియో చూపిస్తున్న ఆ దేవుని మీద నమ్మకం ఉంచండి."
    }),
    kn: buildLocPack({
      code: "kn", label: "ಕನ್ನಡ (Kannada)", ttsLang: "kn-IN",
      play: "ಪ್ಲೇ", pause: "ವಿರಾಮ", replay: "ಮತ್ತೆ ನೋಡಿ", next: "ಮುಂದಿನ", prev: "ಹಿಂದಿನ", voiceOn: "ಧ್ವನಿ ಆನ್", voiceOff: "ಧ್ವನಿ ಆಫ್",
      s1t: "9 ಗ್ರಹಗಳು ಮತ್ತು ಲಗ್ನ 108 ಹಂತಗಳಲ್ಲಿ ಚಲಿಸುತ್ತವೆ",
      s1b: "ರಾಶಿಚಕ್ರವು 12 ರಾಶಿಗಳು ಮತ್ತು 108 ಪಾದಗಳಾಗಿ ವಿಂಗಡಿಸಲ್ಪಟ್ಟಿದೆ. 9 ಗ್ರಹಗಳು ಮತ್ತು ಲಗ್ನ ಈ 108 ಮನೆಗಳಲ್ಲಿ ಚಲಿಸುತ್ತವೆ.",
      s2t: "800 ಸೆಕೆಂಡ್, 400 ನಿಮಿಷ, 80 ಗಂಟೆ — ವೈಜ್ಞಾನಿಕ ಜ್ಯೋತಿಷ್ಯ",
      s2b: "ಲಗ್ನ 800 ಸೆಕೆಂಡ್ (1 ದಿನ), ಚಂದ್ರ 400 ನಿಮಿಷ (1 ತಿಂಗಳು) ಮತ್ತು ಸೂರ್ಯ 80 ಗಂಟೆ (1 ವರ್ಷ) ಇರುತ್ತದೆ. ಗ್ರಹ ಬಾಡಿಗೆದಾರ, ಅಧಿಪತಿ ಮನೆ ಮಾಲೀಕ.",
      s3t: "Astrolab△E ಪಾತ್ರ ಇಲ್ಲಿ ಪ್ರಾರಂಭವಾಗುತ್ತದೆ",
      s3b: "9 ಗ್ರಹ ಹೊಂದಾಣಿಕೆ, ಜಪ, ಹೋಮ ಸಾಮಗ್ರಿ ಮತ್ತು ಲೋಹದ ಪರಿಹಾರಗಳಿಂದ ಎಲ್ಲಾ 108 ಮನೆಗಳನ್ನು ಬಲಪಡಿಸುತ್ತೇವೆ.",
      s4t: "ದೇವರ ಸ್ಯಾಟಲೈಟ್ ಮತ್ತು Astrolab ಟವರ್ ಜೊತೆ ಸಂಪರ್ಕಿಸಿ",
      s4b: "ನಮ್ಮ ರೀಚಾರ್ಜ್ ಯೋಜನೆಗಳ ಮೂಲಕ ದೇವರ ಸ್ಯಾಟಲೈಟ್‌ಗೆ ಸಂಪರ್ಕಗೊಂಡಿರುವ Astrolab△E ಟವರ್‌ಗೆ ಸಂಪರ್ಕಿಸಿ.",
      s5t: "ನಮ್ಮ ಎಲ್ಲಾ 5 ಪ್ಯಾಕೇಜ್‌ಗಳು — 2 ವಾರದಿಂದ 1 ವರ್ಷದವರೆಗೆ",
      s5f: "ನಮ್ಮ ಮೇಲೆ ಮತ್ತು ಈ ವೀಡಿಯೊ ತೋರಿಸುತ್ತಿರುವ ಆ ದೇವರ ಮೇಲೆ ನಂಬಿಕೆ ಇಡಿ."
    }),
    ml: buildLocPack({
      code: "ml", label: "മലയാളം (Malayalam)", ttsLang: "ml-IN",
      play: "പ്ലേ", pause: "നിർത്തുക", replay: "വീണ്ടും", next: "അടുത്തത്", prev: "മുൻപത്തേത്", voiceOn: "ശബ്ദം ഓൺ", voiceOff: "ശബ്ദം ഓഫ്",
      s1t: "9 ഗ്രഹങ്ങളും ലഗ്നവും 108 ഘട്ടങ്ങളിൽ സഞ്ചരിക്കുന്നു",
      s1b: "രാശിചക്രം 12 രാശികളും 108 പാദങ്ങളുമായി വിഭജിച്ചിരിക്കുന്നു. 9 ഗ്രഹങ്ങളും ലഗ്നവും ഈ 108 വീടുകളിൽ തുടർച്ചയായി നീങ്ങുന്നു.",
      s2t: "800 സെക്കൻഡ്, 400 മിനിറ്റ്, 80 മണിക്കൂർ",
      s2b: "ലഗ്നം 800 സെക്കൻഡ് (1 ദിവസം), ചന്ദ്രൻ 400 മിനിറ്റ് (1 മാസം), സൂര്യൻ 80 മണിക്കൂർ (1 വർഷം) നിൽക്കുന്നു. ഗ്രഹം വാടകക്കാരൻ, അധിപൻ വീട്ടുടമ.",
      s3t: "Astrolab△E യുടെ പങ്ക് ഇവിടെ തുടങ്ങുന്നു",
      s3b: "9 ഗ്രഹ ക്രമീകരണം, ജപം, ഹോമം, ലോഹങ്ങൾ എന്നിവയിലൂടെ എല്ലാ 108 വീടുകളും ശക്തവും അനുകൂലവുമാക്കുന്നു.",
      s4t: "ദൈവത്തിന്റെ സാറ്റലൈറ്റുമായും Astrolab ടവറുമായും ബന്ധിപ്പിക്കൂ",
      s4b: "ഞങ്ങളുടെ റീചാർജ് പ്ലാനുകളിലൂടെ ദൈവത്തിന്റെ സഹായ സാറ്റലൈറ്റുമായി ബന്ധിപ്പിച്ച Astrolab△E ടവറുമായി ചേരുക.",
      s5t: "ഞങ്ങളുടെ 5 പാക്കേജുകളും — 2 ആഴ്ച മുതൽ 1 വർഷം വരെ",
      s5f: "ഞങ്ങളിലും ഈ വീഡിയോ കാണിച്ചുതരുന്ന ദൈവത്തിലും വിശ്വസിക്കൂ."
    }),
    ur: buildLocPack({
      code: "ur", label: "اردو (Urdu)", ttsLang: "ur-IN",
      play: "چلائیں", pause: "روکیں", replay: "دوبارہ", next: "اگلا", prev: "پچھلا", voiceOn: "آواز آن", voiceOff: "آواز بند",
      s1t: "9 سیارے اور لگن 108 مراحل میں گھومتے ہیں",
      s1b: "راشی چکر 12 راشیوں اور 108 حصوں میں تقسیم ہے۔ 9 سیارے اور لگن ان 108 گھروں میں سفر کرتے ہیں۔",
      s2t: "800 سیکنڈ، 400 منٹ، 80 گھنٹے — سائنسی علم نجوم",
      s2b: "لگن 800 سیکنڈ (1 دن)، چاند 400 منٹ (1 مہینہ) اور سورج 80 گھنٹے (1 سال) ایک حصے میں رہتا ہے۔ سیارہ کرایہ دار اور مالک مکان ہوتا ہے۔",
      s3t: "یہاں سے شروع ہوتا ہے Astrolab△E کا کردار",
      s3b: "9 سیاروں کے توازن، جاپ، ہون اور دھاتوں کے علاج سے ہم تمام 108 گھروں کو مضبوط اور مثبت بناتے ہیں۔",
      s4t: "خدا کے سیٹلائٹ اور Astrolab ٹاور سے جڑیں",
      s4b: "ہمارے ریچارج پلانز کے ذریعے خدا کے مددگار سیٹلائٹ سے جڑے Astrolab△E ٹاور سے جڑیں۔",
      s5t: "ہمارے تمام 5 پیکیجز — 2 ہفتے سے 1 سال تک",
      s5f: "ہم پر اور اس خدا پر بھروسہ رکھیں جس کی کرپا سے آپ یہ ویڈیو دیکھ رہے ہیں۔"
    }),
    es: buildLocPack({
      code: "es", label: "Español (Spanish)", ttsLang: "es-ES",
      play: "Reproducir", pause: "Pausa", replay: "Repetir", next: "Siguiente", prev: "Anterior", voiceOn: "Voz Sí", voiceOff: "Voz No",
      s1t: "Los 9 Planetas y el Lagna en 108 Pasos",
      s1b: "El zodiaco se divide en 12 Rashis y 27 Nakshatras: 108 pasos exactos donde los 9 planetas y el Lagna se mueven continuamente.",
      s2t: "800 Seg, 400 Min, 80 Hrs — Astrología Científica",
      s2b: "Lagna permanece 800s (1 día), la Luna 400m (1 mes) y el Sol 80h (1 año). Cada planeta es inquilino y el regente es el propietario.",
      s3t: "Aquí Entra Astrolab△E",
      s3b: "Fortalecemos las 108 relaciones inquilino–propietario con ajustes planetarios, Jaap, Havans espirituales con samagris y metales.",
      s4t: "Conéctate a la Torre Astrolab y al Satélite Divino",
      s4b: "Conéctate a la torre Astrolab△E, unida al satélite de ayuda divina, mediante nuestros planes de recarga que transforman la vida.",
      s5t: "Todos los 5 Paquetes — De 2 Semanas a 1 Año",
      s5f: "Confía en nosotros y en DIOS, por cuya gracia estás viendo este video."
    })
  };

  function buildSceneSpeechText(scene) {
    return [scene.title, scene.subtitle, ...(scene.bullets || []), scene.footer || ""]
      .filter((x) => x && String(x).trim().length > 0)
      .join(". ");
  }

  // Exact Android estimateNarrationDurationMs formula (460ms/word, clamped 10s–26s)
  function estimateNarrationMs(scene) {
    const words = buildSceneSpeechText(scene).trim().split(/\s+/).filter(Boolean).length;
    return Math.min(26000, Math.max(10000, words * 460));
  }

  function makeStars(count) {
    const arr = [];
    for (let i = 0; i < count; i++) {
      arr.push({
        x: ((i * 73.13) % 100) / 100,
        y: ((i * 41.77 + 17) % 100) / 100,
        r: 0.7 + ((i * 19) % 10) * 0.16,
        tw: (i * 0.9) % 6.28
      });
    }
    return arr;
  }
  const STARS = makeStars(85);

  function roundRect(ctx, x, y, w, h, r) {
    ctx.beginPath();
    ctx.moveTo(x + r, y);
    ctx.arcTo(x + w, y, x + w, y + h, r);
    ctx.arcTo(x + w, y + h, x, y + h, r);
    ctx.arcTo(x, y + h, x, y, r);
    ctx.arcTo(x, y, x + w, y, r);
    ctx.closePath();
  }

  function drawStarfield(ctx, w, h, t) {
    const bg = ctx.createRadialGradient(w * 0.5, h * 0.42, h * 0.05, w * 0.5, h * 0.5, Math.max(w, h) * 0.75);
    bg.addColorStop(0, "#2D1810");
    bg.addColorStop(0.55, "#190E09");
    bg.addColorStop(1, "#0B0604");
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, w, h);
    for (let i = 0; i < STARS.length; i++) {
      const s = STARS[i];
      const alpha = 0.35 + 0.65 * Math.abs(Math.sin(t * 1.4 + s.tw));
      ctx.fillStyle = `rgba(255, 224, 150, ${alpha.toFixed(2)})`;
      ctx.beginPath(); ctx.arc(s.x * w, s.y * h, s.r, 0, Math.PI * 2); ctx.fill();
    }
  }

  function drawScene1(ctx, w, h, p, t) {
    const cx = w * 0.35, cy = h * 0.52, rad = Math.min(w * 0.30, h * 0.41);
    ctx.save();
    ctx.strokeStyle = "rgba(255, 213, 79, 0.35)"; ctx.lineWidth = 2;
    ctx.beginPath(); ctx.arc(cx, cy, rad * 1.04, 0, Math.PI * 2); ctx.stroke();
    for (let i = 0; i < 108; i++) {
      const a = (i / 108) * Math.PI * 2 - Math.PI / 2;
      const major = i % 9 === 0;
      ctx.strokeStyle = major ? "rgba(255, 213, 79, 0.85)" : "rgba(255, 213, 79, 0.25)";
      ctx.lineWidth = major ? 2 : 1;
      ctx.beginPath();
      ctx.moveTo(cx + Math.cos(a) * rad * (major ? 0.94 : 0.99), cy + Math.sin(a) * rad * (major ? 0.94 : 0.99));
      ctx.lineTo(cx + Math.cos(a) * rad * 1.04, cy + Math.sin(a) * rad * 1.04);
      ctx.stroke();
    }
    ctx.font = `700 ${Math.max(9, Math.round(rad * 0.085))}px sans-serif`;
    ctx.textAlign = "center"; ctx.textBaseline = "middle";
    for (let i = 0; i < 12; i++) {
      const a = ((i + 0.5) / 12) * Math.PI * 2 - Math.PI / 2;
      ctx.fillStyle = "rgba(255, 232, 165, 0.92)";
      ctx.fillText(RASHI_SHORT[i], cx + Math.cos(a) * (rad * 1.13), cy + Math.sin(a) * (rad * 1.13));
    }
    ORBIT_BODIES.forEach((b) => {
      const r = rad * b.rFrac;
      ctx.strokeStyle = "rgba(255,255,255,0.08)"; ctx.lineWidth = 1;
      ctx.beginPath(); ctx.arc(cx, cy, r, 0, Math.PI * 2); ctx.stroke();
      const a = ((b.startDeg + b.turns * 360 * (t * 0.14 + p * 0.6)) * Math.PI) / 180;
      const bx = cx + Math.cos(a) * r, by = cy + Math.sin(a) * r;
      ctx.strokeStyle = b.color + "55"; ctx.lineWidth = 3;
      ctx.beginPath(); ctx.arc(cx, cy, r, a - (b.turns >= 0 ? 0.55 : -0.55), a, b.turns < 0); ctx.stroke();
      const g = ctx.createRadialGradient(bx, by, 1, bx, by, 13);
      g.addColorStop(0, b.color); g.addColorStop(1, "rgba(0,0,0,0)");
      ctx.fillStyle = g; ctx.beginPath(); ctx.arc(bx, by, 13, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = b.color; ctx.beginPath(); ctx.arc(bx, by, 5.5, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = "#160C08"; ctx.font = "900 7px sans-serif"; ctx.fillText(b.code, bx, by + 0.5);
    });
    const cg = ctx.createRadialGradient(cx, cy, 2, cx, cy, rad * 0.19);
    cg.addColorStop(0, "#FFF3C4"); cg.addColorStop(0.5, "#FFB300"); cg.addColorStop(1, "rgba(255,179,0,0)");
    ctx.fillStyle = cg; ctx.beginPath(); ctx.arc(cx, cy, rad * 0.19, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#2B1810"; ctx.font = `900 ${Math.max(10, Math.round(rad * 0.11))}px sans-serif`; ctx.fillText("108", cx, cy);

    const rx = w * 0.62, rw = w * 0.34;
    ctx.fillStyle = "rgba(255,255,255,0.06)"; ctx.strokeStyle = "rgba(255,213,79,0.45)"; ctx.lineWidth = 1.5;
    roundRect(ctx, rx, h * 0.22, rw, h * 0.56, 14); ctx.fill(); ctx.stroke();
    ctx.textAlign = "left"; ctx.fillStyle = "#FFD54F";
    ctx.font = `900 ${Math.max(12, Math.round(h * 0.048))}px sans-serif`; ctx.fillText("12 × 9 = 108", rx + 14, h * 0.31);
    ctx.fillStyle = "#FFFFFF"; ctx.font = `600 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`;
    ctx.fillText("12 Rashis (Signs)", rx + 14, h * 0.40);
    ctx.fillText("27 Nakshatras (Stars)", rx + 14, h * 0.47);
    ctx.fillText("108 Padas (Homes)", rx + 14, h * 0.54);
    ctx.fillStyle = "#4DD0E1"; ctx.font = `800 ${Math.max(10, Math.round(h * 0.035))}px sans-serif`;
    ctx.fillText("Step " + ((Math.floor(t * 9) % 108) + 1) + " / 108", rx + 14, h * 0.67);
    ctx.restore();
  }

  function drawScene2(ctx, w, h, p, t) {
    const cx = w * 0.29, cy = h * 0.52, maxR = Math.min(w * 0.24, h * 0.38);
    [{ r: maxR, color: "#4DD0E1", speed: 1.6 }, { r: maxR * 0.72, color: "#FFD54F", speed: 0.75 }, { r: maxR * 0.46, color: "#FF7043", speed: 0.32 }].forEach((c) => {
      ctx.strokeStyle = c.color + "33"; ctx.lineWidth = 8; ctx.beginPath(); ctx.arc(cx, cy, c.r, 0, Math.PI * 2); ctx.stroke();
      const end = -Math.PI / 2 + ((t * c.speed) % 1) * Math.PI * 2;
      ctx.strokeStyle = c.color; ctx.lineWidth = 8; ctx.lineCap = "round"; ctx.beginPath(); ctx.arc(cx, cy, c.r, -Math.PI / 2, end); ctx.stroke();
      ctx.fillStyle = "#FFF"; ctx.beginPath(); ctx.arc(cx + Math.cos(end) * c.r, cy + Math.sin(end) * c.r, 5, 0, Math.PI * 2); ctx.fill();
    });
    ctx.textAlign = "center"; ctx.fillStyle = "#FFD54F"; ctx.font = `900 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`; ctx.fillText("108", cx, cy + 4);
    ctx.font = `700 ${Math.max(9, Math.round(h * 0.029))}px sans-serif`;
    ctx.fillStyle = "#4DD0E1"; ctx.fillText("Lagna 800s = 1 Day", cx, cy + maxR + 18);
    ctx.fillStyle = "#FFD54F"; ctx.fillText("Moon 400m · Sun 80h", cx, cy + maxR + 33);

    const rx = w * 0.56, rw = w * 0.40, pulse = 0.65 + 0.35 * Math.sin(t * 3.5);
    ctx.fillStyle = "rgba(27,138,78,0.24)"; ctx.strokeStyle = `rgba(76,175,80,${0.55 + 0.4 * pulse})`; ctx.lineWidth = 2;
    roundRect(ctx, rx, h * 0.20, rw, h * 0.26, 14); ctx.fill(); ctx.stroke();
    ctx.textAlign = "left"; ctx.fillStyle = "#A5D6A7"; ctx.font = `900 ${Math.max(11, Math.round(h * 0.042))}px sans-serif`;
    ctx.fillText("✓ FRIENDLY TENANT ↔ LANDLORD", rx + 12, h * 0.29);
    ctx.fillStyle = "#FFFFFF"; ctx.font = `600 ${Math.max(10, Math.round(h * 0.034))}px sans-serif`;
    ctx.fillText("Smooth growth, harmony & blessings", rx + 12, h * 0.38);

    ctx.fillStyle = "rgba(198,40,40,0.24)"; ctx.strokeStyle = `rgba(255,82,82,${0.55 + 0.4 * (1 - pulse)})`; ctx.lineWidth = 2;
    roundRect(ctx, rx, h * 0.54, rw, h * 0.26, 14); ctx.fill(); ctx.stroke();
    ctx.fillStyle = "#FFAB91"; ctx.font = `900 ${Math.max(11, Math.round(h * 0.042))}px sans-serif`;
    ctx.fillText("⚠ HOSTILE TENANT ↔ LANDLORD", rx + 12, h * 0.63);
    ctx.fillStyle = "#FFFFFF"; ctx.font = `600 ${Math.max(10, Math.round(h * 0.034))}px sans-serif`;
    ctx.fillText("Delays, stress, leaks & struggles", rx + 12, h * 0.72);
  }

  function drawScene3(ctx, w, h, p, t) {
    const cols = 12, rows = 9, gx = w * 0.05, gy = h * 0.17, gw = w * 0.52, gh = h * 0.68, cw = gw / cols, ch = gh / rows;
    const wave = Math.min(1, p * 1.25) * (cols + rows);
    for (let r = 0; r < rows; r++) {
      for (let c = 0; c < cols; c++) {
        const idx = r * cols + c;
        const healed = (c + r) < wave || Math.sin(t * 2 + idx * 0.4) > 0.7;
        ctx.fillStyle = (healed && idx % 7 === 0) ? "#FFD54F" : (healed ? "#2E7D32" : "#B71C1C");
        roundRect(ctx, gx + c * cw + 2, gy + r * ch + 2, cw - 4, ch - 4, 4); ctx.fill();
      }
    }
    const tx = w * 0.76, ty = h * 0.40, triR = Math.min(w * 0.11, h * 0.18);
    const glow = ctx.createRadialGradient(tx, ty, 6, tx, ty, triR * 2.1);
    glow.addColorStop(0, "rgba(255,213,79,0.72)"); glow.addColorStop(1, "rgba(255,179,0,0)");
    ctx.fillStyle = glow; ctx.beginPath(); ctx.arc(tx, ty, triR * 2.1, 0, Math.PI * 2); ctx.fill();
    for (let i = 0; i < 4; i++) {
      ctx.strokeStyle = `rgba(255,213,79,${(0.25 + 0.35 * Math.sin(t * 4 + i)).toFixed(2)})`; ctx.lineWidth = 2;
      ctx.beginPath(); ctx.moveTo(tx - triR * 0.7, ty); ctx.lineTo(gx + gw, gy + ((i + 0.5) / 4) * gh); ctx.stroke();
    }
    ctx.strokeStyle = "#FFD54F"; ctx.lineWidth = 3.5; ctx.fillStyle = "rgba(92,53,34,0.9)";
    ctx.beginPath(); ctx.moveTo(tx, ty - triR); ctx.lineTo(tx - triR * 0.95, ty + triR * 0.75); ctx.lineTo(tx + triR * 0.95, ty + triR * 0.75); ctx.closePath(); ctx.fill(); ctx.stroke();
    ctx.textAlign = "center"; ctx.fillStyle = "#FFD54F"; ctx.font = `900 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`; ctx.fillText("△E", tx, ty + 6);
    ["9 Planets & 12 Rashis", "108 Scientific Jaap", "Havan · Metals · Vastu"].forEach((lbl, i) => {
      const py = h * (0.64 + i * 0.09);
      ctx.fillStyle = "rgba(27,138,78,0.30)"; ctx.strokeStyle = "#4CAF50"; ctx.lineWidth = 1.4;
      roundRect(ctx, w * 0.61, py, w * 0.34, h * 0.072, 10); ctx.fill(); ctx.stroke();
      ctx.fillStyle = "#FFF"; ctx.font = `800 ${Math.max(9, Math.round(h * 0.030))}px sans-serif`; ctx.fillText("✓ " + lbl, w * 0.78, py + h * 0.044);
    });
  }

  function drawScene4(ctx, w, h, p, t) {
    const sx = w * 0.16, sy = h * 0.24, tx = w * 0.50, ty = h * 0.64, hx = w * 0.83, hy = h * 0.64;
    for (let i = 0; i < 6; i++) {
      const frac = ((t * 0.55 + i / 6) % 1);
      ctx.fillStyle = `rgba(255,213,79,${(1 - frac * 0.5).toFixed(2)})`;
      ctx.beginPath(); ctx.arc(sx + (tx - sx) * frac, sy + (ty - 60 - sy) * frac, 4.5 + Math.sin(frac * Math.PI) * 3, 0, Math.PI * 2); ctx.fill();
    }
    ctx.strokeStyle = "rgba(255,213,79,0.32)"; ctx.lineWidth = 2; ctx.setLineDash([6, 6]);
    ctx.beginPath(); ctx.moveTo(sx, sy); ctx.lineTo(tx, ty - 60); ctx.stroke(); ctx.setLineDash([]);
    for (let i = 0; i < 4; i++) {
      const frac = ((t * 0.65 + i * 0.25) % 1);
      ctx.strokeStyle = `rgba(77,208,225,${(1 - frac * 0.6).toFixed(2)})`; ctx.lineWidth = 3;
      ctx.beginPath(); ctx.arc(tx + (hx - tx) * frac, ty - 28 + Math.sin(t * 5 + i) * 6, 10 + frac * 18, -0.7, 0.7); ctx.stroke();
    }
    const sg = ctx.createRadialGradient(sx, sy, 4, sx, sy, 42);
    sg.addColorStop(0, "rgba(255,213,79,0.7)"); sg.addColorStop(1, "rgba(255,213,79,0)");
    ctx.fillStyle = sg; ctx.beginPath(); ctx.arc(sx, sy, 42, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#FFD54F"; ctx.fillRect(sx - 28, sy - 6, 18, 12); ctx.fillRect(sx + 10, sy - 6, 18, 12);
    ctx.fillStyle = "#FFFFFF"; roundRect(ctx, sx - 10, sy - 10, 20, 20, 4); ctx.fill();
    ctx.textAlign = "center"; ctx.fillStyle = "#FFD54F"; ctx.font = `900 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`; ctx.fillText("GOD'S HELPING SATELLITE", sx + 10, sy + 32);

    ctx.strokeStyle = "#FFD54F"; ctx.lineWidth = 3;
    ctx.beginPath(); ctx.moveTo(tx, ty - 62); ctx.lineTo(tx - 24, ty + 32); ctx.lineTo(tx + 24, ty + 32); ctx.closePath(); ctx.stroke();
    ctx.fillStyle = "#4DD0E1"; ctx.beginPath(); ctx.arc(tx, ty - 66, 6 + 3 * Math.sin(t * 6), 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#FFD54F"; ctx.fillText("ASTROLAB△E TOWER", tx, ty + 52);

    const hg = ctx.createRadialGradient(hx, hy, 8, hx, hy, 56);
    hg.addColorStop(0, "rgba(76,175,80,0.55)"); hg.addColorStop(1, "rgba(76,175,80,0)");
    ctx.fillStyle = hg; ctx.beginPath(); ctx.arc(hx, hy, 56, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#5C3522"; ctx.fillRect(hx - 28, hy - 10, 56, 40);
    ctx.fillStyle = "#D97706"; ctx.beginPath(); ctx.moveTo(hx - 36, hy - 10); ctx.lineTo(hx, hy - 42); ctx.lineTo(hx + 36, hy - 10); ctx.closePath(); ctx.fill();
    ctx.fillStyle = "#FFE082"; ctx.fillRect(hx - 18, hy + 2, 12, 12); ctx.fillRect(hx + 6, hy + 2, 12, 12);
    ctx.fillStyle = "#A5D6A7"; ctx.fillText("YOUR HAPPY HOME", hx, hy + 52);
  }

  function drawScene5(ctx, w, h, p, t) {
    const discPct = (typeof global.AstrolabeGetActiveDiscountPct === "function") ? global.AstrolabeGetActiveDiscountPct() : 0;
    ctx.textAlign = "center"; ctx.fillStyle = "#FFD54F";
    ctx.font = `900 ${Math.max(13, Math.round(h * 0.052))}px sans-serif`;
    ctx.fillText(discPct > 0 ? `ALL 5 PACKAGES · ${discPct}% OFF SCHEME ACTIVE` : "ALL 5 OFFICIAL SOLUTION PACKAGES", w * 0.5, h * 0.19);
    ctx.fillStyle = "rgba(255,255,255,0.85)"; ctx.font = `600 ${Math.max(10, Math.round(h * 0.034))}px sans-serif`;
    ctx.fillText("Astrology + Vastu + Daily 108 Naam Jaap · Live Solution Clock", w * 0.5, h * 0.27);

    const gap = w * 0.022, padX = w * 0.04, cardW = (w - padX * 2 - gap * 4) / 5, baseY = h * 0.35, cardH = h * 0.46;
    BASE_PKGS.forEach((pkg, i) => {
      const enter = Math.min(1, Math.max(0, (p * 2.2) - i * 0.14));
      const x = padX + i * (cardW + gap), y = baseY + (1 - enter) * 34 + Math.sin(t * 2.6 + i * 0.9) * 3;
      const finalPrice = discPct > 0 ? Math.round((pkg.base * (100 - discPct)) / 100) : pkg.base;
      ctx.save(); ctx.globalAlpha = 0.25 + enter * 0.75;
      ctx.fillStyle = "rgba(255,255,255,0.09)"; ctx.strokeStyle = pkg.color; ctx.lineWidth = i === 2 ? 3 : 1.8;
      roundRect(ctx, x, y, cardW, cardH, 14); ctx.fill(); ctx.stroke();
      ctx.fillStyle = pkg.color; ctx.font = `900 ${Math.max(9, Math.round(cardW * 0.12))}px sans-serif`;
      ctx.fillText(pkg.name.toUpperCase(), x + cardW / 2, y + cardH * 0.22);
      if (discPct > 0) {
        ctx.fillStyle = "#FFAB91"; ctx.font = `700 ${Math.max(8, Math.round(cardW * 0.10))}px sans-serif`;
        ctx.fillText(`Was ₹${pkg.base}`, x + cardW / 2, y + cardH * 0.39);
      }
      ctx.fillStyle = "#FFFFFF"; ctx.font = `900 ${Math.max(12, Math.round(cardW * 0.20))}px sans-serif`;
      ctx.fillText(`₹${finalPrice}`, x + cardW / 2, y + cardH * (discPct > 0 ? 0.56 : 0.50));
      ctx.fillStyle = "#FFE082"; ctx.font = `700 ${Math.max(9, Math.round(cardW * 0.115))}px sans-serif`;
      ctx.fillText(pkg.days + " Clock", x + cardW / 2, y + cardH * 0.74);
      ctx.fillStyle = "rgba(255,255,255,0.75)"; ctx.font = `600 ${Math.max(8, Math.round(cardW * 0.095))}px sans-serif`;
      ctx.fillText("Full PDFs", x + cardW / 2, y + cardH * 0.88);
      ctx.restore();
    });
  }

  function playChime() {
    try {
      const AC = global.AudioContext || global.webkitAudioContext;
      if (!AC) return;
      const ctx = new AC();
      [523.25, 659.25, 783.99].forEach((freq, i) => {
        const osc = ctx.createOscillator(), gain = ctx.createGain();
        osc.type = "sine"; osc.frequency.value = freq;
        const start = ctx.currentTime + i * 0.09;
        gain.gain.setValueAtTime(0.001, start);
        gain.gain.exponentialRampToValueAtTime(0.055, start + 0.04);
        gain.gain.exponentialRampToValueAtTime(0.0001, start + 0.65);
        osc.connect(gain); gain.connect(ctx.destination);
        osc.start(start); osc.stop(start + 0.7);
      });
    } catch (_) {}
  }

  function pickVoice(ttsLang) {
    try {
      const voices = global.speechSynthesis ? global.speechSynthesis.getVoices() : [];
      if (!voices || !voices.length) return null;
      const low = ttsLang.toLowerCase();
      const base = low.split("-")[0];
      return voices.find((v) => v.lang && v.lang.toLowerCase() === low)
        || voices.find((v) => v.lang && v.lang.toLowerCase().startsWith(base))
        || voices.find((v) => v.lang && v.lang.toLowerCase().startsWith("en-in"))
        || null;
    } catch (_) { return null; }
  }

  function mountPresentationPlayer(containerId, opts) {
    const root = typeof containerId === "string" ? document.getElementById(containerId) : containerId;
    if (!root) return null;
    opts = opts || {};

    let lang = opts.defaultLang || "hi";
    let sceneIdx = 0;
    let isPlaying = false;
    let voiceOn = true;
    let speechNonce = 0;
    let activeUid = "";
    let speechDoneUid = "";
    let postPauseTimer = null;
    let sceneStartTs = performance.now();
    let elapsedInScene = 0;
    let rafId = null;

    root.innerHTML = `
      <div class="apv-shell">
        <div class="apv-top">
          <div>
            <span class="apv-pill">Astrolab△E · 60fps Animated Video · Voice-Synced 12 Languages</span>
            <div class="apv-badge" id="${root.id}_badge"></div>
          </div>
          <select class="apv-lang" id="${root.id}_lang" aria-label="Presentation language"></select>
        </div>
        <div class="apv-canvas-wrap">
          <canvas id="${root.id}_canvas" width="900" height="420"></canvas>
          <div class="apv-center-play" id="${root.id}_center_wrap">
            <button type="button" class="apv-center-btn" id="${root.id}_center_play" aria-label="Play Video">▶</button>
          </div>
          <button type="button" class="apv-top-right-btn" id="${root.id}_top_toggle" aria-label="Play or Stop Video">▶ Play</button>
        </div>
        <div class="apv-progress-track" id="${root.id}_track" title="Click to scrub"><div class="apv-progress-fill" id="${root.id}_fill"></div></div>
        <div class="apv-script">
          <h3 id="${root.id}_title"></h3>
          <p id="${root.id}_subtitle"></p>
          <ul id="${root.id}_bullets"></ul>
          <div class="apv-footer" id="${root.id}_footer"></div>
        </div>
        <div class="apv-dots" id="${root.id}_dots"></div>
        <div class="apv-controls">
          <button type="button" class="apv-btn" id="${root.id}_prev">← Prev</button>
          <button type="button" class="apv-btn apv-btn-gold" id="${root.id}_play">▶ Play Video</button>
          <button type="button" class="apv-btn" id="${root.id}_next">Next →</button>
          <button type="button" class="apv-btn" id="${root.id}_voice">🔊 Voice On</button>
          <button type="button" class="apv-btn" id="${root.id}_replay">↻ Replay</button>
        </div>
        <div class="apv-status" id="${root.id}_status">Audio-synced mode ready — scenes shift ONLY after voice narration finishes (+600ms pause).</div>
      </div>`;

    if (!document.getElementById("apv-styles")) {
      const st = document.createElement("style");
      st.id = "apv-styles";
      st.textContent = `
        .apv-shell { background: linear-gradient(155deg,#2B1810,#150C08); color:#fff; border:2px solid #D97706; border-radius:18px; padding:14px; display:flex; flex-direction:column; gap:10px; box-shadow:0 12px 30px rgba(0,0,0,0.22); }
        .apv-top { display:flex; justify-content:space-between; align-items:center; gap:10px; flex-wrap:wrap; }
        .apv-pill { display:inline-block; background:#FFD54F; color:#2B1810; font-size:0.7rem; font-weight:900; padding:2px 9px; border-radius:999px; }
        .apv-badge { font-size:0.86rem; font-weight:800; color:#FFE082; margin-top:4px; }
        .apv-lang { background:#3B2217; color:#FFD54F; border:1.5px solid #D97706; border-radius:10px; padding:6px 10px; font-weight:800; font-size:0.82rem; min-height:40px; }
        .apv-canvas-wrap { position:relative; width:100%; aspect-ratio:16/7.6; border-radius:14px; overflow:hidden; border:1.5px solid rgba(255,213,79,0.5); background:#0B0604; }
        .apv-canvas-wrap canvas { width:100%; height:100%; display:block; }
        .apv-center-play { position:absolute; inset:0; display:flex; align-items:center; justify-content:center; pointer-events:none; z-index:5; transition:opacity 0.2s ease; }
        .apv-center-play.hidden { opacity:0; pointer-events:none; }
        .apv-center-btn { pointer-events:auto; width:74px; height:74px; border-radius:50%; border:3px solid #FFF8E1; background:radial-gradient(circle at 32% 30%, #FFE57F, #E69D1E 72%, #B45309 100%); color:#1F1206; font-size:1.9rem; line-height:1; display:flex; align-items:center; justify-content:center; padding:0 0 0 5px; cursor:pointer; animation:apvCenterBlink 1.05s ease-in-out infinite; }
        .apv-top-right-btn { position:absolute; top:10px; right:10px; z-index:6; min-height:36px; padding:0 13px; border-radius:999px; border:2px solid #FFF3C4; background:linear-gradient(135deg,#047857,#10B981); color:#FFF; font-weight:900; font-size:0.78rem; cursor:pointer; box-shadow:0 4px 12px rgba(0,0,0,0.48); }
        .apv-top-right-btn.is-playing { background:linear-gradient(135deg,#B91C1C,#EF4444); border-color:#FECACA; }
        @keyframes apvCenterBlink { 0%,100% { transform:scale(1); opacity:0.96; box-shadow:0 0 0 0 rgba(255,213,79,0.9),0 8px 24px rgba(0,0,0,0.5); } 50% { transform:scale(1.12); opacity:1; box-shadow:0 0 0 16px rgba(255,213,79,0),0 12px 32px rgba(255,213,79,0.6); } }
        .apv-progress-track { width:100%; height:8px; background:rgba(255,255,255,0.14); border-radius:999px; overflow:hidden; cursor:pointer; }
        .apv-progress-fill { height:100%; width:0%; background:linear-gradient(90deg,#FFD54F,#FF9800,#4CAF50); transition:width 0.08s linear; }
        .apv-script { background:rgba(255,255,255,0.06); border:1px solid rgba(255,213,79,0.3); border-radius:12px; padding:11px 13px; }
        .apv-script h3 { color:#FFD54F; font-size:1.05rem; margin-bottom:4px; }
        .apv-script p { color:#F6EFE9; font-size:0.86rem; line-height:1.45; }
        .apv-script ul { margin:6px 0 0 18px; color:#A5D6A7; font-size:0.82rem; font-weight:700; display:flex; flex-direction:column; gap:3px; }
        .apv-footer { margin-top:6px; color:#FFE082; font-size:0.82rem; font-weight:800; font-style:italic; }
        .apv-dots { display:flex; justify-content:center; gap:8px; flex-wrap:wrap; }
        .apv-dot { min-width:34px; min-height:30px; padding:3px 9px; border-radius:999px; border:1.2px solid rgba(255,213,79,0.45); background:rgba(255,255,255,0.08); color:#fff; font-size:0.74rem; font-weight:800; cursor:pointer; }
        .apv-dot.active { background:#FFD54F; color:#2B1810; border-color:#FFD54F; }
        .apv-controls { display:flex; flex-wrap:wrap; gap:8px; justify-content:center; }
        .apv-btn { min-height:42px; padding:8px 14px; border-radius:11px; border:1.3px solid rgba(255,255,255,0.35); background:rgba(255,255,255,0.1); color:#fff; font-weight:800; font-size:0.82rem; cursor:pointer; }
        .apv-btn-gold { background:#FFD54F; color:#2B1810; border-color:#FFD54F; }
        .apv-status { text-align:center; font-size:0.76rem; color:#FFE082; font-weight:700; }
      `;
      document.head.appendChild(st);
    }

    const q = (sfx) => document.getElementById(`${root.id}_${sfx}`);
    const canvas = q("canvas"), ctx = canvas.getContext("2d"), langSel = q("lang");
    Object.values(LANG_PACKS).forEach((p) => {
      const opt = document.createElement("option");
      opt.value = p.code; opt.textContent = p.label;
      if (p.code === lang) opt.selected = true;
      langSel.appendChild(opt);
    });

    const getPack = () => LANG_PACKS[lang] || LANG_PACKS.en;
    const getScene = () => getPack().scenes[sceneIdx];

    function stopSpeechAndTimers() {
      if (postPauseTimer) { clearTimeout(postPauseTimer); postPauseTimer = null; }
      activeUid = "";
      try { if (global.speechSynthesis) global.speechSynthesis.cancel(); } catch (_) {}
    }

    function advanceAfterCurrent() {
      if (!isPlaying) return;
      if (sceneIdx < SCENE_COUNT - 1) goScene(sceneIdx + 1, true);
      else {
        elapsedInScene = estimateNarrationMs(getScene());
        isPlaying = false;
        stopSpeechAndTimers();
        syncText();
        q("status").textContent = "✓ Presentation complete — Press Replay to watch again.";
      }
    }

    function speakCurrent() {
      stopSpeechAndTimers();
      if (!voiceOn || !isPlaying || !global.speechSynthesis) return;
      const pack = getPack(), s = getScene();
      const text = buildSceneSpeechText(s);
      speechNonce += 1;
      const uid = `tut_s${sceneIdx}_${pack.code}_${speechNonce}`;
      activeUid = uid; speechDoneUid = "";
      try {
        const u = new SpeechSynthesisUtterance(text);
        u.lang = pack.ttsLang;
        const matchedVoice = pickVoice(pack.ttsLang);
        if (matchedVoice) u.voice = matchedVoice;
        u.rate = 0.95;
        u.onstart = () => {
          q("status").textContent = `🔊 Speaking Scene ${sceneIdx + 1}/5 in ${pack.label}${matchedVoice ? ` (${matchedVoice.lang})` : ""}...`;
        };
        u.onend = () => {
          if (activeUid !== uid) return;
          speechDoneUid = uid;
          q("fill").style.width = "100%";
          q("status").textContent = `⏳ Scene ${sceneIdx + 1} voice finished — transitioning in 0.6s...`;
          postPauseTimer = setTimeout(() => { postPauseTimer = null; advanceAfterCurrent(); }, POST_SPEECH_PAUSE_MS);
        };
        u.onerror = () => {
          if (activeUid !== uid) return;
          activeUid = "";
          q("status").textContent = `⏱ Browser voice unavailable for ${pack.label} — using word-timed auto-advance.`;
        };
        global.speechSynthesis.speak(u);
      } catch (_) {
        activeUid = "";
      }
    }

    function syncText() {
      const pack = getPack(), s = pack.scenes[sceneIdx];
      q("badge").textContent = s.badge;
      q("title").textContent = s.title;
      q("subtitle").textContent = s.subtitle;
      q("bullets").innerHTML = (s.bullets || []).map((b) => `<li>${b}</li>`).join("");
      q("footer").textContent = s.footer || "";
      q("play").textContent = isPlaying ? `■ ${pack.pause}` : `▶ ${pack.play}`;
      const topToggle = q("top_toggle");
      if (topToggle) {
        topToggle.textContent = isPlaying ? `■ Stop` : `▶ Play`;
        topToggle.classList.toggle("is-playing", isPlaying);
      }
      const centerWrap = q("center_wrap");
      if (centerWrap) centerWrap.classList.toggle("hidden", isPlaying);
      q("prev").textContent = `← ${pack.prev}`;
      q("next").textContent = `${pack.next} →`;
      q("replay").textContent = `↻ ${pack.replay}`;
      q("voice").textContent = voiceOn ? `🔊 ${pack.voiceOn}` : `🔇 ${pack.voiceOff}`;
      const dotsEl = q("dots");
      dotsEl.innerHTML = pack.scenes.map((_, i) => `<button type="button" class="apv-dot ${i === sceneIdx ? "active" : ""}" data-s="${i}">S${i + 1}</button>`).join("");
      dotsEl.querySelectorAll("button").forEach((b) => { b.onclick = () => goScene(Number(b.dataset.s), isPlaying); });
    }

    function goScene(idx, autoSpeak) {
      stopSpeechAndTimers();
      sceneIdx = ((idx % SCENE_COUNT) + SCENE_COUNT) % SCENE_COUNT;
      elapsedInScene = 0;
      sceneStartTs = performance.now();
      syncText();
      if (isPlaying) playChime();
      if (autoSpeak && isPlaying) speakCurrent();
    }

    function drawFrame(now) {
      const dpr = Math.min(2, global.devicePixelRatio || 1);
      const rect = canvas.getBoundingClientRect();
      const w = Math.max(320, Math.round(rect.width || 900)), h = Math.max(180, Math.round(rect.height || 380));
      if (canvas.width !== Math.round(w * dpr) || canvas.height !== Math.round(h * dpr)) {
        canvas.width = Math.round(w * dpr); canvas.height = Math.round(h * dpr);
      }
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

      const estMs = estimateNarrationMs(getScene());
      const awaitingSpeech = isPlaying && voiceOn && activeUid && speechDoneUid !== activeUid;
      let fillPct = 0;
      if (isPlaying) {
        elapsedInScene = now - sceneStartTs;
        if (awaitingSpeech) {
          // Exact Android rule: cap smooth progress at 95% until TTS utterance finishes!
          fillPct = Math.min(95, (elapsedInScene / estMs) * 100);
          if (elapsedInScene >= estMs + 12000) {
            stopSpeechAndTimers();
            advanceAfterCurrent();
          }
        } else if (!postPauseTimer) {
          fillPct = Math.min(100, (elapsedInScene / estMs) * 100);
          if (elapsedInScene >= estMs) advanceAfterCurrent();
        } else {
          fillPct = 100;
        }
      } else {
        fillPct = Math.min(100, (elapsedInScene / estMs) * 100);
      }

      const p = fillPct / 100, t = now * 0.001;
      drawStarfield(ctx, w, h, t);
      if (sceneIdx === 0) drawScene1(ctx, w, h, p, t);
      else if (sceneIdx === 1) drawScene2(ctx, w, h, p, t);
      else if (sceneIdx === 2) drawScene3(ctx, w, h, p, t);
      else if (sceneIdx === 3) drawScene4(ctx, w, h, p, t);
      else drawScene5(ctx, w, h, p, t);

      ctx.fillStyle = "rgba(0,0,0,0.48)"; roundRect(ctx, 10, 10, 96, 24, 999); ctx.fill();
      ctx.textAlign = "center"; ctx.fillStyle = "#FFD54F"; ctx.font = "900 11px sans-serif";
      ctx.fillText(`SCENE ${sceneIdx + 1} / 5`, 58, 26);

      if (!postPauseTimer) q("fill").style.width = `${fillPct.toFixed(1)}%`;
      rafId = requestAnimationFrame(drawFrame);
    }

    function toggleApvPlay() {
      isPlaying = !isPlaying;
      if (isPlaying) {
        sceneStartTs = performance.now() - elapsedInScene;
        playChime();
        speakCurrent();
      } else {
        stopSpeechAndTimers();
        q("status").textContent = "Paused.";
      }
      syncText();
    }
    q("play").onclick = toggleApvPlay;
    if (q("center_play")) q("center_play").onclick = toggleApvPlay;
    if (q("top_toggle")) q("top_toggle").onclick = toggleApvPlay;
    q("prev").onclick = () => goScene(sceneIdx - 1, true);
    q("next").onclick = () => goScene(sceneIdx + 1, true);
    q("replay").onclick = () => { isPlaying = true; goScene(0, true); };
    q("voice").onclick = () => {
      voiceOn = !voiceOn;
      if (!voiceOn) {
        stopSpeechAndTimers();
        q("status").textContent = "Voice muted — using word-timed scene duration.";
      } else if (isPlaying) {
        sceneStartTs = performance.now(); elapsedInScene = 0;
        speakCurrent();
      }
      syncText();
    };
    langSel.onchange = (e) => {
      lang = e.target.value;
      sceneStartTs = performance.now(); elapsedInScene = 0;
      syncText();
      if (isPlaying) speakCurrent();
    };
    q("track").onclick = (e) => {
      const r = e.currentTarget.getBoundingClientRect();
      const frac = Math.min(1, Math.max(0, (e.clientX - r.left) / r.width));
      elapsedInScene = frac * estimateNarrationMs(getScene());
      sceneStartTs = performance.now() - elapsedInScene;
    };

    syncText();
    rafId = requestAnimationFrame(drawFrame);

    return {
      startAuto() { isPlaying = true; goScene(0, true); },
      stop() { isPlaying = false; stopSpeechAndTimers(); syncText(); },
      destroy() { if (rafId) cancelAnimationFrame(rafId); stopSpeechAndTimers(); }
    };
  }

  global.AstrolabeVideo = { mountPresentationPlayer, LANG_PACKS, POST_SPEECH_PAUSE_MS };
})(typeof window !== "undefined" ? window : globalThis);
