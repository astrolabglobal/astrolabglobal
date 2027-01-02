/* Astrolab△E — Shakti Chakra Planet Feeder & 9-Pada Linker Studio
 * Features:
 *  - Feed planets inside all 12 Rashi boxes on a 4 Rows × 3 Columns grid (12 cells per Rashi)
 *  - Exact 7 Planet Text -> Output Rules:
 *      #1 Ind. Inde. (boxed individual)
 *      #2 Ind. (plain text, exact same)
 *      #3 Rashi Select & Link Mode (Source -> Destination flow)
 *      #4 Inv. Merged (V) (vertical stack inside one shared bracket)
 *      #5 Inv. Merged (H) (horizontal side-by-side under one shared bracket)
 *      #6 Group Merged (V) (each planet individually boxed + outer vertical group bracket)
 *      #7 Group Merged (H) (each planet individually boxed/divided + outer horizontal group bracket)
 *  - Interactive Source -> Destination Linking:
 *      Option A (On Box): Planet-to-Planet link line (same or cross-Rashi)
 *      Option B (Available 9 Padas): Planet-to-Pada link line to any of the 9 Nakshatra Padas of a Rashi (or any of 108 Padas)
 *      One planet can link to MULTIPLE Padas and/or MULTIPLE planets!
 *  - Click directly on the Shakti Chakra SVG wheel (cells & 108 Pada slices) to feed or draw link lines
 *  - Auto-save in localStorage, Save/Load named charts, Import from active Birth Chart, Sample Preset, Export SVG/PNG/JSON & Print PDF
 */
