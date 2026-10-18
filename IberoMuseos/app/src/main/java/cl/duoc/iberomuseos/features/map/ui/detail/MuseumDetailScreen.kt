// @pca:start
// @id(feature.map.detail.screen)
// @kind(component)
// @limit(lines: 120)
// @contract(composable: MuseumDetailScreen(uiState, onBack, onOpenVirtualVisit, onShare, onRetry, modifier))
// @relates(feature.map.detail.route)
// @relates(feature.map.detail.state)
// @relates(feature.map.detail.body)
// @relates(feature.map.detail.footer)
// @relates(feature.map.screen)
// @relates(core.theme)
// @desc(MuseumDetailScreen stateless: TopAppBar con volver y render de estados del museo)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.LocalSpacing
import cl.duoc.iberomuseos.features.map.ui.detail.components.MuseumDetailBody
import cl.duoc.iberomuseos.features.map.ui.detail.components.MuseumDetailFooterBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuseumDetailScreen(
    uiState: MuseumDetailUiState,
    onBack: () -> Unit,
    onOpenVirtualVisit: () -> Unit,
    onShare: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val success = uiState as? MuseumDetailUiState.Success
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.museum_detail_title), style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.nav_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        bottomBar = {
            if (success != null) {
                MuseumDetailFooterBar(
                    virtualVisitUrl = success.virtualVisitUrl,
                    onOpenVirtualVisit = onOpenVirtualVisit,
                    onShare = onShare,
                )
            }
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            when (uiState) {
                is MuseumDetailUiState.Loading -> CircularProgressIndicator()
                is MuseumDetailUiState.Error -> MuseumDetailErrorView(message = uiState.message, onRetry = onRetry)
                is MuseumDetailUiState.Success -> MuseumDetailBody(item = uiState)
            }
        }
    }
}

@Composable
private fun MuseumDetailErrorView(message: String, onRetry: () -> Unit) {
    val s = LocalSpacing.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(s.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(s.md),
    ) {
        Text(
            text = message.ifEmpty { stringResource(R.string.museum_detail_error) },
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onRetry) { Text(text = stringResource(R.string.home_retry)) }
    }
}
