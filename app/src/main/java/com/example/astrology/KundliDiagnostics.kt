package com.example.astrology

enum class LifeConcern(
  val title: String,
  val subtitle: String,
  val primaryHouses: List<Int>,
  val keyPlanets: List<Planet>,
  val solutionPhase1: String,
  val solutionPhase2: String,
  val solutionPhase3: String,
  val titleHindi: String = "",
  val subtitleHindi: String = "",
) {
  CAREER(
    title = "Career & Business",
    subtitle = "Growth, job delays, direction & recognition",
    primaryHouses = listOf(10, 6, 11),
    keyPlanets = listOf(Planet.SUN, Planet.SATURN, Planet.MERCURY),
    solutionPhase1 = "Stabilize daily work discipline and eliminate scattered commitments before launching new ventures.",
    solutionPhase2 = "Align major career decisions and launches with favorable weekday & Hora timing linked to your 10th house lord.",
    solutionPhase3 = "Strengthen Surya and Shani through morning sunlight routines, consistent accountability, and mentoring juniors.",
    titleHindi = "करियर और व्यवसाय",
    subtitleHindi = "प्रगति, नौकरी में देरी, सही दिशा और सम्मान",
  ),
  RELATIONSHIPS(
    title = "Marriage & Relationships",
    subtitle = "Compatibility, delays, harmony & trust",
    primaryHouses = listOf(7, 5, 2),
    keyPlanets = listOf(Planet.VENUS, Planet.MOON, Planet.JUPITER),
    solutionPhase1 = "Diagnose recurring emotional reaction loops before attempting to change your partner or timeline.",
    solutionPhase2 = "Build deliberate listening rituals and revisit compatibility patterns against your 7th house and Navamsha themes.",
    solutionPhase3 = "Nurture Shukra and Chandra balance through gratitude practices, calm Friday reflections, and shared creative beauty.",
    titleHindi = "विवाह और रिश्ते",
    subtitleHindi = "अनुकूलता, विवाह में देरी, सामंजस्य और विश्वास",
  ),
  FINANCE(
    title = "Finance & Wealth",
    subtitle = "Savings, debt relief, stability & income",
    primaryHouses = listOf(2, 11, 8),
    keyPlanets = listOf(Planet.JUPITER, Planet.VENUS, Planet.MERCURY),
    solutionPhase1 = "Audit recurring leaks, sudden obligations, and emotional spending linked to 2nd and 8th house triggers.",
    solutionPhase2 = "Establish structured automated savings and clear documentation prior to taking leveraged risks.",
    solutionPhase3 = "Strengthen Guru and Budha clarity through ethical budgeting, lifelong skill investment, and steady generosity.",
    titleHindi = "धन और वित्त",
    subtitleHindi = "बचत, कर्ज से राहत, स्थिरता और आय",
  ),
  HEALTH(
    title = "Health & Vitality",
    subtitle = "Energy, fatigue, stress & recovery",
    primaryHouses = listOf(1, 6, 8),
    keyPlanets = listOf(Planet.SUN, Planet.MOON, Planet.MARS),
    solutionPhase1 = "Honor sleep regularity, hydration, and gentle recovery—consult qualified medical professionals alongside astrological insight.",
    solutionPhase2 = "Track energy dips against lunar Tithi cycles and your Lagna lord's pacing so exertion matches capacity.",
    solutionPhase3 = "Balance Mangal and Surya vitality with morning movement, breathwork, and steady seasonal nourishment.",
    titleHindi = "स्वास्थ्य और ऊर्जा",
    subtitleHindi = "शक्ति, थकान, तनाव और स्वास्थ्य लाभ",
  ),
  EDUCATION(
    title = "Education & Focus",
    subtitle = "Exams, clarity, memory & higher study",
    primaryHouses = listOf(4, 5, 9),
    keyPlanets = listOf(Planet.MERCURY, Planet.JUPITER, Planet.MOON),
    solutionPhase1 = "Reduce digital distraction and establish a quiet, distraction-free study sanctuary anchored to your 4th house.",
    solutionPhase2 = "Break complex subjects into structured daily modules guided by active recall and mentorship.",
    solutionPhase3 = "Support Budha and Guru concentration through morning reading, journaling, and steady revision before deadlines.",
    titleHindi = "शिक्षा और एकाग्रता",
    subtitleHindi = "परीक्षा, स्पष्टता, स्मरण शक्ति और उच्च शिक्षा",
  ),
  FAMILY(
    title = "Family & Mental Peace",
    subtitle = "Home harmony, restlessness & emotional ease",
    primaryHouses = listOf(4, 2, 12),
    keyPlanets = listOf(Planet.MOON, Planet.JUPITER, Planet.SATURN),
    solutionPhase1 = "Create intentional silence and clear emotional boundaries around sensitive household discussions.",
    solutionPhase2 = "Notice how Rahu/Ketu or Moon transits amplify inner restlessness before reacting externally.",
    solutionPhase3 = "Ground Chandra peace with evening wind-down rituals, nature walks, and compassionate communication with elders.",
    titleHindi = "परिवार और मानसिक शांति",
    subtitleHindi = "घर में सुख-शांति, बेचैनी और भावनात्मक संतुलन",
  ),
  LEGAL_PROPERTY(
    title = "Property & Legal Matters",
    subtitle = "Disputes, land, contracts & resolution",
    primaryHouses = listOf(4, 6, 12),
    keyPlanets = listOf(Planet.MARS, Planet.SATURN, Planet.MERCURY),
    solutionPhase1 = "Organize every written agreement, date, and obligation calmly before initiating confrontation or filings.",
    solutionPhase2 = "Engage qualified legal counsel and pace negotiations patiently according to Shani's long-term rhythm.",
    solutionPhase3 = "Temper Mangal impulsiveness with measured communication, transparency, and fair compromise where possible.",
    titleHindi = "संपत्ति और कानूनी मामले",
    subtitleHindi = "विवाद, भूमि, अनुबंध और समाधान",
  ),
}

