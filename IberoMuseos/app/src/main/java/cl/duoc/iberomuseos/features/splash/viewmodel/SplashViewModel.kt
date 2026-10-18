// @pca:start
// @id(splash.viewmodel)
// @kind(component)
// @limit(lines: 70)
// @contract(state: StateFlow<SplashUiState>)
// @relates(splash.uistate)
// @relates(splash.sampledata)
// @desc(ViewModel del Splash: simula la inicialización rotando mensajes y publicando el estado listo)
// @pca:end
package cl.duoc.iberomuseos.features.splash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.features.splash.data.SplashSampleData
import cl.duoc.iberomuseos.features.splash.ui.SplashUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del Splash: simula la inicialización recorriendo [SplashSampleData.loadingMessages] y
 * publicando el progreso acumulado. Al terminar emite [SplashUiState.Ready]; el auto-avance es una
 * decisión de UI (ver `SplashRoute`) y no vive aquí.
 *
 * T05/T08 reemplazarán esta simulación por la carga real sin tocar la UI: el contrato observable
 * ([uiState]) no cambia.
 */
class SplashViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(
        SplashUiState.Loading(SplashSampleData.loadingMessages.first(), 0f),
    )

    /** Estado observable de la bienvenida. Empieza en carga con el primer mensaje. */
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            SplashSampleData.loadingMessages.forEachIndexed { index, message ->
                _uiState.value = SplashUiState.Loading(message = message, progress = progressFor(index))
                delay(STEP_DURATION_MS)
            }
            _uiState.value = SplashUiState.Ready
        }
    }

    /** Progreso del paso [index], acotado a [MAX_PROGRESS] para reservar el último tramo al estado listo. */
    private fun progressFor(index: Int): Float =
        (index + 1).toFloat() / SplashSampleData.loadingMessages.size * MAX_PROGRESS

    private companion object {
        const val STEP_DURATION_MS = 800L
        const val MAX_PROGRESS = 0.9f
    }
}
