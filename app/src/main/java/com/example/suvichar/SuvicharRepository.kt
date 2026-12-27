package com.example.suvichar

import java.util.Calendar
import java.util.TimeZone

enum class SuvicharSource(
  val title: String,
  val hindiTitle: String,
  val accentHex: Long,
) {
  GITA("Bhagavad Gita (ISKCON)", "श्रीमद्भगवद्गीता (इस्कॉन)", 0xFFE65100),
  RAMAYANA("Ramayana", "रामायण / रामचरितमानस", 0xFFC62828),
  BIBLE("Bible", "बाइबल", 0xFF3949AB),
  GURU_GRANTH("Guru Granth Sahib", "श्री गुरु ग्रंथ साहिब जी", 0xFFD97706),
  KABIR("Kabir Doha", "कबीर दोहावली", 0xFF5C3522),
  QURAN("Quran", "पवित्र क़ुरआन", 0xFF1B8A4E),
  AFFIRMATION("Positive Affirmation", "दैनिक सकारात्मक संकल्प", 0xFFB83254),
}

data class SuvicharQuote(
  val source: SuvicharSource,
  val reference: String,
  val originalText: String,
  val englishMeaning: String,
  val hindiReflection: String,
)

object SuvicharRepository {

  val ALL_QUOTES: List<SuvicharQuote> = listOf(
    // ===== Bhagavad Gita (ISKCON) =====
    SuvicharQuote(
      source = SuvicharSource.GITA,
      reference = "Bhagavad Gita 2.47 (ISKCON)",
      originalText = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।",
      englishMeaning = "You have a right to perform your prescribed duty, but you are not entitled to the fruits of action. Never consider yourself the cause of results, nor be attached to inaction.",
      hindiReflection = "अपना कर्तव्य निष्काम भाव और पूरी ईमानदारी से करें; परिणाम ईश्वर पर छोड़ दें।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GITA,
      reference = "Bhagavad Gita 6.5 (ISKCON)",
      originalText = "उद्धरेदात्मनात्मानं नात्मानमवसादयेत्।",
      englishMeaning = "One must deliver oneself with the help of one's mind, and not degrade oneself. The mind is the friend of the conditioned soul, and his enemy as well.",
      hindiReflection = "संयमित मन आपका सबसे बड़ा मित्र है—स्वयं को अपने श्रेष्ठ विचारों से ऊपर उठाएँ।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GITA,
      reference = "Bhagavad Gita 9.22 (ISKCON)",
      originalText = "अनन्याश्चिन्तयन्तो मां ये जनाः पर्युपासते। तेषां योगक्षेमं वहाम्यहम्॥",
      englishMeaning = "To those who worship Me with exclusive devotion, meditating on My transcendental form, I carry what they lack and preserve what they have.",
      hindiReflection = "सच्ची भक्ति और निष्ठा से चलने वाले का योग-क्षेम स्वयं भगवान श्रीकृष्ण संभालते हैं।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GITA,
      reference = "Bhagavad Gita 2.14 (ISKCON)",
      originalText = "मात्रास्पर्शास्तु कौन्तेय शीतोष्णसुखदुःखदाः।",
      englishMeaning = "The temporary appearance of happiness and distress is like winter and summer seasons. Learn to tolerate them without being disturbed.",
      hindiReflection = "सुख और दुख मौसम की तरह अस्थायी हैं—धैर्य और समभाव बनाए रखें।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GITA,
      reference = "Bhagavad Gita 18.66 (ISKCON)",
      originalText = "सर्वधर्मान्परित्यज्य मामेकं शरणं व्रज।",
      englishMeaning = "Abandon all varieties of anxiety and simply surrender unto Me. I shall deliver you from all sinful reactions; do not fear.",
      hindiReflection = "भय और चिंता छोड़कर पूर्ण विश्वास से ईश्वर की शरण में रहें।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GITA,
      reference = "Bhagavad Gita 4.7 (ISKCON)",
      originalText = "यदा यदा हि धर्मस्य ग्लानिर्भवति भारत।",
      englishMeaning = "Whenever and wherever there is a decline in righteous living and a rise of unrighteousness, I manifest Myself to protect the good.",
      hindiReflection = "सत्य और धर्म की रक्षा के लिए ईश्वरीय शक्ति सदैव जागृत रहती है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GITA,
      reference = "Bhagavad Gita 6.26 (ISKCON)",
      originalText = "यतो यतो निश्चरति मनश्चञ्चलमस्थिरम्। ततस्ततो नियम्यैतदात्मन्येव वशं नयेत्॥",
      englishMeaning = "From wherever the restless mind wanders, gently bring it back under calm awareness and focus on the Divine within.",
      hindiReflection = "चंचल मन को धैर्य और शांति से वापस अपने श्रेष्ठ लक्ष्य और ईश्वर में लगाएँ।",
    ),

    // ===== Ramayana =====
    SuvicharQuote(
      source = SuvicharSource.RAMAYANA,
      reference = "Ramcharitmanas · Sundarkand",
      originalText = "धीरज धर्म मित्र अरु नारी। आपद काल परिखिअहिं चारी॥",
      englishMeaning = "Patience, righteousness, a true friend, and a life partner are truly tested during times of adversity.",
      hindiReflection = "कठिन समय में धैर्य, धर्म और सच्चे रिश्तों की वास्तविक परख होती है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.RAMAYANA,
      reference = "Ramcharitmanas · Ayodhyakand",
      originalText = "परहित सरिस धर्म नहिं भाई। पर पीड़ा सम नहिं अधमाई॥",
      englishMeaning = "There is no greater righteousness than serving others, and no lower act than causing pain to others.",
      hindiReflection = "दूसरों की भलाई सबसे बड़ा धर्म है और किसी को दुख न देना ही सच्ची मानवता है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.RAMAYANA,
      reference = "Ramcharitmanas · Sundarkand",
      originalText = "जहाँ सुमति तहँ संपति नाना। जहाँ कुमति तहँ बिपति निदाना॥",
      englishMeaning = "Where there is harmony and noble wisdom, abundance naturally dwells; where there is discord, misfortune follows.",
      hindiReflection = "घर और मन में प्रेम व सद्बुद्धि हो तो समृद्धि अपने आप आती है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.RAMAYANA,
      reference = "Ramcharitmanas · Balakand",
      originalText = "होइहि सोइ जो राम रचि राखा। को करि तर्क बढ़ावै साखा॥",
      englishMeaning = "Whatever Lord Rama has ordained shall come to pass; let go of needless worry and embrace peaceful faith.",
      hindiReflection = "व्यर्थ चिंता छोड़ें और ईश्वरीय विधान पर शांति से भरोसा रखें।",
    ),
    SuvicharQuote(
      source = SuvicharSource.RAMAYANA,
      reference = "Ramcharitmanas · Uttarkand",
      originalText = "कलिजुग केवल नाम अधारा। सुमिरि सुमिरि नर उतरहिं पारा॥",
      englishMeaning = "In this modern age, sincere remembrance of the Divine Name is the true anchor that carries every soul safely across life's ocean.",
      hindiReflection = "सच्चे मन से ईश्वर का नाम-स्मरण ही जीवन की हर कठिनाई को पार करने का सबसे बड़ा सहारा है।",
    ),

    // ===== Bible =====
    SuvicharQuote(
      source = SuvicharSource.BIBLE,
      reference = "Philippians 4:13",
      originalText = "I can do all things through Christ who strengthens me.",
      englishMeaning = "With divine grace and inner faith, you possess the quiet resilience to overcome every challenge before you.",
      hindiReflection = "ईश्वर की शक्ति से आप जीवन की हर कठिन चुनौती पार कर सकते हैं।",
    ),
    SuvicharQuote(
      source = SuvicharSource.BIBLE,
      reference = "Proverbs 3:5–6",
      originalText = "Trust in the Lord with all your heart and lean not on your own understanding.",
      englishMeaning = "In all your ways submit to God, and your path will steadily be made straight and clear.",
      hindiReflection = "सच्चे मन से ईश्वर पर भरोसा रखें—आपका मार्ग स्वयं स्पष्ट होगा।",
    ),
    SuvicharQuote(
      source = SuvicharSource.BIBLE,
      reference = "Psalm 23:1",
      originalText = "The Lord is my shepherd; I shall not want.",
      englishMeaning = "When you walk with faith and gratitude, you are guided toward green pastures and quiet peace.",
      hindiReflection = "ईश्वर के मार्गदर्शन में जीवन में कभी सच्ची शांति और सहारे की कमी नहीं होती।",
    ),
    SuvicharQuote(
      source = SuvicharSource.BIBLE,
      reference = "Matthew 5:9",
      originalText = "Blessed are the peacemakers, for they will be called children of God.",
      englishMeaning = "Choosing forgiveness, calm speech, and peace heals relationships and uplifts every room you enter.",
      hindiReflection = "शांति और क्षमा फैलाने वाले ही सच्चे अर्थों में धन्य हैं।",
    ),
    SuvicharQuote(
      source = SuvicharSource.BIBLE,
      reference = "Isaiah 41:10",
      originalText = "Fear not, for I am with you; be not dismayed, for I am your God.",
      englishMeaning = "I will strengthen you, I will help you, and I will uphold you with My righteous right hand.",
      hindiReflection = "डरें नहीं, ईश्वर सदैव आपके साथ हैं—वे आपको बल, सहारा और मार्गदर्शन देंगे।",
    ),

    // ===== Guru Granth Sahib =====
    SuvicharQuote(
      source = SuvicharSource.GURU_GRANTH,
      reference = "Sri Guru Granth Sahib · Ang 1",
      originalText = "ਇਕ ਓਅੰਕਾਰ ਸਤਿ ਨਾਮੁ ਕਰਤਾ ਪੁਰਖੁ ਨਿਰਭਉ ਨਿਰਵੈਰੁ॥",
      englishMeaning = "There is One Creator, Truth is His Name; He is fearless, without enmity, timeless, and full of grace.",
      hindiReflection = "एक ओंकार सबके रक्षक हैं—निर्भय और निर्वैर भाव से जीवन जिएँ।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GURU_GRANTH,
      reference = "Sri Guru Granth Sahib · Ang 62",
      originalText = "ਸਚਹੁ ਓਰੈ ਸਭੁ ਕੋ ਉਪਰਿ ਸਚੁ ਆਚਾਰੁ॥",
      englishMeaning = "Truth is higher than everything; yet higher still is truthful living.",
      hindiReflection = "सत्य सबसे ऊँचा है, पर सत्य को अपने आचरण में उतारना उससे भी महान है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GURU_GRANTH,
      reference = "Sri Guru Granth Sahib · Ang 286",
      originalText = "ਸਰਬ ਰੋਗ ਕਾ ਅਉਖਦੁ ਨਾਮੁ॥",
      englishMeaning = "The Name of the Divine is the healing medicine for all sorrows and restlessness.",
      hindiReflection = "ईश्वर का सिमरन मन की हर अशांति और चिंता की सर्वोत्तम औषधि है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GURU_GRANTH,
      reference = "Sri Guru Granth Sahib · Ang 136",
      originalText = "ਮਿਠਤੁ ਨੀਵੀ ਨਾਨਕਾ ਗੁਣ ਚੰਗਿਆਈਆ ਤਤੁ॥",
      englishMeaning = "Sweetness and humility are the very essence of all virtues and goodness.",
      hindiReflection = "मीठे बोल और विनम्र स्वभाव ही सभी सद्गुणों का सार हैं।",
    ),
    SuvicharQuote(
      source = SuvicharSource.GURU_GRANTH,
      reference = "Sri Guru Granth Sahib · Ang 1349",
      originalText = "ਅਵਲਿ ਅਲਹ ਨੂਰੁ ਉਪਾਇਆ ਕੁਦਰਤਿ ਕੇ ਸਭ ਬੰਦੇ ॥ ਏਕ ਨੂਰ ਤੇ ਸਭੁ ਜਗੁ ਉਪਜਿਆ ਕਉਨ ਭਲੇ ਕੋ ਮੰਦੇ ॥",
      englishMeaning = "First, Allah created the Light; then, by His Creative Power, He made all mortal beings. From the One Light, the entire universe welled up. So who is good, and who is bad?",
      hindiReflection = "हम सभी एक ही ईश्वरीय नूर (प्रकाश) से बने हैं—किसी में भेदभाव न करें, सब में प्रभु का रूप देखें।",
    ),

    // ===== Kabir Doha =====
    SuvicharQuote(
      source = SuvicharSource.KABIR,
      reference = "Sant Kabir Doha",
      originalText = "धीरे धीरे रे मना, धीरे सब कुछ होय। माली सींचे सौ घड़ा, ऋतु आए फल होय॥",
      englishMeaning = "O mind, be patient—everything unfolds in its rightful season. Even a hundred buckets of water cannot ripen fruit before spring.",
      hindiReflection = "धैर्य रखें और निरंतर परिश्रम करते रहें—सही समय आने पर फल अवश्य मिलेगा।",
    ),
    SuvicharQuote(
      source = SuvicharSource.KABIR,
      reference = "Sant Kabir Doha",
      originalText = "ऐसी वाणी बोलिए, मन का आपा खोय। औरन को शीतल करे, आपहुं शीतल होय॥",
      englishMeaning = "Speak words free of ego—gentle speech cools the listener's heart and brings serene peace to your own.",
      hindiReflection = "अहंकार त्याग कर ऐसी मीठी वाणी बोलें जो दूसरों के साथ आपको भी शांत करे।",
    ),
    SuvicharQuote(
      source = SuvicharSource.KABIR,
      reference = "Sant Kabir Doha",
      originalText = "बुरा जो देखन मैं चला, बुरा न मिलिया कोय। जो दिल खोजा आपना, मुझसे बुरा न कोय॥",
      englishMeaning = "When I went searching for faults in others, I found none truly worse than my own reflection when I looked inward.",
      hindiReflection = "दूसरों में दोष ढूँढने के बजाय स्वयं के भीतर सुधार करना ही सच्चा ज्ञान है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.KABIR,
      reference = "Sant Kabir Doha",
      originalText = "दुख में सुमिरन सब करे, सुख में करे न कोय। जो सुख में सुमिरन करे, तो दुख काहे को होय॥",
      englishMeaning = "Everyone remembers God in sorrow, few in joy; if we stay grateful in happy times, sorrow never overwhelms us.",
      hindiReflection = "सुख के समय ईश्वर को याद और धन्यवाद देने से जीवन सदैव सुरक्षित रहता है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.KABIR,
      reference = "Sant Kabir Doha",
      originalText = "साईं इतना दीजिये, जा मे कुटुम समाय। मैं भी भूखा ना रहूँ, साधु न भूखा जाय॥",
      englishMeaning = "O Lord, grant me enough to care for my family, stay nourished, and never turn a needy soul away empty-handed.",
      hindiReflection = "ईश्वर से संतोष, ईमानदार आजीविका और दूसरों की सहायता करने की सामर्थ्य माँगें।",
    ),

    // ===== Quran =====
    SuvicharQuote(
      source = SuvicharSource.QURAN,
      reference = "Surah Ash-Sharh 94:5–6",
      originalText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
      englishMeaning = "For indeed, with every hardship comes ease. Truly, with hardship there is ease.",
      hindiReflection = "हर मुश्किल के साथ आसानी जुड़ी हुई है—हिम्मत और सब्र बनाए रखें।",
    ),
    SuvicharQuote(
      source = SuvicharSource.QURAN,
      reference = "Surah Al-Baqarah 2:286",
      originalText = "لَا يُكَلِّفُ اللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
      englishMeaning = "God does not burden any soul beyond what it has the strength to bear.",
      hindiReflection = "ईश्वर किसी को उसकी क्षमता से अधिक बोझ कभी नहीं देते—आपमें पूरी शक्ति है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.QURAN,
      reference = "Surah Ar-Ra'd 13:28",
      originalText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
      englishMeaning = "Verily, in the remembrance of God do hearts find true peace and rest.",
      hindiReflection = "ईश्वर के स्मरण से ही व्याकुल हृदय को सच्ची शांति प्राप्त होती है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.QURAN,
      reference = "Surah Ibrahim 14:7",
      originalText = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
      englishMeaning = "If you are grateful, I will surely increase My blessings for you.",
      hindiReflection = "कृतज्ञता और शुक्रगुज़ारी आपके जीवन की बरकत को कई गुना बढ़ा देती है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.QURAN,
      reference = "Surah At-Talaq 65:3",
      originalText = "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ",
      englishMeaning = "And whoever puts complete trust in God, then He alone is sufficient for them.",
      hindiReflection = "जो सच्चे दिल से ईश्वर पर भरोसा रखता है, उसके लिए ईश्वर ही पर्याप्त सहारा बन जाते हैं।",
    ),

    // ===== Daily Positive Affirmations =====
    SuvicharQuote(
      source = SuvicharSource.AFFIRMATION,
      reference = "Morning Peace & Strength",
      originalText = "I am calm, protected, and aligned with abundance, wisdom, and divine timing.",
      englishMeaning = "Today I release worry, honor my effort, and trust that every step is guiding me toward peace, growth, and lasting success.",
      hindiReflection = "मैं शांत, सुरक्षित और सकारात्मक ऊर्जा से भरपूर हूँ। मेरे जीवन में सुख, समृद्धि और सही अवसर आ रहे हैं।",
    ),
    SuvicharQuote(
      source = SuvicharSource.AFFIRMATION,
      reference = "Confidence & Clarity",
      originalText = "Every challenge I face makes me wiser, stronger, and closer to my highest purpose.",
      englishMeaning = "I choose clarity over fear, kindness over tension, and disciplined action over doubt.",
      hindiReflection = "हर चुनौती मुझे अधिक समझदार और मजबूत बनाती है। मैं आत्मविश्वास और धैर्य से आगे बढ़ता/बढ़ती हूँ।",
    ),
    SuvicharQuote(
      source = SuvicharSource.AFFIRMATION,
      reference = "Gratitude & Healing",
      originalText = "My mind is peaceful, my body is renewing, and my relationships flourish in mutual respect.",
      englishMeaning = "I forgive yesterday, bless today, and welcome tomorrow with an open, grateful heart.",
      hindiReflection = "मेरा मन शांत है, स्वास्थ्य उत्तम हो रहा है और मेरे सभी संबंध प्रेम व सम्मान से खिल रहे हैं।",
    ),
    SuvicharQuote(
      source = SuvicharSource.AFFIRMATION,
      reference = "Dharma & Prosperity",
      originalText = "Honest effort, pure intentions, and joyful gratitude attract steady prosperity into my life.",
      englishMeaning = "I serve with excellence, speak with warmth, and receive life's blessings with humility.",
      hindiReflection = "ईमानदार मेहनत, शुद्ध नीयत और आभार से मेरे जीवन में स्थायी धन और सफलता आती है।",
    ),
    SuvicharQuote(
      source = SuvicharSource.AFFIRMATION,
      reference = "Protection & New Beginnings",
      originalText = "Divine grace lights every step ahead of me, turning obstacles into quiet stepping stones.",
      englishMeaning = "I welcome today with courage, steady faith, and an open heart ready for unexpected blessings.",
      hindiReflection = "ईश्वर की कृपा मेरे हर कदम को रोशन कर रही है और आज का दिन मेरे लिए शुभ अवसर ला रहा है।",
    ),
  )

  fun quotesFor(source: SuvicharSource): List<SuvicharQuote> =
    ALL_QUOTES.filter { it.source == source }

  /**
   * Computes a monotonic local calendar day index so quotes automatically
   * advance to the next set every day at local midnight (no year-end jump).
   */
  fun currentEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
    val tz = TimeZone.getDefault()
    val offsetMillis = tz.getOffset(nowMillis).toLong()
    return (nowMillis + offsetMillis) / 86_400_000L
  }

  /**
   * Milliseconds remaining until the next local midnight for live auto-change.
   */
  fun millisUntilNextMidnight(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply {
      timeInMillis = nowMillis
      add(Calendar.DAY_OF_YEAR, 1)
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 1)
      set(Calendar.MILLISECOND, 0)
    }
    return (cal.timeInMillis - nowMillis).coerceAtLeast(1_000L)
  }

  fun dailyQuotesBySource(dayIndex: Long = currentEpochDay()): List<SuvicharQuote> =
    SuvicharSource.entries.map { src ->
      val list = quotesFor(src)
      val safeIdx = ((dayIndex % list.size) + list.size).toInt() % list.size
      list[safeIdx]
    }
}
