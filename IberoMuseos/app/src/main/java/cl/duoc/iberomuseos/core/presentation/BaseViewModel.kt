// @pca:start
// @id(core.presentation.baseviewmodel)
// @kind(view)
// @limit(lines: 40)
// @contract(viewmodel: exceptionHandler, handleErrorState(error))
// @relates(core.error)
// @relates(core.error.mapper)
// @desc(Base de ViewModels con CoroutineExceptionHandler como red de seguridad que degrada a estado Error)
// @pca:end
package cl.duoc.iberomuseos.core.presentation

import androidx.lifecycle.ViewModel
import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.error.ErrorMapper
import kotlinx.coroutines.CoroutineExceptionHandler

/**
 * Base de todos los ViewModels (T04 / `KOT-ERR-02`).
 *
 * Es la **red de seguridad**: cuando una corrutina lanzada con `viewModelScope.launch(exceptionHandler)`
 * falla sin captura, [exceptionHandler] mapea la excepción con [ErrorMapper] y la entrega a
 * [handleErrorState], de modo que la UI degrada a su estado `Error` en vez de caer.
 *
 * No usa genéricos `<State, Event>`: el proyecto no los necesita y serían código muerto.
 */
abstract class BaseViewModel : ViewModel() {

    protected val exceptionHandler: CoroutineExceptionHandler =
        CoroutineExceptionHandler { _, throwable ->
            handleErrorState(ErrorMapper.map(throwable))
        }

    /** Publica en la UI el estado de error que corresponde a [error]. */
    protected abstract fun handleErrorState(error: AppError)
}
