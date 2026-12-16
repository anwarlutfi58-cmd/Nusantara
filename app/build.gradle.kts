plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.lutfi.nusantaraai"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.lutfi.nusantaraai"
        minSdk = 24
        targetSdk = 34
        versionCode = 39
        versionName = "1.0.39"

        val apiKey = project.findProperty("AI_API_KEY")?.toString() ?: "KODE_API_ANDA_DI_SINI"
        buildConfigField("String", "AI_API_KEY", "\"$apiKey\"")
    }

    signingConfigs {
        create("release") {
            // Kunci PLA bersama: hanya dari environment (GitHub Actions Secrets),
            // tidak pernah disimpan sebagai berkas di repo.
            val ksFile = System.getenv("PLA_KEYSTORE_FILE")
            if (!ksFile.isNullOrBlank()) {
                storeFile = file(ksFile)
                storePassword = System.getenv("PLA_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("PLA_KEY_ALIAS")
                keyPassword = System.getenv("PLA_KEY_PASSWORD")
            }
        }
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("com.batoulapps.adhan:adhan:1.2.1")
    implementation("com.google.android.gms:play-services-location:21.0.1")
    implementation("androidx.media:media:1.7.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("org.robolectric:robolectric:4.11.1")
    testImplementation("androidx.test:core-ktx:1.5.0")
}