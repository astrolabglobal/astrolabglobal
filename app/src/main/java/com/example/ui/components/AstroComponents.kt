package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astrology.BirthChartMeta
import com.example.astrology.ChartAspect
import com.example.astrology.Element
import com.example.astrology.ElementBalance
import com.example.astrology.HouseCusp
import com.example.astrology.Interpretations
import com.example.astrology.PlanetPosition
import com.example.ui.theme.AirSkyBlue
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.CelestialOutlineSubtle
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EarthSage
import com.example.ui.theme.FireTerracotta
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IndigoCardHighest
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.SquareCopperContainer
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal
import com.example.ui.theme.WaterIris
import kotlin.math.abs

fun formatBirthDateTime(meta: BirthChartMeta): String {
  val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
  val mName = months.getOrElse(meta.month - 1) { "${meta.month}" }
  val h = "%02d".format(meta.hour)
  val min = "%02d".format(meta.minute)
  val offsetH = meta.utcOffsetMinutes / 60
  val offsetM = abs(meta.utcOffsetMinutes % 60)
  val sign = if (meta.utcOffsetMinutes >= 0) "+" else "-"
  val tzLabel = if (offsetM == 0) "UTC$sign${abs(offsetH)}" else "UTC$sign${abs(offsetH)}:%02d".format(offsetM)
  return "${meta.day} $mName ${meta.year} · $h:$min ($tzLabel)"
}

@Composable
fun CelestialCard(
  modifier: Modifier = Modifier,
  borderColor: Color = CelestialOutlineSubtle,
  content: @Composable () -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MidnightSurface,
    border = BorderStroke(1.dp, borderColor),
    tonalElevation = 1.dp,
  ) {
    content()
  }
}

@Composable
fun BigThreePill(
  label: String,
  glyph: String,
  signName: String,
  degreeText: String,
  accent: Color,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  Surface(
    modifier = modifier
      .heightIn(min = 68.dp)
      .clip(RoundedCornerShape(16.dp))
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    shape = RoundedCornerShape(16.dp),
    color = IndigoElevated,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.Start,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Text(
          text = glyph,
          color = accent,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = signName,
        style = MaterialTheme.typography.titleMedium,
        color = StarlightIvory,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = degreeText,
        style = MaterialTheme.typography.labelSmall,
        color = accent.copy(alpha = 0.9f),
        maxLines = 1,
      )
    }
  }
}

@Composable
fun PlanetRowItem(
  position: PlanetPosition,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val pColor = Color(Interpretations.planetColorHex(position.planet))
  val elColor = elementColor(position.sign.element)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 60.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag("planet_row_${position.planet.shortName.lowercase()}"),
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated.copy(alpha = 0.72f),
    border = BorderStroke(1.dp, CelestialOutlineSubtle),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(pColor.copy(alpha = 0.14f))
          .border(1.dp, pColor.copy(alpha = 0.4f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = position.planet.kundliCode,
          color = pColor,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "${position.planet.vedicName} · ${position.planet.displayName}",
            style = MaterialTheme.typography.titleMedium,
            color = StarlightIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          if (position.isRetrograde) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(SquareCopperContainer)
                .border(0.8.dp, SquareCopper.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 1.dp),
            ) {
              Text(
                text = "R",
                style = MaterialTheme.typography.labelSmall,
                color = SquareCopper,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
        Text(
          text = "Bhava ${position.house} · ${position.nakshatra.displayName} (P${position.pada})",
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Column(horizontalAlignment = Alignment.End) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Text(
            text = "${position.sign.rashiNumber}",
            style = MaterialTheme.typography.labelSmall,
            color = elColor,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = position.sign.vedicName,
            style = MaterialTheme.typography.titleSmall,
            color = StarlightIvory,
            maxLines = 1,
          )
        }
        Text(
          text = position.formattedDegree(),
          style = MaterialTheme.typography.labelMedium,
          color = ChampagneGold.copy(alpha = 0.92f),
        )
      }
    }
  }
}

