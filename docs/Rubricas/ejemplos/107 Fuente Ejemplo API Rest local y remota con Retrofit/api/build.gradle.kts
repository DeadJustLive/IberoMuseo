// ================================================================================================
// Archivo   : build.gradle.kts (raíz del proyecto, NO el del módulo app)
// Propósito : Declara las versiones de los plugins que usará el módulo app.
// ================================================================================================
plugins {                                                                   // Plugins de módulos
    id("com.android.application") version "8.13.2" apply false              // Android Gradle Plugin
    id("org.jetbrains.kotlin.android") version "2.2.20" apply false         // Kotlin para Android
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.20" apply false  // Compilador de Compose
}
