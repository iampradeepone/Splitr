import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("androidx.baselineprofile")
}

android {
    namespace = "app.splitr"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.splitr"
        minSdk = 26
        targetSdk = 36
        versionCode = 37
        versionName = "1.32"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release signing: keystore.properties (never committed) names the keystore and its passwords.
    // Without it, the release build is left unsigned.
    val keystoreFile = rootProject.file("keystore.properties")
    val signing = if (keystoreFile.exists()) Properties().apply { keystoreFile.inputStream().use { load(it) } } else null
    signingConfigs {
        if (signing != null) create("release") {
            storeFile = file(signing.getProperty("storeFile"))
            storePassword = signing.getProperty("storePassword")
            keyAlias = signing.getProperty("keyAlias")
            keyPassword = signing.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            if (signing != null) signingConfig = signingConfigs.getByName("release")
            // -PfreshId also works here, to smoke-test a shrunk release beside the real app
            if (providers.gradleProperty("freshId").isPresent) applicationIdSuffix = ".fresh"
            // Shrinks and optimises the release APK; rules for the few reflective bits are in proguard-rules.pro
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            // A second copy beside the real one, with its own empty data, for new-user checks: ./gradlew -PfreshId assembleDebug
            if (providers.gradleProperty("freshId").isPresent) applicationIdSuffix = ".fresh"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
    testOptions {
        // Plain JVM unit tests (app/src/test): Android calls that slip through return defaults instead of crashing
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    baselineProfile(project(":benchmark"))
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    debugImplementation("com.squareup.leakcanary:leakcanary-android:2.14")
    val composeBom = platform("androidx.compose:compose-bom:2025.06.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.ui:ui-tooling-preview")

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.biometric:biometric:1.1.0")

    // Background self-reminders
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    // Offline phone-to-phone sync over Bluetooth / Wi-Fi Direct
    implementation("com.google.android.gms:play-services-nearby:19.3.0")
    // QR codes: generate (zxing core) and scan (embedded camera screen)
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Unit tests: ./gradlew testDebugUnitTest
    testImplementation("junit:junit:4.13.2")
    // Android's org.json is a stub on the JVM; the real library lets the merge and backup tests run
    testImplementation("org.json:json:20240303")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")

    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
    androidTestImplementation("com.squareup.leakcanary:leakcanary-android-instrumentation:2.14")
}
