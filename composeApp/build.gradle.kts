import java.io.File
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.application")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

val ciBuildNumber = (System.getenv("PROJECT_BUILD_NUMBER") ?: System.getenv("GITHUB_RUN_NUMBER") ?: "1").toIntOrNull() ?: 1
val ciAppVersion = (System.getenv("APP_VERSION") ?: "1.0").trim().ifEmpty { "1.0" }
val keystorePath = (System.getenv("CM_KEYSTORE_PATH") ?: System.getenv("ANDROID_KEYSTORE_PATH") ?: "").trim()
val keystorePassword = (System.getenv("CM_KEYSTORE_PASSWORD") ?: System.getenv("ANDROID_KEYSTORE_PASSWORD") ?: "").trim()
val keyAliasName = (System.getenv("CM_KEY_ALIAS") ?: System.getenv("ANDROID_KEY_ALIAS") ?: "").trim()
val keyPasswordVal = (System.getenv("CM_KEY_PASSWORD") ?: System.getenv("ANDROID_KEY_PASSWORD") ?: keystorePassword).trim()
val hasReleaseKeystore = keystorePath.isNotEmpty() && File(keystorePath).exists() && keystorePassword.isNotEmpty() && keyAliasName.isNotEmpty()

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation("androidx.activity:activity-compose:1.13.0")
            implementation("androidx.credentials:credentials:1.6.0")
            implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
        }
    }
}

android {
    namespace = "cz.mares.foldtest"
    compileSdk = 36

    defaultConfig {
        applicationId = "cz.mares.foldtest"
        minSdk = 24
        targetSdk = 36
        versionCode = ciBuildNumber
        versionName = "$ciAppVersion.$ciBuildNumber"
    }
    signingConfigs {
        create("release") {
            if (hasReleaseKeystore) {
                storeFile = File(keystorePath)
                storePassword = keystorePassword
                keyAlias = keyAliasName
                keyPassword = keyPasswordVal
            }
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            useLegacyPackaging = false
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            if (hasReleaseKeystore) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
