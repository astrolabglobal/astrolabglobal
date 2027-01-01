/* Astrolab△E — Master DB Pipeline Tabs, Serial Slots (101a..101e / 101f / MAS-1001+),
 * 24-Hour Registry Clock, Edit Request Locks, Daily Suvichar (9 AM) & Jaap (9 AM/7 PM) DB,
 * and ClickAstro-Style "Advanced Kun" Dossier launcher.
 */
(function (global) {
  "use strict";

  const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  }[c]));

  let repeatTopTab = "no_changes"; // "no_changes" | "with_changes"
  let repeatSubTab = "added"; // "added" | "deleted" | "repeated"

  function getD() { return global.AstrolabeData; }
  function getAdv() { return global.AstrolabeAdvancedKundli; }
  function getR() { return global.AstrolabeReports; }

  function baseWebOrigin() {
    if (typeof location === "undefined") return "";
    return location.href.replace(/admin\.html.*$/, "index.html");
  }

  function buildConfirmedWhatsAppMsg(entry, regRec, isRemedyStart) {
    const D = getD();
    const base = baseWebOrigin();
    const code = (regRec && regRec.registryCode) || (entry && entry.registryCode) || "";
    const slots = ((regRec && regRec.reservedSlots) || (entry && entry.reservedSlots) || []).join(", ");
    const suvUrl = `${base}?action=suvichar`;
    const jaapUrl = `${base}?action=jaap`;
    const regUrl = code ? `${base}?reg=${encodeURIComponent(code)}` : `${base}`;
    const lines = [
      `Namaste ${(entry && entry.personName) || "Client"},`,
      isRemedyStart
        ? `Your Astrolab△E Remedy Process has STARTED! ✅`
        : `Your payment for Astrolab△E${entry && entry.ticketNumber ? ` (Ticket ${entry.ticketNumber})` : ""} — ${(entry && (entry.packageBaseTitle || entry.packageTitle)) || "Package"} is CONFIRMED! ✅`,
      slots ? `• Assigned Sr. No. Slots: ${slots}` : "",
      !isRemedyStart && code ? `• Your Registration Code: ${code}` : "",
      !isRemedyStart && code ? `• Tap "Register Yourself" on our website: ${regUrl}` : "",
      isRemedyStart
        ? `• Your ${(entry && entry.durationDays) || 14}-day Solution Clock is now running.`
        : `• Please complete your remaining package details within 24 hours. Wait 1–3 days for remedy start. 🙏`,
      ``,
      `🌅 Activate Daily 9:00 AM Suvichar (All Dharmas / Own Dharma): ${suvUrl}`,
      `📿 Activate Daily Jaap Guide (9:00 AM & 7:00 PM — Religion-wise Video): ${jaapUrl}`
    ];
    return lines.filter((x, i, a) => x !== "" || (a[i - 1] !== "")).join("\n");
  }

  function buildExpiredWaMsg(entry) {
    return [
      `Namaste ${(entry && entry.personName) || "Client"},`,
      `Your Astrolab△E package (${(entry && (entry.packageBaseTitle || entry.packageTitle)) || "Package"}) has EXPIRED.`,
      `In the next 1–3 days, your remedy process will be stopped.`,
      `Thank you for walking with Astrolab△E — Triangle of Life. May God bless your future! 🙏`,
      `(To continue protection, click I Want Solution -> Repeat on our website anytime.)`
    ].join("\n");
  }

  function format24hLeft(startMs, now) {
    if (!startMs) return { text: "Starts on Gmail login", expired: false };
    const end = Number(startMs) + 24 * 60 * 60 * 1000;
    const rem = end - now;
    if (rem <= 0) return { text: "24h Window Ended", expired: true };
    const hh = String(Math.floor(rem / 3600000)).padStart(2, "0");
    const mm = String(Math.floor((rem % 3600000) / 60000)).padStart(2, "0");
    const ss = String(Math.floor((rem % 60000) / 1000)).padStart(2, "0");
    return { text: `${hh}:${mm}:${ss} left`, expired: false };
  }

  function renderTableWrap(headers, rowsHtml) {
    return `<div style="width:100%;overflow-x:auto;background:#fff;border:1.5px solid var(--border);border-radius:12px;">
      <table class="rg-tbl" style="min-width:680px;width:100%;border-collapse:collapse;font-size:0.77rem;">
        <thead><tr>${headers.map((h) => `<th style="background:#5c3522;color:#ffd54f;padding:7px 8px;text-align:left;white-space:nowrap;">${esc(h)}</th>`).join("")}</tr></thead>
        <tbody>${rowsHtml}</tbody>
      </table>
    </div>`;
  }

  function renderPipelineDbView(filter, qRaw, ctx) {
    const D = getD();
    const st = D.ensureWebState();
    const q = String(qRaw || "").trim().toLowerCase();
    const now = Date.now();
    const match = (fields) => !q || fields.some((v) => String(v || "").toLowerCase().includes(q));

    // 1. NEW REGISTRY (24h Clock + Code + Separate Package Type & Duration Columns!)
    if (filter === "new_registry") {
      const list = (st.newRegistryDb || []).filter((r) => match([r.personName, r.phone, r.registryCode, r.ticketNumber, r.groupId, r.linkedGmail, r.packageTitle, (r.reservedSlots || []).join(",")]));
      if (!list.length) return `<div class="card" style="text-align:center;">No New Registry entries yet. Confirm payment on a New Paid / Fresher entry to generate a <strong>REG-XXXXXX</strong> code.</div>`;
      const rows = list.map((r) => {
        const clk = format24hLeft(r.clock24hStartMillis, now);
        const filled = (r.filledSlots || []).map((f) => `${f.srNo}(${f.kind})`).join(", ") || "—";
        const pending = (r.pendingSlots || []).join(", ") || "All Filled";
        return `<tr>
          <td><strong>${esc(r.registryCode)}</strong> <button class="btn btn-xs btn-outline" style="padding:2px 6px;min-height:24px;" type="button" onclick="navigator.clipboard?.writeText('${esc(r.registryCode)}').then(()=>window.toast?.('Copied ${esc(r.registryCode)}'))">📋</button><br/><small>${esc(r.ticketNumber)}</small></td>
          <td><strong>${esc(r.personName)}</strong><br/><small>📞 ${esc(r.phone)}</small>${r.linkedGmail ? `<br/><small style="color:#1b8a4e;">✉ ${esc(r.linkedGmail)}</small>` : ""}</td>
          <td><strong>${esc(r.packageTypeLabel || "Kundli")}</strong></td>
          <td><strong>${esc(r.durationDays || 14)} days</strong></td>
          <td><span style="color:#1b8a4e;font-weight:800;">Filled: ${esc(filled)}</span><br/><span style="color:#c62828;font-weight:800;">Pending: ${esc(pending)}</span></td>
          <td><span class="clock-chip ${clk.expired ? "exp" : ""}" data-reg24-start="${Number(r.clock24hStartMillis) || 0}">${esc(clk.text)}</span></td>
          <td>
            <div style="display:flex;flex-direction:column;gap:4px;">
              <button class="btn btn-xs btn-green" type="button" onclick="window.AstrolabePipeline.resendRegWa('${esc(r.entryId)}')">📲 WA Code + Links</button>
              ${!r.allFilled ? `<button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.fillSlotDemo('${esc(r.entryId)}')">➕ Fill Next Slot</button>` : `<span class="badge b-green">→ Waiting</span>`}
            </div>
          </td>
        </tr>`;
      }).join("");
      return `<div class="notice ok"><strong>New Registry DB:</strong> Shows assigned Registration Codes (<code>REG-XXXXXX</code>), reserved serial slots (<code>101a..101e</code>), pending slots, separate <strong>Package Type</strong> &amp; <strong>Duration</strong> columns, and the live <strong>24-hour clock</strong>.</div>` +
        renderTableWrap(["Code / Ticket", "Client / Gmail", "Package Type", "Duration", "Sr. No. Slots", "24h Clock", "Actions"], rows);
    }

    // 2. REPEAT REGISTRY (2 Top Tabs: No Changes | With Changes -> 3 Sub-Tabs!)
    if (filter === "repeat_registry") {
      const topBar = `<div class="filter-row" style="margin-bottom:8px;">
        <button class="chip ${repeatTopTab === "no_changes" ? "active" : ""}" type="button" onclick="window.AstrolabePipeline.setRepeatTab('no_changes')">Repeat Registry — With No Changes (${st.repeatSameRecordsDb.length})</button>
        <button class="chip ${repeatTopTab === "with_changes" ? "active" : ""}" type="button" onclick="window.AstrolabePipeline.setRepeatTab('with_changes')">Repeat Registry — With Changes (${st.repeatChangesDb.added.length + st.repeatChangesDb.deleted.length + st.repeatChangesDb.repeated.length})</button>
      </div>`;
      if (repeatTopTab === "no_changes") {
        const list = (st.repeatSameRecordsDb || []).filter((r) => match([r.personName, r.phone, r.groupId, r.ticketNumber, r.srNo, r.packageTitle, r.testimony]));
        const rows = list.map((r) => `<tr>
          <td><strong>${esc((r.reservedSlots || [r.srNo || "—"]).join(", "))}</strong></td>
          <td><strong>${esc(r.personName)}</strong><br/><small>📞 ${esc(r.phone)} · ${esc(r.groupId)}</small></td>
          <td>${esc(r.ticketNumber)}</td>
          <td>${esc(r.kundliCount > 0 && r.vastuCount > 0 ? "Kundli + Vastu" : (r.vastuCount > 0 ? "Vastu" : "Kundli"))}</td>
          <td><strong>${esc(r.durationDays || 14)}d</strong></td>
          <td>₹${esc(r.amountInr)}<br/><span class="badge ${r.status === "REPEAT_CONFIRMED_PAYMENT" ? "b-green" : "b-yellow"}">${esc(r.status)}</span></td>
          <td>${r.testimony ? `"${esc(r.testimony)}"` : "—"}</td>
        </tr>`).join("");
        return topBar + (list.length
          ? renderTableWrap(["Sr. No.", "Client / Group", "Ticket", "Package Type", "Duration", "Payment", "Testimony"], rows)
          : `<div class="card" style="text-align:center;">No Repeat Registry (With No Changes) entries yet.</div>`);
      } else {
        const subBar = `<div class="filter-row" style="margin-bottom:8px;padding-left:6px;border-left:3px solid #d97706;">
          <button class="chip ${repeatSubTab === "added" ? "active" : ""}" type="button" onclick="window.AstrolabePipeline.setRepeatSubTab('added')">➕ New Added Records (${st.repeatChangesDb.added.length})</button>
          <button class="chip ${repeatSubTab === "deleted" ? "active" : ""}" type="button" onclick="window.AstrolabePipeline.setRepeatSubTab('deleted')">🗑 Deleted Records (${st.repeatChangesDb.deleted.length})</button>
          <button class="chip ${repeatSubTab === "repeated" ? "active" : ""}" type="button" onclick="window.AstrolabePipeline.setRepeatSubTab('repeated')">🔁 Repeated Records (${st.repeatChangesDb.repeated.length})</button>
        </div>`;
        const src = (st.repeatChangesDb[repeatSubTab] || []).filter((r) => match([r.srNo, r.personName, r.phone, r.groupId, r.ticketNumber, r.kind, r.packageTitle]));
        const rows = src.map((r) => `<tr>
          <td><strong style="font-size:0.86rem;color:${repeatSubTab === "deleted" ? "#c62828" : "#1b8a4e"};">${esc(r.srNo)}</strong></td>
          <td><strong>${esc(r.personName)}</strong><br/><small>📞 ${esc(r.phone)} · ${esc(r.groupId)}</small></td>
          <td>${esc(r.ticketNumber)}</td>
          <td>${esc(r.kind || r.packageTitle || "—")}</td>
          <td><strong>${esc(r.durationDays || 14)}d</strong></td>
          <td><span class="badge ${repeatSubTab === "deleted" ? "b-red" : repeatSubTab === "added" ? "b-green" : "b-blue"}">${esc(r.status)}</span></td>
        </tr>`).join("");
        return topBar + subBar + (src.length
          ? renderTableWrap(["Assigned Sr. No.", "Client / Group", "Ticket", "Member / Package", "Duration", "Status"], rows)
          : `<div class="card" style="text-align:center;">No records in <strong>${esc(repeatSubTab)}</strong> tab yet.</div>`);
      }
    }

    // 3. REPEAT PAID
    if (filter === "repeat_paid") {
      const list = (st.repeatPaidDb || []).filter((r) => match([r.personName, r.phone, r.ticketNumber, r.groupId, r.srNo, r.registryCode]));
      if (!list.length) return `<div class="card" style="text-align:center;">No Repeat Paid entries yet. Confirm a Repeat ticket payment to move it here.</div>`;
      const rows = list.map((r) => `<tr>
        <td><strong>${esc(r.srNo || (r.reservedSlots || []).join(", "))}</strong></td>
        <td><strong>${esc(r.personName)}</strong><br/><small>📞 ${esc(r.phone)} · ${esc(r.registryCode)}</small></td>
        <td><strong>${esc(r.packageTypeLabel || "Kundli")}</strong></td>
        <td><strong>${esc(r.durationDays || 14)}d</strong></td>
        <td>₹${esc(r.amountInr)}</td>
        <td><button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.fillSlotDemo('${esc(r.entryId)}')">➕ Fill Next Slot → Waiting</button></td>
      </tr>`).join("");
      return renderTableWrap(["Sr. No.", "Client / Code", "Package Type", "Duration", "Amount", "Action"], rows);
    }

    // 4. REPEAT REMEDY WAITING (Tick Remedy Started + WA with Suvichar & Jaap links!)
    if (filter === "repeat_remedy_waiting") {
      const list = (st.repeatRemedyWaitingDb || []).filter((w) => match([w.personName, w.phone, w.ticketNumber, w.groupId, w.srNo, w.packageTitle]));
      if (!list.length) return `<div class="card" style="text-align:center;">No entries waiting for remedy start yet. Once all reserved slots (e.g. 101a–101e) are filled, they appear here automatically!</div>`;
      const rows = list.map((w) => `<tr>
        <td><strong>${esc(w.srNo)}</strong></td>
        <td><strong>${esc(w.personName)}</strong><br/><small>📞 ${esc(w.phone)} · ${esc(w.groupId)}</small></td>
        <td><strong>${esc(w.packageTypeLabel || "Kundli")}</strong></td>
        <td><strong>${esc(w.durationDays || 14)}d</strong></td>
        <td>${(w.filledSlots || []).map((f) => `<span class="badge b-brown">${esc(f.srNo)}: ${esc(f.kind)}</span>`).join(" ")}</td>
        <td>
          ${w.remedyStarted
            ? `<span class="badge b-green">✓ Remedy Started</span><br/><button class="btn btn-xs btn-outline" style="margin-top:4px;" type="button" onclick="window.AstrolabePipeline.resendRemedyWa('${esc(w.id)}')">📲 Resend WA</button>`
            : `<label style="display:flex;align-items:center;gap:5px;font-weight:900;color:#1b8a4e;cursor:pointer;"><input type="checkbox" onchange="window.AstrolabePipeline.tickRemedyStart('${esc(w.id)}',this.checked)" /> Tick Start Remedy</label>`}
        </td>
      </tr>`).join("");
      return `<div class="notice ok"><strong>Repeat Remedy Waiting DB:</strong> All packages saved (copy retained). Tick <strong>Start Remedy</strong> to begin the Solution Clock &amp; send WhatsApp with Daily Suvichar (9 AM) &amp; Jaap (9 AM / 7 PM) activation links!</div>` +
        renderTableWrap(["Sr. No.", "Client / Group", "Package Type", "Duration", "Saved Slots", "Start Remedy"], rows);
    }

    // 5. EDIT REQUESTED DB
    if (filter === "edit_requested") {
      const list = (st.editRequestedDb || []).filter((r) => match([r.ticketNumber, r.requesterName, r.phone, r.srNo, r.reason, r.status]));
      if (!list.length) return `<div class="card" style="text-align:center;">No Edit Requests yet. Client-submitted records are locked; clients can raise tickets here before their remedy duration ends.</div>`;
      const rows = list.map((r) => `<tr>
        <td><strong>${esc(r.ticketNumber)}</strong><br/><small>Sr: ${esc(r.srNo || "—")}</small></td>
        <td><strong>${esc(r.requesterName)}</strong><br/><small>📞 ${esc(r.phone)} · ${esc(r.requesterEmail || "—")}</small></td>
        <td>${esc(r.reason)}</td>
        <td><span class="badge ${r.status === "APPROVED" ? "b-green" : r.status === "REJECTED" ? "b-red" : "b-yellow"}">${esc(r.status)}</span></td>
        <td>
          ${r.status === "OPEN" ? `<div style="display:flex;gap:5px;">
            <button class="btn btn-xs btn-green" type="button" onclick="window.AstrolabePipeline.resolveEdit('${esc(r.id)}','APPROVED')">✓ Approve</button>
            <button class="btn btn-xs btn-red" type="button" onclick="window.AstrolabePipeline.resolveEdit('${esc(r.id)}','REJECTED')">Reject</button>
          </div>` : `<small>${esc(r.ownerNote || "Done")}</small>`}
        </td>
      </tr>`).join("");
      return renderTableWrap(["Ticket / Sr", "Client", "Specified Edit Request", "Status", "Action"], rows);
    }

    // 6. SUVICHAR (9 AM) & JAAP (9 AM / 7 PM) DB
    if (filter === "suvichar_jaap") {
      const list = (st.suvicharJaapDb || []).filter((r) => match([r.name, r.phone, r.email, r.suvicharDharma, r.jaapReligion]));
      if (!list.length) return `<div class="card" style="text-align:center;">No Suvichar or Jaap subscribers yet. Clients activate from their confirmation WhatsApp link or the Triangle tab.</div>`;
      const rows = list.map((r) => `<tr>
        <td><strong>${esc(r.name)}</strong><br/><small>📞 ${esc(r.phone || "—")} · ${esc(r.email || "")}</small></td>
        <td><span class="badge ${r.suvicharActive ? "b-green" : "b-red"}">${r.suvicharActive ? "ACTIVE 9:00 AM" : "OFF"}</span><br/><small>${esc(r.suvicharDharma)}</small></td>
        <td><span class="badge ${r.jaapActive ? "b-green" : "b-red"}">${r.jaapActive ? "ACTIVE 9 AM & 7 PM" : "OFF"}</span><br/><small>${esc(r.jaapReligion)}</small></td>
        <td><strong>${esc(r.jaapTotalCounts || 0)}</strong><br/><small>${(r.jaapLogs || []).length} sessions</small></td>
        <td><small>${r.pkgEndMillis ? new Date(r.pkgEndMillis).toLocaleDateString("en-IN") : "Ongoing"}</small></td>
      </tr>`).join("");
      return renderTableWrap(["Client", "Daily Suvichar (9 AM)", "Daily Jaap (9 AM & 7 PM)", "Total Counts", "Until Pkg End"], rows);
    }

    // 7. OWNER UNLIMITED MASTER RECORDS (MAS-1001, MAS-1002...) + "ADVANCED KUN" BUTTON
    if (filter === "master_records") {
      const list = (st.masterRecordsDb || []).filter((r) => match([r.srNo, r.fullName, r.phone, r.recordType, r.refName, r.place]));
      const hideHdr = Boolean(ctx && ctx.hideHeader);
      const hdr = hideHdr ? "" : `<div class="card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:10px;">
        <div><strong>Master DB Records (Auto Master Serial No. MAS-1001+)</strong><br/><small style="color:var(--muted);">Use the 4 buttons below to fill the full Kundli, Vastu, Palmistry, or Numerology forms. Every saved entry appears below with its Master DB Serial No.</small></div>
        <div style="display:flex;gap:7px;flex-wrap:wrap;">
          <button class="btn btn-sm btn-brown" type="button" onclick="window.openWeakKundliForm ? window.openWeakKundliForm('', true) : window.AstrolabePipeline.openMasterRecModal('','KUNDLI')">🪔 Kundli</button>
          <button class="btn btn-sm btn-blue" type="button" onclick="window.openVastuTreatmentForm ? window.openVastuTreatmentForm('', true) : window.AstrolabePipeline.openMasterRecModal('','VASTU')">🏛 Vastu</button>
          <button class="btn btn-sm btn-green" type="button" onclick="window.openReconciledPalmistryModal ? window.openReconciledPalmistryModal('', true) : window.AstrolabePipeline.openMasterRecModal('','PALMISTRY')">✋ Palmistry</button>
          <button class="btn btn-sm btn-gold" type="button" onclick="window.openNumerologySlotForm ? window.openNumerologySlotForm('', true) : window.AstrolabePipeline.openMasterRecModal('','NUMEROLOGY')">🔢 Numerology</button>
        </div>
      </div>`;
      if (!list.length) return hdr + `<div class="card" style="text-align:center;">No Master DB records saved yet. Click <strong>Kundli</strong>, <strong>Vastu</strong>, <strong>Palmistry</strong>, or <strong>Numerology</strong> above to fill and save a record with an auto Master DB Serial No.</div>`;
      const rows = list.map((r) => `<tr>
        <td><strong style="color:#5c3522;font-size:0.86rem;">${esc(r.srNo)}</strong></td>
        <td><strong>${esc(r.fullName)}</strong><br/><small>📞 ${esc(r.phone || "—")} · ${esc(r.place || r.city || "")}</small></td>
        <td><span class="badge b-blue">${esc(r.recordType)}</span></td>
        <td><small>${esc(r.dob || "—")} ${esc(r.time || "")}<br/>Ref: ${esc(r.refName || "SELF")} (${esc(r.refPhone || "SELF")})</small></td>
        <td>
          <div style="display:flex;flex-wrap:wrap;gap:4px;">
            <button class="btn btn-xs btn-green" type="button" onclick="window.AstrolabePipeline.openMasterRecPdf('${esc(r.id)}')">📄 PDF</button>
            ${r.recordType === "KUNDLI" ? `<button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.openAdvKunById('${esc(r.id)}')">📘 Advanced Kun</button>` : ""}
            <button class="btn btn-xs btn-blue" type="button" onclick="window.AstrolabePipeline.openStrategyForMasterRec('${esc(r.id)}')">🧠 My Strategy</button>
            <button class="btn btn-xs btn-outline" type="button" onclick="${r.recordType === "VASTU" ? `window.openVastuTreatmentForm ? window.openVastuTreatmentForm('', true, '${esc(r.id)}') : window.AstrolabePipeline.openMasterRecModal('${esc(r.id)}')` : `window.AstrolabePipeline.openMasterRecModal('${esc(r.id)}')`}">✏ Edit</button>
            <button class="btn btn-xs btn-red" type="button" onclick="window.AstrolabePipeline.deleteMasterRec('${esc(r.id)}')">Del</button>
          </div>
        </td>
      </tr>`).join("");
      return hdr + renderTableWrap(["Master Sr. No.", "Client / Place", "Form Type", "Details / Ref", "Actions"], rows);
    }

    // 8. MY STRATEGY DEPLOYED DB (STR-1001, STR-1002... — OLD RECORDS ALWAYS REMAIN UNTOUCHED!)
    if (filter === "my_strategy") {
      const list = (st.myStrategiesDb || []).filter((r) => match([r.srNo, r.fullName, r.recordType, r.sourceSrNo, r.chartBasis, r.referenceBook, r.predictionCommand, r.remediesCommand]));
      const hdr = `<div class="card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;background:#f5f0ff;border:1.5px solid #5e35b1;">
        <div><strong style="color:#4527a0;">🧠 My Strategy DB (Deployed Reports · Sr. No. STR-1001+)</strong><br/><small style="color:#4a3f66;">Every deployed strategy saves as a <strong>NEW</strong> record with custom Chart Calculation Basis, Reference Book/Records, Prediction Command &amp; Remedies Command. <strong>Original records remain untouched.</strong></small></div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          <button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.openMyStrategyModal('KUNDLI',{fullName:'New Strategy Subject'})">🧠 + Kundli Strategy</button>
          <button class="btn btn-xs btn-brown" type="button" onclick="window.AstrolabePipeline.openMyStrategyModal('VASTU',{fullName:'New Vastu Subject'})">🧠 + Vastu Strategy</button>
          <button class="btn btn-xs btn-blue" type="button" onclick="window.AstrolabePipeline.openMyStrategyModal('PALMISTRY',{fullName:'New Palm Subject'})">🧠 + Palmistry</button>
          <button class="btn btn-xs btn-outline" type="button" onclick="window.AstrolabePipeline.openMyStrategyModal('NUMEROLOGY',{fullName:'New Numerology Subject'})">🧠 + Numerology</button>
        </div>
      </div>`;
      if (!list.length) return hdr + `<div class="card" style="text-align:center;">No Strategy reports deployed yet. Click <strong>🧠 My Strategy</strong> on any Kundli, Vastu, Palmistry, or Numerology record to deploy!</div>`;
      const rows = list.map((r) => `<tr>
        <td><strong style="color:#4527a0;font-size:0.86rem;">${esc(r.srNo)}</strong><br/><small>From: ${esc(r.sourceSrNo || "Direct")}</small></td>
        <td><strong>${esc(r.fullName)}</strong><br/><span class="badge b-blue">${esc(r.recordType)}</span></td>
        <td><small><strong>Basis:</strong> ${esc(r.chartBasis)}<br/><strong>Ref:</strong> ${esc(r.referenceBook)}</small></td>
        <td><small><strong>Prediction Cmd:</strong> ${esc(String(r.predictionCommand || "").slice(0, 90))}${String(r.predictionCommand || "").length > 90 ? "…" : ""}<br/><strong>Remedies Cmd:</strong> ${esc(String(r.remediesCommand || "").slice(0, 90))}${String(r.remediesCommand || "").length > 90 ? "…" : ""}</small></td>
        <td>
          <div style="display:flex;flex-wrap:wrap;gap:4px;">
            <button class="btn btn-xs btn-green" type="button" onclick="window.AstrolabePipeline.openStrategyPdfById('${esc(r.id)}')">📄 Open PDF</button>
            <button class="btn btn-xs btn-blue" type="button" onclick="window.AstrolabePipeline.cloneStrategyById('${esc(r.id)}')">🚀 Deploy New</button>
            <button class="btn btn-xs btn-red" type="button" onclick="window.AstrolabePipeline.deleteStrategy('${esc(r.id)}')">Del</button>
          </div>
        </td>
      </tr>`).join("");
      return hdr + renderTableWrap(["Strategy Sr. No.", "Client / Type", "Basis & Reference Book", "Prediction & Remedies Commands", "Actions"], rows);
    }

    // 9. WHATSAPP MESSAGES OUTBOX & ACTIVATION LOG
    if (filter === "whatsapp_logs") {
      const ws = st.whatsappSettings || { enabled: true, autoLaunch: true };
      const isOn = Boolean(ws.enabled && ws.autoLaunch);
      const allLogs = st.whatsappLogsDb || [];
      const list = allLogs.filter((l) => match([l.personName, l.phone, l.registryCode, l.ticketNumber, l.type, l.status, l.message]));
      const sentCnt = allLogs.filter((l) => l.status === "SENT").length;
      const readyCnt = allLogs.length - sentCnt;
      const hdr = `<div class="card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;background:${isOn ? "#e8f5e9" : "#fff3e0"};border:1.5px solid ${isOn ? "#1b8a4e" : "#d97706"};">
        <div>
          <strong style="color:${isOn ? "#1b5e20" : "#b45309"};">💬 WhatsApp Messages: ${isOn ? "ACTIVATED (Auto-Launch ON)" : "PAUSED (Manual Send)"}</strong><br/>
          <small style="color:#4e342e;">Total: <strong>${allLogs.length}</strong> · Sent: <strong style="color:#1b8a4e;">${sentCnt}</strong> · Ready to Send: <strong style="color:#c62828;">${readyCnt}</strong> · Auto-opens WhatsApp Web/App pre-filled whenever payment is confirmed, code issued, remedy starts, or expired.</small>
        </div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          <button class="btn btn-xs ${isOn ? "btn-red" : "btn-green"}" type="button" onclick="window.AstrolabePipeline.toggleWaActive(${isOn ? "false" : "true"})">${isOn ? "⏸ Pause Auto-Launch" : "▶ Activate WhatsApp Auto-Launch"}</button>
        </div>
      </div>`;
      if (!list.length) return hdr + `<div class="card" style="text-align:center;">No WhatsApp messages logged yet. Confirm a payment or click <strong>WA</strong> on any Master DB card to queue &amp; send.</div>`;
      const rows = list.map((l) => {
        const dt = l.createdAtMillis ? new Date(l.createdAtMillis).toLocaleString("en-IN", { day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit" }) : "—";
        const preview = String(l.message || "").replace(/\s+/g, " ").slice(0, 95);
        return `<tr>
          <td><small>${esc(dt)}</small></td>
          <td><strong>${esc(l.personName)}</strong><br/><small>📞 ${esc(l.phone || "—")}</small></td>
          <td><span class="badge b-blue">${esc(l.type || "UPDATE")}</span>${l.ticketNumber ? `<br/><small>🎫 ${esc(l.ticketNumber)}</small>` : ""}</td>
          <td>${l.registryCode ? `<strong style="color:#0f3a6e;">${esc(l.registryCode)}</strong> <button class="btn btn-xs btn-outline" style="padding:1px 5px;min-height:22px;" type="button" onclick="navigator.clipboard?.writeText('${esc(l.registryCode)}').then(()=>window.toast?.('Copied ${esc(l.registryCode)}'))">📋</button>` : "—"}</td>
          <td><small>${esc(preview)}${String(l.message || "").length > 95 ? "…" : ""}</small></td>
          <td><span class="badge ${l.status === "SENT" ? "b-green" : "b-yellow"}">${esc(l.status)}</span></td>
          <td>
            <div style="display:flex;flex-wrap:wrap;gap:4px;">
              <button class="btn btn-xs btn-green" type="button" onclick="window.AstrolabePipeline.openWaFromLog('${esc(l.id)}')">📲 Open WA</button>
              ${l.status !== "SENT" ? `<button class="btn btn-xs btn-blue" type="button" onclick="window.AstrolabePipeline.markWaLogSent('${esc(l.id)}')">✓ Mark Sent</button>` : ""}
              <button class="btn btn-xs btn-red" type="button" onclick="window.AstrolabePipeline.deleteWaLog('${esc(l.id)}')">Del</button>
            </div>
          </td>
        </tr>`;
      }).join("");
      return hdr + renderTableWrap(["Time", "Client / Phone", "Type / Ticket", "Reg Code", "Message Preview", "Status", "Actions"], rows);
    }

    // 10. PUBLIC "ANY QUESTION" -> NEW QUERY DB
    if (filter === "new_query") {
      const allQ = st.newQueryDb || [];
      const list = allQ.filter((x) => match([x.ticketNo, x.ticketNumber, x.name, x.contactNumber, x.phone, x.details, x.status]));
      const openCnt = allQ.filter((x) => x.status !== "RESOLVED").length;
      const hdr = `<div class="card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;background:#eef5ff;border:1.5px solid #1e6cb3;">
        <div><strong style="color:#0f3a6e;">❓ Public "Any Question" — New Query DB</strong><br/><small style="color:#365475;">Total: <strong>${allQ.length}</strong> · Open: <strong style="color:#c62828;">${openCnt}</strong> · Separate database created when visitors submit the "Any Question" button on the public website.</small></div>
      </div>`;
      if (!list.length) return hdr + `<div class="card" style="text-align:center;">No public queries yet. Visitors clicking <strong>Any Question</strong> on the public site appear here automatically.</div>`;
      const rows = list.map((x) => {
        const dt = x.createdAtMillis ? new Date(x.createdAtMillis).toLocaleString("en-IN", { day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit" }) : "—";
        const isOpen = x.status !== "RESOLVED";
        const tkt = x.ticketNo || x.ticketNumber || "QRY";
        const ph = x.contactNumber || x.phone || "";
        return `<tr>
          <td><strong>${esc(tkt)}</strong><br/><small>${esc(dt)}</small></td>
          <td><strong>${esc(x.name || "Visitor")}</strong><br/><small>📞 ${esc(ph || "—")}</small></td>
          <td style="max-width:340px;">${esc(x.details || "—")}</td>
          <td><span class="badge ${isOpen ? "b-red" : "b-green"}">${esc(x.status || "OPEN")}</span></td>
          <td>
            <div style="display:flex;flex-wrap:wrap;gap:4px;">
              ${ph ? `<button class="btn btn-xs btn-green" type="button" onclick="window.open('${esc(D.buildWhatsAppHref(ph, `Namaste ${x.name || ""}, regarding your Astrolab△E query (${tkt}): `))}','_blank','noopener')">📲 WA Reply</button>` : ""}
              <button class="btn btn-xs ${isOpen ? "btn-blue" : "btn-outline"}" type="button" onclick="window.AstrolabePipeline.resolveQuery('${esc(x.id)}','${isOpen ? "RESOLVED" : "OPEN"}')">${isOpen ? "✓ Resolve" : "Reopen"}</button>
            </div>
          </td>
        </tr>`;
      }).join("");
      return hdr + renderTableWrap(["Ticket / Time", "Name & Contact", "Query Details", "Status", "Actions"], rows);
    }

    // 11. CLIENT SITE "ANY PROBLEM" -> NEW CLIENT PROBLEM DB
    if (filter === "new_client_problem") {
      const allP = st.newClientProblemDb || [];
      const list = allP.filter((x) => match([x.ticketNo, x.ticketNumber, x.clientName, x.clientEmail, x.phone, x.groupId, x.details, x.status]));
      const openCnt = allP.filter((x) => x.status !== "RESOLVED").length;
      const hdr = `<div class="card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;background:#fff4f4;border:1.5px solid #c62828;">
        <div><strong style="color:#b71c1c;">⚠ Client "Any Problem" — New Client Problem DB</strong><br/><small style="color:#6d3333;">Total: <strong>${allP.length}</strong> · Open: <strong style="color:#c62828;">${openCnt}</strong> · Separate database created when registered clients click <strong>Any Problem</strong> on the client site.</small></div>
      </div>`;
      if (!list.length) return hdr + `<div class="card" style="text-align:center;">No client problems reported yet. Submissions from the client site <strong>Any Problem</strong> button appear here.</div>`;
      const rows = list.map((x) => {
        const dt = x.createdAtMillis ? new Date(x.createdAtMillis).toLocaleString("en-IN", { day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit" }) : "—";
        const isOpen = x.status !== "RESOLVED";
        const tkt = x.ticketNo || x.ticketNumber || "PRB";
        return `<tr>
          <td><strong>${esc(tkt)}</strong><br/><small>${esc(dt)}</small></td>
          <td><strong>${esc(x.clientName || "Client")}</strong><br/><small>✉ ${esc(x.clientEmail || "—")}</small>${x.phone ? `<br/><small>📞 ${esc(x.phone)}</small>` : ""}${x.groupId ? `<br/><small>Grp: ${esc(x.groupId)}</small>` : ""}</td>
          <td style="max-width:340px;">${esc(x.details || "—")}</td>
          <td><span class="badge ${isOpen ? "b-red" : "b-green"}">${esc(x.status || "OPEN")}</span></td>
          <td>
            <div style="display:flex;flex-wrap:wrap;gap:4px;">
              ${x.phone ? `<button class="btn btn-xs btn-green" type="button" onclick="window.open('${esc(D.buildWhatsAppHref(x.phone, `Namaste ${x.clientName || ""}, regarding your Astrolab△E support ticket (${tkt}): `))}','_blank','noopener')">📲 WA Reply</button>` : ""}
              <button class="btn btn-xs ${isOpen ? "btn-blue" : "btn-outline"}" type="button" onclick="window.AstrolabePipeline.resolveProblem('${esc(x.id)}','${isOpen ? "RESOLVED" : "OPEN"}')">${isOpen ? "✓ Resolve" : "Reopen"}</button>
            </div>
          </td>
        </tr>`;
      }).join("");
      return hdr + renderTableWrap(["Ticket / Time", "Client / Group", "Problem Details", "Status", "Actions"], rows);
    }

    return null;
  }

  function openAdvKunModal(inputObj) {
    const ADV = getAdv();
    if (!ADV) return alert("Advanced Kundli module not loaded.");
    const html = ADV.renderAdvancedKundliHtml(inputObj || {});
    const titleEl = document.getElementById("modalTitle");
    const bodyEl = document.getElementById("modalBody");
    const printBtn = document.getElementById("modalPrintBtn");
    const modal = document.getElementById("universalModal");
    if (!titleEl || !bodyEl || !modal) return;
    titleEl.textContent = `📘 Advanced Kundli Dossier — ${inputObj.fullName || inputObj.name || "Client"} (${inputObj.srNo || "MAS"})`;
    bodyEl.innerHTML = `<div class="notice ok" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
      <span><strong>Default: Rashi Basis (Whole Sign) · Lahiri Ayanamsha:</strong> Lagna (D1), Chandra (Moon), South Indian, D9 Navamsha, D10 Dashamsha, Sarvashtakavarga (337 Bindus), Real Vimshottari Mahadasha→Shukshma Dates, Live Sade Sati, Lal Kitab Palmistry &amp; 120-Month KP Predictions.</span>
      <div style="display:flex;gap:6px;flex-wrap:wrap;" data-pdf-exclude="1">
        <button class="btn btn-xs btn-green" type="button" onclick="window.handleModalPdfDownload && window.handleModalPdfDownload()">⬇ Download PDF</button>
        <button class="btn btn-xs btn-outline" type="button" onclick="window.print()">🖨 Print</button>
      </div>
    </div>` + html;
    if (printBtn) printBtn.classList.remove("hidden");
    modal.classList.remove("hidden");
  }

  function openMasterRecPdf(recId) {
    const D = getD(); const R = getR();
    const rec = (D.ensureWebState().masterRecordsDb || []).find((x) => x.id === recId);
    if (!rec) return;
    let html = "";
    if (rec.recordType === "KUNDLI") {
      const rpt = rec.savedReport || D.buildAndroidKundliReport({ ...rec, promoterId: rec.refName || "SELF" });
      html = R.renderAndroidKundliPdfHtml(rpt, Array.isArray(rec.tickedIds) ? rec.tickedIds : []);
    } else if (rec.recordType === "VASTU") {
      const picked = Array.isArray(rec.pickedItems) && rec.pickedItems.length
        ? rec.pickedItems
        : [{ typeId: "MAIN_ENTRY", degree: String(rec.entryDegree || 90), instanceNumber: 1 }];
      const rpt = rec.savedReport || D.buildAndroidVastuReport({
        name: rec.fullName, houseNo: rec.houseNo || "", floor: rec.floor || "Ground Floor", roadColony: rec.roadColony || "",
        city: rec.city || rec.place || "Chandigarh", state: rec.state || "", country: rec.country || "India", contactNumber: rec.phone || "",
        promoterId: rec.refName || "SELF"
      }, picked);
      html = R.renderAndroidVastuPdfHtml(rpt, Array.isArray(rec.tickedIds) ? rec.tickedIds : []);
    } else if (rec.recordType === "PALMISTRY") {
      const dom = rec.dominantHand || "Right (Active)";
      const label = rec.variety ? `${rec.fullName} (${rec.variety}${rec.focus ? ` · ${rec.focus}` : ""})` : rec.fullName;
      const seed = String(rec.fullName || "A").split("").reduce((a, c) => a + c.charCodeAt(0), 41) + (rec.focus ? rec.focus.length * 7 : 0);
      html = R.renderPalmistryHtml(D.buildPalmistryReport(label, dom, seed), rec.palmImageDataUrl || "");
    } else {
      html = R.renderNumerologyHtml(D.buildLoShuReport(rec.fullName, rec.dob || "1990-05-14", rec.phone || "9855892912", rec.gender || "Male", rec.numOpts || {}));
    }
    const extraBtn = rec.recordType === "KUNDLI"
      ? `<button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.openAdvKunById('${esc(rec.id)}')">📘 Open Advanced Kun</button>`
      : "";
    document.getElementById("modalTitle").textContent = `${rec.srNo} — ${rec.fullName} (${rec.recordType} PDF)`;
    document.getElementById("modalBody").innerHTML = `<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;margin-bottom:8px;" data-pdf-exclude="1">
      <span class="badge b-brown">Master DB Serial No.: ${esc(rec.srNo)}</span>
      <div style="display:flex;gap:6px;flex-wrap:wrap;">${extraBtn}<button class="btn btn-xs btn-green" type="button" onclick="window.handleModalPdfDownload && window.handleModalPdfDownload()">⬇ Download PDF</button><button class="btn btn-xs btn-outline" type="button" onclick="window.print()">🖨 Print</button></div>
    </div>` + html;
    document.getElementById("modalPrintBtn").classList.remove("hidden");
    document.getElementById("universalModal").classList.remove("hidden");
  }

  function openMasterRecModal(editId, defaultKind) {
    const D = getD();
    const st = D.ensureWebState();
    const ex = editId ? st.masterRecordsDb.find((x) => x.id === editId) : null;
    const kind = (ex && ex.recordType) || defaultKind || "KUNDLI";
    const tParts = typeof global.parseTime12Parts === "function"
      ? global.parseTime12Parts(ex ? ex.time : "08:30 AM")
      : { hour: "08", minute: "30", ampm: "AM" };
    const hrOpts = typeof global.buildHourOptions === "function"
      ? global.buildHourOptions(tParts.hour)
      : Array.from({ length: 12 }, (_, i) => { const v = String(i + 1).padStart(2, "0"); return `<option value="${v}" ${v === tParts.hour ? "selected" : ""}>${v} Hr</option>`; }).join("");
    const mnOpts = typeof global.buildMinuteOptions === "function"
      ? global.buildMinuteOptions(tParts.minute)
      : Array.from({ length: 60 }, (_, i) => { const v = String(i).padStart(2, "0"); return `<option value="${v}" ${v === tParts.minute ? "selected" : ""}>${v} Min</option>`; }).join("");
    const apOpts = typeof global.buildAmPmOptions === "function"
      ? global.buildAmPmOptions(tParts.ampm)
      : `<option value="AM" ${tParts.ampm === "AM" ? "selected" : ""}>AM</option><option value="PM" ${tParts.ampm === "PM" ? "selected" : ""}>PM</option>`;
    const initPlace = ex ? (ex.place || "Chandigarh, Chandigarh (UT), India") : "Chandigarh, Chandigarh (UT), India";
    document.getElementById("modalTitle").textContent = ex ? `Edit Master Record (${ex.srNo})` : `New Master DB Record (Auto MAS-1001+)`;
    document.getElementById("modalBody").innerHTML = `<form id="masRecForm" style="display:flex;flex-direction:column;gap:10px;">
      <div class="form-grid">
        <div class="field"><label>Record Type *</label><select id="mrType" class="input"><option value="KUNDLI" ${kind==="KUNDLI"?"selected":""}>Kundli</option><option value="VASTU" ${kind==="VASTU"?"selected":""}>Vastu</option><option value="PALMISTRY" ${kind==="PALMISTRY"?"selected":""}>Palmistry</option><option value="NUMEROLOGY" ${kind==="NUMEROLOGY"?"selected":""}>Numerology</option></select></div>
        <div class="field"><label>Full Name *</label><input id="mrName" class="input" required value="${esc(ex ? ex.fullName : "")}" /></div>
        <div class="field"><label>WhatsApp / Mobile</label><input id="mrPhone" class="input" value="${esc(ex ? ex.phone : "")}" /></div>
        <div class="field"><label>Date of Birth</label><input id="mrDob" type="date" class="input" value="${esc(ex ? ex.dob : "1990-05-14")}" /></div>
        <div class="field">
          <label>Birth Time (Hour : Min · AM/PM)</label>
          <div class="time-picker-row">
            <select id="mrHour" class="input" aria-label="Birth Hour">${hrOpts}</select>
            <select id="mrMin" class="input" aria-label="Birth Minute">${mnOpts}</select>
            <select id="mrAmPm" class="input" aria-label="AM or PM">${apOpts}</select>
          </div>
        </div>
        <div class="field" style="grid-column:span 2;">
          <label>Birth Place — India &amp; World Cities (540+ Cities) · Optional Lat / Lon / Timezone</label>
          <div class="latlon-row">
            <select id="mrScope" class="input" aria-label="City Region Filter">
              <option value="all">🌍 All (540+)</option>
              <option value="india">🇮🇳 India (418)</option>
              <option value="world">🌐 World (122)</option>
            </select>
            <div class="city-picker">
              <input id="mrPlace" class="input" autocomplete="off" value="${esc(initPlace)}" placeholder="Click or type India / World city..." />
              <div id="mrPlaceList" class="city-dropdown hidden"></div>
            </div>
          </div>
          <div class="time-picker-row" style="margin-top:6px;">
            <div><small style="font-size:0.68rem;font-weight:800;color:var(--dim);">Latitude (Optional)</small><input id="mrLat" class="input" type="number" step="0.0001" min="-90" max="90" value="${esc(ex && ex.latitude !== undefined ? ex.latitude : 30.7333)}" placeholder="e.g. 51.5074" /></div>
            <div><small style="font-size:0.68rem;font-weight:800;color:var(--dim);">Longitude (Optional)</small><input id="mrLon" class="input" type="number" step="0.0001" min="-180" max="180" value="${esc(ex && ex.longitude !== undefined ? ex.longitude : 76.7794)}" placeholder="e.g. -0.1278" /></div>
            <div><small style="font-size:0.68rem;font-weight:800;color:var(--dim);">Timezone (UTC Offset)</small><select id="mrTz" class="input" aria-label="Timezone">${global.AstrolabeCities ? global.AstrolabeCities.buildTimezoneOptions(ex && ex.tzOffsetMin !== undefined ? ex.tzOffsetMin : 330) : `<option value="330">UTC+05:30 (IST)</option>`}</select></div>
          </div>
          <div id="mrPlaceMeta" class="city-meta"></div>
        </div>
        <div class="field"><label>Main Entry Deg (Quick Fallback)</label><input id="mrDeg" class="input" type="number" min="0" max="359" value="${esc(ex ? (ex.entryDegree || 90) : 90)}" /></div>
        <div class="field" style="display:flex;align-items:flex-end;"><button type="button" class="btn btn-sm btn-blue" style="width:100%;" onclick="window.openVastuTreatmentForm && window.openVastuTreatmentForm('', true, '${esc(ex && ex.recordType === "VASTU" ? ex.id : "")}')">🏛 Open Full 27-Item Vastu Form</button></div>
        <div class="field"><label>Gender</label><select id="mrGender" class="input"><option ${ex?.gender==="Male"?"selected":""}>Male</option><option ${ex?.gender==="Female"?"selected":""}>Female</option></select></div>
        <div class="field"><label>Ref Name (SELF if Direct/Ad/Podcast) *</label><input id="mrRefName" class="input" required value="${esc(ex ? (ex.refName || "SELF") : "SELF")}" /></div>
        <div class="field"><label>Ref Number (SELF if Direct/Ad/Podcast) *</label><input id="mrRefPhone" class="input" required value="${esc(ex ? (ex.refPhone || "SELF") : "SELF")}" /></div>
      </div>
      <div style="display:flex;justify-content:flex-end;gap:8px;">
        <button type="button" class="btn btn-outline" onclick="closeModal()">Cancel</button>
        <button type="submit" class="btn btn-brown">${ex ? "Save Changes" : "💾 Save & Pop Up PDF (MAS-Sr.No.)"}</button>
      </div>
    </form>`;
    document.getElementById("modalPrintBtn").classList.add("hidden");
    document.getElementById("universalModal").classList.remove("hidden");
    if (typeof global.attachCityPicker === "function") {
      global.attachCityPicker("mrPlace", "mrPlaceList", "mrPlaceMeta", "mrLat", "mrLon", "mrTz", "mrScope");
    }
    document.getElementById("masRecForm").onsubmit = (ev) => {
      ev.preventDefault();
      const mrTime = typeof global.formatTime12 === "function"
        ? global.formatTime12(document.getElementById("mrHour").value, document.getElementById("mrMin").value, document.getElementById("mrAmPm").value)
        : `${document.getElementById("mrHour").value}:${document.getElementById("mrMin").value} ${document.getElementById("mrAmPm").value}`;
      const latRaw = document.getElementById("mrLat").value.trim();
      const lonRaw = document.getElementById("mrLon").value.trim();
      const tzRaw = document.getElementById("mrTz").value.trim();
      const saved = D.saveMasterDirectRecord({
        id: ex ? ex.id : undefined,
        recordType: document.getElementById("mrType").value,
        fullName: document.getElementById("mrName").value.trim(),
        phone: document.getElementById("mrPhone").value.trim(),
        dob: document.getElementById("mrDob").value,
        time: mrTime,
        place: document.getElementById("mrPlace").value.trim(),
        latitude: (latRaw !== "" && !isNaN(Number(latRaw))) ? Number(latRaw) : 30.7333,
        longitude: (lonRaw !== "" && !isNaN(Number(lonRaw))) ? Number(lonRaw) : 76.7794,
        tzOffsetMin: (tzRaw !== "" && !isNaN(Number(tzRaw))) ? Number(tzRaw) : 330,
        entryDegree: Number(document.getElementById("mrDeg").value) || 90,
        gender: document.getElementById("mrGender").value,
        refName: document.getElementById("mrRefName").value.trim() || "SELF",
        refPhone: document.getElementById("mrRefPhone").value.trim() || "SELF"
      });
      if (typeof global.syncMasterDirectRecordToCloud === "function") {
        global.syncMasterDirectRecordToCloud(saved).catch(() => {});
      }
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
      if (typeof global.renderAddDataTab === "function") global.renderAddDataTab();
      openMasterRecPdf(saved.id);
    };
  }

  function renderStrategyReportHtml(rec) {
    const D = getD(); const R = getR();
    const type = String(rec.recordType || "KUNDLI").toUpperCase();
    const seed = String(rec.fullName || "A").split("").reduce((a, c) => a + c.charCodeAt(0), 37) + Number(String(rec.srNo || "1").replace(/\D/g, "")) % 97;
    let baseReportHtml = "";
    if (type === "KUNDLI") {
      baseReportHtml = R.renderAndroidKundliPdfHtml(D.buildAndroidKundliReport({
        fullName: rec.fullName, dob: rec.dob || "1990-05-14", time: rec.time || "09:30 AM",
        place: rec.place || "Chandigarh, India", gender: rec.gender || "Male",
        latitude: rec.latitude, longitude: rec.longitude, tzOffsetMin: rec.tzOffsetMin,
        promoterId: "STRATEGY"
      }), []);
    } else if (type === "VASTU") {
      const picked = Array.isArray(rec.pickedItems) && rec.pickedItems.length
        ? rec.pickedItems
        : [{ typeId: "MAIN_ENTRY", degree: String(rec.entryDegree || 90), instanceNumber: 1 }];
      baseReportHtml = R.renderAndroidVastuPdfHtml(D.buildAndroidVastuReport({
        name: rec.fullName, houseNo: rec.houseNo || "", floor: rec.floor || "Ground Floor", roadColony: rec.roadColony || "",
        city: rec.city || rec.place || "Chandigarh, India", state: rec.state || "", country: rec.country || "India",
        contactNumber: rec.phone || "", promoterId: "STRATEGY"
      }, picked), []);
    } else if (type === "PALMISTRY") {
      baseReportHtml = R.renderPalmistryHtml(D.buildPalmistryReport(rec.fullName, rec.gender === "Female" ? "Left (Active)" : "Right (Active)", seed), "");
    } else {
      baseReportHtml = R.renderNumerologyHtml(D.buildLoShuReport(rec.fullName, rec.dob || "1990-05-14", rec.phone || "9855892912", rec.gender || "Male"));
    }

    const predPoints = String(rec.predictionCommand || "").split(/[.\n;]+/).map((s) => s.trim()).filter(Boolean);
    const remPoints = String(rec.remediesCommand || "").split(/[.\n;]+/).map((s) => s.trim()).filter(Boolean);
    const banner = `<div style="border:2px solid #4527a0;border-radius:14px;background:linear-gradient(135deg,#f7f3ff,#fffdf7);padding:14px 16px;margin-bottom:14px;">
      <div style="display:flex;justify-content:space-between;align-items:flex-start;flex-wrap:wrap;gap:8px;border-bottom:1.5px solid #d1c4e9;padding-bottom:8px;margin-bottom:10px;">
        <div>
          <div style="font-size:0.72rem;font-weight:900;color:#4527a0;letter-spacing:0.6px;text-transform:uppercase;">Astrolab△E · Custom My Strategy Deployed Report</div>
          <h3 style="margin:2px 0;color:#2e1a66;font-size:1.15rem;">🧠 ${esc(rec.srNo)} — ${esc(rec.fullName)} (${esc(type)})</h3>
          <small style="color:#5d4e80;">Source Record: <strong>${esc(rec.sourceLabel || rec.sourceSrNo || "Original")}</strong> · <em>Original record preserved untouched in Master DB</em></small>
        </div>
        <div style="text-align:right;font-size:0.74rem;color:#4a3f66;">
          <div><strong>Deployed:</strong> ${new Date(rec.createdAtMillis || Date.now()).toLocaleString("en-IN")}</div>
          <div>${esc(rec.dob || "")} ${esc(rec.time || "")} · ${esc(rec.place || "")}</div>
        </div>
      </div>
      <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,220px),1fr));gap:10px;font-size:0.82rem;">
        <div style="background:#fff;border:1px solid #d1c4e9;border-radius:10px;padding:9px;">
          <div style="font-size:0.7rem;font-weight:900;color:#4527a0;text-transform:uppercase;">Chart Calculation Basis</div>
          <div style="font-weight:800;color:#2d1b10;margin-top:3px;">${esc(rec.chartBasis)}</div>
        </div>
        <div style="background:#fff;border:1px solid #d1c4e9;border-radius:10px;padding:9px;">
          <div style="font-size:0.7rem;font-weight:900;color:#4527a0;text-transform:uppercase;">Reference Book / Set of Records</div>
          <div style="font-weight:800;color:#2d1b10;margin-top:3px;">${esc(rec.referenceBook)}</div>
        </div>
      </div>
      <div style="display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,240px),1fr));gap:10px;margin-top:10px;font-size:0.81rem;">
        <div style="background:#eef5ff;border:1px solid #90caf9;border-radius:10px;padding:10px;">
          <div style="font-size:0.7rem;font-weight:900;color:#0d47a1;text-transform:uppercase;margin-bottom:4px;">Prediction Command Applied</div>
          <div style="color:#1b2c44;margin-bottom:6px;">${esc(rec.predictionCommand)}</div>
          <ul style="margin:0;padding-left:16px;color:#0f3a6e;">
            ${(predPoints.length ? predPoints : ["Applied custom analytical rule set"]).map((p) => `<li><strong>Executed Rule:</strong> ${esc(p)}</li>`).join("")}
          </ul>
        </div>
        <div style="background:#eefaf2;border:1px solid #81c784;border-radius:10px;padding:10px;">
          <div style="font-size:0.7rem;font-weight:900;color:#1b5e20;text-transform:uppercase;margin-bottom:4px;">Remedies Command Applied</div>
          <div style="color:#1e3a28;margin-bottom:6px;">${esc(rec.remediesCommand)}</div>
          <ul style="margin:0;padding-left:16px;color:#1b5e20;">
            ${(remPoints.length ? remPoints : ["Applied custom karmic remedy sequence"]).map((p) => `<li><strong>Prescribed Action:</strong> ${esc(p)}</li>`).join("")}
          </ul>
        </div>
      </div>
    </div>`;
    return banner + baseReportHtml;
  }

  function openStrategyPdfById(strategyId) {
    const D = getD();
    const rec = (D.ensureWebState().myStrategiesDb || []).find((x) => x.id === strategyId);
    if (!rec) return alert("Strategy record not found.");
    const titleEl = document.getElementById("modalTitle");
    const bodyEl = document.getElementById("modalBody");
    const printBtn = document.getElementById("modalPrintBtn");
    const modal = document.getElementById("universalModal");
    if (!titleEl || !bodyEl || !modal) return;
    titleEl.textContent = `🧠 ${rec.srNo} — ${rec.fullName} (${rec.recordType} Strategy PDF)`;
    const advBtn = rec.recordType === "KUNDLI"
      ? `<button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.openAdvKunFromStrategy('${esc(rec.id)}')">📘 Advanced Kun View</button>`
      : "";
    bodyEl.innerHTML = `<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;margin-bottom:8px;" data-pdf-exclude="1">
      <span class="badge b-green">✓ Saved as NEW Record: ${esc(rec.srNo)} (Original untouched!)</span>
      <div style="display:flex;gap:6px;flex-wrap:wrap;">${advBtn}<button class="btn btn-xs btn-green" type="button" onclick="window.handleModalPdfDownload && window.handleModalPdfDownload()">⬇ Download PDF</button><button class="btn btn-xs btn-outline" type="button" onclick="window.print()">🖨 Print</button></div>
    </div>` + renderStrategyReportHtml(rec);
    if (printBtn) printBtn.classList.remove("hidden");
    modal.classList.remove("hidden");
  }

  function openMyStrategyModal(recordTypeRaw, sourceObj) {
    const D = getD();
    const recordType = String(recordTypeRaw || (sourceObj && sourceObj.recordType) || "KUNDLI").trim().toUpperCase();
    const presets = (D.STRATEGY_PRESETS && D.STRATEGY_PRESETS[recordType]) || D.STRATEGY_PRESETS.KUNDLI;
    const src = sourceObj ? JSON.parse(JSON.stringify(sourceObj)) : {};
    const srcName = src.fullName || src.personName || src.name || "Client";
    const srcSr = src.sourceSrNo || src.srNo || src.id || "Original";
    const srcDob = src.dob || src.birthDate || (String(src.birthDetails || "").match(/\d{4}-\d{2}-\d{2}/) || ["1990-05-14"])[0];
    const srcTime = src.time || src.birthTime || "09:30 AM";
    const srcPlace = src.place || src.birthPlace || src.city || "Chandigarh, India";
    const srcPhone = src.phone || src.phoneNumber || src.whatsappNumber || "";
    const srcGender = src.gender || "Male";
    const srcDeg = Number.isFinite(Number(src.entryDegree)) ? Number(src.entryDegree) : 90;

    const basisOpts = presets.chartBases.map((b) => `<option value="${esc(b)}">${esc(b)}</option>`).join("") + `<option value="__CUSTOM__">Custom Basis (Type Below)</option>`;
    const refOpts = presets.referenceBooks.map((b) => `<option value="${esc(b)}">${esc(b)}</option>`).join("") + `<option value="__CUSTOM__">Custom Reference Book / Record Set (Type Below)</option>`;

    document.getElementById("modalTitle").textContent = `🧠 My Strategy — ${recordType} (${srcName})`;
    document.getElementById("modalBody").innerHTML = `<div class="notice" style="background:#f5f0ff;border-color:#7e57c2;color:#311b92;">
      <strong>Non-Destructive Strategy Deploy:</strong> Configure your custom analysis rules below and press <strong>🚀 Deploy</strong>. The report generates, pops up immediately as a PDF, and saves as a <strong>NEW</strong> record inside <strong>My Strategy DB (STR-1001+)</strong>. The original record (<strong>${esc(srcSr)}</strong>) stays completely untouched!
    </div>
    <form id="myStrategyForm" style="display:flex;flex-direction:column;gap:10px;">
      <div class="form-grid">
        <div class="field"><label>Science / Type</label><input class="input" value="${esc(recordType)}" readonly /></div>
        <div class="field"><label>Client / Subject Name *</label><input id="msName" class="input" required value="${esc(srcName)}" /></div>
        <div class="field"><label>DOB</label><input id="msDob" type="date" class="input" value="${esc(srcDob)}" /></div>
        <div class="field"><label>Birth Time</label><input id="msTime" class="input" value="${esc(srcTime)}" /></div>
        <div class="field"><label>City / Place</label><input id="msPlace" class="input" value="${esc(srcPlace)}" /></div>
        <div class="field"><label>Mobile / Main Entry Deg</label><input id="msPhone" class="input" value="${esc(srcPhone)}" placeholder="Phone (optional)" /></div>
      </div>
      <div class="field">
        <label>1. Chart Calculation Basis *</label>
        <select id="msBasisSel" class="input">${basisOpts}</select>
        <input id="msBasisCustom" class="input" style="margin-top:5px;" value="${esc(src.chartBasis || presets.chartBases[0])}" placeholder="Edit or enter custom chart calculation basis..." />
      </div>
      <div class="field">
        <label>2. Reference Book or Set of Records *</label>
        <select id="msRefSel" class="input">${refOpts}</select>
        <input id="msRefCustom" class="input" style="margin-top:5px;" value="${esc(src.referenceBook || presets.referenceBooks[0])}" placeholder="Enter classical book(s) or custom record set notes..." />
      </div>
      <div class="field">
        <label>3. Prediction Command *</label>
        <textarea id="msPredCmd" class="input" rows="3" required placeholder="Exact instructions for generating predictions...">${esc(src.predictionCommand || presets.defaultPrediction)}</textarea>
      </div>
      <div class="field">
        <label>4. Remedies Command *</label>
        <textarea id="msRemCmd" class="input" rows="3" required placeholder="Exact instructions for generating remedies...">${esc(src.remediesCommand || presets.defaultRemedies)}</textarea>
      </div>
      <div style="display:flex;justify-content:flex-end;gap:8px;flex-wrap:wrap;">
        <button type="button" class="btn btn-outline" onclick="closeModal()">Cancel</button>
        <button type="submit" class="btn btn-green">🚀 Deploy (Generate, Pop Up &amp; Save as New)</button>
      </div>
    </form>`;
    document.getElementById("modalPrintBtn").classList.add("hidden");
    document.getElementById("universalModal").classList.remove("hidden");

    document.getElementById("msBasisSel").onchange = (e) => {
      if (e.target.value !== "__CUSTOM__") document.getElementById("msBasisCustom").value = e.target.value;
    };
    document.getElementById("msRefSel").onchange = (e) => {
      if (e.target.value !== "__CUSTOM__") document.getElementById("msRefCustom").value = e.target.value;
    };
    document.getElementById("myStrategyForm").onsubmit = (ev) => {
      ev.preventDefault();
      const saved = D.deployMyStrategy({
        recordType,
        sourceId: src.sourceId || src.id || "",
        sourceSrNo: srcSr,
        sourceLabel: `${srcName} (${srcSr})`,
        fullName: document.getElementById("msName").value.trim(),
        phone: document.getElementById("msPhone").value.trim(),
        dob: document.getElementById("msDob").value,
        time: document.getElementById("msTime").value.trim(),
        place: document.getElementById("msPlace").value.trim(),
        gender: srcGender,
        entryDegree: srcDeg,
        chartBasis: document.getElementById("msBasisCustom").value.trim(),
        referenceBook: document.getElementById("msRefCustom").value.trim(),
        predictionCommand: document.getElementById("msPredCmd").value.trim(),
        remediesCommand: document.getElementById("msRemCmd").value.trim()
      });
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
      openStrategyPdfById(saved.id);
    };
  }

  function openEditRequestModal(entryId, srNo, requesterEmail, requesterName, phone) {
    document.getElementById("modalTitle").textContent = "🎫 Request Edit (Ticket)";
    document.getElementById("modalBody").innerHTML = `<div class="notice"><strong>Client records are locked after saving.</strong> Specify the exact correction you need before your remedy duration completes. Our team reviews requests in the <strong>Edit Requested</strong> Master DB.</div>
      <form id="editReqForm" style="display:flex;flex-direction:column;gap:9px;">
        <div class="field"><label>Please Specify Changes Required *</label><textarea id="erReason" class="input" rows="4" required placeholder="e.g. Correct birth time from 8:30 AM to 8:15 AM for Sr. No. 101a..."></textarea></div>
        <div style="display:flex;justify-content:flex-end;gap:8px;">
          <button type="button" class="btn btn-outline" onclick="closeModal()">Cancel</button>
          <button type="submit" class="btn btn-gold">🎫 Submit Edit Request Ticket</button>
        </div>
      </form>`;
    document.getElementById("modalPrintBtn").classList.add("hidden");
    document.getElementById("universalModal").classList.remove("hidden");
    document.getElementById("editReqForm").onsubmit = (ev) => {
      ev.preventDefault();
      const res = getD().createEditRequestTicket({ entryId, srNo, requesterEmail, requesterName, phone, reason: document.getElementById("erReason").value });
      if (!res.ok) return alert(res.error);
      document.getElementById("modalBody").innerHTML = `<div class="notice ok">✓ Edit Request Ticket <strong>${esc(res.ticket.ticketNumber)}</strong> submitted to Master DB (<strong>Edit Requested</strong>)!</div><button class="btn btn-brown" type="button" onclick="closeModal()">Done</button>`;
    };
  }

  function renderClientSuvicharJaapCard(activeEmail, pkgEndMillis) {
    const D = getD();
    if (!D) return "";
    const st = D.ensureWebState();
    const key = String(activeEmail || "guest").trim().toLowerCase();
    const rec = st.suvicharJaapDb.find((x) => x.ownerKey === key) || { suvicharActive: false, suvicharDharma: "ALL", jaapActive: false, jaapReligion: "HINDU", jaapTotalCounts: 0, jaapLogs: [] };
    const opts = D.DHARMA_OPTIONS.map((d) => `<option value="${esc(d.id)}" ${rec.suvicharDharma === d.id ? "selected" : ""}>${d.icon} ${esc(d.label)}</option>`).join("");
    const jOpts = D.DHARMA_OPTIONS.map((d) => `<option value="${esc(d.id)}" ${rec.jaapReligion === d.id ? "selected" : ""}>${d.icon} ${esc(d.label)}</option>`).join("");
    return `<div class="card" style="background:#fffdf7;border:1.5px solid #d97706;">
      <h4 style="color:#5c3522;margin-bottom:6px;">🌅 Daily Suvichar (9:00 AM) &amp; 📿 Daily Jaap (9:00 AM &amp; 7:00 PM)</h4>
      <div class="grid-2">
        <div style="background:#fff8e1;border:1px solid #d97706;border-radius:10px;padding:9px;">
          <strong style="font-size:0.82rem;">9:00 AM Daily Suvichar</strong>
          <select id="clSuvDharma" class="input" style="margin:5px 0;min-height:36px;font-size:0.78rem;">${opts}</select>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button class="btn btn-xs btn-green" type="button" onclick="window.AstrolabePipeline.toggleClientSuv('${esc(key)}',true)">Activate</button>
            <button class="btn btn-xs btn-outline" type="button" onclick="window.AstrolabePipeline.toggleClientSuv('${esc(key)}',false)">Deactivate</button>
            <span class="badge ${rec.suvicharActive ? "b-green" : "b-red"}">${rec.suvicharActive ? "ON" : "OFF"}</span>
          </div>
          <div style="font-size:0.73rem;color:#4e342e;margin-top:5px;font-style:italic;">"${esc(D.SUVICHAR_BY_DHARMA[rec.suvicharDharma] || D.SUVICHAR_BY_DHARMA.ALL)}"</div>
        </div>
        <div style="background:#eef5ff;border:1px solid #1565c0;border-radius:10px;padding:9px;">
          <strong style="font-size:0.82rem;">9 AM &amp; 7 PM Daily Jaap Video &amp; Counter</strong>
          <select id="clJaapRel" class="input" style="margin:5px 0;min-height:36px;font-size:0.78rem;">${jOpts}</select>
          <div style="display:flex;gap:6px;flex-wrap:wrap;">
            <button class="btn btn-xs btn-green" type="button" onclick="window.AstrolabePipeline.toggleClientJaap('${esc(key)}',true,${Number(pkgEndMillis) || 0})">Activate</button>
            <button class="btn btn-xs btn-outline" type="button" onclick="window.AstrolabePipeline.toggleClientJaap('${esc(key)}',false,${Number(pkgEndMillis) || 0})">Deactivate</button>
            <span class="badge ${rec.jaapActive ? "b-green" : "b-red"}">${rec.jaapActive ? "ON" : "OFF"}</span>
          </div>
          <div style="font-size:0.74rem;margin-top:5px;font-weight:800;color:#0f3a6e;">Total Logged: ${esc(rec.jaapTotalCounts || 0)} (${(rec.jaapLogs || []).length} sessions)</div>
        </div>
      </div>
    </div>`;
  }

  function tick24hClocks() {
    const now = Date.now();
    document.querySelectorAll("[data-reg24-start]").forEach((el) => {
      const start = Number(el.dataset.reg24Start) || 0;
      const info = format24hLeft(start, now);
      el.textContent = info.text;
      el.classList.toggle("exp", info.expired);
    });
  }
  setInterval(tick24hClocks, 1000);

  global.AstrolabePipeline = {
    buildConfirmedWhatsAppMsg,
    buildExpiredWaMsg,
    renderPipelineDbView,
    openAdvKunModal,
    openMasterRecPdf,
    openMasterRecModal,
    openEditRequestModal,
    renderClientSuvicharJaapCard,
    setRepeatTab: (t) => { repeatTopTab = t; if (typeof global.refreshMdbView === "function") global.refreshMdbView(); },
    setRepeatSubTab: (t) => { repeatSubTab = t; if (typeof global.refreshMdbView === "function") global.refreshMdbView(); },
    fillSlotDemo: (entryId) => {
      const res = getD().assignNextReservedSlot(entryId, "KUNDLI", "Member Record", "");
      if (!res.ok) return alert(res.error);
      alert(`✓ Assigned Sr. No.: ${res.assignedSrNo}\nRemaining Pending Slots: ${res.pendingSlots.length ? res.pendingSlots.join(", ") : "NONE — Shifted to Repeat Remedy Waiting!"}`);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    },
    resendRegWa: (entryId) => {
      const st = getD().ensureWebState();
      const e = st.entries.find((x) => x.id === entryId);
      const reg = st.newRegistryDb.find((r) => r.entryId === entryId);
      if (e && typeof global.openWaNoticeModal === "function") {
        global.openWaNoticeModal(
          `Registration Code — ${e.personName}`,
          e.phoneNumber,
          buildConfirmedWhatsAppMsg(e, reg, false),
          "Send Registration Code + 24h Instructions + Daily Suvichar & Jaap Links:",
          { entryId: e.id, ticketNumber: e.ticketNumber || "", registryCode: (reg && reg.registryCode) || e.registryCode || "", personName: e.personName, type: "REG_CODE_RESEND" }
        );
      }
    },
    tickRemedyStart: (waitingId, checked) => {
      if (!checked) return;
      const res = getD().markRemedyStarted(waitingId);
      if (!res.ok) return alert(res.error);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
      if (res.entry && typeof global.openWaNoticeModal === "function") {
        global.openWaNoticeModal(
          `Remedy Started — ${res.entry.personName}`,
          res.entry.phoneNumber,
          buildConfirmedWhatsAppMsg(res.entry, null, true),
          "✓ Remedy Started & Solution Clock Running! Send WhatsApp with Suvichar & Jaap links:",
          { entryId: res.entry.id, ticketNumber: res.entry.ticketNumber || "", registryCode: res.entry.registryCode || "", personName: res.entry.personName, type: "REMEDY_STARTED" }
        );
      }
    },
    resendRemedyWa: (waitingId) => {
      const st = getD().ensureWebState();
      const w = st.repeatRemedyWaitingDb.find((x) => x.id === waitingId);
      const e = w ? st.entries.find((x) => x.id === w.entryId) : null;
      if (e && typeof global.openWaNoticeModal === "function") {
        global.openWaNoticeModal(
          `Remedy Started — ${e.personName}`,
          e.phoneNumber,
          buildConfirmedWhatsAppMsg(e, null, true),
          "Resend Remedy Started WhatsApp message:",
          { entryId: e.id, ticketNumber: e.ticketNumber || "", registryCode: e.registryCode || "", personName: e.personName, type: "REMEDY_STARTED" }
        );
      }
    },
    resolveEdit: (id, status) => {
      getD().resolveEditRequestTicket(id, status, `Marked ${status} by Owner`);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    },
    openAdvKunById: (id) => {
      const rec = (getD().ensureWebState().masterRecordsDb || []).find((x) => x.id === id);
      if (rec) openAdvKunModal(rec);
    },
    openMasterRecModal,
    openMasterRecPdf,
    openMyStrategyModal,
    openStrategyPdfById,
    renderStrategyReportHtml,
    openStrategyForMasterRec: (id) => {
      const rec = (getD().ensureWebState().masterRecordsDb || []).find((x) => x.id === id);
      if (rec) openMyStrategyModal(rec.recordType, rec);
    },
    cloneStrategyById: (id) => {
      const rec = (getD().ensureWebState().myStrategiesDb || []).find((x) => x.id === id);
      if (rec) openMyStrategyModal(rec.recordType, rec);
    },
    openAdvKunFromStrategy: (id) => {
      const rec = (getD().ensureWebState().myStrategiesDb || []).find((x) => x.id === id);
      if (rec) openAdvKunModal(rec);
    },
    deleteStrategy: (id) => {
      if (!confirm("Delete this deployed Strategy record?")) return;
      const st = getD().ensureWebState();
      st.myStrategiesDb = (st.myStrategiesDb || []).filter((x) => x.id !== id);
      getD().saveAppState(st);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    },
    deleteMasterRec: (id) => {
      if (!confirm("Delete this Master Record?")) return;
      const st = getD().ensureWebState();
      const target = (st.masterRecordsDb || []).find((x) => x.id === id);
      st.masterRecordsDb = st.masterRecordsDb.filter((x) => x.id !== id);
      getD().saveAppState(st);
      if (target && typeof global.deleteMasterDirectRecordFromCloud === "function") {
        global.deleteMasterDirectRecordFromCloud(target).catch(() => {});
      }
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
      if (typeof global.renderAddDataTab === "function") global.renderAddDataTab();
    },
    toggleClientSuv: (key, active) => {
      const dharma = (document.getElementById("clSuvDharma")?.value) || "ALL";
      getD().toggleSuvicharSubscription({ ownerKey: key, dharma, active });
      if (typeof global.refreshClientExtras === "function") global.refreshClientExtras();
    },
    toggleClientJaap: (key, active, endMs) => {
      const religion = (document.getElementById("clJaapRel")?.value) || "HINDU";
      getD().toggleJaapSubscription({ ownerKey: key, religion, active, pkgEndMillis: endMs });
      if (typeof global.refreshClientExtras === "function") global.refreshClientExtras();
    },
    toggleWaActive: (enabled) => {
      getD().toggleWhatsAppActive(enabled);
      if (typeof global.refreshWaStatus === "function") global.refreshWaStatus();
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    },
    openWaFromLog: (logId) => {
      const st = getD().ensureWebState();
      const rec = (st.whatsappLogsDb || []).find((x) => x.id === logId);
      if (!rec) return;
      try { global.open(rec.waHref || getD().buildWhatsAppHref(rec.phone, rec.message), "_blank", "noopener"); } catch (_) {}
      getD().markWhatsAppLogSent(logId);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    },
    markWaLogSent: (logId) => {
      getD().markWhatsAppLogSent(logId);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    },
    deleteWaLog: (logId) => {
      if (!confirm("Delete this WhatsApp log entry?")) return;
      getD().deleteWhatsAppLog(logId);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    },
    resolveQuery: (id, status) => {
      if (typeof getD().resolveNewQuery === "function") getD().resolveNewQuery(id, status, `Marked ${status}`);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    },
    resolveProblem: (id, status) => {
      if (typeof getD().resolveNewClientProblem === "function") getD().resolveNewClientProblem(id, status, `Marked ${status}`);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
    }
  };
})(typeof window !== "undefined" ? window : globalThis);
