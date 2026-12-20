import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

val keyPropsFile = (findProperty("cryptoxKeyProps") as String?)
    ?.takeIf { it.isNotBlank() }
    ?.let { file(it) }
    ?: System.getenv("CRYPTOX_KEY_PROPS")
        ?.takeIf { it.isNotBlank() }
        ?.let { file(it) }
    ?: rootProject.file("key.properties")

val keyProps = Properties()
val hasReleaseSigning = keyPropsFile.exists().also { exists ->
    if (exists) {
        keyPropsFile.inputStream().use { keyProps.load(it) }
    }
}

android {
    namespace = "com.omar.cryptox"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.omar.cryptox"
        minSdk = 26
        targetSdk = 36
        versionCode = 4
        versionName = "1.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                val rawStoreFile = keyProps.getProperty("storeFile").trim()
                val rawFile = File(rawStoreFile)
                storeFile = if (rawFile.isAbsolute) {
                    rawFile
                } else {
                    File(keyPropsFile.parentFile, rawStoreFile)
                }
                storePassword = keyProps.getProperty("storePassword")
                keyAlias = keyProps.getProperty("keyAlias")
                keyPassword = keyProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}