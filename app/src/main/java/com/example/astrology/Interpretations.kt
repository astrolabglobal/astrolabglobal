package com.example.astrology

/**
 * Curated classical and modern astrological delineations for signs, houses, planets, and aspects.
 */
object Interpretations {

  fun houseTheme(house: Int): Pair<String, String> = when (house) {
    1 -> "Bhava I · Tanu (Lagna)" to "Vitality, temperament, physical appearance, and the threshold through which you meet the world."
    2 -> "Bhava II · Dhana" to "Material grounding, family lineage, speech, values, and what sustains your sense of security."
    3 -> "Bhava III · Sahaja" to "Courage, everyday speech, writing, siblings, short journeys, and immediate curiosity."
    4 -> "Bhava IV · Sukha" to "Heart peace, home sanctuary, mother, ancestral roots, and emotional foundation."
    5 -> "Bhava V · Putra" to "Joy, creative intellect, romance, children, mantra, and unguarded self-expression."
    6 -> "Bhava VI · Ari" to "Daily discipline, health, service, skill refinement, and overcoming obstacles."
    7 -> "Bhava VII · Kalatra" to "Committed mirrors, marriage, open alliances, contracts, and the art of mutuality."
    8 -> "Bhava VIII · Randhra" to "Hidden knowledge, trust, longevity, intimacy, inheritance, and deep metamorphosis."
    9 -> "Bhava IX · Dharma" to "Higher fortune, teachers, philosophy, pilgrimage, and the search for guiding truth."
    10 -> "Bhava X · Karma" to "Public legacy, reputation, career summit, authority, and visible contribution to the world."
    11 -> "Bhava XI · Labha" to "Gains, friendships, collectives, shared ideals, and long-horizon aspirations."
    else -> "Bhava XII · Vyaya" to "Solitude, dreams, unseen patterns, liberation (moksha), and restorative quiet."
  }

  fun planetInSignSummary(pos: PlanetPosition): String {
    val retrogradeNote = if (pos.isRetrograde) {
      " Turning retrograde, this placement turns its energy inward—favoring revision, reflection, and unconventional mastery."
    } else {
      ""
    }
    val base = when (pos.planet) {
      Planet.SUN -> "Your core vitality shines through ${pos.sign.displayName} (${pos.sign.element.displayName} · ${pos.sign.modality.displayName}). Expressing ${pos.sign.keywords.lowercase()} replenishes your sense of purpose and identity."
      Planet.MOON -> "Emotional instinct settles in ${pos.sign.displayName}. You find safety and restoration through ${pos.sign.keywords.lowercase()}, processing feelings via ${pos.sign.element.displayName.lowercase()} awareness."
      Planet.MERCURY -> "Perception and speech are colored by ${pos.sign.displayName}. Thoughts naturally organize around ${pos.sign.keywords.lowercase()}, shaping how you listen, synthesize, and articulate ideas."
      Planet.VENUS -> "Attraction and aesthetic taste resonate with ${pos.sign.displayName}. You value bonds and creative work that embody ${pos.sign.keywords.lowercase()}."
      Planet.MARS -> "Drive and courage mobilize in the style of ${pos.sign.displayName}. When pursuing goals, you draw on ${pos.sign.keywords.lowercase()} to overcome resistance."
      Planet.JUPITER -> "Growth, luck, and philosophical breadth open through ${pos.sign.displayName}. Expansion arrives whenever you lean into ${pos.sign.keywords.lowercase()}."
      Planet.SATURN -> "Discipline, maturity, and enduring craft take shape in ${pos.sign.displayName}. Time rewards patient structure around ${pos.sign.keywords.lowercase()}."
      Planet.URANUS -> "Original insight and liberation awaken through ${pos.sign.displayName}, challenging stale habits with ${pos.sign.keywords.lowercase()}."
      Planet.NEPTUNE -> "Imagination, empathy, and creative longing drift through ${pos.sign.displayName}, dissolving rigid edges into subtle symbolism."
      Planet.PLUTO -> "Deep transformation and resilience work beneath the surface of ${pos.sign.displayName}, asking for fearless honesty and renewal."
      Planet.NORTH_NODE -> "Rahu draws your evolutionary focus toward ${pos.sign.vedicName} (${pos.sign.displayName}), inviting bold growth through ${pos.sign.keywords.lowercase()}."
      Planet.SOUTH_NODE -> "Ketu anchors innate past mastery in ${pos.sign.vedicName} (${pos.sign.displayName}), fostering quiet detachment, sharp intuition, and spiritual insight."
      Planet.CHIRON -> "Sensitivity and eventual healing wisdom gather in ${pos.sign.displayName}. Tender experiences here ripen into medicine you offer others."
      Planet.ASCENDANT -> "The eastern horizon (Lagna) rises in ${pos.sign.vedicName} (${pos.sign.displayName}), setting ${pos.sign.ruler} as your Lagna Lord."
      Planet.MIDHEAVEN -> "The zenith culminates in ${pos.sign.vedicName} (${pos.sign.displayName}), highlighting public vocation and legacy shaped by ${pos.sign.keywords.lowercase()}."
    }
    return base + retrogradeNote
  }

