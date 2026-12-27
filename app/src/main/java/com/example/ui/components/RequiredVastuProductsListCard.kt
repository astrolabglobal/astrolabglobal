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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.TrineTeal
import com.example.vastu.RequiredVastuProduct
import com.example.vastu.VastuProductItem

private val ListGreen = Color(0xFF1B8A4E)
private val ListGreenBg = Color(0xFFE8F5E9)
private val ListRed = Color(0xFFC62828)
private val ListRedBg = Color(0xFFFFEBEE)
private val ListGoldBg = Color(0xFFFFF8E1)

private fun lookupUnitPrice(
  product: RequiredVastuProduct,
  catalogue: List<VastuProductItem>,
): Int {
  val exact = catalogue.firstOrNull {
    it.categoryId == product.categoryId &&
      it.varietyLabel.equals(product.varietyLabel, ignoreCase = true)
  }
  if (exact != null && exact.priceInr > 0) return exact.priceInr
  if (product.categoryId == "swastik_non_frame") {
    val framed = catalogue.firstOrNull {
      it.categoryId == "swastik_framed" &&
        it.varietyLabel.equals(product.varietyLabel, ignoreCase = true)
    }
    if (framed != null && framed.priceInr > 0) return framed.priceInr
  }
  return 0
}

/**
 * Displays the itemized Required Vastu Products List generated automatically from a Weak Vastu Audit,
 * matching Master DB Vastu Products Catalogue categories, varieties, colors, metals, and live prices.
 */
@Composable
fun RequiredVastuProductsListCard(
  products: List<RequiredVastuProduct>,
  catalogue: List<VastuProductItem>,
  modifier: Modifier = Modifier,
) {
  val defectProducts = remember(products) { products.filter { !it.isUniversal } }
  val universalSwastiks = remember(products) { products.filter { it.isUniversal } }
  val totalUnits = remember(products) { products.sumOf { it.quantity } }
  val estimatedTotalInr = remember(products, catalogue) {
    products.sumOf { p -> lookupUnitPrice(p, catalogue).toLong() * p.quantity.toLong() }
  }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFFFFFCF5),
    border = BorderStroke(1.5.dp, ChampagneGold),
    modifier = modifier
      .fillMaxWidth()
      .testTag("vastu_required_items_list_card"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Inventory2,
          contentDescription = "Required Vastu products list",
          tint = ChampagneGold,
          modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Required Vastu Items List / आवश्यक वास्तु सामग्री सूची",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF3E2A00),
          )
          Text(
            text = "Auto-built from your Weak Vastu Audit & Vastu Products Catalogue",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF6B5324),
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = ListGreenBg,
          border = BorderStroke(1.dp, ListGreen),
        ) {
          Text(
            text = "$totalUnits pcs",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = ListGreen,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      if (defectProducts.isNotEmpty()) {
        Text(
          text = "Remedy Items for Audited Defects / दोष निवारण सामग्री",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = ListRed,
        )
        defectProducts.forEach { p ->
          RequiredProductRow(product = p, unitPrice = lookupUnitPrice(p, catalogue))
        }
      } else {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = ListGreenBg,
          border = BorderStroke(1.dp, ListGreen.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "No extra defect items required! Only the 4 auspicious gate Swastiks below are recommended.",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ListGreen,
            modifier = Modifier.padding(10.dp),
          )
        }
      }

      HorizontalDivider(color = CelestialOutline.copy(alpha = 0.45f))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(
          imageVector = Icons.Default.Star,
          contentDescription = null,
          tint = ChampagneGold,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "Recommended for Everyone: 4 Auspicious Gate Swastiks (Non-Frame & Framed Available)",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = Color(0xFF5D3A00),
        )
      }
      universalSwastiks.forEach { p ->
        RequiredProductRow(product = p, unitPrice = lookupUnitPrice(p, catalogue))
      }

      if (estimatedTotalInr > 0L) {
        HorizontalDivider(color = ChampagneGold.copy(alpha = 0.5f))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Estimated Catalogue Total (Master DB Prices)",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFF4B3810),
          )
          Text(
            text = "₹$estimatedTotalInr",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = ListGreen,
          )
        }
      } else {
        Spacer(modifier = Modifier.height(1.dp))
        Text(
          text = "Tip: Prices auto-populate once configured in Master DB → Vastu Products Catalogue.",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF7D6A46),
        )
      }
    }
  }
}

@Composable
private fun RequiredProductRow(
  product: RequiredVastuProduct,
  unitPrice: Int,
) {
  val bg = when {
    product.isStrongNegativity -> ListRedBg
    product.isUniversal -> ListGoldBg
    product.isFallbackIfCantShift -> Color(0xFFFFF3E0)
    else -> Color.White
  }
  val border = when {
    product.isStrongNegativity -> ListRed
    product.isUniversal -> ChampagneGold
    product.isFallbackIfCantShift -> Color(0xFFE65100)
    else -> CelestialOutline
  }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = bg,
    border = BorderStroke(1.dp, border.copy(alpha = 0.85f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("required_product_row_${product.id}"),
  ) {
    Column(
      modifier = Modifier.padding(9.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "${product.productName} · ${product.varietyLabel}",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = Color(0xFF2B210B),
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (product.isStrongNegativity) ListRed else TrineTeal)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        ) {
          Text(
            text = "${product.quantity} pc${if (product.quantity > 1) "s" else ""}",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color.White,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Zone: ${product.directionCode}",
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.labelSmall,
          color = if (product.isStrongNegativity) ListRed else Color(0xFF4F5B66),
        )
        if (unitPrice > 0) {
          Text(
            text = "• ₹$unitPrice/pc (₹${unitPrice.toLong() * product.quantity})",
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = ListGreen,
          )
        }
      }

      if (product.isFallbackIfCantShift || product.isStrongNegativity || product.optionNote.isNotBlank()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (product.isStrongNegativity || product.isFallbackIfCantShift) {
            Icon(
              imageVector = Icons.Default.WarningAmber,
              contentDescription = null,
              tint = if (product.isStrongNegativity) ListRed else Color(0xFFE65100),
              modifier = Modifier.size(13.dp),
            )
          }
          Text(
            text = when {
              product.isStrongNegativity -> "Strong negativity remedy (Metal Helix)"
              product.optionNote.isNotBlank() -> product.optionNote
              else -> "Fallback if shifting is not possible"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = when {
              product.isStrongNegativity -> ListRed
              product.isFallbackIfCantShift -> Color(0xFFBF360C)
              else -> Color(0xFF6B4E00)
            },
          )
        }
      }

      Text(
        text = product.reasonEn,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFF3E3422),
      )
      Text(
        text = product.reasonHi,
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFF5D5342),
      )
    }
  }
}
