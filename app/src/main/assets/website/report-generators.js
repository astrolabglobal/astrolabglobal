/* Astrolab△E — Printable A4 PDF Report Generators (HTML + Inline SVG)
 * Mirrors Android Kundli, Vastu, Palmistry, Numerology/Lo Shu & 24-Label Sticker PDFs.
 * All dynamic strings are strictly HTML-escaped.
 */
(function (global) {
  "use strict";

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[c]));

  function svgDonut(pct, color, label, sublabel, size) {
    const sz = size || 128;
    const r = sz * 0.36;
    const c = 2 * Math.PI * r;
    const clamped = Math.max(0, Math.min(100, Number(pct) || 0));
    const dash = (clamped / 100) * c;
    return `
      <svg xmlns="http://www.w3.org/2000/svg" width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg" style="width:${sz}px;height:${sz}px;max-width:100%;display:block;margin:0 auto;">
        <circle cx="${sz / 2}" cy="${sz / 2}" r="${r.toFixed(2)}" fill="none" stroke="#EFE8E0" stroke-width="14" />
        <circle cx="${sz / 2}" cy="${sz / 2}" r="${r.toFixed(2)}" fill="none" stroke="${esc(color)}" stroke-width="14"
          stroke-dasharray="${dash.toFixed(2)} ${c.toFixed(2)}" stroke-linecap="round"
          transform="rotate(-90 ${sz / 2} ${sz / 2})" />
        <text x="${sz / 2}" y="${(sz * 0.48).toFixed(1)}" text-anchor="middle" font-size="20" font-weight="900" fill="#2B1810">${clamped}%</text>
        <text x="${sz / 2}" y="${(sz * 0.62).toFixed(1)}" text-anchor="middle" font-size="10" font-weight="700" fill="#5D3E2E">${esc(label)}</text>
        ${sublabel ? `<text x="${sz / 2}" y="${(sz * 0.73).toFixed(1)}" text-anchor="middle" font-size="8.5" font-weight="700" fill="#7D5A44">${esc(sublabel)}</text>` : ""}
      </svg>`;
  }

  function svgDualDonut(aPct, aColor, aLabel, bColor, bLabel, size) {
    const sz = size || 136;
    const r = sz * 0.36;
    const c = 2 * Math.PI * r;
    const aClamped = Math.max(0, Math.min(100, Number(aPct) || 0));
    const aDash = (aClamped / 100) * c;
    return `
      <svg xmlns="http://www.w3.org/2000/svg" width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg" style="width:${sz}px;height:${sz}px;max-width:100%;display:block;margin:0 auto;">
        <circle cx="${sz / 2}" cy="${sz / 2}" r="${r.toFixed(2)}" fill="none" stroke="${esc(bColor)}" stroke-width="16" />
        <circle cx="${sz / 2}" cy="${sz / 2}" r="${r.toFixed(2)}" fill="none" stroke="${esc(aColor)}" stroke-width="16"
          stroke-dasharray="${aDash.toFixed(2)} ${c.toFixed(2)}"
          transform="rotate(-90 ${sz / 2} ${sz / 2})" />
        <text x="${sz / 2}" y="${(sz * 0.48).toFixed(1)}" text-anchor="middle" font-size="14" font-weight="900" fill="#2B1810">${aClamped}% / ${100 - aClamped}%</text>
        <text x="${sz / 2}" y="${(sz * 0.62).toFixed(1)}" text-anchor="middle" font-size="8.5" font-weight="700" fill="#5D3E2E">${esc(aLabel)} vs ${esc(bLabel)}</text>
      </svg>`;
  }

  function svgRadar(points, color, size) {
    const sz = size || 210;
    const cx = sz / 2, cy = sz / 2, maxR = sz * 0.35;
    const n = points.length;
    const angleAt = (i) => (i / n) * Math.PI * 2 - Math.PI / 2;
    const rings = [0.33, 0.66, 1].map((f) => {
      const pts = points.map((_, i) => `${(cx + Math.cos(angleAt(i)) * maxR * f).toFixed(1)},${(cy + Math.sin(angleAt(i)) * maxR * f).toFixed(1)}`).join(" ");
      return `<polygon points="${pts}" fill="none" stroke="#E0D6CC" stroke-width="1" />`;
    }).join("");
    const axes = points.map((p, i) => {
      const a = angleAt(i);
      const x2 = cx + Math.cos(a) * maxR, y2 = cy + Math.sin(a) * maxR;
      const lx = cx + Math.cos(a) * (maxR + 18), ly = cy + Math.sin(a) * (maxR + 18);
      return `<line x1="${cx}" y1="${cy}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}" stroke="#E0D6CC" stroke-width="1" />
        <text x="${lx.toFixed(1)}" y="${(ly + 3).toFixed(1)}" text-anchor="middle" font-size="9.5" font-weight="800" fill="#2B1810">${esc(p.label)}</text>`;
    }).join("");
    const polyPts = points.map((p, i) => {
      const f = Math.max(0.1, Math.min(1, (Number(p.val) || 0) / 100));
      const a = angleAt(i);
      return `${(cx + Math.cos(a) * maxR * f).toFixed(1)},${(cy + Math.sin(a) * maxR * f).toFixed(1)}`;
    }).join(" ");
    return `
      <svg xmlns="http://www.w3.org/2000/svg" width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg" style="width:${sz}px;height:${sz}px;max-width:100%;display:block;margin:0 auto;">
        ${rings}${axes}
        <polygon points="${polyPts}" fill="${esc(color)}33" stroke="${esc(color)}" stroke-width="2.2" />
      </svg>`;
  }

  function barHtml(label, pct, color, note) {
    const p = Math.max(0, Math.min(100, Number(pct) || 0));
    const col = color || (p >= 65 ? "#1B8A4E" : (p < 46 ? "#C62828" : "#D97706"));
    return `<div class="rg-bar-row">
      <div class="rg-bar-top"><span>${esc(label)}</span><strong>${p}%${note ? ` · ${esc(note)}` : ""}</strong></div>
      <div class="rg-bar-bg"><div class="rg-bar-fill" style="width:${p}%;background:${esc(col)};"></div></div>
    </div>`;
  }

  function reportHeader(title, subtitle, personName, metaLine) {
    return `<div class="rg-hdr">
      <div>
        <div class="rg-brand">ASTROLAB△E · TRIANGLE OF LIFE</div>
        <h2>${esc(title)}</h2>
        <div class="rg-sub">${esc(subtitle)}</div>
      </div>
      <div class="rg-meta">
        <div><strong>${esc(personName)}</strong></div>
        <div>${esc(metaLine)}</div>
        <div>Generated: ${esc(new Date().toLocaleDateString("en-IN"))}</div>
      </div>
    </div>`;
  }

  function injectReportStyles() {
    if (document.getElementById("rg-styles")) return;
    const st = document.createElement("style");
    st.id = "rg-styles";
    st.textContent = `
      .rg-doc { background:#fff; color:#2B1810; border:1.5px solid #C4BDB6; border-radius:14px; padding:18px; font-family:'Noto Sans Devanagari','Kohinoor Devanagari','Nirmala UI','Mangal','Noto Sans Gurmukhi',-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,Arial,sans-serif; display:flex; flex-direction:column; gap:14px; font-variant-ligatures:normal; }
      .rg-hdr { display:flex; justify-content:space-between; gap:12px; flex-wrap:wrap; border-bottom:3px solid #D97706; padding-bottom:10px; }
      .rg-brand { font-size:0.72rem; font-weight:900; letter-spacing:0.08em; color:#5C3522; }
      .rg-hdr h2 { font-size:1.3rem; color:#2B1810; margin:2px 0; }
      .rg-sub { font-size:0.8rem; color:#7D5A44; font-weight:700; }
      .rg-meta { text-align:right; font-size:0.78rem; color:#5D3E2E; }
      .rg-grid2 { display:grid; grid-template-columns:repeat(auto-fit,minmax(min(100%,240px),1fr)); gap:12px; align-items:start; }
      .rg-grid4 { display:grid; grid-template-columns:repeat(auto-fit,minmax(min(100%,120px),1fr)); gap:8px; }
      .rg-box { background:#FAF7F2; border:1.2px solid #E5E1DC; border-radius:12px; padding:11px; min-width:0; overflow-wrap:break-word; }
      .rg-box h4 { font-size:0.86rem; color:#5C3522; margin-bottom:7px; border-bottom:1px solid #E5E1DC; padding-bottom:4px; }
      .rg-kpi { background:#FFF; border:1.4px solid #D97706; border-radius:11px; padding:9px; text-align:center; min-width:0; }
      .rg-kpi small { font-size:0.68rem; font-weight:800; color:#7D5A44; text-transform:uppercase; }
      .rg-kpi strong { display:block; font-size:1.25rem; color:#2B1810; }
      .rg-bar-row { margin-bottom:7px; }
      .rg-bar-top { display:flex; justify-content:space-between; font-size:0.76rem; font-weight:700; margin-bottom:2px; gap:8px; }
      .rg-bar-bg { width:100%; height:9px; background:#EDE5DC; border-radius:999px; overflow:hidden; }
      .rg-bar-fill { height:100%; border-radius:999px; }
      .rg-pill-red { background:#FFEBEE; border:1px solid #EF9A9A; color:#B71C1C; border-radius:9px; padding:7px 9px; font-size:0.78rem; margin-bottom:6px; }
      .rg-pill-warn { background:#FFF8E1; border:1px solid #F59E0B; color:#92400E; border-radius:9px; padding:7px 9px; font-size:0.78rem; margin-bottom:6px; }
      .rg-pill-green { background:#E3F7EC; border:1px solid #81C784; color:#1B5E20; border-radius:9px; padding:7px 9px; font-size:0.78rem; margin-bottom:6px; }
      .rg-tbl-wrap { width:100%; max-width:100%; overflow-x:auto; -webkit-overflow-scrolling:touch; }
      .rg-tbl { width:100%; border-collapse:collapse; font-size:0.74rem; }
      .rg-tbl th { background:#5C3522; color:#FFD54F; padding:6px; text-align:left; }
      .rg-tbl td { border:1px solid #E5E1DC; padding:5px 6px; vertical-align:top; }
      .rg-yr-details { border:1.2px solid #D8C7B5; border-radius:10px; margin-bottom:8px; overflow:hidden; background:#fff; }
      .rg-yr-details summary { cursor:pointer; padding:8px 10px; background:#F8F1E7; font-weight:800; font-size:0.82rem; color:#2B1810; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:6px; list-style:none; }
      .rg-yr-body { padding:8px 10px; overflow-x:auto; -webkit-overflow-scrolling:touch; }
      .rg-svg { display:block; margin:0 auto; max-width:100%; height:auto; }
      .rg-loshu { display:grid; grid-template-columns:repeat(3,1fr); gap:6px; max-width:290px; width:100%; margin:6px auto; }
      .rg-cell { aspect-ratio:1/1; border:2px solid #5C3522; border-radius:10px; display:flex; flex-direction:column; align-items:center; justify-content:center; background:#FFFDF9; font-weight:900; padding:4px; }
      @media print {
        @page { size: A4 portrait; margin: 8mm; }
        .rg-doc, .rg-doc *, .sticker-sheet, .sticker-sheet * {
          -webkit-print-color-adjust: exact !important;
          print-color-adjust: exact !important;
          color-adjust: exact !important;
        }
        .rg-doc { border: none !important; padding: 0 !important; gap: 10px !important; width: 100% !important; max-width: 100% !important; overflow: visible !important; }
        .rg-grid2 { grid-template-columns: repeat(2, minmax(0, 1fr)) !important; gap: 10px !important; }
        .rg-grid4 { grid-template-columns: repeat(4, minmax(0, 1fr)) !important; gap: 7px !important; }
        .rg-tbl-wrap, .rg-yr-body { overflow: visible !important; max-width: 100% !important; }
        .rg-box, .rg-hdr, .rg-kpi, .rg-pill-red, .rg-pill-warn, .rg-pill-green, .rg-yr-details, .rg-tbl tr, .rg-mount-chart-card { break-inside: avoid !important; page-break-inside: avoid !important; }
        .rg-yr-details > .rg-yr-body { display: block !important; }
        .rg-doc svg { max-width: 100% !important; height: auto !important; }
        .sticker-sheet { grid-template-columns: repeat(3, 1fr) !important; }
      }
      .rg-cell.miss { background:#FFEBEE; border-color:#C62828; color:#C62828; }
      .rg-cell.hit { background:#E3F7EC; border-color:#1B8A4E; color:#1B5E20; }
      .rg-cell span { font-size:1.3rem; }
      .rg-cell small { font-size:0.65rem; font-weight:700; }
      .rg-list { margin-left:18px; font-size:0.8rem; display:flex; flex-direction:column; gap:4px; }
      .rg-foot { border-top:1px dashed #C4BDB6; padding-top:8px; font-size:0.72rem; color:#7D5A44; display:flex; justify-content:space-between; flex-wrap:wrap; gap:8px; }
      /* A4 24-Label Tan Sticker Sheet (3x8) */
      .sticker-sheet { display:grid; grid-template-columns:repeat(3,1fr); gap:8px; background:#fff; padding:10px; }
      .sticker-cell { background:#F5E6D3; border:1.5px solid #8D6E63; border-radius:8px; padding:9px; font-size:0.72rem; color:#2B1810; min-height:92px; display:flex; flex-direction:column; justify-content:space-between; overflow-wrap:break-word; }
      .sticker-cell strong { font-size:0.82rem; color:#3E2723; }
      .sticker-tag { display:inline-block; background:#5C3522; color:#FFD54F; font-size:0.62rem; font-weight:900; padding:1px 6px; border-radius:4px; }
      @media (max-width:640px) {
        .rg-meta { text-align:left; }
        .rg-hdr h2 { font-size:1.08rem; }
        .rg-prod-item { flex-direction:column; align-items:stretch; }
        .sticker-sheet { grid-template-columns:1fr; padding:6px; }
      }
      @media (min-width:641px) and (max-width:860px) {
        .sticker-sheet { grid-template-columns:repeat(2,1fr); }
      }
    `;
    document.head.appendChild(st);
  }

  function renderKundliHtml(r) {
    injectReportStyles();
    const moonIdx = typeof r.moonSignIdx === "number" ? r.moonSignIdx : ((r.planets || []).find((p) => p.planet === "Moon") || {}).signIdx;
    const hasCharts = Array.isArray(r.planets) && r.planets.length > 0 && typeof r.lagnaSignIdx === "number";
    const moonPlanets = hasCharts && typeof moonIdx === "number"
      ? r.planets.map((p) => ({ ...p, house: ((p.signIdx - moonIdx + 12) % 12) + 1 }))
      : [];
    const navSignIdx = (lon) => {
      const n = ((lon % 360) + 360) % 360;
      const s = Math.floor(n / 30);
      return ([0, 9, 6, 3][s % 4] + Math.floor((n % 30) / (30 / 9))) % 12;
    };
    const d9Planets = hasCharts
      ? r.planets.map((p) => {
          const d9S = typeof p.sidLon === "number" ? navSignIdx(p.sidLon) : p.signIdx;
          return { ...p, signIdx: d9S, house: ((d9S - r.lagnaSignIdx + 12) % 12) + 1 };
        })
      : [];
    return `<div class="rg-doc">
      ${reportHeader("Kundli Predictive Report", "Rashi Basis (Whole Sign) · Lahiri Ayanamsha · Lal Kitab Remedies", r.fullName, `${r.dob} · ${r.time} · ${r.place}`)}
      <div class="rg-grid4">
        <div class="rg-kpi"><small>Ascendant</small><strong>${esc(r.ascendant)}</strong></div>
        <div class="rg-kpi"><small>Moon Sign</small><strong>${esc(r.moonSign)}</strong></div>
        <div class="rg-kpi"><small>Supportive</small><strong style="color:#1B8A4E;">${r.supportiveCount}</strong></div>
        <div class="rg-kpi"><small>Needs Focus</small><strong style="color:#C62828;">${r.challengeCount}</strong></div>
      </div>
      <div class="rg-box"><strong>Active Vimshottari Dasha (Rashi Basis · Lahiri):</strong> ${esc(r.dasha)}${r.ayanamsaStr ? ` · <strong>Ayanamsha:</strong> ${esc(r.ayanamsaStr)}` : ""}</div>
      ${hasCharts ? `<div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(185px,1fr));gap:9px;margin:8px 0;">
        <div class="rg-box" style="text-align:center;"><h4>Lagna Chart (D1 Rashi)</h4>${svgNorthIndianKundli(r.planets, 185, r.lagnaSignIdx)}</div>
        ${typeof moonIdx === "number" ? `<div class="rg-box" style="text-align:center;"><h4>Chandra Kundli (Moon)</h4>${svgNorthIndianKundli(moonPlanets, 185, moonIdx)}</div>` : ""}
        <div class="rg-box" style="text-align:center;"><h4>Navamsha Chart (D9)</h4>${svgNorthIndianKundli(d9Planets, 185, r.lagnaSignIdx)}</div>
      </div>` : ""}
      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>Overall Planetary Balance</h4>
          ${svgDonut(r.balancePct, r.balancePct >= 60 ? "#1B8A4E" : "#D97706", "Balance", "12 Bhavas", 136)}
        </div>
        <div class="rg-box">
          <h4>4-Section Life Energy</h4>
          ${r.sections.map((s) => barHtml(s.name, s.pct)).join("")}
        </div>
      </div>
      <div class="rg-box">
        <h4>12-Bhava (House) Strength Bar Chart</h4>
        <div class="rg-grid2">
          ${r.bhavas.map((b) => barHtml(`H${b.house} ${b.label} (${b.sign})`, b.score, null, b.planet)).join("")}
        </div>
      </div>
      <div class="rg-grid2">
        <div class="rg-box">
          <h4 style="color:#C62828;">Red Problem Areas (Weak Houses)</h4>
          ${(r.problems.length ? r.problems : [{ title: "No severe red blockage", detail: "Maintain steady daily Naam Jaap." }]).map((p) =>
            `<div class="rg-pill-red"><strong>${esc(p.title)}</strong><br/>${esc(p.detail)}</div>`).join("")}
        </div>
        <div class="rg-box">
          <h4 style="color:#1B8A4E;">Green Supportive Areas</h4>
          ${(r.strengths.length ? r.strengths : [{ title: "Balanced Baseline", detail: "Consistency amplifies gains." }]).map((s) =>
            `<div class="rg-pill-green"><strong>${esc(s.title)}</strong><br/>${esc(s.detail)}</div>`).join("")}
        </div>
      </div>
      <div class="rg-box">
        <h4>Lal Kitab &amp; Daily Remedies</h4>
        <ol class="rg-list">${r.remedies.map((x) => `<li>${esc(x)}</li>`).join("")}</ol>
      </div>
      <div class="rg-foot"><span>Astrolab△E · Triangle of Life</span><span>888healthcaresystems@gmail.com · GPay 9855892912</span></div>
    </div>`;
  }

  function renderVastuHtml(r) {
    injectReportStyles();
    const radarPts = r.radar.map((d) => ({ label: d.dir, val: d.score }));
    return `<div class="rg-doc">
      ${reportHeader("Vastu 16-Zone & 32-Entry Report", "Panchtatva Balance · Non-Demolition Corrections", r.fullName, `${r.city} · Entry: ${r.entryCode} (${r.entryDir})`)}
      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>Home Harmony Score</h4>
          ${svgDonut(r.harmonyPct, r.harmonyPct >= 62 ? "#1B8A4E" : "#D97706", "Harmony", `Entry ${r.entryCode}`, 136)}
        </div>
        <div class="rg-box" style="text-align:center;">
          <h4>8-Direction Energy Radar</h4>
          ${svgRadar(radarPts, "#D97706", 200)}
        </div>
      </div>
      <div class="rg-box">
        <h4>Panchtatva (5 Elements) Energy Bars</h4>
        ${r.elements.map((e) => barHtml(e.name, e.pct, e.color)).join("")}
      </div>
      <div class="rg-grid2">
        <div class="rg-box">
          <h4>Audited Zones &amp; Status</h4>
          ${r.auditedItems.map((it) =>
            `<div class="${it.status === "Balanced" ? "rg-pill-green" : "rg-pill-red"}"><strong>${esc(it.room)}</strong> — ${esc(it.zone)} · <b>${esc(it.status)}</b></div>`
          ).join("")}
        </div>
        <div class="rg-box">
          <h4>Required Vastu Items &amp; Gate Swastiks</h4>
          <ul class="rg-list">${r.requiredItems.map((x) => `<li>${esc(x)}</li>`).join("")}</ul>
        </div>
      </div>
      <div class="rg-grid2">
        <div class="rg-box"><h4>Vedic Vastu Note</h4><p style="font-size:0.8rem;">${esc(r.vedicNote)}</p></div>
        <div class="rg-box"><h4>MahaVastu &amp; Feng Shui</h4><p style="font-size:0.8rem;">${esc(r.mahavastuNote)}<br/><strong>Feng Shui:</strong> ${esc(r.fengShuiNote)}</p></div>
      </div>
      <div class="rg-foot"><span>Astrolab△E Vastu Audit</span><span>Note: Zero-demolition scientific remedies</span></div>
    </div>`;
  }

  function renderPalmistryHtml(r, photoInput) {
    injectReportStyles();
    const lang = String(r.lang || "both").toLowerCase();
    const showEn = lang !== "hi";
    const showHi = lang !== "en";
    const biBlock = (en, hi, style = "") => {
      let out = "";
      if (showHi && hi) out += `<div style="font-size:0.78rem;color:#2B1810;${style}">${esc(hi)}</div>`;
      if (showEn && en) out += `<div style="font-size:0.76rem;color:#5D3E2E;${showHi && hi ? "margin-top:2px;" : ""}${style}">${esc(en)}</div>`;
      return out;
    };
    const photos = typeof photoInput === "string"
      ? { left: photoInput, right: "", side: "" }
      : (photoInput && typeof photoInput === "object" ? photoInput : { left: r.palmLeft || "", right: r.palmRight || "", side: r.palmSide || "" });
    const hasAnyPhoto = Boolean(photos.left || photos.right || photos.side);

    const photoCard = (label, src) => `<div style="text-align:center;flex:1;min-width:110px;">
      <img src="${esc(src)}" alt="${esc(label)}" style="width:100%;max-height:175px;object-fit:contain;border-radius:10px;border:1.5px solid #C4BDB6;background:#faf7f3;" />
      <div style="font-size:0.7rem;font-weight:800;color:#5D3E2E;margin-top:3px;">${esc(label)}</div>
    </div>`;

    const bvj = r.businessVsJob || {
      recommendation: r.bizPct >= 55 ? "BUSINESS" : (r.jobPct >= 55 ? "JOB" : "HYBRID"),
      businessScore: r.bizPct || 50,
      jobScore: r.jobPct || 50,
      headlineEn: r.careerVerdict || "",
      headlineHi: "",
      reasoningEn: "",
      reasoningHi: "",
      bestSectorsEn: [],
      bestSectorsHi: []
    };
    const bvjColor = bvj.recommendation === "BUSINESS" ? "#0B5D32" : (bvj.recommendation === "JOB" ? "#01579B" : "#6A1B9A");
    const bvjBadge = bvj.recommendation === "BUSINESS"
      ? "BUSINESS RECOMMENDED · व्यापार श्रेष्ठ"
      : (bvj.recommendation === "JOB" ? "JOB RECOMMENDED · नौकरी श्रेष्ठ" : "JOB + BUSINESS / HYBRID · दोनों अनुकूल");

    const majorLines = Array.isArray(r.majorLines) ? r.majorLines : (r.lines || []).map((l) => ({
      name: l.name, nameHi: "", pct: l.pct, observationEn: "", observationHi: "", meaningEn: "", meaningHi: ""
    }));
    const addLines = Array.isArray(r.additionalLines) ? r.additionalLines : [];
    const mounts = Array.isArray(r.mounts) ? r.mounts : [];
    const mar = r.marriageLines && typeof r.marriageLines === "object"
      ? r.marriageLines
      : { lineCountNoteEn: String(r.marriageLines || ""), lineCountNoteHi: "", timingEstimateEn: "", timingEstimateHi: "", qualityAndHarmonyEn: "", qualityAndHarmonyHi: "" };
    const chd = r.childrenLines && typeof r.childrenLines === "object"
      ? r.childrenLines
      : { countAndVisibilityEn: String(r.childrenLines || ""), countAndVisibilityHi: "", vitalityAndBondEn: "", vitalityAndBondHi: "" };
    const br = r.braceletLines && typeof r.braceletLines === "object"
      ? r.braceletLines
      : { visibleRingsNoteEn: String(r.wristBracelets || ""), visibleRingsNoteHi: "", firstRingHealthEn: "", firstRingHealthHi: "", secondRingWealthEn: "", secondRingWealthHi: "", thirdRingFameEn: "", thirdRingFameHi: "", fourthRingBlessingEn: "", fourthRingBlessingHi: "" };
    const lk = r.lalKitab && typeof r.lalKitab === "object"
      ? r.lalKitab
      : { overviewEn: r.lalKitabNote || "", overviewHi: "", houseHighlightsEn: [], houseHighlightsHi: [], karmicRinEn: "", karmicRinHi: "", remediesEn: r.remedies || [], remediesHi: [] };

    const ringCard = (title, col, en, hi) => (!en && !hi) ? "" : `
      <div style="border:1px solid ${col}44;background:${col}0F;border-radius:10px;padding:7px 9px;margin-top:6px;">
        <div style="font-size:0.73rem;font-weight:900;color:${col};margin-bottom:2px;">${esc(title)}</div>
        ${biBlock(en, hi)}
      </div>`;

    const modeBadge = r.modeUsed ? ` · Mode: ${String(r.modeUsed).replace(/_/g, " ")}` : "";
    const focusBadge = r.focus ? ` · Focus: ${r.focus}` : "";

    return `<div class="rg-doc">
      ${reportHeader("Palmistry & Lal Kitab Hasta Shastra Report", "Vedic Hastasamudrika · Cheiro · Business vs Job · Vivah, Santan, Manibandh & Lal Kitab", r.fullName, `Hand: ${r.handSide || "Right (Active)"}${modeBadge}${focusBadge}`)}

      ${(r.photoClarityNoteEn || r.photoClarityNoteHi) ? `
      <div style="border:1.4px solid #d97706;background:#fff8e1;border-radius:10px;padding:8px 11px;margin:8px 0;">
        <div style="font-size:0.73rem;font-weight:900;color:#8a4f00;margin-bottom:2px;">📷 Photo Clarity &amp; Verification Note · फ़ोटो स्पष्टता जाँच</div>
        ${biBlock(r.photoClarityNoteEn, r.photoClarityNoteHi)}
      </div>` : ""}

      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>${hasAnyPhoto ? "Submitted Palm Photos · संलग्न फ़ोटो" : "Reference Samudrika Guide · संदर्भ चित्र"}</h4>
          <div style="display:flex;gap:8px;flex-wrap:wrap;justify-content:center;align-items:flex-start;">
            ${photos.left ? photoCard("Left Hand (बायाँ)", photos.left) : ""}
            ${photos.right ? photoCard("Right Hand (दायाँ)", photos.right) : ""}
            ${photos.side ? photoCard("Side Edge / Wrist", photos.side) : ""}
            ${!hasAnyPhoto ? photoCard("Reference Palm Guide", "images/palmistry-hand.jpg") : ""}
          </div>
        </div>
        <div class="rg-box" style="border:1.8px solid ${bvjColor};">
          <h4 style="color:${bvjColor};">Business vs Job Verdict · व्यापार या नौकरी निर्णय</h4>
          <div style="text-align:center;margin-bottom:6px;">
            <span style="display:inline-block;background:${bvjColor};color:#fff;font-size:0.7rem;font-weight:900;padding:3px 10px;border-radius:99px;">${esc(bvjBadge)}</span>
          </div>
          <div style="text-align:center;">${svgDualDonut(bvj.jobScore, "#01579B", "Job", "#0B5D32", "Business", 128)}</div>
          <div style="margin-top:6px;">
            ${barHtml("Business / व्यापार अनुकूलता", bvj.businessScore, "#0B5D32")}
            ${barHtml("Job / नौकरी अनुकूलता", bvj.jobScore, "#01579B")}
          </div>
          <div style="margin-top:6px;">${biBlock(bvj.headlineEn, bvj.headlineHi, "font-weight:800;")}</div>
          <div style="margin-top:4px;border-top:1px solid #eadfd2;padding-top:4px;">${biBlock(bvj.reasoningEn, bvj.reasoningHi)}</div>
          ${(bvj.bestSectorsEn && bvj.bestSectorsEn.length) ? `<div style="margin-top:6px;display:flex;flex-wrap:wrap;gap:4px;">
            ${bvj.bestSectorsEn.map((s, i) => {
              const hiS = (bvj.bestSectorsHi || [])[i] || "";
              const lbl = (showEn && showHi && hiS) ? `${s} (${hiS})` : (showHi && hiS ? hiS : s);
              return `<span style="background:${bvjColor}14;border:1px solid ${bvjColor}55;color:${bvjColor};border-radius:99px;padding:2px 8px;font-size:0.68rem;font-weight:800;">${esc(lbl)}</span>`;
            }).join("")}
          </div>` : ""}
        </div>
      </div>

      ${(r.handElementAndShapeEn || r.dominantHandComparisonEn) ? `
      <div class="rg-grid2">
        <div class="rg-box">
          <h4>Hand Element &amp; Shape · तत्व व हथेली आकार</h4>
          ${biBlock(r.handElementAndShapeEn, r.handElementAndShapeHi)}
        </div>
        <div class="rg-box">
          <h4>Dominant vs Non-Dominant Hand · दोनों हाथों की तुलना</h4>
          ${biBlock(r.dominantHandComparisonEn, r.dominantHandComparisonHi)}
        </div>
      </div>` : ""}

      <div class="rg-box" style="margin-top:8px;">
        <h4>6 Major Lines Detailed Analysis · प्रमुख 6 रेखाओं का विस्तृत विश्लेषण</h4>
        <div class="rg-grid2">
          ${majorLines.map((l) => `
            <div style="border:1px solid #e6ddd2;border-radius:10px;padding:8px 10px;background:#fffdfa;">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:6px;margin-bottom:3px;">
                <strong style="font-size:0.78rem;color:#3E1B08;">${esc(l.name)}${showHi && l.nameHi ? ` · ${esc(l.nameHi)}` : ""}</strong>
                <span style="font-size:0.72rem;font-weight:900;color:#1B8A4E;">${esc(l.pct)}%</span>
              </div>
              ${barHtml("", l.pct, l.pct >= 70 ? "#1B8A4E" : "#C67C23")}
              ${(l.observationEn || l.observationHi) ? `<div style="margin-top:4px;"><strong style="font-size:0.68rem;color:#5c3522;">Observation · निरीक्षण:</strong>${biBlock(l.observationEn, l.observationHi)}</div>` : ""}
              ${(l.meaningEn || l.meaningHi) ? `<div style="margin-top:3px;"><strong style="font-size:0.68rem;color:#1B5E20;">Meaning · फलित:</strong>${biBlock(l.meaningEn, l.meaningHi)}</div>` : ""}
            </div>`).join("")}
        </div>
      </div>

      ${addLines.length ? `
      <div class="rg-box" style="margin-top:8px;">
        <h4>Additional &amp; Secondary Lines Graph &amp; Reading · सहायक व उप-रेखाएँ (%)</h4>
        <div class="rg-grid2">
          ${addLines.map((l) => {
            const lp = typeof l.pct === "number" ? l.pct : 60;
            const lc = lp >= 70 ? "#1B8A4E" : (lp >= 52 ? "#C67C23" : "#B83254");
            return `<div style="border:1px solid #ebe3d9;border-radius:9px;padding:7px 9px;background:#fdfbf8;">
              <div style="display:flex;justify-content:space-between;align-items:center;gap:6px;">
                <strong style="font-size:0.75rem;color:#5C3522;">${esc(l.name)}${showHi && l.nameHi ? ` · ${esc(l.nameHi)}` : ""}</strong>
                <span style="font-size:0.72rem;font-weight:900;color:${lc};">${esc(lp)}%</span>
              </div>
              ${barHtml("", lp, lc)}
              ${biBlock(l.observationEn, l.observationHi, "margin-top:2px;")}
              <div style="margin-top:2px;border-top:1px dashed #e2d8ce;padding-top:2px;">${biBlock(l.meaningEn, l.meaningHi)}</div>
            </div>`;
          }).join("")}
        </div>
      </div>` : ""}

      <div class="rg-box" style="margin-top:8px;">
        <h4>9 Planetary Mounts Graphs (Radar + Bar % + Explanation) · नवग्रह पर्वत ग्राफ व विश्लेषण</h4>
        <div style="display:flex;flex-wrap:wrap;gap:6px;margin-bottom:8px;font-size:0.69rem;font-weight:800;">
          <span style="background:#e8f5e9;color:#1b5e20;border:1px solid #81c784;border-radius:99px;padding:2px 9px;">🟢 75–100% Strong · प्रबल शुभ</span>
          <span style="background:#fff8e1;color:#8a4f00;border:1px solid #ffd54f;border-radius:99px;padding:2px 9px;">🟠 55–74% Balanced · संतुलित</span>
          <span style="background:#ffebee;color:#8e0000;border:1px solid #ef9a9a;border-radius:99px;padding:2px 9px;">🔴 Below 55% Needs Upay · उपाय आवश्यक</span>
        </div>
        ${(() => {
          const avgLine = majorLines.length ? Math.round(majorLines.reduce((a, x) => a + (Number(x.pct) || 0), 0) / majorLines.length) : 0;
          const avgAdd = addLines.length ? Math.round(addLines.reduce((a, x) => a + (Number(x.pct) || 60), 0) / addLines.length) : 0;
          const avgMnt = mounts.length ? Math.round(mounts.reduce((a, x) => a + (Number(x.pct) || 0), 0) / mounts.length) : 0;
          const overall = Math.round((avgLine + avgMnt) / 2);
          const cx = 135, cy = 126, rad = 84;
          const rings = [0.25, 0.5, 0.75, 1].map((f) => {
            const pts = mounts.map((_, i) => {
              const ang = (-90 + (i * 360) / Math.max(1, mounts.length)) * Math.PI / 180;
              return `${(cx + rad * f * Math.cos(ang)).toFixed(1)},${(cy + rad * f * Math.sin(ang)).toFixed(1)}`;
            }).join(" ");
            return `<polygon points="${pts}" fill="none" stroke="#d8cfc6" stroke-width="1"/>`;
          }).join("");
          const axes = mounts.map((m, i) => {
            const ang = (-90 + (i * 360) / Math.max(1, mounts.length)) * Math.PI / 180;
            const x2 = cx + rad * Math.cos(ang), y2 = cy + rad * Math.sin(ang);
            const lx = cx + (rad + 20) * Math.cos(ang), ly = cy + (rad + 20) * Math.sin(ang);
            const shortNm = String(m.name || "").split(" ")[0].slice(0, 7);
            return `<line x1="${cx}" y1="${cy}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}" stroke="#e3dbd2" stroke-width="1"/>
              <text x="${lx.toFixed(1)}" y="${ly.toFixed(1)}" text-anchor="middle" dominant-baseline="middle" fill="#4E2C1B" font-size="8.5" font-weight="800">${esc(shortNm)}</text>`;
          }).join("");
          const dataPts = mounts.map((m, i) => {
            const ang = (-90 + (i * 360) / Math.max(1, mounts.length)) * Math.PI / 180;
            const f = Math.max(0.1, Math.min(1, (Number(m.pct) || 0) / 100));
            return `${(cx + rad * f * Math.cos(ang)).toFixed(1)},${(cy + rad * f * Math.sin(ang)).toFixed(1)}`;
          }).join(" ");
          const radarSvg = mounts.length >= 3
            ? `<svg viewBox="0 0 270 250" style="width:100%;max-width:270px;height:auto;display:block;margin:0 auto;">${rings}${axes}<polygon points="${dataPts}" fill="rgba(27,138,78,0.28)" stroke="#1B8A4E" stroke-width="2.2"/></svg>`
            : "";
          // Dedicated 9-Mount Vertical Column / Bar Graph
          const cw = 460, ch = 195, padL = 32, padR = 12, padT = 18, padB = 46;
          const plotW = cw - padL - padR, plotH = ch - padT - padB;
          const colSlot = plotW / Math.max(1, mounts.length);
          const barW = Math.min(34, colSlot * 0.62);
          const gridLines = [0, 25, 50, 75, 100].map((v) => {
            const gy = padT + plotH - (v / 100) * plotH;
            return `<line x1="${padL}" y1="${gy.toFixed(1)}" x2="${cw - padR}" y2="${gy.toFixed(1)}" stroke="${v === 55 ? "#d97706" : "#e3dbd2"}" stroke-width="1" ${v === 0 ? "" : 'stroke-dasharray="3 3"'}/>
              <text x="${padL - 5}" y="${(gy + 3).toFixed(1)}" text-anchor="end" fill="#7D5A44" font-size="8.5" font-weight="700">${v}%</text>`;
          }).join("");
          const barsSvg = mounts.map((m, i) => {
            const pct = Math.max(0, Math.min(100, Math.round(Number(m.pct) || 0)));
            const bh = (pct / 100) * plotH;
            const bx = padL + i * colSlot + (colSlot - barW) / 2;
            const by = padT + plotH - bh;
            const col = pct >= 75 ? "#1B8A4E" : (pct >= 55 ? "#C67C23" : "#C62828");
            const rawLbl = String(m.name || "").replace(/\s+Mount/i, "").trim();
            const shortLbl = rawLbl.split(/[\s(/]+/)[0].slice(0, 7);
            const lx = bx + barW / 2;
            return `<g>
              <rect x="${bx.toFixed(1)}" y="${by.toFixed(1)}" width="${barW.toFixed(1)}" height="${Math.max(2, bh).toFixed(1)}" rx="5" fill="${col}"/>
              <text x="${lx.toFixed(1)}" y="${Math.max(10, by - 4).toFixed(1)}" text-anchor="middle" fill="${col}" font-size="9" font-weight="900">${pct}%</text>
              <text x="${lx.toFixed(1)}" y="${(padT + plotH + 14).toFixed(1)}" text-anchor="middle" fill="#2B1810" font-size="8.2" font-weight="800">${esc(shortLbl)}</text>
              ${showHi && m.nameHi ? `<text x="${lx.toFixed(1)}" y="${(padT + plotH + 26).toFixed(1)}" text-anchor="middle" fill="#7D5A44" font-size="7.4" font-weight="700">${esc(String(m.nameHi).split(/\s+/)[0].slice(0, 7))}</text>` : ""}
            </g>`;
          }).join("");
          const colChartSvg = mounts.length
            ? `<svg viewBox="0 0 ${cw} ${ch}" style="width:100%;max-width:480px;height:auto;display:block;margin:0 auto;">${gridLines}${barsSvg}<line x1="${padL}" y1="${padT + plotH}" x2="${cw - padR}" y2="${padT + plotH}" stroke="#5C3522" stroke-width="1.4"/></svg>`
            : "";
          const sortedM = [...mounts].sort((a, b) => (Number(b.pct) || 0) - (Number(a.pct) || 0));
          const topM = sortedM[0], lowM = sortedM[sortedM.length - 1];
          const summaryNote = (topM && lowM)
            ? `<div style="margin-top:6px;font-size:0.72rem;color:#4E2C1B;text-align:center;font-weight:700;">🌟 Strongest Mount: <span style="color:#1B5E20;">${esc(topM.name)} (${esc(topM.pct)}%)</span> &nbsp;|&nbsp; ⚠ Needs Upay Focus: <span style="color:#B71C1C;">${esc(lowM.name)} (${esc(lowM.pct)}%)</span></div>`
            : "";
          return `<div class="rg-mount-chart-card" style="border:1.3px solid #D8C7B5;border-radius:10px;padding:8px 10px;background:#fffdfa;margin-bottom:8px;">
            <strong style="font-size:0.78rem;color:#5C3522;display:block;text-align:center;margin-bottom:4px;">📊 9 Planetary Mounts Vertical Bar Graph · नवग्रह पर्वत स्तंभ ग्राफ</strong>
            ${colChartSvg}
            ${summaryNote}
          </div>
          <div class="rg-grid2" style="margin-bottom:8px;">
            <div class="rg-mount-chart-card" style="border:1px solid #ebe3d9;border-radius:10px;padding:8px;background:#fffdfa;text-align:center;">
              <strong style="font-size:0.74rem;color:#5C3522;display:block;margin-bottom:4px;">9-Mount Energy Radar Graph · पर्वत रडार ग्राफ</strong>
              ${radarSvg}
            </div>
            <div class="rg-mount-chart-card" style="border:1px solid #ebe3d9;border-radius:10px;padding:8px;background:#fffdfa;">
              <strong style="font-size:0.74rem;color:#5C3522;display:block;margin-bottom:6px;">Overall Palm Score Comparison · समग्र प्रतिशत</strong>
              ${barHtml("Overall Palm Harmony / समग्र संतुलन", overall, "#1B8A4E")}
              ${barHtml("6 Major Lines Avg / प्रमुख रेखा औसत", avgLine, "#01579B")}
              ${barHtml("9 Planetary Mounts Avg / पर्वत औसत", avgMnt, "#5C3522")}
              ${addLines.length ? barHtml("5 Additional Lines Avg / सहायक रेखा औसत", avgAdd, "#B45309") : ""}
              ${barHtml("Business Score / व्यापार योग", bvj.businessScore, "#0B5D32")}
              ${barHtml("Job Score / नौकरी योग", bvj.jobScore, "#01579B")}
            </div>
          </div>`;
        })()}
        <div class="rg-grid2">
          <div>
            ${mounts.map((m) => barHtml(`${m.name}${showHi && m.nameHi ? ` · ${m.nameHi}` : ""}`, m.pct, Number(m.pct) >= 75 ? "#1B8A4E" : (Number(m.pct) >= 55 ? "#C67C23" : "#C62828"))).join("")}
          </div>
          <div style="display:flex;flex-direction:column;gap:5px;">
            ${mounts.map((m) => `
              <div style="border:1px solid #ebe3d9;border-radius:8px;padding:5px 8px;background:#fffdfa;">
                <strong style="font-size:0.72rem;color:#4E2C1B;">${esc(m.name)} (${esc(m.pct)}%)</strong>
                ${(m.meaningEn || m.meaningHi) ? biBlock(m.meaningEn, m.meaningHi) : ""}
              </div>`).join("")}
          </div>
        </div>
      </div>

      <div class="rg-grid2" style="margin-top:8px;">
        <div class="rg-box" style="border:1.5px solid #B83254;">
          <h4 style="color:#B83254;">💍 Marriage Lines (Vivah Rekha) · विवाह रेखा</h4>
          <strong style="font-size:0.7rem;color:#B83254;">Lines Seen · रेखा संख्या</strong>
          ${biBlock(mar.lineCountNoteEn, mar.lineCountNoteHi)}
          ${(mar.timingEstimateEn || mar.timingEstimateHi) ? `<div style="border-top:1px solid #f0dde2;margin-top:5px;padding-top:4px;"><strong style="font-size:0.7rem;color:#B83254;">Timing · संभावित समय</strong>${biBlock(mar.timingEstimateEn, mar.timingEstimateHi)}</div>` : ""}
          ${(mar.qualityAndHarmonyEn || mar.qualityAndHarmonyHi) ? `<div style="border-top:1px solid #f0dde2;margin-top:5px;padding-top:4px;"><strong style="font-size:0.7rem;color:#B83254;">Harmony &amp; Quality · गुण व सामंजस्य</strong>${biBlock(mar.qualityAndHarmonyEn, mar.qualityAndHarmonyHi)}</div>` : ""}
        </div>
        <div class="rg-box" style="border:1.5px solid #00796B;">
          <h4 style="color:#00796B;">👶 Children Lines (Santan Rekha) · संतान रेखा</h4>
          <strong style="font-size:0.7rem;color:#00796B;">Visibility &amp; Lines · स्पष्टता व संकेत</strong>
          ${biBlock(chd.countAndVisibilityEn, chd.countAndVisibilityHi)}
          ${(chd.vitalityAndBondEn || chd.vitalityAndBondHi) ? `<div style="border-top:1px solid #d9ebe8;margin-top:5px;padding-top:4px;"><strong style="font-size:0.7rem;color:#00796B;">Vitality &amp; Bond · ऊर्जा व संबंध</strong>${biBlock(chd.vitalityAndBondEn, chd.vitalityAndBondHi)}</div>` : ""}
        </div>
      </div>

      <div class="rg-box" style="margin-top:8px;border:1.5px solid #D97706;">
        <h4 style="color:#B45309;">✨ Wrist Bracelets (Manibandh / Rascettes 1–4) · मणिबंध रेखाएँ</h4>
        ${biBlock(br.visibleRingsNoteEn, br.visibleRingsNoteHi)}
        <div class="rg-grid2">
          ${ringCard("1st Ring · स्वास्थ्य व ऊर्जा (Health)", "#0B5D32", br.firstRingHealthEn, br.firstRingHealthHi)}
          ${ringCard("2nd Ring · धन व समृद्धि (Wealth)", "#B45309", br.secondRingWealthEn, br.secondRingWealthHi)}
          ${ringCard("3rd Ring · यश व प्रभाव (Fame)", "#1A237E", br.thirdRingFameEn, br.thirdRingFameHi)}
          ${ringCard("4th Ring · विशेष आयु व कृपा (Blessing)", "#6A1B9A", br.fourthRingBlessingEn, br.fourthRingBlessingHi)}
        </div>
      </div>

      <div style="margin-top:8px;border:2px solid #FFD86B;border-radius:14px;background:linear-gradient(180deg,#7D1119 0%,#4F090E 100%);color:#fff;padding:12px;">
        <div style="background:#fff;border:1.5px solid #C62828;border-radius:10px;padding:7px 11px;margin-bottom:8px;">
          <div style="font-size:0.88rem;font-weight:900;color:#C62828;">📕 Lal Kitab Palmistry · लाल किताब हस्तरेखा</div>
          <div style="font-size:0.7rem;font-weight:700;color:#7D1119;">हथेली में कुंडली के खाने (1–12), ऋण संकेत एवं सरल सात्विक लाल किताब उपाय</div>
        </div>
        ${showHi && lk.overviewHi ? `<p style="font-size:0.78rem;color:#fff;margin-bottom:4px;">${esc(lk.overviewHi)}</p>` : ""}
        ${showEn && lk.overviewEn ? `<p style="font-size:0.76rem;color:#FDECEC;margin-bottom:6px;">${esc(lk.overviewEn)}</p>` : ""}
        ${((lk.houseHighlightsEn && lk.houseHighlightsEn.length) || (lk.houseHighlightsHi && lk.houseHighlightsHi.length)) ? `
        <div style="background:rgba(255,255,255,0.12);border:1px solid rgba(255,216,107,0.45);border-radius:10px;padding:8px 10px;margin-bottom:8px;">
          <div style="font-size:0.75rem;font-weight:900;color:#FFD86B;margin-bottom:4px;">Palm House Map (Khane 1–12) · हथेली पर ग्रह व खाने</div>
          <ul style="margin:0;padding-left:16px;font-size:0.74rem;line-height:1.45;">
            ${showHi ? (lk.houseHighlightsHi || []).map((x) => `<li style="color:#fff;">${esc(x)}</li>`).join("") : ""}
            ${showEn ? (lk.houseHighlightsEn || []).map((x) => `<li style="color:#FFF3E0;">${esc(x)}</li>`).join("") : ""}
          </ul>
        </div>` : ""}
        ${(lk.karmicRinEn || lk.karmicRinHi) ? `
        <div style="margin-bottom:8px;">
          <div style="font-size:0.74rem;font-weight:900;color:#FFD86B;margin-bottom:2px;">Karmic / Ancestral Rin Hints · कर्म / पितृ ऋण संकेत</div>
          ${showHi && lk.karmicRinHi ? `<div style="font-size:0.75rem;color:#fff;">${esc(lk.karmicRinHi)}</div>` : ""}
          ${showEn && lk.karmicRinEn ? `<div style="font-size:0.73rem;color:#FDECEC;">${esc(lk.karmicRinEn)}</div>` : ""}
        </div>` : ""}
        <div style="background:rgba(11,93,50,0.92);border:1px solid rgba(255,216,107,0.6);border-radius:10px;padding:8px 10px;">
          <div style="font-size:0.75rem;font-weight:900;color:#FFE7A3;margin-bottom:4px;">Traditional Lal Kitab Upay · सरल लाल किताब उपाय (टोटके)</div>
          <ol style="margin:0;padding-left:18px;font-size:0.74rem;line-height:1.45;">
            ${showHi ? (lk.remediesHi || []).map((x) => `<li style="color:#fff;">${esc(x)}</li>`).join("") : ""}
            ${showEn ? (lk.remediesEn || []).map((x) => `<li style="color:#EAFBF0;">${esc(x)}</li>`).join("") : ""}
          </ol>
        </div>
      </div>

      ${((r.specialMarksEn && r.specialMarksEn.length) || (r.specialMarksHi && r.specialMarksHi.length)) ? `
      <div class="rg-box" style="margin-top:8px;">
        <h4>Auspicious &amp; Special Marks · शुभ व विशेष चिह्न</h4>
        <div style="display:flex;flex-wrap:wrap;gap:6px;">
          ${(showEn ? (r.specialMarksEn || []) : []).map((m, i) => {
            const hi = showHi && (r.specialMarksHi || [])[i] ? ` (${r.specialMarksHi[i]})` : "";
            return `<span style="background:#fff7e0;border:1px solid #d97706;color:#5c3522;border-radius:99px;padding:3px 9px;font-size:0.71rem;font-weight:800;">★ ${esc(m + hi)}</span>`;
          }).join("")}
          ${(!showEn && showHi ? (r.specialMarksHi || []) : []).map((m) => `<span style="background:#fff7e0;border:1px solid #d97706;color:#5c3522;border-radius:99px;padding:3px 9px;font-size:0.71rem;font-weight:800;">★ ${esc(m)}</span>`).join("")}
        </div>
      </div>` : ""}

      <div class="rg-grid2" style="margin-top:8px;">
        <div class="rg-box"><h4>Career &amp; Wealth · करियर व धन</h4>${biBlock(r.careerAndWealthEn, r.careerAndWealthHi)}</div>
        <div class="rg-box"><h4>Relationships &amp; Family · रिश्ते व परिवार</h4>${biBlock(r.relationshipsAndFamilyEn, r.relationshipsAndFamilyHi)}</div>
        <div class="rg-box"><h4>Health &amp; Vitality · स्वास्थ्य व ऊर्जा</h4>${biBlock(r.healthAndVitalityEn, r.healthAndVitalityHi)}</div>
        <div class="rg-box"><h4>Timing Milestones · प्रमुख आयु पड़ाव</h4>${biBlock(r.timingMilestonesEn, r.timingMilestonesHi)}</div>
      </div>

      <div class="rg-grid2" style="margin-top:8px;">
        <div class="rg-box" style="background:#f2fbf5;border-color:#1B8A4E;">
          <h4 style="color:#0B5D32;">Unified Remedies &amp; 18-Point Hand Jaap · उपाय व जाप</h4>
          <ul class="rg-list">
            ${showHi ? (r.remediesHi || []).map((x) => `<li>${esc(x)}</li>`).join("") : ""}
            ${showEn ? (r.remediesEn || r.remedies || []).map((x) => `<li>${esc(x)}</li>`).join("") : ""}
          </ul>
        </div>
        <div class="rg-box" style="background:#fffbf0;border-color:#c49b45;">
          <h4 style="color:#5c3522;">Master Summary · मुख्य निष्कर्ष</h4>
          ${biBlock(r.englishSummary, r.hindiSummary, "font-weight:700;")}
        </div>
      </div>

      <div class="rg-foot"><span>Astrolab△E Palmistry · Android-Matched A4 Report</span><span>Combined with KP Kundli, 16-Zone Vastu &amp; 18-Point Hand Jaap</span></div>
    </div>`;
  }

  function renderNumerologyHtml(r) {
    injectReportStyles();
    const D = global.AstrolabeData;
    const PROFS = (D && D.NUM_PROFILES) || {};
    const order = [4, 9, 2, 3, 5, 7, 8, 1, 6];
    const shortPlanet = (n) => {
      const p = PROFS[n];
      return p ? String(p.planetEn).split("—")[0].trim().replace(/\s*\(.*\)/, "") : "";
    };
    const gridCells = order.map((n) => {
      const cnt = (r.counts && r.counts[n]) || 0;
      return `<div class="rg-cell ${cnt > 0 ? "hit" : "miss"}">
        <span style="font-size:1.15rem;">${cnt > 0 ? String(n).repeat(Math.min(cnt, 4)) : "—"}</span>
        <small style="font-size:0.65rem;color:${cnt > 0 ? "#1B5E20" : "#B71C1C"};">${esc(shortPlanet(n))} · #${n} (${cnt}×)</small>
      </div>`;
    }).join("");
    const radarPts = (r.radar || []).map((a) => ({ label: a.axis, val: a.val }));

    // 9x9 Conflict & Friendship Matrix (exact Android compatibilityScore rules!)
    const matrixRows = [1,2,3,4,5,6,7,8,9].map((row) => {
      const rp = PROFS[row] || {};
      const cells = [1,2,3,4,5,6,7,8,9].map((col) => {
        const rel = D && D.numRelationLabel ? D.numRelationLabel(row, col) : { key: "NEUTRAL", color: "#5c3522" };
        const sym = rel.key === "SELF" ? "★" : (rel.key === "FRIENDLY" ? "✓" : (rel.key === "SUPPORTIVE" ? "+" : (rel.key === "CONFLICT" ? "✕" : (rel.key === "CAUTION" ? "!" : "·"))));
        const bg = rel.key === "CONFLICT" ? "#FFEBEE" : (rel.key === "CAUTION" ? "#FFF8E1" : (rel.key === "FRIENDLY" || rel.key === "SELF" ? "#E8F5E9" : "#fff"));
        return `<td style="text-align:center;font-weight:900;background:${bg};color:${esc(rel.color)};padding:3px;">${sym}</td>`;
      }).join("");
      return `<tr><td style="font-weight:800;white-space:nowrap;">#${row} ${esc(shortPlanet(row))}</td>${cells}<td style="font-size:0.68rem;">F:${esc((rp.friendly||[]).join(","))} | <span style="color:#c62828;">C:${esc((rp.caution||[]).join(",")||"None")}</span></td></tr>`;
    }).join("");

    // 10-Year SVG Overview Bar Chart
    const fy = r.tenYearForecast || [];
    const barW = 46, gap = 8, chartW = Math.max(420, fy.length * (barW + gap) + 28), chartH = 148;
    const svg10Yr = fy.length ? `<svg width="100%" viewBox="0 0 ${chartW} ${chartH}" style="max-width:680px;display:block;margin:6px auto;background:#FFFDF9;border:1px solid #E5E1DC;border-radius:10px;">
      ${fy.map((yObj, i) => {
        const bh = Math.max(18, Math.round((yObj.score / 100) * 88));
        const x = 14 + i * (barW + gap);
        const y = 108 - bh;
        const fill = yObj.score >= 78 ? "#1B8A4E" : (yObj.score >= 60 ? "#D97706" : "#C62828");
        return `<rect x="${x}" y="${y}" width="${barW}" height="${bh}" rx="6" fill="${fill}" opacity="0.9"/>
          <text x="${x + barW/2}" y="${y - 4}" text-anchor="middle" font-size="9.5" font-weight="900" fill="#2B1810">${yObj.score}%</text>
          <text x="${x + barW/2}" y="${y + 13}" text-anchor="middle" font-size="9" font-weight="900" fill="#fff">PY ${yObj.personalYear}</text>
          <text x="${x + barW/2}" y="123" text-anchor="middle" font-size="9.5" font-weight="800" fill="#2B1810">${yObj.year}</text>
          <text x="${x + barW/2}" y="136" text-anchor="middle" font-size="7.5" font-weight="700" fill="#5D3E2E">${esc(shortPlanet(yObj.personalYear))}</text>`;
      }).join("")}
    </svg>` : "";

    const lp = r.lifePath || null;
    const pName = r.personalNameEval || null;
    const bName = r.businessNameEval || null;
    const mob = r.mobileEval || null;
    const cNames = r.customNameChoices || [];
    const cMobs = r.customMobileChoices || [];

    const conflictsHtml = (r.conflictsSummary && r.conflictsSummary.length)
      ? `<div class="rg-box" style="border-color:#EF9A9A;background:#FFF7F7;">
          <h4 style="color:#C62828;">⚠ Detected Conflicts &amp; Caution Alerts / ऊर्जा टकराव व सावधानी</h4>
          ${r.conflictsSummary.map((c) => `<div class="rg-pill-red">⚠ ${esc(c)}</div>`).join("")}
        </div>`
      : `<div class="rg-pill-green">✓ Zero harsh conflicts detected between Driver, Conductor, Name &amp; Mobile under researched rules!</div>`;

    const yrBlocksHtml = fy.map((yObj, yi) => {
      const mRows = yObj.months.map((mObj) => {
        const badgeCol = mObj.status === "Favorable" ? "#1B8A4E" : (mObj.status === "Balanced" ? "#D97706" : "#C62828");
        return `<tr>
          <td style="white-space:nowrap;"><strong>${esc(mObj.monthLabel)}</strong><br/><small>${esc(mObj.monthLabelHi)}</small></td>
          <td style="white-space:nowrap;text-align:center;"><strong style="color:${esc(mObj.colorHex)};">PM #${mObj.personalMonth}</strong><br/><small>${esc(shortPlanet(mObj.personalMonth))}</small></td>
          <td style="white-space:nowrap;text-align:center;"><span style="display:inline-block;padding:2px 6px;border-radius:99px;font-size:0.68rem;font-weight:800;color:#fff;background:${badgeCol};">${mObj.score}% · ${esc(mObj.status)}</span><br/><small>${esc(mObj.statusHi)}</small></td>
          <td><div>${esc(mObj.predEn)}</div><div style="color:#5D3E2E;margin-top:2px;">${esc(mObj.predHi)}</div></td>
          <td><div>${esc(mObj.remedyEn)}</div><div style="color:#5D3E2E;margin-top:2px;">${esc(mObj.remedyHi)}</div></td>
        </tr>`;
      }).join("");
      return `<details class="rg-yr-details" ${yi === 0 ? "open" : ""}>
        <summary>
          <span>📅 <strong>${yObj.year}</strong> · PY #${yObj.personalYear} (${esc(yObj.planetEn)} / ${esc(yObj.planetHi)})</span>
          <span style="color:${yObj.score >= 78 ? "#1B8A4E" : (yObj.score >= 60 ? "#D97706" : "#C62828")};">${yObj.score}% · ${esc(yObj.relation.labelEn)}</span>
        </summary>
        <div class="rg-yr-body">
          <div class="rg-pill-warn" style="margin-bottom:7px;">
            <strong>Year ${yObj.year} Guidance:</strong> ${esc(yObj.guidanceEn)}<br/>
            <span>${esc(yObj.guidanceHi)}</span><br/>
            <strong>Year Lal Kitab Upay:</strong> ${esc(yObj.remedyEn)} · <em>${esc(yObj.remedyHi)}</em>
          </div>
          <table class="rg-tbl">
            <thead><tr><th>Month / माह</th><th>PM / ग्रह</th><th>Score / स्थिति</th><th>Prediction (EN / HI)</th><th>Lal Kitab Remedy (EN / HI)</th></tr></thead>
            <tbody>${mRows}</tbody>
          </table>
        </div>
      </details>`;
    }).join("");

    return `<div class="rg-doc">
      ${reportHeader("Numerology, Lo Shu & 10-Year Life Path Report", "1=Sun · 2=Moon · 3=Jupiter · 4=Mangal · 5=Shukra · 6=Budh · 7=Ketu · 8=Shani · 9=Rahu · Lal Kitab Remedies", r.fullName, `DOB: ${r.dob} · ${r.gender} · Mobile: ${r.mobile || "—"}`)}

      <div class="rg-pill-warn" style="background:#FFF3E0;border-color:#D97706;color:#5C3522;">
        <strong>Planetary Vibration Mapping:</strong><br/>
        <strong>1</strong>=Sun (सूर्य) · <strong>2</strong>=Moon (चंद्र) · <strong>3</strong>=Jupiter (गुरु) · <strong style="color:#C62828;">4=Mangal</strong> · <strong style="color:#AD1457;">5=Shukra</strong> · <strong style="color:#00695C;">6=Budh</strong> · <strong>7</strong>=Ketu (केतु) · <strong>8</strong>=Shani (शनि) · <strong style="color:#00838F;">9=Rahu</strong>
      </div>

      <div class="rg-grid4">
        <div class="rg-kpi"><small>Driver (Moolank)</small><strong style="color:#D97706;">#${r.driver}</strong><small>${esc(shortPlanet(r.driver))}</small></div>
        <div class="rg-kpi"><small>Conductor (Bhagyank)</small><strong style="color:#1B8A4E;">#${r.conductor}</strong><small>${esc(shortPlanet(r.conductor))}</small></div>
        <div class="rg-kpi"><small>Kua Number</small><strong style="color:#5C3522;">#${r.kua}</strong><small>${esc(shortPlanet(r.kua))}</small></div>
        <div class="rg-kpi"><small>Personal Year</small><strong style="color:#C62828;">#${r.personalYear}</strong><small>${esc(shortPlanet(r.personalYear))}</small></div>
      </div>

      ${conflictsHtml}

      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>3×3 Lo Shu Sacred Matrix / लो-शु ग्रिड</h4>
          <div class="rg-loshu">${gridCells}</div>
          <div style="font-size:0.74rem;color:#7D5A44;">Green = Present (${(r.present||[]).length}/9) · Red = Missing (${(r.missing||[]).join(", ")||"None"}) · Includes DOB + Driver (2-digit) + Conductor + Kua</div>
        </div>
        <div class="rg-box" style="text-align:center;">
          <h4>Core Synergy Donut &amp; 6-Axis Life Radar</h4>
          <div style="display:flex;justify-content:center;gap:8px;flex-wrap:wrap;align-items:center;">
            ${svgDonut(r.synergyPct, r.synergyPct >= 75 ? "#1B8A4E" : (r.synergyPct >= 60 ? "#D97706" : "#C62828"), "Synergy", `Name ${r.nameCompound}→${r.nameSingle}`, 120)}
            ${svgRadar(radarPts, "#5C3522", 195)}
          </div>
          <div style="font-size:0.74rem;margin-top:4px;"><strong>Lucky Numbers:</strong> ${(r.luckyNums||[]).join(", ")} · <strong style="color:#C62828;">Caution/Conflict:</strong> ${(r.cautionNums||[]).join(", ")||"None"}</div>
        </div>
      </div>

      <div class="rg-grid2">
        <div class="rg-box">
          <h4>1–9 Planetary Energy Spectrum</h4>
          ${[1,2,3,4,5,6,7,8,9].map((n) => {
            const cnt = (r.counts && r.counts[n]) || 0;
            const sc = (r.energyScores && r.energyScores[n]) || (cnt > 0 ? 74 : 18);
            return barHtml(`#${n} ${shortPlanet(n)} (${cnt}×)`, sc, cnt > 0 ? "#1B8A4E" : "#C62828");
          }).join("")}
        </div>
        <div class="rg-box">
          <h4>8 Planes &amp; Yogs (स्वर्ण 4-5-6 · रजत 2-5-8)</h4>
          ${(r.planes || []).map((p) => barHtml(`${p.name} · ${p.nameHi || ""}`, p.pct, p.color)).join("")}
        </div>
      </div>

      <div class="rg-box" style="overflow-x:auto;">
        <h4>9×9 Compatibility &amp; Conflict Matrix (★Same · ✓Friendly · +Supportive · ·Neutral · !Caution · ✕Conflict)</h4>
        <table class="rg-tbl">
          <thead><tr><th>Planet</th><th>1</th><th>2</th><th>3</th><th>4</th><th>5</th><th>6</th><th>7</th><th>8</th><th>9</th><th>Friends / Conflicts</th></tr></thead>
          <tbody>${matrixRows}</tbody>
        </table>
      </div>

      <div class="rg-grid2">
        <div class="rg-box">
          <h4 style="color:#C62828;">Missing Number Lal Kitab Remedies (${r.missing.length ? r.missing.join(", ") : "None"})</h4>
          ${(r.missingRemedies && r.missingRemedies.length) ? r.missingRemedies.map((m) =>
            `<div class="rg-pill-red"><strong>Missing #${m.num} · ${esc(m.planet)} / ${esc(m.planetHi || "")}</strong><br/>${esc(m.lalKitab || m.remedy)}<br/><span style="color:#4E342E;">${esc(m.lalKitabHi || m.remedyHi || "")}</span></div>`).join("")
            : `<div class="rg-pill-green">Complete 1–9 grid — zero missing numbers! / पूर्ण लो-शु ग्रिड!</div>`}
        </div>
        <div class="rg-box">
          <h4 style="color:#92400E;">Repeating Number Balance Remedies / दोहराए अंकों के उपाय</h4>
          ${(r.repeating && r.repeating.length) ? r.repeating.map((rep) =>
            `<div class="rg-pill-warn"><strong>#${rep.num} repeats ${rep.count}× (${esc(rep.planetEn)} / ${esc(rep.planetHi)})</strong><br/>${esc(rep.remedyEn)}<br/><span style="color:#4E342E;">${esc(rep.remedyHi)}</span></div>`).join("")
            : `<div class="rg-pill-green">No excess repeating numbers detected.</div>`}
        </div>
      </div>

      <!-- PERSONAL NAME, BUSINESS NAME & MOBILE EVALUATION + SUGGESTIONS -->
      <div class="rg-grid2">
        <div class="rg-box">
          <h4>Personal Name Check &amp; Spelling Suggestions / नाम जाँच व सुझाव</h4>
          ${pName ? `<p style="font-size:0.82rem;"><strong>${esc(pName.inputName)}</strong> · Chaldean: <strong>${pName.chaldeanCompound} → #${pName.chaldeanSingle}</strong> (${esc(pName.planetEn)}) · Pythagorean: <strong>#${pName.pythagoreanSingle}</strong> · Match: <strong style="color:${pName.compatibilityPercent>=80?"#1B8A4E":(pName.compatibilityPercent>=65?"#D97706":"#C62828")};">${pName.compatibilityPercent}%</strong></p>
          <div class="${pName.compatibilityPercent>=80?"rg-pill-green":(pName.compatibilityPercent>=65?"rg-pill-warn":"rg-pill-red")}">${esc(pName.verdictEn)}<br/><span>${esc(pName.verdictHi)}</span></div>
          <ul class="rg-list">${(pName.suggestedPatterns || []).map((s) => `<li><strong>${esc(s.title)}</strong> (${s.compoundValue}→#${s.singleValue}, ${esc(shortPlanet(s.singleValue))}, ${s.matchScore}%)<br/><small>${esc(s.noteEn)}</small></li>`).join("")}</ul>` : ""}
          ${bName && r.businessName ? `<hr style="margin:8px 0;border:0;border-top:1px dashed #ccc;"/>
            <h4 style="margin-top:6px;">Business Name: ${esc(bName.inputName)} (${esc(r.businessFocus)})</h4>
            <p style="font-size:0.8rem;">Chaldean: <strong>${bName.chaldeanCompound} → #${bName.chaldeanSingle}</strong> (${esc(bName.planetEn)}) · Match: <strong>${bName.compatibilityPercent}%</strong></p>
            <div class="${bName.compatibilityPercent>=80?"rg-pill-green":(bName.compatibilityPercent>=65?"rg-pill-warn":"rg-pill-red")}">${esc(bName.verdictEn)}<br/><span>${esc(bName.verdictHi)}</span></div>
            <ul class="rg-list">${(bName.suggestedPatterns || []).slice(0,4).map((s) => `<li><strong>${esc(s.title)}</strong> (${s.compoundValue}→#${s.singleValue}, ${s.matchScore}%)</li>`).join("")}</ul>` : ""}
        </div>

        <div class="rg-box">
          <h4>Mobile Number Check &amp; Lucky Suggestions / मोबाइल नंबर जाँच व सुझाव</h4>
          ${mob ? `<p style="font-size:0.82rem;"><strong>${esc(mob.digitsOnly || "—")}</strong> · Total: <strong>${mob.compoundTotal} → #${mob.reducedTotal}</strong> (${esc(mob.planetEn || "—")}) · Last 4: <strong>${mob.lastFourTotal} → #${mob.lastFourSingle}</strong> · Match: <strong style="color:${mob.scorePercent>=80?"#1B8A4E":(mob.scorePercent>=65?"#D97706":"#C62828")};">${mob.scorePercent}%</strong></p>
          <div class="${mob.scorePercent>=80?"rg-pill-green":(mob.scorePercent>=65?"rg-pill-warn":"rg-pill-red")}">${esc(mob.verdictEn)}<br/><span>${esc(mob.verdictHi)}</span></div>
          ${(mob.digitHighlightsEn || []).length ? `<ul class="rg-list" style="margin-bottom:6px;">${mob.digitHighlightsEn.map((h) => `<li>${esc(h)}</li>`).join("")}</ul>` : ""}
          <h4 style="margin-top:6px;">Suggested Lucky Mobile Numbers</h4>
          <table class="rg-tbl"><thead><tr><th>Sample Number</th><th>Total</th><th>Score</th></tr></thead><tbody>
            ${(mob.suggestedNumbers || []).map((sn) => `<tr><td><strong>${esc(sn.sampleNumber)}</strong></td><td>${sn.compoundSum}→#${sn.singleSum} (${esc(shortPlanet(sn.singleSum))})</td><td><strong style="color:#1B8A4E;">${sn.matchScore}%</strong></td></tr>`).join("")}
          </tbody></table>` : ""}
        </div>
      </div>

      ${(cNames.length || cMobs.length) ? `<div class="rg-grid2">
        ${cNames.length ? `<div class="rg-box"><h4>🎯 Your Custom Name Choices Ranked (Best → Lowest)</h4>
          <table class="rg-tbl"><thead><tr><th>Choice Name</th><th>Chaldean</th><th>Planet</th><th>Score / Verdict</th></tr></thead><tbody>
            ${cNames.map((cn, idx) => `<tr><td><strong>${idx===0?"🥇 ":""}${esc(cn.inputName)}</strong></td><td>${cn.chaldeanCompound}→#${cn.chaldeanSingle}</td><td>${esc(shortPlanet(cn.chaldeanSingle))}</td><td><strong style="color:${cn.compatibilityPercent>=80?"#1B8A4E":(cn.compatibilityPercent>=65?"#D97706":"#C62828")};">${cn.compatibilityPercent}%</strong>${cn.conflicts.length?`<br/><small style="color:#c62828;">${esc(cn.conflicts[0])}</small>`:""}</td></tr>`).join("")}
          </tbody></table></div>` : ""}
        ${cMobs.length ? `<div class="rg-box"><h4>🎯 Your Custom Mobile Choices Ranked (Best → Lowest)</h4>
          <table class="rg-tbl"><thead><tr><th>Choice Mobile</th><th>Total</th><th>Last 4</th><th>Score / Alerts</th></tr></thead><tbody>
            ${cMobs.map((cm, idx) => `<tr><td><strong>${idx===0?"🥇 ":""}${esc(cm.digitsOnly)}</strong></td><td>${cm.compoundTotal}→#${cm.reducedTotal} (${esc(shortPlanet(cm.reducedTotal))})</td><td>#${cm.lastFourSingle}</td><td><strong style="color:${cm.scorePercent>=80?"#1B8A4E":(cm.scorePercent>=65?"#D97706":"#C62828")};">${cm.scorePercent}%</strong>${cm.conflicts.length?`<br/><small style="color:#c62828;">${esc(cm.conflicts[0])}</small>`:""}</td></tr>`).join("")}
          </tbody></table></div>` : ""}
      </div>` : ""}

      <!-- BILINGUAL LIFE PATH REPORT -->
      ${lp ? `<div class="rg-box" style="border:1.8px solid #D97706;background:#FFFDF7;">
        <h4>🌟 Bilingual Life Path Report / लाइफ पाथ रिपोर्ट — ${esc(lp.titleEn)} | ${esc(lp.titleHi)}</h4>
        <p style="font-size:0.82rem;"><strong>Purpose:</strong> ${esc(lp.purposeSummaryEn)}<br/><span style="color:#5D3E2E;">${esc(lp.purposeSummaryHi)}</span></p>
        <p style="font-size:0.78rem;margin:5px 0;"><strong>Color:</strong> ${esc(lp.luckyColorEn)} · <strong>Day:</strong> ${esc(lp.luckyDayEn)} (${esc(lp.luckyDayHi)}) · <strong>Direction:</strong> ${esc(lp.directionEn)} · <strong>Metal/Tone:</strong> ${esc(lp.crystalMetalEn)}</p>
        <div class="rg-grid2" style="margin-top:6px;">
          <div>
            <strong>Core Strengths / प्रमुख शक्तियाँ</strong>
            <ul class="rg-list">${lp.strengthsEn.map((s, i) => `<li>${esc(s)}<br/><small style="color:#5D3E2E;">${esc(lp.strengthsHi[i] || "")}</small></li>`).join("")}</ul>
          </div>
          <div>
            <strong style="color:#C62828;">Growth Watchouts &amp; Life Path Lal Kitab Remedy</strong>
            <ul class="rg-list">${lp.watchoutsEn.map((w, i) => `<li>${esc(w)}<br/><small style="color:#5D3E2E;">${esc(lp.watchoutsHi[i] || "")}</small></li>`).join("")}</ul>
            <div class="rg-pill-green" style="margin-top:6px;"><strong>Lal Kitab Upay:</strong> ${esc(lp.lalKitabRemedyEn)}<br/><span>${esc(lp.lalKitabRemedyHi)}</span></div>
          </div>
        </div>
        <div class="rg-grid4" style="margin-top:8px;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));">
          ${lp.phases.map((ph) => `<div style="background:#fff;border:1.4px solid ${esc(ph.color)};border-radius:10px;padding:8px;font-size:0.76rem;">
            <strong style="color:${esc(ph.color)};">#${ph.num} · ${esc(ph.titleEn)}</strong><br/><small style="font-weight:700;color:#5D3E2E;">${esc(ph.titleHi)}</small>
            <p style="margin-top:4px;">${esc(ph.focusEn)}<br/><span style="color:#5D3E2E;">${esc(ph.focusHi)}</span></p>
          </div>`).join("")}
        </div>
      </div>` : ""}

      <!-- 10-YEAR MONTH-WISE PREDICTIONS (120 MONTHS) & LAL KITAB REMEDIES IN BILINGUAL -->
      ${fy.length ? `<div class="rg-box">
        <h4>📆 10-Year Numerology Prediction (Month-Wise · 120 Months) &amp; Lal Kitab Remedies / 10 वर्षीय माहवार भविष्यफल एवं लाल किताब उपाय</h4>
        <div style="font-size:0.76rem;color:#5D3E2E;margin-bottom:4px;">Tap any year to expand/collapse all 12 months. Printing automatically displays all expanded years.</div>
        ${svg10Yr}
        <div style="margin-top:8px;">${yrBlocksHtml}</div>
      </div>` : ""}

      <div class="rg-foot"><span>Astrolab△E Numerology Report · Lo Shu &amp; 10-Year Life Path</span><span>888healthcaresystems@gmail.com · GPay 9855892912</span></div>
    </div>`;
  }

  function renderLabelSheet24(entries) {
    injectReportStyles();
    const list = (entries || []).slice(0, 24);
    const cells = [];
    for (let i = 0; i < 24; i++) {
      const e = list[i];
      if (!e) {
        cells.push(`<div class="sticker-cell" style="opacity:0.4;align-items:center;justify-content:center;"><span>Empty Label #${i + 1}</span></div>`);
      } else {
        const srBadge = e.srNo || e.assignedSrNo || (e.baseSrNo ? `${e.baseSrNo}` : "") || e.id || "LBL";
        cells.push(`<div class="sticker-cell">
          <div style="display:flex;justify-content:space-between;align-items:center;gap:4px;">
            <span class="sticker-tag" style="font-size:0.74rem;padding:2px 7px;">Sr: ${esc(srBadge)}</span>
            <span style="font-size:0.65rem;font-weight:800;">${esc(e.durationDays || 14)}d · ${esc(e.priceLabel || "")}</span>
          </div>
          <div>
            <strong>${esc(e.personName)}</strong><br/>
            <span>📞 ${esc(e.phoneNumber || e.whatsappNumber || "")}</span><br/>
            <span>${esc(e.birthPlace || e.birthDetails || "")}</span>
          </div>
          <div style="font-size:0.62rem;color:#5D3E2E;border-top:1px dashed #A1887F;padding-top:3px;">Astrolab△E · ${esc(e.packageTitle || "")}</div>
        </div>`);
      }
    }
    return `<div class="rg-doc">
      ${reportHeader("A4 Courier / Remedy Label Sheet (24 Tan Stickers)", "3 × 8 Grid · Ready for Direct Printing", `${list.length} Selected Entries`, "Paper: A4 Portrait")}
      <div class="sticker-sheet">${cells.join("")}</div>
    </div>`;
  }

  // ================= ANDROID-PARITY KUNDLI (4-PART KP) & VASTU (16-ZONE / 32-ENTRY) PDF RENDERERS =================
  function ensureAndroidPdfStyles() {
    injectReportStyles();
    if (document.getElementById("rg-andr-styles")) return;
    const st = document.createElement("style");
    st.id = "rg-andr-styles";
    st.textContent = `
      .rg-tbl-wrap { width:100%; overflow-x:auto; }
      .rg-tbl { width:100%; border-collapse:collapse; font-size:0.74rem; }
      .rg-tbl th, .rg-tbl td { border:1px solid #D7CFC7; padding:5px 7px; text-align:left; vertical-align:top; }
      .rg-tbl th { background:#5C3522; color:#FFD54F; font-weight:800; }
      .rg-tbl tr.bad td { background:#FFEBEE; color:#8E0000; }
      .rg-tbl tr.good td { background:#E8F5E9; color:#1B5E20; }
      .rg-tbl tr.sel td { outline:2px solid #D97706; font-weight:800; }
      .rg-tag-red { display:inline-block; background:#C62828; color:#fff; font-size:0.65rem; font-weight:900; padding:2px 6px; border-radius:99px; }
      .rg-tag-green { display:inline-block; background:#1B8A4E; color:#fff; font-size:0.65rem; font-weight:900; padding:2px 6px; border-radius:99px; }
      .rg-tag-amber { display:inline-block; background:#D97706; color:#fff; font-size:0.65rem; font-weight:900; padding:2px 6px; border-radius:99px; }
      .rg-gate-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(130px,1fr)); gap:6px; }
      .rg-gate { border:1.2px solid #D7CFC7; border-radius:8px; padding:6px; font-size:0.7rem; background:#fff; }
      .rg-gate.ausp { border-color:#1B8A4E; background:#E8F5E9; }
      .rg-gate.mixed { border-color:#D97706; background:#FFF8E1; }
      .rg-gate.def { border-color:#C62828; background:#FFEBEE; }
      .rg-gate.picked { box-shadow:0 0 0 2.5px #D97706; font-weight:800; }
      .rg-sec-hdr { background:#26160E; color:#FFD54F; padding:6px 10px; border-radius:8px; font-size:0.82rem; font-weight:900; letter-spacing:0.02em; }
      .rg-prod-card { border:1.5px solid #5C3522; border-radius:10px; background:#FFFBF2; padding:10px; display:flex; flex-direction:column; gap:7px; }
      .rg-prod-item { border:1px solid #E0D2C3; border-radius:8px; background:#fff; padding:7px 9px; font-size:0.75rem; display:flex; justify-content:space-between; gap:8px; align-items:flex-start; }
      .rg-prod-item.strong { background:#FFEBEE; border-color:#C62828; }
      .rg-prod-item.fallback { background:#FFF8E1; border-color:#D97706; }
      .rg-prod-item.universal { background:#E8F5E9; border-color:#1B8A4E; }
      .rg-hg-card { border:1.5px solid #C62828; border-radius:10px; background:#FFF5F5; padding:10px; display:grid; grid-template-columns:150px 1fr; gap:10px; align-items:center; }
      @media (max-width:560px) { .rg-hg-card { grid-template-columns:1fr; } }
    `;
    document.head.appendChild(st);
  }

  const ZODIAC_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];
  const PLANET_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };

  function svgNorthIndianKundli(planets, size, lagnaSignIdx) {
    const sz = size || 210;
    const m = sz / 2;
    const byHouse = {};
    for (let h = 1; h <= 12; h++) byHouse[h] = [];
    (planets || []).forEach((p) => {
      const h = Number(p.house) || 1;
      const retro = p.retro ? "℞" : "";
      if (byHouse[h]) byHouse[h].push((PLANET_ABBR[p.planet] || String(p.planet || "").slice(0, 2)) + retro);
    });
    const hasLagna = typeof lagnaSignIdx === "number" && !isNaN(lagnaSignIdx);
    const coords = {
      1: [m, sz * 0.24], 2: [sz * 0.25, sz * 0.12], 3: [sz * 0.12, sz * 0.25],
      4: [sz * 0.26, m], 5: [sz * 0.12, sz * 0.75], 6: [sz * 0.25, sz * 0.88],
      7: [m, sz * 0.76], 8: [sz * 0.75, sz * 0.88], 9: [sz * 0.88, sz * 0.75],
      10: [sz * 0.74, m], 11: [sz * 0.88, sz * 0.25], 12: [sz * 0.75, sz * 0.12]
    };
    const labels = Object.keys(coords).map((hk) => {
      const hNum = Number(hk);
      const [x, y] = coords[hk];
      const occ = byHouse[hk].join(" ");
      const signNum = hasLagna ? (((lagnaSignIdx + hNum - 1) % 12) + 1) : "";
      const topLbl = hasLagna ? `${signNum} · H${hNum}` : `H${hNum}`;
      return `<text x="${x.toFixed(1)}" y="${(y - 4).toFixed(1)}" text-anchor="middle" font-size="8" font-weight="800" fill="#7D5A44">${topLbl}</text>` +
        (occ ? `<text x="${x.toFixed(1)}" y="${(y + 8).toFixed(1)}" text-anchor="middle" font-size="9" font-weight="900" fill="#8E0000">${esc(occ)}</text>` : "");
    }).join("");
    return `<svg width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg" style="background:#FFFDF8;border:2px solid #5C3522;border-radius:8px;">
      <line x1="0" y1="0" x2="${sz}" y2="${sz}" stroke="#8D6E63" stroke-width="1.4" />
      <line x1="${sz}" y1="0" x2="0" y2="${sz}" stroke="#8D6E63" stroke-width="1.4" />
      <polygon points="${m},0 ${sz},${m} ${m},${sz} 0,${m}" fill="none" stroke="#5C3522" stroke-width="1.8" />
      ${labels}
    </svg>`;
  }

  function svgWesternNatalWheel(planets, size) {
    const sz = size || 210;
    const cx = sz / 2, cy = sz / 2;
    const rOuter = sz * 0.45, rMid = sz * 0.34, rInner = sz * 0.18;
    const wedges = ZODIAC_SHORT.map((z, i) => {
      const a0 = (i * 30 - 90) * Math.PI / 180;
      const am = ((i * 30 + 15) - 90) * Math.PI / 180;
      const x1 = cx + Math.cos(a0) * rOuter, y1 = cy + Math.sin(a0) * rOuter;
      const x2 = cx + Math.cos(a0) * rMid, y2 = cy + Math.sin(a0) * rMid;
      const tx = cx + Math.cos(am) * ((rOuter + rMid) / 2), ty = cy + Math.sin(am) * ((rOuter + rMid) / 2);
      return `<line x1="${x1.toFixed(1)}" y1="${y1.toFixed(1)}" x2="${x2.toFixed(1)}" y2="${y2.toFixed(1)}" stroke="#C4BDB6" stroke-width="1"/>` +
        `<text x="${tx.toFixed(1)}" y="${(ty + 3).toFixed(1)}" text-anchor="middle" font-size="8.5" font-weight="800" fill="#5C3522">${z}</text>`;
    }).join("");
    const dots = (planets || []).map((p, idx) => {
      const lon = typeof p.tropLon === "number" ? p.tropLon : (((Number(p.signIdx ?? ((Number(p.house) || 1) - 1))) * 30) + (Number(p.degInSign) || 15));
      const a = (lon - 90) * Math.PI / 180;
      const rr = rMid - 11 - (idx % 3) * 9;
      const px = cx + Math.cos(a) * rr, py = cy + Math.sin(a) * rr;
      const col = p.isProblem ? "#C62828" : "#1B8A4E";
      return `<circle cx="${px.toFixed(1)}" cy="${py.toFixed(1)}" r="3.2" fill="${col}"/>` +
        `<text x="${px.toFixed(1)}" y="${(py - 5).toFixed(1)}" text-anchor="middle" font-size="7.5" font-weight="900" fill="${col}">${esc(PLANET_ABBR[p.planet] || String(p.planet || "").slice(0, 2))}${p.retro ? "℞" : ""}</text>`;
    }).join("");
    return `<svg width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg" style="background:#FFFDF8;border-radius:50%;">
      <circle cx="${cx}" cy="${cy}" r="${rOuter}" fill="#FAF4EA" stroke="#5C3522" stroke-width="1.8"/>
      <circle cx="${cx}" cy="${cy}" r="${rMid}" fill="#FFFFFF" stroke="#8D6E63" stroke-width="1.2"/>
      <circle cx="${cx}" cy="${cy}" r="${rInner}" fill="#FFF8E1" stroke="#D97706" stroke-width="1.2"/>
      ${wedges}${dots}
      <text x="${cx}" y="${cy + 3}" text-anchor="middle" font-size="7.5" font-weight="900" fill="#5C3522">TROPICAL</text>
    </svg>`;
  }

  function svgAshtakavargaBindus(bhavaItems, planets, realSav) {
    const vals = (Array.isArray(realSav) && realSav.length === 12)
      ? realSav.map((x) => ({ z: x.label, v: x.val }))
      : ZODIAC_SHORT.map((z, i) => {
          const b = (bhavaItems || []).find((x) => Number(x.house) === i + 1);
          const base = b ? Math.round(18 + (Number(b.score) || 50) * 0.2) : 28;
          const pBonus = (planets || []).filter((p) => Number(p.house) === i + 1 && !p.isProblem).length * 2;
          return { z, v: Math.max(18, Math.min(38, base + pBonus)) };
        });
    const total = vals.reduce((a, b) => a + b.v, 0);
    const w = 360, h = 115, bw = 24, gap = 5;
    const bars = vals.map((item, i) => {
      const bh = Math.round((item.v / 42) * 74);
      const x = 12 + i * (bw + gap);
      const y = 88 - bh;
      const col = item.v >= 28 ? "#1B8A4E" : "#C62828";
      return `<rect x="${x}" y="${y}" width="${bw}" height="${bh}" rx="3" fill="${col}" />` +
        `<text x="${x + bw / 2}" y="${y - 3}" text-anchor="middle" font-size="8" font-weight="800" fill="#2B1810">${item.v}</text>` +
        `<text x="${x + bw / 2}" y="102" text-anchor="middle" font-size="8" font-weight="700" fill="#5C3522">${item.z}</text>`;
    }).join("");
    return `<svg viewBox="0 0 ${w} ${h}" class="rg-svg" style="width:100%;max-width:440px;">
      <line x1="8" y1="${88 - Math.round((28 / 42) * 74)}" x2="${w - 8}" y2="${88 - Math.round((28 / 42) * 74)}" stroke="#D97706" stroke-dasharray="4 3" stroke-width="1"/>
      ${bars}
    </svg><div style="text-align:center;font-size:0.7rem;color:#7D5A44;">Total Bindus: <strong>${total}</strong> · Dashed line = 28 Bindu Average · Green (28+) = Strong · Red (&lt;28) = Support Needed</div>`;
  }

  function renderAndroidKundliPdfHtml(r, tickedIds) {
    ensureAndroidPdfStyles();
    const tickedSet = new Set(Array.isArray(tickedIds) ? tickedIds : []);
    const dt = r.createdAtMillis ? new Date(r.createdAtMillis).toLocaleString("en-IN") : new Date().toLocaleDateString("en-IN");
    const tickedProbs = (r.redProblems || []).filter((p) => tickedSet.has(p.id));
    const moonIdx = typeof r.moonSignIdx === "number" ? r.moonSignIdx : (((r.planets || []).find((p) => p.planet === "Moon") || {}).signIdx);
    const hasMoon = typeof moonIdx === "number" && Array.isArray(r.planets) && r.planets.length > 0;
    const moonPlanets = hasMoon ? r.planets.map((p) => ({ ...p, house: ((p.signIdx - moonIdx + 12) % 12) + 1 })) : [];
    const navSignIdx = (lon) => {
      const n = ((lon % 360) + 360) % 360;
      const s = Math.floor(n / 30);
      return ([0, 9, 6, 3][s % 4] + Math.floor((n % 30) / (30 / 9))) % 12;
    };
    const d9Planets = (Array.isArray(r.planets) && typeof r.lagnaSignIdx === "number")
      ? r.planets.map((p) => {
          const d9S = typeof p.sidLon === "number" ? navSignIdx(p.sidLon) : (p.signIdx || 0);
          return { ...p, signIdx: d9S, house: ((d9S - r.lagnaSignIdx + 12) % 12) + 1 };
        })
      : [];
    return `<div class="rg-doc">
      ${reportHeader("Astrolab△E — Kundli Report (Rashi Basis · Lahiri Default)", "Whole Sign Rashi Charts · D1 · Chandra · D9 · Ashtakavarga · 4-Part KP Sub-Lord", r.fullName, `${r.gender || ""} · DOB: ${r.dob} · ${r.time} · ${r.place}`)}
      <div class="notice" style="background:#FFF8E1;border:1.2px solid #D97706;padding:7px 10px;border-radius:8px;font-size:0.74rem;color:#4E342E;">
        <strong>Calculation Basis:</strong> Rashi Basis (Whole Sign) · Lahiri Ayanamsha &nbsp;|&nbsp; <strong>Birth Data Accuracy:</strong> ${esc(r.birthDateAccuracy || "Accurate")} · <strong>Promoter Ref:</strong> ${esc(r.promoterId || "SELF")} · <strong>Report ID:</strong> ${esc(r.id || "—")} · <strong>Saved:</strong> ${esc(dt)}${r.coordinatesLabel ? ` · <strong>Coords:</strong> ${esc(r.coordinatesLabel)}` : ""}${r.ayanamsaStr ? ` · <strong>Lahiri Ayanamsha:</strong> ${esc(r.ayanamsaStr)}` : ""}
      </div>
      <div class="rg-grid4">
        <div class="rg-kpi"><small>Rashi Lagna</small><strong style="font-size:0.9rem;">${esc(r.ascendant)}</strong></div>
        <div class="rg-kpi"><small>Moon Sign</small><strong style="font-size:0.9rem;">${esc(r.moonSign)}</strong></div>
        <div class="rg-kpi"><small>Red Problems</small><strong style="color:#C62828;">${r.redCount ?? (r.redProblems || []).length}</strong></div>
        <div class="rg-kpi"><small>Green Supports</small><strong style="color:#1B8A4E;">${r.greenCount ?? (r.greenSupports || []).length}</strong></div>
      </div>
      <div class="rg-box"><strong>Active Vimshottari Chain (Rashi · Lahiri):</strong> ${esc(r.dashaSummary || "")} · <strong>Varshaphal Year:</strong> ${esc(r.varshaphalYear || "")} · <strong>Muntha:</strong> ${esc(r.munthaSign || "")}</div>
      <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(190px,1fr));gap:9px;">
        <div class="rg-box" style="text-align:center;">
          <h4>Lagna Chart (D1 Rashi · Lahiri)</h4>
          ${svgNorthIndianKundli(r.planets, 190, r.lagnaSignIdx)}
        </div>
        ${hasMoon ? `<div class="rg-box" style="text-align:center;">
          <h4>Chandra Kundli (Moon Rashi)</h4>
          ${svgNorthIndianKundli(moonPlanets, 190, moonIdx)}
        </div>` : ""}
        <div class="rg-box" style="text-align:center;">
          <h4>Navamsha Chart (D9 Rashi)</h4>
          ${svgNorthIndianKundli(d9Planets, 190, r.lagnaSignIdx)}
        </div>
      </div>
      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>Western Natal Wheel (Tropical Reference)</h4>
          ${svgWesternNatalWheel(r.planets, 185)}
        </div>
        <div class="rg-box" style="text-align:center;">
          <h4>Red vs Green Cosmic Balance</h4>
          ${svgDualDonut(r.balancePct, "#1B8A4E", "Green", "#C62828", "Red", 142)}
        </div>
      </div>
      <div class="rg-box">
        <h4>4-Section Energy Bars (Rashi Basis · Lahiri)</h4>
        ${(r.sections || []).map((s) => barHtml(s.name, s.pct)).join("")}
      </div>
      <div class="rg-box">
        <h4>Sarvashtakavarga Bindus (12 Signs · Classical BPHS 337)</h4>
        ${svgAshtakavargaBindus(r.bhavaItems, r.planets, r.ashtakavarga)}
      </div>

      ${tickedProbs.length ? `<div class="rg-box" style="border:2px solid #C62828;background:#FFEBEE;">
        <h4 style="color:#B71C1C;">Selected Problems for Solution (${tickedProbs.length})</h4>
        <ul class="rg-list">${tickedProbs.map((p) => `<li><strong>${esc(p.title)}</strong> — ${esc(p.detail)}</li>`).join("")}</ul>
      </div>` : ""}

      <div class="rg-sec-hdr">PART 1 · ASCENDANT, 9 PLANETS &amp; 12 BHAVAS (RASHI · NAKSHATRA · PADA · KP SUB-LORD)</div>
      <div class="rg-tbl-wrap">
        <table class="rg-tbl">
          <thead><tr><th>Planet</th><th>House</th><th>Rashi &amp; Deg</th><th>Nakshatra (Pada)</th><th>Star / Sub-Lord</th><th>Score</th><th>Status</th></tr></thead>
          <tbody>
            ${(r.planets || []).map((p) => `<tr class="${p.isProblem ? "bad" : (p.score >= 68 ? "good" : "")}">
              <td><strong>${esc(p.planet)}${p.retro ? " ℞" : ""}</strong></td>
              <td>H${p.house} (${esc(p.houseDomain)})</td>
              <td>${esc(p.sign)} ${esc(p.dms || (p.degInSign + "°"))}</td>
              <td>${esc(p.nakshatra)} (P${p.pada})</td>
              <td>${esc(p.starLord)} / <strong>${esc(p.subLord)}</strong></td>
              <td><strong>${p.score}%</strong></td>
              <td>${p.isProblem ? `<span class="rg-tag-red">RED</span>` : `<span class="rg-tag-green">${esc(p.status)}</span>`}</td>
            </tr>`).join("")}
          </tbody>
        </table>
      </div>
      <div class="rg-box">
        <h4>12-Bhava Strength Graph</h4>
        <div class="rg-grid2">${(r.bhavaItems || []).map((b) => barHtml(`H${b.house} ${b.label} (${b.sign} · SL ${b.subLord})`, b.score, null, b.occupants)).join("")}</div>
      </div>

      <div class="rg-sec-hdr">PART 2 · VIMSHOTTARI DASHA (RASHI BASIS · LAHIRI · MAHADASHA → PRAN)</div>
      <div class="rg-grid3" style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:9px;">
        ${(r.dashaFindings || []).map((d) => `<div class="${d.isProblem ? "rg-pill-red" : "rg-pill-green"}">
          <strong>${esc(d.level)}: ${esc(d.lord)} (${d.score}%)</strong>${d.period ? `<br/><small><b>${esc(d.period)}</b></small>` : ""}<br/><span>${esc(d.detail)}</span>
        </div>`).join("")}
      </div>

      <div class="rg-sec-hdr">PART 3 · VARSHAPHAL (SOLAR RETURN ${esc(r.varshaphalYear || "")} · MUNTHA ${esc(r.munthaSign || "")})</div>
      <div class="rg-grid2">
        ${(r.varshaphalFindings || []).map((v) => `<div class="${v.isProblem ? "rg-pill-red" : "rg-pill-green"}">
          <strong>${esc(v.title)} (${v.score}%)</strong><br/><span>${esc(v.detail)}</span>
        </div>`).join("")}
      </div>

      <div class="rg-sec-hdr">PART 4 · CURRENT TRANSITS (GOCHAR FROM LAGNA)</div>
      <div class="rg-tbl-wrap">
        <table class="rg-tbl">
          <thead><tr><th>Transit</th><th>From Lagna</th><th>Score</th><th>Observation</th></tr></thead>
          <tbody>
            ${(r.transitFindings || []).map((t) => `<tr class="${t.isProblem ? "bad" : "good"}">
              <td><strong>${esc(t.planet)}</strong></td><td>${esc(t.fromLagna)}</td><td><strong>${t.score}%</strong></td><td>${esc(t.detail)}</td>
            </tr>`).join("")}
          </tbody>
        </table>
      </div>

      <div class="rg-grid2">
        <div class="rg-box">
          <h4 style="color:#C62828;">All Red Problems Identified (${(r.redProblems || []).length})</h4>
          ${(r.redProblems || []).map((p) => `<div class="rg-pill-red"><strong>${tickedSet.has(p.id) ? "☑ " : ""}${esc(p.title)}</strong><br/>${esc(p.detail)}<br/><em>Remedy: ${esc(p.remedy)}</em></div>`).join("")}
        </div>
        <div class="rg-box">
          <h4 style="color:#1B8A4E;">Green Supportive Areas &amp; Remedies</h4>
          ${(r.greenSupports || []).map((s) => `<div class="rg-pill-green"><strong>${esc(s.title)}</strong><br/>${esc(s.detail)}</div>`).join("")}
          <h4 style="margin-top:8px;">Vedic / Lal Kitab Daily Remedies</h4>
          <ol class="rg-list">${(r.remedies || []).map((x) => `<li>${esc(x)}</li>`).join("")}</ol>
        </div>
      </div>
      <div class="rg-foot"><span>Astrolab△E · Android-Parity KP Kundli PDF</span><span>888healthcaresystems@gmail.com · GPay 9855892912</span></div>
    </div>`;
  }

  function svgHeavyGoodsShiftCompass(finding) {
    const f = finding || {};
    const curDeg = ((Number(f.degree) || 0) % 360 + 360) % 360;
    const sz = 144, cx = 72, cy = 72, r = 56;
    const toXY = (deg, rad) => {
      const a = ((deg - 90) * Math.PI) / 180;
      return [cx + Math.cos(a) * rad, cy + Math.sin(a) * rad];
    };
    const [sx1, sy1] = toXY(202.5, r);
    const [sx2, sy2] = toXY(247.5, r);
    const [dotX, dotY] = toXY(curDeg, r * 0.72);
    const [tgtX, tgtY] = toXY(225, r * 0.72);
    const colorName = (global.AstrolabeData && typeof global.AstrolabeData.vastuColorForZone === "function")
      ? global.AstrolabeData.vastuColorForZone(f.zoneCode || "N")
      : "White";
    return `<div class="rg-hg-card">
      <svg width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg" style="background:#fff;border:1.5px solid #D7CFC7;border-radius:99px;margin:auto;">
        <circle cx="${cx}" cy="${cy}" r="${r}" fill="#FAF7F2" stroke="#5C3522" stroke-width="1.8" />
        <path d="M ${cx} ${cy} L ${sx1.toFixed(1)} ${sy1.toFixed(1)} A ${r} ${r} 0 0 1 ${sx2.toFixed(1)} ${sy2.toFixed(1)} Z" fill="#1B8A4E33" stroke="#1B8A4E" stroke-width="1.5" />
        <line x1="${cx}" y1="${cy - r}" x2="${cx}" y2="${cy + r}" stroke="#E0D6CC" stroke-width="1" />
        <line x1="${cx - r}" y1="${cy}" x2="${cx + r}" y2="${cy}" stroke="#E0D6CC" stroke-width="1" />
        <text x="${cx}" y="12" text-anchor="middle" font-size="9" font-weight="900" fill="#2B1810">N</text>
        <text x="${cx + r + 8}" y="${cy + 3}" text-anchor="middle" font-size="9" font-weight="900" fill="#2B1810">E</text>
        <text x="${cx}" y="${sz - 5}" text-anchor="middle" font-size="9" font-weight="900" fill="#2B1810">S</text>
        <text x="8" y="${cy + 3}" text-anchor="middle" font-size="9" font-weight="900" fill="#2B1810">W</text>
        <text x="${tgtX.toFixed(1)}" y="${(tgtY + 12).toFixed(1)}" text-anchor="middle" font-size="8" font-weight="900" fill="#1B8A4E">SW 225°</text>
        <line x1="${dotX.toFixed(1)}" y1="${dotY.toFixed(1)}" x2="${tgtX.toFixed(1)}" y2="${tgtY.toFixed(1)}" stroke="#1B8A4E" stroke-width="2.4" stroke-dasharray="4 3" />
        <circle cx="${dotX.toFixed(1)}" cy="${dotY.toFixed(1)}" r="6" fill="#C62828" stroke="#fff" stroke-width="1.5" />
        <circle cx="${tgtX.toFixed(1)}" cy="${tgtY.toFixed(1)}" r="6" fill="#1B8A4E" stroke="#fff" stroke-width="1.5" />
      </svg>
      <div style="font-size:0.78rem;line-height:1.45;">
        <div style="font-weight:900;color:#C62828;font-size:0.84rem;">🧭 Heavy Goods Shifting Guide · भारी सामान शिफ्टिंग गाइड</div>
        <div style="margin-top:3px;"><strong>Current:</strong> ${esc(f.itemLabel || "Heavy Goods")} at <strong>${Math.round(curDeg)}° (${esc(f.zoneCode || "—")})</strong> <span style="color:#C62828;font-weight:800;">● Red</span> → <strong>Target:</strong> <strong>SW (202.5°–247.5°, Ideal 225°)</strong> <span style="color:#1B8A4E;font-weight:800;">● Green</span></div>
        <div style="margin-top:4px;color:#4E342E;"><strong>Hindi:</strong> भारी सामान को <strong>दक्षिण-पश्चिम (SW · 225°)</strong> में स्थानांतरित करें ताकि स्थिरता और पृथ्वी तत्व मजबूत हो।</div>
        <div style="margin-top:5px;padding:5px 7px;border-radius:7px;background:#FFF8E1;border:1px solid #D97706;font-size:0.74rem;color:#78350F;"><strong>If shifting is not possible (fallback):</strong> Install <strong>2 pcs of ${esc(colorName)} 9 Triangle Plate (3×3 in)</strong> beneath/beside the heavy goods in ${esc(f.zoneCode || "")}.</div>
      </div>
    </div>`;
  }

  function svgPanchtatvaBars(bars) {
    const list = Array.isArray(bars) ? bars : [];
    if (!list.length) return `<div style="font-size:0.76rem;color:#7D5A44;">No Panchtatva element data recorded.</div>`;
    return `<div style="display:flex;flex-direction:column;gap:6px;">${list.map((b) => barHtml(b.label, b.scorePercent, b.color, b.subtitle)).join("")}</div>`;
  }

  function _activeAndroidCatalogue(catalogue) {
    if (Array.isArray(catalogue) && catalogue.length && catalogue[0] && catalogue[0].categoryId) return catalogue;
    const D = global.AstrolabeData;
    if (D && typeof D.ensureWebState === "function") {
      const st = D.ensureWebState();
      if (Array.isArray(st.vastuProductsCatalogue) && st.vastuProductsCatalogue.length) return st.vastuProductsCatalogue;
    }
    if (D && typeof D.buildDefaultAndroidVastuCatalogue === "function") return D.buildDefaultAndroidVastuCatalogue();
    return Array.isArray(catalogue) ? catalogue : [];
  }

  function _lookupCatalogueItem(catalogue, product) {
    if (!product || !Array.isArray(catalogue) || !catalogue.length) return null;
    const D = global.AstrolabeData;
    if (D && typeof D.lookupVastuCatalogueItem === "function" && catalogue[0] && catalogue[0].categoryId) {
      return D.lookupVastuCatalogueItem(product, catalogue);
    }
    const catId = String(product.categoryId || "");
    const vl = String(product.varietyLabel || "").trim().toLowerCase();
    const exact = catalogue.find((c) => c && c.categoryId === catId && String(c.varietyLabel || "").trim().toLowerCase() === vl);
    if (exact && Number(exact.priceInr) > 0) return exact;
    if (catId === "swastik_non_frame") {
      const framed = catalogue.find((c) => c && c.categoryId === "swastik_framed" && String(c.varietyLabel || "").trim().toLowerCase() === vl);
      if (framed && Number(framed.priceInr) > 0) return framed;
    }
    return exact || null;
  }

  function renderFindingProductsStripHtml(finding, allRequiredProducts, catalogue) {
    if (!finding || !finding.isProblem) return "";
    const cat = _activeAndroidCatalogue(catalogue);
    let list = Array.isArray(finding.recommendedProducts) ? finding.recommendedProducts : [];
    if (!list.length && Array.isArray(allRequiredProducts)) {
      list = allRequiredProducts.filter((p) => p && !p.isUniversal && (p.findingId === finding.id || String(p.id || "").endsWith(`_${finding.id}`)));
    }
    if (!list.length) return "";
    return `<div style="margin-top:6px;padding:6px 8px;border-radius:8px;background:#FFFBF0;border:1px solid #D97706;">
      <div style="font-size:0.68rem;font-weight:900;color:#78350F;text-transform:uppercase;margin-bottom:4px;">🛒 Suggested Catalogue Items for This Defect (${list.length})</div>
      <div style="display:flex;flex-direction:column;gap:4px;">
        ${list.map((p) => {
          const hit = _lookupCatalogueItem(cat, p);
          const qty = Number(p.quantity) || 1;
          const unitPrice = hit && Number(hit.priceInr) > 0 ? Number(hit.priceInr) : 0;
          const stockQty = hit ? Math.max(0, Math.round(Number(hit.quantity) || 0)) : 0;
          const lineTotal = unitPrice ? unitPrice * qty : 0;
          const img = hit && hit.imagePath ? `<img src="${esc(hit.imagePath)}" alt="${esc(p.productName)}" style="width:30px;height:30px;object-fit:cover;border-radius:5px;border:1px solid #D7CFC7;flex-shrink:0;" />` : "";
          const badge = p.isStrongNegativity
            ? `<span class="rg-tag-red" style="font-size:0.58rem;">STRONG · HELIX</span>`
            : (p.isFallbackIfCantShift ? `<span class="rg-tag-amber" style="font-size:0.58rem;">IF CAN'T SHIFT</span>` : "");
          return `<div style="display:flex;align-items:center;justify-content:space-between;gap:6px;font-size:0.71rem;background:${p.isStrongNegativity?"#FFEBEE":(p.isFallbackIfCantShift?"#FFF8E1":"#fff")};border:1px solid ${p.isStrongNegativity?"#EF9A9A":"#E6D5B8"};border-radius:6px;padding:4px 6px;">
            <div style="display:flex;align-items:center;gap:6px;min-width:0;flex:1;">
              ${img}
              <div style="min-width:0;">
                <strong>${esc(p.productName)}</strong> · <span style="color:#5C3522;font-weight:800;">${esc(p.varietyLabel)}</span> ${badge}
                ${p.optionNote ? `<div style="font-size:0.65rem;color:#880E4F;">${esc(p.optionNote)}</div>` : ""}
              </div>
            </div>
            <div style="text-align:right;white-space:nowrap;">
              <strong style="color:#1B5E20;">× ${qty} pc${qty > 1 ? "s" : ""}</strong>
              ${unitPrice ? `<div style="font-size:0.66rem;color:#1B8A4E;font-weight:800;">₹${unitPrice} ea · ₹${lineTotal.toLocaleString("en-IN")}</div>` : ""}
              ${hit ? `<div style="font-size:0.62rem;color:${stockQty >= qty ? "#1B8A4E" : "#D97706"};font-weight:700;">Stock: ${stockQty}</div>` : ""}
            </div>
          </div>`;
        }).join("")}
      </div>
    </div>`;
  }

  function renderRequiredVastuProductsCardHtml(productsDetailed, catalogue, legacyStrings) {
    const list = Array.isArray(productsDetailed) ? productsDetailed : [];
    if (!list.length) {
      const fb = Array.isArray(legacyStrings) ? legacyStrings : [];
      return `<div class="rg-prod-card"><strong style="font-size:0.84rem;color:#5C3522;">🛒 Required Vastu Products List (${fb.length})</strong><ul class="rg-list">${fb.map((x) => `<li><strong>${esc(x)}</strong></li>`).join("")}</ul></div>`;
    }
    const cat = _activeAndroidCatalogue(catalogue);
    const defectProds = list.filter((p) => !p.isUniversal);
    const univProds = list.filter((p) => p.isUniversal);
    const totalUnits = list.reduce((s, p) => s + (Number(p.quantity) || 1), 0);
    let estTotal = 0;
    const renderRow = (p) => {
      const hit = _lookupCatalogueItem(cat, p);
      const qty = Number(p.quantity) || 1;
      const unitPrice = hit && Number(hit.priceInr) > 0 ? Number(hit.priceInr) : 0;
      const stockQty = hit ? Math.max(0, Math.round(Number(hit.quantity) || 0)) : 0;
      const lineTotal = unitPrice ? unitPrice * qty : 0;
      if (lineTotal) estTotal += lineTotal;
      const cls = p.isUniversal ? "universal" : (p.isStrongNegativity ? "strong" : (p.isFallbackIfCantShift ? "fallback" : ""));
      const tag = p.isStrongNegativity
        ? `<span class="rg-tag-red">STRONG NEGATIVITY</span>`
        : (p.isFallbackIfCantShift ? `<span class="rg-tag-amber">FALLBACK ONLY</span>` : (p.isUniversal ? `<span class="rg-tag-green">UNIVERSAL</span>` : ""));
      const thumb = hit && hit.imagePath
        ? `<img src="${esc(hit.imagePath)}" alt="${esc(p.productName)}" style="width:42px;height:42px;object-fit:cover;border-radius:7px;border:1px solid #D7CFC7;flex-shrink:0;" />`
        : "";
      return `<div class="rg-prod-item ${cls}">
        <div style="display:flex;gap:8px;align-items:flex-start;min-width:0;flex:1;">
          ${thumb}
          <div style="min-width:0;flex:1;">
            <div><strong>${esc(p.productName)}</strong> · <span style="color:#5C3522;font-weight:800;">${esc(p.varietyLabel)}</span> ${tag}</div>
            ${hit && hit.specification ? `<div style="font-size:0.67rem;color:#6D4C41;">Spec: ${esc(hit.specification)}</div>` : ""}
            <div style="font-size:0.71rem;color:#4E342E;margin-top:2px;">Zone/Gate: <strong>${esc(p.directionCode)}</strong> · ${esc(p.reasonEn || "")}</div>
            ${p.reasonHi ? `<div style="font-size:0.69rem;color:#78350F;margin-top:1px;">${esc(p.reasonHi)}</div>` : ""}
            ${p.optionNote ? `<div style="font-size:0.69rem;color:#880E4F;font-weight:700;margin-top:2px;">★ ${esc(p.optionNote)}</div>` : ""}
          </div>
        </div>
        <div style="text-align:right;white-space:nowrap;">
          <span style="display:inline-block;background:#5C3522;color:#FFD54F;font-weight:900;font-size:0.72rem;padding:2px 8px;border-radius:99px;">× ${qty} pc${qty > 1 ? "s" : ""}</span>
          ${unitPrice ? `<div style="font-size:0.7rem;color:#4E342E;margin-top:2px;">₹${unitPrice} / pc</div><div style="font-size:0.74rem;font-weight:900;color:#1B8A4E;">₹${lineTotal.toLocaleString("en-IN")}</div>` : ""}
          ${hit ? `<div style="font-size:0.65rem;font-weight:800;color:${stockQty >= qty ? "#1B8A4E" : "#D97706"};margin-top:2px;">Stock: ${stockQty}</div>` : ""}
        </div>
      </div>`;
    };
    return `<div class="rg-prod-card">
      <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;border-bottom:1px solid #E0D2C3;padding-bottom:6px;">
        <div><strong style="font-size:0.86rem;color:#5C3522;">🛒 Required Vastu Items List / आवश्यक वास्तु सामग्री सूची</strong><br/><small style="color:#7D5A44;">Auto-matched from your 16-zone &amp; 32-entry audit &amp; Master DB Vastu Catalogue (13 Categories · 59 SKUs)</small></div>
        <span style="background:#1B8A4E;color:#fff;font-size:0.72rem;font-weight:900;padding:3px 9px;border-radius:99px;">${totalUnits} Total Units${estTotal > 0 ? ` · Est. ₹${estTotal.toLocaleString("en-IN")}` : ""}</span>
      </div>
      ${defectProds.length ? `<div style="font-size:0.72rem;font-weight:900;color:#C62828;text-transform:uppercase;">Remedy Items for Audited Defects (${defectProds.length})</div>${defectProds.map(renderRow).join("")}` : `<div style="font-size:0.75rem;color:#1B5E20;font-weight:800;">✓ No extra defect items required! Only the 4 auspicious gate Swastiks below are recommended.</div>`}
      ${univProds.length ? `<div style="font-size:0.72rem;font-weight:900;color:#1B8A4E;text-transform:uppercase;margin-top:3px;">Recommended for Everyone: 4 Auspicious Gate Swastiks (${univProds.length})</div>${univProds.map(renderRow).join("")}` : ""}
      ${estTotal > 0
        ? `<div style="display:flex;justify-content:space-between;align-items:center;border-top:1.5px solid #D97706;padding-top:6px;font-size:0.82rem;"><strong>Estimated Catalogue Total (Master DB Prices)</strong><strong style="color:#1B8A4E;font-size:0.95rem;">₹${estTotal.toLocaleString("en-IN")}</strong></div>`
        : `<div style="font-size:0.71rem;color:#5C3522;background:#FAF3E0;padding:6px 8px;border-radius:7px;border:1px solid #E6D5B8;"><strong>Tip:</strong> Prices &amp; stock auto-populate once set in <strong>Master DB → Vastu Products Catalogue (13 Categories)</strong>. Water/North zones (N, NNE, NNW, NE) always use <strong>White</strong> plates (never Blue) and <strong>Aluminium</strong> strips/wire/helix.</div>`}
    </div>`;
  }

  function renderVastuFavorableReportHtml(r) {
    ensureAndroidPdfStyles();
    const findings = r.findings || [];
    const D = global.AstrolabeData;
    return `<div class="rg-doc">
      ${reportHeader("Vastu Favorable Compass Directions & Degree Guide", "शुभ दिशाएँ एवं कम्पास डिग्री गाइड · Bilingual Reference for Every Audited Item", r.fullName || "Client", `Total Items: ${findings.length} · City: ${r.city || "—"} · Promoter: ${r.promoterId || "SELF"}`)}
      <div class="rg-tbl-wrap">
        <table class="rg-tbl">
          <thead><tr><th>Item (EN / HI)</th><th>Current</th><th>Favorable Compass Directions &amp; Degree Ranges (EN / HI)</th></tr></thead>
          <tbody>
            ${findings.map((f) => {
              const opts = (f.favorableOptions && f.favorableOptions.length)
                ? f.favorableOptions
                : (D && typeof D.favorableOptionsForVastuType === "function" ? D.favorableOptionsForVastuType(f.typeId) : []);
              return `<tr class="${f.isProblem ? "bad" : "good"}">
                <td><strong>${esc(f.itemLabel)}</strong><br/><small>${esc(f.titleHi || "")}</small></td>
                <td><strong>${Math.round(Number(f.degree) || 0)}°</strong><br/><small>${esc(f.zoneCode)}${f.gateCode ? ` · ${esc(f.gateCode)}` : ""}</small></td>
                <td>
                  ${f.typeId === "STAIRS" ? `<div style="margin-bottom:4px;font-weight:800;color:#1B5E20;">★ Turn / मोड़: Clockwise (दक्षिणावर्त) ascending is auspicious / शुभ है।</div>` : ""}
                  ${opts.map((o, i) => `<div style="margin-bottom:4px;"><strong>${i + 1}. ${esc(o.labelEn)} / ${esc(o.labelHi)}</strong> <span style="background:#5C3522;color:#FFD54F;padding:1px 5px;border-radius:4px;font-size:0.68rem;">${esc(o.degreeRangeText)}</span><br/><small>${esc(o.reasonEn)}<br/>${esc(o.reasonHi)}</small></div>`).join("")}
                </td>
              </tr>`;
            }).join("")}
          </tbody>
        </table>
      </div>
      <div class="rg-foot"><span>Astrolab△E · Vastu Favorable Directions Guide</span><span>888healthcaresystems@gmail.com · GPay 9855892912</span></div>
    </div>`;
  }

  function renderAndroidVastuPdfHtml(r, tickedIds) {
    ensureAndroidPdfStyles();
    const tickedSet = new Set(Array.isArray(tickedIds) ? tickedIds : []);
    const dt = r.createdAtMillis ? new Date(r.createdAtMillis).toLocaleString("en-IN") : new Date().toLocaleDateString("en-IN");
    const addr = [r.houseNo, r.floor, r.roadColony, r.city, r.state, r.country].filter(Boolean).join(", ");
    const findings = r.findings || [];
    const heavyDefects = Array.isArray(r.heavyGoodsDefects) && r.heavyGoodsDefects.length
      ? r.heavyGoodsDefects
      : findings.filter((f) => f.isProblem && f.typeId === "HEAVY_GOODS");
    const radarPts = Array.isArray(r.radar) && r.radar.length
      ? r.radar.map((p) => ({ label: p.dir || p.label || "", val: p.score != null ? p.score : (p.val || 0) }))
      : [];
    const D = global.AstrolabeData;
    const isNonGround = Boolean(r.isNonGroundFloor || (D && typeof D.isVastuNonGroundFloor === "function" && D.isVastuNonGroundFloor(r.floor)));
    const statusBadge = (f) => {
      if (f.gateStatus === "MIXED") return `<span class="rg-tag-amber">${esc(f.statusTag || "MIXED GATE")}</span>`;
      return f.isProblem ? `<span class="rg-tag-red">${esc(f.statusTag)}</span>` : `<span class="rg-tag-green">${esc(f.statusTag)}</span>`;
    };
    const gateCls = (g) => {
      const st = g.status || (g.auspicious ? "AUSPICIOUS" : "INAUSPICIOUS");
      return st === "AUSPICIOUS" ? "ausp" : (st === "MIXED" ? "mixed" : "def");
    };
    const gateLabel = (g) => {
      const st = g.status || (g.auspicious ? "AUSPICIOUS" : "INAUSPICIOUS");
      return st === "AUSPICIOUS" ? "✅ Auspicious / शुभ" : (st === "MIXED" ? "⚖ Mixed / मिश्रित" : "⚠ Inauspicious / अशुभ");
    };
    return `<div class="rg-doc">
      ${reportHeader("Vastu Treatment Audit Report — 16 Zones & 32 Entries", "Android-Parity Report · Vedic + MahaVastu + Feng Shui Remedies (Zero Demolition)", r.fullName, `${addr || r.city} · Phone: ${r.contactNumber || "—"}`)}
      <div class="notice" style="background:#FFF8E1;border:1.2px solid #D97706;padding:7px 10px;border-radius:8px;font-size:0.74rem;color:#4E342E;">
        <strong>Report ID:</strong> ${esc(r.id || "—")} · <strong>Promoter Ref:</strong> ${esc(r.promoterId || "SELF")} · <strong>Primary Entry:</strong> ${esc(r.entryDegree)}° (${esc(r.entryDir)} · Gate ${esc(r.entryCode)}) · <strong>Items Audited:</strong> ${findings.length} · <strong>Saved:</strong> ${esc(dt)}
      </div>
      ${isNonGround ? `<div style="background:#E3F2FD;border:1.2px solid #1565C0;padding:7px 10px;border-radius:8px;font-size:0.74rem;color:#0D47A1;"><strong>Multi-Floor Property Note (${esc(r.floor)}):</strong> For non-ground floors, measure Underground/Overhead Water Tank, Submersible/Borewell, Septic Tank &amp; Generator/Transformer relative to the building's Ground Floor Brahmasthan (center).<br/><small>गैर-भूतल प्रॉपर्टी हेतु भूमिगत/ओवरहेड पानी की टंकी, बोरवेल, सेप्टिक टैंक और जनरेटर की दिशा भूतल के ब्रह्मस्थान से नापें।</small></div>` : ""}
      <div class="rg-grid4">
        <div class="rg-kpi"><small>Harmony Score</small><strong style="color:${r.harmonyPct >= 60 ? "#1B8A4E" : "#C62828"};">${r.harmonyPct}%</strong></div>
        <div class="rg-kpi"><small>Red / Mixed Issues</small><strong style="color:#C62828;">${r.redCount}</strong></div>
        <div class="rg-kpi"><small>Green Balanced</small><strong style="color:#1B8A4E;">${r.greenCount}</strong></div>
        <div class="rg-kpi"><small>Primary Gate</small><strong>${esc(r.entryCode)}</strong></div>
      </div>

      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>Balanced vs Defects Donut</h4>
          ${svgDualDonut(r.harmonyPct, "#1B8A4E", "Balanced", "#C62828", "Defects", 142)}
        </div>
        <div class="rg-box" style="text-align:center;">
          <h4>8-Direction Energy Radar</h4>
          ${radarPts.length ? svgRadar(radarPts, "#5C3522", 185) : `<small>No radar data</small>`}
        </div>
      </div>

      <div class="rg-box">
        <h4>Panchtatva (5 Elements) Balance Bars · पंचतत्व संतुलन</h4>
        ${svgPanchtatvaBars(r.panchtatvaBars)}
      </div>

      ${heavyDefects.map((hf) => svgHeavyGoodsShiftCompass(hf)).join("")}

      ${renderRequiredVastuProductsCardHtml(r.requiredProductsDetailed, null, r.requiredProducts)}

      <div class="rg-sec-hdr">PART 1 · ITEM-BY-ITEM MANUAL DEGREE AUDIT (${findings.length} ITEMS CHECKED)</div>
      <div class="rg-tbl-wrap">
        <table class="rg-tbl">
          <thead><tr><th>Item</th><th>Deg &amp; Accuracy</th><th>Zone / Element</th><th>Status</th><th>Vedic · MahaVastu · Feng Shui Remedies</th></tr></thead>
          <tbody>
            ${findings.map((f) => `<tr class="${f.isProblem ? "bad" : "good"} ${tickedSet.has(f.id) ? "sel" : ""}">
              <td><strong>${tickedSet.has(f.id) ? "☑ " : ""}${esc(f.itemLabel)}</strong><br/><small>${esc(f.titleHi || "")}${f.stairsDirection ? ` · <strong>${esc(f.stairsDirection)}</strong>` : ""}${f.isStrongNegativity ? ` <span class="rg-tag-red" style="font-size:0.6rem;">HELIX</span>` : ""}</small></td>
              <td><strong>${esc(f.degree)}°</strong><br/>${f.accuracyLabel ? `<span class="${f.accuracyIsGreen !== false ? "rg-tag-green" : "rg-tag-red"}" style="font-size:0.58rem;">${esc(f.accuracyLabel)}</span>` : ""}</td>
              <td><strong>${esc(f.zoneCode)}</strong> (${esc(f.zoneName)})<br/><small>${esc(f.element)} · ${esc(f.deity)}${f.gateCode ? `<br/>Gate <strong>${esc(f.gateCode)}</strong> (${esc(f.gateDeity || "")}${f.gateStatus ? ` · ${esc(f.gateStatus)}` : ""})` : ""}</small></td>
              <td>${statusBadge(f)}</td>
              <td><strong>Vedic:</strong> ${esc(f.vedicFull || f.vedic)}<br/><strong>MahaVastu:</strong> ${esc(f.maha)}<br/><strong>Remedy (Vedic):</strong> ${esc(f.remedyVedic || f.vedic)}<br/><strong>Remedy (MahaVastu):</strong> ${esc(f.remedyMahaVastu || f.maha)}<br/><strong>Remedy (Feng Shui):</strong> ${esc(f.remedyFengShui || f.fengShui)}${renderFindingProductsStripHtml(f, r.requiredProductsDetailed)}</td>
            </tr>`).join("")}
          </tbody>
        </table>
      </div>

      <div class="rg-sec-hdr">PART 2 · 16-DIRECTION ZONE STATUS TABLE</div>
      <div class="rg-tbl-wrap">
        <table class="rg-tbl">
          <thead><tr><th>Zone</th><th>Degrees</th><th>Element</th><th>Colors</th><th>Focus</th><th>Status &amp; Items</th></tr></thead>
          <tbody>
            ${(r.zones16 || []).map((z) => `<tr class="${z.status === "Defect" ? "bad" : (z.status === "Balanced" ? "good" : "")}">
              <td><strong>${esc(z.code)}</strong><br/><small>${esc(z.nameEn || z.name || "")}</small></td>
              <td>${esc(z.degrees || `${z.deg}°`)}</td>
              <td>${esc(z.element)}</td>
              <td><small>${esc(z.colorsEn || "—")}</small></td>
              <td>${esc(z.focus)}</td>
              <td><strong>${esc(z.status)}</strong>${z.issues.length ? ` · Defects: ${esc(z.issues.join(", "))}` : ""}${z.balanced.length ? ` · OK: ${esc(z.balanced.join(", "))}` : ""}</td>
            </tr>`).join("")}
          </tbody>
        </table>
      </div>

      <div class="rg-sec-hdr">PART 3 · 32-ENTRY GATE STATUS (ALL AUDITED GATES HIGHLIGHTED)</div>
      <div style="display:flex;gap:6px;flex-wrap:wrap;font-size:0.72rem;font-weight:800;">
        <span class="rg-tag-green">9 Auspicious / शुभ</span>
        <span class="rg-tag-amber">5 Mixed / मिश्रित</span>
        <span class="rg-tag-red">18 Inauspicious / अशुभ</span>
      </div>
      <div class="rg-gate-grid">
        ${(r.gates32 || []).map((g) => `<div class="rg-gate ${gateCls(g)} ${g.isSelected ? "picked" : ""}">
          <strong>${esc(g.code)} · ${esc(g.deityEn || g.deity)}</strong> ${g.isSelected ? "◀ AUDITED" : ""}<br/>
          <small style="color:#4E342E;">${esc(g.degreeRange || "")}</small><br/>
          <span>${gateLabel(g)}</span><br/>
          <small>${esc(g.consequenceEn || g.effect)}</small>
        </div>`).join("")}
      </div>

      <div class="rg-sec-hdr">PART 4 · FAVORABLE COMPASS DIRECTIONS &amp; DEGREE GUIDE (ALL ${findings.length} AUDITED ITEMS)</div>
      <div class="rg-box">
        ${findings.map((f) => {
          const opts = (f.favorableOptions && f.favorableOptions.length)
            ? f.favorableOptions
            : (D && typeof D.favorableOptionsForVastuType === "function" ? D.favorableOptionsForVastuType(f.typeId) : []);
          return `<div style="padding:5px 0;border-bottom:1px dashed #D7CFC7;font-size:0.75rem;">
            <strong>${esc(f.itemLabel)}</strong> (${esc(f.titleHi || "")} · Current: <strong>${esc(f.zoneCode)} ${Math.round(Number(f.degree) || 0)}°</strong>)${f.typeId === "STAIRS" ? ` · <span style="color:#1B8A4E;font-weight:800;">Turn: Clockwise (दक्षिणावर्त) ascending</span>` : ""}
            <ul class="rg-list" style="margin-top:2px;">${opts.map((o) => `<li><strong>${esc(o.labelEn)} / ${esc(o.labelHi)}</strong> [${esc(o.degreeRangeText)}] — ${esc(o.reasonEn)}</li>`).join("")}</ul>
          </div>`;
        }).join("")}
      </div>

      <div class="rg-foot"><span>Astrolab△E · Android-Parity Vastu Treatment PDF</span><span>Zero-Demolition Remedies · GPay 9855892912</span></div>
    </div>`;
  }

  global.AstrolabeReports = {
    renderKundliHtml,
    renderVastuHtml,
    renderPalmistryHtml,
    renderNumerologyHtml,
    renderLabelSheet24,
    renderAndroidKundliPdfHtml,
    renderAndroidVastuPdfHtml,
    svgHeavyGoodsShiftCompass,
    svgPanchtatvaBars,
    renderRequiredVastuProductsCardHtml,
    renderFindingProductsStripHtml,
    renderVastuFavorableReportHtml,
    svgDonut,
    svgRadar
  };
})(typeof window !== "undefined" ? window : globalThis);
