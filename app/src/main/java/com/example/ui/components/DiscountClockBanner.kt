package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.DiscountClockCalculator
import com.example.astrology.DiscountPhase
import com.example.astrology.DiscountState
import com.example.astrology.MAX_DISCOUNTED_PAYMENTS
import com.example.astrology.REQUIRED_SAVES_FOR_DISCOUNT
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.PaymentGreenContainer
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.TrineTealContainer
import kotlinx.coroutines.delay

/**
 * Live ticking bilingual banner displaying the two-stage 24-hour 50% discount campaign:
 * - Stage 1: Save 5 Kundli or Vastu entries within 24h of the 1st save to unlock 50% OFF.
 * - Stage 2: Pay up to 5 packages at 50% OFF within 24h of the 1st discounted payment.
 */
@Composable
fun DiscountClockBanner(
  discountState: DiscountState,
  modifier: Modifier = Modifier,
) {
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
  LaunchedEffect(discountState) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(1_000L)
    }
  }

  val snapshot = remember(discountState, nowMillis) {
    DiscountClockCalculator.evaluate(discountState, nowMillis)
  }

  val (bgColor, borderColor, accentColor) = when (snapshot.phase) {
    DiscountPhase.UNLOCKED_WAITING_FIRST_PAYMENT,
    DiscountPhase.DISCOUNT_PAYMENT_WINDOW_ACTIVE,
    -> Triple(PaymentGreenContainer, PaymentGreen, PaymentGreen)
    DiscountPhase.COLLECTING_SAVES -> Triple(TrineTealContainer, TrineTeal, TrineTeal)
    DiscountPhase.EXPIRED_SAVES_WINDOW,
    DiscountPhase.EXPIRED_PAYMENT_WINDOW,
    -> Triple(SquareCopperContainer, SquareCopper, SquareCopper)
    DiscountPhase.COMPLETED_MAX_PAYMENTS,
    DiscountPhase.NOT_STARTED,
    -> Triple(GoldContainer, AntiqueBrass, ChampagneGold)
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("discount_clock_banner"),
    shape = RoundedCornerShape(18.dp),
    color = bgColor,
    border = BorderStroke(1.5.dp, borderColor),
    shadowElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(accentColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (snapshot.isDiscountEligible) Icons.Default.LocalOffer else Icons.Default.Timer,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(20.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          val titleEn = when (snapshot.phase) {
            DiscountPhase.NOT_STARTED -> "50% Discount Offer — Save 5 in 24 Hours"
            DiscountPhase.COLLECTING_SAVES -> "50% Unlock Clock · ${snapshot.savedCount}/$REQUIRED_SAVES_FOR_DISCOUNT Saved"
            DiscountPhase.UNLOCKED_WAITING_FIRST_PAYMENT -> "50% OFF Unlocked on All Packages!"
            DiscountPhase.DISCOUNT_PAYMENT_WINDOW_ACTIVE -> "50% OFF Active · ${snapshot.discountedPaymentsCount}/$MAX_DISCOUNTED_PAYMENTS Paid"
            DiscountPhase.COMPLETED_MAX_PAYMENTS -> "All 5 Discounted Packages Claimed"
            DiscountPhase.EXPIRED_SAVES_WINDOW -> "24h Save Window Expired"
            DiscountPhase.EXPIRED_PAYMENT_WINDOW -> "24h Discount Payment Window Ended"
          }
          val titleHi = when (snapshot.phase) {
            DiscountPhase.NOT_STARTED -> "50% छूट ऑफ़र — 24 घंटे में 5 कुंडली/वास्तु सेव करें"
            DiscountPhase.COLLECTING_SAVES -> "24 घंटे की घड़ी चालू · ${snapshot.savedCount}/$REQUIRED_SAVES_FOR_DISCOUNT सेव हुए"
            DiscountPhase.UNLOCKED_WAITING_FIRST_PAYMENT -> "सभी पैकेजों पर 50% छूट अनलॉक हुई!"
            DiscountPhase.DISCOUNT_PAYMENT_WINDOW_ACTIVE -> "50% छूट लागू · ${snapshot.discountedPaymentsCount}/$MAX_DISCOUNTED_PAYMENTS पैकेज भुगतान"
            DiscountPhase.COMPLETED_MAX_PAYMENTS -> "सभी 5 छूट वाले पैकेज पूरे हो गए"
            DiscountPhase.EXPIRED_SAVES_WINDOW -> "24 घंटे का समय समाप्त — नया सेव करने पर पुनः शुरू"
            DiscountPhase.EXPIRED_PAYMENT_WINDOW -> "24 घंटे की छूट भुगतान अवधि समाप्त"
          }
          Text(
            text = titleEn,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
          )
          Text(
            text = titleHi,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = accentColor,
          )
        }
        if (snapshot.phase == DiscountPhase.COLLECTING_SAVES ||
          snapshot.phase == DiscountPhase.DISCOUNT_PAYMENT_WINDOW_ACTIVE
        ) {
          Surface(
            color = accentColor,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("discount_countdown_timer"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = snapshot.formattedClock,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
              )
              Text(
                text = "LEFT",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = Color.White.copy(alpha = 0.9f),
              )
            }
          }
        }
      }

      // Progress bar for Stage 1 or Stage 2
      when (snapshot.phase) {
        DiscountPhase.COLLECTING_SAVES -> {
          LinearProgressIndicator(
            progress = { snapshot.saveProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(7.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = Color.White.copy(alpha = 0.65f),
          )
          Text(
            text = "Save ${snapshot.savesRemaining} more Kundli or Vastu record(s) within ${snapshot.formattedClock} to unlock 50% OFF on all 5 packages.\n50% छूट पाने के लिए ${snapshot.formattedClock} के भीतर ${snapshot.savesRemaining} और कुंडली या वास्तु डेटा सेव करें।",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
            color = StarlightMuted,
          )
        }

        DiscountPhase.UNLOCKED_WAITING_FIRST_PAYMENT -> {
          Text(
            text = "Congratulations! All 5 packages are 50% OFF. Pay up to $MAX_DISCOUNTED_PAYMENTS packages at the discounted price — your next 24-hour discount clock starts after your 1st discounted payment.\nबधाई हो! सभी पैकेजों पर 50% छूट लागू है। पहले छूट वाले भुगतान के बाद अगली 24 घंटे की घड़ी शुरू होगी (अधिकतम 5 पैकेज)।",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
            color = StarlightIvory,
          )
        }

        DiscountPhase.DISCOUNT_PAYMENT_WINDOW_ACTIVE -> {
          LinearProgressIndicator(
            progress = { snapshot.paymentProgress },
            modifier = Modifier
              .fillMaxWidth()
              .height(7.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = accentColor,
            trackColor = Color.White.copy(alpha = 0.65f),
          )
          Text(
            text = "${snapshot.discountedPaymentsRemaining} discounted package(s) left · ${snapshot.formattedClock} remaining in your 24h payment window.\n${snapshot.discountedPaymentsRemaining} छूट वाले पैकेज शेष · भुगतान के लिए ${snapshot.formattedClock} बचे हैं।",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
            color = StarlightIvory,
          )
        }

        DiscountPhase.NOT_STARTED -> {
          Text(
            text = "The 24-hour clock starts after you save your 1st Kundli or Vastu data. Save 5 entries in 24 hours to unlock 50% OFF on up to 5 packages!\nपहली कुंडली या वास्तु डेटा सेव करते ही 24 घंटे की घड़ी शुरू हो जाएगी। 24 घंटे में 5 सेव करने पर 50% छूट मिलेगी।",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
            color = StarlightMuted,
          )
        }

        DiscountPhase.EXPIRED_SAVES_WINDOW -> {
          Text(
            text = "You did not reach 5 saves within 24 hours. Save a new Kundli or Vastu record to start a fresh 24-hour clock.\n24 घंटे में 5 सेव पूरे नहीं हुए। नया कुंडली या वास्तु डेटा सेव करते ही नई 24 घंटे की घड़ी शुरू होगी।",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
            color = StarlightMuted,
          )
        }

        DiscountPhase.EXPIRED_PAYMENT_WINDOW -> {
          Text(
            text = "Your 24-hour window after the 1st discounted payment has ended. Regular package prices apply now. Save 5 new entries in 24h to start a new offer.\nपहले छूट वाले भुगतान के बाद 24 घंटे की अवधि समाप्त हो गई है। अब सामान्य मूल्य लागू हैं।",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
            color = StarlightMuted,
          )
        }

        DiscountPhase.COMPLETED_MAX_PAYMENTS -> {
          Text(
            text = "You used all $MAX_DISCOUNTED_PAYMENTS discounted packages in this cycle. Save 5 new Kundli/Vastu entries in 24h to unlock again.\nआपने इस चक्र के सभी 5 छूट वाले पैकेज उपयोग कर लिए हैं।",
            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
            color = StarlightMuted,
          )
        }
      }
    }
  }
}
