package com.example.tarot

enum class TarotArcana(val displayName: String) {
  MAJOR("Major Arcana"),
  WANDS("Wands · अग्नि"),
  CUPS("Cups · जल"),
  SWORDS("Swords · वायु"),
  PENTACLES("Pentacles · पृथ्वी"),
}

data class TarotCard(
  val id: Int,
  val name: String,
  val hindiName: String,
  val arcana: TarotArcana,
  val numberLabel: String,
  val element: String,
  val zodiacOrPlanet: String,
  val keywords: String,
  val uprightMeaning: String,
  val reversedMeaning: String,
  val loveGuidance: String,
  val careerGuidance: String,
  val yesNoEnergy: String,
)

enum class TarotSpread(
  val title: String,
  val hindiTitle: String,
  val positions: List<String>,
) {
  DAILY_ONE(
    title = "Daily 1-Card Pull",
    hindiTitle = "दैनिक 1 कार्ड मार्गदर्शन",
    positions = listOf("Today's Core Message"),
  ),
  THREE_TIME(
    title = "Past · Present · Future",
    hindiTitle = "भूत · वर्तमान · भविष्य",
    positions = listOf("Past Influence", "Present Energy", "Likely Future"),
  ),
  LOVE(
    title = "Love & Relationship",
    hindiTitle = "प्रेम एवं संबंध",
    positions = listOf("Your Energy", "Partner's Energy", "Relationship Outcome"),
  ),
  CAREER(
    title = "Career & Wealth",
    hindiTitle = "करियर एवं धन",
    positions = listOf("Current Path", "Key Challenge", "Growth Outcome"),
  ),
  CELTIC_FIVE(
    title = "5-Card Deep Insight",
    hindiTitle = "गहन 5 कार्ड विश्लेषण",
    positions = listOf("Core Situation", "Crossing Challenge", "Hidden Foundation", "Near Future", "Final Outcome"),
  ),
}

object TarotDeckData {

  private fun major(
    id: Int,
    num: String,
    name: String,
    hi: String,
    element: String,
    astro: String,
    kw: String,
    up: String,
    rev: String,
    love: String,
    career: String,
    yn: String,
  ) = TarotCard(id, name, hi, TarotArcana.MAJOR, num, element, astro, kw, up, rev, love, career, yn)

  private fun minor(
    id: Int,
    arcana: TarotArcana,
    rank: String,
    suitName: String,
    hiSuit: String,
    element: String,
    astro: String,
    kw: String,
    up: String,
    rev: String,
    love: String,
    career: String,
    yn: String,
  ) = TarotCard(
    id = id,
    name = "$rank of $suitName",
    hindiName = "$rank ($hiSuit)",
    arcana = arcana,
    numberLabel = rank,
    element = element,
    zodiacOrPlanet = astro,
    keywords = kw,
    uprightMeaning = up,
    reversedMeaning = rev,
    loveGuidance = love,
    careerGuidance = career,
    yesNoEnergy = yn,
  )

