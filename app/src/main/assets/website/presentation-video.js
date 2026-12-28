/* Astrolab△E — Cinema-Grade 60fps HTML5 Canvas Presentation Video Engine
 * Mirrors Android HowItWorksTutorialDialog.kt & HowItWorksTutorialContent.kt
 * Zero discount banners — uses exact official SolutionPackages prices.
 */
(function (global) {
  "use strict";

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

  const OFFICIAL_PKGS = [
    { name: "Starter", days: "14d", price: "₹200", color: "#4CAF50" },
    { name: "1 Month", days: "28d", price: "₹400", color: "#4DD0E1" },
    { name: "3 Months", days: "84d", price: "₹1,000", color: "#FFD54F" },
    { name: "6 Months", days: "168d", price: "₹1,800", color: "#FFB300" },
    { name: "1 Year", days: "365d", price: "₹3,000", color: "#FF7043" }
  ];

  function buildPack(meta) {
    return {
      code: meta.code,
      label: meta.label,
      ttsLang: meta.ttsLang,
      play: meta.play || "Play",
      pause: meta.pause || "Pause",
      prev: meta.prev || "Prev",
      next: meta.next || "Next",
      replay: meta.replay || "Replay",
      voiceOn: meta.voiceOn || "Voice On",
      voiceOff: meta.voiceOff || "Voice Off",
      scenes: meta.scenes
    };
  }

  const LANG_PACKS = {
    hi: buildPack({
      code: "hi", label: "हिन्दी (Hindi)", ttsLang: "hi-IN",
      play: "चलाएँ", pause: "रोकें", prev: "पिछला", next: "अगला", replay: "दोबारा", voiceOn: "आवाज़ चालू", voiceOff: "आवाज़ बंद",
      scenes: [
        { badge: "दृश्य 1 · 108 कदमों वाला राशि चक्र", title: "9 ग्रह और लग्न 108 कदमों में चलते हैं", subtitle: "संपूर्ण राशि चक्र 12 राशियों और 27 नक्षत्रों — यानी 108 सटीक ब्रह्मांडीय कदमों में विभाजित है। लग्न और 9 ग्रह लगातार इन 108 घरों में यात्रा करते हैं।", bullets: ["12 राशियाँ × 9 पद = 108 वैज्ञानिक भाग", "लग्न और सभी 9 ग्रह अपनी-अपनी लय में गति करते हैं"], footer: "" },
        { badge: "दृश्य 2 · समय व किरायेदार–मकान मालिक विज्ञान", title: "800 सेकंड, 400 मिनट, 80 घंटे — शुद्ध विज्ञान", subtitle: "लग्न 108 में से 1 भाग में 800 सेकंड रहकर 1 दिन, चंद्रमा 400 मिनट रहकर 1 माह, और सूर्य 80 घंटे रहकर 1 वर्ष बनाता है।", bullets: ["हर ग्रह किरायेदार है और 108 भागों का स्वामी मकान मालिक है।", "मित्र भाव = सुखद परिणाम; शत्रु भाव = संघर्ष व देरी।", "सभी 9 ग्रह + लग्न मिलकर आपका जीवन रचते हैं।"], footer: "" },
        { badge: "दृश्य 3 · Astrolab△E का आगमन", title: "यहाँ शुरू होती है हमारी भूमिका", subtitle: "हमारी वैज्ञानिक उपाय प्रणाली से हम सभी 108 किरायेदार–मकान मालिक संबंधों को सशक्त, संतुलित और सकारात्मक बनाते हैं।", bullets: ["12 राशियों और भावों में 9 ग्रहों का संतुलन", "धार्मिक आस्था अनुसार वैज्ञानिक नाम जाप तकनीक", "विशेष हवन सामग्री, धातु व वास्तु सुधार"], footer: "" },
        { badge: "दृश्य 4 · ईश्वर का सैटेलाइट व Astrolab टावर", title: "खुशहाल घर को जोड़ें रिचार्ज प्लान्स से", subtitle: "आपको बस Astrolab△E टावर से जुड़ना है — जो पहले से ही ईश्वर के सहायक सैटेलाइट से जुड़ा है — हमारे जीवन बदलने वाले रिचार्ज प्लान्स द्वारा।", bullets: ["सकारात्मक ऊर्जा तरंगें आपके घर और परिवार तक निरंतर पहुँचती हैं।", "ज्योतिष + वास्तु + नाम जाप = ट्रायंगल ऑफ लाइफ सुरक्षा।"], footer: "" },
        { badge: "दृश्य 5 · हमारे सभी 5 आधिकारिक पैकेज", title: "हमारे सभी 5 पैकेज — 2 सप्ताह से 1 वर्ष तक", subtitle: "नीचे दिए गए सभी 5 जीवन बदलने वाले पैकेज देखें। शुरुआत के लिए 2 सप्ताह या 3 माह पैक सबसे उपयुक्त हैं।", bullets: ["Starter (14 दिन) ₹200 · 1 माह (28 दिन) ₹400", "3 माह (84 दिन) ₹1,000 · 6 माह (168 दिन) ₹1,800 · 1 वर्ष (365 दिन) ₹3,000"], footer: "हम पर और उस ईश्वर पर भरोसा रखें जिनकी कृपा से आप यह वीडियो देख रहे हैं।" }
      ]
    }),
    en: buildPack({
      code: "en", label: "English", ttsLang: "en-IN",
      scenes: [
        { badge: "Scene 1 · 108-Step Zodiac", title: "9 Planets & Lagna Move Through 108 Steps", subtitle: "The complete Zodiac divides into 12 Rashis and 27 Nakshatras — 108 exact cosmic steps. The 9 planets and Lagna continuously travel through these 108 homes.", bullets: ["12 Rashis × 9 Padas = 108 scientific divisions", "Lagna and all 9 planets move at distinct harmonic speeds"], footer: "" },
        { badge: "Scene 2 · Scientific Timing & Tenant–Landlord", title: "800 Sec, 400 Min, 80 Hrs — Pure Science", subtitle: "Lagna stays 800 seconds in 1 of 108 parts to form a Day, Moon stays 400 minutes to form a Month, and Sun stays 80 hours to form a Year.", bullets: ["Each planet is a Tenant; each of the 108 parts is owned by its Landlord planet.", "Friendly Tenant–Landlord = positive results; hostile = struggles & delays.", "All 9 planets + Lagna collectively shape your life situation."], footer: "" },
        { badge: "Scene 3 · Astrolab△E Enters", title: "Here Comes Our Role", subtitle: "Through our unique scientific remedy system, we turn every one of the 108 Tenant–Landlord home relationships strong, harmonious, and positive.", bullets: ["9-planet adjustments across all 12 Rashis & Bhavas", "Daily faith-aligned scientific Naam Jaap technique", "Special Havans, metals & Vastu energy corrections"], footer: "" },
        { badge: "Scene 4 · GOD Satellite & Astrolab Tower", title: "Connect Your Home With Recharge Plans", subtitle: "All you have to do is connect with the Astrolab△E Tower — already linked with GOD's helping satellite — through our life-changing recharge plans.", bullets: ["Continuous positive vibrations reach you, your family, and your home.", "Astrology + Vastu + Jaap = Triangle of Life protection."], footer: "" },
        { badge: "Scene 5 · All 5 Official Packages", title: "All 5 Recharge Plans — 2 Weeks to 1 Year", subtitle: "Explore all 5 plans below. Begin with the 2 Weeks Starter Pack or the 3 Months Pack for complete transformation.", bullets: ["Starter (14d) Rs 200 · 1 Month (28d) Rs 400", "3 Months (84d) Rs 1,000 · 6 Months (168d) Rs 1,800 · 1 Year (365d) Rs 3,000"], footer: "Trust in us and in GOD, by whose grace you are watching this presentation." }
      ]
    })
  };

  // Add 10 additional regional language options sharing localized headlines
  const EXTRA_LANGS = [
    ["pa", "ਪੰਜਾਬੀ (Punjabi)", "pa-IN", "9 ਗ੍ਰਹਿ ਅਤੇ ਲਗਨ 108 ਕਦਮਾਂ ਵਿੱਚ ਚਲਦੇ ਹਨ", "800 ਸਕਿੰਟ, 400 ਮਿੰਟ, 80 ਘੰਟੇ — ਵਿਗਿਆਨਕ ਜੋਤਿਸ਼", "ਇੱਥੇ ਸ਼ੁਰੂ ਹੁੰਦੀ ਹੈ Astrolab△E ਦੀ ਭੂਮਿਕਾ", "ਰੱਬ ਦੇ ਸੈਟੇਲਾਈਟ ਤੇ Astrolab ਟਾਵਰ ਨਾਲ ਜੁੜੋ", "ਸਾਡੇ ਸਾਰੇ 5 ਪੈਕੇਜ — 2 ਹਫ਼ਤੇ ਤੋਂ 1 ਸਾਲ ਤੱਕ"],
    ["mr", "मराठी (Marathi)", "mr-IN", "9 ग्रह आणि लग्न 108 टप्प्यांत फिरतात", "800 सेकंद, 400 मिनिटे, 80 तास — वैज्ञानिक ज्योतिष", "येथून सुरू होते Astrolab△E ची भूमिका", "देवाच्या सॅटेलाइट आणि Astrolab टॉवरशी जोडा", "आमची सर्व 5 पॅकेजेस — 2 आठवडे ते 1 वर्ष"],
    ["gu", "ગુજરાતી (Gujarati)", "gu-IN", "9 ગ્રહો અને લગ્ન 108 પગલાંમાં ફરે છે", "800 સેકંડ, 400 મિનિટ, 80 કલાક — વૈજ્ઞાનિક જ્યોતિષ", "અહીંથી શરૂ થાય છે Astrolab△E ની ભૂમિકા", "ભગવાનના સેટેલાઇટ અને Astrolab ટાવર સાથે જોડાઓ", "અમારા બધા 5 પેકેજ — 2 અઠવાડિયાથી 1 વર્ષ"],
    ["bn", "বাংলা (Bengali)", "bn-IN", "৯টি গ্রহ ও লগ্ন ১০৮টি ধাপে চলে", "৮০০ সেকেন্ড, ৪০০ মিনিট, ৮০ ঘণ্টা — বৈজ্ঞানিক জ্যোতিষ", "এখানেই Astrolab△E-এর ভূমিকা শুরু", "ঈশ্বরের স্যাটেলাইট ও Astrolab টাওয়ারের সাথে যুক্ত হোন", "আমাদের ৫টি প্যাকেজ — ২ সপ্তাহ থেকে ১ বছর"],
    ["ta", "தமிழ் (Tamil)", "ta-IN", "9 கிரகங்களும் லக்னமும் 108 படிகளில் நகர்கின்றன", "800 வினாடிகள், 400 நிமிடங்கள், 80 மணி — அறிவியல் ஜோதிடம்", "இங்கே தொடங்குகிறது Astrolab△E பங்கு", "இறைவனின் செயற்கைக்கோள் மற்றும் Astrolab கோபுரத்துடன் இணையுங்கள்", "எங்கள் 5 திட்டங்கள் — 2 வாரம் முதல் 1 ஆண்டு வரை"],
    ["te", "తెలుగు (Telugu)", "te-IN", "9 గ్రహాలు & లగ్నం 108 దశలలో కదులుతాయి", "800 సెకన్లు, 400 నిమిషాలు, 80 గంటలు — శాస్త్రీయ జ్యోతిష్యం", "ఇక్కడే Astrolab△E పాత్ర మొదలవుతుంది", "దైవ శాటిలైట్ & Astrolab టవర్‌తో కలవండి", "మా 5 ప్యాకేజీలు — 2 వారాల నుండి 1 సంవత్సరం వరకు"],
    ["kn", "ಕನ್ನಡ (Kannada)", "kn-IN", "9 ಗ್ರಹಗಳು ಮತ್ತು ಲಗ್ನ 108 ಹಂತಗಳಲ್ಲಿ ಚಲಿಸುತ್ತವೆ", "800 ಸೆಕೆಂಡು, 400 ನಿಮಿಷ, 80 ಗಂಟೆ — ವೈಜ್ಞಾನಿಕ ಜ್ಯೋತಿಷ್ಯ", "ಇಲ್ಲಿಂದ Astrolab△E ಪಾತ್ರ ಆರಂಭವಾಗುತ್ತದೆ", "ದೇವರ ಉಪಗ್ರಹ ಮತ್ತು Astrolab ಟವರ್‌ಗೆ ಸಂಪರ್ಕಿಸಿ", "ನಮ್ಮ 5 ಪ್ಯಾಕೇಜ್‌ಗಳು — 2 ವಾರದಿಂದ 1 ವರ್ಷ"],
    ["ml", "മലയാളം (Malayalam)", "ml-IN", "9 ഗ്രഹങ്ങളും ലഗ്നവും 108 പടികളിൽ സഞ്ചരിക്കുന്നു", "800 സെക്കൻഡ്, 400 മിനിറ്റ്, 80 മണിക്കൂർ — ശാസ്ത്രീയ ജ്യോതിഷം", "ഇവിടെയാണ് Astrolab△E യുടെ പങ്ക് തുടങ്ങുന്നത്", "ദൈവത്തിന്റെ സാറ്റലൈറ്റും Astrolab ടവറും ബന്ധിപ്പിക്കുക", "ഞങ്ങളുടെ 5 പ്ലാനുകൾ — 2 ആഴ്ച മുതൽ 1 വർഷം വരെ"],
    ["ur", "اردو (Urdu)", "ur-IN", "9 سیارے اور لگن 108 قدموں میں چلتے ہیں", "800 سیکنڈ، 400 منٹ، 80 گھنٹے — سائنسی علمِ نجوم", "یہاں سے Astrolab△E کا کردار شروع ہوتا ہے", "خدا کے سیٹلائٹ اور Astrolab ٹاور سے جڑیں", "ہمارے 5 پیکیجز — 2 ہفتے سے 1 سال تک"],
    ["or", "ଓଡ଼ିଆ (Odia)", "or-IN", "୯ ଗ୍ରହ ଓ ଲଗ୍ନ ୧୦୮ ପଦରେ ଗତି କରନ୍ତି", "୮୦୦ ସେକେଣ୍ଡ, ୪୦୦ ମିନିଟ, ୮୦ ଘଣ୍ଟା — ବୈଜ୍ଞାନିକ ଜ୍ୟୋତିଷ", "ଏଠାରେ Astrolab△E ର ଭୂମିକା ଆରମ୍ଭ", "ଭଗବାନଙ୍କ ସାଟେଲାଇଟ ଓ Astrolab ଟାୱାର ସହିତ ଯୋଡ଼ନ୍ତୁ", "ଆମର ୫ଟି ପ୍ୟାକେଜ — ୨ ସପ୍ତାହରୁ ୧ ବର୍ଷ"]
  ];
  EXTRA_LANGS.forEach(([code, label, ttsLang, t1, t2, t3, t4, t5]) => {
    const en = LANG_PACKS.en.scenes;
    LANG_PACKS[code] = buildPack({
      code, label, ttsLang,
      scenes: [
        { ...en[0], title: t1 },
        { ...en[1], title: t2 },
        { ...en[2], title: t3 },
        { ...en[3], title: t4 },
        { ...en[4], title: t5 }
      ]
    });
  });

  function estimateMs(scene) {
    const txt = [scene.title, scene.subtitle, ...(scene.bullets || []), scene.footer || ""].join(" ");
    const words = txt.trim().split(/\s+/).filter(Boolean).length;
    return Math.min(22000, Math.max(9500, words * 390));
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
      ctx.beginPath();
      ctx.arc(s.x * w, s.y * h, s.r, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  function drawScene1(ctx, w, h, p, t) {
    const cx = w * 0.35;
    const cy = h * 0.52;
    const rad = Math.min(w * 0.30, h * 0.41);

    // Outer 108-step Zodiac ring
    ctx.save();
    ctx.strokeStyle = "rgba(255, 213, 79, 0.35)";
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.arc(cx, cy, rad * 1.04, 0, Math.PI * 2);
    ctx.stroke();

    // 108 pada ticks
    for (let i = 0; i < 108; i++) {
      const a = (i / 108) * Math.PI * 2 - Math.PI / 2;
      const major = i % 9 === 0;
      const r1 = rad * (major ? 0.94 : 0.99);
      const r2 = rad * 1.04;
      ctx.strokeStyle = major ? "rgba(255, 213, 79, 0.85)" : "rgba(255, 213, 79, 0.25)";
      ctx.lineWidth = major ? 2 : 1;
      ctx.beginPath();
      ctx.moveTo(cx + Math.cos(a) * r1, cy + Math.sin(a) * r1);
      ctx.lineTo(cx + Math.cos(a) * r2, cy + Math.sin(a) * r2);
      ctx.stroke();
    }

    // 12 Rashi labels
    ctx.font = `700 ${Math.max(9, Math.round(rad * 0.085))}px sans-serif`;
    ctx.textAlign = "center";
    ctx.textBaseline = "middle";
    for (let i = 0; i < 12; i++) {
      const a = ((i + 0.5) / 12) * Math.PI * 2 - Math.PI / 2;
      ctx.fillStyle = "rgba(255, 232, 165, 0.92)";
      ctx.fillText(RASHI_SHORT[i], cx + Math.cos(a) * (rad * 1.13), cy + Math.sin(a) * (rad * 1.13));
    }

    // Inner orbit rings + 10 glowing bodies
    ORBIT_BODIES.forEach((b) => {
      const r = rad * b.rFrac;
      ctx.strokeStyle = "rgba(255, 255, 255, 0.08)";
      ctx.lineWidth = 1;
      ctx.beginPath();
      ctx.arc(cx, cy, r, 0, Math.PI * 2);
      ctx.stroke();

      const deg = b.startDeg + b.turns * 360 * (t * 0.14 + p * 0.6);
      const a = (deg * Math.PI) / 180;
      const bx = cx + Math.cos(a) * r;
      const by = cy + Math.sin(a) * r;

      // Glowing trail arc
      ctx.strokeStyle = b.color + "55";
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.arc(cx, cy, r, a - (b.turns >= 0 ? 0.55 : -0.55), a, b.turns < 0);
      ctx.stroke();

      // Body orb
      const g = ctx.createRadialGradient(bx, by, 1, bx, by, 13);
      g.addColorStop(0, b.color);
      g.addColorStop(1, "rgba(0,0,0,0)");
      ctx.fillStyle = g;
      ctx.beginPath();
      ctx.arc(bx, by, 13, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = b.color;
      ctx.beginPath();
      ctx.arc(bx, by, 5.5, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = "#160C08";
      ctx.font = "900 7px sans-serif";
      ctx.fillText(b.code, bx, by + 0.5);
    });

    // Golden Core
    const cg = ctx.createRadialGradient(cx, cy, 2, cx, cy, rad * 0.19);
    cg.addColorStop(0, "#FFF3C4");
    cg.addColorStop(0.5, "#FFB300");
    cg.addColorStop(1, "rgba(255,179,0,0)");
    ctx.fillStyle = cg;
    ctx.beginPath();
    ctx.arc(cx, cy, rad * 0.19, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = "#2B1810";
    ctx.font = `900 ${Math.max(10, Math.round(rad * 0.11))}px sans-serif`;
    ctx.fillText("108", cx, cy);

    // Right-side Scientific Callout Panel
    const rx = w * 0.62;
    const rw = w * 0.34;
    ctx.fillStyle = "rgba(255, 255, 255, 0.06)";
    ctx.strokeStyle = "rgba(255, 213, 79, 0.45)";
    ctx.lineWidth = 1.5;
    roundRect(ctx, rx, h * 0.22, rw, h * 0.56, 14);
    ctx.fill();
    ctx.stroke();

    ctx.textAlign = "left";
    ctx.fillStyle = "#FFD54F";
    ctx.font = `900 ${Math.max(12, Math.round(h * 0.048))}px sans-serif`;
    ctx.fillText("12 × 9 = 108", rx + 14, h * 0.31);
    ctx.fillStyle = "#FFFFFF";
    ctx.font = `600 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`;
    ctx.fillText("12 Rashis (Signs)", rx + 14, h * 0.40);
    ctx.fillText("27 Nakshatras (Stars)", rx + 14, h * 0.47);
    ctx.fillText("108 Padas (Homes)", rx + 14, h * 0.54);
    ctx.fillStyle = "#4DD0E1";
    ctx.font = `800 ${Math.max(10, Math.round(h * 0.035))}px sans-serif`;
    ctx.fillText("Active Body: Step " + ((Math.floor(t * 9) % 108) + 1), rx + 14, h * 0.67);
    ctx.restore();
  }

  function drawScene2(ctx, w, h, p, t) {
    // Left: Concentric Lagna / Moon / Sun Clocks
    const cx = w * 0.29;
    const cy = h * 0.52;
    const maxR = Math.min(w * 0.24, h * 0.38);

    const clocks = [
      { label: "Lagna · 800s = 1 Day", r: maxR, color: "#4DD0E1", speed: 1.6 },
      { label: "Moon · 400m = 1 Month", r: maxR * 0.72, color: "#FFD54F", speed: 0.75 },
      { label: "Sun · 80h = 1 Year", r: maxR * 0.46, color: "#FF7043", speed: 0.32 }
    ];

    clocks.forEach((c) => {
      ctx.strokeStyle = c.color + "33";
      ctx.lineWidth = 8;
      ctx.beginPath();
      ctx.arc(cx, cy, c.r, 0, Math.PI * 2);
      ctx.stroke();

      const start = -Math.PI / 2;
      const end = start + ((t * c.speed) % 1) * Math.PI * 2;
      ctx.strokeStyle = c.color;
      ctx.lineWidth = 8;
      ctx.lineCap = "round";
      ctx.beginPath();
      ctx.arc(cx, cy, c.r, start, end);
      ctx.stroke();

      const hx = cx + Math.cos(end) * c.r;
      const hy = cy + Math.sin(end) * c.r;
      ctx.fillStyle = "#FFF";
      ctx.beginPath();
      ctx.arc(hx, hy, 5, 0, Math.PI * 2);
      ctx.fill();
    });

    ctx.textAlign = "center";
    ctx.fillStyle = "#FFD54F";
    ctx.font = `900 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`;
    ctx.fillText("108", cx, cy + 4);

    // Legend under clocks
    const legendY = cy + maxR + 18;
    ctx.font = `700 ${Math.max(9, Math.round(h * 0.029))}px sans-serif`;
    ctx.fillStyle = "#4DD0E1";
    ctx.fillText("Lagna 800s/part", cx, legendY);
    ctx.fillStyle = "#FFD54F";
    ctx.fillText("Moon 400m · Sun 80h", cx, legendY + 15);

    // Right: Tenant <-> Landlord Friendly vs Hostile Cards
    const rx = w * 0.56;
    const rw = w * 0.40;
    const pulse = 0.65 + 0.35 * Math.sin(t * 3.5);

    // Friendly Card
    ctx.fillStyle = "rgba(27, 138, 78, 0.24)";
    ctx.strokeStyle = `rgba(76, 175, 80, ${0.55 + 0.4 * pulse})`;
    ctx.lineWidth = 2;
    roundRect(ctx, rx, h * 0.20, rw, h * 0.26, 14);
    ctx.fill();
    ctx.stroke();
    ctx.textAlign = "left";
    ctx.fillStyle = "#A5D6A7";
    ctx.font = `900 ${Math.max(11, Math.round(h * 0.042))}px sans-serif`;
    ctx.fillText("✓ FRIENDLY TENANT ↔ LANDLORD", rx + 12, h * 0.29);
    ctx.fillStyle = "#FFFFFF";
    ctx.font = `600 ${Math.max(10, Math.round(h * 0.034))}px sans-serif`;
    ctx.fillText("Smooth growth, harmony & blessings", rx + 12, h * 0.38);

    // Hostile Card
    ctx.fillStyle = "rgba(198, 40, 40, 0.24)";
    ctx.strokeStyle = `rgba(255, 82, 82, ${0.55 + 0.4 * (1 - pulse)})`;
    ctx.lineWidth = 2;
    roundRect(ctx, rx, h * 0.54, rw, h * 0.26, 14);
    ctx.fill();
    ctx.stroke();
    ctx.fillStyle = "#FFAB91";
    ctx.font = `900 ${Math.max(11, Math.round(h * 0.042))}px sans-serif`;
    ctx.fillText("⚠ HOSTILE TENANT ↔ LANDLORD", rx + 12, h * 0.63);
    ctx.fillStyle = "#FFFFFF";
    ctx.font = `600 ${Math.max(10, Math.round(h * 0.034))}px sans-serif`;
    ctx.fillText("Delays, stress, leaks & struggles", rx + 12, h * 0.72);
  }

  function drawScene3(ctx, w, h, p, t) {
    // Left: 12x9 = 108 cosmic cells transforming red -> green/gold!
    const cols = 12, rows = 9;
    const gx = w * 0.05, gy = h * 0.17;
    const gw = w * 0.52, gh = h * 0.68;
    const cw = gw / cols, ch = gh / rows;
    const wave = (Math.min(1, p * 1.25)) * (cols + rows);

    for (let r = 0; r < rows; r++) {
      for (let c = 0; c < cols; c++) {
        const idx = r * cols + c;
        const healed = (c + r) < wave || Math.sin(t * 2 + idx * 0.4) > 0.7;
        const isGold = healed && (idx % 7 === 0);
        ctx.fillStyle = isGold ? "#FFD54F" : (healed ? "#2E7D32" : "#B71C1C");
        roundRect(ctx, gx + c * cw + 2, gy + r * ch + 2, cw - 4, ch - 4, 4);
        ctx.fill();
      }
    }

    // Center Triangle beam sweeping over grid
    const tx = w * 0.76, ty = h * 0.40;
    const triR = Math.min(w * 0.11, h * 0.18);
    const glow = ctx.createRadialGradient(tx, ty, 6, tx, ty, triR * 2.1);
    glow.addColorStop(0, "rgba(255, 213, 79, 0.72)");
    glow.addColorStop(0.5, "rgba(255, 179, 0, 0.25)");
    glow.addColorStop(1, "rgba(255, 179, 0, 0)");
    ctx.fillStyle = glow;
    ctx.beginPath();
    ctx.arc(tx, ty, triR * 2.1, 0, Math.PI * 2);
    ctx.fill();

    // Sweeping energy rays
    for (let i = 0; i < 4; i++) {
      const targetY = gy + ((i + 0.5) / 4) * gh;
      ctx.strokeStyle = `rgba(255, 213, 79, ${(0.25 + 0.35 * Math.sin(t * 4 + i)).toFixed(2)})`;
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(tx - triR * 0.7, ty);
      ctx.lineTo(gx + gw, targetY);
      ctx.stroke();
    }

    // Glowing Triangle of Life
    ctx.strokeStyle = "#FFD54F";
    ctx.lineWidth = 3.5;
    ctx.fillStyle = "rgba(92, 53, 34, 0.9)";
    ctx.beginPath();
    ctx.moveTo(tx, ty - triR);
    ctx.lineTo(tx - triR * 0.95, ty + triR * 0.75);
    ctx.lineTo(tx + triR * 0.95, ty + triR * 0.75);
    ctx.closePath();
    ctx.fill();
    ctx.stroke();

    ctx.textAlign = "center";
    ctx.fillStyle = "#FFD54F";
    ctx.font = `900 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`;
    ctx.fillText("△E", tx, ty + 6);

    // 3 remedy pills
    const pills = ["9 Planets & 12 Rashis", "108 Scientific Jaap", "Havan · Metals · Vastu"];
    pills.forEach((lbl, i) => {
      const py = h * (0.64 + i * 0.09);
      ctx.fillStyle = "rgba(27, 138, 78, 0.30)";
      ctx.strokeStyle = "#4CAF50";
      ctx.lineWidth = 1.4;
      roundRect(ctx, w * 0.61, py, w * 0.34, h * 0.072, 10);
      ctx.fill();
      ctx.stroke();
      ctx.fillStyle = "#FFF";
      ctx.font = `800 ${Math.max(9, Math.round(h * 0.030))}px sans-serif`;
      ctx.fillText("✓ " + lbl, w * 0.78, py + h * 0.044);
    });
  }

  function drawScene4(ctx, w, h, p, t) {
    // GOD Satellite (top-left) -> Astrolab Tower (center) -> Family Home (right)
    const sx = w * 0.16, sy = h * 0.24;
    const tx = w * 0.50, ty = h * 0.64;
    const hx = w * 0.83, hy = h * 0.64;

    // Animated signal wave Sat -> Tower
    for (let i = 0; i < 6; i++) {
      const frac = ((t * 0.55 + i / 6) % 1);
      const px = sx + (tx - sx) * frac;
      const py = sy + (ty - 60 - sy) * frac;
      ctx.fillStyle = `rgba(255, 213, 79, ${(1 - frac * 0.5).toFixed(2)})`;
      ctx.beginPath();
      ctx.arc(px, py, 4.5 + Math.sin(frac * Math.PI) * 3, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.strokeStyle = "rgba(255, 213, 79, 0.32)";
    ctx.lineWidth = 2;
    ctx.setLineDash([6, 6]);
    ctx.beginPath();
    ctx.moveTo(sx, sy);
    ctx.lineTo(tx, ty - 60);
    ctx.stroke();
    ctx.setLineDash([]);

    // Animated wave arcs Tower -> Home
    for (let i = 0; i < 4; i++) {
      const frac = ((t * 0.65 + i * 0.25) % 1);
      const px = tx + (hx - tx) * frac;
      const py = ty - 28 + Math.sin(t * 5 + i) * 6;
      ctx.strokeStyle = `rgba(77, 208, 225, ${(1 - frac * 0.6).toFixed(2)})`;
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.arc(px, py, 10 + frac * 18, -0.7, 0.7);
      ctx.stroke();
    }

    // Satellite Body
    const sg = ctx.createRadialGradient(sx, sy, 4, sx, sy, 42);
    sg.addColorStop(0, "rgba(255,213,79,0.7)");
    sg.addColorStop(1, "rgba(255,213,79,0)");
    ctx.fillStyle = sg;
    ctx.beginPath(); ctx.arc(sx, sy, 42, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#FFD54F";
    ctx.fillRect(sx - 28, sy - 6, 18, 12);
    ctx.fillRect(sx + 10, sy - 6, 18, 12);
    ctx.fillStyle = "#FFFFFF";
    roundRect(ctx, sx - 10, sy - 10, 20, 20, 4); ctx.fill();
    ctx.textAlign = "center";
    ctx.fillStyle = "#FFD54F";
    ctx.font = `900 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`;
    ctx.fillText("GOD'S HELPING SATELLITE", sx + 10, sy + 32);

    // Astrolab Tower
    ctx.strokeStyle = "#FFD54F";
    ctx.lineWidth = 3;
    ctx.beginPath();
    ctx.moveTo(tx, ty - 62);
    ctx.lineTo(tx - 24, ty + 32);
    ctx.lineTo(tx + 24, ty + 32);
    ctx.closePath();
    ctx.stroke();
    ctx.fillStyle = "#4DD0E1";
    const pulseR = 6 + 3 * Math.sin(t * 6);
    ctx.beginPath(); ctx.arc(tx, ty - 66, pulseR, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#FFD54F";
    ctx.font = `900 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`;
    ctx.fillText("ASTROLAB△E TOWER", tx, ty + 52);

    // Lit Happy Family Home
    const hg = ctx.createRadialGradient(hx, hy, 8, hx, hy, 56);
    hg.addColorStop(0, "rgba(76, 175, 80, 0.55)");
    hg.addColorStop(1, "rgba(76, 175, 80, 0)");
    ctx.fillStyle = hg;
    ctx.beginPath(); ctx.arc(hx, hy, 56, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#5C3522";
    ctx.fillRect(hx - 28, hy - 10, 56, 40);
    ctx.fillStyle = "#D97706";
    ctx.beginPath();
    ctx.moveTo(hx - 36, hy - 10);
    ctx.lineTo(hx, hy - 42);
    ctx.lineTo(hx + 36, hy - 10);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = "#FFE082";
    ctx.fillRect(hx - 18, hy + 2, 12, 12);
    ctx.fillRect(hx + 6, hy + 2, 12, 12);
    ctx.fillStyle = "#A5D6A7";
    ctx.font = `900 ${Math.max(10, Math.round(h * 0.036))}px sans-serif`;
    ctx.fillText("YOUR HAPPY HOME", hx, hy + 52);
  }

  function drawScene5(ctx, w, h, p, t) {
    ctx.textAlign = "center";
    ctx.fillStyle = "#FFD54F";
    ctx.font = `900 ${Math.max(13, Math.round(h * 0.052))}px sans-serif`;
    ctx.fillText("5 OFFICIAL SOLUTION PACKAGES", w * 0.5, h * 0.19);
    ctx.fillStyle = "rgba(255,255,255,0.85)";
    ctx.font = `600 ${Math.max(10, Math.round(h * 0.034))}px sans-serif`;
    ctx.fillText("Astrology + Vastu + Daily 108 Naam Jaap · Live Solution Clock", w * 0.5, h * 0.27);

    const gap = w * 0.022;
    const padX = w * 0.04;
    const cardW = (w - padX * 2 - gap * 4) / 5;
    const baseY = h * 0.36;
    const cardH = h * 0.44;

    OFFICIAL_PKGS.forEach((pkg, i) => {
      const enter = Math.min(1, Math.max(0, (p * 2.2) - i * 0.14));
      const bounce = Math.sin(t * 2.6 + i * 0.9) * 3;
      const x = padX + i * (cardW + gap);
      const y = baseY + (1 - enter) * 34 + bounce;

      ctx.save();
      ctx.globalAlpha = 0.25 + enter * 0.75;
      ctx.fillStyle = "rgba(255,255,255,0.09)";
      ctx.strokeStyle = pkg.color;
      ctx.lineWidth = i === 2 ? 3 : 1.8;
      roundRect(ctx, x, y, cardW, cardH, 14);
      ctx.fill();
      ctx.stroke();

      ctx.fillStyle = pkg.color;
      ctx.font = `900 ${Math.max(9, Math.round(cardW * 0.12))}px sans-serif`;
      ctx.fillText(pkg.name.toUpperCase(), x + cardW / 2, y + cardH * 0.24);

      ctx.fillStyle = "#FFFFFF";
      ctx.font = `900 ${Math.max(12, Math.round(cardW * 0.20))}px sans-serif`;
      ctx.fillText(pkg.price, x + cardW / 2, y + cardH * 0.52);

      ctx.fillStyle = "#FFE082";
      ctx.font = `700 ${Math.max(9, Math.round(cardW * 0.115))}px sans-serif`;
      ctx.fillText(pkg.days + " Clock", x + cardW / 2, y + cardH * 0.74);

      ctx.fillStyle = "rgba(255,255,255,0.75)";
      ctx.font = `600 ${Math.max(8, Math.round(cardW * 0.095))}px sans-serif`;
      ctx.fillText("Full PDFs", x + cardW / 2, y + cardH * 0.88);
      ctx.restore();
    });
  }

  function roundRect(ctx, x, y, w, h, r) {
    ctx.beginPath();
    ctx.moveTo(x + r, y);
    ctx.arcTo(x + w, y, x + w, y + h, r);
    ctx.arcTo(x + w, y + h, x, y + h, r);
    ctx.arcTo(x, y + h, x, y, r);
    ctx.arcTo(x, y, x + w, y, r);
    ctx.closePath();
  }

  function playChime() {
    try {
      const AC = global.AudioContext || global.webkitAudioContext;
      if (!AC) return;
      const ctx = new AC();
      [523.25, 659.25, 783.99].forEach((freq, i) => {
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        osc.type = "sine";
        osc.frequency.value = freq;
        const start = ctx.currentTime + i * 0.09;
        gain.gain.setValueAtTime(0.001, start);
        gain.gain.exponentialRampToValueAtTime(0.055, start + 0.04);
        gain.gain.exponentialRampToValueAtTime(0.0001, start + 0.65);
        osc.connect(gain);
        gain.connect(ctx.destination);
        osc.start(start);
        osc.stop(start + 0.7);
      });
    } catch (e) { /* audio blocked gracefully */ }
  }

  function mountPresentationPlayer(containerId, opts) {
    const root = typeof containerId === "string" ? document.getElementById(containerId) : containerId;
    if (!root) return null;
    opts = opts || {};

    let lang = opts.defaultLang || "hi";
    let sceneIdx = 0;
    let isPlaying = false;
    let voiceOn = true;
    let sceneStartTs = performance.now();
    let elapsedInScene = 0;
    let rafId = null;

    root.innerHTML = `
      <div class="apv-shell">
        <div class="apv-top">
          <div>
            <span class="apv-pill">Astrolab△E · 60fps Animated Presentation</span>
            <div class="apv-badge" id="${root.id}_badge"></div>
          </div>
          <select class="apv-lang" id="${root.id}_lang" aria-label="Presentation language"></select>
        </div>
        <div class="apv-canvas-wrap">
          <canvas id="${root.id}_canvas" width="900" height="420"></canvas>
        </div>
        <div class="apv-progress-track" id="${root.id}_track" title="Click to jump">
          <div class="apv-progress-fill" id="${root.id}_fill"></div>
        </div>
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
        <div class="apv-status" id="${root.id}_status">Ready — Press Play for 60fps animation, chime &amp; full narration.</div>
      </div>
    `;

    // Inject scoped styles once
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
    const canvas = q("canvas");
    const ctx = canvas.getContext("2d");

    const langSel = q("lang");
    Object.values(LANG_PACKS).forEach((p) => {
      const opt = document.createElement("option");
      opt.value = p.code;
      opt.textContent = p.label;
      if (p.code === lang) opt.selected = true;
      langSel.appendChild(opt);
    });

    function getPack() { return LANG_PACKS[lang] || LANG_PACKS.en; }
    function getScene() { return getPack().scenes[sceneIdx]; }

    function stopSpeech() {
      try { if (global.speechSynthesis) global.speechSynthesis.cancel(); } catch (e) {}
    }

    function speakCurrent() {
      if (!voiceOn || !global.speechSynthesis) return;
      stopSpeech();
      const s = getScene();
      const text = [s.title, s.subtitle, ...(s.bullets || []), s.footer || ""].filter(Boolean).join(". ");
      try {
        const u = new SpeechSynthesisUtterance(text);
        u.lang = getPack().ttsLang;
        u.rate = 0.96;
        u.onstart = () => { q("status").textContent = `🔊 Narrating Scene ${sceneIdx + 1}/5 (${getPack().label})...`; };
        global.speechSynthesis.speak(u);
      } catch (e) {}
    }

    function syncText() {
      const pack = getPack();
      const s = pack.scenes[sceneIdx];
      q("badge").textContent = s.badge;
      q("title").textContent = s.title;
      q("subtitle").textContent = s.subtitle;
      q("bullets").innerHTML = (s.bullets || []).map((b) => `<li>${b}</li>`).join("");
      q("footer").textContent = s.footer || "";
      q("play").textContent = isPlaying ? `⏸ ${pack.pause}` : `▶ ${pack.play}`;
      q("prev").textContent = `← ${pack.prev}`;
      q("next").textContent = `${pack.next} →`;
      q("replay").textContent = `↻ ${pack.replay}`;
      q("voice").textContent = voiceOn ? `🔊 ${pack.voiceOn}` : `🔇 ${pack.voiceOff}`;

      const dotsEl = q("dots");
      dotsEl.innerHTML = pack.scenes.map((_, i) =>
        `<button type="button" class="apv-dot ${i === sceneIdx ? "active" : ""}" data-s="${i}">S${i + 1}</button>`
      ).join("");
      dotsEl.querySelectorAll("button").forEach((b) => {
        b.onclick = () => goScene(Number(b.dataset.s), isPlaying);
      });
    }

    function goScene(idx, autoSpeak) {
      sceneIdx = ((idx % 5) + 5) % 5;
      elapsedInScene = 0;
      sceneStartTs = performance.now();
      syncText();
      if (isPlaying) playChime();
      if (autoSpeak && isPlaying) speakCurrent();
    }

    function drawFrame(now) {
      const dpr = Math.min(2, global.devicePixelRatio || 1);
      const rect = canvas.getBoundingClientRect();
      const w = Math.max(320, Math.round(rect.width || 900));
      const h = Math.max(180, Math.round(rect.height || 380));
      if (canvas.width !== Math.round(w * dpr) || canvas.height !== Math.round(h * dpr)) {
        canvas.width = Math.round(w * dpr);
        canvas.height = Math.round(h * dpr);
      }
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

      const dur = estimateMs(getScene());
      if (isPlaying) {
        elapsedInScene = now - sceneStartTs;
        if (elapsedInScene >= dur) {
          if (sceneIdx < 4) {
            goScene(sceneIdx + 1, true);
          } else {
            elapsedInScene = dur;
            isPlaying = false;
            syncText();
            q("status").textContent = "✓ Presentation complete — Press Replay to watch again.";
          }
        }
      }
      const p = Math.min(1, Math.max(0, elapsedInScene / dur));
      const t = now * 0.001;

      drawStarfield(ctx, w, h, t);
      if (sceneIdx === 0) drawScene1(ctx, w, h, p, t);
      else if (sceneIdx === 1) drawScene2(ctx, w, h, p, t);
      else if (sceneIdx === 2) drawScene3(ctx, w, h, p, t);
      else if (sceneIdx === 3) drawScene4(ctx, w, h, p, t);
      else drawScene5(ctx, w, h, p, t);

      // Subtle scene corner label
      ctx.fillStyle = "rgba(0,0,0,0.45)";
      roundRect(ctx, 10, 10, 84, 24, 999);
      ctx.fill();
      ctx.textAlign = "center";
      ctx.fillStyle = "#FFD54F";
      ctx.font = "900 11px sans-serif";
      ctx.fillText(`SCENE ${sceneIdx + 1} / 5`, 52, 26);

      q("fill").style.width = `${(p * 100).toFixed(1)}%`;
      rafId = requestAnimationFrame(drawFrame);
    }

    q("play").onclick = () => {
      isPlaying = !isPlaying;
      if (isPlaying) {
        sceneStartTs = performance.now() - elapsedInScene;
        playChime();
        speakCurrent();
      } else {
        stopSpeech();
        q("status").textContent = "Paused.";
      }
      syncText();
    };
    q("prev").onclick = () => goScene(sceneIdx - 1, true);
    q("next").onclick = () => goScene(sceneIdx + 1, true);
    q("replay").onclick = () => { isPlaying = true; goScene(0, true); };
    q("voice").onclick = () => {
      voiceOn = !voiceOn;
      if (!voiceOn) stopSpeech();
      else if (isPlaying) speakCurrent();
      syncText();
    };
    langSel.onchange = (e) => {
      lang = e.target.value;
      syncText();
      if (isPlaying) speakCurrent();
    };
    q("track").onclick = (e) => {
      const r = e.currentTarget.getBoundingClientRect();
      const frac = Math.min(1, Math.max(0, (e.clientX - r.left) / r.width));
      elapsedInScene = frac * estimateMs(getScene());
      sceneStartTs = performance.now() - elapsedInScene;
    };

    syncText();
    rafId = requestAnimationFrame(drawFrame);

    return {
      startAuto() {
        isPlaying = true;
        goScene(0, true);
      },
      stop() {
        isPlaying = false;
        stopSpeech();
        syncText();
      },
      destroy() {
        if (rafId) cancelAnimationFrame(rafId);
        stopSpeech();
      }
    };
  }

  global.AstrolabeVideo = { mountPresentationPlayer, LANG_PACKS };
})(typeof window !== "undefined" ? window : globalThis);
