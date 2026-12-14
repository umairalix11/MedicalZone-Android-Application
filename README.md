# MedicalZone: Android App (Java)

Integrated Healthcare, Appointment & E-Pharmacy mobile system, built to match the
BSCS Final Year Project proposal (Java · Android SDK · Material Design 3 · SQLite).

## Run it

1. Install **Android Studio** (Koala or newer) with **JDK 17**.
2. `File → Open` → select this `MedicalZone` folder.
3. Let Gradle sync (it downloads Gradle 8.7 and AGP 8.5.2 the first time; internet required).
4. Pick an emulator or phone (Android 8.0 / API 26 or newer) and press **Run ▶**.

> Building from the terminal instead? Run `gradle wrapper --gradle-version 8.7` once to generate `gradlew`, then `./gradlew assembleDebug`.

## Demo accounts (seeded on first launch)

| Role | Login | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Doctor (verified) | `ayesha@medicalzone.pk` (any seeded doctor email) | `doctor123` |
| Doctor (pending verification) | `omar@medicalzone.pk` | `doctor123` |
| Patient | Register a new account in the app, or tap **Continue with Google** | — |

A new patient automatically gets one sample CBC report, so the PDF viewer can be tried immediately.

## What's new in 1.2 (Continue with Google)

* Patients and doctors can sign in **or** register with one tap on **Continue with Google** (Android Credential Manager + Sign in with Google). Admin login stays username + password only.
* First time with Google: a new account is created from your Google name and email, then you finish your profile (phone, age, etc.). Doctors who join with Google still wait for admin verification.
* Already registered with the same email and a password? Google gets linked to that account, so both ways work.
* One Gmail can't be a patient and a doctor at the same time.
* Logout also clears Google's remembered account, so the account picker shows again.
* **Setup needed once**: create OAuth clients in Google Cloud Console and paste the Web client ID into `app/src/main/res/values/strings.xml`. Step by step: [`GOOGLE_SIGNIN_SETUP.md`](GOOGLE_SIGNIN_SETUP.md). Until then the button explains what's missing and everything else works as before.

## What's new in 1.1 (on-device AI)

* **ML chatbot**: an intent classifier trained on English + Roman Urdu sentences runs on the phone. Emergency keywords are still checked first for safety. Details and accuracy: [`ml/README.md`](ml/README.md).
* **Scan paper reports**: My Reports → *Scan paper report* → take a photo. Google ML Kit reads the text on the device, `ReportParser` rebuilds the results table, you correct any mistakes, and a PDF (results + original photo) is saved.

Both features work offline and need no API keys. See [`CHANGELOG.md`](CHANGELOG.md) for every changed file.

## Demo walkthrough

1. **Patient**: register → fill health profile → Home → *Book Doctor* → pick a specialty chip → *Book* → choose a day and free slot → confirm.
2. **Doctor**: sign in as Dr. Ayesha → *Requests* tab → **Accept** → later **Mark completed**. The patient gets a notification each time.
3. **Patient**: *Pharmacy* → add medicines → cart (free delivery above Rs. 2,000) → **Place order** (cash on delivery). Stock is deducted in one SQLite transaction.
4. **Patient**: *Lab Tests* → open a test → pick a day → **Book test** → a PDF report is generated and opens in *My Reports* (native `PdfRenderer`).
5. **Admin**: verify Dr. Omar in *Doctors → Pending*, restock low items from *Low stock*, add or edit medicines, delete patients.
6. **Health Bot**: try "I have a fever", "kal se bukhaar hai", "sar me dard", "chest pain" (emergency advice), or the quick-reply chips. Model answers show `ML · intent %` under the bubble.
7. **Scan**: My Reports → *Scan paper report* → photograph any printed CBC or lipid report → fix a value → *Save as PDF report*.

## Proposal → code mapping

