// @pca:start
// @id(feature.map.detail.route)
// @kind(component)
// @limit(lines: 70)
// @contract(composable: MuseumDetailRoute(museumId, onBack, viewModel, modifier))
// @relates(feature.map.detail.state)
// @relates(feature.map.detail.viewmodel)
// @relates(feature.map.detail.screen)
// @desc(Route stateful del detalle de museo: conecta el ViewModel con la Screen stateless y gestiona Intents)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.map.viewmodel.MuseumDetailViewModel

@Composable
fun MuseumDetailRoute(
    museumId: String? = null,
    onBack: () -> Unit = {},
    viewModel: MuseumDetailViewModel = viewModel(),
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val success = uiState as? MuseumDetailUiState.Success

    MuseumDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onOpenVirtualVisit = {
            val url = success?.virtualVisitUrl
            if (!url.isNullOrBlank()) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (_: Throwable) {
                    // Ignorar de forma segura si no hay navegador registrado
                }
            }
        },
        onShare = {
            if (success != null) {
                val url = success.virtualVisitUrl ?: ""
                val text = "Conoce el museo virtual: ${success.name} (${success.city}, ${success.country}) — $url"
                try {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(intent, "Compartir museo"))
                } catch (_: Throwable) {
                    // Ignorar si el sistema cancela el chooser
                }
            }
        },
        onRetry = { viewModel.retry(museumId) },
        modifier = modifier,
    )
}