  fun aspectDelineation(aspect: ChartAspect): String {
    val timing = if (aspect.isApplying) {
      "This aspect is applying—its momentum is actively building toward exactness."
    } else {
      "This aspect is separating—its lesson is already integrating into awareness."
    }
    val dynamic = when (aspect.type) {
      AspectType.CONJUNCTION ->
        "${aspect.labelA} merges directly with ${aspect.labelB}, amplifying both archetypes into a single unmistakable channel."
      AspectType.OPPOSITION ->
        "${aspect.labelA} stands across the wheel from ${aspect.labelB}, asking you to weave two distinct perspectives into balanced proportion."
      AspectType.TRINE ->
        "${aspect.labelA} flows harmoniously with ${aspect.labelB}, creating natural ease, mutual reinforcement, and creative grace."
      AspectType.SQUARE ->
        "${aspect.labelA} meets ${aspect.labelB} at a sharp 90° angle, sparking dynamic tension that motivates concrete breakthroughs."
      AspectType.SEXTILE ->
        "${aspect.labelA} resonates cleanly with ${aspect.labelB}, opening a responsive opportunity whenever you engage it intentionally."
      AspectType.QUINCUNX ->
        "${aspect.labelA} stands in an awkward 150° relationship to ${aspect.labelB}, inviting delicate adjustment and inventive compromise."
    }
    return "$dynamic $timing"
  }

  fun planetColorHex(planet: Planet): Long = when (planet) {
    Planet.SUN -> 0xFFB06D0D
    Planet.MOON -> 0xFF3A5A6B
    Planet.MERCURY -> 0xFF14754B
    Planet.VENUS -> 0xFFA6465C
    Planet.MARS -> 0xFFB83B2A
    Planet.JUPITER -> 0xFF9C6B10
    Planet.SATURN -> 0xFF3F574A
    Planet.NORTH_NODE -> 0xFF28695B
    Planet.SOUTH_NODE -> 0xFF8C532E
    Planet.URANUS -> 0xFF1E7080
    Planet.NEPTUNE -> 0xFF2E5C94
    Planet.PLUTO -> 0xFF7D3B5E
    Planet.CHIRON -> 0xFF2D6E48
    Planet.ASCENDANT -> 0xFF1A5C40
    Planet.MIDHEAVEN -> 0xFF1A5C40
  }

  fun elementColorHex(element: Element): Long = when (element) {
    Element.FIRE -> 0xFFC0532B
    Element.EARTH -> 0xFF4A7B2E
    Element.AIR -> 0xFF277585
    Element.WATER -> 0xFF3A6BA3
  }
}
