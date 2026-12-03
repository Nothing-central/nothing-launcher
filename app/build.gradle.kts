import java.io.File

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Version metadata is injected by the release workflow from the git tag (v1.2.3),
// so a tagged build is the only thing that ever produces a versioned release.
val appVersionName = (findProperty("appVersionName") as String?) ?: "1.0.0"
val appVersionCode = ((findProperty("appVersionCode") as String?) ?: "1").toInt()

// Release signing is optional locally. CI provides these through the environment
// (see RELEASING.md); without them the release APK is signed with the debug key.
val keystorePath = System.getenv("RELEASE_KEYSTORE_FILE")
    ?: (findProperty("RELEASE_KEYSTORE_FILE") as String?)

android {
    namespace = "com.nothing.launcher"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.nothing.launcher"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (keystorePath != null && File(keystorePath).exists()) {
            create("release") {
                storeFile = File(keystorePath)
                storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            }
        }
    }

    // Opt-in: publishes a single arm64-v8a APK for real 64-bit phones.
    // Emulator-only x86/x86_64 ABIs are deliberately never shipped.
    if (providers.gradleProperty("arm64Only").isPresent) {
        splits {
            abi {
                isEnable = true
                reset()
                include("arm64-v8a")
                isUniversalApk = false
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
                // Only androidx is package-scoped. Including kotlin/kotlinx let R8 relax the
                // access of kotlin.sequences classes while a merged class in another package
                // still extended them, which crashed at launch with
                // "IllegalAccessError: Class kotlin.sequences.d ... is inaccessible".
                packageScope = setOf("androidx.**")
            }
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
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
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation(libs.coil.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
