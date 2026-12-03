// @pca:start
// @id(app.build.gradle)
// @kind(config)
// @relates(core.theme)
// @desc(Configuración Gradle del módulo app: SDK, build types, features de build y dependencias del stack)
// @pca:end
// Módulo :app — aplicación Android IberoMuseos (Kotlin + Jetpack Compose).
// Sin inyección de dependencias por ahora (el plan de sprints no la contempla).

import java.util.Properties

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

val localPropertiesFile = rootProject.file("local.properties")
val localProperties = Properties().apply {
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}
val gatewayBaseUrl: String = (
    project.findProperty("backendUrl")?.toString()
        ?: localProperties.getProperty("backend.url")
        ?: "http://10.0.2.2:8080/"
).let { if (it.endsWith("/")) it else "$it/" }

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
    alias(libs.plugins.compose.compiler)
    id("jacoco")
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
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "GATEWAY_BASE_URL", "\"$gatewayBaseUrl\"")
    }

    signingConfigs {
        create("release") {
            storeFile = file(keystoreProperties.getProperty("storeFile", "release.jks"))
            storePassword = keystoreProperties.getProperty("storePassword", System.getenv("KEYSTORE_PASSWORD") ?: "")
            keyAlias = keystoreProperties.getProperty("keyAlias", "iberomuseos")
            keyPassword = keystoreProperties.getProperty("keyPassword", System.getenv("KEY_PASSWORD") ?: "")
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

    // Pruebas unitarias en JVM (src/test: JUnit4 + Kotest + MockK + Coroutines Test)
    testImplementation(libs.junit)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)

    // Pruebas instrumentadas de UI en Compose (src/androidTest: requieren emulador o dispositivo)
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    val fileFilter = listOf(
        "**/R.class",
        "**/R\$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        "**/*Screen*.*",
        "**/*Dialog*.*",
        "**/*Preview*.*",
        "**/*Route*.*",
        "**/*Theme*.*",
        "**/*Color*.*",
        "**/*Type*.*",
        "**/ui/**",
        "**/theme/**",
        "**/navigation/**",
        "**/components/**",
        "**/*Activity*.*",
        "**/*App*.*",
        "**/MuseoDatabase*",
        "**/MuseoDaos*",
        "**/*_Impl*",
        "**/Entities*",
        "**/EntitiesKt*",
        "**/OfflineFirstSyncManager*",
        "**/UserSessionStore*",
        "**/CartSessionStore*",
        "**/ConnectivityObserver*",
        "**/MuseoNotificationHelper*",
        "**/GlobalCrashHandler*",
        "**/NetworkClient*",
        "**/core/accessibility/**",
        "**/AndroidJsonAssetReader*",
        "**/OpticalCodeDecoder*",
    )
    val debugTree = fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
        exclude(fileFilter)
    }
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(files(debugTree))
    executionData.setFrom(fileTree(layout.buildDirectory) {
        include("jacoco/testDebugUnitTest.exec")
    })
}
