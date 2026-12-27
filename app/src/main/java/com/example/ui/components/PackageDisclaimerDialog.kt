package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.SolutionPackage
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer

private data class DisclaimerFactor(
  val titleEn: String,
  val titleHi: String,
  val bodyEn: String,
  val bodyHi: String,
  val isWarning: Boolean = false,
)

private val DISCLAIMER_FACTORS = listOf(
  DisclaimerFactor(
    titleEn = "Environment (Current Market Status)",
    titleHi = "वातावरण (वर्तमान बाजार की स्थिति)",
    bodyEn = "If you are working with outdated products and services, then no better results will you get. For example, you opened a readymade store on that road where customer footfall is very low and already opened readymade stores are not profitable.",
    bodyHi = "यदि आप पुराने (आउटडेटेड) उत्पादों और सेवाओं के साथ काम कर रहे हैं, तो आपको बेहतर परिणाम नहीं मिलेंगे। उदाहरण के लिए, आपने ऐसी सड़क पर रेडीमेड कपड़ों की दुकान खोली है जहाँ ग्राहकों की आवाजाही बहुत कम है और पहले से खुली रेडीमेड दुकानें लाभ में नहीं चल रही हैं।",
    isWarning = true,
  ),
  DisclaimerFactor(
    titleEn = "Scale (Your Current Earning Level)",
    titleHi = "पैमाना / स्तर (आपकी वर्तमान आय व स्थिति)",
    bodyEn = "Suppose you are doing a private job of ₹10,000 per month — these Kundli and Vastu remedies will not make you a crorepati suddenly; you can say that is impossible. Yes, but you can get a better job environment, better relations with your boss and colleagues, some small increment, job satisfaction, or better job options that you can experience with a long-time treatment package.",
    bodyHi = "मान लीजिए आप ₹10,000 प्रति माह की प्राइवेट नौकरी कर रहे हैं — तो ये कुंडली और वास्तु उपाय आपको अचानक करोड़पति नहीं बना देंगे; आप इसे असंभव कह सकते हैं। हाँ, लेकिन लंबे समय के ट्रीटमेंट पैकेज के साथ आप बेहतर कार्य वातावरण, बॉस और सहकर्मियों से अच्छे संबंध, कुछ वेतन वृद्धि (इंक्रीमेंट), नौकरी में संतुष्टि या बेहतर नौकरी के अवसर अवश्य अनुभव कर सकते हैं।",
    isWarning = true,
  ),
)

/**
 * Bilingual (English + Hindi) disclaimer pop-up shown after tapping any of the
 * 5 solution packages and before opening the Google Pay payment dialog.
 */
