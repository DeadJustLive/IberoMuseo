// @pca:start
// @id(app.build.gradle)
// @kind(config)
// @relates(core.theme)
// @desc(Configuración Gradle del módulo app: SDK, build types, features de build y dependencias del stack)
// @pca:end
// Módulo :app — aplicación Android IberoMuseos (Kotlin + Jetpack Compose).
// Sin inyección de dependencias por ahora (el plan de sprints no la contempla).

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "cl.duoc.iberomuseos"
    compileSdk = 36
    buildToolsVersion = "36.1.0"

    defaultConfig {
        applicationId = "cl.duoc.iberomuseos"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("release.jks")
            storePassword = "iberomuseos123"
            keyAlias = "iberomuseos"
            keyPassword = "iberomuseos123"
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("release")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        // US-17 exige leer BuildConfig.DEBUG y BuildConfig.VERSION_NAME en la pantalla de Ajustes.
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    // Compose (BOM centraliza versiones del stack de UI)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.activity.compose)

    // AndroidX base y ciclo de vida
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Navegación
    implementation(libs.androidx.navigation.compose)

    // Persistencia local (Room + KSP)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Red (Retrofit + OkHttp logging)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    // PERF-02: Solo habilitar el interceptor de logging en builds DEBUG.
    debugImplementation(libs.okhttp.logging.interceptor)

    // Mapas (OpenStreetMap)
    implementation(libs.osmdroid.android)

    // Imágenes
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Corrutinas
    implementation(libs.kotlinx.coroutines.android)

    // Decodificador óptico de códigos QR y de barras 100% offline
    implementation("com.google.zxing:core:3.5.3")

    // Animaciones vectoriales Lottie
    implementation("com.airbnb.android:lottie-compose:6.6.0")

    // Pruebas unitarias en JVM
    testImplementation(libs.junit)
}
