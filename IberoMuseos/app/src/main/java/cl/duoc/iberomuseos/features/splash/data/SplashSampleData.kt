// @pca:start
// @id(splash.sampledata)
// @kind(util)
// @limit(lines: 40)
// @contract(data: loadingMessages)
// @desc(Mensajes sintéticos de inicialización del Splash, listos para reemplazar por la carga real)
// @pca:end
package cl.duoc.iberomuseos.features.splash.data

/**
 * Datos sintéticos de la bienvenida: los mensajes que rotan mientras se inicializa la app.
 *
 * T05/T08 reemplazarán esta fuente por la carga real (SplashViewModel consume esta lista sin que
 * la UI cambie, porque solo depende de `SplashUiState`).
 */
object SplashSampleData {

    val loadingMessages: List<String> = listOf(
        "Sincronizando catálogo sintético...",
        "Cargando coordenadas de museos...",
        "Preparando publicaciones y materiales...",
    )
}
