export interface VastuCheckItem {
  id: string;
  labelEn: string;
  labelHi: string;
  zone: string;
  guidanceEn: string;
  guidanceHi: string;
}

export const VASTU_CHECKLIST: VastuCheckItem[] = [
  {
    id: 'bed',
    labelEn: 'Bed placement / sleeping head direction',
    labelHi: 'बिस्तर की स्थिति / सोने की दिशा',
    zone: 'SW / S',
    guidanceEn: 'Keep master bed in SW/S; avoid head facing North.',
    guidanceHi: 'मुख्य बिस्तर दक्षिण-पश्चिम में रखें; उत्तर की ओर सिर न रखें।',
  },
  {
    id: 'toilet',
    labelEn: 'Toilet seat in NE / SW / SE / Center defect',
    labelHi: 'उत्तर-पूर्व / दक्षिण-पश्चिम / मध्य में शौचालय दोष',
    zone: 'NE / SW / SE',
    guidanceEn: 'Balance with colour strips (White/Blue N-NE, Yellow SW, Red SE).',
    guidanceHi: 'रंगीन पट्टी (उत्तर-पूर्व सफेद/नीला, SW पीला, SE लाल) से संतुलित करें।',
  },
  {
    id: 'corner_ext',
    labelEn: 'Corner Extended beyond plot rectangle',
    labelHi: 'कोना बढ़ा हुआ है (Corner Extended)',
    zone: '16 Zones',
    guidanceEn: 'Correct imbalance using zonal metal wire/pyramid remedy.',
    guidanceHi: 'दिशा अनुसार धातु तार व पिरामिड से ऊर्जा संतुलन करें।',
  },
  {
    id: 'corner_cut',
    labelEn: 'Corner Cut missing from floor plan',
    labelHi: 'कोना कटा हुआ है (Corner Cut)',
    zone: '16 Zones',
    guidanceEn: 'Restore missing element with mirror, colour or zinc/brass strip.',
    guidanceHi: 'दर्पण, रंग या जिंक/पीतल की पट्टी से कटे कोने को पूर्ण करें।',
  },
  {
    id: 'n_ne_white',
    labelEn: 'White colour balance maintained for N / NE',
    labelHi: 'उत्तर / उत्तर-पूर्व के लिए सफेद रंग संतुलन',
    zone: 'N / NE',
    guidanceEn: 'Avoid red/black paint or heavy clutter in N and NE zones.',
    guidanceHi: 'उत्तर व उत्तर-पूर्व में लाल/काले रंग व भारी सामान से बचें।',
  },
  {
    id: 'entry_gate',
    labelEn: 'Main Entry Gate verified across 32 padas',
    labelHi: '32 पदों के अनुसार मुख्य प्रवेश द्वार जांच',
    zone: '32 Gates',
    guidanceEn: 'Ideal gates: N3-N4, E3-E4, S3-S4, W3-W4.',
    guidanceHi: 'शुभ द्वार: उत्तर 3-4, पूर्व 3-4, दक्षिण 3-4, पश्चिम 3-4।',
  },
];

export interface JaapHandPoint {
  step: number;
  labelEn: string;
  labelHi: string;
  actionEn: string;
  actionHi: string;
}

