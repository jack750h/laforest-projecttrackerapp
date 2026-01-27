import org.codehaus.groovy.runtime.ArrayTypeUtils.dimension
import org.gradle.internal.impldep.com.jcraft.jsch.ConfigRepository.defaultConfig

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
    id("com.google.devtools.ksp")
    id("kotlin-parcelize")
    id("com.google.gms.google-services")
    // Add the Crashlytics Gradle plugin
    id("com.google.firebase.crashlytics")
}

android {
    namespace = "com.laforest.projecttracker"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.laforest.projecttracker"
        minSdk = 24
        targetSdk = 34
        versionCode = 4
        versionName = "2.4"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures{
        viewBinding = true
        buildConfig = true
    }
    buildTypes {
        debug {
            resValue("string", "app_name", "LaForest (DEBUG)")
            buildConfigField("String", "BASE_URL", "\"http://10.1.5.11/LaForestAPI/\"")
            isDebuggable = true
            signingConfig = signingConfigs.getByName("debug")
        }
        create("local") {
            resValue("string", "app_name", "LaForest (LOCAL)")
            isDebuggable = true
            buildConfigField("String", "BASE_URL", "\"http://10.1.5.183:52134/\"")
            signingConfig = signingConfigs.getByName("debug")
        }
        create("local2") {
            isDebuggable = true
            buildConfigField("String", "BASE_URL", "\"http://192.168.86.140:52134/\"")
            signingConfig = signingConfigs.getByName("debug")
            resValue("string", "app_name", "LaForest (LOCAL2)")
        }
        create("uat") {
            isDebuggable = true
            buildConfigField("String", "BASE_URL", "\"http://192.168.0.12/LaForestAPI/\"")
            signingConfig = signingConfigs.getByName("debug")
            resValue("string", "app_name", "LaForest")
        }
        create("demo") {
            isDebuggable = true
            buildConfigField("String", "BASE_URL", "\"https://laforestdemoapi-c4hdeubsabcdd8dt.canadaeast-01.azurewebsites.net/\"")
            signingConfig = signingConfigs.getByName("debug")
            resValue("string", "app_name", "Project Tracker (DEMO)")
        }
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
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.jtds)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.work.rxjava2)
    implementation(libs.androidx.work.gcm)
    androidTestImplementation(libs.androidx.work.testing)
    implementation(libs.androidx.work.multiprocess)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar"))))
    implementation(platform("com.google.firebase:firebase-bom:33.10.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("androidx.room:room-runtime:2.5.0")
    testImplementation("androidx.room:room-testing:2.5.0")

    // Import the BoM for the Firebase platform
    implementation(platform("com.google.firebase:firebase-bom:33.14.0"))

    // Add the dependencies for the Crashlytics and Analytics libraries
    // When using the BoM, you don't specify versions in Firebase library dependencies
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("com.google.firebase:firebase-analytics")
}
