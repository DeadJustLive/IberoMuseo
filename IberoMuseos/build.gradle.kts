// Build raíz: solo declara los plugins que usan los módulos (sin aplicarlos).
// El backend de Kotlin lo aporta AGP 9 (built-in Kotlin), por eso no se aplica kotlin-android.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.compose.compiler) apply false
}
