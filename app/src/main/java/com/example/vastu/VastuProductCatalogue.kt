package com.example.vastu

import org.json.JSONArray
import org.json.JSONObject

data class VastuProductCategory(
  val id: String,
  val titleEn: String,
  val titleHi: String,
  val specification: String = "",
  val description: String = "",
)

data class VastuProductItem(
  val id: String,
  val categoryId: String,
  val categoryTitle: String,
  val specification: String = "",
  val varietyLabel: String,
  val description: String = "",
  val priceInr: Int = 0,
  val quantity: Int = 0,
  val imagePath: String = "",
) {
  val lineValueInr: Long
    get() = priceInr.coerceAtLeast(0).toLong() * quantity.coerceAtLeast(0).toLong()
}

object VastuProductCatalogueDefaults {
  val CATEGORIES: List<VastuProductCategory> = listOf(
    VastuProductCategory(
      id = "swastik_non_frame",
      titleEn = "Swastik (Non Frame)",
      titleHi = "स्वास्तिक (बिना फ्रेम)",
      specification = "Non-framed sacred energy symbol",
    ),
    VastuProductCategory(
      id = "swastik_framed",
      titleEn = "Swastik (Framed)",
      titleHi = "स्वास्तिक (फ्रेम सहित)",
      specification = "Framed sacred energy symbol",
    ),
    VastuProductCategory(
      id = "vastu_strips",
      titleEn = "Vastu Strips",
      titleHi = "वास्तु स्ट्रिप्स",
      specification = "Length 8 ft · Thickness 0.3 mm",
    ),
    VastuProductCategory(
      id = "vastu_wire",
      titleEn = "Vastu Wire",
      titleHi = "वास्तु वायर",
      specification = "Length 20 feet · Thickness 0.3 mm",
    ),
    VastuProductCategory(
      id = "energy_stud",
      titleEn = "Energy Stud",
      titleHi = "एनर्जी स्टड",
      specification = "16 mm · 1.5 inch",
    ),
    VastuProductCategory(
      id = "triangle_plate_9",
      titleEn = "9 Triangle Plate",
      titleHi = "9 त्रिकोण प्लेट",
      specification = "3 × 3 inches",
    ),
    VastuProductCategory(
      id = "triangle_pyramid_81_3x3",
      titleEn = "81 Triangle Pyramid (3×3)",
      titleHi = "81 त्रिकोण पिरामिड (3×3 इंच)",
      specification = "3 × 3 inches",
    ),
    VastuProductCategory(
      id = "triangle_pyramid_81_1x1",
      titleEn = "81 Triangle Pyramid (1×1)",
      titleHi = "81 त्रिकोण पिरामिड (1×1 इंच)",
      specification = "1 × 1 inches",
    ),
    VastuProductCategory(
      id = "metal_helix",
      titleEn = "Metal Helix",
      titleHi = "मेटल हेलिक्स",
      specification = "Directional metal energy balancer",
    ),
    VastuProductCategory(
      id = "virtual_entry_opener",
      titleEn = "Virtual Entry Opener",
      titleHi = "वर्चुअल एंट्री ओपनर",
      specification = "Directional virtual gate energy plate",
    ),
    VastuProductCategory(
      id = "metal_springs_3d",
      titleEn = "3D Energy Metal Springs",
      titleHi = "3D एनर्जी मेटल स्प्रिंग्स",
      specification = "Clockwise & Anticlockwise",
    ),
    VastuProductCategory(
      id = "door_protector",
      titleEn = "Door Protector",
      titleHi = "डोर प्रोटेक्टर",
      specification = "Entry shield remedy",
    ),
    VastuProductCategory(
      id = "digbandan_keelan",
      titleEn = "Digbandan Keelan",
      titleHi = "दिग्बंधन कीलन",
      specification = "1 Set of Four Pieces",
      description = "For nazar dosh, protection of area, removes black magic and outer vastu relief — to be installed at four corners of property.",
    ),
  )

  private val swastikVarieties = listOf(
    "Stainless Steel Swastik",
    "Brass Swastik",
    "Copper Swastik",
    "Aluminium Swastik",
  )

  private val stripMetalVarieties = listOf(
    "Brass",
    "Copper",
    "Aluminium",
    "S.Steel",
    "Iron",
  )

