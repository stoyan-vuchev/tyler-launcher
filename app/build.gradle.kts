plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.daggerHilt.android)
    alias(libs.plugins.gms)
    alias(libs.plugins.crashlytics)
}

android {

    namespace = "com.stoyanvuchev.tylerlauncher"
    compileSdk {
        version = release(36)
    }

    defaultConfig {

        applicationId = "com.stoyanvuchev.tylerlauncher"
        minSdk = 35
        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain {
            languageVersion = JavaLanguageVersion.of(17)
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

}

dependencies {

    // Core

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.viewmodel)
    implementation(libs.androidx.activity.compose)

    // Compose

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Other UI

    implementation(libs.system.ui.bars.tweaker) { isTransitive = false }
    implementation(libs.squircle.shape) { isTransitive = false }
    implementation(libs.haze)
    implementation(libs.reorderable)
    implementation(libs.landscapist)
    implementation(libs.baloon)

    // Firebase

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)

    // DI

    implementation(libs.daggerHilt.android)
    implementation(libs.androidx.hilt.lifecycle.viewmodel)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    ksp(libs.daggerHilt.compiler)
    ksp(libs.androidx.hilt.compiler)

    // DB Storage

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Preferences

    implementation(libs.dataStore.preferences)

    // Serialization

    implementation(libs.kotlinx.serialization.json)

    // Unit testing

    testImplementation(libs.junit)

    // UI Testing

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    // Debug

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}