(function (global) {
  "use strict";

  // ==================== EXACT SHAKTI CHAKRA GEOMETRY (MATCHES shakti-chakra.js) ====================
  const CX = 990.0, CY = 990.0;
  const START_DEG = 240.0; // 0° Mesh (Ashvini P1) at 11 o'clock
  const NAK_STEP = 360.0 / 27.0;
  const SUB_STEP = 360.0 / 108.0;

  const R_LORD_OUT   = 888.0, R_LORD_IN   = 842.0;
  const R_MANTRA_OUT = 842.0, R_MANTRA_IN = 760.0;
  const R_NAK_OUT    = 760.0, R_NAK_IN    = 692.0;
  const R_NAV_OUT    = 692.0, R_NAV_IN    = 652.0;
  const R_SUB_OUT    = 652.0, R_SUB_IN    = 612.0;
  const R_RASHI_OUT  = 612.0, R_RASHI_IN  = 532.0;

  const GRID_SIZE = 740.0;
  const CELL = GRID_SIZE / 4.0; // 185.0
  const GX0 = CX - GRID_SIZE / 2.0;
  const GY0 = CY - GRID_SIZE / 2.0;

  const LORDS = {
    Sy: ["Surya / Sun",     "#F97316", "#111111", "#0F172A"],
    Ch: ["Chandra / Moon",  "#FFFFFF", "#111111", "#0F172A"],
    Gu: ["Guru / Jupiter",  "#FACC15", "#111111", "#0F172A"],
    Ra: ["Rahu",            "#FFFFFF", "#111111", "#0F172A"],
    Bu: ["Budha / Mercury", "#22C55E", "#111111", "#0F172A"],
    Sk: ["Shukra / Venus",  "#D1D5DB", "#111111", "#0F172A"],
    Ke: ["Ketu",            "#FFFFFF", "#111111", "#0F172A"],
    Sa: ["Shani / Saturn",  "#000000", "#FFFFFF", "#94A3B8"],
    Ma: ["Mangala / Mars",  "#DC2626", "#FFFFFF", "#0F172A"]
  };

  const NAK_LORD_CYCLE = ["Ke","Sk","Sy","Ch","Ma","Ra","Gu","Sa","Bu"];
  const RASHI_LORDS = ["Ma","Sk","Bu","Ch","Sy","Bu","Sk","Ma","Gu","Sa","Sa","Gu"];
  const RASHI_NAMES = ["Mesh","Vrishabh","Mithun","Karka","Simha","Kanya","Tula","Vrischika","Dhanus","Makara","Kumbha","Meena"];
  const RASHI_EN = ["Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces"];

  const NAK27 = [
    ["Ashvini",         "ॐ अश्विनीभ्यां",     "नमः"],
    ["Bharani",         "ॐ यमाय",             "नमः"],
    ["Krittika",        "ॐ अग्नये",           "नमः"],
    ["Rohini",          "ॐ प्रजापतये",        "नमः"],
    ["Mrigashirsha",    "ॐ सोमाय",            "नमः"],
    ["Ardra",           "ॐ रुद्राय",          "नमः"],
    ["Punarvasu",       "ॐ अदितये",           "नमः"],
    ["Pushya",          "ॐ बृहस्पतये",        "नमः"],
    ["Ashlesha",        "ॐ सर्पेभ्यो",        "नमः"],
    ["Magha",           "ॐ पितृभ्यो",         "नमः"],
    ["Purva Phalguni",  "ॐ भगाय",             "नमः"],
    ["Uttara Phalguni", "ॐ अर्यम्णे",         "नमः"],
    ["Hasta",           "ॐ सवित्रे",          "नमः"],
    ["Chitra",          "ॐ त्वष्ट्रे",        "नमः"],
    ["Svati",           "ॐ वायवे",            "नमः"],
    ["Vishakha",        "ॐ इन्द्राग्निभ्यां", "नमः"],
    ["Anuradha",        "ॐ मित्राय",          "नमः"],
    ["Jyeshtha",        "ॐ इन्द्राय",         "नमः"],
    ["Mula",            "ॐ निरृतये",          "नमः"],
    ["Purva Ashadha",   "ॐ अद्भ्यो",          "नमः"],
    ["Uttara Ashadha",  "ॐ विश्वेदेवेभ्यो",   "नमः"],
    ["Shravana",        "ॐ विष्णवे",          "नमः"],
    ["Dhanishta",       "ॐ वसुभ्यो",          "नमः"],
    ["Shatabhisha",     "ॐ वरुणाय",           "नमः"],
    ["Purva Bhadra",    "ॐ अजैकपादाय",       "नमः"],
    ["Uttara Bhadra",   "ॐ अहिर्बुध्न्याय",   "नमः"],
    ["Revati",          "ॐ पूष्णे",           "नमः"]
  ];

  // Inner 12-box positions [col, row, rashiIdx]
  const GRID_CELLS = [
    [0,0,11],[1,0,0],[2,0,1],[3,0,2],
    [3,1,3],[3,2,4],
    [3,3,5],[2,3,6],[1,3,7],[0,3,8],
    [0,2,9],[0,1,10]
  ];

  const PLANET_CHIPS = ["SU","MO","MA","ME","JU","VE","SA","RA","KE"];
  const PLANET_ABBR_MAP = { Sun:"SU", Moon:"MO", Mars:"MA", Mercury:"ME", Jupiter:"JU", Venus:"VE", Saturn:"SA", Rahu:"RA", Ketu:"KE" };

  // All 7 Output Rules (exact match to handwritten notebook Image 1 & 3)
  const OUTPUT_RULES = [
    { id:"ind_box",      num:1, short:"Ind. Inde.",       label:"1. Ind. Inde. — Half Border",          example:"JU → ⌊JU⌋",        hint:"Single planet on base color with open-top Tan half border." },
    { id:"ind_plain",    num:2, short:"Ind. (Plain)",     label:"2. Ind. — Plain (No Border)",          example:"VE → VE",          hint:"Plain text printed cleanly with no border." },
    { id:"inv_merged_v", num:4, short:"Inv. Merged (V)",  label:"4. Inv. Merged (V) — No Border Stack", example:"SU SU SU → stack", hint:"Multiple planets stacked vertically with no border." },
    { id:"inv_merged_h", num:5, short:"Inv. Merged (H)",  label:"5. Inv. Merged (H) — No Border Row",   example:"KE KE KE → row",   hint:"Multiple planets side-by-side with no border." },
    { id:"grp_merged_v", num:6, short:"Group Merged (V)", label:"6. Group Merged (V) — Half Border",    example:"VE⌋ VE⌋ VE⌋ ⟧",    hint:"Each planet with open-top Tan half border, gaps & outer vertical bracket." },
    { id:"grp_merged_h", num:7, short:"Group Merged (H)", label:"7. Group Merged (H) — Half Border",    example:"⌊SU⌋ ⌊SU⌋ ⌊SU⌋ ┴┴┴", hint:"Each planet with open-top Tan half border, gaps & shared horizontal bar." }
  ];

  const LINK_COLORS = [
    ["#D2B48C", "Tan (Default)"],
    ["#A67B5B", "Dark Tan"],
    ["#111827", "Black"],
    ["#DC2626", "Red"],
    ["#16A34A", "Green"],
    ["#2563EB", "Blue"],
    ["#D97706", "Gold"],
    ["#7C3AED", "Purple"]
  ];

  const STORAGE_KEY = "astrolabe_shakti_linker_v1";
  const SAVED_KEY   = "astrolabe_shakti_linker_saved_v1";
  const FONT_LATIN  = "DejaVu Sans, Noto Sans, Arial, sans-serif";
  const FONT_HINDI  = "Noto Sans Devanagari, Kohinoor Devanagari, Nirmala UI, Mangal, DejaVu Sans, sans-serif";

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"
  }[c]));
  const normDeg = (d) => { let x = d % 360; if (x < 0) x += 360; return x; };
  const rad = (deg) => deg * Math.PI / 180;
  const pt = (r, deg) => [CX + r * Math.cos(rad(deg)), CY + r * Math.sin(rad(deg))];
  const isBottom = (mid) => { const m = normDeg(mid); return m > 0 && m < 180; };

  function sectorPath(rOut, rIn, a0, a1) {
    const [x1,y1] = pt(rOut, a0), [x2,y2] = pt(rOut, a1);
    const [x3,y3] = pt(rIn, a1),  [x4,y4] = pt(rIn, a0);
    const lg = (a1 - a0) > 180 ? 1 : 0;
    return `M ${x1.toFixed(1)},${y1.toFixed(1)} A ${rOut.toFixed(1)},${rOut.toFixed(1)} 0 ${lg},1 ${x2.toFixed(1)},${y2.toFixed(1)} L ${x3.toFixed(1)},${y3.toFixed(1)} A ${rIn.toFixed(1)},${rIn.toFixed(1)} 0 ${lg},0 ${x4.toFixed(1)},${y4.toFixed(1)} Z`;
  }
  function arcPath(r, a0, a1, padDeg, rev) {
    const sa0 = a0 + padDeg, sa1 = a1 - padDeg;
    if (!rev) {
      const [x1,y1] = pt(r, sa0), [x2,y2] = pt(r, sa1);
      return `M ${x1.toFixed(1)},${y1.toFixed(1)} A ${r.toFixed(1)},${r.toFixed(1)} 0 0,1 ${x2.toFixed(1)},${y2.toFixed(1)}`;
    }
    const [x1,y1] = pt(r, sa1), [x2,y2] = pt(r, sa0);
    return `M ${x1.toFixed(1)},${y1.toFixed(1)} A ${r.toFixed(1)},${r.toFixed(1)} 0 0,0 ${x2.toFixed(1)},${y2.toFixed(1)}`;
  }
  function hindiUnits(text) {
    let u = 0, pv = false;
    for (const ch of text) {
      const cp = ch.codePointAt(0);
      if (ch === " ") { u += 0.32; pv = false; }
      else if (cp === 0x094D) { u -= 0.12; pv = true; }
      else if ([0x0902,0x0901,0x093C,0x0941,0x0942,0x0943,0x0944,0x0947,0x0948,0x0945].includes(cp)) u += 0.06;
      else if ([0x093E,0x093F,0x0940,0x094B,0x094C,0x0903].includes(cp)) u += 0.34;
      else if (ch === "ॐ") u += 1.0;
      else { u += pv ? 0.62 : 0.85; pv = false; }
    }
    return Math.max(1, u);
  }
  const fitLatin = (txt, r, span, maxFs, minFs, padPx, cf) =>
    Math.max(minFs, Math.min(maxFs, Math.round((((r * rad(span) - padPx) / (txt.length * cf)) * 10)) / 10));
  const fitHindi = (txt, r, span, maxFs, minFs, padPx, uf) =>
    Math.max(minFs, Math.min(maxFs, Math.round((((r * rad(span) - padPx) / (hindiUnits(txt) * uf)) * 10)) / 10));
  const textArc = (pid, txt, fs, fill, ff) =>
    `<text font-family="${ff}" font-size="${fs}" font-weight="bold" fill="${fill}" text-anchor="middle" dominant-baseline="central"><textPath href="#${pid}" xlink:href="#${pid}" startOffset="50%">${esc(txt)}</textPath></text>`;

  // ==================== PADA & RASHI HELPERS ====================
  function getPadaInfo(rawIdx) {
    // padaIdx: 0..107
    const padaIdx = Number.isFinite(Number(rawIdx)) ? Math.max(0, Math.min(107, Math.floor(Number(rawIdx)))) : 0;
    const nakIdx = Math.floor(padaIdx / 4);
    const padaNum = (padaIdx % 4) + 1;
    const rashiIdx = Math.floor(padaIdx / 9);
    const navSign = (padaIdx % 12) + 1; // 1..12
    const navLordKey = RASHI_LORDS[navSign - 1];
    const nakLordKey = NAK_LORD_CYCLE[nakIdx % 9];
    return {
      padaIdx,
      globalNo: padaIdx + 1,
      nakIdx,
      nakName: NAK27[nakIdx][0],
      padaNum,
      rashiIdx,
      rashiName: RASHI_NAMES[rashiIdx],
      navSign,
      navLordKey,
      nakLordKey,
      shortLabel: `${NAK27[nakIdx][0].slice(0, 4)} P${padaNum}`,
      fullLabel: `${NAK27[nakIdx][0]} P${padaNum} (Nav ${navSign} ${RASHI_NAMES[navSign - 1]} · ${navLordKey})`
    };
  }
  function getRashi9Padas(rashiIdx) {
    const start = rashiIdx * 9;
    const list = [];
    for (let i = 0; i < 9; i++) list.push(getPadaInfo(start + i));
    return list;
  }

  function getRashiBoxPos(rashiIdx) {
    const found = GRID_CELLS.find((g) => g[2] === rashiIdx);
    const [col, row] = found || [0, 0];
    return { x: GX0 + col * CELL, y: GY0 + row * CELL, col, row };
  }

  // Exact bounds of the 4x3 grid inside a 185x185 Rashi box (leaving a sleek 24px header for Rashi # + Name)
  const HEADER_H = 26;
  const PAD_X = 6, PAD_Y = 5;
  function getCellRect(rashiIdx, row, col, rowSpan, colSpan) {
    const box = getRashiBoxPos(rashiIdx);
    const gridW = CELL - PAD_X * 2;
    const gridH = CELL - HEADER_H - PAD_Y * 2;
    const cw = gridW / 3.0;
    const ch = gridH / 4.0;
    const rs = Math.max(1, Math.min(4 - row, Number(rowSpan) || 1));
    const cs = Math.max(1, Math.min(3 - col, Number(colSpan) || 1));
    return {
      x: box.x + PAD_X + col * cw,
      y: box.y + HEADER_H + PAD_Y + row * ch,
      w: cw * cs,
      h: ch * rs,
      cx: box.x + PAD_X + col * cw + (cw * cs) / 2,
      cy: box.y + HEADER_H + PAD_Y + row * ch + (ch * rs) / 2,
      cw, ch
    };
  }

  // ==================== STATE ====================
  function emptyState() {
    return {
      title: "Shakti Chakra Planet Linker Chart",
      showGrid: false,
      gridV: 2,
      showLinks: true,
      centerImage: "",
      items: [],   // { id, rashiIdx, row, col, rowSpan, colSpan, rule, text }
      links: []    // { id, srcId, destType:'planet'|'pada', destId, padaIdx, color, width, dashed, curved, curveMode, note }
    };
  }

  function loadState() {
    try {
      const raw = JSON.parse(localStorage.getItem(STORAGE_KEY) || "null");
      if (raw && Array.isArray(raw.items) && Array.isArray(raw.links)) {
        const merged = Object.assign(emptyState(), raw);
        if (raw.gridV !== 2) { merged.showGrid = false; merged.gridV = 2; }
        return merged;
      }
    } catch (_) {}
    return emptyState();
  }
  function persistState() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(_state)); } catch (_) {}
  }
  function getSavedList() {
    try {
      const raw = JSON.parse(localStorage.getItem(SAVED_KEY) || "null");
      return Array.isArray(raw) ? raw : [];
    } catch (_) { return []; }
  }
  function saveSavedList(list) {
    try { localStorage.setItem(SAVED_KEY, JSON.stringify(list.slice(0, 40))); } catch (_) {}
  }

  let _state = loadState();
  let _hostId = "";
  let _selectedRashi = 11; // Start on 12 Meena (top-left)
  let _selRow = 0, _selCol = 0;
  let _rowSpan = 1, _colSpan = 1;
  let _selectedRule = "ind_box";
  let _inputText = "JU";
  let _mode = "fill"; // "fill" | "link_planet" | "link_pada"
  let _srcItemId = "";
  let _destItemId = "";
  let _padaFilterRashi = 11; // Which Rashi's 9 padas to display in Option B
  let _linkColor = "#D2B48C";
  let _linkWidth = 3.0;
  let _linkDashed = false;
  let _linkCurved = true;
  let _linkCurveMode = "auto"; // "auto" | "below" | "left" | "right" | "straight"
  let _linkNote = "";
  let _showAll108 = false;
  let _statusMsg = "";

  // ==================== TOKEN PARSER ====================
  function splitTokens(txt) {
    const clean = String(txt || "").trim();
    if (!clean) return [];
    return clean.split(/[\s,;/|]+/).filter(Boolean).slice(0, 9);
  }

  // ==================== RENDER 1 ITEM WITH ALL 7 RULES ====================
  function openCupPath(x, y, w, h, r) {
    // Open-top half-box ("U" cup): top half removed cleanly, sides rise halfway up!
    const yTop = y + h * 0.46;
    const yBot = y + h;
    const rr = Math.max(0, Math.min(r || 4, w * 0.22, (yBot - yTop) * 0.55));
    return `M ${x.toFixed(1)},${yTop.toFixed(1)} L ${x.toFixed(1)},${(yBot - rr).toFixed(1)} Q ${x.toFixed(1)},${yBot.toFixed(1)} ${(x + rr).toFixed(1)},${yBot.toFixed(1)} L ${(x + w - rr).toFixed(1)},${yBot.toFixed(1)} Q ${(x + w).toFixed(1)},${yBot.toFixed(1)} ${(x + w).toFixed(1)},${(yBot - rr).toFixed(1)} L ${(x + w).toFixed(1)},${yTop.toFixed(1)}`;
  }

  function renderItemSvg(it, fg, isSrc, isDest, interactive, bg) {
    const rc = getCellRect(it.rashiIdx, it.row, it.col, it.rowSpan, it.colSpan);
    const tokens = splitTokens(it.text);
    if (!tokens.length) return { svg: "", anchor: { x: rc.cx, y: rc.cy } };

    const isDarkBg = fg === "#FFFFFF" || bg === "#000000" || bg === "#DC2626";
    const TAN_CLR = isDarkBg ? "#E3C39A" : "#C69C6D";
    const textClr = isDarkBg ? "#FFFFFF" : "#000000";
    const strokeCol = isSrc ? "#1D4ED8" : (isDest ? "#15803D" : TAN_CLR);
    const hlRing = (isSrc || isDest)
      ? `<rect x="${(rc.x + 1.2).toFixed(1)}" y="${(rc.y + 1.2).toFixed(1)}" width="${(rc.w - 2.4).toFixed(1)}" height="${(rc.h - 2.4).toFixed(1)}" rx="6" fill="none" stroke="${isSrc ? "#1D4ED8" : "#15803D"}" stroke-width="3.4"/>`
      : "";

    const clk = interactive
      ? ` onclick="event.stopPropagation();window.AstrolabeShaktiLinker._clickItem('${esc(it.id)}')" style="cursor:pointer;"`
      : "";

    let inner = "";
    const r = it.rule || "ind_box";
    // Generous spacing so neighboring boxes have clean visible gaps between each other!
    const pad = 5.5;
    const ix = rc.x + pad, iy = rc.y + pad, iw = Math.max(8, rc.w - pad * 2), ih = Math.max(8, rc.h - pad * 2);
    const strokeProps = `fill="none" stroke="${strokeCol}" stroke-linecap="round" stroke-linejoin="round"`;
    const txtProps = `font-family="${FONT_LATIN}" font-weight="900" fill="${textClr}" text-anchor="middle" dominant-baseline="central"`;

    if (r === "ind_plain") {
      // #2 Ind. — plain text (base color only, NO border)
      const label = tokens.join(" ");
      const fs = Math.min(22, Math.max(11, Math.min(ih * 0.72, (iw * 1.52) / Math.max(2, label.length))));
      inner = `<text x="${rc.cx.toFixed(1)}" y="${rc.cy.toFixed(1)}" ${txtProps} font-size="${fs.toFixed(1)}">${esc(label)}</text>`;
    } else if (r === "ind_box") {
      // #1 Ind. Inde. — base color + dark bold open-top Tan half border (top half deleted)
      const label = tokens.join(" ");
      const fs = Math.min(20.5, Math.max(10.5, Math.min(ih * 0.67, (iw * 1.44) / Math.max(2, label.length))));
      inner = `<path d="${openCupPath(ix, iy, iw, ih, 4.5)}" ${strokeProps} stroke-width="3.6"/>`
        + `<text x="${rc.cx.toFixed(1)}" y="${(rc.cy + 1).toFixed(1)}" ${txtProps} font-size="${fs.toFixed(1)}">${esc(label)}</text>`;
    } else if (r === "inv_merged_v") {
      // #4 Inv. Merged (V) — 1 planet per row box, vertical stack with NO border
      const n = tokens.length;
      const useCellBoxes = it.rowSpan >= n;
      const stepY = useCellBoxes ? rc.ch : (ih / n);
      const fs = Math.min(19.5, Math.max(10.5, Math.min(stepY * 0.65, iw * 0.52)));
      tokens.forEach((tk, idx) => {
        const ty = useCellBoxes ? (rc.y + rc.ch * (idx + 0.5)) : (iy + stepY * (idx + 0.5));
        inner += `<text x="${rc.cx.toFixed(1)}" y="${ty.toFixed(1)}" ${txtProps} font-size="${fs.toFixed(1)}">${esc(tk)}</text>`;
      });
    } else if (r === "inv_merged_h") {
      // #5 Inv. Merged (H) — 1 planet per column box, side-by-side with NO border
      const n = tokens.length;
      const useCellBoxes = it.colSpan >= n;
      const stepX = useCellBoxes ? rc.cw : (iw / n);
      const fs = Math.min(20, Math.max(10.5, Math.min(ih * 0.68, stepX * 0.60)));
      tokens.forEach((tk, idx) => {
        const tx = useCellBoxes ? (rc.x + rc.cw * (idx + 0.5)) : (ix + stepX * (idx + 0.5));
        inner += `<text x="${tx.toFixed(1)}" y="${(rc.cy + 0.5).toFixed(1)}" ${txtProps} font-size="${fs.toFixed(1)}">${esc(tk)}</text>`;
      });
    } else if (r === "grp_merged_v") {
      // #6 Group Merged (V) — 1 planet per row box, each dark bold open-top Tan half-box with gaps + outer right Tan bracket!
      const n = tokens.length;
      const useCellBoxes = it.rowSpan >= n;
      const gap = 6.5;
      const bw = Math.max(10, iw - 11);
      const bh = useCellBoxes ? Math.max(10, rc.ch - pad * 2) : Math.max(8, (ih - gap * (n - 1)) / n);
      const fs = Math.min(18, Math.max(9.5, Math.min(bh * 0.65, bw * 0.50)));
      tokens.forEach((tk, idx) => {
        const ty = useCellBoxes ? (rc.y + idx * rc.ch + pad) : (iy + idx * (bh + gap));
        inner += `<path d="${openCupPath(ix, ty, bw, bh, 3.5)}" ${strokeProps} stroke-width="3.2"/>`;
        inner += `<text x="${(ix + bw / 2).toFixed(1)}" y="${(ty + bh / 2 + 1).toFixed(1)}" ${txtProps} font-size="${fs.toFixed(1)}">${esc(tk)}</text>`;
      });
      const bx = ix + iw - 1.5;
      inner += `<path d="M ${(bx - 5).toFixed(1)},${iy.toFixed(1)} L ${bx.toFixed(1)},${iy.toFixed(1)} L ${bx.toFixed(1)},${(iy + ih).toFixed(1)} L ${(bx - 5).toFixed(1)},${(iy + ih).toFixed(1)}" ${strokeProps} stroke-width="3.8"/>`;
      tokens.forEach((_, idx) => {
        const midY = useCellBoxes ? (rc.y + rc.ch * (idx + 0.5)) : (iy + idx * (bh + gap) + bh / 2);
        inner += `<line x1="${(ix + bw).toFixed(1)}" y1="${midY.toFixed(1)}" x2="${bx.toFixed(1)}" y2="${midY.toFixed(1)}" stroke="${strokeCol}" stroke-width="3.0" stroke-linecap="round"/>`;
      });
    } else if (r === "grp_merged_h") {
      // #7 Group Merged (H) — 1 planet per column box, each dark bold open-top Tan half-box with gaps + shared bottom Tan bar!
      const n = tokens.length;
      const useCellBoxes = it.colSpan >= n;
      const gap = 7.5;
      const bw = useCellBoxes ? Math.max(10, rc.cw - pad * 2) : Math.max(8, (iw - gap * (n - 1)) / n);
      const bh = Math.max(10, ih - 8.5);
      const fs = Math.min(18, Math.max(9.5, Math.min(bh * 0.65, bw * 0.58)));
      tokens.forEach((tk, idx) => {
        const tx = useCellBoxes ? (rc.x + idx * rc.cw + pad) : (ix + idx * (bw + gap));
        inner += `<path d="${openCupPath(tx, iy, bw, bh, 3.5)}" ${strokeProps} stroke-width="3.2"/>`;
        inner += `<text x="${(tx + bw / 2).toFixed(1)}" y="${(iy + bh / 2 + 1).toFixed(1)}" ${txtProps} font-size="${fs.toFixed(1)}">${esc(tk)}</text>`;
      });
      const by = iy + ih - 1.0;
      inner += `<path d="M ${ix.toFixed(1)},${(by - 5).toFixed(1)} L ${ix.toFixed(1)},${by.toFixed(1)} L ${(ix + iw).toFixed(1)},${by.toFixed(1)} L ${(ix + iw).toFixed(1)},${(by - 5).toFixed(1)}" ${strokeProps} stroke-width="3.8"/>`;
      tokens.forEach((_, idx) => {
        const midX = useCellBoxes ? (rc.x + rc.cw * (idx + 0.5)) : (ix + idx * (bw + gap) + bw / 2);
        inner += `<line x1="${midX.toFixed(1)}" y1="${(iy + bh).toFixed(1)}" x2="${midX.toFixed(1)}" y2="${by.toFixed(1)}" stroke="${strokeCol}" stroke-width="3.0" stroke-linecap="round"/>`;
      });
    }

    const svg = `<g${clk}>${hlRing}<rect x="${rc.x.toFixed(1)}" y="${rc.y.toFixed(1)}" width="${rc.w.toFixed(1)}" height="${rc.h.toFixed(1)}" fill="transparent"/>${inner}</g>`;
    return {
      svg,
      anchor: {
        x: rc.cx,
        y: rc.cy,
        bottomX: rc.cx,
        bottomY: rc.y + rc.h - 2.0,
        leftX: rc.x + 2.0,
        leftY: rc.cy,
        rightX: rc.x + rc.w - 2.0,
        rightY: rc.cy,
        topX: rc.cx,
        topY: rc.y + 2.0
      },
      rect: rc
    };
  }

  // ==================== BUILD FULL INTERACTIVE SHAKTI PLANET LINKER SVG ====================
  function buildLinkerWheelSvg(opts) {
    const uid = (opts && opts.uid) || "skpl";
    const interactive = !(opts && opts.interactive === false);
    const showGrid = (opts && opts.showGrid !== undefined) ? opts.showGrid : _state.showGrid;
    const showLinks = (opts && opts.showLinks !== undefined) ? opts.showLinks : _state.showLinks;
    const defs = [];
    const out = [];

    // Helper: create unique arrowhead markers for each link color
    LINK_COLORS.forEach(([hex], i) => {
      defs.push(`<marker id="${uid}_arr_${i}" viewBox="0 0 10 10" refX="8.5" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse"><path d="M 0 1 L 10 5 L 0 9 z" fill="${hex}"/></marker>`);
    });
    const markerFor = (hex) => {
      const idx = LINK_COLORS.findIndex(([c]) => c.toLowerCase() === String(hex).toLowerCase());
      return idx >= 0 ? `url(#${uid}_arr_${idx})` : "";
    };

    out.push(`<rect width="1980" height="1980" fill="#FFFFFF"/>`);

    // 1. Outer Planet Lord Arcs (27 Nakshatra Lords)
    const rLordMid = (R_LORD_OUT + R_LORD_IN) / 2;
    for (let i = 0; i < 27; i++) {
      const a0 = START_DEG + i * NAK_STEP, a1 = a0 + NAK_STEP, mid = (a0 + a1) / 2;
      const [label, bg, fg, sk] = LORDS[NAK_LORD_CYCLE[i % 9]];
      out.push(`<path d="${sectorPath(R_LORD_OUT, R_LORD_IN, a0, a1)}" fill="${bg}" stroke="${sk}" stroke-width="2.0"/>`);
      const pid = `${uid}_ld_${i}`;
      defs.push(`<path id="${pid}" d="${arcPath(rLordMid, a0, a1, 0.7, isBottom(mid))}"/>`);
      out.push(textArc(pid, label, fitLatin(label, rLordMid, NAK_STEP, 21.5, 11.5, 16, 0.56), fg, FONT_LATIN));
    }

    // 2. Hindi Mantra Ring
    const rMantraMid = (R_MANTRA_OUT + R_MANTRA_IN) / 2;
    for (let i = 0; i < 27; i++) {
      const a0 = START_DEG + i * NAK_STEP, a1 = a0 + NAK_STEP, mid = (a0 + a1) / 2;
      const [, lName, namah] = NAK27[i];
      const [, bg, fg, sk] = LORDS[NAK_LORD_CYCLE[i % 9]];
      out.push(`<path d="${sectorPath(R_MANTRA_OUT, R_MANTRA_IN, a0, a1)}" fill="${bg}" stroke="${sk}" stroke-width="1.8"/>`);
      const rev = isBottom(mid);
      const rTop = rev ? rMantraMid - 18.5 : rMantraMid + 18.5;
      const rBot = rev ? rMantraMid + 18.5 : rMantraMid - 18.5;
      const pid1 = `${uid}_m1_${i}`, pid2 = `${uid}_m2_${i}`;
      defs.push(`<path id="${pid1}" d="${arcPath(rTop, a0, a1, 0.45, rev)}"/>`);
      defs.push(`<path id="${pid2}" d="${arcPath(rBot, a0, a1, 0.45, rev)}"/>`);
      out.push(textArc(pid1, lName, fitHindi(lName, rTop, NAK_STEP, 30.0, 14.0, 12, 0.58), fg, FONT_HINDI));
      out.push(textArc(pid2, namah, fitHindi(namah, rBot, NAK_STEP, 29.0, 15.0, 12, 0.58), fg, FONT_HINDI));
    }

    // 3. Nakshatra Name Ring
    const rNakMid = (R_NAK_OUT + R_NAK_IN) / 2;
    for (let i = 0; i < 27; i++) {
      const a0 = START_DEG + i * NAK_STEP, a1 = a0 + NAK_STEP, mid = (a0 + a1) / 2;
      const name = NAK27[i][0];
      const [, bg, fg, sk] = LORDS[NAK_LORD_CYCLE[i % 9]];
      out.push(`<path d="${sectorPath(R_NAK_OUT, R_NAK_IN, a0, a1)}" fill="${bg}" stroke="${sk}" stroke-width="1.8"/>`);
      const pid = `${uid}_nk_${i}`;
      defs.push(`<path id="${pid}" d="${arcPath(rNakMid, a0, a1, 0.45, isBottom(mid))}"/>`);
      out.push(textArc(pid, name, fitLatin(name, rNakMid, NAK_STEP, 25.5, 13.0, 10, 0.53), fg, FONT_LATIN));
    }

    // Precompute which padas are linked (for subtle bright highlight ring)
    const linkedPadaSet = new Set();
    const srcLinkedPadaSet = new Set();
    _state.links.forEach((lk) => {
      if (lk.destType === "pada" && lk.padaIdx >= 0 && lk.padaIdx < 108) {
        linkedPadaSet.add(lk.padaIdx);
        if (lk.srcId === _srcItemId) srcLinkedPadaSet.add(lk.padaIdx);
      }
    });

    // 4. Navamsha Ring (108 CLICKABLE PADAS! 9 Padas per Rashi!)
    const rNavMid = (R_NAV_OUT + R_NAV_IN) / 2;
    const padaAnchors = {};
    for (let i = 0; i < 108; i++) {
      const a0 = START_DEG + i * SUB_STEP, a1 = a0 + SUB_STEP, mid = (a0 + a1) / 2;
      const navNum = (i % 12) + 1;
      const rIdx = Math.floor(i / 9);
      const lkey = RASHI_LORDS[navNum - 1];
      const [, bg, fg, sk] = LORDS[lkey];
      const isInSelR = _mode === "link_pada" && rIdx === _padaFilterRashi;
      const isLinked = srcLinkedPadaSet.has(i) || linkedPadaSet.has(i);
      const strokeC = srcLinkedPadaSet.has(i) ? "#2563EB" : (isLinked ? "#16A34A" : (isInSelR ? "#D97706" : sk));
      const strokeW = srcLinkedPadaSet.has(i) ? 4.2 : (isLinked ? 3.2 : (isInSelR ? 2.8 : 1.1));
      const clk = interactive ? ` onclick="window.AstrolabeShaktiLinker._clickPada(${i})" style="cursor:pointer;"` : "";
      const pInfo = getPadaInfo(i);
      out.push(`<path d="${sectorPath(R_NAV_OUT, R_NAV_IN, a0, a1)}" fill="${bg}" stroke="${strokeC}" stroke-width="${strokeW}"${clk}><title>${esc(pInfo.rashiName + " · " + pInfo.fullLabel)}</title></path>`);
      const pid = `${uid}_nv_${i}`;
      defs.push(`<path id="${pid}" d="${arcPath(rNavMid, a0, a1, 0.12, isBottom(mid))}"/>`);
      out.push(textArc(pid, String(navNum), 15.8, fg, FONT_LATIN));
      // Record exact anchor on inner edge of the Rashi ring / Sub-lord ring for crisp line landing!
      const [ax, ay] = pt(R_RASHI_IN, mid);
      const [px, py] = pt(R_NAV_IN, mid);
      padaAnchors[i] = { x: ax, y: ay, outerX: px, outerY: py, mid };
    }

    // 5. Sub-Lord Ring (108 aligned cells — ALSO clickable to pick a Pada!)
    const rSubMid = (R_SUB_OUT + R_SUB_IN) / 2;
    for (let i = 0; i < 108; i++) {
      const a0 = START_DEG + i * SUB_STEP, a1 = a0 + SUB_STEP, mid = (a0 + a1) / 2;
      const pNum = (i % 4) + 1;
      const clk = interactive ? ` onclick="window.AstrolabeShaktiLinker._clickPada(${i})" style="cursor:pointer;"` : "";
      const isActiveP = linkedPadaSet.has(i);
      out.push(`<path d="${sectorPath(R_SUB_OUT, R_SUB_IN, a0, a1)}" fill="${isActiveP ? "#FEF08A" : "#FFFBEB"}" stroke="${isActiveP ? "#16A34A" : "#0F172A"}" stroke-width="${isActiveP ? 2.0 : 0.9}"${clk}/>`);
      const pid = `${uid}_sb_${i}`;
      defs.push(`<path id="${pid}" d="${arcPath(rSubMid, a0, a1, 0.12, isBottom(mid))}"/>`);
      out.push(textArc(pid, `P${pNum}`, 13.0, "#0F172A", FONT_LATIN));
    }

    // 6. Inner 12-Rashi Circle Ring
    const rRashiMid = (R_RASHI_OUT + R_RASHI_IN) / 2;
    for (let k = 0; k < 12; k++) {
      const a0 = START_DEG + k * 30.0, a1 = a0 + 30.0, mid = (a0 + a1) / 2;
      const [, bg, fg, sk] = LORDS[RASHI_LORDS[k]];
      const isSel = k === _selectedRashi;
      const clk = interactive ? ` onclick="window.AstrolabeShaktiLinker._selectRashi(${k})" style="cursor:pointer;"` : "";
      out.push(`<path d="${sectorPath(R_RASHI_OUT, R_RASHI_IN, a0, a1)}" fill="${bg}" stroke="${isSel ? "#2563EB" : sk}" stroke-width="${isSel ? 5.0 : 2.6}"${clk}/>`);
      const pid = `${uid}_rs_${k}`;
      defs.push(`<path id="${pid}" d="${arcPath(rRashiMid, a0, a1, 0.8, isBottom(mid))}"/>`);
      const label = `${k + 1}  ${RASHI_NAMES[k]}`;
      out.push(textArc(pid, label, fitLatin(label, rRashiMid, 30.0, 34.0, 19.0, 26, 0.54), fg, FONT_LATIN));
    }

    // Crisp radial dividers separating 27 Naks & 12 Rashis (white between black Saturn sectors!)
    for (let i = 0; i < 27; i++) {
      const ang = START_DEG + i * NAK_STEP;
      const [x1,y1] = pt(R_LORD_OUT, ang), [x2,y2] = pt(R_RASHI_IN, ang);
      out.push(`<line x1="${x1.toFixed(1)}" y1="${y1.toFixed(1)}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}" stroke="#0F172A" stroke-width="2.1"/>`);
    }
    for (let k = 0; k < 12; k++) {
      const ang = START_DEG + k * 30.0;
      const [x1,y1] = pt(R_RASHI_OUT, ang), [x2,y2] = pt(R_RASHI_IN, ang);
      out.push(`<line x1="${x1.toFixed(1)}" y1="${y1.toFixed(1)}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}" stroke="${k === 10 ? "#FFFFFF" : "#0F172A"}" stroke-width="2.8"/>`);
    }
    [[R_LORD_OUT,3.2],[R_MANTRA_OUT,2.2],[R_NAK_OUT,2.2],[R_NAV_OUT,2.4],[R_SUB_OUT,2.0],[R_RASHI_OUT,3.0],[R_RASHI_IN,3.2]]
      .forEach(([r,sw]) => out.push(`<circle cx="${CX}" cy="${CY}" r="${r}" fill="none" stroke="#0F172A" stroke-width="${sw}"/>`));

    // 7. Center 2×2 Brahmasthan Box (optional user photo like Image 2!)
    const bx0 = GX0 + CELL, by0 = GY0 + CELL, bw = CELL * 2;
    out.push(`<rect x="${bx0.toFixed(1)}" y="${by0.toFixed(1)}" width="${bw.toFixed(1)}" height="${bw.toFixed(1)}" fill="#FFFBEB" stroke="#0F172A" stroke-width="3.2"/>`);
    if (_state.centerImage) {
      defs.push(`<clipPath id="${uid}_ctr_clip"><rect x="${(bx0 + 6).toFixed(1)}" y="${(by0 + 6).toFixed(1)}" width="${(bw - 12).toFixed(1)}" height="${(bw - 12).toFixed(1)}"/></clipPath>`);
      out.push(`<image href="${_state.centerImage}" x="${(bx0 + 6).toFixed(1)}" y="${(by0 + 6).toFixed(1)}" width="${(bw - 12).toFixed(1)}" height="${(bw - 12).toFixed(1)}" preserveAspectRatio="xMidYMid slice" clip-path="url(#${uid}_ctr_clip)"/>`);
    } else {
      out.push(`<text x="${CX}" y="${CY - 12}" font-family="${FONT_LATIN}" font-size="22" font-weight="bold" fill="#92400E" text-anchor="middle" opacity="0.55">SHAKTI CHAKRA</text>`);
      out.push(`<text x="${CX}" y="${CY + 18}" font-family="${FONT_LATIN}" font-size="15" font-weight="bold" fill="#78350F" text-anchor="middle" opacity="0.50">4 × 3 Planet Feeder &amp; Linker</text>`);
    }

    // 8. Inner 12 Square Rashi Boxes (4 ROWS × 3 COLUMNS inside EVERY Rashi!)
    const itemAnchors = {};
    const itemRects = [];
    GRID_CELLS.forEach(([col, row, ridx]) => {
      const rx = GX0 + col * CELL, ry = GY0 + row * CELL;
      const [, bg, fg] = LORDS[RASHI_LORDS[ridx]];
      const isSelR = ridx === _selectedRashi;
      const isLightText = fg === "#FFFFFF";
      const gridLineCol = isLightText ? "#FFFFFF" : "#0F172A";
      const gridLineOp = isLightText ? "0.78" : "0.62";
      const rClk = interactive ? ` onclick="window.AstrolabeShaktiLinker._selectRashi(${ridx})" style="cursor:pointer;"` : "";

      // Rashi base fill
      out.push(`<rect x="${rx.toFixed(1)}" y="${ry.toFixed(1)}" width="${CELL.toFixed(1)}" height="${CELL.toFixed(1)}" fill="${bg}" stroke="${isSelR ? "#2563EB" : "#0F172A"}" stroke-width="${isSelR ? 5.2 : 3.2}"${rClk}/>`);

      // Sleek top header strip with Rashi # & Name (big readable!)
      out.push(`<text x="${(rx + CELL / 2).toFixed(1)}" y="${(ry + 14.5).toFixed(1)}" font-family="${FONT_LATIN}" font-size="16" font-weight="bold" fill="${fg}" text-anchor="middle" dominant-baseline="central" pointer-events="none">${ridx + 1} ${esc(RASHI_NAMES[ridx])}</text>`);
      if (showGrid) {
        out.push(`<line x1="${(rx + 2).toFixed(1)}" y1="${(ry + HEADER_H).toFixed(1)}" x2="${(rx + CELL - 2).toFixed(1)}" y2="${(ry + HEADER_H).toFixed(1)}" stroke="${gridLineCol}" stroke-width="1.8" stroke-opacity="${gridLineOp}"/>`);
      }

      // 4 Rows × 3 Columns CRISP table grid lines + clickable cells inside each Rashi box!
      const gx = rx + PAD_X, gy = ry + HEADER_H + PAD_Y;
      const gw = CELL - PAD_X * 2, gh = CELL - HEADER_H - PAD_Y * 2;
      if (showGrid) {
        out.push(`<rect x="${gx.toFixed(1)}" y="${gy.toFixed(1)}" width="${gw.toFixed(1)}" height="${gh.toFixed(1)}" fill="none" stroke="${gridLineCol}" stroke-width="2.2" stroke-opacity="${gridLineOp}" pointer-events="none"/>`);
        for (let vc = 1; vc < 3; vc++) {
          const lx = gx + (gw / 3) * vc;
          out.push(`<line x1="${lx.toFixed(1)}" y1="${gy.toFixed(1)}" x2="${lx.toFixed(1)}" y2="${(gy + gh).toFixed(1)}" stroke="${gridLineCol}" stroke-width="2.0" stroke-opacity="${gridLineOp}" pointer-events="none"/>`);
        }
        for (let hr = 1; hr < 4; hr++) {
          const ly = gy + (gh / 4) * hr;
          out.push(`<line x1="${gx.toFixed(1)}" y1="${ly.toFixed(1)}" x2="${(gx + gw).toFixed(1)}" y2="${ly.toFixed(1)}" stroke="${gridLineCol}" stroke-width="2.0" stroke-opacity="${gridLineOp}" pointer-events="none"/>`);
        }
      }
      for (let gr = 0; gr < 4; gr++) {
        for (let gc = 0; gc < 3; gc++) {
          const cr = getCellRect(ridx, gr, gc, 1, 1);
          const isActiveCell = interactive && ridx === _selectedRashi && gr === _selRow && gc === _selCol && _mode === "fill";
          const cellClk = interactive ? ` onclick="event.stopPropagation();window.AstrolabeShaktiLinker._clickCell(${ridx},${gr},${gc})" style="cursor:pointer;"` : "";
          out.push(`<rect x="${cr.x.toFixed(1)}" y="${cr.y.toFixed(1)}" width="${cr.w.toFixed(1)}" height="${cr.h.toFixed(1)}" fill="${isActiveCell ? "rgba(37,99,235,0.20)" : "transparent"}" stroke="${isActiveCell ? "#2563EB" : "none"}" stroke-width="${isActiveCell ? 3.2 : 0}"${cellClk}/>`);
        }
      }

      // Render fed planet items inside this Rashi
      _state.items.filter((it) => it.rashiIdx === ridx).forEach((it) => {
        const res = renderItemSvg(it, fg, it.id === _srcItemId, it.id === _destItemId, interactive, bg);
        itemAnchors[it.id] = res.anchor;
        if (res.rect) itemRects.push({ id: it.id, rashiIdx: ridx, x: res.rect.x, y: res.rect.y, w: res.rect.w, h: res.rect.h });
        out.push(res.svg);
      });
    });

    // Crisp white line between black Saturn Makara (9) & Kumbha (10)
    out.push(`<line x1="${(GX0 + 2).toFixed(1)}" y1="${(GY0 + 2 * CELL).toFixed(1)}" x2="${(GX0 + CELL - 2).toFixed(1)}" y2="${(GY0 + 2 * CELL).toFixed(1)}" stroke="#FFFFFF" stroke-width="2.2"/>`);

    // 9. LINK LINES LAYER
    //   Pass 1: Planet → Planet ALWAYS links FROM BELOW ONLY (bottom-center → bottom-center arc below both boxes)
    //   Pass 2: Planet → Pada branches directly FROM THE EXACT CENTER of the Planet-to-Planet link when linked!
    //   All lines rendered cleanly SOLID (no dashed lines).
    if (showLinks && _state.links.length) {
      out.push(`<g class="skpl-links">`);
      const planetLinks = _state.links.filter((lk) => lk.destType === "planet");
      const padaLinks = _state.links.filter((lk) => lk.destType === "pada");
      const linkMidByItem = Object.create(null); // itemId -> { x, y } center of its Planet→Planet link

      const bezierMid = (p0x, p0y, c1x, c1y, c2x, c2y, p3x, p3y) => ({
        x: (p0x + 3 * c1x + 3 * c2x + p3x) / 8,
        y: (p0y + 3 * c1y + 3 * c2y + p3y) / 8
      });

      const evalQuad = (x0, y0, cx, cy, x1, y1, t) => {
        const mt = 1 - t;
        return {
          x: mt * mt * x0 + 2 * mt * t * cx + t * t * x1,
          y: mt * mt * y0 + 2 * mt * t * cy + t * t * y1
        };
      };

      const evalCubic = (x0, y0, c1x, c1y, c2x, c2y, x1, y1, t) => {
        const mt = 1 - t;
        return {
          x: mt * mt * mt * x0 + 3 * mt * mt * t * c1x + 3 * mt * t * t * c2x + t * t * t * x1,
          y: mt * mt * mt * y0 + 3 * mt * mt * t * c1y + 3 * mt * t * t * c2y + t * t * t * y1
        };
      };

      const drawLinkPath = (dPath, col, sw) => {
        out.push(`<path d="${dPath}" fill="none" stroke="rgba(15,23,42,0.45)" stroke-width="${(sw + 2.6).toFixed(1)}" stroke-linecap="round"/>`);
        out.push(`<path d="${dPath}" fill="none" stroke="${col}" stroke-width="${sw.toFixed(1)}" stroke-linecap="round"/>`);
      };

      // Score candidate curve: heavily penalize cutting ANY other planet box, mildly prefer lowest gentle bend
      const pickBestCurve = (candidates, ignoreIds, sx, sy, tx, ty, sw) => {
        const pad = Math.max(5.5, sw * 1.4 + 2.5);
        const obstacles = itemRects.filter((rc) => !ignoreIds.has(rc.id));
        const dx = tx - sx, dy = ty - sy;
        const chord = Math.hypot(dx, dy) || 1;
        let best = candidates[0];
        let bestScore = Infinity;

        for (const cand of candidates) {
          let hits = 0;
          let nearPen = 0;
          let maxDev = 0;
          let arcLen = 0;
          let prev = { x: sx, y: sy };
          let outRashiPen = 0;
          const steps = 48;
          for (let i = 1; i <= steps; i++) {
            const t = i / steps;
            const p = cand.evalFn(t);
            arcLen += Math.hypot(p.x - prev.x, p.y - prev.y);
            prev = p;
            if (i < steps) {
              const dev = Math.abs((p.x - sx) * dy - (p.y - sy) * dx) / chord;
              if (dev > maxDev) maxDev = dev;
              if (Math.hypot(p.x - sx, p.y - sy) > 6 && Math.hypot(p.x - tx, p.y - ty) > 6) {
                for (let j = 0; j < obstacles.length; j++) {
                  const ob = obstacles[j];
                  if (p.x >= ob.x - pad && p.x <= ob.x + ob.w + pad && p.y >= ob.y - pad && p.y <= ob.y + ob.h + pad) {
                    hits++;
                    break;
                  }
                  if (p.x >= ob.x - pad - 6 && p.x <= ob.x + ob.w + pad + 6 && p.y >= ob.y - pad - 6 && p.y <= ob.y + ob.h + pad + 6) {
                    nearPen += 6;
                  }
                }
              }
              const rad = Math.hypot(p.x - CX, p.y - CY);
              if (rad > R_RASHI_IN + 18) outRashiPen += (rad - (R_RASHI_IN + 18)) * 0.6;
            }
          }
          const score = hits * 5000 + nearPen + outRashiPen + maxDev * 0.9 + Math.max(0, arcLen - chord) * 0.35 + (cand.bias || 0);
          if (score < bestScore) {
            bestScore = score;
            best = cand;
          }
        }
        return best;
      };

      // ---- PASS 1: PLANET → PLANET (BELOW ONLY, LOW-BEND & OBSTACLE-FREE!) ----
      planetLinks.forEach((lk, idx) => {
        const a = itemAnchors[lk.srcId];
        const b = itemAnchors[lk.destId];
        if (!a || !b) return;
        const col = lk.color || "#D2B48C";
        const sw = Number(lk.width) || 3.0;
        const mode = lk.curveMode || (lk.curved === false ? "straight" : "auto");

        // ALWAYS attach BOTH source & destination FROM BELOW (bottom-center joints!)
        const sx = a.bottomX ?? a.x;
        const sy = a.bottomY ?? a.y;
        const tx = b.bottomX ?? b.x;
        const ty = b.bottomY ?? b.y;
        const dx = tx - sx, dy = ty - sy;
        const dist = Math.hypot(dx, dy) || 1;
        const dip = Math.min(34, Math.max(14, dist * 0.08)) + (idx % 3) * 4;
        const bow = Math.min(30, Math.max(12, dist * 0.07));
        // Check ALL planet boxes including src & dest so line never cuts back across its own text!
        const ignoreIds = new Set();

        const mkCubic = (c1x, c1y, c2x, c2y, bias) => ({
          dPath: `M ${sx.toFixed(1)},${sy.toFixed(1)} C ${c1x.toFixed(1)},${c1y.toFixed(1)} ${c2x.toFixed(1)},${c2y.toFixed(1)} ${tx.toFixed(1)},${ty.toFixed(1)}`,
          midPt: bezierMid(sx, sy, c1x, c1y, c2x, c2y, tx, ty),
          evalFn: (t) => evalCubic(sx, sy, c1x, c1y, c2x, c2y, tx, ty, t),
          bias: bias || 0
        });

        let chosen;
        if (mode === "straight") {
          chosen = {
            dPath: `M ${sx.toFixed(1)},${sy.toFixed(1)} L ${tx.toFixed(1)},${ty.toFixed(1)}`,
            midPt: { x: (sx + tx) / 2, y: (sy + ty) / 2 },
            evalFn: (t) => ({ x: sx + dx * t, y: sy + dy * t })
          };
        } else if (mode === "left") {
          const sideX = Math.min(sx, tx) - bow;
          chosen = mkCubic(sideX, sy + (dy * 0.33) + dip * 0.35, sideX, ty - (dy * 0.33) + dip * 0.35, 0);
        } else if (mode === "right") {
          const sideX = Math.max(sx, tx) + bow;
          chosen = mkCubic(sideX, sy + (dy * 0.33) + dip * 0.35, sideX, ty - (dy * 0.33) + dip * 0.35, 0);
        } else {
          // AUTO & BELOW: prefer low gentle curve below both boxes, dip lower only if any planet blocks!
          const cands = [];
          const baseY = Math.max(sy, ty) + dip;
          [0, 26, 56, 90, 130, 175].forEach((extra, k) => {
            const my = baseY + extra;
            cands.push(mkCubic(sx + dx * 0.25, my, tx - dx * 0.25, my, k * 2));
          });
          // Also allow clean side detours below if needed
          [40, 85, 135].forEach((side) => {
            const lx = Math.min(sx, tx) - side;
            const rx = Math.max(sx, tx) + side;
            cands.push(mkCubic(lx, sy + 28, lx, ty + 28, 30));
            cands.push(mkCubic(rx, sy + 28, rx, ty + 28, 30));
          });
          chosen = pickBestCurve(cands, ignoreIds, sx, sy, tx, ty, sw);
        }

        const { dPath, midPt } = chosen;
        // Store exact center of this Planet→Planet link so Pada links branch straight from here!
        if (!linkMidByItem[lk.srcId]) linkMidByItem[lk.srcId] = midPt;
        if (!linkMidByItem[lk.destId]) linkMidByItem[lk.destId] = midPt;

        drawLinkPath(dPath, col, sw);
        out.push(`<circle cx="${sx.toFixed(1)}" cy="${sy.toFixed(1)}" r="${Math.max(4.6, sw * 1.6).toFixed(1)}" fill="${col}" stroke="#FFFFFF" stroke-width="1.6"/>`);
        out.push(`<circle cx="${tx.toFixed(1)}" cy="${ty.toFixed(1)}" r="${Math.max(4.6, sw * 1.6).toFixed(1)}" fill="${col}" stroke="#FFFFFF" stroke-width="1.6"/>`);
        if (lk.note) {
          out.push(`<text x="${midPt.x.toFixed(1)}" y="${(midPt.y - 9).toFixed(1)}" font-family="${FONT_LATIN}" font-size="13" font-weight="bold" fill="${col}" stroke="#FFFFFF" stroke-width="3" paint-order="stroke" text-anchor="middle">${esc(lk.note)}</text>`);
        }
      });

      // ---- PASS 2: PLANET → PADA (UNIFORM LOW-BEND, AUTO-ROUTES AROUND ALL PLANETS INCLUDING SOURCE!) ----
      const pCounts = Object.create(null);
      const pSeen = Object.create(null);
      padaLinks.forEach((lk) => { pCounts[lk.srcId] = (pCounts[lk.srcId] || 0) + 1; });

      padaLinks.forEach((lk) => {
        const a = itemAnchors[lk.srcId];
        const b = padaAnchors[lk.padaIdx];
        if (!a || !b) return;
        const sibIdx = pSeen[lk.srcId] || 0;
        pSeen[lk.srcId] = sibIdx + 1;
        const sibCount = pCounts[lk.srcId] || 1;
        const fanOffset = (sibIdx - (sibCount - 1) / 2) * 10;

        const col = lk.color || "#D2B48C";
        const sw = Number(lk.width) || 3.0;
        const mode = lk.curveMode || (lk.curved === false ? "straight" : "auto");

        // Use EXACT CENTER of Planet→Planet link if linked; otherwise prefer bottom-center and allow any clear edge!
        const linkCenter = linkMidByItem[lk.srcId];
        const tx = b.x, ty = b.y;
        const ignoreIds = new Set();
        const srcRect = itemRects.find((rc) => rc.id === lk.srcId);
        const startAnchors = linkCenter
          ? [{ x: linkCenter.x, y: linkCenter.y, bias: 0 }]
          : [
              { x: a.bottomX ?? a.x, y: a.bottomY ?? a.y, bias: 0 },
              { x: a.leftX ?? a.x,   y: a.leftY ?? a.y,   bias: 10 },
              { x: a.rightX ?? a.x,  y: a.rightY ?? a.y,  bias: 10 },
              { x: a.topX ?? a.x,    y: a.topY ?? a.y,    bias: 14 }
            ];

        let chosen = null;
        if (mode === "straight") {
          const st = startAnchors[0];
          const dx0 = tx - st.x, dy0 = ty - st.y;
          chosen = {
            sx: st.x, sy: st.y,
            dPath: `M ${st.x.toFixed(1)},${st.y.toFixed(1)} L ${tx.toFixed(1)},${ty.toFixed(1)}`,
            lx: (st.x + tx) / 2, ly: (st.y + ty) / 2,
            evalFn: (t) => ({ x: st.x + dx0 * t, y: st.y + dy0 * t })
          };
        } else {
          const allCands = [];
          startAnchors.forEach((sa) => {
            const ax = sa.x, ay = sa.y, abias = sa.bias;
            const dx = tx - ax, dy = ty - ay;
            const dist = Math.hypot(dx, dy) || 1;
            const nx = -dy / dist, ny = dx / dist;
            const baseBend = Math.min(20, Math.max(8, dist * 0.05));
            const mx0 = (ax + tx) / 2, my0 = (ay + ty) / 2;

            const mkQ = (cpx, cpy, bias) => ({
              sx: ax, sy: ay,
              dPath: `M ${ax.toFixed(1)},${ay.toFixed(1)} Q ${cpx.toFixed(1)},${cpy.toFixed(1)} ${tx.toFixed(1)},${ty.toFixed(1)}`,
              lx: (ax + 2 * cpx + tx) / 4,
              ly: (ay + 2 * cpy + ty) / 4,
              evalFn: (t) => evalQuad(ax, ay, cpx, cpy, tx, ty, t),
              bias: abias + (bias || 0)
            });
            const mkC = (c1x, c1y, c2x, c2y, bias) => {
              const mp = bezierMid(ax, ay, c1x, c1y, c2x, c2y, tx, ty);
              return {
                sx: ax, sy: ay,
                dPath: `M ${ax.toFixed(1)},${ay.toFixed(1)} C ${c1x.toFixed(1)},${c1y.toFixed(1)} ${c2x.toFixed(1)},${c2y.toFixed(1)} ${tx.toFixed(1)},${ty.toFixed(1)}`,
                lx: mp.x, ly: mp.y,
                evalFn: (t) => evalCubic(ax, ay, c1x, c1y, c2x, c2y, tx, ty, t),
                bias: abias + (bias || 0)
              };
            };

            const prefBend = baseBend + fanOffset;
            const dirSign = (mode === "left" && nx > 0) || (mode === "right" && nx < 0) || (mode === "below" && ny < 0) ? -1 : 1;
            allCands.push(mkQ(mx0 + nx * Math.abs(prefBend) * dirSign, my0 + ny * Math.abs(prefBend) * dirSign, 0));
            allCands.push(mkQ(mx0 - nx * Math.abs(prefBend) * dirSign, my0 - ny * Math.abs(prefBend) * dirSign, 3));
            [32, 54, 80, 112, 150, 195, 245, 300].forEach((bAmt, k) => {
              allCands.push(mkQ(mx0 + nx * bAmt, my0 + ny * bAmt, 8 + k * 4));
              allCands.push(mkQ(mx0 - nx * bAmt, my0 - ny * bAmt, 8 + k * 4));
            });
            if (srcRect) {
              const exitY = ay + 24;
              allCands.push(mkC(ax - Math.max(36, srcRect.w * 0.6), exitY, srcRect.x - 24, ty, 6));
              allCands.push(mkC(ax + Math.max(36, srcRect.w * 0.6), exitY, srcRect.x + srcRect.w + 24, ty, 6));
            }
            const minX = Math.min(ax, tx), maxX = Math.max(ax, tx);
            const minY = Math.min(ay, ty), maxY = Math.max(ay, ty);
            [28, 68, 118, 175].forEach((clr, k) => {
              allCands.push(mkC(ax + dx * 0.22, maxY + clr, tx - dx * 0.22, maxY + clr, 14 + k * 5));
              allCands.push(mkC(ax + dx * 0.22, minY - clr, tx - dx * 0.22, minY - clr, 18 + k * 5));
              allCands.push(mkC(minX - clr, ay + dy * 0.22, minX - clr, ty - dy * 0.22, 18 + k * 5));
              allCands.push(mkC(maxX + clr, ay + dy * 0.22, maxX + clr, ty - dy * 0.22, 18 + k * 5));
            });
          });
          // Run pickBestCurve per startAnchor using its own sx, sy, then pick overall lowest score
          const pad = Math.max(5.5, sw * 1.4 + 2.5);
          const obstacles = itemRects.filter((rc) => !ignoreIds.has(rc.id));
          let bestScore = Infinity;
          for (const cand of allCands) {
            const dxC = tx - cand.sx, dyC = ty - cand.sy;
            const chordC = Math.hypot(dxC, dyC) || 1;
            let hits = 0, nearPen = 0, maxDev = 0, arcLen = 0, outRashiPen = 0;
            let prev = { x: cand.sx, y: cand.sy };
            const steps = 48;
            for (let i = 1; i <= steps; i++) {
              const t = i / steps;
              const p = cand.evalFn(t);
              arcLen += Math.hypot(p.x - prev.x, p.y - prev.y);
              prev = p;
              if (i < steps) {
                const dev = Math.abs((p.x - cand.sx) * dyC - (p.y - cand.sy) * dxC) / chordC;
                if (dev > maxDev) maxDev = dev;
                if (Math.hypot(p.x - cand.sx, p.y - cand.sy) > 6 && Math.hypot(p.x - tx, p.y - ty) > 6) {
                  for (let j = 0; j < obstacles.length; j++) {
                    const ob = obstacles[j];
                    if (p.x >= ob.x - pad && p.x <= ob.x + ob.w + pad && p.y >= ob.y - pad && p.y <= ob.y + ob.h + pad) {
                      hits++;
                      break;
                    }
                    if (p.x >= ob.x - pad - 6 && p.x <= ob.x + ob.w + pad + 6 && p.y >= ob.y - pad - 6 && p.y <= ob.y + ob.h + pad + 6) {
                      nearPen += 6;
                    }
                  }
                }
                const rad = Math.hypot(p.x - CX, p.y - CY);
                if (rad > R_RASHI_IN + 18) outRashiPen += (rad - (R_RASHI_IN + 18)) * 0.6;
              }
            }
            const sc = hits * 5000 + nearPen + outRashiPen + maxDev * 0.9 + Math.max(0, arcLen - chordC) * 0.35 + (cand.bias || 0);
            if (sc < bestScore) { bestScore = sc; chosen = cand; }
          }
        }

        const { sx, sy, dPath, lx, ly } = chosen;
        drawLinkPath(dPath, col, sw);
        // Clean uniform solid junction dot (hub dot when branching from center of Planet→Planet link!)
        out.push(`<circle cx="${sx.toFixed(1)}" cy="${sy.toFixed(1)}" r="${(linkCenter ? Math.max(6.2, sw * 2.1) : Math.max(4.6, sw * 1.6)).toFixed(1)}" fill="${col}" stroke="#FFFFFF" stroke-width="1.8"/>`);
        // BOLD solid extension line going past the Rashi ring into the target Navamsha Pada ring
        const extSw = Math.max(4.6, sw * 1.55);
        out.push(`<line x1="${b.x.toFixed(1)}" y1="${b.y.toFixed(1)}" x2="${b.outerX.toFixed(1)}" y2="${b.outerY.toFixed(1)}" stroke="rgba(15,23,42,0.45)" stroke-width="${(extSw + 2.4).toFixed(1)}" stroke-linecap="round"/>`);
        out.push(`<line x1="${b.x.toFixed(1)}" y1="${b.y.toFixed(1)}" x2="${b.outerX.toFixed(1)}" y2="${b.outerY.toFixed(1)}" stroke="${col}" stroke-width="${extSw.toFixed(1)}" stroke-linecap="round"/>`);
        out.push(`<circle cx="${b.x.toFixed(1)}" cy="${b.y.toFixed(1)}" r="${Math.max(5.5, sw * 1.9).toFixed(1)}" fill="${col}" stroke="#FFFFFF" stroke-width="1.8"/>`);
        if (lk.note) {
          out.push(`<text x="${lx.toFixed(1)}" y="${(ly - 8).toFixed(1)}" font-family="${FONT_LATIN}" font-size="13" font-weight="bold" fill="${col}" stroke="#FFFFFF" stroke-width="3" paint-order="stroke" text-anchor="middle">${esc(lk.note)}</text>`);
        }
      });
      out.push(`</g>`);
    }

    return `<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="0 0 1980 1980" width="100%" style="max-width:790px;height:auto;display:block;margin:0 auto;border-radius:14px;box-shadow:0 8px 26px rgba(15,23,42,0.18);"><defs>${defs.join("")}</defs>${out.join("")}</svg>`;
  }

  // ==================== ITEM & LINK MUTATIONS ====================
  function autoSpanForRule(ruleId, tokenCount, row, col) {
    const n = Math.max(1, Number(tokenCount) || 1);
    if (ruleId === "inv_merged_h" || ruleId === "grp_merged_h") {
      return { rowSpan: 1, colSpan: Math.max(1, Math.min(3 - col, n)) };
    }
    if (ruleId === "inv_merged_v" || ruleId === "grp_merged_v") {
      return { rowSpan: Math.max(1, Math.min(4 - row, n)), colSpan: 1 };
    }
    return { rowSpan: 1, colSpan: 1 };
  }

  function upsertItem() {
    const rawVal = (typeof document !== "undefined" && document.getElementById("skplText")?.value) ?? _inputText;
    _inputText = rawVal;
    const tokens = splitTokens(_inputText);
    if (!tokens.length) { _statusMsg = "Type at least one planet code (e.g. JU, VE, SU SU SU)."; rerender(); return; }
    const isGroupRule = ["inv_merged_h","grp_merged_h","inv_merged_v","grp_merged_v"].includes(_selectedRule);
    // When Group/Merged is selected, automatically place 1 planet in 1 box and 2nd planet in next box!
    if (isGroupRule && tokens.length > 1) {
      const sp = autoSpanForRule(_selectedRule, tokens.length, _selRow, _selCol);
      _rowSpan = sp.rowSpan;
      _colSpan = sp.colSpan;
    }
    const text = tokens.join(" ");
    // Clear any cells cleanly overlapped by this group's boxes so no stale text stacks underneath
    const r0 = _selRow, r1 = _selRow + _rowSpan - 1;
    const c0 = _selCol, c1 = _selCol + _colSpan - 1;
    const existingIdx = _state.items.findIndex((x) => x.rashiIdx === _selectedRashi && x.row === _selRow && x.col === _selCol);
    const keepId = existingIdx >= 0 ? _state.items[existingIdx].id : ("pl_" + Date.now().toString(36) + "_" + Math.floor(Math.random() * 999));
    _state.items = _state.items.filter((x) => {
      if (x.id === keepId || x.rashiIdx !== _selectedRashi) return true;
      const xr1 = x.row + (x.rowSpan || 1) - 1;
      const xc1 = x.col + (x.colSpan || 1) - 1;
      const overlaps = !(x.row > r1 || xr1 < r0 || x.col > c1 || xc1 < c0);
      return !overlaps;
    });
    const newItem = { id: keepId, rashiIdx: _selectedRashi, row: _selRow, col: _selCol, rowSpan: _rowSpan, colSpan: _colSpan, rule: _selectedRule, text };
    const idxNow = _state.items.findIndex((x) => x.id === keepId);
    if (idxNow >= 0) _state.items[idxNow] = newItem; else _state.items.push(newItem);
    _srcItemId = keepId;
    const ruleNum = OUTPUT_RULES.find((r) => r.id === _selectedRule)?.num || 1;
    _statusMsg = `✓ Placed ${text} in ${RASHI_NAMES[_selectedRashi]} (R${_selRow + 1}C${_selCol + 1}${(_rowSpan > 1 || _colSpan > 1) ? ` · span ${_rowSpan}×${_colSpan} boxes (1 planet/box)` : ""}) — Rule #${ruleNum}`;
    persistState();
    rerender();
  }

  function deleteItem(id) {
    _state.items = _state.items.filter((x) => x.id !== id);
    _state.links = _state.links.filter((l) => l.srcId !== id && l.destId !== id);
    if (_srcItemId === id) _srcItemId = "";
    if (_destItemId === id) _destItemId = "";
    persistState();
    rerender();
  }

  function addLink(srcId, destType, destIdOrPada) {
    if (!srcId) { _statusMsg = "Select a Source planet first."; rerender(); return; }
    const exists = _state.links.some((l) =>
      l.srcId === srcId && l.destType === destType &&
      (destType === "planet" ? l.destId === destIdOrPada : l.padaIdx === destIdOrPada)
    );
    if (exists) {
      // Toggle off on duplicate click for effortless multi-select editing!
      _state.links = _state.links.filter((l) => !(
        l.srcId === srcId && l.destType === destType &&
        (destType === "planet" ? l.destId === destIdOrPada : l.padaIdx === destIdOrPada)
      ));
      _statusMsg = "Removed existing link line.";
    } else {
      if (destType === "planet" && destIdOrPada === srcId) {
        _statusMsg = "Pick a different Destination planet.";
        rerender(); return;
      }
      _state.links.push({
        id: "lk_" + Date.now().toString(36) + "_" + Math.floor(Math.random() * 999),
        srcId,
        destType,
        destId: destType === "planet" ? destIdOrPada : "",
        padaIdx: destType === "pada" ? Number(destIdOrPada) : -1,
        color: _linkColor,
        width: _linkWidth,
        dashed: _linkDashed,
        curved: _linkCurveMode !== "straight",
        curveMode: _linkCurveMode,
        note: _linkNote.trim()
      });
      if (destType === "pada") {
        const pi = getPadaInfo(destIdOrPada);
        _statusMsg = `✓ Linked → ${pi.rashiName} · ${pi.nakName} P${pi.padaNum} (Nav ${pi.navSign})`;
      } else {
        const dIt = _state.items.find((x) => x.id === destIdOrPada);
        _statusMsg = `✓ Linked → ${dIt ? `${RASHI_NAMES[dIt.rashiIdx]} ${dIt.text}` : "planet"}`;
      }
    }
    persistState();
    rerender();
  }

  // ==================== PHOTO EXAMPLE PRESET (Matches Image 2!) ====================
  function loadPhotoExample() {
    _state = emptyState();
    _state.title = "Shakti Chakra Example (7 Rules + 9-Pada Links)";
    const mk = (id, rashiIdx, row, col, rowSpan, colSpan, rule, text) =>
      ({ id, rashiIdx, row, col, rowSpan, colSpan, rule, text });
    _state.items = [
      mk("ex_me1", 11, 1, 0, 1, 2, "grp_merged_h", "JU JU"),
      mk("ex_me2", 11, 1, 2, 1, 1, "ind_plain",    "VE"),
      mk("ex_ar1",  0, 1, 0, 1, 3, "inv_merged_h", "MA RA JU"),
      mk("ex_ar2",  0, 2, 0, 1, 2, "grp_merged_h", "MA JU"),
      mk("ex_ta1",  1, 1, 0, 1, 2, "grp_merged_h", "MO MO"),
      mk("ex_cn1",  3, 0, 1, 4, 1, "grp_merged_v", "MA MA MA MA"),
      mk("ex_le1",  4, 0, 0, 1, 3, "inv_merged_h", "MA MA KE"),
      mk("ex_le2",  4, 1, 0, 1, 3, "grp_merged_h", "MA MA KE"),
      mk("ex_le3",  4, 2, 0, 1, 3, "inv_merged_h", "MA MA KE"),
      mk("ex_vi1",  5, 0, 0, 1, 2, "ind_box",      "ME SU"),
      mk("ex_vi2",  5, 1, 0, 1, 2, "inv_merged_h", "ME SU"),
      mk("ex_vi3",  5, 2, 1, 1, 2, "grp_merged_h", "MO MO"),
      mk("ex_li1",  6, 1, 0, 1, 1, "ind_box",      "MO"),
      mk("ex_sc1",  7, 0, 0, 3, 1, "grp_merged_v", "SU SU SU"),
      mk("ex_sc2",  7, 0, 1, 3, 1, "inv_merged_v", "SU SU SU"),
      mk("ex_sg1",  8, 1, 0, 1, 2, "grp_merged_h", "JU SU"),
      mk("ex_sg2",  8, 2, 0, 1, 2, "ind_box",      "SU"),
      mk("ex_sg3",  8, 2, 2, 1, 1, "ind_plain",    "MA"),
      mk("ex_cp1",  9, 0, 0, 1, 2, "grp_merged_h", "VE VE"),
      mk("ex_cp2",  9, 1, 0, 1, 2, "inv_merged_h", "VE VE"),
      mk("ex_cp3",  9, 2, 0, 1, 1, "ind_box",      "VE"),
      mk("ex_cp4",  9, 3, 1, 1, 1, "ind_plain",    "MO"),
      mk("ex_aq1", 10, 0, 0, 1, 2, "grp_merged_h", "ME ME"),
      mk("ex_aq2", 10, 2, 1, 1, 1, "ind_box",      "ME")
    ];
    _state.links = [
      { id:"xl1", srcId:"ex_me1", destType:"pada",   destId:"",       padaIdx:101, color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" },
      { id:"xl2", srcId:"ex_me1", destType:"pada",   destId:"",       padaIdx:105, color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" },
      { id:"xl3", srcId:"ex_aq1", destType:"pada",   destId:"",       padaIdx:92,  color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" },
      { id:"xl4", srcId:"ex_aq2", destType:"pada",   destId:"",       padaIdx:94,  color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" },
      { id:"xl5", srcId:"ex_cp1", destType:"pada",   destId:"",       padaIdx:85,  color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" },
      { id:"xl6", srcId:"ex_cp4", destType:"pada",   destId:"",       padaIdx:82,  color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" },
      { id:"xl7", srcId:"ex_vi3", destType:"planet", destId:"ex_li1", padaIdx:-1,  color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" },
      { id:"xl7p", srcId:"ex_vi3", destType:"pada",  destId:"",       padaIdx:54,  color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" },
      { id:"xl8", srcId:"ex_le2", destType:"pada",   destId:"",       padaIdx:40,  color:"#D2B48C", width:3.0, dashed:false, curved:true, note:"" }
    ];
    _srcItemId = "ex_me1";
    _selectedRashi = 11;
    _padaFilterRashi = 11;
    _statusMsg = "✓ Loaded Photo Example (all 7 output rules + sample planet & 9-Pada links)!";
    persistState();
    rerender();
  }

  function importBirthChart() {
    try {
      const cfg = global.AstrolabeShaktiSoft?._getCfg?.() || {
        name:"Bhuvnesh", birthDate:"1975-08-19", birthTime:"14:55", city:"Hoshiarpur", lat:31.5143, lon:75.9115, tz:330
      };
      const prof = global.AstrolabeShaktiSurvey?.computeWholeSignProfile?.(cfg);
      if (!prof) { _statusMsg = "Shakti Dasha engine not loaded."; rerender(); return; }
      _state = emptyState();
      _state.title = `${cfg.name || "Client"} — Birth Chart Shakti Links`;
      const counts = {};
      Object.entries(prof.planetMeta).forEach(([pName, meta]) => {
        const rIdx = meta.signIdx;
        const n = counts[rIdx] || 0;
        counts[rIdx] = n + 1;
        const row = Math.min(3, Math.floor(n / 3));
        const col = n % 3;
        const abbr = PLANET_ABBR_MAP[pName] || pName.slice(0, 2).toUpperCase();
        const id = "bc_" + abbr + "_" + rIdx;
        _state.items.push({ id, rashiIdx: rIdx, row, col, rowSpan: 1, colSpan: 1, rule: "ind_box", text: abbr });
        // Automatically link each planet to its exact natal Nakshatra Pada on the outer ring!
        const lon = Number.isFinite(meta.sidLon) ? meta.sidLon : (Number.isFinite(meta.sid) ? meta.sid : rIdx * 30);
        const padaIdx = Math.max(0, Math.min(107, Math.floor(normDeg(lon) / (360 / 108))));
        _state.links.push({
          id: "bcl_" + abbr, srcId: id, destType: "pada", destId: "", padaIdx,
          color: "#D2B48C",
          width: 3.0, dashed: false, curved: true, note: ""
        });
      });
      _statusMsg = `✓ Imported ${cfg.name}'s 9 natal planets & auto-linked each to its exact Pada!`;
      persistState();
      rerender();
    } catch (e) {
      _statusMsg = "Could not import birth chart: " + e.message;
      rerender();
    }
  }

  // ==================== UI STYLES ====================
  function ensureStyles() {
    if (document.getElementById("skLinkerStyles")) return;
    const s = document.createElement("style");
    s.id = "skLinkerStyles";
    s.textContent = `
      .skpl-wrap{display:flex;flex-direction:column;gap:12px;}
      .skpl-hero{background:linear-gradient(135deg,#1e1b4b,#4c1d95 55%,#7c2d12);color:#fff;border:2.5px solid #ffd54f;border-radius:16px;padding:13px 16px;}
      .skpl-hero h3{margin:0;color:#ffd54f;font-size:1.15rem;}
      .skpl-main{display:grid;grid-template-columns:minmax(310px,1.05fr) minmax(320px,1fr);gap:14px;align-items:start;}
      @media (max-width:960px){.skpl-main{grid-template-columns:1fr;}}
      .skpl-card{background:#fff;border:1.5px solid #cbd5e1;border-radius:13px;padding:12px;}
      .skpl-card h4{margin:0 0 8px;color:#4c1d95;font-size:0.93rem;border-bottom:1.5px solid #ede9fe;padding-bottom:4px;}
      .skpl-modes{display:grid;grid-template-columns:repeat(3,1fr);gap:6px;margin-bottom:8px;}
      .skpl-mbtn{min-height:48px;border:2px solid #cbd5e1;border-radius:10px;background:#f8fafc;color:#1e293b;font-weight:800;font-size:0.78rem;cursor:pointer;padding:4px 6px;}
      .skpl-mbtn.active{background:linear-gradient(135deg,#4c1d95,#1d4ed8);color:#ffd54f;border-color:#ffd54f;}
      .skpl-rgrid{display:grid;grid-template-columns:repeat(4,1fr);gap:5px;margin-bottom:8px;}
      .skpl-rbtn{min-height:40px;border:2px solid #334155;border-radius:8px;font-weight:800;font-size:0.73rem;cursor:pointer;}
      .skpl-rbtn.active{outline:3px solid #2563EB;outline-offset:1px;}
      .skpl-matrix{display:grid;grid-template-columns:repeat(3,1fr);gap:5px;background:#f1f5f9;padding:7px;border-radius:10px;border:1.5px solid #94a3b8;}
      .skpl-mcell{min-height:48px;border-radius:7px;border:1.5px solid #64748b;background:#fff;color:#0f172a;font-size:0.74rem;font-weight:800;cursor:pointer;display:flex;flex-direction:column;align-items:center;justify-content:center;padding:3px;text-align:center;}
      .skpl-mcell.active{border:2.5px solid #2563EB;background:#dbeafe;}
      .skpl-mcell.filled{background:#fef9c3;border-color:#ca8a04;}
      .skpl-rule-grid{display:grid;grid-template-columns:repeat(2,1fr);gap:5px;margin:6px 0;}
      .skpl-rule{min-height:48px;border:1.8px solid #cbd5e1;border-radius:9px;background:#fff;color:#1e293b;padding:5px 7px;cursor:pointer;text-align:left;font-size:0.73rem;}
      .skpl-rule.active{border-color:#4c1d95;background:#ede9fe;color:#4c1d95;}
      .skpl-rule b{display:block;font-size:0.77rem;}
      .skpl-pchips{display:flex;flex-wrap:wrap;gap:4px;margin:6px 0;}
      .skpl-pchip{min-width:44px;min-height:38px;border:1.5px solid #475569;border-radius:8px;background:#f8fafc;font-weight:900;font-size:0.78rem;cursor:pointer;}
      .skpl-pchip:hover{background:#e0e7ff;}
      .skpl-pada-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:5px;margin-top:6px;}
      .skpl-pada-btn{min-height:44px;border:1.8px solid #94a3b8;border-radius:8px;background:#fff;font-size:0.7rem;font-weight:800;cursor:pointer;padding:4px;color:#0f172a;}
      .skpl-pada-btn.linked{background:#dcfce7;border-color:#16a34a;color:#14532d;}
      .skpl-tbl{width:100%;border-collapse:collapse;font-size:0.76rem;border:2px solid #334155;}
      .skpl-tbl th{background:#4c1d95;color:#ffd54f;padding:6px 6px;text-align:left;border:1.5px solid #334155;}
      .skpl-tbl td{padding:5px 6px;border:1.5px solid #475569;vertical-align:middle;}
      .skpl-note{background:#fef3c7;border-left:4px solid #d97706;padding:6px 10px;border-radius:7px;font-size:0.78rem;color:#78350f;font-weight:700;}
    `;
    document.head.appendChild(s);
  }

  // ==================== RENDER MODULE ====================
  function renderInto(hostEl) {
    if (!hostEl) return;
    ensureStyles();

    const rashiBtnHtml = RASHI_NAMES.map((rn, idx) => {
      const [, bg, fg] = LORDS[RASHI_LORDS[idx]];
      return `<button type="button" class="skpl-rbtn ${_selectedRashi === idx ? "active" : ""}" style="background:${bg};color:${fg};" onclick="window.AstrolabeShaktiLinker._selectRashi(${idx})">${idx + 1} ${rn}</button>`;
    }).join("");

    // 4×3 mini matrix for the currently selected Rashi (shows 1 planet per box across spanned groups!)
    const matrixCells = [];
    for (let gr = 0; gr < 4; gr++) {
      for (let gc = 0; gc < 3; gc++) {
        const hit = _state.items.find((it) =>
          it.rashiIdx === _selectedRashi &&
          gr >= it.row && gr < it.row + (it.rowSpan || 1) &&
          gc >= it.col && gc < it.col + (it.colSpan || 1)
        );
        let cellTxt = "Empty";
        let rNum = "";
        if (hit) {
          rNum = OUTPUT_RULES.find((o) => o.id === hit.rule)?.num || 1;
          const tks = splitTokens(hit.text);
          const isHoriz = hit.rule === "inv_merged_h" || hit.rule === "grp_merged_h";
          const isVert = hit.rule === "inv_merged_v" || hit.rule === "grp_merged_v";
          if (isHoriz && (hit.colSpan || 1) > 1) cellTxt = tks[gc - hit.col] || "";
          else if (isVert && (hit.rowSpan || 1) > 1) cellTxt = tks[gr - hit.row] || "";
          else cellTxt = hit.text;
        }
        const isAct = gr === _selRow && gc === _selCol;
        matrixCells.push(`<button type="button" class="skpl-mcell ${hit ? "filled" : ""} ${isAct ? "active" : ""}" onclick="window.AstrolabeShaktiLinker._clickCell(${_selectedRashi},${gr},${gc})">
          <small style="opacity:0.65;">R${gr + 1}·C${gc + 1}</small>
          <span>${hit ? `${esc(cellTxt)} <b style="color:#4c1d95;">#${rNum}</b>` : "Empty"}</span>
        </button>`);
      }
    }

    // Source & Destination Dropdowns (ALL fed items across all 12 Rashis)
    const itemOpts = _state.items.map((it) => {
      const lbl = `${it.rashiIdx + 1} ${RASHI_NAMES[it.rashiIdx]} · R${it.row + 1}C${it.col + 1} · ${it.text}`;
      return [it.id, lbl];
    });
    const srcSelectHtml = itemOpts.length
      ? itemOpts.map(([id, lbl]) => `<option value="${esc(id)}" ${id === _srcItemId ? "selected" : ""}>${esc(lbl)}</option>`).join("")
      : `<option value="">(Add a planet first)</option>`;
    const destSelectHtml = itemOpts.length
      ? itemOpts.map(([id, lbl]) => `<option value="${esc(id)}" ${id === _destItemId ? "selected" : ""}>${esc(lbl)}</option>`).join("")
      : `<option value="">(Add destination planet)</option>`;

    // Option B — Available 9 Padas for the selected Rashi (or all 108!)
    const padasToShow = _showAll108
      ? Array.from({ length: 108 }, (_, i) => getPadaInfo(i))
      : getRashi9Padas(_padaFilterRashi);
    const padaBtnsHtml = padasToShow.map((pi) => {
      const isLinked = _state.links.some((l) => l.srcId === _srcItemId && l.destType === "pada" && l.padaIdx === pi.padaIdx);
      const [, bg, fg] = LORDS[pi.navLordKey];
      return `<button type="button" class="skpl-pada-btn ${isLinked ? "linked" : ""}" onclick="window.AstrolabeShaktiLinker._togglePadaLink(${pi.padaIdx})" title="${esc(pi.fullLabel)}">
        <span style="display:inline-block;width:10px;height:10px;border-radius:50%;background:${bg};border:1px solid #0f172a;margin-right:3px;vertical-align:middle;"></span>
        <b>${esc(pi.shortLabel)}</b><br/>
        <small style="color:#475569;">Nav ${pi.navSign} (${pi.navLordKey})</small>
      </button>`;
    }).join("");

    // Links Table
    const linkRows = _state.links.map((lk, idx) => {
      const sIt = _state.items.find((x) => x.id === lk.srcId);
      const sLbl = sIt ? `${RASHI_NAMES[sIt.rashiIdx]} R${sIt.row + 1}C${sIt.col + 1}: <b>${esc(sIt.text)}</b>` : "Missing";
      let dLbl = "";
      if (lk.destType === "planet") {
        const dIt = _state.items.find((x) => x.id === lk.destId);
        dLbl = dIt ? `Planet → ${RASHI_NAMES[dIt.rashiIdx]} R${dIt.row + 1}C${dIt.col + 1}: <b>${esc(dIt.text)}</b>` : "Missing";
      } else {
        const pi = getPadaInfo(lk.padaIdx);
        dLbl = `Pada → <b>${pi.rashiName} · ${pi.nakName} P${pi.padaNum}</b> (Nav ${pi.navSign})`;
      }
      const cMode = lk.curveMode || (lk.curved === false ? "straight" : "auto");
      return `<tr>
        <td>#${idx + 1}</td>
        <td>${sLbl}</td>
        <td>${dLbl}</td>
        <td>
          <span style="display:inline-block;width:14px;height:6px;background:${lk.color};border-radius:3px;vertical-align:middle;"></span>
          <select style="padding:2px 4px;border-radius:5px;border:1px solid #94a3b8;font-size:0.71rem;" onchange="window.AstrolabeShaktiLinker._setLinkCurve('${esc(lk.id)}', this.value)">
            ${[["auto","Auto Curve"],["below","Below Center"],["left","Left Curve"],["right","Right Curve"],["straight","Straight"]].map(([m,l]) => `<option value="${m}" ${cMode===m?"selected":""}>${l}</option>`).join("")}
          </select>
        </td>
        <td><button type="button" class="btn btn-xs btn-red" onclick="window.AstrolabeShaktiLinker._delLink('${esc(lk.id)}')">✕</button></td>
      </tr>`;
    }).join("");

    // Saved Charts list
    const saved = getSavedList();
    const savedOpts = saved.map((s, i) => `<option value="${i}">${esc(s.title)} (${s.items?.length || 0}p · ${s.links?.length || 0}l)</option>`).join("");

    const activeCellItem = _state.items.find((x) => x.rashiIdx === _selectedRashi && x.row === _selRow && x.col === _selCol);

    hostEl.innerHTML = `<div class="skpl-wrap">
      <div class="skpl-hero">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
          <div>
            <h3>🔗 Shakti Chakra Planet Feeder &amp; 9-Pada Linker Studio</h3>
            <small style="color:#fef3c7;">4 Rows × 3 Columns per Rashi · 7 Planet Text→Output Rules · Click Source→Destination Planet &amp; 9-Pada Link Lines</small>
          </div>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeShaktiLinker._loadPhotoExample()">📋 Load Photo Example</button>
            <button type="button" class="btn btn-xs btn-green" onclick="window.AstrolabeShaktiLinker._importBirth()">✨ Import Birth Planets</button>
            <button type="button" class="btn btn-xs btn-blue" onclick="window.AstrolabeShaktiLinker.exportSvg()">⬇ SVG</button>
            <button type="button" class="btn btn-xs btn-blue" onclick="window.AstrolabeShaktiLinker.exportPng()">🖼 PNG</button>
            <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeShaktiLinker.printPdf()">🖨 Print PDF</button>
            <button type="button" class="btn btn-xs btn-red" onclick="window.AstrolabeShaktiLinker._clearAll()">🗑 Clear</button>
          </div>
        </div>
        <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;margin-top:8px;">
          <input id="skplTitle" value="${esc(_state.title)}" placeholder="Chart Title" style="flex:1;min-width:190px;padding:6px 9px;border-radius:8px;border:1.5px solid #ffd54f;font-weight:800;"/>
          <button type="button" class="btn btn-xs btn-gold" onclick="window.AstrolabeShaktiLinker._saveNamed()">💾 Save Chart</button>
          ${saved.length ? `<select id="skplLoadSaved" style="padding:5px;border-radius:8px;border:1.5px solid #ffd54f;font-size:0.75rem;"><option value="">Load Saved (${saved.length})…</option>${savedOpts}</select>` : ""}
          <label style="font-size:0.75rem;color:#fef3c7;display:inline-flex;align-items:center;gap:4px;cursor:pointer;"><input type="checkbox" ${_state.showGrid ? "checked" : ""} onchange="window.AstrolabeShaktiLinker._toggleGrid(this.checked)"/> Grid Lines</label>
          <label style="font-size:0.75rem;color:#fef3c7;display:inline-flex;align-items:center;gap:4px;cursor:pointer;"><input type="checkbox" ${_state.showLinks ? "checked" : ""} onchange="window.AstrolabeShaktiLinker._toggleLinks(this.checked)"/> Link Lines (${_state.links.length})</label>
        </div>
      </div>

      ${_statusMsg ? `<div class="skpl-note">${esc(_statusMsg)}</div>` : ""}

      <div class="skpl-main">
        <!-- LEFT: INTERACTIVE SHAKTI CHAKRA WHEEL -->
        <div class="skpl-card" style="padding:10px;">
          <div class="skpl-modes">
            <button type="button" class="skpl-mbtn ${_mode === "fill" ? "active" : ""}" onclick="window.AstrolabeShaktiLinker._setMode('fill')">✏ Fill 4×3 Mode<br/><small>Tap cell on wheel</small></button>
            <button type="button" class="skpl-mbtn ${_mode === "link_planet" ? "active" : ""}" onclick="window.AstrolabeShaktiLinker._setMode('link_planet')">🔗 Option A: Planet→Planet<br/><small>Tap Src → Dest box</small></button>
            <button type="button" class="skpl-mbtn ${_mode === "link_pada" ? "active" : ""}" onclick="window.AstrolabeShaktiLinker._setMode('link_pada')">🎯 Option B: Planet→9 Padas<br/><small>Tap Src → Pada ring</small></button>
          </div>
          ${buildLinkerWheelSvg({ uid:"skplMain", interactive:true })}
          <div style="margin-top:8px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;font-size:0.73rem;color:#475569;">
            <span><b>Color Key:</b> Saturn <span style="background:#000;color:#fff;padding:1px 5px;border-radius:4px;">Black</span> · Venus <span style="background:#D1D5DB;color:#111;padding:1px 5px;border-radius:4px;">Grey</span> · Rahu/Ketu <span style="border:1px solid #000;padding:1px 5px;border-radius:4px;">White</span></span>
            <div style="display:flex;gap:5px;align-items:center;">
              <label class="btn btn-xs btn-outline" style="cursor:pointer;">🖼 Center Photo<input type="file" accept="image/*" style="display:none;" onchange="window.AstrolabeShaktiLinker._uploadCenter(this)"/></label>
              ${_state.centerImage ? `<button type="button" class="btn btn-xs btn-red" onclick="window.AstrolabeShaktiLinker._clearCenter()">Remove Photo</button>` : ""}
            </div>
          </div>
        </div>

        <!-- RIGHT: 12-RASHI FEEDER + 7 OUTPUT RULES + SOURCE/DESTINATION LINKING -->
        <div style="display:flex;flex-direction:column;gap:12px;">
          <!-- STEP 1: CHOOSE RASHI & 4×3 CELL (#3 Rule!) -->
          <div class="skpl-card">
            <h4>① Ask Which Rashi to Fill (Rule #3) — &amp; 4×3 Cell Grid</h4>
            <div class="skpl-rgrid">${rashiBtnHtml}</div>
            <div style="display:grid;grid-template-columns:1fr 1.15fr;gap:10px;align-items:start;">
              <div>
                <div style="font-size:0.73rem;font-weight:800;color:#334155;margin-bottom:4px;">${_selectedRashi + 1} ${RASHI_NAMES[_selectedRashi]} (${RASHI_EN[_selectedRashi]}) — 4 Rows × 3 Cols</div>
                <div class="skpl-matrix">${matrixCells.join("")}</div>
              </div>
              <div>
                <label style="font-size:0.73rem;font-weight:800;color:#4c1d95;">Planet Text (space-separated for groups):</label>
                <input id="skplText" value="${esc(_inputText)}" placeholder="e.g. JU or SU SU SU or KE KE KE" style="width:100%;padding:7px 9px;border:2px solid #7c3aed;border-radius:8px;font-weight:900;font-size:0.9rem;margin-top:3px;"/>
                <div class="skpl-pchips">
                  ${PLANET_CHIPS.map((c) => `<button type="button" class="skpl-pchip" onclick="window.AstrolabeShaktiLinker._appendPlanet('${c}')">${c}</button>`).join("")}
                  <button type="button" class="skpl-pchip" style="background:#fee2e2;color:#991b1b;" onclick="window.AstrolabeShaktiLinker._clearInput()">CLR</button>
                </div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:5px;margin-top:5px;">
                  <div><label style="font-size:0.69rem;font-weight:800;">Row Span (1–${4 - _selRow})</label><select id="skplRSpan" style="width:100%;padding:5px;border:1.5px solid #cbd5e1;border-radius:7px;" onchange="window.AstrolabeShaktiLinker._setSpan('r', this.value)">${[1,2,3,4].filter(n => n <= 4 - _selRow).map(n => `<option value="${n}" ${_rowSpan===n?"selected":""}>${n} Row${n>1?"s":""}</option>`).join("")}</select></div>
                  <div><label style="font-size:0.69rem;font-weight:800;">Col Span (1–${3 - _selCol})</label><select id="skplCSpan" style="width:100%;padding:5px;border:1.5px solid #cbd5e1;border-radius:7px;" onchange="window.AstrolabeShaktiLinker._setSpan('c', this.value)">${[1,2,3].filter(n => n <= 3 - _selCol).map(n => `<option value="${n}" ${_colSpan===n?"selected":""}>${n} Col${n>1?"s":""}</option>`).join("")}</select></div>
                </div>
              </div>
            </div>
            <div style="margin-top:8px;">
              <label style="font-size:0.73rem;font-weight:800;color:#4c1d95;">② Choose Output Rule (All 7 Planet Text→Output Rules):</label>
              <div class="skpl-rule-grid">
                ${OUTPUT_RULES.map((rl) => `<button type="button" class="skpl-rule ${_selectedRule === rl.id ? "active" : ""}" onclick="window.AstrolabeShaktiLinker._setRule('${rl.id}')">
                  <b>${esc(rl.label)}</b><small>${esc(rl.example)}</small>
                </button>`).join("")}
              </div>
            </div>
            <div style="display:flex;gap:7px;flex-wrap:wrap;margin-top:6px;">
              <button type="button" class="btn btn-sm btn-green" onclick="window.AstrolabeShaktiLinker._upsert()">✓ ${activeCellItem ? "Update Cell" : "Place in Cell"} (R${_selRow + 1}·C${_selCol + 1})</button>
              ${activeCellItem ? `<button type="button" class="btn btn-sm btn-red" onclick="window.AstrolabeShaktiLinker._delItem('${esc(activeCellItem.id)}')">🗑 Delete Cell</button>` : ""}
              <button type="button" class="btn btn-sm btn-outline" onclick="window.AstrolabeShaktiLinker._clearRashi(${_selectedRashi})">Clear ${RASHI_NAMES[_selectedRashi]}</button>
            </div>
          </div>

          <!-- STEP 3: LINKING RULES (SOURCE -> DESTINATION BOX / 9 PADAS!) -->
          <div class="skpl-card" style="border:2px solid #2563EB;background:#f8faff;">
            <h4 style="color:#1e3a8a;border-bottom-color:#bfdbfe;">③ Linking Rules — Source Planet → Destination Box OR 9 Padas</h4>
            <div style="display:grid;grid-template-columns:1fr 1fr;gap:8px;margin-bottom:8px;">
              <div>
                <label style="font-size:0.71rem;font-weight:800;color:#1d4ed8;">BOX 1 — SOURCE PLANET</label>
                <select id="skplSrc" style="width:100%;padding:6px;border:2px solid #2563EB;border-radius:8px;font-weight:800;" onchange="window.AstrolabeShaktiLinker._setSrc(this.value)">${srcSelectHtml}</select>
              </div>
              <div>
                <label style="font-size:0.71rem;font-weight:800;color:#166534;">BOX 2 — DEST. PLANET (Option A)</label>
                <select id="skplDest" style="width:100%;padding:6px;border:2px solid #16a34a;border-radius:8px;font-weight:800;" onchange="window.AstrolabeShaktiLinker._setDest(this.value)">${destSelectHtml}</select>
              </div>
            </div>
            <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;margin-bottom:8px;background:#fff;padding:7px;border-radius:9px;border:1px solid #cbd5e1;">
              <select id="skplLCol" style="padding:5px;border-radius:7px;border:1.5px solid #94a3b8;" onchange="window.AstrolabeShaktiLinker._setLinkOpt('color', this.value)">
                ${LINK_COLORS.map(([hex, nm]) => `<option value="${hex}" ${_linkColor===hex?"selected":""}>${nm}</option>`).join("")}
              </select>
              <select id="skplLW" style="padding:5px;border-radius:7px;border:1.5px solid #94a3b8;" onchange="window.AstrolabeShaktiLinker._setLinkOpt('width', this.value)">
                ${[2.0, 2.6, 3.4, 4.4].map(w => `<option value="${w}" ${_linkWidth===w?"selected":""}>${w}px</option>`).join("")}
              </select>
              <label style="font-size:0.73rem;font-weight:700;"><input type="checkbox" ${_linkDashed?"checked":""} onchange="window.AstrolabeShaktiLinker._setLinkOpt('dashed', this.checked)"/> Dashed</label>
              <select id="skplCurveMode" style="padding:5px;border-radius:7px;border:1.5px solid #94a3b8;" onchange="window.AstrolabeShaktiLinker._setLinkOpt('curveMode', this.value)">
                ${[["auto","Curve: Auto (Below/L/R)"],["below","Curve: Center Below"],["left","Curve: Left Side"],["right","Curve: Right Side"],["straight","Straight Line"]].map(([m,l]) => `<option value="${m}" ${_linkCurveMode===m?"selected":""}>${l}</option>`).join("")}
              </select>
              <input id="skplLNote" value="${esc(_linkNote)}" placeholder="Label (optional)" style="width:110px;padding:4px 6px;border:1px solid #cbd5e1;border-radius:6px;font-size:0.73rem;" onchange="window.AstrolabeShaktiLinker._setLinkOpt('note', this.value)"/>
              <button type="button" class="btn btn-xs btn-blue" onclick="window.AstrolabeShaktiLinker._linkBoxToBox()">+ Join A (Planet→Planet)</button>
            </div>

            <!-- OPTION B: AVAILABLE 9 PADAS -->
            <div style="background:#fff;padding:8px;border-radius:9px;border:1.5px solid #d97706;">
              <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;">
                <strong style="font-size:0.76rem;color:#92400e;">OPTION B — Link Source Planet to 9 Padas (Click Multiple!)</strong>
                <div style="display:flex;gap:5px;align-items:center;">
                  <select style="padding:4px 6px;border-radius:6px;border:1.5px solid #d97706;font-size:0.72rem;font-weight:800;" onchange="window.AstrolabeShaktiLinker._setPadaRashi(this.value)">
                    ${RASHI_NAMES.map((rn, i) => `<option value="${i}" ${_padaFilterRashi===i?"selected":""}>${i + 1} ${rn} (9 Padas)</option>`).join("")}
                  </select>
                  <label style="font-size:0.7rem;font-weight:700;"><input type="checkbox" ${_showAll108?"checked":""} onchange="window.AstrolabeShaktiLinker._toggle108(this.checked)"/> All 108</label>
                </div>
              </div>
              <div class="skpl-pada-grid" style="${_showAll108?"max-height:220px;overflow-y:auto;":""}">${padaBtnsHtml}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- ACTIVE LINKS TABLE -->
      <div class="skpl-card">
        <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;">
          <h4 style="border:none;margin:0;padding:0;">📋 Active Link Lines (${_state.links.length}) · Planets Placed (${_state.items.length})</h4>
          <div style="display:flex;gap:6px;">
            <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiLinker._undoLink()">↩ Undo Last Link</button>
            <button type="button" class="btn btn-xs btn-outline" onclick="window.AstrolabeShaktiLinker.exportJson()">Export JSON</button>
            <label class="btn btn-xs btn-outline" style="cursor:pointer;">Import JSON<input type="file" accept="application/json" style="display:none;" onchange="window.AstrolabeShaktiLinker._importJson(this)"/></label>
          </div>
        </div>
        ${_state.links.length
          ? `<div style="overflow-x:auto;margin-top:6px;"><table class="skpl-tbl"><thead><tr><th>#</th><th>Source Planet</th><th>Destination (Box / Pada)</th><th>Line Style</th><th>Del</th></tr></thead><tbody>${linkRows}</tbody></table></div>`
          : `<div style="font-size:0.8rem;color:#64748b;margin-top:6px;">No links yet. Place planets in the 4×3 grid, pick <b>Source</b>, then tap a destination planet (Option A) or any of the 9 Padas (Option B) — or click <b>📋 Load Photo Example</b> to test immediately!</div>`}
      </div>
    </div>`;

    // Wire Load Saved dropdown
    const ld = document.getElementById("skplLoadSaved");
    if (ld) ld.onchange = (e) => {
      const idx = Number(e.target.value);
      if (isNaN(idx) || e.target.value === "") return;
      const list = getSavedList();
      if (list[idx]) {
        _state = Object.assign(emptyState(), JSON.parse(JSON.stringify(list[idx])));
        _srcItemId = _state.items[0]?.id || "";
        _statusMsg = `✓ Loaded saved chart "${_state.title}"`;
        persistState();
        rerender();
      }
    };
    const ti = document.getElementById("skplTitle");
    if (ti) ti.onchange = (e) => { _state.title = e.target.value; persistState(); };
    const txtIn = document.getElementById("skplText");
    if (txtIn) txtIn.oninput = (e) => { _inputText = e.target.value; };
  }

  function rerender() {
    if (_hostId) {
      const el = document.getElementById(_hostId);
      if (el) renderInto(el);
    }
  }

  // ==================== EXPORTS: SVG / PNG / JSON / PDF ====================
  function downloadBlob(blob, filename) {
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob);
    a.download = filename;
    document.body.appendChild(a); a.click(); a.remove();
  }
  function safeName() {
    return (_state.title || "shakti-linker").toLowerCase().replace(/[^a-z0-9]+/g, "-").slice(0, 48);
  }
  function exportSvg() {
    const svg = buildLinkerWheelSvg({ uid:"skplExp", interactive:false });
    downloadBlob(new Blob([svg], { type:"image/svg+xml;charset=utf-8" }), `${safeName()}.svg`);
  }
  function exportPng() {
    const svg = buildLinkerWheelSvg({ uid:"skplPng", interactive:false });
    const img = new Image();
    const url = URL.createObjectURL(new Blob([svg], { type:"image/svg+xml;charset=utf-8" }));
    img.onload = () => {
      const cv = document.createElement("canvas");
      cv.width = 1980; cv.height = 1980;
      const ctx = cv.getContext("2d");
      ctx.fillStyle = "#FFFFFF";
      ctx.fillRect(0, 0, 1980, 1980);
      ctx.drawImage(img, 0, 0, 1980, 1980);
      URL.revokeObjectURL(url);
      cv.toBlob((blob) => { if (blob) downloadBlob(blob, `${safeName()}.png`); }, "image/png");
    };
    img.onerror = () => { URL.revokeObjectURL(url); exportSvg(); };
    img.src = url;
  }
  function exportJson() {
    downloadBlob(new Blob([JSON.stringify(_state, null, 2)], { type:"application/json" }), `${safeName()}.json`);
  }
  function printPdf() {
    const svg = buildLinkerWheelSvg({ uid:"skplPrt", interactive:false });
    const rows = _state.links.map((lk, i) => {
      const s = _state.items.find((x) => x.id === lk.srcId);
      const d = lk.destType === "planet"
        ? (() => { const it = _state.items.find((x) => x.id === lk.destId); return it ? `${RASHI_NAMES[it.rashiIdx]} R${it.row+1}C${it.col+1}: ${it.text}` : ""; })()
        : (() => { const pi = getPadaInfo(lk.padaIdx); return `${pi.rashiName} · ${pi.nakName} P${pi.padaNum} (Nav ${pi.navSign})`; })();
      return `<tr><td>${i + 1}</td><td>${s ? `${RASHI_NAMES[s.rashiIdx]} R${s.row+1}C${s.col+1}: ${esc(s.text)}` : ""}</td><td>${esc(d)}</td><td>${lk.dashed ? "Dashed" : "Solid"}</td></tr>`;
    }).join("");
    const w = window.open("", "_blank", "width=960,height=860");
    if (!w) { alert("Allow popups to print PDF."); return; }
    w.document.write(`<!DOCTYPE html><html><head><meta charset="utf-8"><title>${esc(_state.title)}</title>
      <style>body{font-family:Segoe UI,Arial,sans-serif;padding:14px;color:#0f172a;} table{width:100%;border-collapse:collapse;font-size:10px;margin-top:8px;border:2px solid #334155;} th{background:#4c1d95;color:#ffd54f;padding:5px;text-align:left;border:1.5px solid #334155;} td{border:1.5px solid #475569;padding:4px;} @media print{button{display:none;}}</style>
      </head><body>
      <button onclick="window.print()" style="float:right;padding:8px 14px;font-weight:bold;background:#ffd54f;border:1px solid #1e1b4b;border-radius:8px;cursor:pointer;">🖨 Print / Save A4 PDF</button>
      <h2 style="margin:0 0 6px;color:#4c1d95;">${esc(_state.title)}</h2>
      <div style="max-width:680px;margin:0 auto;">${svg}</div>
      ${rows ? `<table><thead><tr><th>#</th><th>Source Planet</th><th>Destination (Planet / Pada)</th><th>Line</th></tr></thead><tbody>${rows}</tbody></table>` : ""}
      </body></html>`);
    w.document.close();
  }

  // ==================== PUBLIC API ====================
  global.AstrolabeShaktiLinker = {
    mount(hostId) {
      _hostId = hostId;
      const el = document.getElementById(hostId);
      if (el) renderInto(el);
    },
    renderInto,
    buildLinkerWheelSvg,
    getRashi9Padas,
    getPadaInfo,
    exportSvg,
    exportPng,
    exportJson,
    printPdf,
    _setMode(m) { _mode = m; _statusMsg = m === "fill" ? "Fill Mode: Tap any 4×3 cell on the wheel to feed planets." : (m === "link_planet" ? "Option A: Tap Source planet, then tap Destination planet on the wheel!" : "Option B: Tap Source planet, then tap ANY of the 9 Padas on the Navamsha ring!"); rerender(); },
    _selectRashi(rIdx) {
      _selectedRashi = Number(rIdx);
      _padaFilterRashi = _selectedRashi;
      _rowSpan = Math.min(_rowSpan, 4 - _selRow);
      _colSpan = Math.min(_colSpan, 3 - _selCol);
      rerender();
    },
    _clickCell(rIdx, row, col) {
      _selectedRashi = Number(rIdx);
      _padaFilterRashi = _selectedRashi;
      _selRow = Number(row);
      _selCol = Number(col);
      _rowSpan = 1; _colSpan = 1;
      const hit = _state.items.find((x) => x.rashiIdx === _selectedRashi && x.row === _selRow && x.col === _selCol);
      if (hit) {
        if (_mode === "link_planet" || _mode === "link_pada") {
          this._clickItem(hit.id); return;
        }
        _inputText = hit.text;
        _selectedRule = hit.rule;
        _rowSpan = hit.rowSpan || 1;
        _colSpan = hit.colSpan || 1;
        _srcItemId = hit.id;
      }
      rerender();
    },
    _clickItem(id) {
      const it = _state.items.find((x) => x.id === id);
      if (!it) return;
      if (_mode === "link_planet") {
        if (!_srcItemId) { _srcItemId = id; _statusMsg = `Source set: ${RASHI_NAMES[it.rashiIdx]} ${it.text}. Now tap Destination planet!`; rerender(); return; }
        if (_srcItemId === id) { _statusMsg = "Already Source — tap another planet as Destination!"; rerender(); return; }
        _destItemId = id;
        addLink(_srcItemId, "planet", id);
        return;
      }
      if (_mode === "link_pada") {
        _srcItemId = id;
        _padaFilterRashi = it.rashiIdx;
        _statusMsg = `Source set: ${RASHI_NAMES[it.rashiIdx]} ${it.text}. Now click any of the 9 Padas (or tap the wheel Navamsha ring)!`;
        rerender(); return;
      }
      // Fill mode selects the item for editing
      _selectedRashi = it.rashiIdx; _padaFilterRashi = it.rashiIdx;
      _selRow = it.row; _selCol = it.col;
      _rowSpan = it.rowSpan || 1; _colSpan = it.colSpan || 1;
      _selectedRule = it.rule; _inputText = it.text; _srcItemId = id;
      rerender();
    },
    _clickPada(padaIdx) {
      if (!_srcItemId) { _statusMsg = "First select a Source planet, then tap a Pada!"; rerender(); return; }
      addLink(_srcItemId, "pada", Number(padaIdx));
    },
    _togglePadaLink(padaIdx) {
      if (!_srcItemId) { _statusMsg = "First pick a Source planet in Box 1!"; rerender(); return; }
      addLink(_srcItemId, "pada", Number(padaIdx));
    },
    _appendPlanet(code) {
      const cur = document.getElementById("skplText")?.value ?? _inputText;
      _inputText = (cur.trim() ? cur.trim() + " " : "") + code;
      const el = document.getElementById("skplText");
      if (el) el.value = _inputText;
      const sp = autoSpanForRule(_selectedRule, splitTokens(_inputText).length, _selRow, _selCol);
      _rowSpan = sp.rowSpan; _colSpan = sp.colSpan;
      const rSel = document.getElementById("skplRSpan"); if (rSel) rSel.value = String(_rowSpan);
      const cSel = document.getElementById("skplCSpan"); if (cSel) cSel.value = String(_colSpan);
    },
    _clearInput() { _inputText = ""; _rowSpan = 1; _colSpan = 1; const el = document.getElementById("skplText"); if (el) el.value = ""; },
    _setSpan(axis, v) { if (axis === "r") _rowSpan = Number(v) || 1; else _colSpan = Number(v) || 1; },
    _setRule(id) {
      _selectedRule = id;
      const sp = autoSpanForRule(id, splitTokens(_inputText).length, _selRow, _selCol);
      _rowSpan = sp.rowSpan; _colSpan = sp.colSpan;
      rerender();
    },
    _upsert: upsertItem,
    _delItem: deleteItem,
    _delLink(id) { _state.links = _state.links.filter((l) => l.id !== id); persistState(); rerender(); },
    _undoLink() { if (_state.links.length) { _state.links.pop(); persistState(); rerender(); } },
    _clearRashi(rIdx) {
      const ids = new Set(_state.items.filter((x) => x.rashiIdx === rIdx).map((x) => x.id));
      _state.items = _state.items.filter((x) => x.rashiIdx !== rIdx);
      _state.links = _state.links.filter((l) => !ids.has(l.srcId) && !ids.has(l.destId));
      persistState(); rerender();
    },
    _clearAll() { _state = emptyState(); _srcItemId = ""; _destItemId = ""; _statusMsg = "Canvas cleared."; persistState(); rerender(); },
    _setSrc(id) { _srcItemId = id; const it = _state.items.find((x) => x.id === id); if (it) _padaFilterRashi = it.rashiIdx; rerender(); },
    _setDest(id) { _destItemId = id; rerender(); },
    _linkBoxToBox() {
      const s = document.getElementById("skplSrc")?.value || _srcItemId;
      const d = document.getElementById("skplDest")?.value || _destItemId;
      addLink(s, "planet", d);
    },
    _setLinkOpt(k, v) {
      if (k === "color") _linkColor = v;
      else if (k === "width") _linkWidth = Number(v) || 3.0;
      else if (k === "dashed") _linkDashed = !!v;
      else if (k === "curved") _linkCurved = !!v;
      else if (k === "curveMode") { _linkCurveMode = String(v || "auto"); _linkCurved = _linkCurveMode !== "straight"; }
      else if (k === "note") _linkNote = String(v || "");
    },
    _setLinkCurve(id, mode) {
      const lk = _state.links.find((x) => x.id === id);
      if (!lk) return;
      lk.curveMode = mode;
      lk.curved = mode !== "straight";
      persistState(); rerender();
    },
    _setPadaRashi(v) { _padaFilterRashi = Number(v); rerender(); },
    _toggle108(v) { _showAll108 = !!v; rerender(); },
    _toggleGrid(v) { _state.showGrid = !!v; persistState(); rerender(); },
    _toggleLinks(v) { _state.showLinks = !!v; persistState(); rerender(); },
    _loadPhotoExample: loadPhotoExample,
    _importBirth: importBirthChart,
    _saveNamed() {
      _state.title = document.getElementById("skplTitle")?.value || _state.title;
      const list = getSavedList();
      const snap = JSON.parse(JSON.stringify(_state));
      const idx = list.findIndex((x) => x.title === snap.title);
      if (idx >= 0) list[idx] = snap; else list.unshift(snap);
      saveSavedList(list);
      _statusMsg = `✓ Saved chart "${snap.title}"!`;
      rerender();
    },
    _uploadCenter(input) {
      const file = input?.files?.[0];
      if (!file) return;
      const rd = new FileReader();
      rd.onload = () => { _state.centerImage = String(rd.result || ""); persistState(); rerender(); };
      rd.readAsDataURL(file);
    },
    _clearCenter() { _state.centerImage = ""; persistState(); rerender(); },
    _importJson(input) {
      const file = input?.files?.[0];
      if (!file) return;
      const rd = new FileReader();
      rd.onload = () => {
        try {
          const obj = JSON.parse(String(rd.result || "{}"));
          if (Array.isArray(obj.items) && Array.isArray(obj.links)) {
            _state = Object.assign(emptyState(), obj);
            _statusMsg = `✓ Imported "${_state.title}"`;
            persistState(); rerender();
          }
        } catch (e) { _statusMsg = "Invalid JSON file."; rerender(); }
      };
      rd.readAsText(file);
    }
  };
})(typeof window !== "undefined" ? window : globalThis);
