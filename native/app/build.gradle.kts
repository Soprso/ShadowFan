plugins {
    id("com.android.application") version "8.13.2"
    id("org.jetbrains.kotlin.android") version "2.2.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
}

kotlin {
    compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
}

android {
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    namespace = "com.shadowstudiolabs.shadowfan"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.shadowstudiolabs.shadowfan"
        minSdk = 24
        targetSdk = 36
        versionCode = 8
        versionName = "2.0.0"
    }
    buildFeatures { compose = true }
    val uploadSigning = providers.environmentVariable("SHADOWFAN_SIGNING_DIR").orNull?.let { path ->
        val directory = file(path)
        val credentials = groovy.json.JsonSlurper().parse(directory.resolve("signing.json")) as Map<*, *>
        signingConfigs.create("upload") {
            storeFile = directory.resolve("upload.jks")
            storePassword = credentials["storePassword"] as String
            keyAlias = credentials["keyAlias"] as String
            keyPassword = credentials["keyPassword"] as String
        }
    }
    buildTypes {
        val testAdsApp = "ca-app-pub-3940256099942544~3347511713"
        val testRewardUnit = "ca-app-pub-3940256099942544/5224354917"
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            manifestPlaceholders["scheme"] = "shadowfan-debug"
            applicationIdSuffix = ".debug"
            manifestPlaceholders["adsApp"] = testAdsApp
            resValue("string", "reward_unit", testRewardUnit)
        }
        release {
            signingConfig = uploadSigning
            manifestPlaceholders["scheme"] = "shadowfan"
            manifestPlaceholders["adsApp"] = "ca-app-pub-3016810609761058~8783929410"
            resValue("string", "reward_unit", "ca-app-pub-3016810609761058/8024597694")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("optimized") {
            initWith(getByName("release"))
            matchingFallbacks += "release"
            signingConfig = signingConfigs.getByName("debug")
            applicationIdSuffix = ".optimized"
            manifestPlaceholders["scheme"] = "shadowfan-optimized"
            manifestPlaceholders["adsApp"] = testAdsApp
            resValue("string", "reward_unit", testRewardUnit)
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3:1.4.0")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.navigation:navigation-compose:2.9.8")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("com.google.android.gms:play-services-ads:25.5.0")
}
