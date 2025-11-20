plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.jetbrains.kotlin.kapt")
}

android {
    namespace = "com.example.qrcraft"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.qrcraft"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // AndroidX + Material
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.livedata.ktx)

    // AndroidX + Jetpack APIs
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Glide (image loading + GIF support) Image Loading API
    implementation("com.github.bumptech.glide:glide:4.15.1")
    kapt("com.github.bumptech.glide:compiler:4.15.1")

    // ML Kit Barcode Scanning API
    implementation("com.google.mlkit:barcode-scanning:17.2.0")

    // CameraX API
    implementation("androidx.camera:camera-core:1.3.1")
    implementation("androidx.camera:camera-camera2:1.3.1")
    implementation("androidx.camera:camera-lifecycle:1.3.1")
    implementation("androidx.camera:camera-view:1.3.1")

    // Activity result APIs
    implementation("androidx.activity:activity-ktx:1.8.2")

    // ZXing (Zebre Crossing) API QR Code Generator
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // Printing
    implementation("androidx.print:print:1.1.0")

    // Lifecycle runtime
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")

    // Fragment KTX
    implementation("androidx.fragment:fragment-ktx:1.6.1")

    implementation ("com.google.android.material:material:1.11.0")
    implementation ("com.google.zxing:core:3.5.2")
    implementation ("com.google.zxing:core:3.5.2")
    implementation ("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation ("pl.droidsonroids.gif:android-gif-drawable:1.2.28")

}
