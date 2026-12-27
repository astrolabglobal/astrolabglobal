package com.example.ui.components

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.SquareCopper
import com.example.ui.theme.StarlightDim
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.vastu.VastuProductCatalogueDefaults
import com.example.vastu.VastuProductCategory
import com.example.vastu.VastuProductItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.NumberFormat
import java.util.Locale

private fun copyCatalogueImageToInternal(
  context: Context,
  itemId: String,
  uri: Uri,
): String? = runCatching {
  val dir = File(context.filesDir, "vastu_catalogue_images").apply { mkdirs() }
  val target = File(dir, "${itemId}_${System.currentTimeMillis()}.jpg")
  context.contentResolver.openInputStream(uri)?.use { input ->
    target.outputStream().use { output -> input.copyTo(output) }
  } ?: return null
  target.absolutePath
}.getOrNull()

private fun formatInr(amount: Long): String =
  "₹${NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")).format(amount)}"

private sealed interface CatalogueRow {
  data class Header(val category: VastuProductCategory, val count: Int) : CatalogueRow
  data class Product(val item: VastuProductItem) : CatalogueRow
}

/**
 * Master DB Vastu Products Catalogue manager:
 * - Covers all 13 requested product categories & 59 SKU varieties
 * - Zero-permission Photo Picker (PickVisualMedia ImageOnly) per item
 * - Editable Price (₹) & Quantity with +/- steppers
 * - Live inventory totals & persistent Save to DataStore
 */
@Composable
fun VastuProductsCatalogueDialog(
  initialItems: List<VastuProductItem>,
  onSaveCatalogue: (List<VastuProductItem>) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var items by remember(initialItems) {
    mutableStateOf(
      if (initialItems.isNotEmpty()) initialItems else VastuProductCatalogueDefaults.buildDefaultCatalogue(),
    )
  }
  var selectedCategoryId by remember { mutableStateOf("ALL") }
  var searchQuery by remember { mutableStateOf("") }
  var pendingImageItemId by remember { mutableStateOf<String?>(null) }

  val imagePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    val targetId = pendingImageItemId
    pendingImageItemId = null
    if (uri != null && targetId != null) {
      scope.launch {
        val savedPath = withContext(Dispatchers.IO) {
          copyCatalogueImageToInternal(context, targetId, uri)
        }
        if (savedPath != null) {
          items = items.map { if (it.id == targetId) it.copy(imagePath = savedPath) else it }
          Toast.makeText(context, "Product image loaded! Tap Save Catalogue to persist.", Toast.LENGTH_SHORT).show()
        } else {
          Toast.makeText(context, "Could not load selected image.", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  val totalStock = remember(items) { VastuProductCatalogueDefaults.totalStockUnits(items) }
  val totalValue = remember(items) { VastuProductCatalogueDefaults.totalInventoryValueInr(items) }
  val imageCount = remember(items) { VastuProductCatalogueDefaults.uploadedImageCount(items) }

  val visibleRows = remember(items, selectedCategoryId, searchQuery) {
    val q = searchQuery.trim().lowercase(Locale.US)
    val filtered = items.filter { item ->
      val catOk = selectedCategoryId == "ALL" || item.categoryId == selectedCategoryId
      val qOk = q.isEmpty() ||
        item.categoryTitle.lowercase(Locale.US).contains(q) ||
        item.varietyLabel.lowercase(Locale.US).contains(q) ||
        item.specification.lowercase(Locale.US).contains(q) ||
        item.description.lowercase(Locale.US).contains(q)
      catOk && qOk
    }
    val grouped = filtered.groupBy { it.categoryId }
    buildList {
      VastuProductCatalogueDefaults.CATEGORIES.forEach { cat ->
        val list = grouped[cat.id].orEmpty()
        if (list.isNotEmpty()) {
          add(CatalogueRow.Header(cat, list.size))
          list.forEach { add(CatalogueRow.Product(it)) }
        }
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.6.dp, ChampagneGold),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 14.dp)
        .testTag("vastu_products_catalogue_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 760.dp)
          .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Default.Inventory2,
            contentDescription = "Vastu Products Catalogue",
            tint = ChampagneGold,
            modifier = Modifier.size(24.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Vastu Products Catalogue",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "वास्तु उत्पाद सूची · ${VastuProductCatalogueDefaults.CATEGORIES.size} Categories · ${items.size} Items",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("vastu_catalogue_close_button"),
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close catalogue", tint = StarlightMuted)
          }
        }

        // Live Inventory Summary Bar
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = IndigoElevated,
          border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.55f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("vastu_catalogue_summary_bar"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            CatalogueStatBadge(label = "Total Stock", value = "$totalStock pcs")
            CatalogueStatBadge(label = "Images", value = "$imageCount/${items.size}")
            CatalogueStatBadge(label = "Value", value = formatInr(totalValue), highlight = true)
          }
        }

        // Search input
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search product, metal, color, direction...") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("vastu_catalogue_search_input"),
        )

        // Category Filter Chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          FilterChip(
            selected = selectedCategoryId == "ALL",
            onClick = { selectedCategoryId = "ALL" },
            label = { Text("All (${VastuProductCatalogueDefaults.CATEGORIES.size})") },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ChampagneGold,
              selectedLabelColor = Color.White,
            ),
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("catalogue_filter_ALL"),
          )
          VastuProductCatalogueDefaults.CATEGORIES.forEach { cat ->
            FilterChip(
              selected = selectedCategoryId == cat.id,
              onClick = { selectedCategoryId = cat.id },
              label = { Text(cat.titleEn, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ChampagneGold,
                selectedLabelColor = Color.White,
              ),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("catalogue_filter_${cat.id}"),
            )
          }
        }

        // Product List
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .testTag("vastu_catalogue_list"),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(
            items = visibleRows,
            key = { row ->
              when (row) {
                is CatalogueRow.Header -> "header_${row.category.id}"
                is CatalogueRow.Product -> "prod_${row.item.id}"
              }
            },
          ) { row ->
            when (row) {
              is CatalogueRow.Header -> {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = VividDarkRedStyle.DeepIndigo,
                  border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.7f)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalogue_category_${row.category.id}"),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = row.category.titleEn,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                      )
                      Text(
                        text = "${row.count} var",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFFE082),
                      )
                    }
                    Text(
                      text = buildString {
                        append(row.category.titleHi)
                        if (row.category.specification.isNotBlank()) {
                          append(" · ")
                          append(row.category.specification)
                        }
                      },
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFF5F5F5),
                    )
                    if (row.category.description.isNotBlank()) {
                      Text(
                        text = row.category.description,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFFFFF8E1),
                        modifier = Modifier.padding(top = 2.dp),
                      )
                    }
                  }
                }
              }

              is CatalogueRow.Product -> {
                val product = row.item
                VastuProductRowCard(
                  item = product,
                  onLoadImage = {
                    pendingImageItemId = product.id
                    imagePicker.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                  },
                  onRemoveImage = {
                    items = items.map { if (it.id == product.id) it.copy(imagePath = "") else it }
                  },
                  onPriceChanged = { newPrice ->
                    items = items.map { if (it.id == product.id) it.copy(priceInr = newPrice) else it }
                  },
                  onQuantityChanged = { newQty ->
                    items = items.map { if (it.id == product.id) it.copy(quantity = newQty.coerceAtLeast(0)) else it }
                  },
                )
              }
            }
          }
        }

        HorizontalDivider(color = CelestialOutline.copy(alpha = 0.55f))

        // Save button
        Button(
          onClick = { onSaveCatalogue(items) },
          colors = ButtonDefaults.buttonColors(containerColor = PaymentGreen, contentColor = Color.White),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("vastu_catalogue_save_button"),
        ) {
          Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.size(6.dp))
          Text(
            text = "Save Catalogue (${items.size} Items · ${formatInr(totalValue)})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          )
        }
      }
    }
  }
}

