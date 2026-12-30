/* Astrolab△E — Android-Parity Bank / GPay Payment PDF Statement Matcher & Ticket Reconciler
 * Exact parity with:
 *   - com.example.astrology.PdfStatementMatcher
 *   - com.example.ui.components.UpiTicketStore
 *   - com.example.ui.components.PdfSearchResultsDialog
 *   - com.example.ui.components.ManualUpiRecordsDialog
 * Works 100% offline in browsers using native DecompressionStream (FlateDecode) + IndexedDB blob persistence.
 */
(function (global) {
  "use strict";

  const STARTING_GREEN_SERIAL = 1009;
  const DISCOUNTED_BUNDLE_TOTAL_INR = 500;
  const DISCOUNTED_BUNDLE_UNIT_INR = 100;
  const DISCOUNTED_BUNDLE_SLOTS = 5;
  const GPAY_EXACT_REGEX = /^gpay_statement_.+\..+_.+\..+$/i;
  const KNOWN_PACKAGE_AMOUNTS = new Set([100, 200, 400, 500, 1000, 1800, 3000]);

  const PAYMENT_MATCH_SOURCE = {
    NONE: { key: "NONE", label: "Not Matched in Manual Feed or PDF", shortLabel: "Not Matched (Manual / PDF)" },
    PDF_UPLOAD: { key: "PDF_UPLOAD", label: "Matched from PDF Uploaded File", shortLabel: "Matched from PDF Uploaded File" },
    MANUAL_FEED: { key: "MANUAL_FEED", label: "Matched with Manual Feed Data", shortLabel: "Matched with Manual Feed Data" },
    BOTH: { key: "BOTH", label: "Matched: Manual Feed & PDF Uploaded File", shortLabel: "Manual Feed & PDF Uploaded File" }
  };

  function isGpayStatementExactPattern(displayName) {
    return GPAY_EXACT_REGEX.test(String(displayName || "").trim().toLowerCase());
  }

  function isGpayStatementFileName(displayName) {
    const lower = String(displayName || "").trim().toLowerCase();
    return isGpayStatementExactPattern(lower) || lower.startsWith("gpay_statement_");
  }

  function detectStatementKind(displayName) {
    const name = String(displayName || "").trim();
    if (isGpayStatementExactPattern(name)) return { code: "GPAY_EXACT", label: "GPAY", isGpay: true };
    if (isGpayStatementFileName(name)) return { code: "GPAY", label: "GPAY", isGpay: true };
    const low = name.toLowerCase();
    if (low.includes("gpay") || low.includes("google") || low.includes("googlepay")) return { code: "GPAY", label: "GPAY", isGpay: true };
    if (low.includes("bank") || low.includes("stmt") || low.includes("statement") || low.includes("passbook") || low.includes("hdfc") || low.includes("icici") || low.includes("sbi") || low.includes("axis") || low.includes("pnb") || low.includes("kotak") || low.includes("upi") || low.includes("paytm") || low.includes("phonepe")) {
      return { code: "BANK", label: "BANK / UPI", isGpay: false };
    }
    return { code: "PDF", label: "PDF", isGpay: false };
  }

  function nextGreenSerialNumber(existingMaxSerial) {
    const maxVal = Number.isFinite(Number(existingMaxSerial)) ? Math.floor(Number(existingMaxSerial)) : 0;
    return Math.max(maxVal, STARTING_GREEN_SERIAL - 1) + 1;
  }

  function getMaxEntryGreenSerial(entries) {
    let maxS = 0;
    (Array.isArray(entries) ? entries : []).forEach((e) => {
      const s = Number(e && e.serialNumber);
      if (Number.isFinite(s) && s >= STARTING_GREEN_SERIAL && s > maxS) maxS = Math.floor(s);
    });
    return maxS;
  }

  function extractReferenceToken(rawPaymentRef) {
    const trimmed = String(rawPaymentRef || "").trim();
    if (!trimmed) return "";
    const segments = trimmed.split("·").map((s) => s.trim());
    for (let i = 0; i < segments.length; i++) {
      const seg = segments[i];
      const lower = seg.toLowerCase();
      if (lower.startsWith("ref:")) return seg.slice(4).trim();
      if (lower.startsWith("gpay txn:")) return seg.slice(9).trim();
      if (lower.startsWith("utr:")) return seg.slice(4).trim();
    }
    return segments[0] || "";
  }

  function normalizeForSearch(input) {
    return String(input || "")
      .toUpperCase()
      .replace(/[\s\u00A0-]+/g, "");
  }

  function matchesReference(purchaserRef, manualRef) {
    const a = normalizeForSearch(extractReferenceToken(purchaserRef));
    const b = normalizeForSearch(extractReferenceToken(manualRef));
    return a.length >= 4 && b.length >= 4 && a === b;
  }

  function findMatchingNormalizedRef(purchaserRef, manualNormalizedRefs) {
    const tokenNorm = normalizeForSearch(extractReferenceToken(purchaserRef));
    if (tokenNorm.length < 4) return null;
    const list = Array.isArray(manualNormalizedRefs) ? manualNormalizedRefs : [];
    for (let i = 0; i < list.length; i++) {
      const candNorm = normalizeForSearch(list[i]);
      if (candNorm.length >= 4 && candNorm === tokenNorm) return candNorm;
    }
    return null;
  }

  function isRefLocked(rawRef, lockedNormalizedRefs) {
    if (!lockedNormalizedRefs) return false;
    const norm = normalizeForSearch(extractReferenceToken(rawRef));
    if (norm.length < 4) return false;
    if (lockedNormalizedRefs instanceof Set) return lockedNormalizedRefs.has(norm);
    return (Array.isArray(lockedNormalizedRefs) ? lockedNormalizedRefs : []).some((x) => normalizeForSearch(extractReferenceToken(x)) === norm);
  }

  function parseAmountInt(raw) {
    const cleaned = String(raw || "").trim().replace(/,/g, "");
    const m = cleaned.match(/(\d{2,6})(?:\.\d{1,2})?/);
    if (!m) return null;
    const n = parseInt(m[1], 10);
    return Number.isFinite(n) && n > 0 ? n : null;
  }

  function escapeRegex(s) {
    return String(s).replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
  }

  function extractAmountsNearRef(rawText, normalizedRef) {
    const text = String(rawText || "");
    const normRef = normalizeForSearch(normalizedRef);
    if (!text.trim() || normRef.length < 4) return [];
    const found = [];
    const seen = new Set();
    const fuzzyPattern = normRef.split("").map(escapeRegex).join("\\s*");
    const refRegex = new RegExp(fuzzyPattern, "gi");
    const amountRegex = /(?:₹|rs\.?|inr)?\s*(\d{1,3}(?:,\d{2,3})+|\d{2,5})(?:\.\d{1,2})?/gi;

    let refMatch;
    while ((refMatch = refRegex.exec(text)) !== null) {
      const start = Math.max(0, refMatch.index - 140);
      const end = Math.min(text.length, refMatch.index + refMatch[0].length + 140);
      const win = text.slice(start, end);
      amountRegex.lastIndex = 0;
      let amtMatch;
      while ((amtMatch = amountRegex.exec(win)) !== null) {
        const rawNum = amtMatch[1].replace(/,/g, "");
        if (normRef.includes(rawNum) && rawNum.length >= 4) continue;
        const val = parseInt(rawNum, 10);
        if (!Number.isFinite(val) || val <= 0) continue;
        const explicitCurr = /(?:₹|rs|inr|\.)/i.test(amtMatch[0]);
        if (KNOWN_PACKAGE_AMOUNTS.has(val) || (explicitCurr && val >= 50 && val <= 50000)) {
          if (!seen.has(val)) {
            seen.add(val);
            found.push(val);
          }
        }
      }
      if (refMatch[0].length === 0) refRegex.lastIndex++;
    }
    return found;
  }

  // ---- Pure-JS PDF String / Hex / Stream Text Extractor ----
  function bytesToLatin1(bytes, start, end) {
    const s = start || 0;
    const e = end == null ? bytes.length : end;
    let out = "";
    const CHUNK = 0x8000;
    for (let i = s; i < e; i += CHUNK) {
      out += String.fromCharCode.apply(null, bytes.subarray(i, Math.min(i + CHUNK, e)));
    }
    return out;
  }

  function decodeUtf8(bytes) {
    try {
      if (typeof TextDecoder !== "undefined") return new TextDecoder("utf-8", { fatal: false }).decode(bytes);
    } catch (_) {}
    return bytesToLatin1(bytes);
  }

  function indexOfAscii(haystack, needleStr, fromIndex) {
    const nLen = needleStr.length;
    const codes = new Array(nLen);
    for (let i = 0; i < nLen; i++) codes[i] = needleStr.charCodeAt(i);
    const maxStart = haystack.length - nLen;
    let i = Math.max(0, fromIndex || 0);
    while (i <= maxStart) {
      let ok = true;
      for (let j = 0; j < nLen; j++) {
        if (haystack[i + j] !== codes[j]) { ok = false; break; }
      }
      if (ok) return i;
      i++;
    }
    return -1;
  }

  function decodeHexString(hex) {
    const bytes = new Uint8Array(hex.length / 2);
    for (let i = 0; i < bytes.length; i++) {
      const val = parseInt(hex.slice(i * 2, i * 2 + 2), 16);
      if (isNaN(val)) return "";
      bytes[i] = val;
    }
    if (bytes.length >= 2 && bytes[0] === 0xFE && bytes[1] === 0xFF) {
      let s = "";
      for (let i = 2; i + 1 < bytes.length; i += 2) {
        const ch = (bytes[i] << 8) | bytes[i + 1];
        if (ch >= 32 && ch <= 126) s += String.fromCharCode(ch);
      }
      return s;
    }
    let printable = 0;
    for (let i = 0; i < bytes.length; i++) {
      if (bytes[i] >= 32 && bytes[i] <= 126) printable++;
    }
    return printable >= bytes.length * 0.7 ? bytesToLatin1(bytes) : "";
  }

  function extractPdfOperatorsText(content) {
    const out = [];
    let i = 0;
    const n = content.length;
    while (i < n) {
      const c = content.charAt(i);
      if (c === "(") {
        let depth = 1;
        i++;
        while (i < n && depth > 0) {
          const ch = content.charAt(i);
          if (ch === "\\" && i + 1 < n) {
            i++;
            const esc = content.charAt(i);
            if (esc === "n") out.push("\n");
            else if (esc === "r") out.push("\r");
            else if (esc === "t") out.push("\t");
            else if (esc === "b" || esc === "f") out.push(" ");
            else if (esc === "(" || esc === ")" || esc === "\\") out.push(esc);
            else if (esc >= "0" && esc <= "7") {
              let oct = esc;
              let cnt = 1;
              while (cnt < 3 && i + 1 < n && content.charAt(i + 1) >= "0" && content.charAt(i + 1) <= "7") {
                i++;
                oct += content.charAt(i);
                cnt++;
              }
              const code = parseInt(oct, 8);
              if (code >= 32 && code <= 126) out.push(String.fromCharCode(code));
            } else {
              out.push(esc);
            }
          } else if (ch === "(") {
            depth++;
            out.push(ch);
          } else if (ch === ")") {
            depth--;
            if (depth > 0) out.push(ch);
          } else {
            const code = ch.charCodeAt(0);
            if (code >= 32 && code <= 126) out.push(ch);
          }
          i++;
        }
        out.push(" ");
      } else if (c === "<" && i + 1 < n && content.charAt(i + 1) !== "<") {
        const end = content.indexOf(">", i + 1);
        if (end > i + 1 && end - i < 2048) {
          const hex = content.slice(i + 1, end).replace(/[^A-Za-z0-9]/g, "");
          if (hex.length >= 2 && hex.length % 2 === 0) {
            const decoded = decodeHexString(hex);
            if (decoded && decoded.trim()) out.push(decoded, " ");
          }
          i = end + 1;
        } else {
          i++;
        }
      } else {
        i++;
      }
    }
    return out.join("");
  }

  async function tryBrowserInflate(rawStream, format) {
    if (typeof DecompressionStream === "undefined" || typeof Blob === "undefined" || typeof Response === "undefined") {
      return null;
    }
    try {
      const ds = new DecompressionStream(format);
      const stream = new Blob([rawStream]).stream().pipeThrough(ds);
      const ab = await new Response(stream).arrayBuffer();
      const out = new Uint8Array(ab);
      return out.length > 0 ? out : null;
    } catch (_) {
      return null;
    }
  }

  function finalizeExtractedPdfText(outParts, pdfBytes) {
    let text = outParts.join("");
    const rawDoc = bytesToLatin1(pdfBytes);
    if (text.length < 16) {
      text += extractPdfOperatorsText(rawDoc) + "\n";
    }
    if (text.length < 16) {
      const tokens = rawDoc.match(/[A-Za-z0-9@._:/-]{4,}/g) || [];
      text += tokens.join(" ");
    }
    return text;
  }

  async function extractTextFromPdfBytesAsync(pdfBytesInput) {
    const pdfBytes = pdfBytesInput instanceof Uint8Array ? pdfBytesInput : new Uint8Array(pdfBytesInput || []);
    if (!pdfBytes.length) return "";
    const header = bytesToLatin1(pdfBytes, 0, Math.min(1024, pdfBytes.length));
    if (!header.includes("%PDF-")) {
      return decodeUtf8(pdfBytes);
    }
    const outParts = [];
    let pos = 0;
    while (pos < pdfBytes.length) {
      const sIdx = indexOfAscii(pdfBytes, "stream", pos);
      if (sIdx === -1) break;
      let dataStart = sIdx + 6;
      if (dataStart < pdfBytes.length && pdfBytes[dataStart] === 13) dataStart++;
      if (dataStart < pdfBytes.length && pdfBytes[dataStart] === 10) dataStart++;
      const eIdx = indexOfAscii(pdfBytes, "endstream", dataStart);
      if (eIdx === -1) break;
      let dataEnd = eIdx;
      if (dataEnd > dataStart && pdfBytes[dataEnd - 1] === 10) dataEnd--;
      if (dataEnd > dataStart && pdfBytes[dataEnd - 1] === 13) dataEnd--;
      if (dataEnd > dataStart) {
        const rawStream = pdfBytes.subarray(dataStart, dataEnd);
        const inflated = (await tryBrowserInflate(rawStream, "deflate")) || (await tryBrowserInflate(rawStream, "deflate-raw")) || rawStream;
        const streamText = bytesToLatin1(inflated);
        const parsed = extractPdfOperatorsText(streamText);
        if (parsed && parsed.trim()) outParts.push(parsed, "\n");
      }
      pos = eIdx + 9;
    }
    return finalizeExtractedPdfText(outParts, pdfBytes);
  }

  function extractTextFromPdfBytesSync(pdfBytesInput, inflateFn) {
    const pdfBytes = pdfBytesInput instanceof Uint8Array ? pdfBytesInput : new Uint8Array(pdfBytesInput || []);
    if (!pdfBytes.length) return "";
    const header = bytesToLatin1(pdfBytes, 0, Math.min(1024, pdfBytes.length));
    if (!header.includes("%PDF-")) {
      return decodeUtf8(pdfBytes);
    }
    const outParts = [];
    let pos = 0;
    while (pos < pdfBytes.length) {
      const sIdx = indexOfAscii(pdfBytes, "stream", pos);
      if (sIdx === -1) break;
      let dataStart = sIdx + 6;
      if (dataStart < pdfBytes.length && pdfBytes[dataStart] === 13) dataStart++;
      if (dataStart < pdfBytes.length && pdfBytes[dataStart] === 10) dataStart++;
      const eIdx = indexOfAscii(pdfBytes, "endstream", dataStart);
      if (eIdx === -1) break;
      let dataEnd = eIdx;
      if (dataEnd > dataStart && pdfBytes[dataEnd - 1] === 10) dataEnd--;
      if (dataEnd > dataStart && pdfBytes[dataEnd - 1] === 13) dataEnd--;
      if (dataEnd > dataStart) {
        const rawStream = pdfBytes.subarray(dataStart, dataEnd);
        let decoded = rawStream;
        if (typeof inflateFn === "function") {
          try {
            const inf = inflateFn(rawStream);
            if (inf && inf.length) decoded = inf;
          } catch (_) {}
        }
        const streamText = bytesToLatin1(decoded);
        const parsed = extractPdfOperatorsText(streamText);
        if (parsed && parsed.trim()) outParts.push(parsed, "\n");
      }
      pos = eIdx + 9;
    }
    return finalizeExtractedPdfText(outParts, pdfBytes);
  }

  function buildResultFromText(extractedText, entries, manualNormalizedRefs, lockedNormalizedRefs) {
    const rawText = String(extractedText || "");
    const normalizedPdf = normalizeForSearch(rawText);
    const lockedNormSet = new Set(
      (Array.isArray(lockedNormalizedRefs) ? lockedNormalizedRefs : Array.from(lockedNormalizedRefs || []))
        .map((r) => normalizeForSearch(extractReferenceToken(r)))
        .filter((r) => r.length >= 4)
    );
    const manualNormSet = new Set(
      (Array.isArray(manualNormalizedRefs) ? manualNormalizedRefs : Array.from(manualNormalizedRefs || []))
        .map((r) => normalizeForSearch(extractReferenceToken(r)))
        .filter((r) => r.length >= 4 && !lockedNormSet.has(r))
    );

    // First-come-first-served ordering: earliest registration time first, then lowest id.
    const fcfsEntries = (Array.isArray(entries) ? entries.slice() : []).sort((a, b) => {
      const ta = Number(a.registeredAtMillis || a.createdAtMillis || 0);
      const tb = Number(b.registeredAtMillis || b.createdAtMillis || 0);
      if (ta !== tb) return ta - tb;
      return String(a.id || "").localeCompare(String(b.id || ""));
    });

    // Seed claimed set with explicitly locked refs + already confirmed (Green) entries
    const claimedNormalizedRefs = new Set(lockedNormSet);
    fcfsEntries.forEach((entry) => {
      if (entry && entry.paymentConfirmed) {
        const norm = normalizeForSearch(extractReferenceToken(entry.paymentReference));
        if (norm.length >= 4) claimedNormalizedRefs.add(norm);
      }
    });

    let nextSerial = nextGreenSerialNumber(getMaxEntryGreenSerial(fcfsEntries));
    const items = [];
    let newlyConfirmedCount = 0;
    let duplicateCount = 0;

    for (let i = 0; i < fcfsEntries.length; i++) {
      const entry = fcfsEntries[i];
      if (!entry) continue;
      const token = extractReferenceToken(entry.paymentReference);
      if (!token) continue;
      const normalizedToken = normalizeForSearch(token);
      if (normalizedToken.length < 4) continue;

      const foundInPdf = normalizedPdf.includes(normalizedToken);
      const foundInManual = manualNormSet.has(normalizedToken);
      const source = (foundInPdf && foundInManual)
        ? PAYMENT_MATCH_SOURCE.BOTH
        : (foundInManual ? PAYMENT_MATCH_SOURCE.MANUAL_FEED : (foundInPdf ? PAYMENT_MATCH_SOURCE.PDF_UPLOAD : PAYMENT_MATCH_SOURCE.NONE));

      const priceLabel = entry.priceLabel || (entry.paidAmountInr ? `₹${entry.paidAmountInr}` : (entry.priceValue ? `₹${entry.priceValue}` : "—"));
      const pdfAmounts = foundInPdf ? extractAmountsNearRef(rawText, normalizedToken) : [];

      if (entry.paymentConfirmed) {
        const serial = Number(entry.serialNumber) >= STARTING_GREEN_SERIAL ? Math.floor(Number(entry.serialNumber)) : nextSerial++;
        items.push({
          entryId: entry.id,
          personName: entry.personName || "Client",
          packageTitle: entry.packageTitle || "Package",
          priceLabel,
          referenceToken: token,
          matched: true,
          alreadyConfirmed: true,
          isDuplicate: false,
          assignedSerialNumber: serial,
          matchSource: source,
          pdfAmounts
        });
        continue;
      }

      if (foundInPdf || foundInManual) {
        if (claimedNormalizedRefs.has(normalizedToken)) {
          duplicateCount += 1;
          items.push({
            entryId: entry.id,
            personName: entry.personName || "Client",
            packageTitle: entry.packageTitle || "Package",
            priceLabel,
            referenceToken: token,
            matched: false,
            alreadyConfirmed: false,
            isDuplicate: true,
            assignedSerialNumber: null,
            matchSource: source,
            pdfAmounts
          });
        } else {
          claimedNormalizedRefs.add(normalizedToken);
          const assignedSerial = nextSerial++;
          newlyConfirmedCount += 1;
          items.push({
            entryId: entry.id,
            personName: entry.personName || "Client",
            packageTitle: entry.packageTitle || "Package",
            priceLabel,
            referenceToken: token,
            matched: true,
            alreadyConfirmed: false,
            isDuplicate: false,
            assignedSerialNumber: assignedSerial,
            matchSource: source,
            pdfAmounts
          });
        }
      } else {
        items.push({
          entryId: entry.id,
          personName: entry.personName || "Client",
          packageTitle: entry.packageTitle || "Package",
          priceLabel,
          referenceToken: token,
          matched: false,
          alreadyConfirmed: false,
          isDuplicate: Boolean(entry.isDuplicateRef),
          assignedSerialNumber: null,
          matchSource: PAYMENT_MATCH_SOURCE.NONE,
          pdfAmounts: []
        });
      }
    }

    return {
      ok: true,
      extractedCharCount: rawText.length,
      rawText,
      normalizedText: normalizedPdf,
      items,
      newlyConfirmedCount,
      duplicateCount
    };
  }

  function matchEntriesFromText(extractedText, entries, manualNormalizedRefs, lockedNormalizedRefs) {
    const merged = String(extractedText || "");
    if (!merged.trim() || merged.replace(/\s+/g, "").length < 4) {
      return {
        ok: false,
        message: "No readable text found in the uploaded PDF(s). They may be scanned/image-only or password-protected. Please upload text-based Google Pay or bank statement PDFs."
      };
    }
    return buildResultFromText(merged, entries, manualNormalizedRefs, lockedNormalizedRefs);
  }

  function verifyTicketAgainstSources(extractedTextsList, manualRefsAndAmounts, ticketUpiRef, ticketAmountInr, singlePackageAmountInr) {
    const tokenNorm = normalizeForSearch(extractReferenceToken(ticketUpiRef));
    if (tokenNorm.length < 4) {
      return {
        refMatchedInManual: false,
        refMatchedInPdf: false,
        refMatchedAny: false,
        manualAmountInr: null,
        pdfAmountsFound: [],
        detectedAmountInr: null,
        singleAmountMatched: false,
        isFivePackageBundle: false,
        matchSourceLabel: "Invalid UPI Ref",
        summaryMessage: "Ticket UPI Ref No is too short to verify."
      };
    }

    const manualList = Array.isArray(manualRefsAndAmounts) ? manualRefsAndAmounts : [];
    const matchedManual = manualList.find((m) => m && matchesReference(ticketUpiRef, m.ref || m.referenceNumber || m.upiReference || ""));
    const refInManual = Boolean(matchedManual);
    const manualAmt = matchedManual ? parseAmountInt(matchedManual.amount || matchedManual.amountText || matchedManual.amountLabel || "") : null;

    const mergedRawText = (Array.isArray(extractedTextsList) ? extractedTextsList : []).filter(Boolean).join("\n");
    const mergedCompact = normalizeForSearch(mergedRawText);
    const refInPdf = mergedCompact.length > 0 && mergedCompact.includes(tokenNorm);
    const pdfAmounts = refInPdf ? extractAmountsNearRef(mergedRawText, tokenNorm) : [];

    if (!refInManual && !refInPdf) {
      return {
        refMatchedInManual: false,
        refMatchedInPdf: false,
        refMatchedAny: false,
        manualAmountInr: null,
        pdfAmountsFound: [],
        detectedAmountInr: null,
        singleAmountMatched: false,
        isFivePackageBundle: false,
        matchSourceLabel: "Not Matched",
        summaryMessage: `UPI Ref No ${tokenNorm} not found yet in uploaded GPay records or bank statement PDFs.`
      };
    }

    const sourceLabel = (refInManual && refInPdf)
      ? "Both (GPay Records & PDF)"
      : (refInManual ? "GPay Payment Details" : "Uploaded Statement PDF");

    const tktAmt = Number(ticketAmountInr) || 0;
    const singleAmt = Number(singlePackageAmountInr) || 0;
    const detectedAmt = (manualAmt && manualAmt > 0 ? manualAmt : null)
      || pdfAmounts.find((v) => v === DISCOUNTED_BUNDLE_TOTAL_INR)
      || pdfAmounts.find((v) => singleAmt > 0 && v === singleAmt)
      || pdfAmounts.find((v) => tktAmt > 0 && v === tktAmt)
      || pdfAmounts[0]
      || null;

    const isBundle500 = detectedAmt === DISCOUNTED_BUNDLE_TOTAL_INR
      || tktAmt === DISCOUNTED_BUNDLE_TOTAL_INR
      || (detectedAmt !== null && singleAmt > 0 && detectedAmt !== singleAmt && detectedAmt > 0);

    const expectedSingle = singleAmt > 0 ? singleAmt : tktAmt;
    const singleMatched = !isBundle500 && (
      detectedAmt === null
      || expectedSingle <= 0
      || detectedAmt === expectedSingle
      || pdfAmounts.includes(expectedSingle)
    );

    let summaryMessage;
    if (isBundle500) {
      const amtText = detectedAmt && detectedAmt > 0 ? `Rs ${detectedAmt}` : "Rs 500";
      summaryMessage = `UPI Ref matched in ${sourceLabel}, amount (${amtText}) indicates discounted 5-package payment (5 × Rs 100 Vastu/Astro). Match this same UPI Ref No 5 times.`;
    } else if (singleMatched) {
      const amtText = detectedAmt ? ` · Rs ${detectedAmt}` : "";
      summaryMessage = `UPI Ref & single package amount verified in ${sourceLabel}${amtText}.`;
    } else {
      summaryMessage = `UPI Ref matched in ${sourceLabel}, but amount needs verification.`;
    }

    return {
      refMatchedInManual: refInManual,
      refMatchedInPdf: refInPdf,
      refMatchedAny: true,
      manualAmountInr: manualAmt,
      pdfAmountsFound: pdfAmounts,
      detectedAmountInr: detectedAmt,
      singleAmountMatched: singleMatched,
      isFivePackageBundle: isBundle500,
      matchSourceLabel: sourceLabel,
      summaryMessage
    };
  }

  // ---- Two-Way Ticket Reconciliation (UpiTicketStore.kt parity) ----
  function _ticketEffectiveRequiredSlots(t) {
    const req = Number(t.requiredSlotsCount) || 0;
    const matchedAmt = Number(t.matchedAmountInr || t.receivedAmountInr) || 0;
    const pkgAmt = Number(t.packageAmountInr) || 0;
    if (req >= 2) return req;
    if (matchedAmt === DISCOUNTED_BUNDLE_TOTAL_INR || t.isJointPayment || t.status === "PARTIAL_BUNDLE") return DISCOUNTED_BUNDLE_SLOTS;
    if (matchedAmt > pkgAmt && pkgAmt > 0) return Math.max(2, Math.min(20, Math.floor(matchedAmt / pkgAmt)));
    return 1;
  }

  function _ticketEffectiveTotalAmount(t) {
    const matchedAmt = Number(t.matchedAmountInr || t.receivedAmountInr) || 0;
    if (matchedAmt > 0) return matchedAmt;
    if (t.isJointPayment || t.status === "PARTIAL_BUNDLE" || Number(t.expectedAmountInr) === DISCOUNTED_BUNDLE_TOTAL_INR) {
      return Number(t.expectedAmountInr) || DISCOUNTED_BUNDLE_TOTAL_INR;
    }
    return Math.max(Number(t.expectedAmountInr) || 0, Number(t.packageAmountInr) || 0, parseAmountInt(t.amountLabel || "") || 0);
  }

  function reconcileAllTickets(ticketsList) {
    const list = Array.isArray(ticketsList) ? ticketsList.map((t) => ({ ...t })) : [];
    const groups = new Map();
    list.forEach((t, idx) => {
      const ref = normalizeForSearch(extractReferenceToken(t.enteredUpiRef || t.upiRefNumber || ""));
      if (!ref || ref.length < 4) return;
      if (!groups.has(ref)) groups.set(ref, []);
      groups.get(ref).push(idx);
    });

    let reconciledGroups = 0;
    const now = Date.now();
    groups.forEach((indices) => {
      if (indices.length < 2) return;
      const group = indices.map((i) => list[i]);
      const anchor = group.slice().sort((a, b) => {
        const sa = Number(a.matchedSlotsCount) || 0;
        const sb = Number(b.matchedSlotsCount) || 0;
        if (sb !== sa) return sb - sa;
        const ma = Number(a.matchedAmountInr || a.receivedAmountInr) || 0;
        const mb = Number(b.matchedAmountInr || b.receivedAmountInr) || 0;
        if (mb !== ma) return mb - ma;
        return Number(b.createdAtMillis || 0) - Number(a.createdAtMillis || 0);
      })[0];

      const maxMatched = Math.max(...group.map((g) => Number(g.matchedAmountInr || g.receivedAmountInr) || 0), 0);
      const reconciledTotalAmt = maxMatched > 0 ? maxMatched : Math.max(...group.map(_ticketEffectiveTotalAmount), 0);
      const posPkg = group.map((g) => Number(g.packageAmountInr) || 0).filter((v) => v > 0);
      let reconciledUnitAmt = DISCOUNTED_BUNDLE_UNIT_INR;
      if (reconciledTotalAmt === DISCOUNTED_BUNDLE_TOTAL_INR && (posPkg.includes(DISCOUNTED_BUNDLE_UNIT_INR) || group.some((g) => g.isJointPayment || g.status === "PARTIAL_BUNDLE"))) {
        reconciledUnitAmt = DISCOUNTED_BUNDLE_UNIT_INR;
      } else if (posPkg.some((v) => v < reconciledTotalAmt)) {
        reconciledUnitAmt = Math.min(...posPkg.filter((v) => v < reconciledTotalAmt));
      } else if (posPkg.length) {
        reconciledUnitAmt = Math.min(...posPkg);
      }
      const computedSlots = (reconciledTotalAmt > reconciledUnitAmt && reconciledUnitAmt > 0)
        ? Math.max(2, Math.min(20, Math.floor(reconciledTotalAmt / reconciledUnitAmt)))
        : 1;
      const reconciledRequiredSlots = Math.max(...group.map(_ticketEffectiveRequiredSlots), computedSlots);

      const mergedSlots = Array.isArray(anchor.slotAssignments) ? anchor.slotAssignments.slice() : [];
      const anchorSlotCount = Number(anchor.matchedSlotsCount) || 0;
      while (mergedSlots.length < anchorSlotCount) mergedSlots.push(anchor.clientCategory || "Astro");

      group.forEach((sib) => {
        if (sib.ticketNumber === anchor.ticketNumber) return;
        const sibSlots = Array.isArray(sib.slotAssignments) ? sib.slotAssignments.slice() : [];
        const sibSlotCount = Number(sib.matchedSlotsCount) || 0;
        while (sibSlots.length < sibSlotCount) sibSlots.push(sib.clientCategory || "Astro");
        const alreadyLinked = (Array.isArray(anchor.linkedTicketNumbers) && anchor.linkedTicketNumbers.includes(sib.ticketNumber))
          || (Array.isArray(sib.linkedTicketNumbers) && sib.linkedTicketNumbers.includes(anchor.ticketNumber));
        if (!alreadyLinked && sibSlots.length > 0 && mergedSlots.length > 0) {
          sibSlots.forEach((cat) => { if (mergedSlots.length < reconciledRequiredSlots) mergedSlots.push(cat); });
        } else if (sibSlots.length > mergedSlots.length) {
          mergedSlots.length = 0;
          sibSlots.forEach((cat) => mergedSlots.push(cat));
        }
      });

      const anyConfirmedSingle = group.some((g) => g.status === "CONFIRMED" && reconciledRequiredSlots === 1);
      const finalSlotCount = anyConfirmedSingle ? reconciledRequiredSlots : Math.max(0, Math.min(reconciledRequiredSlots, mergedSlots.length));
      const finalAssignments = mergedSlots.slice(0, finalSlotCount);
      const hasAnyVer = finalSlotCount > 0 || group.some((g) => (Number(g.matchedAmountInr || g.receivedAmountInr) || 0) > 0 || g.status !== "PENDING");
      const allDone = hasAnyVer && finalSlotCount >= reconciledRequiredSlots;
      const unifiedStatus = allDone ? "CONFIRMED" : (hasAnyVer && (reconciledRequiredSlots >= 2 || finalSlotCount > 0) ? "PARTIAL_BUNDLE" : "PENDING");
      const matchedAmt = allDone ? reconciledTotalAmt : (hasAnyVer ? Math.min(reconciledTotalAmt, finalSlotCount * reconciledUnitAmt) : 0);
      const pendingAmt = allDone ? 0 : Math.max(0, reconciledTotalAmt - matchedAmt);
      const pct = allDone ? 100 : (reconciledRequiredSlots > 0 ? Math.min(100, Math.round((finalSlotCount / reconciledRequiredSlots) * 100)) : 0);
      const bestSource = anchor.matchedSource || (group.find((g) => g.matchedSource) || {}).matchedSource || "";

      let changed = false;
      indices.forEach((idx) => {
        const cur = list[idx];
        const siblings = group.map((g) => g.ticketNumber).filter((no) => no !== cur.ticketNumber);
        const summary = hasAnyVer
          ? `Reconciled ↔ ${siblings.join(", ")} · ${finalSlotCount}/${reconciledRequiredSlots} (${pct}% · Rs ${matchedAmt} verified, Rs ${pendingAmt} pending)`
          : `Linked ↔ ${siblings.join(", ")} · Awaiting verification (Rs ${reconciledTotalAmt})`;
        const prevLinks = (cur.linkedTicketNumbers || []).join(",");
        const nextLinks = siblings.join(",");
        if (cur.status !== unifiedStatus || cur.matchedSlotsCount !== finalSlotCount || cur.requiredSlotsCount !== reconciledRequiredSlots || prevLinks !== nextLinks || cur.lastReconciledSummary !== summary) {
          changed = true;
        }
        cur.status = unifiedStatus;
        cur.isJointPayment = cur.isJointPayment || reconciledRequiredSlots >= 2;
        if (bestSource) cur.matchedSource = bestSource;
        if (reconciledTotalAmt > 0) {
          cur.expectedAmountInr = Math.max(Number(cur.expectedAmountInr) || 0, reconciledTotalAmt);
          if (hasAnyVer) {
            cur.matchedAmountInr = reconciledTotalAmt;
            cur.receivedAmountInr = Math.max(Number(cur.receivedAmountInr) || 0, matchedAmt);
          }
        }
        cur.packageAmountInr = Number(cur.packageAmountInr) || reconciledUnitAmt;
        cur.requiredSlotsCount = reconciledRequiredSlots;
        cur.matchedSlotsCount = finalSlotCount;
        cur.slotAssignments = finalAssignments;
        cur.linkedTicketNumbers = siblings;
        cur.reconciledAtMillis = now;
        cur.lastReconciledSummary = summary;
        if (hasAnyVer) cur.note = summary;
        if (allDone && !cur.confirmedAtMillis) cur.confirmedAtMillis = now;
      });
      if (changed) reconciledGroups++;
    });

    return { tickets: list, reconciledGroups };
  }

  function upsertJointPaymentMatch(ticketsList, params) {
    const p = params || {};
    const list = Array.isArray(ticketsList) ? ticketsList.map((t) => ({ ...t })) : [];
    const normRef = normalizeForSearch(extractReferenceToken(p.upiRefNumber || ""));
    const matchingAll = normRef ? list.filter((t) => normalizeForSearch(extractReferenceToken(t.enteredUpiRef || t.upiRefNumber || "")) === normRef) : [];
    const existingIdx = normRef ? list.findIndex((t) => normalizeForSearch(extractReferenceToken(t.enteredUpiRef || t.upiRefNumber || "")) === normRef && String(t.ticketNumber || "").startsWith("JP-")) : -1;

    const pkgAmt = Number(p.packageAmountInr) || DISCOUNTED_BUNDLE_UNIT_INR;
    const recAmt = Number(p.receivedAmountInr) || DISCOUNTED_BUNDLE_TOTAL_INR;
    let totalSlots = DISCOUNTED_BUNDLE_SLOTS;
    if (recAmt === DISCOUNTED_BUNDLE_TOTAL_INR && pkgAmt <= DISCOUNTED_BUNDLE_UNIT_INR) totalSlots = DISCOUNTED_BUNDLE_SLOTS;
    else if (pkgAmt > 0 && recAmt > pkgAmt) totalSlots = Math.max(2, Math.min(20, Math.floor(recAmt / pkgAmt)));
    totalSlots = Math.max(totalSlots, ...matchingAll.map(_ticketEffectiveRequiredSlots), 1);

    const unitAmt = (recAmt === DISCOUNTED_BUNDLE_TOTAL_INR && totalSlots === DISCOUNTED_BUNDLE_SLOTS)
      ? DISCOUNTED_BUNDLE_UNIT_INR
      : (pkgAmt > 0 ? pkgAmt : Math.max(1, Math.floor(recAmt / totalSlots)));

    const baseline = matchingAll.slice().sort((a, b) => (Number(b.matchedSlotsCount) || 0) - (Number(a.matchedSlotsCount) || 0))[0];
    const baseSlots = baseline ? (Number(baseline.matchedSlotsCount) || 0) : 0;
    const assignments = baseline && Array.isArray(baseline.slotAssignments) ? baseline.slotAssignments.slice() : [];
    while (assignments.length < baseSlots) assignments.push((baseline && baseline.clientCategory) || "Astro");
    const cleanCat = p.clientCategory || "Astro";
    let targetSlots;
    if (!matchingAll.length) {
      targetSlots = 1;
      assignments.length = 0;
      assignments.push(cleanCat);
    } else if (p.advanceSlotIfExisting !== false && baseSlots < totalSlots) {
      targetSlots = Math.min(totalSlots, baseSlots + 1);
      assignments.push(cleanCat);
    } else {
      targetSlots = Math.min(totalSlots, Math.max(baseSlots, 1));
      if (!assignments.length) assignments.push(cleanCat);
      while (assignments.length < targetSlots) assignments.push(cleanCat);
    }

    const allDone = targetSlots >= totalSlots;
    const matchedAmt = allDone ? recAmt : Math.min(recAmt, targetSlots * unitAmt);
    const pendingAmt = Math.max(0, recAmt - matchedAmt);
    const now = Date.now();
    let targetTicketNo = "";

    if (existingIdx >= 0) {
      const ex = list[existingIdx];
      targetTicketNo = ex.ticketNumber;
      ex.packageAmountInr = pkgAmt;
      ex.expectedAmountInr = Math.max(Number(ex.expectedAmountInr) || 0, recAmt);
      ex.matchedAmountInr = Math.max(Number(ex.matchedAmountInr) || 0, recAmt);
      ex.receivedAmountInr = matchedAmt;
      ex.requiredSlotsCount = totalSlots;
      ex.matchedSlotsCount = targetSlots;
      ex.slotAssignments = assignments.slice(0, totalSlots);
      ex.matchedSource = p.sourceLabel || "Uploaded Statement PDF";
      ex.isJointPayment = true;
      ex.status = allDone ? "CONFIRMED" : "PARTIAL_BUNDLE";
      if (allDone && !ex.confirmedAtMillis) ex.confirmedAtMillis = now;
      ex.note = allDone
        ? `Joint payment fully matched: ${targetSlots}/${totalSlots} (Rs ${recAmt} · 100%).`
        : `Joint payment matched ${targetSlots}/${totalSlots} (Rs ${matchedAmt} / Rs ${recAmt}) · Pending Rs ${pendingAmt}.`;
    } else {
      const d = new Date(now);
      const ymd = `${d.getFullYear()}${String(d.getMonth() + 1).padStart(2, "0")}${String(d.getDate()).padStart(2, "0")}`;
      const hm = `${String(d.getHours()).padStart(2, "0")}${String(d.getMinutes()).padStart(2, "0")}`;
      const ser = String(list.length + 1).padStart(3, "0");
      targetTicketNo = `JP-${ymd}-${hm}-${ser}`;
      list.unshift({
        id: `JP-${now}-${Math.floor(Math.random() * 900 + 100)}`,
        ticketNumber: targetTicketNo,
        personName: p.clientName || "Client",
        phone: p.clientPhone || "",
        clientEmail: p.clientEmail || "",
        groupId: p.groupId || "",
        enteredUpiRef: String(p.upiRefNumber || "").trim(),
        packageTitle: p.packageTitle || "5×₹100 Joint Bundle",
        packageAmountInr: pkgAmt,
        expectedAmountInr: recAmt,
        matchedAmountInr: recAmt,
        receivedAmountInr: matchedAmt,
        requiredSlotsCount: totalSlots,
        matchedSlotsCount: targetSlots,
        slotAssignments: assignments.slice(0, totalSlots),
        clientCategory: cleanCat,
        isJointPayment: true,
        matchedSource: p.sourceLabel || "Uploaded Statement PDF",
        status: allDone ? "CONFIRMED" : "PARTIAL_BUNDLE",
        note: allDone
          ? `Joint payment fully matched: ${targetSlots}/${totalSlots} (Rs ${recAmt} · 100%).`
          : `Joint payment detected: Package Rs ${unitAmt} vs Received Rs ${recAmt} (${targetSlots}/${totalSlots} matched · Pending Rs ${pendingAmt}).`,
        createdAtMillis: now,
        confirmedAtMillis: allDone ? now : 0
      });
    }

    const reconciled = reconcileAllTickets(list);
    return {
      tickets: reconciled.tickets,
      ticket: reconciled.tickets.find((t) => t.ticketNumber === targetTicketNo) || reconciled.tickets[0]
    };
  }

  // ---- Persistent Binary PDF Storage (IndexedDB with in-memory fallback) ----
  const IDB_NAME = "astrolabe_payment_pdfs_db";
  const IDB_STORE = "pdfs";
  const _memBlobs = new Map();

  function _openPdfDb() {
    return new Promise((resolve) => {
      if (typeof indexedDB === "undefined") { resolve(null); return; }
      try {
        const req = indexedDB.open(IDB_NAME, 1);
        req.onupgradeneeded = () => {
          const db = req.result;
          if (!db.objectStoreNames.contains(IDB_STORE)) db.createObjectStore(IDB_STORE);
        };
        req.onsuccess = () => resolve(req.result);
        req.onerror = () => resolve(null);
      } catch (_) {
        resolve(null);
      }
    });
  }

  async function savePdfBytes(id, uint8Bytes) {
    const bytes = uint8Bytes instanceof Uint8Array ? uint8Bytes : new Uint8Array(uint8Bytes || []);
    _memBlobs.set(id, bytes);
    const db = await _openPdfDb();
    if (!db) return true;
    return new Promise((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE, "readwrite");
        tx.objectStore(IDB_STORE).put(bytes, id);
        tx.oncomplete = () => resolve(true);
        tx.onerror = () => resolve(false);
      } catch (_) {
        resolve(false);
      }
    });
  }

  async function loadPdfBytes(id) {
    if (_memBlobs.has(id)) return _memBlobs.get(id);
    const db = await _openPdfDb();
    if (!db) return null;
    return new Promise((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE, "readonly");
        const req = tx.objectStore(IDB_STORE).get(id);
        req.onsuccess = () => {
          const res = req.result;
          if (!res) { resolve(null); return; }
          const u8 = res instanceof Uint8Array ? res : new Uint8Array(res);
          _memBlobs.set(id, u8);
          resolve(u8);
        };
        req.onerror = () => resolve(null);
      } catch (_) {
        resolve(null);
      }
    });
  }

  async function deletePdfBytes(id) {
    _memBlobs.delete(id);
    const db = await _openPdfDb();
    if (!db) return;
    await new Promise((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE, "readwrite");
        tx.objectStore(IDB_STORE).delete(id);
        tx.oncomplete = () => resolve();
        tx.onerror = () => resolve();
      } catch (_) {
        resolve();
      }
    });
  }

  async function clearAllPdfBlobs() {
    _memBlobs.clear();
    const db = await _openPdfDb();
    if (!db) return;
    await new Promise((resolve) => {
      try {
        const tx = db.transaction(IDB_STORE, "readwrite");
        tx.objectStore(IDB_STORE).clear();
        tx.oncomplete = () => resolve();
        tx.onerror = () => resolve();
      } catch (_) {
        resolve();
      }
    });
  }

  global.AstrolabePdfMatcher = {
    STARTING_GREEN_SERIAL,
    DISCOUNTED_BUNDLE_TOTAL_INR,
    DISCOUNTED_BUNDLE_UNIT_INR,
    DISCOUNTED_BUNDLE_SLOTS,
    PAYMENT_MATCH_SOURCE,
    isGpayStatementExactPattern,
    isGpayStatementFileName,
    detectStatementKind,
    nextGreenSerialNumber,
    getMaxEntryGreenSerial,
    extractReferenceToken,
    normalizeForSearch,
    matchesReference,
    findMatchingNormalizedRef,
    isRefLocked,
    parseAmountInt,
    extractAmountsNearRef,
    extractPdfOperatorsText,
    extractTextFromPdfBytesAsync,
    extractTextFromPdfBytesSync,
    matchEntriesFromText,
    verifyTicketAgainstSources,
    reconcileAllTickets,
    upsertJointPaymentMatch,
    savePdfBytes,
    loadPdfBytes,
    deletePdfBytes,
    clearAllPdfBlobs
  };
})(typeof window !== "undefined" ? window : globalThis);
