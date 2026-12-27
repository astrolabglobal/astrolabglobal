# Astrolabe Publishing & Auto-Update Pipeline Setup

This repository is now configured as a **single monorepo** containing:
- **Android App** (`app/`) — package ID `com.aistudio.astrolabe.celest`
- **Full Interactive iOS Web App (PWA)** (`web/`) — served on **Firebase Hosting** with auto-update Service Worker
- **Legal Pages for Google Play** — `/privacy`, `/terms`, `/delete-account`
- **GitHub Actions CI/CD Workflows** (`.github/workflows/`):
  - `deploy-web.yml`: Auto-builds & deploys `web/` to Firebase Hosting on every push to `main` (and preview URLs on PRs).
  - `deploy-android.yml`: Runs unit/UI tests, builds a signed `.aab` with auto-incrementing `versionCode`, and uploads to Google Play **Internal Testing** on push to `main` (or **Production** when pushing a tag like `v1.0.1`).
  - `deploy-rules.yml`: Auto-deploys `firestore.rules` when changed.

---

## One-Time Manual Setup Checklist

### 1. Push This Project to GitHub
- Click **GitHub** in AI Studio and connect/create your repository.

### 2. Enable Firebase Hosting & Register Your Web App
1. Open [Firebase Console](https://console.firebase.google.com/) → project **`gen-lang-client-0521164729`**.
2. Go to **Project Settings → Your apps → Add app → Web** (name: `Astrolabe Web PWA`).
3. Copy `apiKey` and `appId` from the generated config.
4. Go to **Build → Hosting → Get started** and add your custom domain (e.g., `astrolabglobal.com`) once purchased. Point the DNS A/TXT records shown by Firebase.
5. In **Project Settings → Service accounts → Generate new private key**, download the JSON file for GitHub Actions.

### 3. Add GitHub Repository Secrets
In your GitHub repo → **Settings → Secrets and variables → Actions → New repository secret**, add:

| Secret Name | Value |
|---|---|
| `FIREBASE_SERVICE_ACCOUNT` | Full JSON content from Firebase Service Account |
| `VITE_FIREBASE_API_KEY` | Web App `apiKey` from Firebase Console |
| `VITE_FIREBASE_WEB_APP_ID` | Web App `appId` from Firebase Console |
| `VITE_FIREBASE_AUTH_DOMAIN` | `gen-lang-client-0521164729.firebaseapp.com` (or your custom domain after auth config) |
| `KEYSTORE_BASE64` | Base64 output of your `my-upload-key.jks` (see step 4) |
| `STORE_PASSWORD` | Your upload keystore password |
| `KEY_PASSWORD` | Your upload key password |
| `PLAY_SERVICE_ACCOUNT_JSON` | Full JSON from Google Play Developer API service account (see step 5) |

### 4. Generate Your Release Upload Keystore (Once — Back It Up!)
On your laptop terminal:
```bash
keytool -genkey -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
base64 -w 0 my-upload-key.jks
```
Store the `.jks` file in a safe backup (Google Drive / password manager) and paste the single-line base64 string into GitHub secret `KEYSTORE_BASE64`.

### 5. Create Google Play Console Account & Bootstrap First Release
1. Register at [Google Play Console](https://play.google.com/console/) ($25 one-time fee) and complete identity verification.
   - *Important*: New **personal** accounts must run a **12-tester closed test for 14 continuous days** before unlocking Production.
2. Create an app named **Astrolabe** (`com.aistudio.astrolabe.celest`).
3. Fill in Store Listing, Data Safety, Content Rating, and enter your live URLs:
   - Privacy Policy: `https://<your-domain>/privacy`
   - Account Deletion: `https://<your-domain>/delete-account`
4. Manually upload your **very first** signed `.aab` to **Internal Testing** (Play API requires one manual bootstrap upload before GitHub Actions can auto-upload future versions).
5. Copy the **App Signing SHA-1 & SHA-256** from Play Console (**Setup → App integrity**) and paste them into **Firebase Console → Project Settings → Android App** so Google Sign-In works for real Play Store users.
6. Link a Service Account with **Release to testing tracks / Production** permission under Play Console **Users and permissions**, download its JSON key, and save it as `PLAY_SERVICE_ACCOUNT_JSON` in GitHub Secrets.

### 6. Daily Push-to-Update Workflow
- **Web App (iPhone & Desktop)**: Every push to `main` touching `web/` deploys live automatically in ~2 minutes. iOS users see a **New update is ready — Refresh** bar immediately.
- **Android (Play Store)**: Every push to `main` auto-uploads a new version to **Internal Testing**. When ready for public users, push a tag:
  ```bash
  git tag v1.0.1 && git push origin v1.0.1
  ```

### Note on Google Play Payments Policy
Your app currently supports manual UPI/GPay verification records for consultation packages. Ensure any purely digital in-app unlocks comply with Google Play Billing policies before Production submission (human 1:1 consultation services have distinct policy treatment — review your store listing and package descriptions carefully).