@Composable
private fun CatalogueStatBadge(
  label: String,
  value: String,
  highlight: Boolean = false,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = StarlightMuted,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
      color = if (highlight) PaymentGreen else ChampagneGold,
    )
  }
}

@Composable
private fun VastuProductRowCard(
  item: VastuProductItem,
  onLoadImage: () -> Unit,
  onRemoveImage: () -> Unit,
  onPriceChanged: (Int) -> Unit,
  onQuantityChanged: (Int) -> Unit,
) {
  val hasImage = item.imagePath.isNotBlank()
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated,
    border = BorderStroke(1.dp, if (hasImage || item.priceInr > 0 || item.quantity > 0) ChampagneGold.copy(alpha = 0.7f) else CelestialOutline),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("catalogue_item_${item.id}"),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // Product Image Preview Thumbnail
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MidnightSurface),
          contentAlignment = Alignment.Center,
        ) {
          if (hasImage) {
            AsyncImage(
              model = File(item.imagePath),
              contentDescription = "${item.categoryTitle} ${item.varietyLabel}",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            Icon(
              imageVector = Icons.Default.Inventory2,
              contentDescription = "No image uploaded",
              tint = StarlightDim,
              modifier = Modifier.size(26.dp),
            )
          }
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = item.varietyLabel,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
          )
          if (item.lineValueInr > 0L) {
            Text(
              text = "Stock Value: ${formatInr(item.lineValueInr)}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = PaymentGreen,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = onLoadImage,
              border = BorderStroke(1.dp, ChampagneGold),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("catalogue_load_image_${item.id}"),
            ) {
              Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.size(4.dp))
              Text(
                text = if (hasImage) "Change Image" else "Load Image",
                color = StarlightIvory,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
              )
            }
            if (hasImage) {
              IconButton(
                onClick = onRemoveImage,
                modifier = Modifier.testTag("catalogue_remove_image_${item.id}"),
              ) {
                Icon(Icons.Default.Delete, contentDescription = "Remove image", tint = SquareCopper, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }

      // Price (₹) + Quantity stepper row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = if (item.priceInr == 0) "" else item.priceInr.toString(),
          onValueChange = { raw ->
            val digits = raw.filter(Char::isDigit).take(7)
            onPriceChanged(digits.toIntOrNull() ?: 0)
          },
          label = { Text("Price (₹)") },
          placeholder = { Text("0") },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier
            .weight(1f)
            .testTag("catalogue_price_${item.id}"),
        )

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(
            onClick = { onQuantityChanged((item.quantity - 1).coerceAtLeast(0)) },
            modifier = Modifier.testTag("catalogue_qty_minus_${item.id}"),
          ) {
            Icon(Icons.Default.Remove, contentDescription = "Decrease quantity", tint = SquareCopper)
          }
          OutlinedTextField(
            value = item.quantity.toString(),
            onValueChange = { raw ->
              val digits = raw.filter(Char::isDigit).take(5)
              onQuantityChanged(digits.toIntOrNull() ?: 0)
            },
            label = { Text("Qty") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier
              .width(74.dp)
              .testTag("catalogue_qty_${item.id}"),
          )
          IconButton(
            onClick = { onQuantityChanged(item.quantity + 1) },
            modifier = Modifier.testTag("catalogue_qty_plus_${item.id}"),
          ) {
            Icon(Icons.Default.Add, contentDescription = "Increase quantity", tint = PaymentGreen)
          }
        }
      }
    }
  }
}