| Proposal module | Classes |
|---|---|
| Authentication & Onboarding | `auth.SplashActivity`, `auth.LoginRegisterActivity`, `auth.PatientAuthActivity`, `auth.DoctorAuthActivity`, `auth.AdminLoginActivity`, `auth.AuthBaseActivity` |
| Patient Experience | `patient.PatientHomeActivity`, `patient.PatientProfileSetup`, `patient.ProfileActivity`, `patient.NotificationsActivity` |
| Clinical Appointments | `appointments.AppointmentBookingActivity`, `appointments.AppointmentsActivity`, `adapters.DoctorAdapter`, `adapters.AppointmentAdapter` |
| E-Pharmacy & Cart | `pharmacy.BuyMedicinesActivity`, `pharmacy.MedicineDetailsActivity`, `pharmacy.CartActivity`, `pharmacy.OrdersActivity` |
| Diagnostics & PDF Viewer | `diagnostics.LabTestsActivity`, `diagnostics.LabTestDetailsActivity`, `diagnostics.ViewReportActivity`, `diagnostics.PdfViewerActivity`, `diagnostics.ScanReportActivity`, `utils.ReportGenerator`, `utils.ReportParser` |
| Chatbot & Wellness | `chatbot.ChatbotActivity`, `chatbot.HealthTipsActivity`, `adapters.HealthTipAdapter`, `adapters.ChatAdapter`, `utils.ChatbotEngine`, `ml.IntentModel`, `ml.IntentClassifier` |
| Doctor Clinical Portal | `doctor.DoctorDashboard`, `doctor.DoctorProfileSetup`, `doctor.PatientsActivity` |
| Admin Governance | `admin.AdminDashboardActivity`, `admin.ManageDoctorsActivity`, `admin.ManagePatientsActivity`, `admin.ManageInventoryActivity`, `admin.AddInventoryActivity`, `admin.UpdateMedicineActivity` |

### Persistence layer (`database` package)

| Class | Responsibility |
|---|---|
| `DBHelperUtils` | Singleton `SQLiteOpenHelper`: schema, foreign keys (`ON DELETE CASCADE`), indexes, cursor helpers |
| `SeedData` | Admin, 11 doctors, 15 medicines, 9 lab tests |
| `PatientDBHelper` | Patient credentials, health profile, appointments, order history |
| `DoctorDBHelper` | Doctor accounts, specializations, booked slots, doctor–patient mapping |
| `AdminDBHelper` | Admin credentials and dashboard statistics |
| `MedicineManager` | Storefront catalogue, cart, transactional checkout |
| `InventoryManager` | Admin add / update / restock / delete |
| `LabManager` | Lab tests, bookings, PDF reports |
| `AlertsManager` | In-app notifications |

Database version 3 adds `google_id` and `auth_provider` (`email`, `google` or `email+google`) to `patients` and `doctors`; old installs are migrated with `ALTER TABLE`, no data is lost.

Tables: `patients, doctors, admins, appointments, medicines, cart, orders, lab_tests, lab_bookings, reports, notifications`.

## Security notes

* Passwords are salted (16 random bytes) and hashed with 1,000 rounds of SHA-256 (`utils.PasswordUtils`); compared in constant time.
* Google sign-in: the ID token is checked on the phone for audience (your Web client ID), issuer, expiry and a one-time nonce. Accounts are matched by Google's stable account id (`google_id`), not just email. Without a backend the token signature isn't verified on a server; that would be the next step for production.
* Each role has its own login and dashboard; `SessionManager` stores the role and routes the user back to their own portal.
* Double booking is prevented inside a transaction; checkout re-checks stock before deducting.

## UI / UX design system

* **Colour**: deep medical teal `#0F766E` (primary), warm orange `#F97316` (only for badges and alerts), cool grey background `#F4F7F8`. Each service has its own pastel tint pair (`res/values/colors.xml`), reused everywhere that service appears.
* **Type**: system Roboto, personality from size and weight: 30sp bold display with tight letter-spacing, 16sp medium titles, 15sp body with 1.35 line height, tabular numbers for prices, stock and stats.
* **Components**: Material 3 outlined cards (20dp radius, 1dp hairline), pill filter chips, segmented tab control, rounded 14dp text fields, 56dp primary buttons with a press-scale animation.
* **Signature moment**: the booking sheet. Pick a day, free slots stagger in (taken or past slots are disabled), the summary pops with date, time and fee, then a springy success check.
* **Motion**: animated splash with a heartbeat ring, staggered entrance on the home grid, badge "pop" when the cart changes, chat bubbles that rise in, a bouncing typing indicator.
* **States**: every list has a designed empty state; errors show inline on the field that caused them.

## Project facts

* Language: **Java 11** source, Android SDK 34, min SDK 26
* Build: Gradle 8.7, Kotlin DSL (`build.gradle.kts`), AGP 8.5.2
* Libraries: AppCompat, Material Components 1.12, RecyclerView, CardView, ConstraintLayout, Google ML Kit Text Recognition 16.0.1
* ML: scikit-learn (training only, in `ml/`); inference is plain Java
* Tests: `app/src/test` (JUnit): model, chatbot flow and report parser
* Internet is used only by Continue with Google. Everything else (database, chatbot model, ML Kit OCR) runs offline on the phone.
