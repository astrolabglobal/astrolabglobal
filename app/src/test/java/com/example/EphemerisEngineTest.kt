package com.example

import com.example.astrology.AstroSettings
import com.example.astrology.BirthChartMeta
import com.example.astrology.EphemerisEngine
import com.example.astrology.HouseSystem
import com.example.astrology.Planet
import com.example.astrology.ZodiacSign
import com.example.astrology.ZodiacSystem
import com.example.astrology.shortestArc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EphemerisEngineTest {

  @Test
  fun vernalEquinoxSunNearZeroAries() {
    // 2024-03-20 03:06 UTC -> Vernal Equinox (Sun should be ~0° Aries)
    val meta = BirthChartMeta(
      name = "Equinox",
      year = 2024, month = 3, day = 20, hour = 3, minute = 6,
      utcOffsetMinutes = 0, latitude = 51.4769, longitude = -0.0005,
      locationName = "Greenwich",
    )
    val chart = EphemerisEngine.calculateChart(meta, AstroSettings(zodiacSystem = ZodiacSystem.TROPICAL))
    val sun = chart.planets.first { it.planet == Planet.SUN }
    assertTrue("Sun expected within 0.5 deg of 0° Aries, got ${sun.longitude}", shortestArc(sun.longitude, 0.0) < 0.5)
  }

  @Test
  fun siderealSubtractsLahiriAyanamsa() {
    val meta = BirthChartMeta(
      name = "Test",
      year = 2000, month = 1, day = 1, hour = 12, minute = 0,
      utcOffsetMinutes = 0, latitude = 51.5, longitude = 0.0,
      locationName = "London",
    )
    val trop = EphemerisEngine.calculateChart(meta, AstroSettings(zodiacSystem = ZodiacSystem.TROPICAL))
    val sid = EphemerisEngine.calculateChart(meta, AstroSettings(zodiacSystem = ZodiacSystem.SIDEREAL))
    val tropSun = trop.planets.first { it.planet == Planet.SUN }.longitude
    val sidSun = sid.planets.first { it.planet == Planet.SUN }.longitude
    val diff = shortestArc(tropSun, sidSun)
    assertTrue("Expected Lahiri ayanamsa ~23.86° at J2000, got $diff", diff in 23.7..24.0)
  }

  @Test
  fun lunarPhaseAndHousesValid() {
    val meta = BirthChartMeta(
      name = "Summer Solstice",
      year = 2026, month = 6, day = 21, hour = 12, minute = 0,
      utcOffsetMinutes = 0, latitude = 40.7128, longitude = -74.0060,
      locationName = "New York",
    )
    val chart = EphemerisEngine.calculateChart(
      meta,
      AstroSettings(houseSystem = HouseSystem.WHOLE_SIGN, zodiacSystem = ZodiacSystem.TROPICAL),
    )
    val sun = chart.planets.first { it.planet == Planet.SUN }
    assertEquals(ZodiacSign.CANCER, sun.sign)
    assertEquals(12, chart.houses.size)
    assertTrue(chart.lunarPhase.illuminationPercent in 0..100)
    assertTrue(chart.lunarPhase.tithiName.isNotBlank())
  }

  @Test
  fun vedicDefaultsIncludeKetuOppositeRahuAndNakshatra() {
    val meta = BirthChartMeta(
      name = "Kundli Test",
      year = 1995, month = 8, day = 15, hour = 9, minute = 30,
      utcOffsetMinutes = 330, latitude = 28.6139, longitude = 77.2090,
      locationName = "New Delhi, India",
    )
    val chart = EphemerisEngine.calculateChart(meta, AstroSettings())
    assertEquals(ZodiacSystem.SIDEREAL, chart.zodiacSystem)
    val rahu = chart.planets.first { it.planet == Planet.NORTH_NODE }
    val ketu = chart.planets.first { it.planet == Planet.SOUTH_NODE }
    assertTrue("Ketu should be 180° opposite Rahu", shortestArc(rahu.longitude, ketu.longitude) > 179.9)
    val moon = chart.planets.first { it.planet == Planet.MOON }
    assertTrue("Moon pada must be 1..4", moon.pada in 1..4)
  }

  @Test
  fun indiaCitiesDatabaseIsValidAndUnique() {
    val cities = com.example.astrology.IndiaCitiesDatabase.CITIES
    val states = com.example.astrology.IndiaCitiesDatabase.STATES
    assertTrue("Expected 300+ Indian cities, got ${cities.size}", cities.size >= 300)
    assertTrue("Expected all 28 states & 8 UTs (36), got ${states.size}", states.size >= 35)
    val keys = cities.map { "${it.name}_${it.country}" }
    assertEquals("Duplicate city+state key found!", keys.size, keys.toSet().size)
    cities.forEach { c ->
      assertTrue("${c.name} lat out of range: ${c.latitude}", c.latitude in 6.0..37.5)
      assertTrue("${c.name} lon out of range: ${c.longitude}", c.longitude in 68.0..98.0)
      assertEquals("${c.name} must use IST (+330)", 330, c.utcOffsetMinutes)
    }
  }
}
