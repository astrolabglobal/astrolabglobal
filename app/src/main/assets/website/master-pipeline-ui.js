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
          <td><strong>${esc(r.registryCode)}</strong><br/><small>${esc(r.ticketNumber)}</small></td>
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
      const hdr = `<div class="card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:8px;">
        <div><strong>Owner Master Records (Unlimited · Sr. No. MAS-1001, MAS-1002...)</strong><br/><small style="color:var(--muted);">All records are editable &amp; downloadable PDFs. Click <strong>📘 Advanced Kun</strong> on any Kundli record for the ClickAstro-style 300+-page dossier!</small></div>
        <div style="display:flex;gap:6px;flex-wrap:wrap;">
          <button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.openMasterRecModal('','KUNDLI')">➕ New Kundli (MAS)</button>
          <button class="btn btn-xs btn-brown" type="button" onclick="window.AstrolabePipeline.openMasterRecModal('','VASTU')">➕ New Vastu (MAS)</button>
          <button class="btn btn-xs btn-outline" type="button" onclick="window.AstrolabePipeline.openMasterRecModal('','PALMISTRY')">➕ Palmistry</button>
          <button class="btn btn-xs btn-outline" type="button" onclick="window.AstrolabePipeline.openMasterRecModal('','NUMEROLOGY')">➕ Numerology</button>
        </div>
      </div>`;
      if (!list.length) return hdr + `<div class="card" style="text-align:center;">No MAS-1001+ records saved yet. Click any button above to save unlimited records with instant downloadable PDF pop-ups!</div>`;
      const rows = list.map((r) => `<tr>
        <td><strong style="color:#5c3522;font-size:0.86rem;">${esc(r.srNo)}</strong></td>
        <td><strong>${esc(r.fullName)}</strong><br/><small>📞 ${esc(r.phone || "—")} · ${esc(r.place || "")}</small></td>
        <td><span class="badge b-blue">${esc(r.recordType)}</span></td>
        <td><small>${esc(r.dob || "—")} ${esc(r.time || "")}<br/>Ref: ${esc(r.refName || "SELF")} (${esc(r.refPhone || "SELF")})</small></td>
        <td>
          <div style="display:flex;flex-wrap:wrap;gap:4px;">
            <button class="btn btn-xs btn-green" type="button" onclick="window.AstrolabePipeline.openMasterRecPdf('${esc(r.id)}')">📄 PDF</button>
            ${r.recordType === "KUNDLI" ? `<button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.openAdvKunById('${esc(r.id)}')">📘 Advanced Kun</button>` : ""}
            <button class="btn btn-xs btn-outline" type="button" onclick="window.AstrolabePipeline.openMasterRecModal('${esc(r.id)}')">✏ Edit</button>
            <button class="btn btn-xs btn-red" type="button" onclick="window.AstrolabePipeline.deleteMasterRec('${esc(r.id)}')">Del</button>
          </div>
        </td>
      </tr>`).join("");
      return hdr + renderTableWrap(["Sr. No.", "Client / Place", "Type", "Birth / Ref", "Actions"], rows);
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
      <span><strong>ClickAstro-Style Multi-Chapter Edition:</strong> North/South/Western, D9, D10, Placidus Bhavas, Lal Kitab Palmistry SVG, Mahadasha→Shukshma Remedies &amp; 120-Month KP Predictions (2/7/11, 2/6/10/11, 4/11/12, 5/11, 6/8/12).</span>
      <button class="btn btn-xs btn-green" type="button" onclick="window.print()">🖨 Download / Print Full PDF</button>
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
      html = R.renderAndroidKundliPdfHtml(D.buildAndroidKundliReport({ ...rec, promoterId: rec.refName || "SELF" }), []);
    } else if (rec.recordType === "VASTU") {
      html = R.renderAndroidVastuPdfHtml(D.buildAndroidVastuReport({ name: rec.fullName, city: rec.place || "Chandigarh", contactNumber: rec.phone || "" }, [{ typeId: "MAIN_ENTRY", degree: String(rec.entryDegree || 90), instanceNumber: 1 }]), []);
    } else if (rec.recordType === "PALMISTRY") {
      html = R.renderPalmistryHtml(D.buildPalmistryReport(rec.fullName, "Right (Active)", 42), "");
    } else {
      html = R.renderNumerologyHtml(D.buildLoShuReport(rec.fullName, rec.dob || "1990-05-14", rec.phone || "9855892912", rec.gender || "Male"));
    }
    const extraBtn = rec.recordType === "KUNDLI"
      ? `<button class="btn btn-xs btn-gold" type="button" onclick="window.AstrolabePipeline.openAdvKunById('${esc(rec.id)}')">📘 Open Advanced Kun (300+ Pg Style)</button>`
      : "";
    document.getElementById("modalTitle").textContent = `${rec.srNo} — ${rec.fullName} (${rec.recordType} PDF)`;
    document.getElementById("modalBody").innerHTML = `<div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:6px;margin-bottom:8px;">
      <span class="badge b-brown">Owner Master Record: ${esc(rec.srNo)}</span>
      <div style="display:flex;gap:6px;">${extraBtn}<button class="btn btn-xs btn-green" type="button" onclick="window.print()">🖨 Download PDF</button></div>
    </div>` + html;
    document.getElementById("modalPrintBtn").classList.remove("hidden");
    document.getElementById("universalModal").classList.remove("hidden");
  }

  function openMasterRecModal(editId, defaultKind) {
    const D = getD();
    const st = D.ensureWebState();
    const ex = editId ? st.masterRecordsDb.find((x) => x.id === editId) : null;
    const kind = (ex && ex.recordType) || defaultKind || "KUNDLI";
    document.getElementById("modalTitle").textContent = ex ? `Edit Master Record (${ex.srNo})` : `New Master DB Record (Auto MAS-1001+)`;
    document.getElementById("modalBody").innerHTML = `<form id="masRecForm" style="display:flex;flex-direction:column;gap:10px;">
      <div class="form-grid">
        <div class="field"><label>Record Type *</label><select id="mrType" class="input"><option value="KUNDLI" ${kind==="KUNDLI"?"selected":""}>Kundli</option><option value="VASTU" ${kind==="VASTU"?"selected":""}>Vastu</option><option value="PALMISTRY" ${kind==="PALMISTRY"?"selected":""}>Palmistry</option><option value="NUMEROLOGY" ${kind==="NUMEROLOGY"?"selected":""}>Numerology</option></select></div>
        <div class="field"><label>Full Name *</label><input id="mrName" class="input" required value="${esc(ex ? ex.fullName : "")}" /></div>
        <div class="field"><label>WhatsApp / Mobile</label><input id="mrPhone" class="input" value="${esc(ex ? ex.phone : "")}" /></div>
        <div class="field"><label>DOB</label><input id="mrDob" type="date" class="input" value="${esc(ex ? ex.dob : "1990-05-14")}" /></div>
        <div class="field"><label>Birth Time</label><input id="mrTime" class="input" value="${esc(ex ? ex.time : "08:30 AM")}" /></div>
        <div class="field"><label>City / Place</label><input id="mrPlace" class="input" value="${esc(ex ? ex.place : "Chandigarh, India")}" /></div>
        <div class="field"><label>Main Entry Deg (Vastu)</label><input id="mrDeg" class="input" type="number" min="0" max="359" value="${esc(ex ? (ex.entryDegree || 90) : 90)}" /></div>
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
    document.getElementById("masRecForm").onsubmit = (ev) => {
      ev.preventDefault();
      const saved = D.saveMasterDirectRecord({
        id: ex ? ex.id : undefined,
        recordType: document.getElementById("mrType").value,
        fullName: document.getElementById("mrName").value.trim(),
        phone: document.getElementById("mrPhone").value.trim(),
        dob: document.getElementById("mrDob").value,
        time: document.getElementById("mrTime").value.trim(),
        place: document.getElementById("mrPlace").value.trim(),
        entryDegree: Number(document.getElementById("mrDeg").value) || 90,
        gender: document.getElementById("mrGender").value,
        refName: document.getElementById("mrRefName").value.trim() || "SELF",
        refPhone: document.getElementById("mrRefPhone").value.trim() || "SELF"
      });
      if (typeof global.renderMasterDb === "function") global.renderMasterDb();
      openMasterRecPdf(saved.id);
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
        global.openWaNoticeModal(`Registration Code — ${e.personName}`, e.phoneNumber, buildConfirmedWhatsAppMsg(e, reg, false), "Send Registration Code + 24h Instructions + Daily Suvichar & Jaap Links:");
      }
    },
    tickRemedyStart: (waitingId, checked) => {
      if (!checked) return;
      const res = getD().markRemedyStarted(waitingId);
      if (!res.ok) return alert(res.error);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
      if (res.entry && typeof global.openWaNoticeModal === "function") {
        global.openWaNoticeModal(`Remedy Started — ${res.entry.personName}`, res.entry.phoneNumber, buildConfirmedWhatsAppMsg(res.entry, null, true), "✓ Remedy Started & Solution Clock Running! Send WhatsApp with Suvichar & Jaap links:");
      }
    },
    resendRemedyWa: (waitingId) => {
      const st = getD().ensureWebState();
      const w = st.repeatRemedyWaitingDb.find((x) => x.id === waitingId);
      const e = w ? st.entries.find((x) => x.id === w.entryId) : null;
      if (e && typeof global.openWaNoticeModal === "function") {
        global.openWaNoticeModal(`Remedy Started — ${e.personName}`, e.phoneNumber, buildConfirmedWhatsAppMsg(e, null, true), "Resend Remedy Started WhatsApp message:");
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
    deleteMasterRec: (id) => {
      if (!confirm("Delete this Master Record?")) return;
      const st = getD().ensureWebState();
      st.masterRecordsDb = st.masterRecordsDb.filter((x) => x.id !== id);
      getD().saveAppState(st);
      if (typeof global.refreshMdbView === "function") global.refreshMdbView();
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
    }
  };
})(typeof window !== "undefined" ? window : globalThis);
