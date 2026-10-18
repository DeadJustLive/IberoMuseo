// @pca:start
// @id(splash.uistate)
// @kind(model)
// @limit(lines: 30)
// @contract(states: Loading(message, progress), Ready)
// @desc(Estados de la pantalla de bienvenida: inicialización simulada en curso y lista para ingresar)
// @pca:end
package cl.duoc.iberomuseos.features.splash.ui

/**
 * Estado inmutable de la pantalla de bienvenida (UDF).
 *
 * [Loading.progress] vive entre `0f` y `1f` y alimenta la barra de progreso inferior; [Ready]
 * habilita el botón de ingreso y, en la ruta, el auto-avance.
 */
sealed interface SplashUiState {

    data class Loading(val message: String, val progress: Float) : SplashUiState

    data object Ready : SplashUiState
}
