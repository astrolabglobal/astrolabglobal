package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.DownfallFiveReasonsSection
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.StarlightMuted

@Composable
fun KundliDetailsScreen(
  onOpenKundliTreatment: () -> Unit,
  onCheckWeakKundli: () -> Unit = onOpenKundliTreatment,
  onCheckWeakVastu: () -> Unit = {},
  onBackHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(enabled = true) {
    onBackHome()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(ObsidianNight),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 660.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("kundli_details_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back to Home",
              tint = ChampagneGold,
            )
          }
          Spacer(modifier = Modifier.weight(1f))
          IconButton(
            onClick = onBackHome,
            modifier = Modifier.testTag("kundli_details_close_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close page",
              tint = StarlightMuted,
            )
          }
        }
      }

      item {
        DownfallFiveReasonsSection(
          onOpenKundliTreatment = onOpenKundliTreatment,
          onCheckWeakKundli = onCheckWeakKundli,
          onCheckWeakVastu = onCheckWeakVastu,
        )
      }
    }
  }
}
