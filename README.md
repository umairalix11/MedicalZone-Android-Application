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
| Patient | Register a new account in the app | — |

A new patient automatically gets one sample CBC report, so the PDF viewer can be tried immediately.

## Demo walkthrough

1. **Patient**: register → fill health profile → Home → *Book Doctor* → pick a specialty chip → *Book* → choose a day and free slot → confirm.
2. **Doctor**: sign in as Dr. Ayesha → *Requests* tab → **Accept** → later **Mark completed**. The patient gets a notification each time.
3. **Patient**: *Pharmacy* → add medicines → cart (free delivery above Rs. 2,000) → **Place order** (cash on delivery). Stock is deducted in one SQLite transaction.
4. **Patient**: *Lab Tests* → open a test → pick a day → **Book test** → a PDF report is generated and opens in *My Reports* (native `PdfRenderer`).
5. **Admin**: verify Dr. Omar in *Doctors → Pending*, restock low items from *Low stock*, add or edit medicines, delete patients.
6. **Health Bot**: try "I have a fever", "bukhar", "sar dard", "chest pain" (emergency advice), or the quick-reply chips.

## Proposal → code mapping

| Proposal module | Classes |
|---|---|
| Authentication & Onboarding | `auth.SplashActivity`, `auth.LoginRegisterActivity`, `auth.PatientAuthActivity`, `auth.DoctorAuthActivity`, `auth.AdminLoginActivity`, `auth.AuthBaseActivity` |
| Patient Experience | `patient.PatientHomeActivity`, `patient.PatientProfileSetup`, `patient.ProfileActivity`, `patient.NotificationsActivity` |
| Clinical Appointments | `appointments.AppointmentBookingActivity`, `appointments.AppointmentsActivity`, `adapters.DoctorAdapter`, `adapters.AppointmentAdapter` |
| E-Pharmacy & Cart | `pharmacy.BuyMedicinesActivity`, `pharmacy.MedicineDetailsActivity`, `pharmacy.CartActivity`, `pharmacy.OrdersActivity` |
| Diagnostics & PDF Viewer | `diagnostics.LabTestsActivity`, `diagnostics.LabTestDetailsActivity`, `diagnostics.ViewReportActivity`, `diagnostics.PdfViewerActivity`, `utils.ReportGenerator` |
| Chatbot & Wellness | `chatbot.ChatbotActivity`, `chatbot.HealthTipsActivity`, `adapters.HealthTipAdapter`, `adapters.ChatAdapter`, `utils.ChatbotEngine` |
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

Tables: `patients, doctors, admins, appointments, medicines, cart, orders, lab_tests, lab_bookings, reports, notifications`.

## Security notes

* Passwords are salted (16 random bytes) and hashed with 1,000 rounds of SHA-256 (`utils.PasswordUtils`); compared in constant time.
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
* Libraries: AppCompat, Material Components 1.12, RecyclerView, CardView, ConstraintLayout
* No internet needed at runtime; payment gateway and video calls are out of scope, as stated in the proposal.
