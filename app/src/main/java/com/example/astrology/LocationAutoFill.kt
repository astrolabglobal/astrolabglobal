package com.example.astrology

data class CityStateCountryMatch(
  val city: String,
  val state: String,
  val country: String,
)

/**
 * Offline City -> State & Country auto-fill helper powered by IndiaCitiesDatabase
 * and EphemerisEngine.WORLD_CITIES.
 */
object LocationAutoFill {

  fun suggestions(query: String, limit: Int = 6): List<CityStateCountryMatch> {
    val q = query.trim().lowercase()
    if (q.length < 2) return emptyList()

    val results = LinkedHashMap<String, CityStateCountryMatch>()

    // 1. Exact prefix matches from IndiaCitiesDatabase first
    IndiaCitiesDatabase.CITIES
      .filter { it.name.lowercase().startsWith(q) }
      .forEach { c ->
        val key = "${c.name.lowercase()}_${c.country.lowercase()}"
        results.putIfAbsent(key, CityStateCountryMatch(c.name, c.country, "India"))
      }

    // 2. Contains matches from IndiaCitiesDatabase
    if (results.size < limit) {
      IndiaCitiesDatabase.CITIES
        .filter { it.name.lowercase().contains(q) && !it.name.lowercase().startsWith(q) }
        .forEach { c ->
          val key = "${c.name.lowercase()}_${c.country.lowercase()}"
          results.putIfAbsent(key, CityStateCountryMatch(c.name, c.country, "India"))
        }
    }

    // 3. World cities fallback
    if (results.size < limit) {
      EphemerisEngine.WORLD_CITIES
        .filter { it.name.lowercase().contains(q) }
        .forEach { c ->
          val statePart = inferWorldStateOrRegion(c.name, c.country)
          val key = "${c.name.lowercase()}_${c.country.lowercase()}"
          results.putIfAbsent(key, CityStateCountryMatch(c.name, statePart, c.country))
        }
    }

    return results.values.take(limit)
  }

  /**
   * Returns a State/Country match if the user's typed city exactly matches
   * a known Indian or world city (case-insensitive).
   */
  fun exactMatch(cityInput: String): CityStateCountryMatch? {
    val q = cityInput.trim().lowercase()
    if (q.length < 2) return null

    IndiaCitiesDatabase.CITIES.firstOrNull { it.name.lowercase() == q }?.let { c ->
      return CityStateCountryMatch(city = c.name, state = c.country, country = "India")
    }

    EphemerisEngine.WORLD_CITIES.firstOrNull { it.name.lowercase() == q }?.let { c ->
      return CityStateCountryMatch(
        city = c.name,
        state = inferWorldStateOrRegion(c.name, c.country),
        country = c.country,
      )
    }

    return null
  }

  private fun inferWorldStateOrRegion(cityName: String, countryName: String): String = when (cityName.lowercase()) {
    "new york" -> "New York"
    "los angeles", "san francisco" -> "California"
    "chicago" -> "Illinois"
    "houston" -> "Texas"
    "london" -> "England"
    "toronto" -> "Ontario"
    "vancouver" -> "British Columbia"
    "sydney" -> "New South Wales"
    "melbourne" -> "Victoria"
    "dubai" -> "Dubai"
    "abu dhabi" -> "Abu Dhabi"
    "singapore" -> "Central Singapore"
    "bangkok" -> "Bangkok"
    "tokyo" -> "Tokyo"
    "paris" -> "Île-de-France"
    "berlin" -> "Berlin"
    else -> countryName
  }
}
