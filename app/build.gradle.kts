plugins {
    id("com.android.application")
}

android {
    namespace = "com.medicalzone.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.medicalzone.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 4
        versionName = "1.3"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.core:core:1.13.1")

    // On-device OCR for scanning paper reports (bundled Latin model, works offline)
    implementation("com.google.mlkit:text-recognition:16.0.1")

    // Continue with Google (Credential Manager + Sign in with Google)
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    // Keeps Kotlin stdlib artifacts aligned (avoids "Duplicate class kotlin..." build errors)
    implementation(platform("org.jetbrains.kotlin:kotlin-bom:1.9.24"))

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