@Composable
fun HouseRowItem(
  cusp: HouseCusp,
  occupants: List<PlanetPosition>,
  modifier: Modifier = Modifier,
) {
  val romans = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
  val (title, theme) = Interpretations.houseTheme(cusp.houseNumber)
  val elColor = elementColor(cusp.sign.element)

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated.copy(alpha = 0.65f),
    border = BorderStroke(1.dp, CelestialOutlineSubtle),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(GoldContainer)
          .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = romans[cusp.houseNumber - 1],
          style = MaterialTheme.typography.titleMedium,
          color = ChampagneGold,
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = title.substringAfter("· "),
            style = MaterialTheme.typography.titleMedium,
            color = StarlightIvory,
          )
          Text(
            text = "${cusp.sign.rashiNumber} · ${cusp.sign.vedicName} ${cusp.formattedDegree()}",
            style = MaterialTheme.typography.labelMedium,
            color = elColor,
          )
        }
        Text(
          text = theme,
          style = MaterialTheme.typography.bodySmall,
          color = StarlightMuted,
        )
        if (occupants.isNotEmpty()) {
          Spacer(modifier = Modifier.height(2.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (occ in occupants) {
              val pColor = Color(Interpretations.planetColorHex(occ.planet))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(pColor.copy(alpha = 0.14f))
                  .padding(horizontal = 8.dp, vertical = 3.dp),
              ) {
                Text(
                  text = "${occ.planet.kundliCode} ${occ.degreeInt}°",
                  style = MaterialTheme.typography.labelSmall,
                  color = pColor,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun AspectRowItem(
  aspect: ChartAspect,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val aColor = aspectColor(aspect.type.nature)

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated.copy(alpha = 0.72f),
    border = BorderStroke(1.dp, aColor.copy(alpha = 0.25f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(aColor.copy(alpha = 0.14f))
          .border(1.dp, aColor.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = aspect.type.glyph,
          color = aColor,
          fontSize = 17.sp,
          fontWeight = FontWeight.Bold,
        )
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${aspect.labelA} ${aspect.type.displayName} ${aspect.labelB}",
          style = MaterialTheme.typography.titleSmall,
          color = StarlightIvory,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (aspect.isApplying) "Applying · Orb ${aspect.formattedOrb()}" else "Separating · Orb ${aspect.formattedOrb()}",
          style = MaterialTheme.typography.labelSmall,
          color = StarlightMuted,
        )
      }

      Text(
        text = "${aspect.type.angle.toInt()}°",
        style = MaterialTheme.typography.labelMedium,
        color = aColor,
      )
    }
  }
}

@Composable
fun ElementBalanceCard(
  balance: ElementBalance,
  modifier: Modifier = Modifier,
) {
  CelestialCard(modifier = modifier) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Elemental Signature",
          style = MaterialTheme.typography.titleLarge,
          color = StarlightIvory,
        )
        Text(
          text = "${balance.dominantElement.displayName} · ${balance.dominantModality.displayName}",
          style = MaterialTheme.typography.labelMedium,
          color = ChampagneGold,
        )
      }

      val total = balance.total.toFloat()
      val items = listOf(
        Triple("Fire", balance.fire, FireTerracotta),
        Triple("Earth", balance.earth, EarthSage),
        Triple("Air", balance.air, AirSkyBlue),
        Triple("Water", balance.water, WaterIris),
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(IndigoCardHighest),
      ) {
        for ((_, count, color) in items) {
          if (count > 0) {
            Box(
              modifier = Modifier
                .weight(count / total)
                .fillMaxHeight()
                .background(color),
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        for ((label, count, color) in items) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
            )
            Text(
              text = "$label $count",
              style = MaterialTheme.typography.bodySmall,
              color = StarlightMuted,
            )
          }
        }
      }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(1.dp)
          .background(CelestialOutlineSubtle),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        ModalityStat("Cardinal", balance.cardinal)
        ModalityStat("Fixed", balance.fixed)
        ModalityStat("Mutable", balance.mutable)
      }
    }
  }
}

@Composable
private fun ModalityStat(label: String, count: Int) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = "$count",
      style = MaterialTheme.typography.titleLarge,
      color = StarlightIvory,
    )
    Text(
      text = label.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = StarlightDim,
    )
  }
}

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.headlineMedium,
      color = StarlightIvory,
    )
    if (subtitle != null) {
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = StarlightMuted,
      )
    }
  }
}
