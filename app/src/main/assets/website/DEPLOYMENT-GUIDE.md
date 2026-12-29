# Astrolab△E — Independent Custom-Domain Launch Guide

Everything you need to run the **complete website + Owner Master Software** independently on your own domain is inside this folder (`app/src/main/assets/website/`).

## 1. What Is Included in This Folder
- **Public Website:** `index.html` (packages, I Want Solution New/Repeat flow, Register Yourself `REG-XXXXXX`, Suvichar/Jaap activation, Confirm Payment, sample PDFs, 12-language presentation video)
- **Owner & Client Web Software:** `admin.html` (Your Triangle of Life, Rank Achievers, Master DB & Clocks, Repeat pipeline tabs, Master Records `MAS-1001+`, **My Strategy `STR-1001+`**, Advanced Kundli Dossier, Report Studio, Utilities, 100-entry fresh seeder, Backup/Restore JSON & CSV export)
- **Legal Pages:** `privacy.html`, `terms.html`, `delete-account.html`
- **All Engines & Assets:** `web-app-data.js`, `report-generators.js`, `advanced-kundli-report.js`, `master-pipeline-ui.js`, `presentation-video.js`, `manifest.webmanifest`, and all 63 images in `images/`
- **Ready Hosting Configs:** `firebase.json`, `netlify.toml`, `vercel.json`, `.htaccess`, `robots.txt`

> **Owner Account (Full Master DB & My Strategy Access):** `888healthcaresystems@gmail.com`  
> **GPay / UPI:** `9855892912` / `888healthcaresystems@okicici`

---

## 2. Export This Folder
1. In AI Studio, open the settings/export menu and choose **Export as ZIP** (or push to GitHub).
2. Extract the ZIP on your computer and locate **`app/src/main/assets/website/`**.
3. Upload **only the contents** of that `website/` folder to your web host (keep `index.html`, `admin.html`, `images/`, and all `.js` files together at the root).

---

## 3. Deploy to Your Purchased Domain (Pick Any One)

### Option A — Firebase Hosting (Recommended · Free SSL)
1. Install Node.js, then run `npm install -g firebase-tools` and `firebase login`.
2. Open a terminal inside the extracted `website/` folder and run:
   ```bash
   firebase deploy --only hosting
   ```
3. In **Firebase Console → Hosting → Add custom domain**, enter your purchased domain (e.g. `yourdomain.com` and `www.yourdomain.com`) and add the DNS `A` / `TXT` records shown at your domain registrar.

### Option B — Netlify / Vercel (Drag-and-Drop, Free SSL)
- **Netlify:** Go to *app.netlify.com/drop*, drag the `website/` folder in, then go to **Domain management → Add custom domain**. (`netlify.toml` is already included!)
- **Vercel:** Import your GitHub repo with Root Directory set to `app/src/main/assets/website`, then add your custom domain in **Settings → Domains**. (`vercel.json` is already included!)

### Option C — cPanel Shared Hosting (GoDaddy, Hostinger, Namecheap)
1. Log into cPanel → **File Manager** → open **`public_html/`**.
2. Upload & extract all contents of `website/` directly inside `public_html/` (ensure `.htaccess` is included and SSL/AutoSSL is enabled).

---

## 4. CRITICAL Step: Enable Google Sign-In on Your New Domain
After connecting your custom domain, **authorize it** so Google/Gmail Login works for both Owner and Clients:
1. Open **Firebase Console** → Project `gen-lang-client-0521164729` (or your own Firebase project if you replace the config in `admin.html`).
2. Go to **Authentication → Settings → Authorized domains**.
3. Click **Add domain** and add **both** `yourdomain.com` and `www.yourdomain.com`.

Once added, open `https://yourdomain.com/admin` and sign in with **`888healthcaresystems@gmail.com`** for full Parent Admin / Master DB / My Strategy access. All referral links and Jaap WhatsApp reminder links automatically switch to your live custom domain!

---

## 5. Full Data Ownership & Backups
- Inside **Master DB & Clocks**, use **Backup JSON** regularly to download a full snapshot of all records, tickets, strategies, and reports.
- Use **Restore JSON** on any browser/device to restore your entire state, or **Export CSV** for spreadsheets.
- **To switch to your own separate Firebase project later (optional):** Create a Firebase project, enable **Authentication (Google provider)** and **Firestore Database**, replace the `initializeApp({...})` config object in `admin.html` with your new project's web config, and re-upload `admin.html`.
