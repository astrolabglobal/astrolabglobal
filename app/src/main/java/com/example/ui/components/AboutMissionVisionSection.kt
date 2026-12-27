package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 4 bilingual homepage bottom cards: About Us, Message (with Astrolab△E logo), Vision, and Mission.
 * Reverted to match the homepage vivid dark-bright card base with white body text
 * and crisp white-base red heading box (RedOnWhiteHeadingBox).
 */
@Composable
fun AboutMissionVisionSection(
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("about_mission_vision_section"),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. About Us
    BrandStatementCard(
      testTag = "home_about_us_card",
      icon = Icons.Default.Person,
      titleEn = "About Us",
      titleHi = "हमारे बारे में",
      cardBg = VividDarkRedStyle.DeepIndigo,
      bodyEn = "Dr. Bhuvnesh Gupta (Gold Medalist in Astro and Vastu Sciences) has more than 15 years of experience in Astro and Vastu Sciences. He is forward-looking to adopt the latest tech world so everyone can be benefited from his experience.",
      bodyHi = "डॉ. भुवनेश गुप्ता (ज्योतिष एवं वास्तु विज्ञान में स्वर्ण पदक विजेता) को ज्योतिष और वास्तु विज्ञान का 15 वर्षों से अधिक का अनुभव है। वे आधुनिक तकनीक को अपनाने में सदैव अग्रणी रहते हैं ताकि हर कोई उनके अनुभव से लाभान्वित हो सके।",
    )

    // 2. Message (with Astrolab△E Logo)
    BrandStatementCard(
      testTag = "home_message_card",
      icon = Icons.Default.Message,
      titleEn = "Message",
      titleHi = "संदेश",
      cardBg = VividDarkRedStyle.DeepCrimson,
      bodyEn = "Astro, Vastu and other occult sciences are very wide, and you can't say that I am master of all departments. For example, in the allopathic medicine world, there is a gastrointestinal department, cardiology department, ENT department, etc. You can't master all — you have to master one.\n\n" +
        "With my experience, I found that adopting the remedial part deserves deeper research because in predictive astrology, for example, you tell a client that your 18-year Rahu Dasha has started now, or your 7.5-year Shani Sade Sati, you are Manglik, you were born in Gandmool, etc. — and that you will face problems in the next 18 years of Rahu Dasha.\n\n" +
        "Here I am quoting my own case. My Rahu Dasha started at the age of 19 years for the next 18 years. At that time I was a non-believer in astrology and occult sciences, yet those were very important years of my life. I tried very hard to succeed in that phase — at one point I had 100 employees under me, and suddenly my business collapsed and everything was gone. Now I became an employee of someone. This happened many times during Rahu Dasha. After many defeats, I sought astro services and discussed my problems with many astrologers. They all gave me the same reason: Rahu Dasha.\n\n" +
        "In my last year of Rahu Dasha, all astrologers suggested I only concentrate on food for living. After heavy losses in the share market, everyone was gone. So in the last year of my Rahu Dasha, I worked as an employee. That year I took astro and occult sciences very seriously, self-studied, took professional coaching, and achieved Gold Medals in Vastu and Astro Sciences.\n\n" +
        "When my Jupiter Dasha came, my life dramatically changed in a positive way — from a minus balance (where I was unable to pay even my car installment) to three properties, and name, fame, and success all came in just 2–3 years. But my question to myself was: during Rahu Dasha, why did remedies work less effectively and why did I suffer so much? I then promised myself to research and create a very effective remedial system to serve mankind as widely as possible, so any Dashas, Sade Sati, or Doshas can be removed very effectively. That's why I'm here with Astrolab△E.",
      bodyHi = "ज्योतिष, वास्तु और अन्य गूढ़ विज्ञान अत्यंत व्यापक हैं और कोई भी यह नहीं कह सकता कि वह सभी विभागों का ज्ञाता है। उदाहरण के लिए, एलोपैथिक चिकित्सा जगत में गैस्ट्रोइंटेस्टाइनल, कार्डियोलॉजी, ईएनटी आदि अलग-अलग विभाग होते हैं — आप सभी में महारत हासिल नहीं कर सकते, आपको किसी एक विभाग में विशेषज्ञ बनना पड़ता है।\n\n" +
        "अपने अनुभव से मैंने पाया कि उपचार (उपाय / Remedial) पक्ष पर गहन शोध अधिक आवश्यक है, क्योंकि भविष्यवाणी में अक्सर ग्राहक से कह दिया जाता है कि आपकी 18 वर्ष की राहु दशा शुरू हो गई है, या 7.5 वर्ष की शनि साढ़े साती, आप मांगलिक हैं, या गंडमूल में जन्म है — और अगले 18 वर्ष कठिन रहेंगे।\n\n" +
        "यहाँ मैं अपना स्वयं का अनुभव साझा कर रहा हूँ। 19 वर्ष की आयु में मेरी 18 वर्ष की राहु दशा शुरू हुई। उस समय मैं ज्योतिष और गूढ़ विज्ञानों में विश्वास नहीं करता था, पर वे मेरे जीवन के बहुत महत्वपूर्ण वर्ष थे। मैंने सफलता के लिए बहुत प्रयास किया — मेरे अधीन 100 कर्मचारी थे, और अचानक मेरा व्यवसाय ढह गया और सब कुछ समाप्त हो गया। मुझे किसी के यहाँ नौकरी करनी पड़ी। राहु दशा में ऐसा कई बार हुआ। बार-बार की असफलताओं के बाद मैंने कई ज्योतिषियों से सलाह ली — सभी ने एक ही कारण बताया: राहु दशा।\n\n" +
        "राहु दशा के अंतिम वर्ष में सभी ज्योतिषियों ने कहा कि केवल जीवनयापन के भोजन पर ध्यान दें। शेयर बाजार में भारी नुकसान के बाद सभी साथ छोड़ गए। अंतिम वर्ष मैंने नौकरी की। उसी वर्ष मैंने ज्योतिष और गूढ़ विज्ञानों को गंभीरता से लिया, स्व-अध्ययन और पेशेवर प्रशिक्षण प्राप्त किया और ज्योतिष तथा वास्तु विज्ञान में स्वर्ण पदक हासिल किए।\n\n" +
        "जब मेरी गुरु (Jupiter) दशा आई, तो जीवन चमत्कारिक रूप से सकारात्मक रूप में बदल गया — माइनस बैलेंस (जहाँ कार की किस्त भरना भी कठिन था) से लेकर मात्र 2–3 वर्षों में तीन संपत्तियाँ, नाम, प्रसिद्धि और सफलता सब मिल गई। पर मेरे मन में प्रश्न था कि राहु दशा के दौरान उपाय कम प्रभावी क्यों रहे और मुझे इतना कष्ट क्यों हुआ? तभी मैंने संकल्प लिया कि मानवता की सेवा हेतु अत्यंत प्रभावी उपचार पद्धति पर शोध करूँगा ताकि कोई भी दशा, साढ़े साती या दोष प्रभावी ढंग से दूर किया जा सके। इसीलिए मैं आज Astrolab△E के साथ आपके समक्ष हूँ।",
      showBrandLogo = true,
    )

    // 3. Vision
    BrandStatementCard(
      testTag = "home_vision_card",
      icon = Icons.Default.Visibility,
      titleEn = "Vision",
      titleHi = "दृष्टिकोण",
      cardBg = VividDarkRedStyle.DeepTeal,
      bodyEn = "We are seeing mankind improving dramatically with unique, exclusive, effective life recharge package plans — spreading widely and positively.",
      bodyHi = "हम मानवता को अनोखे, विशेष और अत्यंत प्रभावी 'लाइफ रिचार्ज पैकेज प्लान्स' के माध्यम से तेजी से उन्नति करते हुए तथा सकारात्मक रूप से चारों ओर फैलते हुए देख रहे हैं।",
    )

    // 4. Mission
    BrandStatementCard(
      testTag = "home_mission_card",
      icon = Icons.Default.Flag,
      titleEn = "Mission",
      titleHi = "मिशन",
      cardBg = VividDarkRedStyle.DeepRoyalPurple,
      bodyEn = "We are sons of GOD. He is King and kind and we are HIS princes and princesses — not here for sorrow, poverty, illness, depression, anxiety, and debts. We are here for prosperity, abundance, happiness, spiritual awakening, plenty of money, name, and fame with the help of His grace and light. May God bless you.\n\nOur mission is to make you delighted in all aspects, whether you belong to any religion, caste, color, or background.",
      bodyHi = "हम ईश्वर की संतान हैं। वे राजा और दयालु हैं और हम उनके राजकुमार एवं राजकुमारियाँ हैं — हम यहाँ दुख, दरिद्रता, बीमारी, अवसाद, चिंता और कर्ज के लिए नहीं आए हैं। हम यहाँ उनकी कृपा और प्रकाश से समृद्धि, प्रचुरता, खुशियाँ, आध्यात्मिक जागृति, अपार धन, नाम और प्रसिद्धि के लिए आए हैं। ईश्वर आपको आशीर्वाद दें।\n\nहमारा मिशन आपको हर क्षेत्र में प्रसन्न और समृद्ध बनाना है — चाहे आप किसी भी धर्म, जाति, रंग या पृष्ठभूमि से हों।",
    )
  }
}

