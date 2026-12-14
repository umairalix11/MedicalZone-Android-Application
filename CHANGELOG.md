# Changelog

## 1.2: Continue with Google

### Added
- **Continue with Google** for patients and doctors (sign in and register in one button) using Android Credential Manager
  - `auth/GoogleAuthHelper.java`: account picker, error messages, `signOut()`
  - `utils/GoogleTokenUtils.java`: reads ID token claims, checks audience, issuer, expiry and nonce
  - `database/GoogleAccountLinker.java`: find, link or create the account; blocks one Gmail in two roles
  - `database/GoogleSignInResult.java`
  - `res/drawable/ic_google.xml`
  - `GOOGLE_SIGNIN_SETUP.md`: Google Cloud Console steps
  - Unit test: `GoogleTokenUtilsTest`

### Changed
- `activity_auth.xml`: "or" divider, Continue with Google button, progress and caption
- `AuthBaseActivity`: Google flow, loading state, error dialog, "not set up yet" dialog
- `PatientAuthActivity`, `DoctorAuthActivity`: handle the Google account; password login tells Google-only users to use Google
- `AdminLoginActivity`: Google button hidden
- `PatientDBHelper`, `DoctorDBHelper`: `signInWithGoogle()`, `isGoogleOnly()`
- `DBHelperUtils`: database version 3, `google_id` + `auth_provider` columns and unique indexes (migrated with `ALTER TABLE`)
- `SessionManager`: remembers the sign-in provider; logout clears Google credential state
- `strings.xml`: `google_web_client_id` placeholder
- `AndroidManifest.xml`: INTERNET permission (used only by Google sign-in)
- `app/build.gradle.kts`: Credential Manager + Google ID dependencies, version 1.2 (code 3)
- `README.md`

### Removed
- Nothing. Email and password login works exactly as before.

## 1.1: On-device AI

### Added
- **ML chatbot**: on-device intent classifier (TF-IDF char n-grams + Logistic Regression) trained on an English + Roman Urdu dataset.
  - `ml/` training pipeline: `build_dataset.py`, `train_chatbot.py`, `train_chatbot.ipynb`, dataset, `model_report.txt`
  - `app/src/main/assets/chatbot/intent_model.txt`: exported model
  - `ml/IntentModel.java` (pure Java inference), `ml/IntentClassifier.java` (asset loader)
- **Paper report scanning** with Google ML Kit text recognition (on-device, offline)
  - `diagnostics/ScanReportActivity.java`, `activity_scan_report.xml`, `item_scan_value.xml`
  - `utils/ReportParser.java`: rebuilds table rows from OCR lines and extracts value, unit and range for 30+ lab parameters
  - `res/xml/file_paths.xml` + FileProvider for camera photos
  - Icons: `ic_scan`, `ic_camera`, `ic_image`; scan animation drawables
- Unit tests: `IntentModelTest`, `ChatbotEngineTest`, `ReportParserTest`

### Changed
- `ChatbotEngine`: hybrid flow (safety rules → ML model → keyword rules → fallback), returns `Reply` with intent and confidence
- `ChatbotActivity`, `ChatAdapter`, `ChatMessage`: preload the model, show `ML · intent %` under bot replies
- `ReportGenerator`: shared page renderer; new `generateFromScan()` (results page + original photo page)
- `DBHelperUtils`: database version 2, `reports.source` and `reports.extracted_text`; `onUpgrade` now migrates with `ALTER TABLE` instead of dropping tables
- `Report`, `LabManager`, `ReportAdapter`, `item_report.xml`: Lab / Scanned badge
- `ViewReportActivity` + `activity_list.xml`: "Scan paper report" button
- `AndroidManifest.xml`: `ScanReportActivity` and FileProvider
- `app/build.gradle.kts`: ML Kit dependency, version 1.1 (code 2)

### Removed
- Nothing. All earlier features work as before.
