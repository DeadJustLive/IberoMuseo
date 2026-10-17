// Configuración raíz del build de IberoMuseos.
// Resolución de plugins y dependencias centralizada (Google Maven + Maven Central).

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "IberoMuseos"
include(":app")