@Composable
private fun BrandStatementCard(
  testTag: String,
  icon: ImageVector,
  titleEn: String,
  titleHi: String,
  cardBg: Color,
  bodyEn: String,
  bodyHi: String,
  showBrandLogo: Boolean = false,
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag),
    shape = RoundedCornerShape(20.dp),
    color = cardBg,
    border = BorderStroke(1.6.dp, Color.White.copy(alpha = 0.85f)),
    shadowElevation = 5.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // White-base heading bar with bold red text (matching the homepage card theme)
      RedOnWhiteHeadingBox(
        titleEn = titleEn,
        titleHi = titleHi,
        leadingContent = {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(cardBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = titleEn,
              tint = Color.White,
              modifier = Modifier.size(19.dp),
            )
          }
        },
      )

      if (showBrandLogo) {
        Surface(
          color = Color(0xFF26160E),
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.82f)),
          modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .testTag("message_card_astrolabe_logo"),
        ) {
          AstrolabTriangleBrandMark(
            textColor = Color(0xFFFFF8EE),
            triangleColor = Color(0xFFFF4B45),
            letterInTriangleColor = Color.White,
            sloganColor = Color(0xFFFFD54F),
            wordFontSize = 15.sp,
            triangleSize = 22.dp,
            letterFontSize = 11.sp,
            sloganFontSize = 11.sp,
            uppercaseWord = true,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
          )
        }
      }

      Text(
        text = bodyEn,
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.Medium,
          lineHeight = 20.sp,
        ),
        color = VividDarkRedStyle.BodyWhite,
      )
      HorizontalDivider(color = Color.White.copy(alpha = 0.35f))
      Text(
        text = bodyHi,
        style = MaterialTheme.typography.bodyMedium.copy(
          fontWeight = FontWeight.Normal,
          lineHeight = 21.sp,
        ),
        color = VividDarkRedStyle.BodyWhiteSoft,
      )
    }
  }
}