data class ConcernDiagnosis(
  val concern: LifeConcern,
  val primaryFindings: List<String>,
  val pressureFactors: List<String>,
  val actionSteps: List<String>,
)

data class DiagnosisReport(
  val chartName: String,
  val lagnaLabel: String,
  val moonLabel: String,
  val userNote: String,
  val items: List<ConcernDiagnosis>,
)

object KundliDiagnostics {

  fun generateReport(
    chart: AstroChart,
    selectedConcerns: List<LifeConcern>,
    userNote: String,
  ): DiagnosisReport {
    val lagna = chart.rising
    val moon = chart.moon
    val lagnaLabel = if (lagna != null) "${lagna.sign.vedicName} (${lagna.sign.displayName})" else "—"
    val moonLabel = if (moon != null) "${moon.sign.vedicName} · ${moon.nakshatra.displayName} (P${moon.pada})" else "—"

    val diagnoses = selectedConcerns.map { concern ->
      val findings = mutableListOf<String>()
      val pressures = mutableListOf<String>()

      for (houseNum in concern.primaryHouses) {
        val cusp = chart.houses.firstOrNull { it.houseNumber == houseNum }
        val occupants = chart.planets.filter {
          it.house == houseNum && it.planet != Planet.ASCENDANT && it.planet != Planet.MIDHEAVEN
        }
        if (cusp != null) {
          if (occupants.isEmpty()) {
            findings.add("Bhava $houseNum (${cusp.sign.vedicName}) is unoccupied; results are guided by its lord, ${cusp.sign.ruler}.")
          } else {
            val occStr = occupants.joinToString(", ") {
              "${it.planet.vedicName}${if (it.isRetrograde) " (R)" else ""} at ${it.degreeInt}°"
            }
            findings.add("Bhava $houseNum (${cusp.sign.vedicName}) holds $occStr.")
          }
          for (occ in occupants) {
            if (occ.planet in listOf(Planet.SATURN, Planet.NORTH_NODE, Planet.SOUTH_NODE)) {
              pressures.add("${occ.planet.vedicName} in Bhava $houseNum asks for patience, clearing root habits, and steady discipline.")
            } else if (occ.isRetrograde) {
              pressures.add("${occ.planet.vedicName} (Retrograde) in Bhava $houseNum points to revisiting past decisions before advancing.")
            }
          }
        }
      }

      for (kp in concern.keyPlanets) {
        val pos = chart.planets.firstOrNull { it.planet == kp }
        if (pos != null) {
          val retroTag = if (pos.isRetrograde) ", Vakri (R)" else ""
          findings.add("Key indicator ${kp.vedicName} (${kp.displayName}) sits in Bhava ${pos.house} in ${pos.sign.vedicName} · ${pos.nakshatra.displayName}$retroTag.")
        }
      }

      if (pressures.isEmpty()) {
        pressures.add("No heavy malefic congestion sits directly on the primary houses—progress depends mainly on consistent timing and execution.")
      }

      ConcernDiagnosis(
        concern = concern,
        primaryFindings = findings.distinct().take(4),
        pressureFactors = pressures.distinct().take(3),
        actionSteps = listOf(
          concern.solutionPhase1,
          concern.solutionPhase2,
          concern.solutionPhase3,
        ),
      )
    }

    return DiagnosisReport(
      chartName = chart.meta.name,
      lagnaLabel = lagnaLabel,
      moonLabel = moonLabel,
      userNote = userNote.trim(),
      items = diagnoses,
    )
  }
}
