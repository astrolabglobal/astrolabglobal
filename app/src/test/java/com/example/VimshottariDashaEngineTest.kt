package com.example

import com.example.astrology.DashaLevel
import com.example.astrology.DashaLord
import com.example.astrology.Nakshatra
import com.example.astrology.VimshottariDashaEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VimshottariDashaEngineTest {

  private val birthEpoch = 946_684_800_000L // 2000-01-01T00:00:00Z

  @Test
  fun mahadashaOrderSumsTo120Years() {
    val totalYears = DashaLord.entries.sumOf { it.years }
    assertEquals(120, totalYears)
  }

  @Test
  fun computesExactBirthBalanceFromMoonLongitude() {
    // 0° Aries -> Ashwini start -> Ketu 7.0 years full balance
    val ketuStart = VimshottariDashaEngine.calculateFromMoonLongitude(0.0, birthEpoch)
    assertEquals(Nakshatra.ASHWINI, ketuStart.moonNakshatra)
    assertEquals(DashaLord.KETU, ketuStart.birthLord)
    assertEquals(7.0, ketuStart.balanceYears, 0.001)
    assertEquals(9, ketuStart.mahadashas.size)

    // Midpoint of Ashwini (6°40') -> Ketu 3.5 years remaining
    val ketuMid = VimshottariDashaEngine.calculateFromMoonLongitude(360.0 / 54.0, birthEpoch)
    assertEquals(DashaLord.KETU, ketuMid.birthLord)
    assertEquals(3.5, ketuMid.balanceYears, 0.01)

    // Start of Bharani (13°20') -> Venus 20.0 years full balance
    val venusStart = VimshottariDashaEngine.calculateFromMoonLongitude(360.0 / 27.0, birthEpoch)
    assertEquals(Nakshatra.BHARANI, venusStart.moonNakshatra)
    assertEquals(DashaLord.VENUS, venusStart.birthLord)
    assertEquals(20.0, venusStart.balanceYears, 0.001)
  }

  @Test
  fun subPeriodsHierarchyProducesNineChildrenAndActiveFourLevelChain() {
    val summary = VimshottariDashaEngine.calculateFromMoonLongitude(0.0, birthEpoch)
    val firstMaha = summary.mahadashas.first()
    assertEquals(DashaLord.KETU, firstMaha.lord)

    val antars = VimshottariDashaEngine.subPeriods(firstMaha, DashaLevel.ANTARDASHA)
    assertEquals(9, antars.size)
    assertEquals(DashaLord.KETU, antars.first().lord)
    assertEquals(DashaLord.MERCURY, antars.last().lord)

    val shukshmas = VimshottariDashaEngine.subPeriods(antars.first(), DashaLevel.SHUKSHMA)
    assertEquals(9, shukshmas.size)

    val prans = VimshottariDashaEngine.subPeriods(shukshmas.first(), DashaLevel.PRAN)
    assertEquals(9, prans.size)

    val probe = birthEpoch + (3L * 365L * 86_400_000L) // 3 years after birth
    val chain = VimshottariDashaEngine.activeChain(summary, probe)
    assertEquals(4, chain.size)
    assertEquals(DashaLevel.MAHADASHA, chain[0].level)
    assertEquals(DashaLevel.ANTARDASHA, chain[1].level)
    assertEquals(DashaLevel.SHUKSHMA, chain[2].level)
    assertEquals(DashaLevel.PRAN, chain[3].level)
    assertTrue(chain.all { it.isActiveAt(probe) })
  }
}