export const JAAP_HAND_POINTS: JaapHandPoint[] = [
  { step: 1, labelEn: 'Index — Top Phalange', labelHi: 'तर्जनी — ऊपरी पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 2, labelEn: 'Index — Middle', labelHi: 'तर्जनी — मध्य पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 3, labelEn: 'Index — Base', labelHi: 'तर्जनी — निचला पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 4, labelEn: 'Middle — Top', labelHi: 'मध्यमा — ऊपरी पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 5, labelEn: 'Middle — Middle', labelHi: 'मध्यमा — मध्य पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 6, labelEn: 'Middle — Base', labelHi: 'मध्यमा — निचला पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 7, labelEn: 'Ring — Top', labelHi: 'अनामिका — ऊपरी पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 8, labelEn: 'Ring — Middle', labelHi: 'अनामिका — मध्य पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 9, labelEn: 'Ring — Base', labelHi: 'अनामिका — निचला पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 10, labelEn: 'Little — Top', labelHi: 'कनिष्ठा — ऊपरी पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 11, labelEn: 'Little — Middle', labelHi: 'कनिष्ठा — मध्य पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 12, labelEn: 'Little — Base', labelHi: 'कनिष्ठा — निचला पोर', actionEn: 'Same thumb', actionHi: 'उसी हाथ का अंगूठा' },
  { step: 13, labelEn: 'Thumb — Top', labelHi: 'अंगूठा — ऊपरी भाग', actionEn: 'Other hand thumb', actionHi: 'दूसरे हाथ का अंगूठा' },
  { step: 14, labelEn: 'Thumb — Middle', labelHi: 'अंगूठा — मध्य भाग', actionEn: 'Other hand thumb', actionHi: 'दूसरे हाथ का अंगूठा' },
  { step: 15, labelEn: 'Thumb — Base', labelHi: 'अंगूठा — निचला भाग', actionEn: 'Other hand thumb', actionHi: 'दूसरे हाथ का अंगूठा' },
  { step: 16, labelEn: 'Wrist Bracelet Line (1st)', labelHi: 'कलाई प्रथम रेखा (1st)', actionEn: 'Other hand thumb', actionHi: 'दूसरे हाथ का अंगूठा' },
  { step: 17, labelEn: 'Forearm +2 Fingers Up', labelHi: 'कलाई से 2 अंगुल ऊपर', actionEn: 'Other hand thumb', actionHi: 'दूसरे हाथ का अंगूठा' },
  { step: 18, labelEn: 'Forearm +4 Fingers Up', labelHi: 'कलाई से 4 अंगुल ऊपर', actionEn: 'Other hand thumb', actionHi: 'दूसरे हाथ का अंगूठा' },
];

export interface SuvicharItem {
  sourceEn: string;
  sourceHi: string;
  original: string;
  en: string;
  hi: string;
}

export const SUVICHAR_LIST: SuvicharItem[] = [
  {
    sourceEn: 'Guru Granth Sahib Ji',
    sourceHi: 'श्री गुरु ग्रंथ साहिब जी',
    original: 'ਨਾਨਕ ਦੁਖੀਆ ਸਭੁ ਸੰਸਾਰੁ ॥ ਸੋ ਸੁਖੀਆ ਜਿਸੁ ਨਾਮੁ ਅਧਾਰੁ ॥',
    en: 'Nanak: the whole world is troubled; truly peaceful is the one whose anchor is the Divine Name.',
    hi: 'नानक दुखिया सब संसार, सो सुखिया जिस नाम अधार — सच्चा सुख ईश्वर के नाम-स्मरण में है।',
  },
  {
    sourceEn: 'Bhagavad Gita 2.47 (ISKCON)',
    sourceHi: 'श्रीमद्भगवद्गीता 2.47',
    original: 'कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।',
    en: 'Perform your prescribed duty with sincerity; leave the fruits to the Divine.',
    hi: 'अपना कर्तव्य निष्काम भाव और पूरी ईमानदारी से करें; परिणाम ईश्वर पर छोड़ दें।',
  },
  {
    sourceEn: 'Ramcharitmanas · Uttarkand',
    sourceHi: 'रामचरितमानस · उत्तरकांड',
    original: 'कलिजुग केवल नाम अधारा। सुमिरि सुमिरि नर उतरहिं पारा॥',
    en: 'In this age, sincere remembrance of the Divine Name carries every soul across life’s ocean.',
    hi: 'सच्चे मन से ईश्वर का नाम-स्मरण हर कठिनाई को पार करने का सबसे बड़ा सहारा है।',
  },
  {
    sourceEn: 'Kabir Doha',
    sourceHi: 'कबीर दोहावली',
    original: 'दुख में सुमिरन सब करे, सुख में करे न कोय।',
    en: 'Everyone remembers God in sorrow; remember Him in joy and sorrow shall never arrive.',
    hi: 'सुख में भी ईश्वर का स्मरण रखने से जीवन सदैव सुरक्षित व शांत रहता है।',
  },
  {
    sourceEn: 'Positive Affirmation',
    sourceHi: 'दैनिक सकारात्मक संकल्प',
    original: 'He is King and Kind.',
    en: 'I walk with faith, discipline, gratitude, and divine protection today.',
    hi: 'आज मैं विश्वास, अनुशासन, कृतज्ञता और ईश्वरीय सुरक्षा के साथ आगे बढ़ रहा हूँ।',
  },
];

export interface TarotCard {
  nameEn: string;
  nameHi: string;
  uprightEn: string;
  uprightHi: string;
  reversedEn: string;
  reversedHi: string;
}

export const MAJOR_ARCANA: TarotCard[] = [
  { nameEn: 'The Sun', nameHi: 'सूर्य (The Sun)', uprightEn: 'Success, clarity, warmth & joyful breakthrough.', uprightHi: 'सफलता, स्पष्टता, उत्साह और शुभ परिणाम।', reversedEn: 'Temporary delay; keep faith and stay steady.', reversedHi: 'अस्थायी विलंब; धैर्य और विश्वास बनाए रखें।' },
  { nameEn: 'The Star', nameHi: 'तारा (The Star)', uprightEn: 'Healing, hope, renewal & divine guidance.', uprightHi: 'उपचार, नई आशा और ईश्वरीय मार्गदर्शन।', reversedEn: 'Re-centre your energy through quiet Jaap.', reversedHi: 'शांत नाम जाप से अपनी ऊर्जा पुनः केंद्रित करें।' },
  { nameEn: 'Wheel of Fortune', nameHi: 'भाग्य चक्र', uprightEn: 'Positive cycle turning in your favour.', uprightHi: 'सकारात्मक समय चक्र आपके पक्ष में घूम रहा है।', reversedEn: 'Adapt patiently to shifting planetary timing.', reversedHi: 'बदलते ग्रह समय के साथ धैर्य से तालमेल रखें।' },
  { nameEn: 'The Empress', nameHi: 'साम्राज्ञी', uprightEn: 'Abundance, harmony at home & nurturing growth.', uprightHi: 'समृद्धि, घर में सुख-शांति और प्रगति।', reversedEn: 'Give extra care to home Vastu and rest.', reversedHi: 'घर के वास्तु और विश्राम पर विशेष ध्यान दें।' },
  { nameEn: 'Strength', nameHi: 'शक्ति (Strength)', uprightEn: 'Inner courage, gentle control & steady triumph.', uprightHi: 'आंतरिक साहस, संयम और निश्चित विजय।', reversedEn: 'Avoid impatience; soften words and act calmly.', reversedHi: 'अधीरता से बचें और शांत मन से कार्य करें।' },
  { nameEn: 'The Magician', nameHi: 'जादूगर', uprightEn: 'Focus, aligned skills & turning intention to reality.', uprightHi: 'एकाग्रता और संकल्प को वास्तविकता में बदलना।', reversedEn: 'Check details before starting a new venture.', reversedHi: 'नया कार्य शुरू करने से पहले सभी विवरण जाँचें।' },
  { nameEn: 'The Chariot', nameHi: 'रथ (The Chariot)', uprightEn: 'Disciplined momentum & victory over obstacles.', uprightHi: 'अनुशासित गति और बाधाओं पर विजय।', reversedEn: 'Pause and realign your priorities first.', reversedHi: 'रुककर अपनी प्राथमिकताओं को पुनः संतुलित करें।' },
  { nameEn: 'Temperance', nameHi: 'संयम (Temperance)', uprightEn: 'Balance, peaceful remedies & emotional harmony.', uprightHi: 'संतुलन, शांत उपाय और भावनात्मक सामंजस्य।', reversedEn: 'Restore daily routine, sleep & moderation.', reversedHi: 'दैनिक दिनचर्या और संयम को फिर से अपनाएँ।' },
];

export const RASHIS = [
  { num: 1, en: 'Aries', hi: 'मेष', lord: 'Mars' },
  { num: 2, en: 'Taurus', hi: 'वृषभ', lord: 'Venus' },
  { num: 3, en: 'Gemini', hi: 'मिथुन', lord: 'Mercury' },
  { num: 4, en: 'Cancer', hi: 'कर्क', lord: 'Moon' },
  { num: 5, en: 'Leo', hi: 'सिंह', lord: 'Sun' },
  { num: 6, en: 'Virgo', hi: 'कन्या', lord: 'Mercury' },
  { num: 7, en: 'Libra', hi: 'तुला', lord: 'Venus' },
  { num: 8, en: 'Scorpio', hi: 'वृश्चिक', lord: 'Mars' },
  { num: 9, en: 'Sagittarius', hi: 'धनु', lord: 'Jupiter' },
  { num: 10, en: 'Capricorn', hi: 'मकर', lord: 'Saturn' },
  { num: 11, en: 'Aquarius', hi: 'कुंभ', lord: 'Saturn' },
  { num: 12, en: 'Pisces', hi: 'मीन', lord: 'Jupiter' },
];