  val ALL_78_CARDS: List<TarotCard> by lazy {
    listOf(
      // ===== 22 MAJOR ARCANA =====
      major(0, "0", "The Fool", "मूर्ख / नई शुरुआत", "Air", "Uranus", "New beginnings, leap of faith, innocence", "A fresh chapter opens. Trust life, step forward with curiosity, and embrace unplanned adventure.", "Recklessness, hesitation, or ignoring red flags. Pause to look before leaping.", "Spontaneous romance or fresh start free from past baggage.", "New role, startup idea, or bold creative direction.", "Yes"),
      major(1, "I", "The Magician", "जादूगर / संकल्प शक्ति", "Air", "Mercury", "Manifestation, willpower, skill, action", "You hold every resource needed to turn intention into reality. Focus your mind and act decisively.", "Scattered energy, manipulation, or untapped talent waiting for discipline.", "Magnetic chemistry and clear, honest communication spark attraction.", "Strong leadership, deal-making, and successful project launch.", "Yes"),
      major(2, "II", "The High Priestess", "महापुजारिन / अंतर्ज्ञान", "Water", "Moon", "Intuition, mystery, inner wisdom, silence", "Trust your quiet gut instinct over loud noise. Secrets or deeper truths will surface naturally.", "Ignoring intuition, gossip, or emotional disconnection from inner guidance.", "Deep unspoken bond; take time to understand feelings beneath the surface.", "Observe carefully before signing; creative or research work excels.", "Maybe"),
      major(3, "III", "The Empress", "महारानी / समृद्धि", "Earth", "Venus", "Abundance, nurturing, fertility, beauty", "Growth, warmth, and creative abundance flourish around you. Care for yourself and those you love.", "Burnout from over-giving, creative block, or neglecting self-care.", "Flourishing affection, sensual harmony, comfort, and family blessings.", "Business growth, artistic triumph, and steady material prosperity.", "Yes"),
      major(4, "IV", "The Emperor", "सम्राट / अनुशासन", "Fire", "Aries", "Authority, structure, protection, order", "Establish clear boundaries and disciplined systems. Steady leadership builds lasting security.", "Rigidity, control issues, or struggling against authority figures.", "Stable, protective commitment needing warmth alongside structure.", "Promotion, business authority, strong strategy, and financial order.", "Yes"),
      major(5, "V", "The Hierophant", "गुरु / परंपरा", "Earth", "Taurus", "Wisdom, tradition, mentorship, ethics", "Follow proven wisdom, honor commitments, or seek guidance from an authentic teacher or mentor.", "Breaking free from outdated norms, rigid dogma, or questioning authority.", "Traditional values, engagement, marriage, or spiritually aligned bond.", "Trusted institution, formal education, or respected advisory role.", "Maybe"),
      major(6, "VI", "The Lovers", "प्रेमी / सद्भाव और चुनाव", "Air", "Gemini", "Union, alignment, meaningful choice, love", "Heartfelt alignment between values and relationships. Choose what honors your highest integrity.", "Misalignment, indecision, temptation, or strained values between partners.", "Soulful connection, deep mutual respect, or pivotal relationship choice.", "Successful partnership or aligning work with personal passion.", "Yes"),
      major(7, "VII", "The Chariot", "रथ / विजय और गति", "Water", "Cancer", "Determination, victory, momentum, control", "Harness opposing forces with focus and discipline. Determination brings swift victory and progress.", "Loss of direction, impatience, or trying to force outcomes recklessly.", "Move forward intentionally; balance heart and mind in dating or goals.", "Rapid advancement, travel for work, and conquering tough competition.", "Yes"),
      major(8, "VIII", "Strength", "शक्ति / धैर्य और साहस", "Fire", "Leo", "Inner courage, compassion, patience, grace", "Gentle courage tames every fear. Calm persistence and empathy achieve more than force.", "Self-doubt, impatience, or feeling drained by emotional challenges.", "Healing compassion, patience, and deep loyalty strengthen your bond.", "Influence through poise, mastering pressure, and steady confidence.", "Yes"),
      major(9, "IX", "The Hermit", "संन्यासी / आत्मचिंतन", "Earth", "Virgo", "Solitude, reflection, inner light, truth", "Step back from distractions to seek clarity within. Quiet study reveals the exact next step.", "Isolation, stubbornness, or refusing helpful support from loved ones.", "Reflect on what you truly seek before rushing into new promises.", "Independent mastery, strategic planning, mentorship, or deep research.", "Maybe"),
      major(10, "X", "Wheel of Fortune", "भाग्य चक्र / परिवर्तन", "Fire", "Jupiter", "Cycles, destiny, luck, turning point", "Karmic momentum turns in your favor. Stay adaptable as fortunate opportunities arrive unexpectedly.", "Temporary delays, resistance to change, or repeating an old cycle.", "Fated meeting or new phase of growth entering your love life.", "Lucky break, market upswing, promotion, or timely pivot.", "Yes"),
      major(11, "XI", "Justice", "न्याय / कर्म और सत्य", "Air", "Libra", "Fairness, truth, karma, accountability", "Balanced outcomes arrive based on honest effort and karmic truth. Weigh facts objectively.", "Unfairness, avoiding responsibility, or delayed legal/contractual clarity.", "Honesty and mutual fairness restore harmony in partnerships.", "Fair contract, legal resolution, ethical success, and clear appraisal.", "Maybe"),
      major(12, "XII", "The Hanged Man", "लटका पुरुष / समर्पण", "Water", "Neptune", "Pause, surrender, new perspective, letting go", "Waiting brings deeper wisdom than rushing. Release resistance and view the situation from a fresh angle.", "Stalling, martyrdom, or resisting a necessary pause or sacrifice.", "Pause chasing answers; give space for clarity to ripen naturally.", "Delay before breakthrough; reconsider strategy rather than forcing action.", "Maybe"),
      major(13, "XIII", "Death", "मृत्यु / रूपांतरण", "Water", "Scorpio", "Transformation, closure, rebirth, renewal", "An outdated chapter closes cleanly so a far stronger rebirth can emerge. Embrace release without fear.", "Clinging to the past, fear of change, or delayed closure.", "Deep renewal or releasing unhealthy patterns to invite true love.", "Career pivot, closing a dead-end role, or profound reinvention.", "No"),
      major(14, "XIV", "Temperance", "संयम / संतुलन", "Fire", "Sagittarius", "Harmony, moderation, healing, alchemy", "Blend patience, calm action, and moderation. Peaceful integration creates lasting well-being.", "Excess, impatience, or emotional imbalance pulling focus away.", "Balanced give-and-take, patient healing, and harmonious flow.", "Steady collaboration, sustainable pacing, and wise resource balance.", "Yes"),
      major(15, "XV", "The Devil", "मोह / बंधन", "Earth", "Capricorn", "Attachment, temptation, shadow, awareness", "Examine habits, fears, or toxic attachments limiting your freedom. Awareness unlocks liberation.", "Breaking free from unhealthy cycles, reclaiming power, and detoxing.", "Intense passion or unhealthy dependency; establish honest boundaries.", "Avoid greed, shortcuts, or feeling trapped solely by money.", "No"),
      major(16, "XVI", "The Tower", "मीनार / आकस्मिक परिवर्तन", "Fire", "Mars", "Sudden shift, revelation, awakening, release", "Illusions built on shaky ground clear suddenly to make room for genuine truth and stronger foundations.", "Resisting inevitable upheaval or narrowly averting a major shock.", "Sudden truth clears confusion; rebuild only on authentic honesty.", "Unexpected restructuring leading long-term toward greater freedom.", "No"),
      major(17, "XVII", "The Star", "तारा / आशा और उपचार", "Air", "Aquarius", "Hope, renewal, faith, inspiration", "Calm healing light follows a storm. Your wishes are quietly aligning with the universe.", "Temporary discouragement, fading faith, or forgetting your worth.", "Renewed trust, soulmate serenity, and hopeful emotional healing.", "Inspired vision, recognition, creative breakthrough, and fresh optimism.", "Yes"),
      major(18, "XVIII", "The Moon", "चंद्रमा / भ्रम और स्वप्न", "Water", "Pisces", "Intuition, uncertainty, dreams, illusion", "Not everything is visible yet. Navigate gently, check facts carefully, and listen to recurring dreams.", "Confusion lifting, truth revealed, or overcoming irrational anxiety.", "Avoid assumptions or unspoken fears; seek calm, transparent talks.", "Read fine print closely; wait for fog to clear before big risks.", "No"),
      major(19, "XIX", "The Sun", "सूर्य / आनंद और सफलता", "Fire", "Sun", "Joy, vitality, clarity, success, truth", "Warm radiance, clear success, and genuine joy surround you. Step forward openly and celebrate progress.", "Temporary cloudiness, delayed joy, or dimming your own brightness.", "Radiant happiness, loyalty, celebration, and joyful affection.", "Prominent success, recognition, vibrant profits, and clear victories.", "Yes"),
      major(20, "XX", "Judgement", "निर्णय / आत्म-जागरण", "Fire", "Pluto", "Awakening, calling, forgiveness, rebirth", "A higher calling invites you to forgive the past, learn every lesson, and rise into your true purpose.", "Self-criticism, ignoring an inner wake-up call, or unresolved regret.", "Reconciliation, honest forgiveness, or stepping into a higher commitment.", "Meaningful career awakening, second chance, or major milestone.", "Yes"),
      major(21, "XXI", "The World", "विश्व / पूर्णता", "Earth", "Saturn", "Completion, mastery, wholeness, travel", "A major cycle completes successfully with harmony and wisdom. Celebrate mastery and prepare for the next summit.", "Unfinished loose ends, delayed closure, or fearing final steps.", "Fulfilling harmony, long-term commitment, or exciting global journey.", "Major achievement, international expansion, graduation, or full reward.", "Yes"),

      // ===== 14 WANDS (FIRE) =====
      minor(22, TarotArcana.WANDS, "Ace", "Wands", "छड़ी", "Fire", "Fire Energy", "Spark, passion, new venture, energy", "Burst of creative inspiration and bold energy. Act promptly on the idea lighting you up.", "False starts, creative fatigue, or hesitant motivation.", "Exciting romantic spark or renewed passion.", "Fresh business launch, promotion idea, or inspired initiative.", "Yes"),
      minor(23, TarotArcana.WANDS, "Two", "Wands", "छड़ी", "Fire", "Mars in Aries", "Planning, future vision, expansion", "Look beyond your comfort zone and map ambitious long-term plans with confidence.", "Fear of the unknown, playing small, or disorganized plans.", "Exploring future horizons together or considering new horizons.", "Global outlook, strategic planning, and expansion opportunities.", "Yes"),
      minor(24, TarotArcana.WANDS, "Three", "Wands", "छड़ी", "Fire", "Sun in Aries", "Progress, foresight, waiting for results", "Your efforts are underway and beginning to bear fruit. Think bigger as ships approach shore.", "Delays, frustration, or overly narrow expectations.", "Promising growth and future travel or shared goals.", "International trade, scaling ventures, and rewarding momentum.", "Yes"),
      minor(25, TarotArcana.WANDS, "Four", "Wands", "छड़ी", "Fire", "Venus in Aries", "Celebration, harmony, home, milestone", "Joyful milestone, family warmth, and well-earned stability invite gratitude and celebration.", "Minor domestic tension, postponed event, or feeling unsettled.", "Engagement, wedding, anniversary, or happy home foundation.", "Team triumph, launch celebration, and supportive workplace.", "Yes"),
      minor(26, TarotArcana.WANDS, "Five", "Wands", "छड़ी", "Fire", "Saturn in Leo", "Competition, friction, scattered debate", "Healthy competition tests your ideas. Stay focused instead of getting dragged into petty ego clashes.", "Avoiding conflict, inner tension, or finding peaceful compromise.", "Minor misunderstandings needing calm listening over pride.", "Competitive market; stand out through clear skill, not drama.", "No"),
      minor(27, TarotArcana.WANDS, "Six", "Wands", "छड़ी", "Fire", "Jupiter in Leo", "Victory, recognition, public praise", "Hard work earns public acclaim and proud momentum. Accept praise graciously and keep inspiring others.", "Delayed recognition, self-doubt, or bruised ego.", "Confidence shines; proud milestones shared with loved ones.", "Promotion, award, client acclaim, and strong career win.", "Yes"),
      minor(28, TarotArcana.WANDS, "Seven", "Wands", "छड़ी", "Fire", "Mars in Leo", "Perseverance, defense, standing firm", "Hold your ground calmly against critics or challenges. Your conviction keeps you ahead.", "Feeling overwhelmed, backing down, or picking needless battles.", "Protect relationship boundaries from outside interference.", "Defending your vision and maintaining hard-earned market lead.", "Maybe"),
      minor(29, TarotArcana.WANDS, "Eight", "Wands", "छड़ी", "Fire", "Mercury in Sagittarius", "Speed, news, rapid progress, travel", "Swift movement, timely messages, and fast alignment sweep delays away. Stay ready to act.", "Slowdowns, miscommunication, or chaotic rushing.", "Rapid romantic momentum, joyful messages, or travel together.", "Fast approvals, quick sales, travel, and smooth execution.", "Yes"),
      minor(30, TarotArcana.WANDS, "Nine", "Wands", "छड़ी", "Fire", "Moon in Sagittarius", "Resilience, grit, last stretch", "You are nearly at the finish line. Guard your energy wisely and keep steady perseverance.", "Exhaustion, defensiveness, or wanting to quit too soon.", "Patience after past hurt; let trust rebuild gradually.", "Final push before reward—delegate wisely to avoid burnout.", "Yes"),
      minor(31, TarotArcana.WANDS, "Ten", "Wands", "छड़ी", "Fire", "Saturn in Sagittarius", "Burden, responsibility, overload", "Success has piled on extra weight. Simplify commitments, delegate tasks, and protect your rest.", "Releasing needless duties or nearing burnout under strain.", "Don't carry every emotional duty alone—share the load.", "Overwork warning; prioritize high-value work and drop clutter.", "No"),
      minor(32, TarotArcana.WANDS, "Page", "Wands", "छड़ी", "Fire", "Earth of Fire", "Curiosity, message, youthful spark", "Playful curiosity and exciting news invite experimentation and creative discovery.", "Scattered focus, immature reactions, or stalled creative spark.", "Flirty fresh energy and fun spontaneous connection.", "New skill, internship, creative spark, or exciting inquiry.", "Yes"),
      minor(33, TarotArcana.WANDS, "Knight", "Wands", "छड़ी", "Fire", "Fire of Fire", "Bold action, adventure, passion", "Charge forward with fearless enthusiasm and charismatic passion—just mind the long-term details.", "Impatience, recklessness, or hot-and-cold follow-through.", "Passionate pursuit that benefits from steady consistency.", "Fast expansion, sales momentum, travel, and brave launches.", "Yes"),
      minor(34, TarotArcana.WANDS, "Queen", "Wands", "छड़ी", "Fire", "Water of Fire", "Confidence, warmth, magnetic leader", "Lead with vibrant warmth, authenticity, and joyful self-belief. Others naturally rally around you.", "Jealousy, insecurity, or demanding attention defensively.", "Radiant, loyal passion and magnetic self-assurance.", "Inspiring executive presence, entrepreneurship, and influence.", "Yes"),
      minor(35, TarotArcana.WANDS, "King", "Wands", "छड़ी", "Fire", "Air of Fire", "Visionary leader, courage, mastery", "Think big and guide boldly with integrity. Your visionary drive turns ambitious concepts into reality.", "Impulsiveness, arrogance, or rigid micromanagement.", "Protective, generous partner with big shared dreams.", "Founder mindset, executive triumph, and decisive strategy.", "Yes"),

      // ===== 14 CUPS (WATER) =====
      minor(36, TarotArcana.CUPS, "Ace", "Cups", "कप", "Water", "Water Energy", "New love, compassion, emotional renewal", "Hearts open to fresh love, peace, forgiveness, and deep emotional fulfillment.", "Bottled emotions, blocked affection, or needing self-love first.", "New love, deep renewal, or heartfelt reconciliation.", "Creative joy, emotionally fulfilling work, and warm teamwork.", "Yes"),
      minor(37, TarotArcana.CUPS, "Two", "Cups", "कप", "Water", "Venus in Cancer", "Partnership, mutual respect, union", "Balanced harmony, heartfelt understanding, and mutual devotion unite two paths gracefully.", "Imbalance, misunderstanding, or strained trust.", "Soulful mutual attraction, harmony, and sincere bond.", "Win-win business partnership and harmonious collaboration.", "Yes"),
      minor(38, TarotArcana.CUPS, "Three", "Cups", "कप", "Water", "Mercury in Cancer", "Friendship, joy, reunion, celebration", "Gather with supportive friends and family to celebrate shared joy, laughter, and gratitude.", "Gossip, overindulgence, or feeling left out of a circle.", "Warm social joy, reunion, or supportive friends uplifting love.", "Happy team milestone, networking success, and creative collaboration.", "Yes"),
      minor(39, TarotArcana.CUPS, "Four", "Cups", "कप", "Water", "Moon in Cancer", "Apathy, contemplation, missed gift", "Look up from frustration—an overlooked blessing or fresh opportunity stands right beside you.", "Renewed interest, waking up from boredom, and choosing gratitude.", "Emotional withdrawal; speak openly instead of shutting down.", "Feeling uninspired; refresh perspective before quitting.", "No"),
      minor(40, TarotArcana.CUPS, "Five", "Cups", "कप", "Water", "Mars in Scorpio", "Grief, disappointment, perspective", "Honor disappointment briefly, then turn toward the two upright cups still offering love and hope.", "Acceptance, healing, and moving forward with gratitude.", "Releasing lingering regret to notice present care and healing.", "Setback teaches valuable insight—salvage working strengths.", "No"),
      minor(41, TarotArcana.CUPS, "Six", "Cups", "कप", "Water", "Sun in Scorpio", "Nostalgia, kindness, childhood warmth", "Sweet memories, simple kindness, or a return from the past brings gentle comfort.", "Stuck in nostalgia or struggling to mature past old chapters.", "Kindness, sweet reunion, or innocent heartfelt affection.", "Helpful mentor, familiar ally, or joyful creative roots.", "Yes"),
      minor(42, TarotArcana.CUPS, "Seven", "Cups", "कप", "Water", "Venus in Scorpio", "Choices, fantasy, illusion, dreams", "Many sparkling options beckon—ground dreams in reality and pick the path with true substance.", "Clarity returning, overcoming illusion, and choosing decisively.", "Distinguish fantasy from real commitment before investing deeply.", "Avoid shiny distractions; evaluate ROI and facts cleanly.", "Maybe"),
      minor(43, TarotArcana.CUPS, "Eight", "Cups", "कप", "Water", "Saturn in Pisces", "Walking away, deeper meaning, quest", "Outgrowing what no longer nourishes your soul takes courage. Step calmly toward greater truth.", "Fear of leaving, lingering in unfulfilling cycles, or circling back.", "Leaving unhealthy attachment or seeking deeper emotional honesty.", "Transitioning from a drained role toward purposeful work.", "No"),
      minor(44, TarotArcana.CUPS, "Nine", "Cups", "कप", "Water", "Jupiter in Pisces", "Wish fulfilled, contentment, gratitude", "Warm emotional satisfaction and answered prayers bless your path. Savor gratitude without arrogance.", "Shallow satisfaction, unfulfilled longing, or overindulgence.", "Happy fulfillment, romantic joy, and deep appreciation.", "Career pride, comfort, and rewarding personal achievement.", "Yes"),
      minor(45, TarotArcana.CUPS, "Ten", "Cups", "कप", "Water", "Mars in Pisces", "Lasting bliss, family harmony, peace", "Enduring emotional harmony, joyful family bonds, and grateful peace shine brightly over your life.", "Temporary domestic friction or chasing unrealistic perfection.", "Loving home, long-term bliss, and shared family blessings.", "Balanced career and home life bringing authentic fulfillment.", "Yes"),
      minor(46, TarotArcana.CUPS, "Page", "Cups", "कप", "Water", "Earth of Water", "Sweet message, intuition, creativity", "A gentle surprise, poetic spark, or intuitive nudge opens your heart to delight.", "Moodiness, insecurity, or avoiding heartfelt expression.", "Tender romantic message, apology, or sweet new admirer.", "Inspired artistic idea or compassionate career path.", "Yes"),
      minor(47, TarotArcana.CUPS, "Knight", "Cups", "कप", "Water", "Fire of Water", "Romance, grace, heartfelt invitation", "Follow your heart with grace, sincerity, and artistic charm. An uplifting offer approaches.", "Unrealistic promises, escapism, or moody inconsistency.", "Sincere romantic gesture, charm, and deep devotion.", "Creative proposal, diplomatic win, or passion-driven offer.", "Yes"),
      minor(48, TarotArcana.CUPS, "Queen", "Cups", "कप", "Water", "Water of Water", "Empathy, intuition, gentle strength", "Lead with deep compassion and calm emotional wisdom while keeping clear, caring boundaries.", "Over-sensitivity, emotional exhaustion, or absorbing others' stress.", "Nurturing, deeply intuitive love and safe emotional trust.", "Healing, counseling, design, or emotionally intelligent leadership.", "Yes"),
      minor(49, TarotArcana.CUPS, "King", "Cups", "कप", "Water", "Air of Water", "Emotional mastery, calm diplomacy", "Steady emotional balance guides calm leadership through turbulent waves with wisdom and grace.", "Emotional suppression, manipulation, or losing cool under pressure.", "Composed, devoted partner who listens deeply without judgment.", "Trusted advisor, calm executive, and masterful mediator.", "Yes"),

      // ===== 14 SWORDS (AIR) =====
      minor(50, TarotArcana.SWORDS, "Ace", "Swords", "तलवार", "Air", "Air Energy", "Breakthrough, truth, sharp clarity", "Crisp mental clarity slices through fog. Speak honest truth and act on decisive insight.", "Clouded judgment, harsh words, or delayed revelation.", "Clear honest conversation resolves confusion swiftly.", "Breakthrough idea, sharp strategy, and decisive approval.", "Yes"),
      minor(51, TarotArcana.SWORDS, "Two", "Swords", "तलवार", "Air", "Moon in Libra", "Stalemate, tough choice, blindfold", "Avoidance only prolongs tension. Remove the blindfold, examine both options calmly, and choose.", "Decision finally unlocked, truth exposed, or overwhelm easing.", "Unspoken tension; honest dialogue clears the stalemate.", "Weigh pros and cons objectively rather than delaying indefinitely.", "Maybe"),
      minor(52, TarotArcana.SWORDS, "Three", "Swords", "तलवार", "Air", "Saturn in Libra", "Heartache, truth, emotional release", "Painful truth clears illusion so healing can genuinely begin. Be gentle with your heart.", "Gradual healing, forgiveness, and releasing old sorrow.", "Heartache or painful conversation leading eventually to clarity.", "Disappointment invites wiser boundaries and honest reflection.", "No"),
      minor(53, TarotArcana.SWORDS, "Four", "Swords", "तलवार", "Air", "Jupiter in Libra", "Rest, recovery, stillness, meditation", "Pause actively to recharge mind, body, and spirit. Quiet recovery restores sharp strength.", "Restlessness, burnout, or refusing necessary downtime.", "Take a calm breather to heal and communicate peacefully later.", "Step back briefly to prevent fatigue and gain fresh strategy.", "Maybe"),
      minor(54, TarotArcana.SWORDS, "Five", "Swords", "तलवार", "Air", "Venus in Aquarius", "Hollow win, ego clash, boundaries", "Winning an argument at the cost of peace is no victory. Choose wisdom and step back cleanly.", "Peaceful resolution, letting go of pride, and moving on.", "Drop blame games and seek mutual respect over scoring points.", "Avoid office politics; preserve reputation and calm integrity.", "No"),
      minor(55, TarotArcana.SWORDS, "Six", "Swords", "तलवार", "Air", "Mercury in Aquarius", "Transition, calmer waters, healing", "You are steadily leaving turbulent stress behind for calmer, clearer horizons ahead.", "Lingering baggage, delayed move, or resisting peaceful transition.", "Healing move together or calmly leaving painful cycles behind.", "Smooth transition, travel, or relocating to a calmer role.", "Yes"),
      minor(56, TarotArcana.SWORDS, "Seven", "Swords", "तलवार", "Air", "Moon in Aquarius", "Strategy, discretion, caution", "Act smartly and protect your plans—and stay alert to hidden agendas or half-truths around you.", "Secrets coming to light, owning up to mistakes, or honesty returning.", "Verify actions match words; foster radical transparency.", "Guard IP/strategy carefully and avoid questionable shortcuts.", "No"),
      minor(57, TarotArcana.SWORDS, "Eight", "Swords", "तलवार", "Air", "Jupiter in Gemini", "Self-limiting thought, feeling stuck", "The cage is mostly woven from fear and assumption. One calm perspective shift frees your step.", "Mental freedom, seeing options clearly, and releasing victimhood.", "Stop assuming the worst—ask calmly and reclaim inner power.", "Explore new skills or roles instead of believing you're trapped.", "No"),
      minor(58, TarotArcana.SWORDS, "Nine", "Swords", "तलवार", "Air", "Mars in Gemini", "Worry, sleeplessness, overthinking", "Anxious thoughts magnify fears far beyond reality. Ground yourself in breath, facts, and trusted support.", "Relief, anxiety lifting, and sharing burdens to find peace.", "Talk openly about fears instead of spiraling silently at night.", "Stress alert—break big problems into calm, manageable steps.", "No"),
      minor(59, TarotArcana.SWORDS, "Ten", "Swords", "तलवार", "Air", "Sun in Gemini", "Rock bottom, closure, dawn ahead", "A harsh ending finishes completely—now the darkest hour is behind you and sunrise begins.", "Recovery, rising stronger, and releasing final lingering pain.", "Painful closure makes space for genuine healing and dignity.", "Closed chapter opens a clean slate for wiser rebuilding.", "No"),
      minor(60, TarotArcana.SWORDS, "Page", "Swords", "तलवार", "Air", "Earth of Air", "Curiosity, alert mind, candid truth", "Stay observant, ask sharp questions, and channel lively curiosity into learning and clear speech.", "Gossip, defensive sarcasm, or rushed conclusions.", "Open conversation clears doubts; stay gentle with words.", "Research, coding, study, writing, and quick analytical insight.", "Maybe"),
      minor(61, TarotArcana.SWORDS, "Knight", "Swords", "तलवार", "Air", "Fire of Air", "Swift focus, direct speech, action", "Act with laser focus and fearless conviction—pair your speed with kindness so nothing gets trampled.", "Impulsiveness, harsh tone, or rushing blindly forward.", "Direct clarity helps; avoid sharp words in heated moments.", "Fast execution, assertive pitch, and ambitious breakthroughs.", "Yes"),
      minor(62, TarotArcana.SWORDS, "Queen", "Swords", "तलवार", "Air", "Water of Air", "Clarity, independence, fair wisdom", "Discern truth cleanly with unbiased clarity and dignified boundaries while keeping honest warmth.", "Coldness, bitterness, or overly sharp criticism.", "Value mutual honesty, intellect, and clear personal respect.", "Sharp judgment, legal/analytical mastery, and fair leadership.", "Yes"),
      minor(63, TarotArcana.SWORDS, "King", "Swords", "तलवार", "Air", "Air of Air", "Truth, logic, fair authority", "Make clear, ethical decisions grounded in intellect, fairness, and impartial wisdom.", "Rigid judgment, misuse of logic, or detached harshness.", "Calm honesty and fair mutual respect anchor the bond.", "Executive governance, law, engineering, and strategic clarity.", "Yes"),

      // ===== 14 PENTACLES (EARTH) =====
      minor(64, TarotArcana.PENTACLES, "Ace", "Pentacles", "सिक्का", "Earth", "Earth Energy", "New prosperity, grounded opportunity", "A tangible seed of wealth, health, or career opportunity appears. Nurture it steadily for lasting reward.", "Missed chance, poor planning, or impatience with slow growth.", "Reliable, supportive devotion taking real-world form.", "New job, funding, property opportunity, or income stream.", "Yes"),
      minor(65, TarotArcana.PENTACLES, "Two", "Pentacles", "सिक्का", "Earth", "Jupiter in Capricorn", "Balance, adaptability, juggling", "Gracefully juggle priorities with calm flexibility, smart budgeting, and joyful humor.", "Overextended schedule, financial strain, or dropping priorities.", "Balance love with work duties through small thoughtful check-ins.", "Manage cash flow & multiple projects with agile discipline.", "Maybe"),
      minor(66, TarotArcana.PENTACLES, "Three", "Pentacles", "सिक्का", "Earth", "Mars in Capricorn", "Teamwork, mastery, craftsmanship", "Skilled collaboration multiplies quality. Honor every teammate's craft to build enduring excellence.", "Poor teamwork, mismatched standards, or ego friction.", "Building shared goals together with steady practical support.", "Strong project collaboration, client praise, and mastery growth.", "Yes"),
      minor(67, TarotArcana.PENTACLES, "Four", "Pentacles", "सिक्का", "Earth", "Sun in Capricorn", "Security, saving, holding tight", "Financial discipline protects stability—just avoid letting fear of loss block healthy generosity and joy.", "Releasing stinginess, loosening control, or overspending.", "Don't guard your heart too tightly; allow trust to breathe.", "Strong savings foundation; invest wisely rather than hoarding.", "Maybe"),
      minor(68, TarotArcana.PENTACLES, "Five", "Pentacles", "सिक्का", "Earth", "Mercury in Taurus", "Hardship, scarcity fear, unseen help", "Difficult seasons feel isolating, yet warm support is closer than pride lets you see. Ask openly.", "Financial recovery, welcoming support, and turning a corner.", "Leaning together through tough patches deepens real loyalty.", "Temporary cash crunch—trim waste and accept trusted advice.", "No"),
      minor(69, TarotArcana.PENTACLES, "Six", "Pentacles", "सिक्का", "Earth", "Moon in Taurus", "Generosity, balance, fair exchange", "Balanced giving and receiving spreads abundance cleanly. Share generously and receive with grace.", "Strings attached, imbalance, or feeling undervalued.", "Mutual care, generous affection, and healthy reciprocity.", "Fair pay, mentorship, grant, charity, or balanced partnership.", "Yes"),
      minor(70, TarotArcana.PENTACLES, "Seven", "Pentacles", "सिक्का", "Earth", "Saturn in Taurus", "Patience, harvest, long-term review", "Seeds planted with care are steadily maturing. Pause to review strategy and stay patient for harvest.", "Impatience, wasted effort, or doubting steady investments.", "Slow, genuine love deepens stronger with patient nurturing.", "Long-term ROI, compounding wealth, and refining workflow.", "Maybe"),
      minor(71, TarotArcana.PENTACLES, "Eight", "Pentacles", "सिक्का", "Earth", "Sun in Virgo", "Dedication, skill, steady craft", "Quiet mastery and daily attention to detail elevate your craft toward lasting prosperity.", "Perfectionism, boredom, or cutting corners on quality.", "Thoughtful daily effort strengthens trust and warmth.", "Skill upgrade, certification, craftsmanship, and steady growth.", "Yes"),
      minor(72, TarotArcana.PENTACLES, "Nine", "Pentacles", "सिक्का", "Earth", "Venus in Virgo", "Abundance, independence, grace", "Self-made comfort, refined serenity, and grateful independence reward your disciplined journey.", "Overspending, reliance on external validation, or restlessness.", "Thriving self-worth draws respectful, mature companionship.", "Financial comfort, thriving solo business, and proud autonomy.", "Yes"),
      minor(73, TarotArcana.PENTACLES, "Ten", "Pentacles", "सिक्का", "Earth", "Mercury in Virgo", "Legacy, wealth, family security", "Multi-generational stability, family blessings, and enduring prosperity crown steady honorable effort.", "Family disputes over money, fleeting gains, or fragile foundation.", "Deeply rooted commitment, family approval, and lasting home.", "Wealth legacy, property, thriving family business, and security.", "Yes"),
      minor(74, TarotArcana.PENTACLES, "Page", "Pentacles", "सिक्का", "Earth", "Earth of Earth", "Study, practical plan, fresh venture", "Diligent curiosity and grounded planning set realistic foundations for long-term wealth.", "Procrastination, lack of focus, or short-term distraction.", "Sincere, dependable affection growing slowly and steadily.", "Education, training, new business plan, or financial milestone.", "Yes"),
      minor(75, TarotArcana.PENTACLES, "Knight", "Pentacles", "सिक्का", "Earth", "Fire of Earth", "Reliability, patience, steady work", "Consistent, trustworthy effort outlasts shortcuts. Keep showing up faithfully—steady effort builds lasting progress.", "Stubborn routine, slow pace, or resisting fresh innovation.", "Loyal, grounded partner who shows love through dependable actions.", "Reliable career rise, disciplined savings, and solid execution.", "Yes"),
      minor(76, TarotArcana.PENTACLES, "Queen", "Pentacles", "सिक्का", "Earth", "Water of Earth", "Comfort, nurturing prosperity, calm", "Cultivate warm abundance, grounded health, and peaceful comfort for yourself and loved ones.", "Neglecting self-care, worry over money, or over-controlling home.", "Warm, nurturing devotion creating safe, prosperous harmony.", "Smart budgeting, thriving business stewardship, and calm wealth.", "Yes"),
      minor(77, TarotArcana.PENTACLES, "King", "Pentacles", "सिक्का", "Earth", "Air of Earth", "Mastery, wealth, reliable provider", "Steadfast discipline, honorable wealth, and generous mentorship build a fortress of lasting prosperity.", "Materialism, rigidity, or prioritizing status over loved ones.", "Protective, steady partner offering deep security and loyalty.", "Executive wealth mastery, real estate, leadership, and stability.", "Yes"),
    )
  }
}
