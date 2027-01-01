/* ==========================================================================
   ASTROLAB△E — Shared 8-Step Sequential Blinking Flow, Media Gallery (IndexedDB),
   Surprise 50% Discount Card, Conclusion (Vision/Mission) & Disclaimer List
   Shared cleanly between Public Website (index.html) and Client/Master (admin.html)
   ========================================================================== */
(function () {
  "use strict";

  const DB_NAME = "astrolabe_media_db";
  const DB_VERSION = 1;
  const STORE_VASTU = "vastu_videos";
  const STORE_TESTI = "patient_testimonials";
  const STORE_DOCTOR = "doctor_photo";

  const activeObjectUrls = [];
  let flowBlinkIdx = 0;
  let flowBlinkTimer = null;
  let surpBlinkIdx = 0;
  let surpBlinkTimer = null;
  let currentCfg = {
    mode: "public",
    isAdminFn: () => false,
    onStep1: () => {},
    onWhyRemedy: () => {},
    onStep2: () => {},
    onStep3: () => {},
    onStep4: () => {},
    onStep5: () => {},
    onResult: () => {},
    onUtilities: () => {},
    onSurprisePdf: () => {},
    onToast: (msg) => { try { console.log(msg); } catch (_) {} }
  };

  function esc(val) {
    return String(val == null ? "" : val)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function safeUrl(raw) {
    const s = String(raw || "").trim();
    if (!s) return "";
    if (/^https?:\/\//i.test(s)) return s;
    if (/^blob:/i.test(s)) return s;
    if (/^data:(image|video)\//i.test(s)) return s;
    return "";
  }

  function parseYouTubeEmbed(raw) {
    const s = String(raw || "").trim();
    let m = s.match(/(?:youtube\.com\/watch\?v=|youtu\.be\/|youtube\.com\/embed\/|youtube\.com\/shorts\/)([A-Za-z0-9_-]{6,15})/i);
    if (m && m[1]) return "https://www.youtube.com/embed/" + m[1] + "?rel=0";
    return "";
  }

  function isAdminNow() {
    try { return Boolean(currentCfg.isAdminFn && currentCfg.isAdminFn()); } catch (_) { return false; }
  }

  function toast(msg) {
    try { currentCfg.onToast(msg); } catch (_) {}
  }

  function trackBlobUrl(blob) {
    const u = URL.createObjectURL(blob);
    activeObjectUrls.push(u);
    return u;
  }

  function openMediaDb() {
    return new Promise((resolve, reject) => {
      if (typeof indexedDB === "undefined") {
        reject(new Error("IndexedDB unavailable in this browser."));
        return;
      }
      const req = indexedDB.open(DB_NAME, DB_VERSION);
      req.onupgradeneeded = (ev) => {
        const db = ev.target.result;
        if (!db.objectStoreNames.contains(STORE_VASTU)) {
          db.createObjectStore(STORE_VASTU, { keyPath: "id" });
        }
        if (!db.objectStoreNames.contains(STORE_TESTI)) {
          db.createObjectStore(STORE_TESTI, { keyPath: "id" });
        }
        if (!db.objectStoreNames.contains(STORE_DOCTOR)) {
          db.createObjectStore(STORE_DOCTOR, { keyPath: "id" });
        }
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error || new Error("Could not open media database."));
    });
  }

  async function idbPut(storeName, record) {
    const db = await openMediaDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readwrite");
      tx.objectStore(storeName).put(record);
      tx.oncomplete = () => { db.close(); resolve(record); };
      tx.onerror = () => { db.close(); reject(tx.error || new Error("Save failed.")); };
    });
  }

  async function idbGetAll(storeName) {
    const db = await openMediaDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readonly");
      const req = tx.objectStore(storeName).getAll();
      req.onsuccess = () => {
        db.close();
        const rows = Array.isArray(req.result) ? req.result : [];
        rows.sort((a, b) => (b.createdAt || 0) - (a.createdAt || 0));
        resolve(rows);
      };
      req.onerror = () => { db.close(); reject(req.error || new Error("Load failed.")); };
    });
  }

  async function idbDelete(storeName, id) {
    const db = await openMediaDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readwrite");
      tx.objectStore(storeName).delete(id);
      tx.oncomplete = () => { db.close(); resolve(true); };
      tx.onerror = () => { db.close(); reject(tx.error || new Error("Delete failed.")); };
    });
  }

  async function idbGetByKey(storeName, key) {
    const db = await openMediaDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(storeName, "readonly");
      const req = tx.objectStore(storeName).get(key);
      req.onsuccess = () => { db.close(); resolve(req.result || null); };
      req.onerror = () => { db.close(); reject(req.error || new Error("Load failed.")); };
    });
  }

  function injectStyles() {
    if (document.getElementById("jfSharedStyles")) return;
    const style = document.createElement("style");
    style.id = "jfSharedStyles";
    style.textContent = `
      /* ===== 8-STEP SEQUENTIAL BLINKING FLOW BAR ===== */
      .jf-bar-wrap {
        background: linear-gradient(180deg, #2b160d 0%, #442314 100%);
        border-top: 2px solid #ffd54f;
        border-bottom: 2px solid #ffd54f;
        padding: 8px 10px 10px;
        width: 100%;
        box-sizing: border-box;
      }
      .jf-bar-grid {
        max-width: 1380px;
        margin: 0 auto;
        display: grid;
        grid-template-columns: repeat(6, minmax(134px, 1fr));
        gap: 7px;
        overflow-x: auto;
        padding-bottom: 2px;
        scrollbar-width: thin;
      }
      @media (max-width: 900px) {
        .jf-bar-grid {
          grid-template-columns: repeat(3, minmax(145px, 1fr));
        }
      }
      @media (max-width: 640px) {
        .jf-bar-grid {
          display: flex;
          flex-wrap: nowrap;
          overflow-x: auto;
          scroll-snap-type: x proximity;
          gap: 7px;
          padding-bottom: 5px;
        }
        .jf-step-card {
          min-width: 152px;
          flex: 0 0 auto;
          scroll-snap-align: start;
        }
      }
      .jf-step-card {
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        align-items: stretch;
        gap: 4px;
        background: rgba(255,248,238,0.06);
        border: 1px solid rgba(255,213,79,0.28);
        border-radius: 11px;
        padding: 5px 5px 6px;
        transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
      }
      .jf-step-heading {
        font-size: 0.66rem;
        line-height: 1.2;
        font-weight: 800;
        text-align: center;
        color: #ffe28a;
        letter-spacing: 0.01em;
        min-height: 22px;
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 0 2px;
      }
      .jf-step-btn {
        min-height: 44px;
        border: 1.5px solid rgba(255,255,255,0.45);
        border-radius: 9px;
        padding: 6px 7px;
        font-size: 0.74rem;
        font-weight: 900;
        line-height: 1.18;
        cursor: pointer;
        color: #fff;
        display: flex;
        align-items: center;
        justify-content: center;
        text-align: center;
        gap: 4px;
        box-shadow: 0 2px 6px rgba(0,0,0,0.26);
        transition: transform 0.16s ease, box-shadow 0.16s ease;
      }
      .jf-step-btn:hover { transform: translateY(-1px); }
      .jf-c1 { background: linear-gradient(135deg,#c62828,#ef5350); }
      .jf-c2why { background: linear-gradient(135deg,#0284c7,#1d4ed8); }
      .jf-c2 { background: linear-gradient(135deg,#6a1b9a,#ab47bc); }
      .jf-c3 { background: linear-gradient(135deg,#283593,#5c6bc0); }
      .jf-c4 { background: linear-gradient(135deg,#00695c,#26a69a); }
      .jf-c5 { background: linear-gradient(135deg,#1b5e20,#43a047); }
      .jf-c6 { background: linear-gradient(135deg,#e65100,#ffb300); color: #26160e; border-color: #fff8e1; }
      .jf-c7 { background: linear-gradient(135deg,#4e342e,#8d6e63); }
      .jf-c8 { background: linear-gradient(135deg,#37474f,#607d8b); }

      @keyframes jfStepPulse {
        0%   { transform: scale(1); box-shadow: 0 0 0 0 rgba(255,213,79,0.92), 0 0 10px rgba(255,213,79,0.6); border-color: #fff; }
        50%  { transform: scale(1.045); box-shadow: 0 0 0 5px rgba(255,213,79,0.18), 0 0 18px rgba(255,213,79,0.95); border-color: #ffd54f; }
        100% { transform: scale(1); box-shadow: 0 0 0 0 rgba(255,213,79,0.0), 0 0 6px rgba(255,213,79,0.4); border-color: #fff; }
      }
      .jf-step-card.jf-active-step {
        border-color: #ffd54f;
        background: rgba(255,213,79,0.22);
      }
      .jf-step-card.jf-active-step .jf-step-btn {
        animation: jfStepPulse 0.95s ease-in-out infinite;
        outline: 2px solid #ffe082;
        outline-offset: 1px;
      }
      .jf-step-card.jf-active-step .jf-step-heading {
        color: #fff;
        text-shadow: 0 0 8px rgba(255,213,79,0.9);
      }

      /* ===== ABOUT US EXTENSION BOXES ===== */
      .jf-section-box {
        background: #fffdf8;
        border: 2px solid #d4a017;
        border-radius: 16px;
        padding: 16px;
        display: flex;
        flex-direction: column;
        gap: 12px;
        box-shadow: 0 4px 16px rgba(43,22,13,0.08);
        color: #26160e;
      }
      .jf-section-hdr {
        display: flex;
        justify-content: space-between;
        align-items: center;
        flex-wrap: wrap;
        gap: 10px;
        border-bottom: 1.5px solid #eadcc6;
        padding-bottom: 10px;
      }
      .jf-section-hdr h3 {
        margin: 0;
        font-size: 1.12rem;
        color: #5c2a12;
      }
      .jf-section-hdr small {
        display: block;
        color: #6d4c41;
        font-weight: 700;
        font-size: 0.8rem;
      }
      .jf-doctor-card {
        background: linear-gradient(135deg, #0d3b32 0%, #165e4c 100%);
        color: #fff8ee;
        border: 2px solid #ffd54f;
        border-radius: 16px;
        padding: 16px 18px;
        display: flex;
        flex-direction: column;
        gap: 10px;
        box-shadow: 0 6px 20px rgba(13,59,50,0.22);
      }
      .jf-doctor-card h3 {
        margin: 0;
        font-size: 1.18rem;
        color: #ffd54f;
      }
      .jf-doctor-card p {
        margin: 0;
        font-size: 0.94rem;
        line-height: 1.58;
        color: #fff;
      }
      .jf-doctor-pair {
        display: grid;
        grid-template-columns: minmax(220px, 310px) 1fr;
        gap: 14px;
        align-items: stretch;
      }
      @media (max-width: 780px) {
        .jf-doctor-pair { grid-template-columns: 1fr; }
      }
      .jf-dr-photo-box {
        background: linear-gradient(160deg, #2b160d, #5c3522);
        border: 2px solid #ffd54f;
        border-radius: 15px;
        padding: 12px;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        text-align: center;
        gap: 8px;
        color: #fff8ee;
      }
      .jf-dr-photo-frame {
        width: 100%;
        max-width: 240px;
        aspect-ratio: 4 / 5;
        border-radius: 12px;
        overflow: hidden;
        border: 2px solid #ffd54f;
        background: radial-gradient(circle at top, #8d5524, #26160e);
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        padding: 12px;
        box-sizing: border-box;
      }
      .jf-dr-photo-frame img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        display: block;
      }
      .jf-media-grid {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(235px, 1fr));
        gap: 12px;
      }
      .jf-media-card {
        background: #fff;
        border: 1.5px solid #dec9a4;
        border-radius: 13px;
        overflow: hidden;
        display: flex;
        flex-direction: column;
        box-shadow: 0 3px 10px rgba(0,0,0,0.06);
      }
      .jf-media-title {
        background: #3e2723;
        color: #ffd54f;
        padding: 7px 10px;
        font-size: 0.84rem;
        font-weight: 800;
        line-height: 1.25;
      }
      .jf-media-stage {
        background: #140e0b;
        aspect-ratio: 16 / 10;
        display: flex;
        align-items: center;
        justify-content: center;
        overflow: hidden;
      }
      .jf-media-stage video,
      .jf-media-stage img,
      .jf-media-stage iframe {
        width: 100%;
        height: 100%;
        object-fit: contain;
        border: 0;
        display: block;
      }
      .jf-media-actions {
        padding: 8px 10px;
        display: flex;
        gap: 6px;
        flex-wrap: wrap;
        background: #faf5ec;
        border-top: 1px solid #eadcc6;
      }
      .jf-btn {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        gap: 5px;
        min-height: 40px;
        padding: 7px 12px;
        border-radius: 9px;
        border: 1.5px solid transparent;
        font-size: 0.78rem;
        font-weight: 800;
        cursor: pointer;
        text-decoration: none;
        line-height: 1.15;
      }
      .jf-btn-gold { background: linear-gradient(135deg,#ffd54f,#ffb300); color: #26160e; }
      .jf-btn-green { background: #1b8a4e; color: #fff; }
      .jf-btn-blue { background: #1565c0; color: #fff; }
      .jf-btn-red { background: #c62828; color: #fff; }
      .jf-btn-brown { background: #4e2a17; color: #fff; }
      .jf-btn-outline { background: #fff; color: #4e2a17; border-color: #bfa588; }

      .jf-empty-box {
        background: #fff8eb;
        border: 1.5px dashed #d4a017;
        border-radius: 12px;
        padding: 18px 14px;
        text-align: center;
        color: #6d4c41;
        font-size: 0.86rem;
        font-weight: 700;
      }

      /* ===== JIO / AIRTEL RECHARGE + SATELLITE TOWER BANNER (PACKAGES TAB) ===== */
      .jf-pkg-analogy {
        background: linear-gradient(135deg, #1b2845 0%, #274060 100%);
        color: #fff;
        border: 2.5px solid #ffd54f;
        border-radius: 18px;
        padding: 16px;
        display: grid;
        grid-template-columns: 1.25fr 0.95fr;
        gap: 16px;
        align-items: center;
        margin-bottom: 14px;
      }
      @media (max-width: 820px) {
        .jf-pkg-analogy { grid-template-columns: 1fr; }
      }
      .jf-pkg-analogy h3 {
        margin: 0 0 6px;
        color: #ffd54f;
        font-size: 1.18rem;
      }
      .jf-pkg-analogy p {
        margin: 0 0 8px;
        font-size: 0.9rem;
        line-height: 1.52;
        color: #f5f7fb;
      }
      .jf-pkg-tower-box {
        background: #0d1522;
        border: 2px solid #90caf9;
        border-radius: 14px;
        padding: 8px;
        display: flex;
        align-items: center;
        justify-content: center;
      }
      .jf-pkg-tower-box img {
        width: 100%;
        max-height: 330px;
        object-fit: contain;
        border-radius: 10px;
        display: block;
      }

      /* ===== SHARED OVERLAY MODALS ===== */
      .jf-overlay {
        position: fixed;
        inset: 0;
        background: rgba(18, 10, 6, 0.78);
        display: none;
        align-items: center;
        justify-content: center;
        z-index: 980;
        padding: 14px;
        box-sizing: border-box;
      }
      .jf-overlay.open { display: flex; }
      .jf-modal {
        background: #fffdf8;
        color: #26160e;
        width: 100%;
        max-width: 760px;
        max-height: 92vh;
        border-radius: 18px;
        border: 2.5px solid #ffd54f;
        overflow: hidden;
        display: flex;
        flex-direction: column;
        box-shadow: 0 20px 60px rgba(0,0,0,0.45);
      }
      .jf-modal-hdr {
        background: linear-gradient(135deg, #2b160d, #5c3522);
        color: #ffd54f;
        padding: 12px 16px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        gap: 10px;
      }
      .jf-modal-hdr h3 { margin: 0; font-size: 1.06rem; }
      .jf-modal-close {
        min-width: 44px;
        min-height: 44px;
        border-radius: 10px;
        border: 1.5px solid #ffd54f;
        background: transparent;
        color: #ffd54f;
        font-size: 1.4rem;
        line-height: 1;
        cursor: pointer;
      }
      .jf-modal-body {
        padding: 16px;
        overflow-y: auto;
        display: flex;
        flex-direction: column;
        gap: 12px;
      }
      .jf-surp-card {
        background: linear-gradient(135deg, #b71c1c 0%, #e65100 55%, #ff8f00 100%);
        color: #fff;
        border-radius: 16px;
        padding: 18px;
        text-align: center;
        border: 2.5px solid #fff3c4;
        box-shadow: 0 8px 24px rgba(183,28,28,0.28);
      }
      .jf-surp-grid {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 10px;
      }
      @media (max-width: 600px) {
        .jf-surp-grid { grid-template-columns: 1fr; }
      }
      .jf-surp-btn {
        min-height: 58px;
        border-radius: 13px;
        border: 2px solid #d4a017;
        padding: 12px 14px;
        font-size: 0.9rem;
        font-weight: 900;
        color: #fff;
        cursor: pointer;
        text-align: center;
        line-height: 1.25;
        transition: transform 0.18s ease, box-shadow 0.18s ease;
      }
      .jf-surp-btn.jf-surp-active {
        animation: jfStepPulse 0.95s ease-in-out infinite;
        outline: 3px solid #ffd54f;
        transform: scale(1.035);
      }
      .jf-conc-grid {
        display: grid;
        grid-template-columns: repeat(2, minmax(0, 1fr));
        gap: 12px;
      }
      @media (max-width: 680px) {
        .jf-conc-grid { grid-template-columns: 1fr; }
      }
      .jf-vision-box {
        background: linear-gradient(135deg, #00695c, #00897b);
        color: #fff;
        border: 2px solid #ffd54f;
        border-radius: 14px;
        padding: 14px;
      }
      .jf-mission-box {
        background: linear-gradient(135deg, #4a148c, #7b1fa2);
        color: #fff;
        border: 2px solid #ffd54f;
        border-radius: 14px;
        padding: 14px;
      }
      .jf-field { display: flex; flex-direction: column; gap: 4px; }
      .jf-field label { font-size: 0.82rem; font-weight: 800; color: #4e2a17; }
      .jf-input {
        padding: 10px 12px;
        border: 1.5px solid #c8b296;
        border-radius: 10px;
        font-size: 0.92rem;
        font-family: inherit;
        background: #fff;
        color: #26160e;
      }
      .jf-disc-item {
        background: #fff8eb;
        border-left: 4px solid #c62828;
        border-radius: 10px;
        padding: 11px 13px;
        font-size: 0.86rem;
        line-height: 1.48;
      }
      .jf-disc-item.note { border-left-color: #ef6c00; background: #fff3e0; }
      .jf-disc-item.teal { border-left-color: #00695c; background: #e0f2f1; }
    `;
    document.head.appendChild(style);
  }

  function buildFlowSteps() {
    return [
      { id: "s1", heading: "What We Offer", label: "1. Astrolabe Satellite", cls: "jf-c1", action: () => currentCfg.onStep1() },
      { id: "s2why", heading: "Why We Offer", label: "2. Why Remedy, Why Recharge, Why Family Package", cls: "jf-c2why", action: () => currentCfg.onWhyRemedy() },
      { id: "s2", heading: "How We Offer", label: "3. Our Unique System of Recharge Plans", cls: "jf-c2", action: () => currentCfg.onStep2() },
      { id: "s3", heading: "We Are Expert", label: "4. About Us", cls: "jf-c3", action: () => currentCfg.onStep3() },
      { id: "s5res", heading: "May God Bless U", label: "5. Result", cls: "jf-c5", action: () => currentCfg.onResult() },
      { id: "s6", heading: "We Are Not Stopping Here", label: "6. Surprise Gifts", cls: "jf-c6", action: () => openSurpriseDiscountModal() }
    ];
  }

  function renderFlowBar(containerId) {
    const host = document.getElementById(containerId);
    if (!host) return;
    const steps = buildFlowSteps();
    host.className = "jf-bar-wrap";
    host.innerHTML = `<div class="jf-bar-grid" id="jfFlowGrid">${
      steps.map((st, idx) => `
        <div class="jf-step-card${idx === flowBlinkIdx ? " jf-active-step" : ""}" data-jf-idx="${idx}">
          <div class="jf-step-heading">${esc(st.heading)}</div>
          <button type="button" class="jf-step-btn ${st.cls}" id="jfStepBtn_${idx}" data-jf-btn="${idx}">${esc(st.label)}</button>
        </div>`).join("")
    }</div>`;
    steps.forEach((st, idx) => {
      const btn = document.getElementById("jfStepBtn_" + idx);
      if (btn) btn.onclick = () => st.action();
    });
    startFlowBlink();
  }

  function startFlowBlink() {
    if (flowBlinkTimer) clearInterval(flowBlinkTimer);
    flowBlinkTimer = setInterval(() => {
      const cards = document.querySelectorAll("#jfFlowGrid .jf-step-card");
      if (!cards.length) return;
      cards.forEach((c, i) => c.classList.toggle("jf-active-step", i === flowBlinkIdx));
      flowBlinkIdx = (flowBlinkIdx + 1) % cards.length;
    }, 1150);
  }

  function getOrCreateOverlay(id, title, bodyHtml) {
    let ov = document.getElementById(id);
    if (!ov) {
      ov = document.createElement("div");
      ov.id = id;
      ov.className = "jf-overlay";
      ov.addEventListener("click", (e) => { if (e.target === ov) closeJfModal(id); });
      document.body.appendChild(ov);
    }
    ov.innerHTML = `
      <div class="jf-modal" role="dialog" aria-modal="true">
        <div class="jf-modal-hdr">
          <h3>${title}</h3>
          <button type="button" class="jf-modal-close" aria-label="Close" data-jf-close="${esc(id)}">×</button>
        </div>
        <div class="jf-modal-body">${bodyHtml}</div>
      </div>`;
    const closeBtn = ov.querySelector("[data-jf-close]");
    if (closeBtn) closeBtn.onclick = () => closeJfModal(id);
    ov.classList.add("open");
    return ov;
  }

  function closeJfModal(id) {
    const ov = document.getElementById(id);
    if (ov) ov.classList.remove("open");
    if (id === "jfSurpriseModal" && surpBlinkTimer) {
      clearInterval(surpBlinkTimer);
      surpBlinkTimer = null;
    }
  }

  /* ===== BUTTON 6: SURPRISE 50% DISCOUNT CARD ===== */
  function openSurpriseDiscountModal() {
    const btns = [
      { key: "kundli", label: "1. Your Kundli PDF with Remedies", bg: "linear-gradient(135deg,#b71c1c,#d84315)" },
      { key: "vastu", label: "2. Your Vastu PDF with Remedies", bg: "linear-gradient(135deg,#00695c,#2e7d32)" },
      { key: "palmistry", label: "3. Your Palmistry PDF with Remedies", bg: "linear-gradient(135deg,#283593,#1565c0)" },
      { key: "numerology", label: "4. Your Numerology PDF with Remedies", bg: "linear-gradient(135deg,#6a1b9a,#ad1457)" }
    ];
    surpBlinkIdx = 0;
    const bodyHtml = `
      <div class="jf-surp-card">
        <div style="font-size:0.84rem;font-weight:900;letter-spacing:0.08em;color:#fff3c4;">🎁 WE ARE NOT STOPPING HERE · SURPRISE OFFER</div>
        <div style="font-size:2.1rem;font-weight:900;margin:4px 0;text-shadow:0 2px 8px rgba(0,0,0,0.35);">50% DISCOUNT CARD</div>
        <div style="font-size:0.95rem;font-weight:800;color:#fff8e1;">Unlock your 4 complete diagnostic PDF reports with personalized remedies!</div>
      </div>
      <div class="jf-surp-grid" id="jfSurpBtnsWrap">
        ${btns.map((b, i) => `
          <button type="button" class="jf-surp-btn${i === 0 ? " jf-surp-active" : ""}" style="background:${b.bg};" data-surp-key="${b.key}" data-surp-idx="${i}">
            📄 ${esc(b.label)}
          </button>`).join("")}
      </div>
      <button type="button" id="jfSurpriseUtilitiesBtn" style="width:100%;min-height:48px;border-radius:12px;border:2px solid #ffd54f;background:linear-gradient(135deg,#00695c,#0f766e);color:#fff;font-size:0.94rem;font-weight:900;cursor:pointer;box-shadow:0 4px 12px rgba(0,0,0,0.22);">
        🧰 Open Utilities (Palmistry, Tarot, Panchang, Numerology &amp; Suvichar) →
      </button>
      <div style="background:#fff3e0;border:2px solid #ef6c00;border-radius:12px;padding:12px 14px;font-size:0.92rem;font-weight:800;color:#4e2a17;text-align:center;">
        ⭐ Note: If you follow these simple remedies with our remedies, results will be double or threefold.
        <div style="font-size:0.82rem;color:#6d4c41;margin-top:4px;font-weight:700;">नोट: यदि आप हमारे उपायों के साथ इन सरल उपायों का पालन करते हैं, तो परिणाम दोगुने या तिगुने हो सकते हैं।</div>
      </div>
    `;
    const ov = getOrCreateOverlay("jfSurpriseModal", "🎁 Surprise Gifts — 50% Discount Card & Utilities", bodyHtml);
    ov.querySelectorAll("[data-surp-key]").forEach((btn) => {
      btn.onclick = () => {
        const key = btn.getAttribute("data-surp-key");
        closeJfModal("jfSurpriseModal");
        currentCfg.onSurprisePdf(key);
      };
    });
    const utilBtn = ov.querySelector("#jfSurpriseUtilitiesBtn");
    if (utilBtn) {
      utilBtn.onclick = () => {
        closeJfModal("jfSurpriseModal");
        if (typeof currentCfg.onUtilities === "function") currentCfg.onUtilities();
      };
    }
    if (surpBlinkTimer) clearInterval(surpBlinkTimer);
    surpBlinkTimer = setInterval(() => {
      const list = ov.querySelectorAll(".jf-surp-btn");
      if (!list.length) return;
      surpBlinkIdx = (surpBlinkIdx + 1) % list.length;
      list.forEach((el, i) => el.classList.toggle("jf-surp-active", i === surpBlinkIdx));
    }, 1000);
  }

  /* ===== BUTTON 7: CONCLUSION (NANAK DUKHIYA + VISION LEFT / MISSION RIGHT) ===== */
  function openConclusionModal() {
    const bodyHtml = `
      <div style="background:linear-gradient(135deg,#2b160d,#5c3522);color:#fff;border:2px solid #ffd54f;border-radius:15px;padding:18px;text-align:center;">
        <div style="font-size:1.28rem;font-weight:900;color:#ffd54f;line-height:1.45;">
          ਨਾਨਕ ਦੁਖੀਆ ਸਭੁ ਸੰਸਾਰੁ ॥<br/>ਸੋ ਸੁਖੀਆ ਜਿਸੁ ਨਾਮੁ ਅਧਾਰੁ ॥
        </div>
        <div style="font-size:0.82rem;color:#ffe28a;margin-top:4px;font-weight:700;">Nanak Dukhiya Sabh Sansaar · So Sukhiya Jis Naam Adhaar</div>
        <p style="font-size:0.95rem;line-height:1.58;margin:12px auto 0;max-width:620px;color:#fff8ee;">
          By only <strong>Naam Jaap</strong> you can be saved and away from dukh — and imagine with the blend of <strong>Kundli and Vastu remedies</strong>, your life which continuously is going down step by step will stop and now will start going up step by step.
        </p>
        <p style="font-size:0.86rem;line-height:1.5;margin:8px auto 0;max-width:620px;color:#ffe0b2;">
          केवल नाम जाप से ही आप दुखों से दूर और सुरक्षित रह सकते हैं — और कल्पना कीजिए कि कुंडली और वास्तु उपायों के संगम से, आपका जीवन जो लगातार कदम-दर-कदम नीचे जा रहा था, वह पहले रुकेगा और अब कदम-दर-कदम ऊपर उठना शुरू करेगा।
        </p>
      </div>
      <div class="jf-conc-grid">
        <div class="jf-vision-box">
          <h4 style="margin:0 0 6px;color:#ffd54f;font-size:1.05rem;">👁️ Vision · दृष्टिकोण</h4>
          <p style="margin:0 0 8px;font-size:0.88rem;line-height:1.5;">We are seeing mankind improving dramatically with unique, exclusive, effective life recharge package plans — spreading widely and positively.</p>
          <p style="margin:0;font-size:0.81rem;line-height:1.45;color:#e0f2f1;">हम मानवता को अनोखे, विशेष और अत्यंत प्रभावी 'लाइफ रिचार्ज पैकेज प्लान्स' के माध्यम से तेजी से उन्नति करते हुए देख रहे हैं।</p>
        </div>
        <div class="jf-mission-box">
          <h4 style="margin:0 0 6px;color:#ffd54f;font-size:1.05rem;">🚩 Mission · मिशन</h4>
          <p style="margin:0 0 8px;font-size:0.88rem;line-height:1.5;">We are sons of GOD. We are here for prosperity, abundance, happiness, spiritual awakening, plenty of money, name, and fame with His grace and light. Our mission is to make you delighted in all aspects, regardless of religion, caste, color, or background.</p>
          <p style="margin:0;font-size:0.81rem;line-height:1.45;color:#f3e5f5;">हम ईश्वर की संतान हैं। हमारा मिशन आपको हर क्षेत्र में प्रसन्न और समृद्ध बनाना है — चाहे आप किसी भी धर्म, जाति, रंग या पृष्ठभूमि से हों।</p>
        </div>
      </div>
    `;
    getOrCreateOverlay("jfConclusionModal", "🙏 Conclusion · Vision & Mission", bodyHtml);
  }

  /* ===== BUTTON 8: DISCLAIMER LIST ===== */
  function openDisclaimerListModal() {
    const D = window.AstrolabeData || {};
    const opening = D.ANDROID_DISCLAIMER_OPENING || {
      en: "We are not superstitious or making you like that. We will honestly improve your 9 planets and 12 rashis/bhavas pattern — but remember, I am not God. Planets impact us like sun rays; this plan helps make informed decisions.",
      hi: "हम अंधविश्वासी नहीं हैं। हम ईमानदारी से आपके 9 ग्रहों और 12 राशियों के पैटर्न को बेहतर करने का प्रयास करते हैं — याद रखें, मैं ईश्वर नहीं हूँ।"
    };
    const factors = Array.isArray(D.ANDROID_DISCLAIMER_FACTORS) ? D.ANDROID_DISCLAIMER_FACTORS : [];
    const note = D.ANDROID_DISCLAIMER_NOTE || {
      titleEn: "NOTE (Environment & Scale)",
      titleHi: "महत्वपूर्ण नोट",
      bodyEn: "If you are facing Environment and Scale problems, you will get small results with a long treatment package. If you are falling step by step, you will stop falling — and step by step, start rising.",
      bodyHi: "यदि आप वातावरण और पैमाने की समस्या का सामना कर रहे हैं, तो लंबे पैकेज से छोटे लेकिन ठोस परिणाम मिलेंगे।"
    };
    const noref = D.ANDROID_DISCLAIMER_NO_REFUND || {
      titleEn: "No Guarantee & Non-Refundable / कोई गारंटी नहीं व गैर-वापसी योग्य",
      bodyEn: "We do not guarantee any result arising during the treatment process, and the paid amount is non-refundable under any circumstances. We recommend starting with the Starter Package first.",
      bodyHi: "हम किसी परिणाम की गारंटी नहीं देते और भुगतान राशि वापस (रिफंड) नहीं होती। इसलिए पहले स्टार्टर पैक चुनने की सलाह दी जाती है।"
    };
    const extraBullets = [
      "Astrolab△E services are rooted in traditional Vedic astrology, MahaVastu, and spiritual Jaap practices for personal guidance and well-being.",
      "These remedies are NOT a substitute for qualified medical, legal, financial, or psychological advice.",
      "Results vary per individual karma, birth chart, home energy, Environment (current market status), Scale (current earning level), and consistency of practice.",
      "No guarantee of specific outcomes is made; all package payments are non-refundable once initiated."
    ];
    const bodyHtml = `
      <div class="jf-disc-item teal">
        <strong>1. Scientific Perspective &amp; Honesty</strong>
        <div>${esc(opening.en)}</div>
        <div style="margin-top:4px;color:#004d40;">${esc(opening.hi)}</div>
      </div>
      ${factors.map((f, i) => `
        <div class="jf-disc-item">
          <strong>${i + 2}. ${esc(f.titleEn)} / ${esc(f.titleHi)}</strong>
          <div>${esc(f.bodyEn)}</div>
          <div style="margin-top:4px;color:#4e342e;">${esc(f.bodyHi)}</div>
        </div>`).join("")}
      <div class="jf-disc-item note">
        <strong>${factors.length + 2}. ${esc(note.titleEn)} / ${esc(note.titleHi)}</strong>
        <div>${esc(note.bodyEn)}</div>
        <div style="margin-top:4px;color:#5c3522;">${esc(note.bodyHi)}</div>
      </div>
      <div class="jf-disc-item">
        <strong>${factors.length + 3}. ${esc(noref.titleEn)}</strong>
        <div>${esc(noref.bodyEn)}</div>
        <div style="margin-top:4px;color:#4e342e;">${esc(noref.bodyHi)}</div>
      </div>
      <div class="jf-disc-item teal">
        <strong>${factors.length + 4}. Summary Disclaimer Checklist</strong>
        <ul style="margin:6px 0 0 18px;padding:0;display:flex;flex-direction:column;gap:4px;">
          ${extraBullets.map((t) => `<li>${esc(t)}</li>`).join("")}
        </ul>
      </div>
    `;
    getOrCreateOverlay("jfDisclaimerModal", "📜 Disclaimer List · अस्वीकरण सूची", bodyHtml);
  }

  /* ===== ABOUT US: JIO / AIRTEL RECHARGE + TOWER BANNER HTML ===== */
  function renderPackagesAnalogyBanner(containerId) {
    const host = document.getElementById(containerId);
    if (!host) return;
    host.innerHTML = `
      <div class="jf-pkg-analogy">
        <div>
          <span style="display:inline-block;background:#ffd54f;color:#26160e;padding:4px 10px;border-radius:999px;font-size:0.74rem;font-weight:900;margin-bottom:8px;">📶 LIFE CHANGING RECHARGE PLANS</span>
          <h3>Just Like Your Jio / Airtel Monthly Recharge — Recharge Your Life Energy!</h3>
          <p>Like you regularly recharge your <strong>Jio / Airtel mobile &amp; TV connection</strong>, pay your <strong>electricity bill</strong>, <strong>loan instalments</strong>, and <strong>monthly school fees</strong> to keep essential services running smoothly — we created time-based <strong>Astrolab△E Rechargeable Remedy Packages</strong> (1. Astro + 2. Vastu + 3. Unique Scientific Naam Jaap) so your positive planetary &amp; Vastu signal stays continuously active.</p>
          <p style="font-size:0.84rem;color:#ffe28a;">जिस प्रकार आप हर महीने अपना <strong>Jio / Airtel मोबाइल व टीवी रिचार्ज</strong>, बिजली बिल, लोन किस्त और स्कूल फीस भरते हैं — उसी प्रकार अपने जीवन में सकारात्मक ग्रह और वास्तु सिग्नल को लगातार सक्रिय रखने के लिए हमने समय-आधारित <strong>रिचार्जेबल समाधान पैकेज</strong> बनाए हैं।</p>
          <div style="font-size:0.8rem;font-weight:800;color:#90caf9;margin-top:4px;">✦ Continuous Signal · 12-Rashi Kundli + 16-Direction Vastu + Daily 2× Scientific Jaap + Weekly Havan</div>
        </div>
        <div class="jf-pkg-tower-box">
          <img src="images/god-signal.jpg" alt="Full uncropped Divine Satellite Tower sending continuous positive rays to your home" />
        </div>
      </div>
    `;
  }

  /* ===== ABOUT US: VASTU PROJECTS, MD NATUROPATHY, DR PHOTO & PATIENT TESTIMONIALS ===== */
  function buildAboutExtrasHtml() {
    const admin = isAdminNow();
    return `
      <!-- New Box: Dr. Bhuvnesh Gupta — Vastu Projects -->
      <section class="jf-section-box" id="jfVastuProjectsBox">
        <div class="jf-section-hdr">
          <div>
            <h3>🏛 Dr. Bhuvnesh Gupta — Vastu Projects</h3>
            <small>डॉ. भुवनेश गुप्ता के वास्तविक वास्तु प्रोजेक्ट वीडियो</small>
          </div>
          ${admin ? `<button type="button" class="jf-btn jf-btn-gold" onclick="AstrolabJourney.openUploadVasVidModal()">🎬 Upload Vas Vid</button>` : ""}
        </div>
        <div id="jfVastuProjectsGrid"></div>
      </section>

      <!-- Next Box: Dr. Bhuvnesh Gupta as Doctor — MD (Naturopathy) · 20 Years Experience -->
      <section class="jf-doctor-card" id="jfDoctorBioBox">
        <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap;">
          <span style="background:#ffd54f;color:#26160e;padding:4px 12px;border-radius:999px;font-size:0.76rem;font-weight:900;">🩺 20 YEARS EXPERIENCE</span>
          <h3>Dr. Bhuvnesh Gupta as Doctor — MD (Naturopathy) · 20 Years Experience</h3>
        </div>
        <p>God made Dr. Gupta to serve society as a doctor, occult science was his passion that became profession. In short he is already doing remedies as doctor to remove major diseases. In vastu showing his doctor nature i.e. concerned more with treatment rather to go around seeking problems and frightened persons.</p>
        <p style="font-size:0.86rem;color:#ffe28a;">ईश्वर ने डॉ. भुवनेश गुप्ता को एक चिकित्सक के रूप में समाज की सेवा करने के लिए बनाया; गूढ़ विज्ञान उनका जुनून था जो उनका पेशा बन गया। संक्षेप में वे पहले से ही एक डॉक्टर के रूप में गंभीर रोगों को दूर करने के उपाय कर रहे हैं। वास्तु में भी उनका चिकित्सकीय स्वभाव झलकता है — अर्थात वे केवल समस्याएँ खोजने और लोगों को डराने के बजाय वास्तविक उपचार (समाधान) पर ध्यान केंद्रित करते हैं।</p>
      </section>

      <!-- Next Box: Left Dr. Bhuvnesh Gupta Photo | Right Patient Testimonials (Videos / Pics with Download) -->
      <section class="jf-section-box" id="jfDrAndTestiBox">
        <div class="jf-section-hdr">
          <div>
            <h3>👨‍⚕️ Dr. Bhuvnesh Gupta &amp; Patient Testimonials</h3>
            <small>बाएँ: डॉ. भुवनेश गुप्ता | दाएँ: मरीज़ों/क्लाइंट्स के वीडियो एवं फ़ोटो अनुभव</small>
          </div>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            ${admin ? `<button type="button" class="jf-btn jf-btn-brown" onclick="AstrolabJourney.openUploadDrPhotoModal()">📷 Upload Dr. Photo</button>` : ""}
            ${admin ? `<button type="button" class="jf-btn jf-btn-green" onclick="AstrolabJourney.openUploadPatientMediaModal()">🎥 Upload Patient Video/Pic</button>` : ""}
          </div>
        </div>
        <div class="jf-doctor-pair">
          <div class="jf-dr-photo-box">
            <div class="jf-dr-photo-frame" id="jfDrPhotoSlot">
              <div style="font-size:3rem;margin-bottom:6px;">👨‍⚕️</div>
              <div style="font-size:1.05rem;font-weight:900;color:#ffd54f;">Dr. Bhuvnesh Gupta</div>
              <div style="font-size:0.78rem;color:#ffe0b2;margin-top:4px;">MD (Naturopathy) · 20 Yrs Exp<br/>Gold Medalist · Astro &amp; Vastu</div>
            </div>
            <div style="font-weight:900;color:#ffd54f;font-size:0.95rem;">Dr. Bhuvnesh Gupta</div>
            <div style="font-size:0.76rem;color:#ffe0b2;">MD (Naturopathy) · Founder, Astrolab△E</div>
          </div>
          <div style="display:flex;flex-direction:column;gap:10px;">
            <div style="font-weight:900;color:#5c2a12;font-size:0.96rem;">💬 Patient &amp; Client Testimonials (Videos / Pictures)</div>
            <div id="jfTestimonialsGrid"></div>
          </div>
        </div>
      </section>
    `;
  }

  function extFromMime(mime, fallbackMediaType) {
    const m = String(mime || "").toLowerCase();
    if (m.includes("mp4") || m.includes("m4v")) return ".mp4";
    if (m.includes("webm")) return ".webm";
    if (m.includes("quicktime") || m.includes("mov")) return ".mov";
    if (m.includes("ogg")) return ".ogv";
    if (m.includes("jpeg") || m.includes("jpg")) return ".jpg";
    if (m.includes("png")) return ".png";
    if (m.includes("webp")) return ".webp";
    if (m.includes("gif")) return ".gif";
    return fallbackMediaType === "image" ? ".jpg" : ".mp4";
  }

  function buildDownloadFileName(rec) {
    const rawName = String(rec && rec.fileName || "").trim();
    const baseHeading = String(rec && rec.heading || "astrolabe-media")
      .replace(/[^a-z0-9_-]+/gi, "-")
      .replace(/^-+|-+$/g, "")
      .toLowerCase() || "astrolabe-media";
    if (rawName && /\.[a-z0-9]{2,5}$/i.test(rawName)) {
      return rawName.replace(/[\\/:*?"<>|]+/g, "_");
    }
    const urlPath = String(rec && rec.url || "").split("?")[0].split("#")[0];
    const urlMatch = urlPath.match(/\.([a-z0-9]{2,5})$/i);
    const ext = urlMatch ? ("." + urlMatch[1].toLowerCase()) : extFromMime(rec && rec.mimeType, rec && rec.mediaType);
    return (rawName || baseHeading) + ext;
  }

  function ensureTypedBlob(blob, mimeType, mediaType) {
    if (!blob) return null;
    if (blob.type && blob.type.length > 0) return blob;
    const fallbackType = (mimeType && mimeType.includes("/"))
      ? mimeType
      : (mediaType === "image" ? "image/jpeg" : "video/mp4");
    try {
      return new Blob([blob], { type: fallbackType });
    } catch (_) {
      return blob;
    }
  }

  function triggerSameOriginDownload(url, fileName) {
    if (!url) { toast("No downloadable file found."); return false; }
    const a = document.createElement("a");
    a.href = url;
    a.download = fileName || "astrolabe-media";
    a.style.display = "none";
    document.body.appendChild(a);
    a.click();
    setTimeout(() => { try { a.remove(); } catch (_) {} }, 1500);
    toast("Downloading: " + (fileName || "file"));
    return true;
  }

  function downloadMediaItem(url, fileName) {
    return triggerSameOriginDownload(url, fileName);
  }

  async function refreshDoctorPhoto() {
    const slot = document.getElementById("jfDrPhotoSlot");
    if (!slot) return;
    try {
      const rec = await idbGetByKey(STORE_DOCTOR, "dr_photo_primary");
      if (!rec) return;
      let src = "";
      if (rec.blob) src = trackBlobUrl(ensureTypedBlob(rec.blob, rec.mimeType || "image/jpeg", "image"));
      else if (rec.url) src = safeUrl(rec.url);
      if (!src) return;
      slot.style.padding = "0";
      slot.innerHTML = `<img src="${esc(src)}" alt="Dr. Bhuvnesh Gupta — MD (Naturopathy)" />`;
    } catch (_) {}
  }

  function buildMediaDownloadControls(storeName, rec, src, yt, labelText, isAdmin) {
    if (!isAdmin) return "";
    const dlName = buildDownloadFileName(rec);
    if (rec.blob && src) {
      return `<a class="jf-btn jf-btn-green" href="${esc(src)}" download="${esc(dlName)}">⬇ ${esc(labelText)} (Admin)</a>`;
    }
    if (yt && rec.url) {
      return `<a class="jf-btn jf-btn-blue" href="${esc(safeUrl(rec.url))}" target="_blank" rel="noopener">↗ Open on YouTube</a>`;
    }
    if (rec.url && safeUrl(rec.url)) {
      return `<button type="button" class="jf-btn jf-btn-green" onclick='AstrolabJourney._dlById("${storeName}","${esc(rec.id)}")'>⬇ ${esc(labelText)} (Admin)</button>`;
    }
    return "";
  }

  function buildProtectedVideoTag(src, isAdmin) {
    if (isAdmin) {
      return `<video controls playsinline preload="metadata" src="${esc(src)}"></video>`;
    }
    return `<video controls playsinline preload="metadata" controlsList="nodownload noremoteplayback" disablePictureInPicture disableRemotePlayback oncontextmenu="return false;" src="${esc(src)}"></video>`;
  }

  async function refreshVastuProjects() {
    const grid = document.getElementById("jfVastuProjectsGrid");
    if (!grid) return;
    const admin = isAdminNow();
    try {
      const rows = await idbGetAll(STORE_VASTU);
      if (!rows.length) {
        grid.innerHTML = `<div class="jf-empty-box">No Vastu project videos uploaded yet.${admin ? " Click <strong>Upload Vas Vid</strong> above or in Master DB to add project videos with headings." : " Master Admin will publish real Vastu project videos here soon."}</div>`;
        return;
      }
      grid.innerHTML = `<div class="jf-media-grid">${rows.map((r) => {
        const yt = r.url ? parseYouTubeEmbed(r.url) : "";
        let src = "";
        if (r.blob) src = trackBlobUrl(ensureTypedBlob(r.blob, r.mimeType, "video"));
        else if (r.url) src = safeUrl(r.url);
        const stage = yt
          ? `<iframe src="${esc(yt)}" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen title="${esc(r.heading)}"></iframe>`
          : (src ? buildProtectedVideoTag(src, admin) : `<div style="color:#fff;font-size:0.8rem;padding:10px;">Invalid video link</div>`);
        const actionsHtml = admin
          ? `<div class="jf-media-actions">
              ${buildMediaDownloadControls(STORE_VASTU, r, src, yt, "Download Video", true)}
              <button type="button" class="jf-btn jf-btn-red" onclick='AstrolabJourney.deleteMedia("${STORE_VASTU}","${esc(r.id)}")'>🗑 Delete</button>
            </div>`
          : "";
        return `
          <div class="jf-media-card"${admin ? "" : ' oncontextmenu="return false;"'}>
            <div class="jf-media-title">${esc(r.heading || "Vastu Project Video")}</div>
            <div class="jf-media-stage">${stage}</div>
            ${actionsHtml}
          </div>`;
      }).join("")}</div>`;
    } catch (e) {
      grid.innerHTML = `<div class="jf-empty-box">Unable to load Vastu videos: ${esc(e.message || e)}</div>`;
    }
  }

  async function refreshTestimonials() {
    const grid = document.getElementById("jfTestimonialsGrid");
    if (!grid) return;
    const admin = isAdminNow();
    try {
      const rows = await idbGetAll(STORE_TESTI);
      if (!rows.length) {
        grid.innerHTML = `<div class="jf-empty-box">No patient testimonial videos or photos uploaded yet.${admin ? " Click <strong>Upload Patient Video/Pic</strong> to upload with heading." : " Verified patient videos and photos will appear here soon."}</div>`;
        return;
      }
      grid.innerHTML = `<div class="jf-media-grid">${rows.map((r) => {
        const yt = r.url ? parseYouTubeEmbed(r.url) : "";
        const isImg = (r.mediaType === "image") || (r.mimeType && /^image\//i.test(r.mimeType));
        let src = "";
        if (r.blob) src = trackBlobUrl(ensureTypedBlob(r.blob, r.mimeType, isImg ? "image" : "video"));
        else if (r.url) src = safeUrl(r.url);
        const stage = yt
          ? `<iframe src="${esc(yt)}" allowfullscreen title="${esc(r.heading)}"></iframe>`
          : (src
              ? (isImg
                  ? `<img src="${esc(src)}" alt="${esc(r.heading || "Patient Testimonial")}"${admin ? "" : ' draggable="false" oncontextmenu="return false;" style="-webkit-user-drag:none;user-select:none;"'} />`
                  : buildProtectedVideoTag(src, admin))
              : `<div style="color:#fff;font-size:0.8rem;padding:10px;">Invalid media link</div>`);
        const actionsHtml = admin
          ? `<div class="jf-media-actions">
              ${buildMediaDownloadControls(STORE_TESTI, r, src, yt, "Download Patient Video/Pic", true)}
              <button type="button" class="jf-btn jf-btn-red" onclick='AstrolabJourney.deleteMedia("${STORE_TESTI}","${esc(r.id)}")'>🗑 Delete</button>
            </div>`
          : "";
        return `
          <div class="jf-media-card"${admin ? "" : ' oncontextmenu="return false;"'}>
            <div class="jf-media-title">${esc(r.heading || "Patient Testimonial")}</div>
            <div class="jf-media-stage">${stage}</div>
            ${actionsHtml}
          </div>`;
      }).join("")}</div>`;
    } catch (e) {
      grid.innerHTML = `<div class="jf-empty-box">Unable to load testimonials: ${esc(e.message || e)}</div>`;
    }
  }

  async function dlById(storeName, id) {
    if (!isAdminNow()) { toast("Downloading is restricted to Master Admin."); return; }
    try {
      const rec = await idbGetByKey(storeName, id);
      if (!rec) { toast("File not found."); return; }
      const fileName = buildDownloadFileName(rec);
      if (rec.blob) {
        const blobUrl = trackBlobUrl(ensureTypedBlob(rec.blob, rec.mimeType, rec.mediaType));
        triggerSameOriginDownload(blobUrl, fileName);
        return;
      }
      const remoteUrl = safeUrl(rec.url);
      if (!remoteUrl) { toast("No valid download URL found."); return; }
      if (parseYouTubeEmbed(remoteUrl)) {
        window.open(remoteUrl, "_blank", "noopener");
        toast("Opened YouTube video (YouTube blocks direct browser file downloads).");
        return;
      }
      // Try fetching remote file as Blob so Chrome/Safari actually save it instead of just playing it
      toast("Preparing download...");
      try {
        const resp = await fetch(remoteUrl, { mode: "cors" });
        if (!resp.ok) throw new Error("HTTP " + resp.status);
        const rawBlob = await resp.blob();
        const typedBlob = ensureTypedBlob(rawBlob, rawBlob.type || rec.mimeType, rec.mediaType);
        const blobUrl = trackBlobUrl(typedBlob);
        triggerSameOriginDownload(blobUrl, fileName);
      } catch (_) {
        // Fallback when remote server blocks CORS fetch
        const a = document.createElement("a");
        a.href = remoteUrl;
        a.target = "_blank";
        a.rel = "noopener";
        a.style.display = "none";
        document.body.appendChild(a);
        a.click();
        setTimeout(() => { try { a.remove(); } catch (_) {} }, 1000);
        toast("Opened direct link — use Save Video / Save Image from the browser menu.");
      }
    } catch (e) {
      toast("Download failed: " + (e.message || e));
    }
  }

  async function deleteMedia(storeName, id) {
    if (!isAdminNow()) { toast("Owner / Master DB access required."); return; }
    if (!window.confirm("Delete this uploaded item permanently?")) return;
    try {
      await idbDelete(storeName, id);
      toast("Deleted successfully.");
      refreshAllAboutMedia();
    } catch (e) {
      toast("Delete failed: " + (e.message || e));
    }
  }

  function refreshAllAboutMedia() {
    refreshDoctorPhoto();
    refreshVastuProjects();
    refreshTestimonials();
  }

  function renderAboutExtras(containerId) {
    const host = document.getElementById(containerId);
    if (!host) return;
    host.innerHTML = buildAboutExtrasHtml();
    refreshAllAboutMedia();
  }

  /* ===== MASTER DB UPLOAD MODALS ===== */
  function openUploadVasVidModal() {
    if (!isAdminNow()) { toast("Owner / Master DB access required to upload videos."); return; }
    const bodyHtml = `
      <div class="jf-field">
        <label for="jfVasHeading">Video Heading / Title (Shown with the video) *</label>
        <input id="jfVasHeading" class="jf-input" type="text" placeholder="e.g., 3BHK Home Vastu Correction — Ludhiana" />
      </div>
      <div class="jf-field">
        <label for="jfVasFile">Upload Video File (MP4 / WebM / MOV)</label>
        <input id="jfVasFile" class="jf-input" type="file" accept="video/*" />
      </div>
      <div style="text-align:center;font-size:0.8rem;font-weight:800;color:#6d4c41;">— OR —</div>
      <div class="jf-field">
        <label for="jfVasUrl">Paste Video / YouTube Link (optional if uploading file)</label>
        <input id="jfVasUrl" class="jf-input" type="url" placeholder="https://www.youtube.com/watch?v=... or direct .mp4 URL" />
      </div>
      <div style="display:flex;gap:8px;flex-wrap:wrap;">
        <button type="button" class="jf-btn jf-btn-gold" id="jfVasSaveBtn">⬆ Save &amp; Publish Vastu Video</button>
        <button type="button" class="jf-btn jf-btn-outline" onclick="AstrolabJourney.closeModal('jfUploadVasModal')">Cancel</button>
      </div>
      <div id="jfVasErr" style="color:#c62828;font-size:0.82rem;font-weight:800;"></div>
    `;
    const ov = getOrCreateOverlay("jfUploadVasModal", "🎬 Upload Vas Vid (Vastu Project Video)", bodyHtml);
    ov.querySelector("#jfVasSaveBtn").onclick = async () => {
      const heading = (ov.querySelector("#jfVasHeading").value || "").trim();
      const fileInput = ov.querySelector("#jfVasFile");
      const rawUrl = (ov.querySelector("#jfVasUrl").value || "").trim();
      const err = ov.querySelector("#jfVasErr");
      err.textContent = "";
      if (!heading) { err.textContent = "Please enter a heading/title to show with this video."; return; }
      const file = fileInput.files && fileInput.files[0];
      if (!file && !rawUrl) { err.textContent = "Please choose a video file or paste a video/YouTube URL."; return; }
      if (!file && !safeUrl(rawUrl)) { err.textContent = "Please enter a valid http:// or https:// URL."; return; }
      const btn = ov.querySelector("#jfVasSaveBtn");
      btn.disabled = true;
      btn.textContent = "Saving...";
      try {
        await idbPut(STORE_VASTU, {
          id: "vas_" + Date.now() + "_" + Math.random().toString(36).slice(2, 7),
          heading,
          mediaType: "video",
          mimeType: file ? file.type : "video/url",
          fileName: file ? file.name : "",
          blob: file || null,
          url: file ? "" : rawUrl,
          createdAt: Date.now()
        });
        closeJfModal("jfUploadVasModal");
        toast("Vastu project video published!");
        refreshVastuProjects();
      } catch (e) {
        err.textContent = "Upload failed: " + (e.message || e);
        btn.disabled = false;
        btn.textContent = "⬆ Save & Publish Vastu Video";
      }
    };
  }

  function openUploadPatientMediaModal() {
    if (!isAdminNow()) { toast("Owner / Master DB access required to upload testimonials."); return; }
    const bodyHtml = `
      <div class="jf-field">
        <label for="jfPatHeading">Testimonial Heading / Title (Asked for every upload) *</label>
        <input id="jfPatHeading" class="jf-input" type="text" placeholder="e.g., Mr. Sharma — Career & Health Improvement Story" />
      </div>
      <div class="jf-field">
        <label for="jfPatFile">Upload Patient Video or Picture</label>
        <input id="jfPatFile" class="jf-input" type="file" accept="video/*,image/*" />
      </div>
      <div style="text-align:center;font-size:0.8rem;font-weight:800;color:#6d4c41;">— OR —</div>
      <div class="jf-field">
        <label for="jfPatUrl">Paste Video / Image / YouTube Link (optional if uploading file)</label>
        <input id="jfPatUrl" class="jf-input" type="url" placeholder="https://..." />
      </div>
      <div style="display:flex;gap:8px;flex-wrap:wrap;">
        <button type="button" class="jf-btn jf-btn-green" id="jfPatSaveBtn">⬆ Save Patient Video/Pic</button>
        <button type="button" class="jf-btn jf-btn-outline" onclick="AstrolabJourney.closeModal('jfUploadPatModal')">Cancel</button>
      </div>
      <div id="jfPatErr" style="color:#c62828;font-size:0.82rem;font-weight:800;"></div>
    `;
    const ov = getOrCreateOverlay("jfUploadPatModal", "🎥 Upload Patient Video/Pic", bodyHtml);
    ov.querySelector("#jfPatSaveBtn").onclick = async () => {
      const heading = (ov.querySelector("#jfPatHeading").value || "").trim();
      const fileInput = ov.querySelector("#jfPatFile");
      const rawUrl = (ov.querySelector("#jfPatUrl").value || "").trim();
      const err = ov.querySelector("#jfPatErr");
      err.textContent = "";
      if (!heading) { err.textContent = "Please enter a heading/title to show with this patient video or pic."; return; }
      const file = fileInput.files && fileInput.files[0];
      if (!file && !rawUrl) { err.textContent = "Please choose a video/image file or paste a valid link."; return; }
      if (!file && !safeUrl(rawUrl)) { err.textContent = "Please enter a valid http:// or https:// URL."; return; }
      const mediaType = file
        ? (/^image\//i.test(file.type) ? "image" : "video")
        : (/\.(png|jpe?g|webp|gif)(\?|$)/i.test(rawUrl) ? "image" : "video");
      const btn = ov.querySelector("#jfPatSaveBtn");
      btn.disabled = true;
      btn.textContent = "Saving...";
      try {
        await idbPut(STORE_TESTI, {
          id: "pat_" + Date.now() + "_" + Math.random().toString(36).slice(2, 7),
          heading,
          mediaType,
          mimeType: file ? file.type : (mediaType === "image" ? "image/url" : "video/url"),
          fileName: file ? file.name : "",
          blob: file || null,
          url: file ? "" : rawUrl,
          createdAt: Date.now()
        });
        closeJfModal("jfUploadPatModal");
        toast("Patient testimonial uploaded!");
        refreshTestimonials();
      } catch (e) {
        err.textContent = "Upload failed: " + (e.message || e);
        btn.disabled = false;
        btn.textContent = "⬆ Save Patient Video/Pic";
      }
    };
  }

  function openUploadDrPhotoModal() {
    if (!isAdminNow()) { toast("Owner / Master DB access required."); return; }
    const bodyHtml = `
      <div class="jf-field">
        <label for="jfDrFile">Select Dr. Bhuvnesh Gupta Photograph (JPG / PNG / WebP)</label>
        <input id="jfDrFile" class="jf-input" type="file" accept="image/*" />
      </div>
      <div class="jf-field">
        <label for="jfDrUrl">Or paste image URL</label>
        <input id="jfDrUrl" class="jf-input" type="url" placeholder="https://..." />
      </div>
      <div style="display:flex;gap:8px;flex-wrap:wrap;">
        <button type="button" class="jf-btn jf-btn-gold" id="jfDrSaveBtn">Save Doctor Photo</button>
        <button type="button" class="jf-btn jf-btn-outline" onclick="AstrolabJourney.closeModal('jfUploadDrModal')">Cancel</button>
      </div>
      <div id="jfDrErr" style="color:#c62828;font-size:0.82rem;font-weight:800;"></div>
    `;
    const ov = getOrCreateOverlay("jfUploadDrModal", "📷 Upload Dr. Bhuvnesh Gupta Photo", bodyHtml);
    ov.querySelector("#jfDrSaveBtn").onclick = async () => {
      const file = ov.querySelector("#jfDrFile").files[0];
      const rawUrl = (ov.querySelector("#jfDrUrl").value || "").trim();
      const err = ov.querySelector("#jfDrErr");
      err.textContent = "";
      if (!file && !safeUrl(rawUrl)) { err.textContent = "Please choose an image file or enter a valid URL."; return; }
      try {
        await idbPut(STORE_DOCTOR, {
          id: "dr_photo_primary",
          blob: file || null,
          url: file ? "" : rawUrl,
          updatedAt: Date.now()
        });
        closeJfModal("jfUploadDrModal");
        toast("Dr. Bhuvnesh Gupta photo updated!");
        refreshDoctorPhoto();
      } catch (e) {
        err.textContent = "Save failed: " + (e.message || e);
      }
    };
  }

  function injectMobileEaseStyles() {
    if (document.getElementById("jfMobileEaseStyles")) return;
    const st = document.createElement("style");
    st.id = "jfMobileEaseStyles";
    st.textContent = `
      html, body { overflow-x: clip; }
      .tabs, .tab-bar, .filter-row, .pill-row, .jf-bar-grid {
        -webkit-overflow-scrolling: touch;
        scroll-behavior: smooth;
      }
      @media (max-width: 720px) {
        input, select, textarea, .input {
          font-size: 16px !important;
          min-height: 46px;
        }
        .btn, .jf-btn, .tab-btn, .nav-tab, .chip, .bnav-btn {
          min-height: 46px;
        }
        .form-grid, .field-grid, .grid-2, .grid-3, .three-col, .two-col {
          grid-template-columns: 1fr !important;
        }
        .hdr-inner, .header-top {
          padding: 8px 10px !important;
          gap: 6px !important;
        }
        .hdr-right, .header-actions {
          width: 100%;
          flex-wrap: nowrap !important;
          overflow-x: auto;
          padding-bottom: 3px;
          -webkit-overflow-scrolling: touch;
        }
        .hdr-right > *, .header-actions > * { flex: 0 0 auto; }
        .modal-card, .modal-sheet, .jf-modal {
          width: 100% !important;
          max-width: 100% !important;
          max-height: 94dvh !important;
          border-radius: 16px 16px 0 0 !important;
        }
        .modal-overlay, .modal-backdrop, .jf-overlay {
          align-items: flex-end !important;
          padding: 0 !important;
        }
        .vastu-item-row {
          grid-template-columns: 30px 1fr !important;
          gap: 8px !important;
          padding: 10px 8px !important;
        }
        .vastu-item-row input[type="number"],
        .vastu-item-row input[type="text"],
        .vastu-item-row select,
        .vastu-item-row .btn {
          grid-column: 1 / -1 !important;
          width: 100% !important;
          min-height: 46px !important;
        }
        .jf-palm-saved-grid {
          grid-template-columns: 1fr !important;
        }
      }
      .jf-tool-banner {
        background: linear-gradient(135deg, #0f3a6e, #1565c0);
        color: #fff;
        border: 2px solid #ffd54f;
        border-radius: 14px;
        padding: 12px;
        display: flex;
        flex-direction: column;
        gap: 8px;
      }
      .jf-tool-banner strong { color: #ffd54f; font-size: 0.92rem; }
      .jf-tool-banner small { color: #e3f2fd; font-size: 0.78rem; line-height: 1.35; }
      .jf-palm-saved-grid {
        display: grid;
        grid-template-columns: repeat(3, minmax(0, 1fr));
        gap: 8px;
      }
      .jf-palm-thumb-card {
        background: #faf5ec;
        border: 1.5px solid #d4a017;
        border-radius: 11px;
        padding: 6px;
        text-align: center;
        display: flex;
        flex-direction: column;
        gap: 5px;
      }
      .jf-palm-thumb-card img {
        width: 100%;
        height: 120px;
        object-fit: cover;
        border-radius: 8px;
        display: block;
      }
      .jf-mob-quickbar {
        display: none;
      }
      @media (max-width: 720px) {
        .jf-mob-quickbar {
          display: grid;
          grid-template-columns: repeat(4, minmax(0, 1fr));
          gap: 6px;
          padding: 8px 10px 4px;
        }
        .jf-mob-quickbar button, .jf-mob-quickbar a {
          min-height: 48px;
          border-radius: 11px;
          border: 1.5px solid #ffd54f;
          background: #3e2723;
          color: #fff8ee;
          font-size: 0.7rem;
          font-weight: 800;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          text-decoration: none;
          gap: 2px;
          padding: 4px;
        }
      }
    `;
    document.head.appendChild(st);
  }

  /* ===== SHARED PHONE TOOLS: COMPASS SYNC + PALM PHOTO STORE ===== */
  const COMPASS_STORAGE_KEY = "astrolabe_compass_saved_v1";
  const COMPASS_BY_PHONE_KEY = "astrolabe_compass_by_phone_v1";
  const PALM_DB_NAME = "astrolabe_palm_photos_db";
  const PALM_STORE = "hands";
  const WWW_COMPASS_URL = "https://www.astrolabglobal.com/compass-check.html";
  const WWW_PALM_URL = "https://www.astrolabglobal.com/palm-capture.html";

  function normalizePhoneKey(phone) {
    const d = String(phone || "").replace(/\D/g, "");
    return d.length > 10 ? d.slice(-10) : d;
  }

  function openPalmDb() {
    return new Promise((resolve, reject) => {
      if (typeof indexedDB === "undefined") { reject(new Error("IndexedDB unavailable.")); return; }
      const req = indexedDB.open(PALM_DB_NAME, 1);
      req.onupgradeneeded = (ev) => {
        const db = ev.target.result;
        if (!db.objectStoreNames.contains(PALM_STORE)) db.createObjectStore(PALM_STORE, { keyPath: "slot" });
      };
      req.onsuccess = () => resolve(req.result);
      req.onerror = () => reject(req.error);
    });
  }

  async function savePalmPhoto(slot, dataUrl, name) {
    if (!slot || !dataUrl) return false;
    const db = await openPalmDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(PALM_STORE, "readwrite");
      tx.objectStore(PALM_STORE).put({ slot, dataUrl, name: name || "", updatedAt: Date.now() });
      tx.oncomplete = () => { db.close(); resolve(true); };
      tx.onerror = () => { db.close(); reject(tx.error); };
    });
  }

  async function getSavedPalmPhotos() {
    try {
      const db = await openPalmDb();
      return new Promise((resolve) => {
        const tx = db.transaction(PALM_STORE, "readonly");
        const req = tx.objectStore(PALM_STORE).getAll();
        req.onsuccess = () => {
          db.close();
          const map = { left: "", right: "", side: "", name: "" };
          (req.result || []).forEach((r) => {
            if (r && r.slot && r.dataUrl) map[r.slot] = r.dataUrl;
            if (r && r.name && !map.name) map.name = r.name;
          });
          resolve(map);
        };
        req.onerror = () => { db.close(); resolve({ left: "", right: "", side: "", name: "" }); };
      });
    } catch (_) {
      return { left: "", right: "", side: "", name: "" };
    }
  }

  async function deletePalmPhoto(slot) {
    const db = await openPalmDb();
    return new Promise((resolve, reject) => {
      const tx = db.transaction(PALM_STORE, "readwrite");
      tx.objectStore(PALM_STORE).delete(slot);
      tx.oncomplete = () => { db.close(); resolve(true); };
      tx.onerror = () => { db.close(); reject(tx.error); };
    });
  }

  function compressPalmImage(file) {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onerror = () => reject(new Error("Could not read image."));
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => resolve(String(reader.result || ""));
        img.onload = () => {
          const maxSide = 960;
          let w = img.width, h = img.height;
          if (w > maxSide || h > maxSide) {
            if (w >= h) { h = Math.round(h * maxSide / w); w = maxSide; }
            else { w = Math.round(w * maxSide / h); h = maxSide; }
          }
          const c = document.createElement("canvas");
          c.width = w; c.height = h;
          c.getContext("2d").drawImage(img, 0, 0, w, h);
          resolve(c.toDataURL("image/jpeg", 0.78));
        };
        img.src = String(reader.result || "");
      };
      reader.readAsDataURL(file);
    });
  }

  function getSavedCompassData(phone) {
    try {
      const key = normalizePhoneKey(phone);
      if (key && key.length >= 10) {
        const map = JSON.parse(localStorage.getItem(COMPASS_BY_PHONE_KEY) || "{}");
        const entry = map && map[key];
        if (entry && Array.isArray(entry.items) && entry.items.length) return entry;
      }
      const raw = localStorage.getItem(COMPASS_STORAGE_KEY);
      if (!raw) return null;
      const p = JSON.parse(raw);
      if (!p || !Array.isArray(p.items) || !p.items.length) return null;
      if (key && key.length >= 10 && p.phone && normalizePhoneKey(p.phone) !== key) return null;
      return p;
    } catch (_) { return null; }
  }

  function saveCompassSnapshot(items, label, phone, gps) {
    try {
      const normPhone = normalizePhoneKey(phone);
      const payload = {
        v: 2,
        savedAt: Date.now(),
        phone: normPhone || "",
        label: label || "",
        lat: gps && gps.lat != null ? gps.lat : null,
        lon: gps && gps.lon != null ? gps.lon : null,
        items: (items || []).filter((x) => x && x.typeId && x.degree !== "" && !isNaN(Number(x.degree)))
          .map((x) => ({ typeId: x.typeId, degree: String(((Math.round(Number(x.degree)) % 360) + 360) % 360) }))
      };
      localStorage.setItem(COMPASS_STORAGE_KEY, JSON.stringify(payload));
      if (normPhone && normPhone.length >= 10) {
        const map = JSON.parse(localStorage.getItem(COMPASS_BY_PHONE_KEY) || "{}");
        map[normPhone] = payload;
        localStorage.setItem(COMPASS_BY_PHONE_KEY, JSON.stringify(map));
      }
      return payload;
    } catch (_) { return null; }
  }

  function decodeCompassSyncCode(code) {
    const clean = String(code || "").trim();
    if (!clean) return null;
    const raw = clean.startsWith("CMP1:") ? clean.slice(5) : clean;
    try {
      const b64 = raw.replace(/-/g, "+").replace(/_/g, "/");
      const json = decodeURIComponent(escape(atob(b64)));
      const parsed = JSON.parse(json);
      if (parsed && Array.isArray(parsed.items) && parsed.items.length) {
        try { localStorage.setItem(COMPASS_STORAGE_KEY, JSON.stringify(parsed)); } catch (_) {}
        return parsed;
      }
    } catch (_) {}
    return null;
  }

  const ANDROID_APP_DEEP_LINK = "astrolabe://open";
  const ANDROID_APP_PACKAGE = "com.aistudio.astrolabe.celest";
  const ANDROID_APK_ACTIONS_URL = "https://github.com/astrolabglobal/astrolabglobal/actions";

  function isInsideAndroidApp() {
    try {
      if (window.__ASTROLABE_IN_APP__ === true) return true;
      const q = new URLSearchParams(window.location.search);
      if (q.get("inApp") === "1") return true;
      if (typeof navigator !== "undefined" && /AstrolabAndroidApp/i.test(navigator.userAgent || "")) return true;
    } catch (_) {}
    return false;
  }

  function showOpenAndroidFallback(isAndroidDevice) {
    let note = document.getElementById("jfOpenAndroidFallback");
    if (!note) {
      note = document.createElement("div");
      note.id = "jfOpenAndroidFallback";
      note.className = "no-print";
      note.style.cssText = [
        "width:100%",
        "box-sizing:border-box",
        "background:#fff8e1",
        "color:#3e2723",
        "padding:8px 12px",
        "display:flex",
        "align-items:center",
        "justify-content:center",
        "flex-wrap:wrap",
        "gap:8px",
        "border-bottom:1.5px solid #d4a017",
        "font-size:0.79rem",
        "font-weight:700",
        "text-align:center",
        "position:relative",
        "z-index:119"
      ].join(";");
      const banner = document.getElementById("jfOpenAndroidBanner");
      if (banner && banner.parentNode) {
        banner.parentNode.insertBefore(note, banner.nextSibling);
      } else if (document.body) {
        document.body.insertBefore(note, document.body.firstChild);
      }
    }
    const msg = isAndroidDevice
      ? "App didn't open automatically? Install the latest Astrolab△E Android APK or tap Try Again."
      : "You're on a computer/browser without the Android app. Open this website on your Android phone to launch the app, or download the APK below.";
    note.innerHTML = `
      <span>${msg}</span>
      ${isAndroidDevice ? `<a href="${ANDROID_APP_DEEP_LINK}" style="display:inline-flex;align-items:center;padding:4px 10px;border-radius:999px;background:#0b5d32;color:#fff;text-decoration:none;font-weight:800;font-size:0.76rem;">Open App</a>` : ""}
      <a href="${ANDROID_APK_ACTIONS_URL}" target="_blank" rel="noopener" style="display:inline-flex;align-items:center;padding:4px 10px;border-radius:999px;background:#1565c0;color:#fff;text-decoration:none;font-weight:800;font-size:0.76rem;">Download APK ↗</a>
      <button type="button" id="jfCloseAndroidFallback" aria-label="Close notice" style="border:1px solid #bcaaa4;background:#fff;color:#4e342e;border-radius:999px;padding:3px 9px;font-weight:800;font-size:0.74rem;cursor:pointer;">✕</button>
    `;
    const closeBtn = document.getElementById("jfCloseAndroidFallback");
    if (closeBtn) closeBtn.onclick = () => { note.remove(); };
  }

  function injectAndroidAppTopBanner() {
    if (isInsideAndroidApp()) return;
    if (document.getElementById("jfOpenAndroidBanner")) return;
    if (!document.body) return;
    const isAndroidDevice = /Android/i.test(navigator.userAgent || "");
    const launchHref = isAndroidDevice
      ? `intent://open#Intent;scheme=astrolabe;package=${ANDROID_APP_PACKAGE};end`
      : ANDROID_APP_DEEP_LINK;
    const bar = document.createElement("div");
    bar.id = "jfOpenAndroidBanner";
    bar.className = "no-print";
    bar.style.cssText = [
      "width:100%",
      "box-sizing:border-box",
      "background:linear-gradient(90deg,#0b5d32 0%,#1565c0 100%)",
      "color:#fff",
      "padding:7px 12px",
      "display:flex",
      "align-items:center",
      "justify-content:center",
      "flex-wrap:wrap",
      "gap:8px",
      "border-bottom:2px solid #ffd54f",
      "font-size:0.8rem",
      "font-weight:800",
      "text-align:center",
      "position:relative",
      "z-index:120"
    ].join(";");
    bar.innerHTML = `
      <span>📱 Using a phone? <strong>You can open our Android software here</strong> · फोन पर हैं? यहाँ से Android ऐप खोलें</span>
      <a href="${launchHref}" id="jfOpenAndroidBtn" style="display:inline-flex;align-items:center;gap:5px;min-height:34px;padding:5px 13px;border-radius:999px;background:#ffd54f;color:#26160e;text-decoration:none;font-weight:900;font-size:0.78rem;border:1.5px solid #fff;box-shadow:0 2px 6px rgba(0,0,0,0.22);">Open Android App →</a>
    `;
    document.body.insertBefore(bar, document.body.firstChild);
    const btn = document.getElementById("jfOpenAndroidBtn");
    if (btn) {
      btn.addEventListener("click", (ev) => {
        if (!isAndroidDevice) {
          ev.preventDefault();
          showOpenAndroidFallback(false);
          return;
        }
        const started = Date.now();
        setTimeout(() => {
          if (document.visibilityState === "visible" && Date.now() - started < 2400) {
            showOpenAndroidFallback(true);
          }
        }, 1200);
      });
    }
  }

  function init(cfg) {
    currentCfg = Object.assign({}, currentCfg, cfg || {});
    injectStyles();
    injectMobileEaseStyles();
    injectAndroidAppTopBanner();
    if (cfg && cfg.flowBarId) renderFlowBar(cfg.flowBarId);
    if (cfg && cfg.aboutExtrasId) renderAboutExtras(cfg.aboutExtrasId);
    if (cfg && cfg.pkgAnalogyId) renderPackagesAnalogyBanner(cfg.pkgAnalogyId);
  }

  window.AstrolabPhoneTools = {
    COMPASS_STORAGE_KEY,
    COMPASS_BY_PHONE_KEY,
    WWW_COMPASS_URL,
    WWW_PALM_URL,
    normalizePhoneKey,
    getSavedCompassData,
    saveCompassSnapshot,
    decodeCompassSyncCode,
    savePalmPhoto,
    getSavedPalmPhotos,
    deletePalmPhoto,
    compressPalmImage
  };

  window.AstrolabJourney = {
    init,
    renderFlowBar,
    renderAboutExtras,
    renderPackagesAnalogyBanner,
    refreshAllAboutMedia,
    openSurpriseDiscountModal,
    openConclusionModal,
    openDisclaimerListModal,
    openUploadVasVidModal,
    openUploadPatientMediaModal,
    openUploadDrPhotoModal,
    deleteMedia,
    closeModal: closeJfModal,
    _dlById: dlById
  };
})();
