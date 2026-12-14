# Google sign-in setup (one time, about 15 minutes)

The code is already in the app. Google only needs to know your app exists. Steps 1, 3, 4 and 5 happen in a **browser**, step 2 in **Android Studio or a terminal**, step 6 in **Android Studio**.

## 1. Create a Google Cloud project
1. Open https://console.cloud.google.com and sign in with your Gmail.
2. Top bar → project picker → **New project** → name it `MedicalZone` → Create → select it.

## 2. Get your SHA-1 fingerprint
**Option A (Android Studio):** press **Ctrl twice** quickly → *Run Anything* opens → type `gradle signingReport` → Enter.
The Run panel prints the report. Copy the **SHA1** line under `Variant: debug` (looks like `AB:12:CD:...`).

**Option B (Windows terminal / CMD):**

```
"C:\Program Files\Android\Android Studio\jbr\bin\keytool" -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

Copy the `SHA1:` line. (Run the app once first so the debug keystore exists.)

> Every PC has its own debug key. If you run the app from a different laptop, add that laptop's SHA-1 too (step 4, another Android client).

## 3. OAuth consent screen
1. Left menu → **APIs & Services → OAuth consent screen** (newer consoles call it **Google Auth Platform → Branding / Audience**).
2. User type: **External** → app name `MedicalZone`, your email as support and developer contact → Save.
3. **Audience / Test users** → **Add users** → add every Gmail you'll test with (yours, your teacher's).
   While the app is in *Testing* mode only these Gmails can sign in.

## 4. Create the Android OAuth client
**APIs & Services → Credentials → Create credentials → OAuth client ID**
- Application type: **Android**
- Package name: `com.medicalzone.app`
- SHA-1: paste from step 2
- Create

(You don't copy anything from this one. It just tells Google that your signed app is allowed.)

## 5. Create the Web OAuth client
**Create credentials → OAuth client ID** again
- Application type: **Web application**
- Name: `MedicalZone web` (no URLs needed)
- Create → copy the **Client ID** (ends with `.apps.googleusercontent.com`)

## 6. Paste the Web client ID into the app
Open `app/src/main/res/values/strings.xml` and replace the placeholder:

```xml
<string name="google_web_client_id" translatable="false">123456789-abcdef.apps.googleusercontent.com</string>
```

Use the **Web** client ID, not the Android one. Sync, then Run.

## 7. Test
- Emulator: use an image **with Google Play** (Play Store icon in Device Manager) and add a Google account in the emulator's Settings → Accounts. A real phone works too.
- Patient → Continue with Google → pick the test Gmail → finish your profile → home.
- Logout → Doctor → Continue with Google with the **same** Gmail → you'll get "already registered as a patient" (one Gmail, one role).
- Doctor with a different Gmail → profile setup → shows as pending until Admin → Manage doctors → Verify.

## Common errors
| Message | Fix |
|---|---|
| "Google sign-in isn't set up yet" | Step 6: placeholder still in strings.xml |
| "Google Cloud setup doesn't match this app" (code 28444) | Package name or SHA-1 on the Android client is wrong, or this PC's SHA-1 isn't added |
| "No Google account found on this phone" | Add a Google account in device Settings, use a Google Play emulator image |
| "Sign-in token was issued for a different app" | You pasted the Android client ID; use the Web client ID |
| Picker closes immediately / access blocked | That Gmail isn't in Test users (step 3) |

## Pushing to GitHub
`strings.xml` with the Web client ID is safe to commit: a client ID is public by design (it ships inside every APK). Never commit a **client secret** or a keystore `.jks` file; the app doesn't need either.
