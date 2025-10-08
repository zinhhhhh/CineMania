plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.pro.cinemania"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.pro.cinemania"
        minSdk = 24
        targetSdk = 36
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.shimmer)
    implementation(libs.browser.v180)

    // AndroidX, Material
    implementation(libs.appcompat.v170)
    implementation(libs.material.v1120)
    implementation(libs.constraintlayout.v214)
    implementation(libs.swiperefreshlayout)


// Lifecycle (ViewModel + LiveData)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)


// Room (Java: dùng annotationProcessor)
    implementation(libs.room.runtime)
    implementation(libs.browser)
    annotationProcessor(libs.room.compiler)


// Retrofit + Gson + OkHttp (giữ cho đúng kiến trúc, dù offline)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.okhttp)


// Glide (ảnh poster)
    implementation(libs.glide)
    annotationProcessor(libs.compiler)


// Shimmer (loading state)
    implementation(libs.shimmer)

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}