plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ru.sandstream.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ru.sandstream.app"
        minSdk = 23
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = providers.gradleProperty("sandstream.releaseStoreFile").orNull?.let { file(it) }
            storePassword = providers.gradleProperty("sandstream.releaseStorePassword").orNull
            keyAlias = providers.gradleProperty("sandstream.releaseKeyAlias").orNull
            keyPassword = providers.gradleProperty("sandstream.releaseKeyPassword").orNull
        }
    }
    buildTypes {
        debug {
            // Development VPS. Cleartext HTTP is enabled only by app/src/debug/AndroidManifest.xml.
            buildConfigField("String", "API_BASE_URL", "\"http://179.253.172.41/\"")
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            // Set sandstream.releaseApiUrl=https://your.domain/ in gradle.properties or ~/.gradle/gradle.properties.
            val releaseApiUrl = providers.gradleProperty("sandstream.releaseApiUrl")
                .orElse("https://api.sandstream.invalid/")
                .get()
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiUrl\"")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.material.icons.extended)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.coil.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
