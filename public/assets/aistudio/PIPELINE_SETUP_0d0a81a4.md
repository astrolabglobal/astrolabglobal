# Simple Publishing Guide — Astrolabe (Website + Android)

Your project is now cleaned up and super simple:
- **Website:** Your exact original website at `app/src/main/assets/website/index.html` (plus `/privacy`, `/terms`, `/delete-account` pages)
- **Android App:** `com.aistudio.astrolabe.celest`

No separate iOS web app, no React build, and no extra `VITE_FIREBASE_*` keys needed!

---

## Part 1: Publish Your Exact Website (Only 1 Secret!)

1. In **GitHub → `astrolabglobal` → Settings → Secrets and variables → Actions**, keep/add only **`FIREBASE_SERVICE_ACCOUNT`** (the JSON downloaded from Firebase Console → Project Settings → Service accounts → Generate new private key).
2. You can delete `VITE_FIREBASE_API_KEY` and `VITE_FIREBASE_WEB_APP_ID` if you already added them — no longer needed!
3. Open **GitHub → Actions → Deploy Website to Firebase Hosting → Run workflow**.
4. In ~15 seconds, your exact original website is live at:
   - **`https://gen-lang-client-0521164729.web.app`**
   - Privacy Policy: **`https://gen-lang-client-0521164729.web.app/privacy`**
   - Account Deletion: **`https://gen-lang-client-0521164729.web.app/delete-account`**

*(To use a custom domain later, add it in Firebase Console → Hosting → Add custom domain.)*

---

## Part 2: Easiest Path to Publish Android App

### Option A — Simplest Manual Upload (Zero GitHub Secrets)
1. Use AI Studio's **Export APK / AAB** option (or build locally with your keystore).
2. Register at [Google Play Console](https://play.google.com/console/) ($25 one-time fee) and create app **Astrolabe** (`com.aistudio.astrolabe.celest`).
3. Upload your `.aab` directly to **Internal Testing → Closed Testing → Production**.
4. Paste your Privacy Policy & Delete Account URLs from Part 1.
5. Copy the **App Signing SHA-1 & SHA-256** from Play Console (**Setup → App integrity**) into Firebase Console (**Project Settings → Android App**) so Google Sign-In works for Play Store users.

### Option B — Automatic Updates on Every Push (Optional Later)
Once your Play Console app is created and the first `.aab` is uploaded manually, add these GitHub Secrets so pushes auto-upload to Google Play:
- `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`
- `GOOGLE_SERVICES_JSON` (contents of `app/google-services.json`)
- `PLAY_SERVICE_ACCOUNT_JSON` (Play Console API service account JSON)