@Composable
fun PackageDisclaimerDialog(
  selectedPackage: SolutionPackage,
  onAcceptAndContinue: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = true,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, ChampagneGold.copy(alpha = 0.7f)),
      shadowElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 24.dp)
        .testTag("package_disclaimer_dialog"),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Pinned header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(GoldContainer)
            .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(CircleShape)
              .background(ChampagneGold),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Important Disclaimer",
              style = MaterialTheme.typography.titleLarge,
              color = StarlightIvory,
            )
            Text(
              text = "महत्वपूर्ण अस्वीकरण",
              style = MaterialTheme.typography.labelMedium,
              color = ChampagneGold,
              fontWeight = FontWeight.SemiBold,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close disclaimer",
              tint = StarlightMuted,
            )
          }
        }

        HorizontalDivider(color = CelestialOutlineSubtle)

        // Scrollable disclaimer body
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Selected package badge
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = TrineTealContainer,
            border = BorderStroke(1.dp, TrineTeal.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = selectedPackage.title,
                  style = MaterialTheme.typography.labelLarge,
                  color = StarlightIvory,
                )
                if (selectedPackage.titleHindi.isNotBlank()) {
                  Text(
                    text = selectedPackage.titleHindi,
                    style = MaterialTheme.typography.labelSmall,
                    color = TrineTeal,
                  )
                }
              }
              Text(
                text = selectedPackage.priceLabel,
                style = MaterialTheme.typography.titleSmall,
                color = TrineTeal,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          // Honest scientific opening note
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = IndigoElevated,
            border = BorderStroke(1.dp, CelestialOutline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "We are not superstitious or making you like that. We will honestly improve your 9 planets and 12 rashis/bhavas pattern — but remember, I am not God. Yes, with the grace of God, this plan was designed and arrived at to help make decisions. Planets play a very important role in our life: just like sunlight coming from very far away affects our lives deeply, and the Sun in different zodiac signs gives different heat and day lengths, all other planets also impact us like sun rays. It is scientific.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
              HorizontalDivider(color = CelestialOutlineSubtle)
              Text(
                text = "हम अंधविश्वासी नहीं हैं और न ही आपको ऐसा बनाते हैं। हम पूरी ईमानदारी से आपके 9 ग्रहों और 12 राशियों/भावों के पैटर्न को बेहतर करेंगे — लेकिन याद रखें, मैं ईश्वर नहीं हूँ। हाँ, ईश्वर की कृपा से यह योजना बनी है और निर्णय लेने में सहायक है। ग्रह हमारे जीवन में बहुत महत्वपूर्ण भूमिका निभाते हैं: जैसे बहुत दूर से आने वाली सूर्य की किरणें हमारे जीवन को गहराई से प्रभावित करती हैं और अलग-अलग राशियों में सूर्य अलग गर्मी व दिन की लंबाई देता है, वैसे ही सभी अन्य ग्रह भी सूर्य की किरणों की तरह प्रभाव डालते हैं। यह वैज्ञानिक है।",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightIvory,
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "Life's journey depends on many factors:",
              style = MaterialTheme.typography.titleSmall,
              color = ChampagneGold,
            )
            Text(
              text = "जीवन की यात्रा इन मुख्य कारकों पर निर्भर करती है:",
              style = MaterialTheme.typography.labelMedium,
              color = AntiqueBrass,
              fontWeight = FontWeight.SemiBold,
            )
          }

          // Remaining factors (Environment & Scale) without numbering
          for (factor in DISCLAIMER_FACTORS) {
            val cardColor = if (factor.isWarning) SquareCopperContainer else IndigoElevated
            val borderColor = if (factor.isWarning) SquareCopper.copy(alpha = 0.55f) else CelestialOutlineSubtle
            val badgeColor = if (factor.isWarning) SquareCopper else ChampagneGold

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = cardColor,
              border = BorderStroke(1.dp, borderColor),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(26.dp)
                      .clip(CircleShape)
                      .background(badgeColor),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Default.Info,
                      contentDescription = factor.titleEn,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = factor.titleEn,
                      style = MaterialTheme.typography.titleSmall,
                      color = if (factor.isWarning) SquareCopper else StarlightIvory,
                    )
                    Text(
                      text = factor.titleHi,
                      style = MaterialTheme.typography.labelSmall,
                      color = if (factor.isWarning) SquareCopper else ChampagneGold,
                      fontWeight = FontWeight.SemiBold,
                    )
                  }
                }
                Text(
                  text = factor.bodyEn,
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightMuted,
                )
                Text(
                  text = factor.bodyHi,
                  style = MaterialTheme.typography.bodySmall,
                  color = StarlightIvory,
                )
              }
            }
          }

          // NOTE (Environment & Scale) — moved from Front Page to replace the old 5th-point warning box
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = GoldContainer,
            border = BorderStroke(1.5.dp, AntiqueBrass),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("disclaimer_environment_scale_note"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Default.Info,
                  contentDescription = "Important note",
                  tint = AntiqueBrass,
                  modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "NOTE (Environment & Scale)",
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightIvory,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "महत्वपूर्ण नोट (वातावरण और पैमाना)",
                    style = MaterialTheme.typography.labelSmall,
                    color = ChampagneGold,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
              Text(
                text = "If you are facing Environment and Scale problems, you will get small results with a long treatment package. You can say: if you are falling step by step, you will stop falling — and step by step, you will start rising.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightIvory,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text = "यदि आप वातावरण (Environment) और पैमाने/स्तर (Scale) की समस्या का सामना कर रहे हैं, तो लंबे समय के ट्रीटमेंट पैकेज से आपको छोटे-छोटे परंतु ठोस परिणाम मिलेंगे। सरल शब्दों में: यदि आप कदम-दर-कदम नीचे गिर रहे थे, तो पहले आपका गिरना रुकेगा — और फिर कदम-दर-कदम आप ऊपर उठना (प्रगति करना) शुरू करेंगे।",
                style = MaterialTheme.typography.bodySmall,
                color = ChampagneGold,
              )
            }
          }

          // No-Guarantee & Non-Refundable Notice
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = SquareCopperContainer,
            border = BorderStroke(1.2.dp, SquareCopper.copy(alpha = 0.65f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("disclaimer_no_refund_notice"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "No Guarantee & Non-Refundable / कोई गारंटी नहीं व गैर-वापसी योग्य",
                style = MaterialTheme.typography.labelMedium,
                color = SquareCopper,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "We do not guarantee any result arising during the treatment process, and the paid amount is non-refundable under any circumstances. That is why we recommend opting for the Starter Package first — and if after 14 days you are not sure, you can go for the Starter Package again or choose not to continue with our approach.",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightMuted,
              )
              Text(
                text = "उपचार प्रक्रिया के दौरान मिलने वाले किसी भी परिणाम की हम कोई गारंटी नहीं देते, और भुगतान की गई राशि किसी भी परिस्थिति में वापस (रिफंड) नहीं की जाएगी। इसीलिए हम पहले स्टार्टर पैक चुनने की सलाह देते हैं — और यदि 14 दिनों के बाद भी आप आश्वस्त न हों, तो आप चाहें तो फिर से स्टार्टर पैक चुन सकते हैं या हमारी पद्धति को छोड़ सकते हैं।",
                style = MaterialTheme.typography.bodySmall,
                color = StarlightIvory,
              )
            }
          }

          Spacer(modifier = Modifier.height(2.dp))
        }

        HorizontalDivider(color = CelestialOutlineSubtle)

        // Pinned action buttons
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Button(
            onClick = onAcceptAndContinue,
            colors = ButtonDefaults.buttonColors(
              containerColor = ChampagneGold,
              contentColor = Color.White,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 52.dp)
              .testTag("disclaimer_accept_button"),
          ) {
            Text(
              text = "I Understand & Continue to Pay\nमैं सहमत हूँ, भुगतान पर आगे बढ़ें",
              style = MaterialTheme.typography.labelLarge,
              textAlign = TextAlign.Center,
            )
          }

          TextButton(
            onClick = onDismiss,
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("disclaimer_cancel_button"),
          ) {
            Text(
              text = "Cancel / वापस जाएँ",
              color = StarlightMuted,
            )
          }
        }
      }
    }
  }
}
