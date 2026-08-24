plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

import java.util.Properties

val signingPropsFile = providers.gradleProperty("gitvanitySigningProperties")
    .orElse(providers.environmentVariable("GITVANITY_SIGNING_PROPERTIES"))
    .orNull
    ?.let { file(it) }
    ?: rootProject.file("gitvanity-signing.properties")
val signingProps = Properties()
if (signingPropsFile.exists()) signingPropsFile.inputStream().use { signingProps.load(it) }

android {
    namespace = "dev.alsatianconsulting.gitvanity"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.alsatianconsulting.gitvanity"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.0.1"
        testInstrumentationRunner = "dev.alsatianconsulting.gitvanity.CustomTestRunner"
        buildConfigField("String", "PRODUCTION_GITHUB_OWNER", "\"AlsatianConsulting\"")
        buildConfigField("String", "PRODUCTION_GITHUB_REPOSITORY", "\"GitVanity\"")
    }

    val releaseSigningConfig = if (signingPropsFile.exists()) {
        signingConfigs.create("release") {
            storeFile = signingProps["storeFile"]?.toString()?.let { file(it) }
                ?: error("storeFile is missing from ${signingPropsFile.path}")
            storePassword = signingProps["storePassword"]?.toString()
                ?: error("storePassword is missing from ${signingPropsFile.path}")
            keyAlias = signingProps["keyAlias"]?.toString()
                ?: error("keyAlias is missing from ${signingPropsFile.path}")
            keyPassword = signingProps["keyPassword"]?.toString()
                ?: error("keyPassword is missing from ${signingPropsFile.path}")
        }
    } else null

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = releaseSigningConfig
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

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.core.ktx)
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.activity.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)

    implementation(libs.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    implementation(libs.retrofit)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.datastore.preferences)
    implementation(libs.security.crypto)

    implementation(libs.vico.compose)
    implementation(libs.vico.compose.m3)
    implementation(libs.vico.core)

    testImplementation(libs.junit)

    androidTestImplementation(libs.junit.ext)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.android.compiler)
    androidTestImplementation(libs.room.testing)
    androidTestImplementation(libs.kotlinx.coroutines.test)

    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)
}
