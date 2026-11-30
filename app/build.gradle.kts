import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val mapsProperties = Properties().apply {
    val localFile = rootProject.file("maps.properties")
    if (localFile.exists()) localFile.inputStream().use { load(it) }
}
fun mapsKey(variant: String): String = providers.environmentVariable("NORDCAB_MAPS_${variant}_KEY")
    .orElse(mapsProperties.getProperty("MAPS_API_KEY_$variant", "")).get().trim()

android {
    namespace = "com.nordcab.meter"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.nordcab.meter"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            val key = mapsKey("DEBUG")
            manifestPlaceholders["MAPS_API_KEY"] = key
            resValue("bool", "maps_key_configured", key.isNotBlank().toString())
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            resValue("string", "app_name", "NordCab Meter Dev")
        }
        release {
            val key = mapsKey("RELEASE")
            manifestPlaceholders["MAPS_API_KEY"] = key
            resValue("bool", "maps_key_configured", key.isNotBlank().toString())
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
    buildFeatures {
        compose = true
        resValues = true
    }
}

dependencies {
    debugImplementation(files("libs/Howen.jar"))
    implementation(libs.google.maps)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.tooling)
}



