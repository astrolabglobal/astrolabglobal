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
      <svg width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg">
        <circle cx="${sz / 2}" cy="${sz / 2}" r="${r}" fill="none" stroke="#EFE8E0" stroke-width="14" />
        <circle cx="${sz / 2}" cy="${sz / 2}" r="${r}" fill="none" stroke="${esc(color)}" stroke-width="14"
          stroke-dasharray="${dash.toFixed(1)} ${c.toFixed(1)}" stroke-linecap="round"
          transform="rotate(-90 ${sz / 2} ${sz / 2})" />
        <text x="50%" y="48%" text-anchor="middle" font-size="20" font-weight="900" fill="#2B1810">${clamped}%</text>
        <text x="50%" y="62%" text-anchor="middle" font-size="10" font-weight="700" fill="#5D3E2E">${esc(label)}</text>
        ${sublabel ? `<text x="50%" y="73%" text-anchor="middle" font-size="8.5" font-weight="700" fill="#7D5A44">${esc(sublabel)}</text>` : ""}
      </svg>`;
  }

  function svgDualDonut(aPct, aColor, aLabel, bColor, bLabel, size) {
    const sz = size || 136;
    const r = sz * 0.36;
    const c = 2 * Math.PI * r;
    const aClamped = Math.max(0, Math.min(100, Number(aPct) || 0));
    const aDash = (aClamped / 100) * c;
    return `
      <svg width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg">
        <circle cx="${sz / 2}" cy="${sz / 2}" r="${r}" fill="none" stroke="${esc(bColor)}" stroke-width="16" />
        <circle cx="${sz / 2}" cy="${sz / 2}" r="${r}" fill="none" stroke="${esc(aColor)}" stroke-width="16"
          stroke-dasharray="${aDash.toFixed(1)} ${c.toFixed(1)}"
          transform="rotate(-90 ${sz / 2} ${sz / 2})" />
        <text x="50%" y="47%" text-anchor="middle" font-size="14" font-weight="900" fill="#2B1810">${aClamped}% / ${100 - aClamped}%</text>
        <text x="50%" y="62%" text-anchor="middle" font-size="8.5" font-weight="700" fill="#5D3E2E">${esc(aLabel)} vs ${esc(bLabel)}</text>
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
      <svg width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg">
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
      .rg-doc { background:#fff; color:#2B1810; border:1.5px solid #C4BDB6; border-radius:14px; padding:18px; font-family:inherit; display:flex; flex-direction:column; gap:14px; }
      .rg-hdr { display:flex; justify-content:space-between; gap:12px; flex-wrap:wrap; border-bottom:3px solid #D97706; padding-bottom:10px; }
      .rg-brand { font-size:0.72rem; font-weight:900; letter-spacing:0.08em; color:#5C3522; }
      .rg-hdr h2 { font-size:1.3rem; color:#2B1810; margin:2px 0; }
      .rg-sub { font-size:0.8rem; color:#7D5A44; font-weight:700; }
      .rg-meta { text-align:right; font-size:0.78rem; color:#5D3E2E; }
      .rg-grid2 { display:grid; grid-template-columns:repeat(auto-fit,minmax(240px,1fr)); gap:12px; align-items:start; }
      .rg-grid4 { display:grid; grid-template-columns:repeat(auto-fit,minmax(120px,1fr)); gap:8px; }
      .rg-box { background:#FAF7F2; border:1.2px solid #E5E1DC; border-radius:12px; padding:11px; }
      .rg-box h4 { font-size:0.86rem; color:#5C3522; margin-bottom:7px; border-bottom:1px solid #E5E1DC; padding-bottom:4px; }
      .rg-kpi { background:#FFF; border:1.4px solid #D97706; border-radius:11px; padding:9px; text-align:center; }
      .rg-kpi small { font-size:0.68rem; font-weight:800; color:#7D5A44; text-transform:uppercase; }
      .rg-kpi strong { display:block; font-size:1.25rem; color:#2B1810; }
      .rg-bar-row { margin-bottom:7px; }
      .rg-bar-top { display:flex; justify-content:space-between; font-size:0.76rem; font-weight:700; margin-bottom:2px; gap:8px; }
      .rg-bar-bg { width:100%; height:9px; background:#EDE5DC; border-radius:999px; overflow:hidden; }
      .rg-bar-fill { height:100%; border-radius:999px; }
      .rg-pill-red { background:#FFEBEE; border:1px solid #EF9A9A; color:#B71C1C; border-radius:9px; padding:7px 9px; font-size:0.78rem; margin-bottom:6px; }
      .rg-pill-warn { background:#FFF8E1; border:1px solid #F59E0B; color:#92400E; border-radius:9px; padding:7px 9px; font-size:0.78rem; margin-bottom:6px; }
      .rg-pill-green { background:#E3F7EC; border:1px solid #81C784; color:#1B5E20; border-radius:9px; padding:7px 9px; font-size:0.78rem; margin-bottom:6px; }
      .rg-tbl { width:100%; border-collapse:collapse; font-size:0.74rem; }
      .rg-tbl th { background:#5C3522; color:#FFD54F; padding:6px; text-align:left; }
      .rg-tbl td { border:1px solid #E5E1DC; padding:5px 6px; vertical-align:top; }
      .rg-yr-details { border:1.2px solid #D8C7B5; border-radius:10px; margin-bottom:8px; overflow:hidden; background:#fff; }
      .rg-yr-details summary { cursor:pointer; padding:8px 10px; background:#F8F1E7; font-weight:800; font-size:0.82rem; color:#2B1810; display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:6px; list-style:none; }
      .rg-yr-body { padding:8px 10px; overflow-x:auto; }
      .rg-svg { display:block; margin:0 auto; max-width:100%; }
      .rg-loshu { display:grid; grid-template-columns:repeat(3,1fr); gap:6px; max-width:290px; margin:6px auto; }
      .rg-cell { aspect-ratio:1/1; border:2px solid #5C3522; border-radius:10px; display:flex; flex-direction:column; align-items:center; justify-content:center; background:#FFFDF9; font-weight:900; padding:4px; }
      @media print { .rg-yr-details { break-inside:avoid; } }
      .rg-cell.miss { background:#FFEBEE; border-color:#C62828; color:#C62828; }
      .rg-cell.hit { background:#E3F7EC; border-color:#1B8A4E; color:#1B5E20; }
      .rg-cell span { font-size:1.3rem; }
      .rg-cell small { font-size:0.65rem; font-weight:700; }
      .rg-list { margin-left:18px; font-size:0.8rem; display:flex; flex-direction:column; gap:4px; }
      .rg-foot { border-top:1px dashed #C4BDB6; padding-top:8px; font-size:0.72rem; color:#7D5A44; display:flex; justify-content:space-between; flex-wrap:wrap; gap:8px; }
      /* A4 24-Label Tan Sticker Sheet (3x8) */
      .sticker-sheet { display:grid; grid-template-columns:repeat(3,1fr); gap:8px; background:#fff; padding:10px; }
      .sticker-cell { background:#F5E6D3; border:1.5px solid #8D6E63; border-radius:8px; padding:9px; font-size:0.72rem; color:#2B1810; min-height:92px; display:flex; flex-direction:column; justify-content:space-between; }
      .sticker-cell strong { font-size:0.82rem; color:#3E2723; }
      .sticker-tag { display:inline-block; background:#5C3522; color:#FFD54F; font-size:0.62rem; font-weight:900; padding:1px 6px; border-radius:4px; }
    `;
    document.head.appendChild(st);
  }

  function renderKundliHtml(r) {
    injectReportStyles();
    return `<div class="rg-doc">
      ${reportHeader("Kundli Predictive Report", "12-Bhava Energy Analysis · Lal Kitab Remedies", r.fullName, `${r.dob} · ${r.time} · ${r.place}`)}
      <div class="rg-grid4">
        <div class="rg-kpi"><small>Ascendant</small><strong>${esc(r.ascendant)}</strong></div>
        <div class="rg-kpi"><small>Moon Sign</small><strong>${esc(r.moonSign)}</strong></div>
        <div class="rg-kpi"><small>Supportive</small><strong style="color:#1B8A4E;">${r.supportiveCount} / 12</strong></div>
        <div class="rg-kpi"><small>Needs Focus</small><strong style="color:#C62828;">${r.challengeCount} / 12</strong></div>
      </div>
      <div class="rg-box"><strong>Active Dasha:</strong> ${esc(r.dasha)}</div>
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

  function renderPalmistryHtml(r, photoDataUrl) {
    injectReportStyles();
    return `<div class="rg-doc">
      ${reportHeader("Palmistry Reading Report", "Major Lines · Mounts · Career Balance · Lal Kitab Map", r.fullName, `Hand: ${r.handSide}`)}
      <div class="rg-grid2">
        ${photoDataUrl ? `<div class="rg-box" style="text-align:center;"><h4>Uploaded Palm Photo</h4><img src="${esc(photoDataUrl)}" alt="Uploaded palm" style="max-height:180px;border-radius:10px;border:1.5px solid #C4BDB6;" /></div>` : `<div class="rg-box" style="text-align:center;"><h4>Reference Palm Guide</h4><img src="images/palmistry-hand.jpg" alt="Palm reference" style="max-height:180px;border-radius:10px;border:1.5px solid #C4BDB6;" /></div>`}
        <div class="rg-box" style="text-align:center;">
          <h4>Job vs Business Affinity</h4>
          ${svgDualDonut(r.jobPct, "#5C3522", "Job", "#D97706", "Business", 142)}
          <div style="font-size:0.8rem;font-weight:800;color:#1B8A4E;margin-top:6px;">${esc(r.careerVerdict)}</div>
        </div>
      </div>
      <div class="rg-grid2">
        <div class="rg-box">
          <h4>Major Lines Vitality</h4>
          ${r.lines.map((l) => barHtml(l.name, l.pct)).join("")}
        </div>
        <div class="rg-box">
          <h4>Planetary Mounts Graph</h4>
          ${r.mounts.map((m) => barHtml(m.name, m.pct, "#5C3522")).join("")}
        </div>
      </div>
      <div class="rg-grid2">
        <div class="rg-box">
          <h4>Marriage · Children · Bracelets</h4>
          <ul class="rg-list">
            <li><strong>Marriage:</strong> ${esc(r.marriageLines)}</li>
            <li><strong>Children:</strong> ${esc(r.childrenLines)}</li>
            <li><strong>Wrist Bracelets:</strong> ${esc(r.wristBracelets)}</li>
          </ul>
        </div>
        <div class="rg-box">
          <h4>Lal Kitab House Link &amp; Remedies</h4>
          <p style="font-size:0.78rem;margin-bottom:6px;">${esc(r.lalKitabNote)}</p>
          <ul class="rg-list">${r.remedies.map((x) => `<li>${esc(x)}</li>`).join("")}</ul>
        </div>
      </div>
      <div class="rg-foot"><span>Astrolab△E Palmistry</span><span>Combined with Kundli &amp; 18-Point Hand Jaap</span></div>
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
      ${reportHeader("Researched Numerology, Lo Shu & 10-Year Life Path Report", "Android-Parity Rules · 4=Mangal · 5=Shukra · 6=Budh · 9=Rahu · Bilingual Lal Kitab Remedies", r.fullName, `DOB: ${r.dob} · ${r.gender} · Mobile: ${r.mobile || "—"}`)}

      <div class="rg-pill-warn" style="background:#FFF3E0;border-color:#D97706;color:#5C3522;">
        <strong>🔬 Researched Planetary Vibration Mapping Applied (Same as Android Software):</strong><br/>
        <strong>1</strong>=Sun (सूर्य) · <strong>2</strong>=Moon (चंद्र) · <strong>3</strong>=Jupiter (गुरु) · <strong style="color:#C62828;">4=Mars/Mangal (मंगल — NOT Rahu!)</strong> · <strong style="color:#AD1457;">5=Venus/Shukra (शुक्र — NOT Mercury!)</strong> · <strong style="color:#00695C;">6=Mercury/Budh (बुध — NOT Venus!)</strong> · <strong>7</strong>=Ketu (केतु) · <strong>8</strong>=Saturn/Shani (शनि) · <strong style="color:#00838F;">9=Rahu (राहु — NOT Mars!)</strong>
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
          <h4>1–9 Energy Spectrum (Researched Planets)</h4>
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
        <h4>9×9 Researched Compatibility &amp; Conflict Matrix (★Same · ✓Friendly · +Supportive · ·Neutral · !Caution · ✕Conflict)</h4>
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

      <div class="rg-foot"><span>Astrolab△E Researched Numerology · 4=Mangal · 5=Shukra · 6=Budh · 9=Rahu</span><span>888healthcaresystems@gmail.com · GPay 9855892912</span></div>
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
      .rg-gate-grid { display:grid; grid-template-columns:repeat(auto-fill,minmax(130px,1fr)); gap:6px; }
      .rg-gate { border:1.2px solid #D7CFC7; border-radius:8px; padding:6px; font-size:0.7rem; background:#fff; }
      .rg-gate.ausp { border-color:#1B8A4E; background:#E8F5E9; }
      .rg-gate.def { border-color:#C62828; background:#FFEBEE; }
      .rg-gate.picked { box-shadow:0 0 0 2.5px #D97706; font-weight:800; }
      .rg-sec-hdr { background:#26160E; color:#FFD54F; padding:6px 10px; border-radius:8px; font-size:0.82rem; font-weight:900; letter-spacing:0.02em; }
    `;
    document.head.appendChild(st);
  }

  const ZODIAC_SHORT = ["Ar","Ta","Ge","Cn","Le","Vi","Li","Sc","Sg","Cp","Aq","Pi"];
  const PLANET_ABBR = { Sun:"Su", Moon:"Mo", Mars:"Ma", Mercury:"Me", Jupiter:"Ju", Venus:"Ve", Saturn:"Sa", Rahu:"Ra", Ketu:"Ke" };

  function svgNorthIndianKundli(planets, size) {
    const sz = size || 210;
    const m = sz / 2;
    const byHouse = {};
    for (let h = 1; h <= 12; h++) byHouse[h] = [];
    (planets || []).forEach((p) => {
      const h = Number(p.house) || 1;
      if (byHouse[h]) byHouse[h].push(PLANET_ABBR[p.planet] || String(p.planet || "").slice(0, 2));
    });
    const coords = {
      1: [m, sz * 0.24], 2: [sz * 0.25, sz * 0.12], 3: [sz * 0.12, sz * 0.25],
      4: [sz * 0.26, m], 5: [sz * 0.12, sz * 0.75], 6: [sz * 0.25, sz * 0.88],
      7: [m, sz * 0.76], 8: [sz * 0.75, sz * 0.88], 9: [sz * 0.88, sz * 0.75],
      10: [sz * 0.74, m], 11: [sz * 0.88, sz * 0.25], 12: [sz * 0.75, sz * 0.12]
    };
    const labels = Object.keys(coords).map((hk) => {
      const [x, y] = coords[hk];
      const occ = byHouse[hk].join(" ");
      return `<text x="${x.toFixed(1)}" y="${(y - 4).toFixed(1)}" text-anchor="middle" font-size="8.5" font-weight="800" fill="#7D5A44">H${hk}</text>` +
        (occ ? `<text x="${x.toFixed(1)}" y="${(y + 8).toFixed(1)}" text-anchor="middle" font-size="9.5" font-weight="900" fill="#8E0000">${esc(occ)}</text>` : "");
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
      const h = (Number(p.house) || 1) - 1;
      const deg = (Number(p.degInSign) || 15);
      const a = (((h * 30 + deg) - 90) + (idx % 2) * 3) * Math.PI / 180;
      const rr = rMid - 12 - (idx % 3) * 9;
      const px = cx + Math.cos(a) * rr, py = cy + Math.sin(a) * rr;
      const col = p.isProblem ? "#C62828" : "#1B8A4E";
      return `<circle cx="${px.toFixed(1)}" cy="${py.toFixed(1)}" r="3.2" fill="${col}"/>` +
        `<text x="${px.toFixed(1)}" y="${(py - 5).toFixed(1)}" text-anchor="middle" font-size="7.5" font-weight="900" fill="${col}">${esc(PLANET_ABBR[p.planet] || String(p.planet || "").slice(0, 2))}</text>`;
    }).join("");
    return `<svg width="${sz}" height="${sz}" viewBox="0 0 ${sz} ${sz}" class="rg-svg" style="background:#FFFDF8;border-radius:50%;">
      <circle cx="${cx}" cy="${cy}" r="${rOuter}" fill="#FAF4EA" stroke="#5C3522" stroke-width="1.8"/>
      <circle cx="${cx}" cy="${cy}" r="${rMid}" fill="#FFFFFF" stroke="#8D6E63" stroke-width="1.2"/>
      <circle cx="${cx}" cy="${cy}" r="${rInner}" fill="#FFF8E1" stroke="#D97706" stroke-width="1.2"/>
      ${wedges}${dots}
      <text x="${cx}" y="${cy + 3}" text-anchor="middle" font-size="8" font-weight="900" fill="#5C3522">NATAL</text>
    </svg>`;
  }

  function svgAshtakavargaBindus(bhavaItems, planets) {
    const vals = ZODIAC_SHORT.map((z, i) => {
      const b = (bhavaItems || []).find((x) => Number(x.house) === i + 1);
      const base = b ? Math.round(18 + (Number(b.score) || 50) * 0.2) : 28;
      const pBonus = (planets || []).filter((p) => Number(p.house) === i + 1 && !p.isProblem).length * 2;
      return { z, v: Math.max(18, Math.min(38, base + pBonus)) };
    });
    const w = 360, h = 115, bw = 24, gap = 5;
    const bars = vals.map((item, i) => {
      const bh = Math.round((item.v / 40) * 74);
      const x = 12 + i * (bw + gap);
      const y = 88 - bh;
      const col = item.v >= 28 ? "#1B8A4E" : "#C62828";
      return `<rect x="${x}" y="${y}" width="${bw}" height="${bh}" rx="3" fill="${col}" />` +
        `<text x="${x + bw / 2}" y="${y - 3}" text-anchor="middle" font-size="8" font-weight="800" fill="#2B1810">${item.v}</text>` +
        `<text x="${x + bw / 2}" y="102" text-anchor="middle" font-size="8" font-weight="700" fill="#5C3522">${item.z}</text>`;
    }).join("");
    return `<svg viewBox="0 0 ${w} ${h}" class="rg-svg" style="width:100%;max-width:440px;">
      <line x1="8" y1="${88 - Math.round((28 / 40) * 74)}" x2="${w - 8}" y2="${88 - Math.round((28 / 40) * 74)}" stroke="#D97706" stroke-dasharray="4 3" stroke-width="1"/>
      ${bars}
    </svg><div style="text-align:center;font-size:0.7rem;color:#7D5A44;">Dashed line = 28 Bindu Average · Green (28+) = Strong · Red (&lt;28) = Support Needed</div>`;
  }

  function renderAndroidKundliPdfHtml(r, tickedIds) {
    ensureAndroidPdfStyles();
    const tickedSet = new Set(Array.isArray(tickedIds) ? tickedIds : []);
    const dt = r.createdAtMillis ? new Date(r.createdAtMillis).toLocaleString("en-IN") : new Date().toLocaleDateString("en-IN");
    const tickedProbs = (r.redProblems || []).filter((p) => tickedSet.has(p.id));
    return `<div class="rg-doc">
      ${reportHeader("Astrolab△E — Advanced Kundli & 10-Year KP Report", "Android-Parity Report · Reasons of Your Problem · Lahiri + Tropical + Ashtakavarga + 4-Part KP Sub-Lord", r.fullName, `${r.gender || ""} · DOB: ${r.dob} · ${r.time} · ${r.place}`)}
      <div class="notice" style="background:#FFF8E1;border:1.2px solid #D97706;padding:7px 10px;border-radius:8px;font-size:0.74rem;color:#4E342E;">
        <strong>Birth Data Accuracy:</strong> ${esc(r.birthDateAccuracy || "Accurate")} · <strong>Promoter Ref:</strong> ${esc(r.promoterId || "SELF")} · <strong>Report ID:</strong> ${esc(r.id || "—")} · <strong>Saved:</strong> ${esc(dt)}
      </div>
      <div class="rg-grid4">
        <div class="rg-kpi"><small>KP Lagna</small><strong style="font-size:0.9rem;">${esc(r.ascendant)}</strong></div>
        <div class="rg-kpi"><small>Moon Sign</small><strong style="font-size:0.9rem;">${esc(r.moonSign)}</strong></div>
        <div class="rg-kpi"><small>Red Problems</small><strong style="color:#C62828;">${r.redCount ?? (r.redProblems || []).length}</strong></div>
        <div class="rg-kpi"><small>Green Supports</small><strong style="color:#1B8A4E;">${r.greenCount ?? (r.greenSupports || []).length}</strong></div>
      </div>
      <div class="rg-box"><strong>Active Vimshottari Chain:</strong> ${esc(r.dashaSummary || "")} · <strong>Varshaphal Year:</strong> ${esc(r.varshaphalYear || "")} · <strong>Muntha:</strong> ${esc(r.munthaSign || "")}</div>
      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>North Indian Kundli (Lahiri)</h4>
          ${svgNorthIndianKundli(r.planets, 200)}
        </div>
        <div class="rg-box" style="text-align:center;">
          <h4>Western Natal Wheel (Tropical)</h4>
          ${svgWesternNatalWheel(r.planets, 200)}
        </div>
      </div>
      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>Red vs Green Cosmic Balance</h4>
          ${svgDualDonut(r.balancePct, "#1B8A4E", "Green", "#C62828", "Red", 142)}
        </div>
        <div class="rg-box">
          <h4>4-Section Energy Bars</h4>
          ${(r.sections || []).map((s) => barHtml(s.name, s.pct)).join("")}
        </div>
      </div>
      <div class="rg-box">
        <h4>Ashtakavarga Bindus (12 Signs)</h4>
        ${svgAshtakavargaBindus(r.bhavaItems, r.planets)}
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
              <td><strong>${esc(p.planet)}</strong></td>
              <td>H${p.house} (${esc(p.houseDomain)})</td>
              <td>${esc(p.sign)} ${esc(p.degInSign)}°</td>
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

      <div class="rg-sec-hdr">PART 2 · MAHADASHA → ANTARDASHA → SHUKSHMA</div>
      <div class="rg-grid3" style="display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:9px;">
        ${(r.dashaFindings || []).map((d) => `<div class="${d.isProblem ? "rg-pill-red" : "rg-pill-green"}">
          <strong>${esc(d.level)}: ${esc(d.lord)} (${d.score}%)</strong><br/><span>${esc(d.detail)}</span>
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

  function renderAndroidVastuPdfHtml(r, tickedIds) {
    ensureAndroidPdfStyles();
    const tickedSet = new Set(Array.isArray(tickedIds) ? tickedIds : []);
    const dt = r.createdAtMillis ? new Date(r.createdAtMillis).toLocaleString("en-IN") : new Date().toLocaleDateString("en-IN");
    const addr = [r.houseNo, r.floor, r.roadColony, r.city, r.state, r.country].filter(Boolean).join(", ");
    const defectFindings = (r.findings || []).filter((f) => f.isProblem);
    return `<div class="rg-doc">
      ${reportHeader("Vastu Treatment Audit Report — 16 Zones & 32 Entries", "Android-Parity Report · Vedic + MahaVastu + Feng Shui Remedies (Zero Demolition)", r.fullName, `${addr || r.city} · Phone: ${r.contactNumber || "—"}`)}
      <div class="notice" style="background:#FFF8E1;border:1.2px solid #D97706;padding:7px 10px;border-radius:8px;font-size:0.74rem;color:#4E342E;">
        <strong>Report ID:</strong> ${esc(r.id || "—")} · <strong>Promoter Ref:</strong> ${esc(r.promoterId || "SELF")} · <strong>Main Entry:</strong> ${esc(r.entryDegree)}° (${esc(r.entryDir)} · Gate ${esc(r.entryCode)}) · <strong>Saved:</strong> ${esc(dt)}
      </div>
      <div class="rg-grid4">
        <div class="rg-kpi"><small>Harmony Score</small><strong style="color:${r.harmonyPct >= 60 ? "#1B8A4E" : "#C62828"};">${r.harmonyPct}%</strong></div>
        <div class="rg-kpi"><small>Red Defects</small><strong style="color:#C62828;">${r.redCount}</strong></div>
        <div class="rg-kpi"><small>Green Balanced</small><strong style="color:#1B8A4E;">${r.greenCount}</strong></div>
        <div class="rg-kpi"><small>Main Gate</small><strong>${esc(r.entryCode)}</strong></div>
      </div>

      <div class="rg-grid2">
        <div class="rg-box" style="text-align:center;">
          <h4>Balanced vs Defects Donut</h4>
          ${svgDualDonut(r.harmonyPct, "#1B8A4E", "Balanced", "#C62828", "Defects", 142)}
        </div>
        <div class="rg-box">
          <h4>Required Vastu Products List</h4>
          <ul class="rg-list">${(r.requiredProducts || []).map((x) => `<li><strong>${esc(x)}</strong></li>`).join("")}</ul>
        </div>
      </div>

      <div class="rg-sec-hdr">PART 1 · ITEM-BY-ITEM MANUAL DEGREE AUDIT (${(r.findings || []).length} ITEMS CHECKED)</div>
      <div class="rg-tbl-wrap">
        <table class="rg-tbl">
          <thead><tr><th>Item</th><th>Deg</th><th>Zone / Element</th><th>Status</th><th>Vedic · MahaVastu · Feng Shui Remedies</th></tr></thead>
          <tbody>
            ${(r.findings || []).map((f) => `<tr class="${f.isProblem ? "bad" : "good"} ${tickedSet.has(f.id) ? "sel" : ""}">
              <td><strong>${tickedSet.has(f.id) ? "☑ " : ""}${esc(f.itemLabel)}</strong><br/><small>${esc(f.titleHi || "")}${f.stairsDirection ? ` · ${esc(f.stairsDirection)}` : ""}</small></td>
              <td><strong>${esc(f.degree)}°</strong></td>
              <td><strong>${esc(f.zoneCode)}</strong> (${esc(f.zoneName)})<br/><small>${esc(f.element)} · ${esc(f.deity)}${f.gateCode ? ` · Gate ${esc(f.gateCode)}` : ""}</small></td>
              <td>${f.isProblem ? `<span class="rg-tag-red">${esc(f.statusTag)}</span>` : `<span class="rg-tag-green">${esc(f.statusTag)}</span>`}</td>
              <td><strong>Vedic:</strong> ${esc(f.vedic)}<br/><strong>MahaVastu:</strong> ${esc(f.maha)}<br/><strong>Feng Shui:</strong> ${esc(f.fengShui)}</td>
            </tr>`).join("")}
          </tbody>
        </table>
      </div>

      <div class="rg-sec-hdr">PART 2 · 16-DIRECTION ZONE STATUS TABLE</div>
      <div class="rg-tbl-wrap">
        <table class="rg-tbl">
          <thead><tr><th>Zone</th><th>Deg</th><th>Element</th><th>Deity</th><th>Focus</th><th>Status &amp; Items</th></tr></thead>
          <tbody>
            ${(r.zones16 || []).map((z) => `<tr class="${z.status === "Defect" ? "bad" : (z.status === "Balanced" ? "good" : "")}">
              <td><strong>${esc(z.code)}</strong></td><td>${esc(z.deg)}°</td><td>${esc(z.element)}</td><td>${esc(z.deity)}</td><td>${esc(z.focus)}</td>
              <td><strong>${esc(z.status)}</strong>${z.issues.length ? ` · Defects: ${esc(z.issues.join(", "))}` : ""}${z.balanced.length ? ` · OK: ${esc(z.balanced.join(", "))}` : ""}</td>
            </tr>`).join("")}
          </tbody>
        </table>
      </div>

      <div class="rg-sec-hdr">PART 3 · 32-ENTRY GATE STATUS (HIGHLIGHTED = YOUR AUDITED DOOR)</div>
      <div class="rg-gate-grid">
        ${(r.gates32 || []).map((g) => `<div class="rg-gate ${g.auspicious ? "ausp" : "def"} ${g.isSelected ? "picked" : ""}">
          <strong>${esc(g.code)} · ${esc(g.deity)}</strong> ${g.isSelected ? "◀ YOUR DOOR" : ""}<br/>
          <span>${g.auspicious ? "✅ Auspicious" : "⚠ Defect"}</span><br/>
          <small>${esc(g.effect)}</small>
        </div>`).join("")}
      </div>

      ${defectFindings.some((f) => (f.favDirs || []).length) ? `<div class="rg-sec-hdr">PART 4 · FAVORABLE DIRECTIONS FOR DEFECTIVE ITEMS</div>
      <div class="rg-box">
        <ul class="rg-list">${defectFindings.filter((f) => (f.favDirs || []).length).map((f) => `<li><strong>${esc(f.itemLabel)}</strong> (currently ${esc(f.zoneCode)} ${esc(f.degree)}°): Shift/align toward <strong>${esc(f.favDirs.join(" · "))}</strong></li>`).join("")}</ul>
      </div>` : ""}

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
    svgDonut,
    svgRadar
  };
})(typeof window !== "undefined" ? window : globalThis);