  private val pyramidColors = listOf(
    "Yellow",
    "Red",
    "White",
    "Green",
  )

  private val helixMetals = listOf(
    "Aluminium",
    "Brass",
    "Iron",
    "Copper",
    "Lead",
    "S.Steel",
  )

  private val entryDirections = listOf(
    "East E3-E4",
    "South S3-S4",
    "North N3-N4",
    "West W3-W4",
  )

  private fun slug(input: String): String =
    input.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

  private fun buildItemsForCategory(
    categoryId: String,
    varieties: List<String>,
  ): List<VastuProductItem> {
    val cat = CATEGORIES.first { it.id == categoryId }
    return varieties.map { variety ->
      VastuProductItem(
        id = "${cat.id}__${slug(variety)}",
        categoryId = cat.id,
        categoryTitle = cat.titleEn,
        specification = cat.specification,
        varietyLabel = variety,
        description = cat.description,
      )
    }
  }

  fun buildDefaultCatalogue(): List<VastuProductItem> = buildList {
    addAll(buildItemsForCategory("swastik_non_frame", swastikVarieties))
    addAll(buildItemsForCategory("swastik_framed", swastikVarieties))
    addAll(buildItemsForCategory("vastu_strips", stripMetalVarieties))
    addAll(buildItemsForCategory("vastu_wire", stripMetalVarieties))
    addAll(buildItemsForCategory("energy_stud", stripMetalVarieties))
    addAll(buildItemsForCategory("triangle_plate_9", pyramidColors))
    addAll(buildItemsForCategory("triangle_pyramid_81_3x3", pyramidColors))
    addAll(buildItemsForCategory("triangle_pyramid_81_1x1", pyramidColors))
    addAll(buildItemsForCategory("metal_helix", helixMetals))
    addAll(buildItemsForCategory("virtual_entry_opener", entryDirections))
    addAll(
      buildItemsForCategory(
        "metal_springs_3d",
        helixMetals.flatMap { metal ->
          listOf("$metal (Clockwise)", "$metal (Anticlockwise)")
        },
      ),
    )
    addAll(buildItemsForCategory("door_protector", listOf("Southwest Entry Protector")))
    addAll(buildItemsForCategory("digbandan_keelan", listOf("1 Set of 4 Pieces")))
  }

  fun encodeList(items: List<VastuProductItem>): String {
    val arr = JSONArray()
    items.forEach { item ->
      arr.put(
        JSONObject().apply {
          put("id", item.id)
          put("categoryId", item.categoryId)
          put("categoryTitle", item.categoryTitle)
          put("specification", item.specification)
          put("varietyLabel", item.varietyLabel)
          put("description", item.description)
          put("priceInr", item.priceInr.coerceAtLeast(0))
          put("quantity", item.quantity.coerceAtLeast(0))
          put("imagePath", item.imagePath)
        },
      )
    }
    return arr.toString()
  }

  fun decodeListMergedWithDefaults(raw: String): List<VastuProductItem> {
    val defaults = buildDefaultCatalogue()
    if (raw.isBlank()) return defaults
    val savedById = runCatching {
      val arr = JSONArray(raw)
      buildMap<String, Triple<Int, Int, String>> {
        for (i in 0 until arr.length()) {
          val obj = arr.optJSONObject(i) ?: continue
          val id = obj.optString("id").trim()
          if (id.isNotEmpty()) {
            put(
              id,
              Triple(
                obj.optInt("priceInr", 0).coerceAtLeast(0),
                obj.optInt("quantity", 0).coerceAtLeast(0),
                obj.optString("imagePath", ""),
              ),
            )
          }
        }
      }
    }.getOrDefault(emptyMap())

    return defaults.map { base ->
      val saved = savedById[base.id] ?: return@map base
      base.copy(
        priceInr = saved.first,
        quantity = saved.second,
        imagePath = saved.third,
      )
    }
  }

  fun totalStockUnits(items: List<VastuProductItem>): Int =
    items.sumOf { it.quantity.coerceAtLeast(0) }

  fun totalInventoryValueInr(items: List<VastuProductItem>): Long =
    items.sumOf { it.lineValueInr }

  fun uploadedImageCount(items: List<VastuProductItem>): Int =
    items.count { it.imagePath.isNotBlank() }
}
