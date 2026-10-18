// @pca:start
// @id(home.viewmodel)
// @kind(view)
// @limit(lines: 70)
// @contract(viewmodel: uiState: StateFlow<HomeUiState>, loadHome())
// @relates(home.uistate)
// @relates(home.sampledata)
// @desc(ViewModel del Home que expone el estado como StateFlow sembrado con datos sintéticos)
// @pca:end
package cl.duoc.iberomuseos.features.home.viewmodel

import androidx.lifecycle.ViewModel
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.home.ui.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel del Home. Expone el estado de la pantalla como [StateFlow] y lo siembra con datos
 * sintéticos locales ([HomeSampleData]).
 *
 * T08/T16 reemplazan la fuente de datos por el repositorio/API real dentro de [loadHome] sin
 * tocar la UI. Sin dependencias del framework de Android, por lo que es testeable en JVM.
 */
class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)

    /** Estado observable de la pantalla. Empieza en [HomeUiState.Loading]. */
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHome()
    }

    /** Publica el contenido del Home. Punto de enganche de la futura fuente de datos. */
    fun loadHome() {
        _uiState.value = HomeUiState.Success(
            panels = HomeSampleData.panels,
            activeOrder = HomeSampleData.activeOrder,
            featuredCourse = HomeSampleData.featuredCourse,
        )
    }
}
